"""Shadowkeep control-channel decoder, adapted from the local Walker research.
Codec 1 interpolation remains inferred; this does not evaluate a character rig.
"""
import struct
import numpy as np
from trace import array, u32
from catalog import DEFAULT_OUT
RAW = DEFAULT_OUT / "raw"

def codec3(b,p):
    version,ns,nr,nt=struct.unpack_from('<4H',b,p)
    assert version==3
    frames=u32(b,p+16)
    f=np.array(struct.unpack_from('<8f',b,p+20))
    assert frames>0 and np.isfinite(f).all()
    offsets=array(b,p+56,2)
    assert len(offsets)==frames*(ns+4*nr+3*nt)
    raw=np.array([struct.unpack_from('<H',b,o)[0] for o in offsets],dtype=float)
    # Range/offset interpretation is a working hypothesis, retained in output.
    scales=raw[:ns*frames].reshape(ns,frames)/65535*f[1]+f[0]
    rotations=raw[ns*frames:(ns+4*nr)*frames].reshape(nr,frames,4)/32767.5-1
    translations=raw[(ns+4*nr)*frames:].reshape(nt,frames,3)/65535*f[2:5]+f[5:8]
    norms=np.linalg.norm(rotations,axis=2)
    error=float(np.max(np.abs(norms-1))) if nr else 0
    assert error<0.0002,(p,error)
    assert all(np.isfinite(a).all() for a in [scales,rotations,translations])
    return dict(codec=3,frames=frames,counts=dict(scale=ns,rotation=nr,translation=nt),
                quantization_floats=f.tolist(),max_quaternion_norm_error=error,
                rotations_xyzw=rotations.tolist(),translations=translations.tolist(),scales=scales.tolist())

def values(b,o,fmt):
    n=struct.unpack_from('<I',b,o)[0]
    if not n:return np.array([],dtype=float if fmt=='f' else int)
    p=o+8+struct.unpack_from('<q',b,o+8)[0]+16
    return np.array(struct.unpack_from('<'+str(n)+fmt,b,p))

def packed_quat(raw):
    raw=np.asarray(raw,dtype=np.uint16)
    signed=raw.view(np.int16).astype(float)
    # W and Y have 16-bit signed precision; X uses 15 bits and stores Z's sign.
    w=signed[...,0]/32767
    x=(raw[...,1]&65534).astype(np.uint16).view(np.int16).astype(float)/32766
    y=signed[...,2]/32767
    z=np.sqrt(np.maximum(0,1-w*w-x*x-y*y)) * np.where(raw[...,1]&1,-1,1)
    return np.stack([x,y,z,w],axis=-1)

