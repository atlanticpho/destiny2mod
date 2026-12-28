"""Preserve build-86657 live-image evidence for particle opcodes and blend descriptors.

Inputs are read-only section snapshots from the user's local offline executable.
No executable modifications or external renderer implementation are used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import struct
from pathlib import Path
import capstone
from grenade_vfx import ROOT,OUT,write

DEST=OUT/'engine_86657'


def main():
    snapshots=_project_path(ROOT/'build/native-d2-probe');text=(snapshots/'text-1000.bin').read_bytes();rdata=(snapshots/'rdata.bin').read_bytes()
    DEST.mkdir(exist_ok=True);digest=lambda b:hashlib.sha256(b).hexdigest()
    table=text[0x1274590-0x1000:0x1274590-0x1000+83*4]
    assert struct.unpack_from('<I',table,0x21*4)[0]==0x1272103
    assert struct.unpack_from('<I',table,0x29*4)[0]==0x127237a
    ranges=[('particle_dispatch',0x1271307,0x1271333),('particle_splat_x',0x1272103,0x1272121),
            ('particle_wander_call',0x127237a,0x127238f),('particle_bank_read',0x127347b,0x1273512),
            ('wander',0x3b7990,0x3b7a78),('particle_random',0x12733f2,0x127347b),
            ('particle_random_scale',0x12743ed,0x127440a),
            ('particle_stage_wrapper',0x12710d0,0x1271140),
            ('particle_birth_stages',0x11e7e00,0x11e7f8b),
            ('particle_extern_read',0x1273752,0x12737ba)]
    cs=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64);cs.detail=True
    records=[];constants={};relocations=[]
    for name,start,end in ranges:
        raw=text[start-0x1000:end-0x1000];(DEST/f'{name}.bin').write_bytes(raw)
        instructions=list(cs.disasm(raw,start));assembly='\n'.join(f'{i.address:08X} {i.mnemonic} {i.op_str}' for i in instructions)+'\n'
        (DEST/f'{name}.asm').write_text(assembly,encoding='ascii')
        records.append(dict(name=name,rva=start,bytes=len(raw),sha256=digest(raw)))
        if name!='wander':continue
        for i in instructions:
            for o in i.operands:
                if o.type==capstone.x86.X86_OP_MEM and o.mem.base==capstone.x86.X86_REG_RIP:
                    addr=i.address+i.size+o.mem.disp
                    raw_constant=rdata[addr-0x1b91000:addr-0x1b91000+16]
                    constants[f'{addr:08X}']=raw_constant.hex()
                    relocations.append(dict(instruction=i.address-start,size=i.size,disp_offset=i.disp_offset,constant=f'{addr:08X}'))
    (DEST/'particle_dispatch_table.bin').write_bytes(table)
    blends=rdata[0xb9810:0xb9810+90*132]
    for index in range(90):assert struct.unpack_from('<I',blends,index*132)[0]==index
    (DEST/'blend_states.bin').write_bytes(blends)
    report=dict(build='86657.20.08.23.1800.d2_rc',source='live sections of E:/OLDD2/111/destiny2.exe',
        executable_sha256=digest(_project_path(Path('E:/OLDD2/111/destiny2.exe')).read_bytes()),
        dispatch_table_rva=0x1274590,dispatch_table_sha256=digest(table),functions=records,
        constants=constants,wander_relocations=relocations,
        blend_table_rva=0x1c4a810,blend_table_sha256=digest(blends),blend_count=90,
        random=dict(opcode=0x3d,state_multiplier=0x19660d,state_increment=0x3c6ef35f,
            output_shift=16,scale_rva=0x1bce9b0,scale_bits=rdata[0x1bce9b0-0x1b91000:0x1bce9b4-0x1b91000].hex(),
            scale=struct.unpack_from('<f',rdata,0x1bce9b0-0x1b91000)[0],seed_binding_verified=False),
        stage_lengths=dict(program_offset=0x70,format='8 little-endian uint16 byte counts',
            birth_call_order=[6,2,3],names={'6':'particle random','2':'particle initialize','3':'generated position/velocity application'}),
        findings=['particle opcode 0x21 shufps xmm12,xmm12,0 replicates X to all lanes',
            'particle opcode 0x29 calls original pure SIMD Wander at RVA 0x3B7990',
            'same interpreter opcode 0x3E reads bank/register/field from three operand bytes',
            'blend descriptors recovered; inherited pass state selection still needs tracing'])
    write(DEST/'provenance.json',report);print(dict(functions=len(records),blend_states=90,particle_opcodes_confirmed=['21','29']))


if __name__=='__main__':main()
