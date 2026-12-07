#!/usr/bin/env python3
"""Compare the actual Java plan sources before/after refactoring; no Minecraft runtime."""
import subprocess
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BASELINE = "fa5f393e0c890806691d5bfce91614d84f35d61c"
JAVA = Path("src/main/java/org/slavicmyths")
SOURCES = [JAVA / p for p in ("wood/TreeShape.java", "swamp/SwampTreeShape.java",
                            "navya/NavyaTreePlan.java", "blackcinder/CinderTreePlan.java")]
RUNNER = ROOT / "tools/refactoring/VegetationParity.java"

def run(files, classes):
    subprocess.run(["javac", "--release", "21", "-d", str(classes),
                    *map(str, files), str(RUNNER)], cwd=ROOT, check=True)
    return subprocess.check_output(["java", "-cp", str(classes),
                                    "org.slavicmyths.refactoring.VegetationParity"],
                                   cwd=ROOT, text=True).strip()

with tempfile.TemporaryDirectory(prefix="slavicmyths-vegetation-") as raw:
    temp = Path(raw)
    old = []
    for path in SOURCES:
        dest = temp / "baseline" / path
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_bytes(subprocess.check_output(["git", "show", f"{BASELINE}:{path.as_posix()}"],
                                                cwd=ROOT))
        old.append(dest)
    current = [ROOT / path for path in SOURCES]
    common = ROOT / JAVA / "world/vegetation/LeafConnectivity.java"
    if common.exists():
        current.append(common)
    before = run(old, temp / "before")
    after = run(current, temp / "after")
    subprocess.run(["javac", "--release", "21", "-cp", str(temp / "after"), "-d", str(temp / "after"),
                    str(ROOT / "tools/refactoring/VegetationRulesOffline.java")], cwd=ROOT, check=True)
    subprocess.run(["java", "-cp", str(temp / "after"), "org.slavicmyths.refactoring.VegetationRulesOffline"],
                   cwd=ROOT, check=True)
    assert before == after, f"Tree geometry or RNG changed:\n{before}\n{after}"
    print("PASS vegetation parity:", after)
