"""Extend the owned Praxic body graph with holding, guard and movement clips."""
import argparse,struct,subprocess
from pathlib import Path
from current_pose_decoder import np
from source_motion import read,write,sha
from inspect_clips import array
from decode_action_selectors import decode,decode_registry,select
from source_sword_holding import resolve

PW='C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/powershell/pwsh.EXE'
def run(root):
    root=Path(root);player=root/'source/body_motion';raw=player/'raw'
    discovery=read(root/'converted/body_motion_discovery.json');resources=discovery['resources']
    def bridge(action,tags):
        request=player/(action+'-holding.txt');request.write_text('\n'.join(sorted(set(tags))),encoding='ascii')
        subprocess.run([PW,'-NoProfile','-File',str(Path(__file__).with_name('charm_bridge.ps1')),
            '-Action',action,'-TagList',str(request),'-OutputDirectory',str(player)],check=True)
    # The body component must contain these typed movement-bank references;
    # resolve() verifies ownership and the selected bank leaf independently.
    bridge('tags',['80C2FF9E','80C2FF9D'])
    registry=decode_registry((raw/(resources['registry']+'.bin')).read_bytes(),{})
    write(player/'registry.json',registry)
    bank=(raw/(resources['bank']+'.bin')).read_bytes()
    rows=[dict(row=i,bank_offset=p,name=f'{struct.unpack_from("<I",bank,p+16)[0]:08X}',
        hash64=f'{struct.unpack_from("<Q",bank,p+32)[0]:016X}',pool=struct.unpack_from('<I',bank,p+40)[0])
        for i,p in enumerate(array(bank,88,48))]
    actions={r['action_hash']:r for r in decode((raw/(resources['selector']+'.bin')).read_bytes(),rows,{})}
    context={int(k):v for k,v in discovery['source_context'].items()};context.update({20:'D9E0E1E1',21:'B976E27E'})
    guards=[]
    for key in ('2D75B471','28D3FA45','03CF0DED'):
        chosen=select(actions[key],context,registry)
        if len(chosen.get('choices') or [])!=1:raise ValueError('Guard selector unresolved: '+str(chosen))
        guards.append(dict(action_hash=key,**chosen))
    # Resolve only the selected holding group's dependencies. Walking direction
    # is derived later from actual actor trajectories, never these row indices.
    keys={g['choices'][0]['hash64'] for g in guards}
    movement=(raw/'80C2FF9D.bin').read_bytes()
    # resolve() requests the same original hash64 mapping. Extracting the bank's
    # full referenced clip set is harmless; only the owned leaf is converted.
    for group in array(movement,24,96):
        for offset,stride,hash_offset in ((0,32,16),(32,48,16)):
            for row in array(movement,group+offset,stride):keys.add(f'{struct.unpack_from("<Q",movement,row+hash_offset)[0]:016X}')
        for group_set in array(movement,group+48,72):
            for row in array(movement,group_set+40,56):keys.add(f'{struct.unpack_from("<Q",movement,row+24)[0]:016X}')
    old=read(player/'resolved64.json');write(player/'resolved64-attacks-preserved.json',old)
    bridge('resolve64',keys)
    links={r['hash64']:r for r in old+read(player/'resolved64.json')};write(player/'resolved64.json',list(links.values()))
    for g in guards:g['clip']=links[g['choices'][0]['hash64']]['target']
    holding=resolve(player,context[3]);tags={holding['standing']['clip'],*(g['clip'] for g in guards)}
    tags.update(c['clip'] for s in holding['motion_sets'] for c in s['samples'])
    proof=dict(schema=1,holding=holding,guard=guards,tags=sorted(tags),source_context=context)
    write(root/'converted/current_body_holding.json',proof)
    old_receipt=read(root/'current_body_motion_audit/current_extraction_receipt.json')
    receipt={r['hash']:r for r in old_receipt}
    for tag in sorted(tags):
        path=raw/(tag+'.bin');data=path.read_bytes();meta=read(path.with_suffix('.json'))
        if sha(data)!=meta['sha256'].lower():raise ValueError('Fresh extraction hash mismatch')
        receipt[tag]=dict(hash=tag,status='extracted',sha256=sha(data),bytes=len(data),
            source_version='245048.26.10.05.2202.v500_live.main',**{'class':f"{meta['metadata']['Reference']['Hash32']:08X}"})
    write(root/'current_body_motion_audit/holding_extraction_receipt.json',list(receipt.values()))
    print('PRAXIC_HOLDING',len(tags),flush=True)
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root');a=p.parse_args();run(a.root)
