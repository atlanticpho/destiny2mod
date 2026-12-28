"""Freeze the three B7BD callback definitions without running their lifecycle."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
JAVA=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render')
def pin(p):
 p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',required=True,type=Path);a=ap.parse_args()
 a.out.mkdir(parents=True,exist_ok=False)
 previous=EV/'solar_work75_closure_run1/report.json';report=json.loads(previous.read_text());rows=[]
 for row in report['owned_works']:
  p=_project_path(Path(row['source']['path']));b=p.read_bytes();at=row['work']['offset']
  if pin(p)['sha256']!=row['source']['sha256'] or b[at:at+40].hex()!=row['source_record']:
   raise ValueError('Pinned B7BD source changed')
  if struct.unpack_from('<I',b,at-4)[0]!=0x8080B7BD:raise ValueError('Typed B7BD changed')
  rows.append(row)
 lines=[]
 for r in rows:
  lines.append('        if(sequence==0x'+r['owner']+'&&index=='+str(r['work']['index'])+') return new NativeSolarWork75.Definition(sequence,index,'+str(r['work']['offset'])+',java.util.HexFormat.of().parseHex("'+r['source_record']+'"));')
 dest=JAVA/'NativeSolarWork75Sources.java'
 dest.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n/** Generated from original pinned B7BD source records. Unregistered. */\nfinal class NativeSolarWork75Sources {\n    private NativeSolarWork75Sources() {}\n    static NativeSolarWork75.Definition require(int sequence,int index) {\n'+'\n'.join(lines)+'\n        throw new IllegalArgumentException("Unknown owned B7BD Work");\n    }\n}\n',encoding='utf8')
 out=dict(source_only=True,producer=pin(previous),owned_sources=rows,registry=report['registry'],
  Java=[pin(dest),pin(JAVA/'NativeSolarWork75.java')],
  callback='Only start08; duration/end/stop/tick/visibility null. Source selectorFF reads actual owner24 and resolvedB0 else entity2C at start. B789 publication remains queued.',
  remaining=['Actual runtime method-table resolution and recipient component','Concrete typed message allocation/recipient assembly'],
  formulas_executed=False,native_executed=False,compiled=False,VM_run=False,MC_run=False,whole_skill_test_allowed=False)
 p=a.out/'report.json';p.write_text(json.dumps(out,indent=2)+'\n');print(json.dumps(pin(p)))
if __name__=='__main__':main()
