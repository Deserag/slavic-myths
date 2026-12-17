# Производительность

- FPS
- MSPT
- Существа
- Многочасовая нагрузка
- Heap и GC
- Выгрузка чанков
- Частицы
- Массовый бой

Реестр и критерии: [catalog.json](../catalog.json). Дополнительные проверки фиксируются в реестре до реализации.

## CIVIL-LOAD: civilian server load and recovery

`qa-civil-load.yml`: independent normal-paced dedicated server profiles with 1/2/4 simulated players, 16/32/64 resident+wildlife entities, 12/24/48 kitchen, wheel and loom block entities, and 1200/12000/36000 measured ticks. Each profile adds 600 baseline, 600 warmup and 600 recovery ticks. Actual entity tick deltas and exact production batches required, all fixture mobs and stations removed before recovery. Record mean/p95/p99/max MSPT, >50 ms count, heap and GC every 600 ticks and JFR. Provisional alpha budget per load/recovery window: mean <=35 ms, p95 <=50 ms, p99 <=100 ms, at most 5% >50 ms. Heap/GC measurements are observational, not leak-free certification. No weapon, real TCP client, FPS or natural generation load. First run: https://github.com/Deserag/slavic-myths/actions/runs/50040563948.
