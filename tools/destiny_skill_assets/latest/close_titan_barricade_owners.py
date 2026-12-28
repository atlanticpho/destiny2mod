"""Bind each Titan barricade item to its own shared original world source.

This preserves the actual inventory identity. It does not select the unresolved
native world variant: a successful basic MC placement selects the declared basic
world wrapper, exactly as the existing Solar placement adapter already does.
"""
from __future__ import annotations
import argparse,hashlib,json,sqlite3,struct,sys
from pathlib import Path
sys.dont_write_bytecode=True
ROOT=Path(__file__).resolve().parents[3]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(Path(__file__).parent)]
from workspace_paths import resolve_project_path
from trace_player import resource,u32
from trace_action_graph import typed

SK=Path(resolve_project_path(ROOT/'art/abilities/d2_skills_245048_20261010'))
OWNED=SK/'priority_actions_20261012/owned_run1'
WORLD=SK/'skill_effects_20261012/native_vfx_port_20261012/solar_grenade_ff_package_sources_run1/wrappers'
ITEMS=[(489583096,'arc',False),(489583097,'arc',True),(2495523340,'solar',False),(2495523341,'solar',True),
       (2722641740,'void',False),(2722641741,'void',True),(3260056808,'stasis',False),(3260056809,'stasis',True)]
MODES={False:dict(key='6598083A',modifier_row=4064,modifier_value=5304,modifier_value_key='4F13F6EE',work=9,node=28000,wrapper='80C37467',sequence='80C33171',model='80C33336'),
       True:dict(key='B9004A2D',modifier_row=4176,modifier_value=5384,modifier_value_key='7FBA299D',work=31,node=45968,wrapper='80C3740E',sequence='80C32FAF',model='80C32F12')}

def ref(path):
    raw=path.read_bytes();return dict(path=str(path),bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())
def save(path,value):path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def sources():
    routes=json.loads((OWNED/'action_routes.json').read_text(encoding='utf8'))['routes']
    values={};files={}
    for inventory,element,rally in ITEMS:
        row=next(r for r in routes if r['inventory_hash']==inventory);p=row['property'];mode=MODES[rally]
        source=SK/'raw'/(row['item_hash']+'.bin');raw=source.read_bytes();offset=p['source_offset']
        assert u32(raw,136)==inventory and raw[offset:offset+40].hex()==p['raw40_hex']
        assert u32(raw,offset)==43 and u32(raw,offset+4)==int(mode['key'],16) and u32(raw,offset+8)==6
        assert p['conditional_wrapper']=='80C36EDA' and row['wrapper']=='80C36EDA'
        assert p['source_to_runtime_mappings'][0]['destination_slot']==7
        lookup=SK/'raw/80C0C0E3.bin';lb=lookup.read_bytes();lookup_row=p['lookup_source']
        assert lb[lookup_row['offset']:lookup_row['offset']+24].hex()==lookup_row['raw24_hex']
        values[inventory]=dict(inventory_hash=inventory,element=element,rally=rally,item_resource=row['item_hash'],item_property_offset=offset,
            local_parameter_key=mode['key'],source_slot=6,runtime_slot=7,conditional_owner_wrapper='80C36EDA',
            modifier_component='80C36ED7',modifier_row=mode['modifier_row'],modifier_value=mode['modifier_value'],
            modifier_value_key=mode['modifier_value_key'],world_graph='80C32515',world_work=mode['work'],world_node=mode['node'],
            world_wrapper=mode['wrapper'],sequence=mode['sequence'],model=mode['model'])
        files[row['item_hash']]=source;files['80C0C0E3']=lookup
    wrapper=OWNED/'raw/80C36EDA.bin';wb=wrapper.read_bytes()
    assert {'80C36ED7','80C32515'}<={f'{u32(wb,a):08X}'for a in typed(wb,8,12,0x80809ACD)}
    modifier=OWNED/'raw/80C36ED7.bin';mb=modifier.read_bytes();schema,de=resource(mb,24);assert schema==0x80803833
    graph=OWNED/'raw/80C32515.bin';gb=graph.read_bytes();schema,de=resource(gb,24);assert schema==0x80808179
    nodes=typed(gb,de+0x1d8,24,0x808091F1)
    with sqlite3.connect((SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        for mode in MODES.values():
            at=mode['modifier_row'];assert u32(mb,at+16)==int(mode['key'],16)
            assert resource(mb,at+48)==(0x80803861,mode['modifier_value'])
            assert u32(mb,mode['modifier_value']+16)==int(mode['modifier_value_key'],16)
            assert resource(gb,nodes[mode['work']]+16)==(0x80808485,mode['node']) and gb[mode['node']+28]==16
            direct,flags,handle=struct.unpack_from('<IIQ',gb,mode['node']+0x70)
            assert flags&1==0
            physical=set(db.execute('select hash32,class from hash64 where hash64=?',(f'{handle:016X}',)))
            assert physical=={(int(mode['wrapper'],16),0x80809AD8)}
            wp=WORLD/(mode['wrapper']+'.bin');world_bytes=wp.read_bytes()
            assert mode['sequence']in{f'{u32(world_bytes,a):08X}'for a in typed(world_bytes,8,12,0x80809ACD)}
            files[mode['wrapper']]=wp
            files[mode['sequence']]=Path('E:/A2/barricade_source_20261017_run1/world_components/raw')/(mode['sequence']+'.bin')
    files.update({'80C36EDA':wrapper,'80C36ED7':modifier,'80C32515':graph})
    return list(values.values()),files

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--comparison',type=Path);ap.add_argument('--publish',action='store_true');args=ap.parse_args()
    assert args.out.is_dir()
    items,files=sources()
    requests=[dict(tag=tag,frozen_path=str(path),frozen_bytes=path.stat().st_size,frozen_sha256=ref(path)['sha256'])for tag,path in files.items()]
    save(args.out/'barricade-source-requests.json',requests)
    if args.comparison is None:print('requests',len(requests));return
    compare=json.loads(args.comparison.read_text(encoding='utf-8-sig'))
    assert compare['source_before_after_unchanged'] and {r['tag']for r in compare['compared']}==set(files)
    assert all(r['byte_identical_to_frozen']for r in compare['compared'])
    for r in compare['compared']:assert r['sha256']==ref(files[r['tag']])['sha256']
    data=dict(schema=1,source_version='245048.26.10.05.2202.v500_live.main',current_data_version='245114.26.10.13.2000.v500_live.main',
        current_data_byte_identical=True,items=items,native_activation_verified=False,native_world_variant_selection_verified=False,
        MC_policy='A successful actual basic placement selects the item-owned shared basic world wrapper. Actual inventory identity is retained. Native variant predicates remain unresolved.',
        element_is_not_a_source_tint=True,complete_FP_or_native_gameplay_claim=False)
    save(args.out/'barricade-owners.json',data)
    save(args.out/'barricade-source-proof.json',dict(items=items,sources={tag:ref(path)for tag,path in files.items()},current_comparison=ref(args.comparison),production_changed=args.publish,client_started=False))
    if args.publish:
        destination=ROOT/'src/main/resources/data/destiny2mod/guardian_native_barricade_sources.json'
        assert not destination.exists(),'Do not overwrite an edited production contract'
        save(destination,data)
    print('own_items',len(items),'current_source_resources',len(requests),'published',args.publish)
if __name__=='__main__':main()
