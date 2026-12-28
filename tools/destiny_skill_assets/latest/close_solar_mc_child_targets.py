"""Static source conversion for the Solar C304C9 contact/lifecycle adapter.

Reads the already frozen C304 closure; copies bytecode/constants/direction data.
It does not evaluate expressions, execute native instructions, compile or test.
"""
import argparse, base64, hashlib, json, struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
SOURCE = Path('E:/A2/solar_c304_child_closure_20261013_run7')
DEST = ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarMcChildTargetSources.java'

def pin(path):
    path = Path(path).resolve(); data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())

def bits(value):
    return f'0x{struct.unpack("<I", struct.pack("<f", value))[0]:08X}'

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists(): raise FileExistsError('A fresh static receipt is required')
    args.out.mkdir(parents=True)
    report = json.loads((SOURCE/'report.json').read_text(encoding='utf8'))
    data = Path(report['target_source']['path']).read_bytes()
    # Every optional material/condition/tag/range gate outside word28 is absent
    # in these nine actual actions. BA3930 count+8==0 returns true at BA39DD.
    for group in report['contact_groups']:
        for action in group['actions_in_source_order']:
            at = action['offset']
            assert data[at+0x88] == 255
            assert struct.unpack_from('<I', data, at+0x98+8)[0] == 0
            assert struct.unpack_from('<II', data, at+0x148) == (0, 0)
            assert struct.unpack_from('<I', data, at+0x150)[0] == 0
            assert struct.unpack_from('<I', data, at+0x1f8)[0] == 0
            assert struct.unpack_from('<I', data, at+0x208)[0] == 0
            # ED05F0/ED0660 sees no required/excluded masks (both bypass flags1).
            assert data[at+0x128+0x18:at+0x128+0x1a] == b'\x01\x01'
    assert struct.unpack_from('<ffib', data, 3760+0x6c) == (0.5, 10.0, -1, 1)
    assert data[3760+0x240:3760+0x250].hex() == 'ffffffff00000000000045807a399036'
    assert struct.unpack_from('<f',data,368+0x194)[0] == 1.0
    assert all(struct.unpack_from('<I',data,368+offset)[0]==0
               for offset in [0x198,0x19c,0x1a0,0x1a4,0x1a8,0x1b4])
    assert data[2880+0x1e1] == 0
    directions = SOURCE/'original_22B1FF0_direction_table.bin'
    assert directions.stat().st_size == 1026*12
    out = [
        'package com.atlanticpho.destiny2mod.client.render;', '',
        'import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;',
        'import com.atlanticpho.destiny2mod.ability.NativeSolarChildContactMotion;',
        'import java.util.List;', '',
        '/** Frozen C304C0 original curves and immutable22B1FF0 directions.',
        ' * Generated statically; no source expression was evaluated. */',
        'final class NativeSolarMcChildTargetSources {',
        '    private static final java.util.Map<Integer,Program> PROGRAMS=java.util.Map.ofEntries('
    ]
    programs = {}
    for row in report['scalar_programs']:
        program = row['program']; programs[program['offset']] = program
    for offset, program in sorted(programs.items()):
        code = bytes(program['bytecode']).hex()
        constants = ','.join('new NativeSolarNamedGraph.Vec4('+','.join(map(bits, value))+')' for value in program['constants'])
        out.append(f'            java.util.Map.entry({offset},new Program(java.util.HexFormat.of().parseHex("{code}"),List.of({constants}))),')
    out[-1]=out[-1][:-1]+');'
    out += [
        '    static int preparedCount(){return PROGRAMS.size();}',
        '    static float scalar(int offset,float input0,float input1) {',
        '        var program=PROGRAMS.get(offset);',
        '        if(program==null)throw new IllegalArgumentException("Unowned C304 contact expression");',
        '        return NativeSolarGraphExpressions.evaluate(program.code,program.constants,index->{',
        '            float value=switch(index){case 0->input0;case 1->input1;default->throw new IllegalArgumentException("New C304 caller input");};',
        '            return new float[]{value,value,value,value};',
        '        })[0];',
        '    }',
        '    private record Program(byte[] code,List<NativeSolarNamedGraph.Vec4> constants) {}',
        '    private static final NativeSolarChildContactMotion.Directions TABLE=new NativeSolarChildContactMotion.Directions(',
        '        java.util.Base64.getDecoder().decode("'+base64.b64encode(directions.read_bytes()).decode('ascii')+'"));',
        '    static NativeSolarChildContactMotion.Directions directions(){return TABLE;}', 
        '    private NativeSolarMcChildTargetSources(){}',
        '}', ''
    ]
    DEST.write_text('\n'.join(out), encoding='utf8')
    implementation=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
    receipt = dict(schema=1,item=2216698406,tool=pin(__file__),source_receipt=pin(SOURCE/'report.json'),
        target_source=report['target_source'],directions=pin(directions),programs=len(programs),generated=pin(DEST),
        initializer_review=pin('E:/A2/solar_c304_mc_initializer_review_20261014_run1/report.json'),
        current_motion_consumer=pin('E:/A2/solar_mc_child_motion_review_20261014_run1/00BD8F80.asm'),
        implementations=[pin(implementation/name)for name in ['NativeSolarMcChildTargets.java','NativeSolarGrenadeFactory.java','NativeSolarMcComponentEffects.java']],
        action_optional_gates='9 source actions:88 FF;98 condition count0;128 skip required/excluded;148/14C/150/1F8/208 zero',
        pending='C0=1 + BDA9A0 (.5seconds or source bits/caps) + authority + no160bit8 -> targetF0/def240/overrideD0 ->3293C',
        motion=dict(original_consumer='BD5C90 -> BD8F80 (BA7B0 steering, gravity194, mean old/new velocity integration) -> source contact controller',
                    source_gravity194_bits='3F800000',source_optional_drag1e1=0,source_distance_cap1b4_bits='00000000',
                    mc_world_input='.035 blocks/tick^2 from existing NativeGrenadeGameplay grenade policy;14 source units/second^2, +Z up',
                    source_initial_factor13c=0,source_no_optional_context_remaining140=0,
                    frame_write='BE7060 elapsed MCsource interval ->factor13C, then motion, bit19, age/counters, pending continuation'),
        mc_contact_policy='Actual MC block/living/projectile collision uses originalA721 base family; never invent specialized335F9/36519 ancestry. MC existing2/3/8 type buckets and actual health/team feed word28/kind10. Original controller reverse order, curves and shared RNG retained.',
        creation='Copy the same node actual creation95B99 rows+4inline slots without re-evaluating expressions; C3293C graph has no creationimports. Accepted continuation publishes its own entity/mainowner into same cast Registry and RELATED scope before retiring C304owner.',
        runtime_boundary='Source and MC host-adapter code only. Audio/feedback recipient mapping has its own shared adapter; no pixel or runtime correctness claimed.',
        source_only=True,expressions_evaluated=False,native_executed=False,compiled=False,GL_MC_run=False,test_run=False)
    (args.out/'report.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(pin(args.out/'report.json')))

if __name__ == '__main__': main()
