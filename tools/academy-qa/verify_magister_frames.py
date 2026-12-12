"""Verify capture receipt and decode every real-client framebuffer; no claim of artistic acceptance."""
from pathlib import Path
import json
from PIL import Image,ImageStat
root=Path("build/boss-audit-visual")
data=json.loads((root/"finished.json").read_text())
assert data["result"]=="CAPTURE_COMPLETE_NOT_VISUAL_ACCEPTANCE"
frames=data["frames"]
assert len(frames)==49,len(frames)
assert {f["magister_phase"] for f in frames}=={1,2,3}
assert len({f["magister_skill"] for f in frames})==13
for f in frames:
    assert f["renderer"].endswith("MagisterRenderer"),f
    with Image.open(root/f["file"]) as image:
        assert image.width>=640 and image.height>=480
        assert max(ImageStat.Stat(image.convert("RGB")).stddev)>5,"blank framebuffer"
print("MAGISTER_NATIVE_FRAMES_PASS",len(frames),"captured; human visual review still required")
