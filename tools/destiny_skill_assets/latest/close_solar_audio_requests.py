"""Freeze actual Work6 audio request construction, without evaluating or playing it."""
import argparse
import json
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, pin


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    image = CurrentNativeIndex()
    native = []
    for rva in (0x18C1330, 0x18C0710, 0xAAB000, 0xAA67E0, 0xAA5E90,
                0xAA6690, 0xAA68D0, 0xAAAD90, 0xAAAFB0, 0xAAAFC0, 0xAAB6A0,
                0xAB7C60, 0xABA720, 0xAC06D0, 0xAB07E0, 0xABF7B0,
                0xABAB90, 0xABEB80, 0xABD0B0, 0x1419230):
        path = args.out / f'{rva:08X}.asm'
        if image.entry(rva):
            image.dump(rva, path)
        else:
            rows = []
            for ins in image.md.disasm(image.image[rva:rva + 512], 0x140000000 + rva):
                rows.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}')
                if ins.mnemonic == 'ret':
                    break
            else:
                raise ValueError(f'Unbounded original leaf {rva:08X}')
            path.write_text('\n'.join(rows) + '\n', encoding='utf8')
        native.append(pin(path))
    java = ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render'
    result = dict(
        item=2216698406, tool=pin(__file__), mapped_image=pin(image.path), native=native,
        source=[pin(java / name) for name in (
            'NativeSolarAudioParameters.java', 'NativeSolarAudioPlacement.java', 'NativeSolarWork6.java')],
        original_request_order=['18C1330 selects placement', '10E7CE0 optional owner',
                                'AAB000 stores weak owner110', '18C0710 reads parameters',
                                'AA68D0 consumes one synchronization slot if admitted',
                                'clear original work token38', 'AB7C60 or ABA720'],
        synchronization=dict(capacity=12, invalid_tokens=['0000000000000000', 'FFFFFFFFFFFFFFFF'],
                             scope='same actual mixer allocation for all requests',
                             full_or_absent_branch='leave request88=255', reset_writer_closed=False),
        original_owner110_distinct_from_positional_owner118=True,
        playback_edges=[['AB7C60', 'ABD0B0'], ['ABA720', 'AC06D0'], ['AC06D0', 'ABD0B0'],
                        ['AB07E0', 'ABF7B0'], ['ABAB90', 'ABEB80'], ['ABEB80', 'ABD0B0']],
        notes=['Companion event can contain Play/Seek as well as Stop; do not substitute handle deletion.',
               '1419230 reads a live global byte. A zero partial-bootstrap snapshot does not close that gate.'],
        open=['actual audioOwner and synchronization Scene assembly', 'mixer synchronization reset and consumption',
              'sound resource allocation and owner interception', 'actual playback and stop consumers',
              'HIRC scheduling and RTPC writers', 'DSP and spatialization'],
        request_source_converted=True, playback_consumer_converted=False,
        source_only=True, complete_skill=False, whole_skill_test_allowed=False,
        formulas_evaluated=False, compiled=False, VM_run=False, GL_run=False, MC_run=False,
        playback_executed=False, registered=False)
    destination = args.out / 'report.json'
    destination.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf8')
    print(json.dumps(dict(report=pin(destination), source_only=True)))


if __name__ == '__main__':
    main()
