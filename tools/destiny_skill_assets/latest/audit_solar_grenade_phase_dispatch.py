"""Read-only 245048 Solar Grenade source dispatch archaeology. No game/GL/QA/native execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,sqlite3,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE,CurrentNativeIndex,registrations
from probe_current_native_schemas import declared_fields
from trace_player import resource,array,u32
SK=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
TYPES=['80802AA1','80802DCC','80803FFC','80804020','80803647','8080381D','8080B635','80803648']
def pin(p):
 b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def dump(p,v):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(v,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();out=a.out.resolve()
 if out.exists():raise FileExistsError('Fresh source-only output required')
 lock=json.loads((SK/'source_lock_extended.json').read_text(encoding='utf-8-sig'));exe=_project_path(Path(lock['game_path']))/'destiny2.exe'
 if pin(exe)['sha256']!=lock['exe_sha256'] or lock['exe_version']!='245048.26.10.05.2202.v500_live.main':raise ValueError('Original current source lock changed')
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n);out.mkdir();types={}
 for tag in TYPES:
  row=s.schema(tag);types[tag]=dict(schema=row,declarations=declared_fields(s,row),descriptors=[])
  for identity in row['native_identities']:
   descriptor=int(identity['descriptor'],16)-BASE;refs=n.rip_references(descriptor)
   slots=[];at=0x215C000;needle=struct.pack('<Q',BASE+descriptor)
   while True:
    at=n.image.find(needle,at,0x429E000)
    if at<0:break
    if at%8==0:slots.append(at)
    at+=1
   slotrefs=[]
   for slot in slots:slotrefs.extend(n.rip_references(slot))
   refs+=slotrefs
   entry=dict(identity=identity,descriptor_pointer_slots=[hex(x)for x in slots],original_references=refs);types[tag]['descriptors'].append(entry)
   for owner in sorted({int(r['owner'],16)for r in refs}):n.dump(owner,out/'asm'/f'{tag}-{owner:08x}.asm')
 dump(out/'schema_consumers.json',types)
 regs=[]
 for start,end in [(0xFA4421,0xFA6168),(0x84533C,0x845A93),(0x6D30BC,0x6D82B9)]:regs.extend(registrations(n,start,end))
 selected=[]
 descriptors={identity['descriptor']:tag for tag,row in types.items()for identity in row['schema']['native_identities']}
 for r in regs:
  if r['descriptor'] not in descriptors:continue
  r=dict(r,schema=descriptors[r['descriptor']]);selected.append(r)
  for method in r['methods']:
   at=int(method['callback'],16)-BASE
   if at and n.entry(at):n.dump(at,out/'asm'/f"{r['schema']}-method{method['ordinal']:02}-{at:08x}.asm")
 dump(out/'admitted_method_registrations.json',selected)
 source={};db=sqlite3.connect((SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
 for tag,folder in [('80C3474B','solar_element_owners_20261013_run1'),('80A5A754','solar_grenade_field_owner_20261013_run1'),('80C356F5','solar_grenade_field_owner_20261013_run1')]:
  p=_project_path(Path('E:/A2'))/folder/'raw'/f'{tag}.bin';b=p.read_bytes();parts={str(o):dict(schema=f'{resource(b,o)[0]:08X}',offset=resource(b,o)[1])for o in [8,16,24]}
  source[tag]=dict(source=pin(p),typed_parts=parts)
  if tag=='80A5A754':
   body=resource(b,24)[1];edge=body+0x240;h64=f'{struct.unpack_from("<Q",b,edge+8)[0]:016X}';rows=db.execute('select hash32,class,package,record_offset from hash64 where hash64=?',(h64,)).fetchall()
   source[tag]['definition_effect_reference']=dict(definition_offset=body,field_offset='0x240',raw_handle=f'{u32(b,edge):08X}',hash64_offset=edge+8,hash64=h64,physical_targets=[dict(hash32=f'{r[0]:08X}',schema=f'{r[1]:08X}',package=r[2],record_offset=r[3])for r in rows])
 dump(out/'source_component_pairs.json',source)
 report=dict(schema=1,source_version=lock['exe_version'],tool=pin(_project_path(Path(__file__))),lock=pin(SK/'source_lock_extended.json'),exe=pin(exe),mapped_image=pin(n.path),scope='Exact Solar Grenade definition/instance pairs and their original compiler identity consumers; static source only',types=list(types),registrations=[dict(schema=r['schema'],method_count=len(r['methods']))for r in selected],native_code_executed=False,GPU_run=False,MC_run=False,production_modified=False,native_phase_verified=False)
 dump(out/'receipt.json',report);print(json.dumps(report))
if __name__=='__main__':main()
