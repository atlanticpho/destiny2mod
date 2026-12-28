"""Bounded two-Warlock-melee action VFX closure, never an all-melee scan.

The 20E3 reader selects one candidate. Its D8 scene is not the F0 physical
projectile reference; the existing MC three/five attacks stay separate.
"""
import json
import sqlite3
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import timeline, emitters
from divinity_current_native_index import CurrentNativeIndex, BASE
from stage_solar_grenade_light_inputs import parameters
from source_named_fields import decode_interface_accessor
from source_auxiliary_records import snapshot as auxiliary_snapshot

SOURCE=Path('E:/A2/solar_warlock_melee_source_20261017_run1')
CLOSED=SOURCE/'closed'
ROOTS=(('CELESTIAL_ACTION','80D87465','80D824B7',SOURCE/'components/raw'),
       ('SNAP_ACTION','80C37AA9','80C329C9',SOURCE/'shared_components/raw'),
       ('RELATED_CHILD','80D8CC43','80D8FC9A',SOURCE/'child_components/raw'))

def save(path,value):base.save(path,value)
def main():
    phases=[];particles=set();aux=[];routes=[];children=[]
    db=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    for phase,wrapper,tag,folder in ROOTS:
        path=folder/(tag+'.bin');raw=path.read_bytes();nodes=base.sequence_nodes(raw)
        rt=base.resource(raw,16)[1];definition=base.resource(raw,24)[1]
        for node in nodes:
            if node['group']!='work':continue
            at=node['offset'];kind=raw[at+28]
            node.update(kind=kind,flags=f'{base.u32(raw,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)),configured_duration_range=list(struct.unpack_from('<2f',raw,at+20)))
            particles.update(node.get('particles',[]))
            if kind in(23,33,39):
                resource=f'{base.u32(raw,at+(0x24 if kind in(33,39)else 0x28)):08X}'
                runtime=base.array(raw,rt+0xD0,48)[node['index']]+32;runtime+=struct.unpack_from('<q',raw,runtime)[0]
                aux.append(dict(sequence=tag,work=node['index'],kind=kind,offset=at,tag=resource,source=base.ref(path),**auxiliary_snapshot(raw,at,runtime,kind,tag,node['index'])))
            if kind==16:
                direct,flags,h64=struct.unpack_from('<IIQ',raw,at+0x70)
                matches=[(direct,0x80809AD8)]if flags&1 else sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h64:016X}',))))
                assert matches==[(0x80D8CC43,0x80809AD8)]
                assert raw[at+0x67]==0 # related branch; distribution block is not attack count
                children.append(dict(sequence=tag,work=node['index'],source_offset=at,creation_kind=0,wrapper='80D8CC43',frame_selector=base.u32(raw,at+0xB0),original=raw[at:at+0xF0].hex(),semantics='142FED0 ->NativeSolarWork16.start creationKind0 ->636F30 related actor. Does not execute independent distribution loop; B0 is a route selector and is not read by this related branch, never an attack count.'))
        phases.append(dict(mc_phase=phase,wrapper=wrapper,sequences=[dict(sequence=tag,source=base.ref(path),nodes=nodes)]))
        cache=rt+0x260
        routes.append(dict(sequence=tag,source=base.ref(path),groups=[dict(offset=a,fields=list(struct.unpack_from('<4BH',raw,a)))for a in base.array(raw,definition+0x230,6)],
            routes=[dict(offset=a,kind=raw[a],start=raw[a+1],count=raw[a+2],flags=struct.unpack_from('<H',raw,a+4)[0],name=f'{base.u32(raw,a+8):08X}',actor=raw[a+12])for a in base.array(raw,definition+0x240,16)],
            poses=[list(struct.unpack_from('<8I',raw,a))for a in base.array(raw,cache+0x30,32)],flags=[struct.unpack_from('<H',raw,a)[0]for a in base.array(raw,cache+0x40,2)],external=[list(struct.unpack_from('<8I',raw,a))for a in base.array(raw,cache+0x20,32)]))
    save(CLOSED/'source.json',dict(item=1470370539,items=[1470370539,1470370538],phases=phases,format=1))
    timeline(CLOSED,'source.json',1470370539);emitters(CLOSED,'source.json',1470370539)
    direct=[];materials=set();inputs=set()
    for tag in sorted(particles):
        path=SOURCE/('particles/raw'if(SOURCE/'particles/raw'/(tag+'.bin')).exists()else'child_particles/raw')/(tag+'.bin');raw=path.read_bytes();assert len(raw)==72
        slots=[dict(offset=o,tag=f'{base.u32(raw,o):08X}')for o in(0,8,12,20,24)]
        direct.append(dict(particle=tag,source=base.ref(path),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
        inputs.update(x['tag']for x in slots if x['tag']!='FFFFFFFF');materials.update(x['tag']for x in slots[1:]if x['tag']!='FFFFFFFF')
    save(CLOSED/'direct_particle_inputs.json',dict(item=1470370539,particles=direct,programs=sorted({x['program']for x in direct}),raster_materials=sorted({x['raster_material']for x in direct}),compute_materials=sorted(materials-{x['raster_material']for x in direct})))
    for name,values in(('input_tags',inputs),('material_tags',materials),('auxiliary_tags',{x['tag']for x in aux})):(CLOSED/(name+'.txt')).write_text('\n'.join(sorted(values))+'\n')
    save(CLOSED/'auxiliary_edges.json',dict(item=1470370539,works=aux));save(CLOSED/'routes.json',dict(sequences=routes));save(CLOSED/'related_children.json',dict(works=children))
    modifier=Path('E:/A2/solar_element_owners_20261013_run1/raw/80A5B131.bin');raw=modifier.read_bytes()
    rows=[]
    for item,at,expected in((1470370539,0x83C0,0x80D87465),(1470370538,0xAEE0,0x80C37AA9)):
        direct,flags,h64=struct.unpack_from('<IIQ',raw,at+0xD8)
        matches=[(direct,0x80809AD8)]if flags&1 else sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h64:016X}',))))
        assert matches==[(expected,0x80809AD8)] and base.u32(raw,at+0xF0)==0xFFFFFFFF
        rows.append(dict(item=item,source_offset=at,wrapper=f'{expected:08X}',original_row=raw[at:at+384].hex(),range_pairs=[list(struct.unpack_from('<2f',raw,at+x))for x in(0x40,0x48,0x50,0x58)],followup_count=base.u32(raw,at+0x150)))
    assert struct.unpack_from('<fffI',raw,0x86EC)==(0.,-1.,0.,2)
    native=CurrentNativeIndex();checked=[]
    for address,expected in((0xB37853,'call 0x140b335e0'),(0xB3746F,'call 0x140b28160'),(0xB28282,'comiss xmm6, xmm8'),(0xB28286,'jbe 0x140b28527'),(0xB37901,'movsxd rax, dword ptr [r12 + 0x6ac]'),(0xB37942,'mov r15d, dword ptr [rbx + 0xd8]')):
        ins=next(native.md.disasm(native.image[address:address+15],BASE+address,count=1));assert ins.mnemonic+' '+ins.op_str==expected
        checked.append(dict(rva=f'{address:08X}',instruction=expected,bytes=ins.bytes.hex()))
    owner_folder=Path('E:/A2/solar_element_owners_20261013_run1/raw')
    scalar_path=owner_folder/'80C3298F.bin';scalar=scalar_path.read_bytes();wrapper=owner_folder/'80A5B133.bin';wrapper_raw=wrapper.read_bytes()
    assert base.u32(scalar,0x528)==0x80C3A6A3 and base.u32(scalar,0x540)==0x004F9EC7
    baseline=struct.unpack_from('<4I',scalar,0x550);assert baseline==(0,0,0,0)
    accessor=Path('E:/A2/fusion_source_20261016_run1/accessors/raw/80C3A6A3.bin');decoded=decode_interface_accessor(accessor.read_bytes())
    assert [(r['owner_schema'],r['selector'])for r in decoded['entries']]==[('8080875C',1)]
    assert struct.unpack_from('<IffI',raw,0xD490)==(0x004F9EC7,0.,1.,0)
    native_bytes={0x1649C7B:'0f10440140',0x1649C82:'410f114120',0x16CADA0:'0f104120',0x2C5C4B:'394710',0x2C6752:'f30f1000',0x2C675A:'0fc6c000',0x2C6767:'e8b471dcff',0x2C6F8E:'f30f1001',0x2C6FA3:'e87869dcff'}
    for address,hex_bytes in native_bytes.items():
        value=bytes.fromhex(hex_bytes);assert native.image[address:address+len(value)]==value
        ins=next(native.md.disasm(value,BASE+address,count=1));checked.append(dict(rva=f'{address:08X}',instruction=ins.mnemonic+' '+ins.op_str,bytes=hex_bytes))
    group4=dict(key='004F9EC7',policy='SOURCE_BASELINE_WITHOUT_MODIFIER',source_baseline_bits=[f'{v:08X}'for v in baseline],
        scalar_component=base.ref(scalar_path),definition_row=0x510,runtime_row=0x210,interface_offset=0x520,accessor=base.ref(accessor),accessor_declaration=decoded,
        wrapper=base.ref(wrapper),wrapper_binding_offset=0x1010,original_binding=wrapper_raw[0x1010:0x1040].hex(),graph_input_interface=0x1490,
        binding='A5B133: C34751/95B0 interface1490 ->C3298F/98D2 interface520 ->875C selector1, secondary index0. Not graph channel1.',
        initialization='1649C7B reads actual definition+40 and1649C82 writes runtime+20;16CADA0 reads runtime+20. Source zero is a real initialized value, not a permanent constant proof.',
        modifier_property_offset=0xD490,modifier_property_original=raw[0xD490:0xD4A0].hex(),modifier_node=62,modifier_node_offset=0x37C0,modifier_event_offset=0xC520,
        modifier='3833 property12 baseline0/event1/mode0; selected3849 range12,1 writes1 through2C6752/2C675A/2C6767 ->8D920. Reset2C6F8E/2C6FA3 writes baseline0.',
        modifier_inputs=['16B9A58E','498E738E'],native_modifier_admission_resolved=False,
        MC_boundary='Current MC basic action supplies no original16B9A58E/498E738E modifier. Preserve actual source baseline0. G4 remains unselected, including its four Work5 and related D8CC43. Native dynamic admission is unresolved; no claim native basic value is permanently0. No release/first-person guess, and no uniform missing-input zero provider.')
    save(CLOSED/'selection.json',dict(items=rows,modifier=base.ref(modifier),native_image=base.ref(native.path),checked_instructions=checked,group4_input=group4,
        selector='B31AD0 ->B37800 ->B335E0 ->B35EA0 ->B37310. One selected index6AC: first inclusive-range + B28160 + optional6D2E30 callback match; predicate-only first fallback, else0. B37800 reads only selected row D8.',
        celestial_condition='38CA@86EC float0=0: actual B28282 comparison and jbe B28527 skips condition; it does not query/reject a missing target.',
        optional_callback='Native trait callback6D2E30 provider unresolved. Current MC has no such source interface and deliberately uses native absent-interface pass branch; not evidence original trait states have been recovered.',
        MC_candidate='Single first row0 for current basic MC action; no automatic second C37AA9 for Celestial. Both source rows have empty followup arrays.',
        creation_pose='B37800 ->B2E530 ->10EDBE0 selector5 ->external slot0. MC supplies actual accepted rendered hand/action frame, never camera-relative identity.',
        lifecycle='Wrapper sequence begins with selected action creation. Related Work16 child begins at actual source Work start, creationKind0 not attack projectile distribution. Stop source head with real action end, retain original CPU tails.',
        unresolved=['004F9EC7 node62 live modifier admission','Parent6A1BA590 and6A68789F live producers','Related child3557489A live producer','Original physical attack projectile and damage factory','Native optional trait callback','ParentC32988 full basic/extension predicate bindings','ABDE12/14 joint correspondence to MC'],
        actual_group4_key='004F9EC7: Celestial bound index1, Snap bound index0. Graph index is not the same table as sequence bound input index.',
        MC_policy={'004F9EC7':'SOURCE_BASELINE_WITHOUT_MODIFIER: consume actual source baseline bits0 from own parameter. G4 is not selected in this MC basic profile; native modifier admission remains unresolved.','6A1BA590':'Not provided; its conditional branch is not selected. No fabricated release value.','6A68789F':'Not provided; consuming Work4 is inside unselected G4. No fabricated action progress.','3557489A':'Not provided; related child is inside unselected G4. No fabricated intensity.','counts':'Existing3 Celestial /5 Snap physical MC attacks unchanged','scale':'Existing2 source units per MC block','sockets':'BB30B1A8 on actual rendered right hand;6DFE676D on actual chest;0EAB1902 rows12/14 retain explicit MC attachment candidates and original local transforms, native joint correspondence remains unknown and their G4 is not selected'},visual_acceptance_passed=False))
    if (SOURCE/'flare_inputs/raw/80D899B6.bin').exists():
        auxiliary_parameters=set()
        for work in aux:
            raw=(SOURCE/'auxiliary_sources/raw'/(work['tag']+'.bin')).read_bytes();work['original_resource']=raw.hex()
            if work['kind']==33:
                a,b,c,d=[f'{base.u32(raw,o):08X}'for o in(0xD0,0xE0,0xE8,0xEC)]
                work.update(raster=a,compute=b,shading=c,visibility=d);auxiliary_parameters.update((c,d))
            elif work['kind']==23:
                a,b=[f'{base.u32(raw,o):08X}'for o in(0x40,0x44)];work.update(weight=a,effect=b);auxiliary_parameters.update((a,b))
            else:
                assert base.array(raw,0x20,12)==[]
                main=f'{base.u32(raw,0x18):08X}';work.update(main_parameters=main,elements=[]);auxiliary_parameters.add(main)
        save(CLOSED/'auxiliary.json',dict(item=1470370539,works=aux))
        for tag in auxiliary_parameters:
            folder=SOURCE/('flare_inputs/raw'if tag=='80D899B6'else'auxiliary_inputs/raw')
            value=parameters(tag,folder);value['tag']=tag;save(CLOSED/'parameters'/(tag+'.json'),value)
        if all((SOURCE/'inputs/raw'/(r['program']+'.bin')).exists()for r in base.read(CLOSED/'direct_particle_inputs.json')['particles']):
            base.RAW=SOURCE/'inputs/raw';base.decode_all(CLOSED,base.read(CLOSED/'direct_particle_inputs.json'))
    print(dict(sequences=len(phases),particles=len(particles),materials=len(materials),auxiliary=len(aux),selected_single_rows=2))
if __name__=='__main__':main()
