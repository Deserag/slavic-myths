#!/usr/bin/env python3
"""Verify pure package moves preserve class bodies, IDs and registry bootstrap order.

Baseline is per class, immediately before its move. Later intentional semantic
refactors must be reviewed separately, rather than resetting these baselines.
"""
import json
from pathlib import Path
import re
import subprocess
from desert_registry_contract import restore_content
from desert_attribute_contract import restore_attributes
from desert_persistence_contract import restore_persistence
from desert_ai_contract import restore_ai
from desert_encounter_contract import restore_encounter
from desert_targeting_contract import restore_targeting
from badlands_attribute_contract import restore_badlands_attributes
from badlands_ai_contract import restore_badlands_ai
from badlands_kingdom_ai_contract import restore_kingdom_ai
from badlands_vulture_ai_contract import restore_vulture_ai
from badlands_vulture_patrol_contract import restore_vulture_patrol
from badlands_vulture_flock_contract import restore_vulture_flock
from badlands_vulture_encounter_contract import restore_vulture_encounter
from badlands_minion_ai_contract import restore_minion_ai
from badlands_basilisk_hazards_contract import restore_basilisk_hazards
from badlands_aspid_blade_contract import restore_aspid_blades
from badlands_clay_projectile_contract import restore_clay_projectiles
from badlands_clay_terrain_contract import restore_clay_terrain
from badlands_griffon_grab_contract import restore_griffon_grab
from badlands_area_combat_contract import restore_badlands_area
from badlands_copper_hazard_contract import restore_copper_hazards
from badlands_minion_persistence_contract import restore_badlands_minion_persistence
from badlands_boss_persistence_contract import restore_badlands_boss_persistence
from badlands_guard_registry_contract import restore_badlands_guard
from badlands_encounter_contract import restore_badlands_encounter
from badlands_registry_contract import restore_badlands_registry
from poloz_rules_registry_contract import restore_poloz_attributes, restore_poloz_registry
from poloz_geometry_ai_contract import restore_poloz_geometry_ai
from poloz_state_contract import restore_poloz_state
from poloz_execution_contract import restore_poloz_execution
from poloz_movement_contract import restore_poloz_movement
from poloz_terrain_contract import restore_poloz_terrain
from poloz_scalar_persistence_contract import restore_poloz_scalar
from gorynych_rules_registry_contract import restore_gorynych
from gorynych_grab_breath_contract import restore_gorynych_grab_breath
from gorynych_head_contract import restore_gorynych_head
from gorynych_body_contract import restore_gorynych_body
from gorynych_movement_contract import restore_gorynych_movement
from gorynych_persistence_contract import restore_gorynych_persistence
from sisters_registry_contract import restore_sisters_registry
from viy_gaze_hold_contract import restore_viy_gaze_hold
from viy_attack_contract import restore_viy_attack
from sister_pair_combat_contract import restore_sister_pair_combat
from sisters_persistence_contract import restore_sisters_persistence
from gluheya_hunt_contract import restore_gluheya_hunt
from ledeya_archery_contract import restore_ledeya_archery
from sisters_heavy_combat_contract import restore_sisters_heavy_combat
from gluheya_bell_contract import restore_gluheya_bell
from agneya_combat_contract import restore_agneya_combat
from sisters_attack_selection_contract import restore_sisters_selection
from sister_pair_ai_contract import restore_sister_pair_ai
from sisters_hazards_contract import restore_sisters_hazards
from underground_registry_persistence_contract import restore_underground
from underground_common_contract import restore_underground_common
from underground_selection_contract import restore_underground_selection
from kladovik_combat_contract import restore_kladovik_combat
from underground_attack_execution_contract import restore_underground_execution
from underground_variant_contract import restore_underground_variant
from underground_native_ai_contract import restore_underground_native_ai
from underground_combat_rules_contract import restore_underground_rules
from guardian_registry_rules_contract import restore_guardian_registry_rules
from higher_mor_rules_contract import restore_higher_mor_rules
from morovoy_registry_rules_contract import restore_morovoy_rules
from ninemor_rules_registry_contract import restore_ninemor_rules
from winter_boss_contract import restore_winter_boss
from marine_boss_contract import restore_marine_boss

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = ROOT / "tools/refactoring/entity_migrations.json"
JAVA = "src/main/java/"
HEADER = re.compile(r"^\s*(?:package|import)\s+(?:static\s+)?[\w.*]+\s*;[^\S\n]*\n?", re.M)


