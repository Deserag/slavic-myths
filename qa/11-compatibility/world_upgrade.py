#!/usr/bin/env python3
"""Create real save using a pinned earlier build, copy it, then load with candidate JAR."""
import hashlib,json,os,pathlib,re,shutil,signal,subprocess,time,urllib.request

ROOT=pathlib.Path(__file__).resolve().parents[2]
BASELINE="ce58b6766fde3d793febbcf31299008af97706de"
BASE=ROOT/"qa/output/migration-baseline-src"
RUN=ROOT/"qa/output/world-upgrade"

def props(root):
    return dict(line.split("=",1) for line in (root/"gradle.properties").read_text().splitlines() if "=" in line and not line.startswith("#"))

def jar(root):
    files=[p for p in (root/"build/libs").glob("slavicmyths-*.jar") if not p.name.endswith(("-sources.jar","-javadoc.jar"))]
    if len(files)!=1:raise RuntimeError("Ambiguous artifact "+str(files))
    return files[0]

def digest(path):return hashlib.sha256(path.read_bytes()).hexdigest()

def world_manifest(root):
    return {p.relative_to(root).as_posix():digest(p) for p in sorted(root.rglob('*')) if p.is_file() and p.name!='session.lock'}


def wait(proc,log,predicate,seconds=300,label="server receipt"):
    deadline=time.monotonic()+seconds
    while time.monotonic()<deadline:
        text=log.read_text(errors="replace")
        if predicate(text):return text
        if proc.poll() is not None:raise RuntimeError(f"server exited {proc.returncode}: {text[-4000:]}")
        time.sleep(1)
    raise TimeoutError(f"Missing {label} in {log}:\n{log.read_text(errors='replace')[-6000:]}")

def command(proc,text):
    proc.stdin.write((text+"\n").encode());proc.stdin.flush()

def start(phase,world,artifact,curios):
    mods=RUN/"mods"
    for p in mods.glob("slavicmyths-*.jar"):p.unlink()
    shutil.copy2(artifact,mods/artifact.name)
    (RUN/"server.properties").write_text(f"level-name={world}\nserver-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=normal\nview-distance=2\nsimulation-distance=2\n")
    log=RUN/(phase+".log")
    with log.open("wb") as stream:
        proc=subprocess.Popen(["bash","run.sh","nogui"],cwd=RUN,stdin=subprocess.PIPE,stdout=stream,stderr=subprocess.STDOUT,start_new_session=True)
    return proc,log

CHECKS=[
("ITEM_A","execute if data block 8 80 8 Items[{Slot:0b,id:\"slavicmyths:ovinnaya_zola\",count:7,components:{\"minecraft:custom_data\":{qa_migration:123}}}]"),
("ITEM_B","execute if data block 8 80 8 Items[{Slot:1b,id:\"slavicmyths:silver_sword\",count:1}]"),
("BLOCK","execute if block 9 80 8 minecraft:gold_block"),
("ENTITY","execute positioned 10 80 8 if entity @e[type=slavicmyths:academy_magister,tag=qa_migration_entity,distance=..32]")
]

