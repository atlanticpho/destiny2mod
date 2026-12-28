"""Import the actual overload particle mesh and three full material mip chains.
Run with the verified 245298 raw input folder and the beam profile as args.
The PTAG sphere is a physics attachment only and is not a display mesh.
"""
from pathlib import Path
import io,json,struct,sys,hashlib
from PIL import Image


def export(raw,profile):
    assets=profile.parents[2]
    def data(tag):return (raw/(tag+'.bin')).read_bytes()
    def u32(tag,i):return struct.unpack_from('<I',data(tag),i)[0]
    assert b'siphon_gun_overload_weakspot_core.pattern.tft' in data('80C30A22')
    for entity in ('80C3366E','80C3B9BB'):
        assert bytes.fromhex('80C37C3E')[::-1] in data(entity)
    for off,particle in ((9392,'80C37BFB'),(14784,'80C37C32')):
        assert u32('80C37C3E',off)==int(particle,16)
        assert data(particle)[40:48][::-1].hex().upper()=='2E864CCA3E970000'
    assert u32('80D89C95',64)==0x80D89C94
    assert u32('80D89C94',192)==0x80D89C91 and u32('80D89C94',208)==0x80D89C93
    assert u32('80C37C32',24)==0x80C37C2F
    assert data('80C33666')[:4]==b'DXBC'
    root='native_skills/burning_maul_sustain/source_run3'
    # Existing resources contain the exact bytes. No coupling to skill runtime.
    def binding(tag,path):
        contents=(assets/'destiny2mod'/root/path).read_bytes()
        assert contents==data(tag)
        return dict(resource='destiny2mod:'+root+'/'+path,sha256=hashlib.sha256(contents).hexdigest(),size=len(contents))
    model=json.loads((assets/'destiny2mod'/root/'model/80d89c94.json').read_text('utf-8-sig'))
    binding('80D89C94','model/80d89c94.bin')
    mesh=model['meshes'][0]
    assert mesh['input_layout_per_stage']==[12]*24 and mesh['parts'][0]['index_count']==5760
    field=dict(sequence='80C37C3E',particle='80C37C32',burst='80C37BFB',container='80D89C95',
        model='80D89C94',pixel='80C33666',material='80C37C2F',
        vertex=binding('80D89C90','model_buffer/80d89c91_payload.bin'),
        index=binding('80D89C92','model_buffer/80d89c93_payload.bin'),
        scale=model['source_model_scale'],translation=model['source_model_translation'],uv=model['source_UV_transform'],textures=[])
    for slot,(tag,tail) in enumerate([('80D8A398','80D8A399'),('80D89B1F','80D89B1E'),('80D8A32A','80D8A32B')]):
        header=data(tag)
        assert data('80C37C2F')[2912+24*slot:2920+24*slot]==data('80C37BF8')[2784+24*slot:2792+24*slot]
        fmt=u32(tag,4)
        assert fmt==(80 if slot==1 else 72)
        w,h=struct.unpack_from('<HH',header,34)
        chain=data(f'{u32(tag,60):08X}')+data(tail)
        assert len(chain)==u32(tag,0)
        mips=[];pos=0
        while True:
            n=((w+3)//4)*((h+3)//4)*8
            image=Image.frombytes('L' if fmt==80 else 'RGBA',(w,h),chain[pos:pos+n],'bcn',(4,'BC4') if fmt==80 else (1,'BC1'))
            pos+=n
            out=io.BytesIO();image.convert('RGBA').save(out,format='PNG')
            blob=out.getvalue();key=hashlib.sha256(blob).hexdigest()
            file=assets/'destiny2_shared/textures/by_content'/(key+'.png')
            if not file.exists():file.write_bytes(blob)
            assert file.read_bytes()==blob
            mips.append(dict(texture='destiny2_shared:by_content/'+key,content_sha256=key,
                             width=w,height=h,asset=file.relative_to(assets.parent).as_posix()))
            if w==h==1:break
            w=max(1,w//2);h=max(1,h//2)
        assert pos==len(chain)
        field['textures'].append(dict(**mips[0],mips=mips,tag=tag,srgb=fmt==72,wrap=[True,True],lod=[0,0,len(mips)-1,1]))
    o=json.loads(profile.read_text('utf8'))
    for k in ('field_mask_particle','field_mask_adapter','field_hull'):o.pop(k,None)
    o['field_model']=field
    o['field_adapter']='Original geometry1 model, UV, textures and mask operations. MC contact, timing, intensity, depth, sampler and target transform.'
    profile.write_text(json.dumps(o,ensure_ascii=False,separators=(',',':')),'utf8')


if __name__=='__main__':export(*map(Path,sys.argv[1:]))