def source_path(fqcn):
    return JAVA + fqcn.replace(".", "/") + ".java"


def original(ref, path):
    return subprocess.check_output(
        ["git", "show", f"{ref}:{path}"], cwd=ROOT, text=True, encoding="utf-8"
    )


def normalized(source, renames):
    # Package/import changes are the only unqualified changes allowed.
    # Match exact class names, not prefixes of other Java symbols.
    for old, new in renames.items():
        source = re.sub(r"(?<![\w$])" + re.escape(old) + r"(?![\w$])", new, source)
    return HEADER.sub("", source).strip()


def expected_body(source, row, renames):
    # Explicit, individually recorded package-boundary access widening only.
    for change in row.get("visibility_changes", []):
        before, after = change["before"], change["after"]
        assert after == "public " + before, "Non-visibility change"
        assert not re.match(r"(?:public|protected|private)\b", before)
        assert source.count(before) == 1, "Ambiguous visibility change: " + before
        source = source.replace(before, after, 1)
    return normalized(source, renames)



def restore_boss_threat_policies(source):
    directory = ROOT / "src/main/java/org/slavicmyths/entity/boss/targeting"
    player = (directory / "PlayerBossThreatPolicy.java").read_text(encoding="utf-8")
    living = (directory / "LivingBossThreatPolicy.java").read_text(encoding="utf-8")
    entries = (directory / "BossThreatEntries.java").read_text(encoding="utf-8")

    def section(text, start, end):
        assert text.count(start) == 1, start
        begin = text.index(start)
        return text[begin:text.index(end, begin + len(start))]

    def replace_once(text, old, new):
        assert text.count(old) == 1, old
        return text.replace(old, new, 1)

    admission = section(player, " private static final net.minecraft.tags.TagKey", " static void damage(BossThreatLedger<Mob> ENCOUNTERS,LivingDamageEvent.Post event){\n")
    decay = section(entries, " static void decay", "\n}").replace(" static void decay", " private static void decay", 1) + "\n"
    living_damage = section(living, " static void damage(", " static void select(").replace(" static void damage(BossThreatLedger<Mob> ENCOUNTERS,", " private static void livingBossDamage(", 1)
    living_select = section(living, " static void select(", "\n}").replace(" static void select(BossThreatLedger<Mob> ENCOUNTERS,", " public static void selectLivingBoss(", 1) + "\n"
    player_damage = section(player, " static void damage(BossThreatLedger<Mob> ENCOUNTERS,LivingDamageEvent.Post event){\n", " static void tick(")[len(" static void damage(BossThreatLedger<Mob> ENCOUNTERS,LivingDamageEvent.Post event){\n"):]
    player_tick = section(player, " static void tick(", " static void changing(BossThreatLedger<Mob> ENCOUNTERS,Mob b,LivingChangeTargetEvent event){\n").replace(" static void tick(BossThreatLedger<Mob> ENCOUNTERS,", " @SubscribeEvent public static void tick(", 1)
    player_change = section(player, " static void changing(BossThreatLedger<Mob> ENCOUNTERS,Mob b,LivingChangeTargetEvent event){\n", "\n}")[len(" static void changing(BossThreatLedger<Mob> ENCOUNTERS,Mob b,LivingChangeTargetEvent event){\n"):] + "\n"
    source = replace_once(source, " public static boolean attacking", admission + decay + " public static boolean attacking")
    source = replace_once(source, " public static void selectSandKing", living_damage + " public static void selectSandKing")
    source = replace_once(source, " public static void selectLivingBoss(Mob b){LivingBossThreatPolicy.select(ENCOUNTERS,b);}\n", living_select)
    source = replace_once(source, "LivingBossThreatPolicy.damage(ENCOUNTERS,livingBoss,adapter,event)", "livingBossDamage(livingBoss,adapter,event)")
    source = replace_once(source, "  PlayerBossThreatPolicy.damage(ENCOUNTERS,event);\n }\n", player_damage)
    source = replace_once(source, " @SubscribeEvent public static void tick(EntityTickEvent.Post event){PlayerBossThreatPolicy.tick(ENCOUNTERS,event);}\n", player_tick)
    source = replace_once(source, "  PlayerBossThreatPolicy.changing(ENCOUNTERS,b,event);\n }\n", player_change)
    return source

