"""Reject workbench coplanar surface overlaps (the reported corner flicker)."""
import json
from pathlib import Path
import sys

path = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("src/main/resources/assets/slavicmyths/models/block/shipyard_workbench.json")
model = json.loads(path.read_text(encoding="utf-8-sig"))
faces = (("west", "east"), ("down", "up"), ("north", "south"))
errors = []
for i, a in enumerate(model["elements"]):
    for j, b in enumerate(model["elements"][:i]):
        for axis in range(3):
            for side, direction in zip(("from", "to"), faces[axis]):
                if direction not in a["faces"] or direction not in b["faces"]:
                    continue
                if abs(a[side][axis] - b[side][axis]) > 1e-8:
                    continue
                if all(min(a["to"][k], b["to"][k]) > max(a["from"][k], b["from"][k]) for k in range(3) if k != axis):
                    errors.append(f"elements {j}/{i}: overlapping {direction} faces")
if errors:
    print("FAIL: " + "; ".join(errors))
    raise SystemExit(1)
print("PASS: no overlapping same-plane faces in " + str(path))
