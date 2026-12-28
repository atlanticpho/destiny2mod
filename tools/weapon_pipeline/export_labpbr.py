"""Pack the existing source-derived weapon atlas into LabPBR 1.3 companions.

No painted roughness/metal masks: use the existing PlayerGear material bake.
Blender's roughness socket is perceptual roughness (GGX alpha = roughness^2).
LabPBR R is its complement; G is dielectric F0 or the generic metal code 255.
"""
import argparse
import hashlib
import json
from pathlib import Path
import numpy as np
from PIL import Image


def export(root):
    out=root/'converted';tex=out/'textures';dest=tex/'gun/uv'
    def load(name):return np.asarray(Image.open(tex/name).convert('RGBA'))
    normal=load('mountaintop_normal.png')
    rough=load('mountaintop_baked_rough.png')[...,0]
    metal=load('mountaintop_baked_metal.png')[...,0]
    emission=np.asarray(Image.open(dest/'mountaintop_emission.png').convert('RGBA'))
    color=np.asarray(Image.open(dest/'mountaintop.png').convert('RGBA'))
    if any(x.shape[:2]!=normal.shape[:2] for x in [rough,metal,emission,color]):
        raise ValueError('PBR atlas dimensions differ')
    n=np.full_like(normal,255)
    # Destiny's DirectX plate RG already uses Y-down. LabPBR B is AO,
    # NOT normal Z; A is height, NOT source texture transparency.
    n[...,:2]=normal[...,:2]
    n[normal[...,3]==0]=[128,128,255,255]
    s=np.zeros_like(normal)
    s[...,0]=255-rough
    s[...,1]=np.where(metal>=128,255,10) # Generic albedo-F0 metal / dielectric F0=.04.
    radiance=emission[...,:3].max(axis=2).astype(np.float32)/255
    radiance=np.where(radiance<=.04045,radiance/12.92,((radiance+.055)/1.055)**2.4)
    s[...,3]=np.rint(radiance*254).astype(np.uint8)
    # LabPBR's opaque sentinel means no emission. Using zero is also legal,
    # but hides all material channels in normal RGBA editors/previews.
    s[...,3][s[...,3]==0]=255
    s[color[...,3]==0]=[0,10,0,255]
    assembly=json.loads((out/'assembly_report.json').read_text(encoding='utf-8'))
    # Optical/emissive cards are not metal panels or engraved surfaces.
    layout=json.loads((out/'atlas_layout.json').read_text())
    for x,y,w,h in [assembly['body_lights']['atlas_rect'],layout['entities']['80CF79CD']]:
        n[y:y+h,x:x+w]=[128,128,255,255]
        s[y:y+h,x:x+w,0]=0;s[y:y+h,x:x+w,1]=10
    Image.fromarray(n).save(dest/'mountaintop_n.png')
    Image.fromarray(s).save(dest/'mountaintop_s.png')
    # Keep the existing non-Iris custom renderer's linear scalar maps available.
    Image.fromarray(rough).save(dest/'mountaintop_r.png')
    Image.fromarray(metal).save(dest/'mountaintop_m.png')
    preview=s.copy();preview[...,3]=255
    Image.fromarray(preview).save(tex/'mountaintop_s_channels_preview.png')
    report=dict(format='LabPBR 1.3',spec='https://shaderlabs.org/wiki/LabPBR_Material_Standard',
        size=list(Image.open(dest/'mountaintop.png').size),
        normal=dict(rg='source DirectX tangent-space normal XY',b='255: no additional AO (AO already in color bake)',a='255: no displacement source'),
        specular=dict(r='1 - baked perceptual roughness',g='metal>=0.5:255 generic metal; otherwise 10 dielectric F0',
                      b='0: no supplied porosity/SSS',a='linear source emission 1..254; 255 is the non-emissive sentinel'),
        used_pixels=dict(count=int((color[...,3]>127).sum()),
            smoothness_levels=int(len(np.unique(s[...,0][color[...,3]>127]))),
            metal_pixels=int(((s[...,1]==255)&(color[...,3]>127)).sum()),
            dielectric_pixels=int(((s[...,1]==10)&(color[...,3]>127)).sum())),
        mixed_metal_policy='threshold only at LabPBR packing; source scalar metal atlas retained in _m',
        source_material_limitations=json.loads((out/'bake_report.json').read_text()),
        files={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in dest.glob('mountaintop_[nsrm].png')})
    (out/'labpbr_report.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
    print('LabPBR 1.3:',report['size'],list(report['files']))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);export(p.parse_args().root)
