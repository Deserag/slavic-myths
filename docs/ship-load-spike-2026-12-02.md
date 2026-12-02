# Ship load spike — 2026-12-02

## Method

Isolated worktree at `work/physics-spike/repo`, based on `3c1ad2b4f`. No production code, Gradle dependency or player save changed. A temporary modification to the Ocean26 GameTest fixture held the helm forward until tick 87, sampled the server's `MinecraftServer.getTickTimesNanos()` ring for the latest 50 ticks at tick 90, then completed the existing voyage assertions. An empty GameTest sampled the same 50-tick window. Each profile was run three times in a fresh Gradle JVM, with identical test source and world directory. Each of the six runs passed all 34 required tests. Profiles: native Slavic Myths; native Slavic Myths plus Create 6.0.10 and Sable 2.0.6. Minecraft 1.21.1 / NeoForge 21.1.255 / Java 21, same Windows host.

Numbers below are **medians across three runs** of each run's 50-tick statistic, in milliseconds. Heap is instantaneous used Java heap at the sampling point, not peak memory. The run order and shared GameTest world can affect cache, GC, and neighboring test activity; this is a screening measurement, not a controlled production benchmark.

| Scenario | Native mean / median / p95 / max | Create + Sable mean / median / p95 / max | Native / modded heap MiB |
| --- | ---: | ---: | ---: |
| Empty test | 0.360 / 0.332 / 0.492 / 0.553 | 0.444 / 0.422 / 0.644 / 0.827 | 535 / 707 |
| I small, moving | 6.440 / 6.100 / 16.666 / 23.122 | 7.660 / 6.240 / 15.695 / 21.419 | 502 / 926 |
| II medium, moving | 3.284 / 1.809 / 14.220 / 14.990 | 4.365 / 2.187 / 20.020 / 22.830 | 678 / 806 |
| III large, moving | 15.515 / 8.728 / 52.271 / 53.111 | 23.221 / 10.388 / 60.827 / 108.181 | 649 / 754 |
| III full, moving | 26.003 / 18.083 / 59.197 / 190.738 | 31.935 / 18.477 / 69.603 / 334.863 | 777 / 772 |
| III damaged, moving | 18.661 / 9.021 / 57.383 / 98.842 | 19.523 / 8.618 / 66.567 / 359.393 | 756 / 950 |
| IV full, moving | 46.454 / 35.451 / 82.158 / 210.991 | 51.674 / 39.885 / 94.020 / 340.944 | 509 / 772 |

The IV full scenario is the heaviest in this fixture. Its mean MSPT ranged from 43.146–48.929 native and 46.425–55.983 with Create/Sable across the three runs. Modded mean MSPT was higher in most scenarios; one run per scenario is insufficient to attribute that difference to a specific mod or ship operation. The modded profile still uses the **native** ship implementation; no Sable sub-level was assembled.

## Coverage limits

- PASS: server tick-duration sample (mean, median, p95, max) and instantaneous Java heap for the listed scenarios; six complete GameTest runs.
- NOT_RUN: client FPS/frame time, real TPS under player load, network byte rate, collision and block-check counters, rebuild latency, two simultaneous large ships, multiple live players, added cargo-block stress, Sable-backed ship movement.
- The empty test is a GameTest level after other batches, so its value is a local idle reference, not a fresh-world baseline. Tick time includes all server work in the test level; it does not isolate the ship's own CPU cost.

Raw logs remain in the ignored `work/physics-spike/ship-perf-*.log` files in this workspace. The temporary measurement code remains only in the detached worktree.
