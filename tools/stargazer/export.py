"""Reproduce the exact accepted V2 rig from the archived authoring source."""
import hashlib, json, pathlib, shutil, subprocess, sys, tempfile
from depth import separate_overlapping_faces
from individual import build
from mantle import refine
from grip import correct_grip
from verify_individual import verify
here=pathlib.Path(__file__).resolve().parent
# Git on Windows may check out the archived authoring script with CRLF.
# Normalize only line endings, preserving the exact approved source checksum.
source=(here/'approved_v2.py').read_bytes().replace(b'\r\n', b'\n')
expected='01f01ae589f7e6803e45c7bd01088273a50610047d732155538f4082265bfb6a'
actual=hashlib.sha256(source).hexdigest()
if actual != expected:
 raise SystemExit(f'Approved Stargazer V2 source checksum mismatch: expected {expected}, got {actual}')
root=pathlib.Path(sys.argv[1]).resolve()/'assets/slavicmyths'
with tempfile.TemporaryDirectory() as d:
 p=pathlib.Path(d);(p/'build.py').write_bytes(source)
 subprocess.run([sys.executable,str(p/'build.py')],check=True)
 rig=json.loads((p/'rig.json').read_text())
 assert len(rig['bones'])==71 and len(rig['cubes'])==2427
 assert 'book' in rig['bones'] and 'staff' not in rig['bones']
 assert set(rig['animations'])=={'idle','sword_combo','meteor_cast'}
 out=root/'stargazer';out.mkdir(parents=True,exist_ok=True)
 correct_grip(rig)
 refine(rig)
 separate_overlapping_faces(rig)
 build(rig)
 verify(rig,(here.parents[1]/'src/main/java/org/slavicmyths/entity/boss/end/stargazer/StarSkill.java').read_text())
 (out/'rig.json').write_text(json.dumps(rig,separators=(',',':')))
 # Standalone animation asset for authoring and inspection, also shipped with the native rig.
 (out/'animations.json').write_text(json.dumps({'format_version':'1.8.0','animations':{'animation.stargazer.'+n:{'loop':a['loop'],'animation_length':a['length'],'bones':a['tracks']} for n,a in rig['animations'].items()}},separators=(',',':')))
 (root/'textures/entity').mkdir(parents=True,exist_ok=True)
 shutil.copyfile(p/'stargazer.png',root/'textures/entity/stargazer.png')
 print(f"Stargazer: {len(rig['cubes'])} cuboids, {len(rig['bones'])} bones, {len(rig['animations'])} clips")
