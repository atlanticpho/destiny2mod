"""Read-only original Heritage translation -> reload property setter audit.

The separate shared accessor postload audit supplies row callback publication.
This audit verifies the real bulk setter call, not an inferred index/ordinal.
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
from source_named_fields import component_type_pair, decode_class, decode_interface_accessor

ROOT = _project_path(Path('E:/A1/weapons/workbench/4248569242/runs/latest_20261006_4248569242'))
SCRATCH = _project_path(Path('build/heritage-segmented-20261008/current-dispatch'))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def audit():
    native = CurrentNativeIndex()
    prior_path = _project_path(Path('docs/evidence/heritage-current-native-reload-consumer-20261008.json'))
    prior_bytes = prior_path.read_bytes()
    prior = json.loads(prior_bytes)
    assert prior['current_image']['sha256'] == native.sha256
    files = {}
    for tag in ('80CEB688', '80CEB638', '80CEB639', '80CEB645'):
        path = _project_path(ROOT/'source/raw'/(tag+'.bin'))
        blob = path.read_bytes()
        assert sha(blob) == prior['source_files'][tag]['sha256']
        files[tag] = dict(path=str(path), sha256=sha(blob), size=len(blob))
    translator = (_project_path(ROOT/'source/raw/80CEB688.bin')).read_bytes()
    pair = component_type_pair(translator, '80CEB688')
    declaration = decode_class((_project_path(ROOT/'source/raw'/f"{pair['instance']}.bin")).read_bytes())
    assert declaration['fields']['translate_stats']['schema'] == '80802AD3'
    assert declaration['fields']['translate_stats']['offset'] == 1
    assert declaration['fields']['weapon_reload_component_slot']['offset'] == 0x1c0
    identity = native.type_identity(0x80802ad3)
    assert len(identity) == 1
    registry = registrations(native, 0x93f78c, 0x9414d3)
    registered = next(r for r in registry if r['descriptor'] == identity[0]['descriptor'])
    assert int(registered['methods'][1]['callback'], 16)-BASE == 0xfd53e0
    reload_identity = native.type_identity(0x80802a48)[0]
    reload_registry = next(r for r in registry if r['descriptor'] == reload_identity['descriptor'])
    assert int(reload_registry['methods'][4]['callback'], 16)-BASE == 0x93f6e0

    checks = []
    def require(rva, mnemonic, operands):
        ins = next(native.md.disasm(native.image[rva:rva+15], BASE+rva))
        assert (ins.mnemonic, ins.op_str) == (mnemonic, operands), (hex(rva), ins.mnemonic, ins.op_str)
        checks.append(dict(rva=f'{rva:08X}', instruction=mnemonic+' '+operands,
                           bytes=native.image[rva:rva+ins.size].hex()))
    for row in (
        (0xfd585c,'call','0x140fd7700'), (0xfd5869,'call','0x140fd6030'),
        (0xfd779f,'lea','rcx, [rip + 0x82695a]'),
        (0xfd7849,'lea','r9, [rip + 0x8268b0]'),
        (0xfd7879,'lea','rcx, [rip + 0x826880]'),
        (0xfd78a1,'call','0x140fd9560'), (0xfd9673,'call','0x140fd9830'),
        (0xfd98f4,'call','rbp'), (0xfd991e,'call','0x1417fdd90'),
        (0xfd993d,'movsx','rax, byte ptr [rdi + 0x14]'),
        (0xfd9a4a,'movss','dword ptr [rbx], xmm6'),
        (0x17fe155,'movsxd','r9, dword ptr [rdx + 4]'),
        (0x17fe159,'add','r9, 0x71'), (0x17fe15d,'lea','r9, [rcx + r9*4]'),
        (0xfd635b,'mov','r10d, dword ptr [rbx + 0x1f8]'),
        (0xfd636c,'mov','r8d, dword ptr [rbx + 0x1f0]'),
        (0xfd63f6,'mov','rdx, qword ptr [rbx + 0x200]'),
        (0xfd640f,'lea','rdx, [rdi + 0x1c4]'), (0xfd641a,'call','0x14029cd00'),
        (0x29cd03,'mov','r8, qword ptr [rax + 0x18]'),
        (0x29cd10,'add','rax, 0x90'),
        (0x93f6f2,'lea','rdi, [rcx + 0xe0]'), (0x93f6f9,'mov','esi, 3'),
        (0x93f700,'movss','xmm1, dword ptr [rbx]'), (0x93f707,'call','0x1402e68d0'),
        (0x93f70c,'add','rdi, 0x38'), (0x93f710,'lea','rbx, [rbx + 4]'),
        (0x2e69d4,'call','0x1402e5eb0'),
        (0x2e5fc8,'movss','dword ptr [rsp + 0x48], xmm1'),
        (0x2e5fd3,'movss','dword ptr [rsp + 0x40], xmm0'),
        (0x2e5fdc,'call','0x1402e6220'),
        (0x2e6057,'addss','xmm0, dword ptr [rsp + 0x40]'),
        (0x2e605d,'mulss','xmm0, dword ptr [rsp + 0x48]'),
        (0x2e6069,'call','0x1402e6b20'),
        (0x2e60e8,'movss','dword ptr [rsi + 4], xmm0'),
        (0x2e62ee,'call','0x140b2b180'), (0x2e62f3,'movsx','ecx, byte ptr [rax]'),
        (0x2e6377,'call','0x140b2ae80'), (0x2e637c,'movss','dword ptr [rbp], xmm0'),
        (0x2e649e,'call','0x140b2ae80'), (0x2e64a3,'movss','dword ptr [rsi], xmm0'),
        (0xb2ae84,'cmp','byte ptr [rcx + 0x44], 0'),
        (0xb2aee0,'movsx','edx, byte ptr [rcx + r8 + 0x14]'),
        (0xb2aeff,'call','0x1410d39f0'), (0xb2af04,'mulss','xmm0, xmm6'),
        (0xb2af19,'mulss','xmm0, dword ptr [r9 + 0x40]'),
        (0xb2af1f,'addss','xmm0, xmm6'),
        (0x10d39f0,'subss','xmm1, xmm0'), (0x10d39f4,'mulss','xmm1, xmm2'),
        (0x10d39f8,'addss','xmm1, xmm0'),
    ):
        require(*row)
    assert struct.unpack_from('<i', native.image, 0x17fe198+3*4)[0] == 0x17fe155
    assert struct.unpack_from('<i', native.image, 0xfd9a8c+4*4)[0] == 0xfd9a4a
    assert struct.unpack_from('<f', native.image, 0x2e5fc0+0x1ea6328)[0] == 1.0
    assert struct.unpack_from('<f', native.image, 0xb2aeff+0x16613e9)[0] == 1.0

    getter_path = _project_path(Path(prior['source_files']['80CEB644']['path']))
    getter = getter_path.read_bytes()
    assert sha(getter) == prior['source_files']['80CEB644']['sha256']
    row = decode_interface_accessor(getter)['entries'][4]
    assert (row['offset'], row['owner_schema'], row['selector']) == (0xa0, '80802A48', 4)
    assert struct.unpack_from('<q', getter, 0x18)[0]+0x90 == row['offset']+8
    outputs = {}
    for key, index in (('tactical',1), ('empty',2)):
        source = prior['translation']['output_bindings'][key]
        p = source['writer_offset']
        assert struct.unpack_from('<iiiII', translator, p) == (3,index,-1,0x811c9dc5,0)
        assert translator[p+0x14] == 4
        outputs[key] = dict(original_writer=source, writer_sha256=sha(translator[p:p+112]),
            snapshot_offset=4*(0x71+index), property_offset=0xe0+index*0x38,
            base_seconds=prior['translation']['seconds'][key])
    function_parts = {}
    for rva in (0xfd53e0,0xfd7700,0xfd9560,0xfd9830,0xfd6030,0x93f6e0,
                0x2e68d0,0x2e5eb0,0x2e6220,0x2e6b20,0xb2ae80):
        parts = native.dump(rva, SCRATCH/(f'{rva:08X}-translation-verified.asm'))
        function_parts[f'{rva:08X}'] = [dict(start=f'{a:08X}',end=f'{b:08X}',sha256=sha(native.image[a:b])) for a,b,_ in parts]
    shared_path=_project_path(Path('docs/evidence/heritage-interface-postload-writer-20261008.json'))
    shared_bytes=shared_path.read_bytes();shared=json.loads(shared_bytes)
    assert shared['status']=='PASS' and shared['image']['sha256']==native.sha256
    published=next(s for s in shared['sources'] if s['tag']=='80CEB644')
    assert published['sha256']==sha(getter)
    for ordinal,callback in ((4,0x93f6e0),(7,0xbcce60),(8,0x70b300),(24,0x29bcb0),(28,0x29bc50)):
        written=published['rows'][ordinal]
        assert written['row']==ordinal and written['postload_exact'] and written['signature_equal']
        assert int(written['postload_callback'],16)-BASE==callback
    return dict(schema=1,inventory_hash=4248569242,scope='Original current-native source proof; no Java/runtime mutation',
        current_image=dict(path=str(native.path),sha256=native.sha256),
        prior_source_audit=dict(path=str(prior_path),sha256=sha(prior_bytes)),source_files=files,
        translator_declaration=declaration,translator_identity=identity,translator_registration=registered,
        reload_setter_registration=reload_registry['methods'][4],verified_instructions=checks,
        native_function_parts=function_parts,original_outputs=outputs,
        bulk_setter=dict(source_context_offset=0x1c4,own_cached_interface_offset=0x1f0,
            wrapper='29CD00',wrapper_slot=0x90,accessor_row=row,callback_field_offset=0xa8,
            native_callback='93F6E0',property_offsets=[0xe0,0x118,0x150],source_float_stride=4),
        native_dynamic_formula=dict(initial_additive=0,initial_multiplicative=1,
            formula='Postprocess((original_reload_curve(R) + A) * M)',
            modifier_kind_0='A += configured_value * runtime_weight when enabled',
            modifier_kind_1='M *= 1 + (configured_value - 1) * runtime_weight when enabled',
            postprocess='2E6B20 conditional configured clamps and rounding; no invented universal bound',
            write='2E5EB0 writes derived value at property+4; mode2 reads via 845F10',
            named_perk_bindings_recovered=False,
            mc_adapter='Existing MOD per-instance reload ratio and supported perk numeric modifiers; loop only'),
        independent_phase_contract=dict(intro_seconds=.5333333611488342,loop_seconds=.7214999794960022,
            feed_fraction=.4000000059604645,source_intro_seconds=.5,source_loop_seconds=.9,
            intro_dynamic_modifier=False,loop_dynamic_modifier=True,
            loop_start='17D1C90 calls mode2 wrapper with elapsed_fraction=0 and special_flag=false',
            feed='now + convert(clamp(fraction-elapsed_fraction,0,1)*D)',
            full='now + convert(max(0,1-elapsed_fraction)*D)',
            playback_rate='original_clip_seconds / this_phase_gameplay_seconds'),
        callback_publication=dict(path=str(shared_path),sha256=sha(shared_bytes),
            actual_original_writer='160D2C0 phase4 ->1418B10 ->10F1610 ->row+8',
            original_code_stubs=0,owned_rows_verified=[4,7,8,24,28],
            source_rows=len(published['rows']),fully_joined=True),
        remaining_boundaries=['Individual named perk numeric producer bindings',
            'Protected final ammo field store; original deadline and call-level min/setter are verified'],
        audit_tool=dict(path=str(_project_path(Path(__file__))),sha256=sha(_project_path(Path(__file__)).read_bytes())))


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output',type=Path,default=_project_path(Path('docs/evidence/heritage-current-native-reload-translation-20261008.json')))
    args=parser.parse_args()
    result=audit()
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(dict(passed=True,verified_instructions=len(result['verified_instructions']),output=str(args.output),sha256=sha(args.output.read_bytes())))
