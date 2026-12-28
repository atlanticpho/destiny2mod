"""Static package-index join for the actual Work16/29 child references. No execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,sqlite3,re,hashlib,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
JAVA=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render')
def pin(p):
 b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
 ap=argparse.ArgumentParser();ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 database=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/package_index.sqlite3')
 db=sqlite3.connect(database.as_uri()+'?mode=ro',uri=True);rows=[];mapping={}
 for name in ['NativeSolarWork16Sources.java','NativeSolarWork29Sources.java']:
  p=JAVA/name
  for direct,flags,h in re.findall(r'new NativeSolarWork16.Reference\(0x([0-9A-Fa-f]+),0x([0-9A-Fa-f]+),0x([0-9A-Fa-f]+)L\)',p.read_text()):
   assert int(direct,16)==0xffffffff and int(flags,16)==0
   matches=db.execute('select hash32,class,package,record_offset from hash64 where hash64=?',(h.upper(),)).fetchall()
   identities={(x[0],x[1])for x in matches};assert len(identities)==1
   tag,cl=next(iter(identities));assert cl==0x80809ad8
   assert f'case 0x{tag:08X} ->' in (JAVA/'NativeSolarChildActorSources.java').read_text()
   mapping[h.upper()]=tag;rows.append(dict(declaration=pin(p),direct=direct,flags=flags,hash64=h.upper(),wrapper=f'{tag:08X}',schema=f'{cl:08X}',records=matches))
 text='''package com.atlanticpho.destiny2mod.client.render;

/** Frozen Work16/29 CD2DC0 inputs all resolve directly to9AD8; no DEA100 random branch. */
final class NativeSolarChildResources {
    private NativeSolarChildResources() {}
    static int originalWrapper(NativeSolarWork16.Reference reference) {
        if(reference.directTag()!=-1) {
            int tag=reference.directTag();
            NativeSolarChildActorSources.source(tag);return tag;
        }
        if((reference.flags()&255)!=0||reference.hash64()==0L)return -1;
'''
 for h,tag in sorted(mapping.items()):text+=f'        if(reference.hash64()==0x{h}L)return 0x{tag:08X};\n'
 text+='''        throw new IllegalArgumentException("Child reference is outside the frozen Solar resource closure");
    }
}
'''
 out=JAVA/'NativeSolarChildResources.java';out.write_text(text,encoding='utf8')
 report=dict(schema=1,package_index=pin(database),references=rows,unique_resources=len(mapping),source=pin(out),
  cd2dc0=dict(native='00CD2DC0',direct_result_schema='80809AD8',skips_dea100=True,random_not_consumed=True),
  no_compilation=True,no_callback_execution=True,no_vm=True,no_mc=True)
 (a.out/'report.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
 print(json.dumps(dict(resources=len(mapping),references=len(rows),report=pin(a.out/'report.json'))))
if __name__=='__main__':main()
