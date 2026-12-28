"""Read-only current-image research for the full Solar Grenade emitter ABI.

This does not run native code, a VM fixture, a shader or Minecraft. Byte offsets
are search seeds only; candidates become evidence only after instruction-boundary
and operand checks. Old-build descriptor meanings remain hypotheses until the
current consumer's source-pointer/dataflow is recovered.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,re,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from audit_bow_factory_source_callers_current import declared_fields
from capstone import x86 as cx

def pin(p):
    p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def save(p,value):
    p.parent.mkdir(parents=True,exist_ok=True)
    with p.open('x',encoding='utf8')as f:json.dump(value,f,indent=2,allow_nan=False);f.write('\n')

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    if a.out.exists():raise FileExistsError('Fresh source-only output required')
    native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native);image=native.image
    tags=['808067B9','808067BA','808091E7','80809205','80809204','80806920','80806926','80808179']
    declarations={}
    for tag in tags:
        row=schemas.schema(tag);fields=declared_fields(schemas,int(tag,16));at=int(row['metadata_rva'],16)
        raw=image[at:at+row['metadata_size']];p=a.out/'schema_raw'/(tag+'.bin');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(raw)
        declarations[tag]=dict(identity=row,fields=fields,raw=pin(p))
    # Candidate byte or packed-word loads of the expected current program
    # descriptor pair. A packed word load can mask/shift bank and lane later;
    # restricting this search to two byte loads would miss that consumer.
    # Descriptor table starts0x88 in serialized245048 CPU programs, but that
    # alone does not prove the initialized native resource has that layout.
    seeds=set()
    for disp in range(0x88,0xfa):
        needle=struct.pack('<I',disp)
        for hit in re.finditer(rb'\x0f[\xb6\xb7][\x80-\xbf].{0,1}'+re.escape(needle),image[0x1000:0x215c000],re.DOTALL):
            at=hit.start()+0x1000;entry=native.entry(at)
            if entry:seeds.add(native.owners[entry[0]])
    rows=[]
    wanted=set(range(0x88,0xfa))
    for owner in sorted(seeds):
        accesses=[];instructions=[];calls=[]
        for start,end,unwind in native.groups[owner]:
            for ins in native.md.disasm(image[start:end],BASE+start):
                instructions.append(ins)
                for op in ins.operands:
                    if op.type==cx.X86_OP_MEM and op.size in (1,2) and op.mem.disp in wanted and ins.mnemonic=='movzx':
                        accesses.append(dict(rva=hex(ins.address-BASE),instruction=ins.mnemonic+' '+ins.op_str,
                            base=ins.reg_name(op.mem.base),index=ins.reg_name(op.mem.index),displacement=op.mem.disp,operand_bytes=op.size))
                if ins.mnemonic=='call'and ins.operands and ins.operands[0].type==cx.X86_OP_IMM:
                    calls.append(dict(site=hex(ins.address-BASE),target=hex(ins.operands[0].imm-BASE)))
        bybase={}
        for row in accesses:bybase.setdefault(row['base'],set()).add(row['displacement'])
        pairs={base:sorted(ds)for base,ds in bybase.items()if any({offset,offset+1}<=ds for offset in range(0x88,0xf9,2))}
        words=[row for row in accesses if row['operand_bytes']==2 and row['displacement']%2==0]
        if not pairs and not words:continue
        path=a.out/'native_asm'/f'{owner:08x}.asm';native.dump(owner,path)
        rows.append(dict(owner_rva=hex(owner),descriptor_byte_pairs_by_base=pairs,packed_word_candidates=words,accesses=accesses,direct_calls=calls,
                         asm=pin(path),source_program_pointer_verified=False,semantic_roles_verified=False))
    report=dict(schema=1,scope='Static original245048 instruction and compiler-declaration analysis only',tool=pin(__file__),
        native_image=dict(path=str(native.path.resolve()),sha256=native.sha256,partial_bootstrap_snapshot=True),
        declarations=declarations,candidate_unwind_owners=len(seeds),paired_byte_load_candidates=rows,
        individual_effect_test_run=False,native_code_executed=False,VM_executed=False,GL_run=False,MC_run=False,
        production_modified=False,complete_skill=False,full_skill_test_allowed=False)
    save(a.out/'report.json',report)
    print(json.dumps(dict(out=str(a.out),candidate_owners=len(seeds),paired_candidates=len(rows),
                         candidates=[dict(owner=r['owner_rva'],pairs=r['descriptor_byte_pairs_by_base'])for r in rows])))

if __name__=='__main__':main()
