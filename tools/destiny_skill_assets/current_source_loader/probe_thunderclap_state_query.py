"""Execute the current state getter and its actual no-expression parameter row.

Two original closed initializers populate the original clamp globals first.
Only a declared one-byte component input and a partial query-buffer fixture are
provided. This does not construct a resource pool, actor, active skill, or clock.
The source graph's numeric gate is kept separate from release/damage semantics.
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
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex, BASE
from trace_action_graph import typed

PINS = {
    'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin': '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    'build/current-thunderclap-source-20261011/raw/80C3D7E8.bin': 'd789d0afde647abc6732f1c3d1429e168937bbdc8ae8632052ecc08092fb8a30',
    'build/current-thunderclap-source-20261011/raw/80C39361.bin': '86b3554fa60a5ebcf39cef6c5cb86e1be5a4d807ffc69791228bfd423d7c2895',
    'build/current-thunderclap-behavior-consumer-20261011/root_query_replay/thunderclap_query_producer_contract.json': 'd4cf7f4244b88b039889af2248905bd01ec41b2d9702e80f48aa9d2fa76b9c49',
    'build/current-thunderclap-control-flow-20261011/root_replay/thunderclap_control_source_contract.json': '5799c4a19ed3b43f1db6c2f5eff70a6d508ae51b40beb56d1deddaef9e1a8632',
    'build/current-thunderclap-sequence-20261011/root_corrected_replay/thunderclap_sequence_contract.json': '90c38dbd1ab976166d04fcf1b05cf89eb9538b24e635002734da49e32020d780',
    'tools/weapon_pipeline/divinity_current_native_index.py': '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
    'tools/destiny_skill_assets/latest/trace_action_graph.py': 'a33cbc1b33aa2c4bd1edf493e71398630b20b3c38c8629e22c056b0c04e34974',
}


def need(value, message):
    if not value:
        raise ValueError(message)


def ref(path):
    p = _project_path(Path(path)).resolve()
    b = p.read_bytes()
    return dict(path=str(p), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())


def run(out):
    need(not out.exists(), 'Refuse existing output')
    blobs = {p: (_project_path(ROOT / p)).read_bytes() for p in PINS}
    for p, expected in PINS.items():
        need(hashlib.sha256(blobs[p]).hexdigest() == expected, 'Pinned input changed: ' + p)
    paths = list(PINS)
    n = CurrentNativeIndex(_project_path(ROOT / paths[0]), PINS[paths[0]])
    source, graph = blobs[paths[1]], blobs[paths[2]]
    producer, control, sequence = [json.loads(blobs[paths[i]]) for i in (3, 4, 5)]
    getter = next(z for z in producer['specific_native_getter_contracts'] if z['input_index'] == 6)
    need(getter['native_method']['callback'] == '0x140b05580', 'Wrong configured state getter')
    query = control['source_queries'][3]
    need(query['source_key'] == '8B399753' and query['wrapper_tail_words'] == [6, 0], 'Query does not select parameter6')
    rows = typed(source, 6360 + 0x148, 112, 0x808095A9)
    row = rows[6]
    need(row == 0x2130 and struct.unpack_from('<I', source, row)[0] == 0x8B399753, 'Actual parameter6 row changed')
    for offset, stride, tag in ((8, 1, 0x80800009), (24, 16, 0x80800090), (56, 4, 0x80800007)):
        need(typed(source, row + offset, stride, tag) == [], 'Parameter6 acquired an expression/constant/input array')
    need(struct.unpack_from('<H', source, row + 0x48)[0] == 0xFFFF, 'Parameter6 dirty selector changed')
    need(struct.unpack_from('<q', source, row + 0x60)[0] == 0, 'Parameter6 acquired a blend')
    group = next(z for z in control['parameter_gated_groups'] if z['group'] == 6)
    need(group['source_offset'] == 10552 and group['input_query_index'] == 3, 'Different group6 gate')
    need(graph[10552:10552+88].hex() == group['raw88_hex'], 'Gate differs from actual source')
    term = group['termination_predicate']
    need(term['source_offset'] == 10700 and term['input_query_index'] == 3 and term['kind'] == 0, 'Different group6 termination')
    need(graph[10700:10716].hex() == term['raw16_hex'], 'Termination differs from actual source')
    need(sequence['works'][6]['parent_group'] == 5 and sequence['groups'][5]['parent_group'] == 0 and sequence['groups'][6]['parent_group'] == 0, 'Unexpected action hierarchy')
    need(sequence['groups'][6]['children'] == group['children'], 'Inconsistent authored group6 children')
    need(n.image[0xB05580:0xB05598].hex() == '0fbe81f0060000660f6ec032c00f5bc00fc6c0000f1102c3', 'Current closed getter changed')
    leaf = list(n.md.disasm(n.image[0xB05580:0xB05598], BASE + 0xB05580))
    need(n.entry(0xB05580) is None and leaf[-1].mnemonic == 'ret' and leaf[-1].address + leaf[-1].size == BASE + 0xB05598, 'Unclosed getter leaf')

    # These are actual immutable function pointers, not inferred aligned entries.
    initializers=[]
    for pointer, entry, end in ((0x2162588,0x3BEC0,0x3BECF),(0x2162590,0x3BED0,0x3BEE2)):
        need(struct.unpack_from('<Q',n.image,pointer)[0]==BASE+entry,'Initializer pointer changed')
        instructions=list(n.md.disasm(n.image[entry:end],BASE+entry))
        need(n.entry(entry) is None and instructions[-1].mnemonic=='ret' and instructions[-1].address+instructions[-1].size==BASE+end,'Initializer not a closed leaf')
        initializers.append(dict(pointer_rva=f'{pointer:08X}',pointer_raw8_hex=n.image[pointer:pointer+8].hex(),entry=f'{entry:08X}',end=f'{end:08X}',raw_hex=n.image[entry:end].hex()))

    out.mkdir(parents=True)
    (out / 'asm').mkdir()
    (out / 'probe-source.py').write_bytes(_project_path(Path(__file__)).read_bytes())
    asm = []
    for entry in (0xE2F50, 0xE3560):
        target = out / 'asm' / f'{entry:08X}.asm'
        parts = n.dump(entry, target)
        asm.append(dict(**ref(target), parts=[dict(start=f'{a:08X}', end=f'{z:08X}', sha256=hashlib.sha256(n.image[a:z]).hexdigest()) for a,z,_ in parts]))
    leaf_path = out / 'asm' / '00B05580.closed_leaf.asm'
    leaf_path.write_text('\n'.join(f'{i.address-BASE:08X} {i.bytes.hex()} {i.mnemonic} {i.op_str}' for i in leaf) + '\n', encoding='utf8')
    asm.append(ref(leaf_path))
    checks = {
        0xE3117: 'add rax, rdi', 0xE311A: 'add rdx, rax',
        0xE3126: 'call 0x1406d1600', 0xE312D: 'je 0x1400e3137',
        0xE3164: 'and dword ptr [r9 + r8*4], edx',
        0xE3650: 'mov rdx, qword ptr [r13 + 0x150]',
        0xE36D9: 'je 0x1400e379f', 0xE379F: 'cmp dword ptr [r10], edx',
        0xE37A2: 'jle 0x1400e393e', 0xE395B: 'movups xmm4, xmmword ptr [rcx]',
        0xE3775: 'je 0x1400e3a14', 0xE3A45: 'movups xmmword ptr [rcx], xmm4',
    }
    sites = []
    for a, expected in checks.items():
        i = next(n.md.disasm(n.image[a:a+15], BASE+a, count=1))
        need(i.mnemonic + ' ' + i.op_str == expected, 'Unexpected original instruction: ' + hex(a))
        sites.append(dict(rva=f'{a:08X}', raw_hex=i.bytes.hex(), instruction=expected))

    u = uc.Uc(uc.UC_ARCH_X86, uc.UC_MODE_64)
    u.mem_map(BASE, (len(n.image)+4095)&~4095)
    u.mem_write(BASE, n.image)
    u.mem_protect(BASE, (len(n.image)+4095)&~4095, uc.UC_PROT_READ|uc.UC_PROT_EXEC)
    stack, stop, component, partial, raw = (0x200000000, 0x300000000, 0x400000000, 0x500000000, 0x600000000)
    u.mem_map(stack, 0x10000)
    for p in (stop, component, partial):
        u.mem_map(p, 4096)
    u.mem_map(raw, (len(source)+4095)&~4095)
    u.mem_write(raw, source)
    u.mem_protect(raw, (len(source)+4095)&~4095, uc.UC_PROT_READ)
    buffer_offset = 0x68 + 0x100 + 6*16
    state = {}
    def code(v, a, size, _):
        if not BASE <= a < a+size <= BASE+len(n.image):
            state['refused'].append(dict(kind='code', address=hex(a))); v.emu_stop(); return
        b = bytes(v.mem_read(a, size)); i = next(n.md.disasm(b, a))
        if i.mnemonic in ('call', 'rdtsc', 'rdtscp', 'cpuid', 'syscall', 'int'):
            state['refused'].append(dict(kind='callee/environment', rva=f'{a-BASE:08X}')); v.emu_stop(); return
        state['trace'].append(dict(rva=f'{a-BASE:08X}', raw_hex=b.hex(), instruction=i.mnemonic+' '+i.op_str))
    def read(v, access, a, size, value, _):
        if BASE <= a < a+size <= BASE+len(n.image):
            if state.get('stage')=='initializer':
                need(any(lo<=a<a+size<=hi for lo,hi in state['image_read_allowlist']),'Unexpected initializer image read')
            state['image_reads'].add((a-BASE, size)); return
        if raw <= a < a+size <= raw+len(source):
            state['source_reads'].add((a-raw, size)); return
        if stack <= a < a+size <= stack+0x10000 and set(range(a,a+size)) <= state['written']: return
        if any(lo <= a < a+size <= hi for lo,hi in state['allowed_reads']):
            state['fixture_reads'].append(dict(address=hex(a), bytes=size)); return
        state['refused'].append(dict(kind='read', address=hex(a), bytes=size)); v.emu_stop()
    def write(v, access, a, size, value, _):
        if stack <= a < a+size <= stack+0x10000:
            state['written'].update(range(a,a+size)); return
        if state.get('stage')=='initializer' and any(lo<=a<a+size<=hi for lo,hi in state['image_write_allowlist']):
            state['image_writes'].append(dict(rva=f'{a-BASE:08X}',bytes=size)); return
        if state['output'] <= a < a+size <= state['output']+16:
            state['output_writes'].append(dict(offset=a-state['output'], bytes=size)); return
        state['refused'].append(dict(kind='write', address=hex(a), bytes=size)); v.emu_stop()
    u.hook_add(uc.UC_HOOK_CODE, code)
    u.hook_add(uc.UC_HOOK_MEM_READ, read)
    u.hook_add(uc.UC_HOOK_MEM_WRITE, write)
    traces, results, image_reads, source_reads, initializer_runs = {}, [], set(), set(), []
    for poison in (0xA5, 0x5A):
        u.mem_protect(BASE+0x322B000,4096,uc.UC_PROT_ALL)
        # Reset only to the pinned original image, then let the original code write.
        u.mem_write(BASE+0x322B2D0,n.image[0x322B2D0:0x322B2F0])
        for initializer in initializers:
            u.mem_write(stack,bytes([poison])*0x10000)
            rsp=stack+0x8000
            u.mem_write(rsp,struct.pack('<Q',stop))
            state.clear();state.update(stage='initializer',refused=[],trace=[],written=set(range(rsp,rsp+8)),image_reads=set(),image_writes=[],image_read_allowlist=[],image_write_allowlist=[])
            entry=int(initializer['entry'],16)
            if entry==0x3BEC0:
                state['image_read_allowlist']=[(BASE+0x21E21C0,BASE+0x21E21D0)]
                state['image_write_allowlist']=[(BASE+0x322B2D0,BASE+0x322B2E0)]
            else:
                state['image_read_allowlist']=[(BASE+0x322B2D0,BASE+0x322B2E0)]
                state['image_write_allowlist']=[(BASE+0x322B2E0,BASE+0x322B2F0)]
            u.reg_write(x.UC_X86_REG_RSP,rsp)
            u.reg_write(x.UC_X86_REG_XMM0,int.from_bytes(bytes([poison])*16,'little'))
            u.emu_start(BASE+entry,stop,count=20)
            need(u.reg_read(x.UC_X86_REG_RIP)==stop and not state['refused'],'Original initializer needed unknown input')
            written=[i for w in state['image_writes'] for i in range(int(w['rva'],16),int(w['rva'],16)+w['bytes'])]
            lo,hi=state['image_write_allowlist'][0]
            need(written==list(range(lo-BASE,hi-BASE)),'Unexpected original initializer writes')
            initializer_runs.append(dict(poison=f'{poison:02X}',**initializer,trace=state['trace'][:],
                image_reads=[dict(rva=f'{a:08X}',bytes=z,raw_hex=bytes(u.mem_read(BASE+a,z)).hex()) for a,z in sorted(state['image_reads'])],
                image_writes=state['image_writes'][:],output_raw16_hex=bytes(u.mem_read(lo,16)).hex()))
        u.mem_protect(BASE+0x322B000,4096,uc.UC_PROT_READ|uc.UC_PROT_EXEC)
        for value in range(256):
            signed = value if value < 128 else value-256
            stage_results = []
            for stage in ('getter', 'parameter6_no_expression'):
                for p in (component, partial): u.mem_write(p, bytes([poison])*4096)
                u.mem_write(stack, bytes([poison])*0x10000)
                state.clear(); state.update(stage=stage,refused=[], trace=[], written=set(), allowed_reads=[], fixture_reads=[], source_reads=set(), image_reads=set(), output_writes=[])
                for i, name in enumerate(('RAX','RBX','RCX','RDX','RSI','RDI','RBP','R8','R9','R10','R11','R12','R13','R14','R15')):
                    u.reg_write(getattr(x, 'UC_X86_REG_'+name), 0x700000000+i*0x1000000)
                for i in range(16): u.reg_write(getattr(x, 'UC_X86_REG_XMM'+str(i)), int.from_bytes(bytes([poison])*16,'little'))
                rsp = stack+0x8000
                u.reg_write(x.UC_X86_REG_RSP, rsp)
                u.reg_write(x.UC_X86_REG_EFLAGS, 0x202)
                if stage == 'getter':
                    u.mem_write(component+0x6F0, bytes([value]))
                    u.mem_write(rsp, struct.pack('<Q',stop)); state['written'].update(range(rsp,rsp+8))
                    u.reg_write(x.UC_X86_REG_RCX, component)
                    u.reg_write(x.UC_X86_REG_RDX, partial+buffer_offset)
                    state['allowed_reads']=[(component+0x6F0,component+0x6F1)]
                    start, end = BASE+0xB05580, stop
                else:
                    u.mem_write(partial+0x58, struct.pack('<Q',0x100))
                    u.mem_write(partial+buffer_offset, stage_results[0]['raw'])
                    u.reg_write(x.UC_X86_REG_RDI, partial)
                    u.reg_write(x.UC_X86_REG_R13, raw+6360)
                    u.reg_write(x.UC_X86_REG_RBX, 6)
                    u.reg_write(x.UC_X86_REG_R12D, 0xFFFFFFFF)
                    u.reg_write(x.UC_X86_REG_RBP, rsp+0x100)
                    u.reg_write(x.UC_X86_REG_XMM6, 0)
                    state['allowed_reads']=[(partial+0x58,partial+0x60),(partial+buffer_offset,partial+buffer_offset+16)]
                    start, end = BASE+0xE3650, BASE+0xE3A48
                state['output']=partial+buffer_offset
                u.emu_start(start,end,count=300)
                need(u.reg_read(x.UC_X86_REG_RIP)==end and not state['refused'], 'Original stage needs an undeclared input: '+repr(state['refused']))
                written_output=[i for w in state['output_writes'] for i in range(w['offset'],w['offset']+w['bytes'])]
                need(written_output==list(range(16)), 'Unexpected output writes: '+repr(state['output_writes']))
                actual=bytes(u.mem_read(state['output'],16))
                need(actual==struct.pack('<4f',*[signed]*4), f'Signed state/float4 preservation mismatch: {stage} {signed} {actual.hex()}')
                if stage=='getter': need(u.reg_read(x.UC_X86_REG_AL)==0, 'Getter AL is not zero')
                if stage in traces: need(traces[stage]==state['trace'], 'Path changed across byte values/poisons')
                else: traces[stage]=state['trace'][:]
                image_reads.update(state['image_reads']); source_reads.update(state['source_reads'])
                stage_results.append(dict(raw=actual, instructions=len(state['trace'])))
            admitted=group['lower']<=signed<group['upper_exclusive']
            terminated=term['lower']<=signed<term['upper_exclusive']
            need(admitted==(signed==1) and terminated==(signed>=2), 'Unexpected signed-byte gate')
            results.append(dict(poison=f'{poison:02X}', raw_byte=f'{value:02X}', signed_value=signed,
                output_raw16_hex=stage_results[-1]['raw'].hex(), getter_instructions=stage_results[0]['instructions'],
                row_instructions=stage_results[1]['instructions'], group6_range_admits=admitted,
                group6_termination_predicate=terminated))
    trace_refs=[]
    for stage,t in traces.items():
        p=out/(stage+'_original_trace.json'); p.write_text(json.dumps(t,indent=2)+'\n',encoding='utf8'); trace_refs.append(ref(p))
    report=dict(status='PASS_current_signed_state_getter_and_source_parameter6_numeric_gate',tool=ref(__file__),
        source_snapshot=ref(out/'probe-source.py'), inputs={p:dict(bytes=len(b),sha256=PINS[p]) for p,b in blobs.items()},
        source=dict(skill='Thunderclap',character_class='titan',element='arc',version='245048.26.10.05.2202.v500_live.main',
            owner_component='80C329CE/2E05', getter='2E05:5/B05580', source_parameter_component='80C3D7E8/95B1',
            parameter_index=6, parameter_key='8B399753', parameter_row_offset=row, parameter_raw112_hex=source[row:row+112].hex(),
            query_index=3, actual_wrapper_connection=query, actual_getter_configuration=getter),
        original_initializers=dict(actual_pointer_selected_closed_leaves=initializer_runs,whole_CRT_executed=False,original_image_global_values_manually_replaced=False,
            failed_preinitialization_runs=[ref(_project_path(ROOT/f'build/current-thunderclap-state-query-20261011/run{i}/rejected_run.json')) for i in (1,2,3)]),
        original_execution=dict(signed_byte_cases=256, stack_poisons=['A5','5A'], getter_runs=512, parameter_row_runs=512,
            getter_entry='B05580', parameter_entry='E3650', parameter_stop_before='E3A48',
            component_read_allowlist=[dict(offset=0x6F0,bytes=1)], partial_query_read_allowlist=[dict(offset=0x58,bytes=8),dict(offset=buffer_offset,bytes=16)],
            partial_query_relative58=0x100, partial_query_index=6, native_callee_stubs=[], instruction_traces=trace_refs,
            static_preconditions='R12D=-1 and XMM6=0 from original E362F/E364D; RBX is the explicit parameter index6, R13 is unchanged source definition6360. Resource resolution/iterator before E3650 are not executed.',
            source_reads=[dict(offset=a,bytes=z) for a,z in sorted(source_reads)],
            image_reads=[dict(rva=f'{a:08X}',bytes=z,raw_hex=bytes(u.mem_read(BASE+a,z)).hex(),initial_image_raw_hex=n.image[a:a+z].hex()) for a,z in sorted(image_reads)],
            results=results),
        buffer_join=dict(external_input='Actual configured input6 selects A598→2E05:5/B05580; leaf writes signed-byte float4 even though AL=0.',
            external_writer='E3117/E311A/E3126 forwards same output address this+68+relative(this+58)+index*16. AL0 branches to dirty-bit clear at E3164, not output clearing.',
            parameter6='Actual row has no expression/constant/input arrays, dirtyFFFF and no blend. Original E3650..E3A48 preserves all256 signed-byte float4 values in the same buffer.',
            query_reader=control['native_range_contract']['original_value_formula'],
            scope='Source-bound static joins plus original exact fixtures; no actual actor/resource pool/postload/update scheduling.'),
        numeric_gate=group,
        action_hierarchy=dict(work6_parent=5,group5_parent=0,group6_parent=0,
            group6_children=group['children'],work6_is_group6_child=False,
            warning='This proves the numeric gate of group6 only. Work6 is in sibling group5; this evidence does not establish that group6 termination stops the primary clip or the entire skill.'),
        asserted_instructions=sites,asm_artifacts=asm,
        confirmed=dict(original_signed_byte_getter=True,original_source_parameter6_no_expression_preservation=True,
            same_index_buffer_join_static=True, group6_admission_only_signed1=True,group6_termination_signed2_and_above=True,
            actual_active_state_observed=False,original_state2_writer_executed=False,keyboard_release_semantics=False,
            release_or_damage_or_energy_time=False,primary_work6_shutdown=False,whole_skill_or_actor_executed=False,
            first_person_or_third_person=False,MOD_changed=False,in_game_verified=False))
    dest=out/'thunderclap_state_query_contract.json'
    dest.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=ref(dest),getter_runs=512,parameter_row_runs=512,admitted_state=1,actual_skill=False)))


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    run(parser.parse_args().out.resolve())
