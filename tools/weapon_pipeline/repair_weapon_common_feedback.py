"""Restore owned HUD/sprint bindings without replacing unrelated weapon assets.

Uses retained current extraction receipts and typed source ownership. Outputs and
before snapshots belong in an ArtifactStore-reserved external research folder.
No client launch, test invocation, or package build is part of this tool.
"""
import argparse, copy, functools, hashlib, json, sqlite3, struct, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/destiny_skill_assets/latest'),
               'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from source_motion import read, write, sha
from reticle_pack import read_pack_json
PACK = ROOT/'src/main/resources/assets/destiny2_gunpack'
SOURCES = Path('E:/A1/weapons')

class SourceIndex:
    def __init__(self, recovered=None):
        self.raw = {}; self.png = {}
        for root in [SOURCES]+([Path(recovered)] if recovered else []):
            for path in root.rglob('*.bin'):
                if path.parent.name=='raw' and path.with_suffix('.json').exists():
                    self.raw.setdefault(path.stem.upper(), []).append(path)
            for path in root.rglob('*.png'):
                if len(path.stem)==8:
                    self.png.setdefault(path.stem.upper(), []).append(path)

    def copy_raw(self, tag, destination, preferred=None):
        destination = Path(destination)/'raw'/f'{tag}.bin'
        if destination.exists(): return destination
        candidates = self.raw.get(tag, [])
        if preferred:
            own = Path(preferred)/'raw'/f'{tag}.bin'
            if own.exists(): candidates = [own]
        if not candidates: return None
        # Never join different same-address package versions by filename alone.
        hashes = {read(p.with_suffix('.json'))['sha256'].lower() for p in candidates}
        if len(hashes)!=1: raise ValueError('Conflicting source versions for '+tag)
        original=candidates[0];payload=original.read_bytes()
        if sha(payload) not in hashes: raise ValueError('Changed retained source '+tag)
        destination.parent.mkdir(parents=True,exist_ok=True)
        destination.write_bytes(payload)
        destination.with_suffix('.json').write_bytes(original.with_suffix('.json').read_bytes())
        return destination

def roots():
    result=[]
    for root in sorted((SOURCES/'renegades_20261018').iterdir()):
        if root.name.isdecimal() and (root/'source/catalog.json').exists() \
                and (PACK/'display/guns'/f'weapon_{root.name}_display.json').exists():
            result.append(root)
    # Existing weapons with absent hip programs need their own owned source too.
    have={p.name for p in result}
    for display in sorted((PACK/'display/guns').glob('weapon_*_display.json')):
        ident=display.stem.removeprefix('weapon_').removesuffix('_display')
        if ident in have or 'hip' in read_pack_json(display).get('crosshairs',{}):continue
        choices=[p.parent.parent for p in (SOURCES/'workbench'/ident/'runs').glob('*/source/catalog.json')]
        if choices: result.append(sorted(choices,key=lambda p:p.stat().st_mtime,reverse=True)[0])
    return result

def snapshot(path, output):
    relative=path.relative_to(ROOT/'src/main/resources')
    before=output/'before'/relative
    if not before.exists():
        before.parent.mkdir(parents=True,exist_ok=True);before.write_bytes(path.read_bytes())
    return sha(path.read_bytes())

