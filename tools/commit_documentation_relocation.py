"""Commit relocation using an isolated index, preserving owner edits/staging."""
import json
import os
from pathlib import Path
import subprocess
import tempfile

os.chdir(Path(__file__).resolve().parents[1])
def git(*args, **kw): return subprocess.check_output(['git', *args], **kw)
m=json.loads(Path('maintenance/documentation-relocation.json').read_text(encoding='utf-8'))
mapping=m['mapping']
initial=Path(os.environ['TEMP'],'slavic-docs-status-before.txt').read_text(encoding='utf-16' if Path(os.environ['TEMP'],'slavic-docs-status-before.txt').read_bytes().startswith(b'\xff\xfe') else 'utf-8-sig').splitlines()
deleted=[line[3:] for line in initial if line.startswith('D ')]
original=git('ls-tree','-r','--name-only','HEAD').decode().splitlines()
changed=set(git('diff','--name-only','HEAD').decode().splitlines())
original=[p for p in original if p.startswith('docs/') or p in changed]
for old in deleted:
    if old.startswith('docs/') and old not in mapping:
        if old.startswith('docs/evidence/'): mapping[old]=old.replace('docs/evidence/','tests/evidence/',1)
        elif old.startswith('docs/qa/'): mapping[old]=old.replace('docs/qa/','tests/manual/audits/',1)
        else: raise ValueError(old)
temp=Path(tempfile.gettempdir(),'slavic-docs-commit.index')
assert not temp.exists()
env=dict(os.environ,GIT_INDEX_FILE=str(temp))
git('read-tree','HEAD',env=env)
removals=[]
additions=[]
for old in original:
    target=mapping.get(old,old)
    if old.startswith('docs/'):
        removals.append(old)
        if old in deleted:
            blob=git('rev-parse','HEAD:'+old).decode().strip()
            git('update-index','--add','--cacheinfo','100644',blob,target,env=env)
        elif Path(target).exists(): additions.append(target)
    elif old not in deleted and old != '.gitignore' and Path(old).exists():
        additions.append(old)
git('update-index','--force-remove','-z','--stdin',input=('\0'.join(removals)+'\0').encode(),env=env)
git('add','-f','--pathspec-from-file=-','--pathspec-file-nul',input=('\0'.join(additions)+'\0').encode(),env=env)

# Stage only migration changes in the three files with pre-existing owner edits.
prefix={}
for old,new in mapping.items():
    if len(old.split('/'))>2:
        tail='/'.join(old.split('/')[2:]);prefix['/'.join(old.split('/')[:2])+'/']=new[:-len(tail)]
prefix.update({'docs/qa-handoff/':'tests/manual/handoff/','docs/maintenance/':'maintenance/archive/','docs/audit/':'history/audit/'})
replacements=sorted({**prefix,**mapping}.items(),key=lambda x:-len(x[0]))
for old in ('.gitignore','docs/SHIP_SAIL_EDITOR_20261203.md','docs/qa/boss-audit-20261106/REPORT.md'):
    text=git('show','HEAD:'+old).decode('utf-8')
    for source,target in replacements:text=text.replace(source,target)
    blob=git('hash-object','-w','--stdin',input=text.encode()).decode().strip()
    git('update-index','--add','--cacheinfo','100644',blob,mapping.get(old,old),env=env)
newfiles=list(Path('maintenance').glob('documentation-relocation*.json'))+[Path('maintenance/DOCUMENTATION_LAYOUT.md')]+list(Path('tools').glob('*documentation*relocation*.py'))+[Path('tools/documentation_path.py'),Path('tools/reorganize_documentation.py'),Path('tools/repair_relocated_links.py'),Path('tools/check_relocation_baseline.py')]
for p in newfiles:git('add','-f','--',str(p),env=env)
git('diff','--cached','--check',env=env)
print(git('diff','--cached','--stat',env=env).decode()[-1800:])
print(git('commit','-m','Reorganize project documentation by purpose and preserve resource paths',env=env).decode()[-1500:])
# Rebuild only the index from the new commit, then reinstate each owner-staged deletion.
# No worktree file is changed by read-tree or update-index.
git('read-tree','HEAD')
for old in deleted:git('update-index','--force-remove','--',mapping.get(old,old))
temp.unlink()
print('Owner staged deletions restored:',len(deleted))
