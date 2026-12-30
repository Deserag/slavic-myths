"""Offline registry/datapack cross-check; does not launch a world or prove frequency."""
import argparse
import json
import re
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java/org/slavicmyths"
DATA = ROOT / "src/main/resources/data/slavicmyths"


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def audit():
    sources = {p.relative_to(JAVA).as_posix(): p.read_text(encoding="utf-8")
               for p in JAVA.rglob("*.java")}
    errors = []
    registered = defaultdict(set)
    # The central deferred register, delegated literal registrations and named constants.
    for path, source in sources.items():
        for value in re.findall(r'\b(?:ENTITIES|entities)\.register\(\s*("?[a-zA-Z0-9_]+"?)\s*,', source):
            if value.startswith('"'):
                registered[value.strip('"')].add(path)
            else:
                match = re.search(r'\b'+re.escape(value)+r'\s*=\s*"([a-z0-9_]+)"', source)
                if match:
                    registered[match[1]].add(path)
    # Dynamic, finite registry families. Parse the actual declaration, not a copied ID list.
    for path, pattern, prefix in [
        ("registry/ModEntities.java", r'\bwildlife\("([a-z0-9_]+)"', ""),
        ("husbandry/Husbandry.java", r'=animal\("([a-z0-9_]+)"', ""),
        ("industry/ChudPeople.java", r'=type\("([a-z0-9_]+)"', ""),
        ("navya/NavyaContent.java", r'Kind\.[A-Z_]+,"([a-z0-9_]+)"', ""),
        ("entity/boss/savanna/SavannaAnimal.java", r'\b[A-Z_]+\("([a-z0-9_]+)"', ""),
        ("icequeen/QueenContent.java", r'\b[A-Z_]+\("([a-z0-9_]+)"', "ice_queen_"),
        ("entity/creatures/end/EndFaunaSpecies.java", r'\b[A-Z_]+\("([a-z0-9_]+)"', ""),
    ]:
        for value in re.findall(pattern, sources[path]):
            registered[prefix+value].add(path)
    for path in ["blackcinder/CinderContent.java", "losthalls/HallsContent.java",
                 "burningislands/IslandsContent.java"]:
        for value in re.search(r'enum Kind\s*\{([^}]+)\}', sources[path])[1].split(","):
            registered[value.strip().lower()].add(path)

    def biomes(value, chain=()):
        if isinstance(value, list):
            return sorted({v for item in value for v in biomes(item, chain)})
        if isinstance(value, dict):
            if not value.get("required", True):
                return [value["id"]]  # external optional entries need not exist
            return biomes(value["id"], chain)
        if value.startswith("#slavicmyths:"):
            tag = value.split(":", 1)[1]
            path = DATA / "tags/worldgen/biome" / (tag+".json")
            if tag in chain or not path.is_file():
                errors.append(f"missing/cyclic biome tag: {value}")
                return []
            result = biomes(read(path)["values"], (*chain, tag))
            if not result:
                errors.append(f"empty biome tag: {value}")
            return result
        if value.startswith("slavicmyths:") and not (
            DATA / "worldgen/biome" / (value.split(":", 1)[1]+".json")
        ).is_file():
            errors.append(f"missing mod biome: {value}")
        return [value]

    routes = defaultdict(list)

    def add_spawners(spawners, source, habitat):
        if isinstance(spawners, dict):
            spawners = [spawners]
        for spawner in spawners:
            ident = spawner["type"]
            if not ident.startswith("slavicmyths:"):
                continue
            ident = ident.split(":", 1)[1]
            if ident not in registered:
                errors.append(f"{source}: unregistered spawner {ident}")
            if not (spawner["weight"] > 0 and 1 <= spawner["minCount"] <= spawner["maxCount"]):
                errors.append(f"{source}: invalid spawn group {ident}")
            if not habitat:
                errors.append(f"{source}: no eligible biomes for {ident}")
            routes[ident].append({"source": source, "biomes": habitat})

    for path in sorted((DATA / "neoforge/biome_modifier").glob("*.json")):
        data = read(path)
        habitat = biomes(data["biomes"]) if "biomes" in data else []
        if data["type"] == "neoforge:add_spawns":
            add_spawners(data["spawners"], path.name, habitat)
        elif data["type"] in ("slavicmyths:nochnitsa_spawns", "slavicmyths:doghead_spawns"):
            ident, tag, owner = {
                "slavicmyths:nochnitsa_spawns": ("nochnitsa", "nochnitsa_surface", "nochnitsa/NochnitsaContent.java"),
                "slavicmyths:doghead_spawns": ("pesigolovets", "pesigolovtsy_wilderness", "pesigolovtsy/DogheadContent.java"),
            }[data["type"]]
            source = sources[owner]
            if ident not in registered or "addSpawn(" not in source or "RegisterSpawnPlacementsEvent" not in source:
                errors.append(f"incomplete custom spawn route: {ident}")
            routes[ident].append({"source": path.name+" / "+owner,
                                  "biomes": biomes("#slavicmyths:"+tag)})
    for path in sorted((DATA / "worldgen/biome").glob("*.json")):
        for spawners in read(path).get("spawners", {}).values():
            add_spawners(spawners, "biome/"+path.name, ["slavicmyths:"+path.stem])

    structures = {p.stem: read(p) for p in (DATA / "worldgen/structure").glob("*.json")}
    sets = defaultdict(list)
    for path in sorted((DATA / "worldgen/structure_set").glob("*.json")):
        data = read(path)
        placement = data["placement"]
        if placement["type"] == "minecraft:random_spread" and not (
            0 <= placement["separation"] < placement["spacing"]
        ):
            errors.append(f"invalid separation: {path.name}")
        for entry in data["structures"]:
            name = entry["structure"]
            if name.startswith("slavicmyths:"):
                name = name.split(":", 1)[1]
                if name not in structures or entry["weight"] <= 0:
                    errors.append(f"invalid structure entry: {path.name}/{name}")
                sets[name].append(path.stem)
    structure_rows = {}
    for name, data in sorted(structures.items()):
        habitat = biomes(data["biomes"])
        if not habitat or name not in sets:
            errors.append(f"unreachable native structure definition: {name}")
        structure_rows[name] = {"sets": sets[name], "biomes": habitat}

    # Explicit alternate routes reviewed in this pass. A missing biome modifier is
    # expected here; do not turn event/story/structure entities into random spawns.
    alternate = {}
    groups = [
        ("event", "firebird/FirebirdEncounter.java", ["firebird"]),
        ("terrain site", "hunt/BossAnchors.java", ["likho_one_eyed", "tugarin_zmey"]),
        ("structure/site", "winter/WinterEncounterSpawns.java",
         ["ship_captain", "ice_queen", "auka", "winter_owl", "northern_wolverine"]),
        ("structure/site", "winter/WinterPalace.java", ["gluheya"]),
        ("structure/site", "marine/PharaohkaShipwreckSpawns.java", ["pharaohka_leader"]),
        ("boss summons", "entity/boss/marine/PharaohkaEntity.java", ["pharaohka"]),
        ("feature", "bayun/BayunFeature.java", ["kot_bayun"]),
        ("family", "entity/creatures/wildlife/WildlifeFamily.java", ["bear_cub"]),
        ("structure/site", "entity/creatures/end/dragon/EndDragonPopulation.java",
         ["end_family_dragon", "mother_of_dragons"]),
        ("structure/site", "entity/creatures/end/sirin/SirinGuardPopulation.java", ["sirin_guard"]),
        ("structure/site", "entity/boss/end/chernorizets/ChernorizetsPopulation.java", ["chernorizets"]),
        ("event", "entity/boss/end/whale/WhalePopulation.java", ["great_sky_whale"]),
        ("structure/site", "marine/forbiddencity/MorCityGuards.java", ["mor_rusalka"]),
        ("feature/ritual", "depth/PoolStoneTile.java", ["elder_vodyanoy"]),
        ("event", "netherboss/NetherEncounterSpawns.java",
         ["gneteya", "tryaseya", "agneya", "ledeya", "viy", "neveya", "lomeya", "bauk", "cursed_mytar"]),
        # Pass 2: explicit creation paths for regional trials and site population.
        ("trial dungeon", "dungeon/DungeonRegion.java", ["ant_queen", "sand_king", "gold_lizard", "clay_ivanushka"]),
        ("structure/site", "desert/winds/FourWindsRecords.java", ["storm_idol"]),
        ("structure/site", "desert/oasis/LostOasisRecords.java", ["lamya"]),
        ("structure/site", "desert/indrik/IndrikLairRecords.java", ["indrik_zmey"]),
        ("structure/site", "desert/temple/SunTempleRecords.java", ["hala"]),
        ("structure/site", "badlands/mine/AspidLairRecords.java", ["aspid"]),
        ("structure/site", "badlands/temple/BasiliskTempleRecords.java", ["basilisk"]),
        ("structure/site", "badlands/kingdom/MalachitePopulation.java", ["copper_mistress"]),
        ("structure/site", "kurgan/KurganEncounters.java",
         ["upyr", "nav", "kurgan_druzhinnik", "kurgan_voevoda", "buried_volkhv", "unresting_prince"]),
        ("structure/site", "bandit/CampPiece.java",
         ["ataman", "bandit_archer", "bandit_fighter", "bandit_heavy", "bandit_senior"]),
        ("structure/site", "bandit/LargeCampPiece.java", ["nightingale"]),
        ("structure/site", "industry/ChudContents.java", ["chud_resident", "chud_artisan", "chud_guard"]),
        ("structure/site", "posad/PosadResidentSpawner.java", ["posad_resident"]),
        ("feature", "world/HomesteadFeature.java", ["bannik"]),
        ("underground site", "underground/EncounterPopulation.java",
         ["podzemnik", "large_podzemnik", "kladovik", "shubin", "skarbnik", "zlyden"]),
        ("structure/site", "navya/NavyaHeartPiece.java", ["grove_guardian"]),
        ("terrain site", "burningislands/IslandsWorldgen.java", ["magma_lord"]),
        ("terrain site", "losthalls/HallsWorldgen.java", ["posten"]),
        ("structure/site", "blackcinder/CinderArenaPiece.java", ["zharenitsa"]),
        ("structure/site", "morovoy/MorovoyArenaPiece.java", ["morovoy_fire_zmey", "morovoy_raven"]),
        ("structure/site", "marine/forbiddencity/MorCityGuards.java",
         ["mor_abyss_lord", "mor_drowned", "mor_drowned_skeleton"]),
        ("structure/site", "entity/creatures/end/sirin/SirinGuardPopulation.java", ["sirin"]),
        ("structure/site", "world/dimensions/end/EndNaturalHomesPopulation.java", ["koschei"]),
        ("structure activation", "entity/boss/end/stargazer/StarEncounter.java", ["stargazer"]),
        ("structure activation", "world/dimensions/end/LighthouseCoreBlock.java", ["lighthouse_guardian"]),
        ("structure activation", "guardians/GuardianWorld.java", ["defiled_spring_keeper", "extinguished_flame_guardian"]),
        ("story", "yaga/YagaHut.java", ["baba_yaga"]),
        ("structure/site", "entity/boss/end/academy/MorStudentPopulation.java",
         ["academy_mor_student_spirit", "academy_mor_student_zombie"]),
        ("event", "entity/creatures/end/EndFaunaSpawner.java",
         re.findall(r'\b[A-Z_]+\("([a-z0-9_]+)"', sources["entity/creatures/end/EndFaunaSpecies.java"])),
    ]
    for name in ("Archalchemist", "Bookworm", "DreamEater", "Magister", "Mentor", "PrimordialMor", "VoidArchitect"):
        ident = "academy_" + re.sub(r"(?<!^)(?=[A-Z])", "_", name).lower()
        groups.append(("structure activation", "entity/boss/end/academy/"+name+"Encounter.java", [ident]))
    groups.extend([
        ("story", "bogatyr/HeroIntroductions.java", ["alyosha_popovich", "dobrynya_nikitich", "finist", "ilya_muromets"]),
        ("story", "bogatyr/BogatyrLedger.java", ["idolishche_poganoe"]),
        ("story", "skim/SkimValley.java", ["skim_beast"]),
        ("story", "kalin/KalinEncounter.java", ["kalin_tsar"]),
        ("story", "finist/KartausEncounter.java", ["kartaus"]),
        ("story", "marinka/WitchYard.java", ["marinka"]),
        ("story", "wolf/WolfEncounter.java", ["grey_wolf"]),
        ("story", "volkolak/VolkolakStory.java", ["cursed_volkolak"]),
        ("support", "quest185/WolfSupport.java", ["grey_wolf_support"]),
        ("ritual", "dozhinnik/DozhinnikRitual.java", ["dozhinnik"]),
        ("ritual", "kupala/KupalaRitual.java", ["kupala"]),
        ("ritual", "maslenitsa/MaslenitsaRitual.java", ["maslenitsa"]),
        ("preview", "entity/boss/seasonal/maslenitsa/MaslenitsaPreview.java", ["maslenitsa_preview"]),
        ("ritual", "netherboss/NetherRituals.java", ["morova_deva", "trizna_prince"]),
        ("ritual", "karachun/NightTotem.java", ["karachun"]),
        ("ritual", "morozko/TrialTotem.java", ["morozko"]),
        ("ritual", "ninemor/NineMorSealItem.java", ["nine_mor_serpent"]),
        ("event", "poloz/PolozEvent.java", ["great_poloz"]),
        ("site", "gorynych/GorynychWorld.java", ["zmey_gorynych"]),
        ("site", "earth/EarthArena.java", ["earth_spirit"]),
        ("site", "badlands/kingdom/MalachitePopulation.java", ["malachite_guard"]),
        ("site", "marine/cursedship/boss/HelmsmenEncounter.java", ["cursed_captain", "cursed_navigator"]),
        ("site", "marine/cursedship/crew/CursedCrewSpawner.java", ["cursed_drowned", "drowned_skeleton"]),
        ("site", "yaga/YagaHut.java", ["kuzya"]),
        ("vehicle", "ships/RaftItem.java", ["raft_2511_test"]),
        ("vehicle", "ships/FirstShipItem.java", ["ship_wooden_7x11_entity"]),
        ("vehicle", "flight/FlightItem.java", ["flying_mortar", "flying_broom"]),
        ("object", "furniture/SeatEntity.java", ["furniture_seat"]),
        ("object", "textile/TextileEvents.java", ["carcass"]),
        ("summon", "entity/boss/auka/AukaBoss.java", ["auka_bear", "auka_white_wolf"]),
        ("summon", "entity/boss/badlands/encounter/BadlandsSummons.java", ["basilisk_guard", "clay_ivanushka_minion", "copper_trial_golem"]),
        ("summon", "entity/boss/desert/encounter/AntColonyEncounter.java", ["desert_ant", "flying_desert_ant"]),
        ("summon", "entity/boss/savanna/HyenaPacks.java", ["hyena_bodyguard", "hyena_retinue"]),
        ("summon", "entity/boss/savanna/PolkanHerdEncounter.java", ["polkan_tarpan"]),
        ("summon", "entity/boss/winter/icequeen/QueenEncounter.java", ["ice_queen_bear", "ice_queen_golem", "ice_queen_large_golem", "ice_queen_melee_copy", "ice_queen_owl", "ice_queen_ranged_copy", "ice_queen_wolf", "ice_queen_wolverine"]),
        ("summon", "entity/boss/winter/OwlEncounter.java", ["winter_owl_spirit"]),
        ("summon", "entity/boss/bogatyr/kalin/KalinArmyEncounter.java", ["kalin_archer", "kalin_common_soldier", "kalin_elite_soldier", "kalin_shield_bearer", "kalin_spearman"]),
        ("summon", "entity/boss/bogatyr/kalin/KalinEntity.java", ["kalin_war_horse"]),
        ("summon", "entity/boss/winter/karachun/KarachunEncounter.java", ["karachun_raven"]),
        ("summon", "entity/boss/winter/morozko/MorozkoEncounter.java", ["morozko_ice_double"]),
        ("support", "morozko/FrostSkills.java", ["player_ice_double"]),
        ("summon", "entity/boss/mor/morovoy/RavenCombat.java", ["morovoy_raven_minion"]),
        ("summon", "entity/boss/bogatyr/marinka/MarinkaAttackExecution.java", ["marinka_tur_minion"]),
        ("summon", "entity/boss/elemental/EarthSpiritCombat.java", ["earth_servant"]),
        ("summon", "entity/boss/sisters/encounter/ViyServantEncounter.java", ["viy_faceless_nav", "viy_grave_upyr", "viy_kornelap"]),
        ("summon", "entity/boss/sisters/encounter/SisterSummons.java", ["tryaseya_fever_spirit"]),
        ("summon", "entity/boss/end/koschei/KoscheiCombat.java", ["koschei_skeleton"]),
        ("summon", "entity/boss/end/dragonmother/MotherDragon.java", ["mother_bone_construct"]),
        ("summon", "entity/boss/end/chernorizets/Chernorizets.java", ["ritual_idol", "ritual_spirit"]),
        ("summon", "entity/boss/end/academy/ArchiveBook.java", ["academy_archive_book"]),
        ("summon", "entity/boss/end/academy/DreamMirror.java", ["academy_dream_mirror"]),
        ("summon", "entity/boss/end/academy/MagisterProjection.java", ["academy_magister_echo", "academy_magister_folio"]),
        ("summon", "entity/boss/end/academy/MentorSupport.java", ["academy_mentor_core", "academy_mentor_root", "academy_mentor_student"]),
        ("summon", "entity/boss/guardians/SpringKeeperCombat.java", ["guardian_water_echo", "guardian_water_prison"]),
        ("summon", "entity/boss/nether/halls/PostenEncounterExecution.java", ["shadow_face_decoy"]),
        ("summon", "entity/boss/nether/ritual/NetherRetainer.java", ["nether_retainer"]),
        ("combat", "entity/boss/bogatyr/finist/KartausProps.java", ["kartaus_banner", "kartaus_curse_anchor"]),
        ("combat", "entity/boss/bogatyr/marinka/MarinkaAttackExecution.java", ["marinka_bolt", "marinka_hex_focus", "marinka_rune"]),
        ("combat", "entity/boss/elemental/EarthActor.java", ["earth_encounter_actor"]),
        ("combat", "entity/boss/mor/morovoy/RavenCombat.java", ["morovoy_raven_blight", "morovoy_raven_miasma"]),
        ("combat", "entity/boss/mor/morovoy/ZmeyCombat.java", ["morovoy_zmey_bolt", "morovoy_zmey_field"]),
        ("combat", "entity/boss/serpent/gorynych/effect/GorynychBreathEffects.java", ["gorynych_breath_cloud", "gorynych_breath_shot"]),
        ("combat", "entity/boss/nether/cinder/CinderAttackExecution.java", ["cinder_ash_spike", "cinder_coal"]),
        ("combat", "entity/boss/serpent/poloz/combat/PolozAttackExecution.java", ["poloz_glob", "poloz_stone_spike"]),
        ("combat", "entity/boss/underground/combat/KladovikCombat.java", ["kladovik_spike", "kladovik_stone"]),
        ("projectile (registry)", "skim/SkimContent.java", ["alyosha_arrow"]),
        ("effect (registry)", "entity/registry/BadlandsEntityRegistry.java", ["copper_trial_visual"]),
        ("projectile (registry)", "pesigolovtsy/DogheadContent.java", ["doghead_arrow"]),
        ("projectile (registry)", "registry/ModEntities.java", ["ember_clump", "finist_magic_arrow", "hot_stone", "kurgan_bolt", "polkan_missile", "thrown_net", "tugarin_stone", "weapon_projectile"]),
        ("projectile (registry)", "sanctuary/SanctuaryContent.java", ["flame_vial"]),
        ("effect (registry)", "entity/registry/SistersEntityRegistry.java", ["gneteya_bone_barrier", "tryaseya_trembling_zone"]),
        ("projectile (registry)", "losthalls/HallsBolt.java", ["halls_bolt"]),
        ("projectile (registry)", "karachun/NightContent.java", ["karachun_blade"]),
        ("projectile (registry)", "entity/registry/SistersEntityRegistry.java", ["ledeya_frost_bolt", "neveya_death_bolt", "tryaseya_fever_bolt"]),
        ("projectile (registry)", "mor/MorContent.java", ["mor_bolt", "mor_flask_projectile"]),
        ("effect (registry)", "mor/MorContent.java", ["mor_zone"]),
        ("projectile (registry)", "morozko/FrostContent.java", ["morozko_ice_bolt", "morozko_icicle"]),
        ("projectile (registry)", "posad/boss/ShackledSickleContent.java", ["mytar_shackled_sickle_projectile"]),
        ("effect (registry)", "navya/NavyaContent.java", ["navya_attack_roots"]),
        ("projectile (registry)", "navya/NavyaContent.java", ["navya_shot"]),
        ("projectile (registry)", "ninemor/NineMorContent.java", ["nine_mor_shot"]),
        ("effect (registry)", "ninemor/NineMorContent.java", ["nine_mor_skill_effect"]),
        ("effect (registry)", "content/runes/RuneVisual.java", ["rune_visual"]),
        ("effect (registry)", "registry/ModEntities.java", ["serpent_projection"]),
        ("projectile (registry)", "winterboss/ShipCaptainContent.java", ["ship_captain_axe"]),
    ])
    for mode, source, ids in groups:
        if source not in sources:
            errors.append(f"missing reviewed alternate route: {source}")
        for ident in ids:
            if ident not in registered:
                errors.append(f"unregistered alternate route: {ident}")
            if ident in alternate:
                errors.append(f"duplicate alternate role: {ident}")
            if mode.endswith("(registry)") and source not in registered.get(ident, ()):
                errors.append(f"registry owner changed: {ident}")
            alternate[ident] = {"mode": mode, "source": source}

    # Creation/source evidence for other routes: not a claim that the call is reachable.
    # These are candidates for reviewing scripted encounters, quests, summons and helpers.
    candidates = {}
    evidence = defaultdict(set)
    for path, source in sources.items():
        if path.startswith("client/"):
            continue
        for token in re.findall(r'\b([A-Z][A-Z_0-9]+)\s*\.get\(\)\s*\.create\(', source):
            evidence[token.lower()].add(path)
        if "addFreshEntity(" in source or "finalizeSpawn(" in source:
            for ident in re.findall(r'"(?:slavicmyths:)?([a-z0-9_]+)"', source):
                evidence[ident].add(path)
    for ident, owners in sorted(registered.items()):
        if ident not in routes and ident not in alternate:
            candidates[ident] = {"registry": sorted(owners),
                                 "creation_candidates": sorted(evidence[ident]-owners)}
    if candidates:
        errors.append("Review new entity roles: " + ", ".join(sorted(candidates)))
    water = sources["entity/creatures/water/WaterSpirit.java"]
    if not all(token in water for token in ("boolean checkSpawnObstruction(", "FluidTags.WATER",
            "world.isUnobstructed(this)&&world.noCollision(this)", "super.checkSpawnObstruction(world)",
            "int decreaseAirSupply(int air){return getMaxAirSupply();}")):
        errors.append("water spirit regression: wet placement, collision, dry fallback or breathing missing")
    return {"registry_ids": sorted(registered), "biome_spawn_routes": dict(sorted(routes.items())),
            "native_structures": structure_rows, "reviewed_alternate_routes": dict(sorted(alternate.items())),
            "other_registry_routes_to_review": candidates,
            "errors": errors}



