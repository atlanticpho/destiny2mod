"""Bounded, opt-in artifact storage. Legacy/user files are never auto-adopted.

Only explicitly registered disposable outputs may rotate. Source models, receipts
and historical data stay outside that scope. Shared objects are never live sources.
"""
from contextlib import contextmanager
import argparse, datetime, hashlib, json, os, pathlib, re, shutil, subprocess, sys, uuid, time, threading
from workspace_paths import WORKSPACE_ROOT, PROJECT_ROOT

POLICY = pathlib.Path(__file__).with_name('artifact-policy.json')
_HELD_LOCKS = set()

def sha(path):
    with pathlib.Path(path).open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()

def atomic_json(path, value):
    path = pathlib.Path(path); path.parent.mkdir(parents=True, exist_ok=True)
    temp = path.with_name(path.name + '.tmp-' + uuid.uuid4().hex)
    temp.write_text(json.dumps(value, ensure_ascii=False, indent=2), encoding='utf8')
    os.replace(temp, path)

def identity(path):
    s = pathlib.Path(path).stat()
    return [s.st_dev, s.st_ino, s.st_size, s.st_mtime_ns]

class ArtifactStore:
    def __init__(self, root=WORKSPACE_ROOT, policy=None):
        self.root = pathlib.Path(root).resolve()
        self.policy = policy if policy is not None else json.loads(POLICY.read_text(encoding='utf8'))
        self.state = self.root / '.artifact-store'
        self.objects = self.root / 'archive/managed/objects'
        self.index = self.state / 'registry.json'

    @contextmanager
    def lock(self, name='registry'):
        self.safe(self.state)
        self.state.mkdir(parents=True, exist_ok=True)
        path = self.state / (name + '.lock')
        owner_key=(str(path),threading.get_ident())
        if owner_key in _HELD_LOCKS:raise RuntimeError(f'Artifact manager busy: {path}; recursive lock')
        deadline=time.monotonic()+30
        while True:
            try:
                fd = os.open(path, os.O_CREAT | os.O_EXCL | os.O_WRONLY)
                break
            except FileExistsError:
                if time.monotonic()>=deadline:
                    raise RuntimeError(f'Artifact manager busy: {path}; inspect owner before removing stale lock')
                # Another exporter may be committing its registry. Wait for its
                # release; never unlink its lock or expire a protected artifact.
                time.sleep(.1)
        try:
            os.write(fd, str(os.getpid()).encode()); os.close(fd)
            _HELD_LOCKS.add(owner_key)
            yield
        finally:
            _HELD_LOCKS.discard(owner_key)
            # Windows readers (including diagnostics/AV) can briefly deny a
            # delete. Only retry releasing our own lock; never expire another.
            for attempt in range(50):
                try:path.unlink();break
                except PermissionError:
                    if attempt==49:raise
                    time.sleep(.1)

    def records(self):
        return json.loads(self.index.read_text(encoding='utf8')) if self.index.exists() else []

    def safe(self, value, allow_missing=True):
        p = pathlib.Path(value).absolute()
        if not p.is_relative_to(self.root) or p == self.root:
            raise ValueError(f'Artifact outside workspace: {p}')
        q = p
        while q != self.root.parent:
            if q.is_symlink() or q.is_junction(): raise ValueError(f'Reparse point rejected: {q}')
            q = q.parent
        if not p.resolve().is_relative_to(self.root): raise ValueError(str(p))
        if not allow_missing and not p.exists(): raise FileNotFoundError(p)
        return p

    def protected(self, p):
        p = self.safe(p)
        for relative in self.policy.get('protected_paths', []):
            q = self.root / relative
            if p == q or p.is_relative_to(q) or q.is_relative_to(p): return True
        return False

    def running_references(self):
        if os.name != 'nt': return ''
        result = subprocess.run(['powershell', '-NoProfile', '-Command',
            "Get-CimInstance Win32_Process | Where-Object { $_.Name -match '^(java|javaw|blockbench|blender|node|python).*' } | Select-Object -ExpandProperty CommandLine"],
            capture_output=True, text=True, encoding='utf8', errors='replace', check=True)
        return result.stdout.lower().replace('\\', '/')

    def reserve(self, family, paths, limit=None):
        if not re.fullmatch(r'[a-z0-9_-]+', family): raise ValueError('Invalid family')
        paths = [self.safe(p) for p in paths]
        if not paths or any(p.exists() or self.protected(p) for p in paths):
            raise ValueError('Only new, unprotected output paths may be registered')
        if any(a != b and (a.is_relative_to(b) or b.is_relative_to(a)) for a in paths for b in paths):
            raise ValueError('Overlapping output scopes')
        limit = self.policy['limits'].get(family, self.policy['limits']['research']) if limit is None else limit
        if limit < 1: raise ValueError('Retention limit must be positive')
        with self.lock():
            records = self.records()
            # A compacted evidence archive remains registered and protected. Only
            # full runs and in-progress reservations consume validation slots.
            current = [r for r in records if r['family'] == family and r['state'] not in ('retired', 'archived')]
            # Reserve happens BEFORE large allocation. Busy/pinned/changed artifacts
            # cause a capacity error rather than silently exceeding the bound.
            while len(current) >= limit:
                running = self.running_references()
                candidates = [r for r in current if r['state'] == 'complete' and r.get('disposable') and not r.get('pinned')
                    and not any(self.protected(p) or str(p).lower().replace('\\','/') in running for p in r['paths'])]
                if not candidates: raise RuntimeError(f'{family}: {limit} slots occupied by active/protected artifacts; finish or explicitly unpin a run first')
                victim = min(candidates, key=lambda r:r['created'])
                self._retire(victim)
                victim.update(state='retired', files=[], retired=datetime.datetime.now(datetime.timezone.utc).isoformat())
                atomic_json(self.index, records); current.remove(victim)
                self.collect_objects()
            token = uuid.uuid4().hex
            records.append(dict(token=token,family=family,paths=[str(p) for p in paths],state='active',
                created=datetime.datetime.now(datetime.timezone.utc).isoformat(),owner_pid=os.getpid(),pinned=False,disposable=False,files=[]))
            atomic_json(self.index, records)
            return token

    def complete(self, token, disposable=False):
        with self.lock():
            records = self.records(); row = next(r for r in records if r['token'] == token)
            if row['state'] != 'active': raise ValueError('Expected active reservation')
            files=[]
            for value in row['paths']:
                p=self.safe(value,False)
                for f in sorted(p.rglob('*')) if p.is_dir() else [p]:
                    self.safe(f)
                    if f.is_file(): files.append({'path':str(f),'identity':identity(f)})
            row.update(state='complete',files=files,disposable=bool(disposable))
            atomic_json(self.index, records)

    def pin(self, token, enabled=True):
        with self.lock():
            records=self.records(); row=next(r for r in records if r['token']==token)
            if row['state']=='retired':raise ValueError('Already retired')
            if row['pinned']==enabled:return
            row['pinned']=enabled; atomic_json(self.index,records)

    def depend_on(self, paths):
        """Pin registered inputs before reserving a consumer that could rotate them."""
        paths=[pathlib.Path(p).resolve() for p in paths]
        with self.lock():
            rows=self.records();changed=False
            for row in rows:
                if row['state']=='retired':continue
                if row.get('pinned'):continue
                if any(p==pathlib.Path(q) or p.is_relative_to(pathlib.Path(q)) or pathlib.Path(q).is_relative_to(p) for p in paths for q in row['paths']):
                    row['pinned']=True;changed=True
            if changed:atomic_json(self.index,rows)

    def _retire(self, row):
        expected={x['path']:x['identity'] for x in row['files']}; actual={}; directories=[]
        for value in row['paths']:
            p=self.safe(value,False)
            if self.protected(p): raise ValueError('Protected scope')
            if p.is_dir(): directories += [p]+[q for q in p.rglob('*') if q.is_dir()]
            for f in p.rglob('*') if p.is_dir() else [p]:
                self.safe(f)
                if f.is_file(): actual[str(f)]=identity(f)
        if actual != expected: raise RuntimeError('Managed output changed; automatic removal refused')
        # Exact leaves only, no recursive wildcard deletion or traversal through links.
        for value, ident in expected.items():
            p=self.safe(value,False)
            if identity(p)!=ident: raise RuntimeError('Artifact changed during rotation')
            p.unlink()
        for p in sorted(directories,key=lambda x:len(x.parts),reverse=True):p.rmdir()

    def shared_copy(self, source, target):
        """Copy into an immutable content object; atomically link a snapshot alias.

        Never hardlink a mutable project/source file. Updating an alias replaces its
        directory entry so earlier snapshots retain their original bytes.
        """
        source=pathlib.Path(source);target=self.safe(target)
        if self.protected(target):raise ValueError('Protected destination cannot be replaced')
        if source.is_symlink() or source.is_junction():raise ValueError('Source reparse point rejected')
        self.safe(self.objects)
        before=identity(source);digest=sha(source)
        replaced_digest=sha(target) if target.is_file() else None
        with self.lock('objects'):
            obj=self.safe(self.objects/digest[:2]/digest);obj.parent.mkdir(parents=True,exist_ok=True)
            if not obj.exists():
                temp=obj.with_name(obj.name+'.tmp-'+uuid.uuid4().hex)
                shutil.copy2(source,temp)
                if sha(temp)!=digest or identity(source)!=before:temp.unlink();raise RuntimeError('Source changed during snapshot')
                os.replace(temp,obj)
            elif sha(obj)!=digest:raise RuntimeError('Shared artifact object was modified; refusing propagation')
            target.parent.mkdir(parents=True,exist_ok=True)
            temp=target.with_name(target.name+'.tmp-'+uuid.uuid4().hex)
            # Both object and destination are under the same workspace volume.
            os.link(obj,temp);os.replace(temp,target)
            # Replacing the last alias must not leave a full old build in the
            # object store. Other aliases keep their object, including backups.
            if replaced_digest and replaced_digest!=digest:
                previous=self.safe(self.objects/replaced_digest[:2]/replaced_digest)
                if previous.is_file() and previous.stat().st_nlink==1:
                    if sha(previous)!=replaced_digest:
                        raise RuntimeError('Corrupt replaced object; refusing collection')
                    previous.unlink()
        if identity(source)!=before:raise RuntimeError('Source changed during snapshot')
        return target

    def snapshot_tree(self, source, target):
        source=pathlib.Path(source);target=self.safe(target)
        if target.exists():raise FileExistsError(target)
        target.mkdir(parents=True)
        for p in sorted(source.rglob('*')):
            if p.is_symlink() or p.is_junction():raise ValueError('Source reparse point rejected')
            if p.is_file():self.shared_copy(p,target/p.relative_to(source))
            elif p.is_dir():(target/p.relative_to(source)).mkdir(exist_ok=True)

    def collect_objects(self):
        """Only manager-created hash objects with no surviving aliases are eligible."""
        with self.lock('objects'):
            self.safe(self.objects)
            for p in self.objects.glob('*/*'):
                if re.fullmatch('[0-9a-f]{64}',p.name) and p.stat().st_nlink==1:
                    self.safe(p,False)
                    if sha(p)!=p.name:raise RuntimeError('Corrupt object; automatic collection refused')
                    p.unlink()

    def backup_jar(self, installed):
        installed=pathlib.Path(installed);digest=sha(installed)
        existing=[r for r in self.records()if r['family']=='install-backups' and r['state']=='complete']
        for r in existing:
            p=pathlib.Path(r['paths'][0])
            if p.name==digest+'.jar' and p.exists() and sha(p)==digest:return p
        # Reuse user-protected sole copies instead of making a second archive.
        for item in self.policy.get('retained_jars',[]):
            if item['sha256']==digest:
                p=self.root/item['path']
                if not p.exists() or sha(p)!=digest:raise RuntimeError('Protected retained JAR missing/changed')
                return p
        target=self.root/'archive/managed/install-backups'/(digest+'.jar')
        token=self.reserve('install-backups',[target])
        self.shared_copy(installed,target);self.complete(token,disposable=True)
        self.collect_objects()
        return target

def legacy_installer_guard(script):
    raise RuntimeError('Historical one-off installer retired to prevent new unbounded backups: '+str(script)+
        '. Use tools/install_managed_jar.py with the verified new SHA256 and expected installed SHA256.')

def main():
    ap=argparse.ArgumentParser(description=__doc__);sub=ap.add_subparsers(dest='action',required=True)
    p=sub.add_parser('reserve');p.add_argument('family');p.add_argument('paths',nargs='+');p.add_argument('--limit',type=int)
    p=sub.add_parser('complete');p.add_argument('token');p.add_argument('--disposable',action='store_true')
    p=sub.add_parser('pin');p.add_argument('token');p.add_argument('--off',action='store_true')
    sub.add_parser('status');sub.add_parser('gc')
    a=ap.parse_args();store=ArtifactStore()
    if a.action=='reserve':print(store.reserve(a.family,a.paths,a.limit))
    elif a.action=='complete':store.complete(a.token,a.disposable)
    elif a.action=='pin':store.pin(a.token,not a.off)
    elif a.action=='gc':store.collect_objects()
    else:print(json.dumps(store.records(),ensure_ascii=False,indent=2))

if __name__=='__main__':main()
