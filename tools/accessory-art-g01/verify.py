"""Restore or validate only the approved G01 inventory sprites (no gameplay changes)."""
import argparse
import hashlib
import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = Path(__file__).with_name("manifest.json")

def blob_sha(data):
    return hashlib.sha1(f"blob {len(data)}\0".encode() + data).hexdigest()

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apply", action="store_true", help="restore production PNGs from validated masters")
    args = parser.parse_args()
    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    seen = set()
    for item in manifest["items"]:
        master = ROOT / item["master"]
        production = ROOT / item["production"]
        data = master.read_bytes()
        assert blob_sha(data) == item["blob_sha"], item["id"]
        assert item["blob_sha"] not in seen, item["id"]
        seen.add(item["blob_sha"])
        with Image.open(master) as image:
            assert image.mode == "RGBA" and list(image.size) == manifest["size"], item["id"]
            alpha = image.getchannel("A")
            counts = alpha.histogram()
            assert counts[255] == item["opaque_pixels"] and counts[0] + counts[255] == 1024, item["id"]
            assert counts[0] > 0 and counts[255] > 0, item["id"]
        model = ROOT / item["model"]
        assert blob_sha(model.read_bytes()) == item["model_blob_sha"], item["id"]
        assert json.loads(model.read_text(encoding="utf-8"))["textures"]["layer0"] == "slavicmyths:item/" + item["id"]
        if args.apply:
            production.write_bytes(data)
        assert production.read_bytes() == data, item["id"]
    print(f"G01: {len(seen)} approved 32x32 RGBA sprites verified")

if __name__ == "__main__":
    main()
