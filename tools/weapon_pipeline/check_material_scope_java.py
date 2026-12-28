"""Compile/run actual Java material scope math in an isolated output directory."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,hashlib,json,subprocess
ROOT=_project_path(Path(__file__)).resolve().parents[2]

def run(out,scope):
    out=_project_path(Path(out));out.mkdir(parents=True,exist_ok=True);classes=out/'classes';classes.mkdir(exist_ok=True)
    cp=(_project_path(ROOT/'build/animation-system-checks/classpath.txt')).read_text().strip()
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    sources=[_project_path(ROOT/'tools/weapon_pipeline/checks/NativeMaterialScopeChecks.java'),_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeMaterialObjectScope.java'),_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine/NativeParameterInterpolation.java')]
    compiled=subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-proc:none','-cp',cp,'-d',str(classes),*map(str,sources)],capture_output=True,text=True)
    (out/'compile.log').write_text(compiled.stdout+'\n'+compiled.stderr,encoding='utf8')
    if compiled.returncode:raise RuntimeError(compiled.stdout+'\n'+compiled.stderr)
    resource=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_4103414242_lens.json')
    result=subprocess.run([str(java/'java.exe'),'-cp',str(classes)+';'+cp,'com.atlanticpho.destiny2mod.client.render.NativeMaterialScopeChecks',str(scope),str(resource)],capture_output=True,text=True)
    (out/'run.log').write_text(result.stdout+'\n'+result.stderr,encoding='utf8')
    if result.returncode:raise RuntimeError(result.stdout+'\n'+result.stderr)
    receipt=json.loads(result.stdout.strip().splitlines()[-1]);receipt['sources']=[dict(path=str(p),sha256=hashlib.sha256(p.read_bytes()).hexdigest()) for p in sources]
    receipt['scope']=dict(path=str(_project_path(Path(scope)).resolve()),sha256=hashlib.sha256(_project_path(Path(scope)).read_bytes()).hexdigest())
    (out/'receipt.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8');print(json.dumps(receipt));return receipt

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--scope',type=Path,required=True);a=p.parse_args();run(a.out,a.scope)
