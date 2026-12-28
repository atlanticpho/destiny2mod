"""Check source primitive bindings against the pinned SK2999 CPU geometry code.

Executes the original SIMD initializers and line-art loop after expression
evaluation. Resource-manager image lookups are bypassed, retaining the image
container tag. Stops before GPU dispatch. This does not verify game states,
image variant selection, shader coverage, blending or the latest executable.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import math
import struct
from pathlib import Path
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from hud_graphics import evaluate, f32
from hud_program_links import checked_raw, graphic_program
from hud_primitives import parameters
from source_motion import read, write


class NativePrimitives(NativeVm):
    def __init__(self, image):
        super().__init__(image)
        from unicorn import UC_HOOK_CODE
        self.initializers=[]
        # These are original constant-copy leaf functions, not invented masks.
        for offset in range(0x61150,0x613b0,0x10):
            if bytes(self.uc.mem_read(self.base+offset,1)) in (b'\xcc',b'\xc3'):continue
            sp=self.stack+0xf0008
            self.uc.reg_write(self.reg.UC_X86_REG_RSP,sp)
            self.uc.mem_write(sp,struct.pack('<Q',self.stop))
            self.uc.emu_start(self.base+offset,self.stop,count=100)
            if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.stop:
                raise ValueError('Native SIMD initializer did not return')
            self.initializers.append(f'{offset:08X}')
        self.uc.hook_add(UC_HOOK_CODE,self._hook)

    def _hook(self,uc,address,size,opaque):
        a=address-self.base;r=self.reg
        if a==0x1649080:uc.emu_stop();return
        if a in (0x1647e67,0x1648c0d):
            uc.reg_write(r.UC_X86_REG_RAX,uc.reg_read(r.UC_X86_REG_R8)&0xffffffff)
            uc.reg_write(r.UC_X86_REG_RIP,self.base+(0x1647eeb if a==0x1647e67 else 0x1648c8a))
            return
        if a in (0x187e96a,0x187e97c,0x187e994):
            v=struct.unpack('<f',uc.reg_read(r.UC_X86_REG_XMM0).to_bytes(16,'little')[:4])[0]
            value=math.sqrt(v) if a==0x187e96a else math.floor(v) if a==0x187e97c else math.ceil(v)
            uc.reg_write(r.UC_X86_REG_XMM0,int.from_bytes(struct.pack('<4f',value,0,0,0),'little'))
            sp=uc.reg_read(r.UC_X86_REG_RSP);ret=struct.unpack('<Q',uc.mem_read(sp,8))[0]
            uc.reg_write(r.UC_X86_REG_RSP,sp+8);uc.reg_write(r.UC_X86_REG_RIP,ret)
        if a in (0x164dce4,0x164dd34):
            v=struct.unpack('<f',uc.reg_read(r.UC_X86_REG_XMM0).to_bytes(16,'little')[:4])[0]
            uc.mem_write(uc.reg_read(r.UC_X86_REG_RDX),struct.pack('<f',math.trunc(v)))
            uc.reg_write(r.UC_X86_REG_RIP,address+size)

    def packets(self,data,program,inputs,extent):
        u=self.uc;r=self.reg;sp=self.stack+0x80000;bp=sp+0x100
        origin=self.heap+0x4000;cache=self.heap+0x1000
        bindings=program['primitive_bindings']
        if bindings['status']!='decoded':raise ValueError('Unsupported primitive bindings')
        if len(data)>0xc000 or len(program['expressions'])>256 or len(bindings['primitives'])>16:
            raise ValueError('Program exceeds native fixture capacity')
        u.mem_write(sp,bytes(0x2000));u.mem_write(origin,data)
        u.mem_write(self.heap,struct.pack('<Q',cache))
        for i,row in enumerate(program['expressions']):
            value=evaluate(row,inputs,reference_extent=program['reference_extent'],viewport_extent=extent)
            u.mem_write(cache+i*16,struct.pack('<4f',*([value]*4)))
        for reg,value in [(r.UC_X86_REG_RSP,sp),(r.UC_X86_REG_RBP,bp),(r.UC_X86_REG_RDI,origin),
                          (r.UC_X86_REG_R11,self.heap),(r.UC_X86_REG_R10,0)]:u.reg_write(reg,value)
        u.mem_write(sp+0x40,struct.pack('<Q',self.heap));u.mem_write(sp+0x70,struct.pack('<Q',origin))
        for reg,value in [(r.UC_X86_REG_XMM7,0),(r.UC_X86_REG_XMM10,1)]:
            u.reg_write(reg,int.from_bytes(struct.pack('<4f',value,0,0,0),'little'))
        u.emu_start(self.base+0x1647c4d,self.base+0x1649080,count=100000)
        if u.reg_read(r.UC_X86_REG_RIP)!=self.base+0x1649080:raise ValueError('Geometry loop did not finish')
        count=struct.unpack('<Q',u.mem_read(bp+0x1420,8))[0]
        if count!=len(bindings['primitives']):raise ValueError('Primitive count differs from native')
        result=[]
        for i in range(count):
            raw=bytes(u.mem_read(((bp+0x41f)&~15)+128*i,128))
            result.append(dict(mirror=list(raw[:2]),symmetry=struct.unpack_from('<I',raw,4)[0],
                rotation_radians=struct.unpack_from('<f',raw,8)[0],image_container=struct.unpack_from('<I',raw,12)[0],
                rgba=struct.unpack_from('<4f',raw,16),origin=struct.unpack_from('<2f',raw,32),
                vertices=[struct.unpack_from('<2f',raw,40+j*8) for j in range(4)],
                uv=[struct.unpack_from('<2f',raw,72+j*8) for j in range(4)],
                kind=struct.unpack_from('<I',raw,104)[0],shader_parameters=struct.unpack_from('<4f',raw,112)))
        return result


def check(source,tags,image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    oracle=NativePrimitives(image);runs=[];failures=[];count=0
    for tag in sorted(set(tags)):
        data=checked_raw(source,tag,0x80803bc8)
        if data is None:raise ValueError(f'Missing program {tag}')
        program=graphic_program(source,tag)
        for extent in (720,1080):
            for case in (0,1):
                inputs={x['hash']:float(case) for e in program['expressions'] for x in e['inputs']}
                inputs.update(C29096C3=.02+case*.03,C4255DF6=.025+case*.01,**{'4EC47F43':1})
                rows=parameters(program,inputs,viewport_extent=extent)
                packets=oracle.packets(data,program,inputs,extent)
                def compare(index,field,expected,actual):
                    discrete=field in ('flags','primitive_kind')
                    if len(expected)!=len(actual) or any(a!=b if discrete else not math.isclose(a,b,abs_tol=2e-5,rel_tol=2e-5) for a,b in zip(expected,actual)):
                        failures.append(dict(program=tag,case=case,extent=extent,primitive=index,
                                             field=field,expected=expected,actual=actual))
                for i,(row,packet) in enumerate(zip(rows,packets)):
                    count+=1
                    compare(i,'primitive_kind',[int(row['kind']=='line_segment')],[packet['kind']])
                    compare(i,'flags',[int(row['mirror_x']),int(row['mirror_y']),row['symmetry_raw'],row['image_container']],
                            [*packet['mirror'],packet['symmetry'],packet['image_container']])
                    compare(i,'rotation',[f32(row['rotation_degrees']*f32(math.pi/180))],[packet['rotation_radians']])
                    compare(i,'opacity',[1,1,1,row['opacity']],packet['rgba'])
                    if program['primitive_bindings']['pixel_alignment_raw']==0:
                        compare(i,'origin',[math.floor(x)+.5 for x in row['origin']],packet['origin'])
                    if row['kind']=='radial_quad':
                        x,y=[f32(v+1) for v in row['expanded_half_extent']]
                        compare(i,'radial_vertices',[-x,-y,-x,y,x,y,x,-y],sum((list(p) for p in packet['vertices']),[]))
                    elif row['previous'] is None and row['following'] is None:
                        a,b=packet['vertices'][:2]
                        compare(i,'line_full_width_including_edge_padding',[abs(row['thickness']+4)],[math.dist(a,b)])
                runs.append(dict(program=tag,source_sha256=program['source_sha256'],viewport_extent=extent,
                                 case=case,inputs=inputs,parameters=rows,native_packets=packets))
    return dict(native_build='SK2999',native_image_sha256=IMAGE_SHA,
                entry_rva='01647C4D',stop_rva='01649080',simd_initializers=oracle.initializers,
                input_provenance='Synthetic test inputs, not recorded gameplay values',
                expression_provenance='Decoded scalar values injected into native expression cache',
                image_lookup_bypassed=True,gpu_dispatch_executed=False,
                latest_native_execution_verified=False,gameplay_state_binding_verified=False,
                primitive_cases=count,failures=failures,runs=runs)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source',type=Path)
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    p.add_argument('--extra-program',action='append',default=[]);a=p.parse_args()
    report=read(a.source/'hud_program_links.json')
    tags={g['tag'] for item in report['items'] for g in item['graphics_programs']};tags.update(a.extra_program)
    result=check(a.source,tags,a.image);write(a.output,result)
    print(dict(primitive_cases=result['primitive_cases'],runs=len(result['runs']),failures=result['failures']))
    if result['failures']:raise SystemExit(1)
