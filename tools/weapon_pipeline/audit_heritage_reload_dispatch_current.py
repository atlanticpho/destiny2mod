"""Read-only Heritage animation dispatch and independent native phase rates.

This audit adds the actual action callers to the separate reload-owner audit.
It does not map generated callback rows by arithmetic, emulate protected game
entries, change resources, or install a reload contract. Only two small native
math leaves are executed, with their inputs taken from the original clips.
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

from capstone import x86 as cx
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
from unicorn.x86_const import UC_X86_REG_RCX, UC_X86_REG_RSP, UC_X86_REG_XMM0, UC_X86_REG_XMM1

from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_named_fields import decode_interface_accessor


SOURCE = _project_path(Path('E:/A1/weapons/workbench/4248569242/runs/latest_20261006_4248569242'))
SCRATCH = _project_path(Path('build/heritage-segmented-20261008/current-dispatch'))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def f32(value):
    return struct.unpack('<f', struct.pack('<f', value))[0]


def leaf_math(native, clip, gameplay_duration):
    """Execute original D78E20 / B37A0 bytes; no hooked game functions."""
    uc = Uc(UC_ARCH_X86, UC_MODE_64)
    mapped = set()

    def page(rva):
        start = rva & ~0xfff
        if start not in mapped:
            uc.mem_map(BASE + start, 0x1000)
            uc.mem_write(BASE + start, native.image[start:start+0x1000])
            mapped.add(start)

    for rva in (0xd78e20, 0xb37a0, 0x21ffbcc):
        page(rva)
    obj, stack, stop = 0x100000, 0x200000, 0x300000
    for address in (obj, stack, stop):
        uc.mem_map(address, 0x1000)
    uc.mem_write(obj, clip[:0x200])
    uc.mem_write(stack+0x800, struct.pack('<Q', stop))
    uc.reg_write(UC_X86_REG_RCX, obj)
    uc.reg_write(UC_X86_REG_RSP, stack+0x800)
    uc.emu_start(BASE+0xd78e20, stop, count=20)
    source_duration = struct.unpack('<f', struct.pack('<I', uc.reg_read(UC_X86_REG_XMM0) & 0xffffffff))[0]
    uc.mem_write(obj+0x20, struct.pack('<f', source_duration))
    uc.mem_write(stack+0x800, struct.pack('<Q', stop))
    uc.reg_write(UC_X86_REG_RCX, obj)
    uc.reg_write(UC_X86_REG_RSP, stack+0x800)
    uc.reg_write(UC_X86_REG_XMM1, struct.unpack('<I', struct.pack('<f', gameplay_duration))[0])
    uc.emu_start(BASE+0xb37a0, stop, count=20)
    rate = struct.unpack('<f', uc.mem_read(obj+0x1c, 4))[0]
    frames = struct.unpack_from('<h', clip, 0x140)[0]
    assert source_duration == f32(f32(frames-1)*f32(1/30))
    assert rate == f32(source_duration/f32(gameplay_duration))
    return dict(frame_count=frames, source_duration_native_f32=source_duration,
                gameplay_duration_input_f32=f32(gameplay_duration), playback_rate_native_f32=rate,
                execution='Original current-image math leaves, no hooks or host service substitutions')


def audit(source=SOURCE, scratch=SCRATCH):
    native = CurrentNativeIndex()
    scratch.mkdir(parents=True, exist_ok=True)
    instructions = []

    def require(rva, mnemonic, operands):
        ins = next(native.md.disasm(native.image[rva:rva+15], BASE+rva))
        assert (ins.mnemonic, ins.op_str) == (mnemonic, operands), (hex(rva), ins.mnemonic, ins.op_str)
        instructions.append(dict(rva=f'{rva:08X}', instruction=mnemonic+' '+operands,
                                 bytes=native.image[rva:rva+ins.size].hex()))
        return ins

    # These are separate actual action-hash reads; no mode-name inference.
    action_reads = []
    for rva, expected in ((0x17d1b1e,0x12cfa0e5),(0x17d1c32,0x12cfa0e5),
                          (0x17d1cde,0x6c41757c),(0x17d1df8,0x6c41757c)):
        ins = next(native.md.disasm(native.image[rva:rva+15], BASE+rva))
        assert ins.mnemonic == 'mov' and ins.operands[1].type == cx.X86_OP_MEM
        assert ins.operands[1].mem.base == cx.X86_REG_RIP
        target = ins.address+ins.size+ins.operands[1].mem.disp-BASE
        assert struct.unpack_from('<I', native.image, target)[0] == expected
        action_reads.append(dict(instruction_rva=f'{rva:08X}', target_rva=f'{target:08X}',
                                 original_action_hash=f'{expected:08X}', bytes=native.image[rva:rva+ins.size].hex()))

    for check in (
        (0x17d1afc,'mov','byte ptr [rdx + 0x3c], 2'),
        (0x17d1b28,'call','0x1417d15d0'),
        (0x17d1b40,'movss','xmm6, dword ptr [rdi + 0x78]'),
        (0x17d1bef,'call','0x1402333b0'),
        (0x17d1c14,'call','0x1400b37a0'),
        (0x17d1c4a,'call','0x1417d16f0'),
        (0x17d1c5f,'mov','qword ptr [rdi + 0x40], rcx'),
        (0x17d1cbc,'mov','byte ptr [rdx + 0x3c], 3'),
        (0x17d1ce8,'call','0x1417d15d0'),
        (0x17d1d0c,'xorps','xmm2, xmm2'),
        (0x17d1d85,'xor','r9d, r9d'),
        (0x17d1db5,'call','0x1402340f0'),
        (0x17d1dda,'call','0x1400b37a0'),
        (0x17d1e10,'call','0x1417d16f0'),
        (0x17d1e25,'mov','qword ptr [rdi + 0x40], rcx'),
        (0x2333b3,'mov','rdx, qword ptr [rax + 0x18]'),
        (0x2333c0,'add','rax, 0xd8'),
        (0x2340f3,'mov','rdx, qword ptr [rax + 0x18]'),
        (0x234100,'add','rax, 0xf0'),
        (0x6d2c00,'add','rax, 0x270'),
        (0x233540,'add','rax, 0x2d0'),
        (0x29bcb0,'mov','al, 1'),
        (0x29bc50,'xor','al, al'),
        (0x17d15fa,'call','0x1400b3420'),
        (0x17d1831,'call','0x14060f420'),
        (0x17d1841,'call','0x14060f440'),
        (0x17d1860,'call','0x140dbf7e0'),
        (0x17cded3,'call','0x1406f9af0'),
        (0x17ce039,'call','0x1417d1ad0'),
        (0x17d120b,'mov','rax, qword ptr [rsi + 0x40]'),
        (0x17d121a,'sub','rax, rbx'),
        (0x17d121d,'mov','qword ptr [rsi + 0x40], rax'),
        (0x17d1221,'sub','ecx, 2'),
        (0x17d1224,'je','0x1417d148d'),
        (0x17d149a,'cmp','qword ptr [rsi + 0x40], rcx'),
        (0x17d14a5,'call','0x1417d1c90'),
        (0xb37a0,'movss','xmm2, dword ptr [rcx + 0x20]'),
        (0xb37a8,'divss','xmm2, xmm1'),
        (0xb37ac,'maxss','xmm2, xmm0'),
        (0xb37b0,'movss','dword ptr [rcx + 0x1c], xmm2'),
        (0xd78e20,'movsx','eax, word ptr [rcx + 0x140]'),
        (0xd78e27,'dec','eax'),
        (0xd78e2d,'cvtdq2ps','xmm0, xmm0'),
        (0xb27a8,'movss','xmm0, dword ptr [rsp + 0x30]'),
        (0xb27c0,'movss','dword ptr [rbx + 0x20], xmm0'),
        (0x3da08c,'call','0x140d78e20'),
    ):
        require(*check)
    assert struct.unpack_from('<f', native.image, 0x21ffbcc)[0] == f32(1/30)

    source_files = {}
    weapon_path = source/'source/raw/80CEB645.bin'
    weapon_raw = weapon_path.read_bytes()
    source_files['80CEB645'] = dict(path=str(weapon_path),size=len(weapon_raw),sha256=sha(weapon_raw))
    intro_duration = struct.unpack_from('<f',weapon_raw,0x6d78)[0]
    assert intro_duration == 0.5333333611488342
    prior_path = _project_path(Path('docs/evidence/heritage-current-native-reload-consumer-20261008.json'))
    prior_bytes = prior_path.read_bytes()
    prior = json.loads(prior_bytes)
    assert prior['current_image']['sha256'] == native.sha256
    assert prior['source_files']['80CEB645']['sha256'] == sha(weapon_raw)
    loop_math_input = prior['translation']['seconds']['empty']
    assert loop_math_input == 0.7214999794960022
    clips = {}
    for tag, expected_frames, duration in (('80A8A3E8',16,intro_duration),
                                           ('80A8A3BF',28,loop_math_input)):
        path = source/'source/player_motion/raw'/(tag+'.bin')
        blob = path.read_bytes()
        assert struct.unpack_from('<h',blob,0x140)[0] == expected_frames
        source_files[tag] = dict(path=str(path), size=len(blob), sha256=sha(blob))
        clips[tag] = leaf_math(native, blob, duration)
        clips[tag]['gameplay_input_caveat'] = ('Original raw mode1 field' if tag=='80A8A3E8' else
            'Original translation output used only as math test input; its mode2 property bridge is a separate audit')
    getter_path = _project_path(Path('build/heritage-segmented-20261008/current-consumer/target/raw/80CEB644.bin'))
    getter = getter_path.read_bytes()
    source_files['80CEB644'] = dict(path=str(getter_path), size=len(getter), sha256=sha(getter))
    accessor = decode_interface_accessor(getter)
    relative = struct.unpack_from('<q',getter,0x18)[0]
    assert relative == 0x18
    declaration_rows = []
    for wrapper, offset, ordinal, owner, selector in ((0x2333b0,0xd8,7,'80802A46',4),
            (0x2340f0,0xf0,8,'80802A48',11),(0x6d2bf0,0x270,24,'80802A46',0),
            (0x233530,0x2d0,28,'80802A48',33)):
        row = accessor['entries'][ordinal]
        assert (row['owner_schema'],row['selector']) == (owner,selector)
        assert relative+offset == row['offset']+8
        assert struct.unpack_from('<Q',getter,row['offset']+8)[0] == 0
        declaration_rows.append(dict(wrapper=f'{wrapper:08X}', wrapper_offset=offset,
            original_relative=relative, accessor_row=ordinal, row_offset=row['offset'],
            owner_schema=owner, native_method_selector=selector, candidate_callback_field=row['offset']+8,
            original_field_value=struct.unpack_from('<Q',getter,row['offset']+8)[0],
            cache_writer_verified_in_this_audit=False,
            caveat='Exact original address arithmetic; not by itself a callback-writer proof'))

    identity = native.type_identity(0x80802c1e)
    assert len(identity) == 1
    registry = registrations(native,0xfa4421,0xfa6168)
    weapon = next(row for row in registry if row['descriptor']==identity[0]['descriptor'])
    assert int(weapon['methods'][22]['callback'],16)-BASE == 0x6f9af0
    reload_identities = {f'{cid:08X}':native.type_identity(cid) for cid in (0x80802a46,0x80802a48)}
    reload_registry = registrations(native,0x93f78c,0x9414d3)
    reload_callbacks = {}
    for cid, selector, expected in (('80802A46',0,0x29bcb0),('80802A48',33,0x29bc50)):
        entry = next(row for row in reload_registry if row['descriptor']==reload_identities[cid][0]['descriptor'])
        method = entry['methods'][selector]
        assert int(method['callback'],16)-BASE == expected
        reload_callbacks[cid+'/'+str(selector)] = method
    functions = {}
    for rva in (0x17d1ad0,0x17d1c90,0x17d15d0,0x17d16f0,0x17cdd50,0x17d11e0,
                0xb26c0,0xb3420,0x3d9f20):
        entry = native.entry(rva)
        parts = native.groups[native.owners[entry[0]]]
        functions[f'{rva:08X}'] = [dict(start=f'{a:08X}',end=f'{b:08X}',sha256=sha(native.image[a:b]))
                                  for a,b,_ in parts]
        native.dump(rva,scratch/(f'{rva:08X}-verified.asm'))
    for rva, end in ((0x2333b0,0x2333cf),(0x2340f0,0x23410f),(0x6f9af0,0x6f9b1d),
            (0x6d2bf0,0x6d2c1e),(0x233530,0x23354f),(0x29bcb0,0x29bcb3),
            (0x29bc50,0x29bc53),(0xb37a0,0xb37b6),(0xd78e20,0xd78e39)):
        functions[f'{rva:08X}'] = [dict(start=f'{rva:08X}',end=f'{end:08X}',sha256=sha(native.image[rva:end]),
                                      range_kind='bounded leaf bytes, not unwind function')]

    return dict(schema=1, scope='Source-only actual Heritage action dispatch and native per-stage animation rates',
        inventory_hash=4248569242, current_image=dict(path=str(native.path),sha256=native.sha256,
            caveat='Partial offline metadata bootstrap; protected entries and full live resource initialization are not emulated'),
        source_files=source_files, verified_instructions=instructions, action_hash_reads=action_reads,
        prior_owner_audit=dict(path=str(prior_path),sha256=sha(prior_bytes),
            role='Separate original owner/translation/consumer provenance, not rerun by this dispatch audit'),
        current_identities={'80802C1E':identity,**reload_identities}, reload_interface_method=weapon['methods'][22],
        current_reload_constant_callbacks=reload_callbacks,
        current_function_parts=functions, native_math_leaf_execution=clips, generated_rows=declaration_rows,
        action_dispatch=dict(intro=dict(function='17D1AD0',actor_state=2,action='12CFA0E5',clip='80A8A3E8',
                duration_wrapper='2333B0',duration_callback_offset=0xd8),
            loop=dict(function='17D1C90',actor_state=3,action='6C41757C',clip='80A8A3BF',
                duration_wrapper='2340F0',duration_callback_offset=0xf0,elapsed_fraction=0,special_flag=False),
            original_clip_resolver='17D15D0 -> B3420 -> B26C0 -> 3D9F20 -> D78E20',
            animation_play='17D16F0 sets duration with60F420, elapsed with60F440, plays same action viaDBF7E0',
            actor_clock='The same callback duration is converted by10D22E0 and stored atactor+40',
            intro_to_loop='17D11E0 visible body state2: countdown zero ->17D1C90',
            continuous_predicate='6D2BF0 +270 row24 ->2A46/0 ->29BCB0 true, conditional on separate postload writer proof',
            early_loop_exit='233530 +2D0 row28 ->2A48/33 ->29BC50 false, conditional on separate postload writer proof',
            protected_boundaries=['17CDD50 entry -> protected VM; visible body actual calls verified',
                                  '17D11E0 entry -> protected VM; visible body state transition verified']),
        independent_phase_contract=dict(
            intro='Immutable definition+140; fallback source clip only when zero; no extra duration multiplier in actual action caller',
            loop='Current ammo selects encoded runtime property+150(empty)/+118(nonempty); fallback source clip only when zero',
            native_clip_duration='(signed i16 raw clip frame count at+140 - 1) * f32(1/30)',
            native_playback_rate='max(0, resolved source clip duration / this phase gameplay duration)',
            feed='Ordinary elapsed0, specialfalse: loop activation time + content fraction1C0 * evaluated loop duration',
            perk_scope='Loop property is dynamic. No separate blanket reload multiplier is applied by these action callers; individual perk property writers are not recovered here',
            unsafe_inference='Do not apply one MC reload scale to both native intro and loop; do not label MC perk modifiers as recovered native formulas'),
        unresolved_in_this_audit=['Actual generated9B25 row callback postload writer (root owns shared proof)',
            'Translation output to runtime property cache invocation (root owns shared proof)',
            'Individual perk numeric property writers', 'Protected final ammo setter store'],
        runtime_changed=False, runtime_installed=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source',type=Path,default=SOURCE)
    parser.add_argument('--scratch',type=Path,default=SCRATCH)
    parser.add_argument('--output',type=Path,default=_project_path(Path('docs/evidence/heritage-current-native-reload-dispatch-20261008.json')))
    args = parser.parse_args()
    result = audit(args.source,args.scratch)
    result['audit_tool'] = dict(path=str(_project_path(Path(__file__))),sha256=sha(_project_path(Path(__file__)).read_bytes()))
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(result,indent=2,ensure_ascii=False,allow_nan=False)+'\n',encoding='utf8')
    print(json.dumps(dict(output=str(args.output),verified_instructions=len(result['verified_instructions']),
        native_math_cases=len(result['native_math_leaf_execution']),runtime_changed=False),ensure_ascii=False))
