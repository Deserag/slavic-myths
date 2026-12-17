#!/usr/bin/env python3
"""Local QA orchestrator: no automatic upload, no release packaging."""
import argparse
import datetime as dt
import json
import os
import platform
import re
import shutil
import signal
import subprocess
import sys
import time
import uuid
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "qa/output"
try:
    import psutil
except ImportError:
    psutil = None

MIN_START_FREE = 2 * 1024**3
MIN_RUNNING_FREE = 512 * 1024**2
START_RAM_LIMIT = 85.0
RUN_RAM_LIMIT = 95.0

def memory_blocked(percent, available, running=False):
    return percent >= (RUN_RAM_LIMIT if running else START_RAM_LIMIT) or available < (MIN_RUNNING_FREE if running else MIN_START_FREE)

def memory_state():
    vm = psutil.virtual_memory()
    return vm.percent, vm.available

def gradle(*args):
    wrapper = "gradlew.bat" if os.name == "nt" else "./gradlew"
    return [wrapper, "--no-daemon", "--console=plain", *args]

def launch_command(cmd, windows):
    if not windows or not cmd[0].lower().endswith(".bat"):
        return cmd
    # Pass a raw CreateProcess command line: cmd.exe does not understand
    # the backslash-escaped quotes produced by a second list2cmdline pass.
    return 'cmd.exe /d /s /c "' + subprocess.list2cmdline(cmd) + '"'

def py(path, *args):
    return [sys.executable, path, *args]

def native(prop, task, directory):
    return (gradle("-P" + prop, task), "native", directory, 1800)

def offline(*args):
    return (gradle(*args), "exit", None, 1800)

def script(path, *args):
    return (py(path, *args), "exit", None, 900)

DIMENSION_CASES = [
    ("overworld-alt-a", "overworld", 5821555, 0, 0),
    ("overworld-alt-b", "overworld", 20261205, 0, 0),
    ("overworld-far-a", "overworld", 5821555, 128, -128),
    ("overworld-far-b", "overworld", 20261205, -128, 128),
    ("nether-center", "the_nether", 30001, 0, 0),
    ("nether-east", "the_nether", 5821555, 64, 0),
    ("nether-west", "the_nether", 20261205, -64, 0),
    ("end-center", "the_end", 30001, 0, 0),
    ("end-outer-a", "the_end", 5821555, 128, 128),
    ("end-outer-b", "the_end", 20261205, -128, 128),
]

WITNESS_CASES = [("broken_nether_bridge", "the_nether"), ("nether_watchpost", "the_nether"), ("nether_posad", "the_nether"), ("zharenitsa_arena", "the_nether"), ("great_lighthouse", "the_end"), ("star_observatory", "the_end"), ("sirin_palace", "the_end"), ("dragon_mother_island", "the_end")]

WITNESS_RETRIES = [("nether_watchpost", "the_nether", 5821555), ("sirin_palace", "the_end", 5821555), ("dragon_mother_island", "the_end", 20261205), ("star_observatory", "the_end", 30001)]
SOAK_CASES = [("smoke-4",4,600),("hour-4",4,72000),("hour-16",16,72000),("two-hour-8",8,144000)]

