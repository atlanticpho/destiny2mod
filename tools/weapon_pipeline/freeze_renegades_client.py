"""Freeze real compiled classes/resources and a disposable actual-client world."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from artifact_store import ArtifactStore
import argparse,hashlib,json,shutil,subprocess
from pathlib import Path
REPO=_project_path(Path(__file__)).resolve().parents[2]

def rewrite_output_paths(args,source_root,frozen):
    # Rewrite only frozen outputs, not build/moddev or other live dependencies.
    for kind in ('classes/java/main','classes/java/gameTest','resources/main','resources/gameTest'):
        old,new=source_root/kind,frozen/kind
        for separator in ('/','\\','\\\\'):
            args=args.replace(str(old).replace('\\',separator),str(new).replace('\\',separator))
    return args
def run(name,ids,baseline=None,java_sources=(),resource_paths=(),javac=None,client_seed=None,launch_template=None):
    frozen=_project_path(REPO/'build'/('renegades-frozen-'+name))
    client=_project_path(REPO/'build'/('renegades-client-'+name))
    if frozen.exists() or client.exists():raise ValueError('Preserve earlier attempts; choose a fresh run name')
    source_root=_project_path(Path(baseline)).resolve() if baseline else _project_path(REPO/'build')
    seed=_project_path(Path(client_seed)).resolve() if client_seed else _project_path(REPO/'build/renegades-client-feedback-iris-r9-20261019')
    template=_project_path(Path(launch_template)).resolve() if launch_template else source_root/'launch.args'
    required=[source_root/k for k in ('classes/java/main','classes/java/gameTest','resources/main','resources/gameTest')]+[seed/'options.txt',template]
    missing=[str(p)for p in required if not p.exists()]
    if missing:raise ValueError('Required input missing; historical baselines were explicitly deleted. Build current outputs and supply --launch-template / --client-seed before allocating a run: '+', '.join(missing))
    if '"-cp"'not in template.read_text().splitlines():raise ValueError('Launch template must contain the explicit quoted -cp entry')
    if java_sources and (not baseline or not javac):raise ValueError('Isolated compilation requires a frozen baseline and explicit javac')
    store=ArtifactStore();store.depend_on([source_root,seed,template])
    token=store.reserve('frozen-client',[frozen,client])
    for kind in ('classes/java/main','classes/java/gameTest','resources/main','resources/gameTest'):
        source=source_root/kind
        if kind.startswith('resources/'):
            store.snapshot_tree(source,frozen/kind)
        else:
            # javac modifies class files in place; these must remain private copies.
            shutil.copytree(source,frozen/kind)
    deltas=[]
    for relative in resource_paths:
        requested=_project_path(REPO/'src/main/resources'/relative)
        sources=sorted(p for p in requested.rglob('*')if p.is_file())if requested.is_dir()else [requested]
        for source in sources:
            target=_project_path(frozen/'resources/main'/source.relative_to(REPO/'src/main/resources'))
            target.parent.mkdir(parents=True,exist_ok=True)
            store.shared_copy(source,target)
            deltas.append(dict(path=source.relative_to(REPO).as_posix(),sha256=hashlib.sha256(source.read_bytes()).hexdigest()))
    if java_sources:
        if not baseline or not javac:raise ValueError('Isolated compilation requires a frozen baseline and explicit javac')
        lines=(source_root/'launch.args').read_text().splitlines()
        cp=lines[lines.index('"-cp"')+1].strip('"').replace('\\\\','\\')
        cp=str(frozen/'classes/java/main')+';'+str(source_root/'classes/java/gameTest')+';'+str(_project_path(REPO/'build/moddev/artifacts/neoforge-21.1.233.jar'))+';'+cp
        annotations=sorted((Path.home()/'.gradle/caches/modules-2/files-2.1/org.jetbrains/annotations').glob('*/*/*.jar'))
        if not annotations:raise ValueError('JetBrains compile-only annotations are missing from the local dependency cache')
        cp+=';'+str(annotations[-1])
        empty=frozen/'empty-sourcepath';empty.mkdir()
        for kind in ('main','gameTest'):
            selected=[p for p in java_sources if p.startswith('src/'+kind+'/java/')]
            if not selected:continue
            arguments=['-proc:none','--release','21','-encoding','UTF-8','-sourcepath',str(empty),'-classpath',cp,'-d',str(frozen/'classes/java'/kind)]
            for relative in selected:
                source=_project_path(REPO/relative)
                arguments.append(str(source))
                deltas.append(dict(path=relative,sha256=hashlib.sha256(source.read_bytes()).hexdigest()))
            argfile=frozen/('compile-'+kind+'.args')
            argfile.write_text('\n'.join('"'+a.replace('\\','\\\\')+'"' for a in arguments),encoding='utf8')
            result=subprocess.run([javac,'-J-Duser.language=en','@'+str(argfile)],capture_output=True,text=True,encoding='utf8',errors='replace')
            (frozen/('compile-'+kind+'.log')).write_text(result.stdout+result.stderr,encoding='utf8')
            if result.returncode:raise RuntimeError(result.stdout+result.stderr)
    rows=[]
    for kind in ('classes/java/main','classes/java/gameTest','resources/main','resources/gameTest'):
        for path in sorted((frozen/kind).rglob('*')):
            if path.is_file():rows.append(dict(path=path.relative_to(frozen).as_posix(),sha256=hashlib.sha256(path.read_bytes()).hexdigest()))
    client.mkdir();baseline=seed
    for folder in ('config','defaultconfigs','mods','saves/heat-preview'):
        if (baseline/folder).exists():
            if folder=='mods':
                for mod in (baseline/folder).glob('*.jar'):
                    if mod.name not in ('destiny2mod-1.0.0.jar','renegades-validation-only.jar'):store.shared_copy(mod,client/folder/mod.name)
            else:shutil.copytree(baseline/folder,client/folder)
    shutil.copy2(baseline/'options.txt',client/'options.txt')
    args=template.read_text()
    # Rewrite paths in this NEW launch file, preserving historical evidence.
    import re
    args=re.sub(r'E:[/\\]+destiny2mod-template-1\.21\.10[/\\]+build[/\\]+([^;"\r\n]+)',
        lambda m:str(_project_path(Path(m.group(0).replace('\\\\','\\')))).replace('\\','/'),args,flags=re.I)
    args=rewrite_output_paths(args,source_root,frozen)
    args=args.replace('-Ddestiny2mod.renegadesClientValidation=true',
        '-Ddestiny2mod.renegadesClientValidation=true\n-Ddestiny2mod.renegadesWeapons='+','.join(ids))
    (frozen/'launch.args').write_text(args,encoding='utf8')
    (frozen/'manifest.json').write_text(json.dumps(dict(schema=2,weapons=ids,files=rows,baseline=str(source_root),source_deltas=deltas),indent=2),encoding='utf8')
    (frozen/'artifact-token.txt').write_text(token,encoding='ascii')
    store.complete(token,disposable=True)
    print(json.dumps(dict(frozen=str(frozen),client=str(client),files=len(rows))),flush=True)
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('name');p.add_argument('ids',nargs='+')
    p.add_argument('--baseline');p.add_argument('--java-source',action='append',default=[])
    p.add_argument('--resource',action='append',default=[]);p.add_argument('--javac')
    p.add_argument('--client-seed');p.add_argument('--launch-template')
    a=p.parse_args();run(a.name,a.ids,a.baseline,a.java_source,a.resource,a.javac,a.client_seed,a.launch_template)
