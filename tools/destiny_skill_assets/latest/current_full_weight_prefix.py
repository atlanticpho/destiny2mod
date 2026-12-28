"""Current original prefix selector for source byte181=0 or2 at weight1.

Uses the same admitted original instruction blocks as the sparse action decoder.
Mode0 writes the main output directly, as does mode4; neither mode is patched.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import importlib.util
import struct
from pathlib import Path
from unicorn import x86_const as ux

ROOT = _project_path(Path(__file__)).resolve().parents[3]
SOURCE = _project_path(ROOT/'build/current-snare-shared-prefix-20261011/probe_shared_prefix_consumer.py')
spec = importlib.util.spec_from_file_location('current_original_prefix_base', SOURCE)
base = importlib.util.module_from_spec(spec); spec.loader.exec_module(base)
# The historical probe now lives under research/runs; its parent-relative
# project path no longer identifies the pinned native image.
IMAGE = _project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')

# A source clip with no dynamic stream takes this original branch, writes an
# empty second view, then jumps back to the declared 51B79E re-entry boundary.
# Admit its exact current instructions; do not synthesize a zero view or alter
# the source clip. The private imported base module owns this block list.
EMPTY_DYNAMIC_VIEW_BLOCK = (0x51B7C0, 0x51B810)
base.BLOCKS = [*base.BLOCKS, EMPTY_DYNAMIC_VIEW_BLOCK]


class PrefixVM(base.PrefixVM):
    def build_original_views(self, bounds, raw):
        v=self.vm; v.mem_write(self.STACK,bytes(0x20000))
        for name in ('RAX','RBX','RCX','RDX','RSI','RDI','RBP',*('R'+str(i) for i in range(8,16))):
            v.reg_write(getattr(ux,'UC_X86_REG_'+name),0)
        for i in range(16):v.reg_write(getattr(ux,'UC_X86_REG_XMM'+str(i)),0)
        sp=self.STACK+0x1000; bp=sp+0x100
        for name,val in (('RSP',sp),('RBP',bp),('RBX',self.SOURCE),('R12',self.OUTPUT),('R13',raw[0x181])):
            v.reg_write(getattr(ux,'UC_X86_REG_'+name),val)
        v.mem_write(bp+0x10420,struct.pack('<I',0x3FE));v.mem_write(bp+0x68,bytes(8));v.mem_write(bp+0x70,struct.pack('<Q',self.group_context))
        v.mem_write(sp+0x50,struct.pack('<Q',self.BUFFER+0x240))
        self.block(0x51AE75,0x51AE7E);self.block(0x51B128,0x51B194)
        mode=struct.unpack('<I',v.mem_read(sp+0x60,4))[0]
        expected={0:0,2:4}.get(raw[0x181])
        if mode!=expected or v.reg_read(ux.UC_X86_REG_RSI)!=self.OUTPUT:
            raise ValueError('Original direct-output full-weight branch differs')
        self.block(0x51B194,0x51B289)
        # Same declared explicit clip re-entry boundary as the existing pipeline.
        for name,val in (('RBX',self.SOURCE),('R13',self.SOURCE+0x10),('RDI',self.OUTPUT)):
            v.reg_write(getattr(ux,'UC_X86_REG_'+name),val)
        v.mem_write(bp+0x30,struct.pack('<I',0))
        for off,val in ((0x48,71),(0x44,bounds['source_end']),(0x78,bounds['source_begin'])):
            v.mem_write(sp+off,struct.pack('<I',val))
        self.block(0x51B34E,0x51B79E)
        accepted=(struct.unpack('<I',v.mem_read(bp+0x48,4))[0],struct.unpack('<I',v.mem_read(bp+0x4C,4))[0])
        views=[bytes(v.mem_read(bp+off,72)) for off in (-0x80,-0x38)]; rows=[]
        for component_view in views:
            lane=[]
            for off in (0,24,48):
                start,end,unused,pointer=struct.unpack_from('<iiQQ',component_view,off);channels=[]
                if start<=end:
                    if not self.SOURCE<=pointer<pointer+(end+1)*2<=self.SOURCE+self.source_length:
                        raise ValueError('Original generated view leaves source channel array')
                    channels=list(struct.unpack('<'+'H'*(end-start+1),v.mem_read(pointer+start*2,(end-start+1)*2)))
                lane.append(dict(start_track_inclusive=start,end_track_inclusive=end,map_pointer_source_offset=pointer-self.SOURCE if pointer else None,
                    selected_source_channels=channels,unused_qword=unused))
            rows.append(lane)
        return dict(internal_mode=mode,accepted_prefix_range=accepted,
            effective_range=[max(bounds['source_begin'],accepted[0]),min(bounds['source_end'],accepted[1])],views=rows),views
