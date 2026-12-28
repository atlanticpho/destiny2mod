"""Static-only continuation of Solar kind28 phase clock. Never executes native code."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct, sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')), str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex, BASE,registrations
from source_named_fields import decode_interface_accessor
from capstone.x86 import X86_OP_MEM,X86_OP_IMM,X86_REG_RIP
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_barrel_recoil import owned_pair
from hud_transition import decode_scalar_curve
import numpy as np

def pin(p):
    p=_project_path(Path(p));b=p.read_bytes()
    return dict(path=str(p.resolve()), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--rva',type=lambda x:int(x,16),nargs='*',default=[])
    ap.add_argument('--xref',type=lambda x:int(x,16),nargs='*',default=[])
    a=ap.parse_args();out=a.out.resolve()
    if out.exists():raise FileExistsError('Fresh static output required')
    n=CurrentNativeIndex();out.mkdir(parents=True)
    funcs=[0x10D22E0,0x233230,0x2339C0,0x234000,0x662D60,0x6606D0,0x664980,0x233140,0xBFDE30]+a.rva
    artifacts=[];constants=[];xrefs=[]
    for target in a.xref:
        for alignment in range(4):
            size=(0x215C000-0x1000-alignment)//4
            words=np.frombuffer(n.image,dtype='<i4',count=size,offset=0x1000+alignment).astype('i8')
            positions=np.arange(size,dtype='i8')*4+0x1000+alignment
            for pos in positions[np.flatnonzero(words+positions+4==target)].tolist():
                if n.image[pos-1] not in (0xE8,0xE9):continue
                e=n.entry(pos-1)
                if not e:continue
                for ins in n.md.disasm(n.image[e[0]:e[1]],BASE+e[0]):
                    if ins.address!=BASE+pos-1:continue
                    if ins.mnemonic in ('call','jmp') and ins.operands[0].type==X86_OP_IMM and ins.operands[0].imm==BASE+target:
                        owner=n.owners[e[0]];xrefs.append(dict(target=hex(target),rva=hex(pos-1),owner=hex(owner),instruction=ins.mnemonic+' '+ins.op_str));funcs.append(owner)
    for at in sorted(set(funcs)):
        p=out/'asm'/f'{at:08x}.asm'
        if n.entry(at):parts=n.dump(at,p)
        else:
            rows=[];end=at
            bounds={0x233140:0x23316C,0x233230:0x23325C,0x2339C0:0x2339EB,0x234000:0x23402B,0x6D1600:0x6D162B,0xBDA9A0:0xBDAA12}
            limit=bounds.get(at,at+256)
            for ins in n.md.disasm(n.image[at:limit],BASE+at):
                rows.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}');end=ins.address+ins.size-BASE
                if ins.mnemonic=='ret' and at not in bounds:break
            p.parent.mkdir(exist_ok=True);p.write_text('; no unwind entry; exact interface bounds where known, otherwise first ret limited to256 source bytes\n'+'\n'.join(rows)+'\n',encoding='utf8');parts=[(at,end,None)]
        artifacts.append(pin(p))
        for start,end,_ in parts:
            for ins in n.md.disasm(n.image[start:end],BASE+start):
                for op in ins.operands:
                    if op.type==X86_OP_MEM and op.mem.base==X86_REG_RIP:
                        target=ins.address+ins.size+op.mem.disp-BASE
                        if 0<=target<len(n.image)-8:
                            v=n.image[target:target+8]
                            constants.append(dict(instruction_rva=hex(ins.address-BASE),instruction=ins.mnemonic+' '+ins.op_str,target_rva=hex(target),raw8=v.hex(),pointer64=hex(struct.unpack_from('<Q',v)[0]),f32=struct.unpack_from('<f',v)[0],f64=struct.unpack_from('<d',v)[0]))
    p=_project_path(ROOT/'../A2/solar_grenade_phase_dispatch_20261013_run4/direct_raw/80C36AC1.bin')
    if not p.exists():p=_project_path(Path('E:/A2/solar_grenade_phase_dispatch_20261013_run4/direct_raw/80C36AC1.bin'))
    schemas={};s=CurrentSchemaIndex(n)
    for tag in ('80803647','80803648','8080365B','8080365C','8080381B','8080381C','8080364D','8080381D','8080862F','80808630'):
        row=s.schema(tag);schemas[tag]=dict(schema=row,fields=declared_fields(s,row))
    names_by_descriptor={r['descriptor']:name for name,rows in s.identities.items()for r in rows}
    source_by_name={}
    for tag,row in s.rows.items():source_by_name.setdefault(int(row['name_hash'],16),[]).append(f'{tag:08X}')
    for row in constants:
        if row['pointer64'] in names_by_descriptor:
            row['pointer_primary_native_schemas']=source_by_name.get(names_by_descriptor[row['pointer64']],[])
        elif BASE+0x276A000<=int(row['pointer64'],16)<BASE+0x429E000:
            needle=struct.pack('<Q',int(row['pointer64'],16));at=0x215C000;matches=[]
            while True:
                at=n.image.find(needle,at,0x276A000)
                if at<0:break
                if at%8==0:
                    name,zero=struct.unpack_from('<II',n.image,at+8)
                    if zero==0 and name in source_by_name:matches.append(dict(identity_rva=hex(at),name_hash=f'{name:08X}',source_schemas=source_by_name[name]))
                at+=1
            row['pointer_other_immutable_identity_candidates']=matches
    source=_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C3474B.bin'));b=source.read_bytes();definition=12368
    scalars={hex(at):dict(offset=definition+at,raw4=b[definition+at:definition+at+4].hex(),f32=struct.unpack_from('<f',b,definition+at)[0])for at in (0x98,0x9C)}
    expression=owned_pair(b,definition+0x38,'80C3474B',0x8080862F,0x80808630)
    curve=decode_scalar_curve(b,definition+0x38+16,'latest',input_name='native_wall_clock_input')
    methods=[]
    for reg in registrations(n,0x6D30BC,0x6D82B9):
        matches=[tag for tag,row in schemas.items()if reg['descriptor']in{x['descriptor']for x in row['schema']['native_identities']}]
        if not matches:continue
        methods.append(dict(schemas=matches,**reg))
    clock_contract=dict(tick_scale=673200.0,marker_divisor=30.0,physical_unit_name_assigned=False,elapsed_initial='340E10 zero ->17BC5B3 state288',elapsed_delta='6DAB70 reads callerContext48 ->BFDE76 adds uint64 ticks',rate='233230 ->AC1 ordinal4 ->364D selector17/660B10 ->664740 ->default365C+20 ->1649AD0; default source862F+38 curve is constant1; modifiers remain conditional',default_secondary='10D22E0(f32(.066600002348423*inverseRate))->state290',default_primary='10D22E0(f32(.25999999046325684*inverseRate))->state298',marker_primary_can_be_overwritten='17BCDCE marker1 then17BD016 getter15 primary duration; 17C0228 may later replace298 for next original marker',primary_ordinary_continuation='17C020C state274==0 ->17C024B phase3 ->17C0260',unresolved=['complete collision/lifecycle transition into A754 method54','actual mutable source handle materialization','modifier selection and complete actor admission conditions'])
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarGrenadePhaseClock.java')
    nested=7472+0x650
    nested_pair=owned_pair(b,nested,'80C3474B',0x8080364D,0x8080381D)
    source381D=dict(offset=nested,owned_reciprocal_pair=nested_pair,raw_first32=b[nested:nested+32].hex(),native_scope_link_flag15=b[nested+0x15],
        declared_owner_fields=dict(instance3648=[f for f in schemas['80803648']['fields']['fields'] if f['name_hash']=='03127261'],definition3647=[f for f in schemas['80803647']['fields']['fields'] if f['name_hash']=='03127261']),
        generic364D_instance_source_offset=192+0x9A0,
        separate_phase_runtime='main+D20 is initialized by180A360 from definition+650;668F75..668F7F binds its relative address atmain+B60, not the declared364D atmain+9A0',
        primary_native_scope_link='661FA0 6621B1..66220D resolves the same364D owner and saves definition[r14+8];662779 reads definition+15 before DAB10@66279F',
        primary_DAB10_branch_taken_for_original_Solar=b[nested+0x15]!=0,
        different_definition365C_flag15_must_not_be_substituted=b[definition+0x15])
    report=dict(schema=1,tool=pin(__file__),image=pin(n.path),source_accessor=pin(p),accessor=decode_interface_accessor(p.read_bytes()),source=pin(source),source381D=source381D,source365C=dict(offset=definition,raw_A0=b[definition:definition+0xA0].hex(),scalars=scalars,rate_expression_pair=expression,rate_curve=curve),clock_contract=clock_contract,unregistered_java_clock=pin(java),schemas=schemas,methods=methods,constants=constants,xrefs=xrefs,artifacts=artifacts,native_code_executed=False,VM_run=False,GPU_run=False,MC_run=False,individual_effect_test_run=False,production_modified=False)
    (out/'static_clock_trace.json').write_text(json.dumps(report,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(out/'static_clock_trace.json'),functions=len(artifacts))))
if __name__=='__main__':main()
