#!/usr/bin/env python3
"""Read-only whole-branch ownership and consumer inventory for Badlands."""
from pathlib import Path
import re
import subprocess
from collections import defaultdict

ROOT = Path(__file__).resolve().parents[2]
NAMES = (
    "AspidRules", "AspidCombatPose", "BasiliskRules", "BasiliskGeometry",
    "BasiliskPose", "BasiliskNetwork", "BasiliskStone", "BasiliskAntidote",
    "ClayGolemRules", "ClayGolemBurialPlan", "ClayGolemGeometry", "ClayGolemPose",
    "ClayTemporaryBlock", "ClayTemporaryTile", "GoldLizardRules",
    "GriffonBossRules", "GriffonBossPose", "GriffonVulture", "StructureBossSpawn",
    "AspidLairRecords", "BasiliskTempleRecords", "IvanWorkshopRecords",
    "MalachitePopulation", "CopperMistress", "CopperTrialGolem", "CopperTrialVisual",
    "MalachiteGuard",
)
def main():
    pattern = re.compile(r"\b(?:" + "|".join(NAMES) + r")\b")
    paths = subprocess.check_output(["git", "ls-files", "-z"], cwd=ROOT).decode().split("\0")
    rows = defaultdict(list)
    for path in paths:
        if not path.startswith(("src/main/java/", "src/main/resources/", "tools/", "gradle/", ".github/workflows/", "build.gradle")):
            continue
        if not path.endswith((".java", ".py", ".gradle", ".yml", ".yaml", ".sh", ".ps1", ".json", ".toml")):
            continue
        if path == "tools/refactoring/badlands_component_inventory.py":
            continue
        for name in sorted(set(pattern.findall((ROOT / path).read_text(encoding="utf-8", errors="replace")))):
            rows[name].append(path)
    out = ROOT / "build/reports/refactoring/badlands-component-consumers.txt"
    out.parent.mkdir(parents=True, exist_ok=True)
    lines = [name + " : " + " | ".join(rows[name]) for name in NAMES]
    out.write_text("\n".join(lines) + "\n", encoding="utf-8")
    for line in lines:
        print("BADLANDS_COMPONENT", line)
    print("Badlands lexical consumer inventory:", len(NAMES), "symbols,", sum(map(len, rows.values())), "references")

if __name__ == "__main__":
    main()
