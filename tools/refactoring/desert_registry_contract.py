#!/usr/bin/env python3
"""Desert entity registry ownership and sound source parity. Never starts Minecraft."""
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BASELINE = "621279ddda06d7c84104f19dcbb51271c7122888"
JAVA = "src/main/java/org/slavicmyths/"
NAMES = ("Ant", "Hala", "Indrik", "Lamya", "SandKing", "StormIdol")
REGISTRY = JAVA + "entity/registry/DesertEntityRegistry.java"
REGISTRY_IMPORT = "import org.slavicmyths.entity.registry.DesertEntityRegistry;"
FIELD = re.compile(r"^ public static final DeferredHolder<EntityType<\?>,EntityType<\w+>> (\w+)=ModEntities\.ENTITIES\.register\([^\n]+$", re.M)
ATTRIBUTES = re.compile(r"^ private static void attributes\(EntityAttributeCreationEvent e\)\{[^\n]+\}$", re.M)
SOUND_PKG = "org.slavicmyths.entity.boss.desert.sound"

def original(path):
    return subprocess.check_output(["git", "show", BASELINE + ":" + path], cwd=ROOT, text=True, encoding="utf-8")

def restore_content(path, source):
    name = Path(path).stem.removesuffix("Content")
    if name not in NAMES or path != JAVA + "desert/" + name + "Content.java":
        return source
    old = original(path)
    for field in FIELD.finditer(old):
        alias = field[0].split("=", 1)[0] + "=DesertEntityRegistry." + name + "." + field[1] + ";"
        assert source.count(alias) == 1, (name, alias)
        source = source.replace(alias, field[0], 1)
    attr = ATTRIBUTES.search(old)
    assert attr, name
    delegate = " private static void attributes(EntityAttributeCreationEvent e){DesertEntityRegistry." + name + ".attributes(e);}"
    assert source.count(delegate) == 1, name
    return source.replace(delegate, attr[0], 1)

def verify():
    registry = (ROOT / REGISTRY).read_text(encoding="utf-8")
    fields_total = 0
    for name in NAMES:
        path = JAVA + "desert/" + name + "Content.java"
        old = original(path)
        current = (ROOT / path).read_text(encoding="utf-8")
        restored = restore_content(path, current).replace("\n\n" + REGISTRY_IMPORT, "", 1)
        if name == "SandKing":
            added = "\nimport org.slavicmyths.entity.boss.desert.encounter.SandKingQuicksand;"
            assert restored.count(added) == 1
            restored = restored.replace(added, "", 1)
        assert restored == old, name
        start = registry.index("    public static final class " + name + " {")
        end = registry.index("        private " + name + "() {}", start)
        group = registry[start:end]
        fields = list(FIELD.finditer(old))
        assert len(fields) == (3 if name == "Ant" else 1), name
        for field in fields:
            assert group.count(field[0].strip()) == 1, (name, field[1])
        assert group.count("ModEntities.ENTITIES.register(") == len(fields), name
        positions = [group.index(field[0].strip()) for field in fields]
        assert positions == sorted(positions), name
        assert ATTRIBUTES.search(old)[0].strip().replace("private static", "public static") in group, name
        fields_total += len(fields)
    assert registry.count("ModEntities.ENTITIES.register(") == fields_total == 8
    assert "ModItems" not in registry and "static {" not in registry
    for name in NAMES:
        if name == "Indrik":
            continue
        name += "Sounds"
        path = JAVA + "desert/" + name + ".java"
        old = original(path)
        canonical = ROOT / (JAVA + "entity/boss/desert/sound/" + name + ".java")
        assert canonical.read_text(encoding="utf-8") == old.replace("package org.slavicmyths.desert;", "package " + SOUND_PKG + ";", 1), name
        facade = (ROOT / path).read_text(encoding="utf-8")
        assert "ModSounds" not in facade and ".register(" not in facade, name
        for field in re.findall(r'\b([A-Z][A-Z_]+)=sound\("[^"]+"\)', old):
            assert f"{field} = {SOUND_PKG}.{name}.{field};" in facade, (name, field)
        if "public static SoundEvent get(String key)" in old:
            assert f"return {SOUND_PKG}.{name}.get(key);" in facade, name
        assert f"{SOUND_PKG}.{name}.init();" in facade, name
    print("PASS desert entity-only registry: 8 exact factories, six attribute callbacks, unchanged legacy item/bootstrap source")
    print("PASS desert sound source parity: five canonical classes")

def inventory():
    names = ("AntGeometry", "HalaGeometry", "IndrikGeometry", "LamyaGeometry", "SandKingGeometry",
             "AntSounds", "HalaSounds", "LamyaSounds", "SandKingSounds", "StormIdolSounds",
             "SandKingDamage", "SandKingQuicksand", "SolarBurnEffect", "LamyaDroughtEffect",
             "AntContent", "HalaContent", "IndrikContent", "LamyaContent", "SandKingContent", "StormIdolContent")
    pattern = re.compile(r"\b(?:" + "|".join(names) + r")\b")
    paths = subprocess.check_output(["git", "ls-files"], cwd=ROOT, text=True, encoding="utf-8").splitlines()
    rows = []
    for path in paths:
        if not path.startswith(("src/main/java/", "tools/", "gradle/", ".github/workflows/")) or path == "tools/refactoring/desert_registry_contract.py":
            continue
        if not path.endswith((".java", ".py", ".gradle", ".yml", ".yaml", ".sh", ".ps1")):
            continue
        matches = sorted(set(pattern.findall((ROOT / path).read_text(encoding="utf-8", errors="replace"))))
        if matches:
            rows.append(path + " : " + ", ".join(matches))
    out = ROOT / "build/reports/refactoring/desert-component-consumers.txt"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text("\n".join(rows) + "\n", encoding="utf-8")
    for row in rows:
        print("DESERT_COMPONENT_CONSUMER", row)

if __name__ == "__main__":
    verify()
    inventory()
