#!/usr/bin/env python3
"""Poloz native sync allocation and common-side dependency boundary."""
from pathlib import Path
import re
import subprocess
from architecture_inventory import mask
from badlands_sync_contract import signature
ROOT=Path(__file__).resolve().parents[2]
DIR="src/main/java/org/slavicmyths/entity/boss/serpent/poloz/"
BASELINE="537b28ba43e2f47151fbe7e837f363a3c9734d49"
NAMES=("GreatPoloz","PolozPart","PolozGlob","PolozStoneSpike")
def main():
    count=0
    for name in NAMES:
        path=DIR+name+".java"
        old=subprocess.check_output(["git","show",BASELINE+":"+path],cwd=ROOT,text=True,encoding="utf-8")
        new=(ROOT/path).read_text(encoding="utf-8")
        assert signature(old)==signature(new),name
        count+=new.count("SynchedEntityData.defineId(")
        assert "CustomPacketPayload" not in mask(new) and "PacketDistributor" not in mask(new),name
    for path in (ROOT/DIR).rglob("*.java"):
        source=mask(path.read_text(encoding="utf-8"))
        assert not re.search(r"\b(?:net\.minecraft\.client|org\.slavicmyths\.client)(?:\.|\b)",source),path
    assert count==5,count
    print("PASS Poloz: one native sync owner, five unchanged allocation sites, exact defaults, common-side dependency boundary; runtime NOT_RUN")
if __name__=="__main__":main()
