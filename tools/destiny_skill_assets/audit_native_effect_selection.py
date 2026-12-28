"""Execute original build-86657 material/effect selection with controlled inputs.

Only writes analysis/native_selection. Original .text is never patched; engine
environment/allocator/final spawn callbacks are explicit substitutes. No live
skill, entity spawn, game process, Minecraft export or runtime change occurs.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import sqlite3
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/mobility-python')))
import capstone
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
from unicorn.x86_const import *

DEST = _project_path(ROOT/'art/abilities/d2_pulse_86657/analysis/native_selection')
SOURCE = _project_path(ROOT/'art/abilities/d2_pulse_86657')
SNAPSHOT = _project_path(ROOT/'build/native-d2-probe')
CAPTURE_IMAGE_BASE = 0x7FF651B20000


def sha(data): return hashlib.sha256(data).hexdigest()
def u32(data,offset): return struct.unpack_from('<I',data,offset)[0]
def save(name,value): (DEST/name).write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')


def array(data,field,stride,schema):
    count=struct.unpack_from('<Q',data,field)[0]
    if not count:return dict(field_offset=field,count=0,rows=[])
    head=field+8+struct.unpack_from('<q',data,field+8)[0]
    assert 4<=head and head+16+count*stride<=len(data)
    assert u32(data,head-4)==0x80809FBD
    assert struct.unpack_from('<Q',data,head)[0]==count and u32(data,head+8)==schema
    return dict(field_offset=field,count=count,header_offset=head,schema=f'{schema:08X}',stride=stride,
                rows=list(range(head+16,head+16+count*stride,stride)))


def materials(db):
    rows=[]; blobs={}
    for p in sorted((DEST/'raw').glob('*.bin')):
        tag=p.stem; data=p.read_bytes()
        cls,size,package=db.execute('SELECT class,size,package FROM entries WHERE hash=?',(int(tag,16),)).fetchone()
        assert cls==0x80808BCB and size==len(data)==struct.unpack_from('<Q',data)[0]
        groups=[]
        for field in (0x30,0x48,0x60):
            root=array(data,field,24,0x80808BDB); categories=[]
            for offset in root['rows']:
                tags=array(data,offset+8,4,0x80800014)
                categories.append(dict(offset=offset,category_code=u32(data,offset),
                    tag_array=tags, tags=[dict(offset=o,tag=f'{u32(data,o):08X}') for o in tags['rows']]))
            groups.append(dict(**root,mask=u32(data,field+16),categories=categories))
        rows.append(dict(tag=tag,source=str(p.relative_to(ROOT)),sha256=sha(data),package=package,
            key=f'{u32(data,8):08X}',parent_tag=f'{u32(data,12):08X}',groups=groups))
        blobs[tag]=data
    assert len(rows)==db.execute('SELECT count(*) FROM entries WHERE class=0x80808bcb').fetchone()[0]==102
    by_tag={r['tag']:r for r in rows}
    for r in rows:
        parent=r['parent_tag']; visited={r['tag']}; chain=[]
        while parent!='FFFFFFFF':
            assert parent in by_tag and parent not in visited
            visited.add(parent); chain.append(parent); parent=by_tag[parent]['parent_tag']
        r['parent_chain']=chain
    assert by_tag['80C70C91']['key']=='54FC684B' and by_tag['80C70C91']['parent_tag']=='FFFFFFFF'
    assert by_tag['80C70C8F']['parent_tag']=='80C70C91'
    return rows,blobs


def evidence(sections):
    text=sections['text-1000.bin'][1];data=sections['data.bin'][1]
    cs=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64);cs.detail=True
    ranges=[('selection_and_material_parent_chain',0x3CE230,0x3CE714),
        ('per_tag_dispatch_and_tracking',0x3CE130,0x3CE22A),
        ('one_shot_selection_wrapper',0x3D2060,0x3D207C),
        ('persistent_selection_wrapper',0x3D2140,0x3D21FE),
        ('selection_resource_registration',0x3D1E20,0x3D2006),
        ('selected_entity_callback',0x3D2780,0x3D2C4B),
        ('audio_path_callback',0x10E8030,0x10E8414),
        ('callback_registration',0x3D2080,0x3D208F)]
    records=[]; decoded={}
    for name,lo,hi in ranges:
        b=text[lo-0x1000:hi-0x1000]; ins=list(cs.disasm(b,lo))
        if sum(i.size for i in ins)!=len(b):raise ValueError(name)
        decoded.update({i.address:(i.mnemonic,i.op_str) for i in ins})
        (DEST/(name+'.bin')).write_bytes(b)
        (DEST/(name+'.asm')).write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in ins),encoding='ascii')
        records.append(dict(name=name,rva=f'{lo:08X}',end_exclusive=f'{hi:08X}',bytes=len(b),sha256=sha(b)))
    for addr,expected in {
        0x3CE336:('lea','r10, [rbx + 0x88]'),
        0x3CE377:('movsx','ecx, byte ptr [r13 + 0x10]'),
        0x3CE3E5:('cmp','cl, byte ptr [r13]'),
        0x3CE47E:('cmp','r8d, dword ptr [r14]'),
        0x3CE4C5:('mov','ecx, dword ptr [rax + rdx*4 + 0x20]'),
        0x3CE4D5:('call','0x3ce130'),
        0x3CE4EA:('jl','0x3ce4b0'),
        0x3CE54C:('mov','edi, dword ptr [rax + 0xc]'),
        0x3CE578:('add','r10, 0x18'),
        0x3CE586:('cmp','r11d, 3'),
        0x3CE195:('call','r10'),
        0x3D2B65:('call','0x56d990'),
        0x3D2B84:('call','0x588e00'),
    }.items(): assert decoded[addr]==expected,(hex(addr),decoded.get(addr))
    callback_data=data[0x26B3D60-0x1F11000:0x26B3D60-0x1F11000+24]
    callbacks=[x-CAPTURE_IMAGE_BASE for x in struct.unpack('<3Q',callback_data)]
    assert callbacks==[0x10E8030,0x3D2780,0x3D2780]
    def data_q(rva):return struct.unpack_from('<Q',data,rva-0x1F11000)[0]
    assert data_q(0x1F8BA98)-CAPTURE_IMAGE_BASE==0x27DC8A0
    assert data_q(0x27DC8A0)==0x80808BCD
    assert data_q(0x27DC8B8)-CAPTURE_IMAGE_BASE==0x1F8BA98
    (DEST/'callback_table.bin').write_bytes(callback_data)
    calls={}
    for destination in (0x3CE230,0x3CE130,0x3D2060,0x3D2140):
        found=[];offset=0
        while True:
            offset=text.find(b'\xe8',offset)
            if offset<0 or offset+5>len(text):break
            if offset+0x1000+5+struct.unpack_from('<i',text,offset+1)[0]==destination:found.append(f'{offset+0x1000:08X}')
            offset+=1
        calls[f'{destination:08X}']=found
    return dict(fragments=records,captured_image_base=f'{CAPTURE_IMAGE_BASE:X}',
        callback_table=dict(rva='026B3D60',bytes_hex=callback_data.hex(),sha256=sha(callback_data),
            callback_rvas=[f'{x:08X}' for x in callbacks],
            meaning='Captured registered callbacks; install paths and application lifetime remain separate'),
        direct_call_candidates=calls,consumer_instruction_assertions=13,
        categories_named=False,actual_grenade_event_verified=False)


class Engine:
    def __init__(self,sections,blobs,rows):
        self.uc=Uc(UC_ARCH_X86,UC_MODE_64)
        for name,(address,data) in sections.items():
            self.uc.mem_map(address,(len(data)+4095)//4096*4096)
            self.uc.mem_write(address,data)
        self.base=0x10000000;self.uc.mem_map(self.base,0x600000)
        self.manager=self.base+0x1000;self.pool=self.base+0x2000
        self.objects=self.base+0x100000;self.stride=0x1000
        self.input=self.base+0x8000;self.output=self.base+0x9000
        self.stack=self.base+0x5EFFF8;self.stop=self.base+0x5F0000
        self.tag_to_handle={r['tag']:i+2 for i,r in enumerate(rows)}
        self.q(0x2439C70,self.manager);self.q(self.manager,self.pool)
        self.q(self.pool+8,self.objects);self.i(self.pool+0x30,self.stride);self.i(self.pool+0x34,0)
        self.uc.mem_write(self.objects+self.stride,(SOURCE/'raw/80BFB0ED.bin').read_bytes())
        for tag,blob in blobs.items():
            address=self.address(self.tag_to_handle[tag]);self.uc.mem_write(address,blob)
            parent=f'{u32(blob,12):08X}'
            self.i(address+12,self.tag_to_handle[parent] if parent!='FFFFFFFF' else 0xffffffff)
        self.q(0x26B3D60,0x10E8030);self.q(0x26B3D68,0x3D2780);self.q(0x26B3D70,0x3D2780)
        self.i(0x26B3D28,0xffffffff)
        self.uc.hook_add(UC_HOOK_CODE,self.hook)
        self.attempts=[];self.callbacks=[];self.allocations=[];self.selected_categories=[]
        self.selected_materials=[];self.default_categories=[];self.current=None;self.suppress=False
        self.instruction_count=0

    def address(self,handle):return self.objects+handle*self.stride
    def q(self,addr,value):self.uc.mem_write(addr,struct.pack('<Q',value&0xffffffffffffffff))
    def i(self,addr,value):self.uc.mem_write(addr,struct.pack('<I',value&0xffffffff))
    def rq(self,addr):return struct.unpack('<Q',self.uc.mem_read(addr,8))[0]
    def ri(self,addr):return struct.unpack('<I',self.uc.mem_read(addr,4))[0]
    def ret(self,value):
        sp=self.uc.reg_read(UC_X86_REG_RSP);self.uc.reg_write(UC_X86_REG_RAX,value)
        self.uc.reg_write(UC_X86_REG_RSP,sp+8);self.uc.reg_write(UC_X86_REG_RIP,self.rq(sp))

    def hook(self,uc,address,size,user):
        self.instruction_count+=1
        if self.instruction_count>100000:raise RuntimeError('Instruction budget')
        sp=uc.reg_read(UC_X86_REG_RSP)
        if address==0x3BCC00:self.ret(int(self.suppress))
        elif address==0x43D4A0:self.ret(2) # Supplied material descriptors are class80808BCB.
        elif address==0x3CE130:
            self.current=dict(root_index=uc.reg_read(UC_X86_REG_R9D),operation=uc.reg_read(UC_X86_REG_R8D),
                tag=f'{self.ri(sp+0x28):08X}',previous_link=f'{self.ri(sp+0x30):08X}')
            self.attempts.append(dict(self.current))
        elif address==0x3CE3FB:
            category=uc.reg_read(UC_X86_REG_R13)
            self.selected_categories.append(dict(root_index=uc.reg_read(UC_X86_REG_EBX),
                source_category_row_offset=category-self.address(1),category_code=self.ri(category)))
        elif address==0x3CE492:
            material=uc.reg_read(UC_X86_REG_R14)
            self.selected_materials.append(dict(root_index=uc.reg_read(UC_X86_REG_EBX),
                source_material_row_offset=material-self.address(1),matched_key=f'{self.ri(material):08X}'))
        elif address==0x3CE679:
            category=uc.reg_read(UC_X86_REG_RDI)
            self.default_categories.append(dict(root_index=uc.reg_read(UC_X86_REG_EBX),category_code=self.ri(category)))
        elif address in (0x10E8030,0x3D2780):
            output=uc.reg_read(UC_X86_REG_RCX)
            self.callbacks.append(dict(**self.current,callback_rva=f'{address:08X}',
                actual_callback_tag=f'{uc.reg_read(UC_X86_REG_R9D):08X}',
                actual_callback_operation=uc.reg_read(UC_X86_REG_EDX)))
            assert self.current['tag']==self.callbacks[-1]['actual_callback_tag']
            self.q(output,0x1234000000000000+len(self.callbacks));self.ret(output)
        elif address==0x34B490:
            output=uc.reg_read(UC_X86_REG_RDX);handle=150+len(self.allocations)
            self.i(output,handle);self.allocations.append(handle);self.ret(output)

    def run(self,category,material_tag,operation=0,suppress=False,default_global=False,
            fake_material_key=None,source_row_stop=False,source_audio_row_stop=False,
            supplied_material_entity_default=False,source_table='80BFB0ED'):
        self.attempts=[];self.callbacks=[];self.allocations=[];self.instruction_count=0;self.suppress=suppress
        self.selected_categories=[];self.selected_materials=[];self.default_categories=[]
        self.uc.mem_write(self.address(1),bytes(0x1000))
        self.uc.mem_write(self.address(1),(SOURCE/'raw'/f'{source_table}.bin').read_bytes())
        mat=self.tag_to_handle[material_tag] if material_tag is not None else 0xffffffff
        self.uc.mem_write(self.input,bytes(0x250));self.uc.mem_write(self.input+0x10,bytes([category]))
        self.i(self.input+0x14,mat)
        self.i(0x26B3D28,130 if default_global else 0xffffffff)
        if default_global:self.i(self.address(130)+8,self.tag_to_handle['80C70C91'])
        if fake_material_key is not None:self.i(self.address(mat)+8,fake_material_key)
        if source_row_stop:
            self.uc.mem_write(self.address(1)+0x780+0x18,b'\x01')
        if source_audio_row_stop:
            self.uc.mem_write(self.address(1)+0x2E0+0x18,b'\x01')
        if supplied_material_entity_default:
            p=self.address(mat)
            self.q(p+0x48,1);self.q(p+0x50,0x500-0x50);self.i(p+0x58,2)
            self.q(p+0x500,1);self.i(p+0x508,0x80808BDB)
            self.i(p+0x510,1);self.q(p+0x518,1);self.q(p+0x520,0x580-0x520)
            self.q(p+0x580,1);self.i(p+0x588,0x80800014);self.i(p+0x590,0x80BFB150)
        for reg in (UC_X86_REG_RBX,UC_X86_REG_RBP,UC_X86_REG_RSI,UC_X86_REG_RDI,UC_X86_REG_R12,UC_X86_REG_R13,UC_X86_REG_R14,UC_X86_REG_R15):self.uc.reg_write(reg,0)
        self.q(self.stack,self.stop);self.uc.reg_write(UC_X86_REG_RSP,self.stack)
        self.uc.reg_write(UC_X86_REG_RCX,self.output);self.uc.reg_write(UC_X86_REG_RDX,self.input)
        self.uc.reg_write(UC_X86_REG_R8,1);self.uc.reg_write(UC_X86_REG_R9,operation)
        self.uc.emu_start(0x3CE230,self.stop,count=100000)
        assert self.uc.reg_read(UC_X86_REG_RIP)==self.stop
        result=dict(category_input=category,material_tag=material_tag,operation=operation,
            source_table=source_table,
            environment_suppression=suppress,global_fallback_supplied=default_global,
            fake_material_key=None if fake_material_key is None else f'{fake_material_key:08X}',
            source_row_stop_modified=source_row_stop,source_audio_row_stop_modified=source_audio_row_stop,
            synthetic_material_entity_default_supplied=supplied_material_entity_default,
            selected_categories=self.selected_categories,selected_materials=self.selected_materials,
            material_default_categories=self.default_categories,dispatch_attempts=self.attempts,
            callback_calls=self.callbacks,allocated_links=self.allocations,
            stored_links=[dict(handle=h,root_index=self.uc.mem_read(self.address(h),1)[0],
                tag=f'{self.ri(self.address(h)+4):08X}',result=f'{self.rq(self.address(h)+8):016X}',
                previous_link=f'{self.ri(self.address(h)+0x10):08X}') for h in self.allocations],
            returned_link=f'{self.ri(self.output):08X}',instructions=self.instruction_count)
        return result


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    db=sqlite3.connect('file:'+(_project_path(ROOT/'art/guardian_animations/d2_original_20260921/package_index.sqlite3')).as_posix()+'?mode=ro',uri=True)
    rows,blobs=materials(db)
    sections={name:(rva,(SNAPSHOT/name).read_bytes()) for name,rva in [
        ('text-1000.bin',0x1000),('rdata.bin',0x1B91000),('data.bin',0x1F11000)]}
    code=evidence(sections)
    cases=[]
    for name,kw in [
        ('default_category1',dict(category=1,material_tag='80C70C91')),
        ('energy_category1',dict(category=1,material_tag='80C70C8F')),
        ('flesh_category1',dict(category=1,material_tag='80C230A1')),
        ('vex_metal_category1',dict(category=1,material_tag='80FA3250')),
        ('parent_fallback_after_unknown_child_key',dict(category=1,material_tag='80C70C8F',fake_material_key=0x12345678)),
        ('category2_default',dict(category=2,material_tag='80C70C91')),
        ('category3_default',dict(category=3,material_tag='80C70C91')),
        ('category4_default',dict(category=4,material_tag='80C70C91')),
        ('category7_default',dict(category=7,material_tag='80C70C91')),
        ('invalid_material_no_global',dict(category=1,material_tag=None)),
        ('invalid_material_global_fallback',dict(category=1,material_tag=None,default_global=True)),
        ('environment_suppressed',dict(category=1,material_tag='80C70C91',suppress=True)),
        ('persistent_default',dict(category=1,material_tag='80C70C91',operation=1)),
        ('source_default_entity_row_stop_flag',dict(category=1,material_tag='80C70C91',source_row_stop=True)),
        ('audio_row_stop_suppresses_material_default',dict(category=1,material_tag='80C70C91',source_audio_row_stop=True)),
        ('supplied_material_entity_default',dict(category=1,material_tag='80C70C91',supplied_material_entity_default=True)),
        ('entity_row_stop_suppresses_supplied_material_default',dict(category=1,material_tag='80C70C91',supplied_material_entity_default=True,source_row_stop=True)),
        ('category3_falls_back_to0_in_another_source_table',dict(category=3,material_tag='80C70C91',source_table='80B80E4D')),
    ]:
        result=Engine(sections,blobs,rows).run(**kw);result['name']=name;cases.append(result)
    selected=cases[0]
    entity=[c for c in selected['callback_calls'] if c['root_index']==1]
    assert [c['tag'] for c in entity]==['80BFB150','80C660D3','80B3AC18']
    assert [c['tag'] for c in cases[4]['callback_calls'] if c['root_index']==1]==[c['tag'] for c in entity]
    assert not cases[9]['callback_calls'] and not cases[11]['callback_calls']
    assert [c['tag'] for c in cases[10]['callback_calls'] if c['root_index']==1]==[c['tag'] for c in entity]
    assert len(cases[12]['allocated_links'])==len(cases[12]['callback_calls'])
    assert cases[12]['stored_links'][0]['previous_link']=='FFFFFFFF'
    assert [x['previous_link'] for x in cases[12]['stored_links'][1:]]==[f'{h:08X}' for h in cases[12]['allocated_links'][:-1]]
    assert len(cases[14]['callback_calls'])==len(selected['callback_calls'])-1
    assert len(cases[15]['callback_calls'])==len(selected['callback_calls'])+1
    assert len(cases[16]['callback_calls'])==len(selected['callback_calls'])
    assert any(x['root_index']==1 and x['category_code']==0 for x in cases[17]['selected_categories'])
    assert struct.unpack_from('<Q',(SOURCE/'raw/80BFB0ED.bin').read_bytes(),0xB0)[0]==0
    inv=json.loads((SOURCE/'analysis/dispatch/effect_selection_tables.json').read_text())
    counts=[]
    for root in (0,1):
        entries=[v for t in inv['tables'] for c in t['groups'][root]['categories'] for m in c['materials'] for v in m['targets']]
        counts.append(dict(root_index=root,field_offset=(0x80,0x98)[root],
            indexed_classes={k:sum(v.get('package_class')==k for v in entries) for k in sorted({v['package_class'] for v in entries if v.get('indexed')})},
            sentinels=sum(v['tag']=='FFFFFFFF' for v in entries)))
    save('materials_80808BCB.json',dict(records=rows,source_materials=len(rows),parent_chains_checked=True))
    save('engine_evidence.json',dict(**code,sources=[dict(file=n,rva=f'{r:08X}',sha256=sha(d)) for n,(r,d) in sections.items()]))
    save('controlled_selection_cases.json',dict(cases=cases,original_text_modified=False,
        substitutions=['003BCC00 environment query returns supplied boolean',
            '0043D4A0 resource classification returns 2 for supplied class80808BCB materials',
            '0034B490 tracking allocator returns fresh scratch handles',
            '010E8030 / 003D2780 final callbacks record arguments and return synthetic handles'],
        relocated_material_parent_tags_to_scratch_handles=True,
        actual_entity_creation_executed=False,actual_skill_inputs_verified=False))
    save('summary.json',dict(build='86657.20.08.23.1800.d2_rc',
        analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        selector_rva='003CE230',per_tag_dispatch_rva='003CE130',entity_callback_rva='003D2780',
        source_table='80BFB0ED',source_table_sha256=sha((SOURCE/'raw/80BFB0ED.bin').read_bytes()),
        source_materials=len(rows),source_root_target_classes=counts,
        three_roots_traversed=[0x80,0x98,0xB0],third_root_empty_in_selected_table=True,
        category_read_from_context_offset=0x10,material_handle_read_from_context_offset=0x14,
        material_key_offset=8,material_parent_handle_offset=12,
        material_defaults_roots=[0x30,0x48,0x60],
        material_row_flag_offset=0x18,row_flag_suppresses_material_defaults_for_root=True,
        default_row_entity_tags_all_dispatched_in_order=True,
        controlled_cases=len(cases),native_selection_under_supplied_inputs_verified=True,
        original_skill_dispatch_verified=False,category1_name_verified=False,
        final_spawn_success_verified=False,ready_to_port=False,
        remaining=['Producer of live context+0x10 category and material handle',
            'Original skill call and event timing to this selector',
            'Meaning of operation/category enums and environment suppression query',
            'Actual callback success and sequences/work execution for this skill']))
    print(json.dumps(dict(native_selector='003CE230',cases=len(cases),materials=len(rows),
        default_entity_callbacks=[c['tag'] for c in entity],ready_to_port=False)))


if __name__=='__main__':main()
