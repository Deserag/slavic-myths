#!/usr/bin/env python3
"""Check exact old/new source contracts and compile offline baseline geometry separately."""
import argparse
from pathlib import Path
import re
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[2]
JAVA = "src/main/java/org/slavicmyths/dungeon/"
BASE = "174c21b1479cd77dd0b055eb90c58b9eaba863ea"


def read(name):
    return (ROOT / (JAVA + name)).read_text(encoding="utf-8")


def baseline(name):
    return subprocess.check_output(["git", "show", BASE + ":" + JAVA + name],
                                   cwd=ROOT, text=True, encoding="utf-8")


def norm(s):
    return re.sub(r"\s+", "", s)


def static_contract():
    old = baseline("DungeonBuild.java")
    current = read("DungeonBuild.java")
    start = old.index("    private record Palette(")
    end = old.index("    private static final Map<ServerLevel,Job>")
    old_palette = old[start:end]
    assert norm(old_palette.replace("private record Palette", "record Palette").replace("private static Palette palette(", "static Palette palette(")) in norm(read("DungeonPalettes.java"))
    start = old.index("    private record Layer(")
    end = old.index("    static BoundingBox bounds(")
    old_layers = old[start:end]
    assert norm(old_layers.replace("private record Layer", "record Layer").replace("private static List<Layer> layers(", "static List<Layer> layers(")) in norm(read("DungeonLayers.java"))
    restored = current.replace("import org.slavicmyths.dungeon.DungeonLayers.Layer;", "").replace("import org.slavicmyths.dungeon.DungeonPalettes.Palette;", "")
    restored = restored.replace("DungeonLayers.layers(", "layers(").replace("DungeonPalettes.palette(", "palette(")
    restored = re.sub(r"\b((?:l|layer)\.(?:box|pass|legacy)|materials\.(?:wall|floor|trim|column|stairs|cracked|accent|mosaic))\(\)", r"\1", restored)
    restored = restored.replace("layers.getFirst().box()", "layers.getFirst().box").replace("layers.get(index).box()", "layers.get(index).box")
    assert norm(restored) == norm(old.replace(old_palette, "").replace(old_layers, "")), "Builder executable source drift"
    persistence = read("DungeonPlanPersistence.java")
    keys = {"TrialRegion": "String", "Seed": "Long", "Floors": "Int", "PlanVersion": "Int", "BadlandsRoster": "Boolean"}
    assert dict((key, typ) for typ, key in re.findall(r'tag\.put(\w+)\("([^"]+)"', persistence)) == keys
    assert 'tag.contains("PlanVersion") ? tag.getInt("PlanVersion") : 1' in persistence
    assert 'tag.contains("TrialRegion") ? tag.getString("TrialRegion")' in persistence
    assert 'tag.getBoolean("BadlandsRoster") ? "badlands" : "desert"' in persistence
    for name in ("DungeonPiece.java", "DungeonRecords.java"):
        before, after = baseline(name), read(name)
        assert "DungeonPlanPersistence.read(" in after and "DungeonPlanPersistence.write(" in after
        old_fields = set(re.findall(r'\.put(\w*)\("([^"]+)"', before))
        new_fields = set(re.findall(r'\.put(\w*)\("([^"]+)"', after))
        assert old_fields - new_fields == {(typ, key) for key, typ in keys.items()}, name
        assert not new_fields - old_fields, name
    # Preserve the original baseline, allowing only the individually verified entity FQN moves.
    relocations = {
        "TrialGearLoot.java": {
            "org.slavicmyths.entity.boss.shared.BossBarPalette": "org.slavicmyths.entity.boss.shared.BossBarPalette",
        },
        "DungeonGuardians.java": {
            "org.slavicmyths.entity.boss.underground.EncounterMob": "org.slavicmyths.entity.boss.underground.EncounterMob",
            "org.slavicmyths.entity.boss.desert.IndrikEntity": "org.slavicmyths.entity.boss.desert.IndrikEntity",
            "org.slavicmyths.entity.boss.desert.StormIdolEntity": "org.slavicmyths.entity.boss.desert.StormIdolEntity",
            "org.slavicmyths.entity.boss.desert.AntMinionEntity": "org.slavicmyths.entity.boss.desert.AntMinionEntity",
        },
    }
    for name in ("TrialCaskets.java", "TrialGearLoot.java", "TrialKeys.java", "TrialRegionalLoot.java", "TrialRewardRules.java", "DungeonGuardians.java", "DungeonCommands.java"):
        expected = baseline(name)
        for old, new in relocations.get(name, {}).items():
            assert old in expected, (name, old)
            expected = expected.replace(old, new)
        assert read(name) == expected, name
    print("PASS dungeon palette/layer/builder source parity; NBT field/type/default contracts; reward and guardian code unchanged")


def run(*args, capture=False):
    return subprocess.run(args, cwd=ROOT, check=True, text=True, stdout=subprocess.PIPE if capture else None).stdout


def offline():
    with tempfile.TemporaryDirectory() as work:
        work = Path(work)
        oldsrc = work / "baseline"
        oldsrc.mkdir()
        (oldsrc / "DungeonPlan.java").write_text(baseline("DungeonPlan.java"), encoding="utf-8")
        oldbuild = baseline("DungeonBuild.java")
        layer_code = oldbuild[oldbuild.index("    private record Layer("):oldbuild.index("    static BoundingBox bounds(")]
        (oldsrc / "DungeonLayers.java").write_text(
            "package org.slavicmyths.dungeon;\nimport java.util.*;\nfinal class DungeonLayers {\n" +
            layer_code.replace("private record Layer", "record Layer").replace("private static List<Layer> layers(", "static List<Layer> layers(") + "\n}\n",
            encoding="utf-8")
        test = str(ROOT / "tools/refactoring/DungeonPlanParity.java")
        oldbin, newbin = work / "oldbin", work / "newbin"
        oldbin.mkdir()
        newbin.mkdir()
        run("javac", "--release", "21", "-d", str(oldbin), str(oldsrc / "DungeonPlan.java"), str(oldsrc / "DungeonLayers.java"), test)
        current_sources = [str(ROOT / (JAVA + name)) for name in ("DungeonPlan.java", "DungeonRegion.java", "DungeonLayers.java", "DungeonTerrainPolicy.java")]
        run("javac", "--release", "21", "-d", str(newbin), *current_sources, test,
            str(ROOT / "tools/refactoring/DungeonTerrainOffline.java"),
            str(ROOT / "tools/dungeon-plan-tests/org/slavicmyths/dungeon/DungeonPlanSmoke.java"))
        entry = "org.slavicmyths.dungeon.DungeonPlanParity"
        a = run("java", "-Xmx512m", "-cp", str(oldbin), entry, capture=True).strip()
        b = run("java", "-Xmx512m", "-cp", str(newbin), entry, capture=True).strip()
        assert a == b, (a, b)
        print("PASS baseline geometry/encounter/layer digest:", b)
        run("java", "-Xmx512m", "-cp", str(newbin), "org.slavicmyths.dungeon.DungeonTerrainOffline")
        run("java", "-Xmx512m", "-cp", str(newbin), "org.slavicmyths.dungeon.DungeonPlanSmoke")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--offline", action="store_true")
    args = parser.parse_args()
    static_contract()
    if args.offline:
        offline()
