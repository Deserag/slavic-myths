# Совместимость

- NeoForge
- Curios
- JEI
- Клиент и выделенный сервер
- Миграция мира
- Отсутствующие зависимости

Реестр и критерии: [catalog.json](../catalog.json). Запланированные сценарии ещё не означают реализованные тесты.

`qa-compatibility.yml`: production JAR in fresh NeoForge installer runtime with Curios, explicit fatal missing-Curios dependency refusal (upstream launcher can return zero), actual client/server recipe sync with and without JEI and JEI runtime category counts. Curios actual equipment persistence in lifecycle suite. Legacy nested component fixture in lifecycle suite is not an old-world migration: historical save still required.

`qa-world-upgrade.yml`: generate world with pinned earlier real commit ce58b676, copy it, replace production JAR, verify chest items (including custom data), marker block and native Magister in new process, leave original world intact. Same Minecraft/NeoForge version; pre-port real historical save remains an additional acceptance fixture.

## RELEASE-ARTIFACT: exact distribution and clean world

`qa-release-artifact.yml` builds one production JAR, compares every processed resource and compiled main class byte-for-byte, checks archive CRC/paths, Java 21 class headers, mod/dependency metadata and declared mixin classes; rejects QA/dependency/authoring files. Same SHA-256 archive installed into fresh NeoForge with only Curios; two JVMs create and reopen a normal world and verify Overworld/Nether items with custom data, mod blocks and native Overworld Domovoy. Runtime receipts tied to exact JAR hash. Not real client or full natural traversal. Initial run: https://github.com/Deserag/slavic-myths/actions/runs/50047943392.

World-upgrade now compares the complete original file manifest and the copied world before upgrading, excluding only transient session.lock. Old and candidate versions remain on same Minecraft/NeoForge. Pre-port historical save still required.
