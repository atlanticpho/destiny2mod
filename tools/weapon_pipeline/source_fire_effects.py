"""Inventory the weapon-owned shot sequence; never guess active VFX branches.

This traces typed particle references and material bytecode. It deliberately does
not label a decoded shader as a working emitter or install a replacement flash.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import struct
import subprocess
from pathlib import Path
from inspect_clips import array
from source_motion import component_body, read, write, u32, sha, HERE


def view_ancestry(node, groups):
    """Perspective groups can own nested primary/secondary material groups."""
    from decode_action_selectors import fnv
    chain=[];seen=set();parent=node['parent']
    while parent>=0:
        if parent in seen or parent not in groups:raise ValueError('Invalid fire group ancestry')
        seen.add(parent);row=groups[parent];chain.append(row);parent=row['parent']
    perspectives=[r for r in chain if r['name_hash'] in (fnv('1st'),fnv('3rd'))]
    if len(perspectives)!=1:return None,chain
    if any(r['start']!=0 for r in chain):raise ValueError('Delayed parent fire group is unsupported')
    return ('first' if perspectives[0]['name_hash']==fnv('1st') else 'third'),chain


def sequence_nodes(data):
    body, schema = component_body(data)
    if schema != 0x80808179:
        raise ValueError('Unsupported fire sequence schema')
    result = []
    for group, field in (('group', 456), ('work', 472)):
        for index, row in enumerate(array(data, body + field, 24)):
            at = row + 16 + struct.unpack_from('<q', data, row + 16)[0]
            if not 4 <= at <= len(data) - 36:
                raise ValueError('Fire sequence node outside resource')
            node = dict(group=group, index=index, offset=at, schema=f'{u32(data, at-4):08X}',
                        name_hash=f'{u32(data, at):08X}', parent=struct.unpack_from('<h', data, at+6)[0],
                        start=struct.unpack_from('<f', data, at+16)[0])
            if node['schema'] == '808067B9':
                refs = [f'{u32(data, p+16):08X}' for p in array(data, at+40, 24)]
                node['particle_references'] = refs
                # Native null slots are not resources. Retain their original
                # positions as evidence without requesting FFFFFFFF.bin.
                node['particles'] = [tag for tag in refs if tag not in ('00000000','FFFFFFFF')]
            result.append(node)
    return result


def build(root):
    root = _project_path(Path(root))
    component = read(_project_path(root/'converted/source_weapon_audio_report.json'))['roles']['shot']['component']
    audio_component=component
    ownership=[]
    owners=_project_path(root/'source/effect_owners.json')
    if owners.exists():
        from decode_action_selectors import fnv
        # Sounds and muzzle effects may occupy separate selected entities. A
        # unique named muzzle branch is required; never borrow a similar gun.
        for owner in read(owners)['owners']:
            raw=(_project_path(root/'source/raw'/f"{owner['component']}.bin")).read_bytes()
            candidate_nodes=sequence_nodes(raw)
            groups={n['index']:n for n in candidate_nodes if n['group']=='group'}
            admitted=[]
            for n in candidate_nodes:
                if not n.get('particles') or n['name_hash'] not in (fnv('flash_round'),fnv('flash_round_spikes'),fnv('flash_long')):continue
                try:view,_=view_ancestry(n,groups)
                except ValueError:continue
                if view is not None:admitted.append(n['index'])
            if admitted:ownership.append(dict(**owner,named_muzzle_nodes=admitted,sha256=sha(raw)))
        if len(ownership)==1:component=ownership[0]['component']
        elif len(ownership)>1:
            if component not in {o['component'] for o in ownership}:raise ValueError('Multiple owned muzzle sequences; dispatch selection required')
    data = (_project_path(root/'source/raw'/f'{component}.bin')).read_bytes()
    nodes = sequence_nodes(data)
    tags = sorted({tag for n in nodes for tag in n.get('particles', [])})
    folder = _project_path(root/'source/fire_effects')
    folder.mkdir(parents=True, exist_ok=True)
    (folder/'tags.txt').write_text('\n'.join(tags)+'\n', encoding='ascii')
    particles = []
    for tag in tags:
        binary = folder/'raw'/f'{tag}.bin'
        entry = dict(tag=tag, extracted=binary.exists())
        if binary.exists():
            raw = binary.read_bytes()
            meta = read(binary.with_suffix('.json'))
            if meta['metadata']['Reference']['Hash32'] != 0x80806920 or len(raw) != 72:
                raise ValueError('Unsupported latest particle schema '+tag)
            material = f'{u32(raw, 24):08X}'
            entry.update(sha256=sha(raw), material=material, shaders={})
            for stage in ('Pixel', 'Vertex'):
                shader = folder/'materials'/f'{material}_{stage}.bin'
                if shader.exists(): entry['shaders'][stage] = sha(shader.read_bytes())
        particles.append(entry)
    materials = sorted({p['material'] for p in particles if 'material' in p})
    (folder/'materials.txt').write_text('\n'.join(materials)+'\n', encoding='ascii')
    report = dict(schema=1, component=component, audio_component=audio_component,typed_effect_owners=ownership,sequence_sha256=sha(data), nodes=nodes,
                  particles=particles, particle_count=len(particles), material_count=len(materials),
                  runtime_ready=False, active_branch_recovered=False, emitter_program_ported=False,
                  missing=['source sequence branch evaluation and attachment inputs',
                           'particle emission/lifetime/size/color programs',
                           'source raster material runtime and confirmed-shot dispatch'])
    write(_project_path(root/'converted/source_fire_effects.json'), report)
    return report


def extract(root,game,charm,powershell,shared):
    root=_project_path(Path(root));folder=_project_path(root/'source/fire_effects')
    build(root)
    def run(action,request):
        if not request.read_text(encoding='ascii').strip():return
        subprocess.run([powershell,'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),'-Action',action,
            '-OutputDirectory',str(folder),'-TagList',str(request),'-GameDirectory',game,
            '-CharmDirectory',charm,'-SharedTextureDirectory',str(_project_path(Path(shared))/'source_textures')],check=True)
    run('tags',folder/'tags.txt');report=build(root)
    programs=sorted({f'{u32((folder/"raw"/(p["tag"]+".bin")).read_bytes(),0):08X}' for p in report['particles']})
    programs=[tag for tag in programs if tag not in ('00000000','FFFFFFFF')]
    request=folder/'programs.txt';request.write_text('\n'.join(programs)+'\n',encoding='ascii')
    run('tags',request);run('materials',folder/'materials.txt')
    # ModelContainer references are typed particle resources, not weapon models.
    from decode_action_selectors import fnv
    model_tags=sorted({tag for node in report['nodes'] if node['name_hash']==fnv('bullet_ejection') for tag in node.get('particles',[])})
    model_request=folder/'particle_models.txt';model_request.write_text('\n'.join(model_tags)+'\n',encoding='ascii')
    run('particle-models',model_request)
    return build(root)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root', type=Path)
    parser.add_argument('--extract',action='store_true')
    for key in ('game','charm','powershell','shared-root'):parser.add_argument('--'+key)
    args=parser.parse_args()
    if args.extract and not all((args.game,args.charm,args.powershell,args.shared_root)):parser.error('Extraction paths required')
    result = extract(args.root,args.game,args.charm,args.powershell,args.shared_root) if args.extract else build(args.root)
    print({key: result[key] for key in ('component', 'particle_count', 'material_count', 'runtime_ready')})
