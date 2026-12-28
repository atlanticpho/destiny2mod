"""Current clip/rig group-prefix admission and auxiliary active-mask selection.

The source-row mask bit is a control-group bit, not a bone ordinal. Execute
A61760 -> 1414290 -> 8A24B0 against the actual serialized clip and rig groups.
This closes selection only; auxiliary runtime collection/composition is separate.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import struct
import sys
from pathlib import Path

PROJECT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(PROJECT/'build/weapon-tools/python')), str(_project_path(PROJECT/'tools/destiny_skill_assets/latest'))]
import unicorn as uc
from unicorn import x86_const as x
from trace_action_graph import typed
from trace_player import resource
from divinity_current_native_index import BASE, CurrentNativeIndex
from current_auxiliary_channels import IMAGE, IMAGE_SHA, need

FUNCTIONS = (0xA61760, 0x1414290, 0x8A24B0)


def groups(data, rig=False):
    at = 0x170
    if rig:
        target = resource(data, 24)
        need(target is not None and target[0] == 0x80808B5F, 'Not a current control rig')
        at = target[1] + 0xA8
    rows = typed(data, at, 8, 0x80808C5F)
    result = [struct.unpack_from('<IHH', data, p) for p in rows]
    need(len(result) <= 128 and all(0 < n < 1024 for _, n, _ in result), 'Invalid current ordered control groups')
    return result


def reference_mask(clip_groups, rig_groups):
    count = 0
    for source, target in zip(clip_groups, rig_groups):
        # 14142E5 compares the group identity only. The clip supplies its span.
        if source[0] != target[0]:
            break
        count += source[1]
    count = min(count, 1023)
    return count, ((1 << count)-1).to_bytes(128, 'little')


class SelectionVM:
    SOURCE, GROUPS, STACK, STOP = 0x50000000, 0x51000000, 0x52000000, 0x53000000

    def __init__(self, native):
        need(native.sha256 == IMAGE_SHA, 'Current selection executable changed')
        self.native = native
        self.vm = uc.Uc(uc.UC_ARCH_X86, uc.UC_MODE_64)
        self.vm.mem_map(BASE, (len(native.image)+4095)&~4095)
        self.vm.mem_write(BASE, native.image)
        self.vm.mem_protect(BASE, (len(native.image)+4095)&~4095, uc.UC_PROT_READ | uc.UC_PROT_EXEC)
        for at, size in ((self.SOURCE,0x200000),(self.GROUPS,0x2000),(self.STACK,0x20000),(self.STOP,0x1000)):
            self.vm.mem_map(at,size)
        self.parts = [(a,b) for fn in FUNCTIONS for a,b,_ in native.groups[fn]]
        self.instructions = {i.address for a,b in self.parts for i in native.md.disasm(native.image[a:b],BASE+a)}
        self.vm.hook_add(uc.UC_HOOK_CODE, self.on_code)
        self.memset_calls = 0

    def on_code(self, vm, address, size, _):
        if address == self.STOP:
            vm.emu_stop()
            return
        if address == BASE + 0x1AAFE5C:
            # The sole external helper is the CRT memset. Its destination and
            # length are constrained to the active-mask output, never source.
            pointer, value, count = (vm.reg_read(r) for r in (x.UC_X86_REG_RCX,x.UC_X86_REG_RDX,x.UC_X86_REG_R8))
            need(self.GROUPS+0x1000 <= pointer <= pointer+count <= self.GROUPS+0x1080,
                 'Native selection memset escaped the 128-byte mask')
            vm.mem_write(pointer, bytes([value & 255])*count)
            vm.reg_write(x.UC_X86_REG_RAX,pointer)
            sp=vm.reg_read(x.UC_X86_REG_RSP)
            target=struct.unpack('<Q',vm.mem_read(sp,8))[0]
            vm.reg_write(x.UC_X86_REG_RSP,sp+8)
            vm.reg_write(x.UC_X86_REG_RIP,target)
            self.memset_calls += 1
            return
        need(address in self.instructions, f'Unadmitted current selection instruction {address-BASE:X}')

    def select(self, clip, target_groups, poison=0xA5):
        need(len(clip) <= 0x200000, 'Current clip exceeds selection fixture extent')
        self.vm.mem_write(self.SOURCE, clip)
        self.vm.mem_write(self.GROUPS, struct.pack('<QQ',len(target_groups),self.GROUPS+0x100))
        self.vm.mem_write(self.GROUPS+0x100, b''.join(struct.pack('<IHH',*row) for row in target_groups))
        mask = self.GROUPS+0x1000
        self.vm.mem_write(mask,bytes([poison])*128)
        sp=self.STACK+0x10008
        self.vm.mem_write(sp-0x1000,bytes(0x1100))
        self.vm.mem_write(sp,struct.pack('<Q',self.STOP))
        self.vm.mem_write(sp+0x28,struct.pack('<Q',mask))
        for reg,value in ((x.UC_X86_REG_RSP,sp),(x.UC_X86_REG_RCX,0),(x.UC_X86_REG_RDX,0x3FE),
                          (x.UC_X86_REG_R8,self.GROUPS),(x.UC_X86_REG_R9,self.SOURCE)):
            self.vm.reg_write(reg,value)
        self.vm.emu_start(BASE+0xA61760,self.STOP,count=20000)
        need(self.vm.reg_read(x.UC_X86_REG_RIP)==self.STOP,'Current selection did not return')
        return bytes(self.vm.mem_read(mask,128))


def select(clip, rig, native=None, vm=None):
    native = native or CurrentNativeIndex(IMAGE, expected_sha=IMAGE_SHA)
    source_groups, target_groups = groups(clip), groups(rig, True)
    count, expected = reference_mask(source_groups,target_groups)
    vm=vm or SelectionVM(native)
    a,b=vm.select(clip,target_groups),vm.select(clip,target_groups,0x5A)
    need(a==b==expected, 'Current native selection differs from independent group-prefix mask')
    target=resource(clip,0x30)
    selected=[]
    if target is not None:
        need(target[0]==0x80808B2A,'Unknown auxiliary row collection schema')
        for ordinal,p in enumerate(typed(clip,target[1],64,0x80808B2D)):
            bit=struct.unpack_from('<h',clip,p+2)[0]
            need(0<=bit<1024,'Auxiliary source bit out of mask range')
            selected.append(dict(source_ordinal=ordinal,mask_bit=bit,active=bool(a[bit//8] & (1<<(bit%8)))))
    return dict(schema='current_pose_selection_v1',source_sha256=hashlib.sha256(clip).hexdigest(),
        rig_sha256=hashlib.sha256(rig).hexdigest(),current_image_sha256=native.sha256,
        admitted_control_count=count,active_mask_hex=a.hex(),source_rows=selected,
        native_reference_exact=True,two_poison_exact=True,
        native_functions=[f'{fn:08X}' for fn in FUNCTIONS],
        function_parts=[dict(start=f'{a:08X}',end=f'{b:08X}',sha256=hashlib.sha256(native.image[a:b]).hexdigest()) for a,b in vm.parts],
        external_helpers=['CRT memset constrained to active-mask output'],
        source_row_selection_applied_to_final_pose=False,whole_clip_decoded=False)
