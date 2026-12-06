# Project knowledge and authoring material

The former root documentation directory has been split by purpose. Registry IDs,
game behavior and the runtime resource namespace are unchanged.

| Destination | Responsibility |
| --- | --- |
| `specifications/requirements` | Approved owner requirements and input contracts |
| `specifications/balance` | Approved balance tables |
| `specifications/versions` | Versioned specification packages, including their bundled references |
| `specifications/systems` | Cross-system specifications and architecture descriptions |
| `design/<system>` | Subsystem designs and authoring inputs |
| `design/concepts` | Structure concepts and model authoring inputs used by tools |
| `art` | Visual references, reviews, audio review and authoring guides |
| `tests/manual` | Manual procedures and audit findings |
| `tests/verification`, `tests/evidence` | Verification records and evidence; existing ignore policy retained |
| `guides` | Player controls, commands and compatibility guidance |
| `maintenance` | Contributor workflow, branch policy and migration records |
| `history` | Implementation reports, past plans, integration and release records |

`documentation-relocation.json` records every original and new filename and the
SHA-256 of every file present before relocation. Locally retained, ignored evidence
has moved too; relocation does not publish that evidence. Existing staged removals
and owner edits remain separate from this change.

The two Posad authoring JSON files copied by `processResources` retain their exact
original bytes and `data/slavicmyths/posad/` resource names. A historical source
path inside the A+ JSON and existing generated resource provenance is deliberately
preserved. These provenance strings are not filesystem inputs.

Validation: Java 21 Gradle build and ocean static gate passed. Local Markdown audit
checked 4398 links: 1024 unresolved destinations versus 1036 in the original HEAD;
no document gained unresolved links. Checked local anchors have no findings.
The existing syntax error in `tools/military_resources.py` also exists in the
original HEAD and is outside this path-only migration. No game was launched.

The full findings are in `documentation-relocation-checks.json`. Historical absent
reports are retained as references; no replacement evidence or acceptance was invented.
