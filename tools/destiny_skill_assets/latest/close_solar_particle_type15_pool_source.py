"""Freeze the actual type15 callbacks and shared-pool adapter; no callbacks run."""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from trace_solar_grenade_geometry_upload import CurrentNativeIndex,IMAGE,IMAGE_SHA,BASE
from capstone import x86 as cx


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh type15 pool source receipt required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);last=None;slots={};functions={}
    for ins in n.md.disasm(n.image[0x50A50:0x50CAE],BASE+0x50A50):
        operands=ins.operands
        if ins.mnemonic=='lea'and operands[0].type==cx.X86_OP_REG and operands[0].reg==cx.X86_REG_RAX and operands[1].type==cx.X86_OP_MEM and operands[1].mem.base==cx.X86_REG_RIP:
            last=ins.address+ins.size+operands[1].mem.disp-BASE
        elif ins.mnemonic=='mov'and operands[0].type==cx.X86_OP_MEM and operands[0].mem.base==cx.X86_REG_RIP and operands[1].type==cx.X86_OP_REG and operands[1].reg==cx.X86_REG_RAX:
            destination=ins.address+ins.size+operands[0].mem.disp-BASE;offset=destination-0x3A8AF10
            if offset in (8,16,24,0x70,0x78,0x80,0x88):slots[f'{offset:02X}']=f'{last:08X}'
    expected={'08':'00212F60','10':'00213800','18':'002137C0','70':'00213A20','78':'00212890','80':'00213580','88':'0007D070'}
    if slots!=expected:raise ValueError('Actual type15 callback registration differs')
    for rva in [0x50A50,0x212F60,0x213800,0x2137C0,0x212890,0x213580,0x213A20,0x212A80,0x77BA80]:
        path=a.out/'functions'/f'{rva:08X}.asm';n.dump(rva,path);functions[f'{rva:08X}']=base.ref(path)
    for start,end in [(0x390E70,0x390E78),(0x7D070,0x7D073)]:
        path=a.out/'functions'/f'{start:08X}.asm';instructions=list(n.md.disasm(n.image[start:end],BASE+start))
        if instructions[-1].mnemonic!='ret':raise ValueError('Actual frame getter/no-op leaf differs')
        path.write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n',encoding='utf8')
        functions[f'{start:08X}']=base.ref(path)
    java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render';snapshots={}
    for name in ['NativeSolarParticleType15Pool.java','NativeSolarRenderResources.java','NativeSolarIndexPool.java']:
        path=a.out/name;path.write_bytes(base.raw(java/name));snapshots[name]=dict(current=base.ref(java/name),frozen=base.ref(path))
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(IMAGE),
        registry=dict(initializer='00050A50',table='03A8AF10',type=15,callbacks=slots),native_functions=functions,
        source_classes=snapshots,
        create_fields={'0':'definition+0 prepare','4':'definition+4 raster','8':'definition+8','C':'u16 definition+C',
            'E':'u16 resolved sourceHandle10+10','10':'definition+14','14':'u16 resolved sourceHandle10+12',
            '16':'u8 definition+18','17':'u8 definition+19','18':'u8 definition+1A','19':'u8 definition+1B',
            '1C':'definition+1C','20':'definition+20','24':'definition+24 actual render pass index',
            '28':'resolved sourceHandle10+C !=FFFFFFFF','30':'390E70 actual frame collector address03AD6F50'},
        generic_publication='clear flags38 bit0/counts6[0],clear bit3/counts6[3],set actual pass24 bit/count1,write allocated typeHandle',
        destruction='213580->2993E0; dispatched by the one shared F6C970 renderer manager, not a private immediate path',
        rebuild='212F60: initialized pool299500 then2992E0;393060 shared GPU rebuild',
        stop='213800: occupied handles ascending2993E0;299350 reset;3932B0;775A20 actual immutable quaternion[0,0,0,1];771470',
        dispose='2137C0:7760C0;3924B0;AF5FF0;297B90 pool dispose',
        remaining=['actual type15 initialization registration/capacity/nameHash90 and writable source rebuild seed',
            '77BA80 exact typed creation definition and resolved handle10 providers',
            '390E70 frame collector connection to actual CPU arenas/prepare/raster',
            'shared GPU arena rebuild/stop/dispose backend; no empty callbacks',
            'full skill source runtime/scene assembly before device admission'],
        source_only=True,callbacks_executed=False,formulas_evaluated=False,Java_compiled=False,shader_compiled=False,
        native_executed=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,
        whole_skill_test_allowed=False,complete_skill=False))
    print(dict(type=15,callbacks=len(slots),source_only=True))


if __name__=='__main__':main()
