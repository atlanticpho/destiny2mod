"""Fresh HOS contact ports/first-target clock reader.
The historical tool pin is preserved metadata only; no A2 Python is imported.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib,json,struct,sys
sys.dont_write_bytecode=True
R=_project_path(Path('E:/destiny2mod-template-1.21.10'));S=_project_path(Path('E:/A2/solar_hammer_full_20261018_run1'));D=S/'basic_contact_source2'
sys.path[:0]=[str(_project_path(R/'tools/weapon_pipeline')),str(_project_path(R/'tools/destiny_skill_assets/latest')),str(_project_path(R/'build/weapon-tools/python'))]
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from current_native_schema_index import CurrentSchemaIndex
from source_object_channels import component
from source_named_fields import decode_interface_accessor
from trace_player import resource,array
from hud_transition import decode_scalar_curve
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def build_contact_elapsed(historical_tool_ref):
 seq=S/'contact_components/raw/80C3D664.bin';wrapper=S/'contact_wrapper/raw/80C2FAEF.bin';graph=S/'contact_components/raw/80C3D665.bin'
 flight=S/'default_components/raw/80C2FAB1.bin';fg=S/'default_components/raw/80C3D65C.bin';fw=S/'default_projectile/raw/80C2FADB.bin'
 accessor=D/'bound_cache/0179_accessor/raw/80C3A894.bin'
 sb=seq.read_bytes();wb=wrapper.read_bytes();fb=flight.read_bytes();g=component(graph.read_bytes(),'80C3D665');f=component(fg.read_bytes(),'80C3D65C')
 rt=resource(sb,16)[1];row=array(sb,rt+0x100,48)[1];de=struct.unpack_from('<Q',sb,row+8)[0];assert struct.unpack_from('<I',sb,de+0x20)[0]==0x0179D3CE
 matches=[a for a in array(wb,24,56)if struct.unpack_from('<IIQ',wb,a)==(0x80C3D664,0x80809591,de)]
 assert matches==[0x158]and struct.unpack_from('<IIQ',wb,0x158+24)==(0x80C3D665,0x808095CF,0xA90)and struct.unpack_from('<I',wb,0x158+48)[0]==7
 assert g['channels']['0179D3CE']['index']==7 and g['namespace_tables']['parent'][0]['hash']=='0179D3CE'
 assert f['channels']['0179D3CE']['index']>=0
 assert decode_interface_accessor(accessor.read_bytes())['entries']==[dict(offset=64,owner_schema='80802DCC',selector=23)]
 assert struct.unpack_from('<I',fb,0x1A60+8)[0]==0x80C3A894 and struct.unpack_from('<I',fb,0x1A60+32)[0]==0x0179D3CE
 fr=resource(fb,16)[1];rel=struct.unpack_from('<q',fb,fr+0x200)[0];target=fr+0x210+rel
 assert struct.unpack_from('<I',fb,fr+0x1F8)[0]==1 and struct.unpack_from('<4I',fb,target+0x100)==(0,0,0,0)
 n=CurrentNativeIndex(_project_path(R/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
 checks=[]
 for at,expected in {0xB9F143:'mov eax, dword ptr [r14 + 0x30]',0xB9F14B:'mov dword ptr [r12], eax',0x144BD08:'mov ecx, dword ptr [rbx + 0x20]',0x144BD0B:'mov dword ptr [rax + 0x24], ecx',0x10E86B3:'movsxd rax, dword ptr [r9 + 0xc]',0x10E86D3:'add r10, r8',0x10E872E:'movsxd rcx, dword ptr [r10]',0xBD1E30:'cmp byte ptr [rcx + 0x220], 0',0xBD1E45:'add rax, 0x310',0xBD1E4E:'movss xmm0, dword ptr [rax]',0xBD1E6F:'xorps xmm0, xmm0',0xBE1014:'addss xmm0, dword ptr [rdx + 0x100]',0xBE1021:'movss dword ptr [rdx + 0x100], xmm0'}.items():
  i=next(n.md.disasm(n.image[at:at+15],BASE+at,count=1));assert i.mnemonic+' '+i.op_str==expected,(hex(at),i.mnemonic,i.op_str);checks.append(dict(rva=f'{at:08X}',bytes=i.bytes.hex(),instruction=expected))
 des={x['descriptor']for x in CurrentSchemaIndex(n).schema(0x80802DCC)['native_identities']};reg=[x for a,b in [(0x6D30BC,0x6D82B9),(0xFA4421,0xFA6168)]for x in registrations(n,a,b)if x['descriptor']in des]
 assert len(reg)==1 and reg[0]['methods'][23]['callback']=='0x140bd1e30'
 works=[]
 for work,at,pred,constant in [(7,14832,7032,2.),(8,15536,7160,3.)]:
  p=struct.unpack_from('<B3xffI',sb,pred);assert p[0]==0 and p[3]==1
  entries=[dict(offset=a,key=f'{struct.unpack_from("<I",sb,a+64)[0]:08X}',original72=sb[a:a+72].hex(),expression=decode_scalar_curve(sb,a,'latest',input_names=['time','bound']))for a in array(sb,at+0xA0,72)]
  assert entries[1]['expression']['expression']['value']==[constant]*4
  works.append(dict(work=work,group=work+3,work_offset=at,predicate_offset=pred,predicate16=sb[pred:pred+16].hex(),minimum=p[1],maximum_exclusive=p[2],bound_index=p[3],graph_channel=7,key='0179D3CE',F4B88D98=constant,creation_inputs=entries))
 return dict(schema=1,tool=historical_tool_ref,native_image=pin(n.path),sources=[pin(p)for p in[seq,wrapper,graph,flight,fg,fw,accessor]],binding=dict(bound_index=1,bound_row=row,definition=de,wrapper_binding=0x158,original56=wb[0x158:0x190].hex(),compiled_selector=7,graph='80C3D665',key='0179D3CE'),provider=dict(accessor='80C3A894',owner='80C2FAB1',schema='80802DCC',selector=23,callback='00BD1E30',first_record=target,initial_elapsed_bits='00000000',reader='controller+200 relative +310 == first record(+210)+100; count220==0 returns true with zero',increment='BE0F80 actual passed dt adds first state+100; not an impact angle or DCF',retarget_boundary='Fresh own FADB creates one source target-state record. MC uses same actual parent release/contact identity; no generalized live native target transfer or reset is claimed.'),works=works,instructions=checks,MC_bridge=dict(policy='MC_ACTUAL_PARENT_RELEASE_TO_CONTACT_20HZ',seconds='(actual_contact_tick-actual_release_tick)/20.0f; same cast, ordinal and actual parent ID',not_native_clock_equivalence=True),invalidated='G10 bound index1 is not graph channel1/DCF. Earlier private staging selecting unconditional W7 is superseded.',production_installed=False)