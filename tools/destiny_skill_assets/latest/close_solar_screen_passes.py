"""Freeze source pass predicates and original distortion initializer; no execution."""
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh source evidence required')
    args.out.mkdir(parents=True)
    n = CurrentNativeIndex()
    functions = []
    for rva in (0x7BD930, 0x7BB160, 0x7BDB10, 0x7BC040):
        path = args.out/f'{rva:08X}.asm'
        n.dump(rva, path)
        functions.append(pin(path))
    leaf = list(n.md.disasm(n.image[0x4D0C0:0x4D0CF], BASE+0x4D0C0))
    assert [(i.mnemonic,i.op_str) for i in leaf] == [
        ('movaps','xmm0, xmmword ptr [rip + 0x2190e59]'),
        ('movaps','xmmword ptr [rip + 0x341b8d2], xmm0'), ('ret','')]
    source = struct.unpack_from('<4I', n.image, 0x21DDF20)
    assert source == (0,0,0,0x3F800000)
    path = args.out/'0004D0C0_bounded_leaf.asm'
    path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in leaf)+'\n')
    functions.append(pin(path))
    report = dict(source_image_sha256=n.sha256, tool=pin(__file__), functions=functions,
        original_initializer=dict(source_RVA='021DDF20',target_RVA='034689A0',
            bits=[f'{v:08X}' for v in source],source_only=True),
        view_source_fields=dict(post38='view46C',post40='view4B4',dof_mode='view4B0',
            temporal_control='view4D4',motion_enable='view4D5',alternate_camera='view34C'),
        flags=dict(A8='ordered radial strength >0',
            AC='A8 || (scene3E67C!=0 && view4D5==1)',
            r8='unsigned8(view4B0-2)<=2',
            initial_A9='scene3E680!=0 && view4B0==1',
            AD='scene3E680!=0 && (unsigned8(view4B0-1)&FB)==0',
            alternative='unsigned32(scene3E680-2)<=1 || r8',
            alternative_AA='initialA9 || r8 || unsigned8(view4B0-5)<=1',
            alternative_A9=False,normal_AA='r8',normal_A9='initialA9',AB='A9 || AA',
            AE='fullW!=level2W*2 || fullH!=level2H*2',AF='view34C!=0'),
        owned_radial_draw=dict(positive_strength='pipeline165 or167 according to original global3468630',
            cold_history='7BC670 original validity gate retained',
            camera_DOF='Camera/scene options are explicit inputs. They are not Solar-owned resource definitions or permission to invent an absent skill effect.'),
        scope55=dict(vector1='original stencil texture dimensions and reciprocal lanes',
            vector2='original nonzero distortion renderID: (.1328125,float(fullW)*.1328125/float(fullH),0,0); original renderID0: zero vector and nullSRV',
            vector3=[0,0,0,1],scalar16='A8 ?1:0'),
        unregistered_Java=pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarScreenPasses.java'),
        source_only=True,formula_executed=False,compiled=False,VM_run=False,GL_run=False,
        MC_run=False,whole_skill_test_allowed=False)
    path = args.out/'report.json'
    path.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(pin(path)))


if __name__ == '__main__':
    main()
