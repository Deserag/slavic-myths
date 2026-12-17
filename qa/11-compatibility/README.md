# Совместимость

- NeoForge
- Curios
- JEI
- Клиент и выделенный сервер
- Миграция мира
- Отсутствующие зависимости

Реестр и критерии: [catalog.json](../catalog.json). Запланированные сценарии ещё не означают реализованные тесты.

`qa-compatibility.yml`: production JAR in fresh NeoForge installer runtime with Curios, explicit nonzero missing-Curios dependency failure, actual client/server recipe sync with and without JEI and JEI runtime category counts. Curios actual equipment persistence in lifecycle suite. Legacy nested component fixture in lifecycle suite is not an old-world migration: historical save still required.

`qa-world-upgrade.yml`: generate world with pinned earlier real commit ce58b676, copy it, replace production JAR, verify chest items (including custom data), marker block and native Magister in new process, leave original world intact. Same Minecraft/NeoForge version; pre-port real historical save remains an additional acceptance fixture.
