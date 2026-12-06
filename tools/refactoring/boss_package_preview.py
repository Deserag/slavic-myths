#!/usr/bin/env python3
"""One-shot, read-only-CI preview of boss package migration. Never pushes."""
import json, re, subprocess, hashlib
from pathlib import Path
from collections import defaultdict

ROOT=Path.cwd()
PREFIX="org.slavicmyths."
JAVA=Path("src/main/java")
MANIFEST=Path("tools/refactoring/entity_migrations.json")
BASE="fe1729fbd72bdaa263616ef6ae22bf0868ee91d5"
# Entity implementations and tightly coupled encounter parts. Registries, items,
# world generation, and visual models remain in their existing domains.
GROUPS = {
 "badlands": ("badlands", "Aspid Basilisk BasiliskGuard ClayGolem ClayGolemMinion GoldLizard GriffonBoss"),
 "badlands.kingdom": ("badlands.kingdom", "CopperMistress CopperTrialGolem CopperTrialVisual MalachiteGuard"),
 "bandit": ("bandits", "BanditEntity NightingaleEntity"),
 "bayun": ("story.bayun", "BayunEntity"),
 "blackcinder": ("nether.cinder", "CinderMob CinderCoal CinderSpike"),
 "bogatyr": ("bogatyr.core", "CombatEntity IdolishcheEntity IdolishcheHand IlyaEntity"),
 "burningislands": ("nether.islands", "IslandsMob"),
 "depth": ("water", "ElderVodyanoy"),
 "desert": ("desert", "AntEntity AntMinionEntity AntQueenEntity HalaEntity IndrikEntity LamyaEntity SandKingEntity StormIdolEntity"),
 "dozhinnik": ("seasonal.dozhinnik", "DozhinnikBoss DozhinnikRoot"),
 "earth": ("elemental", "EarthActor EarthServant EarthSpirit"),
 "finist": ("bogatyr.finist", "BannerEntity FalconActor FinistEntity KartausEntity"),
 "firebird": ("story.firebird", "FirebirdEntity"),
 "gorynych": ("serpent.gorynych", "Gorynych GorynychHead BreathCloud BreathShot"),
 "guardians": ("guardians", "GuardianEntity FireGuardian SpringKeeper WaterEcho WaterPrison"),
 "icequeen": ("winter.icequeen", "IceQueen QueenMinion"),
 "kalin": ("bogatyr.kalin", "KalinEntity KalinSoldier WarHorse"),
 "karachun": ("winter.karachun", "Karachun NightRaven NightBlade"),
 "kupala": ("seasonal.kupala", "KupalaBoss"),
 "kurgan": ("kurgan", "KurganCreature"),
 "losthalls": ("nether.halls", "PostenMob ShadowDecoy"),
 "marinka": ("bogatyr.marinka", "WitchActor MarinkaEntity DobrynyaEntity TurMinion HexAnchor WitchBolt WitchRune"),
 "maslenitsa": ("seasonal.maslenitsa", "MaslenitsaBoss MaslenitsaPreview"),
 "morovoy": ("mor.morovoy", "MorovoyFireZmey MorovoyRaven MorovoyZmeyBolt MorovoyZmeyField RavenBlightBolt RavenMiasma ZmeyBreathAttackGoal"),
 "morozko": ("winter.morozko", "Morozko IceDouble PlayerDouble FrostHazard FrostShard"),
 "navya": ("nether.navya", "NavyaMob NavyaRoots NavyaShot"),
 "netherboss": ("nether.ritual", "NetherSummonBoss NetherRetainer"),
 "ninemor": ("mor.ninemor", "NineMorSerpent"),
 "poloz": ("serpent.poloz", "GreatPoloz PolozPart PolozGlob PolozStoneSpike"),
 "posad.boss": ("nether.posad", "PosadBoss"),
 "savanna": ("savanna", "Div Polkan Skarapeya SavannaAnimal PolkanMissile CooperativeHunt JackalPacks HyenaPacks SteppeDrops DivCurse SkarapeyaPoison"),
 "sisters": ("sisters", "AgneyaBoss GluheyaBoss LedeyaBoss LomeyaBoss NeveyaBoss SisterBoss ViyBoss FeverSpirit ViyServant BoneBarrier NeveyaBolt SisterBolt SistersZone"),
 "skim": ("bogatyr.skim", "SkimActor AlyoshaEntity SkimBeastEntity AlyoshaArrow"),
 "underground": ("underground", "EncounterMob RoomBoss Kladovik LargePodzemnik Podzemnik StoneSpike ThrownStone"),
 "volkolak": ("hunt", "CursedVolkolak"),
 "winterboss": ("winter.captain", "ShipCaptain ShipCaptainAxe"),
 "wolf": ("story.wolf", "GreyWolf"),
 "mor": ("mor.higher", "HigherMor HigherRules HigherSnapshot MorPresence MorPresenceRules"),
 "combat": ("shared", "CreatureBossBar BossBarPalette"),
}

