"""Index the three explicitly named current-build unp1 packages by their headers.

Keep the original source lock intact. The extended lock references that exact
base lock and includes full package SHA256 for these supplemental packages.
No locale package or arbitrary nonstandard name is admitted by this stage.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import hashlib
import json
from pathlib import Path
import sqlite3
import struct


NAMES={'w64_client_bootstrap_unp1_0.pkg','w64_ui_bootflow_unp1_0.pkg','w64_ui_startup_unp1_0.pkg'}


def sha(path):
    h=hashlib.sha256()
    with path.open('rb') as f:
        while b:=f.read(1024*1024):h.update(b)
    return h.hexdigest()


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    base=a.out/'source_lock.json';lock=json.loads(base.read_text('utf-8'));db=sqlite3.connect(a.out/'package_index.sqlite3')
    if lock['exe_version']!='245048.26.10.05.2202.v500_live.main':raise ValueError('Supplemental layout must be re-established for another build')
    packages=[];all_rows=[];classes=collections.Counter()
    for name in sorted(NAMES):
        path=_project_path(Path(lock['game_path']))/'packages'/name
        with path.open('rb') as f:
            h=f.read(0x130);pid=struct.unpack_from('<H',h,0x10)[0];patch=struct.unpack_from('<H',h,0x30)[0]
            version=struct.unpack_from('<H',h)[0];n=struct.unpack_from('<I',h,0x60)[0];offset=struct.unpack_from('<I',h,0x44)[0]
            if version!=53 or patch!=0 or pid not in (0x100,0x101,0x102) or not 0<n<=8192 or offset<0x130 or offset+n*16>path.stat().st_size:raise ValueError('Supplemental header/bounds unsupported')
            if any(r['package_id']==pid for r in lock['package_files']):raise ValueError('Supplemental package conflicts with base namespace')
            f.seek(offset);data=f.read(n*16)
        record=dict(path=str(path),package_id=pid,patch=patch,entries=n,table_offset=offset,bytes=path.stat().st_size,
            header_sha256=hashlib.sha256(h).hexdigest(),full_sha256=sha(path),naming='explicit_unp1_header_id')
        packages.append(record)
        for i in range(n):
            cls,kind,placement=struct.unpack_from('<IIQ',data,i*16)
            row=(0x80800000+(pid<<13)+i,cls,(kind>>9)&127,(kind>>6)&7,placement>>28,str(path),i,pid,patch)
            all_rows.append(row);classes[f'{cls:08X}']+=1
    if len({r['package_id'] for r in packages})!=3:raise ValueError('Duplicate supplemental IDs')
    evidence=dict(base_source_lock_sha256=sha(base),exe_version=lock['exe_version'],packages=packages,
        entries=len(all_rows),classes=dict(classes),layout='current_header_validated_bounds_then_Tiger_crosscheck')
    target=a.out/'supplemental_packages.json'
    if target.exists() and json.loads(target.read_text('utf-8'))!=evidence:raise ValueError('Supplemental source changed; use a new output directory')
    # Verify idempotence instead of replacing entries contributed by another source.
    for package in packages:
        old=db.execute('SELECT * FROM entries WHERE package_id=? ORDER BY entry_index',(package['package_id'],)).fetchall()
        expected=[r for r in all_rows if r[7]==package['package_id']]
        if old and old!=expected:raise ValueError('Supplemental index differs from frozen bytes')
    for package in packages:
        if not db.execute('SELECT 1 FROM entries WHERE package_id=? LIMIT 1',(package['package_id'],)).fetchone():
            db.executemany('INSERT INTO entries VALUES (?,?,?,?,?,?,?,?,?)',[r for r in all_rows if r[7]==package['package_id']])
    db.commit()
    target.write_text(json.dumps(evidence,indent=2)+'\n',encoding='utf-8')
    extended=dict(lock,package_files=lock['package_files']+packages,supplemental_lock_sha256=sha(target),base_source_lock_sha256=sha(base))
    (a.out/'source_lock_extended.json').write_text(json.dumps(extended,indent=2)+'\n',encoding='utf-8')
    print('supplemental current packages',len(packages),'indexed entries',len(all_rows),'base source lock preserved')


if __name__=='__main__':main()
