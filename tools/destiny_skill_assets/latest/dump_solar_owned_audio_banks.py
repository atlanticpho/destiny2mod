"""Run only the static wwiser bank parser; no audio or source effect execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,subprocess,sys
from pathlib import Path
import prepare_solar_grenade_field_owner as base

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--bank',type=Path,action='append',required=True)
    p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh original-bank XML directory required')
    a.out.mkdir(parents=True);parser=_project_path(base.ROOT/'build/weapon-tools/wwiser/wwiser.py');rows=[]
    for bank in a.bank:
        destination=a.out/bank.stem
        result=subprocess.run([sys.executable,str(parser),'-d','xml','-dn',str(destination),str(bank)],capture_output=True,text=True)
        xml=destination.with_suffix('.xml');row=dict(bank=base.ref(bank),return_code=result.returncode,parsed=False)
        if result.returncode==0 and xml.exists():row.update(parsed=True,XML=base.ref(xml))
        else:row.update(stdout=result.stdout,stderr=result.stderr)
        rows.append(row)
    base.save(a.out/'report.json',dict(tool=base.ref(__file__),static_parser=base.ref(parser),rows=rows,
        banks=len(rows),parsed=sum(r['parsed']for r in rows),source_only=True,playback_executed=False,formulas_evaluated=False,
        native_code_executed=False,VM_run=False,GL_run=False,MC_run=False,complete_skill=False,whole_skill_test_allowed=False))
    print(dict(banks=len(rows),parsed=sum(r['parsed']for r in rows)))

if __name__=='__main__':main()
