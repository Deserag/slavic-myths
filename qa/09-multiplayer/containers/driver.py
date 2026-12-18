#!/usr/bin/env python3
"""Real TCP skill packets. Uses the shared isolated process launcher; no game code patches."""
import json, pathlib, sys, subprocess
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]))
import driver as d
d.RUN=d.ROOT/"qa/output/multiplayer-containers"

def main():
    root=d.RUN
    if (root/"server/world").exists() or (root/"containers-result.txt").exists():
        raise RuntimeError("Refusing reused containers world")
    sdir=root/"server";sdir.mkdir(parents=True,exist_ok=True)
    (sdir/"eula.txt").write_text("eula=true\n")
    (sdir/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=25579\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=peaceful\nview-distance=3\nsimulation-distance=2\nspawn-protection=0\nmax-players=2\nmax-tick-time=60000\n")
    for role in ("a","b"):
        p=root/role;p.mkdir(exist_ok=True)
        (p/"options.txt").write_text("onboardAccessibility:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:20\npauseOnLostFocus:false\n")
    s=d.start_server("containers");a=d.client("A","containers-a");b=d.client("B","containers-b")
    d.wait("A disconnected",lambda:d.exited(a) and (root/"reconnect-ready").exists(),[s,b],seconds=480)
    if a.returncode!=0:raise RuntimeError("Client A did not exit cleanly")
    (root/"disconnect-a").unlink()
    a=d.client("A","containers-reconnect-a")
    d.wait("A disconnected with kotomka",lambda:d.exited(a) and (root/"kotomka-reconnect-ready").exists(),[s,b],seconds=900)
    if a.returncode!=0:raise RuntimeError("Client A did not exit cleanly with kotomka")
    (root/"disconnect-a").unlink()
    a=d.client("A","containers-kotomka-reconnect-a")
    result=root/"containers-result.txt"
    d.wait("container suite receipt",result.is_file,[s,a,b],seconds=900)
    for p in (s,a,b):
        if p.wait(timeout=120)!=0:raise RuntimeError("Nonzero game exit")
    lines=result.read_text().splitlines()
    rows=[line for line in lines if line.startswith(("PASS ","FAIL "))]
    expected={f"MP-C{i:02}" for i in range(1,14)}|{f"MP-K{i:02}" for i in range(1,13)}
    if len(rows)!=25 or {line.split()[1] for line in rows}!=expected:raise RuntimeError("Incomplete case coverage")
    expected_acks={f"ack-{i}-QaPlayer{role}" for i,roles in [(1,"AB"),(2,"AB"),(3,"AB"),(4,"AB"),(5,"AB"),(6,"A"),(7,"A"),(10,"AB"),(11,"AB"),(12,"AB"),(13,"AB"),(14,"AB"),(15,"AB"),(16,"AB"),(17,"AB"),(18,"AB"),(19,"AB"),(20,"A"),(21,"A"),(24,"AB"),(25,"AB")] for role in roles}
    if {p.stem for p in root.glob("ack-*.txt")}!=expected_acks:raise RuntimeError("Incomplete client click receipts")
    report={"checks":rows,"passed":sum(x.startswith("PASS ") for x in rows),"failed":sum(x.startswith("FAIL ") for x in rows),"scope":"Real TCP container clicks, trophy pouches, kotomkas and shared vanilla chest, actual reconnect for each pouch; no full server restart or other mod containers."}
    (root/"result.json").write_text(json.dumps(report,indent=2)+"\n")
    print("MP_CONTAINERS_RECEIPT",json.dumps(report),flush=True)
    if report["failed"]:raise SystemExit(1)

if __name__=="__main__":
    try:main()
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
