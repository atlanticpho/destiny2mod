"""Owned animation input routes plus explicit MC input-adapter boundaries.

Resolve the animation property through its player channel owner and parent
namespace first. Labels alone never authorize an input or a random value.
"""
from pathlib import Path
from source_motion import read, write, component_body, sha
from source_animation_parameters import owned_program, decode as decode_parameters
from source_object_channels import component as decode_channels
from source_interface_inputs import discover as interface_inputs
from source_firing_lifecycle import source_provider_program


INPUTS = {
    '43A361CE': dict(name='fp_iron_sight', parent_namespace='811C9DC5', parent_hash='43A361CE',
                    mc_adapter='aiming_progress', native_engine_value_formula_verified=False),
    '779901A3': dict(name='fp_iron_sight_inverse', parent_namespace='811C9DC5', parent_hash='779901A3',
                    mc_adapter='one_minus_aiming_progress', native_engine_value_formula_verified=False),
    'FB2E53BC': dict(name='weapon_firing_alias', parent_namespace='03A9CC18', parent_hash='59E4FF8D',
                    mc_adapter='source_barrel_firing_lifecycle', native_engine_value_formula_verified=True),
    '0B440DA9': dict(name='random_fire_frame', external_namespace='811C9DC5', external_hash='0B440DA9',
                    mc_adapter=None, native_engine_value_formula_verified=False),
}


def compile_input_routes(program, graphs, interfaces):
    result=[]
    for key,row in program['parameters'].items():
        if row.get('status')!='property_input' or row['property_hash'] not in INPUTS:continue
        target=row['property_hash'];spec=INPUTS[target]
        owners=[g for g in graphs if target in g['channels']]
        if len(owners)!=1:raise ValueError('Missing or ambiguous animation input channel '+target)
        graph=owners[0];channel=graph['channels'][target]
        if channel['status']!='engine_leaf' or channel['inputs'] or channel['bytecode']:
            raise ValueError('Known animation input is no longer an external source leaf')
        scope='parent' if 'parent_hash' in spec else 'external'
        edges=[r for r in graph['namespace_tables'][scope] if r['target_hash']==target]
        if len(edges)!=1 or (edges[0]['namespace'],edges[0]['hash'])!=(spec[scope+'_namespace'],spec[scope+'_hash']):
            raise ValueError('Animation channel namespace edge differs from admitted input')
        binding=dict(parameter=key,property_hash=target,property_index=row['property_index'],
            property_offset=program['owner']['properties'][row['property_index']]['offset'],
            channel_component=graph['component'],channel_sha256=graph['sha256'],
            channel_index=channel['index'],channel_offset=channel['offset'],
            namespace_scope=scope,namespace_edge=edges[0],**spec)
        if target=='FB2E53BC':
            source=[p for p in interfaces['properties'] if p['hash']=='59E4FF8D']
            if len(source)!=1 or source[0].get('selector')!=9:
                raise ValueError('Weapon firing route lacks its own verified barrel accessor')
            binding['barrel_interface']=source[0]
            binding['source_output']='float4 0 or 1 from barrel phase / successful-shot event predicate'
            binding['mc_boundary']='Confirmed MC shot events and held-trigger / interrupt inputs feed the recovered source gates; projectile dispatch itself remains MC.'
        elif target=='0B440DA9':
            binding['unresolved']='Requires the owned sequence group selection result. Never substitute zero or uniform random merely from the channel name.'
        else:
            binding['mc_boundary']='MC continuous aim progress adapter; the original player camera input producer and its timing have not been executed.'
        result.append(binding)
    if {r['property_hash'] for r in result}!=set(INPUTS):
        raise ValueError('Owned parameter program lacks a required firing / ADS / random input')
    return result


def discover(root):
    root=Path(root);folder=root/'source/player_motion';out=root/'converted'
    catalog=read(folder/'catalog.json')['items']
    item=read(root/'api_inventory.json')
    if len(catalog)!=1 or catalog[0]['inventory_hash']!=item['hash']:
        raise ValueError('Player channel catalog belongs to another weapon')
    graphs=[]
    for tag in catalog[0]['resources']:
        path=folder/'raw'/f'{tag}.bin'
        data=path.read_bytes()
        if sha(data).lower()!=read(path.with_suffix('.json'))['sha256'].lower():
            raise ValueError('Player channel source SHA mismatch')
        _,schema=component_body(data)
        if schema==0x80809597:graphs.append(decode_channels(data,tag))
    cached=read(out/'source_animation_parameters.json')
    component=cached['owner']['component']
    owner=owned_program((folder/'raw'/f'{component}.bin').read_bytes(),component)
    path=root/'source/player_layers/raw'/f"{owner['target']}.bin"
    data=path.read_bytes()
    if sha(data).lower()!=read(path.with_suffix('.json'))['sha256'].lower():
        raise ValueError('Animation parameter source SHA mismatch')
    program=decode_parameters(data,owner['target'],owner)
    interfaces=interface_inputs(root/'source')
    return dict(schema=1,inventory_hash=item['hash'],program=program['tag'],program_sha256=program['sha256'],
        owner=program['owner'],bindings=compile_input_routes(program,graphs,interfaces),
        lifecycle=source_provider_program(root),
        native_layer_scheduler_complete=False,random_sequence_scheduler_complete=False,
        latest_executable_parity_verified=False,runtime_installed=False)


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--output',type=Path)
    a=p.parse_args();result=discover(a.root)
    write(a.output or a.root/'converted/source_animation_inputs.json',result)
    print('Resolved',len(result['bindings']),'owned animation input routes; random sequence selection remains explicit')