def catalog(run):
    result = {
        "inventory-tools": script("tools/audit/repository_tool_inventory.py"),
        "inventory-data": script("tools/refactoring/repository_data_inventory.py"),
        "build": offline("build"),
        "resources": script("tools/verify_current_resources.py"),
        "book": offline("-I", "tools/book-offline.gradle", "checkBookOffline"),
        "weapon-catalog": offline("-PbarrelOfflineCheck", "-I", "tools/refactoring/weapon-audit.gradle", "exportWeaponPresentationOffline"),
        "weapon-assets": script("tools/weapon_presentation_check.py", "--built-jar"),
        "weapon-qa-selftest": script("qa/07-visual/weapons/weapon_visual_selftest.py"),
        "weapon-geometry": (py("qa/07-visual/weapons/weapon_visual.py", "geometry", "--strict-geometry", "--bundle", str(run / "weapon-geometry" / "visual-evidence.zip")), "exit", None, 1800),
        "weapon-visual-smoke": (py("qa/07-visual/weapons/weapon_visual.py", "regression", "--batch-size", "3", "--id", "div_claws", "--id", "polkan_axe", "--id", "div_staff", "--id", "finist_bow", "--id", "serpent_crossbow", "--id", "volcanic_heart_flail", "--bundle", str(run / "weapon-visual-smoke" / "visual-evidence.zip")), "weapon-visual", None, 7200),
        "weapon-visual-regression": (py("qa/07-visual/weapons/weapon_visual.py", "regression", "--batch-size", "5", "--bundle", str(run / "weapon-visual-regression" / "visual-evidence.zip")), "weapon-visual", None, 28800),
        "soul-progression": script("tools/soul-progression/verify.py"),
        "runes": offline("-PruneReworkOfflineCheck", "-PruneFoundationOfflineCheck", "-PrareRuneOfflineCheck", "verifyRuneRework", "verifyRuneFoundation", "verifyRareRunes"),
        "storage": offline("-PstorageOverhaulOfflineCheck", "verifyStorageOperationsOffline", "verifyStorageOverhaulResources"),
        "armor-runes": offline("-ParmorOfflineCheck", "verifyArmorRunes"),
        "weapons": native("weaponRuntimeCheck", "runWeaponChecks", "run-weapons-1321"),
        "armor-fixture": script("tools/prepare_armor287_audit_fixture.py"),
        "armor": native("armor287Check", "runArmor287Checks", "run-armor287-20261026"),
        "accessories": native("accessories278Check", "runAccessories278Checks", "run-accessories278-20261025"),
        "artifacts-fixture": script("qa/03-equipment/prepare_artifacts_fixture.py"),
        "artifacts": native("artifacts284Check", "runArtifacts284Checks", "run-artifacts284-20261025"),
        "classes": native("unifiedClassGameCheck", "runUnifiedClassGameChecks", "run-unified-class-qa"),
        "combat": native("combatRuntimeCheck", "runCombatFixes", "run-combat-1344"),
        "bosses": native("bossReworkCheck", "runBossReworkChecks", "run-boss-rework-checks"),
        "boss-rewards": native("bossRewardAuditCheck", "runBossRewardAuditTests", "run-boss-reward-audit"),
        "nether-bosses": native("netherBossCheck", "runNetherBossChecks", "run-netherboss-isolated"),
        "effects-load": (gradle("-PtemporaryQaLoad", "-PtemporaryQaDir=" + str((run / "world-effects").relative_to(ROOT)), "runTemporaryQaLoad"), "load", str((run / "world-effects").relative_to(ROOT)), 1200),
    }
    for name, extra in (("end-fps", []), ("academy-fps", ["-PacademyStageTwo"])):
        directory = run / ("world-" + name)
        result[name] = (gradle("-I", "tools/end-gallery/gallery.init.gradle", "-PbossVisuals", "-PendGalleryDir=" + str(directory.relative_to(ROOT)), *extra, "runClient"), "client", str(directory), 3600)
    directory = run / "world-inventory-icons"
    # Keep Gradle and the isolated client within a modest combined memory budget.
    result["inventory-icons"] = (gradle("--max-workers=1", "-Dorg.gradle.jvmargs=-Xmx1280m -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8", "-PwithoutJei", "-I", "tools/end-gallery/gallery.init.gradle", "-PinventoryIcons", "-PendGalleryDir=" + str(directory.relative_to(ROOT)), "runClient"), "icons", str(directory), 1800)
    # Each performance shard is an independent JVM and disposable world.
    profiles = [
        ("perf-ships", "ocean26Checks", ["-Pocean26Check"], "profile-native"),
        ("perf-swim", "marineArmorTests", ["-PmarineArmorCheck"], "profile-native"),
        ("perf-water-combat", "pharaohkaTests", ["-PpharaohkaCheck"], "profile-native"),
        ("perf-accessories", "accessories278Checks", ["-Paccessories278Check", "-PperfQaAccessorySuite=without-frequency"], "profile-native"),
        ("perf-structure-frequency", "accessories278Checks", ["-Paccessories278Check", "-PperfQaAccessorySuite=frequency-only"], "profile-native"),
        ("perf-accessory-load", "performanceAccessoryLoad", [], "profile-native"),
    ]
    for name, seed, x, z in (
        ("perf-region-near", 30001, 0, 0),
        ("perf-region-east", 30001, 64, 0),
        ("perf-region-west", 30001, -64, 0),
        ("perf-region-distant", 5821555, 128, -128),
    ):
        profiles.append((name, "performanceRegion", [
            "-PperfQaSeed=" + str(seed), "-PperfQaX=" + str(x), "-PperfQaZ=" + str(z),
            "-PperfQaSide=8"], "region"))
    # Four non-overlapping 256-chunk tiles, same seed; one 512x512 block square.
    for x, z in ((0, 0), (16, 0), (0, 16), (16, 16)):
        profiles.append(("perf-large-region-%d-%d" % (x,z), "performanceRegion", [
            "-PperfQaSeed=30001", "-PperfQaX=" + str(x), "-PperfQaZ=" + str(z),
            "-PperfQaSide=16"], "region"))
    for z in range(0,64,16):
        for x in range(0,64,16):
            profiles.append(("perf-scale-%d-%d" % (x,z), "performanceRegion", [
                "-PperfQaSeed=30001", "-PperfQaX=" + str(x), "-PperfQaZ=" + str(z),
                "-PperfQaSide=16"], "region"))
    for label, dimension, seed, x, z in DIMENSION_CASES:
        profiles.append(("perf-dimension-" + label, "performanceRegion", [
            "-PperfQaDimension=minecraft:" + dimension, "-PperfQaSeed=" + str(seed),
            "-PperfQaX=" + str(x), "-PperfQaZ=" + str(z), "-PperfQaSide=16"], "region"))
    for structure, dimension in WITNESS_CASES:
        profiles.append(("perf-witness-" + structure.replace("_","-"), "performanceWitness", [
            "-PperfQaDimension=minecraft:" + dimension, "-PperfQaWitness=" + structure,
            "-PperfQaSeed=30001"], "witness"))
    for structure, dimension, seed in WITNESS_RETRIES:
        profiles.append(("perf-retry-" + structure.replace("_","-"), "performanceWitness", [
            "-PperfQaDimension=minecraft:" + dimension, "-PperfQaWitness=" + structure,
            "-PperfQaSeed=" + str(seed), "-PperfQaWitnessBudget=128", "-PperfQaWitnessRing=16",
            "-PperfQaWitnessPlan=true"], "witness"))
    for name, x, z, side in (("perf-end-sign-crash-chunk",-214,-97,1),("perf-end-sign-crash-neighbors",-218,-101,8)):
        profiles.append((name,"performanceRegion",["-PperfQaDimension=minecraft:the_end","-PperfQaSeed=30001",
            "-PperfQaX="+str(x),"-PperfQaZ="+str(z),"-PperfQaSide="+str(side)],"region"))
    for dimension in ("the_nether", "the_end"):
        for seed in (30001, 5821555, 20261205):
            profiles.append(("perf-survey-"+dimension+"-"+str(seed), "performanceSurvey",
                ["-PperfQaDimension=minecraft:"+dimension, "-PperfQaSeed="+str(seed)], "survey"))
    for label, players, ticks in SOAK_CASES:
        profiles.append(("perf-soak-"+label,"performanceSoak",["-PperfQaPlayers="+str(players),"-PperfQaTicks="+str(ticks)],"soak"))
    for name, profile, extra, kind in profiles:
        directory = str((run / ("world-" + name)).relative_to(ROOT))
        result[name] = (gradle("-I", "qa/08-performance/performance-qa.gradle",
                               "-PperfQaDirectory=" + directory, "-PperfQaRun=" + profile,
                               *extra, "--max-workers=1", "-Dorg.gradle.jvmargs=-Xmx1536M -XX:ActiveProcessorCount=2",
                               "run" + profile[0].upper() + profile[1:]), kind, directory,
                        (12000 if kind=="soak" else 3600))
    directory = run / "world-perf-journey"
    result["perf-journey"] = (py("qa/10-persistence/journey_driver.py", str(directory.relative_to(ROOT))), "journey", str(directory), 4500)
    return result

