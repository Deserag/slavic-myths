#!/usr/bin/env python3
"""Verify the exact distribution archive, not just the source resource tree."""
import hashlib
import json
import pathlib
import struct
import subprocess
import tempfile
import tomllib
import zipfile
from collections import Counter

ROOT=pathlib.Path(__file__).resolve().parents[3]
OUT=ROOT/"qa/output/release-artifact"
QA_PREFIXES=("org/slavicmyths/verify/","org/slavicmyths/hellqa/","org/slavicmyths/hellvisualqa/","org/slavicmyths/perfqa/","org/slavicmyths/recoveryqa/","tools/smoke/","mezz/","top/theillusivec4/")
def require(ok, message):
    if not ok:
        raise ValueError(message)
def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()
def pairs(values):
    result={}
    for k,v in values:
        require(k not in result,"Duplicate JSON key "+k)
        result[k]=v
    return result
def load_json(data):
    return json.loads(data,object_pairs_hook=pairs,parse_constant=lambda v:(_ for _ in ()).throw(ValueError("Nonfinite JSON "+v)))
def safe_path(name):
    return bool(name) and not name.startswith("/") and "\\" not in name and not any(p in ("",".","..") for p in name.rstrip("/").split("/")) and ":" not in name
def props():
    return dict(l.split("=",1) for l in (ROOT/"gradle.properties").read_text().splitlines() if "=" in l and not l.startswith("#"))
def files(root):
    require(root.is_dir(),"Missing build output "+str(root))
    return {p.relative_to(root).as_posix():p for p in root.rglob("*") if p.is_file()}
def inspect(archive, expected, properties):
    with zipfile.ZipFile(archive) as z:
        names=z.namelist()
        require(len(names)==len(set(names)),"Duplicate ZIP entries")
        require(all(safe_path(n) for n in names),"Unsafe ZIP entry")
        members={n for n in names if not n.endswith("/")}
        require(len(members)==len({n.casefold() for n in members}),"Case-insensitive ZIP collision")
        require(z.testzip() is None,"Archive CRC error")
        require(not any(n.startswith(QA_PREFIXES) for n in members),"QA or dependency classes leaked")
        require(not any(n.startswith(("data/slavicmyths_hellqa/","data/slavicmyths_buyan_final/")) for n in members),"QA datapack leaked")
        require(not any(n.endswith((".java",".py",".gradle",".psd",".blend",".bbmodel")) for n in members),"Source or authoring files leaked")
        missing=expected.keys()-members
        require(not missing,"Missing compiled or processed files "+str(sorted(missing)[:20]))
        for name,path in expected.items():
            require(z.read(name)==path.read_bytes(),"Packaged bytes differ "+name)
        actual={n for n in members if n.endswith(".class") or n.startswith(("assets/","data/"))}
        require(actual<=expected.keys(),"Unexpected compiled/resource files "+str(sorted(actual-expected.keys())[:20]))
        classes=sorted(n for n in members if n.endswith(".class"))
        require(bool(classes),"Empty class archive")
        for name in classes:
            data=z.read(name)
            require(data[:4]==b"\xca\xfe\xba\xbe" and len(data)>=8 and struct.unpack(">HH",data[4:8])==(0,65),"Invalid/non-Java21/preview class "+name)
        manifest=z.read("META-INF/MANIFEST.MF").decode("utf-8").replace("\r\n","\n").replace("\n ","")
        require("Implementation-Version: "+properties["mod_version"] in manifest.splitlines(),"Incorrect manifest version")
        raw=z.read("META-INF/neoforge.mods.toml").decode("utf-8")
        require("$"+"{" not in raw,"Unexpanded metadata variable")
        meta=tomllib.loads(raw)
        require(meta.get("modLoader")=="javafml" and meta.get("loaderVersion")=="[4,)","Wrong loader metadata")
        require(len(meta["mods"])==1 and meta["mods"][0]["modId"]=="slavicmyths" and meta["mods"][0]["version"]==properties["mod_version"],"Wrong mod identity/version")
        deps={x["modId"]:x for x in meta["dependencies"]["slavicmyths"]}
        require(len(deps)==len(meta["dependencies"]["slavicmyths"]),"Duplicate dependency")
        expected_deps={"minecraft":("required","["+properties["minecraft_version"]+"]","BOTH"),"neoforge":("required","["+properties["neo_version"]+",21.2)","BOTH"),"curios":("required","[9.5.1,10)","BOTH"),"jei":("optional","[19,20)","CLIENT")}
        for key,want in expected_deps.items():
            d=deps[key]
            require((d["type"],d["versionRange"],d["side"])==want,"Dependency contract changed "+key)
        require({k for k,d in deps.items() if d["type"]=="required"}=={"minecraft","neoforge","curios"},"Unapproved mandatory dependency")
        configs=[x["config"] for x in meta["mixins"]]
        require(bool(configs) and len(configs)==len(set(configs)),"Missing/duplicate mixin configs")
        mixins=0
        for config in configs:
            d=load_json(z.read(config))
            require(d.get("compatibilityLevel")=="JAVA_21","Mixin compatibility "+config)
            for section in ("mixins","client","server"):
                for entry in d.get(section,[]):
                    name=(d["package"]+"."+entry).replace(".","/")+".class"
                    require(name in members,"Missing mixin class "+name)
                    mixins+=1
            if d.get("plugin"):
                require(d["plugin"].replace(".","/")+".class" in members,"Missing mixin plugin "+config)
            if d.get("refmap"):
                require(d["refmap"] in members,"Missing refmap "+config)
        pack=load_json(z.read("pack.mcmeta"))
        require(pack["pack"]["pack_format"]==34,"Wrong Minecraft resource pack format")
        counts=Counter()
        for name in members:
            if name.startswith(("assets/","data/")) and name.endswith(".json"):
                # Duplicate-key semantics remain the responsibility of domain audits.
                json.loads(z.read(name),parse_constant=lambda v:(_ for _ in ()).throw(ValueError("Nonfinite JSON "+v)))
                counts[name.split("/")[0]]+=1
        return {"sha256":sha(archive),"bytes":archive.stat().st_size,"classes":len(classes),"processed_files":len(expected),"assets_json":counts["assets"],"data_json":counts["data"],"mixin_configs":len(configs),"mixin_classes":mixins,"dependencies":expected_deps}
