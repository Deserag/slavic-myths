"""Validate exact native client frames and server-side skill receipts. Not an art approval."""
import csv
import hashlib
import json
import math
import sys
from pathlib import Path
from PIL import Image

SCENES = {
    "choir-left": ("end_sphere_choir", "LEFT_CLICK", "resistance", False),
    "choir-right": ("end_sphere_choir", "RIGHT_CLICK", "cleanse", False),
    "choir-shift-left": ("end_sphere_choir", "SHIFT_LEFT_CLICK", "speed", True),
    "choir-shift-right": ("end_sphere_choir", "SHIFT_RIGHT_CLICK", "strength", True),
    "chalice-left": ("end_living_star_chalice", "LEFT_CLICK", "heal", False),
    "blade-shift-right": ("skarapeya_blade", "SHIFT_RIGHT_CLICK", "split", True),
}

def check(root):
    expected = ["pre-first.png", "pre-third.png", *[f"action-{i:02}.png" for i in range(20)],
                "post-first.png", "post-third.png"]
    rows = []
    for name, (item, action, effect, shift) in SCENES.items():
        folder = root / "skill-frames" / name
        assert {p.name for p in folder.glob("*.png")} == set(expected), f"Wrong frame coverage: {name}"
        with (folder / "states.tsv").open(encoding="utf-8") as file:
            states = list(csv.DictReader(file, delimiter="\t"))
        assert [x["frame"] for x in states] == expected, f"Frame receipts mismatch: {name}"
        assert all(x["item"] == item for x in states), f"Wrong captured item: {name}"
        assert all(math.isfinite(float(x["swing"])) for x in states), f"Invalid swing: {name}"
        for state in states:
            f = state["frame"]
            front = f in ("pre-third.png", "post-third.png") or f.startswith("action-") and int(f[7:9]) >= 10
            assert state["camera"] == ("THIRD_PERSON_FRONT" if front else "FIRST_PERSON"), f"Camera mismatch: {name}/{f}"
        ticks = [int(x["tick"]) for x in states if x["frame"].startswith("action-")]
        assert len(ticks) == 20 and all(b > a for a, b in zip(ticks, ticks[1:])), f"Invalid action sequence: {name}"
        receipt = (folder / "receipt.tsv").read_text(encoding="utf-8").strip().split("\t")
        assert len(receipt) == 10 and receipt[:4] == [name, item, action, effect], f"Wrong server receipt: {name}"
        assert int(receipt[5]) > int(receipt[4]), f"Server cooldown not committed: {name}"
        assert receipt[8] == str(shift).lower(), f"Wrong server shift: {name}"
        if effect == "heal":
            assert abs(float(receipt[6]) - 20) < .01, f"Unexpected healing result: {name}"
        if effect == "split":
            assert receipt[9] == "true" and all(x["split"] == "false" for x in states[:2])
            assert all(x["split"] == "true" for x in states[-2:]), "Model state did not reach client"
        hashes = set()
        for filename in expected:
            with Image.open(folder / filename) as im:
                im.load()
                rgb = im.convert("RGB")
                assert rgb.width >= 640 and rgb.height >= 360, f"Invalid screenshot size: {name}/{filename}"
                assert any(lo != hi for lo, hi in rgb.getextrema()), f"Blank screenshot: {name}/{filename}"
                hashes.add(hashlib.sha256(rgb.tobytes()).hexdigest())
        assert len(hashes) >= 2, f"All screenshots identical: {name}"
        rows.append({"scene": name, "item": item, "input": action, "effect": effect,
                     "frames": len(expected), "server_cooldown_remaining": int(receipt[5])-int(receipt[4]),
                     "art_status": "REVIEW_REQUIRED"})
    count = len(expected) * len(SCENES)
    assert (root / "skill-visual-complete.txt").read_text().strip() == f"checked={len(SCENES)} frames={count}"
    (root / "skill-visual-result.json").write_text(json.dumps(rows, indent=2), encoding="utf-8")
    print(f"WEAPON_SKILL_VISUAL_VERIFIED checked={len(rows)} frames={count} art_review=required")

if __name__ == "__main__":
    check(Path(sys.argv[1]))
