"""Offline, same-resolution model color surfaces. Run after compile_textures.
Requires Pillow, numpy, ispc_texcomp 1.0.1 and texture2ddecoder 1.0.6.
Then run model_delivery.py to publish the DDS bindings and enemy previews.
"""
import hashlib,json,struct,os,concurrent.futures
from pathlib import Path
from PIL import Image
import ispc_texcomp as tex
import texture2ddecoder as decode
import numpy as np

ROOT=Path(__file__).resolve().parents[2]
BUNDLE=ROOT/'src/modelBlocks'
TARGET=BUNDLE/'resources/assets/destiny2mod/model_blocks'
SRC=ROOT/'src/main/resources/assets/destiny2mod'
OPT=ROOT/'src/optimized/resources/assets/destiny2mod'
sha=lambda b: hashlib.sha256(b).hexdigest()
def discover():
    outputs=json.loads((ROOT/'src/optimized/outputs.json').read_bytes())
    def resolve(path):
        return (OPT if 'assets/destiny2mod/'+path in outputs else SRC)/path
    names=set()
    for f in (SRC/'armor_models').rglob('*.json'):
        obj=json.loads(resolve(f.relative_to(SRC).as_posix()).read_bytes())
        for k in ('texture','emissive_texture'):
            id=obj.get(k,'')
            if id.startswith('destiny2mod:textures/armor/') and id.endswith('.png'):
                names.add(id.split(':')[1])
    for group in ('npc','pike','fallen','cabal'):
        for f in (SRC/'textures/entity'/group).rglob('*.png'):
            if not f.stem.endswith(('_n','_s','_mask','_normal','_roughness','_metallic')):
                names.add(f.relative_to(SRC).as_posix())
    for f in (SRC/'textures/entity/sparrow').glob('*.png'):
        if not f.stem.endswith(('_n','_s')):names.add(f.relative_to(SRC).as_posix())
    for f in (SRC/'textures/skill_meshes').glob('*.png'):
        if not f.stem.endswith(('_n','_s','_normal','_mask','_control')) and not f.stem.startswith('80'):
            names.add(f.relative_to(SRC).as_posix())
    for name in sorted(names):
        p=resolve(name)
        if p.exists():yield name,p

