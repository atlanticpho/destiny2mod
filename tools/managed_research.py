"""Limit NEW research runs without discarding unique research evidence."""
import functools,inspect,pathlib,shutil
from artifact_store import ArtifactStore
from workspace_paths import WORKSPACE_ROOT,resolve_project_path

def reserve_backup(output):
    output=pathlib.Path(resolve_project_path(output)).resolve()
    if not output.is_relative_to(WORKSPACE_ROOT.resolve()):return None
    store=ArtifactStore()
    return store,store.reserve('resource-backups',[output])

def finish_backup(reservation):
    if reservation:reservation[0].complete(reservation[1],disposable=True)

def snapshot_copy(source,target):
    target=pathlib.Path(resolve_project_path(target)).resolve()
    if target.is_relative_to(WORKSPACE_ROOT.resolve()):return ArtifactStore().shared_copy(source,target)
    # Small isolated test roots retain their original semantics.
    target.parent.mkdir(parents=True,exist_ok=True);return shutil.copy2(source,target)

def bounded_research(family,per_slug=False,admission=None):
    def decorate(fn):
        @functools.wraps(fn)
        def wrapped(*args,**kwargs):
            # Rejected operations must not resolve outputs or reserve storage.
            if admission is not None:
                admission()
            bound=inspect.signature(fn).bind(*args,**kwargs);bound.apply_defaults()
            output=pathlib.Path(resolve_project_path(bound.arguments['output'])).resolve()
            bound.arguments['output']=output
            scope=output/str(bound.arguments['slug']) if per_slug else output
            if not scope.is_relative_to(WORKSPACE_ROOT.resolve()):return fn(*bound.args,**bound.kwargs)
            store=ArtifactStore();key='research-'+family+('-'+str(bound.arguments['slug']) if per_slug else '')
            token=store.reserve(key,[scope])
            result=fn(*bound.args,**bound.kwargs)
            # Inputs/receipts may be unique. Five retained runs is a hard capacity
            # boundary; automatic deletion is intentionally NOT enabled here.
            store.complete(token,disposable=False)
            return result
        return wrapped
    return decorate
