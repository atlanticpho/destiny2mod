"""Validate owned current motion admission/selection; never export whole clips."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sys

PROJECT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(PROJECT/'build/weapon-tools/python'))]
import current_pose_decoder as decoder
import current_pose_selection as selection
from player_motion import convert


def audit_body(folder):
    from source_motion import component_body
    folder=_project_path(Path(folder));source=folder/'source/body_motion/raw'
    discovery_path=folder/'converted/body_motion_discovery.json'
    discovery=json.loads(discovery_path.read_text(encoding='utf8'))
    if discovery['motion_route']!='shared_body_sword':raise ValueError('Not an owned body sword discovery')
    output=folder/'current_body_motion_audit';output.mkdir(exist_ok=True)
    receipt=[];roles={}
    for name,digest in discovery['source_fingerprints'].items():
        path=source/name
        if hashlib.sha256(path.read_bytes()).hexdigest()!=digest:raise ValueError('Body motion source changed: '+name)
        if path.suffix!='.bin':continue
        data=path.read_bytes();metadata=json.loads(path.with_suffix('.json').read_text(encoding='utf8'))
        if metadata['sha256'].lower()!=digest:raise ValueError('Body extraction metadata differs')
        cls=metadata['metadata']['Reference']['Hash32']
        if cls==0x80809B06:
            _,schema=component_body(data)
            if schema in (0x80808B5F,0x808081DE):
                if schema in roles:raise ValueError('Body rig role ambiguous')
                roles[schema]=path.stem
        receipt.append(dict(hash=path.stem,status='extracted',sha256=digest,bytes=len(data),
            source_version='245048.26.10.05.2202.v500_live.main',**{'class':f'{cls:08X}'}))
    receipt_path=output/'current_extraction_receipt.json';receipt_path.write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8')
    current=decoder.CurrentPoseDecoder(source,roles[0x80808B5F],roles[0x808081DE],receipt_path)
    tags=sorted({c['clip'] for r in discovery['actions'] for v in r['variants'] for c in (v.get('choices') or [])})
    report=dict(schema=1,inventory_hash=discovery['inventory_hash'],whole_clip_decoded=False,weapon_installation_allowed=False,
        source_discovery_sha256=hashlib.sha256(discovery_path.read_bytes()).hexdigest(),provenance=current.provenance,
        clips=[],primary_verified=0,selection_verified=0,selected_clips=len(tags))
    for tag in tags:
        row=dict(tag=tag,whole_clip_decoded=False);report['clips'].append(row)
        try:
            raw=current.read_raw(tag);row['selection']=selection.select(raw,current.rig,current.native,current.selection_vm)
            report['selection_verified']+=1
            _,header=current.inspect(tag)
            times=sorted(set([0.,min(.5,header['frames']-1.),header['frames']-1.]))
            _,proof=current.sample(tag,times,include_auxiliary_source_rows=selection.resource(raw,0x30) is not None)
            row.update(primary_status='verified_current_math',primary_proof=proof);report['primary_verified']+=1
        except (ValueError,NotImplementedError) as error:
            row.update(primary_status='not_admitted',reason=f'{type(error).__name__}: {error}')
    (output/'audit.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print('BODY_AUDIT',report['inventory_hash'],'primary',report['primary_verified'],'selection',report['selection_verified'],'selected',len(tags),flush=True)
    return report


def audit(folder):
    folder=_project_path(Path(folder));identity=int(folder.name);slug=f'weapon_{identity}'
    output=folder/'current_motion_audit';output.mkdir(exist_ok=True)
    source=folder/'source/player_motion/raw'
    # Offline reinspection corrects the obsolete stream-mode classification.
    motion=convert(folder,slug,None,None,'D:/download/Charm_Latest',None,
        decode_clips=False,local_source=True,all_source_actions=True)
    discovery=json.loads((folder/'converted/player_motion_discovery.json').read_text(encoding='utf8'))
    resources=discovery['resources'];receipt=[]
    for tag,digest in discovery['source_sha256'].items():
        path=source/(tag+'.bin');data=path.read_bytes()
        metadata=json.loads(path.with_suffix('.json').read_text(encoding='utf8'))
        if hashlib.sha256(data).hexdigest()!=digest or metadata['sha256'].lower()!=digest:
            raise ValueError('Current motion source bytes changed: '+tag)
        receipt.append(dict(hash=tag,status='extracted',sha256=digest,bytes=len(data),
            source_version='245048.26.10.05.2202.v500_live.main',
            **{'class':f"{metadata['metadata']['Reference']['Hash32']:08X}"}))
    receipt_path=output/'current_extraction_receipt.json'
    receipt_path.write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8')
    current=decoder.CurrentPoseDecoder(source,resources['control']['tag'],resources['skeleton']['tag'],receipt_path)
    report=dict(schema=1,inventory_hash=identity,whole_clip_decoded=False,weapon_installation_allowed=False,
        source_discovery_sha256=hashlib.sha256((folder/'converted/player_motion_discovery.json').read_bytes()).hexdigest(),
        provenance=current.provenance,clips=[],primary_verified=0,selection_verified=0)
    selectors=json.loads((folder/'converted/native'/(slug+'_player_selectors.json')).read_text(encoding='utf8'))
    selected=sorted({c['clip'] for a in selectors['evaluations'] for v in a['variants'] for c in (v.get('choices') or [])})
    for tag in selected:
        row=dict(tag=tag,whole_clip_decoded=False);report['clips'].append(row)
        try:
            raw=current.read_raw(tag)
            row['selection']=selection.select(raw,current.rig,current.native,current.selection_vm)
            report['selection_verified']+=1
            _,header=current.inspect(tag)
            times=sorted(set([0.,min(.5,header['frames']-1.),header['frames']-1.]))
            has_aux=selection.resource(raw,0x30) is not None
            arrays,proof=current.sample(tag,times,include_auxiliary_source_rows=has_aux)
            row.update(primary_status='verified_current_math',primary_proof=proof)
            report['primary_verified']+=1
        except (ValueError,NotImplementedError) as error:
            row.update(primary_status='not_admitted',reason=f'{type(error).__name__}: {error}')
    report['selected_clips']=len(selected)
    (output/'audit.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print('AUDIT',identity,'selection',report['selection_verified'],'primary',report['primary_verified'],'selected',len(selected),'complete=0',flush=True)
    return report


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('folders',type=Path,nargs='+')
    parser.add_argument('--body',action='store_true');args=parser.parse_args()
    for folder in args.folders:(audit_body if args.body else audit)(folder)