def blocks(raw):
    h,w,_=raw.shape
    return raw.reshape(h//4,4,w//4,4,4).transpose(0,2,1,3,4).reshape(-1,4,4,4)
def encode(raw):
    src=blocks(raw)
    opaque=np.all(src[:,:,:,3]==255,axis=(1,2))
    result=np.empty((len(src),16),np.uint8)
    # Only color can be quantized. On cutout blocks keep alpha as a
    # separate scalar, never rotate it into a color endpoint.
    for mask,profile in [(opaque,tex.BC7EncSettings.from_profile('veryfast')),
                         (~opaque,tex.BC7EncSettings([False,False,True,False],[2]*8,True,0,0,0,3,2,4))]:
        indices=np.flatnonzero(mask)
        for start in range(0,len(indices),65536):
            ix=indices[start:start+65536]
            data=src[ix]
            if len(ix)%64:data=np.pad(data,((0,-len(ix)%64),(0,0),(0,0),(0,0)),mode='edge')
            pixels=data.reshape(-1,64,4,4,4).transpose(0,2,1,3,4).tobytes()
            out=tex.compress_blocks_bc7(tex.RGBASurface(pixels,256,len(data)//16),profile)
            result[ix]=np.frombuffer(out,dtype=np.uint8).reshape(-1,16)[:len(ix)]
    # Mode 6 shares one low bit across RGBA per endpoint. Pin that bit
    # to 1 on opaque blocks, then independently validate decoded alpha.
    mode6=opaque & ((result[:,0]&127)==64)
    result[mode6,7]|=128
    result[mode6,8]|=1
    return result.tobytes()

def refine(raw,payload):
    # Use the expensive partition search only where the quick encoding
    # missed a high contrast feature. Choose independently for each 4x4.
    h,w=raw.shape[:2]
    result=np.frombuffer(payload,np.uint8).reshape(-1,16).copy()
    for row in range(0,h,128):
        lines=min(128,h-row)
        section=result[row*w//16:(row+lines)*w//16]
        pixels=blocks(raw[row:row+lines])
        decoded=blocks(np.frombuffer(decode.decode_bc7(section.tobytes(),w,lines),np.uint8).reshape(lines,w,4))
        def score(s,b):
            d=np.abs(s[:,:,:,:3].astype(np.int16)-b[:,:,:,2::-1])
            d[s[:,:,:,3]==0]=0
            maximum=d.max(axis=(1,2,3)).astype(np.int64)
            cost=maximum*maximum*8+np.square(d,dtype=np.int32).sum(axis=(1,2,3))
            cost[np.any(s[:,:,:,3]!=b[:,:,:,3],axis=(1,2))]=1<<48
            return cost
        best=score(pixels,decoded)
        ix=np.flatnonzero(best>=8*16**2)
        if not len(ix):continue
        data=pixels[ix]
        if len(ix)%64:data=np.pad(data,((0,-len(ix)%64),(0,0),(0,0),(0,0)),mode='edge')
        surface=tex.RGBASurface(data.reshape(-1,64,4,4,4).transpose(0,2,1,3,4).tobytes(),256,len(data)//16)
        # A zero-alpha gutter is invisible. A black gutter endpoint can
        # consume the color range of an entire cutout block. Try edge
        # extension using the block's own foreground, never change alpha.
        visible=data[:,:,:,3]!=0
        gutter=data.copy()
        mean=(data[:,:,:,:3]*visible[:,:,:,None]).sum(axis=(1,2))//np.maximum(visible.sum(axis=(1,2)),1)[:,None]
        gutter[:,:,:,:3]=np.where(visible[:,:,:,None],data[:,:,:,:3],mean[:,None,None,:])
        gutterSurface=tex.RGBASurface(gutter.reshape(-1,64,4,4,4).transpose(0,2,1,3,4).tobytes(),256,len(data)//16)
        for name in ('slow','alpha_slow','gutter') :
            if name=='gutter':
                compressed=tex.compress_blocks_bc7(gutterSurface,tex.BC7EncSettings([False,False,True,False],[4]*8,True,0,0,0,3,4,4))
            else:compressed=tex.compress_blocks_bc7(surface,tex.BC7EncSettings.from_profile(name))
            candidate=np.frombuffer(compressed,np.uint8).reshape(-1,16).copy()
            mode6=((candidate[:,0]&127)==64)&np.all(data[:,:,:,3]==255,axis=(1,2))
            candidate[mode6,7]|=128
            candidate[mode6,8]|=1
            decoded=blocks(np.frombuffer(decode.decode_bc7(candidate.tobytes(),256,len(data)//16),np.uint8).reshape(-1,256,4))
            cost=score(data,decoded)[:len(ix)]
            use=cost<best[ix]
            section[ix[use]]=candidate[:len(ix)][use]
            best[ix[use]]=cost[use]
    return result.tobytes()

def emission_masks():
    return {json.loads(f.read_bytes())['mask'].split(':',1)[1] for f in (SRC/'npc_emission').rglob('*.json')}

def mask_dds(im):
    # NpcEmissionLayer reads only t0.r and must not see BC7 quantization.
    w,h=im.size
    return b'DDS '+struct.pack('<36I',124,0x100f,h,w,w,0,1,*([0]*11),32,4,0x30315844,
                               *([0]*5),4096,0,0,0,0,61,3,0,1,0)+im.convert('RGBA').getchannel('R').tobytes()

def work(task):
    name,p,digest,is_mask=task
    with Image.open(p) as im:
        w,h=im.size
        info=dict(source=digest,width=w,height=h)
        if is_mask:
            data=mask_dds(im)
            (TARGET/(digest+'.dds')).write_bytes(data)
            return info|dict(format='R8',output=sha(data),size=len(data))
        if w*h<65536 or (w|h)&3 or im.mode not in ('RGB','RGBA'):
            return info|dict(skip='layout')
        raw=np.asarray(im.convert('RGBA'))
    return assess(raw,info,digest,encode(raw),True)

def assess(raw,info,digest,payload,retry):
    h,w=raw.shape[:2]
    decoded=np.frombuffer(decode.decode_bc7(payload,w,h),np.uint8).reshape(h,w,4)
    if not np.array_equal(raw[:,:,3],decoded[:,:,3]):return info|dict(skip='alpha')
    total=0;count=0;worst=0;large=0
    for y in range(0,h,128):
        s=raw[y:y+128];diff=np.abs(s[:,:,:3].astype(np.int16)-decoded[y:y+128,:,2::-1])
        diff=diff[s[:,:,3]!=0]
        if not diff.size:continue
        total+=int(np.square(diff,dtype=np.int32).sum())
        count+=diff.size;worst=max(worst,int(diff.max()));large+=int((diff>24).sum())
    if not count:return info|dict(skip='transparent')
    info.update(rms=round((total/count)**.5,4),max=worst,over24=round(large/count,7))
    if total>count*16 or worst>64 or large>count*.002:
        if retry:return assess(raw,info,digest,refine(raw,payload),False)
        return info|dict(skip='color')
    dds=b'DDS '+struct.pack('<36I',124,0x81007,h,w,len(payload),0,1,*([0]*11),32,4,0x30315844,*([0]*5),4096,0,0,0,0,98,3,0,1,0)+payload
    dest=TARGET/(digest+'.dds')
    tmp=dest.with_suffix('.tmp')
    tmp.write_bytes(dds);os.replace(tmp,dest)
    return info|dict(output=sha(dds),size=len(dds))

def main():
    TARGET.mkdir(parents=True,exist_ok=True)
    tasks={};keys={};masks=emission_masks()
    for name,p in discover():
        key=sha(p.read_bytes());keys[name]=key
        if tasks.setdefault(key,(name,p,key,name in masks))[3]!=(name in masks):
            raise ValueError('Conflicting mask and color usage '+name)
    rows={}
    print('model inputs',len(keys),'distinct',len(tasks),flush=True)
    with concurrent.futures.ProcessPoolExecutor(max_workers=5) as pool:
        jobs={pool.submit(work,t):k for k,t in tasks.items()}
        for job in concurrent.futures.as_completed(jobs):
            rows[jobs[job]]=job.result()
            if len(rows)%30==0:print(len(rows),sum('output' in r for r in rows.values()),flush=True)
    manifest=BUNDLE/'index.json'
    manifest.with_suffix('.tmp').write_text(json.dumps({k:rows[v] for k,v in keys.items()},sort_keys=True,indent=1)+'\n',encoding='utf8')
    os.replace(manifest.with_suffix('.tmp'),manifest)
    print('compiled',sum('output' in r for r in rows.values()))
def verify():
    rows=json.loads((BUNDLE/'index.json').read_bytes())
    src=dict(discover())
    if set(rows)!=set(src):raise ValueError('Model surface selection changed')
    seen=set()
    for name,entry in rows.items():
        p=src[name]
        if sha(p.read_bytes())!=entry['source']:raise ValueError('Changed PNG '+name)
        if 'skip' in entry:continue
        if entry['source'] in seen:continue
        seen.add(entry['source'])
        b=(TARGET/(entry['source']+'.dds')).read_bytes()
        w,h=entry['width'],entry['height']
        if entry.get('format')=='R8':
            with Image.open(p) as im:
                if name not in emission_masks() or sha(b)!=entry['output'] or mask_dds(im)!=b:
                    raise ValueError('Mask identity '+name)
            continue
        if sha(b)!=entry['output'] or len(b)!=148+w*h or b[:4]!=b'DDS ' or struct.unpack_from('<II',b,12)!=(h,w) or struct.unpack_from('<4I',b,128)!=(98,3,0,1):
            raise ValueError('DDS identity '+name)
        with Image.open(p) as im:
            if im.size!=(w,h):raise ValueError('Size '+name)
            raw=np.asarray(im.convert('RGBA'))
        decoded=np.frombuffer(decode.decode_bc7(b[148:],w,h),np.uint8).reshape(h,w,4)
        if not np.array_equal(raw[:,:,3],decoded[:,:,3]):raise ValueError('Alpha '+name)
        total=count=large=0
        for y in range(0,h,128):
            s=raw[y:y+128]
            delta=np.abs(s[:,:,:3].astype(np.int16)-decoded[y:y+128,:,2::-1])
            visible=delta[s[:,:,3]!=0]
            if visible.size and visible.max()>64:raise ValueError('Local color '+name)
            count+=visible.size
            total+=int(np.square(visible,dtype=np.int32).sum())
            large+=int((visible>24).sum())
        if not count or total>16*count or large>count*.002:raise ValueError('Color '+name)
    print(len(rows),'entries',len(seen),'verified model payloads')
if __name__=='__main__':
    import argparse
    args=argparse.ArgumentParser()
    args.add_argument('--verify',action='store_true')
    if args.parse_args().verify:verify()
    else:main()
