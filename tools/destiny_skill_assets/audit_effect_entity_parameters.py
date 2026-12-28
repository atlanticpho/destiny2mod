"""Audit original effect-entity callback parameter copying, without spawning.

Writes analysis/entity_parameters only. Template resolution, component lookup,
and entity creation are explicit substitutes in controlled scratch execution.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'build/mobility-python')))
import capstone
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
from unicorn.x86_const import *

DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/entity_parameters')
SNAPSHOT = _project_path(ROOT / 'build/native-d2-probe')
IMAGE_BASE = 0x7FF651B20000


def sha(data): return hashlib.sha256(data).hexdigest()
def save(name, value):
    (DEST / name).write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')


def evidence(sections):
    code = sections['text-1000.bin'][1]
    data = sections['data.bin'][1]
    ranges = [('selected_entity_callback', 0x3D2780, 0x3D2C4B),
              ('named_parameter_components', 0x577D30, 0x577DC1),
              ('reference_handle_check', 0x352310, 0x3523BC),
              ('post_creation_context_application', 0x3D2C50, 0x3D302E)]
    cs = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
    decoded = {}; fragments = []
    for name, lo, hi in ranges:
        raw = code[lo-0x1000:hi-0x1000]
        ins = list(cs.disasm(raw, lo))
        assert sum(i.size for i in ins) == len(raw), name
        decoded.update({i.address: (i.mnemonic, i.op_str) for i in ins})
        (DEST / (name+'.bin')).write_bytes(raw)
        (DEST / (name+'.asm')).write_text(''.join(
            f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in ins), encoding='ascii')
        fragments.append(dict(name=name, rva=f'{lo:08X}', end_exclusive=f'{hi:08X}', sha256=sha(raw), bytes=len(raw)))
    expected = {
        0x3D2A1C: ('call', '0x4b25f0'),
        0x3D2A9D: ('movups', 'xmm0, xmmword ptr [rdi + 0x20]'),
        0x3D2AA1: ('movups', 'xmmword ptr [r15 + 0x10], xmm0'),
        0x3D2AFE: ('cmp', 'dword ptr [rdi + r14*8 + 0x60], 0x811c9dc5'),
        0x3D2B26: ('cmp', 'dword ptr [rbx + 0x10], 0x20'),
        0x3D2B42: ('mov', 'dword ptr [rdx + rbx + 0x20], eax'),
        0x3D2B51: ('movups', 'xmmword ptr [rdx + rbx + 0x30], xmm0'),
        0x3D2B58: ('cmp', 'esi, 6'),
        0x577DA1: ('mov', 'qword ptr [rsi + 0x10], rdi'),
        0x577DAA: ('mov', 'qword ptr [rax + 0x10], rdi'),
    }
    for addr, value in expected.items(): assert decoded[addr] == value, (hex(addr), decoded.get(addr))
    # Relocate only original cache pointers whose pointed-to type is checked.
    globals_ = [0x1FA7020, 0x1FA7058, 0x1FA18E8, 0x1FA18F0,
                0x1FA5A58, 0x1FA5A60, 0x1FA5AD0, 0x1FA5AD8]
    caches = []
    for global_rva in globals_:
        ptr = struct.unpack_from('<Q', data, global_rva-0x1F11000)[0]
        rva = ptr - IMAGE_BASE
        assert 0x1F11000 <= rva < 0x1F11000+len(data)-32
        cls = struct.unpack_from('<Q', data, rva-0x1F11000)[0]
        assert cls >> 16 == 0x8080
        caches.append(dict(global_rva=f'{global_rva:08X}', captured_pointer=f'{ptr:016X}',
                           descriptor_rva=f'{rva:08X}', schema=f'{cls:08X}'))
    assert [c['schema'] for c in caches[:2]] == ['808084E9', '808084E2']
    assert [c['schema'] for c in caches[2:]] == [
        '80809790', '8080978F', '80808BF7', '80808BF6', '80808BE6', '80808BE5']
    return dict(fragments=fragments, instruction_assertions=len(expected), type_caches=caches)


class Fixture:
    def __init__(self, sections, caches):
        self.uc = Uc(UC_ARCH_X86, UC_MODE_64)
        for _, (rva, raw) in sections.items():
            self.uc.mem_map(rva, (len(raw)+4095)//4096*4096)
            self.uc.mem_write(rva, raw)
        self.base = 0x10000000; self.uc.mem_map(self.base, 0x300000)
        self.context = self.base+0x1000; self.output = self.base+0x2000
        self.blueprint = self.base+0x3000; self.options = self.base+0x4000
        self.parameters = self.base+0x5000; self.link_a = self.base+0x6000
        self.link_b = self.base+0x7000; self.stack = self.base+0x2EFFF8
        self.stop = self.base+0x2F0000
        for cache in caches:
            self.q(int(cache['global_rva'],16), int(cache['descriptor_rva'],16))
        self.option_types = (int(caches[1]['schema'],16), int(caches[0]['schema'],16))
        self.uc.hook_add(UC_HOOK_CODE, self.hook)
        self.template_ready = True; self.component_available = True
        self.lookup_calls = []; self.create_attempts = []; self.template_calls = []

    def q(self, addr, val): self.uc.mem_write(addr, struct.pack('<Q', val & 0xffffffffffffffff))
    def i(self, addr, val): self.uc.mem_write(addr, struct.pack('<I', val & 0xffffffff))
    def rq(self, addr): return struct.unpack('<Q', self.uc.mem_read(addr,8))[0]
    def ri(self, addr): return struct.unpack('<I', self.uc.mem_read(addr,4))[0]
    def ret(self, value):
        sp = self.uc.reg_read(UC_X86_REG_RSP)
        self.uc.reg_write(UC_X86_REG_RAX, value)
        self.uc.reg_write(UC_X86_REG_RSP, sp+8)
        self.uc.reg_write(UC_X86_REG_RIP, self.rq(sp))

    def hook(self, uc, address, size, _):
        rcx = uc.reg_read(UC_X86_REG_RCX)
        if address == 0x4B25F0:
            self.template_calls.append(f'{uc.reg_read(UC_X86_REG_EDX):08X}')
            self.ret(int(self.template_ready))
        elif address == 0x32BBD0: self.ret(self.blueprint)
        elif address == 0x4B7340:
            types = (uc.reg_read(UC_X86_REG_EDX), uc.reg_read(UC_X86_REG_R8D))
            self.lookup_calls.append([f'{x:08X}' for x in types])
            mapping = {self.option_types: self.options,
                       (0x8080978F,0x80809790): self.parameters if self.component_available else 0,
                       (0x80808BF6,0x80808BF7): self.link_a,
                       (0x80808BE5,0x80808BE6): self.link_b}
            assert types in mapping, types
            self.ret(mapping[types])
        elif address == 0x4B4680:
            assert uc.reg_read(UC_X86_REG_EDX) == 0xffffffff
            self.ret(rcx)
        elif address == 0x56D990:
            self.create_attempts.append(dict(blueprint_pointer=uc.reg_read(UC_X86_REG_RDX),
                behavior='Substitute returns invalid entity handle; no creation or post-create initialization'))
            self.i(rcx, 0xffffffff); self.ret(rcx)
        elif address == 0x187C480: self.ret(0)

    def run(self, *, tag='80BFB150', operation=0, initial_count=0,
            overrides=(), context_flag=0, template_ready=True, component_available=True):
        self.template_ready = template_ready; self.component_available = component_available
        self.uc.mem_write(self.context, bytes(0x240))
        self.uc.mem_write(self.parameters, b'\xA5'*0x1000)
        for addr in (self.blueprint,self.options,self.link_a,self.link_b): self.uc.mem_write(addr, bytes(0x100))
        self.i(self.parameters+0x10, initial_count)
        vecs = struct.pack('<8f', .25, -.5, .75, 1., 11., -7., 3.5, 2.)
        self.uc.mem_write(self.context+0x20, vecs)
        self.uc.mem_write(self.context+0x90, bytes([context_flag]))
        for index in range(6):
            key, value = overrides[index] if index < len(overrides) else (0x811c9dc5,0.)
            self.uc.mem_write(self.context+0x60+8*index, struct.pack('<If',key,value))
        self.i(self.context+0x234,0xffffffff); self.i(self.context+0x23C,0xffffffff)
        before = bytes(self.uc.mem_read(self.parameters,0x1000))
        self.q(self.stack,self.stop); self.uc.reg_write(UC_X86_REG_RSP,self.stack)
        self.uc.reg_write(UC_X86_REG_RCX,self.output); self.uc.reg_write(UC_X86_REG_EDX,operation)
        self.uc.reg_write(UC_X86_REG_R8,self.context); self.uc.reg_write(UC_X86_REG_R9D,int(tag,16))
        self.uc.emu_start(0x3D2780,self.stop,count=100000)
        assert self.uc.reg_read(UC_X86_REG_RIP) == self.stop
        assert self.rq(self.output) == 0xffffffffffffffff
        count = self.ri(self.parameters+0x10)
        expected = [v for v in overrides[:6] if v[0] != 0x811c9dc5][:max(0,32-initial_count)]
        if not template_ready or not component_available: expected = []
        assert count == initial_count+len(expected)
        appended = []
        for index,(key,value) in enumerate(expected,initial_count):
            ptr = self.parameters+0x20+index*0x20
            assert self.ri(ptr) == key
            assert bytes(self.uc.mem_read(ptr+0x10,16)) == struct.pack('<4f',*[value]*4)
            appended.append(dict(index=index,key=f'{key:08X}',value=struct.unpack('<4f',self.uc.mem_read(ptr+0x10,16))))
        # Existing entries are preserved; capacity fixtures check no appended writes.
        assert bytes(self.uc.mem_read(self.parameters+0x20,initial_count*0x20)) == before[0x20:0x20+initial_count*0x20]
        if template_ready:
            assert bytes(self.uc.mem_read(self.blueprint+0x10,32)) == vecs
            assert self.uc.mem_read(self.options+0x10,2) == b'\x01\x02'
            assert self.uc.mem_read(self.options+0x13,2) == bytes([2 if context_flag==0 else 1,int(operation==1)])
            assert self.uc.mem_read(self.blueprint+0x68,1)[0] & 0x10
            assert len(self.create_attempts) == 1
            if component_available and any(k != 0x811c9dc5 for k,v in overrides[:6]):
                assert self.rq(self.link_a+0x10) == self.rq(self.link_b+0x10) == self.parameters
        else:
            assert not self.create_attempts and not self.lookup_calls
        return dict(tag=tag,operation=operation,initial_count=initial_count,context_flag=context_flag,
                    template_ready=template_ready,component_available=component_available,
                    supplied_overrides=[dict(key=f'{k:08X}',value=v) for k,v in overrides],
                    resulting_count=count,appended=appended,type_lookups=self.lookup_calls,
                    template_resolution_calls=self.template_calls,creation_substitute_calls=self.create_attempts,
                    blueprint_two_vec4_copied=template_ready,final_entity_handle='FFFFFFFF')


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    sections = {name:(rva,(SNAPSHOT/name).read_bytes()) for name,rva in (
        ('text-1000.bin',0x1000),('rdata.bin',0x1B91000),('data.bin',0x1F11000))}
    engine = evidence(sections)
    overrides = [(0x10010000+i, float(i)+.25) for i in range(6)]
    cases=[]
    for name,kwargs in [
        ('six_scalars_operation0',dict(overrides=overrides)),
        ('sentinel_and_operation1',dict(tag='80C660D3',operation=1,context_flag=1,
             overrides=[overrides[0],(0x811c9dc5,9.),overrides[2]])),
        ('capacity31',dict(initial_count=31,overrides=overrides)),
        ('capacity32',dict(initial_count=32,overrides=overrides)),
        ('missing_component',dict(tag='80B3AC18',component_available=False,overrides=overrides)),
        ('template_failure',dict(template_ready=False,overrides=overrides)),
        ('duplicate_keys_are_appended',dict(overrides=[(0x12345678,.25),(0x12345678,.5)])),
    ]:
        result=Fixture(sections,engine['type_caches']).run(**kwargs);result['name']=name;cases.append(result)
    result=dict(build='86657.20.08.23.1800.d2_rc',analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        source_sections=[dict(file=n,rva=f'{r:08X}',sha256=sha(b)) for n,(r,b) in sections.items()],
        engine=engine,native_execution=dict(passed=True,cases=cases,
            initial_count_precondition='0..32',malformed_count_guard_verified=False,
            original_full_functions_executed=['003D2780','00577D30','00352310'],
            substitutions=['4B25F0 template lookup returns supplied success/failure without parsing entity resource',
                '32BBD0 returns scratch blueprint','4B7340 returns scratch typed components',
                '4B4680 attachment fallback is recorded for supplied invalid handle',
                '56D990 returns invalid entity handle; no entity created','security cookie check'],
            supplied_inputs='Synthetic context, six key/scalar pairs and template components; original type cache identities verified before relocating pointers',
            original_text_modified=False,actual_entity_creation_executed=False,
            actual_template_resolution_executed=False,actual_skill_inputs_verified=False),
        confirmed=['Context+20/+30 copied into prepared blueprint+10/+20',
            'Six pairs at context+60 + index*8 append key and splatted scalar into 8080978F/80809790 component',
            '811C9DC5 sentinel is skipped; existing entries retained; count32 blocks append',
            'Original 577D30 links parameter component into 80808BF6/80808BF7 and 80808BE5/80808BE6 components+10'],
        unresolved=['Actual grenade context override keys and values',
            'Original template component construction and resource parameter-provider lookup',
            'Creation success, post-creation 3D2C50 transform application and live sequence/work',
            'Do not infer meanings or coordinate units from the two copied vec4s'],ready_to_port=False)
    save('audit.json',result)
    (DEST/'实体参数传播.md').write_text('''# 原版效果实体回调：变换与标量覆盖

版本 `86657.20.08.23.1800.d2_rc`。本专项只读取原代码，在 Unicorn 独立内存执行；没有启动游戏或修改 MOD。

## 已确认的原指令机制

原 `003D2780` 的 operation 原值 0/1 路径先调用 `004B25F0` 准备实体模板。本轮没有执行模板解析，使用明确的成功/失败替身。准备成功后：

- context `+20/+30` 的两组 vec4 原样复制到 blueprint `+10/+20`。此处不单凭布局命名为坐标、旋转，也不赋予单位。
- context `+60` 起六组条目，每组为 4 字节哈希键与 4 字节 float。键 `811C9DC5` 跳过，其余追加到参数组件：count 在 `+10`，每项步长 `20`，键在项 `+20`、标量复制为 vec4 写项 `+30`。原代码在 count 等于 32 时停止追加；没有看到此循环按相同键去重。
- `00577D30` 请求参数组件 `8080978F / 80809790`，并把其指针写入组件 `80808BF6 / 80808BF7` 与 `80808BE5 / 80808BE6` 的 `+10`。这些类型由捕获 .data 的原类型缓存指针核验，组件查找本身在实验中使用替身。
- 可选设置组件 `+10` 写 `0201`，`+13` 由 context `+90` 是否为零产生 2/1，`+14` 记录 operation 是否为 1。只保留原值，未命名为具体玩法状态。

这补齐了效果实体回调如何传递标量覆盖的机制，但未将六个实际技能键与资源表达式的参数提供者连接起来。不能将合成键当成原版参数。

## 受控核对与边界

7 组样本通过：六标量复制、哨兵及 operation1、已有 31/32 项容量、缺失参数组件、模板失败、重复键追加。执行完整原函数 `003D2780`、`00577D30`、`00352310`；最后一个只覆盖无效引用句柄的早退分支。模板解析、blueprint/组件查找、无效附着回退和实体创建均为替身。

实体创建替身固定返回 `FFFFFFFF`，因此没有执行创建后的 `003D2C50`。该后续函数原片段仅保存为静态证据；它调用 `0058CF60` 传递多个变换槽，不能把保存片段描述成已执行坐标核对。

原始片段、SHA256、类型缓存、每组输入和替身见 [audit.json](audit.json)。复跑 `python tools/destiny_skill_assets/audit_effect_entity_parameters.py`。实际技能入参、模板构造、参数提供者、创建成功和最终可见效果仍未确认，`ready_to_port=false`。
''',encoding='utf-8')
    print(json.dumps(dict(passed=True,cases=len(cases),fragments=len(engine['fragments']),ready_to_port=False)))


if __name__ == '__main__': main()
