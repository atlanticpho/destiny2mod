"""Execute current source opcode19/67, independent of the AST implementation."""
import argparse,struct
from pathlib import Path
from current_pose_decoder import CurrentNativeIndex,IMAGE,IMAGE_SHA,BASE,unicorn,ux
from source_motion import write,sha
from reticle_material import decode,evaluate

def run(out):
    out=Path(out);out.mkdir(exist_ok=False,parents=True)
    n=CurrentNativeIndex(IMAGE,IMAGE_SHA);rows=[]
    for op,start,end in [(19,0x525111,0x525130),(67,0x526B2D,0x526B57)]:
        assert struct.unpack_from('<I',n.image,0x5277DC+op*4)[0]==start
        code=n.image[start:end]
        (out/f'op{op}.asm').write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}' for i in n.md.disasm(code,BASE+start))+'\n')
        for weight in (0.,.25,1.):
            a=[2.,4.,6.,8.];b=[10.,12.,14.,16.]
            u=unicorn.Uc(unicorn.UC_ARCH_X86,unicorn.UC_MODE_64);page=(BASE+start)&~4095
            u.mem_map(page,4096);u.mem_write(BASE+start,code);u.mem_map(0x100000,0x10000)
            u.reg_write(ux.UC_X86_REG_RBP,0x100000);u.reg_write(ux.UC_X86_REG_RDI,0x102020)
            u.reg_write(ux.UC_X86_REG_XMM12,int.from_bytes(struct.pack('<4f',*[weight]*4),'little'))
            u.mem_write(0x102000,struct.pack('<8f',*a,*b))
            u.reg_write(ux.UC_X86_REG_R15,0x103000);u.mem_write(0x103000,struct.pack('<8f',*a,*b))
            u.reg_write(ux.UC_X86_REG_RSI,0x104000);u.mem_write(0x104000,bytes([op,0]))
            u.emu_start(BASE+start,BASE+end,count=32)
            native=list(struct.unpack('<4f',bytes(u.mem_read(0x102000 if op==19 else 0x102020,16))))
            bytecode=[66,0,66,1,66,2,19,82,0] if op==19 else [66,2,67,0,82,0]
            vm=decode(dict(tfx_bytecode=bytecode,tfx_constants=[a,b,[weight]*4]));translated=evaluate(vm['outputs']['0']['expression'],{})
            assert native==translated==[x+(y-x)*weight for x,y in zip(a,b)],(op,weight,native,translated)
            rows.append(dict(opcode=op,weight=weight,native=native,translated=translated))
    write(out/'report.json',dict(source_image_sha256=IMAGE_SHA,decoder_sha256=sha(Path(__file__).with_name('reticle_material.py').read_bytes()),cases=rows,passed=True))
    print('CURRENT_TFX_LERP_PASS',len(rows))
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('out');run(p.parse_args().out)
