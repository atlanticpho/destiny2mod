"""Freeze Solar's category 8/15/17/22 targets from static source only.

No native, formula, shader, JVM, GL or game execution. World provider branches
are distinguished from the field sampled by this grenade's owned compute code.
"""
import argparse
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from divinity_current_native_index import CurrentNativeIndex, BASE


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh evidence directory required')
    args.out.mkdir(parents=True)
    n = CurrentNativeIndex()
    functions = {}
    for rva in (0x96D320, 0x97EBB0, 0x96E3A0, 0x76B750, 0x9715D0,
                0x9731E0, 0x9729D0, 0x972BC0, 0x3FDF60, 0x3FE150,
                0x3FE280, 0x3FE8E0, 0x97CD10, 0x97D8D0, 0x978E40,
                0x774F80, 0x7742E0, 0x3FE020, 0x3FE3A0, 0x3FE500,
                0x3FE6D0, 0x3FEBE0, 0x96F370, 0x96F990, 0x972610,
                0x977420, 0xC27940, 0xC28970, 0xC27410, 0xC27720,
                0x7D18E0, 0x96FC90):
        path = args.out / 'native' / f'{rva:08X}.asm'
        n.dump(rva, path)
        functions[f'{rva:08X}'] = base.ref(path)
    for start, end in ((0x231DC0, 0x231E4C), (0xAF4BC0, 0xAF4BE4)):
        path = args.out / 'native' / f'{start:08X}.asm'
        rows = n.md.disasm(n.image[start:end], BASE + start)
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in rows)+'\n', encoding='utf8')
        functions[f'{start:08X}'] = dict(**base.ref(path), exact_start=start, exact_end=end,
                                       raw=n.image[start:end].hex())
    assets = base.ROOT / 'src/main/resources/assets/destiny2mod'
    catalog_path = assets / 'native_skills/solar_full/source_run7/catalog.json'
    catalog = base.read(catalog_path)
    rows = []
    for particle in catalog['particles']:
        cpu = particle['slots']['0']
        path = assets / catalog['CPU'][cpu]['source']['resource'].split(':', 1)[1]
        raw = base.raw(path)
        if raw[0x14E] in (8, 15, 17, 22):
            rows.append(dict(particle=particle['tag'], CPU=cpu,
                             material=particle['slots']['24'], source=base.ref(path),
                             category14E=raw[0x14E], group151=raw[0x151]))
    consumers = []
    for stage in catalog['stages']:
        inputs = [i for i in stage['TFX'].get('inputs', []) if i.get('extern') == 1 and
                  ((i.get('kind') == 'texture' and i.get('index') in (16, 17, 18, 19)) or
                   (i.get('kind') == 'vec4' and i.get('index') in (23, 24)))]
        water = [i for i in stage['TFX'].get('inputs', []) if i.get('extern') == 68]
        if inputs or water:
            consumers.append(dict(material=stage['material'], stage=stage['stage'],
                                  inputs=inputs, water_inputs=water,
                                  source_DXBC=stage['source_DXBC'], TFX=stage['TFX']))
    literals = {}
    for rva, size in ((0x2291260,16),(0x2291270,16),(0x2291120,16),(0x22910D0,16),
                      (0x2194420,16),(0x21D9870,4),(0x22764D0,8),
                      (0x22765F0,44),(0x2974400,48),(0x2974430,48),
                      (0x297BB80,48),(0x22908B0,32),(0x227B358,4),(0x227B370,16)):
        literals[f'{rva:08X}'] = dict(raw=n.image[rva:rva+size].hex(),
            words=list(struct.unpack_from('<'+'I'*(size//4), n.image, rva)))
    report = dict(item=2216698406, tool=base.ref(__file__), image=base.ref(n.path),
        catalog=base.ref(catalog_path), owned_particles=rows, actual_consumers=consumers,
        source_functions=functions, immutable_literals=literals,
        pass22=dict(
            producer='9731E0@973509 / 9729D0@972A35 ->972BC0 ->category22/type15 raster ->3FE280 publication.',
            target='Logical9/10 world_forces_0/1, descriptor297BB80,64x64,DXGI2 RGBA32F each;no DSV.',
            clear=[0,0,0,0], defaults4738='81818182', override473C='00000000',
            frame_publication={'1:18:texture':'ctx328+90 = manager30 SRV',
                               '1:19:texture':'ctx328+98 = manager34 SRV',
                               '1:24:vec4':'ctx328+180 = (centerX+64,centerY+64,1/128,1/128)'},
            projection='3FE8E0: normalize(-view660.C0.xy,0) with +X fallback via231DC0;centerXY=view660.D0.xy+36*normalizedXY;eye=(centerXY,viewerZ+10000).Direction=(0,0,-1),up=(1,0,0);97CD10 ortho(-64,-64,64,64),near bits3E19999A=.15,far bits475AC000=56000.Original right=(0,-1,0),up=(1,0,0).',
            timing='Draw/publication precedes same-frame774F80(queue2)@97356E and queue1@97377D; alternate9729D0 likewise draws22 before queue2@972A63 and queue1@972B1F. No previous-frame field is selected on these routes.',
            consumer='Four owned compute materials only:80A5B76D/80C30DB0/80C35787/80C35793.uv=(Frame24.yx-position.yx)*Frame24.wz;field0 is weighted source position/radius,field1.w accumulated weight. Source shader normalizes field0 by max(1e-6,field1.w),then subtracts actual particle position.',
            multicasts='A common field requires weighted producer position translation by castToCommon*output1.w AND each consumer inverse translation before source normalization. Merely translating Frame24.xy fixes UV but corrupts force directions. Equivalently produce a local field view per consumer from every cast in that coordinate space.',
            MC_boundary='Allocate and draw the real two authored MRTs before their owned compute consumers. All original expressions and blends remain; MC provides viewer and source-space origins.'),
        pass15=dict(
            producer='9731E0:scene3E6A4==1 && ctx244==0 ->3FE020/3FE3A0->977420(category15)->3FE6D0.',
            targets='256x256 impulse_direction_buffer / impulse_height_buffer;logical56+frameParity and60+frameParity;no DSV;defaults81818188.',
            publication='Frame textures16/17 at+80/+88 andvec23 at+170.',
            owned_consumer_count=0,
            MC_boundary='No owned source shader consumes16/17/23. These are host-world interaction inputs; MC lacking that world provider must explicitly disable its host condition rather than render the data into scene colour. Preserve all six authored particle sources.'),
        pass17=dict(
            filter='977420 excludes~mask:972610 mask07FF7FFF admits particle renderer bit15.96F990 mask077FFFFF admits bit23, so its quarter-depth target is not the two owned particle draws.',
            target='C27720 registers manager14 using2974400/name22765F0 water_ripple_height;C27940 acquires target.972610 raster512x512 topdown,ortho span20 source units,defaults81818188,no DSV.Original descriptorformats11/11 RGBA16_UNORM.',
            consumer='96FC90->C27410, gated by actual world-water scene405F0;pipeline1C5 D5B9 compute_slope makes water_ripple_slopes. Publishes scope68 textures4=height,5=slope andvec5 mapping.',
            owned_consumer_count=0,
            MC_boundary='Retain two authored ripple sources. Vanilla MC has no source water displacement/slope provider; select its explicit absent-provider branch. Do not draw these values into scene colour or quarter-depth statistics.'),
        pass8=dict(
            producer='96D320 replaces scope3:15 withctx298 half-size linear min/max, then97EBB0(category8), then restoresfullrawctx28C.',
            target='global2976968 created9715D0:half-size selector3,DXGI28 RGBA8_UNORM;DSVctx290 half raw depth;clear0.',
            defaults4738='81828F81', override_blend473C='82',
            consumer='96D320->96E3A0->76B750. Distortion SRV publishedscope30+48(texture9),scalevec15+F0=(.1328125,.1328125*sceneWidth/sceneHeight,0,0).Baseline distortion branchpipelineCE=80C0D2E0 screen_area_global_lut3d_distort;not the older pass15 two-MRT compositor.',
            required_remaining='Freeze actual D2E0 consumer UV expression and integrate only that distortion term with MC scene colour, preserving all three owned source shaders.'),
        validation='Static source parsing/disassembly only; no compilation, tests, formula evaluation, GPU or game execution.',
        runtime_admitted=False)
    base.save(args.out/'report.json', report)
    print(base.ref(args.out/'report.json'))


if __name__ == '__main__':
    main()