def decode_codec(b,p,frames):
    version,ns,nr,nt=struct.unpack_from('<4H',b,p)
    if version == 0:
        # Two verified 115-node clips use unpacked float4 arrays. Scale streams
        # are empty in this corpus, so do not infer their unobserved layout.
        if ns:
            raise ValueError('Codec 0 scale layout has not been verified')
        n=u32(b,p+16)
        assert n==frames
        rotations=np.array([struct.unpack_from('<4f',b,o) for o in array(b,p+40,16)])
        translations=np.array([struct.unpack_from('<4f',b,o) for o in array(b,p+56,16)])
        assert len(rotations)==nr*frames and len(translations)==nt*frames
        rotations=rotations.reshape(nr,frames,4)
        translations=translations.reshape(nt,frames,4)
        error=float(np.max(np.abs(np.linalg.norm(rotations,axis=-1)-1))) if nr else 0
        assert error<.0002,error
        assert np.isfinite(translations).all()
        return [np.empty((0,frames,1)),rotations,translations[:,:,:3]],dict(
            version=0,max_quaternion_norm_error=error,
            translation_fourth_component_values=np.unique(translations[:,:,3]).tolist())
    if version==3:
        c=codec3(b,p)
        return [np.array(c['scales']).reshape(ns,c['frames'],1),np.array(c['rotations_xyzw']).reshape(nr,c['frames'],4),np.array(c['translations']).reshape(nt,c['frames'],3)],dict(version=3)
    if version==2:
        n=struct.unpack_from('<I',b,p+16)[0];assert n==frames
        raw=values(b,p+24,'H');ranges=values(b,p+40,'f');offsets=values(b,p+56,'f')
        assert len(ranges)==len(offsets)==ns+nr*4+nt*3
        assert len(raw)==frames*len(ranges)
        result=[];start=0;parameter=0
        for count,width in [(ns,1),(nr,4),(nt,3)]:
            size=count*width
            data=raw[start:start+size*frames].reshape(count,frames,width)/65535
            data=data*ranges[parameter:parameter+size].reshape(count,1,width)+offsets[parameter:parameter+size].reshape(count,1,width)
            result.append(data);start+=size*frames;parameter+=size
        err=np.max(np.abs(np.linalg.norm(result[1],axis=-1)-1)) if nr else 0
        assert err<.0002,err
        return result,dict(version=2,max_quaternion_norm_error=float(err))
    assert version==1,version
    rot_tan,linear_tan=struct.unpack_from('<2f',b,p+8)
    dense=values(b,p+16,'H');curves=values(b,p+32,'H')
    times=values(b,p+48,'B');tangents=values(b,p+64,'B')
    ranges=values(b,p+80,'f');offsets=values(b,p+96,'f');starts=values(b,p+112,'h')
    assert len(starts)==ns+nr+nt+1 and len(ranges)==len(offsets)==ns+nt
    result=[[],[],[]];track=0;parameter=0;curve_count=0;dense_count=0
    consumed=[];t_used=[];v_used=[]
    for kind,count,width in [(0,ns,1),(1,nr,3),(2,nt,3)]:
        for _ in range(count):
            start=int(starts[track]);track+=1
            if start<0:
                at=-start-1;raw=dense[at:at+frames*width].reshape(frames,width)
                v_used.append((at,at+frames*width));dense_count+=1
                data=packed_quat(raw) if kind==1 else raw/32767
            else:
                assert start>0
                at=start-1;ti,tan,n=map(int,curves[at:at+3]);raw=curves[at+3:at+3+(n+1)*width].reshape(n+1,width)
                consumed.append((at,at+3+(n+1)*width));curve_count+=1
                key_times=np.r_[0,np.cumsum(times[ti:ti+n])]
                assert len(key_times)==n+1 and key_times[-1]==frames-1 and np.all(np.diff(key_times)>0),(p,track,key_times,frames)
                endpoints=packed_quat(raw) if kind==1 else raw/32767
                outwidth=4 if kind==1 else width
                tangent=tangents[tan:tan+n*outwidth].reshape(n,outwidth)
                t_used.append((tan,tan+n*outwidth))
                data=np.empty((frames,outwidth))
                for j in range(n):
                    a,z=map(int,key_times[j:j+2]);u=np.arange(z-a+1,dtype=float)[:,None]/(z-a)
                    delta=endpoints[j+1]-endpoints[j]
                    # The two header floats are retained as unknown metadata,
                    # not blindly used as tangent multipliers. Signed-square
                    # nibble reconstruction follows the related revised curve
                    # codec and yields much smaller rigid-link residuals on
                    # this corpus. This is still an inferred interpolation.
                    v0=(tangent[j]>>4)-7;v1=(tangent[j]&15)-7
                    m0=delta+v0*np.abs(v0)*(.3/49)
                    m1=delta+v1*np.abs(v1)*(.3/49)
                    data[a:z+1]=(2*u**3-3*u*u+1)*endpoints[j]+(u**3-2*u*u+u)*m0+(-2*u**3+3*u*u)*endpoints[j+1]+(u**3-u*u)*m1
            if kind!=1:
                data=data*ranges[parameter]+offsets[parameter];parameter+=1
            else:
                norms=np.linalg.norm(data,axis=-1)
                assert np.min(norms)>.8,(p,track,np.min(norms))
                data/=norms[:,None]
            result[kind].append(data)
    for ranges_used,expected in [(consumed,len(curves)),(v_used,len(dense)),(t_used,len(tangents))]:
        flat=[x for a,z in ranges_used for x in range(a,z)]
        assert sorted(flat)==list(range(expected)),(p,expected,len(flat))
    return [np.array(v).reshape(c,frames,w) for v,c,w in zip(result,[ns,nr,nt],[1,4,3])],dict(version=1,curved_tracks=curve_count,dense_tracks=dense_count,header_float_08=rot_tan,header_float_0c=linear_tan,interpolation_status='inferred signed-square Hermite; not verified against game decoder')

def decode(tag):
    b=(RAW/f'{tag}.bin').read_bytes();frames,nodes,span,mode=struct.unpack_from('<4H',b,0x13c)
    s=np.ones((frames,span,1));q=np.zeros((frames,span,4));q[:,:,3]=1;t=np.zeros((frames,span,3));diag=[]
    for ptr,maps in [(16,[0xa8,0xb8,0xc8]),(24,[0xd8,0xe8,0xf8])]:
        rel=struct.unpack_from('<q',b,ptr)[0]
        if not rel:continue
        streams,d=decode_codec(b,ptr+rel,1 if ptr==16 else frames);diag.append(d)
        for dest,data,off in zip([s,q,t],streams,maps):
            ids=values(b,off,'H').astype(int);assert len(ids)==len(data)
            dest[:,ids,:]=data.transpose(1,0,2)
    q/=np.linalg.norm(q,axis=-1)[...,None]
    assert all(np.isfinite(x).all() for x in [s,q,t])
    meta=dict(hash=tag,frames=frames,model_nodes=nodes,control_channels=span,mode_raw=mode,flags=struct.unpack_from('<I',b,0x118)[0],name_hash=f'{struct.unpack_from("<I",b,0x120)[0]:08X}',codecs=diag)
    return s,q,t,meta
