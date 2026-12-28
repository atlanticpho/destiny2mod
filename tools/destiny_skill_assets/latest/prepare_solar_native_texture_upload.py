"""Prepare every owned original mip and decode BC4 volumes for legal GL3D upload.

This is resource decoding, not a shader, VM, render or effect evaluation.
Original compressed bytes remain pinned and no pixels are previewed.
"""
import argparse,struct
from fractions import Fraction
from pathlib import Path
import prepare_solar_grenade_field_owner as base


def bc4_volume(raw,width,height,depth):
    blocks_x=(width+3)//4;blocks_y=(height+3)//4
    if len(raw)!=blocks_x*blocks_y*depth*8:raise ValueError('Original BC4 volume extent differs')
    output=bytearray(width*height*depth*4)
    for z in range(depth):
        for by in range(blocks_y):
            for bx in range(blocks_x):
                at=((z*blocks_y+by)*blocks_x+bx)*8;a,b=raw[at:at+2]
                endpoint=[Fraction(a,255),Fraction(b,255)]
                if a>b:values=endpoint+[Fraction((7-i)*a+i*b,7*255)for i in range(1,7)]
                else:values=endpoint+[Fraction((5-i)*a+i*b,5*255)for i in range(1,5)]+[Fraction(0),Fraction(1)]
                bits=[struct.pack('<f',float(value))for value in values]
                selectors=int.from_bytes(raw[at+2:at+8],'little')
                for py in range(4):
                    for px in range(4):
                        x=bx*4+px;y=by*4+py
                        selector=(selectors>>(3*(py*4+px)))&7
                        if x<width and y<height:
                            target=((z*height+y)*width+x)*4;output[target:target+4]=bits[selector]
    return bytes(output)


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,action='append',required=True)
    p.add_argument('--out',type=Path,required=True);p.add_argument('--item',type=int,default=2216698406)
    p.add_argument('--cube-tag',action='append',default=[],help='Exact material-selected CUBE tag; not inferred from array length')
    a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh texture source upload preparation required')
    a.out.mkdir(parents=True);rows=[]
    for source in a.source:
        for row in base.read(source)['rows']:
            raw=base.raw(row['native_payload']['path']);offset=0;decoded=bytearray();mips=[]
            fmt=row['DXGI_format'];block=8 if fmt in [72,80] else 16 if fmt in [83,98,99] else 0
            cube=row['tag'] in a.cube_tag
            if fmt not in [28,29,72,80,83,98,99]or row['array_size']!=(6 if cube else 1):raise ValueError('Unclosed owned texture format/array')
            if cube and (row['depth']!=1 or row['width']!=row['height']):raise ValueError('Actual selected cube shape differs')
            for mip in range(row['native_mip_count']):
                w=max(1,row['width']>>mip);h=max(1,row['height']>>mip);d=max(1,row['depth']>>mip)
                length=(((w+3)//4)*((h+3)//4)*d*block if block else w*h*d*4)*(6 if cube else 1)
                level=raw[offset:offset+length]
                if len(level)!=length:raise ValueError('Original mip bytes absent')
                part=dict(level=mip,width=w,height=h,depth=d,native_offset=offset,native_bytes=length)
                if fmt==80 and row['depth']>1:
                    decoded_level=bc4_volume(level,w,h,d)
                    part.update(upload_offset=len(decoded),upload_bytes=len(decoded_level));decoded+=decoded_level
                else:part.update(upload_offset=offset,upload_bytes=length)
                mips.append(part);offset+=length
            if offset!=len(raw)or offset!=row['data_size']:raise ValueError('Original native full mip extent differs')
            upload=row['native_payload'];storage='original_native'
            if decoded:
                path=a.out/(row['tag']+'.r32f_volume');path.write_bytes(decoded);upload=base.ref(path);storage='decoded_original_BC4_to_R32_FLOAT'
            rows.append(dict(tag=row['tag'],source_header=row['source_header'],original_native_payload=row['native_payload'],
                source_receipt=base.ref(source),width=row['width'],height=row['height'],depth=row['depth'],
                original_DXGI_format=fmt,original_mip_count=row['native_mip_count'],mips=mips,upload_payload=upload,
                upload_storage=storage,original_array_size=row['array_size'],source_dimension='Cube' if cube else '3D' if row['depth']>1 else '2D',
                source_Canvas_row0_is_GL_row0=True,no_vertical_flip=True,
                generated_mips=False,all_original_mips_preserved=True))
    base.save(a.out/'report.json',dict(item=a.item,tool=base.ref(__file__),rows=rows,textures=len(rows),
        decoded_BC4_volume_tags=[r['tag']for r in rows if r['upload_storage']!='original_native'],
        original_payload_layout_source=base.ref(base.ROOT/'tools/weapon_pipeline/export_texture_mips.ps1'),
        BC4_decode=dict(source='Khronos Data Format BC4 unsigned, exact rational endpoint weights then nearest float32',
            selector_bits='48bit littleendian, 3bit per texel xfast',slices='z major, row-major4x4 blocks per originalmip',
            resource_conversion_is_not_effect_formula_evaluation=True,original_sampler_hardware_rounding_unverified=True),
        primary_GL_references=[
            'https://registry.khronos.org/OpenGL/specs/gl/glspec46.core.pdf section8.7 RGTC3D restriction',
            'https://registry.khronos.org/OpenGL/extensions/ARB/ARB_texture_compression_bptc.txt',
            'https://registry.khronos.org/OpenGL/extensions/ARB/ARB_texture_compression_rgtc.txt'],
        source_only=True,resource_pixels_decoded=True,pixels_previewed=False,effect_formulas_evaluated=False,
        VM_run=False,GL_run=False,MC_run=False,shader_compiled=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(textures=len(rows),BC4_volumes=sum(r['upload_storage']!='original_native'for r in rows),GL_run=False))


if __name__=='__main__':main()
