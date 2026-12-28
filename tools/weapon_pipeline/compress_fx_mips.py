"""Offline only. Encode complete existing FX mip chains. Never generate missing mips."""
import argparse, hashlib, json, struct
from pathlib import Path

import numpy as np
from shared_textures import image_content
import ispc_texcomp as tex
import texture2ddecoder as decoder

def encode(assets, t, profile):
    w,h=t['width'],t['height']
    if min(w,h)<32 or max(w,h)>4*min(w,h):
        return None, 'small or lookup'
    if len(t['mips']) != max(w,h).bit_length():
        return None, 'partial chain'
    blocks=[]
    worst=0
    mean=0.
    for level,mip in enumerate(t['mips']):
        path=assets.parent/mip['asset']
        assert path.resolve().is_relative_to(assets.resolve())
        im,digest=image_content(path)
        # Early nanite/remnant profiles use the encoded PNG digest.
        assert digest==mip['content_sha256'] or hashlib.sha256(path.read_bytes()).hexdigest()==mip['content_sha256']
        with im:
            width,height=im.size
            assert (width,height)==(max(1,w>>level),max(1,h>>level))
            pixels=np.asarray(im)
        pw,ph=(width+3)&~3,(height+3)&~3
        padded=np.pad(pixels,((0,ph-height),(0,pw-width),(0,0)),mode='edge')
        b=tex.compress_blocks_bc7(tex.RGBASurface(padded.tobytes(),pw,ph),profile)
        assert len(b)==pw*ph
        decoded=np.frombuffer(decoder.decode_bc7(b,pw,ph),np.uint8).reshape(ph,pw,4)[:height,:width,[2,1,0,3]]
        diff=np.abs(decoded.astype(np.int16)-pixels)
        worst=max(worst,int(diff.max()))
        mean=max(mean,float(diff.mean(axis=(0,1)).max()))
        if worst>8 or mean>1.5 or np.any((pixels[:,:,3]==0)&(decoded[:,:,3]!=0)):
            return None, 'precision or transparency'
        blocks.append(b)
    fmt=99 if t['srgb'] else 98
    header=b'DDS '+struct.pack('<36I',124,0xA1007,h,w,len(blocks[0]),0,len(blocks),*([0]*11),
          32,4,0x30315844,*([0]*5),0x401008,0,0,0,0,fmt,3,0,1,0)
    return header+b''.join(blocks),dict(max_error=worst,worst_channel_mean=mean,mips=len(blocks),
         rgba_bytes=sum(m['width']*m['height']*4 for m in t['mips']),block_bytes=sum(map(len,blocks)))

def main(paths, write=False):
    assets=Path(__file__).resolve().parents[2]/'src/main/resources/assets'
    profile=tex.BC7EncSettings.from_profile('alpha_slow')
    cache={}
    report={}
    updated={}
    for path in paths:
        assert path.name.endswith(('_perk_particles.json','_projectile_effects.json'))
        source=path.read_bytes()
        data=json.loads(source)
        edits=0
        for layer in data['layers']:
            textures=layer['textures']
            bindings=layer.get('blocks') or [None]*len(textures)
            for i,t in enumerate(textures):
                if bindings[i]:continue
                key=(t['srgb'],tuple(m['content_sha256'] for m in t['mips']))
                if key not in cache:
                    data_bytes,stats=encode(assets,t,profile)
                    digest=hashlib.sha256(data_bytes).hexdigest() if data_bytes else None
                    if digest:
                        target=assets/'destiny2_shared/native_fx_blocks'/(digest+'.dds')
                        if target.exists():assert target.read_bytes()==data_bytes
                        elif write:target.write_bytes(data_bytes)
                    cache[key]=digest
                    report[str(key[0])+'-'+key[1][0]]=stats
                if cache[key]:
                    bindings[i]='destiny2_shared:native_fx_blocks/'+cache[key]+'.dds'
                    edits+=1
            if any(bindings):layer['blocks']=bindings
        if edits:
            updated[path.name]=edits
            if write:
                assert path.read_bytes()==source
                text=json.dumps(data,separators=(',',':'),ensure_ascii=False)
                path.write_bytes((text+('\n' if source.endswith(b'\n') else '')).encode())
    return dict(changed=updated,chains=report)

if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('profiles',type=Path,nargs='+')
    parser.add_argument('--write',action='store_true')
    args=parser.parse_args()
    print(json.dumps(main(args.profiles,args.write)))
