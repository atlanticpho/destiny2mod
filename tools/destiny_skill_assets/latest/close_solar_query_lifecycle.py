"""Retain the original owned flare query lifecycle without running any effect.

Only source bytes, function bodies, PE headers and authored Java text are read.
No Java, shader, source formula, native callback or VM is executed.
"""
import argparse
import json
import struct
from pathlib import Path

from close_solar_grenade_work_clocks import CurrentNativeIndex, BASE, ROOT, pin
from solar_native_rip_candidates import candidates
from close_solar_grenade_scene_inputs import static_field_uses


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    args = p.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh static-source receipt required')
    args.out.mkdir(parents=True)
    n = CurrentNativeIndex()
    functions = []
    for rva in (0x20f1b0, 0x1ed650, 0x1fea80, 0x1fd690, 0x1ff8c0,
                0x1f09e0, 0xb1f8a0, 0x18d3510, 0x18d3f70,
                0x18d51d0, 0x18d5240, 0x18eff60, 0x18efba0,
                0x294280, 0x294000, 0x13e59d0, 0x298dc0,
                0x297970, 0xb9ace0, 0xb9adf0):
        dest = args.out / f'{rva:08X}.asm'
        n.dump(rva, dest)
        functions.append(pin(dest))
    leaves = []
    for start, end in ((0x18d51b0, 0x18d51c5), (0x18d5220, 0x18d5233)):
        code = list(n.md.disasm(n.image[start:end], BASE + start))
        assert code[-1].mnemonic == 'jmp'
        assert code[-1].address + code[-1].size == BASE + end
        dest = args.out / f'{start:08X}_bounded_tail.asm'
        dest.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in code)+'\n')
        leaves.append(pin(dest))
    checks = []
    for rva, expected in {
        0x20f258: 'mov dword ptr [rsp + 0x38], 0x100',
        0x20f271: 'mov qword ptr [rsp + 0x20], 8',
        0x20f292: 'mov r8d, 0x1000',
        0x20f2e1: 'cmp r15d, 2',
        0x1ed7b5: 'cmp al, 0xff',
        0x1ed7dc: 'cmp al, 3',
        0x1ed80a: 'call 0x1418d3f70',
        0x1ed81f: 'or cl, 2',
        0x1ed836: 'and dl, 0xfe',
        0x1ed844: 'test dl, 8',
        0x1ed8b0: 'and byte ptr [rbx + 4], 0xfe',
        0x1febc7: 'cmp byte ptr [rcx + rax + 6], 4',
        0x1febd1: 'call 0x140294000',
        0x1fee21: 'call 0x1401ff8c0',
        0x1fee3b: 'call 0x1401fd690',
        0x1fd77f: 'mov qword ptr [rax], rcx',
        0x1fd7ab: 'or byte ptr [rax + 4], 8',
        0x1fd7d9: 'mov byte ptr [rax + 6], 0',
        0x1fd7e8: 'or dl, bpl',
        0x1fd7eb: 'mov byte ptr [rax + 7], 0',
        0x1ff93e: 'test byte ptr [r8 + 4], 2',
        0x18f012c: 'call 0x1418d51d0',
        0x18f0134: 'mov dword ptr [rsp + 0x20], 0x30',
        0x18f0157: 'call 0x1418d5240',
        0x18efdd7: 'call 0x1418d51b0',
        0x18eff17: 'call 0x1418d5220',
        0xb1f8ae: 'mov edx, 1',
        0xb1f8b8: 'mov eax, 2',
        0xb1f8d0: 'mov dword ptr [rbx + 0x4a248], edx',
        0xb9ae95: 'mov word ptr [rdx + rcx], r10w',
        0xb9af0d: 'mov word ptr [r8 + rcx], dx',
        0x13e5a02: 'mov word ptr [r10 + 0x1e], ax',
        0x29413c: 'mov word ptr [r9 + 0x1e], si',
    }.items():
        ins = next(n.md.disasm(n.image[rva:rva+15], BASE+rva, count=1))
        actual = ins.mnemonic+' '+ins.op_str
        assert actual == expected, (hex(rva), actual, expected)
        checks.append(dict(rva=f'{rva:08X}', instruction=actual, bytes=ins.bytes.hex()))
    exe = Path('E:/SteamLibrary/steamapps/common/Destiny 2/destiny2.exe')
    raw = exe.read_bytes()
    pe = struct.unpack_from('<I', raw, 0x3c)[0]
    section_at = pe+24+struct.unpack_from('<H', raw, pe+20)[0]
    cold_sections = []
    for pos in range(section_at, section_at+40*struct.unpack_from('<H',raw,pe+6)[0],40):
        vs,va,rs,ro = struct.unpack_from('<4I', raw, pos+8)
        if va <= 0x3a89ffc and 0x3a8a000 <= va+vs:
            assert va+rs <= 0x3a89ffc
            cold_sections.append(dict(name=raw[pos:pos+8].rstrip(b'\0').decode(),
                virtual_address=va,virtual_size=vs,raw_size=rs,raw_offset=ro,
                exact_header=raw[pos:pos+40].hex()))
    assert len(cold_sections) == 1
    report = dict(schema=1,skill=2216698406,source_only=True,
        tool=pin(__file__),image=pin(n.path),executable=pin(exe),
        functions=functions,bounded_tail_functions=leaves,exact_instructions=checks,
        current_ring_global='03A89FFC',cold_ring_zero_PE_header=cold_sections,
        ring_global_references=candidates(n,0x3a89ffc),
        scene_ring_count_field_uses=static_field_uses(n,0x4a248),
        initialized_scene_ring_count='B1F8A0:max(1,min(2,498FB0()))',
        ring_advance='1FEA80:(old+1)%scene4A248, before query polling. Original guard changes positive values>2 to2; negative/zero are not repaired by this consumer.',
        dimensions=dict(query_pool=2,queries_per_ring=256,effect_slots_per_ring=1024,
            GPU_object='20F1B0 constructs256 persistent16-byte GPU pairs per ring via18D3510',
            payload='8-byte record:uint samples,byte flags,cooldown,idleAge,pendingAge',
            request_bits='256, cleared by1ED650 every selected ring update',
            mapping='1024 int32 initializedFFFFFFFF; separate1024 allocation bits per ring',
            expected_samples='1024 unsigned32 per ring, explicitly zeroed1EFCF0'),
        allocator=dict(initialization='B9ACE0 ->B9ADF0 links0..255 in ascending order, terminatorFFFF',
            allocate='294280 ->13E59D0 removes free head, flags allocated, then1FD690 clears8-byte payload',
            release='294000 clears allocated bitmap and pushes the released index onto free head',
            iteration='1ED650 ascending allocated query index;1FEA80 cleanup ascending effect index',
            exhaustion='No substitute slot.1FD690 still computes/writes expected area when allocation returnsFFFFFFFF'),
        update_order=['advance ring','clear requested bits','poll allocated records in ascending order',
            'cleanup source mappings whose idleAge>4','for each visible type24:1FF8C0 then1FD690',
            'query draw only requested bit','normal element draw with retained GPU predicate'],
        poll=dict(idle_age='saturating+1 at255',pending_age='saturating+1;unready request clears flag1 after>3',
            cooldown='decrement nonzero byte before polling',ready='store low32 actual GPU sample count,set2,set4 iff samples0,clear1',
            owned_flags='1FD7AB always sets8 on owned allocations, therefore original adaptive shared-LCG cooldown branch is excluded',
            retained_result='flag2 and sample count are not cleared by submitting a later query',
            idle_cleanup='release mapping atage>4;do not erase expected-sample history'),
        request=dict(visit='reset idleAge even when pending/cooldown blocks new request',
            admission='cooldown0 && !(flags&1):set1,zero pendingAge,set requested bit',
            receipt_order='Visibility reads previous expected samples before current request overwrites them'),
        GPU=dict(create='18D3510 creates source querykind1 and predicatekind5',
            poll='18D3F70 uses GetData8 bytes,flags0;success only HRESULT0,reads low32',
            begin='18D51D0 Begin sample then nonnull predicate',
            end='18D5240 End nonnull predicate then sample',
            flare='18D51B0 SetPredication(predicate,false),18D5220 clears it'),
        Java=pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarOcclusionQueries.java'),
        visibility_Java=pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork39Visibility.java'),
        GPU_backend_Java=pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarOcclusionGl.java'),
        API_sources=[
            'https://learn.microsoft.com/en-us/windows/win32/api/d3d11/nf-d3d11-id3d11devicecontext-setpredication',
            'https://registry.khronos.org/OpenGL/specs/gl/glspec31.pdf',
            'https://wikis.khronos.org/opengl/Query_Object'],
        GL_mapping='Same draw scope:one SAMPLES_PASSED object supplies64-bit samples and GPU nonzero predicate;QUERY_WAIT preserves original false-predicate discard,64-bit getter then low32 preserves source truncation. Mapping is authored, not executed or runtime-verified.',
        remaining=['Bind authored GPU query backend in complete renderer ordering',
                   'Owned query camera projection inputs and global whole-skill source closure'],
        formulas_executed=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,
        registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
    dest=args.out/'report.json'
    dest.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(pin(dest)))


if __name__ == '__main__':
    main()
