# Актуализация после интеграции — 2026-12-07

Обязательный актуальный план и зоны ответственности: [ARCHITECTURE_WORK_SPLIT.md](../../ARCHITECTURE_WORK_SPLIT.md), включая отдельную задачу CLASS-REWORK-01 (классы слишком слабы на фоне боссов). Исторический отчёт ниже не является актуальным назначением.

Объединённая ветка `refactor/architecture-audit` @ `04cd762` содержит обе рабочие ветки (`2595ddc`, `ed393f7`); локальный compileJava PASS по [отчёту](ARCHITECTURE_INTEGRATION_20261207.md). Общий CI FAIL по desert weapon execution и first ship renderer; владельцы блокеров назначены в общем плане. Шесть региональных пакетов оружия и HUD уже объединены (срез `a7f867b50`), повторно не переносить. 93/79 — последний проверенный до объединения показатель типизации; не путать перенос с полным покрытием определений. Мор закрыт; зимние правила, фабрики и NBT прошли независимую проверку CI 47774678825; зимние native execution/AI остаются открыты. Броня, аксессуары и руны закрыты на уровне кода. Игровая приёмка NOT_RUN.

---

# Current project status and remaining architecture work — 2026-12-06

Latest continuation: [weapon definitions, complete icon audit and ordinary-LMB correction](WEAPON_PRESENTATION_AND_PRIMARY_ATTACK_AUDIT.md). Current coverage is 93 typed / 79 LEGACY; the 72/100 counts below describe the earlier synchronization snapshot.

## Git synchronization

Working checkout: `D:/Модификации славянского мода/slavic-myths`.
Working branch: `refactor/weapon-architecture`, checked at `9e568d09b`.
`git fetch origin` and `git pull --ff-only` completed: current upstream was already
up to date (0 ahead / 0 behind before this status commit). No local edits were present.
No code changes were received on this branch, so no artificial gameplay patch was made.
Current tested code remains `0a2eec45f`; following commits update documentation only.

The parallel entity branch was fetched at `origin/refactor/worldgen-architecture`
`0130a47276d94db264673ecc25be203455220caa`. Its newest changes cover Nine Mor native
NBT, head/tail controllers, attack execution/flight and registry/rules. Its exact-head
[CI 47658129544](https://github.com/Deserag/slavic-myths/actions/runs/47658129544)
is SUCCESS. This supersedes its older checklist text saying that final gate is pending.
It does not close the whole entity direction: remaining mixed Mor registry/zone ownership
is still identified by that branch's current checklist.

These are separate histories: at the checked weapon HEAD, `HEAD...origin/refactor/worldgen-architecture`
reported 17 weapon-side / 185 entity-side exclusive commits. They were not merged,
cherry-picked or switched automatically, in accordance with ARCHITECTURE_WORK_SPLIT.md.
Separate passing CIs are not a verified combined build. No main/default/release changes.

## Completed code scope

- Armor, jewelry and accessories: immutable definitions, ownership, effect/state/bootstrap
  boundaries and public compatibility adapters completed; source/resource and build/offline
  checks PASS. See EQUIPMENT_OWNERSHIP_COMPLETION.md.
- All 105 socket/item rune identities/families: catalog, native component state/admission/
  inventory operations, executors, external integration callbacks and UI/server queries
  completed. Exact code `0a2eec45f`, [CI 47661147489](https://github.com/Deserag/slavic-myths/actions/runs/47661147489)
  SUCCESS. 111,491 baseline/native assertions + 453,993 catalog/admission assertions;
  six fixture source-set compilations and resource preservation passed at that checkpoint.
  See RUNE_ARCHITECTURE_COMPLETION.md. These are not new game acceptance results.

## Remaining work, in a practical order

1. **Finish weapon definition coverage after classifying legacy entries.** The current
   compiled catalog contains 172 logical IDs: 72 have a typed definition and 100 use
   the LEGACY fallback (`definition == null`). These include projectiles/service items
   such as basilisk_spear_arrow and bone_arrow, as well as native weapons; do not treat
   every fallback as a broken weapon or blindly turn all 100 into equipable definitions.
   First inventory real weapon vs ammunition/variant roles, then migrate coherent native
   families and their existing ability/cooldown/presentation contracts. The six regional
   definition families and shared catalog already exist; do not restart completed work.
2. **Finish entity-side ownership review with ChatGPT.** Nine Mor's latest code gate is
   now green; its branch still lists mixed MorContent/zone registry ownership for review.
   Its responsibility checklist explicitly keeps the overall boss direction open. The
   specific families already verified there should not be marked unfinished again.
3. **Prepare owner-authorized integration of the work branches.** Reconcile item/reward
   consumer imports against moved entities, common registry/bootstrap calls, tests and
   documentation/resource paths. The documentation relocation belongs to
   fix/ships-post-flight-interactions per the ownership index. Preserve production JAR
   resource paths. Run a combined build/regression pass on the agreed integration base;
   no combined acceptance exists just because independent branches are green.
4. **Complete the global architecture audit.** Resolve class-level dependency candidates,
   distinguish bootstrap/compat/client edges from gameplay coupling, complete the cross-
   subsystem parameter/clock/schema map and introduce scoped formatting/boundary gates.
   Existing subsystem-specific checks do not prove this global stage complete.
5. **Continue remaining system boundaries only after scope assignment.** The main checklist
   still has storage policies/persistence, broader registry/network ownership, client
   organization and settlement/crafting/brewing/class/world systems open. These were not
   re-audited here and are not newly assigned implementation tasks by this status update.
6. **Final runtime/release acceptance is separate.** Current armor/rune stage has no game
   launch, live multiplayer/relog/visual acceptance or measured FPS/TPS baseline. Those
   checks require the owner's launch authorization. Historical weapon reports also record
   two baseline trophy GameTest failures; no current reproduction or fix is claimed here.

Recommended next Codex coding task: classify the 100 legacy catalog entries and select
one native weapon family for typed metadata/ability integration, preserving behavior.
Entity AI/boss work remains with ChatGPT; integration needs an explicitly agreed target.

## Fresh read-only checks in this synchronization

- Architecture inventory self-test PASS; current source inventory: 2,169 Java files,
  104 top-level groups and 1,135 lexical group edges. One large strongly connected
  component contains 103 groups. There are 28 common-to-client candidates and 1,372
  files with wildcard-import candidates. These are heuristic results, not 28 proven
  server-loading bugs; client/compat classes outside the client directory are included.
  Output: ignored `work/architecture-status-current.json`.
- Rune source, metadata, common/client and UI/executor boundaries PASS: 31 recorded
  separation steps. Armor/accessory ownership/bootstrap/state/source contracts PASS.
- A temporary read-only JVM query of the compiled catalog confirmed 172 / 72 / 100.
  No client, server or world was launched. Output probe remains in ignored work/.
- Existing successful rune and exact-head entity CI statuses confirmed on GitHub.
  No full build was rerun for this documentation-only synchronization; Java sources
  did not change after pulling. No performance or global completion percentage inferred
  from these graph counts, since grouping and scope differ from earlier snapshots.
