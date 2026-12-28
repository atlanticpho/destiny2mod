"""Frozen-source collision peer identity consumers; no native or effect execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import BASE,CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource
from capstone.x86 import X86_OP_MEM
from hud_transition import decode_scalar_curve
from source_barrel_recoil import owned_pair

def pin(p):
    p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def typed_array(b,at,s):
    count=struct.unpack_from('<I',b,at)[0]
    if not count:return dict(count=0,rows=[])
    header=at+8+struct.unpack_from('<q',b,at+8)[0];cls=struct.unpack_from('<I',b,header+8)[0];size=s.schema(cls)['declared_value_size'];start=header+16
    if start+count*size>len(b):raise ValueError('Original typed array outside source')
    return dict(header_offset=header,header_raw16=b[header:header+16].hex(),element_schema=f'{cls:08X}',element_declared_size=size,count=count,rows=[dict(offset=start+i*size,raw_hex=b[start+i*size:start+(i+1)*size].hex())for i in range(count)])

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--schema',nargs='*',default=['80808EDB','80808EDD']);ap.add_argument('--fields-only',action='store_true');a=ap.parse_args();out=a.out.resolve()
    if out.exists():raise FileExistsError('Fresh static evidence required')
    n=CurrentNativeIndex();s=CurrentSchemaIndex(n);out.mkdir(parents=True);result={};artifacts=[]
    for tag in a.schema:
        row=s.schema(tag);refs=[];pointers=[]
        for identity in ([]if a.fields_only else row['native_identities']):
            descriptor=int(identity['descriptor'],16);refs.extend(n.rip_references(descriptor-BASE))
            needle=struct.pack('<Q',descriptor);at=0x215C000
            while True:
                at=n.image.find(needle,at,0x429E000)
                if at<0:break
                if at%8==0:pointers.append(at)
                at+=1
        for at in pointers:refs.extend(n.rip_references(at))
        for owner in sorted({int(r['owner'],16)for r in refs}):
            p=out/'asm'/f'{tag}-{owner:08x}.asm';n.dump(owner,p);artifacts.append(pin(p))
        result[tag]=dict(schema=row,fields=declared_fields(s,row),descriptor_pointer_slots=[hex(x)for x in sorted(set(pointers))],original_consumers=refs)
    sources=[]
    for tag in ['80C3A64F','80C30922','80C30946','80A5A754','80C356F5']:
        p=_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw'))/(tag+'.bin');b=p.read_bytes()
        dclass,body=resource(b,24);refs=[]
        for field in declared_fields(s,s.schema(dclass))['fields']:
            at=body+field['byte_offset'];entry=dict(field=field,source_offset=at,raw16=b[at:at+16].hex())
            if field['type_handle']=='80809B9A':
                target=resource(b,at);entry['typed_target']=dict(schema=f'{target[0]:08X}',offset=target[1],raw32=b[target[1]:target[1]+32].hex())if target else None
            if field['type_handle']in('808029AA','808029AB'):
                entry['array']=typed_array(b,at,s)
            refs.append(entry)
        action_groups=[]
        if tag=='80A5A754':
            for group in typed_array(b,body+0x300,s)['rows']:
                ga=group['offset'];actions=typed_array(b,ga+0x50,s)
                for action in actions['rows']:
                    aa=action['offset'];kind=struct.unpack_from('<b',b,aa+8)[0];relative=struct.unpack_from('<q',b,aa)[0];target=resource(b,aa)if relative and 4<=aa+relative<len(b) else None
                    action.update(unassigned_byte8=kind,source_first_qword_is_in_bounds_relative_pointer=target is not None,payload=dict(schema=f'{target[0]:08X}',offset=target[1],raw64=b[target[1]:target[1]+64].hex())if target else None)
                    action['original_predicate_scalars']=[dict(relative_offset=hex(off),raw=b[aa+off:aa+off+struct.calcsize(fmt)].hex(),value=struct.unpack_from('<'+fmt,b,aa+off)[0])for off,fmt in [(0x28,'H'),(0x148,'f'),(0x14C,'f'),(0x150,'I'),(0x1F0,'f'),(0x1F8,'I'),(0x208,'I')]]
                    action['owned_reciprocal_pair']=owned_pair(b,aa,tag,0x808029CE,0x808029CF)
                    action['source_name10']=f'{struct.unpack_from("<I",b,aa+0x10)[0]:08X}'
                    action['original_predicate_blocks']=dict(condition88=b[aa+0x88:aa+0x98].hex(),actor_relation98=b[aa+0x98:aa+0xB0].hex(),filter128=b[aa+0x128:aa+0x148].hex())
                    action['original_probability_curve160']=decode_scalar_curve(b,aa+0x160,'latest',input_name='original_contact_scalar')
                    action['original_selected_expression190']=dict(pair=dict(instance_schema=f'{struct.unpack_from("<I",b,aa+0x194)[0]:08X}',configuration_offset=struct.unpack_from('<Q',b,aa+0x198)[0]),curve=decode_scalar_curve(b,aa+0x1A0,'latest',input_name='original_action_native_expression'))
                    terminals=typed_array(b,aa+0x218,s)
                    for term in terminals['rows']:
                        ta=term['offset'];tk=struct.unpack_from('<b',b,ta+8)[0];tp=resource(b,ta)
                        term.update(dispatch_kind8=tk,dispatch_branch_rva=hex(struct.unpack_from('<I',n.image,0xBDECD8+tk*4)[0])if 0<=tk<=22 else None,payload=dict(schema=f'{tp[0]:08X}',offset=tp[1],raw64=b[tp[1]:tp[1]+64].hex())if tp else None)
                    action['terminal_events']=terminals
                selectors=typed_array(b,ga+0x18,s)
                for selector in selectors['rows']:
                    selector['source_type_tag8']=f'{struct.unpack_from("<I",b,selector["offset"]+8)[0]:08X}'
                action_groups.append(dict(group=group,owned_reciprocal_pair=owned_pair(b,ga,tag,0x808029CB,0x808029CC),source_name10=f'{struct.unpack_from("<I",b,ga+0x10)[0]:08X}',name10_event_semantics_verified=False,source_type_selectors18=selectors,source_fallback_selector30_raw16=b[ga+0x30:ga+0x40].hex(),source_condition48=struct.unpack_from('<i',b,ga+0x48)[0],actions=actions))
        scalar_fields=[]
        if tag=='80A5A754':
            for relative,fmt,role in [(0x48,'I','definition flags read byBE0F80'),(0x4C,'f','definition gate read byBE10AF'),(0x64,'f','BDFF90 randomized lower endpoint used for target108'),(0x68,'f','BDFF90 randomized upper endpoint used for target108'),(0x6C,'f','BDFF90 BE0B73 copies to targetstate10C used byBDA9A0'),(0x70,'f','BDFF90 BE0C16 copies to targetstate110, conditional authority modifier can multiply'),(0x74,'i','BE12DA count threshold; minus1 selects elapsed100>=110'),(0x78,'b','BD1C96 initializes targetstate114'),(0x80,'b','BD1A88 copies toinstance1B8 compared withtarget134'),(0x81,'b','BD1A95 copies toinstance1BC compared withtarget120'),(0x21C,'f','BE980E field governing target180 admission')]:
                aa=body+relative;scalar_fields.append(dict(offset=hex(relative),source_offset=aa,value=struct.unpack_from('<'+fmt,b,aa)[0],raw=b[aa:aa+struct.calcsize(fmt)].hex(),original_consumer=role))
        sources.append(dict(component=tag,source=pin(p),parts=[dict(field=at,schema=f'{resource(b,at)[0]:08X}',offset=resource(b,at)[1])for at in (8,16,24)],definition_fields=refs,action_groups=action_groups,original_scalar_fields=scalar_fields))
    candidate_writes=[]
    for start,end,_ in n.entries:
        if not 0xBD0000<=start<0xBEA000:continue
        for ins in n.md.disasm(n.image[start:end],BASE+start):
            if not ins.operands or ins.operands[0].type!=X86_OP_MEM or ins.operands[0].mem.disp not in (0x100,0x108,0x10C,0x110,0x160):continue
            if ins.mnemonic not in ('mov','movss','movups','movaps','add','or','and','sub','inc','dec'):continue
            candidate_writes.append(dict(rva=hex(ins.address-BASE),owner=hex(n.owners[start]),bytes=ins.bytes.hex(),instruction=ins.mnemonic+' '+ins.op_str))
    for owner in sorted({int(w['owner'],16)for w in candidate_writes}):
        p=out/'asm'/f'candidate-clock-writer-{owner:08x}.asm';n.dump(owner,p);artifacts.append(pin(p))
    report=dict(schema=1,tool=pin(__file__),image=pin(n.path),sources=sources,types=result,candidate_clock_writes=candidate_writes,candidate_clock_write_scope='Only compiler-decoded current unwind instructions inBD0000..BEA000; field displacement alone is not a target-state type binding',artifacts=artifacts,native_code_executed=False,VM_run=False,GPU_run=False,MC_run=False,individual_effect_test_run=False,production_modified=False)
    p=out/'collision_source_consumers.json';p.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8');print(json.dumps(dict(report=pin(p),asm_functions=len(artifacts))))
if __name__=='__main__':main()
