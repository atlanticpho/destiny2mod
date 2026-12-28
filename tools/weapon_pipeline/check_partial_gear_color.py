"""Check the production partial-color baker against unmodified original DXBC."""
from pathlib import Path
import struct
import sys
import numpy as np
from source_motion import read, write, sha
from source_partial_gear_color import PROGRAMS, color
from check_native_dye import compile_vs

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools/tests'))
from native_d3d_oracle import Oracle


def run(source, output):
    source = Path(source); materials = read(source / 'materials/materials.json')
    dyes = sorted(read(source / 'dyes.json'), key=lambda row: row['channel'])
    cb7 = np.zeros((63, 4), 'f4')
    names = ['AlbedoTint', 'EmissiveTintColorAndIntensityBias', 'MaterialParams', 'MaterialAdvancedParams',
             'RoughnessRemap', 'WornAlbedoTint', 'WearRemap', 'WornRoughnessRemap', 'WornMaterialParameters']
    for i, row in enumerate(dyes):
        for j, name in enumerate(['DetailDiffuseTransform', 'DetailNormalTransform', 'SpecAaTransform']):
            cb7[i*3+j] = row['fields'][name]
        for j, prefix in enumerate(['Primary', 'Secondary']):
            for k, name in enumerate(names): cb7[9+(i*2+j)*9+k] = row['fields'][prefix+name]
    vs = compile_vs('''cbuffer Inputs:register(b2){float4 Slot;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 w:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 a:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);
o.p=float4(p,0,1);o.n=float4(0,0,1,0);o.t=float4(1,0,0,0);o.b=float4(0,1,0,Slot.x);
o.uv=float4(.5,.5,.5,.5);o.w=0;return o;}''')
    oracle = Oracle(); rows = []
    sampler = struct.pack('<4IfII6f', 21, 1, 1, 1, 0, 1, 1, 0, 0, 0, 0, 0, 0)
    try:
        for material in materials:
            pixel = source / 'materials' / (material['material'] + '_Pixel.bin')
            digest = sha(pixel.read_bytes())
            if digest not in PROGRAMS: continue
            cb = np.asarray(material['stages']['Pixel']['cbuffer'], 'f4')
            # Isolate the exported base-color term; the unchanged original
            # program still runs, with its independent Fresnel contribution zero.
            if 'view_color_index' in PROGRAMS[digest]:cb[PROGRAMS[digest]['view_color_index']]=0
            for slot in range(6):
                for alpha in [0., .1, .155, .157, .45, 1.]:
                    for blue in [0., .08, .2, .8]:
                        albedo = np.array([.11, .32, .71, 1.], 'f4'); gs = np.array([.7, .38, blue, alpha], 'f4')
                        detail = np.array([.09, .4, .77, .6], 'f4'); normal = np.array([.5, .5, 1., 1.], 'f4')
                        textures = {0: albedo, 1: normal, 2: gs, 10: normal,
                                    **{i: detail if i % 2 == 0 else normal for i in range(4, 10)}}
                        original = oracle.draw(vs, pixel.read_bytes(), np.zeros((1, 1, 4), 'f4'),
                            {2: np.array([[slot, 0, 0, 0]], 'f4')}, {0: cb, 7: cb7, 12: np.zeros((8, 4), 'f4')}, {},
                            size=(4, 4), scene_textures=textures, scene_samplers={i: sampler for i in range(1, 6)}, render_targets=4)[0, 2, 2, :3]
                        actual = color(albedo, gs, detail, dyes[slot//2]['fields'], 'Primary' if slot % 2 == 0 else 'Secondary', cb, PROGRAMS[digest])
                        rows.append(dict(material=material['material'], slot=slot, gstack_alpha=alpha, gstack_blue=blue,
                                         max_error=float(abs(actual-original).max())))
    finally: oracle.close()
    if not rows: raise ValueError('No supported original material fixtures')
    maximum = max(r['max_error'] for r in rows)
    result = dict(status='passed' if maximum < 2e-6 else 'failed', cases=rows, max_error=maximum,
                  scope='Production RGB formula vs unchanged original DXBC; zero source emission only; normal and auxiliary emission excluded')
    write(output, result); print(result['status'], len(rows), maximum)
    if result['status'] != 'passed': raise AssertionError('Original RGB mismatch')


if __name__ == '__main__':
    import argparse
    parser = argparse.ArgumentParser(); parser.add_argument('source'); parser.add_argument('--out', required=True)
    args = parser.parse_args(); run(args.source, args.out)
