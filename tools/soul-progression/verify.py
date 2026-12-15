"""Offline resource checks for the canonical soul family; no Minecraft runtime claims."""
import json, pathlib, struct, zlib
root = pathlib.Path(__file__).resolve().parents[2] / "src/main/resources"
ns = "slavicmyths"
souls = ["soul", "empowered_soul", "bound_soul", "nether_soul_iv", "end_soul_v"]
fragments = ["soul_fragment", "soul_fragment_ii", "soul_fragment_iii", "soul_fragment_iv", "soul_fragment_v"]
counts = [4, 6, 8, 12, 16]
assembly = ["rune_foundation_soul_coal", "rune_foundation_empowered_soul", "rune_foundation_bound_soul", "soul_assemble_4", "soul_assemble_5"]
def recipe(name):
    return json.loads((root / "data" / ns / "recipe" / (name + ".json")).read_text(encoding="utf-8"))
def check_png(path):
    data = path.read_bytes()
    assert data[:8] == b"\x89PNG\r\n\x1a\n", path
    offset = 8
    types = []
    while offset < len(data):
        size = struct.unpack_from(">I", data, offset)[0]
        kind = data[offset+4:offset+8]
        payload = data[offset+8:offset+8+size]
        crc = struct.unpack_from(">I", data, offset+8+size)[0]
        assert zlib.crc32(kind + payload) & 0xffffffff == crc, path
        if kind == b"IHDR":
            assert struct.unpack_from(">II", payload) == (32, 32), path
        types.append(kind)
        offset += size + 12
    assert b"tRNS" in types or data[25] == 6, path
for i, (s, f, n) in enumerate(zip(souls, fragments, counts)):
    a = recipe(assembly[i])
    b = recipe("soul_split_" + str(i+1))
    assert a["inputs"] == [{"ingredient":{"item": ns + ":" + f}, "count": n}], a
    assert a["result"] == {"id": ns + ":" + s, "count": 1}, a
    assert b["inputs"] == [{"ingredient":{"item": ns + ":" + s}, "count": 1}], b
    assert b["result"] == {"id": ns + ":" + f, "count": n}, b
    for id in (s, f):
        model = json.loads((root / "assets" / ns / "models/item" / (id + ".json")).read_text(encoding="utf-8"))
        assert model["textures"]["layer0"] == ns + ":item/" + id, model
        check_png(root / "assets" / ns / "textures/item" / (id + ".png"))
        for lang in ("ru_ru", "en_us"):
            translations = json.loads((root / "assets" / ns / "lang" / (lang + ".json")).read_text(encoding="utf-8"))
            assert "item." + ns + "." + id in translations, id
assert recipe("soul_legacy_nether_v")["result"] == {"id": ns + ":nether_soul_iv", "count": 2}
for tier, soul in [(4, souls[3]), (5, souls[4])]:
    assert any(x["ingredient"].get("item") == ns + ":" + soul for x in recipe("rune_foundation_blank_" + str(tier))["inputs"])
print("PASS: 5 assembly/split pairs, 10 sprites/models, two languages, legacy IV exchange and IV/V rune gates")

# Compare the actual End fauna registry specification with the fixed soul rules.
java = root.parent / "java/org/slavicmyths"
import re
rules = (java / "content/runes/SoulRules.java").read_text(encoding="utf-8")
creature_rules = rules.split("public static int creatureTier", 1)[1].split("public static boolean finalBoss", 1)[0]
ranks = {}
for cases, tier in re.findall(r"case ([^\n]+) -> ([1-5]);", creature_rules):
    for id in re.findall(r'"([a-z0-9_]+)"', cases):
        assert id not in ranks, ("Duplicate creature soul rank", id)
        ranks[id] = int(tier)
fauna = (java / "entity/creatures/end/EndFaunaSpecies.java").read_text(encoding="utf-8")
end_ids = re.findall(r'^\s+[A-Z_]+\("([a-z0-9_]+)",', fauna, re.MULTILINE)
assert end_ids and len(end_ids) == len(set(end_ids)), end_ids
for id in end_ids + ["end_family_dragon", "sirin_guard", "academy_mor_student_spirit", "academy_mor_student_zombie"]:
    assert ranks.get(id) == 5, ("End creature must have tier V", id, ranks.get(id))
print(f"PASS: {len(end_ids)} End fauna species and 4 additional End creature ranks")

for id in ("bandit_fighter", "bandit_archer", "bandit_heavy", "bandit_senior"):
    assert ranks.get(id) == 1, ("Ordinary bandit must have tier I", id)
catalog = dict(tuple(line.split("\t")[:2]) for line in (root / "assets" / ns / "creative_catalog.tsv").read_text(encoding="utf-8").splitlines() if "\t" in line)
for id in souls + fragments:
    assert catalog.get(id) == "magic", ("Canonical soul not in magic tab", id)
for id in ("nether_soul_v", "legendary_soul"):
    assert catalog.get(id) == "hidden", ("Obsolete soul still visible in creative tab", id)
print("PASS: 4 ordinary bandits, 10 canonical creative entries, 2 hidden obsolete entries")

# Nether entity loot tables must not bypass the single server-side soul authority.
nether_loot_ids = ("navka", "rootling", "bone_crawler", "navya_wisp", "grove_guardian",
    "coal_crawler", "ash_spirit", "pekelnik", "sparkling", "zharenitsa",
    "sheptun", "oskolnik", "gulokryl", "ekhovik", "griboshmyg", "posten",
    "heat_salamander", "slag_crab", "vent_golem", "magma_lord", "nether_retainer")
