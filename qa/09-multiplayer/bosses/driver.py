#!/usr/bin/env python3
"""Real TCP skill packets. Uses the shared isolated process launcher; no game code patches."""
import json, pathlib, sys, subprocess
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]))
import driver as d
d.RUN=d.ROOT/"qa/output/multiplayer-bosses"

def main():
    root=d.RUN
    if (root/"server/world").exists() or (root/"bosses-result.txt").exists():
        raise RuntimeError("Refusing reused bosses world")
    sdir=root/"server";sdir.mkdir(parents=True,exist_ok=True)
    (sdir/"eula.txt").write_text("eula=true\n")
    (sdir/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=25579\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=normal\nview-distance=3\nsimulation-distance=2\nspawn-protection=0\nmax-players=2\nmax-tick-time=60000\n")
    for role in ("a","b"):
        p=root/role;p.mkdir(exist_ok=True)
        (p/"options.txt").write_text("onboardAccessibility:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:20\npauseOnLostFocus:false\n")
    s=d.start_server("bosses");a=d.client("A","bosses-a");b=d.client("B","bosses-b")
    result=root/"bosses-result.txt"
    d.wait("boss suite receipt",result.is_file,[s,a,b],seconds=900)
    for p in (s,a,b):
        if p.wait(timeout=120)!=0:raise RuntimeError("Nonzero game exit")
    lines=result.read_text().splitlines()
    rows=[line for line in lines if line.startswith(("PASS ","FAIL ","BLOCKED "))]
    expected={f"MP-B{i:02}" for i in range(1,18)}
    if len(rows)!=17 or {line.split()[1] for line in rows}!=expected:raise RuntimeError("Incomplete case coverage")
    expected_acks={f"ack-{i}-QaPlayer{role}" for i,roles in [(0,"AB"),(1,"A"),(2,"AB"),(3,"B"),(4,"AB"),(5,"A"),(7,"A"),(8,"B"),(9,"A"),(10,"B"),(11,"AB"),(12,"A"),(13,"B")] for role in roles}
    if {p.stem for p in root.glob("ack-*.txt")}!=expected_acks:raise RuntimeError("Incomplete client attack/observation receipts")
    report={"checks":rows,"passed":sum(x.startswith("PASS ") for x in rows),"failed":sum(x.startswith("FAIL ") for x in rows),"blocked":sum(x.startswith("BLOCKED ") for x in rows),"scope":"Real TCP attacks; native Magister encounter on fixture site; Koschei spawned in test arena; HP staged just above thresholds, retaliation suppressed; fragment grant API and real victory, not full natural battle or loot balance."}
    (root/"result.json").write_text(json.dumps(report,indent=2)+"\n")
    print("MP_BOSSES_RECEIPT",json.dumps(report),flush=True)
    if report["failed"] or report["blocked"]:raise SystemExit(1)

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
