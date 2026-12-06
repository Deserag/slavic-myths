"""Compatibility view for equipment source audits; validates each explicit extraction before reversing it."""
from pathlib import Path
import json,re,hashlib
ROOT=Path(__file__).resolve().parents[2]
def load(name):
 p=ROOT/'tools/refactoring/fixtures'/name
 return json.loads(p.read_text(encoding='utf8')) if p.exists() else []
def normalize_names(text):
 data=load('equipment-additional-relocation.json')
 if data:
  for old,new in sorted(data['classes'].items(),key=lambda x:-len(x[1])):text=text.replace(new,old)
  text=text.replace('org.slavicmyths.content.armor.unique.*','org.slavicmyths.equipment.*')
 return text
TOKEN=re.compile(r'"""[\s\S]*?"""|//[^\n]*|/\*[\s\S]*?\*/|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|[\w$]+|[^\s]',re.U)
def tokens(text):
 return [x for x in TOKEN.findall(text) if not x.startswith(('//','/*'))]
def without_imports(text):
 return re.sub(r'\b(?:package|import)\s+[^;]+;','',text)
def equivalent(a,b):return tokens(without_imports(normalize_names(a)))==tokens(without_imports(normalize_names(b)))
from functools import lru_cache

def reverse_aux(rel,text):
 for row in reversed(load('equipment-auxiliary-definitions.json')+load('armor-material-extractions.json')+load('rune-stage-definitions.json')):
  if row['file']==rel:
   for new,old in reversed(row['pairs']):text=text.replace(new,old)
 return text

def matches(rel,a,b):return equivalent(reverse_aux(rel,a),reverse_aux(rel,b))

@lru_cache(maxsize=1)
def family_sources():
 virtual={}
 def current(rel):
  if rel not in virtual:virtual[rel]=(ROOT/rel).read_text(encoding='utf8')
  return virtual[rel]
 rows=load('equipment-family-separation.json')+load('rune-family-separation.json')
 for row in reversed(rows):
  rel=row['file']
  assert matches(rel,current(rel),row['after']),rel+' subscriber/facade differs'
  for helper,expected in row['helpers'].items():
   actual=current(helper)
   for new,old in row.get('accessor_fixes',[]):actual=actual.replace(new,old)
   assert matches(helper,actual,expected),helper+' execution/state body differs'
  virtual[rel]=row['before']
  virtual.update(row.get('helpers_before',{}))
 return virtual

def canonical_source(path):
 path=Path(path);rel=path.resolve().relative_to(ROOT).as_posix()
 virtual=family_sources();text=virtual.get(rel)
 if text is None:text=reverse_aux(rel,path.read_text(encoding='utf8'))
 for row in reversed(load('rune-marine-definitions.json')+load('rune-stage-definitions.json')):
  if row['file']==rel:
   for new,old in reversed(row['pairs']):text=text.replace(new,old)
 for row in load('accessory-family-extractions.json'):
  if row['file']==rel:text=text.replace(row['new'],row['old'])
 for row in load('armor-family-extractions.json'):
  if row['file']==rel:
   for new,old in reversed(row['pairs']):text=text.replace(new,old)
 for row in load('equipment-bootstrap-separation.json')+load('reward-armor-extractions.json'):
  if normalize_names(row['file'].replace('/','.'))==normalize_names(rel.replace('/','.')):
   verify_bootstrap()
   text=row['before']
 return text

def contains_tokens(haystack,needle):
 return any(haystack[i:i+len(needle)]==needle for i in range(len(haystack)-len(needle)+1))

def class_body(source,name):
 ts=tokens(source)
 start=next(i for i in range(len(ts)-1) if ts[i]=='class' and ts[i+1]==name)
 start=ts.index('{',start);depth=0
 for end in range(start,len(ts)):
  if ts[end]=='{':depth+=1
  elif ts[end]=='}':
   depth-=1
   if depth==0:return ts[start:end+1]
 raise AssertionError('Unclosed class '+name)

