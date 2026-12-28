"""Preserve per-component condition rows and their actual packed-counter lifecycle. Static only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct
from pathlib import Path
from close_solar_grenade_work_clocks import ROOT,BASE,pin,CurrentNativeIndex
from trace_player import resource,array

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
 a.out.mkdir(parents=True,exist_ok=False)
 evidence=_project_path(Path('E:/A2/solar_child_assembly_sources_20261014_run4/report.json'))
 inventory=json.loads(evidence.read_text());components={}
 for wrapper in inventory['wrappers']:
  for c in wrapper['components']:components[c['tag']]=(_project_path(Path(c['source']['path'])),c['definition_offset'],c['source'])
 for tag,path in [('80C3ACBF',_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/raw/80C3ACBF.bin')),
                  ('80E2549E',_project_path(Path('E:/A2/solar_socket_target_sources_20261014_run3/raw/80E2549E.bin')))]:
  b=path.read_bytes();_,d=resource(b,24);components[tag]=(path,d,pin(path))
 rows=[];code=[]
 for tag,(path,d,source)in components.items():
  if pin(path)['sha256']!=source['sha256']:raise ValueError('Original component source changed')
  b=path.read_bytes();conditions=[];java=[]
  for at in array(b,d+0x38,24):
   pairs=[struct.unpack_from('<II',b,o)for o in array(b,at+8,8)]
   conditions.append(dict(offset=at,raw24=b[at:at+24].hex(),pairs=[[f'{k:08X}',f'{v:08X}']for k,v in pairs]))
   java.append('new Condition(List.of('+','.join(f'new Pair(0x{k:08X},0x{v:08X})'for k,v in pairs)+'))')
  rows.append(dict(component=tag,source=source,definition=d,conditions=conditions))
  code.append(f'        rows.put(0x{tag},new Definition(0x{tag},List.of('+','.join(java)+')));')
 java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarComponentConditionSources.java')
 java.write_text('package com.atlanticpho.destiny2mod.ability;\n\nimport java.util.List;\nimport com.atlanticpho.destiny2mod.ability.NativeSolarComponentRoot.*;\n\n/** Original owned/player/conditional-target component condition tables. Source-only. */\npublic final class NativeSolarComponentConditionSources {\n    private NativeSolarComponentConditionSources() {}\n    private static final java.util.Map<Integer,Definition> TABLE=build();\n    public static int prepare() { return TABLE.size(); }\n    public static Definition require(int component) {\n        Definition result=TABLE.get(component);\n        if(result==null)throw new IllegalArgumentException("Original component condition table is absent");\n        return result;\n    }\n    private static java.util.Map<Integer,Definition> build() {\n        var rows=new java.util.HashMap<Integer,Definition>();\n'+'\n'.join(code)+'\n        return java.util.Map.copyOf(rows);\n    }\n}\n',encoding='utf8')
 n=CurrentNativeIndex();native=[]
 for r in [0xB9C510,0xB9CD60,0x1449B60,0xDA1F0,0x8A24B0,0x8A1880,0x1449120,0x144B630,0x1449D70,0x144B860]:
  path=a.out/'native'/f'{r:08X}.asm';n.dump(r,path);native.append(pin(path))
 for start,end in [(0xDEE10,0xDEE2D),(0xD7470,0xD74BA)]:
  path=a.out/'native'/f'{start:08X}_bounded.asm';ins=list(n.md.disasm(n.image[start:end],BASE+start))
  if ins[-1].address+ins[-1].size!=BASE+end:raise ValueError('Original leaf bounds changed')
  path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(path))
 result=dict(inventory=pin(evidence),tool=pin(__file__),components=rows,image=pin(n.path),native=native,
  java=[pin(java),pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarComponentRoot.java'))],
  actual_storage='B9C510 follows embedded8202+70 to its containing819C header.1449B60 writes signed16header20=allocation(record4)-component(record8),header22=definition38. Each component has its own4n packed condition bits, not owner9779 tags.',
  initialization='DA1F0 sets[0,n) with8A24B0 then clears[n,4n) with8A1880.144B630 updates matching packed3bit counters;1449D70 separately derives accepted bit=(counter==0),XORs previousacceptedbits orforce all512bits, then144B860 calls233E70 on actualcomponent-owned subscriptions.',
  selection='1449120 requires every input0 pair present and selects when any input1C key is present but exact pair is absent. No changed pairs means no selected rows.',
  remaining=['WholeScene must dispatch actual condition change/commit events and144B860 bindings in native order','Allocation relative20 placement is host storage translation; source record offsets are computed by original postload, serialized zeros are not actual runtime offsets'],
  source_only=True,formulas_evaluated=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,complete_skill=False,whole_skill_test_allowed=False)
 path=a.out/'report.json';path.write_text(json.dumps(result,indent=2)+'\n');print(dict(components=len(rows),conditions=sum(len(x['conditions'])for x in rows),receipt=pin(path)))

if __name__=='__main__':main()
