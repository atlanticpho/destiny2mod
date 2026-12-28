"""Restore Well's six ungated original screen/light works, without new art.

Only the small source declarations are published. Existing pinned Solar/HOS
parameter programs and Blade shared light shaders are reused by identity.
"""
from __future__ import annotations
import argparse, hashlib, json, re, struct
from pathlib import Path
from trace_player import array, resource, pointer
from source_auxiliary_records import snapshot

ROOT=Path(__file__).resolve().parents[3]
ASSETS=ROOT/'src/main/resources/assets/destiny2mod'
PREFIX='native_skills/well/bdca_source/'
OWNED={1:23,7:23,8:23,10:23,11:23,12:33}
SEQUENCE_SHA='db34f305fb00a4361d86af94e8766670ef6c2f2c4785eccb5e6a89b1bb2a50d4'

def enc(v): return (json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf-8')
def sha(v): return hashlib.sha256(v).hexdigest()
def read(p): return json.loads(p.read_text(encoding='utf-8-sig'))

def restore_edges(sequence):
    """Keep original ordering, gates and times; exclude only unclosed siblings."""
    chosen={1:[('g',2),('g',4),('g',5),('g',8)],2:[('g',3),('w',1)],3:[('w',0)],4:[('w',i)for i in (2,3,4,5,6)],
            6:[('w',7),('w',8),('w',9)],7:[('w',i) for i in (10,11,12,13,14,15,16,18)]}
    for index,children in chosen.items():sequence['groups'][index]['children']=[(i<<16)|(kind=='w') for kind,i in children]
    return chosen

def build(sequence_path,resources,inputs):
    binary=sequence_path.read_bytes()
    if sha(binary)!=SEQUENCE_SHA:raise ValueError('Different original Well BDCA sequence')
    timeline=read(ASSETS/PREFIX/'parameter/timeline.json')['sequences'][0]
    runtime=resource(binary,16)[1];runtime_works=array(binary,runtime+0xD0,48)
    works=[];parameters=set();materials=set()
    for index,kind in OWNED.items():
        row=timeline['works'][index];at=row['offset'];runtime_at=pointer(binary,runtime_works[index]+32)
        if row['kind']!=kind or binary[at+28]!=kind:raise ValueError('Different Well auxiliary work')
        tag=f'{struct.unpack_from("<I",binary,at+(0x28 if kind==23 else 0x24))[0]:08X}'
        source=(resources/(tag+'.bin')).read_bytes()
        w=dict(sequence='80C3BDCA',work=index,kind=kind,offset=at,tag=tag,
            source_sequence_sha256=SEQUENCE_SHA,**snapshot(binary,at,runtime_at,kind,'80C3BDCA',index),original_resource=source.hex())
        if kind==23:
            if len(source)!=80:raise ValueError('Different source screen ABI')
            w.update(weight=f'{struct.unpack_from("<I",source,0x40)[0]:08X}',effect=f'{struct.unpack_from("<I",source,0x44)[0]:08X}')
            parameters.update((w['weight'],w['effect']))
        else:
            if len(source)!=272:raise ValueError('Different source light ABI')
            for name,offset in [('raster',0xD0),('compute',0xE0),('shading',0xE8),('visibility',0xEC)]:w[name]=f'{struct.unpack_from("<I",source,offset)[0]:08X}'
            materials.update((w['raster'],w['compute']));parameters.update((w['shading'],w['visibility']))
        works.append(w)
    shared={}
    for name in ['solar_full/source_run12','hammer_of_sol_cast_held/source_run5']:
        cat=ASSETS/'native_skills'/name/'catalog.json';data=read(cat)
        for tag in parameters&data['parameters'].keys():
            ref=data['parameters'][tag];value=read(ASSETS/ref['resource'].split(':',1)[1]);original=value['source']
            path=inputs/(tag+'.bin')
            if not path.exists():path=Path(original['path'])
            if sha(path.read_bytes())!=original['sha256']:raise ValueError('Different original shared parameter '+tag)
            shared[tag]=dict(catalog=str(cat),converted=ref,original=original)
    if set(shared)!=parameters:raise ValueError('Missing original parameter consumer: '+str(parameters-set(shared)))
    blade=read(ASSETS/'native_skills/hunter_blade_fx/source_run1/catalog.json')
    stages=[dict(material=s['material'],stage=s['stage'],body_sha256=s['body_sha256']) for s in blade['stages'] if s['material'] in materials]
    if {(s['material'],s['stage']) for s in stages}!={('80A5A8AD','Vertex'),('80A5A8AD','Pixel'),('80A5A8AE','Compute')}:raise ValueError('Missing shared original light shader ABI')
    return dict(schema=1,item=2274196887,sequence='80C3BDCA',source_sequence_sha256=SEQUENCE_SHA,works=works,
        shared_parameters=shared,shared_light_stages=stages,
        MC_boundary='Actual paid BDCA scene clock, owner/chest/hand routes, camera and light-grid host. No fabricated gate input.',
        unresolved=['3557489A','Work5 body overlays','Work6 gated branches','Work39 flare17'],visual_acceptance=False)

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--sequence',type=Path,required=True);p.add_argument('--resources',type=Path,required=True);p.add_argument('--inputs',type=Path,required=True);p.add_argument('--report',type=Path,required=True);a=p.parse_args()
    data=build(a.sequence,a.resources,a.inputs);base=ASSETS/PREFIX
    files={'parameter/auxiliary.json':enc(data)}
    timeline=read(base/'parameter/particles_timeline.json');restore_edges(timeline['sequences'][0]);files['parameter/particles_timeline.json']=enc(timeline)
    admission=read(base/'parameter/admission.json');admission['selected_work23']=[1,7,8,10,11];admission['selected_work33']=[12];admission['auxiliary_original_gates_modified']=False;files['parameter/admission.json']=enc(admission)
    catalog=read(base/'catalog.json')
    for name,blob in files.items():
        (base/name).write_bytes(blob);key='well_bdca_'+Path(name).stem;catalog['parameters'][key]=dict(resource='destiny2mod:'+PREFIX+name,bytes=len(blob),sha256=sha(blob))
    blob=enc(catalog);(base/'catalog.json').write_bytes(blob)
    pin=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeWellBdcaSourceAssetPins.java';text=pin.read_text(encoding='utf-8');text=re.sub(r'SHA256="[0-9a-f]{64}"','SHA256="'+sha(blob)+'"',text);pin.write_text(text,encoding='utf-8')
    a.report.write_bytes(enc(dict(schema=1,installed=True,catalog_sha256=sha(blob),selected_work23=[1,7,8,10,11],selected_work33=[12],new_textures=0,new_shaders=0,new_models=0,original_sequence_sha256=SEQUENCE_SHA,MC_run=False,Gradle_run=False,visual_acceptance=False)))
    print('Well original screens5/light1 installed; original model/animation/shaders unchanged; catalog='+sha(blob))

if __name__=='__main__':main()
