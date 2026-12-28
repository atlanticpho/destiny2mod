"""Bounded inventory of remaining named skill-owned action modules.

This saves declared field evidence, exact item modifiers and occurrences of the
actual owned action table keys. Occurrences are candidates, never skill binding.
No generic caller tree, gameplay/ammo consumer or live native execution.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct,subprocess
from pathlib import Path
from collect_named_melee_actions import ROOT,EV,ref,save
from trace_player import resource,u32
from trace_action_graph import typed
from divinity_current_native_index import CurrentNativeIndex,registrations,BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_named_fields import decode_interface_accessor


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--source-raw',type=Path,help='Optional exclusive freshly extracted input folder')
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    paths=subprocess.check_output(['rg','--files','art/abilities/d2_skills_245048_20261010','build','-g','8???????.bin'],cwd=ROOT,text=True).splitlines()
    cache={}
    for v in paths:
        p=_project_path(Path(v))
        if p.parts[0]=='build' and not p.parts[1].startswith('current'):continue
        cache.setdefault(p.stem.upper(),_project_path(ROOT/p))
    if a.source_raw is not None:
        cache={p.stem.upper():p.resolve() for p in a.source_raw.glob('*.bin')}
    inputs={}
    def read(h):
        p=cache[h];inputs[h]=ref(p);return p.read_bytes()
    jp=_project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
    join=json.loads(jp.read_bytes());audit=EV/'priority_actions_20261012/integrated_run1/remaining_parameter_audit.json'
    targets={r['inventory_hash'] for r in json.loads(audit.read_bytes())}
    lookup=read('80C2FF9C');keys={u32(lookup,o) for o in typed(lookup,8,8,0x808025DB)}
    native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native);regs=registrations(native,0x6D30BC,0x6D82B9)
    wanted_schemas={'80803833','8080386B','808034B7','8080364D','8080365C','8080367D','80802E49','80802E4D','80803895','80803896'};members={};items=[]
    for item in join['records']:
        if item['inventory_hash'] not in targets:continue
        data=read(item['source_hash']);assert u32(data,136)==item['inventory_hash']
        props=[]
        for prop in item['property_rows']:
            assert data[prop['source_offset']:prop['source_offset']+40].hex()==prop['raw40_hex']
            wrapper=prop['conditional_wrapper'];w=read(wrapper);owner=[]
            for wo in typed(w,8,12,0x80809ACD):
                h=f'{u32(w,wo):08X}';b=read(h);ri=resource(b,16);rd=resource(b,24)
                wanted_schemas|={f'{v[0]:08X}' for v in (ri,rd) if v[0]}
                if h not in members:
                    hits=[dict(offset=o,key=f'{u32(b,o):08X}') for o in range(0,len(b)-3,4) if u32(b,o) in keys]
                    members[h]=dict(resource16=ri,resource24=rd,action_key_occurrences=hits)
                matches=[]
                # The declared341F/3420 modifier is a separate skill movement
                # module. Prior exact34BA/343F inventory omitted it.
                if rd[0] in (0x808034BA,0x8080343F,0x80803420):
                    for i,o in enumerate(typed(b,rd[1]+0xA8,56,0x8080386B)):
                        if u32(b,o+16)!=int(prop['local_parameter_key'],16):continue
                        v=resource(b,o+48);wanted_schemas.add(f'{v[0]:08X}')
                        matches.append(dict(ordinal=i,offset=o,raw56_hex=b[o:o+56].hex(),value_schema=f'{v[0]:08X}',value_offset=v[1],value_raw80_hex=b[v[1]:v[1]+80].hex()))
                owner.append(dict(hash=h,wrapper_member_offset=wo,modifiers=matches))
            props.append(dict(property=prop,members=owner))
        items.append(dict(inventory_hash=item['inventory_hash'],contexts=item['catalog_contexts'],item_hash=item['source_hash'],properties=props))
    source_schemas={}
    for s in sorted(wanted_schemas):
        row=schemas.schema(s);fields=declared_fields(schemas,row);desc={v['descriptor'] for v in row['native_identities']}
        matching=[r for r in regs if r['descriptor'] in desc]
        source_schemas[s]=dict(identity=row,fields=fields,registration=matching)
    # This exact accessor, referenced by3433's2E49 expression, is2E51. It is
    # not334B/0x12 or the364D action getter. No animation claim follows from
    # constants inside its expression matching an action table key.
    expression_accessor=decode_interface_accessor(read('80C3B7EF'))
    assert expression_accessor['instance_interface']=='80802E51'
    asm=[]
    for address in (0x666F30,0x660ED0,0x666C20,0x180A550,0x180A360,0x1882740,0x1882070,0x18836A0,0x17F2EA0):
        p=out/'asm'/f'{address:08X}.asm';native.dump(address,p);asm.append(ref(p))
    (out/'tags.txt').write_text('\n'.join(sorted(inputs))+'\n',encoding='ascii')
    save(out/'modules.json',dict(status='candidate_module_inventory_only',source_version='245048.26.10.05.2202.v500_live.main',source_lock=ref(EV/'source_lock_extended.json'),tool=ref(__file__),native_image=ref(native.path),audit=ref(audit),join=ref(jp),inputs=inputs,members=members,schemas=source_schemas,items=items,expression_accessor=expression_accessor,asm=asm,skill_animation_binding=False,
        findings=['34B1 initialization666C20 ->180A550 ->180A360 copies365C keys into1020/1024, which666F30 reads. This is a real conditional default mechanism, not yet the actual named charged-release branch.',
            '341F/3420 movement modifiers in80C37AB6 match four Titan charged items via their second property;3433/3427 remain parameter expression/callback candidates.',
            '80C3B7EF is an explicitly2E51 expression accessor. Its constants matching body keys are not admitted as charged animation requests.'],
        rejected=['Do not substitute Thunderclap ABF6 for Seismic Strike or Ballistic Slam despite a shared wrapper.',
            'Do not promote generic default Hunter/Titan/Warlock action keys into11 confirmed skill releases without actual subtype selection.',
            'Do not treat3861 constants as action hashes; none occur in the body or independently owned FP action lookup.']))
    print(json.dumps(dict(items=len(items),members=len(members),schemas=len(source_schemas))))


if __name__=='__main__':main()
