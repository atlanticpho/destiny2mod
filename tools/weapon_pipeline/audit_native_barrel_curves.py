"""Execute extracted latest barrel expressions through the old scalar VM adapter.

Verifies curve arithmetic, not latest binary field offsets or controller input
selection. Uses the actual source curves, including coefficient breakpoints.
"""
import argparse
import math
import struct
import hashlib
from pathlib import Path
from check_hud_graphics_native import NativeVm,IMAGE_SHA,ADAPTER
from hud_graphics import vector_evaluate
from source_motion import read,write
from source_barrel_recoil import fraction_provider


def audit(rows,image):
    vm=NativeVm(image);seen=set();sources=[];failures=[];count=0;maximum=0
    source_address,fixture=0x1a0000000,0x1b0000000
    vm.uc.mem_map(source_address,0x100000);vm.uc.mem_map(fixture,0x10000)
    vm.uc.mem_write(vm.base+0x2439c70,struct.pack('<Q',fixture))
    vm.uc.mem_write(fixture,struct.pack('<Q',fixture+0x100))
    vm.uc.mem_write(fixture+0x108,struct.pack('<Q',source_address))
    provider_cases=0;provider_seen=set()
    for row in rows:
        if row['status']!='decoded':continue
        curves=[(c,'previous_recoil_fraction') for c in row['fraction_provider_curves']]
        if row['recenter_rate_expression']:curves.append((row['recenter_rate_expression'],'native_clock'))
        curves += [(c,c['input_name']) for c in row.get('spring',{}).get('impulse_curves',{}).values()]
        curves += [(c,'native_clock') for c in row.get('spring',{}).get('cap_expressions',{}).values()]
        for curve,name in curves:
            key=(row['source_sha256'],curve['offset'])
            if key in seen:continue
            seen.add(key);samples={-.1,1.1,*[i/40 for i in range(41)]}
            for instruction in curve['instructions']:
                if instruction['opcode']==0x45:
                    for knot in curve['constants'][instruction['index']+4]:samples.update((knot-1e-6,knot,knot+1e-6))
                elif instruction['opcode']==0x46:
                    for vector in curve['constants'][instruction['index']+8:instruction['index']+10]:
                        for knot in vector:samples.update((knot-1e-6,knot,knot+1e-6))
            names=curve.get('inputs',[name]);case=dict(curve,inputs=[dict(hash=n) for n in names])
            sources.append(dict(component=row['component'],sha256=row['source_sha256'],offset=curve['offset'],inputs=name))
            for x in sorted(samples):
                # Extra inputs are explicit arithmetic fixtures, not inferred
                # gameplay values or defaults for the runtime exporter.
                values={n:x for n in names};native=vm.run(case,values);actual=vector_evaluate(curve['expression'],values);count+=1
                error=max(abs(a-b) for a,b in zip(actual,native));maximum=max(maximum,error)
                if not all(math.isfinite(a) and math.isfinite(b) and abs(a-b)<=1e-6*max(1,abs(b)) for a,b in zip(actual,native)):
                    failures.append(dict(component=row['component'],offset=curve['offset'],input=x,actual=actual,native=native))
        if row['source_sha256'] in provider_seen:continue
        provider_seen.add(row['source_sha256'])
        blob=Path(row['source_path']).read_bytes()
        if hashlib.sha256(blob).hexdigest()!=row['source_sha256']:raise ValueError('Provider source digest changed')
        if len(blob)>0x100000:raise ValueError('Provider fixture exceeds mapped resource')
        adapted=bytearray(blob)
        for curve in row['fraction_provider_curves']:
            at=curve['offset'];code_at=at+8+struct.unpack_from('<q',blob,at+8)[0]+16
            for instruction in curve['instructions']:
                op=instruction['opcode'];adapted[code_at+instruction['offset']]=ADAPTER.get(op,op)
        vm.uc.mem_write(source_address,bytes(adapted))
        # Rebase ONLY this getter's source view to the same typed curve group.
        # This explicitly adapts the versioned outer barrel offset, without
        # pretending the old and latest complete barrels have the same layout.
        source_offset=row['curve_group']['offset']-0x1068
        state=fixture+0x1000;output=fixture+0x2000;r=vm.reg
        vm.uc.mem_write(state,struct.pack('<IIQ',1,0,source_offset))
        for slot in range(4):
            for previous in (-.1,0,.1,.3,.5,.9,1,1.1):
                rsp=vm.stack+0xf0008;vm.uc.mem_write(rsp,struct.pack('<Q',vm.stop))
                for reg,value in ((r.UC_X86_REG_RCX,state),(r.UC_X86_REG_RDX,slot),(r.UC_X86_REG_R9,output),(r.UC_X86_REG_RSP,rsp)):
                    vm.uc.reg_write(reg,value)
                vm.uc.reg_write(r.UC_X86_REG_XMM2,int.from_bytes(struct.pack('<f',previous),'little'))
                vm.uc.emu_start(vm.base+0xcb6470,vm.stop,count=100000)
                if vm.uc.reg_read(r.UC_X86_REG_RIP)!=vm.stop or vm.uc.reg_read(r.UC_X86_REG_RAX)&255!=1:
                    raise ValueError('Native provider did not return success')
                native=struct.unpack('<f',vm.uc.mem_read(output,4))[0]
                actual=fraction_provider(row,slot,previous);provider_cases+=1
                if not math.isfinite(native) or abs(actual-native)>1e-6*max(1,abs(native)):
                    failures.append(dict(component=row['component'],slot=slot,previous=previous,actual=actual,native=native))
    return dict(curves=len(sources),cases=count,provider_cases=provider_cases,max_absolute_error=maximum,failures=failures,sources=sources,
                image_sha256=IMAGE_SHA,entry_rva='003B7A80',latest_opcode_adapter={f'{a:02X}':f'{b:02X}' for a,b in ADAPTER.items()},
                latest_native_execution_verified=False,full_controller_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('report',type=Path)
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();result=audit(read(a.report),a.image);write(a.output,result)
    print({k:result[k] for k in ('curves','cases','provider_cases','max_absolute_error')},'failures',len(result['failures']))
    if result['failures']:raise SystemExit(1)
