"""Check the material-response equation against latest unmodified D3D11 DXBC.

This certifies the LUT consumer, not the complete deferred lighting renderer.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,math,struct,sys
from pathlib import Path
import numpy as np

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'tools/tests')))
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs

def sample(lut,u,v):
    x=min(1,max(0,u))*64-.5;y=min(1,max(0,v))*128-.5
    ix,iy=math.floor(x),math.floor(y)
    # D3D11 sampler interpolation fractions use eight fractional bits on the
    # hardware oracle. Floating interpolation is a different reference near
    # high-contrast neighbouring LUT rows, so preserve that sampler precision.
    fx,fy=round((x-ix)*256)/256,round((y-iy)*256)/256
    return sum(lut[max(0,min(127,iy+b)),max(0,min(63,ix+a))]*(fx if a else 1-fx)*(fy if b else 1-fy)
               for b in range(2) for a in range(2))

def main():
    source=_project_path(Path('E:/A1/weapons/render_globals_latest_20261006'))
    raw=(source/'global_textures/80C0CF5B.pixels.bin').read_bytes()
    lut=np.frombuffer(raw,'<f2').astype(np.float32).reshape(128,64,4)
    pixel=(source/'materials/80C0D058_Pixel.bin').read_bytes()
    vertex=compile_vs('''struct Out {float4 a:TEXCOORD0;float4 b:TEXCOORD1;float4 uv:TEXCOORD2;float4 p:SV_POSITION;};
Out main(float4 input:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p,0,1);o.a=0;o.b=input;o.uv=float4(.5,.5,0,0);return o;}''')
    sampler=struct.pack('<4IfII6f',20,3,3,3,0,1,1,0,0,0,0,0,0)
    oracle=Oracle();cases=[];base=np.array([.13,.28,.46],dtype=np.float32)
    try:
        for index in [-1,0,54,127]:
            fragment_alpha=(index+128.5)/256
            for mode,alpha in [('fragment_float',fragment_alpha),('unorm8',round(fragment_alpha*255)/255)]:
                for nv in [0,.3,.7,1]:
                    for metal in [0,.4,1]:
                        view=np.array([math.sqrt(max(0,1-nv*nv)),0,nv,0],dtype=np.float32)
                        got=oracle.draw(vertex,pixel,view.reshape(1,1,4),{}, {12:np.zeros((13,4),np.float32)}, {},size=(4,4),
                            scene_textures={0:[.5,.5,1,1],1:[*base,alpha],2:[metal,0,0,0],3:lut},scene_samplers={0:sampler,1:sampler})[2,2,:3]
                        row=(alpha*255-127.5)/128;lookup=sample(lut,nv*nv,row);lookup*=lookup
                        tinted=base*lookup[3] if alpha>.5 else base
                        f0=lookup[:3] if alpha>.5 else np.full(3,.04*(1-metal))
                        expected=tinted*metal+f0
                        cases.append(dict(index=index,alpha_storage=mode,stored_alpha=alpha,normal_view_dot=nv,metalness=metal,
                            lookup_uv=[nv*nv,max(0,min(1,row))],native_rgb=got.tolist(),expected_rgb=expected.tolist(),
                            max_error=float(abs(got-expected).max())))
    finally:oracle.close()
    maximum=max(c['max_error'] for c in cases)
    report=dict(status='passed' if maximum<2e-5 else 'failed',cases=cases,max_error=maximum,
        lut_pixels_sha256=hashlib.sha256(raw).hexdigest(),source_pixel_sha256=hashlib.sha256(pixel).hexdigest(),
        source='Latest render_globals.debug_specular_color 80C0D058 unmodified DXBC, named global IridescenceLookup 80C0CF5B',
        texture='Original half values expanded exactly to float32 for D3D11 oracle texture; no PNG or sRGB conversion',
        scope='View-dependent material specular color and LUT address/filtering. Not final lighting, exposure, bloom or complete visual parity.')
    out=_project_path(ROOT/'build/requested-weapons-20261006/iridescence');out.mkdir(parents=True,exist_ok=True)
    (out/'native-consumer-report.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
    print(report['status'],len(cases),maximum)
    if report['status']!='passed':raise SystemExit(1)

if __name__=='__main__':main()
