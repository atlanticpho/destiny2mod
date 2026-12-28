"""Freeze original screen history writers and scope57 arithmetic; source only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, BASE, ROOT, pin
from capstone import x86 as cx


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh source evidence required')
    args.out.mkdir(parents=True)
    n = CurrentNativeIndex()
    functions = []
    for rva in (0x7BC670, 0x7BC040, 0x978540, 0x978E40, 0x982CF0, 0x982DE0):
        file = args.out / f'{rva:08X}.asm'
        n.dump(rva, file)
        functions.append(pin(file))
    leaf = list(n.md.disasm(n.image[0x978510:0x97853F], BASE + 0x978510))
    assert leaf[-1].mnemonic == 'ret' and leaf[-1].address == BASE + 0x97853E
    file = args.out / '00978510_bounded_leaf.asm'
    file.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in leaf)+'\n')
    functions.append(pin(file))
    blocks = {}
    for begin, end in ((0x7BD23A, 0x7BD3C3), (0x7BC1F7, 0x7BC395),
                       (0x7BC395, 0x7BC41D), (0x7BC46D, 0x7BC4BE),
                       (0x978583, 0x978750), (0x982D34, 0x982D44)):
        code = list(n.md.disasm(n.image[begin:end], BASE + begin))
        assert code[-1].address + code[-1].size == BASE + end
        blocks[f'{begin:08X}..{end:08X}'] = [dict(RVA=f'{i.address-BASE:08X}',
            bytes=i.bytes.hex(), instruction=i.mnemonic+' '+i.op_str) for i in code]
    constants = []
    for rva in (0x7BC21C, 0x7BC22B, 0x7BC39A, 0x7BC3B4, 0x9785A2,
                0x9785E8, 0x9785F0, 0x978614, 0x978627, 0x978639,
                0x978645, 0x97867F, 0x9786AA, 0x9786E8, 0x978714):
        i = next(n.md.disasm(n.image[rva:rva+16], BASE + rva))
        op = next(o for o in i.operands if o.type == cx.X86_OP_MEM and o.mem.base == cx.X86_REG_RIP)
        target = i.address+i.size+op.mem.disp-BASE
        count = 4 if op.size == 16 else 1
        constants.append(dict(instruction_RVA=f'{rva:08X}', target_RVA=f'{target:08X}',
                              bits=[f'{v:08X}' for v in struct.unpack_from('<'+'I'*count,n.image,target)]))
    pe = struct.unpack_from('<I', n.image, 0x3c)[0]
    count = struct.unpack_from('<H', n.image, pe+6)[0]
    optional_size = struct.unpack_from('<H', n.image, pe+20)[0]
    section_start = pe+24+optional_size
    sections = []
    for pos in range(section_start, section_start+count*40, 40):
        vs, va, rs, ro = struct.unpack_from('<4I', n.image, pos+8)
        if va <= 0x34689B0 < va+vs:
            sections.append(dict(header_offset=pos,
                name=n.image[pos:pos+8].split(b'\0')[0].decode('ascii'),
                virtual_size=vs, virtual_address=va, raw_size=rs, raw_offset=ro,
                characteristics=f'{struct.unpack_from("<I",n.image,pos+36)[0]:08X}',
                header_bytes=n.image[pos:pos+40].hex()))
    assert len(sections) == 1
    section = sections[0]
    assert section['virtual_address']+section['raw_size'] <= 0x34689B0
    assert 0x3468A38 <= section['virtual_address']+section['virtual_size']
    executable = _project_path(Path('E:/SteamLibrary/steamapps/common/Destiny 2/destiny2.exe'))
    with executable.open('rb') as stream:
        stream.seek(section['header_offset'])
        raw_header = stream.read(40)
    assert raw_header.hex() == section['header_bytes']
    report = dict(source_image_sha256=n.sha256, tool=pin(__file__), functions=functions,
        exact_source_blocks=blocks, immutable_constants=constants,
        original_PE_section=dict(**section, executable=str(executable), raw_header_matches=True,
            cold_value_reason='All history globals34689B0..3468A37 lie after section raw data within virtual size; PE loader zero fills this tail. No observed snapshot zero used as default.'),
        source_protocol=dict(primary='34689B0..E0',backup='34689F0..3468A20',
            primary_valid='3468A30',backup_valid='3468A31',last_scene_scalar='3468A34',
            before='control20 && ordered_equal(lastScalar,scene3D1BC) && backupValid: copy backup to primary',
            draw='postContextAC && primaryValid; otherwise skip original7BC040',
            after='control20 && ordered_equal(scene3D1BC,lastScalar): no update; otherwise save valid primary to backup then copy view840..870 to primary, mark primary valid, record scalar',
            cold_history='Both valid flags false, last scalar +0.0. Do not invent identity history.',
            unordered='ucomiss jp excludes NaN from both same-scalar paths; signed zeros compare equal'),
        scope57=dict(rows1_4=dict(history_times_current='978510 receives view+660 and copies +220..250, hence original view880..8B0',
            row0='(z*L2+w*L3)+(x*L0+y*L1)',row1_2='(x*L0+y*L1)+(w*L3+z*L2)',
            row3='(x*L0+y*L1)+(z*L2+w*L3)'),
            rows5_8='Source builds identity from integer(FFFFFFFF>>>25)<<23 and unpack/movlhps; this is not a missing-history fallback.',
            row9='positive strength: (projectedX,projectedY,params24,strength20)',
            rows10_11='Copy source settings40[0..7], scale lanes1/4 by bits3D072B02 / original10D2220(scene3D1A8) with source clamp at bits38D1B717; double lane0 on positive radial strength.'),
        camera_matrix_writers=dict(builder='982CF0 passes main+660 and main+10 to978E40;982DE0 repeats after actual view copy',
            view840='978E40@97943D..97946E writes camera+1E0 after composing its source matrices20 and60. This is a current camera transform; do not label it inverse without checking source.',
            view880='978E40@9794AE calls978540, whose9786DA..978708 writes camera+220..250',
            dimensions='97858C..97859C: if either u16 word is zero, both become1200x720; otherwise supplied viewport dimensions',
            view880_rows=[['width*0.5',0,0,0],[0,'height*-0.5',0,0],[0,0,1,0],['width*0.5','height*0.5',0,1]],
            view8C0_rows=[['2/width',0,0,0],[0,'-2/height',0,0],[0,0,1,0],[-1,1,0,1]],
            formulas='All dimension inputs are positive finite original u16 values after the original fallback; scalar formulas are derived from fixed original SIMD basis vectors.'),
        unregistered_Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarScreenHistory.java')),
        explicit_bridge_inputs=['source camera view840 with original basis','actual u16 viewport dimensions','source scene scalar3D1BC',
            'source control20/passEnabledAC','source settings40 and elapsed10D2220'],
        source_only=True, matrices_executed=False, compiled=False, MC_run=False,
        GL_run=False, whole_skill_test_allowed=False)
    path = args.out / 'report.json'
    path.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(pin(path)))


if __name__ == '__main__':
    main()
