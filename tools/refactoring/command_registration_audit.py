"""Audit production command registration without running Minecraft."""
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java"
MANIFEST = JAVA / "org/slavicmyths/commands/CommandContributors.java"
CENTRAL = "org/slavicmyths/commands/SlavicCommands.java"
# A method declaration, not stale imports or a mention in documentation.
EVENT = re.compile(r"\b(?:void|int)\s+\w+\s*\(\s*(?:[\w.]+\.)?RegisterCommandsEvent\s+\w+\s*\)")
CONTRIBUTOR = re.compile(r'new Contributor\("([\w.]+)",\s*([\w.]+)::(\w+)\)')
METHOD = re.compile(r"\b(?:public\s+)?static\s+void\s+(\w+)\s*\(\s*(?:org\.slavicmyths\.commands\.)?CommandTree\s+\w+\s*\)")


def main():
    owners = CONTRIBUTOR.findall(MANIFEST.read_text(encoding="utf-8"))
    errors = []
    if not owners or len({name for name, _, _ in owners}) != len(owners):
        errors.append("empty or duplicate contributor manifest")
    sources = {}
    events = []
    contributors = []
    for path in sorted(JAVA.rglob("*.java")):
        name = path.relative_to(JAVA).as_posix()
        source = path.read_text(encoding="utf-8")
        sources[name] = source
        if EVENT.search(source):
            events.append(name)
        for method in METHOD.findall(source):
            if name not in {CENTRAL, "org/slavicmyths/commands/CommandContributors.java"}:
                contributors.append((name[:-5].replace("/", "."), method))
    for owner, reference, method in owners:
        if owner != reference:
            errors.append(f"owner mismatch: {owner} != {reference}")
        path = owner.replace(".", "/") + ".java"
        if path not in sources or method not in METHOD.findall(sources[path]):
            errors.append(f"missing contribution method: {owner}::{method}")
    listed = {(owner, method) for owner, _, method in owners}
    unlisted = sorted(set(contributors) - listed)
    # Legacy helper methods may be called by another contributor; report them for review.
    # An unlisted provider is not silently activated because its gameplay may be dormant.
    if events != [CENTRAL]:
        errors.append("independent RegisterCommandsEvent handlers: " + repr(events))
    report = {"manifest_count": len(owners), "event_handlers": events,
              "contributors": [{"owner": o, "method": m} for o, _, m in owners],
              "unlisted_contribution_methods": unlisted, "errors": errors,
              "scope": "production Java declarations; dynamic reflective registration is not proven absent"}
    out = ROOT / "build/reports/commands-offline/registration-audit.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(f"Command registration: {len(owners)} contributors, {len(events)} event handlers, {len(unlisted)} unlisted methods")
    for item in unlisted:
        print("REVIEW", *item)
    if errors:
        raise SystemExit("\n".join(errors))


if __name__ == "__main__":
    main()