def hud(output):
    import hud_program_links as links
    from hud_mc_reticles import compile_states
    from shared_sprint_source import load as sprint_source
    from shared_textures import import_texture,install_references
    from workspace_paths import resolve_project_path
    index=SourceIndex(output);original=links.checked_raw;selected_source=None
    def checked(source,tag,expected):
        index.copy_raw(tag,source,selected_source)
        return original(source,tag,expected)
    links.checked_raw=checked
    shared=output/'shared';rows=[];reports=[]
    shared_sprint=sprint_source(SOURCES/'workbench/_shared')
    for root in roots():
        ident=str(read(root/'api_inventory.json')['hash']);display=PACK/'display/guns'/f'weapon_{ident}_display.json'
        if not display.exists():continue
        if read(root/'api_inventory.json').get('type')==18:continue
        selected_source=root/'source';source=output/'hud'/ident
        items=read(selected_source/'catalog.json')['items']
        for item in items:
            for tag in item.get('resources',item.get('components',[])):
                index.copy_raw(tag,source,selected_source)
        report=links.export_reports(source,items)[0]
        for program in report['graphics_programs']:
            for layer in program.get('layers',[]):
                for texture in layer.get('textures',[]):
                    candidates=index.png.get(texture['tag'],[])
                    if candidates:
                        texture['shared']=import_texture(candidates[0],shared)
        reports.append((root,ident,display,source,report))
    contract={}
    for field in ('hud_state','hud_state_ironsights'):
        witnesses=[p for _,_,_,_,report in reports for p in report['program_overrides']
                   if p['scope']=='weapon_definition' and p['field']==field and p.get('program')]
        signatures={json.dumps([p['settings']['properties'],p['settings']['program_guard']]) for p in witnesses}
        if len(signatures)==1:
            properties,guard=json.loads(next(iter(signatures)))
            contract[field]=dict(properties=properties,program_guard=guard,
                witnesses=[{k:p[k] for k in ('component','source_sha256','declared_member','target','wrapper_sha256')} for p in witnesses])
    write(output/'hud_state_signature_contract.json',contract)
    for root,ident,display,source,report in reports:
        report['source_state_signature_contract']=contract
        states,refs,details=compile_states(report,shared_sprint)
        value=read_pack_json(display);hip=states.get('hip')
        row=dict(inventory=ident,source=str(root),status='unresolved',states=details,
                 required_tags=report['required_tags'])
        if hip and details['hip'].get('omitted'):
            row['status']='unsupported_owned_hip_primitives'
            hip=None
        if hip:
            previous=value.get('crosshairs',{}).get('hip')
            row['before_sha256']=snapshot(display,output)
            value.setdefault('crosshairs',{})['hip']=hip
            if 'sprint' in states:value['crosshairs']['sprint']=states['sprint']
            install_references(refs,shared,ROOT/'src/main/resources')
            write(display,value);row.update(status='owned_hip_bound',after_sha256=sha(display.read_bytes()),
                 program=hip['source_program']['source_tag'],previous_style=previous)
        write(source/'hud_program_links.json',report);rows.append(row)
        write(output/'hud_receipt.json',dict(weapons=rows,client_tested=False,
              bloom_accumulator='MC input producer remains separate from native program geometry'))
        print('HUD',ident,row['status'],row.get('program'),flush=True)

