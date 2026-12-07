#!/usr/bin/env python3
"""Gorynych native owner/serializer/default allocation and common-side dependencies."""
from pathlib import Path
import re
import subprocess
from architecture_inventory import mask
from badlands_sync_contract import signature
ROOT=Path(__file__).resolve().parents[2]
DIR="src/main/java/org/slavicmyths/entity/boss/serpent/gorynych/"
BASELINE="4f4fce21617bc02425a4efb2637755da037e5e60"
NAMES=("Gorynych","GorynychHead","BreathCloud","BreathShot")
def main():
    sites=owners=0
    for name in NAMES:
        path=DIR+name+".java"
        old=subprocess.check_output(["git","show",BASELINE+":"+path],cwd=ROOT,text=True,encoding="utf-8")
        new=(ROOT/path).read_text(encoding="utf-8")
        assert signature(old)==signature(new),name
        count=new.count("SynchedEntityData.defineId(")
        sites+=count
        owners+=bool(count)
        assert "CustomPacketPayload" not in mask(new) and "PacketDistributor" not in mask(new),name
    for path in (ROOT/DIR).rglob("*.java"):
        source=mask(path.read_text(encoding="utf-8"))
        assert not re.search(r"\b(?:net\.minecraft\.client|org\.slavicmyths\.client)(?:\.|\b)",source),path
    assert owners==3 and sites==12,(owners,sites)
    print("PASS Gorynych three native sync owners, twelve unchanged allocation sites, exact defaults and common-side dependencies; runtime NOT_RUN")
if __name__=="__main__":main()