def restore_boss_threat_slice(source):
    source = restore_boss_threat_policies(source)
    # Explicit inverse of the reviewed ledger/scoring extraction. The original
    # package-migration baseline remains authoritative for all other code.
    rewrites = [
        [
            " private static final BossThreatLedger<Mob> ENCOUNTERS=new BossThreatLedger<>();",
            " private static final Map<Mob,Encounter> ENCOUNTERS=new WeakHashMap<>();\n private static final class Threat {double score; long active,last; Threat(long now){active=last=now;} }\n private static final class Encounter {final Map<UUID,Threat> players=new HashMap<>();UUID focus;long switched,diverted;}",
            1
        ],
        [
            "ENCOUNTERS.getOrCreate(b)",
            "ENCOUNTERS.computeIfAbsent(b,x->new Encounter())",
            3
        ],
        [
            "t.score=BossThreatScoring.decay(t.score,now,t.last)",
            "t.score*=Math.pow(.5,Math.max(0,now-t.last)/160D)",
            1
        ],
        [
            "BossThreatScoring.livingDamage(threat.score,event.getNewDamage(),event.getSource().is(DamageTypeTags.IS_PROJECTILE))",
            "Math.min(100000,threat.score+event.getNewDamage()*(event.getSource().is(DamageTypeTags.IS_PROJECTILE)?1.5:1))",
            1
        ],
        [
            "BossThreatScoring.credit(t.score,event.getNewDamage())",
            "Math.min(100000,t.score+event.getNewDamage())",
            1
        ],
        [
            "BossThreatScoring.credit(currentThreat.score,current.isBlocking()?5:2)",
            "Math.min(100000,currentThreat.score+(current.isBlocking()?5:2))",
            1
        ],
        [
            "BossThreatScoring.exceedsLivingSwitch(highest,baseline)",
            "highest>Math.max(4,baseline*1.3+2)",
            1
        ],
        [
            "BossThreatScoring.exceedsPlayerSwitch(highest,currentThreat.score)",
            "highest>Math.max(12,currentThreat.score*1.3+5)",
            1
        ]
    ]
    for after, before, count in rewrites:
        assert source.count(after) == count, ("Threat extraction changed", after)
        source = source.replace(after, before)
    return source


def restore_savanna_animal_factories(path, source):
    if path != "src/main/java/org/slavicmyths/registry/ModEntities.java":
        return source
    owner = "org.slavicmyths.entity.registry.SavannaAnimalEntityRegistry"
    factory = (ROOT / source_path(owner)).read_text(encoding="utf-8")
    def expression(method):
        match = re.search(r"\b" + method + r"\([^\n]*\) \{\n\s*return ([^\n]+);\n\s*\}", factory)
        assert match, f"Missing savanna factory: {method}"
        return match.group(1)
    for entity_id, method in (("steppe_pack_jackal", "packJackal"), ("black_hyena", "blackHyena"), ("hyena_bodyguard", "hyenaBodyguard"), ("hyena_retinue", "hyenaRetinue")):
        current = f'ENTITIES.register("{entity_id}",{owner}::{method})'
        assert source.count(current) == 1, current
        source = source.replace(current, f'ENTITIES.register("{entity_id}",()->{expression(method)})')
    current = f"ENTITIES.register(kind.id,()->{owner}.animal(kind,width,height))"
    assert source.count(current) == 1, current
    return source.replace(current, f"ENTITIES.register(kind.id,()->{expression('animal')})")


