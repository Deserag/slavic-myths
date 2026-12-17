#!/usr/bin/env python3
"""Real TCP skill packets. Uses the shared isolated process launcher; no game code patches."""
import json, pathlib, sys, subprocess
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[2]))
import driver as d
d.RUN=d.ROOT/"qa/output/maritime-dedicated"

def main():
    root=d.RUN
    if (root/"server/world").exists() or (root/"checkpoint.txt").exists():
        raise RuntimeError("Refusing reused lifecycle world")
    sdir=root/"server";sdir.mkdir(parents=True,exist_ok=True)
    (sdir/"eula.txt").write_text("eula=true\n")
    (sdir/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=25579\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=peaceful\nview-distance=3\nsimulation-distance=2\nspawn-protection=0\nmax-players=2\nallow-flight=false\nmax-tick-time=60000\n")
    for role in ("a","b"):
        p=root/role;p.mkdir(exist_ok=True)
        (p/"options.txt").write_text("onboardAccessibility:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:20\npauseOnLostFocus:false\n")
    # Each client extracts native libraries into its own directory. A previous
    # run crashed in the dynamic loader while both clients initialized LWJGL.
    for role, name in (("a","QaMpA"),("b","QaMpB")):
        spec_path=root/(name+".json")
        spec=json.loads(spec_path.read_text(encoding="utf-8"))
        native=(root/role/"native-libs").resolve()
        temp=(root/role/"tmp").resolve()
        native.mkdir(exist_ok=True);temp.mkdir(exist_ok=True)
        spec["command"][1:1]=["-Djava.io.tmpdir="+str(temp),
            "-Dorg.lwjgl.system.SharedLibraryExtractPath="+str(native),
            "-XX:ErrorFile="+str(root/role/"hs_err_pid%p.log"),
            "-XX:-CreateCoredumpOnCrash"]
        spec_path.write_text(json.dumps(spec,indent=2)+"\n",encoding="utf-8")
    s=d.start_server("initial");a=d.client("A","initial-a");b=d.client("B","initial-b")
    d.wait("initial lifecycle receipt",lambda:(root/"initial-result.txt").is_file(),[s,a,b],seconds=900)
    for p in (s,a,b):
        if p.wait(timeout=120)!=0:raise RuntimeError("Initial process exit failed")
    checkpoint=(root/"checkpoint.txt").read_text().splitlines()
    if len(checkpoint)!=6:raise RuntimeError("Invalid lifecycle checkpoint")
    for uid in checkpoint[:2]:
        if not (sdir/"world/playerdata"/(uid+".dat")).is_file():raise RuntimeError("Missing player data "+uid)
    (root/"request.txt").unlink()
    (root/"restart-mode").write_text("restart")
    s2=d.start_server("restart");a2=d.client("A","restart-a");b2=d.client("B","restart-b")
    d.wait("restart lifecycle receipt",lambda:(root/"restart-result.txt").is_file(),[s2,a2,b2],seconds=900)
    for p in (s2,a2,b2):
        if p.wait(timeout=120)!=0:raise RuntimeError("Restart process exit failed")
    rows=[line for phase in ("initial","restart") for line in (root/(phase+"-result.txt")).read_text().splitlines() if line.startswith(("PASS ","FAIL "))]
    expected={f"SEA-{i:02}" for i in range(1,10)}
    if len(rows)!=9 or {line.split()[1] for line in rows}!=expected:raise RuntimeError("Incomplete lifecycle coverage")
    expected_acks={f"ack-{i}-QaPlayer{role}" for i,roles in [(1,"AB"),(2,"AB"),(3,"AB"),(20,"AB")] for role in roles}
    if {p.stem for p in root.glob("ack-*.txt")}!=expected_acks:raise RuntimeError("Missing client receipts")
    report={"checks":rows,"passed":sum(x.startswith("PASS ") for x in rows),"failed":sum(x.startswith("FAIL ") for x in rows),"server_pids":[s.pid,s2.pid],"scope":"Two TCP clients, real modular ship, client steering, native cargo, same world over two dedicated server processes. Crew fixture and no arbitrary remount after restart."}
    (root/"result.json").write_text(json.dumps(report,indent=2)+"\n")
    print("SEA_DEDICATED_RECEIPT",json.dumps(report),flush=True)
    if report["failed"]:raise SystemExit(1)

if __name__=="__main__":
    try:main()
    except BaseException:
        d.diagnostics()
        for role in ('a','b','server'):
            for report in d.RUN.joinpath(role).glob('hs_err_pid*.log'):
                d.RUN.joinpath(role+'-'+report.name).write_bytes(report.read_bytes())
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
