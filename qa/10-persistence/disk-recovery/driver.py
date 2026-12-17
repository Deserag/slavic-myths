#!/usr/bin/env python3
"""Crash only the disposable server process after its own explicit save flush."""
import hashlib
import json
import os
import pathlib
import signal
import subprocess
import time

ROOT=pathlib.Path(__file__).resolve().parents[3]
RUN=ROOT/"qa/output/disk-recovery"
SERVER=RUN/"server"

def require(ok, message):
    if not ok:
        raise RuntimeError(message)

def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()

def start(phase):
    spec=json.loads((RUN/"launch.json").read_text())
    require(pathlib.Path(spec["directory"]).resolve()==SERVER.resolve(),"Unsafe launch directory")
    env=os.environ.copy()
    env.update(spec["environment"])
    with (RUN/(phase+".log")).open("wb") as stream:
        return subprocess.Popen(spec["command"],cwd=SERVER,env=env,stdin=subprocess.PIPE,
                                stdout=stream,stderr=subprocess.STDOUT,start_new_session=True)

def wait(p,marker,phase,seconds):
    deadline=time.monotonic()+seconds
    while time.monotonic()<deadline:
        if (RUN/"failure.txt").exists():
            raise RuntimeError((RUN/"failure.txt").read_text())
        if marker.is_file():
            return
        if p.poll() is not None:
            raise RuntimeError(f"{phase} exited {p.returncode} before receipt")
        time.sleep(1)
    raise TimeoutError(phase+" receipt timeout")

def cleanup(p):
    if p.poll() is None:
        os.killpg(p.pid,signal.SIGKILL)
        p.wait(timeout=30)

def main():
    require(not (SERVER/"world").exists() and not (RUN/"durable.txt").exists(),"Refusing to reuse a world")
    SERVER.mkdir(parents=True,exist_ok=True)
    (SERVER/"eula.txt").write_text("eula=true\n")
    (SERVER/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=peaceful\nview-distance=2\nsimulation-distance=2\nmax-tick-time=60000\n")
    first=start("initial")
    try:
        wait(first,RUN/"durable.txt","initial",600)
        require(first.poll() is None,"Server exited before crash injection")
        world=SERVER/"world"
        durable=[world/"level.dat",world/"region/r.2.2.mca",world/"entities/r.2.2.mca"]
        require(all(p.is_file() and p.stat().st_size>0 for p in durable),"Missing actual saved world/chunk/entity files")
        hashes={str(p.relative_to(world)):sha(p) for p in durable}
        # Only the disposable isolated server is killed; no production world.
        os.killpg(first.pid,signal.SIGKILL)
        first.wait(timeout=30)
        require(first.returncode==-signal.SIGKILL,"Expected unclean SIGKILL exit")
        require(all(sha(p)==hashes[str(p.relative_to(world))] for p in durable),"Durable files changed during crash injection")
        print("DISK_QA_KILLED",first.pid,first.returncode,flush=True)
    finally:
        cleanup(first)
    (RUN/"resume.flag").write_text("resume\n")
    second=start("restart")
    try:
        wait(second,RUN/"recovered.txt","restart",480)
        require(second.wait(timeout=120)==0,"Recovery server did not stop cleanly")
    finally:
        cleanup(second)
    rows=[]
    for name in ("durable.txt","recovered.txt"):
        rows.extend((RUN/name).read_text().splitlines())
    require(len(rows)==8 and all(x.startswith("PASS ") for x in rows),"Incomplete recovery matrix")
    require({x.split()[1] for x in rows}=={f"REC-{i:02}" for i in range(1,9)},"Missing or duplicate recovery case")
    report={"status":"PASS","checks":rows,"server_pids":[first.pid,second.pid],
            "first_exit":first.returncode,"saved_file_sha256":hashes,
            "scope":"Real remote chunk and entity unloading/reloading, explicit save flush, forced process termination and new JVM reopening the same disposable world. No guarantee for unsaved changes, concurrent writes during crash, historical player data, or full real-client progression."}
    (RUN/"result.json").write_text(json.dumps(report,indent=2)+"\n")
    print("DISK_QA_RECEIPT",json.dumps(report),flush=True)

if __name__=="__main__":
    try:
        main()
    except BaseException:
        for path in RUN.glob("*.log"):
            print("DISK_QA_LOG",path.name,flush=True)
            print("\n".join(path.read_text(errors="replace").splitlines()[-100:]),flush=True)
        raise
