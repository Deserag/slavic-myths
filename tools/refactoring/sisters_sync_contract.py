#!/usr/bin/env python3
"""Preserve native owner/serializer/default allocation and common-side dependencies."""
from pathlib import Path
import re
import subprocess
from architecture_inventory import mask
from badlands_sync_contract import signature

ROOT=Path(__file__).resolve().parents[2]
DIR="src/main/java/org/slavicmyths/entity/boss/sisters/"
BASELINE="aa0135bc5193a219ac15dfef5ce08a0f7177deae"
NAMES=("AgneyaBoss","GluheyaBoss","LedeyaBoss","LomeyaBoss","NeveyaBoss","SisterBoss","ViyBoss","ViyServant","FeverSpirit","BoneBarrier","NeveyaBolt","SisterBolt","SistersZone")
def main():
    owners=sites=0
    for name in NAMES:
        path=DIR+name+".java"
        old=subprocess.check_output(["git","show",BASELINE+":"+path],cwd=ROOT,text=True,encoding="utf-8")
        new=(ROOT/path).read_text(encoding="utf-8")
        assert signature(old)==signature(new),name
        count=new.count("SynchedEntityData.defineId(")
        owners+=bool(count)
        sites+=count
        assert "CustomPacketPayload" not in mask(new) and "PacketDistributor" not in mask(new),name
    for path in (ROOT/DIR).rglob("*.java"):
        source=mask(path.read_text(encoding="utf-8"))
        assert not re.search(r"\b(?:net\.minecraft\.client|org\.slavicmyths\.client)(?:\.|\b)",source),path
    assert (owners,sites)==(7,23),(owners,sites)
    print("PASS sisters and Viy: seven native sync owners, 23 unchanged allocation sites, exact defaults and common-side dependencies; runtime NOT_RUN")
if __name__=="__main__":main()
