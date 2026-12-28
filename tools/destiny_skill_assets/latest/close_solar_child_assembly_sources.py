"""Freeze reciprocal actor component inventory and actual916A/8621 constructor. Static only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex,registrations
from current_native_schema_index import CurrentSchemaIndex
from source_barrel_recoil import owned_pair
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')

def pin(p):
 p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',required=True,type=Path);a=ap.parse_args()
 if a.out.exists():raise FileExistsError('Fresh static receipt required')
 a.out.mkdir(parents=True)
 source=EV/'solar_grenade_full_source_closure_run1/recursive_owned_work_run20/report.json'
 graph=json.loads(source.read_text());wrappers=[];physical={}
 for x in graph['expanded']:
  if x['role']!='wrapper':continue
  components=[]
  for c in x['components']:
   p=_project_path(Path(c['source']['path']));assert pin(p)['sha256']==c['source']['sha256']
   b=p.read_bytes();q=c['body_offset'];tag=int(c['tag'],16);schema=int(c['body_schema'],16)
   owner,rt_type,rt=struct.unpack_from('<IIQ',b,q);assert owner==tag
   pair=owned_pair(b,q,c['tag'],rt_type,schema)
   row=dict(tag=c['tag'],source=pin(p),definition_schema=c['body_schema'],definition_offset=q,runtime_schema=f'{rt_type:08X}',runtime_offset=rt,pair=pair)
   components.append(row)
   if schema==0x80808646:
    assert rt_type==0x8080916A
    payload=8+struct.unpack_from('<q',b,8)[0];payload_size=struct.unpack_from('<Q',b,0x90)[0]
    assert struct.unpack_from('<I',b,payload-4)[0]==0x80808621 and payload_size==76
    physical[c['tag']]=dict(**row,linear_bits=[f'{z:08X}'for z in struct.unpack_from('<4I',b,rt+0x1A0)],angular_bits=[f'{z:08X}'for z in struct.unpack_from('<4I',b,rt+0x1B0)],flags288=b[rt+0x288],moving290=b[rt+0x290],byte2B0=b[rt+0x2B0],byte2B1=b[rt+0x2B1],
        creation_payload=dict(offset=payload,schema='80808621',size=payload_size,raw=b[payload:payload+payload_size].hex(),flags=list(b[payload+0x10:payload+0x14]),linear_bits=[f'{z:08X}'for z in struct.unpack_from('<4I',b,payload+0x20)],angular_bits=[f'{z:08X}'for z in struct.unpack_from('<4I',b,payload+0x30)]))
  wp=_project_path(Path(x['source']['path']));assert pin(wp)['sha256']==x['source']['sha256'];wb=wp.read_bytes()
  wrappers.append(dict(tag=x['tag'],source=x['source'],components=components,definition_byte92=wb[0x92],definition_flags94=struct.unpack_from('<H',wb,0x94)[0]))
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
 regs=registrations(n,0x16D76A6,0x16D965D)
 reg=next(x for x in regs if x['descriptor']=='0x1432c3f10')
 assert reg['table']=='0x142235410' and reg['methods'][0]['callback']=='0x140264c90'
 assert s.schema(0x8080916A)['native_identities'][0]['descriptor']==reg['descriptor']
 native=[]
 for r in [0x16D7650,0x264C90,0xCD28B0,0xCD2DC0,0x160E0B0,0x1458320,0xD92C0,0x144ACC0,0x1459280,0x79C5E0]:
  p=a.out/'native'/f'{r:08X}.asm';n.dump(r,p);native.append(pin(p))
 java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarChildActorSources.java')
 out=['package com.atlanticpho.destiny2mod.client.render;','','import com.atlanticpho.destiny2mod.ability.NativeSolarPhysicsCreation;','import java.util.List;','','/** Original14 wrappers and77 reciprocal component definitions; generated from frozen run20. */','final class NativeSolarChildActorSources {','    record Component(int tag,int definitionSchema,int definitionOffset,int runtimeSchema,int runtimeOffset) {}','    record Wrapper(int tag,int definitionByte92,int definitionFlags94,List<Component> components) {','        Wrapper { components=List.copyOf(components); }','        Component component(int tag) { return components.stream().filter(c->c.tag()==tag).findFirst().orElseThrow(); }','        boolean ownsSchema(int schema) { return components.stream().anyMatch(c->c.definitionSchema()==schema); }','    }','    static Wrapper source(int tag) {','        return switch(tag) {']
 for w in wrappers:
  out.append(f'            case 0x{w["tag"]} -> new Wrapper(tag,{w["definition_byte92"]},0x{w["definition_flags94"]:04X},List.of(')
  for i,c in enumerate(w['components']):out.append('                new Component(0x%s,0x%s,%d,0x%s,%d)%s'%(c['tag'],c['definition_schema'],c['definition_offset'],c['runtime_schema'],c['runtime_offset'],','if i+1<len(w['components'])else'));'))
 out+=['            default -> throw new IllegalArgumentException("Unknown source Solar actor wrapper");','        };','    }','    static NativeSolarPhysicsCreation.State originalPhysics(int componentTag) {','        return switch(componentTag) {']
 for t,c in physical.items():
  floats=lambda field:'new float[]{'+','.join('Float.intBitsToFloat(0x'+x+')'for x in c[field])+'}'
  assert c['byte2B0']==0
  out.append(f'            case 0x{t} -> new NativeSolarPhysicsCreation.State({floats("linear_bits")},{floats("angular_bits")},{c["flags288"]},{str(bool(c["moving290"])).lower()},{c["byte2B1"]});')
 out+=['            default -> throw new IllegalArgumentException("Unknown source916A physics component");','        };','    }','    static NativeSolarPhysicsCreation.Payload originalPhysicsPayload(int componentTag) {','        return switch(componentTag) {']
 for t,c in physical.items():
  d=c['creation_payload'];flags=d['flags'];floats=lambda field:'new float[]{'+','.join('Float.intBitsToFloat(0x'+x+')'for x in d[field])+'}'
  out.append(f'            case 0x{t} -> new NativeSolarPhysicsCreation.Payload('+','.join(str(bool(x)).lower()for x in flags[:3])+f',(byte){flags[3]},{floats("linear_bits")},{floats("angular_bits")});')
 out+=['            default -> throw new IllegalArgumentException("Unknown actual8621 template");','        };','    }','}']
 java.write_text('\n'.join(out)+'\n',encoding='utf8')
 report=dict(status='static_source_and_unregistered_java_only',inventory=pin(source),wrappers=wrappers,physics=list(physical.values()),native_image=pin(n.path),registry=reg,native=native,
  constructor='264C90 registered916A ordinal0; optionaltyped8621+20/+30->runtime1A0/1B0;flags11/12->288bits4/3;byte13->2B1;flag10->290. Genericcontext+20 resolvesparentfilter258 andscale;54->288bit1;64->278; actualscene0C->25C. Source8646 owned only by A77F/C304C9 and372C1, independently instantiated.',
  payload_creation='CD28B0 selects actual8646 component ordinal, returns matching existing8621 override or allocates and memcpy resource+90 bytes from componentresource+8 relative template. Then writescomponentindex+8 andlinkscontext78. Both frozenphysics resources declare76byte8621 atfile176; flags10..13/vectors20/30 sourcezero.',
  creation_fields='CD2DC0 invokes160E0B0 after resolving actual9AD8. Its explicit nine zero-vector stores establish54=false/6C=0, with64=-1,20/38=-1,68=811C9DC5,6E=3,70=-1.1458320 initializes entity4=1 and3C=-1, maps creation6C and actualdefinition94 bits;D92C0 later clearscomponentroot0bit0 and changesentitybit0to1.1459280 writesentitybit15 from actual79C5E0 componentquery and clearsbit1 after actualcallbacks. Never conflate componentroot0 with entity4. Actualstage transformations are separateJava methods to retain intervening callbackwrites.',
  java=[pin(java),pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarPhysicsCreation.java')),pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarActorCreationFlags.java')),pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarChildActors.java'))],
  remaining=['Actual component-init/activation callbacks may write live entity4 between frozen creation stages; wholeMCFactory must dispatch these stages and failure branches in original order','Actual79C5E0 componentquery and other scene authority decisions require the real componentregistry; no constant orMCvisibility substitute','Physics update/contact integration is owned by actual source motion callbacks, not a synthetic MC gravity integration'],no_tests=True,no_compile=True,no_native_execution=True,no_VM=True)
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
