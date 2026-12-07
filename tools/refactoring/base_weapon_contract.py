"""Prove the two item bootstrap facades preserve the combined architecture baseline."""
from pathlib import Path
import hashlib
import json

ROOT=Path(__file__).resolve().parents[2]


def reverse_base_weapon(rel, text):
    rows=json.loads((ROOT/"tools/refactoring/fixtures/base-weapon-integration.json").read_text(encoding="utf-8"))
    for row in rows:
        if row["file"]!=rel: continue
        for new,old in reversed(row["pairs"]):
            if text.count(new)!=1: raise AssertionError("Base bootstrap delegation changed: "+rel)
            text=text.replace(new,old)
        if hashlib.sha256(text.encode()).hexdigest()!=row["baseline_sha256"]:
            raise AssertionError("Unrelated bootstrap source changed: "+rel)
    return text


if __name__=="__main__":
    for rel in ("src/main/java/org/slavicmyths/registry/ModItems.java",
                "src/main/java/org/slavicmyths/content/weapons/WeaponCatalog.java"):
        reverse_base_weapon(rel,(ROOT/rel).read_text(encoding="utf-8"))
    for name in ("BaseWeaponSpec", "BaseFlailSpec", "FieldBowSpec"):
        spec=(ROOT/f"src/main/java/org/slavicmyths/content/weapons/base/{name}.java").read_text(encoding="utf-8")
        if "net.minecraft" in spec or "net.neoforged" in spec: raise AssertionError("Native dependency in immutable spec: "+name)
    print("Base weapon bootstrap PASS: combined source reconstruction, three pure profiles")
