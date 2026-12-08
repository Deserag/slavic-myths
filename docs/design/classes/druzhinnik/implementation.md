# Druzhinnik replacement (#566)

- 31 classes (1/2/4/8/16) and 124 skills, two active and two passive per current class.
- Class2 remains the persistent store. Old test-era warrior skill trees are reset once; future login does not reset the new schema.
- Current stage modifiers replace earlier stage modifiers; equipment/accessory skill sources remain independent.
- Character-level gates currently 10/25/40/50; experience and intermediate skills/weapon mastery are separate design work. Other two base paths unchanged.
- Skill parameters are first-pass balancing. Class Mor uses existing MOROVA_PLAGUE combat effect. Icons are transparent pixel sprites based on accepted concept motifs; root four use standalone textures.
- Verification: catalog count, parent links, unique skill IDs and atlas cells checked during implementation. Updated native and UI fixtures cover stage paths, rank/slot authority, persistence, and retaliation. Full NeoForge compilation and in-game GameTests are not yet run; independent summon stacking, damage, effect ownership, UI and balance still need runtime verification.
