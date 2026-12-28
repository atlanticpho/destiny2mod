"""Save four direct super export candidates without calling them confirmed actions.

The current registered getter's state-dependent branch remains unbound to the
365C default; do not assign these clips to gameplay or infer their phases.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import sqlite3
import struct
import subprocess
from pathlib import Path
from collect_named_melee_actions import ROOT, EV, ref, save
from trace_player import resource, pointer, u32
from trace_action_graph import typed
from divinity_current_native_index import CurrentNativeIndex, registrations, BASE
from current_native_schema_index import CurrentSchemaIndex

WRAPPERS={'80C2E79F','80A5B6DB','80C31029','80A5B2AC'}


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    files=subprocess.check_output(['rg','--files','art/abilities/d2_skills_245048_20261010','build','-g','8???????.bin'],cwd=ROOT,text=True).splitlines()
    cache={}
    for f in files:
        p=_project_path(Path(f))
        if p.parts[0]!='build' or p.parts[1].startswith('current'):cache.setdefault(p.stem,_project_path(ROOT/p))
    jp=_project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
    join=json.loads(jp.read_bytes());lookup=cache['80C2FF9C'].read_bytes();bank=cache['80C2FF98'].read_bytes()
    labels={u32(lookup,o):(o,u32(lookup,o+4)) for o in typed(lookup,8,8,0x808025DB)}
    defs=typed(lookup,24,16,0x808025DC);banks=typed(bank,0x58,48,0x80808BDE)
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native);regs=registrations(native,0x6D30BC,0x6D82B9)
    records=[];sources={};asm={};seen=set()
    for row in join['records']:
        for prop in row['property_rows']:
            h=prop['conditional_wrapper']
            if h not in WRAPPERS or (row['inventory_hash'],h) in seen:continue
            seen.add((row['inventory_hash'],h));w=cache[h].read_bytes();sources[h]=ref(cache[h])
            item=cache[row['source_hash']].read_bytes()
            if u32(item,136)!=row['inventory_hash']:raise ValueError('Item changed')
            exports=[]
            for ordinal,o in enumerate(typed(w,0x50,40,0x80809AED)):
                if u32(w,o+12)!=0x8080364D:continue
                tag=f'{u32(w,o+16):08X}';b=cache[tag].read_bytes();sources[tag]=ref(cache[tag])
                t=u32(w,o+24);d=pointer(b,t);kind,default=resource(b,d+0x20)
                if struct.unpack_from('<II',b,d)!=(int(tag,16),0x8080364D) or kind!=0x8080365C:raise ValueError('Export definition differs')
                instance=resource(b,16)[1];m=instance+u32(w,o+4)+0x20
                owner,method,resource_owner,actual_owner=struct.unpack_from('<IIII',b,m)
                sc=schemas.schema(f'{owner:08X}');wanted={i['descriptor'] for i in sc['native_identities']}
                reg,=[r for r in regs if r['descriptor'] in wanted];registered=reg['methods'][method]
                if registered['signature']!='2E060467':raise ValueError('Exported method signature differs')
                callback=int(registered['callback'],16)-BASE
                if callback not in asm:
                    path=out/'asm'/f'{callback:08X}.asm';parts=native.dump(callback,path)
                    asm[callback]=dict(registry=reg,asm=ref(path),parts=[dict(start=x,end=y,sha256=__import__('hashlib').sha256(native.image[x:y]).hexdigest()) for x,y,z in parts])
                key=u32(b,default+0x30);lo,di=labels[key];dd=defs[di];candidate_clips=[]
                if u32(lookup,dd)==1:
                    target=pointer(lookup,dd+8)
                    for co in typed(lookup,target,8,0x808025E6):
                        bi=u32(lookup,co);bd=banks[bi];h64=f'{struct.unpack_from("<Q",bank,bd+32)[0]:016X}'
                        physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h64,)).fetchall()
                        if len(physical)!=1:raise ValueError('Candidate physical reference differs')
                        clip=f'{physical[0][0]:08X}'
                        candidate_clips.append(dict(bank_index=bi,hash64=h64,clip=clip,package=physical[0][2],record_offset=physical[0][3],
                            raw=ref(cache[clip]) if clip in cache else None,status='candidate_not_bound_to_live_getter'))
                exports.append(dict(wrapper_property_ordinal=ordinal,raw40_hex=w[o:o+40].hex(),main_hash=tag,embedded_definition=d,
                    definition_raw80_hex=b[d:d+80].hex(),default_schema='8080365C',default_offset=default,default_raw56_hex=b[default:default+56].hex(),
                    default_key=f'{key:08X}',method_reference_offset=m,method_reference_raw24_hex=b[m:m+24].hex(),registered_method=registered,
                    accessor=f'{u32(w,o+32):08X}',lookup_definition=di,candidate_clips=candidate_clips))
            records.append(dict(inventory_hash=row['inventory_hash'],contexts=row['catalog_contexts'],item_source=row['source'],
                conditional_item_properties=[p for p in row['property_rows'] if p['conditional_wrapper']==h],wrapper=h,exports=exports))
    save(out/'super_export_candidates.json',dict(status='direct_exports_and_default_lookup_candidates_saved_not_confirmed_binding',source_version='245048.26.10.05.2202.v500_live.main',
        tool=ref(__file__),item_join=ref(jp),native_image=ref(native.path),source_lock=ref(EV/'source_lock_extended.json'),sources=sources,methods=asm,records=records,
        confirmed=dict(item_wrapper_and_actual_exports=True,registered_getter_signature=True,default_lookup_candidates=True,skill_animation_binding=False,
            selected_runtime_getter_value=False,phase=False,view=False,converted=False,MC_integrated=False,game_verified=False),
        gap='429D90 and674FE0 getters select live state fields or fallback668FE0. The embedded365C default key has not been joined to that selected runtime output; do not label its Hash64 clip as this skill release.',
        scope='Direct exported action methods and source defaults only; no ammo/damage consumer or recursive generic-interface traversal.'))
    print(json.dumps(dict(named_items=len(records),wrappers=len(WRAPPERS),confirmed_actions=0,record=str(out/'super_export_candidates.json'))))


if __name__=='__main__':main()
