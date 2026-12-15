"""Offline resource checks for the canonical soul family; no Minecraft runtime claims."""
import json, pathlib, struct, zlib
root = pathlib.Path(__file__).resolve().parents[2] / "src/main/resources"
ns = "slavicmyths"
souls = ["soul", "empowered_soul", "bound_soul", "nether_soul_iv", "end_soul_v"]
fragments = ["soul_fragment", "soul_fragment_ii", "soul_fragment_iii", "soul_fragment_iv", "soul_fragment_v"]
counts = [4, 6, 8, 12, 16]
assembly = ["rune_foundation_soul_coal", "rune_foundation_empowered_soul", "rune_foundation_bound_soul", "soul_assemble_4", "soul_assemble_5"]
def recipe(name):
    return json.loads((root / "data" / ns / "recipe" / (name + ".json")).read_text(encoding="utf-8"))
def check_png(path):
    data = path.read_bytes()
    assert data[:8] == b"\x89PNG\r\n\x1a\n", path
    offset = 8
    types = []
    while offset < len(data):
        size = struct.unpack_from(">I", data, offset)[0]
        kind = data[offset+4:offset+8]
        payload = data[offset+8:offset+8+size]
        crc = struct.unpack_from(">I", data, offset+8+size)[0]
        assert zlib.crc32(kind + payload) & 0xffffffff == crc, path
        if kind == b"IHDR":
            assert struct.unpack_from(">II", payload) == (32, 32), path
        types.append(kind)
        offset += size + 12
    assert b"tRNS" in types or data[25] == 6, path
for i, (s, f, n) in enumerate(zip(souls, fragments, counts)):
    a = recipe(assembly[i])
    b = recipe("soul_split_" + str(i+1))
    assert a["inputs"] == [{"ingredient":{"item": ns + ":" + f}, "count": n}], a
    assert a["result"] == {"id": ns + ":" + s, "count": 1}, a
    assert b["inputs"] == [{"ingredient":{"item": ns + ":" + s}, "count": 1}], b
    assert b["result"] == {"id": ns + ":" + f, "count": n}, b
    for id in (s, f):
        model = json.loads((root / "assets" / ns / "models/item" / (id + ".json")).read_text(encoding="utf-8"))
        assert model["textures"]["layer0"] == ns + ":item/" + id, model
        check_png(root / "assets" / ns / "textures/item" / (id + ".png"))
        for lang in ("ru_ru", "en_us"):
            translations = json.loads((root / "assets" / ns / "lang" / (lang + ".json")).read_text(encoding="utf-8"))
            assert "item." + ns + "." + id in translations, id
assert recipe("soul_legacy_nether_v")["result"] == {"id": ns + ":nether_soul_iv", "count": 2}
for tier, soul in [(4, souls[3]), (5, souls[4])]:
    assert any(x["ingredient"].get("item") == ns + ":" + soul for x in recipe("rune_foundation_blank_" + str(tier))["inputs"])
print("PASS: 5 assembly/split pairs, 10 sprites/models, two languages, legacy IV exchange and IV/V rune gates")
