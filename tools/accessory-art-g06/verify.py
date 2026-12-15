"""Validate or restore G06 inventory sprites only."""
import argparse
import hashlib
import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]

def blob_sha(data):
    return hashlib.sha1(f"blob {len(data)}\0".encode() + data).hexdigest()

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apply", action="store_true")
    args = parser.parse_args()
    manifest = json.loads(Path(__file__).with_name("manifest.json").read_text(encoding="utf-8"))
    held = manifest['held_model']
    assert blob_sha((ROOT / held['path']).read_bytes()) == held['blob_sha'], 'original held geometry'
    seen = set()
    for entry in manifest["items"]:
        data = (ROOT / entry["master"]).read_bytes()
        assert blob_sha(data) == entry["blob_sha"] and entry["blob_sha"] not in seen, entry["id"]
        seen.add(entry["blob_sha"])
        with Image.open(ROOT / entry["master"]) as im:
            assert im.mode == "RGBA" and im.size == (32, 32), entry["id"]
            pixels = list(im.getdata())
            assert {p[3] for p in pixels} == {0, 255}, entry["id"]
            assert sum(p[3] == 255 for p in pixels) == entry["opaque_pixels"], entry["id"]
            assert len({p for p in pixels if p[3] == 255}) == entry["opaque_colors"], entry["id"]
        model = (ROOT / entry["model"]).read_bytes()
        assert blob_sha(model) == entry["model_blob_sha"], entry["id"]
        model = json.loads(model)
        gui = model.get("perspectives", {}).get("gui", model)
        assert gui["textures"]["layer0"] == "slavicmyths:item/" + entry["id"], entry["id"]
        path = ROOT / entry["production"]
        if args.apply:
            path.write_bytes(data)
        assert path.read_bytes() == data, entry["id"]
    print(f"G06: {len(seen)} 32x32 RGBA sprites verified")

if __name__ == "__main__":
    main()
