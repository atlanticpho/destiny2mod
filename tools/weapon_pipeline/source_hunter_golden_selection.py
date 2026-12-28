"""Select Golden Gun's body routes using its actual Hash64-created held actor.

Both current inventory branches bind the same Golden family. This report
retains the actor/category proof, exact pool row domain and unresolved native
inputs. It never selects an ordinary pistol category as a substitute.
"""
import argparse
import json
import sqlite3
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/weapon_pipeline'),
               str(ROOT/'tools/destiny_skill_assets/latest'),
               'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from catalog_body_actions import EV, read, write, digest
from decode_action_selectors import decode, decode_registry, fnv, select
from source_super_route_composition import Routes, route_status
from trace_action_graph import typed
from trace_player import resource, u32

DEFAULT = Path('E:/destiny2mod-workspace/research/runs/hunter-skills-20261022/golden-source')


def collect(out):
    root = DEFAULT
    raw = root/'guardian-banks1/raw'
    actor_path = root/'actors1/raw/80C2E045.bin'
    component_path = root/'held-components1/raw/80C38C75.bin'
    owner_path = root.parent/'golden-source-245114/raw/80C38BB0.bin'
    owner = owner_path.read_bytes()
    expected = (0xFFFFFFFF, 0, 0xDAE6CD5441F50000)
    if struct.unpack_from('<IIQ', owner, 0x4B40) != expected:
        raise ValueError('Golden family actual created actor handle differs')
    with sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True) as db:
        if set(db.execute('SELECT hash32,class FROM hash64 WHERE hash64=?', ('DAE6CD5441F50000',))) != {(0x80C2E045, 0x80809AD8)}:
            raise ValueError('Golden actor handle binding differs')
    actor = actor_path.read_bytes()
    if 0x80C38C75 not in {u32(actor, at) for at in typed(actor, 8, 12, 0x80809ACD)}:
        raise ValueError('Golden actor does not own its category component')
    component = component_path.read_bytes()
    kind, origin = resource(component, 24)
    if kind != 0x8080356E:
        raise ValueError('Golden category is not the typed 356E payload')
    category = f'{u32(component, origin+0x558+0x94):08X}'
    if category != '64A7DE8C':
        raise ValueError('Actual Golden category differs')
    routes = Routes()
    evidence = []
    # Existing native layer/parameter readers are reused only after current
    # source bytes are proven equal to their retained defining tag inputs.
    for tag in ('80C304B0','80C2FFB0','80C2FF98','80C2FF9B','80C2FF9C',
                '80C2FF9D','80C2FF9E','80C2FFB7','80C3AC72','80C3ABDE'):
        path = raw/(tag+'.bin')
        if digest(path) != digest(EV/'raw'/(tag+'.bin')):
            raise ValueError('Current Guardian defining bytes changed: '+tag)
        evidence.append(dict(role=tag, path=str(path), sha256=digest(path),
                             prior_identical=True))
    evidence += [dict(role=role, path=str(path), sha256=digest(path)) for role,path in
                 [('ability_controller',owner_path),('held_actor',actor_path),
                  ('held_category_component',component_path)]]
    if category not in routes.registry[3]:
        raise ValueError('Golden category missing from the actual Guardian registry')
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True)
    bank_rows = []
    for i, at in enumerate(routes.descriptors):
        key = f'{struct.unpack_from("<Q",routes.pool,at+32)[0]:016X}'
        refs = set(db.execute('SELECT hash32,class FROM hash64 WHERE hash64=?', (key,)))
        clip = f'{next(iter(refs))[0]:08X}' if len(refs)==1 and next(iter(refs))[1]==0x80808BE0 else None
        bank_rows.append(dict(row=i,bank_offset=at,hash64=key,clip=clip))
    selectors = {row['action_hash']:row for row in decode((raw/'80C2FF9C.bin').read_bytes(),bank_rows,{})}
    selector = (raw/'80C2FF9E.bin').read_bytes()
    nodes = []
    for at in typed(selector,24,36,0x8080262A):
        values = struct.unpack_from('<7I3hH',selector,at)
        nodes.append(dict(packed_fields=list(values[:6]),name_hash=f'{values[6]:08X}',
                          names=[],greater=values[7],less=values[8],result=values[9],flags=values[10]))
    tree = dict(type=2,conditions=nodes,links=[list(struct.unpack_from('<hh',selector,at))
                for at in typed(selector,40,4,0x80802629)],choices=[[i] for i in range(len(routes.groups))])

    def planned(row, context):
        if routes.mapping[row] == 65535:
            return dict(source_clip=bank_rows[row]['clip'],bank_row=row,
                        plan=None,source_route_index=65535,
                        route_status='source_has_no_FFB7_layer_route')
        plan = routes.plan(row,context)
        for layer in plan['secondary_layers']:
            if 'pool_rows' in layer:
                layer['secondary_handle_sources']=[routes.secondary_clip(r['bank_row']) for r in layer['pool_rows']]
        return dict(source_clip=bank_rows[row]['clip'],bank_row=row,plan=plan,**route_status(plan))

    ground=[]
    actions=[]
    names=('ready','put_away','fire_1','fire_2','aim','zoom','reload','melee',
           'double_jump','airborne','glide_activate','glide','glide_deactivate')
    for sex in ('male','female'):
        for stance in ('stand','crouch'):
            context={key:fnv('') for key in routes.registry}
            context.update({1:fnv(stance),3:category,10:fnv('combat'),11:fnv('ground'),
                            20:fnv('hunter'),21:fnv(sex),12:'81808481'})
            selected=select(tree,context,routes.registry)['choices']
            if len(selected)!=1:
                raise ValueError('Ambiguous Golden travel category selection')
            group=routes.groups[selected[0]]
            standing=typed(routes.travel,group,32,0x80802538)
            motions=[]
            for at in typed(routes.travel,group+48,72,0x80802527):
                samples=[]
                for sample in typed(routes.travel,at+40,56,0x8080252A):
                    row=u32(routes.travel,sample+4)
                    if bank_rows[row]['hash64']!=f'{struct.unpack_from("<Q",routes.travel,sample+24)[0]:016X}':
                        raise ValueError('Golden travel primary row/handle mismatch')
                    samples.append(dict(source_offset=sample,normal=planned(row,context),
                                        sprint=planned(row,{**context,12:'DC094287'})))
                motions.append(dict(source_offset=at,samples=samples))
            ground.append(dict(sex=sex,stance=stance,context=context,category=category,group=selected[0],
                standing=[planned(u32(routes.travel,at),context) for at in standing],motions=motions))
            for phase in ('ground','airborne'):
                ctx={**context,11:fnv(phase)}
                for name in names:
                    action=selectors.get(fnv(name))
                    if action is None:continue
                    chosen=select(action,ctx,routes.registry)
                    actions.append(dict(sex=sex,stance=stance,phase=phase,action=name,context=ctx,
                        selection=chosen,routes=[planned(c['bank_row'],ctx) for c in chosen['choices']]))
    db.close()
    out.mkdir(parents=True,exist_ok=True)
    result=dict(schema=1,inventory_hashes=[375052468,375052469],
        source_version='245114.26.10.13.2000.v500_live.main',
        family_controller='80C38BB0',actor='80C2E045',component='80C38C75',
        actor_hash64='DAE6CD5441F50000',actor_reference_offset=0x4B40,
        category=category,category_record=routes.registry[3][category],evidence=evidence,
        ground=ground,actions=actions,current_source_bytes_checked=True,
        configured_item_chain=True,native_live_selection_verified=False,
        converted=False,integrated=False,client_verified=False)
    write(out/'golden-selected-routes.json',result)
    print(json.dumps(dict(category=category,category_record=result['category_record'],
        ground_contexts=len(ground),action_contexts=len(actions),
        unique_ground_rows=sorted({entry['normal']['bank_row'] for p in ground for m in p['motions'] for entry in m['samples']}),
        actions={a['action']:sorted({r['source_clip'] for b in actions if b['action']==a['action'] for r in b['routes']}) for a in actions}),ensure_ascii=False))
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,default=DEFAULT/'selection')
    collect(parser.parse_args().out)