GROUPS = {
    "quick": ["inventory-tools", "inventory-data", "build", "resources", "book", "weapon-catalog", "weapon-assets"],
    "equipment": ["soul-progression", "runes", "storage", "armor-runes", "weapons", "armor", "accessories", "artifacts", "classes", "combat"],
    "server": ["bosses", "boss-rewards", "nether-bosses", "effects-load"],
    "visual": ["end-fps", "academy-fps", "inventory-icons"],
    "weapon-qa": ["weapon-qa-selftest", "weapon-geometry", "weapon-visual-regression"],
    "performance": ["perf-ships", "perf-swim", "perf-water-combat", "perf-accessories", "perf-structure-frequency", "perf-accessory-load", "perf-region-near", "perf-region-east", "perf-region-west", "perf-region-distant"],
}
GROUPS["performance-large"] = ["perf-large-region-%d-%d" % (x,z) for x,z in ((0,0),(16,0),(0,16),(16,16))]
GROUPS["performance-scale"] = ["perf-scale-%d-%d" % (x,z) for z in range(0,64,16) for x in range(0,64,16)]
GROUPS["performance-dimensions"] = ["perf-dimension-" + c[0] for c in DIMENSION_CASES]
GROUPS["performance-witnesses"] = ["perf-witness-" + c[0].replace("_","-") for c in WITNESS_CASES]
GROUPS["performance-retries"] = ["perf-retry-" + c[0].replace("_","-") for c in WITNESS_RETRIES]+["perf-end-sign-crash-chunk","perf-end-sign-crash-neighbors"]
GROUPS["worldgen-survey"] = ["perf-survey-"+d+"-"+str(s) for d in ("the_nether","the_end") for s in (30001,5821555,20261205)]
GROUPS["performance-soak"] = ["perf-soak-"+c[0] for c in SOAK_CASES]
GROUPS["journey"] = ["perf-journey"]
GROUPS["all"] = GROUPS["quick"] + GROUPS["equipment"] + GROUPS["server"]
DEPS = {"weapon-geometry": ["weapon-qa-selftest"], "weapon-visual-smoke": ["weapon-qa-selftest"], "weapon-visual-regression": ["weapon-qa-selftest"], "resources": ["build"], "weapon-assets": ["build", "weapon-catalog"], "armor": ["armor-fixture"], "artifacts": ["artifacts-fixture"]}
ARTIFACTS = {
    "inventory-tools": ["build/reports/refactoring/repository-tools.json"],
    "inventory-data": ["build/reports/refactoring/repository-data.json"],
    "weapon-catalog": ["build/reports/refactoring/weapon-presentation.json"],
    "weapon-assets": ["build/reports/refactoring/weapon-presentation-result.json"],
}
NATIVE_OK = re.compile(r"All\s+\d+\s+required tests passed|All\s+\d+\s+tests passed|All tests passed", re.I)
METRIC = re.compile(r"QA_EFFECT_LOAD count=(\d+) samples=(\d+) mean_mspt=([\d.]+) max_sample_mspt=([\d.]+) elapsed_ms=([\d.]+)")
FRAME = re.compile(r"END_BOSS_FRAME_TIMES (\S+) trial=(\d+) fps=([\d.]+) mean_ms=([\d.]+) p99_ms=([\d.]+) scenario=(\S+) mspt=([\d.]+|NaN)")

def write_json(path, data):
    tmp = path.with_suffix(".tmp")
    tmp.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    tmp.replace(path)

def git(*args):
    p = subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace")
    return p.stdout.strip() if p.returncode == 0 else None

def expand(names, tests):
    ordered = []
    def add(name):
        for dep in DEPS.get(name, []):
            add(dep)
        if name not in ordered:
            ordered.append(name)
    for name in names:
        for item in GROUPS.get(name, [name]):
            if item not in tests:
                raise ValueError("Unknown test: " + item)
            add(item)
    return ordered

def terminate(p):
    if os.name == "nt":
        subprocess.run(["taskkill", "/PID", str(p.pid), "/T", "/F"], capture_output=True)
    else:
        try:
            os.killpg(p.pid, signal.SIGKILL)
        except ProcessLookupError:
            pass
    try:
        p.wait(timeout=15)
    except subprocess.TimeoutExpired:
        p.kill()

