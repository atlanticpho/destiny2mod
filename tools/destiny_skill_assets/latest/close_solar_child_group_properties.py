"""Freeze the actual six4003 getters and their live40E0 storage. Static source only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from audit_solar_collision_sources import typed_array
from source_barrel_recoil import owned_pair
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
RAW=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run7/raw'))

def pin(p):
 p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n);sources=[]
 upstream=_project_path(Path('E:/A2/solar_child_entity_lifecycle_20261013_run6/report.json'));previous=json.loads(upstream.read_text())
 for old in previous['sources']:
  tag=old['tag'];p=RAW/(tag+'.bin');assert pin(p)['sha256']==old['source']['sha256'];b=p.read_bytes();d=3224;r=224
  rows=typed_array(b,d+0x440,s);assert rows['count']==3 and rows['element_schema']=='80804004'
  getters=[]
  for index,row in enumerate(rows['rows']):
   q=row['offset'];pair=owned_pair(b,q,tag,0x80804003,0x80804004)
   key,word34,group=struct.unpack_from('<III',b,q+0x30);mode,flags=struct.unpack_from('<BB',b,q+0x3c)
   assert word34==1 and group==0 and mode==index and flags==1
   getters.append(dict(definition=row,pair=pair,key=f'{key:08X}',word34=word34,group_index38=group,mode3c=mode,flags3d=flags))
  groups=typed_array(b,d+0x410,s);assert groups['count']==1 and groups['element_schema']=='808040E1';g=groups['rows'][0]['offset'];rt=struct.unpack_from('<Q',b,g+8)[0]
  assert rt==2752 and struct.unpack_from('<I',b,r+0x4b0)[0]==1
  assert struct.unpack_from('<I',b,g+0x10)[0]==0 and struct.unpack_from('<I',b,g+0x14)[0]==0x3f800000
  assert struct.unpack_from('<I',b,g+0x38)[0]==0x3c23d70a and b[g+0x48]==1
  assert typed_array(b,g+0xf0,s)['count']==0 and typed_array(b,d+0x678,s)['count']==0
  assert struct.unpack_from('<i',b,rt+0xe0)[0]==-1
  assert b[rt+0x20:rt+0x80]==bytes(0x60)
  assert struct.unpack_from('<QQIII',b,rt+0x80)==(2**64-1,2**64-1,0x3f800000,0,0x3f800000)
  current=r+0x448+struct.unpack_from('<q',b,r+0x438)[0]
  assert struct.unpack_from('<I',b,r+0x430)[0]==1 and struct.unpack_from('<I',b,current)[0]==0x3f800000
  sources.append(dict(tag=tag,source=pin(p),getters=getters,compiled_definition=groups,compiled_runtime=dict(offset=rt,raw=b[rt:rt+0xf0].hex()),
   decoded_current430=dict(offset=current,raw=b[current:current+4].hex()),default_rule=old['default_rule']))
 native=[]
 for r in [0x1724420,0x16ea780,0x1724ad0,0x855aa0,0x855ae0,0x855ec0,0x855fe0,0x855400,0x856010,0x856040,0xED81A0,0x853320,0x852DD0]:
  p=a.out/'native'/f'{r:08X}.asm';n.dump(r,p);native.append(pin(p))
 for start,end in [(0x8559b0,0x8559bd),(0x855a00,0x855a09),(0x855c20,0x855c2d),(0x8559e0,0x8559f3),
                   (0xed07f0,0xed081d),(0x855a10,0x855a91),(0x16f1bb0,0x16f1c33),(0xed10a0,0xed1126)]:
  ins=list(n.md.disasm(n.image[start:end],BASE+start));assert ins[-1].address+ins[-1].size==BASE+end
  p=a.out/'native'/f'{start:08X}_bounded.asm';p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(p))
 assert n.image[0x219fc04:0x219fc08].hex()=='17b7d138' and n.image[0x218e914:0x218e918].hex()=='0000c842'
 java=[_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod'/x) for x in ['ability/NativeSolarChildGroupProperties.java','ability/NativeSolarChildDamageWindows.java','ability/NativeSolarChildRecovery.java','client/render/NativeSolarChildGroupGetters.java','client/render/NativeSolarChildActors.java']]
 report=dict(schema=1,tool=pin(__file__),image=pin(n.path),upstream=pin(upstream),property_catalog=pin(EV/'solar_grenade_graph_property_sources_run8/report.json'),sources=sources,native=native,
  getter='1724420 resolves actualcomponentroot+10 chain first; source+38=0 checks against top runtime4B0 count1. Mode0 uses ED10A0 fallbackrule42/44,855AA0(false)->decoded430 current,1724AD0 and855EC0;mode1 uses40E0window38/decay48;mode2 window20/decay30. Both windows divide by40E1+38=0.01; flags3D=1 normalize without inversion. Returnpollflag=false for mode0,decay!=0 for modes1/2.',
  scale='855EC0 uses default2136 flags8=1 andactualcomponent470 times40E1+14=1. Sourcegroupkind4 skips optional0/1 settings multipliers. Neither source has override2136 or3FEB rule rows. Actualcurrent,replica98 and470 remain separate live storage.',
  correction='852E2A callsED07F0, reading40E0+98. Recovery now starts from replicaValue98 rather than the separate decodedruntime430 current. They may diverge on replica/write-rejected paths.',
  java=[pin(p)for p in java],remaining=['Actual component-root+10 link writers must connect the source roots in whole actor assembly; this is not entity3C inheritance','Actual hit/recovery/activation callbacks must mutate the same live group state; no standalone getter simulation was executed'],
  source_only=True,expressions_executed=False,native_executed=False,compiled=False,tests_run=False,whole_skill_complete=False)
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(pin(p)))
if __name__=='__main__':main()
