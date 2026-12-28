"""Static original wrapper binding rows and reciprocal fields; never runs a binding."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct,sys,hashlib,collections
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
from inspect_clips import array
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex

def pin(p):
    p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
    ap=argparse.ArgumentParser();ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    a.out.mkdir(parents=True,exist_ok=False)
    inventory=_project_path(Path('E:/A2/solar_child_assembly_sources_20261014_run1/report.json'))
    owned=json.loads(inventory.read_text());paths={c['tag']:_project_path(Path(c['source']['path']))for w in owned['wrappers']for c in w['components']}
    paths['80C3A559']=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/native_locomotion_20261011/rig_variants_run1/small_raw/80C3A559.bin')
    n=CurrentNativeIndex();schemas=CurrentSchemaIndex(n);sources={};wrappers=[]
    def endpoint(b,at,w,destination):
        tag,schema,offset,key,index,mode,reserved=struct.unpack_from('<IIQIhbb',b,at)
        if reserved or mode not in (0,2):raise ValueError('Additional actual original endpoint mode')
        result=dict(tag=f'{tag:08X}',schema=f'{schema:08X}',offset=offset,key=f'{key:08X}',component_index=index,mode=mode)
        if tag==0xffffffff:
            if (schema,offset,index)!=(0xffffffff,0,-1):raise ValueError('Invalid endpoint differs')
            result.update(runtime_schema='FFFFFFFF',runtime_offset=0,optional10=0)
            return result
        if mode==0 and w['components'][index]['tag']!=f'{tag:08X}':raise ValueError('Actual component order differs')
        p=paths[f'{tag:08X}'];data=p.read_bytes();sources[f'{tag:08X}']=pin(p)
        size=schemas.schema(schema)['declared_value_size'];result['raw_definition']=data[offset:offset+size].hex()
        owner,runtime,back=struct.unpack_from('<IIQ',data,offset)
        result['pose_requirement']=None
        if destination:
            if owner!=tag:raise ValueError('Reciprocal original owner differs')
            if struct.unpack_from('<IIQ',data,back)!=(tag,schema,offset):raise ValueError('Reciprocal endpoint differs')
            result.update(runtime_schema=f'{runtime:08X}',runtime_offset=back,optional10=data[offset+16],
                          raw_runtime=data[back:back+schemas.schema(runtime)['declared_value_size']].hex())
            if schema==0x80809a9d:
                count,format,flags=struct.unpack_from('<iiB',data,offset+32)
                result['pose_requirement']=dict(count=count,format=format,flags=flags)
        else:
            # A provider such as98D2 carries an accessor and a relative owner;
            # it is not a destination's reciprocal9A9E field.
            result.update(runtime_schema='FFFFFFFF',runtime_offset=0,optional10=0)
        return result
    for w in owned['wrappers']:
        p=_project_path(Path(w['source']['path']));assert pin(p)['sha256']==w['source']['sha256'];b=p.read_bytes();rows=[]
        for index,at in enumerate(array(b,24,56)):
            first=endpoint(b,at,w,True);second=endpoint(b,at+24,w,False);flags=struct.unpack_from('<I',b,at+48)[0]
            if first['mode']!=0:raise ValueError('Actual destination is not local')
            if second['tag']=='FFFFFFFF' and first['optional10']==0:raise ValueError('Actual required source endpoint is absent')
            row=dict(index=index,offset=at,raw56=b[at:at+56].hex(),first=first,second=second,flags30=flags)
            rows.append(row)
        wrappers.append(dict(tag=w['tag'],source=pin(p),rows=rows))
    checks=[]
    for global_rva,schema in [(0x287a078,0x80809591),(0x28658e0,0x80809a9d),(0x28658d8,0x80809a9e),(0x2867028,0x8080979d),(0x28664f8,0x808098cc)]:
        source=schemas.schema(schema);descriptor=struct.unpack_from('<Q',n.image,global_rva)[0]
        assert any(int(x['descriptor'],16)==descriptor for x in source['native_identities'])
        checks.append(dict(global_rva=f'{global_rva:08X}',schema=source))
    report=dict(tool=pin(__file__),inventory=pin(inventory),native_image=pin(n.path),native=native,typed_globals=checks,
                wrappers=wrappers,endpoint_sources=sources,
                branch_counts=dict(collections.Counter(f'{r["first"]["schema"]}->{r["second"]["schema"]}'for w in wrappers for r in w['rows'])),
                source_only=True,no_compilation=True,no_native_execution=True,no_vm=True,no_mc=True,
                remaining=['Actual9A9D pose admission must call the selected provider with this source requirement',
                           'Actual979D/98CC lifecycle dispatcher source declarations and component callbacks',
                           'Concrete shared actor assembly publishes these binding states before callbacks'])
    out=a.out/'report.json';out.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(rows=sum(len(w['rows'])for w in wrappers),wrappers=len(wrappers),report=pin(out))))
if __name__=='__main__':main()
