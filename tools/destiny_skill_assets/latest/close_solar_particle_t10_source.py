"""Freeze the owned category7/group1 depth and quality0 composite route.

Only reads bytes and disassembles instructions. No native, expression, shader,
JVM or Minecraft execution; this receipt does not admit whole-skill testing.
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
        raise FileExistsError('Fresh source receipt required')
    args.out.mkdir(parents=True)
    n = CurrentNativeIndex()
    functions = {}
    for rva in (0x77BA80, 0x212890, 0x212F90, 0x213A20,
                0xB20480, 0xB205F0, 0xB21570, 0xB1FEF0, 0x7CFA80,
                0x7CF4A0, 0x7CF7E0, 0x7CF870, 0x7CF970, 0x7CFB00,
                0x97D9F0, 0x96FC90, 0x981C80, 0x980BB0, 0x980DE0,
                0x9715D0, 0x7D1550, 0x7D1580, 0x7D2D50,
                0x18D2D50, 0x18F3F90, 0xF6BE30, 0xF6B570,
                0xA2B7E0, 0x18E7C00, 0x978540):
        destination = args.out / 'native' / f'{rva:08X}.asm'
        n.dump(rva, destination)
        functions[f'{rva:08X}'] = base.ref(destination)
    # Exact independently bounded leaves. Internal jumps are not leaf ends.
    for start, end in ((0x45A720, 0x45A72A), (0x18C48B0, 0x18C48BB),
                       (0x981920, 0x98192F), (0x7CF900, 0x7CF962),
                       (0x7CF6C0, 0x7CF768), (0xB218D0, 0xB21917)):
        path = args.out / 'native' / f'{start:08X}.asm'
        rows = list(n.md.disasm(n.image[start:end], BASE + start))
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in rows)+'\n', encoding='utf8')
        functions[f'{start:08X}'] = dict(**base.ref(path), exact_start=start, exact_end=end,
                                       raw=n.image[start:end].hex())
    assets = base.ROOT / 'src/main/resources/assets/destiny2mod'
    catalog_path = assets / 'native_skills/solar_full/source_run6/catalog.json'
    catalog = base.read(catalog_path)
    rows = []
    for particle in catalog['particles']:
        cpu = particle['slots']['0']
        if cpu not in catalog['CPU']:
            continue
        source = assets / catalog['CPU'][cpu]['source']['resource'].split(':', 1)[1]
        raw = base.raw(source)
        if raw[0x151] != 1:
            continue
        if raw[0x14E] != 7:
            raise ValueError('Owned group1 category changed')
        rows.append(dict(particle=particle['tag'], CPU=cpu,
                         material=particle['slots']['24'], source=base.ref(source),
                         original_category14E=raw[0x14E], original_group151=raw[0x151]))
    if len(rows) != 8:
        raise ValueError('Expected eight actual owned category7/group1 particles')
    scene = assets / 'native_skills/solar_full/source_run6/scene'
    globals_path = scene / 'renderGlobals.json'
    globals_data = base.read(globals_path)
    pipeline = {f'{i:03X}': globals_data['pipelines'][i] for i in (0xEF, 0x139, 0x13E, 0x13F)}
    literals = {f'{r:08X}': dict(raw=n.image[r:r+16].hex(), bits=struct.unpack_from('<4I', n.image, r))
                for r in (0x21DDF20, 0x216E0E0, 0x2279EC0)}
    shader_sources = []
    for directory, tags in (
        ('E:/A2/solar_grenade_lowres_group1_materials_20261014_run1', ('80C0D40D','80C0D41C','80C0D41F')),
        ('E:/A2/solar_grenade_quarter_rawdepth_20261014_run1', ('80C0D345',))):
        folder = Path(directory)
        shader_sources.append(base.ref(folder/'source_freeze_materials.json'))
        for tag in tags:
            for stage in ('Vertex','Pixel'):
                shader_sources.append(base.ref(folder/'materials'/f'{tag}_{stage}.bin'))
    for row in catalog['stages']:
        if row['material']=='80A5BB8A' and row['stage']=='Pixel':
            shader_sources.append(base.ref(row['source_DXBC']['path']))
    report = dict(item=2216698406, image=base.ref(n.path), tool=base.ref(__file__),
        catalog=base.ref(catalog_path), owned_sources=rows, source_functions=functions,
        pipelines=pipeline, shader_sources=shader_sources, render_globals=base.ref(globals_path), render_states=base.ref(scene/'renderStates.json'),
        immutable_literals=literals,
        admission={
            'category': '77BA80 CPU14E -> definition24;212890 publishes same category;981C80 calls977420(category7). No 4MRT-to-category19 reclassification.',
            'group': '212F90@21347C reads signed CPU151;B218D0 masks3/shifts26;213A20 extracts key>>26&3 and callsB20480 only for category7.',
            'MC_quality': 'Explicit host choice quality49F40=0 retains the source four-attachment branch. Other quality paths are outside this bounded port.'},
        depth={
            'ordinary': 'ctx28C full-size raw hardware-depth copy.18C48B0 loads original2972664;F6BE30 creates from981920 descriptor0=(selector2,kind13,format20,SRV21).F6B570 copies ctx288 raw depth into it.',
            'group1': '96FC90 arg7=ctx2A4 ->97D9F0 table180 ->7D2D50 SRV at table1A0 ->B21570 scope3+78 (extern3:15/t10).',
            'group1_layout': 'Quarter dimensions max(1,u16(viewDimension)>>2);RGBA16F;max,min,mean,relativeMean.18F3F90 ctx288+1C uses297BEB4;A2B7E0 initializes selector5 and both DXGI formats10.',
            'sample': 'PS80A5BB8A sample destination yzw with resource zxyw selects texture(x,y,w). These are max/min/relative mean, not coverage.',
            'mix_control': '980BB0 calls exact45A720 xorps/movups/ret and writes scope40+B0=zero4;transparent40:11 mapsCB2[5]. B21570 never changes scope40. Hence selected x=0, shader mix=1 selects max-depth fade.',
            'distinct_category19': '96FC90 passes ctx2A8 to97F350, a separate eighth-resolution RG16F route, not these eight particles.',
            'DSV': 'ctx294=ctx288+C;quarter selector5,DXGI20 D32_FLOAT_S8X24_UINT/SRV21 R32_FLOAT_X8X24_TYPELESS.Original F6B570 runs18E7C00 pipelineEF/D345 twice:full28C->half290->quarter294.Original D345 performs four integer Load samples and SVDepth=min4. MC normal-depth transport reverses this to max4, retaining two downsample levels.'},
        quality0={
            'creation': '9715D0 calls7D1550 twice;7D1580 creates quarter pair(+4 R11G11B10_FLOAT DXGI26,+0 R8_UNORM DXGI61).7CFA80 mapping[0,2,1,3] and7CF4A0 publish RT0=color0,RT1=color1,RT2=alpha0,RT3=alpha1.',
            'clear': 'B21570->7CFB00->18D2D50:RT0/1=(0,0,0,1),RT2/3=(1,1,1,1) for original07CBE0==0.Explicit MC four-target branch selects that branch. No depth clear here.',
            'draw_defaults4738': '81828FD8:blend88/depth15(no depth write)/raster2;source material30 high-bit selection still applies before explicit override473C.',
            'filter1': dict(pipeline='13E', material='80C0D41C', input='group1 RT0 and RT2', output='table120/ctx320', width=64, height=39, format='R8_UNORM', vertices=4, topology=5),
            'filter2': dict(pipeline='13F', material='80C0D41F', input='table120 SRV', output='tableC0/ctx31C', width=16, height=12, format='R8_UNORM', vertices=4, topology=5),
            'filters': 'B205F0->B1FEF0 twice.473C=81818181.Each overwrites its whole output;no extra clear instruction.38vec6=input(W,H,1/W,1/H),vec12=ones.Each copies base view,978540(outputdims),A4A80;tail removes temporary scope2.',
            'upres': dict(pipeline='139', material='80C0D40D', output='destination group0 scene attachment', vertices=1152, topology=3,
                          override473C='81818185', blend='index5:ONE plus source-alpha times destination',
                          textures38={'0':'RT0','1':'RT1','2':'16x12 mask','3':'ctx2A4 quarter depth statistics','4':'RT2','5':'RT3'},
                          vectors38={'5':'destination W,H,1/W,1/H','6':'RT0 dims','7':'RT1 dims','8':'literal16,12,1/16,1/12','9':'quarter depth dims','10':'RT2 dims','11':'RT3 dims','12':'ones'},
                          base_depth3_15='ctx28C raw depth restored after clearing the group scope3 override'),
            'viewport': 'B21570 quarter draw and B1FEF0 filters use978540 actualtarget dimensions.978540 updatesview+6/+8,220..290 pixel matrices and2A0..310 pixel/world composites.MC clone must update2:0/1 plus2:28/40 and rerun viewTFX. B1FEF0 clears temporaryscope2 at end;upres uses restored base full viewportCB12.'},
        remaining=['Root owns the concrete quality0 MC framebuffer/composite integration; Effects owns actual quarter DSV transport. This report does not claim runtime validation.'],
        source_only=True, formulas_evaluated=False, compiled=False, native_executed=False,
        VM_run=False, GL_run=False, MC_run=False, runtime_admitted=False, whole_skill_test_allowed=False)
    base.save(args.out/'report.json', report)
    print(base.ref(args.out/'report.json'))


if __name__ == '__main__':
    main()
