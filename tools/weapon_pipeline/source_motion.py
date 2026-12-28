"""Convert weapon-owned motion from typed source relationships, independent of weapon IDs.

The player first-person rig is a separate owner. This module never substitutes a
registered player rig or treats weapon-part animation as complete player motion.
"""
import argparse
import gzip
import hashlib
import json
from pathlib import Path
import shutil
import struct
import subprocess
import sys
from inspect_clips import array, inspect
from decode_action_selectors import decode, decode_bank, decode_registry, fnv, KNOWN_WORDS

HERE=Path(__file__).resolve().parent
COMPONENT=0x80809B06
SKELETON=0x808081DE
CONTROL=0x80808B5F
SELECTOR_COMPONENT=0x808025F8

def read(path):return json.loads(Path(path).read_text(encoding='utf-8-sig'))
def write(path,value):
    path=Path(path);path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def sha(data):return hashlib.sha256(data).hexdigest()
def u32(data,offset):return struct.unpack_from('<I',data,offset)[0]

def source_names(hashes,dictionary):
    """Recover labels by hashing the installed source dictionary, keeping collisions."""
    wanted={f'{int(h,16):08X}' for h in hashes};matches={}
    if Path(dictionary).exists():
        with gzip.open(dictionary,'rt',encoding='utf-8') as words:
            for word in words:
                word=word.rstrip('\r\n');key=fnv(word)
                if key in wanted and word not in matches.setdefault(key,[]):matches[key].append(word)
    for word in KNOWN_WORDS:
        key=fnv(word)
        if key in wanted and word not in matches.setdefault(key,[]):matches[key].append(word)
    return matches

def component_body(data):
    if len(data)<32 or struct.unpack_from('<Q',data)[0]!=len(data):raise ValueError('Invalid component size')
    body=24+struct.unpack_from('<q',data,24)[0]
    if body<4 or body+8>len(data):raise ValueError('Component body outside resource')
    return body,u32(data,body-4)


def content_group_inputs(source,item):
    """Read this inventory's typed content-group row, without guessing consumers.

    Latest Tiger S80802CF4 has its group array at +0x318, with S8080B773
    rows of 0x2a8 bytes. These are several distinct tokens, not interchangeable
    inputs to every animation selector.
    """
    if not item.get('content_group'):return dict(status='missing_content_group',tokens={})
    found=[]
    for tag in item['resources']:
        data=(Path(source)/'raw'/f'{tag}.bin').read_bytes();body,schema=component_body(data)
        if schema!=0x80802cf4:continue
        rows=array(data,body+0x318,0x2a8)
        if rows and u32(data,rows[0]-8)!=0x8080b773:raise ValueError('Unknown content-group row schema')
        for offset in rows:
            if u32(data,offset+0x10)!=int(item['content_group'],16):continue
            found.append(dict(component=tag,schema='80802CF4',row_schema='8080B773',row_offset=offset,
                content_group=item['content_group'],source_sha256=sha(data),
                tokens={f'{k:02X}':dict(hash=f'{u32(data,offset+k):08X}',offset=offset+k)
                        for k in (0x14,0x18,0x30,0x150)}))
    if len(found)!=1:return dict(status='ambiguous' if found else 'no_matching_row',candidates=found,tokens={})
    return dict(status='decoded',**found[0],consumer_mapping_verified=False)

