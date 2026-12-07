"""Rune architecture: verified source movement, immutable definition ownership and old resource gate."""
import re
from equipment_architecture_contract import ROOT, load, tokens, family_sources

rows = load("rune-family-separation.json")
family_sources()
for row in rows:
    for proof in row["proof"]:
        if proof["kind"] == "state_key_alias":
            assert proof["before"]=='KEY="RareRunes"' and proof["after"]=="KEY=RareRuneView.STATE_KEY"
            continue
        if proof["kind"] == "value_move":
            assert tokens(proof["before"]) == tokens(proof["moved"])
            assert tokens(proof["method"].split("{",1)[1]) == tokens(proof["before"]+" return "+proof["returns"]+";}")
            continue
        if proof["kind"] == "query_rewire":
            routes={"RuneRuntime.projectileBonus":"RuneItemQueries.projectileBonus","RuneRuntime.equippedTooltip":"RuneEquipmentPresentation.equippedTooltip","RareRuneRuntime.KEY":"RareRuneView.STATE_KEY","RareRuneRuntime.tier":"RareRuneView.tier"}
            assert routes[proof["before"]]==proof["after"]
            continue
        if proof["kind"] == "statement_move":
            assert tokens(proof["before"]) == tokens(proof["moved"])
            continue
        if proof["kind"] == "package_access":
            assert tokens(proof["before"].replace("private ", "", 1)) == tokens(proof["after"])
            continue
        expected = re.sub(r"@SubscribeEvent(?:\([^)]*\))?\s*", "", proof["before"])
        if proof["kind"] == "move":
            expected = re.sub(r"\bprivate\s+", "", expected, count=1)
        if proof["kind"] == "adapt_move":
            actual = proof["moved"].split("{", 1)[1]
            for new, old in reversed(proof["adapt_pairs"]):
                actual = re.sub(re.escape(new)+r"\b", lambda match: old, actual) if new.startswith("RuneIds.") else actual.replace(new, old)
            assert tokens(expected.split("{", 1)[1]) == tokens(actual), "Adapted rune policy changed"
        else:
            assert tokens(expected) == tokens(proof["moved"]), "Moved rune execution/state changed"
    for helper in row["helpers"]:
        source = (ROOT / helper).read_text(encoding="utf8")
        assert "@EventBusSubscriber" not in source and "@SubscribeEvent" not in source, "Duplicate event wiring"

catalog = ROOT / "src/main/java/org/slavicmyths/content/runes/marine/MarineRuneDefinition.java"
source = catalog.read_text(encoding="utf8")
assert not re.search(r"\b(?:net\.|org\.slavicmyths\.)", source.split(";", 1)[1].replace("org.slavicmyths.content.runes.RuneIds", "RuneIds")), "Bootstrap definition depends on gameplay"
for path in catalog.parent.glob("*.java"):
    text = path.read_text(encoding="utf8")
    assert "net.minecraft.client." not in text and "org.slavicmyths.client." not in text, path
for row in load("rune-marine-definitions.json"):
    assert row["pairs"], row["file"]
print("Rune source contracts PASS:",len(rows),"verified boundaries; exact moved execution/state/presentation, original subscriber facades and common/client separation")

for rel in ["RuneIds","RuneKey","RuneFamilyDefinitions","LegacyRuneDefinitions","RuneIdentityRules",
            "RuneSocketRules","TrialRuneDefinitions","RuneFoundationDefinitions","industry/MiningRuneDefinitions",
            "netherboss/NetherRuneDefinitions","tools/ToolRuneIdentityRules"]:
    source=(ROOT/("src/main/java/org/slavicmyths/content/runes/"+rel+".java")).read_text(encoding="utf8")
    assert not re.search(r"\b(?:net\.minecraft|net\.neoforged)\.",source),rel+" bootstrap/rule definition depends on loader/world"
for path in (ROOT/"src/main/java/org/slavicmyths/content/runes").rglob("*.java"):
    source=path.read_text(encoding="utf8")
    assert "net.minecraft.client." not in source and "org.slavicmyths.client." not in source,str(path)
print("Complete rune metadata and common/client ownership gates PASS")

for path in (ROOT/"src/main/java/org/slavicmyths/client").rglob("*.java"):
    source=path.read_text(encoding="utf8")
    assert not re.search(r"\b(?:RuneRuntime|RareRuneRuntime|AdvancedRuneEffects|TrialRuneEffects|RitualRuneEffects|SisterRuneEffects|NetherProgressionRuneEffects)\b",source),str(path)+" client depends on rune execution"
print("Rune UI/executor boundary PASS")
