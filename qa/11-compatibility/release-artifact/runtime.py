#!/usr/bin/env python3
"""Boot the audited distribution archive, make a normal world and reopen it."""
import json
import os
import pathlib
import re
import shutil
import signal
import subprocess
import sys
import time
import urllib.request

from audit import ROOT, OUT, require, sha, props
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]))
from world_upgrade import wait, command

RUN=OUT/"installed"
DIMENSIONS=[("overworld", "minecraft:overworld", 280),("nether","minecraft:the_nether",100)]
def send(p,dimension,cmd):
    command(p,"execute in "+dimension+" run "+cmd)
def checked(p,log,phase,label,condition,dimension):
    marker="QA_RELEASE_"+phase.upper()+"_"+label.upper()
    send(p,dimension,condition+" run say "+marker)
    wait(p,log,lambda txt:marker in txt,seconds=90,label=marker)
    print("RELEASE_RUNTIME_CHECK",phase,label,flush=True)
    return phase+"/"+label
def load_chunk(p,log,phase,label,dimension,y):
    send(p,dimension,"forceload add 8 8")
    marker="QA_RELEASE_"+phase.upper()+"_"+label.upper()+"_LOADED"
    deadline=time.monotonic()+240
    while time.monotonic()<deadline:
        send(p,dimension,f"execute if loaded 8 {y} 8 run say "+marker)
        if marker in log.read_text(errors="replace"):return
        require(p.poll() is None,"Server exited before chunk ready")
        time.sleep(2)
    raise TimeoutError(marker)
def start(phase):
    log=RUN/(phase+".log")
    with log.open("wb") as stream:
        p=subprocess.Popen(["bash","run.sh","nogui"],cwd=RUN,stdin=subprocess.PIPE,stdout=stream,stderr=subprocess.STDOUT,start_new_session=True)
    return p,log
def cleanup(p):
    if p.poll() is None:
        os.killpg(p.pid,signal.SIGTERM)
        try:p.wait(timeout=20)
        except subprocess.TimeoutExpired:os.killpg(p.pid,signal.SIGKILL);p.wait()
def phase(name,create):
    p,log=start(name)
    result=[]
    try:
        wait(p,log,lambda text:bool(re.search(r"Done \([^)]+\)! For help",text)),seconds=600,label="clean server ready")
        result.append(name+"/server_ready")
        command(p,"gamerule doMobSpawning false")
        for label,dimension,y in DIMENSIONS:
            load_chunk(p,log,name,label,dimension,y)
            if create:
                send(p,dimension,f"fill 7 {y-1} 7 11 {y-1} 11 minecraft:stone")
                send(p,dimension,f"fill 7 {y} 7 11 {y+2} 11 minecraft:air")
                chest='minecraft:chest{Items:[{Slot:0b,id:"slavicmyths:ovinnaya_zola",count:7,components:{"minecraft:custom_data":{release_qa:821606}}}]}'
                send(p,dimension,f"setblock 8 {y} 8 "+chest)
                send(p,dimension,f"setblock 9 {y} 8 slavicmyths:kitchen_table")
                if label=="overworld":
                    send(p,dimension,f'summon slavicmyths:domovoy 10 {y} 10 {{NoAI:1b,NoGravity:1b,PersistenceRequired:1b,Tags:["qa_release_resident"]}}')
            expected='Items[{Slot:0b,id:"slavicmyths:ovinnaya_zola",count:7,components:{"minecraft:custom_data":{release_qa:821606}}}]'
            result.append(checked(p,log,name,label+"_item",f"execute if data block 8 {y} 8 "+expected,dimension))
            result.append(checked(p,log,name,label+"_block",f"execute if block 9 {y} 8 slavicmyths:kitchen_table",dimension))
            if label=="overworld":
                result.append(checked(p,log,name,"entity",f"execute positioned 10 {y} 10 if entity @e[type=slavicmyths:domovoy,tag=qa_release_resident,distance=..8]",dimension))
        command(p,"save-all flush")
        command(p,"stop")
        require(p.wait(timeout=120)==0,name+" clean shutdown failed")
        result.append(name+"/shutdown")
        return result,p.pid
    finally:
        cleanup(p)
def main():
    report=json.loads((OUT/"archive.json").read_text())
    require(report["status"]=="PASS","Archive audit required")
    artifact=ROOT/"build/libs"/report["jar"]
    require(sha(artifact)==report["sha256"],"Archive changed after verification")
    RUN.mkdir(parents=True,exist_ok=False)
    version=props()["neo_version"]
    installer=RUN/"installer.jar"
    url=f"https://maven.neoforged.net/releases/net/neoforged/neoforge/{version}/neoforge-{version}-installer.jar"
    with urllib.request.urlopen(url,timeout=120) as a,installer.open("wb") as b:shutil.copyfileobj(a,b)
    with (RUN/"install.log").open("wb") as log:
        subprocess.run(["java","-jar",installer.name,"--installServer"],cwd=RUN,stdout=log,stderr=subprocess.STDOUT,check=True,timeout=900)
    mods=RUN/"mods";mods.mkdir(exist_ok=True)
    deps=list((ROOT/"qa/output/packaged-dependencies").glob("curios-neoforge-*.jar"))
    require(len(deps)==1,"Expected one exported Curios JAR")
    for jar in [artifact,*deps]:shutil.copy2(jar,mods/jar.name)
    require(sorted(p.name for p in mods.iterdir())==sorted([artifact.name,deps[0].name]),"Unexpected installed mod")
    require(sha(mods/artifact.name)==report["sha256"],"Installed JAR differs")
    (RUN/"eula.txt").write_text("eula=true\n")
    (RUN/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nlevel-seed=30001\nlevel-type=minecraft:normal\ngenerate-structures=true\ndifficulty=peaceful\nview-distance=2\nsimulation-distance=2\nmax-tick-time=60000\n")
    (RUN/"user_jvm_args.txt").write_text("-Xmx2304m\n-XX:ActiveProcessorCount=2\n")
    require(not (RUN/"world").exists(),"Existing world not allowed")
    first,pid1=phase("fresh",True)
    world=RUN/"world"
    require(all((world/path).is_file() for path in ["level.dat","region/r.0.0.mca","DIM-1/region/r.0.0.mca","entities/r.0.0.mca"]),"Missing persisted dimension/entity files")
    second,pid2=phase("restart",False)
    require(pid1!=pid2 and len(first)==len(second)==7,"Incomplete runtime checks")
    require(sha(mods/artifact.name)==report["sha256"],"Installed JAR changed")
    result={"status":"PASS","commit":report["commit"],"sha256":report["sha256"],"curios_sha256":sha(mods/deps[0].name),"server_pids":[pid1,pid2],"checks":first+second,"scope":"Audited production JAR, clean installed NeoForge and Curios only, newly generated normal world, native commands and same-save restart in Overworld/Nether. No client FPS, natural structure frequency, full progression or pre-port migration."}
    (OUT/"runtime.json").write_text(json.dumps(result,indent=2)+"\n")
    print("RELEASE_RUNTIME_RECEIPT",json.dumps(result),flush=True)
if __name__=="__main__":
    try:main()
    except BaseException:
        for path in RUN.glob("*.log"):
            print("RELEASE_LOG",path.name,flush=True)
            print("\n".join(path.read_text(errors="replace").splitlines()[-80:]),flush=True)
        raise
