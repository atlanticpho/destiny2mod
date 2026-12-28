"""Install a fingerprinted JAR with bounded backups and concurrent-change checks."""
import argparse, os, pathlib, shutil, uuid
from artifact_store import ArtifactStore, atomic_json, sha

class InstallationStore(ArtifactStore):
    """An install may retire its approved rollback, never unrelated objects."""
    def __init__(self, retirement_token=None, **kwargs):
        super().__init__(**kwargs)
        self.retirement_token=retirement_token
        self.retired_backup_tokens=[]
        self.retired_objects=set()

    def _retire(self, row):
        if row['family']!='install-backups' or row['token']!=self.retirement_token:
            raise RuntimeError('Installation rollback slots are full; approve the exact oldest backup token before retirement')
        objects=[]
        for value in row['paths']:
            name=pathlib.Path(value).name
            digest=name[:-4] if name.endswith('.jar') else ''
            if len(digest)!=64 or any(c not in '0123456789abcdef' for c in digest):
                raise ValueError('Installation backup object identity differs')
            objects.append(self.safe(self.objects/digest[:2]/digest))
        super()._retire(row)
        self.retired_backup_tokens.append(row['token'])
        self.retired_objects.update(objects)

    def collect_objects(self):
        # ArtifactStore's general collector also finds orphaned research/test
        # objects. Installing a mod grants no permission to delete those.
        with self.lock('objects'):
            for value in tuple(self.retired_objects):
                p=self.safe(value)
                if p.exists() and p.stat().st_nlink==1:
                    if sha(p)!=p.name:raise RuntimeError('Retired rollback object changed')
                    p.unlink()

def install(source,target,expected_current,expected_new,receipt,store=None,retirement_token=None):
    source=pathlib.Path(source);target=pathlib.Path(target);store=store or InstallationStore(retirement_token)
    def current():return sha(target) if target.exists() else 'absent'
    if sha(source)!=expected_new or current()!=expected_current:raise ValueError('Installation fingerprints differ')
    with store.lock('installation'):
        if current()!=expected_current:raise ValueError('Installation destination changed')
        backup=store.backup_jar(target) if expected_current!='absent' else None
        pending=target.with_name(target.name+'.pending-'+uuid.uuid4().hex)
        try:
            shutil.copy2(source,pending)
            if sha(pending)!=expected_new or sha(source)!=expected_new or current()!=expected_current:
                raise RuntimeError('Source or installed JAR changed; installation cancelled')
            # On first install, refuse a concurrently created destination.
            if expected_current=='absent':os.rename(pending,target)
            else:os.replace(pending,target)
        finally:
            if pending.exists():pending.unlink()
        result=dict(installed=True,path=str(target),sha256=sha(target),previous_sha256=None if expected_current=='absent' else expected_current,backup=str(backup) if backup else None,retired_backup_tokens=getattr(store,'retired_backup_tokens',[]))
        atomic_json(receipt,result);return result

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source');p.add_argument('target');p.add_argument('--expected-current',required=True,help='Installed SHA256, or absent for first install');p.add_argument('--expected-new',required=True);p.add_argument('--receipt',required=True)
    p.add_argument('--retire-backup-token',help='Explicitly approved oldest installation rollback token, only if a slot is needed')
    a=p.parse_args();print(install(a.source,a.target,a.expected_current.lower(),a.expected_new.lower(),a.receipt,retirement_token=a.retire_backup_token))
