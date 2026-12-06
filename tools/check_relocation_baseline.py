"""Compare unresolved Markdown destinations against the original Git snapshot."""
import json
import os
from pathlib import Path
import re
import subprocess
from urllib.parse import unquote

os.chdir(Path(__file__).resolve().parents[1])
m = json.loads(Path('maintenance/documentation-relocation.json').read_text(encoding='utf-8'))
mapping = m['mapping']
head = subprocess.check_output(['git','rev-parse','HEAD']).decode().strip()
files = subprocess.check_output(['git','ls-tree','-r','--name-only',head,'docs']).decode().splitlines()
requests = [f'{head}:{p}' for p in files if p.endswith('.md')]
result = subprocess.run(['git','cat-file','--batch'],input=('\n'.join(requests)+'\n').encode(),stdout=subprocess.PIPE,check=True).stdout
offset = 0
broken = []
checked = 0
for request in requests:
    end = result.index(b'\n',offset)
    size = int(result[offset:end].split()[-1])
    raw = result[end+1:end+1+size]
    offset = end+size+2
    old = request.split(':',1)[1]
    for match in re.finditer(r'\]\(([^\s)]+)\)',raw.decode('utf-8-sig')):
        url=unquote(match[1])
        if re.match(r'[A-Za-z]+:|/',url):continue
        file=url.split('#')[0]
        target=os.path.normpath(os.path.join(os.path.dirname(old),file)).replace('\\','/') if file else old
        checked+=1
        if not Path(mapping.get(target,target)).exists():broken.append({'file':mapping.get(old,old),'target':url})
report=json.loads(Path('maintenance/documentation-relocation-checks.json').read_text(encoding='utf-8'))
report['baseline_head']=head
report['baseline_unresolved_targets']=len(broken)
report['baseline_targets_checked']=checked
from collections import Counter
before = Counter(x['file'] for x in broken)
after = Counter(x['file'] for x in report['unresolved_targets'])
report['files_with_additional_unresolved_links'] = {p:n-before[p] for p,n in after.items() if n>before[p]}
report['baseline_python_syntax_error']=subprocess.run(['git','show',head+':tools/military_resources.py'],stdout=subprocess.PIPE,check=True).stdout.decode('utf-8-sig')
try:compile(report['baseline_python_syntax_error'],'military_resources.py','exec');report['baseline_python_syntax_error']=False
except SyntaxError:report['baseline_python_syntax_error']=True
Path('maintenance/documentation-relocation-checks.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print('Baseline unresolved:',len(broken),'Current:',len(report['unresolved_targets']),'Baseline syntax error:',report['baseline_python_syntax_error'])
