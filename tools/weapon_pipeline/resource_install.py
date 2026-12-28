"""Serialized, preflighted resource installation with retained rollback evidence."""
import functools,hashlib,json,os,shutil,tempfile
from pathlib import Path

def digest(path):
    with Path(path).open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()


def verify_owned_replacements(copies, previous_rows, reviewed_rows=()):
    """Changed owned files need an exact input baseline before replacement.

    Shared registries are merged separately. An unchanged candidate is harmless;
    a previous install receipt never authorizes overwriting subsequent user edits.
    A caller incorporating such edits may supply their reviewed input hashes.
    """
    expected={str(Path(row['path']).resolve()):row['sha256'] for row in previous_rows}
    expected.update({str(Path(row['path']).resolve()):row['sha256'] for row in reviewed_rows})
    conflicts=[];baseline={}
    for source,destination in copies:
        target=Path(destination).resolve()
        if not target.exists():baseline[target]=None;continue
        current=digest(target)
        baseline[target]=current
        if current==digest(source):continue
        if current!=expected.get(str(target)):
            conflicts.append(str(target))
    if conflicts:
        raise ValueError('Owned resources changed outside this package; incorporate current inputs before installing: '+', '.join(conflicts))
    return baseline

def serialized_install(function):
    @functools.wraps(function)
    def run(root,resources):
        resources=Path(resources).resolve()
        lock=resources.parent/'.weapon-resource-install.lock'
        lock.parent.mkdir(parents=True,exist_ok=True)
        with lock.open('a+b') as stream:
            stream.seek(0,2)
            if stream.tell()==0:stream.write(b'0');stream.flush()
            stream.seek(0)
            if os.name=='nt':
                import msvcrt
                msvcrt.locking(stream.fileno(),msvcrt.LK_LOCK,1)
            else:
                import fcntl
                fcntl.flock(stream.fileno(),fcntl.LOCK_EX)
            try:return function(root,resources)
            finally:
                stream.seek(0)
                if os.name=='nt':msvcrt.locking(stream.fileno(),msvcrt.LK_UNLCK,1)
                else:fcntl.flock(stream.fileno(),fcntl.LOCK_UN)
    return run

def replace_file(source,destination):
    destination=Path(destination);destination.parent.mkdir(parents=True,exist_ok=True)
    fd,name=tempfile.mkstemp(prefix='.install-',dir=destination.parent)
    os.close(fd)
    try:
        shutil.copyfile(source,name)
        os.replace(name,destination)
    finally:
        if os.path.exists(name):os.unlink(name)

def commit(copies,shared,resources,backup,*,replace=replace_file,expected_before=None):
    """Prepare every byte before publishing. Roll back caught failures in reverse order.

    The retained journal identifies an interrupted process. This is not a claim
    of filesystem-wide atomicity across power loss or process termination.
    """
    resources=Path(resources).resolve();backup=Path(backup);rows={}
    expected_before={Path(k).resolve():v for k,v in (expected_before or {}).items()}
    def stage(destination,source=None,value=None):
        target=Path(destination).resolve()
        if not target.is_relative_to(resources):raise ValueError('Resource destination escapes root')
        relative=target.relative_to(resources)
        staged=backup/'staged'/relative;staged.parent.mkdir(parents=True,exist_ok=True)
        if source is not None:
            candidate=digest(source)
            if target in rows:
                if rows[target]['after']!=candidate:raise ValueError('Conflicting resource writes: '+str(target))
                return
            shutil.copyfile(source,staged)
            if digest(staged)!=candidate:raise ValueError('Source changed while staging: '+str(source))
        else:
            if target in rows:raise ValueError('JSON destination conflicts with copied resource')
            staged.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
        before=digest(target) if target.exists() else None
        if target in expected_before and before!=expected_before[target]:
            raise ValueError('Resource changed after plan preparation: '+str(target))
        original=backup/'original'/relative
        if before is not None:
            original.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(target,original)
            if digest(original)!=before:raise ValueError('Destination changed during backup')
        rows[target]=dict(path=str(target),before=before,after=digest(staged),staged=str(staged),original=str(original))
    for source,target in copies:stage(target,source=source)
    for target,value in shared.items():stage(target,value=value)
    journal=backup/'transaction.json'
    def record(state,**extra):journal.write_text(json.dumps(dict(state=state,files=list(rows.values()),**extra),indent=2)+'\n',encoding='utf-8')
    record('prepared');changed=[]
    try:
        for target,row in rows.items():
            current=digest(target) if target.exists() else None
            if current!=row['before']:raise ValueError('Concurrent resource modification: '+str(target))
        record('committing')
        for target,row in rows.items():
            if (digest(target) if target.exists() else None)!=row['before']:raise ValueError('Concurrent resource modification: '+str(target))
            if row['before']==row['after']:continue
            replace(row['staged'],target);changed.append((target,row))
        record('committed')
    except BaseException as error:
        conflicts=[]
        for target,row in reversed(changed):
            try:
                if not target.exists() or digest(target)!=row['after']:raise ValueError('Changed after installation')
                if row['before'] is None:target.unlink()
                else:replace_file(row['original'],target)
            except Exception as rollback_error:conflicts.append(dict(path=str(target),error=str(rollback_error)))
        record('rollback_conflict' if conflicts else 'rolled_back',error=str(error),conflicts=conflicts)
        raise
    return list(rows.values())
