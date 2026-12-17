#!/usr/bin/env python3
"""Check scope, progress, production conservation and provisional tick budgets."""
import argparse
import json
import math
from pathlib import Path

def verify(data, groups, ticks):
    errors = []
    def check(condition, message):
        if not condition:
            errors.append(message)
    check(data.get("complete") is True and not data.get("error"), "Incomplete server run: " + str(data.get("error")))
    check(data.get("groups") == groups and data.get("target_ticks") == ticks and data.get("sampled_load_ticks") == ticks, "Incomplete load duration or wrong workload")
    check(data.get("load_seconds", 0) >= ticks * .045, "Server ran faster than normal tick pacing")
    cycles = ticks // 600
    for key, expected in {
        "cycles": cycles, "bread": 4 * groups * cycles, "buckets": 4 * groups * cycles,
        "thread": 16 * groups * cycles, "cloth": 12 * groups * cycles,
        "remaining_mobs": 0, "remaining_stations": 0,
    }.items():
        check(data.get(key) == expected, f"{key}: expected {expected}, got {data.get(key)}")
    rows = data.get("windows", [])
    check([r.get("phase") for r in rows] == ["baseline"] + ["load"] * cycles + ["recovery"], "Missing/reordered sample windows")
    check([r.get("phase_end_tick") for r in rows] == [600] + list(range(600, ticks+1, 600)) + [600], "Wrong window endpoints")
    for r in rows:
        phase = r.get("phase")
        check(r.get("ticks") == 600, "Partial window")
        check(r.get("min_player_tick_delta", -1) >= 599, "Player did not tick")
        check(r.get("mobs") == (16 * groups if phase == "load" else 0), "Wrong mob count")
        check(r.get("stations") == (12 * groups if phase == "load" else 0), "Wrong station count")
        if phase == "load":
            check(r.get("min_mob_tick_delta", -1) >= 599, "Mob not normally ticking")
        for key in ("mean_mspt","p95_mspt","p99_mspt","max_mspt","over_50ms","heap_start_bytes","heap_end_bytes","heap_peak_bytes","gc_ms","gc_count"):
            v = r.get(key)
            check(isinstance(v, (int,float)) and math.isfinite(v) and v >= 0, "Invalid metric " + key)
        if phase in ("load","recovery"):
            # Provisional alpha budget, not a hardware-independent performance guarantee.
            for key, limit in (("mean_mspt",35),("p95_mspt",50),("p99_mspt",100),("over_50ms",30)):
                check(r.get(key,float("inf")) <= limit, f"Budget exceeded {phase}/{r.get('phase_end_tick')} {key}={r.get(key)} > {limit}")
    return errors

if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("groups", type=int)
    p.add_argument("ticks", type=int)
    args = p.parse_args()
    directory = Path(f"qa/output/civil-load-{args.groups}-{args.ticks}/diagnostics")
    data = json.loads((directory / "civil-load.json").read_text())
    errors = verify(data,args.groups,args.ticks)
    jfr = directory / "profile.jfr"
    if not jfr.is_file() or jfr.stat().st_size == 0:
        errors.append("Missing JFR recording")
    summary = {"status":"FAIL" if errors else "PASS","errors":errors,"groups":args.groups,"ticks":args.ticks,
               "worst_load_p95":max((r["p95_mspt"] for r in data["windows"] if r["phase"]=="load"),default=None),
               "worst_load_p99":max((r["p99_mspt"] for r in data["windows"] if r["phase"]=="load"),default=None),
               "worst_load_max":max((r["max_mspt"] for r in data["windows"] if r["phase"]=="load"),default=None),
               "memory_scope":"Observed heap/GC, not proof of no memory leaks"}
    (directory / "verdict.json").write_text(json.dumps(summary,indent=2)+"\n")
    print("CIVIL_LOAD_VERDICT",json.dumps(summary))
    raise SystemExit(bool(errors))
