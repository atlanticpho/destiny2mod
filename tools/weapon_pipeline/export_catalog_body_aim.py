"""Bind the body's own iron_sight_offset layer, preserving route identity.

808026A0 is a 32-byte pair of primary/secondary arrays. A 16-byte walk
silently reads the preceding route's secondary list as a different action.
MC supplies ADS and aim_yaw_pitch; source expressions, smoothing and keys
remain source-owned. This is an input adapter, not a D2 actor simulation.
"""
import argparse, shutil, struct
from pathlib import Path
from export_catalog_body_actions import Exporter
from catalog_body_actions import EV, ASSETS, read, write, digest
from decode_action_selectors import decode_registry, select, fnv
from trace_action_graph import typed
from trace_player import u32
from source_layer_driver import decode_time
from source_activity_layers import parameter
from source_animation_parameters import dependency_slice
from source_object_channels import component as channel_component


def collect(parent):
    root=parent/'aim';root.mkdir(exist_ok=True)
    bindings=read(parent/'body_action_bindings.json')
    program=read(parent/'body-parameters.json')
    layers=read(parent/'body-layers.json')
    table=(EV/'raw/80C2FFB7.bin').read_bytes()
    bank=(EV/'raw/80C2FF9D.bin').read_bytes()
    selectors=(EV/'raw/80C2FF9E.bin').read_bytes()
    pool=(EV/'raw/80C2FF98.bin').read_bytes()
    descriptors=typed(pool,88,48,0x80808BDE)
    registry=decode_registry((EV/'raw/80C2FF9B.bin').read_bytes(),{})
    groups=typed(bank,24,96,0x80802522);nodes=[]
    for at in typed(selectors,24,36,0x8080262A):
        v=struct.unpack_from('<7I3hH',selectors,at)
        nodes.append(dict(packed_fields=list(v[:6]),name_hash=f'{v[6]:08X}',names=[],
                          greater=v[7],less=v[8],result=v[9],flags=v[10]))
    tree=dict(type=2,conditions=nodes,links=[list(struct.unpack_from('<hh',selectors,o))
        for o in typed(selectors,40,4,0x80802629)],choices=[[i] for i in range(len(groups))])
    mapping=[struct.unpack_from('<H',table,o)[0] for o in typed(table,40,2,0x80800006)]
    routes=typed(table,56,32,0x808026A0)
    secondary=typed(table,24,24,0x808028F6)
    # Validate both complete families, rather than admitting a stride from the
    # first row alone (the first row is identical for both proposed strides).
    for route in routes:
        for field,family,schema in ((0,layers,None),(16,secondary,0x808028FE)):
            for o in typed(table,route+field,4,0x808026A2):
                group,index=struct.unpack_from('<HH',table,o)
                assert index<len(family)
                count=len(family[index]['groups']) if field==0 else len(typed(table,family[index],16,schema))
                assert group<count
    owned={};wanted={'80C3AC72','80C3ABDE'};keys=set()
    for profile in bindings['profiles']:
        if profile['type']=='sword':continue  # Swords use the existing native guard action.
        stances={}
        for stance,s in profile['stances'].items():
            context={int(k):v for k,v in s['context'].items()}
            group=select(tree,context,registry)['choices']
            assert len(group)==1
            entries=typed(bank,groups[group[0]],32,0x80802538);assert len(entries)==1
            entry=entries[0];row=u32(bank,entry)
            assert bank[entry+16:entry+24]==pool[descriptors[row]+32:descriptors[row]+40]
            route=mapping[row];assert route!=65535
            selected=[]
            for at in typed(table,routes[route],4,0x808026A2):
                group_id,layer_id=struct.unpack_from('<HH',table,at);layer=layers[layer_id]
                if layer['name_hash']!=fnv('iron_sight_offset'):continue
                for node in layer['groups'][group_id]['nodes']:
                    off=node['offset'];checks=[]
                    for q in typed(table,off,8,0x8080290B):
                        dim,token=struct.unpack_from('<II',table,q)
                        checks.append(f'{token:08X}' in registry[dim][context[dim]]['ancestors'])
                    if not all(checks):continue
                    clock=decode_time(table,off);weight=parameter(table,off+40)
                    assert table[off+32]==2 and weight in ('1:15','1:130')
                    assert clock['mode']==2 and clock['parameter']=='1:19' and clock['clock_executable']
                    selected.append(dict(clip=node['clip'],weight_parameter=weight,clock=clock,
                        ground_group=group[0],bank_row=row,route_index=route,layer_index=layer_id,
                        group_index=group_id,node_offset=off,base=s['base_clip']))
                    keys.update(dependency_slice(program,weight)['parameters'])
                    keys.update(dependency_slice(program,clock['parameter'])['parameters'])
                    break
            assert len(selected)==1,(profile['weapon'],stance,'missing/ambiguous native ADS layer')
            stances[stance]=selected[0];wanted.update((selected[0]['clip'],s['base_clip']))
        owned['destiny2_gunpack:'+profile['weapon']]=stances
    assert program['parameters']['1:17']['property_hash']==fnv('fp_iron_sight')
    assert program['parameters']['1:215']['hash']==fnv('aim_yaw_pitch')
    actor=(EV/'raw/80C304B0.bin').read_bytes()
    assert 0x80C30362 in {u32(actor,o) for o in typed(actor,8,12,0x80809ACD)}
    channel_graph=channel_component((EV/'raw/80C30362.bin').read_bytes(),'80C30362')
    channel=channel_graph['channels'][fnv('fp_iron_sight')]
    assert channel['status']=='engine_leaf' and not channel['inputs'] and not channel['bytecode']
    edges=[r for r in channel_graph['namespace_tables']['external'] if r['target_hash']==fnv('fp_iron_sight')]
    assert len(edges)==1 and edges[0]['namespace']==fnv('') and edges[0]['hash']==fnv('fp_iron_sight')
    subset=dict(schema=1,tag=program['tag'],sha256=program['sha256'],
        parameters={k:program['parameters'][k] for k in sorted(keys)},
        ads_input_route=dict(actor='80C304B0',component='80C30362',component_sha256=digest(EV/'raw/80C30362.bin'),
            channel_index=channel['index'],external_edge=edges[0],property_owner=program['owner'],
            parameter='1:17',mc_adapter='actual aiming progress',native_actor_producer_recovered=False),
        aim_direction_input=dict(parameter='1:215',engine_kind=10,hash=fnv('aim_yaw_pitch'),
            mc_adapter='body-relative view yaw and pitch in source radians',native_actor_producer_recovered=False))
    assert {k for k,v in subset['parameters'].items() if not v['dependencies']}=={'1:17','1:215'}
    receipts={};sources={}
    for folder in (EV/'raw',EV/'native_equipment_20261012/raw',EV/'native_airborne_20261012/raw'):
        for path in sorted(folder.glob('extraction_*.json')):
            for row in read(path):
                tag=row.get('hash','').upper();source=folder/(tag+'.bin')
                if tag not in wanted or row.get('status')!='extracted' or not source.exists():continue
                assert digest(source)==row['sha256']
                if tag in receipts:assert receipts[tag]['sha256']==row['sha256']
                receipts[tag]=row;sources[tag]=source
    assert set(receipts)==wanted,sorted(wanted-set(receipts))
    (root/'raw').mkdir(exist_ok=True)
    for tag in sorted(wanted):shutil.copyfile(sources[tag],root/'raw'/(tag+'.bin'))
    write(root/'extraction_receipt.json',list(receipts.values()))
    write(root/'body_action_bindings.json',bindings)
    write(root/'aim_bindings.json',dict(profiles=owned,parameter_program=subset,
        route_stride=32,table_sha256=digest(EV/'raw/80C2FFB7.bin')))
    return root,owned,subset


def run(parent,image):
    root,owned,program=collect(parent);exporter=Exporter(root,image);profiles={}
    for weapon,stances in owned.items():
        profile={}
        for stance,row in stances.items():
            result=exporter.convert(weapon.split(':')[1],row['base'],row['clip'])
            profile[stance]=dict(**result,weight_parameter=row['weight_parameter'],clock=row['clock'])
        profiles[weapon]=profile
        write(root/'export_progress.json',dict(completed=list(profiles),clips=len(exporter.finished)))
    target=ASSETS/'guardian_weapon_aim.json'
    write(target,dict(schema=1,actor='80C304B0',view='tp',layer='iron_sight_offset',profiles=profiles,
        parameter_program=program,mc_adapter='actual synchronized ADS and body-relative aim yaw/pitch in radians',
        native_actor_input_producer_recovered=False,client_tested=False))
    write(root/'runtime_export.json',dict(profiles=len(profiles),clips=len(exporter.finished),manifest_sha256=digest(target)))


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--root',type=Path,required=True);p.add_argument('--image',type=Path,required=True)
    a=p.parse_args();run(a.root,a.image)
