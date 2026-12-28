"""Compare the actual Java gradient8 implementation with current C2ED10 math."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,subprocess
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from reticle_material import evaluate

def run():
    repo=_project_path(Path(__file__)).resolve().parents[2];out=_project_path(repo/'build/renegades-full-motion-20261018/gradient-java');out.mkdir(exist_ok=True)
    curves={}
    def walk(node):
        if isinstance(node,dict):
            if node.get('op')=='gradient8':curves[json.dumps(node['constants'])]=node['constants']
            for child in node.values():walk(child)
        elif isinstance(node,list):
            for child in node:walk(child)
    for path in _project_path(Path('E:/A1/weapons/renegades_20261018')).glob('*/converted/current_runtime/native/*_lens.json'):walk(read(path))
    if not curves:raise ValueError('No current gradient8 curves found')
    cases=[]
    for c in curves.values():
        samples={0.,.1,.5,.85,.9,1.}
        for knot in c[9]+c[10]:samples.update(float(np.float32(knot)+np.float32(d))for d in (-.00001,0,.00001))
        for x in sorted(samples):
            e=dict(op='gradient8',constants=c,arg=dict(op='constant',value=[x]*4));cases.append(dict(expression=e,expected=evaluate(e,{})))
    write(out/'cases.json',cases)
    gson=next((Path.home()/'.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson/2.10.1').glob('*/*.jar'))
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'));sources=[_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeMaterialTime.java'),_project_path(repo/'tools/weapon_pipeline/checks/CurrentGradientChecks.java')]
    subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-cp',str(gson),'-d',str(out),*map(str,sources)],check=True)
    result=subprocess.run([str(java/'java.exe'),'-cp',str(out)+';'+str(gson),'CurrentGradientChecks',str(out/'cases.json')],check=True,text=True,capture_output=True)
    receipt=dict(json.loads(result.stdout),sources=[dict(path=str(p),sha256=sha(p.read_bytes()))for p in sources],scope='Java versus current C2ED10 arithmetic; no client appearance claim')
    write(out/'receipt.json',receipt);print(result.stdout)
if __name__=='__main__':run()
