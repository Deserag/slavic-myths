"""Pure Java 21 weapon metadata regression against frozen regional snapshots; no game."""
from pathlib import Path
import subprocess
from run_throwing_weapon_offline import java_tool

ROOT=Path(__file__).resolve().parents[2]
JAVA="src/main/java/org/slavicmyths/"

def main():
    target=ROOT/"build/refactoring/weapon-metadata"
    target.mkdir(parents=True,exist_ok=True)
    files=[JAVA+name+".java" for name in (
        "combat/definitions/WeaponDefinition","combat/abilities/WeaponActionSpec",
        "savanna/SteppeWeaponSpec","winter/WinterWeaponSpec","winter/WinterWeaponState","winter/WinterAbilityTuning")]
    files += ["tools/refactoring/SteppeWeaponSpecOffline.java","tools/refactoring/WinterWeaponSpecOffline.java"]
    subprocess.run([java_tool("javac"),"--release","21","-encoding","UTF-8","-d",str(target),*files],cwd=ROOT,check=True)
    for name,args in [("SteppeWeaponSpecOffline",[]),("WinterWeaponSpecOffline",["tools/refactoring/fixtures/winter-weapon-baseline.tsv"])]:
        subprocess.run([java_tool("java"),"-cp",str(target),"org.slavicmyths.refactoring."+name,*args],cwd=ROOT,check=True)

if __name__=="__main__": main()
