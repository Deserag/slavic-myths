"""Reproduce the exact accepted V2 rig from the archived authoring source."""
import hashlib, json, pathlib, shutil, subprocess, sys, tempfile
from individual import build
from verify_individual import verify
here=pathlib.Path(__file__).resolve().parent
source=(here/'approved_v2.py').read_bytes()
assert hashlib.sha256(source).hexdigest()=='01f01ae589f7e6803e45c7bd01088273a50610047d732155538f4082265bfb6a'
root=pathlib.Path(sys.argv[1]).resolve()/'assets/slavicmyths'
with tempfile.TemporaryDirectory() as d:
 p=pathlib.Path(d);(p/'build.py').write_bytes(source)
 subprocess.run([sys.executable,str(p/'build.py')],check=True)
 rig=json.loads((p/'rig.json').read_text())
 assert len(rig['bones'])==71 and len(rig['cubes'])==2427
 assert 'book' in rig['bones'] and 'staff' not in rig['bones']
 assert set(rig['animations'])=={'idle','sword_combo','meteor_cast'}
 out=root/'stargazer';out.mkdir(parents=True,exist_ok=True)
 build(rig)
 verify(rig,(here.parents[1]/'src/main/java/org/slavicmyths/entity/boss/end/stargazer/StarSkill.java').read_text())
 (out/'rig.json').write_text(json.dumps(rig,separators=(',',':')))
 # Standalone animation asset for authoring and inspection, also shipped with the native rig.
 (out/'animations.json').write_text(json.dumps({'format_version':'1.8.0','animations':{'animation.stargazer.'+n:{'loop':a['loop'],'animation_length':a['length'],'bones':a['tracks']} for n,a in rig['animations'].items()}},separators=(',',':')))
 (root/'textures/entity').mkdir(parents=True,exist_ok=True)
 shutil.copyfile(p/'stargazer.png',root/'textures/entity/stargazer.png')
 print('Accepted V2: 2427 cuboids, 71 bones, 3 original clips + 16 skill clips + 4 auxiliary clips')
