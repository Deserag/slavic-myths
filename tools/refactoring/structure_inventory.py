#!/usr/bin/env python3
"""Native structure catalog and exact registration/factory regression."""
import argparse
from collections import Counter, defaultdict
import json
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
JAVA = "src/main/java/"
PKG = JAVA + "org/slavicmyths/"
DATA = ROOT / "src/main/resources/data/slavicmyths/worldgen"
BASE = "d3eb9163ce6f4027a1a8c2a376fa76525b53a19c"
REGISTER = re.compile(r"\b(STRUCTURES|PIECES)\.register\s*\(")
SWAMP = PKG + "swamp/SwampStructures.java"
OWNER = PKG + "world/structures/StructureRegistry.java"
FAMILIES = PKG + "world/structures/StructureFamilies.java"


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT, text=True, encoding="utf-8")


def registration_sources(base=None):
    if base:
        paths = git("ls-tree", "-r", "--name-only", base, "--", JAVA).splitlines()
        # Read only actual registration-bearing paths in one grep.
        found = git("grep", "-l", "-E", r"(STRUCTURES|PIECES)\.register", base, "--", JAVA).splitlines()
        paths = [line.split(":", 1)[1] for line in found]
        return {p: git("show", base + ":" + p) for p in paths if p.endswith(".java")}
    sources = {}
    for path in (ROOT / JAVA).rglob("*.java"):
        source = path.read_text(encoding="utf-8")
        if REGISTER.search(source):
            sources[path.relative_to(ROOT).as_posix()] = source
    return sources


def call_arguments(source, start):
    """Match the closing parenthesis, respecting quoted strings and characters."""
    level, quote, escape = 1, None, False
    for i in range(start, len(source)):
        ch = source[i]
        if quote:
            if escape:
                escape = False
            elif ch == "\\":
                escape = True
            elif ch == quote:
                quote = None
        elif ch in "\"'":
            quote = ch
        elif ch == "(":
            level += 1
        elif ch == ")":
            level -= 1
            if level == 0:
                return source[start:i]
    raise AssertionError("Unbalanced register call")


def constants():
    return dict(re.findall(r'public static final String (\w+) = "([^"]+)";',
                           (ROOT / FAMILIES).read_text(encoding="utf-8")))


def normalize(factory):
    return re.sub(r"\s+", "", factory).replace(
        "org.slavicmyths.worldgen.LandFoundationPiece", "LandFoundationPiece")


def registrations(sources, legacy=False):
    found = {}
    family = {} if legacy else constants()
    swamp_source = sources[SWAMP if legacy else OWNER]
    if legacy:
        ids = re.search(r"\bIDS\s*=\s*\{([^}]+)\}", swamp_source)
        assert ids, "Missing legacy swamp registration list"
        swamp_ids = re.findall(r'"([^"]+)"', ids[1])
    else:
        assert "SWAMP_IDS = StructureFamilies.SWAMP_IDS.toArray(String[]::new)" in swamp_source
        source = (ROOT / FAMILIES).read_text(encoding="utf-8")
        ids = re.search(r"SWAMP_IDS\s*=\s*List\.of\(([^)]+)\)", source)
        assert ids, "Missing canonical swamp registration list"
        swamp_ids = [family[key.strip()] for key in ids[1].split(",")]
    for path, source in sources.items():
        for match in REGISTER.finditer(source):
            kind = match[1]
            args = call_arguments(source, match.end())
            if args.strip() == "bus":
                continue
            key, comma, factory = args.partition(",")
            assert comma, (path, args)
            key = key.strip()
            if key == "id" and path in (SWAMP, OWNER):
                identifiers = swamp_ids
            elif key.startswith("StructureFamilies."):
                identifiers = [family[key.split(".")[1]]]
            else:
                assert re.fullmatch(r'"[^"]+"', key), (path, key)
                identifiers = [key[1:-1]]
            for identifier in identifiers:
                index = kind, "slavicmyths:" + identifier
                assert index not in found, ("duplicate registration", index)
                found[index] = {"owner": path, "factory": normalize(factory)}
    return found, swamp_ids


