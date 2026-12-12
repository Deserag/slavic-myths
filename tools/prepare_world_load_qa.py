"""Experimental startup diagnostic; blocked by host JAR permissions in this session.

Use the normal tools/world-load-qa.gradle init script for gameplay measurements.
This diagnostic is not evidence that any GameTest completed.
"""
from pathlib import Path
import argparse
import gzip
import hashlib
import json
import os
import re
import shutil
import struct
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]


def quote(value):
    return '"' + str(value).replace('\\', '/').replace('"', '\\"') + '"'


def prepare(destination):
    dest = destination.resolve()
    assert dest.is_relative_to((ROOT / 'build/world-load-qa').resolve())
    dest.mkdir(parents=True, exist_ok=True)
    assert not (dest / 'snapshot.json').exists(), 'Use a fresh session directory; snapshots are immutable.'
    source = ROOT / 'build/storage-overhaul'
    assert (source / 'verified-classes/org/slavicmyths/SlavicMyths.class').is_file(), 'Compile current sources first.'
    java = Path('C:/Program Files/Java/jdk-21.0.12/bin')
    properties = dict(line.split('=', 1) for line in (ROOT / 'gradle.properties').read_text().splitlines()
                      if '=' in line and not line.startswith('#'))
    game_source = ROOT / f'build/moddev/artifacts/neoforge-{properties["neo_version"]}.jar'
    game_extra = next((ROOT / 'build/moddev/artifacts').glob('*client-extra*'))
    game = dest / f'neoforge-{properties["neo_version"]}-qa-runtime.jar'
    written = set()
    with zipfile.ZipFile(game, 'w', compression=zipfile.ZIP_STORED) as target:
        for original in (game_source, game_extra):
            with zipfile.ZipFile(original) as archive:
                for entry in archive.infolist():
                    if entry.filename not in written:
                        target.writestr(entry.filename, archive.read(entry.filename)); written.add(entry.filename)
    classes = dest / 'classes'
    shutil.copytree(source / 'verified-classes', classes)
    resources = dest / 'resources'
    shutil.copytree(ROOT / 'build/resources/main', resources)
    shutil.copytree(ROOT / 'src/main/resources', resources, dirs_exist_ok=True)
    metadata = resources / 'META-INF/neoforge.mods.toml'
    text = metadata.read_text(encoding='utf-8').replace('${mod_version}', properties['mod_version']).replace('${neo_version}', properties['neo_version'])
    metadata.write_text(text, encoding='utf-8')
    # Minimal native structure template, with no imported world or user save.
    def named(kind, name, payload):
        encoded = name.encode(); return bytes([kind]) + struct.pack('>H', len(encoded)) + encoded + payload
    raw = named(10, '', named(3, 'DataVersion', struct.pack('>i', 3955))
                + named(9, 'size', bytes([3]) + struct.pack('>i3i', 3, 48, 16, 48))
                + named(9, 'palette', bytes([10]) + struct.pack('>i', 0))
                + named(9, 'blocks', bytes([10]) + struct.pack('>i', 0))
                + named(9, 'entities', bytes([10]) + struct.pack('>i', 0)) + b'\x00')
    template = resources / 'data/slavicmyths_loadqa/structure/empty.nbt'
    template.parent.mkdir(parents=True, exist_ok=True); template.write_bytes(gzip.compress(raw, mtime=0))
    library = dest / 'lib'; library.mkdir()
    for cached in sorted((source / 'dependencies').glob('*.jar')):
        canonical = re.sub(r'^(?:\d{3}-|extra-)', '', cached.name)
        target = library / canonical
        if not target.exists(): shutil.copy2(cached, target)
    dependencies = sorted(library.glob('*.jar'))
    module_names = ('bootstraplauncher-', 'securejarhandler-', 'JarJarFileSystems-', 'asm-', 'asm-commons-', 'asm-util-', 'asm-tree-', 'asm-analysis-')
    module_paths = []
    for prefix in module_names:
        candidates = [p for p in dependencies if p.name.startswith(prefix)
                      and p.name[len(prefix):1 + len(prefix)].isdigit()]
        assert candidates, prefix
        module_paths.append(candidates[0])
    runtime = [p for p in dependencies if not any(value in p.name for value in (
        'curios-neoforge', 'jei-', 'xaeros-', 'neoforge-21.', 'natives-', 'linux-', 'osx-', 'macos-'))]
    runtime = [p for p in runtime if p not in module_paths]
    runtime.append(game)
    work = dest / 'server'
    def relative(path): return Path(os.path.relpath(path, work)).as_posix()
    (dest / 'legacy-classpath.txt').write_text('\n'.join(relative(p) for p in runtime), encoding='utf-8')
    cp = ';'.join(str(p) for p in dependencies + [game, classes])
    compile_args = ['-encoding', 'UTF-8', '--release', '21', '-proc:none', '-classpath', quote(cp), '-d', quote(classes),
                    quote(ROOT / 'tools/world-load-qa/WorldLoadTests.java')]
    (dest / 'compile.args').write_text('\n'.join(compile_args), encoding='utf-8')
    subprocess.run([str(java / 'javac.exe'), '@' + str(dest / 'compile.args')], check=True, cwd=ROOT)
    work = dest / 'server'
    (work / 'mods').mkdir(parents=True)
    curios = next(p for p in dependencies if 'curios-neoforge-' in p.name)
    shutil.copy2(curios, work / 'mods/curios.jar')
    (work / 'eula.txt').write_text('eula=true\n')
    (work / 'server.properties').write_text('level-name=loadqa-world\nonline-mode=false\nserver-ip=127.0.0.1\nserver-port=0\n'
                                          'view-distance=3\nsimulation-distance=3\nmax-tick-time=120000\nsync-chunk-writes=false\n')
    (dest / 'mod-folders.properties').write_text('slavicmyths=' + relative(classes) + ';' + relative(resources) + '\n', encoding='utf-8')
    head = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip()
    args = ['-Xms1G', '-Xmx3G', '-p', quote(';'.join(relative(p) for p in module_paths)), '--add-modules', 'ALL-MODULE-PATH',
            '--add-opens', 'java.base/java.util.jar=cpw.mods.securejarhandler',
            '--add-opens', 'java.base/java.lang.invoke=cpw.mods.securejarhandler',
            '--add-exports', 'java.base/sun.security.util=cpw.mods.securejarhandler',
            '--add-exports', 'jdk.naming.dns/com.sun.jndi.dns=java.naming',
            '-DlegacyClassPath.file=../legacy-classpath.txt',
            '-Dfml.modFoldersFile=../mod-folders.properties',
            '-DignoreList=mixinextras-neoforge-0.5.5.jar,client-extra,neoforge-',
            '-Dneoforge.enableGameTest=true', '-Dneoforge.gameTestServer=true',
            '-Dneoforge.enabledGameTestNamespaces=slavicmyths_loadqa', '-Djava.awt.headless=true',
            '-Dslavicmyths.loadqa.output=..', '-Dslavicmyths.loadqa.head=' + head,
            '-cp', quote(';'.join(relative(p) for p in runtime)), 'cpw.mods.bootstraplauncher.BootstrapLauncher',
            '--launchTarget', 'forgeserverdev', '--fml.fmlVersion', '4.0.45',
            '--fml.mcVersion', '1.21.1', '--fml.neoForgeVersion', properties['neo_version'],
            '--fml.neoFormVersion', '20240808.144430', '--nogui']
    (dest / 'launch.args').write_text('\n'.join(args), encoding='utf-8')
    paths = sorted((ROOT / 'src/main/java').rglob('*.java')) + sorted((ROOT / 'src/main/resources').rglob('*'))
    digest = hashlib.sha256(); count = 0
    for path in paths:
        if not path.is_file(): continue
        digest.update(path.relative_to(ROOT).as_posix().encode()); digest.update(hashlib.sha256(path.read_bytes()).digest()); count += 1
    manifest = {'head': head, 'dirty': subprocess.check_output(['git', 'status', '--porcelain'], cwd=ROOT, text=True),
                'source_resource_sha256': digest.hexdigest(), 'hashed_files': count, 'marine_changed_by_this_task': False,
                'java': str(java / 'java.exe'), 'working_directory': str(work), 'session': str(dest)}
    (dest / 'snapshot.json').write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding='utf-8')
    print(json.dumps({'session': str(dest), 'work': str(work), 'args': str(dest / 'launch.args')}, ensure_ascii=False))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(); parser.add_argument('destination', type=Path)
    prepare(parser.parse_args().destination)