def self_test():
    for name in ("../escape","/absolute","a\\b","a//b","a/../b","C:/root"):
        require(not safe_path(name),"Unsafe path accepted")
    require(safe_path("assets/slavicmyths/models/item/item.json"),"Safe path refused")
    for data in ('{"x":1,"x":2}','{"x":NaN}'):
        try:load_json(data)
        except ValueError:pass
        else:raise AssertionError("Invalid metadata JSON accepted")
    with tempfile.TemporaryDirectory() as temp:
        p=pathlib.Path(temp)/"bad.jar"
        for names in (["../escape"],["A.class","a.class"],["org/slavicmyths/recoveryqa/DiskRecovery.class"],["tools/author.py"]):
            with zipfile.ZipFile(p,"w") as z:
                for n in names:z.writestr(n,b"x")
            try:inspect(p,{}, {})
            except ValueError:pass
            else:raise AssertionError("Invalid archive accepted "+str(names))
    print("RELEASE_ARTIFACT_SELF_TEST PASS")
def main():
    self_test()
    p=props()
    jar=ROOT/"build/libs"/("slavicmyths-"+p["mod_version"]+".jar")
    require(jar.is_file(),"Expected production JAR absent")
    require([j for j in (ROOT/"build/libs").glob("slavicmyths-*.jar") if not j.name.endswith(("-sources.jar","-javadoc.jar"))]==[jar],"Ambiguous JAR")
    resources=files(ROOT/"build/resources/main")
    classes=files(ROOT/"build/classes/java/main")
    require(not resources.keys()&classes.keys(),"Build class/resource collision")
    receipt=inspect(jar,resources|classes,p)
    receipt.update(status="PASS",commit=subprocess.check_output(["git","rev-parse","HEAD"],cwd=ROOT,text=True).strip(),jar=jar.name,scope="Archive byte integrity, class format, metadata, declared mixin presence and packaging isolation; does not execute mixins or assert visual quality.")
    OUT.mkdir(parents=True,exist_ok=True)
    (OUT/"archive.json").write_text(json.dumps(receipt,indent=2)+"\n")
    print("RELEASE_ARTIFACT",json.dumps(receipt))
if __name__=="__main__":
    main()
