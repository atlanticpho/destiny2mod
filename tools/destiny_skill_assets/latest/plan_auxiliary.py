"""Prepare bounded, version-specific research candidates, not identified skills."""
import argparse
from pathlib import Path
import sqlite3


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    db=sqlite3.connect(a.out/'package_index.sqlite3')
    rows=db.execute('SELECT hash,class,size FROM entries WHERE package_id=?',(0x145,)).fetchall()
    wanted=[f'{h:08X}' for h,c,n in rows if c not in (0x80808BE0,0x80809B23) and n<20000000]
    (a.out/'plan_animation_bank_candidates.txt').write_text('\n'.join(wanted)+'\n')
    print('auxiliary candidate files',len(wanted),'not claimed action graphs or abilities')


if __name__=='__main__':main()
