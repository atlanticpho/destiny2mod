"""Stage the requested collection for actual registration and runtime consumers.

The user explicitly deferred outstanding material/interaction bugs. Keep those
in the delivery report; do not reinterpret a staged pose as native interaction.
"""
import argparse,json,shutil,sys,hashlib
from pathlib import Path
REPO=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(REPO/'tools'),str(REPO/'tools/weapon_pipeline')]
import numpy as np
from scipy.spatial.transform import Rotation
from source_motion import read,write
from artifact_store import ArtifactStore
from collection_atlas import apply_atlas
from collection_surfaces import ghost_surfaces,light_map

def run(root,index):
    target=root/'batch-install/resources';assets=target/'assets/destiny2mod'
    store=ArtifactStore();store.depend_on([index.parent,root/'emotes',root/'collectibles',root/'batch-install'])
    catalogue=[];issues=[];copies=[];actions=read(REPO/'src/main/resources/assets/destiny2mod/mobility/emote_actions.json')
    selections=read(REPO/'src/main/resources/assets/destiny2mod/native_skills/character_scene/selection_entries.json')
    existing={r['inventory_hash']:r['mc_emote_action'] for r in selections['entries'].values() if 'mc_emote_action' in r}
    next_action=max(a['id'] for a in actions['actions'])+1
    def copy(source,dest):
        dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(source,dest);copies.append(str(dest))
    def texture(path):
        digest=hashlib.sha256(path.read_bytes()).hexdigest();dest=assets/'textures/collections'/f'{digest}.png'
        if not dest.exists():copy(path,dest)
        return f'destiny2mod:textures/collections/{digest}.png'
    for entry in read(index)['entries']:
        request=entry['request'];requested=request['英文名'];action=-1
        if entry['variants'][0]['texts']['type']['en'].endswith('Emote'):
            action=existing.get(entry['variants'][0]['inventory_hash'],-1)
            if action<0:
                action=next_action;next_action+=1
                v=entry['variants'][0];ident=v['inventory_hash'];clips=v['action_originals'];tag=clips[0]['tag'].lower()
                converted=root/'emotes'/str(ident)/'current_complete_body/runtime_v3'
                if read(converted/'decode_report.json')['failures']:raise ValueError('Failed emote decode '+str(ident))
                name=f'collection_{ident}_{tag}'
                copy(converted/'guardian_animations/swords'/f'{tag}.json',assets/'guardian_animations/emotes'/f'{name}.json')
                actions['actions'].append(dict(id=action,requestable=True,enter=name))
                issues.append(dict(inventory_hash=ident,kind='emote',remaining='Props, native loop/interaction dispatch and partner synchronization deferred; installed authored body clip plays once through the existing MC emote service',clips=[c['tag'] for c in clips]))
        for v in entry['variants']:
            ident=v['inventory_hash'];slug=f'collectible_{ident}'
            kind={'Vehicle':'sparrow','Ship':'ship','Ghost Shell':'ghost','Emote':'emote','Multiplayer Emote':'emote'}[v['texts']['type']['en']]
            icon=next(x for x in v['icon_layers'] if x['binding']['role']=='IconPrimaryContainer')['PNG']
            iconid=texture(Path(icon))
            row=dict(id=slug,inventoryHash=ident,kind=kind,name=v['texts']['name'].get('zh-chs',v['texts']['name']['en']),englishName=v['texts']['name']['en'],icon=iconid,model='',action=action)
            write(assets/'models/item'/f'{slug}.json',dict(parent='minecraft:item/generated',textures=dict(layer0=iconid.replace(':textures/',':')[:-4])))
            if kind!='emote':
                source=root/'collectibles'/str(ident)/'source';catalog=read(source/'catalog.json')['items'][0]
                skeleton=read(source/'skeleton.json');inverse=[]
                for b in skeleton:
                    matrix=np.eye(4);matrix[:3,:3]=Rotation.from_quat(b['rotation']).as_matrix()*b['scale'];matrix[:3,3]=b['position'];inverse.append(np.linalg.inv(matrix))
                parts=[];deferred=[];keys=[]
                for entity in catalog['entities']:
                    model=read(source/'models'/f'{entity}.json')
                    for p in model:
                        if not p['triangles']:continue
                        image=source/'textures'/f'{entity}_albedo.png'
                        if p['render_stage']!='GenerateGbuffer' or not image.exists():
                            deferred.append(dict(entity=entity,part=p['index'],material=p['material'],stage=p['render_stage'],reason='Source material program retained in export; this batch installs base mesh consumer. Separate material pass pending.'));continue
                        lookup={int(n):i for i,n in enumerate(p['vertex_indices'])};vertices=[]
                        for xyz,normal,uv,weights in zip(p['positions'],p['normals'],p['uv'],p['weights']):
                            if kind=='ghost':
                                ids=[int(i) for i,w in zip(weights['indices'],weights['values']) if w]
                                if len(set(ids))!=1:raise ValueError('Ghost requires explicit weighted skin consumer')
                                bone=ids[0];local=inverse[bone]@np.r_[xyz,1];n=inverse[bone][:3,:3]@normal;n/=np.linalg.norm(n)
                                vertex=[*local[:3],*n,uv[0],1-uv[1],bone]
                            else:vertex=[xyz[1],xyz[2],xyz[0],normal[1],normal[2],normal[0],uv[0],1-uv[1],-1]
                            if not np.isfinite(vertex).all():raise ValueError('Nonfinite native primary geometry')
                            vertices.append(vertex)
                        keys.append(entity+'_'+str(p['index']))
                        parts.append(dict(texture=texture(image),vertices=vertices,triangles=[[lookup[int(i)] for i in t] for t in p['triangles']]))
                if not parts:raise ValueError('No native base geometry '+slug)
                atlas=apply_atlas(source.parent/'converted',slug,parts,keys,texture) if kind!='ghost' else None
                if kind=='ghost':
                    ghost_surfaces(source,parts,REPO/'src/main/resources/assets/destiny2mod')
                    deferred=[d for d in deferred if d['material'] not in ('80CF64DE','80CF64DF')]
                elif atlas:
                    emission=light_map(source.parent/'converted',slug,texture)
                    if emission:
                        for part in parts:part['emission']=emission
                points=np.array([v[:3] for p in parts for v in p['vertices']]);extent=float(np.max(np.ptp(points,axis=0)))
                row['model']=f'destiny2mod:collections/models/{slug}.json'
                write(assets/'collections/models'/f'{slug}.json',dict(parts=parts,extent=extent,kind=kind))
                issues.append(dict(inventory_hash=ident,kind=kind,colour_atlas=atlas,remaining=('Baked base colour; PBR, separate forward and decals pending.' if atlas else 'Native base albedo; PlayerGear dye/PBR and separate forward/decals pending.'),deferred_surfaces=deferred))
            catalogue.append(row)
    write(assets/'collections/catalogue.json',catalogue)
    write(assets/'mobility/emote_actions.json',actions)
    write(root/'batch-install/collection-package.json',dict(entries=len(catalogue),counts={k:sum(r['kind']==k for r in catalogue) for k in ('sparrow','ship','ghost','emote')},issues=issues,resources=str(target),runtime_installed=False))
    print('COLLECTION_STAGED',len(catalogue),flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('index',type=Path);a=p.parse_args();run(a.root,a.index)