def restore_remaining_entity_factories(path, source):
    if path != "src/main/java/org/slavicmyths/registry/ModEntities.java":
        return source
    for entity_id, owner_name, method, delimiter in (
        ("posad_resident", "NetherEntityRegistry", "posadResident", " () -> "),
        ("finist_magic_arrow", "BogatyrEntityRegistry", "finistMagicArrow", "()->"),
        ("elder_vodyanoy", "CreatureEntityRegistry", "elderVodyanoy", "()->"),
        ("nightingale", "BanditEntityRegistry", "nightingale", " () -> "),
        ("bandit_fighter", "BanditEntityRegistry", "banditFighter", "()->"),
        ("bandit_archer", "BanditEntityRegistry", "banditArcher", "()->"),
        ("bandit_heavy", "BanditEntityRegistry", "banditHeavy", "()->"),
        ("bandit_senior", "BanditEntityRegistry", "banditSenior", "()->"),
        ("ataman", "BanditEntityRegistry", "ataman", "()->"),
        ("upyr", "KurganEntityRegistry", "upyr", "()->"),
        ("nav", "KurganEntityRegistry", "nav", "()->"),
        ("kurgan_druzhinnik", "KurganEntityRegistry", "kurganDruzhinnik", "()->"),
        ("kurgan_voevoda", "KurganEntityRegistry", "kurganVoevoda", "()->"),
        ("buried_volkhv", "KurganEntityRegistry", "buriedVolkhv", "()->"),
        ("unresting_prince", "KurganEntityRegistry", "unrestingPrince", "()->"),
        ("kurgan_bolt", "KurganEntityRegistry", "kurganBolt", "()->"),
        ("grey_wolf", "StoryEntityRegistry", "greyWolf", "()->"),
        ("baba_yaga", "StoryEntityRegistry", "babaYaga", "()->"),
        ("flying_broom", "TransportEntityRegistry", "flyingBroom", "()->"),
        ("flying_mortar", "TransportEntityRegistry", "flyingMortar", "()->"),
        ("hot_stone", "ProjectileEntityRegistry", "hotStone", " () -> "),
        ("thrown_net", "ProjectileEntityRegistry", "thrownNet", "()->"),
        ("weapon_projectile", "ProjectileEntityRegistry", "weaponProjectile", "()->"),
    ):
        owner = "org.slavicmyths.entity.registry." + owner_name
        factory = (ROOT / source_path(owner)).read_text(encoding="utf-8")
        match = re.search(r"\b" + method + r"\([^\n]*\) \{\n\s*return ([^\n]+);\n\s*\}", factory)
        assert match, f"Missing entity factory: {owner}::{method}"
        current = f'ENTITIES.register("{entity_id}",{owner}::{method})'
        assert source.count(current) == 1, current
        source = source.replace(current, f'ENTITIES.register("{entity_id}",{delimiter}{match.group(1)})')
    return source


