#!/usr/bin/env python3
"""Preserve native owner/serializer/default allocation and common-side dependencies."""
from pathlib import Path
import re
import subprocess
from architecture_inventory import mask

ROOT = Path(__file__).resolve().parents[2]
JAVA = "src/main/java/org/slavicmyths/"
DIR = JAVA + "entity/boss/badlands/"
BASELINE = "f831d39f1e683498e0aea9aa1f4bd1eada78cbba"
NAMES = ("Aspid", "Basilisk", "BasiliskGuard", "ClayGolem", "ClayGolemMinion",
         "GoldLizard", "GriffonBoss", "GriffonVulture", "kingdom/CopperMistress",
         "kingdom/CopperTrialGolem", "kingdom/CopperTrialVisual", "kingdom/MalachiteGuard")

def signature(source):
    stripped = mask(source)
    slots = [line.strip() for line in source.splitlines() if "SynchedEntityData.defineId(" in line]
    defaults = []
    for match in re.finditer(r"\bvoid\s+defineSynchedData\s*\(", stripped):
        start = match.start()
        brace = stripped.index("{", match.end())
        depth, end = 1, brace + 1
        while depth and end < len(stripped):
            depth += (stripped[end] == "{") - (stripped[end] == "}")
            end += 1
        assert depth == 0
        defaults.append(source[start:end])
    return slots, defaults

def main():
    owners, sites = 0, 0
    for name in NAMES:
        path = DIR + name + ".java"
        previous = JAVA + "badlands/GriffonVulture.java" if name == "GriffonVulture" else path
        old = subprocess.check_output(["git", "show", BASELINE + ":" + previous], cwd=ROOT, text=True, encoding="utf-8")
        new = (ROOT / path).read_text(encoding="utf-8")
        assert signature(old) == signature(new), name
        declared = new.count("SynchedEntityData.defineId(")
        if declared:
            owners += 1
            sites += declared
        assert "CustomPacketPayload" not in mask(new) and "PacketDistributor" not in mask(new), name
    for path in (ROOT / DIR).rglob("*.java"):
        source = mask(path.read_text(encoding="utf-8"))
        assert not re.search(r"\b(?:net\.minecraft\.client|org\.slavicmyths\.client)(?:\.|\b)", source), path
    assert owners == 8 and sites == 50, (owners, sites)
    network = (ROOT / (DIR + "network/BasiliskNetwork.java")).read_text(encoding="utf-8")
    assert '"basilisk_rescue"' in network and 'e.registrar("1").playToServer(Rescue.TYPE,Rescue.CODEC' in network
    print("PASS Badlands sync: eight native owners, 50 unchanged defineId call sites, exact defaults and no direct common-to-client reference")
    print("Call-site count is not runtime slot count: some declarations allocate arrays in loops. Runtime networking NOT_RUN.")

if __name__ == "__main__":
    main()
