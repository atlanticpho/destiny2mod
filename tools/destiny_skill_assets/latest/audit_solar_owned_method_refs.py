"""Read exact typed method references in extracted Solar-owned component sources."""
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(ROOT/'tools/weapon_pipeline'),str(Path(__file__).parent)]
from trace_player import resource
from trace_action_graph import typed

def pin(p):
    p=Path(p);b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',required=True,type=Path);a=ap.parse_args()
    out=a.out.resolve()
    if out.exists():raise FileExistsError('Fresh static evidence required')
    folder=Path('E:/A2/solar_grenade_field_owner_20261013_run1');tags=(folder/'components.txt').read_text().split()+(folder/'wrappers.txt').read_text().split()
    rows=[];inputs=[];parts=[];patterns=[];schemas=(0x80802DCC,0x80804020,0x8080364D,0x80803648)
    for tag in tags:
        p=folder/'raw'/f'{tag}.bin';b=p.read_bytes();inputs.append(pin(p))
        if tag not in (folder/'wrappers.txt').read_text().split():
            parts.append(dict(component=tag,parts=[dict(field_offset=at,schema=f'{resource(b,at)[0]:08X}',offset=resource(b,at)[1])for at in (8,16,24)]))
        else:
            patterns.append(dict(pattern=tag,members=[dict(offset=at,component=f'{struct.unpack_from("<I",b,at)[0]:08X}')for at in typed(b,8,12,0x80809ACD)]))
        for at in range(0,len(b)-23,4):
            cls,ordinal,target,target_cls,offset=struct.unpack_from('<IIIIQ',b,at)
            if cls not in schemas or cls!=target_cls or ordinal>127:continue
            target_path=folder/'raw'/f'{target:08X}.bin';valid=False
            if target_path.exists():
                tb=target_path.read_bytes()
                valid=offset+16<=len(tb) and struct.unpack_from('<II',tb,offset)==(target,cls)
            rows.append(dict(source=tag,offset=at,owner_schema=f'{cls:08X}',ordinal=ordinal,target=f'{target:08X}',target_owner_offset=offset,target_reciprocal_owner_header_verified=valid,raw24=b[at:at+24].hex()))
    report=dict(schema=1,tool=pin(__file__),inputs=inputs,component_parts=parts,pattern_members=patterns,typed_method_refs=rows,scope='Only the explicitly extracted Solar-owned component and pattern lists; no ordinal identity inferred from arbitrary matches',native_code_executed=False,VM_run=False,GPU_run=False,MC_run=False,individual_effect_test_run=False,production_modified=False)
    out.mkdir(parents=True);p=out/'owned_method_refs.json';p.write_text(json.dumps(report,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(p),method_refs=len(rows))))
if __name__=='__main__':main()