def main():
    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    rows = manifest["migrations"]
    renames = {row["old"]: row["new"] for row in rows}
    assert len(renames) == len(rows) == len(set(renames.values())), "Duplicate migration"
    for row in rows:
        old, new = source_path(row["old"]), source_path(row["new"])
        assert not (ROOT / old).exists(), f"Old class remains: {old}"
        path = ROOT / new
        assert path.is_file(), f"Missing destination: {new}"
        current = path.read_text(encoding="utf-8")
        package = row["new"].rsplit(".", 1)[0]
        assert re.search(r"^package\s+" + re.escape(package) + r"\s*;", current, re.M), new
        before = original(row["baseline"], old)
        if row["new"] == "org.slavicmyths.entity.boss.targeting.BossThreat":
            current = restore_boss_threat_slice(current)
        current = restore_marine_boss(new, current)
        current = restore_winter_boss(new, current)
        current = restore_ninemor_rules(new, current)
        current = restore_morovoy_rules(new, current)
        current = restore_higher_mor_rules(new, current)
        current = restore_guardian_registry_rules(new, current)
        current = restore_underground_rules(new, current)
        current = restore_underground_native_ai(new, current)
        current = restore_underground_variant(new, current)
        current = restore_underground_execution(new, current)
        current = restore_kladovik_combat(new, current)
        current = restore_underground_selection(new, current)
        current = restore_underground_common(new, current)
        current = restore_underground(new, current)
        current = restore_sisters_hazards(new, current)
        current = restore_sister_pair_ai(new, current)
        current = restore_sisters_selection(new, current)
        current = restore_agneya_combat(new, current)
        current = restore_gluheya_bell(new, current)
        current = restore_sisters_heavy_combat(new, current)
        current = restore_ledeya_archery(new, current)
        current = restore_gluheya_hunt(new, current)
        current = restore_sisters_persistence(new, current)
        current = restore_sister_pair_combat(new, current)
        current = restore_viy_attack(new, current)
        current = restore_viy_gaze_hold(new, current)
        current = restore_sisters_registry(new, current)
        current = restore_gorynych_persistence(new, current)
        current = restore_gorynych_movement(new, current)
        current = restore_gorynych_body(new, current)
        current = restore_gorynych_head(new, current)
        current = restore_gorynych_grab_breath(new, current)
        current = restore_gorynych(new, current)
        current = restore_poloz_scalar(row["new"], current)
        current = restore_poloz_terrain(row["new"], current)
        current = restore_poloz_movement(row["new"], current)
        current = restore_poloz_execution(row["new"], current)
        current = restore_poloz_state(row["new"], current)
        current = restore_poloz_geometry_ai(row["new"], current)
        current = restore_poloz_attributes(row["new"], current)
        current = restore_attributes(row["new"], current)
        current = restore_persistence(row["new"], current)
        current = restore_ai(row["new"], current)
        current = restore_encounter(row["new"], current)
        current = restore_targeting(row["new"], current)
        current = restore_copper_hazards(row["new"], current)
        current = restore_badlands_area(row["new"], current)
        current = restore_griffon_grab(row["new"], current)
        current = restore_clay_terrain(row["new"], current)
        current = restore_clay_projectiles(row["new"], current)
        current = restore_aspid_blades(row["new"], current)
        current = restore_basilisk_hazards(row["new"], current)
        current = restore_minion_ai(row["new"], current)
        current = restore_vulture_flock(row["new"], current)
        current = restore_vulture_patrol(row["new"], current)
        current = restore_vulture_encounter(row["new"], current)
        current = restore_vulture_ai(row["new"], current)
        current = restore_kingdom_ai(row["new"], current)
        current = restore_badlands_attributes(row["new"], current)
        current = restore_badlands_ai(row["new"], current)
        current = restore_badlands_minion_persistence(row["new"], current)
        current = restore_badlands_boss_persistence(row["new"], current)
        current = restore_badlands_guard(row["new"], current)
        current = restore_badlands_encounter(row["new"], current)
        assert expected_body(before, row, renames) == normalized(current, renames), f"Moved class body changed: {new}"
    for row in manifest["registration_baselines"]:
        path = row["path"]
        before = original(row["baseline"], path)
        after = restore_content(path, (ROOT / path).read_text(encoding="utf-8"))
        after = restore_savanna_animal_factories(path, after)
        after = restore_remaining_entity_factories(path, after)
        after = restore_badlands_registry(path, after)
        after = restore_poloz_registry(path, after)
        after = restore_gorynych(path, after)
        after = restore_sisters_registry(path, after)
        after = restore_marine_boss(path, after)
        after = restore_winter_boss(path, after)
        after = restore_ninemor_rules(path, after)
        after = restore_morovoy_rules(path, after)
        after = restore_guardian_registry_rules(path, after)
        after = restore_underground_variant(path, after)
        after = restore_underground(path, after)
        assert normalized(before, renames) == normalized(after, renames), f"Registration body/order changed: {path}"
    visibility = sum(len(row.get("visibility_changes", [])) for row in rows)
    print(f"PASS entity migration contract: {len(rows)} class bodies, {visibility} explicit visibility widenings, and {len(manifest['registration_baselines'])} registration bodies")


if __name__ == "__main__":
    main()
