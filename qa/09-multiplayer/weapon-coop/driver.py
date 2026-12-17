#!/usr/bin/env python3
"""Independent real TCP clients and natural server ticks; isolated weapon co-op world."""
import json, pathlib, sys, subprocess
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]))
import driver as d
d.RUN=d.ROOT/"qa/output/weapon-coop"
def main():
    root=d.RUN
    if (root/"server/world").exists() or (root/"coop-result.txt").exists():
        raise RuntimeError("Refusing reused weapon coop world")
    sdir=root/"server";sdir.mkdir(parents=True,exist_ok=True)
    (sdir/"eula.txt").write_text("eula=true\n")
    (sdir/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=25579\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=normal\nview-distance=3\nsimulation-distance=2\nspawn-protection=0\nmax-players=2\nmax-tick-time=60000\n")
    for role in ("a","b"):
        p=root/role;p.mkdir(exist_ok=True)
        (p/"natives").mkdir(exist_ok=True)
        (p/"tmp").mkdir(exist_ok=True)
        (p/"options.txt").write_text("onboardAccessibility:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:20\npauseOnLostFocus:false\n")
    s=d.start_server("coop");a=d.client("A","coop-a");b=d.client("B","coop-b")
    def disconnected():
        if a.poll() not in (None,0):raise RuntimeError("Client A exited before disconnect: "+str(a.returncode))
        return a.poll() == 0 and (root/"reconnect-ready").exists()
    d.wait("scheduled disconnect",disconnected,[s,b],seconds=900)
    if a.returncode!=0:raise RuntimeError("First client exit failed")
    a2=d.client("A","reconnect-a")
    result=root/"coop-result.txt"
    d.wait("coop result",result.is_file,[s,a2,b],seconds=600)
    for p in (s,a2,b):
        if p.wait(timeout=120)!=0:raise RuntimeError("Game process exit failed")
    rows=[line for line in result.read_text().splitlines() if line.startswith(("PASS ","FAIL "))]
    expected={f"WC-{i:02}" for i in range(1,12)}
    if len(rows)!=11 or {line.split()[1] for line in rows}!=expected:raise RuntimeError("Incomplete coverage")
    expected_acks={f"ack-{i}-QaPlayer{role}" for i in (1,5,6) for role in "AB"}
    if {p.stem for p in root.glob("ack-*.txt")}!=expected_acks:raise RuntimeError("Missing or unexpected TCP receipts")
    report={"checks":rows,"passed":sum(x.startswith("PASS ") for x in rows),"failed":sum(x.startswith("FAIL ") for x in rows),"scope":"Real dedicated server and independent TCP clients, native server fixture attacks and casts, natural delayed rune ticks, production right-click packets from both clients, allied mob protection and server-initiated disconnect/reconnect. Not physical mouse, full PvP, or natural DPS."}
    (root/"result.json").write_text(json.dumps(report,indent=2)+"\n")
    print("WEAPON_COOP_RECEIPT",json.dumps(report),flush=True)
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
