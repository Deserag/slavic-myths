#!/usr/bin/env python3
"""Actual dedicated server and two TCP render clients, normal-paced paired workload."""
import json, math, pathlib, sys, subprocess
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[2]/"09-multiplayer"))
import driver as d
d.RUN=d.ROOT/"qa/output/weapon-load"
PHASES={"baseline":600,"complex_idle":600,"combat":12000,"projectiles":1200,"drain":200,"recovery":600,"recovery_long":3600}
def main():
    root=d.RUN
    if (root/"server/world").exists() or (root/"server-result.json").exists():raise RuntimeError("Refusing reused world")
    sdir=root/"server";sdir.mkdir(parents=True,exist_ok=True)
    (sdir/"eula.txt").write_text("eula=true\n")
    (sdir/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=25579\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=normal\nview-distance=3\nsimulation-distance=2\nspawn-protection=0\nmax-players=2\nmax-tick-time=60000\n")
    for role in ("a","b"):
        p=root/role;p.mkdir(exist_ok=True)
        (p/"natives").mkdir(exist_ok=True)
        (p/"tmp").mkdir(exist_ok=True)
        (p/"options.txt").write_text("onboardAccessibility:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:120\npauseOnLostFocus:false\n")
    s=d.start_server("load");a=d.client("A","load-a");b=d.client("B","load-b")
    result=root/"server-result.json"
    d.wait("load result",result.is_file,[s,a,b],seconds=2400)
    for p in (s,a,b):
        if p.wait(timeout=120)!=0:raise RuntimeError("Game process exit failed")
    data=json.loads(result.read_text())
    errors=[]
    def check(ok,msg):
        if not ok:errors.append(msg)
    check(data.get("complete") is True and len(set(data.get("players",[])))==2,"Incomplete two-client server result")
    check(data.get("sampled_ticks")==sum(PHASES.values()),"Wrong total sampled ticks")
    rows=data["windows"]
    expected=[(phase,min(n,ticks)) for phase,ticks in PHASES.items() for n in range(600,ticks+600,600)]
    check([(r["phase"],r["end_tick"]) for r in rows]==expected,"Wrong window order/coverage")
    for r in rows:
        phase=r["phase"];count=r["ticks"]
        check(count==min(600,PHASES[phase]),"Incomplete window")
        check(r["wall_seconds"]>=count*.045 and r["world_tick_delta"]>=count,"Invalid normal pacing")
        for key in ("mean_mspt","p95_mspt","p99_mspt","max_mspt","heap_start_bytes","heap_end_bytes","heap_peak_bytes","gc_ms","gc_count"):
            check(math.isfinite(r[key]) and r[key]>=0,f"Invalid metric {phase}/{key}")
        # Same provisional alpha budget used by the independent civilian load gate.
        for key,limit in (("mean_mspt",35),("p95_mspt",50),("p99_mspt",100),("over_50ms",count*.05)):
            check(r[key]<=limit,f"Provisional budget exceeded {phase}/{r['end_tick']} {key}={r[key]} > {limit}")
    check(data["casts_a"]>=50 and data["casts_b"]>=20 and data["damage_events_a"]>=100 and data["damage_events_b"]>=50,"Insufficient successful combat workload")
    check(data["throws_b"]==30 and data["launched"]==30,"Incorrect native projectile launch count")
    for key in ("remaining_projectiles","remaining_drops","remaining_fixture_mobs"):check(data[key]==0,f"Residual {key}={data[key]}")
    check(data["peak_projectiles_sampled"]>0,"No projectile witnessed in samples")
    clients={}
    for role in ("QaPlayerA","QaPlayerB"):
        frames={}
        for phase,ticks in PHASES.items():
            f=json.loads((root/f"frames-{phase}-{role}.json").read_text())
            check(f["phase"]==phase and f["client"]==role and f["intervals"]>=50 and f["seconds"]>=ticks*.035,"Incomplete actual frames "+phase+"/"+role)
            for key in ("fps","p95_frame_ms","p99_frame_ms","max_frame_ms","particle_samples","particles_peak_sampled","heap_start_bytes","heap_end_bytes","gc_ms"):
                check(math.isfinite(f[key]) and f[key]>=0,"Invalid client metric "+key)
            check(f["fps"]>0 and f["particle_samples"]>0,"No client render/particle samples")
            frames[phase]=f
        check(frames["combat"]["particles_peak_sampled"]>0,"No client particle workload "+role)
        baseline=frames["baseline"]["fps"]
        clients[role]={"phases":frames,"relative_fps":{k:round(v["fps"]/baseline,4) for k,v in frames.items()}}
    for name in ("server","a","b"):
        f=root/(name+"-profile.jfr")
        check(f.is_file() and f.stat().st_size>0,"Missing JFR "+name)
    baseline=next(r for r in rows if r["phase"]=="baseline")
    recovery={role:{"early_ratio":c["relative_fps"]["recovery"],"late_ratio":c["relative_fps"]["recovery_long"],"late_vs_early":round(c["phases"]["recovery_long"]["fps"]/c["phases"]["recovery"]["fps"],4),"late_heap_delta_bytes":c["phases"]["recovery_long"]["heap_end_bytes"]-c["phases"]["recovery_long"]["heap_start_bytes"]} for role,c in clients.items()}
    summary={"status":"FAIL" if errors else "PASS","errors":errors,"server":data,"clients":clients,
      "baseline_mean_mspt":baseline["mean_mspt"],"recovery_diagnostic":recovery,"worst_combat_p95_mspt":max(r["p95_mspt"] for r in rows if r["phase"]=="combat"),
      "scope":"Two actual TCP clients on shared software rendering CI runner, 12000 measured combat ticks; staged native casts (not mouse), projectile fixture supply, natural drain, 600-tick recovery followed by 3600-tick unchanged-client recovery; no forced GC. FPS/heap/GC are comparative/observational; no hardware-independent FPS or leak-free claim."}
    (root/"result.json").write_text(json.dumps(summary,indent=2)+"\n")
    print("WEAPON_LOAD_VERDICT",json.dumps({"status":summary["status"],"errors":errors,"casts": [data["casts_a"],data["casts_b"]],"throws":data["throws_b"],"worst_combat_p95_mspt":summary["worst_combat_p95_mspt"],"relative_fps":{k:v["relative_fps"] for k,v in clients.items()},"recovery_diagnostic":recovery}),flush=True)
    if errors:raise SystemExit(1)
if __name__=="__main__":
    try:main()
    except BaseException:
        d.diagnostics()
        raise
    finally:
        for label,p in reversed(d.children):
            if p.poll() is None:
                if label.endswith("-server"):
                    try:p.stdin.write(b"stop\n");p.stdin.flush();p.wait(timeout=20)
                    except (OSError,subprocess.TimeoutExpired):pass
                if p.poll() is None:
                    p.terminate()
                    try:p.wait(timeout=15)
                    except subprocess.TimeoutExpired:p.kill();p.wait()
        for stream in d.streams:stream.close()
