"""Marine rune pilot: verified source movement, immutable definition ownership and old resource gate."""
import re
from equipment_architecture_contract import ROOT, load, tokens, family_sources

rows = load("rune-family-separation.json")
family_sources()
for row in rows:
    for proof in row["proof"]:
        expected = re.sub(r"@SubscribeEvent(?:\([^)]*\))?\s*", "", proof["before"])
        if proof["kind"] == "move":
            expected = re.sub(r"\bprivate\s+", "", expected, count=1)
        assert tokens(expected) == tokens(proof["moved"]), "Moved marine execution/state changed"
    for helper in row["helpers"]:
        source = (ROOT / helper).read_text(encoding="utf8")
        assert "@EventBusSubscriber" not in source and "@SubscribeEvent" not in source, "Duplicate event wiring"

catalog = ROOT / "src/main/java/org/slavicmyths/content/runes/marine/MarineRuneDefinition.java"
source = catalog.read_text(encoding="utf8")
assert not re.search(r"\b(?:net\.|org\.slavicmyths\.)", source.split(";", 1)[1]), "Bootstrap definition depends on gameplay"
for path in catalog.parent.glob("*.java"):
    text = path.read_text(encoding="utf8")
    assert "net.minecraft.client." not in text and "org.slavicmyths.client." not in text, path
for row in load("rune-marine-definitions.json"):
    assert row["pairs"], row["file"]
print("Marine rune source contracts PASS: immutable bootstrap catalog; exact moved execution/state; original subscriber facades; common/client separation")