def native_files(category):
    base = DATA / category
    return {"slavicmyths:" + p.relative_to(base).as_posix()[:-5]:
            json.loads(p.read_text(encoding="utf-8")) for p in sorted(base.rglob("*.json"))}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--baseline", default=BASE)
    parser.add_argument("--output", default="build/reports/refactoring/worldgen-structures.json")
    args = parser.parse_args()
    old, old_swamp = registrations(registration_sources(args.baseline), True)
    new, new_swamp = registrations(registration_sources())
    assert old_swamp == new_swamp, (old_swamp, new_swamp)
    assert old.keys() == new.keys(), (sorted(old.keys() - new.keys()), sorted(new.keys() - old.keys()))
    for index in old:
        assert old[index]["factory"] == new[index]["factory"], (index, old[index], new[index])
    owner = (ROOT / OWNER).read_text(encoding="utf-8")
    facade = (ROOT / SWAMP).read_text(encoding="utf-8")
    for kind in ("STRUCTURES", "PIECES"):
        assert f"{kind}=StructureRegistry.{kind};" in facade
    assert "DeferredRegister.create" not in facade
    assert owner.count("DeferredRegister.create(") == 2
    assert owner.index('PIECES.register("land_foundation"') < owner.index('PIECES.register("swamp_piece"') < owner.index("STRUCTURES.register(id")
    root = PKG + "SlavicMyths.java"
    # Commands now use the single RegisterCommandsEvent contributor registry.
    # Allow exactly this migrated listener, retaining byte-for-byte parity for all other bootstrap code.
    legacy_listener = "        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(org.slavicmyths.sisters.SisterArtifactCommands::register);\n"
    old_root = git("show", args.baseline + ":" + root)
    current_root = (ROOT / root).read_text(encoding="utf-8")
    # The four entity FQNs below moved without changing any registration call or order.
    # Do not reset the original structure baseline or normalize other changes.
    relocations = {
        "org.slavicmyths.entity.boss.nether.halls.PostenMob": "org.slavicmyths.entity.boss.nether.halls.PostenMob",
        "org.slavicmyths.entity.boss.nether.halls.ShadowDecoy": "org.slavicmyths.entity.boss.nether.halls.ShadowDecoy",
        "org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard": "org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard",
        "org.slavicmyths.entity.boss.badlands.GriffonBoss": "org.slavicmyths.entity.boss.badlands.GriffonBoss",
        "org.slavicmyths.entity.boss.badlands.GriffonVulture": "org.slavicmyths.entity.boss.badlands.GriffonVulture",
        "org.slavicmyths.entity.boss.badlands.network.BasiliskNetwork": "org.slavicmyths.entity.boss.badlands.network.BasiliskNetwork",
    }
    expected_root = old_root
    for old_name, new_name in relocations.items():
        assert old_name in expected_root, old_name
        expected_root = re.sub(r"(?<![\w$])" + re.escape(old_name) + r"(?![\w$])", new_name, expected_root)
    assert current_root in (expected_root, expected_root.replace(legacy_listener, "", 1)), "Root registration order changed"
    if current_root != expected_root:
        manifest = (ROOT / (PKG + "commands/CommandContributors.java")).read_text(encoding="utf-8")
        assert 'org.slavicmyths.sisters.SisterArtifactCommands::register' in manifest
    for path, source in registration_sources().items():
        if path != root:
            assert not re.search(r"SwampStructures\.(STRUCTURES|PIECES)\.register", source), path

    structures = native_files("structure")
    sets = native_files("structure_set")
    native_types = {identifier for (kind, identifier) in new if kind == "STRUCTURES"}
    pieces = {identifier for (kind, identifier) in new if kind == "PIECES"}
    assert len(structures) == 42 and len(sets) == 40
    assert {data["type"] for data in structures.values()} == native_types
    placements = defaultdict(list)
    for set_id, data in sets.items():
        for entry in data["structures"]:
            target = entry["structure"]
            if target.startswith("slavicmyths:"):
                assert target in structures, (set_id, target)
            assert entry["weight"] > 0, (set_id, entry)
            placements[target].append({"set": set_id, "weight": entry["weight"],
                                       "placement": data["placement"]})
    for identifier in structures:
        assert placements[identifier], ("structure has no native set", identifier)
    catalog = []
    for identifier, data in structures.items():
        registration = new[("STRUCTURES", data["type"])]
        catalog.append({"id": identifier, "type": data["type"], "biomes": data["biomes"],
                        "step": data["step"], "registration": registration,
                        "sets": placements[identifier]})
    # Diagnostic only: legacy Profile.placement may deliberately differ from native sets.
    profile_source = (ROOT / (PKG + "world/structures/StructureProfileCatalog.java")).read_text(encoding="utf-8")
    profiles = []
    actual_rows = []
    for match in re.finditer(r'new Definition\(\s*StructureFamilies\.(\w+),\s*"([^"]+)",\s*Tier\.(\w+),\s*([\d,\s]+)\)', profile_source):
        identifier = constants()[match[1]]
        spacing, jitter, salt, water, slope, foundation, budget = map(int, match[4].split(","))
        actual_rows.append((identifier, match[2], match[3], spacing, jitter, salt, water, slope, foundation, budget))
        profiles.append({"id": "slavicmyths:" + identifier, "family": match[2], "tier": match[3],
                         "legacy_spacing": spacing, "legacy_separation": spacing - jitter - 1,
                         "legacy_salt": salt, "water": water, "slope": slope,
                         "foundation_depth": foundation, "budget": budget,
                         "native_sets": placements["slavicmyths:" + identifier]})
    assert len(profiles) == 14, len(profiles)
    old_coverage = git("show", args.baseline + ":" + PKG + "worldgen/StructureCoverageService.java")
    old_rows = [(m[1], m[2], m[3], *map(int, m.groups()[3:])) for m in re.finditer(
        r'add\(p,"([^"]+)","([^"]+)",Tier\.(\w+),(\d+),(\d+),(\d+),(\d+),(\d+),(\d+),(\d+)\);', old_coverage)]
    assert actual_rows == old_rows, (actual_rows, old_rows)
    coverage = (ROOT / (PKG + "worldgen/StructureCoverageService.java")).read_text(encoding="utf-8")
    assert "StructureProfileCatalog.definitions()" in coverage
    print("PASS 14 structure coverage profiles: exact baseline values and order")
    refs = []
    for path in (ROOT / JAVA).rglob("*.java"):
        for i, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if re.search(r"\.placement\(\)|\bSwampStructures\.(?:get|TYPES|IDS|PIECES|STRUCTURES)\b", line):
                refs.append({"path": path.relative_to(ROOT).as_posix(), "line": i, "source": line.strip()})
    output = ROOT / args.output
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps({"baseline": args.baseline, "structures": catalog,
                                  "pieces": {identifier: new[("PIECES", identifier)] for identifier in sorted(pieces)},
                                  "sets": sets, "coverage_profiles": profiles,
                                  "candidate_legacy_references": refs}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("PASS structure registry/factory parity:", len(native_types), "types,", len(pieces), "saved piece types,", len(sets), "sets")
    print("WEIGHTED_SETS", ", ".join(key for key, data in sets.items() if len(data["structures"]) > 1))
    print("COVERAGE_PROFILES", len(profiles))
    for p in profiles:
        same = [entry["set"] for entry in p["native_sets"]
                if entry["placement"].get("spacing") == p["legacy_spacing"]
                and entry["placement"].get("separation") == p["legacy_separation"]
                and entry["placement"].get("salt") == p["legacy_salt"]]
        if not same:
            print("LEGACY_PLACEMENT_DIFF", p["id"], p["legacy_spacing"], p["legacy_separation"], p["legacy_salt"])
    for ref in refs:
        if "profile" in ref["source"].lower() or "SwampStructures." in ref["source"]:
            print("LEGACY_REF", ref["path"], ref["line"], ref["source"][:300])


if __name__ == "__main__":
    main()
