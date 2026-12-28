"""Inspect only the Solar Grenade's selected pattern and its parent channels.

Serialized initial values and word-list labels are evidence, not live inputs.
No VM, native callback, global tag search, game or production write is performed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,hashlib,json,struct,sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
from source_object_channels import component
from source_motion import source_names

KEYS=('72AC5D68','D2163A00','FF04497C','B0A4D3F0')
SOURCES={
 '80C35726':_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw')),
 '80C34750':_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw')),
}

def pin(p):
    b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def inspect(tag,folder):
    p=folder/(tag+'.bin');b=p.read_bytes();g=component(b,tag)
    runtime=16+struct.unpack_from('<q',b,16)[0]
    definition=24+struct.unpack_from('<q',b,24)[0]
    if struct.unpack_from('<IIQ',b,runtime)!=(int(tag,16),0x80809597,definition):raise ValueError('Runtime definition reference differs')
    if struct.unpack_from('<IIQ',b,definition)!=(int(tag,16),0x808095B1,runtime):raise ValueError('Definition runtime reference differs')
    count=struct.unpack_from('<Q',b,runtime+0x50)[0]
    header=runtime+0x58+struct.unpack_from('<q',b,runtime+0x58)[0]
    if struct.unpack_from('<I',b,header-4)[0]!=0x80809FB8 or struct.unpack_from('<QI',b,header)!=(count,0x80800090):raise ValueError('Original initial float4 table differs')
    if count!=len(g['channels']):raise ValueError('Channel count mismatch')
    rows=[]
    for key in KEYS:
        if key not in g['channels']:continue
        row=g['channels'][key];at=header+16+row['index']*16
        rows.append(dict(key=key,channel=row,serialized_initial_offset=at,serialized_initial=list(struct.unpack_from('<4f',b,at)),
                         initial_is_live_producer=False,namespace_edges={name:[e for e in edges if e['target_hash']==key]for name,edges in g['namespace_tables'].items()}))
    return dict(source=pin(p),definition_schema='80809597',runtime_schema='808095B1',rows=rows)

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Preserve earlier evidence')
    labels=source_names(set(KEYS),_project_path(Path('D:/download/Charm_Latest/wordlist.txt.gz')))
    result=dict(schema=1,source_version='245048.26.10.05.2202.v500_live.main',tool=pin(_project_path(Path(__file__))),
                graphs={tag:inspect(tag,folder)for tag,folder in SOURCES.items()},matching_wordlist_labels=labels,
                interpretation='35726 imports all three particle channels from parent namespace 811C9DC5. Parent34750 exposes D2163A00 as an engine leaf and computes72AC5D68 from D2163A00/B0A4D3F0; opcode04 is unsupported by this bounded decoder. FF04497C has no entry in this parent. All serialized initial float4s are zero, not verified live values.',
                semantic_boundary='D2163A00 matches charge_duration and FF04497C matches distance_to_target. Names do not establish field phase or actual dynamic values. Pending pattern source field alone does not establish a sustained ground effect.',
                native_phase_verified=False,native_live_inputs_verified=False,production_modified=False)
    a.out.parent.mkdir(parents=True,exist_ok=True);a.out.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(output=str(a.out),graphs=len(result['graphs']),labels=labels,native_phase_verified=False)))

if __name__=='__main__':main()
