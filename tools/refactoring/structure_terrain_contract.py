#!/usr/bin/env python3
"""Verify the refactored terrain wrappers against the exact former call paths."""
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[2]
JAVA = "src/main/java/org/slavicmyths/"
BASE = "b8d0582335e888309412206b1c53d5db4849a1f8"
IMPORT = "\nimport org.slavicmyths.world.structures.StructureTerrain;\n"
CACHE = "StructureCoverageService.baseHeight(c.chunkGenerator(),{x},{z},{type},c.heightAccessor(),c.randomState())"
RAW = "c.chunkGenerator().getBaseHeight({x},{z},{type},c.heightAccessor(),c.randomState())"


def read(path):
    return (ROOT / (JAVA + path)).read_text(encoding="utf-8").replace(IMPORT, "")


def baseline(path):
    return subprocess.check_output(["git", "show", BASE + ":" + JAVA + path],
                                   cwd=ROOT, text=True, encoding="utf-8")


def compare(path, reconstructed):
    assert re.sub(r"\s+", "", reconstructed) == re.sub(r"\s+", "", baseline(path)), path


for path, dx, dz in (("desert/oasis/LostOasisStructure.java", 24, 26),
                     ("desert/temple/SunTempleStructure.java", 16, 20)):
    current = read(path)
    current = current.replace("StructureTerrain.rawHeight(c,x,z,Heightmap.Types.OCEAN_FLOOR_WG)",
                              RAW.format(x="x", z="z", type="Heightmap.Types.OCEAN_FLOOR_WG"))
    old_grid = f"""int[] heights=new int[25];int i=0;
        for(int dx=-{dx*2};dx<={dx*2};dx+={dx})for(int dz=-{dz*2};dz<={dz*2};dz+={dz})
            {RAW.format(x='x+dx', z='z+dz', type='Heightmap.Types.OCEAN_FLOOR_WG').join(['heights[i++]=', ';'])}
        Arrays.sort(heights);"""
    current = current.replace(f"int median=StructureTerrain.rawFloorMedian5x5(c,x,z,{dx},{dz});", old_grid)
    current = current.replace("anchor(median,min,max)", "anchor(heights[12],min,max)")
    compare(path, current)

for path in ("badlands/kingdom/MalachiteStructure.java", "badlands/mine/MountainMineStructure.java",
             "desert/indrik/IndrikLairStructure.java", "desert/winds/FourWindsStructure.java"):
    original = baseline(path)
    wrapper = re.search(r"\s+private (?:static )?int height\(GenerationContext c,int x,int z,Heightmap\.Types type\)\{\n\s*return StructureCoverageService\.baseHeight\(c\.chunkGenerator\(\),x,z,type,c\.heightAccessor\(\),c\.randomState\(\)\);\n\s*\}", original)
    assert wrapper, path
    current = read(path).replace("StructureTerrain.cachedHeight(c,", "height(c,")
    assert re.sub(r"\s+", "", current) == re.sub(r"\s+", "", original.replace(wrapper[0], "")), path

for path in ("badlands/temple/BasiliskTempleStructure.java", "gorodishche/GorodishcheStructure.java"):
    compare(path, re.sub(r"StructureTerrain\.cachedHeight\(c,([^,]+),([^,]+),([^)]+)\)",
                         lambda m: CACHE.format(x=m[1], z=m[2], type=m[3]), read(path)))
path = "serpenthill/SerpentHillStructure.java"
compare(path, read(path).replace("StructureTerrain.rawHeight(c,center.getX(),center.getZ(),Heightmap.Types.OCEAN_FLOOR_WG)",
                                RAW.format(x="center.getX()", z="center.getZ()", type="Heightmap.Types.OCEAN_FLOOR_WG")))
print("PASS terrain source equivalence: 9 structure planners; raw/cache semantics preserved")
