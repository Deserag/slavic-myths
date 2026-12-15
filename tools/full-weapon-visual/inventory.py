"""Build evidence inventory without equating screenshot existence with visual acceptance."""
import json,subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
assets=ROOT/'src/main/resources/assets/slavicmyths'
shots=ROOT/'build/visual-qa/weapons/baseline'
ids=(shots/'registry-ids.txt').read_text().splitlines()
changed=set(subprocess.check_output(['git','diff','--name-only','9c595b9e348b015a4ffe35762acdd8a4f350ac18','80de0c551d57085a5183dd7ec8c56b76181269af'],cwd=ROOT,text=True).splitlines())
lang=json.loads((assets/'lang/en_us.json').read_text(encoding='utf-8'))
def graph(id):
 seen=set();todo=['slavicmyths:item/'+id]
 while todo:
  ref=todo.pop()
  if ref in seen or not ref.startswith('slavicmyths:'):continue
  seen.add(ref);p=assets/'models'/ (ref.split(':')[1]+'.json')
  if not p.exists():continue
  d=json.loads(p.read_text(encoding='utf-8'))
  if 'parent' in d:todo.append(d['parent'])
  todo.extend(o['model'] for o in d.get('overrides',[]) if 'model' in o)
 return sorted(seen)
rows=[]
for id in ids:
 models=graph(id);paths=[str(p.relative_to(ROOT)).replace('\\','/') for p in sorted(shots.glob(id+'-*.png'))]
 row=dict(registry_id='slavicmyths:'+id,display_name=lang.get('item.slavicmyths.'+id,id),weapon_category='accessory' if id=='badlands_copper_crown' else 'weapon_catalog',priority_redesign=any('src/main/resources/assets/slavicmyths/models/'+m.split(':')[1]+'.json' in changed for m in models),model_files=models)
 for key in ['renderer','grip_region','grip_anchor','primary_axis','firstperson_right','firstperson_left','thirdperson_right','thirdperson_left','animation_states','paired_states','material_validation','inventory_regression','projectile_validation']:row[key]='BLOCKED'
 row.update(issues_found=[],changes_applied=[],verification_method='Real Minecraft client capture; acceptance review pending. Baseline covers eight views only, not all skill/form states.',screenshot_paths=paths,final_status='BLOCKED')
 rows.append(row)
out=ROOT/'build/visual-qa/weapons/inventory';out.mkdir(parents=True,exist_ok=True)
(out/'manifest.json').write_text(json.dumps(dict(registered_catalog_count=len(ids)-1,accessory_count=1,discovered_model_count=len(set(m for r in rows for m in r['model_files'])),captured_frames=sum(len(r['screenshot_paths']) for r in rows),visual_acceptance_complete=False,weapons=rows),ensure_ascii=False,indent=2),encoding='utf-8')
print('manifest entries',len(rows))