# Only the cross-domain entry points diagnosed by javac. No field or method
# body is changed, and private pack state remains package-local.
ACCESS = {
 "HyenaPacks": ["boolean spawn(SavannaAnimal seed,ServerLevel w,ServerPlayer summoner){"],
 "JackalPacks": ["boolean spawn(SavannaAnimal seed,ServerLevel w,ServerPlayer summoner){"],
 "DivCurse": ["static long[] active(LivingEntity x){", "static boolean owned(LivingEntity x,UUID id){", "static int add(LivingEntity x,UUID owner){", "static void clear(LivingEntity x){"],
}

PACKAGE=re.compile(r"(?m)^\s*package\s+([\w.]+)\s*;")
IMPORT=re.compile(r"\bimport\s+(static\s+)?([\w.*]+)\s*;")
HEADER=re.compile(r"(?m)^\s*(?:package|import)\s+(?:static\s+)?[\w.*]+\s*;[^\S\n]*\n?")
TOKEN=re.compile(r"\b[A-Za-z_$][\w$]*\b")
COMMENTS=re.compile(r'//[^\n]*|/\*[\s\S]*?\*/|"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'')
def package(s):
 m=PACKAGE.search(s)
 return m[1] if m else ""
def read(path):
 return path.read_bytes().decode("utf-8")
def write(path,s):
 path.parent.mkdir(parents=True,exist_ok=True)
 path.write_bytes(s.encode("utf-8"))
def fqpath(fq):
 return JAVA / (fq.replace(".","/")+".java")
def boundary(a):
 return r"(?<![\w$])"+re.escape(a)+r"(?![\w$])"
def unqualified(name,body):
 return re.search(r"(?<![\w$.])"+re.escape(name)+r"(?![\w$])",body) is not None
def body(s):
 return IMPORT.sub("", COMMENTS.sub(" ", PACKAGE.sub("",s)))
def has_public_type(s,n):
 return bool(re.search(r"\bpublic\s+(?:(?:abstract|final|sealed|non-sealed|strictfp)\s+)*(?:class|interface|enum|record)\s+"+re.escape(n)+r"\b",body(s)))

def main():
 tracked=[Path(p) for p in subprocess.check_output(["git","ls-files","-z"]).decode().split("\0") if p]
 production={}; peers=defaultdict(dict)
 for p in tracked:
  if p.suffix==".java" and p.is_relative_to(JAVA):
   s=read(p); pkg=package(s)
   if pkg.startswith(PREFIX):
    fq=pkg+"."+p.stem; production[fq]=(p,s); peers[pkg][p.stem]=fq
 renames={}
 for old,(new,names) in GROUPS.items():
  for n in names.split():
   src=PREFIX+old+"."+n
   assert src in production,src
   renames[src]=PREFIX+"entity.boss."+new+"."+n
 # A package-private top-level helper cannot be imported. Bring only referenced
 # helpers along with the encounter; keep other domain services in place.
 changed=True
 while changed:
  changed=False
  for old,new in list(renames.items()):
   oldpkg=old.rsplit(".",1)[0]; newpkg=new.rsplit(".",1)[0]
   code=body(production[old][1])
   for n,fq in peers[oldpkg].items():
    if fq not in renames and unqualified(n,code) and not has_public_type(production[fq][1],n):
     renames[fq]=newpkg+"."+n;changed=True
 assert len(set(renames.values()))==len(renames)
 for old,new in renames.items():
  assert not fqpath(new).exists(),new
 print("BOSS PLAN",len(renames),flush=True)
 for old,new in sorted(renames.items()):
  print("BOSS MOVE",old,"->",new,flush=True)
 dot=re.compile(r"(?<![\w$])(?:"+"|".join(re.escape(x) for x in sorted(renames,key=len,reverse=True))+r")(?![\w$])")
 slashmap={k.replace(".","/"):v.replace(".","/") for k,v in renames.items()}
 slash=re.compile(r"(?<![\w$])(?:"+"|".join(re.escape(x) for x in sorted(slashmap,key=len,reverse=True))+r")(?![\w$])")
 def rewrite_fq(s):
  return slash.sub(lambda m:slashmap[m[0]],dot.sub(lambda m:renames[m[0]],s))
 updated={}
 registration=set()
 test_moves={}
 # All active Java sources, including auxiliary test source sets, get exact import
 # updates. Historical design snapshots are not modified.
 for p in tracked:
  if p.suffix==".java" and (p.is_relative_to(JAVA) or p.is_relative_to("tools")):
   s=read(p); oldpkg=package(s); oldfq=oldpkg+"."+p.stem
   dest=renames.get(oldfq) if p.is_relative_to(JAVA) else None
   newpkg=dest.rsplit(".",1)[0] if dest else oldpkg
   target=fqpath(dest) if dest else p
   c= rewrite_fq(s)
   code=body(s)
   # Resolve same-package and explicit on-demand imports against original owners.
   imported={m[2].rsplit(".",1)[-1]:m[2] for m in IMPORT.finditer(s) if not m[1] and not m[2].endswith(".*")}
   wilds={m[2][:-2] for m in IMPORT.finditer(s) if not m[1] and m[2].endswith(".*")}
   local={}
   for n,fq in peers.get(oldpkg,{}).items():
    if n!=p.stem and unqualified(n,code) and (dest or fq in renames):
     local[n]=fq
   for wp in wilds:
    for n,fq in peers.get(wp,{}).items():
     if fq in renames and n not in imported and n not in local and n!=p.stem and unqualified(n,code):
      local[n]=fq
   if dest:
    c=PACKAGE.sub(lambda m:m[0].replace(oldpkg,newpkg),c,count=1)
   imports=[]
   for n,fq in sorted(local.items()):
    targetfq=renames.get(fq,fq)
    if targetfq.rsplit(".",1)[0]!=newpkg and n not in imported and n!=p.stem:
     imports.append(targetfq)
   if imports:
    matches=list(PACKAGE.finditer(c))
    if matches:
     at=matches[0].end()
    else:
     at=0
    c=c[:at]+"\n\n"+"\n".join("import "+fq+";" for fq in sorted(set(imports)))+"\n"+c[at:]
   if dest and p.stem in ACCESS:
    for declaration in ACCESS[p.stem]:
     assert c.count(declaration)==1,(p,declaration)
     c=c.replace(declaration,"public "+declaration,1)
   if c!=s or target!=p:
    updated[str(p)]=str(target)
    if dest: p.unlink()
    write(target,c)
    if p.is_relative_to(JAVA) and (".ENTITIES.register(" in s or "ENTITIES.register(" in s) and not dest:
     registration.add(str(p))
  elif p.suffix in (".gradle",".json",".yml",".yaml",".toml",".py",".properties",".sh",".ps1") and (p.is_relative_to("src/main/resources") or p.is_relative_to("tools") or p.is_relative_to(".github/workflows") or str(p)=="build.gradle") and p != MANIFEST and p.name not in ("entity_migration_contract.py","entity_architecture_inventory.py","boss_package_preview.py","boss-package-preview.yml"):
   s=read(p);c=rewrite_fq(s)
   if c!=s:
    write(p,c);updated[str(p)]=str(p)
 m=json.loads(read(MANIFEST))
 prior={x["old"] for x in m["migrations"]}
 assert not (prior & renames.keys())
 for k,v in sorted(renames.items()):
  row={"old":k,"new":v,"baseline":BASE}
  if k.rsplit(".",1)[-1] in ACCESS:
   row["visibility_changes"]=[{"before":d,"after":"public "+d} for d in ACCESS[k.rsplit(".",1)[-1]]]
  m["migrations"].append(row)
 previous={x["path"] for x in m["registration_baselines"]}
 m["registration_baselines"] += [{"path":p,"baseline":BASE} for p in sorted(registration-previous)]
 write(MANIFEST,json.dumps(m,indent=2,ensure_ascii=False)+"\n")
 print("BOSS CHANGED",len(updated),"REGISTRIES",len(registration-previous),flush=True)
 # Add the exact source changes to the preview index so the existing migration
 # inventory sees new files, not deleted old paths. Nothing is pushed.
 subprocess.check_call(["git","add","-A","--","src/main/java","src/main/resources","tools","build.gradle",".github/workflows"])
if __name__=="__main__":
 main()
