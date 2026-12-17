# Slavic Myths — QA

Единая постоянная папка тестирования. Автоматические прогоны — на GitHub Actions, без нагрузки на компьютер владельца. Текущая цель — подготовка альфа-релиза Minecraft 1.21.1 / NeoForge / Java 21. Не добавлять игровое содержимое в рамках QA.

## Навигация

- [catalog.json](catalog.json): 12 направлений, принадлежность всех зарегистрированных сценариев, 30 новых запланированных проверок и их критерии.
- [roadmap.md](roadmap.md): порядок работы, критерии допуска к релизу и правила фиксации результатов.
- [runner-guide.md](runner-guide.md): перенесённая инструкция и исторические пояснения.
- [results/verified.json](results/verified.json): подтверждённые исторические результаты (не текущий PASS автоматически).
- [migration.json](migration.json): список перенесённых файлов и оставшихся зависимостей.
- [07-visual/weapons/README.md](07-visual/weapons/README.md): визуальная проверка оружия.

```bash
python qa/run.py --list
python qa/run.py --plan performance
python qa/run.py --self-test
python qa/index.py --self-test
python qa/index.py
```

Эти команды выполняются в CI; локально запускать игру сейчас не требуется. `qa/output/` создаётся автоматически и игнорируется Git: архивы, JFR, скриншоты, тестовые миры, логи и индекс. Итоговые архивы загружаются в артефакты GitHub. `.github/workflows/` остаётся обязательной точкой входа GitHub Actions. Специализированные существующие наборы в tools/ и gradle/verification/ подключаются из единого запускатора; переносим их отдельными проверяемыми порциями, не меняя логику. Старые корневые reports/, temporary-testing/ и qa-reports/ не являются активными каталогами; уже созданные локальные отчёты не удаляются.

## Разделы

- [01-build — Сборка и ресурсы](01-build/README.md)
- [02-items — Предметы и инструменты](02-items/README.md)
- [03-equipment — Экипировка](03-equipment/README.md)
- [04-combat — Боевые механики](04-combat/README.md)
- [05-worldgen — Генерация миров](05-worldgen/README.md)
- [06-progression — Прогрессия](06-progression/README.md)
- [07-visual — Визуальная часть](07-visual/README.md)
- [08-performance — Производительность](08-performance/README.md)
- [09-multiplayer — Мультиплеер](09-multiplayer/README.md)
- [10-persistence — Сохранение данных](10-persistence/README.md)
- [11-compatibility — Совместимость](11-compatibility/README.md)
- [12-release — Релизная проверка](12-release/README.md)
