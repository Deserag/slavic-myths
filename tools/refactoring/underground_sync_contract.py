#!/usr/bin/env python3
"""Preserve original native sync allocation and common-side dependencies."""
from pathlib import Path
import re
import subprocess
from architecture_inventory import mask
from badlands_sync_contract import signature
ROOT=Path(__file__).resolve().parents[2]
DIR="src/main/java/org/slavicmyths/entity/boss/underground/"
BASELINE="fc2135c111773672d7150b2c20da716bf3976a2b"
NAMES=("EncounterMob","RoomBoss","Kladovik","Podzemnik","LargePodzemnik","StoneSpike","ThrownStone")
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
    assert (owners,sites)==(2,4),(owners,sites)
    print("PASS underground: two native owners, four unchanged sync slots and defaults; runtime NOT_RUN")
if __name__=="__main__":main()