def discover(source):
    """Root ownership comes from the inventory pattern component list, not scans."""
    source=Path(source);items=read(source/'catalog.json')['items']
    if len(items)!=1:raise ValueError('Select one inventory resource before conversion')
    item=items[0];found={};edges=[];unknown=[];fingerprints={}
    for tag in item['resources']:
        p=source/'raw'/f'{tag}.bin';data=p.read_bytes();meta=read(p.with_suffix('.json'))
        if meta['metadata']['Reference']['Hash32']!=COMPONENT:continue
        body,schema=component_body(data);fingerprints[tag]=sha(data)
        role={SKELETON:'skeleton',CONTROL:'control',SELECTOR_COMPONENT:'actions'}.get(schema)
        if role:
            if role in found:raise ValueError('Multiple owned '+role+' components; explicit source relationship required')
            found[role]=dict(tag=tag,body_offset=body,schema=f'{schema:08X}')
            edges.append(dict(source=item['pattern'],target=tag,field='components',schema='80809AD8'))
        else:unknown.append(dict(tag=tag,schema=f'{schema:08X}'))
    missing={'skeleton','control','actions'}-found.keys()
    if missing:raise ValueError('Missing source components: '+', '.join(sorted(missing)))
    if found['skeleton']['tag']!=item['skeleton']:raise ValueError('Catalog and owned skeleton disagree')
    # Latest 808025F8 / 80802613 fields: bank, registry, selector. Validate
    # destination tag classes after extraction; no plausible-byte search.
    action=found['actions'];data=(source/'raw'/f"{action['tag']}.bin").read_bytes();at=action['body_offset']
    if u32(data,at+4)!=0x80802613:raise ValueError('Unsupported selector component layout')
    for role,offset,expected in [('bank',0xa8,'8080289F'),('registry',0xac,'80808AB6'),('selector',0xb4,'80802612')]:
        tag=f'{u32(data,at+offset):08X}'
        if tag in ('00000000','FFFFFFFF'):raise ValueError('Absent owned '+role+' reference')
        found[role]=dict(tag=tag,expected_schema=expected)
        edges.append(dict(source=action['tag'],target=tag,field=role,offset=at+offset,schema='808025F8'))
    return dict(schema=1,inventory_hash=item['inventory_hash'],pattern=item['pattern'],
        content_group_inputs=content_group_inputs(source,item),
        ownership='inventory pattern -> typed component -> bank row -> clip',resources=found,
        source_sha256=fingerprints,edges=edges,other_components=unknown,
        identity_allowlist_used=False,weapon_type_filter_used=False)

def validate_destination(folder,resource):
    tag=resource['tag'];path=Path(folder)/'raw'/f'{tag}.bin';data=path.read_bytes()
    meta=read(path.with_suffix('.json'));actual=f"{meta['metadata']['Reference']['Hash32']:08X}"
    if actual!=resource['expected_schema']:raise ValueError(f'{tag}: expected {resource["expected_schema"]}, got {actual}')
    if struct.unpack_from('<Q',data)[0]!=len(data):raise ValueError('Invalid resource size '+tag)
    return data

def skeleton_rows(data):
    at,schema=component_body(data)
    if schema!=SKELETON:raise ValueError('Not a source skeleton')
    hierarchy=array(data,at+0x90,16);bind=array(data,at+0xa0,32)
    if not hierarchy or len(hierarchy)!=len(bind):raise ValueError('Skeleton hierarchy/bind size mismatch')
    rows=[]
    for i,(h,t) in enumerate(zip(hierarchy,bind)):
        name,parent=struct.unpack_from('<Ii',data,h);pose=struct.unpack_from('<8f',data,t)
        if parent>=i or parent< -1:raise ValueError('Unsupported skeleton hierarchy order')
        rows.append(dict(index=i,hash=f'{name:08X}',parent=parent,rotation=list(pose[:4]),position=list(pose[4:7]),scale=pose[7]))
    if len({b['hash'] for b in rows})!=len(rows):raise ValueError('Ambiguous bone identities')
    return rows

def validate_binding(rows,model_rows):
    """Map semantic source hashes; indices and bind coordinates may differ."""
    key=lambda b:int(b['hash'],16)
    lookup={key(b):b for b in rows}
    if len(lookup)!=len(rows) or len({key(b) for b in model_rows})!=len(model_rows):
        raise ValueError('Ambiguous bone identity')
    model_by_index={b['index']:b for b in model_rows};source_by_index={b['index']:b for b in rows}
    result={}
    for bone in model_rows:
        match=lookup.get(key(bone))
        if not match:raise ValueError('Model bone absent from owned skeleton: '+bone['hash'])
        parent=lambda b,index:None if b['parent']==-1 else key(index[b['parent']])
        if parent(bone,model_by_index)!=parent(match,source_by_index):raise ValueError('Source/model bone ancestry differs')
        result[str(bone['index'])]=match['index']
    return result

