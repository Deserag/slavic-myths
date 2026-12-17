#!/usr/bin/env python3
"""Real TCP skill packets. Uses the shared isolated process launcher; no game code patches."""
import json, pathlib, sys, subprocess
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]))
import driver as d
d.RUN=d.ROOT/"qa/output/weapon-lifecycle"

def main():
    root=d.RUN
    if (root/"server/world").exists() or (root/"checkpoint.txt").exists():
        raise RuntimeError("Refusing reused lifecycle world")
    sdir=root/"server";sdir.mkdir(parents=True,exist_ok=True)
    (sdir/"eula.txt").write_text("eula=true\n")
    (sdir/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=25579\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=peaceful\nview-distance=3\nsimulation-distance=2\nspawn-protection=0\nmax-players=2\nmax-tick-time=60000\n")
    for role in ("a","b"):
        p=root/role;p.mkdir(exist_ok=True)
        (p/"natives").mkdir(exist_ok=True)
        (p/"tmp").mkdir(exist_ok=True)
        (p/"options.txt").write_text("onboardAccessibility:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:20\npauseOnLostFocus:false\n")
    s=d.start_server("initial");a=d.client("A","initial-a");b=d.client("B","initial-b")
    def disconnected():
        if a.poll() not in (None,0):raise RuntimeError("Client A exited before disconnect: "+str(a.returncode))
        return a.poll() == 0 and (root/"reconnect-ready").exists()
    d.wait("A disconnected",disconnected,[s,b],seconds=900)
    if a.returncode!=0:raise RuntimeError("A did not exit cleanly")
    a=d.client("A","reconnect-a")
    d.wait("initial lifecycle receipt",lambda:(root/"initial-result.txt").is_file(),[s,a,b],seconds=900)
    for p in (s,a,b):
        if p.wait(timeout=120)!=0:raise RuntimeError("Initial process exit failed")
    checkpoint=(root/"checkpoint.txt").read_text().splitlines()
    if len(checkpoint)!=5:raise RuntimeError("Invalid lifecycle checkpoint")
    for uid in checkpoint[:2]:
        if not (sdir/"world/playerdata"/(uid+".dat")).is_file():raise RuntimeError("Missing player data "+uid)
    (root/"request.txt").unlink()
    (root/"restart-mode").write_text("restart")
    s2=d.start_server("restart");a2=d.client("A","restart-a");b2=d.client("B","restart-b")
    d.wait("restart lifecycle receipt",lambda:(root/"restart-result.txt").is_file(),[s2,a2,b2],seconds=900)
    for p in (s2,a2,b2):
        if p.wait(timeout=120)!=0:raise RuntimeError("Restart process exit failed")
    rows=[line for phase in ("initial","restart") for line in (root/(phase+"-result.txt")).read_text().splitlines() if line.startswith(("PASS ","FAIL "))]
    expected={f"WL-{i:02}" for i in range(1,11)}
    if len(rows)!=10 or {line.split()[1] for line in rows}!=expected:raise RuntimeError("Incomplete lifecycle coverage")
    expected_acks={f"ack-{i}-QaPlayer{role}" for i,roles in [(1,"AB"),(2,"A"),(3,"B"),(4,"A"),(6,"AB"),(20,"AB")] for role in roles}
    if {p.stem for p in root.glob("ack-*.txt")}!=expected_acks:raise RuntimeError("Missing client receipts")
    report={"checks":rows,"passed":sum(x.startswith("PASS ") for x in rows),"failed":sum(x.startswith("FAIL ") for x in rows),"server_pids":[s.pid,s2.pid],"scope":"Two real TCP clients, server skill handlers, keepInventory and normal death, native pickup, actual disconnect/reconnect and disk restart; runes, Curios, weapon components and cooldown ledgers. No physical input or full PvP."}
    (root/"result.json").write_text(json.dumps(report,indent=2)+"\n")
    print("MP_LIFECYCLE_RECEIPT",json.dumps(report),flush=True)
    if report["failed"]:raise SystemExit(1)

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
