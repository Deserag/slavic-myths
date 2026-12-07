#!/usr/bin/env python3
"""Native sync owner/slot/default preservation and common-side dependency check."""
from pathlib import Path
import re
import subprocess
from architecture_inventory import mask

ROOT = Path(__file__).resolve().parents[2]
DIR = "src/main/java/org/slavicmyths/entity/boss/desert/"
BASELINE = "55d1969b7a02433d0f9da81268838f7fec117add"
NAMES = ("AntEntity", "AntQueenEntity", "AntMinionEntity", "HalaEntity", "IndrikEntity",
         "LamyaEntity", "SandKingEntity", "StormIdolEntity")

def signature(source):
    return [line.strip() for line in source.splitlines()
            if "SynchedEntityData.defineId(" in line or "void defineSynchedData(" in line]

def main():
    owners = 0
    slots = 0
    for name in NAMES:
        path = DIR + name + ".java"
        old = subprocess.check_output(["git", "show", BASELINE + ":" + path], cwd=ROOT, text=True, encoding="utf-8")
        new = (ROOT / path).read_text(encoding="utf-8")
        assert signature(old) == signature(new), name
        declared = new.count("SynchedEntityData.defineId(")
        if declared:
            owners += 1
            slots += declared
        assert "CustomPacketPayload" not in mask(new) and "PacketDistributor" not in mask(new), name
    for path in (ROOT / DIR).rglob("*.java"):
        source = mask(path.read_text(encoding="utf-8"))
        assert not re.search(r"\b(?:net\.minecraft\.client|org\.slavicmyths\.client)(?:\.|\b)", source), path
    assert owners == 6 and slots == 21, (owners, slots)
    print("PASS desert sync: six native owner classes, 21 exact accessor definitions, no direct common-to-client reference")
    print("This is source evidence only, not dedicated-server or packet runtime verification.")

if __name__ == "__main__":
    main()
