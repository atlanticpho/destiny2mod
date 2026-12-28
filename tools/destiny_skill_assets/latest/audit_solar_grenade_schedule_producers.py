"""Solar Grenade 2216698406 source-only channel/scheduler archaeology.

Reads the SHA-frozen 245048 image and exact-owned extracted resources. No
native execution, GL, Minecraft, production/QA mutation or visual test occurs.
Fresh outputs preserve every earlier partial result and its unresolved edges.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct, sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'tools/destiny_skill_assets/latest')),str(_project_path(ROOT/'build/weapon-tools/python'))]
from capstone import x86_const as cx
from divinity_current_native_index import BASE,CurrentNativeIndex,registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_object_channels import component
from source_fire_effects import sequence_nodes

KEYS=('72AC5D68','D2163A00','FF04497C','B0A4D3F0')
SOURCE={
 '80C34750':_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C34750.bin')),
 '80C35726':_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80C35726.bin')),
 '80C3474F':_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C3474F.bin')),
 '80C35721':_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80C35721.bin')),
 '80C3576A':_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin')),
}
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def save(p,v):p.write_text(json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf8')
def dump(n,rva,out,label):
 entry=n.entry(rva)
 if entry is None:return dict(rva=f'{rva:08X}',unwind_owner=None)
 owner=n.owners[entry[0]];dest=out/f'{label}-{owner:08X}.asm';n.dump(rva,dest)
 return dict(rva=f'{rva:08X}',owner=f'{owner:08X}',disassembly=pin(dest))
def hash_uses(n,key,out):
 value=int(key,16);needle=struct.pack('<I',value);at=0;raw=[];instruction_uses=[];owners={}
 while True:
  at=n.image.find(needle,at)
  if at<0:break
  raw.append(f'{at:08X}');entry=n.entry(at)
  if entry is not None:
   for ins in n.md.disasm(n.image[entry[0]:entry[1]],BASE+entry[0]):
    if not ins.address<=BASE+at<ins.address+ins.size:continue
    if any(o.type==cx.X86_OP_IMM and (o.imm&0xffffffff)==value for o in ins.operands):
     owner=n.owners[entry[0]];owners[owner]=dump(n,owner,out,'hash-'+key)
     instruction_uses.append(dict(site=f'{ins.address-BASE:08X}',owner=f'{owner:08X}',instruction=ins.mnemonic+' '+ins.op_str))
  at+=1
 return dict(hash=key,raw_occurrences=raw,aligned_immediate_instructions=instruction_uses,functions=list(owners.values()),producer_verified=False)
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--hash',action='append',default=[]);ap.add_argument('--rip-target',action='append',default=[]);ap.add_argument('--dump',action='append',default=[]);ap.add_argument('--schema',action='append',default=[]);a=ap.parse_args()
 if a.out.exists():raise FileExistsError('Fresh evidence directory required')
 a.out.mkdir(parents=True);n=CurrentNativeIndex();schemas=CurrentSchemaIndex(n)
 graphs={};sequences={};wanted={'80809597','808095B1','80808179','808067B9',*a.schema}
 for tag,path in SOURCE.items():
  if not path.exists():continue
  b=path.read_bytes();body=24+struct.unpack_from('<q',b,24)[0];kind=struct.unpack_from('<I',b,body-4)[0]
  if kind==0x80809597:graphs[tag]=dict(source=pin(path),graph=component(b,tag))
  elif kind==0x80808179:
   nodes=sequence_nodes(b)
   for row in nodes:row['duration']=struct.unpack_from('<f',b,row['offset']+20)[0];wanted.add(row['schema'])
   sequences[tag]=dict(source=pin(path),nodes=nodes)
 declarations={}
 for value in sorted(wanted):
  try:
   s=schemas.schema(value);declarations[value]=dict(schema=s,fields=declared_fields(schemas,s))
  except Exception as e:declarations[value]=dict(error=str(e))
 dispatch={}
 for opcode in (1,2,3,4,0x28,0x29,0x2a,0x45,0x4a,0x4c):
  handler=struct.unpack_from('<I',n.image,0x446690+opcode*4)[0]
  following=[struct.unpack_from('<I',n.image,0x446690+i*4)[0]for i in range(0x50)]
  end=min([h for h in following if handler<h<handler+2048]or[handler+512])
  dest=a.out/f'object-op{opcode:02X}-{handler:08X}.asm';instructions=list(n.md.disasm(n.image[handler:end],BASE+handler))
  dest.write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n',encoding='utf8')
  dispatch[f'{opcode:02X}']=dict(handler=f'{handler:08X}',snippet=pin(dest))
 uses=[hash_uses(n,key,a.out)for key in dict.fromkeys((*KEYS,*a.hash))]
 hash_declarations=[]
 metadata_hash_owners=[]
 for schema_row in schemas.rows.values():
  metadata=int(schema_row['metadata_rva'],16);extent=schema_row['metadata_size']
  if not any(struct.pack('<I',int(key,16))in n.image[metadata:metadata+extent]for key in KEYS):continue
  occurrences=[]
  for key in KEYS:
   needle=struct.pack('<I',int(key,16));at=metadata
   while True:
    at=n.image.find(needle,at,metadata+extent)
    if at<0:break
    occurrences.append(dict(hash=key,rva=f'{at:08X}',offset_in_metadata=at-metadata,nearby_hex=n.image[max(metadata,at-24):min(metadata+extent,at+40)].hex()));at+=1
  metadata_hash_owners.append(dict(schema=schemas.schema(schema_row['schema']),occurrences=occurrences))
  try:fields=declared_fields(schemas,schema_row)
  except Exception:continue
  admitted=[r for r in fields.get('fields',[])if r['name_hash']in KEYS]
  if admitted:hash_declarations.append(dict(schema=schemas.schema(schema_row['schema']),declared_fields=fields,matching_fields=admitted))
 rip={target:n.rip_references(int(target,16))for target in a.rip_target}
 for target,references in rip.items():
  for owner in sorted({int(v['owner'],16)for v in references}):dump(n,owner,a.out,'rip-'+target)
 descriptor_to_schema={v['descriptor']:key for key,row in declarations.items()for v in row.get('schema',{}).get('native_identities',[])}
 native_methods=[]
 for start,end in ((0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),(0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66)):
  for row in registrations(n,start,end):
   if row['descriptor']not in descriptor_to_schema:continue
   row=dict(row,schema=descriptor_to_schema[row['descriptor']]);native_methods.append(row)
   for method in row['methods']:
    callback=int(method['callback'],16)-BASE
    if callback>0:dump(n,callback,a.out,row['schema']+'-method%02d'%method['ordinal'])
 functions=[dump(n,int(rva,16),a.out,'selected')for rva in a.dump]
 report=dict(schema=1,source_version='245048.26.10.05.2202.v500_live.main',inventory_hash=2216698406,tool=pin(__file__),image=dict(path=str(n.path),sha256=n.sha256),graphs=graphs,sequences=sequences,schema_declarations=declarations,native_methods=native_methods,object_dispatch=dispatch,hash_uses=uses,hash_declarations=hash_declarations,metadata_hash_owners=metadata_hash_owners,rip_references=rip,functions=functions,native_executed=False,GL_MC_run=False,production_or_QA_modified=False,live_producer_closed=False)
 save(a.out/'receipt.json',report)
 print(json.dumps(dict(output=str(a.out),graphs=len(graphs),sequences=len(sequences),hash_instruction_uses={r['hash']:len(r['aligned_immediate_instructions'])for r in uses},native_executed=False)))
if __name__=='__main__':main()