def phase(name,world,artifact,curios,create):
    proc,log=start(name,world,artifact,curios)
    try:
        wait(proc,log,lambda text:"Done (" in text,seconds=600)
        command(proc,"gamerule doMobSpawning false")
        command(proc,"forceload add 8 8")
        loaded_marker="QA_MIGRATION_"+name.upper()+"_CHUNK_LOADED"
        deadline=time.monotonic()+120
        while time.monotonic()<deadline:
            command(proc,"execute if loaded 8 80 8 run say "+loaded_marker)
            if loaded_marker in log.read_text(errors="replace"):break
            if proc.poll() is not None:raise RuntimeError(f"{name} server exited {proc.returncode}")
            time.sleep(2)
        else:raise TimeoutError(f"{name} fixture chunk did not load: {log.read_text(errors='replace')[-4000:]}")
        if create:
            command(proc,"fill 7 79 7 12 79 10 minecraft:stone")
            command(proc,'setblock 8 80 8 minecraft:chest{Items:[{Slot:0b,id:"slavicmyths:ovinnaya_zola",count:7,components:{"minecraft:custom_data":{qa_migration:123}}},{Slot:1b,id:"slavicmyths:silver_sword",count:1}]}')
            command(proc,"setblock 9 80 8 minecraft:gold_block")
            command(proc,'summon slavicmyths:academy_magister 10 80 8 {NoAI:1b,PersistenceRequired:1b,Tags:["qa_migration_entity"]}')
        for label,check in CHECKS:
            marker="QA_MIGRATION_"+name.upper()+"_"+label
            command(proc,check+" run say "+marker)
            wait(proc,log,lambda text:marker in text,seconds=90,label=f'{name} {label}: {check}')
            print('QA_MIGRATION_CHECK',name,label,flush=True)
        command(proc,"save-all flush")
        command(proc,"stop")
        if proc.wait(timeout=120)!=0:raise RuntimeError(name+" shutdown failed")
    finally:
        if proc.poll() is None:
            os.killpg(proc.pid,signal.SIGTERM)
            try:proc.wait(timeout=20)
            except subprocess.TimeoutExpired:os.killpg(proc.pid,signal.SIGKILL);proc.wait()

def main():
    if subprocess.check_output(["git","rev-parse","HEAD"],cwd=BASE,text=True).strip()!=BASELINE:raise RuntimeError("Unexpected baseline")
    for key in ("minecraft_version","neo_version","curios_version"):
        if props(BASE)[key]!=props(ROOT)[key]:raise RuntimeError("Baseline needs separate dependency runtime: "+key)
    old,current=jar(BASE),jar(ROOT)
    if digest(old)==digest(current):raise RuntimeError("Baseline and candidate artifacts identical")
    RUN.mkdir(parents=True,exist_ok=False)
    version=props(ROOT)["neo_version"];installer=RUN/"installer.jar"
    url=f"https://maven.neoforged.net/releases/net/neoforged/neoforge/{version}/neoforge-{version}-installer.jar"
    with urllib.request.urlopen(url,timeout=120) as a,installer.open("wb") as b:shutil.copyfileobj(a,b)
    with (RUN/"install.log").open("wb") as log:subprocess.run(["java","-jar",installer.name,"--installServer"],cwd=RUN,stdout=log,stderr=subprocess.STDOUT,check=True,timeout=900)
    (RUN/"mods").mkdir();deps=list((ROOT/"qa/output/packaged-dependencies").glob("curios-neoforge-*.jar"))
    if len(deps)!=1:raise RuntimeError("Missing Curios")
    shutil.copy2(deps[0],RUN/"mods"/deps[0].name)
    (RUN/"eula.txt").write_text("eula=true\n");(RUN/"user_jvm_args.txt").write_text("-Xmx2304m\n-XX:ActiveProcessorCount=2\n")
    phase("old","world-old",old,deps[0],True)
    old_world=RUN/"world-old";original=digest(old_world/"level.dat");original_files=world_manifest(old_world)
    shutil.copytree(old_world,RUN/"world-current",ignore=shutil.ignore_patterns("session.lock"))
    if world_manifest(RUN/"world-current")!=original_files:raise RuntimeError("Copy differs from original world before migration")
    phase("new","world-current",current,deps[0],False)
    if world_manifest(old_world)!=original_files:raise RuntimeError("Original save modified")
    (RUN/"original-world-manifest.json").write_text(json.dumps(original_files,indent=2)+"\n")
    receipt={"status":"PASS","baseline":BASELINE,"candidate":subprocess.check_output(["git","rev-parse","HEAD"],cwd=ROOT,text=True).strip(),"old_jar_sha256":digest(old),"new_jar_sha256":digest(current),"checks":[x[0] for x in CHECKS],"original_level_dat_sha256":original,"original_world_files":len(original_files),"scope":"World generated by actual earlier repository build on same Minecraft/NeoForge, copied and loaded by candidate; chest, mod items and custom data, block and native entity. Not pre-port historical player world or all mod state."}
    (RUN/"result.json").write_text(json.dumps(receipt,indent=2)+"\n")
    print("WORLD_UPGRADE_RECEIPT",json.dumps(receipt),flush=True)

if __name__=="__main__":main()
