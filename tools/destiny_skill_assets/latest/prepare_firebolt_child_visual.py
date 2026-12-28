"""Close only the selected C2FD1F child visual and its real distance input.

This reads the same target factory already frozen by the damage contract. It
does not infer native target categories from Minecraft queries or run native
code. C36002 starts with the child wrapper, not at a guessed impact event.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import struct
import sys
from pathlib import Path

import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import write, timeline, emitters
from prepare_firebolt_continuation import derive
from divinity_current_native_index import CurrentNativeIndex, BASE
from source_named_fields import decode_interface_accessor
from close_solar_dynamic_particles import indices

SOURCE = _project_path(Path('E:/A2/firebolt_source_20261016_run1'))
OUT = SOURCE/'child_visual_run1'
CLOSED = OUT/'closed'


def main():
    raw_path=SOURCE/'convergence_components_new/raw/80C36002.bin'
    wrapper_path=SOURCE/'convergence_wrappers/raw/80C2FD1F.bin'
    motion_path=SOURCE/'convergence_components_new/raw/80C2FD02.bin'
    raw=raw_path.read_bytes(); wrapper=wrapper_path.read_bytes(); motion=motion_path.read_bytes()
    members=[f'{base.u32(wrapper,at):08X}'for at in base.array(wrapper,8,12)]
    assert {'80C36002','80C36003','80C2FD01','80C2FD02'}<=set(members)
    nodes=base.sequence_nodes(raw)
    for node in nodes:
        if node['group']=='work':
            at=node['offset'];node.update(kind=raw[at+28],flags=f'{base.u32(raw,at+8):08X}',
                configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)),
                configured_duration_range=list(struct.unpack_from('<2f',raw,at+20)))
    write(CLOSED/'child_source.json',dict(item=2202441959,format=1,phases=[dict(mc_phase='CHILD_CREATED',
        wrapper='80C2FD1F',source=base.ref(wrapper_path),sequences=[dict(sequence='80C36002',source=base.ref(raw_path),nodes=nodes)])]))
    timeline(CLOSED,'child_source.json',2202441959);emitters(CLOSED,'child_source.json',2202441959)
    seq=base.read(CLOSED/'native_timeline_v2.json')['sequences'][0]
    assert seq['bound_keys']==[] and len(seq['groups'])==2
    assert all(g['kind']==1 and g['flags']==0 and g['start_predicate']is None and g['finish_predicate']is None and g['channel_gate']is None for g in seq['groups'])
    assert all(w['kind']==4 and w['configured_delay_range']==[0,0] and w['configured_duration_range']==[struct.unpack('<f',struct.pack('<f',.0001))[0]]*2 for w in seq['works'])
    assert [w['particles']for w in seq['works']]==[['80C35FF0'],['80C35FFA'],['80C36001'],[]]
    # Work3's FFFFFFFF is a dynamic slot, not proof of no particle. Read the
    # same sequence's original6D92/6D93 authored candidate and fallback table.
    runtime=base.resource(raw,16)[1];nested=runtime+0x160
    owner,schema,dynamic_definition=struct.unpack_from('<IIQ',raw,nested)
    assert (owner,schema)==(0x80C36002,0x80806D93)
    assert struct.unpack_from('<II',raw,dynamic_definition)==(owner,0x80806D92)
    entries=base.array(raw,dynamic_definition+0x10,12);assert len(entries)==1
    count,first,mask_first=struct.unpack_from('<hxxihxx',raw,entries[0])
    pool=base.array(raw,dynamic_definition+0x30,2);masks=base.array(raw,dynamic_definition+0x40,8)
    particles=base.array(raw,dynamic_definition+0x50,4);candidates=[]
    for i in range(count):
        at=masks[mask_first+i];nr,ri,ne,ei=struct.unpack_from('<hhhh',raw,at)
        candidates.append(dict(offset=at,required_bits=indices(raw,nr,ri,pool),excluded_bits=indices(raw,ne,ei,pool),
            particle=f'{base.u32(raw,particles[first+i]):08X}'))
    assert [c['particle']for c in candidates]==['80C35FE4']*4
    assert candidates[-1]['required_bits']==candidates[-1]['excluded_bits']==[]
    dynamic=dict(definition_offset=dynamic_definition,runtime_offset=nested,index=0,candidates=candidates,
        proven_resource='80C35FE4',reason='Every ordered candidate has the same resource and the last is unconditional; no unknown tag bit changes the resource.')
    table=base.read(CLOSED/'native_emitters.json');row=table['works'][3]['particles'][0]
    assert row['particle']=='FFFFFFFF'and row['dynamic_index']==0
    row.update(source_direct_particle='FFFFFFFF',particle='80C35FE4',dynamic_selection_proof=dynamic)
    write(CLOSED/'native_emitters_resolved.json',table)
    (CLOSED/'particle_tags.txt').write_text('80C35FE4\n80C35FF0\n80C35FFA\n80C36001\n',encoding='ascii')
    derive(CLOSED,OUT/'particles/raw');base.RAW=OUT/'inputs/raw'
    base.decode_all(CLOSED,base.read(CLOSED/'direct_particle_inputs.json'))
    # Key belongs to this interface+20, not the following selector15 interface.
    interface=0x640
    assert base.u32(motion,interface+8)==0x80C3A1AA and base.u32(motion,interface+0x20)==0xFF04497C
    reference=interface+struct.unpack_from('<q',motion,interface)[0]
    assert struct.unpack_from('<IIQ',motion,reference)==(0x80C2FD02,0x80802D47,288)
    accessor=base.EV/'solar_grenade_ff_package_sources_run1/accessors/80C3A1AA.bin'
    decoded=decode_interface_accessor(accessor.read_bytes())
    assert [(r['owner_schema'],r['selector'])for r in decoded['entries']]==[('80802D47',14)]
    n=CurrentNativeIndex();checked=[]
    instructions={0xB98E0:'movups xmmword ptr [rdx], xmm0',0xB98E6:'cmp byte ptr [rcx + 0x16e], 0',
        0xB98EF:'call 0x1400b7bc0',0xB98FA:'movss xmm0, dword ptr [rbx + 0x164]',0xB9902:'shufps xmm0, xmm0, 0',
        0xB7E3F:'subps xmm2, xmm1',0xB7E42:'mulps xmm2, xmm2',0xB7E67:'rsqrtps xmm3, xmm4',
        0xB7EA4:'movss dword ptr [rdi + 0x164], xmm0',0xBAA5F:'subps xmm1, xmm2',
        0xBAA62:'mulps xmm1, xmm1',0xBAA80:'rsqrtps xmm2, xmm4',0xBAABD:'movss dword ptr [rsi + 0x164], xmm0',
        0x1816FF2:'call 0x141453660',0x18170F3:'movups xmmword ptr [r13 + 0x10], xmm1',
        0xB8E7E:'cmp byte ptr [rcx + 0x16e], 0',0xB8F05:'call 0x1400b7bc0',
        0xB9067:'call 0x1410438f0',0xB9076:'call 0x14022ca90',0xB9132:'call 0x14022dfa0',
        0xB9262:'mov edx, 0xe',0xB926A:'call 0x1410edbe0',
        0xE268B1:'add r10d, -0xd',0xE268E1:'movsxd rax, r10d',0xE26914:'movups xmm0, xmmword ptr [r9]',
        0xE2693A:'or word ptr [rax], 1'}
    for rva,expected in instructions.items():
        ins=next(n.md.disasm(n.image[rva:rva+15],BASE+rva,count=1))
        assert ins.mnemonic+' '+ins.op_str==expected
        checked.append(dict(rva=f'{rva:08X}',instruction=expected,bytes=ins.bytes.hex()))
    assert struct.unpack_from('<I',n.image,0xE26CB0+14*4)[0]==0xE268B1
    assert struct.unpack_from('<i',n.image,0x2203270+14*4)[0]==1
    definition=base.resource(raw,24)[1]
    route_rows=base.array(raw,definition+0x240,16)
    assert [(raw[a],raw[a+1],raw[a+2],base.u32(raw,a+8),raw[a+12])for a in route_rows]==[(14,0,1,0x811C9DC5,255),(1,1,1,0x811C9DC5,255)]
    damage=base.ROOT/'src/main/resources/data/destiny2mod/native_firebolt_grenade_damage_event.json'
    contract=base.read(damage)
    assert contract['actual_factory']['base_wrapper']=='80C2FCFB'
    assert [r['wrapper']for r in contract['actual_factory']['children']]==['80C2FD1F']
    cpus=[]
    for path in sorted((CLOSED/'cpu').glob('*/decoded.json')):
        ast=base.read(path);source=OUT/'inputs/raw'/(path.parent.name+'.bin');b=source.read_bytes()
        cpus.append(dict(tag=path.parent.name,source=base.ref(source),AST=base.ref(path),
            inputs=base.cpu.source_unbound_table(ast),geometry=ast['geometry_mode'],
            birth_transform=ast['birth_transform'],render_transform=ast['render_transform'],
            original_tail_seconds=struct.unpack_from('<f',b,0x128)[0]))
    write(CLOSED/'child_visual_contract_v2.json',dict(schema=1,item=2202441959,wrapper=base.ref(wrapper_path),
        selected_factory_contract=base.ref(damage),actual_factory=contract['actual_factory'],
        same_contact_action_factory=contract['same_contact_action_factory'],sequence=seq,
        original_members=members,CPUs=cpus,native_image=base.ref(n.path),checked_instructions=checked,
        dynamic_particle=dynamic,
        creation_pose=dict(native_constructor='1813740 ->1816DF0',target_position_getter='1816FF2 ->1453660',
            position_store='18170F3',semantics='Created child uses the creator frame position and orientation toward its selected target. MC supplies its actual launched bolt position/direction; no cached offline identity pose is used.'),
        particle_pose=dict(route0=dict(kind=14,source_offset=route_rows[0],external_slot=1,
            actual_publisher='C2FD02/2D47 B8E60 ->B9262 selector14 ->B926A 10EDBE0 ->E26ED0',
            validity='B8E7E requires16E and sequence150. Invalid B7BC0 target publishes passed current frame; no16E skips publication.',
            frame='Current projectile position; direction normalized toward current target point with actor X fallback10438F0; 22CA90/22BBA0 picks perpendicular, then22DFA0 constructs quaternion.'),
            route1=dict(kind=1,source_offset=route_rows[1],semantics='Authored identity reference for world-space records, not guessed world placement'),
            MC_bridge='Firebolt-only kind14 publisher mirrors the proven direction/basis path using actual bolt and selected target. It retains the last published frame after actual child termination; generic source3 route handling remains unchanged.'),
        distance=dict(component=base.ref(motion_path),interface_offset=interface,key_offset=interface+0x20,
            reference_offset=reference,accessor=base.ref(accessor),selector=14,key='FF04497C',
            getter='B98D0',validity='runtime16E nonzero and B7BC0 accepts target; else original getter outputs zero',
            writers=['B7CA0 ->B7EA4','BA7B0 ->BAABD'],
            value='Euclidean XYZ distance from current projectile to selected target point, original rsqrt refinement',
            MC_bridge='Actual tracked living target center; otherwise the actual server creation target-point snapshot, with age and original MC bolt deadline. Known dead/removed target or actual child termination/deadline clears validity. An untracked live target is not replaced with an invented zero distance.'),
        lifecycle='Wrapper-owned parallel root/group1, no start/finish/channel predicate and no bound keys. All four Work4 start at child creation for .0001 seconds; original CPU128 tails remain independent of head/child termination.',
        boundary='MC target choice/cap/flight speed/lifetime/health and source-units scale remain adapters. Native3+bound/categories remain unknown; no expanded branch forced. Source3 parent/cast/convergence payloads remain frozen.',
        visual_acceptance_passed=False,real_paid_cast_test_run=False))
    merged=base.read(SOURCE/'stage2/firebolt_source.json');merged['phases']+=base.read(CLOSED/'child_source.json')['phases']
    write(CLOSED/'combined_firebolt_source.json',merged)
    print(dict(sequence='80C36002',particles=4,CPUs=len(cpus),parallel_creation=True,contract=base.ref(CLOSED/'child_visual_contract_v2.json')))


if __name__=='__main__':main()
