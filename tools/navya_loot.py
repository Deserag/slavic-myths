"""Navya material loot; canonical souls are awarded only by the soul progression authority."""
import json
from pathlib import Path
R=Path(__file__).resolve().parents[1]
D=R/'src/main/resources/data/slavicmyths/loot_table/entities'
def item(name,lo=1,hi=1,conditions=None):
 e={'type':'minecraft:item','name':'slavicmyths:'+name}
 if lo!=1 or hi!=1:e['functions']=[{'function':'minecraft:set_count','count':lo if lo==hi else {'type':'minecraft:uniform','min':lo,'max':hi}}]
 if conditions:e['conditions']=conditions
 return e
def pool(entry):return {'rolls':1,'entries':[entry]}
def save(name,pools):
 D.mkdir(parents=True,exist_ok=True);(D/(name+'.json')).write_text(json.dumps({'type':'minecraft:entity','pools':pools,'random_sequence':'slavicmyths:entities/'+name},indent=2)+'\n')
def main():
 for mob,material in [('navka','navya_ash'),('rootling','living_root'),('bone_crawler','bone_thorn')]:
  curse={'type':'minecraft:alternatives','children':[item('soul_blight',conditions=[{'condition':'minecraft:random_chance','chance':.005}])]}
  save(mob,[pool(curse),pool(item(material,1,2))])
 branch=item('guardian_branch',2,5);branch['functions'].append({'function':'minecraft:enchanted_count_increase','enchantment':'minecraft:looting',
                          'count':{'type':'minecraft:uniform','min':0,'max':1},'limit':5})
 save('grove_guardian',[pool(item('grove_core')),pool(branch),pool(item('soul_blight'))])
 save('navya_wisp',[])
 print('Navya materials and curse preserved; canonical souls owned by server reward paths')
if __name__=='__main__':main()
