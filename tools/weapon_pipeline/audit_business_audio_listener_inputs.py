"""Bounded current-code proof of the two remaining Business audio producers.

Executes original listener selection, actor-parent resolution, RTPC publication
and team-relation arithmetic. Listener/actor records and the relation matrix
are explicit fixtures; this does not run the original actor or audio engine.
"""
import argparse
import struct
from pathlib import Path
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex, BASE
from check_bow_current_object_vm import ObjectOracle
from source_object_channels import load
from source_motion import write, sha


def run(root, out):
    out = Path(out); out.mkdir(parents=True, exist_ok=True)
    index = CurrentNativeIndex(); oracle = ObjectOracle(index); u = oracle.u
    h = oracle.heap; stack = oracle.stack + 0xf008
    listener, position, result, runtime, frame, matrix = [h+n for n in (0, 0x3000, 0x3100, 0x4000, 0x5000, 0x7000)]
    verified = []
    def require(rva, mnemonic, operands):
        ins = next(index.md.disasm(index.image[rva:rva+15], BASE+rva))
        assert (ins.mnemonic, ins.op_str) == (mnemonic, operands), (hex(rva), ins.mnemonic, ins.op_str)
        verified.append(dict(rva=f'{rva:08X}', instruction=mnemonic+' '+operands,
                             bytes=index.image[rva:rva+ins.size].hex()))
    for row in [
        (0x643340, 'mov', 'eax, dword ptr [rcx + 0xc]'),
        (0x643345, 'mov', 'eax, dword ptr [rcx + 0x3c]'),
        (0xa89836, 'mov', 'edi, dword ptr [rax]'),
        (0xa8991a, 'mov', 'eax, dword ptr [rcx + rsi + 0x100]'),
        (0xa89926, 'cmp', 'eax, edi'),
        (0xa899f2, 'mov', 'byte ptr [r13], 1'),
        (0xa89a06, 'mov', 'byte ptr [r13], 0'),
        (0xa8dc8e, 'movzx', 'ecx, byte ptr [r12 + 0x48c]'),
        (0xa8e23d, 'movsx', 'rax, byte ptr [rbp + 0x3e8]'),
        (0xa8e24d, 'mov', 'ecx, dword ptr [rip + 0x1ee3c85]'),
        (0xa8e266, 'movss', 'xmm2, dword ptr [rax + rcx*4]'),
        (0xa8e26d, 'call', '0x14045a7a0'),
        (0x1814c7c, 'call', '0x14055aee0'),
        (0x1814c8f, 'call', '0x140848090'),
        (0x1814cb8, 'call', '0x140cd0f70'),
        (0x1814cc5, 'call', '0x141650210'),
    ]: require(*row)
    assert struct.unpack_from('<I', index.image, 0x2971ed8)[0] == 0x39fd3b24
    assert struct.unpack_from('<2f', index.image, 0x22744b8) == (1., 0.)
    graph = next(g for g in load(root) if 'D6FA8024' in g['channels'])
    binding = [r for r in graph['namespace_tables']['parent']
               if r['hash'] == 'E729F6E8' and r['target_hash'] == 'D6FA8024']
    assert len(binding) == 1
    assert graph['channels']['E729F6E8']['inputs'] == ['D6FA8024']
    assert graph['channels']['E729F6E8']['bytecode'] == '4a004c00'
    publications = []
    def ret():
        rsp = u.reg_read(x.UC_X86_REG_RSP)
        target = struct.unpack('<Q', u.mem_read(rsp, 8))[0]
        u.reg_write(x.UC_X86_REG_RSP, rsp+8); u.reg_write(x.UC_X86_REG_RIP, target)
    def hooks(machine, address, size, data):
        if address == BASE+0x45a7a0:
            key = struct.unpack('<I', u.mem_read(u.reg_read(x.UC_X86_REG_RDX), 4))[0]
            value = struct.unpack('<f', u.reg_read(x.UC_X86_REG_XMM2).to_bytes(16, 'little')[:4])[0]
            publications.append(dict(parameter=f'{key:08X}', value=value)); ret()
        elif address == BASE+0x164ec70:
            u.reg_write(x.UC_X86_REG_RAX, matrix); ret()
    u.hook_add(uc.UC_HOOK_CODE, hooks)
    def registers(rows):
        for reg, value in rows: u.reg_write(reg, value)
    def call(rva, rows):
        u.mem_write(stack, struct.pack('<Q', oracle.stop))
        registers([(x.UC_X86_REG_RSP, stack)]+rows)
        u.emu_start(BASE+rva, oracle.stop, count=1000)
        assert u.reg_read(x.UC_X86_REG_RIP) == oracle.stop
    # Original parent walk: source audio object resolves the root actor, not
    # merely the particular weapon entity used to instantiate the sound.
    parent_cases = []
    table = h+0x8000; source = h+0x9000
    u.mem_write(BASE+0x27ec780, struct.pack('<I', 0x40))
    u.mem_write(BASE+0x27ec778, struct.pack('<Q', table))
    for first, links in [(31, []), (31, [7]), (31, [7, 11])]:
        u.mem_write(source+0xc, struct.pack('<i', first))
        u.mem_write(source+0x3c, struct.pack('<i', links[0] if links else -1))
        for i, ident in enumerate(links):
            u.mem_write(table+ident*0x40+0x3c, struct.pack('<i', links[i+1] if i+1<len(links) else -1))
        call(0x643340, [(x.UC_X86_REG_RCX, source), (x.UC_X86_REG_RDX, result)])
        actor = struct.unpack('<i', u.mem_read(result, 4))[0]
        assert actor == (links[-1] if links else first)
        parent_cases.append(dict(initial_actor=first, parent_chain=links, resolved_actor=actor))
    listener_cases = []
    for actor, listener_actor in [(7, 7), (7, 9), (-1, 9), (7, -1)]:
        u.mem_write(listener, bytes(0x1800)); u.mem_write(result, bytes(32))
        u.mem_write(listener+0x100, struct.pack('<i', listener_actor))
        u.mem_write(listener+0x16a0, struct.pack('<i', 1))
        u.mem_write(listener+0x16a4, bytes([0]))
        u.mem_write(listener+0x1640, struct.pack('<4f', 2, 0, 0, 0))
        u.mem_write(position, struct.pack('<4f', 5, 0, 0, 0))
        registers([(x.UC_X86_REG_RSP, stack), (x.UC_X86_REG_RSI, listener),
                   (x.UC_X86_REG_R14, position), (x.UC_X86_REG_R15, result),
                   (x.UC_X86_REG_R12, result+8), (x.UC_X86_REG_R13, result+16),
                   (x.UC_X86_REG_RDI, actor & 0xffffffff)])
        u.reg_write(x.UC_X86_REG_XMM4, int.from_bytes(struct.pack('<4f', *([1e30]*4)), 'little'))
        u.emu_start(BASE+0xa898e3, BASE+0xa89a0f, count=1000)
        success = u.reg_read(x.UC_X86_REG_RAX) & 255
        flag = u.mem_read(result+16, 1)[0]
        expected = int(actor != listener_actor or actor == -1)
        assert success == 1 and flag == expected, (actor, listener_actor, success, flag)
        distance = struct.unpack('<f', u.mem_read(result+8, 4))[0]
        assert distance == (3. if expected else 0.)
        listener_cases.append(dict(actor=actor, listener_actor=listener_actor,
                                   remote=flag, distance=distance, rtpc39=1.-flag))
    publish_cases = []
    for previous in [0, 1, 255]:
        for remote in [0, 1]:
            u.mem_write(frame+0x3e8, bytes([remote])); u.mem_write(runtime+0x5c8, bytes([previous]))
            before = len(publications)
            registers([(x.UC_X86_REG_RSP, stack), (x.UC_X86_REG_RBP, frame),
                       (x.UC_X86_REG_RDI, runtime), (x.UC_X86_REG_RBX, 123)])
            u.emu_start(BASE+0xa8e23d, BASE+0xa8e27f, count=100)
            actual = publications[before:]
            assert actual == ([] if previous == remote else [dict(parameter='39FD3B24', value=1.-remote)])
            assert u.mem_read(runtime+0x5c8, 1)[0] == remote
            publish_cases.append(dict(previous=previous, remote=remote, publications=actual))
    relation_cases = []
    for low in [-3, -2, -1, 0, 1, 2, 5, 17, 48]:
        for high in [-3, -2, -1, 0, 1, 2, 5, 17, 48]:
            for allied in [False, True]:
                u.mem_write(matrix, bytes([255 if allied else 0])*0x100)
                call(0x1650210, [(x.UC_X86_REG_RCX, low & 0xffffffff),
                                 (x.UC_X86_REG_RDX, high & 0xffffffff)])
                native = u.reg_read(x.UC_X86_REG_RAX) & 0xffffffff
                expected = 2 if low in (-2, -1) or high in (-2, -1) else 0 if -3 in (low, high) else int(low == high or allied)
                assert native == expected, (low, high, allied, native, expected)
                relation_cases.append(dict(actor_team=low, listener_team=high, matrix_allied=allied, relation=native))
    for rva in [0xa8d520, 0xaabb20, 0xa89420, 0x1814c70, 0x1650210]:
        index.dump(rva, out/f'current-{rva:08X}.asm')
    report = dict(status='passed', schema=1, current_image_sha256=index.sha256,
        original_instructions_unmodified=True, checks=verified,
        parent_cases=parent_cases, listener_cases=listener_cases, publish_cases=publish_cases,
        relation_cases=relation_cases, owned_relation_binding=dict(component=graph['component'],
            component_sha256=graph['sha256'], parent_import=binding[0],
            alias=graph['channels']['E729F6E8']),
        stubs=['1AAE150 security cookie', '45A7A0 audio RTPC sink capture',
               '164EC70 relation matrix accessor returns fixture pointer'],
        controlled_inputs=['Actor/listener records', 'Actor parent table', 'Original relation matrix bits'],
        original_actor_audio_engine_executed=False,
        mc_adapter=dict(rtpc39='owner is current listener ->1, other owner ->0',
            relation='same owner or MC isAlliedTo ->1, other entity ->0, no listener ->2'))
    write(out/'producer-proof.json', report)
    print('BUSINESS_AUDIO_LISTENER_INPUTS passed', len(verified), 'instructions,',
          len(parent_cases), 'parent,', len(listener_cases), 'listener,',
          len(publish_cases), 'publish,', len(relation_cases), 'relation cases')
    return report


if __name__ == '__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args();run(a.root,a.out)
