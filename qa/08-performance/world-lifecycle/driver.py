#!/usr/bin/env python3
"""Normal server exit under active workload, verify on disk and restart the exact same world."""
import argparse
import json
import os
import pathlib
import signal
import subprocess
import time

ROOT = pathlib.Path(__file__).resolve().parents[3]
RUN = ROOT / "qa/output/world-lifecycle"
SERVER = RUN / "server"
DIMS = ("minecraft:overworld", "minecraft:the_nether", "minecraft:the_end")


def require(ok, message):
    if not ok:
        raise RuntimeError(message)


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def validate_initial(d, groups, ticks, seed):
    sites = groups * 3
    require(d["status"] == "READY_TO_CLOSE" and d["seed"] == seed
            and d["groups"] == groups and d["target_ticks"] == d["sampled_ticks"] == ticks,
            "Wrong initial receipt")
    require(d["sites"] == sites and d["mobs"] == sites * 8
            and d["completed_batches"] == sites * (ticks // 600), "Incomplete workload")
    w = d["windows"]
    require([x["end_tick"] for x in w] == list(range(600, ticks+1, 600)), "Incomplete windows")
    for x in w:
        require(x["ticks"] == 600 and x["min_mob_tick_delta"] >= 598 and x["max_loaded_chunks"] >= sites,
                "No real mob/chunk ticking evidence")
        require(0 <= x["mean_mspt"] <= x["max_mspt"] and
                0 <= x["p95_mspt"] <= x["p99_mspt"] <= x["max_mspt"] and
                0 <= x["over_50ms"] <= 600 and x["heap_peak_bytes"] >= x["heap_start_bytes"],
                "Invalid telemetry")
    rows = d["generated"]
    require({x["dimension"] for x in rows} == set(DIMS)
            and len({(x["dimension"], x["x"], x["z"]) for x in rows}) == len(rows)
            and all(x["wait_ms"] >= 0 for x in rows), "Missing independent FULL exploration")
    require(d["elapsed_seconds"] > 0, "Invalid runtime")
    return [x["end_tick"] for x in w if x["mean_mspt"] > 35 or x["p95_mspt"] > 50
            or x["p99_mspt"] > 100 or x["over_50ms"] > 30]


def validate_restart(d, groups, seed):
    sites = groups * 3
    require(d["status"] == "VERIFIED" and d["seed"] == seed
            and d["sites"] == d["unloaded_sites"] == d["recovered_batches"] == sites
            and d["mobs_restored"] == sites * 8 and d["unload_ticks"] > 0,
            "Invalid restart/unload receipt")


def start(phase, groups, ticks):
    spec = read(RUN / "launch.json")
    require(pathlib.Path(spec["directory"]).resolve() == SERVER.resolve(), "Unsafe launch directory")
    env = os.environ.copy()
    env.update(spec["environment"])
    command = list(spec["command"])
    command[1:1] = [
        f"-Dslavicmyths.worldload.groups={groups}",
        f"-Dslavicmyths.worldload.ticks={ticks}",
        f"-XX:StartFlightRecording=settings=profile,disk=true,maxsize=128m,dumponexit=true,filename={RUN / (phase+'.jfr')}",
    ]
    with (RUN / (phase+".log")).open("wb") as stream:
        return subprocess.Popen(command, cwd=SERVER, env=env, stdin=subprocess.DEVNULL,
                                stdout=stream, stderr=subprocess.STDOUT, start_new_session=True)


def wait_clean(p, phase, seconds):
    """Observe receipt and actual process exit; never create a PASS just from a shutdown message."""
    import psutil
    start_at = time.monotonic()
    deadline = start_at + seconds
    marker = RUN / (phase+".json")
    marked_at = None
    peak_rss = 0
    peak_tree_rss = 0
    process = psutil.Process(p.pid)
    while time.monotonic() < deadline:
        if (RUN / "failure.txt").exists():
            raise RuntimeError((RUN / "failure.txt").read_text())
        if marker.is_file() and marked_at is None:
            marked_at = time.monotonic()
        try:
            rss = process.memory_info().rss
            peak_rss = max(peak_rss, rss)
            total = rss
            for child in process.children(recursive=True):
                try:
                    total += child.memory_info().rss
                except psutil.Error:
                    pass
            peak_tree_rss = max(peak_tree_rss, total)
        except psutil.Error:
            pass
        code = p.poll()
        if code is not None:
            require(code == 0 and marker.is_file(), f"{phase} exited {code} without clean receipt")
            require((RUN / (phase+".jfr")).stat().st_size > 0, "No JVM profile")
            log = (RUN / (phase+".log")).read_text(errors="replace")
            require("Saving chunks for level" in log and "Stopping server" in log,
                    "Normal shutdown not witnessed in server log")
            require(not (RUN / "failure.txt").exists(), "Server reported a failure during exit")
            return {"pid":p.pid, "exit":code, "wall_seconds":time.monotonic()-start_at,
                    "shutdown_seconds":max(0,time.monotonic()-(marked_at or time.monotonic())),
                    "peak_rss_bytes":peak_rss, "peak_tree_rss_bytes":peak_tree_rss}
        if marked_at is not None and time.monotonic()-marked_at > 180:
            raise TimeoutError(phase+" clean shutdown exceeded 180 seconds")
        time.sleep(.25)
    raise TimeoutError(phase+" timed out")


def launch(phase, groups, ticks, seconds):
    p = start(phase, groups, ticks)
    try:
        return wait_clean(p, phase, seconds)
    finally:
        if p.poll() is None:
            # Guard only the disposable process group; never count a kill as clean shutdown.
            os.killpg(p.pid, signal.SIGKILL)
            p.wait(timeout=30)


def world_files(groups):
    world = SERVER / "world"
    files = [world / "level.dat"]
    for dim, prefix in enumerate(("", "DIM-1", "DIM1")):
        for i in range(groups):
            filename = f"r.{4+i}.{4+dim}.mca"
            files.extend([world / prefix / "region" / filename, world / prefix / "entities" / filename])
    require(all(p.is_file() and p.stat().st_size > 0 for p in files), "Missing saved site region/entity file")
    return {str(p.relative_to(world)):p.stat().st_size for p in files}


def run(groups, ticks, seed):
    require(not (SERVER/"world").exists() and not (RUN/"initial.json").exists(), "Refusing reused world")
    require(groups in (1,2,3) and 1200 <= ticks <= 72000 and ticks % 600 == 0, "Invalid profile")
    SERVER.mkdir(parents=True, exist_ok=True)
    (SERVER/"eula.txt").write_text("eula=true\n")
    (SERVER/"server.properties").write_text(
        f"server-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nlevel-seed={seed}\n"
        "level-type=minecraft:normal\ngenerate-structures=true\ndifficulty=normal\n"
        "view-distance=4\nsimulation-distance=4\nmax-tick-time=60000\n")
    first = launch("initial",groups,ticks,max(1200,ticks/10+1500))
    data = read(RUN/"initial.json")
    warnings = validate_initial(data,groups,ticks,seed)
    files = world_files(groups)
    print("WORLD_LOAD_CLEAN_CLOSE",json.dumps(first),flush=True)
    (RUN/"resume.flag").write_text("resume\n")
    second = launch("restart",groups,ticks,900)
    recovered = read(RUN/"restart.json")
    validate_restart(recovered,groups,seed)
    crash = SERVER/"crash-reports"
    require(not crash.exists() or not list(crash.glob("*.txt")), "Server crash report found")
    result = {"status":"PASS", "seed":seed, "groups":groups, "target_ticks":ticks,
              "performance_budget":"WARN" if warnings else "WITHIN_PROVISIONAL_BUDGET",
              "budget_exceeded_window_end_ticks":warnings,
              "first_process":first,"second_process":second,"saved_files_bytes":files,
              "initial":data,"recovered":recovered,
              "scope":"Real normally paced dedicated server and native chunk/entity/station ticks, three dimensions. No TCP players, client FPS, full boss combat, or proof of leak-free operation. Performance budget is advisory."}
    (RUN/"result.json").write_text(json.dumps(result,indent=2)+"\n")
    print("WORLD_LOAD_VERIFIED",json.dumps(result),flush=True)


def self_test():
    data = {"status":"READY_TO_CLOSE","seed":30001,"groups":1,"target_ticks":1200,"sampled_ticks":1200,
            "sites":3,"mobs":24,"completed_batches":6,"elapsed_seconds":60,
            "windows":[{"end_tick":t,"ticks":600,"min_mob_tick_delta":600,"max_loaded_chunks":30,
                        "mean_mspt":20,"max_mspt":30,"p95_mspt":25,"p99_mspt":28,
                        "over_50ms":0,"heap_start_bytes":100,"heap_peak_bytes":200} for t in (600,1200)],
            "generated":[{"dimension":d,"x":1,"z":2,"wait_ms":10} for d in DIMS]}
    assert validate_initial(data,1,1200,30001)==[]
    data["windows"][0]["min_mob_tick_delta"]=0
    try:
        validate_initial(data,1,1200,30001)
    except RuntimeError:
        pass
    else:
        raise AssertionError("Unticked entities accepted")
    validate_restart({"status":"VERIFIED","seed":30001,"sites":3,"unloaded_sites":3,
                      "recovered_batches":3,"mobs_restored":24,"unload_ticks":1},1,30001)
    print("WORLD_LOAD_VALIDATOR_SELFTEST PASS")


if __name__ == "__main__":
    p=argparse.ArgumentParser()
    p.add_argument("--self-test",action="store_true")
    p.add_argument("--groups",type=int)
    p.add_argument("--ticks",type=int)
    p.add_argument("--seed",type=int)
    a=p.parse_args()
    if a.self_test:
        self_test()
    else:
        if None in (a.groups,a.ticks,a.seed):
            p.error("groups, ticks and seed required")
        try:
            run(a.groups,a.ticks,a.seed)
        except BaseException:
            for log in RUN.glob("*.log"):
                print("WORLD_LOAD_LOG",log.name,flush=True)
                print("\n".join(log.read_text(errors="replace").splitlines()[-100:]),flush=True)
            raise
