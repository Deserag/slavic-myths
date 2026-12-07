"""Compile/run immutable rune metadata and frozen admission differential with Java 21 only."""
from pathlib import Path
import os
import shutil
import subprocess

ROOT=Path(__file__).resolve().parents[2]
BASE=Path("src/main/java/org/slavicmyths/content/runes")
SOURCES=["RuneIds","RuneKey","RuneFamilyDefinitions","LegacyRuneDefinitions","RuneIdentityRules",
         "RuneSocketRules","RuneBalance","TrialRuneDefinitions","RuneFoundationDefinitions",
         "tools/ToolRuneIdentityRules","burningislands/MagmaRuneRules","industry/MiningRuneDefinitions",
         "netherboss/NetherRuneDefinitions"]

def java_tool(name):
    if os.environ.get("JAVA_HOME"):
        return str(Path(os.environ["JAVA_HOME"])/"bin"/(name+(".exe" if os.name=="nt" else "")))
    return shutil.which(name) or name

if __name__=="__main__":
    target=ROOT/"build/refactoring/rune-catalog"
    target.mkdir(parents=True,exist_ok=True)
    files=[str(BASE/(name+".java")) for name in SOURCES]
    files += ["tools/refactoring/RuneCatalogOffline.java","tools/refactoring/RuneLegacyAdmissionReference.java"]
    subprocess.run([java_tool("javac"),"--release","21","-encoding","UTF-8","-d",str(target),*files],cwd=ROOT,check=True)
    subprocess.run([java_tool("java"),"-cp",str(target),"org.slavicmyths.refactoring.RuneCatalogOffline"],cwd=ROOT,check=True)
