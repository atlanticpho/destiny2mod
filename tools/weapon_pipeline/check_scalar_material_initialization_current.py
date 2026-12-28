"""Execute unmodified current scalar init/getter with owned source handles.

The resource table is an explicit offline loader fixture. The scalar read and
initialization are original instructions, with no scalar read hook or MC draw.
"""
import argparse
import struct
from pathlib import Path
from unicorn import x86_const as x
from audit_bow_current_native_inputs import GetterOracle
from divinity_current_native_index import CurrentNativeIndex, BASE
from source_scalar_material_inputs import discover
from source_object_channels import load
from source_motion import write, sha


def run(roots,out):
    out=Path(out);out.mkdir(parents=True,exist_ok=True)
    index=CurrentNativeIndex();oracle=GetterOracle(index);u=oracle.u
    source=0x40000000;u.mem_map(source,0x200000)
    registry=source+0x180000;package_table=source+0x100000
    # The source init first resolves rcx's resource handle, then copies its
    # +0x40 default into runtime+0x20. All intermediate loads execute natively.
    global_rva=0x3019600
    u.mem_write(BASE+global_rva,struct.pack('<Q',registry))
    u.mem_write(registry,struct.pack('<Q',package_table))
    cases=[]
    for root in map(Path,roots):
        profile=discover(root,load(root))
        for p in profile['properties']:
            blob=(root/'source/raw'/(p['component']+'.bin')).read_bytes()
            handle=int(p['component'],16);signed=handle if handle<0x80000000 else handle-0x100000000
            shifted=signed>>13;package=(((shifted|0x0ffc0000)&0xffffffff)>>18)&(shifted&0xffff)
            entry=handle&0x1fff;descriptor=package_table+package*64
            table=source;resource=table+entry*0x100
            u.mem_write(descriptor+8,struct.pack('<Q',table));u.mem_write(descriptor+0x30,struct.pack('<Ii',0x100,0))
            u.mem_write(resource,blob)
            runtime=oracle.heap
            u.mem_write(runtime,blob[p['runtime_offset']:p['runtime_offset']+48])
            def call(rva):
                rsp=oracle.stack+0xf008;u.mem_write(rsp,struct.pack('<Q',oracle.stop));u.reg_write(x.UC_X86_REG_RSP,rsp)
                u.reg_write(x.UC_X86_REG_RCX,runtime);u.reg_write(x.UC_X86_REG_RDX,oracle.heap+0x1000)
                u.emu_start(BASE+rva,oracle.stop,count=1000)
                if u.reg_read(x.UC_X86_REG_RIP)!=oracle.stop:raise AssertionError('Original scalar did not return')
            # Nonzero poison ensures this tests original initialization rather
            # than observing an already zero runtime allocation.
            u.mem_write(runtime+0x20,struct.pack('<f',77.0));call(0x1649BD0);call(0x16CAD70)
            bits=list(struct.unpack('<4I',u.mem_read(oracle.heap+0x1000,16)))
            expected=int(p['initial_bits'],16)
            if bits!=[expected]*4:raise AssertionError('Original scalar initializer differs from source default')
            cases.append(dict(root=root.as_posix(),hash=p['hash'],source_sha256=sha(blob),
                definition_offset=p['definition_offset'],runtime_offset=p['runtime_offset'],
                bits=[f'{v:08X}' for v in bits],loader_handle_executed=True))
    report=dict(status='passed',current_image_sha256=index.sha256,cases=cases,
        original_initializer_and_getter_executed=True,resource_loader_is_controlled_fixture=True,
        scalar_read_stubbed=False,live_writer_recovered=False)
    write(out/'report.json',report);print('SCALAR_CURRENT_INITIALIZATION',len(cases),'PASS');return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('roots',nargs='+');p.add_argument('--out',required=True);a=p.parse_args();run(a.roots,a.out)
