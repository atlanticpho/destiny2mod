"""Actual A74B modifier fallback writes its own graph imports; static evidence only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,shutil,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from current_native_schema_index import CurrentSchemaIndex
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from trace_player import array,resource
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def need(v,m):
 if not v:raise ValueError(m)
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();need(not a.out.exists(),'Fresh evidence required');a.out.mkdir(parents=True);(a.out/'source').mkdir();(a.out/'native').mkdir()
 pack=EV/'solar_grenade_ff_package_sources_run1';paths={'80A5A74D':pack/'wrappers/80A5A74D.bin','80A5A74B':pack/'raw/80A5A74B.bin','80C34750':pack/'raw/80C34750.bin','80C3A7FD':EV/'solar_grenade_graph_accessors_run1/raw/80C3A7FD.bin'};data={};sources={}
 for t,p in paths.items():
  q=a.out/'source'/p.name;shutil.copyfile(p,q);data[t]=q.read_bytes();sources[t]=dict(original=pin(p),snapshot=pin(q))
 b=data['80A5A74D'];owned=[f'{struct.unpack_from("<I",b,p)[0]:08X}'for p in array(b,8,12)];need('80A5A74B'in owned and '80C34750'in owned,'Actual same-actor graph/action bundle ownership changed')
 b=data['80A5A74B'];de=resource(b,24)[1];rows=array(b,de+0xB8,16);row=rows[9];need(struct.unpack_from('<IffI',b,row)==(0x3C7695DB,0.0,1.0,0),'Actual3C modifier row changed')
 g=component(data['80C34750'],'80C34750');imports=[r for r in g['namespace_tables']['parent']if r['hash']=='3C7695DB'];need(len(imports)==1,'Actual same-actor graph import changed')
 ac=decode_interface_accessor(data['80C3A7FD']);need(ac['instance_interface']=='808095CE' and [(r['owner_schema'],r['selector'])for r in ac['entries']]==[('808095B1',i)for i in range(8,16)],'Actual95CE accessor changed')
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n);ds={x['descriptor']for x in s.schema('808095B1')['native_identities']};reg=[]
 for lo,hi in [(0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),(0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66)]:reg.extend(r for r in registrations(n,lo,hi)if r['descriptor']in ds)
 need(len(reg)==1 and int(reg[0]['methods'][13]['callback'],16)==BASE+0xE0800 and int(reg[0]['methods'][10]['callback'],16)==BASE+0xE0710,'Actual graph lookup/setter changed')
 checks=[]
 for at,want in {0x2C60A1:'mov rax, qword ptr [rip + 0x25b3bc8]',0x2C609A:'lea r8, [rdi + 0x80]',0x2C60AD:'call 0x1400decf0',0xDECF6:'mov r9d, dword ptr [rcx + 0x24]',0xDED50:'call 0x1400dbb40',0xDED66:'call 0x141677ac0',0x2C6CF7:'lea rdx, [rsp + 0x20]',0x2C6D03:'call 0x14008d800',0x2C6D0B:'jne 0x1402c6d23',0x2C6D1B:'call 0x140dc0d20',0xDC0D30:'add r8, 0xa8',0xDC0D54:'call r8',0x29C420:'add rax, 0x60',0x29C427:'jmp qword ptr [rax]',0x2C679B:'call 0x14029c410',0x6D2F40:'add r10, 0x48',0x6D2F80:'add r10, 0x60'}.items():
  i=next(n.md.disasm(n.image[at:at+15],BASE+at));got=i.mnemonic+' '+i.op_str;need(got==want,f'Original instruction changed{at:X}:{got}');checks.append(dict(rva=f'{at:08X}',instruction=got,bytes=bytes(i.bytes).hex()))
 i=next(n.md.disasm(n.image[0x2C60A1:0x2C60B0],BASE+0x2C60A1));slot=i.address+i.size+i.operands[1].mem.disp-BASE;descriptor=struct.unpack_from('<Q',n.image,slot)[0];need(slot==0x2879C70 and descriptor==0x1432DBCF0,'Actual graph interface descriptor changed')
 native=[]
 for at in [0x2C6010,0xDECF0,0x2C6B30,0x2C60E0,0x2C6D70,0xDC0D20,0xE0800,0xE0710]:
  p=a.out/'native'/f'{at:08X}.asm';parts=n.dump(at,p);native.append(dict(rva=f'{at:08X}',parts=parts,file=pin(p)))
 for at,end in [(0x1677AC0,0x1677AE4),(0x29C410,0x29C436),(0x6D2F30,0x6D2F67),(0x6D2F70,0x6D2FA7)]:
  p=a.out/'native'/f'{at:08X}.asm';ins=list(n.md.disasm(n.image[at:end],BASE+at));need(sum(i.size for i in ins)==end-at,'Bounded veneer incomplete');p.write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n',encoding='utf8');native.append(dict(rva=f'{at:08X}',parts=[(at,end,None)],file=pin(p)))
 log=next((EV/'solar_grenade_graph_accessors_run1/raw').glob('extraction_*.json'));prov=json.loads(log.read_text(encoding='utf-8-sig'));need(prov[0]['status']=='extracted' and prov[0]['sha256']==sources['80C3A7FD']['snapshot']['sha256'],'Accessor source provenance changed')
 report=dict(schema=1,inventory_hash=2216698406,tool=pin(__file__),image=pin(n.path),source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),sources=sources,accessor_extraction_log=pin(log),accessor_extraction=prov,same_actor_owned=owned,accessor=ac,current_graph_registration=reg[0],graph_interface_query=dict(initializer='3832:0/2C6010',type='808095CE',descriptor_slot=f'{slot:08X}',descriptor=f'{descriptor:X}',output='3832+80 typedref, its+90 cache',lookup='DECF0 ownercomponent+24 ->DBB40 currentactor interface registry ->1677AC0'),interface_dispatch=dict(runtime_entry_stride=24,ordinal0_offset='30',ordinal1_offset='48',ordinal2_offset='60',ordinal5_offset='A8',known_modification_interface_veneers=['6D2F30 slot1','6D2F70 slot2'],DC0D20='slot5 ->accessor selector13 ->E0800 optionalimport lookup',_29C410='slot2 ->accessor selector10 ->E0710 float4 setter'),actual3C=dict(source_modifier_row=row,key='3C7695DB',baseline=0,event=1,mode=0,graph='80C34750',import_entry=imports[0],runtime_event='2C60E0 local8D800 miss ->DC0D20 graphimportindex ->29C410 E0710',reset='2C6D70 samegraph setter baseline0',unknown_parent_export_required_for_this_write=False,actual_incoming_event_tag_selection_remains_open=True),correction='Previous registry fallback wording was incomplete: this fallback is the actual actor95CE graph interface, not an unknown parameter registry/world global.',instruction_assertions=checks,native_snapshots=native,source_only=True,original_callbacks_executed=False,VM_run=False,GL_run=False,MC_run=False,compile_run=False,whole_skill_complete=False,partial_test_allowed=False)
 p=a.out/'receipt.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
