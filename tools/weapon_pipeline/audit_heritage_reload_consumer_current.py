"""Bounded, read-only Heritage reload proof from its raw assets/current image.

This deliberately does not assign the translation output to a generated
interface cache slot. It does not execute the protected setter entry or install
any gameplay timing. Current function bytes and original resource bytes are
kept as separate evidence layers.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct

from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from inspect_clips import array
from source_gameplay import decode_tables
from source_motion import component_body
from source_named_fields import component_type_pair, decode_class, decode_interface_accessor
from source_reload_outputs import owner_interface, resolve


SOURCE = _project_path(Path('E:/A1/weapons/workbench/4248569242/runs/latest_20261006_4248569242'))
SCRATCH = _project_path(Path('build/heritage-segmented-20261008/current-consumer'))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def audit(source=SOURCE, scratch=SCRATCH):
    raw = source/'source/raw'
    files = {}
    def original(tag, folder=raw):
        path = folder/(tag+'.bin'); data = path.read_bytes()
        files[tag] = dict(path=str(path), size=len(data), sha256=sha(data))
        return data

    weapon = original('80CEB645')
    pair = component_type_pair(weapon, '80CEB645')
    definition = decode_class(original(pair['definition']))
    instance = decode_class(original(pair['instance']))
    df, rt = definition['fields']['reloader'], instance['fields']['reloader']
    assert (df['schema'], rt['schema']) == ('80802A47', '80802A46')
    dp = pair['body_offset']+df['offset']
    rp = pair['configuration_offset']+rt['offset']
    assert (dp, rp) == (0x6c38, 0x2e20)
    assert struct.unpack_from('<IIQ', weapon, dp) == (0x80ceb645, 0x80802a46, rp)
    assert struct.unpack_from('<IIQ', weapon, rp) == (0x80ceb645, 0x80802a47, dp)
    intro = struct.unpack_from('<f', weapon, dp+0x140)[0]
    assert intro == 0.5333333611488342

    translator = original('80CEB688')
    tp = component_type_pair(translator, '80CEB688')
    td = decode_class(original(tp['definition']))
    original(tp['instance'])
    groups = decode_tables(translator, tp['body_offset'], td)
    interface = owner_interface(translator, tp['body_offset'], td, '80CEB688', raw)
    owner = dict(tag='80CEB688', definition=tp['definition'], sha256=sha(translator),
                 table_schema='80802BDF', groups=groups, reload_interface=interface)
    outputs = resolve(dict(owners=[owner], selected_group='1014007F',
                           investment_values={4188031367:45}))
    assert outputs and outputs['seconds'] == dict(empty=0.7214999794960022, tactical=0.7214999794960022)
    assert outputs['output_bindings']['tactical']['destination'][:3] == [3,1,-1]
    assert outputs['output_bindings']['empty']['destination'][:3] == [3,2,-1]

    pattern = original('80CED3CF'); rows = array(pattern, 24, 56)
    assert struct.unpack_from('<I', pattern, rows[0]-8)[0] == 0x80809a8f
    matching = []
    for p in rows:
        first = struct.unpack_from('<IIQII', pattern, p)
        second = struct.unpack_from('<IIQII', pattern, p+24)
        if first[:3] == (0x80ceb688,0x80809a9f,1528):
            matching.append((p,first,second))
    assert matching == [(8856,(0x80ceb688,0x80809a9f,1528,0x811c9dc5,8),
                         (0x80ceb645,0x80802d27,27936,0x811c9dc5,4))]
    relative, getter, reserved = struct.unpack_from('<qII', weapon, 27936)
    assert (relative, getter, reserved) == (-232,0x80ceb644,0)
    accessor_raw = original('80CEB644', scratch/'target/raw')
    accessor = decode_interface_accessor(accessor_raw)
    assert (accessor['definition_interface'],accessor['instance_interface']) == ('80802D27','80802D26')
    assert [(r['owner_schema'],r['selector']) for r in accessor['entries'][:3]] == [('80802A48',i) for i in range(3)]

    content = original('80CEB67F'); cb, cs = component_body(content)
    assert (cb,cs) == (22920,0x80802cf4)
    content_rows = array(content,cb+0x318,0x2a8)
    assert len(content_rows) == 62
    assert struct.unpack_from('<I', content,content_rows[0]-8)[0] == 0x8080b773
    selected = [(i,p) for i,p in enumerate(content_rows)
                if struct.unpack_from('<I',content,p+0x10)[0] == 0x57e4bd8e]
    assert selected == [(37,49352)]
    row = selected[0][1]
    fractions = {f'{off:X}':dict(raw_offset=row+off,value=struct.unpack_from('<f',content,row+off)[0])
                 for off in (0x1c0,0x1c8,0x1cc)}
    assert [v['value'] for v in fractions.values()] == [0.4000000059604645,0.699999988079071,0.699999988079071]

    native = CurrentNativeIndex()
    identities = {f'{c:08X}':native.type_identity(c) for c in (0x80802a46,0x80802a48)}
    assert all(len(r)==1 for r in identities.values())
    registry = registrations(native,0x93f78c,0x9414d3)
    base = next(r for r in registry if r['descriptor']==identities['80802A48'][0]['descriptor'])
    derived = next(r for r in registry if r['descriptor']==identities['80802A46'][0]['descriptor'])
    assert [int(base['methods'][i]['callback'],16)-BASE for i in (0,1,2,7,11)] == [0x93f4c0,0x93f6d0,0x93f4a0,0x70b980,0x70b300]
    assert int(derived['methods'][4]['callback'],16)-BASE == 0xbcce60
    instructions = []
    def require(rva,mnemonic,operands):
        i = next(native.md.disasm(native.image[rva:rva+15],BASE+rva))
        assert (i.mnemonic,i.op_str)==(mnemonic,operands),(hex(rva),i.mnemonic,i.op_str)
        instructions.append(dict(rva=f'{rva:08X}',instruction=mnemonic+' '+operands,
                                 bytes=native.image[rva:rva+i.size].hex()))
    for check in (
        (0x93f4c0,'movsx','rax, dl'),(0x93f4c4,'add','rax, 4'),
        (0x93f4c8,'imul','rax, rax, 0x38'),(0x93f4cc,'add','rax, rcx'),
        (0x70d1cc,'movss','xmm7, dword ptr [rdi + r14 + 0x140]'),
        (0x70b30f,'mov','edx, 2'),(0x70b314,'call','0x14070cb50'),
        (0x70ce6b,'lea','rcx, [rsi + 0x150]'),
        (0x70ce76,'lea','rcx, [rsi + 0x118]'),
        (0x70ce7d,'call','0x140845f10'),
        (0x70ce97,'call','0x140181b60'),
        (0x70cf0a,'call','0x14094ea10'),
        (0x70cf80,'mulss','xmm11, xmm8'),
        (0x70cf85,'mov','qword ptr [rsi + 0x1a0], rax'),
        (0x70cfc6,'mov','qword ptr [rsi + 0x198], rax'),
        (0x94ea23,'movss','xmm6, dword ptr [rax + 0x1c0]'),
        (0x9509cb,'imul','r8, rdx, 0x2a8'),
        (0x9509d2,'lea','rdx, [r10 + 0x340]'),
        (0x9509e6,'cmp','dword ptr [rdx], eax'),
        (0x950a0c,'mov','dword ptr [rbx + 0xac], edi'),
        (0x95116e,'movsxd','rax, dword ptr [r9 + 0xac]'),
        (0x70b9b5,'mov','rcx, qword ptr [rsi + 0x198]'),
        (0x70bc3b,'call','0x140700c50'),
        (0x700eb5,'call','0x140a3fd70'),
        (0x700eba,'lea','rcx, [r14 + 0x188]'),
        (0x700ec3,'call','0x140845f10'),
        (0x700ed4,'cvttss2si','esi, xmm0'),
        (0x700eea,'cmovle','bx, cx'),
        (0x700f58,'sub','edx, edi'),(0x700f5a,'call','0x140a3a5c0'),
        (0x700f62,'movsx','edx, bx'),(0x700f68,'call','0x140a39ba0'),
        (0xa39c03,'call','0x140700fa0'),
        (0x700c50,'jmp','0x144dbc944'),(0x700fa0,'jmp','0x147cb50fe'),
    ): require(*check)
    assert struct.unpack_from('<f',native.image,0x21ddf04)[0] == 673200.0
    functions = {}
    for rva in (0x70cb50,0x70b980,0x70b300,0x94ea10,0x94f740,0x94f3c0,
                0x950950,0x6f5920,0x700c50,0xa39ba0,0xa3a5c0,0x700fa0):
        e=native.entry(rva); parts=native.groups[native.owners[e[0]]]
        functions[f'{rva:08X}']=[dict(start=f'{a:08X}',end=f'{b:08X}',sha256=sha(native.image[a:b])) for a,b,_ in parts]
        native.dump(rva,scratch/(f'{rva:08X}-verified.asm'))
    return dict(schema=1,scope='source-only current native reload consumer; no runtime changes',
        inventory_hash=4248569242,source_files=files,
        current_image=dict(path=str(native.path),sha256=native.sha256,
            caveat='Partial offline metadata bootstrap; not an initialized executable game; protected entries remain'),
        current_identities=identities,current_registrations=dict(base=base,derived=derived),
        native_function_parts=functions,verified_instructions=instructions,
        reload_owner=dict(component='80CEB645',definition_class=definition['name'],instance_class=instance['name'],
            definition_schema='80802A47',definition_offset=dp,runtime_schema='80802A46',runtime_offset=rp,
            reciprocal_reference_orientation='definition stores runtime reference; runtime stores definition reference'),
        translation=dict(group='1014007F',investment_reload=45,seconds=outputs['seconds'],
            output_bindings=outputs['output_bindings'],owner_slot=interface,
            pattern_binding=dict(row_offset=8856,from_component='80CEB688',from_definition_offset=1528,
                to_component='80CEB645',to_schema='80802D27',to_definition_offset=27936,
                relative_owner=-232,owner_definition_offset=dp,getter='80CEB644'),
            accessor=accessor,
            generated_interface_output_to_property_bridge_verified=False,
            generated_cache=dict(actual_table_address=None,table_writer_recovered=False,
                reason='Original 80802D27 provider/getter is known; current 80802D26 generated invocation/cache mapping is not recovered',
                missing='Destination component/index resolver must select the actual cached property callback and pass index through dl',
                caveat='Unknown table address does not imply that the live game table or callback is zero'),
            warning='Destination index 1/2 is not accessor method ordinal 1/2. Generated 2D26 cache invocation must be recovered.'),
        phase_1=dict(native_mode=1,definition_relative_offset=0x140,raw_offset=dp+0x140,
            raw_value=intro,consumer='70CB50:70D1CC',source_clip='80A8A3E8',source_clip_seconds=.5,
            action_mapping='Owned reload_enter selection separately proved; current native mode-to-action dispatch not recovered'),
        phase_2=dict(native_mode=2,activation_wrapper='70B300 -> 70CB50',
            nonempty_runtime_property_offset=0x118,empty_runtime_property_offset=0x150,
            current_time_reader='181B60',duration_converter='10D22E0',ticks_per_input_unit=673200,
            formulas=dict(full_deadline='now + convert(max(0, 1 - elapsed_fraction) * evaluated_mode2_duration)',
                feed_call_deadline='now + convert(clamp(content_fraction_1C0 - elapsed_fraction, 0, 1) * evaluated_mode2_duration)'),
            full_deadline_runtime_offset=0x1a0,feed_call_deadline_runtime_offset=0x198,
            source_clip='80A8A3BF',source_clip_seconds=.9,
            translation_07215_is_mode2_duration_verified=False),
        content=dict(component='80CEB67F',definition_schema='80802CF4',definition_offset=cb,
            array_definition_offset=0x318,row_schema='8080B773',stride=0x2a8,row_count=62,
            selected_content_group='57E4BD8E',selected_row_index=37,selected_row_offset=row,
            selector='950950 scans row+10 and writes runtime+AC; 951120 reads runtime+AC and indexes same array',
            weapon_owner_call='6F5920 resolves weapon runtime+AC0 and calls 950950',fractions=fractions,
            special_override='94EA10 can replace the ordinary +1C0 fraction through 17F0620 when its flag is set'),
        ammo_consumer=dict(deadline_consumer='70B980 compares now with runtime+198; 70BC3B calls700C50',
            ordinary_computation='newAmmo = min(capacity, oldAmmo + min(roundsPerReload, availableReserve))',
            setter_calls=['A3A5C0(delta = newAmmo - oldAmmo)','A39BA0(newAmmo) -> 700FA0'],
            protected_entry_boundaries=['700C50 -> 44DBC944','700FA0 -> 7CB50FE'],
            final_ammo_field_write_recovered=False,original_engine_callback_fully_recovered=False),
        remaining_gaps=['Translation output index 1/2 -> generated 80802D26 property-cache invocation',
            'Current native mode1/mode2 -> owned reload_enter/reload_continue action dispatch',
            'Protected 700FA0 entry final ammo field store; call-level setter chain is visible'],
        runtime_installed=False,installed_runtime_policy='Unchanged explicit MC .5s intro/.9s full-loop completion adapter')


if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--source',type=Path,default=SOURCE);p.add_argument('--scratch',type=Path,default=SCRATCH)
    p.add_argument('--output',type=Path,default=_project_path(Path('docs/evidence/heritage-current-native-reload-consumer-20261008.json')))
    a=p.parse_args();result=audit(a.source,a.scratch)
    result['audit_tool']=dict(path=str(_project_path(Path(__file__))),sha256=sha(_project_path(Path(__file__)).read_bytes()))
    a.output.parent.mkdir(parents=True,exist_ok=True)
    a.output.write_text(json.dumps(result,indent=2,ensure_ascii=False,allow_nan=False)+'\n',encoding='utf8')
    print(json.dumps(dict(output=str(a.output),raw_sources=len(result['source_files']),
        current_functions=len(result['native_function_parts']),verified_instructions=len(result['verified_instructions']),
        translation_07215_mode2_bridge=False,runtime_changed=False),ensure_ascii=False))
