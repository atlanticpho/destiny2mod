"""Decode exported emote clips through the current complete Guardian actor.

Current packages are authenticated separately from retained decoder inputs.
This creates staged poses and event evidence; prop/interaction dispatch and
runtime publication remain separate consumers.
"""
import argparse,hashlib,importlib.util,json,subprocess,sys,traceback
from pathlib import Path
REPO=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(REPO/'tools'),str(REPO/'tools/weapon_pipeline')]
from artifact_store import ArtifactStore
from source_motion import read,write
from source_byte_equivalence import build,identity

def run(a):
    store=ArtifactStore();store.depend_on([a.index.parent,a.reader,a.image,a.bootstrap])
    if a.output.exists():raise ValueError('Preserve the existing emote conversion')
    token=store.reserve('research-collection-emotes',[a.output]);a.output.mkdir(parents=True)
    write(a.output/'reservation.json',dict(token=token,state='preparing',runtime_installed=False))
    entries=[v for row in read(a.index)['entries'] for v in row['variants'] if v.get('action_originals')]
    clips={clip['tag']:clip for entry in entries for clip in entry['action_originals']}
    tags=sorted(set(clips)|{'80C3AC72','80C3ABDE'})
    request=a.output/'requested-tags.txt';request.write_text('\n'.join(tags)+'\n')
    source=a.output/'source'
    with (a.output/'source.log').open('w',encoding='utf8') as log:
        subprocess.run([a.powershell,'-NoProfile','-File',str(REPO/'tools/weapon_pipeline/charm_bridge.ps1'),
            '-Action','tags','-TagList',str(request),'-OutputDirectory',str(source),
            '-GameDirectory',str(a.game),'-CharmDirectory',str(a.charm)],cwd=REPO,stdout=log,stderr=subprocess.STDOUT,check=True)
    current=read(source/'extra_tags.json');lock=read(a.index.parent/'resource-version.json')
    if len(current)!=len(tags) or any(r['status']!='extracted' or r['source_version']!=lock['version']
        or r['source_executable_sha256']!=lock['exe_sha256'] for r in current):raise ValueError('Current package provenance differs')
    for row in current:
        if row['hash'] in clips and row['sha256'].lower()!=clips[row['hash']]['sha256'].lower():
            raise ValueError('Exported emote differs from current source '+row['hash'])
    spec=importlib.util.spec_from_file_location('retained_emote_reader',a.reader)
    module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module);reader=module.Reader()
    witnesses=[]
    for row in current:
        data,record=reader.read_payload(row['hash']);record['bytes']=len(data)
        if identity(record)!=identity(row) or record['source_version']!='245048.26.10.05.2202.v500_live.main':
            raise ValueError('Retained emote input differs: '+row['hash'])
        witnesses.append(record)
    witness=a.output/'retained-input-witnesses.json';write(witness,witnesses)
    write(a.output/'reader-evidence.json',dict(path=str(a.reader),sha256=hashlib.sha256(a.reader.read_bytes()).hexdigest(),
        source_lock=str(module.LOCK),source_lock_sha256=hashlib.sha256(module.LOCK.read_bytes()).hexdigest(),old_pose_samples_consumed=False))
    from current_pose_decoder import CurrentPoseDecoder
    from current_body_motion import convert
    results=[]
    for entry in entries:
        ident=entry['inventory_hash'];root=a.output/str(ident)
        selected={r['tag'] for r in entry['action_originals']}|{'80C3AC72','80C3ABDE'}
        rows=[r for r in current if r['hash'] in selected]
        audit=root/'current_body_motion_audit';audit.mkdir(parents=True)
        raw=root/'source/body_motion/raw'
        for tag in sorted(selected):store.shared_copy(source/'raw'/(tag+'.bin'),raw/(tag+'.bin'))
        receipt=audit/'current_extraction_receipt.json';write(receipt,rows)
        proof=audit/'source-byte-equivalence.json';write(proof,build(rows,[witness],'245048.26.10.05.2202.v500_live.main'))
        write(root/'converted/body_motion_discovery.json',dict(scope='Exported clip set for the MC emote actor; native interaction selection not inferred',
            actions=[dict(variants=[dict(choices=[dict(clip=tag) for tag in sorted(selected-{'80C3AC72','80C3ABDE'})])])]))
        result=dict(inventory_hash=ident,name=entry['texts']['name'],clips=entry['action_originals'],
            body_decoded=False,props_integrated=False,interaction_dispatch_integrated=False,runtime_installed=False)
        try:
            decoder=CurrentPoseDecoder(raw,'80C3AC72','80C3ABDE',receipt,image=a.image,frozen_bootstrap=a.bootstrap,source_equivalence=proof)
            report=convert(root,decoder=decoder)
            result.update(body_decoded=not report['failures'],report=str(root/'current_complete_body/runtime_v3/decode_report.json'))
        except Exception as error:result['error']=str(error);traceback.print_exc()
        results.append(result);write(a.output/'emote-conversion-index.json',results)
        print('EMOTE',ident,result['body_decoded'],flush=True)
    store.pin(token)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for key in ('index','output','reader','image','bootstrap','game','charm'):p.add_argument('--'+key,type=Path,required=True)
    p.add_argument('--powershell',default='pwsh');run(p.parse_args())
