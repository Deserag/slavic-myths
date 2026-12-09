"""Reproduce the exact accepted V2 rig from the archived authoring source."""
import base64, hashlib, json, pathlib, shutil, subprocess, sys, tempfile, zlib
here=pathlib.Path(__file__).resolve().parent
source=zlib.decompress(base64.b64decode((here/'approved_v2.py.zlib.b64').read_text()))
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
 shutil.copyfile(p/'rig.json',out/'rig.json')
 (root/'textures/entity').mkdir(parents=True,exist_ok=True)
 shutil.copyfile(p/'stargazer.png',root/'textures/entity/stargazer.png')
 print('Accepted V2: 2427 cuboids, 71 bones, 3 original clips')
