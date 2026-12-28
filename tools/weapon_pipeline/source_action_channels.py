"""Named action curves consumed by native animation parameter kind 20.

Curves are distinct from skeletal control channels. Missing hashes remain
absent; they must not silently receive an authored blend value.
"""
import math
import struct
from inspect_clips import inspect
from source_layer_selection import typed_array


def describe(data, tag):
    header=inspect(data,tag)
    names=[f'{struct.unpack_from("<I",data,p)[0]:08X}'
           for p in typed_array(data,0x90,4,0x80800070)]
    if len(names)>32 or len(names)!=len(set(names)):
        raise ValueError('Unsupported action channel name table')
    scalar,vector=struct.unpack_from('<II',data,0x118)
    if scalar&vector or (scalar|vector)!=(1<<len(names))-1:
        raise ValueError('Action scalar/vector masks do not cover the names')
    blocks=[]
    for pointer,mask,kind in ((0x20,scalar,'scalar'),(0x28,vector,'vector')):
        relative=struct.unpack_from('<q',data,pointer)[0]
        if not relative:
            if mask:raise ValueError('Missing named action channel block')
            continue
        at=pointer+relative
        if at<0 or at+16>len(data):raise ValueError('Action codec pointer out of bounds')
        codec,count=struct.unpack_from('<2H',data,at)
        if count!=mask.bit_count():
            raise ValueError('Action codec/mask disagreement')
        blocks.append(dict(offset=at,pointer=pointer,codec=codec,kind=kind,
            channels=[i for i in range(len(names)) if mask>>i&1]))
    return dict(clip=tag,sha256=header['sha256'],frames=header['frames'],
        names=names,blocks=blocks,stream_mode_raw=header['mode_raw'],
        composition_mode_raw=header['composition_mode_raw'])


def compatible_copy(data, description):
    """Strict compatibility subset, preserving latest source bytes on disk."""
    result=bytearray(data)
    result[0x13c:0x13e]=data[0x140:0x142]
    for block in description['blocks']:
        at=block['offset']; count=len(block['channels'])
        if block['kind']=='scalar' and block['codec']==2:
            for off,stride,schema in ((0x10,2,0x80808B52),(0x30,4,0x8080000F),(0x40,4,0x8080000F)):
                if len(typed_array(data,at+off,stride,schema))!=count:
                    raise ValueError('Scalar action codec array size mismatch')
        elif block['kind']=='vector' and block['codec']==1:
            # Latest codec 1 adds range/offset arrays before the key map.
            # Unit-range curves can use unchanged SK2999 vector arithmetic.
            # Non-unit curves deliberately remain unsupported, not guessed.
            for off,expected in ((0x50,1.),(0x60,0.)):
                rows=typed_array(data,at+off,4,0x8080000F)
                if len(rows)!=count or any(struct.unpack_from('<f',data,p)[0]!=expected for p in rows):
                    raise ValueError('Non-unit vector action curve needs latest quantization adapter')
            keys=typed_array(data,at+0x70,2,0x80800006)
            if len(keys)!=count+1:raise ValueError('Unexpected vector action key-map size')
            struct.pack_into('<q',result,at+0x58,struct.unpack_from('<q',data,at+0x78)[0]+0x20)
        else:
            raise ValueError('Unsupported named action codec '+str((block['kind'],block['codec'])))
    return bytes(result)


