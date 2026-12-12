"""Receipt check for actual native client screenshots, not artistic acceptance."""
from pathlib import Path
import json
from PIL import Image,ImageStat
root=Path("build/boss-audit-visual")
data=json.loads((root/"finished.json").read_text())
assert data["result"]=="CAPTURE_COMPLETE_NOT_VISUAL_ACCEPTANCE"
frames=data["frames"]
assert len(frames)==40,len(frames)
assert {f["mentor_form"] for f in frames}=={1,2,3,4}
assert len({f["mentor_skill"] for f in frames})==24
for f in frames:
    assert f["renderer"].endswith("MentorRenderer"),f
    with Image.open(root/f["file"]) as image:
        assert image.width>=640 and image.height>=480
        assert max(ImageStat.Stat(image.convert("RGB")).stddev)>5,"blank framebuffer"
print("MENTOR_NATIVE_FRAMES_PASS",len(frames),"captured; visual review still required")
