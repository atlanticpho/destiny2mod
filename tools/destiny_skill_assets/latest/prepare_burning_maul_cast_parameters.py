"""Only own selected kind3 evidence/metadata. Source1 payload bytes retained."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import pathlib,sys,json,hashlib,struct,subprocess
R=_project_path(pathlib.Path('E:/destiny2mod-template-1.21.10'));S=_project_path(pathlib.Path('E:/A2/solar_burning_maul_20261018_run1'))
sys.path[:0]=[str(_project_path(R/'tools/destiny_skill_assets/latest')),str(_project_path(R/'tools/weapon_pipeline')),str(_project_path(R/'build/weapon-tools/python'))]
import prepare_solar_grenade_field_owner as base
from divinity_current_native_index import CurrentNativeIndex,BASE
P=_project_path(R/'src/main/resources/assets/destiny2mod');PREFIX='native_skills/burning_maul_cast/source_run2/'
def enc(v):return(json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def ref(p):
 p=_project_path(pathlib.Path(p));b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def build():
 source=_project_path(R/'art/abilities/d2_skills_245048_20261010/priority_actions_20261012/owned_run1/raw/80C3B374.bin');b=source.read_bytes();assert ref(source)['sha256']=='4bd0a53a63ab308a06048cd48afdc949207aff0a876ca3cd03a8f4e032f52090'
 at=0x4388;raw=b[at:at+120];assert b[at+28]==3 and b[at+32]==255 and base.u32(b,at+104)==0x4F66E0DD and base.u32(b,at+108)==0x811C9DC5 and b[at+112]==0
 code=bytes(b[x]for x in base.array(b,at+40,1));bits=[struct.unpack_from('<4I',b,x)for x in base.array(b,at+56,16)];assert code==bytes.fromhex('42004c00')and bits==[(0,0,0,0)]and not base.array(b,at+88,4)
 n=CurrentNativeIndex(_project_path(R/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'));checks={0x11161A8:'mov ecx, 3',0x142FDB2:'movzx r8d, byte ptr [rsi + 0x20]',0x142FE10:'mov eax, dword ptr [rsi + 0x68]',0x142FE33:'call 0x1400d7170',0x1116359:'lea r8, [rdi + 0x28]',0x1116365:'call 0x1410ed660',0x11163CF:'call 0x14008d920',0x142FCDB:'cmp byte ptr [rax + 0x70], sil'};native=[]
 for at,want in checks.items():
  i=next(n.md.disasm(n.image[at:at+15],BASE+at));assert i.mnemonic+' '+i.op_str==want,(hex(at),i.mnemonic+' '+i.op_str);native.append(dict(rva=f'{at:08X}',instruction=want,bytes=i.bytes.hex()))
 owner=_project_path(R/'art/abilities/d2_skills_245048_20261010/priority_actions_20261012/owned_run1/raw/80C2F252.bin');ob=owner.read_bytes();assert base.u32(ob,0x500+32)==0x4F66E0DD
 contract=dict(schema=1,item=2747500760,selected_works=[dict(sequence='80C3B374',work=2,offset=0x4388,source=ref(source),original120=raw.hex(),expression_bytecode=code.hex(),constant_bits=['00000000']*4,selector=255,namespace='811C9DC5',target='4F66E0DD',source_restore_zero_on_end=False,provider=dict(component='80C2F252',source=ref(owner),schema='80808757',interface_offset=0x500,raw48=ob[0x500:0x530].hex()))],native_image=ref(n.path),native_instruction_checks=native,callback_registry=dict(initializer='1116190',kind=3,start08='142FD70',tick30='142FE70->1116210',end10='142FC90',stop18='142FC90',seek38='1430200'),publish_policy='NO_WRITE_FROM_INITIALIZER_OR_BIND_ONLY',MC_binding='Only this source virtual root actor has its actual declared named875C provider; no live global parameter pool is reproduced',zero_duration='10EA430 invokes slot30 before zero remaining FINISH; shared WorkClock preserves this ordering',held_5F_relationship_recovered=False,visual_acceptance_passed=False)
 original=P/'native_skills/burning_maul_cast/source_run1/catalog.json';old=original.read_bytes();assert hashlib.sha256(old).hexdigest()=='e261f44362b656febed18aa7a32f8a30269c5d8ed80c5a9f23b637579ac9e2f0'
 cat=json.loads(old);files={}
 def store(name,data):files[name]=data;return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
 cat['parameters']['burning_maul_source_parameters']=store('parameter/source_parameters.json',enc(contract));cat['scope']+=' Selected kind3 root parameter write executes on its real tick; no held5F alias is inferred.'
 files['catalog.json']=enc(cat);out=S/'runtime_assets'/PREFIX
 for name,data in files.items():
  p=out/name;p.parent.mkdir(parents=True,exist_ok=True)
  if p.is_file():assert p.read_bytes()==data,('Immutable source2 stage',p)
  elif '--verify' in sys.argv:raise AssertionError(('Missing source2 stage',p))
  else:p.write_bytes(data)
  if '--verify' in sys.argv:
   actual=P/PREFIX/name
   assert actual.is_file() and actual.read_bytes()==data,('Current source2 bytes differ',actual)
 sha=hashlib.sha256(files['catalog.json']).hexdigest();pin=(S/'stagedJava/NativeBurningMaulSourceAssetPins.java').read_text('utf8');assert sha in pin and 'source_run2/' in pin
 if '--verify' not in sys.argv:(S/'stagedJava/NativeBurningMaulSourceAssetPins.java').write_text(pin,encoding='utf8',newline='\n')
 if '--verify' not in sys.argv:(S/'cast_source2_receipt.json').write_bytes(enc(dict(catalog_sha256=sha,files=len(files),all_source1_visual_refs_unchanged=True,source1_catalog_sha256=hashlib.sha256(old).hexdigest(),new_parameter='burning_maul_source_parameters',source2=str(out),production_written=False)))
 print('source2',sha)
if __name__=='__main__':build()
