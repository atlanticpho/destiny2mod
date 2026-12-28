"""Seed decoder resume with byte-identical source, rig and backend samples only."""
import json
from pathlib import Path
import shutil
from source_motion import sha


def seed(root,source,rig,skeleton,output):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root=Path(root);source=Path(source);output=Path(output)
    if (output/'decode_report.json').exists():return
    if root.parent.name!='runs':return
    expected=dict(rig=rig,skeleton=skeleton,
        rig_sha256=sha((source/'raw'/f'{rig}.bin').read_bytes()),
        skeleton_sha256=sha((source/'raw'/f'{skeleton}.bin').read_bytes()),
        decoder_sha256=sha(Path(__file__).with_name('decode_latest.py').read_bytes()))
    candidates=[]
    for path in root.parents[2].glob('*/runs/*/animation_research/*/decode_report.json'):
        if path.parent.resolve()==output.resolve():continue
        try:report=json.loads(path.read_text(encoding='utf-8'))
        except (OSError,ValueError):continue
        if all(report.get(k)==v for k,v in expected.items()):candidates.append((path,report))
    if not candidates:return
    # Decoder's --resume performs the full provenance and per-clip checks again.
    best,report=max(candidates,key=lambda p:len(p[1].get('clips',[])))
    output.mkdir(parents=True,exist_ok=True);rows=[]
    for row in report.get('clips',[]):
        if row.get('shared_control_transfer'):continue
        clip=source/'raw'/(row['tag']+'.bin');sample=best.parent/(row['tag']+'.npz')
        if not clip.exists() or not sample.exists():continue
        if sha(clip.read_bytes())!=row.get('sha256') or sha(sample.read_bytes())!=row.get('sample_sha256'):continue
        target=output/sample.name
        if target.exists():continue
        shutil.copy2(sample,target);rows.append(row)
    report['clips']=rows;report['failures']=[]
    (output/'decode_report.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
    print('VERIFIED_SAMPLE_CACHE',len(rows),flush=True)
