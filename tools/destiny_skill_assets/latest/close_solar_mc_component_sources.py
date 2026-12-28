"""Freeze only the 21 admitted Work27/29 component inputs; no formula execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib,json,sqlite3,struct,sys
sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from trace_solar_grenade_geometry_upload import IMAGE,IMAGE_SHA
from trace_player import resource
from audit_solar_collision_sources import typed_array
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
def pin(p):
 b=_project_path(Path(p)).read_bytes();return dict(path=str(_project_path(Path(p)).resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
 out=EV/'solar_mc_component_sources_run2'
 if out.exists():raise ValueError('Fresh source receipt required')
 out.mkdir();(out/'source').mkdir()
 old=EV/'solar_grenade_owned_work27_38_5_closure_run7/report.json'
 r=json.loads(old.read_text());paths={c['tag']:_project_path(Path(c['source']['original']['path'])) for c in r['component_definitions']}
 paths.update({'80A5A782':EV/'solar_grenade_ff_package_sources_run1/raw/80A5A782.bin',
  '80C32939':_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run6/raw/80C32939.bin')),
  '80C3293A':_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run6/raw/80C3293A.bin')),
  '80C3BA3D':_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run10/raw/80C3BA3D.bin')),
  '80C3BA3E':_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run10/raw/80C3BA3E.bin'))})
 schema=CurrentSchemaIndex(CurrentNativeIndex(IMAGE,IMAGE_SHA))
 db=sqlite3.connect((_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/package_index.sqlite3')).as_uri()+'?mode=ro',uri=True)
 rows=[]
 for tag,path in paths.items():
  b=path.read_bytes();kind,d=resource(b,24)
  if kind!=0x80803F70:raise ValueError((tag,hex(kind)))
  payloads=typed_array(b,d+0xB0,schema);feedback=typed_array(b,d+0xE0,schema);refs=[]
  for row in feedback['rows']:
   at=row['offset']+8;direct,flags,h=struct.unpack_from('<IIQ',b,at)
   matches=[direct] if flags&1 and direct!=0xFFFFFFFF else sorted(set(x[0] for x in db.execute('select hash32 from hash64 where hash64=?',(f'{h:016X}',))))
   if len(matches)!=1:raise ValueError((tag,'ambiguous feedback',matches))
   refs.append(f'{matches[0]:08X}')
  (out/'source'/f'{tag}.bin').write_bytes(b)
  rows.append(dict(tag=tag,source=pin(path),definition=d,selectorC0=b[d+0xC0],sourceScalar14=f'{struct.unpack_from("<I",b,d+0x14)[0]:08X}',
   sourceScalar18=f'{struct.unpack_from("<I",b,d+0x18)[0]:08X}',payloads=payloads,feedback=refs,definition_raw=b[d:d+304].hex()))
 java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarMcComponentSources.java')
 lines=['package com.atlanticpho.destiny2mod.client.render;','import java.util.List;','/** Locked actual Work27/29 component source; MC recipient adaptation is separate. */',
 'final class NativeSolarMcComponentSources {','record Source(int tag,int selectorC0,int scalar14Bits,int scalar18Bits,List<Integer> feedback,int payloadCount,byte[] definition) {',
 'Source {feedback=List.copyOf(feedback);definition=definition.clone();}','@Override public byte[] definition(){return definition.clone();}','}',
 'static Source require(int tag){return switch(tag){']
 for row in rows:
  refs=','.join('0x'+x for x in row['feedback'])
  lines.append(f'case 0x{row["tag"]} -> new Source(tag,{row["selectorC0"]},0x{row["sourceScalar14"]},0x{row["sourceScalar18"]},List.of({refs}),{row["payloads"]["count"]},java.util.HexFormat.of().parseHex("{row["definition_raw"]}"));')
 lines.extend(['default -> throw new IllegalArgumentException("Unowned MC component effect");','};}','private NativeSolarMcComponentSources(){}','}'])
 java.write_text('\n'.join(lines)+'\n',encoding='utf-8')
 report=dict(item=2216698406,previous=pin(old),rows=rows,java=pin(java),native_image=pin(IMAGE),source_only=True,formulas_executed=False,compiled=False,MC_run=False,GL_run=False)
 (out/'report.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(rows=len(rows),receipt=str(out/'report.json'),sha256=pin(out/'report.json')['sha256'])))
if __name__=='__main__':main()