def sprint(output, image):
    import numpy as np
    import current_weapon_motion as current
    from current_pose_decoder import CurrentPoseDecoder
    from complete_mountaintop_motion import rebase_controls
    from source_player_layers import owned_layer_reference
    from source_layer_selection import select_sprint_node
    from decode_action_selectors import decode_layer_links,fnv
    from inspect_clips import array,inspect
    from export_animations import local_channels,runtime_number
    from workspace_paths import resolve_project_path
    current.CurrentPoseDecoder=functools.partial(CurrentPoseDecoder,image=image,
                        frozen_bootstrap=image.parent/'probe.json')
    index=SourceIndex(output);db=sqlite3.connect((resolve_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/package_index.sqlite3')).as_uri()+'?mode=ro',uri=True)
    rows=[r for r in read(output/'sprint_receipt.json')['weapons'] if r.get('source_frames')] if (output/'sprint_receipt.json').exists() else []
    for root in roots():
        if root.parent.name!='renegades_20261018' or read(root/'api_inventory.json').get('type')==18:continue
        ident=root.name;slug='weapon_'+ident;dest=output/'sprint'/ident
        if any(r['inventory']==ident and r.get('source_frames') for r in rows):continue
        reference=owned_layer_reference(root/'source/player_motion')
        table_path=index.copy_raw(reference['target'],dest,root/'source/player_layers')
        if table_path is None:
            rows.append(dict(inventory=ident,status='missing_owned_sprint_layer_source',layer_owner=reference))
            write(output/'sprint_receipt.json',dict(weapons=rows,client_tested=False))
            print('SPRINT',ident,'MISSING',reference['target'],flush=True)
            continue
        data=table_path.read_bytes();hashes={}
        for offset in array(data,8,32):
            for group in array(data,offset,16):
                for node in array(data,group,80):
                    h=f'{struct.unpack_from("<Q",data,node+72)[0]:016X}'
                    values=set(db.execute('select hash32,class from hash64 where hash64=?',(h,)))
                    if len(values)!=1:raise ValueError('Ambiguous layer hash '+h)
                    tag,cls=next(iter(values))
                    if cls!=0x80808BE0:raise ValueError('Nonclip layer reference '+h)
                    hashes[h]=f'{tag:08X}'
        layers=decode_layer_links(data,hashes,{fnv('sprint'):['sprint']})
        selectors=read(root/'converted/native'/f'{slug}_player_selectors.json')
        node,selection=select_sprint_node(data,layers,selectors);tag=node['clip']
        rawpath=index.copy_raw(tag,dest,root/'source/player_layers')
        if rawpath is None:raise ValueError('Missing dynamic sprint clip '+tag)
        raw=rawpath.read_bytes();header=inspect(raw,tag)
        motion=current.CurrentWeaponMotion(root)
        runtime_path=PACK/'native'/f'{slug}_runtime.json';runtime=read(runtime_path)
        hold_tag=runtime['motion_overrides']['sprint_loop'].split('.')[-1].upper()
        hold_raw=motion.decoder.read_raw(hold_tag)
        hold,_=motion.vm.sample(hold_raw,motion.decoder.rig,0)
        source_base=hold if raw[0x181] else None
        initial,_=motion.vm.sample(raw,motion.decoder.rig,0,initial=source_base)
        prefix=motion.weapon_root+1;poses=[]
        for frame in range(header['frames']):
            sampled,_=motion.vm.sample(raw,motion.decoder.rig,float(frame),initial=source_base)
            controls=hold.copy();controls[:prefix]=rebase_controls(sampled[:prefix],initial[:prefix],hold[:prefix])
            before,_=motion.decoder.vm.solve(controls)
            targets={}
            for request in motion.vm.build(raw,float(frame)):
                parent,space,flags,key=struct.unpack_from('<hBBI',request,16)
                if (space,key) not in motion.targets:raise ValueError('Unbound original sprint IK socket')
                local,bone=motion.targets[(space,key)]
                targets[(space,key)]=(motion.vm.compose_target(before[bone],local),-1)
            pose,_=motion.vm.solve(raw,float(frame),before,targets)
            poses.append(pose)
        poses=np.asarray(poses);np.savez_compressed(dest/'complete_poses.npz',object_poses=poses)
        rig=read(root/'converted/current_runtime/rig.json')
        channels,error,_=local_channels(poses,motion.bones,rig,rig['source_roles']['camera'])
        if error>1e-5:raise ValueError('Sprint coordinate conversion mismatch')
        bones={bone:{kind:{f'{i/30:.7f}':[runtime_number(v) for v in sample]
                  for i,sample in enumerate(samples)} for kind,samples in kinds.items()}
                  for bone,kinds in channels.items()}
        animation_path=PACK/'animations'/f'{slug}.animation.json';animation=read(animation_path)
        clip='native.sprint_layer_'+tag.lower()
        animation['animations'][clip]=dict(loop=True,animation_length=(header['frames']-1)/30,bones=bones)
        animation['animations']['run']=copy.deepcopy(animation['animations'][clip])
        row=dict(inventory=ident,layer_owner=reference,layer_table_sha256=sha(data),selected_node=node,
                 selection=selection,source_sha256=sha(raw),hold=hold_tag,hold_sha256=sha(hold_raw),
                 common_controls=prefix,source_frames=header['frames'],client_verified=False,
                 adapter='owned sprint hold * inverse(layer first controls) * original dynamic layer before native FK/IK')
        row['animation_before_sha256']=snapshot(animation_path,output)
        row['runtime_before_sha256']=snapshot(runtime_path,output)
        runtime['motion_overrides']['sprint_loop']=clip
        runtime['required_clips']=sorted(set(runtime['required_clips'])|{clip})
        runtime['current_sprint_composition']=row
        write(animation_path,animation);write(runtime_path,runtime)
        row['animation_after_sha256']=sha(animation_path.read_bytes());rows.append(row)
        write(output/'sprint_receipt.json',dict(weapons=rows,client_tested=False))
        print('SPRINT',ident,hold_tag,'+',tag,header['frames'],flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('mode',choices=['hud','sprint'])
    p.add_argument('--output',required=True,type=Path);p.add_argument('--image',type=Path)
    a=p.parse_args()
    if a.mode=='hud':hud(a.output)
    else:sprint(a.output,a.image)