blocked = {ns + ":" + id for id in souls + fragments + ["legendary_soul", "nether_soul_v"]}
for id in nether_loot_ids:
    table = json.loads((root / "data" / ns / "loot_table/entities" / (id + ".json")).read_text(encoding="utf-8"))
    def walk_entries(node):
        if isinstance(node, dict):
            if node.get("type") == "minecraft:item":
                assert node.get("name") not in blocked, ("Competing soul source", id, node)
            for value in node.values():
                walk_entries(value)
        elif isinstance(node, list):
            for value in node:
                walk_entries(value)
    walk_entries(table)
print(f"PASS: {len(nether_loot_ids)} Nether loot tables use no parallel soul rewards")

# The four native Nether biome families use rank IV, including their no-loot ambient actors.
for id in nether_loot_ids:
    if id == "nether_retainer":
        continue  # summoned combat actor, not a natural soul source
    boss_rules = rules.split("public static int bossTier", 1)[1].split("public static int creatureTier", 1)[0]
    boss_ranks = {name: int(tier) for cases, tier in re.findall(r"case ([^\n]+) -> ([1-5]);", boss_rules) for name in re.findall(r'"([a-z0-9_]+)"', cases)}
    assert (boss_ranks.get(id) or ranks.get(id)) == 4, ("Incorrect Nether soul rank", id)
ambient = rules.split("public static boolean ambientNoReward", 1)[1].split("public static boolean finalBoss", 1)[0]
assert set(re.findall(r'"([a-z0-9_]+)"', ambient)) == {"navya_wisp", "sparkling"}
assert "nether_retainer" not in ranks and "nether_retainer" not in boss_ranks
print("PASS: 20 native Nether ranks, 2 ambient no-reward actors, summoned retainer unranked")

# Compile the pure rule implementation using the same JDK required by the mod build.
import os, shutil, subprocess, tempfile
java_home = os.environ.get("JAVA_HOME")
def jdk_tool(name):
    candidate = pathlib.Path(java_home) / "bin" / (name + (".exe" if os.name == "nt" else "")) if java_home else None
    if candidate is not None and candidate.is_file():
        return str(candidate)
    tool = shutil.which(name)
    assert tool, f"JDK tool {name} not found; configure JAVA_HOME or PATH"
    return tool
with tempfile.TemporaryDirectory(prefix="slavic-soul-rules-") as target:
    subprocess.run([jdk_tool("javac"), "-d", target, str(java / "content/runes/SoulRules.java"), str(pathlib.Path(__file__).with_name("SoulRulesCheck.java"))], check=True)
    subprocess.run([jdk_tool("java"), "-cp", target, "SoulRulesCheck"], check=True)

# Kurgan guards are ordinary mobs; only the three native boss kinds have a guaranteed reward.
for id in ("upyr", "nav", "kurgan_druzhinnik"):
    assert ranks.get(id) == 1 and id not in boss_ranks, ("Kurgan ordinary mob rank", id)
for id in ("kurgan_voevoda", "buried_volkhv", "unresting_prince"):
    assert boss_ranks.get(id) == 1 and id not in ranks, ("Kurgan boss rank", id)
for id in ("upyr", "nav", "kurgan_druzhinnik", "kurgan_voevoda", "buried_volkhv", "unresting_prince"):
    walk_entries(json.loads((root / "data" / ns / "loot_table/entities" / (id + ".json")).read_text(encoding="utf-8")))
assert not (root / "data" / ns / "recipe/rune_foundation_soul_lapis.json").exists()
book = json.loads((root / "data" / ns / "tales/items_runefoundation_foundationitem_1.json").read_text(encoding="utf-8"))
assert "recipe/slavicmyths:rune_foundation_soul_lapis" not in book["subjects"]
print("PASS: 6 Kurgan creature ranks and loot tables, obsolete duplicate recipe removed")

for id in souls + fragments:
    assert f"item/{ns}:{id}" in book["subjects"], ("Missing canonical soul book item", id)
for id in assembly + [f"soul_split_{tier}" for tier in range(1,6)]:
    assert f"recipe/{ns}:{id}" in book["subjects"], ("Missing canonical soul book recipe", id)
for lang in ("ru_ru", "en_us"):
    translations = json.loads((root / "assets" / ns / "lang" / (lang + ".json")).read_text(encoding="utf-8"))
    assert "55%" in translations["guide.runes.fragments"] and "4/6/8/12/16" in translations["guide.runes.fragments"]
print("PASS: book and JEI descriptions reflect the canonical five-tier soul system")

# Preserve approved early-game coffin chances and counts; no higher-tier soul shortcuts.
chests = root / "data" / ns / "loot_table/chests"
kurgan_chest_count = 0
for tier, label in enumerate(("small", "warrior", "great")):
    for role in ("burial", "offering", "important"):
        table = json.loads((chests / f"kurgan_{label}_{role}.json").read_text(encoding="utf-8"))
        pools = {p.get("name"): p for p in table["pools"]}
        p = pools["slavicmyths:rewards241_fragments"]
        chance = ([.40,.55,.70] if role == "important" else [.20,.30,.40])[tier]
        assert p["conditions"] == [{"condition":"minecraft:random_chance","chance":chance}]
        e = p["entries"][0]
        assert len(p["entries"]) == 1 and e["name"] == ns + ":soul_fragment"
        assert e.get("functions", []) == ([{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":tier+1}}] if tier else [])
        for entry in pools["slavicmyths:rewards241_rare"]["entries"]:
            if entry.get("name") in blocked:
                assert tier == 2 and role == "important" and entry["name"] == ns + ":soul"
        kurgan_chest_count += 1
print(f"PASS: {kurgan_chest_count} primary Kurgan chest tables retain their approved tier I economy")
