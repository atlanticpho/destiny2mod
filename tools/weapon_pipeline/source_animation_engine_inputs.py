"""Owned player inputs needed by the firing-layer parameter closure.

This report distinguishes a real neutral value from an unavailable producer.
In particular, rounds_loaded is not zero merely because the player is still.
Unknown latest/old enum correspondence is not promoted to a runtime binding.
"""
import argparse
from pathlib import Path
from source_motion import read,write,sha,component_body
from source_object_channels import component
from source_interface_inputs import discover


def describe(root):
    root=Path(root);source=root/'source/player_motion'
    program=read(root/'converted/source_animation_parameters.json')
    raw=(root/'source/player_layers/raw'/f"{program['tag']}.bin").read_bytes()
    if sha(raw)!=program['sha256']:raise ValueError('Parameter source SHA mismatch')
    graphs=[]
    for tag in read(source/'catalog.json')['items'][0]['resources']:
        blob=(source/'raw'/f'{tag}.bin').read_bytes()
        if component_body(blob)[1]==0x80809597:graphs.append(component(blob,tag))
    rows=[]
    for key in ('1:0','1:8','1:48','1:58','1:72'):
        parameter=program['parameters'][key];prop=parameter['property_hash']
        matches=[(g,g['channels'][prop]) for g in graphs if prop in g['channels']]
        if len(matches)!=1:raise ValueError('No unique player input channel for '+key)
        graph,channel=matches[0]
        edges=[dict(table=table,**e) for table,entries in graph['namespace_tables'].items()
               for e in entries if e['target_hash']==prop]
        row=dict(parameter=key,property_hash=prop,property_index=parameter['property_index'],
            channel_owner=graph['component'],channel_owner_sha256=graph['sha256'],
            channel_index=channel['index'],channel_offset=channel['offset'],edges=edges,
            producer_recovered=False,stationary_neutral_verified=False)
        if prop=='6A68789F':
            row.update(name='airborne',name_evidence='Exact FNV-1 match in installed source dictionary',
                stationary_neutral_verified=True,stationary_value=[0.]*4,
                precondition='Actor is grounded; standing still alone does not imply grounded')
        elif prop=='191BF7D3':
            parents=[e for e in edges if e['table']=='parent' and e['hash']=='32CC5402']
            if len(parents)!=1:raise ValueError('Rounds-loaded parent binding changed')
            owned=discover(root/'source',keys=('32CC5402',))
            row.update(name='rounds_loaded',producer_recovered=True,
                neutral_is_zero=False,runtime_value='current magazine plus chamber rounds',
                downstream='1:73 clamps to [0,1]: loaded is 1, empty is 0',
                weapon_interfaces=owned['properties'],missing_weapon_tags=owned['required_tags'],
                old_source_consumer=dict(accessor='80FEB83F',instance='80803A0F',selector=33,
                    getter='00CBA530',read='00CBCF30',field='encoded current count +0x204'))
        elif prop in ('AF53DB14','CF206047'):
            row.update(old_owner=dict(component='80BDE357',definition='80803B60',instance='80803B62',
                accessor='80BAB211' if prop=='AF53DB14' else '80BAB212',
                selector=24 if prop=='AF53DB14' else 25),
                reason='Owned getter located; its output producer is not yet recovered')
        elif prop=='336F034D':
            direct=[r['key'] for r in program['parameters'].values() if key in r['dependencies']]
            if direct!=['1:57']:raise ValueError('Stationary annihilation scope changed')
            row.update(direct_consumers=direct,stationary_irrelevant=True,
                irrelevance_condition='1:18 and 1:49 are zero; input must remain finite',
                reason='Multiplies a zero speed term in 1:57; no claim that this input itself is zero')
        rows.append(row)
    engine=program['parameters']['1:192']
    if engine['status']!='engine_input' or engine['engine_kind_raw']!=4 or engine['hash']!='3B289173':
        raise ValueError('Firing closure engine input changed')
    return dict(source_program=program['tag'],source_program_sha256=program['sha256'],properties=rows,
        engine=dict(parameter='1:192',latest_kind=4,parameter_hash=engine['hash'],
            old_kind=4,old_source_dispatch='010524D0 -> 0104FA00 -> 00457BE0',
            old_operation='Inverse root rotation of physics world linear velocity; W=0',
            old_neutral_at_rest=[0.]*4,old_neutral_native_cases=74,
            stationary_condition='World velocity zero, including inherited platform velocity',
            latest_enum_mapping_verified=False,
            evidence='check_source_animation_engine_inputs_native.py'),
        unresolved_producers=['AF53DB14','CF206047','336F034D'],
        runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--output',required=True)
    a=p.parse_args();report=describe(a.root);write(a.output,report)
    print('Owned firing inputs:',len(report['properties']),'properties; rounds_loaded resolved')
