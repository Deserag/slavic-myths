#!/usr/bin/env python3
"""Reverse the scoped tuning extraction and compare exact pre-migration sources."""
from pathlib import Path
import hashlib
import json
import re
root = Path(__file__).resolve().parents[2]
java = root / "src/main/java/org/slavicmyths/winter"
fixture = json.loads((root / "tools/refactoring/fixtures/winter-tuning-baseline.json").read_text(encoding="utf-8"))
constants = fixture.pop("_constants")
actual = dict(re.findall(r"public static final \w+ (\w+) = ([^;]+);", (java / "WinterAbilityTuning.java").read_text(encoding="utf-8")))
assert actual == constants, "legacy tuning values changed"
for name, baseline in fixture.items():
    source = (java / name).read_text(encoding="utf-8")
    for layer in reversed(baseline.get("reverse_layers", [])):
        for offset, new, old in reversed(layer):
            assert source[offset:offset + len(new)] == new, (name, offset)
            source = source[:offset] + old + source[offset + len(new):]
    for old, new in reversed(baseline["replacements"]):
        assert new in source, (name, new)
        source = source.replace(new, old)
    assert hashlib.sha256(source.encode()).hexdigest() == baseline["sha256"], name
print(f"Winter tuning PASS: {len(constants)} exact values; {len(fixture)} source bodies reconstructed")
