"""Static receipt of Solar A7BD Work13 -> AD9E and its original95B99 inputs.

No callback/VM/shader/game is run. Actual lifecycle admission remains distinct
from authored default references and the reachable sequence branch.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, shutil, sqlite3, struct, sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import CurrentNativeIndex,BASE
from source_object_channels import component,decode
from source_fire_effects import sequence_nodes
from trace_player import array,resource
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def need(v,m):
 if not v:raise ValueError(m)
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();need(not a.out.exists(),'Fresh directory required');a.out.mkdir(parents=True);(a.out/'source').mkdir();(a.out/'native').mkdir()
 pack=EV/'solar_grenade_ff_package_sources_run1'
 paths={
 '80A5A7BD':pack/'wrappers/80A5A7BD.bin','80C3576A':_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin')),
 '80C3576B':pack/'raw/80C3576B.bin','80A5AD9E':pack/'wrappers/80A5AD9E.bin','80C357D9':pack/'raw/80C357D9.bin','80C357D6':pack/'raw/80C357D6.bin',
 '80A5A754':_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80A5A754.bin'))}
 data={};sources={}
 for t,p in paths.items():
  q=a.out/'source'/p.name;shutil.copyfile(p,q);data[t]=q.read_bytes();sources[t]=dict(original=pin(p),snapshot=pin(q))
 b=data['80C3576A'];w=0x4290
 need(struct.unpack_from('<I',b,w-4)[0]==0x80808485 and b[w+28]==16,'Actual Work13 source type changed')
 need(b[w+0x67]==2,'Actual actor creation branch changed')
 need(struct.unpack_from('<I',b,w+8)[0]==0 and struct.unpack_from('<4f',b,w+12)==(0,0,0,0),'Work13 clock/flags changed')
 h=struct.unpack_from('<Q',b,w+0x78)[0];need(h==0xADBE39385EF50000,'Actual child Hash64 changed')
 index=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/package_index.sqlite3');db=sqlite3.connect('file:'+str(index)+'?mode=ro',uri=True)
 found=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(f'{h:016X}',)).fetchall();need(len(found)==1 and found[0][:2]==(0x80A5AD9E,0x80809AD8),'Actual child physical reference changed')
 parent_nodes=sequence_nodes(b);groups=[]
 for index_ in [0,1,2,5]:
  r=next(x for x in parent_nodes if x['group']=='group' and x['index']==index_);p=r['offset'];r=dict(r,native_kind=b[p+28],flags=struct.unpack_from('<I',b,p+8)[0],delay_duration=list(struct.unpack_from('<4f',b,p+12)));need(r['native_kind'] in [0,1],'New conditional ancestor group must be reviewed');groups.append(r)
 rt=resource(b,16)[1];bound=array(b,rt+0x100,48);wrapper=data['80A5A7BD'];graph=component(data['80C3576B'],'80C3576B');child_graph=component(data['80C357D9'],'80C357D9');parameters=[]
 expected=['99B1D826','8FB45D39','42771EB3','25A3FBC0','DCF6345E']
 for q in array(b,w+0xA0,72):
  key=f'{struct.unpack_from("<I",b,q+64)[0]:08X}';code=bytes(b[x]for x in array(b,q,1));refs=[struct.unpack_from('<I',b,x)[0]for x in array(b,q+48,4)]
  need(code.hex()=='4a014c00' and len(refs)==1 and not array(b,q+16,16),'Work parameter is no longer original one-input passthrough')
  p=bound[refs[0]];defo=struct.unpack_from('<Q',b,p+8)[0];need(struct.unpack_from('<I',b,defo+32)[0]==int(key,16),'Source bound input identity changed')
  bindings=[]
  for at in array(wrapper,24,56):
   ep=[struct.unpack_from('<IIQII',wrapper,at+x)for x in [0,24]]
   if ep[0][:3]==(0x80C3576A,0x80809591,defo):bindings.append(dict(offset=at,endpoints=ep))
  need(len(bindings)==1 and bindings[0]['endpoints'][1][:3]==(0x80C3576B,0x808095CF,0x9F0),'Actual source channel graph binding changed')
  need(key in child_graph['channels'],'Actual AD9E receiving key absent')
  parameters.append(dict(offset=q,key=key,raw72_hex=b[q:q+72].hex(),bytecode=code.hex(),source_sequence_bound_index=refs[0],source_sequence_bound_definition=defo,binding=bindings[0],expression=decode(code,[],['reserved_default_seed',key]),source_graph_channel=graph['channels'][key],source_graph_namespace_entries={k:[e for e in es if e['hash']==key]for k,es in graph['namespace_tables'].items()},target_graph_channel=child_graph['channels'][key],target_namespace_entries={k:[e for e in es if e['hash']==key]for k,es in child_graph['namespace_tables'].items()}))
 need([r['key']for r in parameters]==expected,'Five actual creation parameter keys changed')
 # A754 supplies A7BD by default, before the independently reviewed override.
 effect=data['80A5A754'];defo=24+struct.unpack_from('<q',effect,24)[0];need(struct.unpack_from('<Q',effect,defo+0x248)[0]==0xCB1E4056BACA0000,'A754 default A7BD reference changed')
 child_nodes=sequence_nodes(data['80C357D6'])
 for r in child_nodes:r['native_kind']=data['80C357D6'][r['offset']+28]
 n=CurrentNativeIndex();checks=[]
 for rva,want in {
  0x142E645:'lea rcx, [rbx + 0xa0]',0x142E64C:'mov rdx, rdi',0x142E656:'call 0x1410e7980',
  0x142E65B:'movzx eax, byte ptr [rbx + 0x67]',0x142E661:'je 0x14142f64c',0x142F2B3:'call 0x141435b90',0x142F4C6:'call 0x141435b90',
  0x10E7A2D:'mov dword ptr [rsi + rbx + 0x20], eax',0x10E7A63:'mov dword ptr [rsp + 0x20], 1',0x10E7A6E:'call 0x1410ef890',0x10E7A7C:'movups xmmword ptr [rsi + rbx + 0x30], xmm0',
  0x10EF8C3:'movsxd r10, dword ptr [rsp + 0x50]',0x10EF8D7:'add r10, r9',0x10EF8F7:'mov rdx, qword ptr [rsi + 0x108]',0x10EF98E:'movups xmm0, xmmword ptr [rdx]',0x10EF995:'movdqu xmmword ptr [r10], xmm0',0x10EF9B9:'call 0x140443750',
  0xE26CC:'call 0x1400e0800',0xE26DF:'call 0x1400e0710',0xE085D:'movsx ecx, word ptr [rbx + 0x198]',0xE0872:'lea r8, [rbx + 0x178]',0xE0895:'call 0x1400e3450',
  0x1D67D81:'mov r10d, 0x811c9dc5',0x1D67D8A:'je 0x141d67dbf',0x1D67D90:'imul r10d, r10d, 0x1000193',0x1D67DB7:'xor r10d, eax',0x1D67DD2:'mov dword ptr [rbx], r10d',
 }.items():
  i=next(n.md.disasm(n.image[rva:rva+15],BASE+rva));got=i.mnemonic+' '+i.op_str;need(got==want,f'Original instruction changed{rva:X}:{got}');checks.append(dict(rva=f'{rva:08X}',instruction=got,bytes=bytes(i.bytes).hex()))
 native=[]
 for rva in [0x142E3C0,0x1435B90,0x10E7980,0x10EF890,0xE03C0,0xE2680,0xE0800,0x1D67D60,0x1906040,0x19064D0,0x1E3040]:
  p=a.out/'native'/f'{rva:08X}.asm';parts=n.dump(rva,p);native.append(dict(rva=f'{rva:08X}',parts=parts,file=pin(p)))
 report=dict(schema=1,source_version='245048.26.10.05.2202.v500_live.main',inventory_hash=2216698406,tool=pin(__file__),image=pin(n.path),source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),package_index=pin(index),sources=sources,
  actual_child=dict(sequence='80C3576A',work_index=13,work_offset=w,schema='80808485',native_kind=16,branch67=2,flags=0,start=0,delay_duration=[0,0,0,0],pattern_ref_offset=w+0x70,pattern_ref_raw16_hex=b[w+0x70:w+0x80].hex(),hash64=f'{h:016X}',wrapper='80A5AD9E',hash64_physical_row=found[0]),
  original_admission=dict(ancestor_groups=groups,kind0='ordered children, wait for blocking child',kind1='start all children in source order',preceding_work='Work12 schema91D7/kind0',own_aspect_or_fragment_gate_identified=False,default_A754_pattern='A7BD at2AA1+240',actual_A7BD_lifecycle_pending_admission_verified=False,scope='An authored default and an ordered reachable child are not proof of every actual cast. Generic factory/owner transform conditions are retained.'),
  creation_inputs=parameters,creation_context=dict(type='80809599',builder='10E7980',rows='max32,32byte hash+float4',source_rows='72byte8080849C',evaluator='10EF890 reserves slot0 then loads actual bound refs starting arg5=1',apply='E03C0 ->E2680 ->E0800 ->E0710',imports='E0800 searches definition+178 within+198/+19A optionalrange; may patch default namespace imports',inline='4 keys at420/440/460/480 withfloat4 at430/450/470/490; localfirst thenimports'),
  actual_child_sequence=dict(tag='80C357D6',node_count=len(child_nodes),work_count=sum(r['group']!='group'for r in child_nodes),nodes=child_nodes,recursive_geometry_and_dependencies_assigned_to='solar_effects'),
  empty_namespace=dict(hash='811C9DC5',original_hash_rva='01D67D60',algorithm='case-folded FNV-1: seed811 thenmultiply01000193 thenxorbyte; non-null empty string retainsseed; nullstring separatelyhash0',decoder_parent_label='namespace import table, not a human parent actor name',named_parent='5F6317D5',invalid_handle='FFFFFFFF is distinct'),
  excluded_19064D0=dict(handler='1906040 registered by1E3040 asWorkkind37',caller='1906040@1906489 ->19064D0 ->10E7980 ->641D60',actual_original_four_sequences_have_kind37=False,not_assigned_to_current_Solar_Work13=True),
  instruction_assertions=checks,native_snapshots=native,remaining=['Resolve actual A7BD95B99 creation inputs, including its42771 default import and external leaves, rather than assuming a DAB parent peer is the only writer.','Original generic actor create and lifecycle pending conditions remain required; no aspect membership is inferred from this child size.','AD9E child357D6 owned dependencies must be expanded; original32 particles are not an exhaustive complete skill inventory.'],
  source_only=True,original_callbacks_executed=False,VM_run=False,GL_run=False,MC_run=False,compile_run=False,whole_skill_complete=False,partial_test_allowed=False)
 p=a.out/'receipt.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
