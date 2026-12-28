"""Select Daybreak body routes from its own held actor's current category.

Read-only for runtime assets. Results retain primary bank rows, secondary handle
domains and unresolved inputs. A configured item chain is not a live D2 trace.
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
from workspace_paths import resolve_project_path


def collect(out):
    mesh_root = EV/'remaining_actions_mesh_20261012/mesh'
    binding_path = mesh_root/'daybreak_run1/2274196886_80A5AA11_binding_source.json'
    binding = read(binding_path)
    evidence = []
    for key in ('source_item', 'wrapper', 'component'):
        row = binding[key]
        path = Path(resolve_project_path(row['path']))
        if digest(path) != row['sha256']:
            raise ValueError('Changed configured Daybreak source: '+key)
        evidence.append(dict(role=key, path=str(path), sha256=digest(path)))
    actor = mesh_root/'props_run5/raw/80A5AA11.bin'
    model_source = read(mesh_root/'converted_daybreak_run1/daybreak_native_sword_source.json')
    if digest(actor) != model_source['entity_raw']['sha256']:
        raise ValueError('Changed Daybreak held actor')
    component = mesh_root/'props_run5/raw/80C34D03.bin'
    raw_actor = actor.read_bytes()
    if 0x80C34D03 not in {u32(raw_actor, a) for a in typed(raw_actor,8,12,0x80809ACD)}:
        raise ValueError('Held actor does not own its category component')
    raw = component.read_bytes()
    kind, origin = resource(raw,24)
    if kind != 0x8080356E:
        raise ValueError('Daybreak category component is not 356E')
    category = f'{u32(raw,origin+0x558+0x94):08X}'
    routes = Routes()
    registry = routes.registry
    if category not in registry[3]:
        raise ValueError('Daybreak category absent from actual registry')
    evidence += [dict(role=role,path=str(path),sha256=digest(path)) for role,path in
                 [('held_actor',actor),('held_category',component)]] + [
                 dict(role=tag,path=str(EV/'raw'/(tag+'.bin')),sha256=digest(EV/'raw'/(tag+'.bin')))
                 for tag in ('80C304B0','80C2FFB0','80C2FF98','80C2FF9B','80C2FF9C','80C2FF9D','80C2FF9E','80C2FFB7')]
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)

    def resolve(key):
        refs = set(db.execute('SELECT hash32,class FROM hash64 WHERE hash64=?',(key,)))
        if len(refs)!=1 or next(iter(refs))[1]!=0x80808BE0:
            raise ValueError('No unique animation '+key)
        return f'{next(iter(refs))[0]:08X}'

    bank_rows=[]
    for i, at in enumerate(routes.descriptors):
        key=f'{struct.unpack_from("<Q",routes.pool,at+32)[0]:016X}'
        try: clip=resolve(key)
        except ValueError: clip=None
        bank_rows.append(dict(row=i,bank_offset=at,hash64=key,clip=clip))
    selectors={a['action_hash']:a for a in decode((EV/'raw/80C2FF9C.bin').read_bytes(),bank_rows,{})}
    travel_selector=(EV/'raw/80C2FF9E.bin').read_bytes()
    nodes=[]
    for at in typed(travel_selector,24,36,0x8080262A):
        v=struct.unpack_from('<7I3hH',travel_selector,at)
        nodes.append(dict(packed_fields=list(v[:6]),name_hash=f'{v[6]:08X}',names=[],greater=v[7],less=v[8],result=v[9],flags=v[10]))
    tree=dict(type=2,conditions=nodes,links=[list(struct.unpack_from('<hh',travel_selector,a))
              for a in typed(travel_selector,40,4,0x80802629)],choices=[[i] for i in range(len(routes.groups))])
    travel_rows=typed(routes.travel,8,48,0x80802539)
    ground=[]
    actions=[]

    def planned(row,context):
        if routes.mapping[row]==65535:
            return dict(source_clip=bank_rows[row]['clip'],bank_row=row,
                        plan=None,source_route_index=65535,route_status='source_has_no_FFB7_layer_route')
        plan=routes.plan(row,context)
        # Decode handles explicitly, never index primary activity rows with a secondary handle.
        for layer in plan['secondary_layers']:
            if 'pool_rows' in layer:
                layer['secondary_handle_sources']=[routes.secondary_clip(r['bank_row']) for r in layer['pool_rows']]
        return dict(source_clip=bank_rows[row]['clip'],bank_row=row,plan=plan,**route_status(plan))

    for sex in ('male','female'):
        for stance in ('stand','crouch'):
            context={k:fnv('') for k in registry}
            context.update({1:fnv(stance),3:category,10:fnv('combat'),11:fnv('ground'),20:fnv('warlock'),21:fnv(sex),12:'81808481'})
            selection=select(tree,context,registry)['choices']
            if len(selection)!=1:
                raise ValueError('Ambiguous own ground group')
            group=routes.groups[selection[0]]
            standing=typed(routes.travel,group,32,0x80802538)
            turns=[]
            for at in typed(routes.travel,group+32,48,0x80802535):
                # A turn indexes the travel table first, then the primary activity bank.
                descriptor=travel_rows[u32(routes.travel,at)]
                row=u32(routes.travel,descriptor)
                key=f'{struct.unpack_from("<Q",routes.travel,at+16)[0]:016X}'
                if routes.travel[descriptor+16:descriptor+24]!=routes.travel[at+16:at+24] or key!=bank_rows[row]['hash64']:
                    raise ValueError('Turn descriptor/handle mismatch')
                turns.append(planned(row,context))
            motion=[]
            for at in typed(routes.travel,group+48,72,0x80802527):
                samples=[]
                for sample in typed(routes.travel,at+40,56,0x8080252A):
                    row=u32(routes.travel,sample+4)
                    key=f'{struct.unpack_from("<Q",routes.travel,sample+24)[0]:016X}'
                    if bank_rows[row]['hash64']!=key:
                        raise ValueError('Travel descriptor/handle mismatch')
                    samples.append(dict(source_offset=sample,normal=planned(row,context),
                                        sprint=planned(row,{**context,12:'DC094287'})))
                motion.append(dict(source_offset=at,samples=samples))
            ground.append(dict(sex=sex,stance=stance,context=context,category=category,group=selection[0],
                               standing=[planned(u32(routes.travel,a),context) for a in standing],motions=motion,turns=turns))
            for phase in ('ground','airborne'):
                ctx={**context,11:fnv(phase)}
                for name in ('ready','put_away','fire_1','double_jump','airborne','glide_activate','glide','glide_deactivate','land_hard'):
                    selector=selectors.get(fnv(name))
                    if selector is None: continue
                    selected=select(selector,ctx,registry)
                    actions.append(dict(sex=sex,stance=stance,phase=phase,action=name,context=ctx,selection=selected,
                                        routes=[planned(c['bank_row'],ctx) for c in selected['choices']]))
    db.close()
    write(out/'daybreak-selected-routes.json',dict(schema=1,inventory_hash=2274196886,
        source_version='245048.26.10.05.2202.v500_live.main',actor='80A5AA11',component='80C34D03',
        category=category,category_record=registry[3][category],evidence=evidence,ground=ground,actions=actions,
        current_source_bytes_checked=True,configured_item_chain=True,native_live_selection_verified=False,
        converted=False,integrated=False,client_verified=False))
    print(json.dumps(dict(category=category,ground_contexts=len(ground),action_contexts=len(actions)),ensure_ascii=False))


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    collect(parser.parse_args().out)