def convert(root,slug,oracle,game,charm,powershell,allow_player_owned_motion=False,*,discovery_only=False):
    if not discovery_only:
        from source_export_guards import require_current_pose_decoder
        require_current_pose_decoder()
    root=Path(root).resolve();source=root/'source';out=root/'converted';out.mkdir(exist_ok=True)
    discovery=discover(source);dest=source/'owned_motion';dest.mkdir(exist_ok=True)
    def bridge(action,tags):
        request=dest/'requested.txt';request.write_text('\n'.join(sorted(set(tags)))+'\n',encoding='ascii')
        subprocess.run([powershell,'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),'-Action',action,
            '-GameDirectory',game,'-CharmDirectory',charm,'-OutputDirectory',str(dest),'-TagList',str(request)],check=True)
        if action=='tags':
            extracted=read(dest/'extra_tags.json');extracted=extracted if isinstance(extracted,list) else [extracted]
            found={r['hash'] for r in extracted if r['status']=='extracted'}
            if set(tags)-found:raise ValueError('Incomplete source extraction: '+str(set(tags)-found))
    resources=discovery['resources'];bridge('tags',[resources[k]['tag'] for k in ('bank','registry','selector')])
    tables={k:validate_destination(dest,resources[k]) for k in ('bank','registry','selector')}
    bridge('links',[resources['bank']['tag']])
    links={r['hash64']:r['target'] for r in read(dest/'hash64_links.json')}
    def clip_data(tag):
        return validate_destination(dest,dict(tag=tag,expected_schema='80808BE0'))
    bank=decode_bank(tables['bank'],links,clip_data)
    skeleton_tag=resources['skeleton']['tag'];control_tag=resources['control']['tag']
    skeleton=skeleton_rows((source/'raw'/f'{skeleton_tag}.bin').read_bytes())
    action_hashes=[f'{u32(tables["selector"],offset):08X}' for offset in array(tables['selector'],8,8)]
    inputs=discovery['content_group_inputs']
    words=source_names([*action_hashes,*[b['hash'] for b in skeleton],*[b['name'] for b in bank],
        *[t['hash'] for t in inputs['tokens'].values()]],Path(charm)/'wordlist.txt.gz')
    for token in inputs['tokens'].values():token['names']=words.get(token['hash'],[])
    registry=decode_registry(tables['registry'],words);actions=decode(tables['selector'],bank,words)
    write(out/'source_symbol_names.json',dict(method='FNV-1 lookup against installed Charm dictionary; collisions retained',names=words))
    binding=validate_binding(skeleton,read(out/'rig.json')['source'])
    control=(source/'raw'/f'{control_tag}.bin').read_bytes();at,schema=component_body(control)
    controls=len(array(control,at+0xb8,52));failures=[];clips=[]
    for tag in dict.fromkeys(r['clip'] for r in bank):
        data=clip_data(tag);header=inspect(data,tag)
        if header['nodes']!=len(skeleton) or header['channels']!=controls:
            failures.append(dict(clip=tag,reason='Owned bank clip requires a different control/skeleton binding'));continue
        if header['mode_raw']!=0:
            failures.append(dict(clip=tag,reason='Additive clip needs its source base/layer composition'));continue
        clips.append(tag)
        from managed_research import snapshot_copy
        for suffix in ('.bin','.json'):snapshot_copy(dest/'raw'/(tag+suffix),source/'raw'/(tag+suffix))
    for key,data in tables.items():discovery['source_sha256'][resources[key]['tag']]=sha(data)
    for row in bank:
        discovery['edges'].append(dict(source=resources['bank']['tag'],target=row['clip'],field='clip',
            offset=row['bank_offset']+32,schema='8080289F',hash64=row['hash64']))
        discovery['source_sha256'][row['clip']]=sha(clip_data(row['clip']))
    table=dict(schema=1,owner='weapon',source=resources['selector']['tag'],bank=resources['bank']['tag'],
        registry_source=resources['registry']['tag'],actions=actions,token_registry=registry,bank_rows=bank,
        source_sha256=discovery['source_sha256'],bone_mapping=binding,content_group_inputs=inputs,complete_player_state_machine=False)
    write(out/'native'/f'{slug}_owned_selectors.json',table)
    write(out/'source_motion_discovery.json',discovery)
    if discovery_only:
        report=dict(schema=1,weapon=slug,actions=len(actions),bank_clips=len(bank),
                    source_only=True,poses_decoded=False,unconverted_clips=failures)
        write(out/'owned_motion_discovery_report.json',report)
        return report
    player_parts=None
    if not clips:
        if not allow_player_owned_motion:
            raise ValueError('No compatible absolute weapon-owned clips: '+str(failures))
        # Some weapons retain a shared part-animation bank whose rig is not
        # their equipped rig. Their owned first-person actor supplies the real
        # part tracks. Never retarget the foreign bank by coincident indices.
        from assemble_source_player import resolve_roles
        player=read(out/'player_motion_discovery.json')
        player_skeleton=player['resources']['skeleton']['tag']
        rows=skeleton_rows((source/'player_motion/raw'/f'{player_skeleton}.bin').read_bytes())
        roles=resolve_roles(rows,read(out/'rig.json')['source'])
        if len(roles['weapon_indices'])!=len(skeleton):
            raise ValueError('First-person owner does not cover all weapon parts')
        player_parts=dict(skeleton=player_skeleton,weapon_indices=roles['weapon_indices'],
            source_sha256=sha((source/'player_motion/raw'/f'{player_skeleton}.bin').read_bytes()),
            policy='defer part playback to the weapon-owned first-person actor; no foreign part bank applied')
        write(out/'animations'/f'{slug}_native.animation.json',dict(format_version='1.8.0',animations={}))
    decoded=root/'animation_research/decoded'
    if clips:
        from verified_sample_cache import seed
        seed(root,source,control_tag,skeleton_tag,decoded)
        subprocess.run([sys.executable,str(HERE/'decode_latest.py'),str(source),'--rig',control_tag,'--skeleton',skeleton_tag,
            '--oracle-directory',str(oracle),'--clips',*clips,'--output',str(decoded),'--resume'],check=True)
        subprocess.run([sys.executable,str(HERE/'export_animations.py'),str(root),'--weapon',slug,'--fps','30','--object-space'],check=True)
    texture=out/'textures/gun/uv'/f'{slug}.png'
    if not texture.exists():texture.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(out/'textures'/f'{slug}_albedo.png',texture)
    subprocess.run([sys.executable,str(HERE/'export_blockbench.py'),str(root),'--weapon',slug,'--object-space',
        *(['--static'] if player_parts else [])],check=True)
    report=dict(schema=1,weapon=slug,inventory_hash=discovery['inventory_hash'],source_driven=True,
        motion_owner='weapon',clips=len(clips),bones=len(skeleton),controls=controls,actions=len(actions),
        player_owned_parts=player_parts,
        decoded_action_names=sorted({n for a in actions for n in a['names']}),unconverted_clips=failures,
        player_arms_included=False,playable_weapon_ready=False,complete_conversion=False,
        remaining=['player-owned first-person rig and action inputs','source camera and hand mount relations',
                   'player/weapon motion composition','audio decoding and event binding in this entry point',
                   'material and LabPBR stages in this entry point','gameplay and full installation'],
        outputs=dict(model=f'geo_models/gun/{slug}_geo.json',animation=f'animations/{slug}_native.animation.json',
                     blockbench=f'{slug}_{"static" if player_parts else "native"}.bbmodel',selectors=f'native/{slug}_owned_selectors.json'))
    write(out/'source_motion_report.json',report);print(json.dumps(report,ensure_ascii=False),flush=True)
    return report

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--oracle-directory',type=Path,required=True);p.add_argument('--game',required=True);p.add_argument('--charm',required=True)
    p.add_argument('--powershell',default='pwsh')
    p.add_argument('--allow-player-owned-motion',action='store_true',help='Permit an empty part preview only after the owned player skeleton covers every part')
    p.add_argument('--discovery-only',action='store_true',help='Extract and validate owned selectors without invoking any pose backend')
    a=p.parse_args()
    convert(a.root,a.weapon,a.oracle_directory,a.game,a.charm,a.powershell,a.allow_player_owned_motion,discovery_only=a.discovery_only)
