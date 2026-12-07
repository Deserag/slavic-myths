# Ship verification tools

These dependency-free Java proofs and static Python checks exercise production ship sources/assets without starting Minecraft. Existing CI workflows retain the same assertions, compiler inputs and triggers, with relocated paths. `prototype/` contains the isolated historical Raft26 model and proof; it is not part of gameplay or the production build. Historical evidence and commands: [ship QA documents](../../../docs/verification/ships/raft26/README.md).

No assertions were removed. The three Python audits resolve the repository root at `parents[3]` after relocation. Runtime and combined-branch acceptance are separate.
