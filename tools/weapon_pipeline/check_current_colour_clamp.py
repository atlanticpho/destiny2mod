"""Reproducible CPU/operator checks; no Gradle/client or production mutation."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[2]


def main():
    p=argparse.ArgumentParser();p.add_argument('--out',required=True);a=p.parse_args()
    out=_project_path(Path(a.out)).resolve();out.mkdir(parents=True,exist_ok=True)
    source=_project_path(ROOT/'build/weapon-six-items-20261013/business-material6/current-source')
    lens=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_4103414242_lens.json')
    layers=json.loads(lens.read_text())['layers'];layer=next(l for l in layers if l['material']=='80CFBA18')
    profile=layer['vertex_deformation'];samples=[]
    assert profile['program']=='colour_x_clamp_v1' and profile['neutral_inputs']=={}
    assert set(profile['expressions'])=={'0','3','5'}
    assert profile['units_per_metre']==38
    assert hashlib.sha256((source/'materials/80CFBA18_Vertex.bin').read_bytes()).hexdigest()=='d3a5d1336b90e46525f35e1c77054e4077e21031922eea668c8c9a5292902777'
    # Independent scalar transcription of the fresh VS's first three clamps:
    # TFX lerp target=0, base=.05/.025/.075; source X maps to local -Z.
    # These expectations do not call the production expression/deformation code.
    for value in [-.5,0,.01,.25,.5,.75,.99,1,1.5]:
        fade=min(1,max(0,value));positions={}
        for bone,mesh in profile['meshes'].items():
            positions[bone]=[[*pos[:2],pos[2]-38*(1-fade)*(.05*col[1]+.025*col[0]+.075*col[2])]for pos,col in zip(mesh['positions'],mesh['colours'])]
        samples.append(dict(input=value,positions=positions))
    fixture=out/'source-vs-expectations.json';fixture.write_text(json.dumps(dict(profile=profile,input_key='64590948',samples=samples),indent=2))
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    gson=next((Path.home()/'.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson/2.10.1').rglob('*.jar'))
    classes=out/'classes';classes.mkdir(exist_ok=True)
    main_classes=_project_path(ROOT/'build/classes/java/main')
    # The renderer's signatures refer to Minecraft types. Use the resolved
    # local compile classpath without bootstrapping a game or stubbing types.
    classpath_file=_project_path(ROOT/'build/animation-system-checks/classpath.txt')
    dependencies=classpath_file.read_text().strip().split(os.pathsep)
    if any(not _project_path(Path(entry)).exists() for entry in dependencies):raise ValueError('Refresh resolved local compile classpath')
    cp=os.pathsep.join(map(str,[classes,main_classes,gson,*dependencies]))
    commands=[([sys.executable,'-m','unittest','test_source_vertex_deform','-v'],_project_path(ROOT/'tools/weapon_pipeline')),
        ([str(java/'javac.exe'),'-encoding','UTF-8','-proc:none','-cp',cp,'-d',str(classes),str(_project_path(ROOT/'tools/weapon_pipeline/NativeColourClampCurrentCheck.java')),str(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeVertexDeformation.java'))],ROOT),
        ([str(java/'java.exe'),'-cp',cp,'NativeColourClampCurrentCheck',str(fixture)],ROOT)]
    receipts=[]
    for index,(command,cwd) in enumerate(commands):
        result=subprocess.run(command,cwd=cwd,capture_output=True,text=True,encoding='utf-8',errors='replace');log=out/f'{index:02}.log'
        log.write_text(result.stdout+result.stderr);receipts.append(dict(command=command,cwd=str(cwd),exit_code=result.returncode,log=str(log),log_sha256=hashlib.sha256(log.read_bytes()).hexdigest()))
        if result.returncode:break
    files=[lens,_project_path(ROOT/'tools/weapon_pipeline/source_vertex_deform.py'),_project_path(ROOT/'tools/weapon_pipeline/test_source_vertex_deform.py'),_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeVertexDeformation.java'),main_classes/'com/atlanticpho/destiny2mod/client/render/NativeObjectChannels$Expression.class',classpath_file,fixture]
    receipt=dict(status='PASS' if len(receipts)==3 and all(x['exit_code']==0 for x in receipts)else 'FAIL',commands=receipts,files={str(f):hashlib.sha256(f.read_bytes()).hexdigest()for f in files})
    (out/'receipt.json').write_text(json.dumps(receipt,indent=2));print(json.dumps(dict(status=receipt['status'],receipt=str(out/'receipt.json'))))
    return 0 if receipt['status']=='PASS' else 1


if __name__=='__main__':raise SystemExit(main())