def classify(kind, code, log):
    metrics = {}
    if code != 0:
        if kind == "weapon-visual":
            guard = re.search(r"(?m)^(?:RuntimeError: )?(QA_MEMORY_GUARD: [^\r\n]+)$", log)
            if guard:
                return "ERROR", metrics, guard.group(1)
            timeout = re.search(r"(?m)^(?:RuntimeError: )?(QA_BATCH_TIMEOUT: [^\r\n]+)$", log)
            if timeout:
                return "ERROR", metrics, timeout.group(1)
        return "FAIL", metrics, "Nonzero exit code; see log"
    if kind in ("native", "load", "profile-native") and not NATIVE_OK.search(log):
        return "ERROR", metrics, "No positive GameTest completion marker"
    if kind == "weapon-visual":
        matches = re.findall(r"WEAPON_REGRESSION_CAPTURE_COMPLETE checked=(\d+) art_review=required", log)
        if len(matches) != 1 or int(matches[0]) <= 0:
            return "ERROR", metrics, "No verified complete weapon screenshot receipt"
        metrics.update(checked=int(matches[0]), art_review="REQUIRED")
        return "PASS", metrics, "Capture and state validation passed; visual approval still required"
    if kind == "region":
        matches = re.findall(r"PERF_REGION_COMPLETE checked=(\d+) total=(\d+) starts=(\d+)", log)
        if len(matches) != 1:
            return "ERROR", metrics, "No complete natural region receipt"
        checked, total, starts = map(int, matches[0])
        if checked != total or total <= 0:
            return "ERROR", metrics, "Incomplete region"
        metrics.update(checked=checked, total=total, starts=starts)
    if kind == "load":
        rows = [dict(count=int(n), samples=int(s), mean_mspt=float(m), max_sample_mspt=float(x), elapsed_ms=float(t))
                for n, s, m, x, t in METRIC.findall(log)]
        metrics["effects"] = rows
        if sorted(r["count"] for r in rows) != [0, 16, 64, 128] or any(r["samples"] != 40 for r in rows):
            return "ERROR", metrics, "Incomplete load measurements"
        metrics["over_50ms_smoothed_sample"] = any(r["max_sample_mspt"] > 50 for r in rows)
    if kind == "icons":
        matches = re.findall(r"INVENTORY_ICON_AUDIT_COMPLETE checked=(\d+) total=(\d+) defects=(\d+) suspicious=(\d+)", log)
        if len(matches) != 1:
            return "ERROR", metrics, "No unique complete inventory icon receipt"
        checked, total, defects, suspicious = map(int, matches[0])
        if checked != total or total <= 0 or defects + suspicious > total:
            return "ERROR", metrics, "Incomplete or inconsistent icon audit"
        metrics.update(checked=checked, total=total, defects=defects, suspicious=suspicious)
        return ("FAIL" if defects else "PASS"), metrics, "GUI audit: %d definite defects, %d visual candidates" % (defects, suspicious)
    if kind == "soak":
        if len(re.findall(r"QA_SOAK_COMPLETE players=\d+ ticks=\d+", log)) != 1:
            return "ERROR", metrics, "Missing complete dedicated server soak receipt"
    if kind == "survey":
        if len(re.findall(r"QA_WORLD_SURVEY_COMPLETE sets=\d+ cells=\d+", log)) != 1:
            return "ERROR", metrics, "Missing complete native survey receipt"
    if kind == "witness":
        completed = re.findall(r"QA_NATIVE_WITNESS_COMPLETE structure=slavicmyths:[a-z_]+ footprint=\d+", log)
        exhausted = re.findall(r"QA_NATIVE_WITNESS_INCOMPLETE slavicmyths:[a-z_]+ NO_VALID_NATIVE_START within (\d+) bounded candidates", log)
        if not completed and len(exhausted) == 1:
            return "INCONCLUSIVE", {"bounded_candidates": int(exhausted[0])}, "No valid native start within fixed candidate budget"
        if len(completed) != 1:
            return "ERROR", metrics, "Missing native structure witness completion"
    if kind == "journey":
        if len(re.findall(r"JOURNEY_QA_COMPLETE stages=4 reopened=1", log)) != 1:
            return "ERROR", metrics, "No unique complete journey and reopen receipt"
    if kind == "client":
        rows = [dict(entity=e, trial=int(t), fps=float(f), mean_ms=float(m), p99_ms=float(p), scenario=s,
                     mspt=None if z == "NaN" else float(z)) for e,t,f,m,p,s,z in FRAME.findall(log)]
        metrics["frames"] = rows
        if "END_BOSS_VISUAL_COMPLETE" not in log or not rows:
            return "ERROR", metrics, "No complete client probe"
    return "PASS", metrics, "Executed; performance is observational, not a balance/visual acceptance"

