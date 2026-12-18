#!/usr/bin/env python3
"""Actual dedicated server and independent TCP clients, same disposable save over two server JVMs."""
import json, os, pathlib, subprocess, time
import psutil

ROOT=pathlib.Path(__file__).resolve().parents[2]
RUN=ROOT/"qa/output/multiplayer-foundation"
children=[]
streams=[]

def launch(name,label):
    spec=json.loads((RUN/(name+".json")).read_text(encoding="utf-8"))
    cwd=pathlib.Path(spec["directory"]).resolve()
    if not cwd.is_relative_to(RUN.resolve()) or cwd==RUN.resolve():
        raise RuntimeError("Unsafe launch directory")
    cwd.mkdir(parents=True,exist_ok=True)
    env=os.environ.copy()
    env.update(spec["environment"])
    log=RUN/(label+".log")
    stream=log.open("wb");streams.append(stream)
    command=list(spec["command"])
    if name in ("QaMpA","QaMpB"):
        # Concurrent clients must never extract LWJGL natives into the same directory.
        options={"-Dorg.lwjgl.system.SharedLibraryExtractPath=":cwd/"natives",
                 "-Djava.io.tmpdir=":cwd/"tmp"}
        for prefix,directory in options.items():
            directory.mkdir(exist_ok=True)
            if not any(arg.startswith(prefix) for arg in command[1:]):
                command.insert(1,prefix+str(directory))
    proc=subprocess.Popen(command,cwd=cwd,env=env,stdin=subprocess.PIPE,stdout=stream,stderr=subprocess.STDOUT)
    children.append((label,proc))
    print("MP_START",label,proc.pid,flush=True)
    return proc,log

def wait(label,condition,alive=(),seconds=240):
    deadline=time.monotonic()+seconds
    while time.monotonic()<deadline:
        if (RUN/"failure.txt").exists():
            raise RuntimeError((RUN/"failure.txt").read_text())
        if condition(): return
        for proc in alive:
            if proc.poll() is not None: raise RuntimeError(f"{label}: process {proc.pid} exited {proc.returncode}")
        if psutil.virtual_memory().percent>=95: raise RuntimeError("MP QA memory guard >=95%")
        time.sleep(1)
    raise TimeoutError(label)

def diagnostics():
    # Keep the original assertion/exit status. Thread dumps are diagnostic only.
    for label,proc in children:
        print("MP_DIAGNOSTIC",label,"pid",proc.pid,"exit",proc.poll(),flush=True)
        if proc.poll() is None:
            try:
                result=subprocess.run(["jcmd",str(proc.pid),"Thread.print"],capture_output=True,timeout=12)
                (RUN/(label+"-threads.txt")).write_bytes(result.stdout+result.stderr)
            except (OSError,subprocess.TimeoutExpired) as exc:
                print("MP_THREAD_DUMP_UNAVAILABLE",label,str(exc),flush=True)
    for path in sorted(RUN.glob("*.log")):
        try:
            print("MP_LOG_TAIL",path.name,flush=True)
            print("\n".join(path.read_text(errors="replace").splitlines()[-100:]),flush=True)
        except OSError as exc:print("MP_LOG_UNAVAILABLE",str(exc),flush=True)

def receipt(phase):
    p=RUN/(phase+"-server.txt")
    return p.is_file() and p.read_text().endswith("MP_QA_COMPLETE "+phase+"\n")

def start_server(phase):
    p,log=launch("QaMpServer",phase+"-server")
    wait("server ready",lambda:"Done (" in log.read_text(encoding="utf-8",errors="replace"),[p],seconds=300)
    return p

def client(role,label):
    return launch("QaMp"+role,label)[0]

def exited(proc):
    return proc.poll() is not None

def main():
    if (RUN/"server/world").exists() or (RUN/"checkpoint.txt").exists():
        raise RuntimeError("Refusing reused multiplayer world")
    serverdir=RUN/"server";serverdir.mkdir(parents=True,exist_ok=True)
    (serverdir/"eula.txt").write_text("eula=true\n")
    (serverdir/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=25579\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=peaceful\nview-distance=3\nsimulation-distance=2\nspawn-protection=0\nmax-players=2\nmax-tick-time=60000\n")
    for role in ("a","b"):
        p=RUN/role;p.mkdir(exist_ok=True)
        (p/"options.txt").write_text("onboardAccessibility:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:20\npauseOnLostFocus:false\n")
    s=start_server("initial");a=client("A","initial-a");b=client("B","initial-b")
    wait("first player disconnected",lambda:exited(a) and (RUN/"reconnect-ready").exists(),[s,b],seconds=480)
    if a.returncode!=0:raise RuntimeError("First client did not exit cleanly")
    (RUN/"disconnect-a").unlink()
    a2=client("A","reconnect-a")
    wait("initial server receipt",lambda:receipt("initial"),[s,a2,b],seconds=360)
    for p in (s,a2,b):
        if p.wait(timeout=120)!=0:raise RuntimeError("Initial process exit failed")
    checkpoint=(RUN/"checkpoint.txt").read_text().splitlines()
    if len(checkpoint)!=4 or checkpoint[0]==checkpoint[1]:raise RuntimeError("Invalid checkpoint")
    for name in checkpoint[:2]:
        if not (serverdir/"world/playerdata"/(name+".dat")).is_file():raise RuntimeError("Missing saved player "+name)
    if not (serverdir/"world/level.dat").is_file():raise RuntimeError("Missing saved world")
    (RUN/"phase.txt").unlink()
    (RUN/"restart-mode").write_text("restart")
    s2=start_server("restart");a3=client("A","restart-a");b2=client("B","restart-b")
    wait("restart server receipt",lambda:receipt("restart"),[s2,a3,b2],seconds=480)
    for p in (s2,a3,b2):
        if p.wait(timeout=120)!=0:raise RuntimeError("Restart process exit failed")
    phases=["initial","reconnect","restart"]
    for phase in phases:
        for i,name in enumerate(("QaPlayerA","QaPlayerB")):
            own,peer,*_= (RUN/(phase+"-"+name+".txt")).read_text().split("|")
            if own!=checkpoint[i] or peer!=checkpoint[1-i]:raise RuntimeError("Receipt UUID mismatch")
    result={"complete":True,"server_pids":[s.pid,s2.pid],"client_pids":[a.pid,b.pid,a2.pid,a3.pid,b2.pid],"uuids":checkpoint[:2],"phases":phases,"checks":(RUN/"initial-server.txt").read_text().splitlines()+(RUN/"restart-server.txt").read_text().splitlines(),"scope":"Real offline localhost TCP clients, actual restart, fixture equipment and marker. No skill activation, combat, containers, ships or full class persistence."}
    (RUN/"result.json").write_text(json.dumps(result,indent=2)+"\n")
    print("MP_FOUNDATION_COMPLETE",json.dumps(result),flush=True)

if __name__=="__main__":
    try:main()
    finally:
        for label,p in reversed(children):
            if p.poll() is None:
                if label.endswith("-server"):
                    try:p.stdin.write(b"stop\n");p.stdin.flush();p.wait(timeout=20)
                    except (OSError,subprocess.TimeoutExpired):pass
                if p.poll() is None:
                    p.terminate()
                    try:p.wait(timeout=15)
                    except subprocess.TimeoutExpired:p.kill();p.wait()
        for stream in streams:stream.close()
