"""Follow the selected Firebolt controller's typed response, not its owner fallback.

Keep stage1 intact. The original nested action and dispatch bytes identify the
response resource; mapping the MC contact event to it remains a host adapter.
"""
import json
import sqlite3
import shutil
import struct
from pathlib import Path

import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import write, taglist, timeline, emitters
from prepare_firebolt_continuation import derive
from audit_solar_collision_sources import typed_array
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex, BASE
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA
from prepare_firebolt_damage_events import creation_factory

SOURCE = Path('E:/A2/firebolt_source_20261016_run1')


def main():
    out = SOURCE / 'stage2'
    out.mkdir(exist_ok=True)
    native=CurrentNativeIndex(IMAGE,IMAGE_SHA)
    schemas=CurrentSchemaIndex(native)
    controller=Path('E:/A2/solar_seven_grenade_components_20261013_run1/raw/80C2FCAB.bin')
    data=controller.read_bytes();schema,body=base.resource(data,24)
    assert schema==0x80802AA1
    groups=typed_array(data,body+0x300,schemas)
    assert groups['element_schema']=='808029CC'
    group=groups['rows'][0]['offset'];actions=typed_array(data,group+0x50,schemas)
    assert actions['element_schema']=='808029CF'
    action=actions['rows'][1]['offset'];terminals=typed_array(data,action+0x218,schemas)
    term=next(r['offset']for r in terminals['rows']if data[r['offset']+8]==14)
    kind,payload=base.resource(data,term)
    assert kind==0x808029D3
    direct,flags,h64=struct.unpack_from('<IIQ',data,payload+0x28)
    db=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    matches=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h64:016X}',))))
    assert (direct,flags,matches)==(0xffffffff,0,[(0x80C2FCFB,0x80809AD8)])
    factory=creation_factory(data,payload,schemas,db)
    assert [row['wrapper']for row in factory['children']]==['80C2FD1F']
    assert (base.u32(data,group+0x10),base.u32(data,action+0x10))==(0xC491D853,0x54E0F3BF)
    dispatch=struct.unpack_from('<I',native.image,0xBDECD8+14*4)[0]
    assert dispatch==0xBDEB02
    instruction=next(native.md.disasm(native.image[0xBDEB21:0xBDEB30],BASE+0xBDEB21,count=1))
    assert instruction.mnemonic+' '+instruction.op_str=='call 0x140bd46b0'
    write(out/'response_edge.json',dict(controller=base.ref(controller),definition_body=body,
        group_field=0x300,group_offset=group,group_key='C491D853',group_condition48=struct.unpack_from('<i',data,group+0x48)[0],
        type_selectors=typed_array(data,group+0x18,schemas),action_offset=action,action_key='54E0F3BF',
        terminal_offset=term,terminal_kind=14,payload_schema='808029D3',payload_offset=payload,
        raw_resource=data[payload+0x28:payload+0x38].hex(),resolved_wrapper='80C2FCFB',
        source_native=dict(path=str(IMAGE),sha256=IMAGE_SHA,dispatch_branch_rva=f'{dispatch:08X}',
            call_rva='00BDEB21',instruction=instruction.mnemonic+' '+instruction.op_str,bytes=instruction.bytes.hex()),
        original_group_key_event_producer='unknown',MC_event='actual paid cast contact packet',
        MC_external_kind13_pose='actual contact frame, not the offline identity cache',
        same_action_factory=factory,
        child_selection_boundary='C2FD1F is the same29D3 action\'s29D8 row child. Its target and category selection are separate from loading the baseC2FCFB.',
        visual_acceptance_passed=False))
    manifest = base.read(SOURCE / 'stage1/firebolt_source.json')
    path = SOURCE / 'convergence_components_new/raw/80C358DA.bin'
    raw = path.read_bytes()
    assert base.resource(raw, 24)[0] == 0x80808179
    nodes = base.sequence_nodes(raw)
    extra = []
    for node in nodes:
        if node['group'] != 'work':
            continue
        at = node['offset']
        kind = raw[at + 28]
        node.update(kind=kind, flags=f'{base.u32(raw,at+8):08X}',
                    configured_delay_range=list(struct.unpack_from('<2f', raw, at+12)),
                    configured_duration_range=list(struct.unpack_from('<2f', raw, at+20)))
        if kind in (23, 33, 39):
            extra.append(dict(sequence='80C358DA', work=node['index'], kind=kind,
                              offset=at, tag=f'{base.u32(raw,at+(0x28 if kind==23 else 0x24)):08X}',
                              source=base.ref(path)))
    manifest['phases'].append(dict(mc_phase='MC_CONTACT_RESPONSE', wrapper='80C2FCFB',
        source=base.ref(SOURCE/'convergence_wrappers/raw/80C2FCFB.bin'),
        sequences=[dict(sequence='80C358DA',source=base.ref(path),nodes=nodes)]))
    manifest['response_selection_boundary'] = (
        'C2FCAB definition+300 typed29CC group0/C491D853 action1/54E0F3BF '
        'terminal14/29D3 ->C2FCFB; current BDEB02 ->BD46B0. '
        'MC contact drives this response; original group key event producer remains unknown. '
        'C2FD1F is a29D8 row child within this same29D3 creation action; '
        'the actual C2FCAC/29A3 target factory also owns the same pair. '
        'Its target/category selection and bound inputs must not be inferred from the base visual alone.')
    write(out/'firebolt_source.json', manifest)
    write(out/'auxiliary_edges_v2.json',base.read(SOURCE/'stage1/auxiliary_edges_v2.json')+extra)
    tags = {tag for phase in manifest['phases'] for seq in phase['sequences']
            for node in seq['nodes'] for tag in node.get('particles',[])}
    taglist(out/'particle_tags.txt', tags)
    timeline(out,'firebolt_source.json',2202441959)
    emitters(out,'firebolt_source.json',2202441959)
    # The combined raw directories are immutable byte reuse; no accepted asset
    # or prior export is rewritten with a different payload.
    for target_name, folders in (
        ('response_particles', ('particles','convergence_particles')),
        ('response_inputs', ('inputs','convergence_inputs')),
        ('response_auxiliary_sources', ('auxiliary_sources','convergence_auxiliary_sources')),
        ('response_auxiliary_inputs', ('auxiliary_inputs','convergence_auxiliary_inputs'))):
        dest=SOURCE/target_name/'raw';dest.mkdir(parents=True,exist_ok=True)
        for folder in folders:
            for src in (SOURCE/folder/'raw').glob('*.bin'):
                dst=dest/src.name
                if dst.exists() and dst.read_bytes()!=src.read_bytes():
                    raise ValueError('Source conflict: '+str(dst))
                shutil.copyfile(src,dst)
    derive(out,SOURCE/'response_particles/raw')
    base.RAW=SOURCE/'response_inputs/raw'
    base.decode_all(out,base.read(out/'direct_particle_inputs.json'))
    taglist(SOURCE/'convergence_followup/auxiliary_tags.txt',[r['tag']for r in extra])
    print(dict(particles=len(tags),added_sequence='80C358DA',auxiliary=extra))


if __name__=='__main__':main()
