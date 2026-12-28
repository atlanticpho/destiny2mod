"""Bind verified current-package resources to an identical retained offline backend input set."""
import argparse,hashlib,json,sys
from pathlib import Path

REPO=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(REPO/'tools'))
from source_byte_equivalence import build,validate,identity
from source_motion import read,write


def prepare(root,current_records,receipts,image,bootstrap,source_lock=None,retained_reader=None):
    root=Path(root);raw=root/'source/player_motion/raw'
    discovery=read(root/'converted/player_motion_discovery.json')
    tags={discovery['resources'][kind]['tag'] for kind in ('control','skeleton')}
    from source_action_contract import qualify_source_reload,runtime_aliases
    from source_gameplay import inspect
    from decode_action_selectors import fnv
    selectors=qualify_source_reload(read(root/'converted/native'/f'weapon_{root.name}_player_selectors.json'),inspect(root,read(root/'api_inventory.json')))
    actions={fnv(name) for name in set(runtime_aliases(selectors).values())|{'idle','sprint_loop','iron_sight_fire'}}
    tags.update(c['clip'] for a in selectors['evaluations'] if a['action_hash'] in actions
                for variant in a['variants'] for c in variant.get('choices') or [])
    # Current source identity comes from the authenticated export records,
    # never from a caller-supplied version string or a guessed package date.
    records={}
    def visit(value):
        if isinstance(value,list):
            for child in value:visit(child)
        elif isinstance(value,dict):
            if value.get('current_package_verified') is True and all(k in value for k in ('tag','sha256','bytes','current_version','metadata')):
                key=value['tag'].upper()
                if key in records and records[key]['sha256']!=value['sha256']:raise ValueError('Conflicting authenticated resource '+key)
                records[key]=value
            for child in value.values():
                if isinstance(child,(dict,list)):visit(child)
    for path in current_records:visit(read(path))
    lock=read(source_lock) if source_lock else None
    rows=[]
    for tag in sorted(tags):
        source=records.get(tag)
        if source is None and lock is not None:
            meta=read(raw/(tag+'.json'))
            if (meta.get('source_reader')=='current_charm_package_read'
                    and meta.get('source_version')==lock['version']
                    and meta.get('source_executable_sha256')==lock['exe_sha256']):
                source=dict(tag=tag,sha256=meta['sha256'],bytes=meta['metadata']['Size'],
                            current_version=meta['source_version'],metadata=meta['metadata'])
        if source is None:raise ValueError('Missing current-package provenance '+tag)
        payload=(raw/(tag+'.bin')).read_bytes();digest=hashlib.sha256(payload).hexdigest()
        if source['sha256'].lower()!=digest or source['bytes']!=len(payload):raise ValueError('Current package bytes differ '+tag)
        rows.append(dict(hash=tag,status='extracted',sha256=digest,bytes=len(payload),source_version=source['current_version'],
                         **{'class':f"{source['metadata']['Reference']['Hash32']:08X}"}))
    version='245048.26.10.05.2202.v500_live.main'
    receipts=list(receipts)
    output=root/'current_motion_audit';output.mkdir(exist_ok=True)
    if retained_reader:
        # Recover additional witnesses from the original locked package index,
        # authenticated blocks and headers. Never infer age from a file path or
        # reuse a retired pose conversion as the evidence for current inputs.
        import importlib.util
        witnessed=set()
        for path in receipts:
            for row in read(path):
                if row.get('status')=='extracted' and row.get('source_version')==version:witnessed.add(identity(row))
        missing=[row for row in rows if identity(row) not in witnessed]
        if missing:
            spec=importlib.util.spec_from_file_location('retained_authenticated_package_reader',retained_reader)
            module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module)
            reader=module.Reader();recovered=[]
            for row in missing:
                data,record=reader.read_payload(row['hash']);record['bytes']=len(data)
                if record['source_version']!=version or identity(record)!=identity(row):
                    raise ValueError('Authenticated retained input differs from current package: '+row['hash'])
                if hashlib.sha256(data).hexdigest()!=row['sha256']:raise ValueError('Retained payload digest differs')
                recovered.append(record)
            witness=output/'retained-input-witnesses.json';write(witness,recovered);receipts.append(witness)
            write(output/'retained-input-reader.json',dict(reader=str(Path(retained_reader).resolve()),
                reader_sha256=hashlib.sha256(Path(retained_reader).read_bytes()).hexdigest(),
                source_lock=str(module.LOCK),source_lock_sha256=hashlib.sha256(module.LOCK.read_bytes()).hexdigest(),
                raw_files_duplicated=False,old_pose_samples_consumed=False))
    proof=build(rows,receipts,version)
    proof_path=output/'source-byte-equivalence.json';write(proof_path,proof)
    validate(rows,proof_path,version)
    write(output/'current_extraction_receipt.json',rows)
    write(output/'backend_admission.json',dict(image=str(Path(image).resolve()),frozen_bootstrap=str(Path(bootstrap).resolve()),source_equivalence=str(proof_path.resolve())))
    from artifact_store import ArtifactStore
    ArtifactStore().depend_on([image,bootstrap,*receipts,*current_records])
    if retained_reader:ArtifactStore().depend_on([retained_reader])
    print('EQUIVALENT_INPUTS',len(rows),'retained_receipts',len(proof['receipts']),flush=True)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path)
    p.add_argument('--current-records',nargs='+',type=Path,required=True);p.add_argument('--receipts',nargs='+',type=Path,required=True)
    p.add_argument('--image',type=Path,required=True);p.add_argument('--bootstrap',type=Path,required=True)
    p.add_argument('--source-lock',type=Path)
    p.add_argument('--retained-reader',type=Path)
    a=p.parse_args();prepare(a.root,a.current_records,a.receipts,a.image,a.bootstrap,a.source_lock,a.retained_reader)
