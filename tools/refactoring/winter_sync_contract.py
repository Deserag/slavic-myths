"""Freeze winter native tracked field owners, serializers and default order."""
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BASE = Path("src/main/java/org/slavicmyths/entity/boss/winter/")
# Last verified NBT checkpoint before encounter execution separation.
BASELINE = "ed393f7e46fc35bbd2b72106e962af2691a03702"
NATIVE = {
    "NorthernWolverine.java": 3,
    "WinterOwl.java": 4,
    "captain/ShipCaptain.java": 4,
    "captain/ShipCaptainAxe.java": 1,
    "icequeen/IceQueen.java": 7,
    "icequeen/QueenMinion.java": 1,
    "karachun/Karachun.java": 4,
    "karachun/NightBlade.java": 1,
    "karachun/NightRaven.java": 2,
    "morozko/Morozko.java": 3,
    "morozko/IceDouble.java": 0,
    "morozko/FrostHazard.java": 4,
    "morozko/FrostShard.java": 0,
    "morozko/PlayerDouble.java": 3,
}
SLOT = re.compile(
    r"\b(\w+)\s*=\s*(?:net\.minecraft\.network\.syncher\.)?"
    r"SynchedEntityData\.defineId\(\s*(\w+)\.class,\s*"
    r"(?:net\.minecraft\.network\.syncher\.)?EntityDataSerializers\.(\w+)\s*\)"
)
def defaults(source):
    match = re.search(r"\bvoid\s+defineSynchedData\([^)]*\)\s*\{", source)
    if match is None:
        return None
    depth = 1
    end = match.end()
    for pos in range(end, len(source)):
        if source[pos] == "{":
            depth += 1
        elif source[pos] == "}":
            depth -= 1
            if depth == 0:
                return re.sub(r"\s+", "", source[end:pos])
    raise AssertionError("Unclosed native defineSynchedData")

def verify():
    count = 0
    for name, expected in NATIVE.items():
        path = BASE / name
        before = subprocess.check_output(
            ["git", "show", f"{BASELINE}:{path.as_posix()}"], cwd=ROOT
        ).decode("utf-8")
        after = (ROOT / path).read_text(encoding="utf-8")
        old, new = SLOT.findall(before), SLOT.findall(after)
        assert len(old) == expected and old == new, (path, old, new)
        assert all(owner == path.stem for _, owner, _ in new), path
        assert defaults(before) == defaults(after), path
        count += len(new)
    for path in (ROOT / BASE).rglob("*.java"):
        name = path.relative_to(ROOT / BASE).as_posix()
        if name not in NATIVE:
            source = path.read_text(encoding="utf-8")
            assert "SynchedEntityData.defineId" not in source, path
            assert not re.search(r"\bvoid\s+defineSynchedData\(", source), path
    assert count == 37, count
    print(f"PASS winter native {count} tracked slots / {len(NATIVE)} classes: owners, serializers, allocation and defaults")
if __name__ == "__main__":
    verify()
