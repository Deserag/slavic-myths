"""Refine the approved Archalchemist hand and launcher submeshes."""
import json
import sys
from pathlib import Path


def refine(models):
    for phase, model in enumerate(models[:2], 1):
        ids = {group["n"]: i for i, group in enumerate(model["groups"])}
        parts = model["parts"]
        for name in ("leftFore", "rightFore"):
            bone = ids[name]
            indices = [i for i, box in enumerate(parts) if box[0] == bone]
            start, end = {
                (1, "leftFore"): (38, 111), (1, "rightFore"): (28, 41),
                (2, "leftFore"): (38, 47), (2, "rightFore"): (230, 242),
            }[phase, name]
            source = [parts[i] for i in indices[start:min(end,start+8)]]
            width = max(v[1]+v[4]/2 for v in source)-min(v[1]-v[4]/2 for v in source)
            x = sum(v[1] for v in source)/len(source)
            y = max(v[2] for v in source)-.75
            z = sum(v[3] for v in source)/len(source)
            glove = [bone,x,y,z,width,5.2 if phase==2 and name=="rightFore" else 3.45,
                     3.6 if phase==2 and name=="rightFore" else 2.45,0,0,0,*source[0][10:14]]
            for i in reversed(indices[start:end]):
                parts.pop(i)
            parts.append(glove)
    return models


if __name__ == "__main__":
    source, target = map(Path, sys.argv[1:])
    models = refine(json.loads(source.read_text(encoding="utf-8")))
    target.write_text(json.dumps(models,separators=(",",":"))+"\n",encoding="utf-8")
    print([len(m["parts"]) for m in models])