def linear_candidate(seed, gx, gz, placement):
    """Legacy random spread, including Java nextInt rejection for non-powers of two."""
    step = placement["spacing"]
    bound = step - placement["separation"]
    state = (seed + gx*341873128712 + gz*132897987541 + placement["salt"]) ^ 25214903917

    def draw():
        nonlocal state
        while True:
            state = (state*25214903917 + 11) & ((1 << 48)-1)
            bits = state >> 17
            if bound & (bound-1) == 0:
                return bound*bits >> 31
            if bits - bits % bound + bound-1 < 1 << 31:
                return bits % bound

    return gx*step + draw(), gz*step + draw()


def regional_survey():
    """Homogeneous biome, before terrain, general structures and actual boss activation."""
    import random
    sizes = (1000, 3000, 5000, 10000)
    seeds = random.Random(20261228).sample(range(-2**60, 2**60), 64)
    groups = [
        (10, ["four_winds_palace", "sun_temple", "lost_oasis", "indrik_lair", "desert_trial_dungeon"]),
        (14, ["malachite_kingdom", "badlands_mountain_mine", "basilisk_temple", "badlands_trial_dungeon"]),
        (0, ["winter_trial_dungeon"]), (0, ["savanna_trial_dungeon"])]
    print("Mean regional candidates before terrain and unrelated structures:", *sizes)
    for radius, names in groups:
        counts = defaultdict(int)
        placements = {name: read(DATA/"worldgen/structure_set"/(name+".json"))["placement"] for name in names}
        for seed in seeds:
            prior = set()
            for name, placement in placements.items():
                if (placement["type"] != "minecraft:random_spread" or placement.get("spread_type", "linear") != "linear"
                        or placement.get("frequency", 1) != 1 or "exclusion_zone" in placement):
                    raise ValueError(f"Unsupported survey placement: {name}")
                step = placement["spacing"]
                edge = (max(sizes)+31)//32 + radius
                cells = range(-edge//step, edge//step+1)
                points = {linear_candidate(seed, i, j, placement) for i in cells for j in cells}
                for x, z in points:
                    if any(abs(a-x) <= radius and abs(b-z) <= radius for a, b in prior):
                        continue
                    for size in sizes:
                        if all(-size//2 <= c*16+8 < size//2 for c in (x, z)):
                            counts[name, size] += 1
                # Priority tests consider all higher-ranked candidates, even rejected ones.
                prior.update(points)
        for name in names:
            print(name, *(round(counts[name, size]/len(seeds), 2) for size in sizes))
            if counts[name, max(sizes)] < 10*len(seeds):
                raise ValueError(f"Regional grid starvation: {name}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--report", type=Path, help="Optional detailed inventory JSON")
    parser.add_argument("--survey", action="store_true", help="Compare regional candidate grids on 64 seeds")
    args = parser.parse_args()
    report = audit()
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, ensure_ascii=False)+"\n", encoding="utf-8")
    print(f"Source registry IDs: {len(report['registry_ids'])}; "
          f"biome spawn IDs: {len(report['biome_spawn_routes'])}; "
          f"native structures: {len(report['native_structures'])}; "
          f"reviewed alternate routes: {len(report['reviewed_alternate_routes'])}; "
          f"other IDs to review: {len(report['other_registry_routes_to_review'])}")
    for error in report["errors"]:
        print("ERROR:", error)
    if report["errors"]:
        raise SystemExit(1)
    if args.survey:
        regional_survey()


if __name__ == "__main__":
    main()