@lru_cache(maxsize=1)
def verify_bootstrap():
 rows=load('equipment-bootstrap-separation.json')+load('reward-armor-extractions.json')+load('equipment-nested-adapters.json')
 for extra in ('base-plate-extraction.json','nether-trophy-item-extraction.json'):
  value=load(extra)
  if value:rows.append(value)
 for row in rows:
  rel=row['file']
  mapped=load('equipment-additional-relocation.json')['classes'].get(rel.removeprefix('src/main/java/').removesuffix('.java').replace('/','.'),None)
  current_rel='src/main/java/'+mapped.replace('.','/')+'.java' if mapped else rel
  actual=family_sources().get(current_rel)
  if actual is None:actual=(ROOT/current_rel).read_text(encoding='utf8')
  if __package__:
   from .base_weapon_contract import reverse_base_weapon
  else:
   from base_weapon_contract import reverse_base_weapon
  actual=reverse_base_weapon(current_rel,actual)
  assert equivalent(actual,row['after']),rel+' bootstrap facade changed'
  helpers=row.get('helpers',{})
  if row.get('helper'):helpers={**helpers,row['helper']:row['helper_content']}
  for helper,expected in helpers.items():
   assert matches(helper,(ROOT/helper).read_text(encoding='utf8'),expected),helper+' construction changed'
  helper_tokens=tokens(normalize_names('\n'.join(reverse_aux(helper,(ROOT/helper).read_text(encoding='utf8')) for helper in helpers)))
  if row.get('preserved_body'):
   expected=tokens(row['preserved_body'])
   assert contains_tokens(helper_tokens,expected),rel+' nested implementation changed'
   new_ctor=re.search(r'public\s+(\w+)\s*\(',row['preserved_body'])[1]
   nested=re.findall(r'public static final class (\w+)',row['after'])
   old_name=next(name for name in nested if new_ctor.endswith(name) or name in ('PlateArmor','Trophy','Amulet'))
   original=class_body(row['before'],old_name)
   original=[new_ctor if token==old_name else token for token in original]
   index=next(i for i in range(len(original)-1) if original[i]==new_ctor and original[i+1]=='(')
   target=next(i for i in range(len(expected)-1) if expected[i]==new_ctor and expected[i+1]=='(')
   if expected[target-1]=='public' and original[index-1]!='public':original.insert(index,'public')
   assert original==expected,rel+' nested constructor/body extraction changed'
  restored=actual
  pairs=row.get('pairs',[])
  if pairs:
   for new,old in reversed(pairs):
    assert contains_tokens(helper_tokens,tokens(normalize_names(old))),rel+' original constructor absent in owned factory'
    restored=restored.replace(new,old)
   assert equivalent(restored,row['before']),rel+' factory substitution changed wiring'
  for pair in row.get('registration_pairs',[]):
   assert contains_tokens(helper_tokens,tokens(normalize_names(pair['factory_constructor']))),rel+' factory constructor changed'
   assert pair['factory_constructor'].replace('properties.get()','properties()')==pair['constructor']
   restored=restored.replace(pair['after'],pair['before'])
  if row.get('registration_pairs'):assert equivalent(restored,row['before']),rel+' registration order/ID changed'
 return len(rows)

def verify_additional():
 data=load('equipment-additional-relocation.json')
 if not data:return 0
 for old,new in data['classes'].items():
  path=ROOT/'src/main/java'/(new.replace('.','/')+'.java')
  assert path.is_file(),new
  assert not (ROOT/'src/main/java'/(old.replace('.','/')+'.java')).exists(),old
  actual=canonical_source(path);expected=data['sources'][old]
  # Package/import adapters are the only allowed relocation changes.
  actual=actual[actual.index('public '):];expected=expected[expected.index('public '):]
  assert equivalent(actual,expected),old+' relocation/body contract changed'
 return len(data['classes'])

def verify_owned_boundaries():
 violations=[]
 exceptions=load('equipment-boundary-exceptions.json')
 for rel,exception in exceptions.items():
  actual=(ROOT/'src/main/java/org/slavicmyths'/rel).read_text(encoding='utf8')
  digest=hashlib.sha256(' '.join(tokens(actual)).encode('utf8')).hexdigest()
  assert digest==exception['token_sha256'],rel+' mixed weapon adapter changed; review ownership exception'
 pattern=re.compile(r'\bnew\s+(?:[\w$]+\.)*(?:ArmorItem|ArmorMaterial|FolkAccessoryItem)\s*\(|\bextends\s+(?:[\w$]+\.)*(?:ArmorItem|FolkAccessoryItem)\b|\bimplements\s+[^\{;]+\bICurioItem\b')
 java=ROOT/'src/main/java/org/slavicmyths'
 for path in java.rglob('*.java'):
  rel=path.relative_to(java).as_posix()
  owned=rel.startswith(('content/armor/','content/accessories/'))
  source=path.read_text(encoding='utf8')
  if not owned and rel not in exceptions and pattern.search(source):violations.append(rel+' contains equipment implementation')
  if owned and re.search(r'\b(?:net\.minecraft\.client|org\.slavicmyths\.client)\.',source):violations.append(rel+' references client implementation')
 assert not violations,'\n'.join(violations)
 return len(list((java/'content/armor').rglob('*.java')))+len(list((java/'content/accessories').rglob('*.java')))

if __name__=='__main__':
 families=load('equipment-family-separation.json')
 family_sources()
 for row in families:
  for proof in row['proof']:
   if proof['kind'] in ('move','instance_move','cross_package_move'):
    expected=re.sub(r'@(?:SubscribeEvent|Override)(?:\([^)]*\))?\s*','',proof['before'])
    expected=re.sub(r'\bprivate\s+','public ' if proof['kind']=='cross_package_move' and 'static' in expected.split('{',1)[0] else '',expected,count=1)
    if proof['kind']=='instance_move':expected=re.sub(r'\bpublic\s+','public static ',expected,count=1)
    if proof['kind']=='cross_package_move' and not '(' in proof['before'].split('=')[0]:expected=proof['before']
    assert tokens(expected)==tokens(proof['moved']),'Moved member changed during separation'
 for row in families:
  for proof in row['proof']:
   if proof['kind']=='adapter_move':
    assert tokens(proof['before'].split('{',1)[1])==tokens(re.sub(r'\baccessory\b','this',proof['moved'].split('{',1)[1])),'Adapted receiver changed execution'
   elif proof['kind']=='state_alias':
    assert tokens(proof['moved'])==tokens(proof['before']),'State initializer changed'
   elif proof['kind']=='package_access':
    assert tokens(re.sub(r'\bprivate\s+','',proof['before'],count=1))==tokens(proof['after']),'Package visibility changed more than access'
 print('Owned boundaries PASS:',verify_owned_boundaries(),'common armor/accessory classes; no outside armor/accessory implementations except the documented mixed weapon/Curios adapter; no client dependencies')
 print('Family facade/execution/state contracts PASS:',len(families),'steps;',verify_bootstrap(),'bootstrap boundaries;',verify_additional(),'additional equipment relocations')