class ActionChannelDecoder:
    def __init__(self, oracle):
        from unicorn.x86_const import UC_X86_REG_GS_BASE
        self.oracle=oracle
        oracle.uc.reg_write(UC_X86_REG_GS_BASE,0x60f00000)
        oracle.uc.mem_write(0x60f00010,struct.pack('<Q',0x70000000))

    def call(self,rva,args):
        from unicorn import x86_const as reg
        from native_original_oracle import BASE
        o=self.oracle
        o.uc.mem_write(o.STACK,struct.pack('<Q',o.STOP))
        o.uc.reg_write(reg.UC_X86_REG_RSP,o.STACK)
        for register,value in zip((reg.UC_X86_REG_RCX,reg.UC_X86_REG_RDX,
                                   reg.UC_X86_REG_R8,reg.UC_X86_REG_R9),args):
            o.uc.reg_write(register,value)
        # Instruction bounded; no per-sample watchdog-thread overhead.
        o.uc.emu_start(BASE+rva,o.STOP,count=100000)
        if o.uc.reg_read(reg.UC_X86_REG_RIP)!=o.STOP:
            raise ValueError('Native named-curve decoder exceeded instruction budget')
        return o.uc.reg_read(reg.UC_X86_REG_RAX)

    def sample(self,data,description,frame):
        from unicorn import x86_const as reg
        if not math.isfinite(frame):raise ValueError('Nonfinite action curve time')
        o=self.oracle; adapted=compatible_copy(data,description)
        o._load_source(adapted)
        o.uc.mem_write(o.OUTPUT,struct.pack('<128f',*([float('nan')]*128)))
        o.uc.reg_write(reg.UC_X86_REG_XMM1,int.from_bytes(struct.pack('<f',frame),'little'))
        self.call(0x1046c30,(o.SOURCE,0,32,o.OUTPUT))
        values=struct.unpack('<128f',o.uc.mem_read(o.OUTPUT,512))
        result={name:list(values[i*4:i*4+4]) for i,name in enumerate(description['names'])}
        if any(not math.isfinite(x) for v in result.values() for x in v):
            raise ValueError('Native action curve left an unsampled named channel')
        return result

    def lookup(self,data,description,input_hash,normalized_action_time):
        """Execute the native action-input lookup, including missing-hash failure.

        The active clip and normalized action time are explicit test inputs.
        Neither the lookup nor its curve decoder is replaced by a callback.
        """
        if not math.isfinite(normalized_action_time):raise ValueError('Nonfinite action time')
        o=self.oracle; o._load_source(compatible_copy(data,description))
        context=0x60e00000; activity=0x60e10000; name=0x60e11000
        b=bytearray(0x1130)
        struct.pack_into('<Q',b,0x210,o.SOURCE)
        struct.pack_into('<Q',b,0x10e8,activity)
        o.uc.mem_write(context,bytes(b))
        o.uc.mem_write(activity,bytes(0x100))
        o.uc.mem_write(activity+0x10,struct.pack('<f',normalized_action_time))
        o.uc.mem_write(name,struct.pack('<I',int(input_hash,16)))
        o.uc.mem_write(o.OUTPUT,struct.pack('<4f',*([float('nan')]*4)))
        found=bool(self.call(0x104f1f0,(context,name,o.OUTPUT,0))&255)
        if not found:return None
        result=list(struct.unpack('<4f',o.uc.mem_read(o.OUTPUT,16)))
        if not all(math.isfinite(x) for x in result):raise ValueError('Unsampled native action input')
        return result


def export(root,oracle_directory,output):
    from pathlib import Path
    import sys
    from source_motion import read,write
    sys.path.insert(0,str(oracle_directory))
    from native_original_oracle import OriginalOracle,IMAGE_SHA256
    root=Path(root); decoder=ActionChannelDecoder(OriginalOracle())
    routes=read(root/'converted/source_action_layer_routes.json')
    tags=set()
    for action in routes['actions']:
        for variant in action['variants']:
            for choice in variant['choices']:
                tags.add(choice['clip'])
                for layer in choice['clip_layers']:
                    tags.update(n['clip'] for n in layer['nodes'])
    clips=[]
    for tag in sorted(tags):
        try:
            paths=[p for folder in ('player_motion','player_layers')
                if (p:=root/'source'/folder/'raw'/(tag+'.bin')).is_file()]
            if not paths:raise ValueError('Referenced clip has not been extracted')
            data=paths[0].read_bytes()
            if any(p.read_bytes()!=data for p in paths[1:]):raise ValueError('Conflicting owned source bytes')
            row=describe(data,tag)
            # Quarter-frame samples retain phase; they are not a guessed
            # controller for when the owning action starts or stops.
            frames=[i/4 for i in range((row['frames']-1)*4+1)]
            row['samples']=[dict(frame=t,values=decoder.sample(data,row,t)) for t in frames]
            middle=row['samples'][len(frames)//2]
            for name in row['names']:
                found=decoder.lookup(data,row,name,middle['frame']/row['frames'])
                if found!=middle['values'][name]:raise ValueError('Native action-input lookup differs from sampled curve')
            absent=next(f'{n:08X}' for n in range(len(row['names'])+1) if f'{n:08X}' not in row['names'])
            if decoder.lookup(data,row,absent,0.) is not None:
                raise ValueError('Native action-input lookup accepted an absent hash')
            row['native_lookup_checked']=True
            row['status']='decoded_compatibility'
        except (ValueError,struct.error) as error:
            row=dict(clip=tag,status='unresolved',reason=str(error))
        clips.append(row)
        print(tag,row['status'],flush=True)
    result=dict(schema=1,clips=clips,backend_sha256=IMAGE_SHA256,
        consumer_functions=['0104F1F0','01050BD0','01046C30'],
        latest_executable_parity_verified=False,runtime_installed=False)
    write(output,result)
    return result


if __name__=='__main__':
    import argparse
    from pathlib import Path
    from collections import Counter
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('root',type=Path);p.add_argument('--oracle',type=Path,required=True)
    p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();result=export(a.root,a.oracle,a.output)
    print(dict(Counter(c['status'] for c in result['clips'])))
