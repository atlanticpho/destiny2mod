"""Collect bounded actor-owned airborne action references, not a live scheduler.

AB55's three paired action keys are retained at their actual byte offsets.
Exact FNV preimages label a key; they do not recover its runtime field role.
Use --prepare, extract tags.txt with read_tags.ps1, then --finalize.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import sqlite3
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
from collect_named_melee_actions import ref, save
from trace_player import resource, u32
from trace_action_graph import typed
from decode_action_selectors import decode, decode_registry, fnv, select
from inspect_clips import inspect

CORE = {'80C304B0':'80809AD8', '80C3AB55':'80809B06',
        '80C2FFB0':'80809B06', '80C2FF98':'8080289F',
        '80C2FF9C':'80802612', '80C2FF9B':'80808AB6',
        '80C3AC72':'80809B06', '80C3ABDE':'80809B06'}
LABELS = {fnv(s):s for s in ('double_jump','airborne','glide_activate',
                            'glide','glide_deactivate','land_hard')}
WEAPONS = ('unarmed','rifle','sniper_rifle','pistol','sidearm','shotgun',
           'fusion_rifle','rocket_launcher','machine_gun','smg','bow',
           'sword','glaive','grenade_launcher')


def require(x, msg):
    if not x: raise ValueError(msg)


def collect(raw):
    inputs = {}
    def read(tag):
        p = raw/(tag+'.bin'); b = p.read_bytes()
        require(struct.unpack_from('<Q', b)[0] == len(b), 'Source size '+tag)
        inputs[tag] = dict(**ref(p), schema=CORE[tag])
        return b
    actor = read('80C304B0'); owned = {u32(actor,o):o for o in typed(actor,8,12,0x80809ACD)}
    require(all(int(t,16) in owned for t in ('80C3AB55','80C2FFB0','80C3AC72','80C3ABDE')), 'Actor ownership changed')
    movement = read('80C3AB55'); instance = resource(movement,16); payload = resource(movement,24)
    require(instance[0] == 0x80806402 and payload[0] == 0x80806400, 'Movement component classes changed')
    component = read('80C2FFB0'); cls, origin = resource(component,24)
    require(cls == 0x808025F8 and (u32(component,origin+0xA8),u32(component,origin+0xB4)) == (0x80C2FF98,0x80C2FF9C), 'Actor action owner fields changed')
    bank = read('80C2FF98'); lookup = read('80C2FF9C'); reg = decode_registry(read('80C2FF9B'),{})
    read('80C3AC72'); read('80C3ABDE')
    descriptors = typed(bank,0x58,48,0x80808BDE); handles = typed(bank,8,16,0x80808BDF)
    bank_rows = []
    for i,o in enumerate(descriptors):
        hi = u32(bank,o+40)
        require(hi < len(handles) and bank[o+24:o+40] == bank[handles[hi]:handles[hi]+16], 'Handle identity changed')
        bank_rows.append(dict(row=i,bank_offset=o,name=f'{u32(bank,o+16):08X}',hash64=f'{struct.unpack_from("<Q",bank,o+32)[0]:016X}'))
    decoded = {r['action_hash']:r for r in decode(lookup,bank_rows,{})}
    owners = {}
    for i,o in enumerate(typed(movement,payload[1]+0x68,64,0x80806405)):
        for field in (16,24,32):
            a,b = struct.unpack_from('<II',movement,o+field)
            require(a == b, 'Paired movement keys differ')
            key = f'{a:08X}'
            if key == '811C9DC5': continue
            require(key in decoded, 'Movement key absent from actor lookup')
            owners.setdefault(key,[]).append(dict(component='80C3AB55',record_index=i,
                record_offset=o,record_first_word=u32(movement,o),paired_key_offsets=[o+field,o+field+4],
                raw_record_hex=movement[o:o+64].hex(),runtime_field_role_verified=False))
    # Separate named action candidate: no AB55 ownership or severity policy invented.
    require(fnv('land_hard') in decoded, 'Named landing action absent')
    owners[fnv('land_hard')] = []
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    routes=[]; tags=set(); probes=[]
    for key, refs in owners.items():
        row = decoded[key]
        for gi, choices in enumerate(row['choices']):
            for choice in choices:
                bi=choice['bank_row']; bo=descriptors[bi]; h=choice['hash64']
                physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h,)).fetchall()
                require(len({(r[0],r[1]) for r in physical}) == 1 and physical[0][1] == 0x80808BE0, 'Ambiguous/non-clip physical reference '+h)
                tag=f'{physical[0][0]:08X}'; tags.add(tag)
                routes.append(dict(action_key=key,label=LABELS.get(key),label_evidence='exact_FNV_preimage' if key in LABELS else 'unnamed_hash',
                    movement_references=refs,lookup_label_offset=row['name_offset'],lookup_definition=row['selector_index'],
                    lookup_definition_offset=row['selector_offset'],choice_group=gi,choice_offset=choice['offset'],
                    choice_raw8_hex=lookup[choice['offset']:choice['offset']+8].hex(),bank_index=bi,bank_offset=bo,
                    bank_raw48_hex=bank[bo:bo+48].hex(),hash64=h,clip=tag,
                    physical_resolution=[dict(hash=f'{r[0]:08X}',schema=f'{r[1]:08X}',package=r[2],offset=r[3]) for r in physical],
                    native_live_dispatch_verified=False,source_phase_verified=False))
        for weapon in WEAPONS:
            for kind in ('hunter','titan','warlock'):
                for sex in ('male','female'):
                    labels={0:'',1:'stand',3:weapon,10:'combat',11:'airborne',20:kind,21:sex}
                    ctx={k:fnv(v) for k,v in labels.items()}
                    require(all(v in reg[k] for k,v in ctx.items()), 'Unregistered probe input')
                    probes.append(dict(action_key=key,labels=labels,selection=select(row,ctx,reg),live_inputs_verified=False))
    return dict(status='actor_owned_airborne_action_references',source_version='245048.26.10.05.2202.v500_live.main',
        source_lock=ref(EV/'source_lock_extended.json'),tool=ref(__file__),inputs=inputs,
        ownership=dict(actor='80C304B0',movement='80C3AB55',movement_component_field=owned[0x80C3AB55],
            action_component='80C2FFB0',bank='80C2FF98',bank_field=origin+0xA8,selector='80C2FF9C',selector_field=origin+0xB4),
        routes=routes,static_context_probes=probes,requested_clip_tags=sorted(tags),groups=[],profile_context_probes=[],
        limitations=['Paired keys establish resource association, not start/loop/end field semantics.',
            'Exact FNV preimages do not prove source literal strings or native live state assignment.',
            'land_hard is a separate named actor action; no native landing severity threshold recovered.',
            'No jump/fall direction, independent FP, external IK or complete composition inferred.'])


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--finalize',action='store_true');a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=True)
    if not a.finalize:
        doc=collect(EV/'raw');save(out/'prepare_reference_index.json',doc)
        (out/'tags.txt').write_text('\n'.join(sorted(set(CORE)|set(doc['requested_clip_tags'])))+'\n',encoding='ascii')
        print(json.dumps(dict(clips=len(doc['requested_clip_tags']),routes=len(doc['routes']),tags=str(out/'tags.txt'))));return
    logs=list((out/'raw').glob('extraction_*.json'));require(len(logs)==1,'Use one fresh extraction')
    records={r['hash']:r for r in json.loads(logs[0].read_text(encoding='utf-8-sig'))}
    doc=collect(out/'raw');require(set(records)==set(CORE)|set(doc['requested_clip_tags']),'Extracted set differs')
    for tag,r in records.items():
        require(r['status']=='extracted' and r['source_version']==doc['source_version'],'Not the locked current source')
        require(r['class']==CORE.get(tag,'80808BE0') and r['sha256']==ref(out/'raw'/(tag+'.bin'))['sha256'],'Source class/SHA differs')
    doc['extraction_log']=ref(logs[0]);save(out/'reference_index.json',doc)
    clips=[]
    for tag in doc['requested_clip_tags']:
        path=out/'raw'/(tag+'.bin');b=path.read_bytes();h=inspect(b,tag)
        clips.append(dict(tag=tag,source=ref(path),package=records[tag]['package'],frames=h['frames'],
            nodes=h['nodes'],channels=h['channels'],mode=h['mode_raw'],loop=h['loop_raw'],
            group_keys=[b[o:o+8].hex() for o in typed(b,0x170,8,0x80808C5F)],
            source_bank_references=[r for r in doc['routes'] if r['clip']==tag],converted=False,integrated=False))
    save(out/'extraction_index.json',dict(status='native_airborne_action_resources_extracted',source_version=doc['source_version'],
        references=ref(out/'reference_index.json'),extraction_log=ref(logs[0]),tool=ref(__file__),clips=clips,
        unique_clips=len(clips),converted=0,integrated=0,game_verified=0,limitations=doc['limitations']))
    print(json.dumps(dict(extracted=len(clips),routes=len(doc['routes']),report=str(out/'extraction_index.json'))))


if __name__=='__main__':main()
