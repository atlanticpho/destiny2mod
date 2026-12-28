"""Install the frozen selected Maul spin/wave source bundle and literal setters."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,hashlib,json,subprocess,sys,struct
ROOT=_project_path(Path(__file__)).resolve().parents[3]
SOURCE=_project_path(Path('E:/A2/solar_burning_maul_20261018_run1/melee_damage_followup'))
ORIGINAL='8facd85e4394393923ca8bc99581b174665131e65ce3ba515465e2d39c6af4a5'
BASE=SOURCE/'attack_fx_runtime_assets_frozen/assets/destiny2mod/native_skills/burning_maul_attack_fx/source_run1'
def sha(b):return hashlib.sha256(b).hexdigest()
def enc(v):return (json.dumps(v,ensure_ascii=False,indent=2)+'\n').encode()
def main():
    ap=argparse.ArgumentParser();ap.add_argument('--install',action='store_true');a=ap.parse_args()
    subprocess.run([sys.executable,str(SOURCE/'stage_attack_fx_candidate.py'),'--check'],cwd=ROOT,check=True)
    raw=(_project_path(BASE/'catalog.json')).read_bytes();assert sha(raw)==ORIGINAL
    c=json.loads(raw);assert not c['runtime_admitted'] and len(c['CPU'])==6 and len(c['stages'])==19
    pending=[]
    for path in BASE.rglob('*'):
        if path.is_file():pending.append((_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_skills/burning_maul_attack_fx/source_run1'/path.relative_to(BASE)),path.read_bytes()))
    sys.path[:0]=[str(_project_path(ROOT/x))for x in ('tools/weapon_pipeline','tools/destiny_skill_assets/latest','build/weapon-tools/python')]
    import prepare_solar_grenade_field_owner as source
    from hud_transition import decode_scalar_curve
    setters=[]
    for tag,folder in [('80C3B408','selected_spin_action_components'),('80C3B4A1','selected_spin_action_components'),('80C3B41E','advancing_components')]:
        path=SOURCE/folder/'raw'/f'{tag}.bin'
        if not path.exists():
            contract=json.loads((_project_path(BASE/'parameter/source_contract.json')).read_bytes())
            paths=[_project_path(Path(seq['source']['path']))for phase in contract['phases']for seq in phase['sequences']if seq['sequence']==tag]
            assert len(paths)==1;path=paths[0]
        b=path.read_bytes()
        for n in source.sequence_nodes(b):
            at=n['offset']
            if n['group']!='work' or b[at+28]!=3:continue
            curve=decode_scalar_curve(b,at+0x28,'latest',input_names=['source_time','bound'])
            literal=curve['bytecode']==[0x42,0,0x4c,0] and len(curve['constants'])==1
            bits=[list(struct.unpack('<4I',struct.pack('<4f',*v)))for v in curve['constants']]
            setters.append(dict(sequence=tag,work=n['index'],offset=at,original112=b[at:at+112].hex(),selector=b[at+32],
                target=f'{struct.unpack_from("<I",b,at+0x68)[0]:08X}',namespace=f'{struct.unpack_from("<I",b,at+0x6c)[0]:08X}',
                reset_on_end=b[at+0x70],literal=literal,bytecode=bytes(curve['bytecode']).hex(),constant_bits=bits,source={'path':str(path),'bytes':len(b),'sha256':sha(b)}))
    setter_raw=enc(dict(works=setters,policy='Only source-authored literal writes to the own phase. No held or parent import inferred.'))
    loc='destiny2mod:native_skills/burning_maul_attack_fx/source_run2/parameter/setters.json'
    c['parameters']['burning_maul_attack_fx_setters']={'resource':loc,'bytes':len(setter_raw),'sha256':sha(setter_raw)}
    c.update(source_only=False,runtime_admitted=True,whole_skill_test_allowed=False,
        frozen_source_catalog={'resource':'destiny2mod:native_skills/burning_maul_attack_fx/source_run1/catalog.json','bytes':len(raw),'sha256':ORIGINAL},
        scope='Selected spin F0 and independently supplied moving actor scenes. MC authority owns source actor selection and pose. Unknown creation inputs are not assigned here.')
    current=enc(c)
    pending.extend([(_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_skills/burning_maul_attack_fx/source_run2/parameter/setters.json'),setter_raw),
                    (_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_skills/burning_maul_attack_fx/source_run2/catalog.json'),current)])
    java=('package com.atlanticpho.destiny2mod.client.render;\nfinal class NativeBurningMaulAttackFxSourceAssetPins {\n'
        ' static final boolean RUNTIME_ADMITTED=true;\n'
        ' static final String CATALOG="destiny2mod:native_skills/burning_maul_attack_fx/source_run2/catalog.json";\n'
        f' static final String SHA256="{sha(current)}";\n private NativeBurningMaulAttackFxSourceAssetPins(){{}}\n}}\n').encode()
    pending.append((_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBurningMaulAttackFxSourceAssetPins.java'),java))
    for p,b in pending:
        if a.install:p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
        assert p.read_bytes()==b,p
    print('PASS actual spin/wave FX installed',len(pending),'files; pin',sha(current),'literal setters',len(setters))
if __name__=='__main__':main()
