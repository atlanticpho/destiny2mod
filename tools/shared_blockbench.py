"""One content-keyed Electron runtime per installed Blockbench version."""
import argparse,hashlib,json,pathlib
from artifact_store import ArtifactStore,sha

def prepare(asar,store=None):
    asar=pathlib.Path(asar).resolve();install=asar.parent.parent;store=store or ArtifactStore()
    files=sorted([p for p in install.iterdir() if p.is_file() and not p.name.startswith('Uninstall')]+list((install/'locales').glob('*')))
    signatures=[(p.relative_to(install).as_posix(),sha(p)) for p in files]+[('resources/app.asar',sha(asar))]
    key=hashlib.sha256(json.dumps(signatures).encode()).hexdigest()
    runtime=store.root/'toolchains/managed/blockbench'/key
    with store.lock('blockbench-prepare'):
        if runtime.exists():
            manifest=json.loads((runtime/'runtime-manifest.json').read_text())
            if manifest['files']!=[list(x)for x in signatures]:raise RuntimeError('Shared runtime signature differs')
            for p,digest in signatures[:-1]:
                if sha(runtime/p)!=digest:raise RuntimeError('Shared runtime modified: '+p)
            return runtime/'Blockbench.exe'
        token=store.reserve('blockbench-runtime',[runtime])
        for p in files:store.shared_copy(p,runtime/p.relative_to(install))
        app=runtime/'resources/app';app.mkdir(parents=True)
        (app/'package.json').write_text(json.dumps(dict(name='d2-shared-qa',version='1.0.0',main='main.cjs')))
        (app/'main.cjs').write_text("'use strict';\nconst fs=require('node:fs'),p=require('node:path');\nconst entry=process.env.D2_BB_QA_BOOTSTRAP;\nif(!entry || !p.isAbsolute(entry) || !entry.endsWith('.cjs') || !fs.statSync(entry).isFile())throw Error('Missing isolated QA bootstrap');\nrequire(entry);\n",encoding='utf8')
        (runtime/'runtime-manifest.json').write_text(json.dumps(dict(files=signatures,original_asar=str(asar),token=token),indent=2))
        store.complete(token,disposable=True)
        return runtime/'Blockbench.exe'

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('asar');a=p.parse_args();print(prepare(a.asar))
