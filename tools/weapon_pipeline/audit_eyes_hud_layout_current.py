"""Current Eyes target-list publication, HUD selection and authored layout.

Executes the original bounded publisher/copy, style-bit builder (before its
debug-property query), uncached first-match loop and predicate VM. Only the
security-cookie checker is bypassed; no predicate or dispatch instruction is
replaced. This is offline CPU evidence, not an initialized Destiny runtime,
world projection, complete widget/animation execution, MOD rendering or GPU
acceptance. Bounded property reads and manual timeline updates are identified
separately from animation creation, activation and scheduling.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import itertools
from pathlib import Path
import struct

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
import unicorn.x86_const as x

from audit_target_marker_query_current import checked
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex
from hud_cui_links import decode_layout
from hud_cui_node_tree import decode_node_tree
from hud_graphics import vector_evaluate
from hud_program_links import checked_raw, image_texture_references
from hud_target_layout import decode_predicates, predicate_matches, select_layout, target_subtree
from hud_transition import decode_scalar_curve
from source_motion import component_body, read, sha, write
from source_render_globals import package_identity


def context(bits):
    result=bytearray(64)
    for bit in bits:result[bit>>3]|=1<<(bit&7)
    return bytes(result)


def run(root, source, out):
    root,source,out=_project_path(Path(root)),_project_path(Path(source)),_project_path(Path(out))
    current=package_identity('E:/SteamLibrary/steamapps/common/Destiny 2')
    if current!=read(_project_path(root/'source/source_version.json')):
        raise ValueError('Current package identity changed; refresh source')
    tracker=checked(_project_path(root/'eyes-default-target-fx/raw'),'80CED584')
    body,kind=component_body(tracker)
    if (body,kind)!=(0x13c8,0x80802b5f) or tracker[body+0x558]!=32:
        raise ValueError('Current Eyes tracker style binding differs')
    globals_data=checked_raw(source,'80A9E684',0x80803c07)
    layout_data=checked_raw(source,'80A9F124',0x80803c6f)
    image=checked_raw(source,'80A9F497',0x80803ecf)
    if any(d is None for d in (globals_data,layout_data,image)):
        raise ValueError('Extract current UI globals, layout and image container first')
    rows=decode_predicates(globals_data)
    if len(rows)!=58 or (rows[53]['offset'],rows[53]['input_bits'],rows[53]['layout_key'])!=(0x1c10,[107],'77E00439'):
        raise ValueError('Current Eyes target-layout predicate binding differs')
    layout=decode_layout(layout_data)
    if layout['source_name_table'][0]['hash']!='77E00439' or len(layout['nodes'])!=29:
        raise ValueError('Current Eyes named CUI layout differs')
    if any(a['value']['kind']=='uninterpreted' for a in layout['assignments']):
        raise ValueError('Target layout has unresolved assignment values')
    keys=[k for g in layout['animation_tracks']['groups'] for node in g['nodes']
          for track in node['tracks'] for k in track['keys']]
    if any(k['value']['kind']=='uninterpreted' for k in keys):
        raise ValueError('Target layout has unresolved animation values')
    master_data=checked_raw(source,'80A9F1BC',0x80803c6f)
    tree_data=checked_raw(source,'80A9F1BD',0x80803db2)
    if master_data is None or tree_data is None:raise ValueError('Extract current target template hierarchy first')
    tree=decode_node_tree(tree_data)
    if tree['layout']!='80A9F1BC':raise ValueError('Current target tree references another master layout')
    subtree=target_subtree(decode_layout(master_data),tree,layout,'80A9F124')
    curves=[]
    for tag in sorted({k['reference'] for k in keys}):
        data=checked_raw(source,tag,0x808095ca)
        if data is None:raise ValueError('Extract current animation curve '+tag)
        curves.append(dict(tag=tag,sha256=sha(data),data=data,
                           **decode_scalar_curve(data,8,'latest',input_name='segment_fraction')))
    textures=image_texture_references(image)
    if [t['tag'] for t in textures]!=['80A9F496']:
        raise ValueError('Current marker image texture differs')
    from PIL import Image
    texture_sources=read(source/'hud_texture_sources.json')
    if len(texture_sources)!=1 or texture_sources[0]['tag']!='80A9F496':
        raise ValueError('Extract the current marker texture first')
    texture_path=source/'textures/80A9F496.png'
    with Image.open(texture_path) as pixels:
        if pixels.size!=(1,1) or pixels.convert('RGBA').getpixel((0,0))!=(255,255,255,255):
            raise ValueError('Current marker texture is not the extracted white pixel')
    texture_proof=dict(**texture_sources[0],png_sha256=sha(texture_path.read_bytes()),
                       rgba=[255,255,255,255])
    n=CurrentNativeIndex();schemas=CurrentSchemaIndex(n)
    sizes={k:schemas.schema(k)['declared_value_size'] for k in
           ('80803AB4','80803ABD','80803ABA','80803A3A','80803B64')}
    if list(sizes.values())!=[1,4,16,4,80]:raise ValueError('Current CUI value ABI differs')
    instructions={
        0x4D447E:'movsx r9d, byte ptr [rsi + r15 + 0x558]',
        0x1825F0A:'mov byte ptr [rsi + 0x1bf], dil',
        0x7E16B0:'mov eax, dword ptr [r12 + r14 + 0x5ac0]',
        0x7E16B8:'lea rdi, [r14 + 0xcb0]',
        0x7E1709:'call 0x1407e9a90',
        0x7E173B:'mov dword ptr [r12 + r14 + 0x5ac0], r15d',
        0xDA16DE:'lea r9, [r12 + 0xcb0]',
        0xDA1700:'call 0x140da3b40',
        0xDA3BB6:'imul rsi, rax, 0x270',
        0xDA3BC0:'cmp byte ptr [rsi + 0x1e6], bl',
        0xDA3BDA:'movsx eax, byte ptr [rsi + 0x1cf]',
        0xDA3CAF:'mov byte ptr [rdi + 0x23], al',
        0xDA23AF:'movsx rax, byte ptr [rdi + 0x23]',
        0xDA2729:'or dword ptr [r9 + 0xc], 0x800',
        0xDA4C46:'call 0x140da2210',
        0xDA4CD3:'call 0x141142bb0',
        0xDA4CEE:'mov ebx, dword ptr [r15 + 0x48]',
        0xDA4E3A:'call 0x140da2950',
        0x1142C00:'movzx eax, word ptr [r8]',
        0x1142C52:'call 0x140443750'}
    instructions.update({
        0x4D43B7:'movss xmm0, dword ptr [rax + 0x24]',
        0x4D43BC:'movss dword ptr [rsp + 0x28], xmm0',
        0x4D445F:'movss dword ptr [rsp + 0x28], xmm6',
        0x1825EF1:'movss dword ptr [rsi + 0x60], xmm0',
        0xDA3D10:'mov eax, dword ptr [rsi + 0x70]',
        0xDA3D13:'mov dword ptr [rdi + 0x50], eax',
        0x8EDECC:'movss xmm1, dword ptr [r15 + 0x50]',
        0x8EDEF1:'movss dword ptr [rsi + 0x258], xmm1',
        0x8EE5E5:'movss xmm2, dword ptr [rsi + 0x258]',
        0x8EE5F0:'call 0x1419dc040',
        0x19DC0A6:'call 0x141118930',
        0x19DC0C4:'call 0x140bc1ed0',
        0xBC1EF5:'jmp 0x140bc1f00',
        0xBC1F59:'call 0x140bc4b00',
        0xBC1F8B:'mulss xmm0, xmm6',
        0xBC1F94:'mov dword ptr [rax + 0x20], ecx'})
    for rva,expected in instructions.items():
        ins=next(n.md.disasm(n.image[rva:rva+16],BASE+rva))
        if ins.mnemonic+' '+ins.op_str!=expected:
            raise ValueError(f'Current native HUD instruction differs: {rva:08X}')
    u=Uc(UC_ARCH_X86,UC_MODE_64)
    u.mem_map(BASE,(len(n.image)+4095)&~4095);u.mem_write(BASE,n.image)
    arena=0x60000000;u.mem_map(arena,0x100000);u.mem_write(arena,globals_data)
    stack,bits,ret,key=arena+0x90008,arena+0x30000,arena+0x99000,arena+0x40000
    cookie_calls=[]
    def cookie(uc,address,size,unused):
        rsp=uc.reg_read(x.UC_X86_REG_RSP)
        address=struct.unpack('<Q',uc.mem_read(rsp,8))[0]
        cookie_calls.append(address-BASE)
        uc.reg_write(x.UC_X86_REG_RSP,rsp+8);uc.reg_write(x.UC_X86_REG_RIP,address)
    u.hook_add(UC_HOOK_CODE,cookie,begin=BASE+0x1aae150,end=BASE+0x1aae150)
    def execute(start,end,registers):
        u.mem_write(stack,struct.pack('<Q',ret))
        u.reg_write(x.UC_X86_REG_RSP,stack)
        for reg,value in registers.items():u.reg_write(reg,value)
        u.emu_start(BASE+start,end,count=1000000)
        if u.reg_read(x.UC_X86_REG_RIP)!=end:raise AssertionError('Native execution did not reach boundary')
    def native_predicate(row,ctx):
        u.mem_write(bits,ctx)
        execute(0x1142bb0,ret,{x.UC_X86_REG_RCX:arena+row['offset'],x.UC_X86_REG_RDX:bits})
        return bool(u.reg_read(x.UC_X86_REG_RAX)&255)
    # Read the current reflection descriptors and execute only the value-read
    # portion of each getter. Preserve UID/ordinal/slot rather than inventing
    # axis names or assuming a serialized-port resolver has been executed.
    property_reads=[];property_widget,property_storage=arena+0x60000,arena+0x70000
    for ordinal,key_uid,slot,begin,end in [
        (6,0xa50bcb42,1,0xcc1c20,0xcc1c5f),
        (7,0xb82eac56,2,0xcc2350,0xcc238f),
        (8,0xb4ad3452,3,0xb505e0,0xb5061f),
        (9,0x70037e22,4,0xb506a0,0xb506df)]:
        descriptor=struct.unpack_from('<8Q',n.image,0x298aff0+ordinal*64)
        if descriptor[0]!=key_uid or descriptor[5]!=BASE+begin:
            raise ValueError('Current CUI property reflection binding differs')
        u.mem_write(property_widget,bytes(0x200));u.mem_write(property_storage,bytes(0x100))
        u.mem_write(property_widget+0x60,struct.pack('<i',property_storage-property_widget-0x60))
        for value_slot in range(5):
            u.mem_write(property_storage+value_slot*8,struct.pack('<f',.125+value_slot))
        execute(begin,BASE+end,{x.UC_X86_REG_RCX:property_widget,x.UC_X86_REG_R8:arena+0x72000})
        actual=u.reg_read(x.UC_X86_REG_XMM0)&0xffffffff
        if actual!=struct.unpack('<I',struct.pack('<f',.125+slot))[0]:
            raise AssertionError('Current CUI property storage slot differs')
        property_reads.append(dict(descriptor_ordinal=ordinal,name_uid=f'{key_uid:08X}',
            getter=f'{begin:08X}',boundary=f'{end:08X}',property_storage_slot=slot,
            output=.125+slot,serialized_port_resolver_executed=False))
    comparisons=[]
    for row in rows:
        count=0
        # Exhaustive truth table of every input of every original row.
        for enabled in itertools.product((False,True),repeat=len(row['input_bits'])):
            ctx=context(bit for bit,on in zip(row['input_bits'],enabled) if on)
            native=native_predicate(row,ctx);converted=predicate_matches(row,ctx)
            if native!=converted:raise AssertionError(f'Target predicate mismatch: {row["index"]}')
            count+=1
        comparisons.append(dict(index=row['index'],cases=count))
    curve_comparisons=[]
    for index,curve in enumerate(curves):
        address=arena+0xa0000+index*0x1000;u.mem_write(address,curve['data'])
        values=[];maximum_error=0
        for fraction in [i/50 for i in range(51)]:
            input_address,output_address=arena+0x50000,arena+0x50010
            u.mem_write(input_address,struct.pack('<4f',fraction,0,0,0))
            execute(0x443750,ret,{x.UC_X86_REG_RCX:address+8,x.UC_X86_REG_RDX:input_address,
                                   x.UC_X86_REG_R8:0,x.UC_X86_REG_R9:output_address})
            original=struct.unpack('<4f',u.mem_read(output_address,16))
            converted=vector_evaluate(curve['expression'],{'segment_fraction':[fraction,0,0,0]})
            error=max(abs(a-b) for a,b in zip(original,converted));maximum_error=max(maximum_error,error)
            if error!=0:raise AssertionError('Current original animation curve differs: '+curve['tag'])
            values.append(dict(input=fraction,output=list(original)))
        curve_comparisons.append(dict(tag=curve['tag'],samples=values,max_error=maximum_error))
    if struct.unpack_from('<I',n.image,0x29bdc68)[0]!=0x5ec663c9:
        raise ValueError('Current manually driven animation name differs')
    locked_instruction=next(n.md.disasm(n.image[0x4d442b:0x4d4433],BASE+0x4d442b))
    locked_constant=locked_instruction.address+locked_instruction.size+locked_instruction.operands[1].mem.disp-BASE
    if struct.unpack_from('<f',n.image,locked_constant)[0]!=1:
        raise ValueError('Current persistent locked-target UI progress differs')
    progress_cases=[];widget,storage=arena+0x60000,arena+0x70000
    manual_nodes=[arena+0x71000,arena+0x71100]
    for fraction in (0,.25,.5,.75,1):
        # Original BC8A40 constructor's range 0..1. Property storage uses the
        # original inline slot-12 ABI, without replacing its native getter.
        u.mem_write(widget,bytes(0x200));u.mem_write(storage,bytes(0x100))
        u.mem_write(widget+0x60,struct.pack('<i',storage-widget-0x60))
        u.mem_write(widget+0x140,struct.pack('<2f',0,1))
        u.mem_write(storage+12*8,struct.pack('<f',fraction))
        execute(0xbc1fe0,ret,{x.UC_X86_REG_RCX:widget})
        native_fraction=u.reg_read(x.UC_X86_REG_XMM0)&0xffffffff
        if native_fraction!=struct.unpack('<I',struct.pack('<f',fraction))[0]:
            raise AssertionError('Current CUI progress normalization differs')
        head=widget+0x150;u.mem_write(head,struct.pack('<Q',manual_nodes[0]))
        for index,address in enumerate(manual_nodes):
            node=bytearray(0x28);struct.pack_into('<Q',node,0,manual_nodes[index+1] if index==0 else head)
            struct.pack_into('<I',node,0x1c,1000);u.mem_write(address,bytes(node))
        u.reg_write(x.UC_X86_REG_XMM6,native_fraction)
        execute(0xbc1f65,BASE+0xbc1f9f,{x.UC_X86_REG_RBX:widget})
        times=[struct.unpack('<I',u.mem_read(address+0x20,4))[0] for address in manual_nodes]
        if times!=[int(fraction*1000)]*2:raise AssertionError('Current CUI manual timeline differs')
        progress_cases.append(dict(progress=fraction,manual_times=times))
    style_cases=[]
    for style in (31,32,33):
        u.mem_write(key,bytes(0x300));u.mem_write(key+4,struct.pack('<i',style))
        u.mem_write(key+0x10+0x23,bytes([style]));u.mem_write(bits,bytes(64))
        execute(0xda2210,BASE+0xda2864,{x.UC_X86_REG_RDX:key,x.UC_X86_REG_R8:arena+0x60000,
                                       x.UC_X86_REG_R9:bits})
        ctx=bytes(u.mem_read(bits,64));selected=select_layout(rows,ctx)
        if bool(ctx[13]&8)!=(style==32):raise AssertionError('Eyes style bit differs')
        if style==32 and (selected is None or selected['index']!=53):
            raise AssertionError('Current Eyes style did not select authored layout')
        style_cases.append(dict(style=style,context_hex=ctx.hex(),
                                selected_row=None if selected is None else selected['index']))
    selection_cases=[]
    for name,ctx in [('none',bytes(64)),('eyes',context([107])),
                     ('neighbour',context([106])),('all',bytes([255])*64),
                     ('higher_priority',context(rows[0]['input_bits']+[107]))]+[
                         (f'style_{r["style"]}',bytes.fromhex(r['context_hex'])) for r in style_cases]:
        u.mem_write(bits,ctx);u.mem_write(stack+0x38,struct.pack('<Q',arena))
        execute(0xda4c8d,BASE+0xda4cf2,{x.UC_X86_REG_R14:0,x.UC_X86_REG_RBP:bits+0x59})
        actual=u.reg_read(x.UC_X86_REG_RBX)&0xffffffff;selected=select_layout(rows,ctx)
        expected=int(selected['layout_key'],16) if selected else 0x811c9dc5
        if actual!=expected:raise AssertionError('Original first-match layout selection differs')
        selection_cases.append(dict(case=name,selected_key=f'{actual:08X}'))
    publication=[]
    for player,reserved,pending in [(0,1,0),(0,1,6),(1,2,6),(0,1,40),(1,2,40)]:
        owner=BASE+0x3350150+player*0xbc30
        u.mem_write(owner+0x5ac0,struct.pack('<I',pending))
        for index in range(min(pending,32)):
            row=bytearray(0x270);struct.pack_into('<I4f',row,0,100+index,0,0,0,0)
            struct.pack_into('<4f',row,0x10,index+.25,index+.5,index+.75,1)
            row[0x1bf]=32;row[0x1d6]=1
            u.mem_write(owner+0x5ad0+index*0x270,bytes(row))
        execute(0x7e16b0,BASE+0x7e1743,{x.UC_X86_REG_R12:player*0xbc30,
            x.UC_X86_REG_R14:BASE+0x3350150,x.UC_X86_REG_R15:0,x.UC_X86_REG_RDX:reserved})
        count=struct.unpack('<I',u.mem_read(owner+0xcb0,4))[0]
        admitted=min(pending,32-reserved)
        if count!=reserved+admitted or bytes(u.mem_read(owner+0x5ac0,4))!=bytes(4):
            raise AssertionError('Original target publication count/reset differs')
        for index in range(admitted):
            row=bytes(u.mem_read(owner+0xcc0+(reserved+index)*0x270,0x270))
            if struct.unpack_from('<I',row)[0]!=100+index or row[0x1bf]!=32 or row[0x1d6]!=1:
                raise AssertionError('Original target publication lost handle/style/enable')
            if struct.unpack_from('<4f',row,0x10)!=(index+.25,index+.5,index+.75,1):
                raise AssertionError('Original target publication lost world anchor')
        publication.append(dict(local_player=player,reserved=reserved,pending=pending,
                                admitted=admitted,display_count=count,pending_cleared=True))
    proof=dict(status='PASS_CURRENT_EYES_HUD_LAYOUT_AND_CONVERSION',current_source=current,
        native_image_sha256=n.sha256,tracker_sha256=sha(tracker),style_field=hex(body+0x558),style=32,
        global_ui=dict(tag='80A9E684',sha256=sha(globals_data),header='0x600',row_count=len(rows)),
        layout=dict(tag='80A9F124',sha256=sha(layout_data),key='77E00439',nodes=29,
                    assignments=len(layout['assignments']),animation_groups=len(layout['animation_tracks']['groups']),
                    animation_keys=len(keys),uninterpreted_values=0,textures=textures,
                    extracted_texture=texture_proof),
        hierarchy=dict(master='80A9F1BC',master_sha256=sha(master_data),
                       tree='80A9F1BD',tree_sha256=sha(tree_data),**subtree),
        original_curve_comparisons=curve_comparisons,
        original_progress_cases=progress_cases,
        original_property_reads=property_reads,
        progress_binding=dict(acquiring_fraction='current target record +0x24',locked_fraction=1,
            published_row_offset='0x60',hud_payload_offset='0x50',widget_offset='0x258',
            normalizer='00BC1FE0',manual_timeline='00BC1F65',animation_name='5EC663C9',
            animation_creation_executed=False,property_index_resolver_executed=False),
        value_schema_sizes=sizes,predicate_truth_tables=comparisons,
        predicate_comparisons=sum(r['cases'] for r in comparisons),
        original_style_builder_cases=style_cases,original_first_match_cases=selection_cases,
        original_publication_cases=publication,
        original_instruction_checks={f'{a:08X}':v for a,v in instructions.items()},
        instruction_stubs=['01AAE150 security-cookie checker only'],cookie_checker_calls=len(cookie_calls),
        initialized_destiny_runtime=False,world_projection_verified=False,
        node_hierarchy_verified=False,animation_activation_verified=False,
        graphical_consumer_converted=False,gpu_verified=False,ready_to_install=False,boundary=__doc__)
    write(out,proof);write(out.with_name('marker-layout-decoded.json'),layout)
    write(out.with_name('target-layout-predicates.json'),rows)
    write(out.with_name('marker-animation-curves.json'),[{k:v for k,v in c.items() if k!='data'} for c in curves])
    write(out.with_name('marker-node-subtree.json'),subtree)
    print(f'CURRENT_EYES_HUD_LAYOUT_OK; predicates={len(rows)}, comparisons={proof["predicate_comparisons"]}; rendering still open')
    return proof


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--root',type=Path,default=_project_path(Path('build/ntte-current-20261010')))
    p.add_argument('--source',type=Path,default=_project_path(Path('build/ntte-eyes-followup-20261010/hud')))
    p.add_argument('--out',type=Path,default=_project_path(Path('build/ntte-eyes-followup-20261010/current-hud-layout.json')))
    a=p.parse_args();run(a.root,a.source,a.out)
