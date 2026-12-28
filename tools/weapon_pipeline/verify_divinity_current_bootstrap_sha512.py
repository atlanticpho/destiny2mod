"""Verify the CURRENT bootstrap compression helper independently before use.

An old prologue supplied a search clue only. Every admitted vector executes
the unmodified current PE helper and compares all context bytes to OpenSSL.
No current game type/getter/emitter ABI is inferred from this bootstrap helper.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes
import hashlib
import json
from pathlib import Path
import random
import struct
import sys

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_MEM_WRITE
import unicorn.x86_const as x
from probe_divinity_current_native_image import PE

EXE=_project_path(Path('E:/SteamLibrary/steamapps/common/Destiny 2/destiny2.exe'))
EXE_SHA='cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
ENTRY=0x6BE1D25


class Compression:
    def __init__(self):
        directory=_project_path(Path(sys.executable)).parent/'DLLs'
        library=directory/'libcrypto-3-x64.dll'
        if not library.exists():library=directory/'libcrypto-3.dll'
        self.library=ctypes.CDLL(str(library))
        self.function=self.library.SHA512_Transform
        self.function.argtypes=[ctypes.c_void_p,ctypes.c_void_p];self.function.restype=None

    def __call__(self,state,block):
        if len(state)!=64 or len(block)!=128:raise ValueError('SHA-512 state/block extent')
        context=ctypes.create_string_buffer(256);ctypes.memmove(context,state,64)
        data=ctypes.create_string_buffer(block);self.function(context,data)
        return context.raw[:64]


def verify(output=None):
    raw=EXE.read_bytes()
    if hashlib.sha256(raw).hexdigest()!=EXE_SHA:raise ValueError('Current PE SHA differs')
    pe=PE(raw);u=Uc(UC_ARCH_X86,UC_MODE_64);u.mem_map(pe.base,pe.size);u.mem_write(pe.base,bytes(pe.image))
    context_at,block_at,stop=0x60000000,0x60001000,0x6000f000
    u.mem_map(context_at,0x10000);u.mem_map(0x70000000,0x200000)
    unexpected=[]
    def write(machine,access,address,size,value,_):
        if not (context_at<=address and address+size<=context_at+216) and not (0x70000000<=address and address+size<=0x70200000):
            unexpected.append((address,size));machine.emu_stop()
    u.hook_add(UC_HOOK_MEM_WRITE,write)
    rng=random.Random(20261008);vectors=[(bytes(64),bytes(128)),(b'\xff'*64,b'\xff'*128)]
    vectors += [(rng.randbytes(64),rng.randbytes(128)) for _ in range(30)]
    oracle=Compression();rows=[]
    for index,(state,block) in enumerate(vectors):
        original=bytes(8)+state+bytes(144)
        u.mem_write(context_at,original);u.mem_write(block_at,block)
        sp=0x70100000-8;u.mem_write(sp,struct.pack('<Q',stop))
        for reg,value in [(x.UC_X86_REG_RSP,sp),(x.UC_X86_REG_RCX,context_at),(x.UC_X86_REG_RDX,block_at)]:u.reg_write(reg,value)
        preserved={reg:u.reg_read(reg) for reg in (x.UC_X86_REG_RBX,x.UC_X86_REG_RBP,x.UC_X86_REG_RSI,x.UC_X86_REG_RDI,x.UC_X86_REG_R12,x.UC_X86_REG_R13,x.UC_X86_REG_R14,x.UC_X86_REG_R15)}
        u.emu_start(pe.base+ENTRY,stop,count=1_000_000,timeout=2_000_000)
        if u.reg_read(x.UC_X86_REG_RIP)!=stop or u.reg_read(x.UC_X86_REG_RAX)!=0 or unexpected:
            raise ValueError('Current candidate did not return as an isolated compression helper')
        if any(u.reg_read(reg)!=value for reg,value in preserved.items()):raise ValueError('Current helper altered callee-saved registers')
        actual=bytes(u.mem_read(context_at,len(original)))
        expected=original[:8]+oracle(state,block)+original[72:]
        if actual!=expected:raise ValueError('Current native helper / independent SHA-512 mismatch')
        rows.append(dict(index=index,state_hex=state.hex(),block_sha256=hashlib.sha256(block).hexdigest(),
            output_hex=actual[8:72].hex(),all_context_bytes_match=True))
    result=dict(executable=str(EXE),executable_sha256=EXE_SHA,current_helper_rva=hex(ENTRY),
        helper_prefix_sha256=hashlib.sha256(bytes(pe.image[ENTRY:ENTRY+0x60])).hexdigest(),
        original_current_instructions_emulated=True,host_game_execution=False,old_native_abi_admitted=False,
        vector_count=len(rows),all_context_bytes_match=True,callee_saved_registers_preserved=True,
        no_writes_outside_context_and_synthetic_stack=True,vectors=rows,
        scope='Current protected-PE bootstrap SHA-512 compression only; no game type/FX/provider identity recovered.')
    output=Path(output) if output is not None else _project_path(Path('build/divinity-world-cage-20261008/current-native-review/current-bootstrap-sha512-equivalence.json'))
    output.parent.mkdir(parents=True,exist_ok=True);output.write_text(json.dumps(result,indent=2),encoding='utf8')
    print('CURRENT_BOOTSTRAP_SHA512_OK',len(rows),hex(ENTRY))
    return result


if __name__=='__main__':verify()
