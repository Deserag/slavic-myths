> **Mandatory owner policy (2026-11-01):** [Full English execution contract](../OWNER_EXECUTION_CONTRACT.md) and [current branch policy](../BRANCH_POLICY.md) take precedence over all archived branch-specific notes in this historical requirements inventory. New work MUST use the verified owner-approved release branch, Issue, reference and task scope; never select a branch from this document's historical baseline.

# Обязательные требования к контенту Slavic Myths

**Original audit date:** 27.10.2026. **Historical baseline commit:** `8cad6c125da0fefecdbefef0243ffad4f521d91f`. Цель — не повторять дефекты при каждом следующем здании, биоме, предмете или мобе.

Это **контрольные требования для новых и изменяемых функций**, а не сообщение о том, что перечисленные функции уже исправлены. Проверены полные индексы Java (1 263 записи дерева) и ресурсов (8 362 записи дерева), репозиторные нормы, предметные отчёты, связанные Issue и выборочные действующие Java/JSON. **Каждый из тысяч файлов не был построчно проаудирован; игровой runtime в рамках этого аудита не запускался.** Статусы вида `NOT_RUN` запрещено заменять на `PASS`.

## Порядок чтения
1. [00 — единый договор исполнения](00-MASTER-CONTRACT.md)
2. [01 — генерация и безопасность построек](01-WORLDGEN.md)
3. [02 — реестр всех 30 мест](02-STRUCTURE-CATALOG.md)
4. [03 — существа, встречи, боссы](03-MOBS-BOSSES.md)
5. [04 — адские биомы и запланированные этапы](04-NETHER-BIOMES.md)
6. [05 — оружие и бой](05-WEAPONS-COMBAT.md)
   - [Актуальный снимок вкладки оружия](WEAPON_CATALOG_CURRENT.md); [15 — исторический аудит 68 ID](15-WEAPON-BY-ID.md)
7. [06 — инструменты, броня, аксессуары](06-TOOLS-EQUIPMENT.md)
8. [07 — награды и экономика](07-LOOT-REWARDS.md)
9. [08 — NPC, задания, поиск](08-NPC-QUESTS.md)
10. [09 — блоки, ремесло и быт](09-BLOCKS-CRAFT.md)
11. [10 — визуал, звук, интерфейс](10-ART-AUDIO-UI.md)
    - [Единый обязательный художественный стандарт оружия, брони, украшений и рун](EQUIPMENT_VISUAL_STANDARD.md) (решение владельца 15.12.2026)
12. [11 — транспорт, животные, выращивание](11-TRANSPORT-FARMING.md)
13. [12 — сохранения, MP, производительность](12-SAVES-MP-PERFORMANCE.md)
14. [13 — конкретные обязательные тесты](13-TEST-GATES.md)
15. [14 — открытые регрессии и запреты](14-OPEN-REGRESSIONS.md)

## Приоритет и область
- Прямое **последнее** решение владельца и узкое утверждённое ТЗ конкретного Issue имеют приоритет над неутверждёнными предложениями из этой папки. Утверждённые параметры нельзя самовольно менять.
- `AGENTS.md`, `docs/PROJECT_WORKFLOW.md`, `docs/CODEX_PROJECT_PLAYBOOK.md`, конкретное Issue обязательны.
- **Branch choice is NOT defined here.** Verify the current owner's explicit branch decision in docs/BRANCH_POLICY.md; do not modify `main` without explicit authorization.
- Новая спецификация — не разрешение Codex приступать к коду. `Готово`/owner-accepted/закрытие Issue — только после решения владельца.
- Каждая задача должна ссылаться на соответствующие разделы этой папки; невыполненный критерий = работа не завершена.

**Источники-снимки:** `docs/implementation/structures275-20261025/all-sites.tsv`, `docs/implementation/items286-20261026/summary.json`, `docs/implementation/weapons87/audit-68.csv`; задачи #269–#299, #87, #157, #241, #258, #288. При выполнении сверять с **новым HEAD**, не использовать старый каталог как runtime-истину.
