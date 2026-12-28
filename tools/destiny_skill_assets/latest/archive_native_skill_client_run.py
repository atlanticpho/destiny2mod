"""Byte-preserving archive of one actual isolated native-skill client run.

No game, Gradle, material or animation test is run. A source-only snapshot may be
made before root changes production; finalization adds the actual run evidence.
Failed receipts remain failed evidence and are archived without success criteria.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path, WORKSPACE_ROOT as _WORKSPACE_ROOT
from pathlib import Path
from artifact_store import ArtifactStore
from workspace_paths import WORKSPACE_ROOT
import argparse,datetime,hashlib,json,os,shutil
ROOT=next(p for p in _project_path(Path(__file__)).resolve().parents if (p/'build.gradle').is_file())
BOUNDARIES=['real_multiplayer_verified','native_dispatch_verified','native_emitter_schedule_verified',
    'native_source_count_verified','native_phase_verified','visual_match_accepted',
    'full_native_element_verified','FP_animations_retested','old_compute_layers_retested']

def ext(path):
    p=os.path.abspath(os.fspath(path))
    if os.name!='nt' or p.startswith('\\\\?\\'):return p
    return '\\\\?\\UNC\\'+p[2:] if p.startswith('\\\\') else '\\\\?\\'+p
def normal(p):return '\\\\'+p[8:] if p.startswith('\\\\?\\UNC\\') else p[4:] if p.startswith('\\\\?\\') else p
def exists(p):return os.path.lexists(ext(p))
def file(p):return os.path.isfile(ext(p))
def must(ok,message):
    if not ok:raise ValueError(message)
def sha(p):
    value=hashlib.sha256()
    with open(ext(p),'rb') as f:
        for block in iter(lambda:f.read(1024*1024),b''):value.update(block)
    return value.hexdigest()
def read(p):
    with open(ext(p),encoding='utf-8-sig') as f:return json.load(f)
def write(p,value):
    os.makedirs(ext(p.parent),exist_ok=True)
    with open(ext(p),'x',encoding='utf8',newline='\n') as f:json.dump(value,f,ensure_ascii=False,indent=2,allow_nan=False);f.write('\n')
def files(folder):
    result=[]
    for base,dirs,names in os.walk(ext(folder),followlinks=False):
        for name in dirs+names:must(not os.path.islink(os.path.join(base,name)),'Linked archive input refused')
        result.extend(_project_path(Path(normal(os.path.join(base,name)))) for name in names)
    return sorted(result)
def copy(source,target,out,pin=None):
    before=sha(source);must(pin is None or before==pin,'Source pin changed '+str(source))
    os.makedirs(ext(target.parent),exist_ok=True)
    if exists(target):must(file(target) and sha(target)==before,'Archive object conflicts '+str(target))
    else:ArtifactStore().shared_copy(source,target)
    must(sha(source)==before and sha(target)==before,'Copy bytes differ '+str(source))
    return dict(source=str(source),archived=target.relative_to(out).as_posix(),bytes=os.stat(ext(target)).st_size,sha256=before)

def snapshot(a):
    must(not exists(a.out),'Source snapshot requires fresh output')
    freeze=read(a.freeze);must(sha(a.freeze)==a.freeze_sha256.lower(),'Freeze pin differs')
    must(freeze.get('schema')==1 and freeze.get('expected_cases',0)>0 and freeze.get('expected_png',0)>=0,'Freeze scope differs')
    entries=freeze['files'];must(a.expected_frozen_files is None or len(entries)==a.expected_frozen_files,'Frozen input count differs')
    contract=a.stage/'expected_resources.json'
    matching=[r for r in entries if _project_path(Path(r['path'])).resolve()==contract]
    must(len(matching)==1 and sha(contract)==matching[0]['sha256'],'Contract not identically frozen')
    d=read(contract);must(isinstance(d.get('resources'),list) and bool(d['resources']),'Published source resource contract absent')
    for row in entries:
        p=_project_path(Path(row['path'])).resolve();must(p.is_relative_to(ROOT) or p.is_relative_to(WORKSPACE_ROOT),'Frozen input escaped project/workspace')
        must(file(p) and os.stat(ext(p)).st_size==row['bytes'] and sha(p)==row['sha256'],'Frozen source changed '+str(p))
    store=ArtifactStore();token=store.reserve('research-native-archive',[a.out])
    os.makedirs(ext(a.out));(a.out/'artifact-token.txt').write_text(token);index=[]
    for row in entries:
        source=_project_path(Path(row['path'])).resolve();target=a.out/'frozen_inputs'/row['sha256'];copy(source,target,a.out,row['sha256'])
        index.append(dict(original_path=str(source),repo_relative_path=source.relative_to(ROOT if source.is_relative_to(ROOT) else WORKSPACE_ROOT).as_posix(),bytes=row['bytes'],sha256=row['sha256'],archive_object=target.relative_to(a.out).as_posix()))
    write(a.out/'frozen_inputs_index.json',index)
    copy(a.freeze,a.out/'attempt_evidence'/a.freeze.name,a.out,a.freeze_sha256.lower())
    copy(contract,a.out/'attempt_evidence/expected_resources.json',a.out,matching[0]['sha256'])
    write(a.out/'source_snapshot_receipt.json',dict(schema=1,created_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),
        freeze_sha256=a.freeze_sha256.lower(),frozen_input_count=len(index),frozen_unique_objects=len({r['sha256'] for r in index}),
        source_index_sha256=sha(a.out/'frozen_inputs_index.json'),contract_sha256=sha(contract),expected_cases=freeze['expected_cases'],expected_png=freeze['expected_png'],contract_resource_count=len(d['resources']),contract_material_count=len(d.get('materials',[])),contract_observed_binding_count=len(d.get('observed_bindings',[])),all_source_bytes_verified=True,main_can_now_change=True))

def finalize(a):
    must(a.actual is not None,'Actual epoch directory required for finalization')
    must(not exists(a.out/'archive_manifest.json'),'Final archive already exists')
    snap=read(a.out/'source_snapshot_receipt.json');must(snap['freeze_sha256']==a.freeze_sha256.lower(),'Snapshot freeze differs')
    game=a.actual.parent;raw=a.actual/'receipt.json'
    must(game.parent==_WORKSPACE_ROOT/'validation/runs' and a.actual.is_dir(),'Actual path not an isolated workspace game/epoch directory')
    actual_sha=sha(raw);must(a.receipt_sha256 is None or actual_sha==a.receipt_sha256.lower(),'Actual raw receipt pin differs')
    receipt=read(raw);passed=receipt.get(a.passed_key)
    must(type(passed) is bool,'Receipt must explicitly record success/failure')
    must(receipt.get('freeze_manifest_sha256')==a.freeze_sha256.lower(),'Actual freeze pin differs')
    for key in BOUNDARIES:must(receipt.get(key) is False,'Receipt upgraded unverified scope '+key)
    process=a.stage/(a.run_label+'.process.json');p=read(process)
    must(p['freeze_manifest_sha256']==a.freeze_sha256.lower() and p['expected_cases']==snap['expected_cases'] and p['expected_png']==snap['expected_png'],'Process scope/freeze differs')
    log=a.log or game/'logs/latest.log';must(file(log),'Actual client runtime log missing')
    shots=receipt.get('screenshots',[]);must(len(shots)==len(set(shots)),'Repeated screenshot names')
    for name in shots:
        path=(a.actual/name).resolve();must(path.parent==a.actual and file(path),'Actual PNG path missing/escaped')
        with open(ext(path),'rb') as stream:must(stream.read(8)==b'\x89PNG\r\n\x1a\n','Actual screenshot is not PNG')
    targets=[]
    for pair in receipt.get('actual_MRT_readbacks',[]):
        for key in ['target0_encoded_offset','target1_preserved_metadata']:
            row=pair[key];path=(a.actual/row['raw_file']).resolve();must(path.parent==a.actual,'MRT raw path escaped')
            must(sha(path)==row['raw_sha256'] and os.stat(ext(path)).st_size==row['raw_bytes']==row['width']*row['height']*16,'Actual MRT raw bytes differ')
            targets.append(dict(file=path.name,sha256=row['raw_sha256'],bytes=row['raw_bytes'],internal_format=row['internal_format'],nonzero_pixels=row['nonzero_pixels']))
    review_sha=None
    if passed:
        must(p['exit_code']==0 and len(receipt['cases'])==snap['expected_cases'] and len(shots)==snap['expected_png'],'Passed run does not contain the frozen expected case/image counts')
        must(a.review is not None,'Passed run requires actual independent receipt review')
        review=read(a.review);must(review.get('passed') is True and not review.get('errors') and review['actual_receipt_sha256']==actual_sha and review['freeze_sha256']==a.freeze_sha256.lower(),'Actual review differs/failed')
        if 'contract_sha256' in review:must(review['contract_sha256']==snap['contract_sha256'],'Reviewed contract differs')
        for row in review['images']:must(sha(a.actual/row['file'])==row['sha256'],'Reviewed PNG changed')
        for row in review.get('actual_mrt_readback_targets',[]):must(sha(a.actual/row['file'])==row['sha256'],'Reviewed MRT bytes changed')
        review_sha=sha(a.review)
    elif a.review is not None:
        review=read(a.review);must(review.get('passed') is False and review['actual_receipt_sha256']==actual_sha,'Failed run incorrectly reviewed as success');review_sha=sha(a.review)
    for row in read(a.out/'frozen_inputs_index.json'):must(sha(a.out/row['archive_object'])==row['sha256'],'Frozen content object changed')
    copied=[]
    for source in files(a.actual):copied.append(copy(source,a.out/'actual'/source.relative_to(a.actual),a.out))
    client_logs=[log];debug=game/'logs/debug.log'
    if file(debug) and debug.resolve()!=log.resolve():client_logs.append(debug)
    archived_logs=[]
    for source in client_logs:
        row=copy(source,a.out/'actual_client_logs'/source.name,a.out);copied.append(row);archived_logs.append(row)
    evidence=[process,_project_path(Path(__file__)).resolve()]
    world_environment=a.stage/'world_environment.json'
    if file(world_environment):evidence.append(world_environment)
    if a.stdout_log is not None:must(file(a.stdout_log),'Explicit standalone stdout file missing');evidence.append(a.stdout_log)
    if a.review is not None:evidence.append(a.review)
    history=a.stage/(a.run_label+'.previous-last-receipt.txt')
    if file(history):evidence.append(history)
    for source in evidence:copied.append(copy(source,a.out/'attempt_evidence'/source.name,a.out))
    pointer=game/'last-receipt.txt'
    if file(pointer):
        with open(ext(pointer),encoding='utf8') as stream:target=_project_path(Path(stream.read().strip())).resolve()
        must(target==raw,'Actual pointer changed to another epoch');copied.append(copy(pointer,a.out/'attempt_evidence/actual-last-receipt.txt',a.out))
    manual_sha=None
    if a.manual_review is not None:
        notes=read(a.manual_review)
        for key in BOUNDARIES:must(notes.get(key) is False,'Manual notes upgraded unverified scope '+key)
        copied.append(copy(a.manual_review,a.out/'manual_visual_review.json',a.out));manual_sha=sha(a.manual_review)
    for row in copied:must(sha(a.out/row['archived'])==row['sha256'],'Final archive copy differs')
    value=dict(schema=1,status='passed_byte_identity_archive',created_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),
        actual_original_directory=str(a.actual),actual_receipt_sha256=actual_sha,passed_layer_wiring_checks=passed,
        freeze_manifest_sha256=a.freeze_sha256.lower(),review_sha256=review_sha,process_sha256=sha(process),
        frozen_input_count=snap['frozen_input_count'],frozen_unique_objects=snap['frozen_unique_objects'],source_index_sha256=snap['source_index_sha256'],
        actual_case_count=len(receipt.get('cases',[])),actual_png_count=len(shots),actual_mrt_raw_count=len(targets),actual_mrt_targets=targets,
        world_copy_receipt_in_stage=file(world_environment),stdout_archive_available=a.stdout_log is not None,stdout_boundary='Only an explicitly supplied standalone stdout file counts as archived stdout. Client latest/debug logs are runtime logs, not Gradle full stdout.',actual_client_logs=archived_logs,contract_sha256=snap['contract_sha256'],expected_cases=snap['expected_cases'],expected_png=snap['expected_png'],
        all_source_and_copied_bytes_verified=True,manual_visual_review_sha256=manual_sha,copied_files=copied,
        failure_evidence_preserved=not passed,production_modified=False,QA_stage_modified=False,MC_started=False,Gradle_started=False,new_GPU_tests_started=False,installed=False,
        **{key:False for key in BOUNDARIES})
    write(a.out/'archive_manifest.json',value);digest=sha(a.out/'archive_manifest.json')
    with open(ext(a.out/'archive_manifest.sha256'),'x',encoding='ascii',newline='\n') as stream:stream.write(digest+'  archive_manifest.json\n')
    token=a.out/'artifact-token.txt'
    if token.exists():ArtifactStore().complete(token.read_text().strip(),disposable=False)
    print(json.dumps(dict(out=str(a.out),archive_manifest_sha256=digest,frozen_input_count=snap['frozen_input_count'],frozen_unique_objects=snap['frozen_unique_objects'],copied_records=len(copied),actual_png_count=len(shots),actual_mrt_raw_count=len(targets),actual_passed=passed),indent=2))

def append_manual(a):
    """Add a fresh supplement referencing the immutable finalized archive."""
    must(a.manual_review is not None,'Manual observation source required')
    manifest=a.out/'archive_manifest.json';before=sha(manifest);value=read(manifest)
    must(value['freeze_manifest_sha256']==a.freeze_sha256.lower(),'Manual supplement freeze differs')
    must(not exists(a.out/'manual_visual_review.json') and not exists(a.out/'manual_visual_review_receipt.json'),'Manual supplement already exists')
    notes=read(a.manual_review)
    for key in BOUNDARIES:must(notes.get(key) is False,'Manual notes upgraded unverified scope '+key)
    row=copy(a.manual_review,a.out/'manual_visual_review.json',a.out)
    write(a.out/'manual_visual_review_receipt.json',dict(schema=1,created_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),
        original_archive_manifest_sha256=before,manual_visual_review=row,archive_manifest_modified=False,**{key:False for key in BOUNDARIES}))
    must(sha(manifest)==before,'Immutable archive manifest changed')
    print(json.dumps(dict(out=str(a.out),archive_manifest_sha256=before,manual_visual_review_sha256=row['sha256'],manual_supplement_sha256=sha(a.out/'manual_visual_review_receipt.json')),indent=2))

def main():
    p=argparse.ArgumentParser();p.add_argument('--stage',type=Path,required=True);p.add_argument('--freeze',type=Path,required=True)
    p.add_argument('--freeze-sha256',required=True);p.add_argument('--expected-frozen-files',type=int)
    p.add_argument('--actual',type=Path);p.add_argument('--receipt-sha256');p.add_argument('--run-label',required=True)
    p.add_argument('--review',type=Path);p.add_argument('--log','--client-log',dest='log',type=Path);p.add_argument('--stdout-log',type=Path);p.add_argument('--passed-key',default='passed_layer_wiring_checks');p.add_argument('--manual-review',type=Path);p.add_argument('--out',type=Path,required=True);p.add_argument('--snapshot-only',action='store_true');p.add_argument('--append-manual',action='store_true');a=p.parse_args()
    for key in ['stage','freeze','actual','review','log','stdout_log','manual_review','out']:
        value=getattr(a,key)
        if value is not None:setattr(a,key,_project_path(value).resolve())
    must((a.stage.is_relative_to(ROOT) or a.stage.is_relative_to(WORKSPACE_ROOT)) and a.freeze.parent==a.stage and a.out.is_relative_to(WORKSPACE_ROOT),'Archive paths escaped repo/stage')
    must(not a.out.is_relative_to(a.stage),'Archive must be outside frozen stage')
    if a.append_manual:
        must(not a.snapshot_only,'Manual supplement cannot create a source snapshot');append_manual(a);return
    if not exists(a.out):snapshot(a)
    else:must(file(a.out/'source_snapshot_receipt.json') and not exists(a.out/'archive_manifest.json'),'Fresh or unfinished source snapshot required')
    if a.snapshot_only:print(json.dumps(read(a.out/'source_snapshot_receipt.json'),indent=2));return
    finalize(a)
if __name__=='__main__':main()
