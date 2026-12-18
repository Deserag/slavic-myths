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

## WEAPON-LOAD: paired real-client sustained combat

`qa-weapon-load.yml`, `weapon-load/`: реализованы в 94f72704d0a0e1e3b26634d8a5fea69652fbace3, [CI 50048065034](https://github.com/Deserag/slavic-myths/actions/runs/50048065034). Отдельный профиль `qa/08-performance/weapon-load/` с двумя реальными TCP клиентами на одном dedicated server и 32 постоянными контролируемыми целями. 6 фаз, каждая с 200 warmup ticks: baseline 600 (iron sword), complex_idle 600 (резонатор и цепь + руны/аксессуары), combat 12000 (естественные КД, нативные server handler casts), projectiles 1200 (30 native iron knife throws с выдачей новой fixture единицы без сброса КД), drain 200 (без удаления снарядов), recovery 600 (исходные мечи). Всего 15200 измеряемых тиков. Server Pre→Post включая workload, окна до 600 тиков, mean/p95/p99/max MSPT, >50ms, heap start/end/peak, GC, количество успешных кастов и damage events, фактические joins, natural drain и очистка fixture. Два реальных клиента: первый вид, фиксированный 640×480 и limit 120, actual rendered frame intervals, FPS, p95/p99/max frame time, particle count samples, heap/GC, baseline ratios. Три JFR. Порог MSPT — ранее применяемый provisional alpha budget 35/50/100 ms и <=5% >50ms; FPS/heap наблюдательные, не гарантия на пользовательском ПК и не доказательство отсутствия утечки. Shared CI software rendering, не physical mouse, не естественный DPS, не генерация мира и не многочасовой бой. NOT_TESTED до CI. Production и баланс не изменены.

## WORLD-LIFECYCLE: sustained natural-world load and normal shutdown

`qa-world-lifecycle.yml`, `world-lifecycle/`: три независимых натуральных мира (сиды 30001, 5821555, −5821555) с одновременной нагрузкой во всех трёх измерениях. Профили 1200/12000/36000 измеряемых тиков (1/10/30 минут при 20 TPS); 3/6/9 разнесённых force-loaded площадок, 24/48/72 живых моба с обычным AI (в Верхнем мире половина — существа Slavic Myths), 3/6/9 действующих прялок. Нативная выдача ровно четырёх нитей за партию из восьми волокон, контроль реального прироста tickCount каждого моба. Параллельное исследование новых удалённых FULL чанков во всех измерениях без плоских миров и отключения структур. Площадки специально огорожены, существа неуязвимы только для стабильного профиля; это не стресс реального боя.

Каждые 600 тиков: mean/p95/p99/max MSPT, число тиков >50 ms, heap start/end/peak, GC, число загруженных чанков, фактическое время FULL, JFR двух JVM, максимум RSS и время штатного закрытия. Ориентир 35/50/100 ms и не более 5% тиков >50 ms — наблюдаемый WARN, не самостоятельный релизный критерий. Функциональный PASS требует нормальных завершений и проверки сохранения, не одного лишь выполнения нагрузочного цикла. Без реальных TCP клиентов, клиентского FPS, естественного спавна вокруг игроков и доказательства отсутствия утечек. До фактического CI: NOT_TESTED.
