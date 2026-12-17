#!/usr/bin/env python3
"""Exercise the actual production JAR with installed NeoForge, not moddev runServer."""
import argparse, hashlib, json, os, pathlib, re, shutil, subprocess, time, urllib.request, zipfile

ROOT=pathlib.Path(__file__).resolve().parents[2]

def props():
    return dict(line.split("=",1) for line in (ROOT/"gradle.properties").read_text().splitlines() if "=" in line and not line.startswith("#"))

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--mode",choices=("required-present","curios-missing"),required=True)
    args=parser.parse_args()
    root=ROOT/"qa/output"/("packaged-"+args.mode)
    root.mkdir(parents=True,exist_ok=False)
    version=props()["neo_version"]
    installer=root/"installer.jar"
    url=f"https://maven.neoforged.net/releases/net/neoforged/neoforge/{version}/neoforge-{version}-installer.jar"
    with urllib.request.urlopen(url,timeout=120) as source, installer.open("wb") as target:
        shutil.copyfileobj(source,target)
    with (root/"install.log").open("wb") as log:
        subprocess.run(["java","-jar",installer.name,"--installServer"],cwd=root,stdout=log,stderr=subprocess.STDOUT,check=True,timeout=900)
    jars=[p for p in (ROOT/"build/libs").glob("slavicmyths-*.jar") if not p.name.endswith(("-sources.jar","-javadoc.jar"))]
    if len(jars)!=1:raise RuntimeError("Ambiguous production JAR: "+str(jars))
    jar=jars[0]
    with zipfile.ZipFile(jar) as z:
        names=z.namelist()
        if any(n.endswith(("BossServerQa.class","LifecycleServerQa.class","MultiplayerServerQa.class","SkillServerQa.class","ContainerServerQa.class","CompatClientQa.class")) for n in names):raise RuntimeError("QA classes leaked into production JAR")
    mods=root/"mods";mods.mkdir();shutil.copy2(jar,mods/jar.name)
    deps=list((ROOT/"qa/output/packaged-dependencies").glob("curios-neoforge-*.jar"))
    if len(deps)!=1:raise RuntimeError("Curios runtime export missing")
    if args.mode=="required-present":shutil.copy2(deps[0],mods/deps[0].name)
    (root/"eula.txt").write_text("eula=true\n")
    (root/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=peaceful\nview-distance=2\nsimulation-distance=2\nmax-tick-time=60000\n")
    (root/"user_jvm_args.txt").write_text("-Xmx2304m\n-XX:ActiveProcessorCount=2\n")
    with (root/"console.log").open("wb") as stream:
        process=subprocess.Popen(["bash","run.sh","nogui"],cwd=root,stdin=subprocess.PIPE,stdout=stream,stderr=subprocess.STDOUT,start_new_session=True)
        try:
            deadline=time.monotonic()+600
            ready=False
            while time.monotonic()<deadline:
                log=(root/"console.log").read_text(errors="replace")
                ready=bool(re.search(r"Done \([^)]+\)! For help",log))
                if ready or process.poll() is not None:break
                time.sleep(2)
            if args.mode=="required-present":
                if not ready or process.poll() is not None:raise RuntimeError("Production server did not reach ready state")
                process.stdin.write(b"stop\n");process.stdin.flush()
                if process.wait(timeout=120)!=0:raise RuntimeError("Production server shutdown failed")
                if not (root/"world/level.dat").is_file():raise RuntimeError("World not saved")
            else:
                if ready:raise RuntimeError("Missing Curios unexpectedly reached ready state")
                code=process.poll()
                log=(root/"console.log").read_text(errors="replace")
                print(f"PACKAGED_DEPENDENCY_EXIT code={code} ready={ready}",flush=True)
                print(log[-12000:],flush=True)
                if code is None:raise RuntimeError("Dependency rejection did not terminate server")
                # NeoForge 21.1.255/Minecraft Main logs a fatal loader error yet can return 0.
                # Require the exact dependency diagnosis AND refusal to start, not only exit code.
                clean=re.sub(r"\x1b\[[0-9;]*m","",log)
                if not re.search(r"(?is)Mod slavicmyths requires curios",clean) or not re.search(r"(?is)curios is not installed|Actual version: '\[MISSING\]'",clean):
                    raise RuntimeError("Failure did not identify required Curios")
                if not re.search(r"(?is)Failed to start the minecraft server|Mod loading has failed",clean):
                    raise RuntimeError("Missing fatal server-start failure")
                if (root/"world/level.dat").exists():raise RuntimeError("Server created a world despite missing Curios")
                if code==0:print("PACKAGED_DEPENDENCY_WARNING upstream launcher returned zero despite fatal refusal",flush=True)
            receipt={"mode":args.mode,"status":"PASS","neo_version":version,"jar":jar.name,"sha256":hashlib.sha256(jar.read_bytes()).hexdigest(),"installed_mods":sorted(p.name for p in mods.iterdir()),"exit":process.returncode,"ready":ready,"exit_contract":("UPSTREAM_ZERO_EXIT" if args.mode=="curios-missing" and process.returncode==0 else "NORMAL")}
            (root/"result.json").write_text(json.dumps(receipt,indent=2)+"\n")
            print("PACKAGED_SERVER_RECEIPT",json.dumps(receipt),flush=True)
        finally:
            if process.poll() is None:
                import signal
                os.killpg(process.pid,signal.SIGTERM)
                try:process.wait(timeout=20)
                except subprocess.TimeoutExpired:os.killpg(process.pid,signal.SIGKILL);process.wait()

if __name__=="__main__":main()
