#!/usr/bin/env python3
"""Verify the desert family rule relocation and non-owning compatibility APIs."""
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BASELINE = "2a628ece13c9952635231b07fa25216c6e217ca9"
JAVA = "src/main/java/org/slavicmyths/"
OLD_PKG = "org.slavicmyths.desert"
NEW_PKG = "org.slavicmyths.entity.boss.desert.rules"
OLD_DIR = JAVA + "desert/"
NEW_DIR = JAVA + "entity/boss/desert/rules/"
NAMES = ("AntRules", "HalaRules", "IndrikRules", "LamyaRules", "SandKingRules", "StormIdolRules")

def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT, text=True, encoding="utf-8")

def facade(name, source):
    prefix = NEW_PKG + "." + name
    fields = []
    for field in re.finditer(r"^\s*public static final ([\w]+(?:\[\])?) ([^\n;]+);", source, re.M):
        for item in re.finditer(r"(?:^|,)\s*(\w+)\s*=", field[2]):
            fields.append(f"    public static final {field[1]} {item[1]} = {prefix}.{item[1]};")
    methods = []
    for method in re.finditer(r"^\s*public static (?!final\b)(\w+) (\w+)\(([^)]*)\)\s*\{", source, re.M):
        params = [p.strip() for p in method[3].split(",")] if method[3].strip() else []
        args = ", ".join(p.split()[-1] for p in params)
        methods.append(f"    public static {method[1]} {method[2]}({', '.join(params)}) {{\n"
                       f"        return {prefix}.{method[2]}({args});\n    }}")
    assert fields and methods, name
    extra_import = "import net.minecraft.world.phys.Vec3;\n\n" if name == "StormIdolRules" else ""
    return (f"package {OLD_PKG};\n\n{extra_import}"
            "/** Compatibility facade; authoritative rules are in entity/boss/desert/rules. */\n"
            f"public final class {name} {{\n    private {name}() {{}}\n\n"
            + "\n".join(fields) + "\n\n" + "\n\n".join(methods) + "\n}\n")

def main():
    for name in NAMES:
        old_path, new_path = OLD_DIR + name + ".java", NEW_DIR + name + ".java"
        original = git("show", BASELINE + ":" + old_path)
        current = (ROOT / new_path).read_text(encoding="utf-8")
        assert current == original.replace("package " + OLD_PKG + ";", "package " + NEW_PKG + ";", 1), name
        assert (ROOT / old_path).read_text(encoding="utf-8") == facade(name, original), name
        print("PASS exact desert rules relocation and API aliases:", name)
    # List remaining consumers by path on this branch for the next migration.
    # These are lexical candidates, not an instruction to edit equipment owners.
    output = ROOT / "build/reports/refactoring/desert-rules-consumers.txt"
    output.parent.mkdir(parents=True, exist_ok=True)
    pattern = re.compile(r"\b(?:" + "|".join(NAMES) + r")\b")
    rows = []
    for path in git("ls-files").splitlines():
        if not path.startswith(("src/main/java/", "tools/", "gradle/", ".github/workflows/")):
            continue
        if not path.endswith((".java", ".py", ".gradle", ".yml", ".yaml", ".sh", ".ps1")):
            continue
        if path.startswith(NEW_DIR) or path in {OLD_DIR + n + ".java" for n in NAMES}:
            continue
        if path == "tools/refactoring/desert_rules_contract.py":
            continue
        content = (ROOT / path).read_text(encoding="utf-8", errors="replace")
        found = sorted(set(pattern.findall(content)))
        if found:
            rows.append(path + " : " + ", ".join(found))
    output.write_text("\n".join(rows) + "\n", encoding="utf-8")
    print("Desert rule consumer candidates:", len(rows))
    for row in rows:
        print("DESERT_RULE_CONSUMER", row)

if __name__ == "__main__":
    main()
