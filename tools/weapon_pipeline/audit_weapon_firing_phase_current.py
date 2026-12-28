"""Execute the current original weapon_firing getter and phase predicate.

The bounded writer fixture starts after the native authority/handle checks and
stops before notification. It executes the original predicate bytes, not a
replacement predicate or a made-up hold duration. This is not GPU acceptance.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import struct

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
import unicorn.x86_const as x

from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_interface_inputs import properties, attach_accessor
from source_motion import read, sha, write
from source_render_globals import package_identity

BLOCKS=((0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),
        (0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66))
HEAP, OWNER, OUTPUT, STACK = 0x60000000,0x60001000,0x60004000,0x60008000


def checked(path):
    data=path.read_bytes()
    if sha(data)!=read(path.with_suffix('.json'))['sha256'].lower():
        raise ValueError('Current source resource SHA mismatch: '+str(path))
    return data


def run(root,out):
    root=_project_path(Path(root));native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native)
    component=checked(_project_path(root/'../eyes-lock-20261010/current-source/raw/80CEDCE3.bin'))
    declaration=checked(_project_path(root/'../eyes-lock-20261010/current-targeting/raw/80CEA147.bin'))
    rows=properties(component,declaration,'80CEDCE3',{'59E4FF8D'})
    if len(rows)!=1 or rows[0]['accessor']!='80CEA563':
        raise ValueError('Current original weapon_firing provider changed')
    provider=attach_accessor(rows[0],checked(_project_path(root/'firing-getter/raw/80CEA563.bin')))
    identity=schemas.schema(provider['owner']['instance_schema'])
    descriptors={r['descriptor'] for r in identity['native_identities']}
    regs=[r for a,b in BLOCKS for r in registrations(native,a,b) if r['descriptor'] in descriptors]
    if len(regs)!=1 or provider['selector']!=9:
        raise ValueError('Current original firing method registration changed')
    method=regs[0]['methods'][provider['selector']]
    if int(method['callback'],16)!=BASE+0x6EB710:
        raise ValueError('Current original firing getter changed')
    expected={0x6EB723:'cmp byte ptr [rcx + 0x12f9], 0',
        0x6EE7EE:'test sil, sil',0x6EE7F3:'test r15b, 2',
        0x6EE7F9:'cmp byte ptr [r14 + 0x1a29], 1',
        0x6EE803:'movss xmm0, dword ptr [r14 + 0x1a2c]',
        0x6EE813:'cmp dword ptr [r14 + 0x1a40], r9d',
        0x6EE82B:'mov byte ptr [r14 + 0x12f9], al',
        0x6EE184:'movss xmm0, dword ptr [rsi + 0x1a2c]',
        0x6EE18C:'subss xmm0, dword ptr [rdx + 8]',
        0x6EE1DC:'movss dword ptr [rsi + 0x1a2c], xmm0',
        0x6EABE4:'call 0x1406e5470',
        0x6EABE9:'movss dword ptr [rsi + 0x1a2c], xmm0'}
    for address,assembly in expected.items():
        ins=next(native.md.disasm(native.image[address:address+16],BASE+address))
        if ins.mnemonic+' '+ins.op_str!=assembly:
            raise ValueError(f'Current firing consumer changed at {address:X}')
    u=Uc(UC_ARCH_X86,UC_MODE_64)
    u.mem_map(BASE,(len(native.image)+4095)&~4095);u.mem_write(BASE,native.image)
    u.mem_map(HEAP,0x10000)
    def stop(emu,address,size,context):
        if address in (BASE+0x6EE832,BASE+0x6EE863):emu.emu_stop()
    u.hook_add(UC_HOOK_CODE,stop)
    cases=[]
    for phase in range(6):
        for timer in (0.0,0.125,float('nan')):
            for count in (0,1,6):
                for flags in range(8):
                    predicted=bool(flags&3 or phase==1 and (timer!=0 or count!=0))
                    for previous in (False,True):
                        u.mem_write(OWNER,bytes(0x2000));u.mem_write(OUTPUT,bytes(16))
                        u.mem_write(OWNER+0x1A29,bytes([phase]))
                        u.mem_write(OWNER+0x1A2C,struct.pack('<f',timer))
                        u.mem_write(OWNER+0x1A40,struct.pack('<i',count))
                        u.mem_write(OWNER+0x12F9,bytes([int(previous)]))
                        for reg,value in ((x.UC_X86_REG_R14,OWNER),(x.UC_X86_REG_R15,flags),
                            (x.UC_X86_REG_RSI,flags&1),(x.UC_X86_REG_R9,0),(x.UC_X86_REG_XMM7,0)):
                            u.reg_write(reg,value)
                        u.emu_start(BASE+0x6EE7EE,BASE+0x6EE863,count=100)
                        stored=bool(u.mem_read(OWNER+0x12F9,1)[0])
                        if stored!=predicted:raise AssertionError('Original phase predicate differs')
                        # Execute the original output and validity instructions,
                        # excluding only prologue/cookie/return plumbing.
                        valid=bool(flags&4)
                        u.mem_write(OWNER+0x1228,bytes([0x20 if valid else 0]))
                        u.reg_write(x.UC_X86_REG_RCX,OWNER);u.reg_write(x.UC_X86_REG_RDX,OUTPUT)
                        u.reg_write(x.UC_X86_REG_RSP,STACK)
                        u.emu_start(BASE+0x6EB723,BASE+0x6EB763,count=100)
                        output=struct.unpack('<4f',u.mem_read(OUTPUT,16))
                        if output!=(float(predicted),)*4 or bool(u.reg_read(x.UC_X86_REG_RAX)&0xFF)!=valid:
                            raise AssertionError('Original firing scalar/validity differs')
                        cases.append(dict(phase=phase,remaining='NaN' if timer!=timer else timer,
                            shots=count,events=flags,previous=previous,original_stored=stored,
                            original_output=list(output),original_valid=valid))
    for rva in (0x6EB710,0x6EE6C0,0x6E5990,0x6EE150,0x6EA890,0x6E5470,0x6E9340):
        native.dump(rva,_project_path(root/f'native/firing-proof-{rva:08X}.asm'))
    result=dict(status='PASS',current_source=package_identity('E:/SteamLibrary/steamapps/common/Destiny 2'),
        native_image_sha256=native.sha256,provider=provider,native_identity=identity,registration=regs[0],
        getter=method,writer_rva='006EE6C0',actual_original_instruction_cases=len(cases),cases=cases,
        phase_formula='eventFlags & 3 != 0 OR (phase == 1 AND (remaining != 0 OR phaseShotCount != 0))',
        phase_remaining_update='006EE150: max(remaining - original dt, 0)',
        successful_phase_1_refill='006EA890 -> 006E5470 -> 006EFF30: reciprocal original fire-rate',
        phase_end='006EEF60 enters phase 2/3 when recovery fraction > 0, otherwise phase 4',
        no_synthetic_hold_duration=True,gpu_verified=False,initialized_destiny_runtime=False,
        boundary=__doc__)
    write(out,result)
    print('CURRENT_WEAPON_FIRING_PHASE_OK',len(cases),'original predicate/getter cases; GPU acceptance is separate')
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--root',type=Path,default=_project_path(Path('build/ntte-current-20261010')))
    p.add_argument('--out',type=Path,default=_project_path(Path('build/ntte-current-20261010/firing-getter/current-phase-execution.json')))
    a=p.parse_args();run(a.root,a.out)
