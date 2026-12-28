"""Collect the body's owned 808025FA pose bank without naming unknown contexts.

Keep exact bank-row identity through the action pool and native Hash64 records.
The two 48-byte families and central 8-byte family are structural roles only;
their live weights, time inputs and registry dimension 2 producer are not guessed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import itertools
import json
import sqlite3
import struct
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from collect_named_melee_actions import ref,save
from collect_native_airborne import WEAPONS,require
from decode_action_selectors import decode_registry,fnv,select
from inspect_clips import inspect
from trace_action_graph import typed
from trace_player import resource,u32

CORE={'80C304B0':'80809AD8','80C2FFB0':'80809B06','80C2FF98':'8080289F',
      '80C2FF9B':'80808AB6','80C2FFAA':'808025FA','80C2FFAF':'80802625',
      '80C3AC72':'80809B06','80C3ABDE':'80809B06','80C2FFB8':'80809B06',
      '80C2FFB7':'8080269C','80A8AD3A':'80808BE0'}


def collect(raw):
    inputs={}
    def read(tag):
        p=raw/(tag+'.bin');b=p.read_bytes()
        require(struct.unpack_from('<Q',b)[0]==len(b),'Invalid source length '+tag)
        inputs[tag]=dict(**ref(p),schema=CORE[tag]);return b
    actor=read('80C304B0');owned={u32(actor,o):o for o in typed(actor,8,12,0x80809ACD)}
    require(all(int(t,16) in owned for t in ('80C2FFB0','80C2FFB8','80C3AC72','80C3ABDE')),'Actor ownership differs')
    component=read('80C2FFB0');cls,origin=resource(component,24)
    require(cls==0x808025F8,'Body action component differs')
    require(tuple(u32(component,origin+o) for o in (0xA8,0xAC,0x124,0x128))==
            (0x80C2FF98,0x80C2FF9B,0x80C2FFAA,0x80C2FFAF),'Owned pose-bank fields differ')
    bank=read('80C2FFAA');selector=read('80C2FFAF');pool=read('80C2FF98')
    registry=decode_registry(read('80C2FF9B'),{})
    groups=typed(bank,8,48,0x808023C1)
    descriptors=typed(pool,0x58,48,0x80808BDE);handles=typed(pool,8,16,0x80808BDF)
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    entries=[]
    for i,g in enumerate(groups):
        for field,stride,schema in ((0,48,0x808023C4),(16,8,0x808023C5),(32,48,0x808023C4)):
            for o in typed(bank,g+field,stride,schema):
                index=u32(bank,o);require(index<len(descriptors),'Pose index outside action pool')
                p=descriptors[index];hi=u32(pool,p+40)
                require(hi<len(handles) and pool[p+24:p+40]==pool[handles[hi]:handles[hi]+16],'Pool handle identity differs')
                h=f'{struct.unpack_from("<Q",pool,p+32)[0]:016X}'
                physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h,)).fetchall()
                require(len({(z[0],z[1]) for z in physical})==1 and physical[0][1]==0x80808BE0,'Pose reference is ambiguous/non-clip')
                entries.append(dict(group=i,group_offset=g,field_offset=field,entry_offset=o,entry_schema=f'{schema:08X}',
                    raw_entry_hex=bank[o:o+stride].hex(),bank_row=index,descriptor_offset=p,descriptor_raw48_hex=pool[p:p+48].hex(),
                    hash64=h,clip=f'{physical[0][0]:08X}',serialized_weight=struct.unpack_from('<f',bank,o+4)[0] if stride==8 else None,
                    physical_resolution=[dict(hash=f'{z[0]:08X}',schema=f'{z[1]:08X}',package=z[2],offset=z[3]) for z in physical],
                    source_role='central_family' if field==16 else 'family_'+str(field),phase=None,live_weight_or_time_recovered=False))
    nodes=[]
    for o in typed(selector,24,36,0x8080262A):
        v=struct.unpack_from('<7I3hH',selector,o)
        nodes.append(dict(offset=o,names=[],name_hash=f'{v[6]:08X}',packed_fields=list(v[:6]),greater=v[7],less=v[8],result=v[9],flags=v[10]))
    tree=dict(type=2,conditions=nodes,links=[list(struct.unpack_from('<hh',selector,o)) for o in typed(selector,40,4,0x80802629)],choices=[[i] for i in range(len(groups))])
    probes=[]
    for token,weapon,stance,kind,sex in itertools.product(registry[2],WEAPONS,('stand','crouch'),('titan','hunter','warlock'),('male','female')):
        labels={0:'',1:stance,3:weapon,10:'combat',11:'ground',20:kind,21:sex};context={k:fnv(v) for k,v in labels.items()};context[2]=token
        result=select(tree,context,registry)
        require(result.get('choices') is not None and len(result['choices'])==1,'Unresolved bounded source context')
        probes.append(dict(labels=labels,unnamed_dimension_2_token=token,selection=result,native_input_assignment_verified=False))

    # Preserve the exact finger-only grip evidence; it is not an arm-hold pose.
    rig=read('80C3AC72');skel=read('80C3ABDE');rp=resource(rig,24)[1];sp=resource(skel,24)[1]
    desc=typed(rig,rp+0xB8,52,0x80808C56);bones=typed(skel,sp+0x90,16,0x80808642)
    targets=[struct.unpack_from('<h',rig,o+44)[0] for o in desc]
    names=[f'{u32(skel,o):08X}' for o in bones];parents=[struct.unpack_from('<i',skel,o+4)[0] for o in bones]
    grip=read('80A8AD3A');header=inspect(grip,'80A8AD3A')
    masks=[sorted({v for block in header['blocks'] for v in block['channel_masks'][k]}) for k in range(3)]
    require(masks==[list(range(19,49))]*3,'Grip owner domain changed')
    wrists={names.index('67CB838C'),names.index('EA6B9DDE')};contacts={names.index('CAA7BCC3'),names.index('EF4BAB19')}
    def below_wrist(i):
        seen=set()
        while i>=0:
            require(i not in seen,'Skeleton parent cycle');seen.add(i)
            if i in wrists:return True
            i=parents[i]
        return False
    require(all(targets[c] not in wrists|contacts and below_wrist(targets[c]) for c in masks[0]),'Grip channels no longer restricted to wrist descendants')
    layer_owner=read('80C2FFB8');lc,lo=resource(layer_owner,24)
    require(lc==0x8080263C and u32(layer_owner,lo+0x14C)==0x80C2FFB7,'Owned layer table differs')
    layer=read('80C2FFB7');ls=typed(layer,8,32,0x808028F9)
    named=[o for o in ls if f'{u32(layer,o+16):08X}'==fnv('grip')];require(len(named)==1,'Named grip layer is ambiguous')
    grip_routes=[]
    for gi,g in enumerate(typed(layer,named[0],16,0x80802903)):
        for o in typed(layer,g,80,0x80802905):
            h=f'{struct.unpack_from("<Q",layer,o+72)[0]:016X}'
            resolved={f'{x[0]:08X}' for x in db.execute('SELECT hash32 FROM hash64 WHERE hash64=?',(h,))}
            if resolved=={'80A8AD3A'}:grip_routes.append(dict(group=gi,node_offset=o,hash64=h,raw80_hex=layer[o:o+80].hex()))
    require(grip_routes,'Named grip layer no longer references the audited clip')
    return dict(status='owned_body_pose_bank_references',source_version='245048.26.10.05.2202.v500_live.main',
        tool=ref(__file__),source_lock=ref(EV/'source_lock_extended.json'),inputs=inputs,
        ownership=dict(actor='80C304B0',component='80C2FFB0',bank='80C2FFAA',bank_field_offset=origin+0x124,
            selector='80C2FFAF',selector_field_offset=origin+0x128,action_pool='80C2FF98'),
        groups=len(groups),entries=entries,static_context_probes=probes,dimension_2_registry=registry[2],
        requested_clip_tags=sorted({e['clip'] for e in entries}),
        grip_audit=dict(layer_owner='80C2FFB8',layer_field_offset=lo+0x14C,layer_table='80C2FFB7',layer_name_hash=fnv('grip'),
            source_clip='80A8AD3A',clip_routes=grip_routes,composition_raw=grip[0x181],authored_control_masks=masks,
            authored_output_node_indices=[targets[c] for c in masks[0]],authored_output_node_hashes=[names[targets[c]] for c in masks[0]],
            all_under_wrist=True,wrist_and_contact_nodes_excluded=True,can_correct_shoulder_or_arm_hold=False),
        limitations=['The bank is owned by the TP body actor. Names for context dimension 2, its live producer, pose blend axes/time and activation remain unresolved.',
            'No field family is relabeled pitch, yaw, idle, firing or reload based on appearance.',
            'Static pose references are not native skill releases. No gameplay event/ammo prerequisite is added.',
            'The named grip layer writes finger descendants only; weapon-owned grip/support markers are a different coordinate domain.'])


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--finalize',action='store_true')
    a=p.parse_args();out=a.out.resolve()
    if not a.finalize:
        out.mkdir(parents=True,exist_ok=False);doc=collect(EV/'raw');save(out/'prepare_reference_index.json',doc)
        (out/'tags.txt').write_text('\n'.join(sorted(set(CORE)|set(doc['requested_clip_tags'])))+'\n',encoding='ascii')
        print(json.dumps(dict(clips=len(doc['requested_clip_tags']),probes=len(doc['static_context_probes']),tags=str(out/'tags.txt'))));return
    logs=list((out/'raw').glob('extraction_*.json'));require(len(logs)==1,'One fresh extraction receipt required')
    rows={x['hash']:x for x in json.loads(logs[0].read_text('utf-8-sig'))};doc=collect(out/'raw')
    require(set(rows)==set(CORE)|set(doc['requested_clip_tags']),'Fresh source set differs')
    for tag,row in rows.items():
        require(row['status']=='extracted' and row['source_version']==doc['source_version'] and row['class']==CORE.get(tag,'80808BE0'),'Current source class/version differs')
        require(ref(out/'raw'/(tag+'.bin'))['sha256']==row['sha256'],'Fresh source bytes differ')
    old=json.loads((out/'prepare_reference_index.json').read_bytes())
    require(all(doc['inputs'][t]['sha256']==old['inputs'][t]['sha256'] for t in CORE),'Current source changed during collection')
    doc['extraction_log']=ref(logs[0]);save(out/'reference_index.json',doc);clips=[]
    for tag in doc['requested_clip_tags']:
        path=out/'raw'/(tag+'.bin');raw=path.read_bytes();h=inspect(raw,tag)
        clips.append(dict(tag=tag,source=ref(path),package=rows[tag]['package'],frames=h['frames'],nodes=h['nodes'],channels=h['channels'],
            source_bank_references=[x for x in doc['entries'] if x['clip']==tag],group_keys=[raw[o:o+8].hex() for o in typed(raw,0x170,8,0x80808C5F)]))
    save(out/'extraction_index.json',dict(status='native_body_pose_bank_resources_extracted',source_version=doc['source_version'],tool=ref(__file__),
        references=ref(out/'reference_index.json'),extraction_log=ref(logs[0]),clips=clips,converted=0,integrated=0,game_verified=0))
    print(json.dumps(dict(extracted=len(clips),groups=doc['groups'],integrated=0)))


if __name__=='__main__':main()
