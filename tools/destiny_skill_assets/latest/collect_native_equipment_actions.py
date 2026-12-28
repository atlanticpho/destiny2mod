"""Collect exact owned third-person ready/put-away routes for base holding work.

Selection is a static interpretation of registered contexts. Ready terminal
poses may later serve an explicitly labelled MC hold adapter; they are not
renamed native idle clips. No first-person pose or ammo consumer is involved.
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
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from collect_named_melee_actions import ref,save
from collect_native_airborne import WEAPONS,require
from trace_player import resource,u32
from trace_action_graph import typed
from decode_action_selectors import decode,decode_registry,fnv,select
from inspect_clips import inspect

CORE={'80C304B0':'80809AD8','80C2FFB0':'80809B06','80C2FF98':'8080289F',
      '80C2FF9C':'80802612','80C2FF9B':'80808AB6','80C3AC72':'80809B06','80C3ABDE':'80809B06'}


def collect(raw):
    inputs={}
    def read(tag):
        p=raw/(tag+'.bin');b=p.read_bytes();require(struct.unpack_from('<Q',b)[0]==len(b),'Source length differs')
        inputs[tag]=dict(**ref(p),schema=CORE[tag]);return b
    actor=read('80C304B0');owned={u32(actor,o):o for o in typed(actor,8,12,0x80809ACD)}
    require(all(int(t,16) in owned for t in ('80C2FFB0','80C3AC72','80C3ABDE')),'Body actor ownership differs')
    component=read('80C2FFB0');cls,origin=resource(component,24)
    require(cls==0x808025F8 and (u32(component,origin+0xA8),u32(component,origin+0xB4))==(0x80C2FF98,0x80C2FF9C),'Body action owner differs')
    bank=read('80C2FF98');lookup=read('80C2FF9C');reg=decode_registry(read('80C2FF9B'),{})
    read('80C3AC72');read('80C3ABDE')
    descriptors=typed(bank,0x58,48,0x80808BDE);handles=typed(bank,8,16,0x80808BDF)
    rows=[]
    for i,o in enumerate(descriptors):
        hi=u32(bank,o+40);require(hi<len(handles) and bank[o+24:o+40]==bank[handles[hi]:handles[hi]+16],'Descriptor/handle mismatch')
        rows.append(dict(row=i,bank_offset=o,name=f'{u32(bank,o+16):08X}',hash64=f'{struct.unpack_from("<Q",bank,o+32)[0]:016X}'))
    actions={r['action_hash']:r for r in decode(lookup,rows,{})}
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    probes=[];routes={}
    for action,stance,weapon,kind,sex in itertools.product(('ready','put_away'),('stand','crouch'),WEAPONS,('hunter','titan','warlock'),('male','female')):
        row=actions[fnv(action)];labels={0:'',1:stance,3:weapon,10:'combat',11:'ground',20:kind,21:sex}
        context={k:fnv(v) for k,v in labels.items()};require(all(v in reg[k] for k,v in context.items()),'Unregistered context')
        selection=select(row,context,reg);require(selection.get('choices') is not None,'Unresolved static context')
        probe=dict(action=action,action_key=fnv(action),labels=labels,selection=selection,native_live_dispatch_verified=False)
        probes.append(probe)
        for choice in selection['choices']:
            h=choice['hash64'];physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h,)).fetchall()
            require(len({(r[0],r[1]) for r in physical})==1 and physical[0][1]==0x80808BE0,'Ambiguous/non-clip reference')
            tag=f'{physical[0][0]:08X}';bo=descriptors[choice['bank_row']]
            key=(action,tag,choice['offset'])
            routes.setdefault(key,dict(action=action,action_key=fnv(action),clip=tag,
                lookup_label_offset=row['name_offset'],lookup_definition_offset=row['selector_offset'],
                choice_offset=choice['offset'],choice_raw8_hex=lookup[choice['offset']:choice['offset']+8].hex(),
                bank_index=choice['bank_row'],bank_offset=bo,bank_raw48_hex=bank[bo:bo+48].hex(),hash64=h,
                physical_resolution=[dict(hash=f'{r[0]:08X}',schema=f'{r[1]:08X}',package=r[2],offset=r[3]) for r in physical]))
    return dict(status='owned_body_equipment_action_references',source_version='245048.26.10.05.2202.v500_live.main',
        tool=ref(__file__),source_lock=ref(EV/'source_lock_extended.json'),inputs=inputs,
        ownership=dict(actor='80C304B0',component='80C2FFB0',bank='80C2FF98',bank_field=origin+0xA8,selector='80C2FF9C',selector_field=origin+0xB4),
        routes=list(routes.values()),static_context_probes=probes,requested_clip_tags=sorted({r['clip'] for r in routes.values()}),
        limitations=['Exact action FNV preimages and owned typed selectors; native live inputs and consumers remain open.',
            'Ready is not a native idle. Any terminal-pose hold must be labelled as an MC adapter.',
            'No independent FP, source weapon attachment/grip, external IK, ammo or event timing inferred.'])


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--finalize',action='store_true');a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=True)
    if not a.finalize:
        doc=collect(EV/'native_airborne_20261012/raw');save(out/'prepare_reference_index.json',doc)
        (out/'tags.txt').write_text('\n'.join(sorted(set(CORE)|set(doc['requested_clip_tags'])))+'\n',encoding='ascii')
        print(json.dumps(dict(clips=len(doc['requested_clip_tags']),probes=len(doc['static_context_probes']),tags=str(out/'tags.txt'))));return
    logs=list((out/'raw').glob('extraction_*.json'));require(len(logs)==1,'One fresh extraction required')
    receipts={r['hash']:r for r in json.loads(logs[0].read_text('utf-8-sig'))};doc=collect(out/'raw')
    require(set(receipts)==set(CORE)|set(doc['requested_clip_tags']),'Source set differs')
    for tag,r in receipts.items():
        require(r['status']=='extracted' and r['source_version']==doc['source_version'] and r['class']==CORE.get(tag,'80808BE0'),'Current source differs')
        require(r['sha256']==ref(out/'raw'/(tag+'.bin'))['sha256'],'Fresh source SHA differs')
    doc['extraction_log']=ref(logs[0]);save(out/'reference_index.json',doc)
    clips=[]
    for tag in doc['requested_clip_tags']:
        p=out/'raw'/(tag+'.bin');b=p.read_bytes();h=inspect(b,tag)
        clips.append(dict(tag=tag,source=ref(p),package=receipts[tag]['package'],frames=h['frames'],nodes=h['nodes'],channels=h['channels'],mode=h['mode_raw'],loop=h['loop_raw'],
            group_keys=[b[o:o+8].hex() for o in typed(b,0x170,8,0x80808C5F)],source_bank_references=[r for r in doc['routes'] if r['clip']==tag]))
    save(out/'extraction_index.json',dict(status='native_equipment_action_resources_extracted',source_version=doc['source_version'],
        references=ref(out/'reference_index.json'),extraction_log=ref(logs[0]),tool=ref(__file__),clips=clips,converted=0,integrated=0,game_verified=0))
    print(json.dumps(dict(extracted=len(clips),probes=len(doc['static_context_probes']))))


if __name__=='__main__':main()
