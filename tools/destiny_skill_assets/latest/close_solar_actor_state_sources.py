"""Retain actually owned9779 tag storage and644930 ancestor flags; no actor runs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from trace_player import resource
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex,registrations,BASE
from trace_solar_grenade_geometry_upload import IMAGE,IMAGE_SHA

def pin(path):
 path=_project_path(Path(path));b=path.read_bytes();return dict(path=str(path.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def words(xs):return 'new int[]{'+','.join(f'0x{x:08X}'for x in xs)+'}'
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--recursive-report',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
 a.out.mkdir(parents=True,exist_ok=False);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);s=CurrentSchemaIndex(n)
 r=json.loads(a.recursive_report.read_text());rows=[];cases=[]
 for w in r['expanded']:
  if w['role']!='wrapper':continue
  components=[c for c in w['components'] if c['body_schema']=='80809775']
  if len(components)>1:raise ValueError('New multiple9779 query-order case')
  row=dict(wrapper=w['tag'],wrapper_source=w['source'],owned_component_schemas=[c['body_schema']for c in w['components']])
  if not components:
   row['actual9775_component']=None;row['no_direct_9775_declared']=True
   cases.append('            case 0x'+w['tag']+' -> null;')
  else:
   c=components[0];p=_project_path(Path(c['source']['path']));b=p.read_bytes()
   if pin(p)['sha256']!=c['source']['sha256']:raise ValueError('Tag component source changed')
   rt=resource(b,16);de=resource(b,24)
   if rt[0]!=0x80809779 or de[0]!=0x80809775:raise ValueError('Original tag component pair differs')
   buffers=[list(struct.unpack_from('<14I',b,o))for o in (rt[1]+0x30,rt[1]+0x68,de[1]+0x68)]
   row['actual9775_component']=dict(tag=c['tag'],source=pin(p),runtime=rt[1],definition=de[1],
      runtime30=buffers[0],runtime68=buffers[1],definition68=buffers[2],
      runtime_declared_bytes=b[rt[1]:rt[1]+160].hex())
   cases.append('            case 0x'+w['tag']+' -> new NativeSolarActorState.TagComponent(0x'+c['tag']+','+','.join(words(x)for x in buffers)+');')
  rows.append(row)
 content='''package com.atlanticpho.destiny2mod.ability;

/** Actual-owned9775/9779 literal storage. Never infers a tag from an MC mob type. */
public final class NativeSolarActorTagSources {
    private NativeSolarActorTagSources() {}
    public static NativeSolarActorState.TagComponent forOwnedWrapper(int originalWrapper) {
        return switch (originalWrapper) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Unknown original Solar wrapper");
        };
    }
}
'''
 java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarActorTagSources.java')
 if java.exists() and java.read_text()!=content:raise ValueError('Preserve differing TagSources')
 java.write_text(content)
 reg=next(x for x in registrations(n,0xEB9A8C,0xEBAC66)if x['descriptor']=='0x1432c9090')
 leaf=a.out/'00644930_exact_leaf.asm';ins=list(n.md.disasm(n.image[0x644930:0x64498C],BASE+0x644930))
 if ins[-1].mnemonic!='ret' or ins[-1].address+ins[-1].size!=BASE+0x64498C:raise ValueError('Flag leaf endpoint differs')
 leaf.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n')
 code=[]
 for p in [java,_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarActorState.java')]:
  q=a.out/p.name;q.write_bytes(p.read_bytes());code.append(dict(current=pin(p),snapshot=pin(q)))
 report=dict(schema=1,item=2216698406,tool=pin(__file__),image=pin(n.path),recursive=pin(a.recursive_report),
  schemas={tag:s.schema(tag)for tag in ['80809775','80809779','8080977A','8080977B']},
  actual_owned_wrappers=rows,tag_runtime_registration=reg,flag_leaf=pin(leaf),unregistered_java=code,
  actor_flags='644930 checks entity+4 bits10/7/2 then follows realparent3C until-1. Flags are actual spawn/state fields; never MC visibility.',
  tag_lookup='0941E0 actor2C query977A reaches local9779 through interfacebody+24; no parent tag fallback.',
  no_direct_component_caveat='These wrappers do not declare a direct9775. Their other custom native interface implementations still require explicit registration proof before treating allquery asabsent.',
  literal_initializer_only=True,not_permanent_constant=True,source_only=True,compiled=False,
  expressions_evaluated=False,native_executed=False,VM_GL_MC_run=False,registered=False,whole_skill_complete=False)
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(p),wrappers=len(rows),direct9779=sum(x['actual9775_component']is not None for x in rows))))
if __name__=='__main__':main()