def execute(name, spec, run):
    cmd, kind, game_dir, timeout = spec
    folder = run / name
    folder.mkdir()
    log = folder / "console.log"
    start = time.monotonic()
    epoch = time.time()
    status, reason, code, metrics = "ERROR", "", None, {}
    peak_rss = None
    samples = []
    p = None
    critical = 0
    pressure = False
    last_progress = -10
    try:
        with log.open("wb") as stream, (folder / "system-samples.jsonl").open("a", encoding="utf-8", buffering=1) as journal:
            # A Windows batch wrapper needs cmd.exe; all arguments originate in this manifest.
            launch = launch_command(cmd, os.name == "nt")
            p = subprocess.Popen(launch, cwd=ROOT, stdout=stream, stderr=subprocess.STDOUT,
                                 start_new_session=os.name != "nt",
                                 creationflags=subprocess.CREATE_NEW_PROCESS_GROUP if os.name == "nt" else 0)
            while p.poll() is None:
                elapsed = time.monotonic() - start
                percent, available = memory_state()
                if kind in ("region", "journey", "witness", "soak", "survey"):
                    # Never suspend a JVM mid-tick. Tell the region scheduler not
                    # to issue another ticket, let the current chunk finish/release.
                    flag = ROOT / game_dir / "diagnostics/pressure.flag"
                    high = percent >= 90 or available < 1024**3
                    recovered = percent < 85 and available >= 2 * 1024**3
                    if high and not pressure:
                        flag.parent.mkdir(parents=True, exist_ok=True)
                        flag.touch()
                        pressure = True
                        print("  REGION_PRESSURE pause new chunks (RAM %.1f%%)" % percent, flush=True)
                    elif recovered and pressure:
                        flag.unlink(missing_ok=True)
                        pressure = False
                        print("  REGION_PRESSURE resume (RAM %.1f%%)" % percent, flush=True)
                critical = critical + 1 if memory_blocked(percent, available, running=True) else 0
                if critical >= 2:
                    terminate(p)
                    raise RuntimeError("QA_MEMORY_GUARD: RAM %.1f%%, available %.0f MiB" % (percent, available / 2**20))
                if elapsed - last_progress >= 10:
                    print("  %s %.0fs | RAM %.1f%% | free %.0f MiB | peak tree %.0f MiB" %
                          (name, elapsed, percent, available / 2**20, (peak_rss or 0) / 2**20), flush=True)
                    last_progress = elapsed
                if elapsed > timeout:
                    terminate(p)
                    raise TimeoutError("Test exceeded %s seconds" % timeout)
                if psutil:
                    try:
                        root = psutil.Process(p.pid)
                        processes = [root] + root.children(recursive=True)
                        rss = 0
                        for proc in processes:
                            try:
                                rss += proc.memory_info().rss
                            except psutil.Error:
                                pass
                        peak_rss = max(peak_rss or 0, rss)
                        samples.append({"elapsed_s": round(time.monotonic() - start, 2), "process_tree_rss_bytes": rss,
                                        "system_cpu_percent": psutil.cpu_percent(), "system_ram_percent": percent,
                                        "system_ram_available_bytes": available})
                        journal.write(json.dumps(samples[-1]) + "\n")
                        journal.flush()
                    except psutil.Error:
                        pass
                time.sleep(1)
            code = p.returncode
        status, metrics, reason = classify(kind, code, log.read_text(encoding="utf-8", errors="replace"))
    except KeyboardInterrupt:
        if p and p.poll() is None:
            terminate(p)
        reason = "Interrupted by operator"
    except Exception as exc:
        if p and p.poll() is None:
            terminate(p)
        reason = repr(exc)
    if game_dir:
        source = ROOT / game_dir
        for rel in ("logs/latest.log", "logs/debug.log"):
            src = source / rel
            if src.is_file() and src.stat().st_mtime >= epoch - 1:
                shutil.copy2(src, folder / src.name)
        if kind in ("region", "profile-native", "witness", "soak", "survey"):
            diagnostic = source / "diagnostics"
            for filename in ("ticks.jsonl", "tick-summary.json", "profile.jfr", "region.json", "accessory-load.json", "native-witness.json", "soak.json", "native-survey.json"):
                src = diagnostic / filename
                if src.is_file():
                    shutil.copy2(src, folder / filename)
            if status == "INCONCLUSIVE" and kind == "witness":
                try:
                    witness=json.loads((folder/"native-witness.json").read_text(encoding="utf-8"))
                    params=dict(arg[2:].split("=",1) for arg in cmd if arg.startswith("-P") and "=" in arg)
                    count=metrics["bounded_candidates"]
                    if (witness["complete"] or witness["error"]!=f"NO_VALID_NATIVE_START within {count} bounded candidates"
                            or witness["structure"]!="slavicmyths:"+params["perfQaWitness"]
                            or witness["dimension"]!=params["perfQaDimension"] or witness["seed"]!=int(params["perfQaSeed"])
                            or witness["candidates"]!=count or witness["owner"] is not None
                            or any(row["valid_start"] for row in witness["attempts"])
                            or (not witness["preflight"] and len(witness["attempts"])!=count)
                            or (witness["preflight"] and witness["plan_rejected"]+len(witness["attempts"])!=count)):
                        raise ValueError("Invalid bounded no-start receipt")
                    metrics["native_witness"]=witness
                except (OSError,KeyError,TypeError,ValueError) as exc:
                    status,reason="ERROR",str(exc)
            if status == "PASS":
                try:
                    data = json.loads((folder / "tick-summary.json").read_text(encoding="utf-8"))
                    if data["ticks"] <= 0 or not (folder / "profile.jfr").is_file() or not (folder / "profile.jfr").stat().st_size:
                        raise ValueError("Missing complete tick/JFR profile")
                    metrics["tick_summary"] = data
                    if kind == "survey":
                        import importlib.util
                        module_path = ROOT / "qa/05-worldgen/validate_survey.py"
                        module_spec = importlib.util.spec_from_file_location("validate_survey", module_path)
                        module = importlib.util.module_from_spec(module_spec)
                        module_spec.loader.exec_module(module)
                        params = dict(arg[2:].split("=",1) for arg in cmd if arg.startswith("-P") and "=" in arg)
                        survey = json.loads((folder/"native-survey.json").read_text(encoding="utf-8"))
                        metrics["survey"] = module.validate(survey, params["perfQaDimension"], int(params["perfQaSeed"]))
                        reason = "Native bounded survey receipt complete; rare absent types remain INCONCLUSIVE"
                    if kind == "soak":
                        soak = json.loads((folder/"soak.json").read_text(encoding="utf-8"))
                        params = dict(arg[2:].split("=",1) for arg in cmd if arg.startswith("-P") and "=" in arg)
                        target,players=int(params["perfQaTicks"]),int(params["perfQaPlayers"])
                        windows=soak["windows"]
                        if (not soak["complete"] or soak.get("error") or soak["players"]!=players
                                or soak["target_ticks"]!=target or soak["sampled_ticks"]!=target
                                or sum(w["ticks"] for w in windows)!=target or not windows
                                or any(w["min_player_tick_delta"]<w["ticks"]-1 for w in windows)
                                or soak["elapsed_seconds"]<target*.04 or soak["remaining_fixtures"]!=0
                                or soak["recovery_ticks"]!=200):
                            raise ValueError("Incomplete real-time dedicated server soak")
                        metrics["soak"]=soak
                    if kind == "witness":
                        witness = json.loads((folder / "native-witness.json").read_text(encoding="utf-8"))
                        params = dict(arg[2:].split("=",1) for arg in cmd if arg.startswith("-P") and "=" in arg)
                        points = [(c["x"],c["z"]) for c in witness["footprint"]]
                        box = witness["bounds"]
                        expected = {(x,z) for x in range(box[0]//16,box[3]//16+1) for z in range(box[2]//16,box[5]//16+1)}
                        if (not witness["complete"] or witness.get("error") or witness["structure"] != "slavicmyths:"+params["perfQaWitness"]
                                or witness["dimension"] != params["perfQaDimension"] or witness["seed"] != int(params["perfQaSeed"])
                                or witness["pieces"]<1 or not points or len(points)!=len(set(points)) or set(points)!=expected
                                or witness["referencing_chunks"]<=0):
                            raise ValueError("Incomplete native structure witness")
                        metrics["native_witness"] = witness
                    if name == "perf-accessory-load":
                        load = json.loads((folder / "accessory-load.json").read_text(encoding="utf-8"))
                        expected = ["empty_1", "equipped_1", "empty_4", "equipped_4", "empty_8", "equipped_8", "cleanup_recovery"]
                        rows = load["results"]
                        if (not load["complete"] or load.get("error") or
                                [r["scenario"] for r in rows] != expected or
                                any(r["samples"] != 600 for r in rows) or
                                load["samples_per_case"] != 600):
                            raise ValueError("Incomplete paired accessory load")
                        metrics["accessory_load"] = rows
                    if kind == "region":
                        region = json.loads((folder / "region.json").read_text(encoding="utf-8"))
                        if (not region["complete"] or region.get("error") or
                                region["completed_chunks"] != metrics["checked"] or
                                region["expected_chunks"] != metrics["total"] or
                                len(region["chunks"]) != metrics["checked"] or
                                len({(c["x"],c["z"]) for c in region["chunks"]}) != metrics["checked"] or
                                len(region["native_starts"]) != metrics["starts"]):
                            raise ValueError("Incomplete or inconsistent region JSON")
                        params = dict(arg[2:].split("=", 1) for arg in cmd if arg.startswith("-P") and "=" in arg)
                        x,z,side = (int(params.get("perfQaX",0)),int(params.get("perfQaZ",0)),int(params.get("perfQaSide",8)))
                        expected_points = {(i,j) for i in range(x,x+side) for j in range(z,z+side)}
                        if (region["dimension"] != params.get("perfQaDimension","minecraft:overworld")
                                or region["seed"] != int(params.get("perfQaSeed",30001))
                                or region["chunk_bounds"] != [x,z,x+side-1,z+side-1]
                                or {(c["x"],c["z"]) for c in region["chunks"]} != expected_points):
                            raise ValueError("Wrong dimension, seed or target coordinates")
                        metrics["dimension"] = region["dimension"]
                        metrics["region_bounds"] = region["block_bounds"]
                        metrics["seed"] = region["seed"]
                        metrics["pressure_wait_ticks"] = region["pressure_wait_ticks"]
                except (OSError, KeyError, TypeError, ValueError) as exc:
                    status, reason = "ERROR", str(exc)
        if kind == "journey":
            for filename in ("journey.json", "journey.jfr", "journey-restart.jfr", "journey-checkpoint.json"):
                src = source / filename
                if src.is_file():
                    shutil.copy2(src, folder / filename)
            if status == "PASS":
                try:
                    data = json.loads((folder / "journey.json").read_text(encoding="utf-8"))
                    expected = [("swim",600),("run",600),("flight",600),("soak",6000)]
                    if (not data["complete"] or data.get("error") or not data["reopened"] or
                            [(r["stage"],r["ticks"]) for r in data["stages"]] != expected or
                            not all(r["distance_blocks"] > 0 for r in data["stages"]) or
                            not data["flight_revoked"] or not data["process_restart"] or not (folder/"journey.jfr").stat().st_size or not (folder/"journey-restart.jfr").stat().st_size):
                        raise ValueError("Incomplete real-client journey receipt")
                    metrics["journey"] = data
                except (OSError, KeyError, TypeError, ValueError) as exc:
                    status, reason = "ERROR", str(exc)
        if kind == "icons":
            receipt = source / "inventory-icons.json"
            if receipt.is_file() and receipt.stat().st_mtime >= epoch - 1:
                shutil.copy2(receipt, folder / receipt.name)
                try:
                    data = json.loads(receipt.read_text(encoding="utf-8"))
                    if status in ("PASS", "FAIL") and "checked" in metrics:
                        ids = [row["id"] for row in data["items"]]
                        actual_defects = sum(row["status"] in ("RENDER_EXCEPTION", "MISSING_BAKED_MODEL", "NO_VISIBLE_PIXELS") for row in data["items"])
                        actual_suspicious = sum(row["status"].startswith("SUSPECT_") for row in data["items"])
                        if (not data["complete"] or data.get("error") or
                                len(ids) != len(set(ids)) or len(ids) != metrics["total"] or
                                actual_defects != metrics["defects"] or actual_suspicious != metrics["suspicious"] or
                                any(data[k] != metrics[k] for k in ("checked", "total", "defects", "suspicious"))):
                            raise ValueError("Inconsistent inventory icon JSON receipt")
                except (KeyError, TypeError, ValueError) as exc:
                    status, reason = "ERROR", str(exc)
            elif "checked" in metrics:
                status, reason = "ERROR", "Missing inventory-icons.json"
            pages = source / "inventory-icon-pages"
            if pages.is_dir():
                shutil.copytree(pages, folder / pages.name, dirs_exist_ok=True)
        crashes = source / "crash-reports"
        if crashes.is_dir():
            for src in crashes.glob("*.txt"):
                if src.stat().st_mtime >= epoch - 1:
                    shutil.copy2(src, folder / src.name)
    for rel in ARTIFACTS.get(name, []):
        src = ROOT / rel
        if src.is_file() and src.stat().st_mtime >= epoch - 1:
            shutil.copy2(src, folder / src.name)
    if samples:
        write_json(folder / "system-samples.json", samples)
    entry = dict(name=name, status=status, reason=reason, exit_code=code, seconds=round(time.monotonic()-start, 2),
                 command=cmd, metrics=metrics, peak_process_tree_rss_bytes=peak_rss, system_sampling=bool(samples))
    write_json(folder / "result.json", entry)
    return entry

def self_test():
    assert expand(["weapon-assets", "build"], catalog(OUT / "dummy")) == ["build", "weapon-catalog", "weapon-assets"]
    assert memory_blocked(85, 8 * 1024**3)
    assert memory_blocked(40, 1024**3)
    assert not memory_blocked(84, 3 * 1024**3)
    assert memory_blocked(95, 4 * 1024**3, running=True)
    assert memory_blocked(40, 256 * 1024**2, running=True)
    assert not memory_blocked(94, 1024**3, running=True)
    assert classify("native", 0, "no tests")[0] == "ERROR"
    assert classify("native", 1, "All 2 required tests passed")[0] == "FAIL"
    assert classify("native", 0, "All 2 required tests passed")[0] == "PASS"
    logs = "All 1 required tests passed\n" + "\n".join("QA_EFFECT_LOAD count=%d samples=40 mean_mspt=12.0 max_sample_mspt=14.0 elapsed_ms=2000.0" % n for n in (0,16,64,128))
    assert classify("load", 0, logs)[0] == "PASS"
    assert classify("load", 0, logs.rsplit("\n", 1)[0])[0] == "ERROR"
    assert classify("client", 0, "END_BOSS_VISUAL_COMPLETE")[0] == "ERROR"
    assert classify("weapon-visual", 0, "no receipt")[0] == "ERROR"
    assert classify("weapon-visual", 1, "RuntimeError: QA_MEMORY_GUARD: during batch-001 RAM 96.0%")[0] == "ERROR"
    assert classify("weapon-visual", 1, "RuntimeError: QA_BATCH_TIMEOUT: batch-001")[0] == "ERROR"
    assert "QA_MEMORY_GUARD" in classify("weapon-visual", 1, "RuntimeError: QA_MEMORY_GUARD: before batch-001 RAM 82.0%")[2]
    assert classify("weapon-visual", 0, "WEAPON_REGRESSION_CAPTURE_COMPLETE checked=0 art_review=required")[0] == "ERROR"
    assert classify("weapon-visual", 0, "WEAPON_REGRESSION_CAPTURE_COMPLETE checked=6 art_review=required")[0] == "PASS"
    assert classify("weapon-visual", 1, "WEAPON_REGRESSION_CAPTURE_COMPLETE checked=6 art_review=required")[0] == "FAIL"
    assert classify("icons", 0, "INVENTORY_ICON_AUDIT_COMPLETE checked=3 total=4 defects=0 suspicious=0")[0] == "ERROR"
    assert classify("icons", 0, "INVENTORY_ICON_AUDIT_COMPLETE checked=4 total=4 defects=1 suspicious=1")[0] == "FAIL"
    assert classify("icons", 0, "INVENTORY_ICON_AUDIT_COMPLETE checked=4 total=4 defects=0 suspicious=1")[0] == "PASS"
    assert classify("icons", 0, "")[0] == "ERROR"
    assert classify("region", 0, "PERF_REGION_COMPLETE checked=64 total=64 starts=0")[0] == "PASS"
    assert classify("region", 0, "PERF_REGION_COMPLETE checked=63 total=64 starts=1")[0] == "ERROR"
    assert classify("profile-native", 0, "no tests")[0] == "ERROR"
    assert classify("journey", 0, "")[0] == "ERROR"
    assert classify("journey", 0, "JOURNEY_QA_COMPLETE stages=4 reopened=1")[0] == "PASS"
    assert len(expand(["performance-scale"],catalog(OUT/"dummy")))==16
    assert len(expand(["worldgen-survey"],catalog(OUT/"dummy")))==6
    assert classify("survey",0,"QA_WORLD_SURVEY_COMPLETE sets=4 cells=100")[0]=="PASS"
    assert classify("survey",0,"")[0]=="ERROR"
    assert len(expand(["performance-dimensions"],catalog(OUT/"dummy")))==10
    assert len(expand(["performance-witnesses"],catalog(OUT/"dummy")))==8
    assert len(expand(["performance-retries","performance-soak"],catalog(OUT/"dummy")))==10
    assert classify("soak",0,"QA_SOAK_COMPLETE players=4 ticks=600")[0]=="PASS"
    assert classify("soak",0,"")[0]=="ERROR"
    assert classify("witness",0,"QA_NATIVE_WITNESS_COMPLETE structure=slavicmyths:great_lighthouse footprint=32")[0]=="PASS"
    assert classify("witness",0,"")[0]=="ERROR"
    assert classify("witness",0,"QA_NATIVE_WITNESS_INCOMPLETE slavicmyths:sirin_palace NO_VALID_NATIVE_START within 32 bounded candidates")[0]=="INCONCLUSIVE"
    assert classify("witness",1,"QA_NATIVE_WITNESS_INCOMPLETE slavicmyths:sirin_palace NO_VALID_NATIVE_START within 32 bounded candidates")[0]=="FAIL"
    assert len({tuple(c[1:]) for c in DIMENSION_CASES})==10
    icon_cmd = catalog(OUT / "dummy")["inventory-icons"][0]
    assert "--max-workers=1" in icon_cmd and "-PwithoutJei" in icon_cmd
    assert any(arg.startswith("-Dorg.gradle.jvmargs=-Xmx1280m ") for arg in icon_cmd)
    assert "-PinventoryIcons" in icon_cmd and icon_cmd[-1] == "runClient"
    assert "-PwithoutJei" not in catalog(OUT / "dummy")["end-fps"][0]
    probe = ["gradlew.bat", "--no-daemon", "-Dorg.gradle.jvmargs=-Xmx1280m -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8", "runClient"]
    assert launch_command(probe, True) == 'cmd.exe /d /s /c "gradlew.bat --no-daemon "-Dorg.gradle.jvmargs=-Xmx1280m -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8" runClient"'
    assert launch_command(probe, False) == probe
    assert launch_command(["python.exe", "script.py"], True) == ["python.exe", "script.py"]
    print("Runner self-test PASS")

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("tests", nargs="*", default=["quick"])
    parser.add_argument("--list", action="store_true")
    parser.add_argument("--plan", action="store_true")
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--remaining", type=Path, help="Select unfinished tests from a previous summary; new independent run")
    parser.add_argument("--retry-failed", type=Path, help="Select failed/error tests from a previous summary; new independent run")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return 0
    run = OUT / (dt.datetime.now(dt.timezone.utc).strftime("%Y%m%dT%H%M%SZ") + "-" + uuid.uuid4().hex[:8])
    tests = catalog(run)
    if args.list:
        for group, names in GROUPS.items():
            print(group + ": " + ", ".join(names))
        print("Individual: " + ", ".join(tests))
        return 0
    try:
        if args.remaining and args.retry_failed:
            parser.error("Choose either --remaining or --retry-failed")
        previous = args.remaining or args.retry_failed
        if previous:
            old = json.loads(previous.read_text(encoding="utf-8"))
            states = {row["name"]: row["status"] for row in old["results"]}
            wanted = [name for name in old["selected"] if
                      (states.get(name) in ("FAIL", "ERROR") if args.retry_failed
                       else states.get(name) in (None, "SKIP"))]
            if not wanted:
                print("No matching tests")
                return 0
        else:
            wanted = args.tests
        names = expand(wanted, tests)
    except ValueError as exc:
        parser.error(str(exc))
    if args.plan:
        for name in names:
            print(name, tests[name][0])
        return 0
    if psutil is None:
        parser.error("psutil required for memory protection; install qa/requirements.txt")
    OUT.mkdir(parents=True, exist_ok=True)
    lock = OUT / ".runner.lock"
    if lock.exists() and lock.stat().st_mtime < psutil.boot_time():
        # A previous boot cannot have live children; do not remove same-boot locks.
        lock.unlink()
        print("Recovered stale lock from previous system boot", flush=True)
    try:
        fd = os.open(lock, os.O_CREAT | os.O_EXCL | os.O_WRONLY)
    except FileExistsError:
        parser.error("Another run is active; remove stale lock only after confirming all QA processes stopped.")
    os.write(fd, str(os.getpid()).encode())
    os.close(fd)
    try:
        run.mkdir()
        summary = dict(schema=1, started_utc=dt.datetime.now(dt.timezone.utc).isoformat(),
                       commit=git("rev-parse","HEAD"), git_status=git("status","--porcelain"),
                       environment=dict(platform=platform.platform(), python=sys.version, logical_cpus=os.cpu_count(),
                                        psutil_available=psutil is not None), selected=names, results=[])
        try:
            java = subprocess.run(["java", "-version"], capture_output=True, timeout=15, text=True, errors="replace")
            summary["environment"]["java"] = (java.stderr + java.stdout).strip()
        except (OSError, subprocess.TimeoutExpired) as exc:
            summary["environment"]["java"] = repr(exc)
        write_json(run / "summary.json", summary)
        results = {}
        for index, name in enumerate(names, 1):
            percent, available = memory_state()
            if memory_blocked(percent, available):
                summary["stop_reason"] = "QA_MEMORY_GUARD: before %s RAM %.1f%%, available %.0f MiB" % (name, percent, available / 2**20)
                print(summary["stop_reason"], flush=True)
                break
            blocked = [dep for dep in DEPS.get(name, []) if results.get(dep) != "PASS"]
            if blocked:
                entry = dict(name=name, status="SKIP", reason="Failed prerequisite: " + ", ".join(blocked))
            else:
                print("START [%d/%d]" % (index, len(names)), name, flush=True)
                entry = execute(name, tests[name], run)
            results[name] = entry["status"]
            summary["results"].append(entry)
            write_json(run / "summary.json", summary)
            print(entry["status"], name, entry["reason"], flush=True)
            if entry.get("reason") == "Interrupted by operator" or "QA_MEMORY_GUARD" in entry.get("reason", ""):
                summary["stop_reason"] = entry["reason"]
                break
        for name in names:
            if name not in results:
                summary["results"].append(dict(name=name, status="SKIP", reason=summary.get("stop_reason", "Run interrupted")))
        summary["finished_utc"] = dt.datetime.now(dt.timezone.utc).isoformat()
        write_json(run / "summary.json", summary)
        # Keep test worlds locally, but never include them in the shareable archive.
        archive = str(run) + ".zip"
        temp = str(run) + ".zip.tmp"
        with zipfile.ZipFile(temp, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=1) as bundle:
            bundle.write(run / "summary.json", "summary.json")
            for name in names:
                if (run / name).is_dir():
                    for path in (run / name).rglob("*"):
                        if path.is_file():
                            bundle.write(path, path.relative_to(run).as_posix())
        os.replace(temp, archive)
        print("REPORT:", run / "summary.json", "\nZIP:", archive, flush=True)
        return 0 if all(r["status"] == "PASS" for r in summary["results"]) else 1
    finally:
        lock.unlink(missing_ok=True)

if __name__ == "__main__":
    sys.exit(main())
