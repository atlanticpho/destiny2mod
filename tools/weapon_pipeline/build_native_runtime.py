"""Compile original action selections into a data-driven Minecraft scheduler profile.

This does not recover Destiny's scheduler: events, priorities and crossfades are
the explicit MC adapter contract. Source selectors, weights and motion survive.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
from decode_action_selectors import read_tag,select,decode_layer_links,fnv
from native_family import match

ALIASES={'idle':'idle','draw':'ready','shoot':'fire','reload_empty':'reload_empty',
         'reload_tactical':'reload_full','put_away':'put_away','idle_aim':'iron_sight_idle',
         'jump':'jump','run_enter':'sprint_enter','run_exit':'sprint_exit','land':'land_soft'}

def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def write(p,data):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding='utf-8')

def build(root,slug,profile_only=False):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None, None, operation='build_native_runtime.build')
    source=_project_path(root/'source');out=_project_path(root/'converted');profile=match(source)
    if not profile or profile['id']!='gl02_native':raise ValueError('No verified scheduler adapter for this source structure')
    for tag,digest in {**profile['source_sha256'],**profile['action_source_sha256']}.items():
        if hashlib.sha256(read_tag(source,tag)).hexdigest()!=digest:raise ValueError('Source version changed: '+tag)
    table=read(_project_path(root/'animation_research/action_selectors.json'))
    for field,digestfield in [('source','sha256'),('bank','bank_sha256'),('registry_source','registry_sha256')]:
        if profile['action_source_sha256'].get(table[field])!=table[digestfield]:raise ValueError('Unverified selector provenance '+field)
    context={int(k):v for k,v in profile['action_context'].items()};registry={int(k):v for k,v in table['token_registry'].items()}
    native_path=out/'animations'/f'{slug}_native.animation.json';native=read(native_path);animations=native['animations'];proof={}
    required=set();cases=[]
    for alias,action in ALIASES.items():
        matches=[a for a in table['actions'] if a['action_hash']==fnv(action)]
        if len(matches)!=1:raise ValueError('Missing or ambiguous source action '+action)
        selected=select(matches[0],context,registry);choices=selected['choices']
        if not choices:raise ValueError('Unresolved required source action '+action)
        for c in choices:
            name='native.'+c['clip'].lower()
            if name not in animations:raise ValueError('Source action lacks converted clip '+name)
            required.add(name)
        first='native.'+choices[0]['clip'].lower();animations[alias]=dict(animations[first],loop=alias in ('idle','idle_aim'))
        proof[alias]=dict(action=action,context=context,path=selected['path'],candidates=choices)
        cases.append(dict(action=action,context=context,clips=[c['clip'] for c in choices]))
    # Verify the layer's typed source reference rather than copying a clip ID
    # because another weapon happened to use it.
    layer=profile['sprint_layer'];links={r['hash64']:r['target'] for r in read(source/'action_search/hash64_links.json')}
    layers=decode_layer_links(read_tag(source,layer['source']),links,{fnv('sprint'):['sprint']})
    found=[n for row in layers if row['name_hash']==fnv('sprint') for g in row['groups'] for n in g['nodes']
           if n['offset']==layer['node_offset'] and n['clip_reference_offset']==layer['clip_reference_offset']]
    if len(found)!=1 or found[0]['clip']!=layer['clip']:raise ValueError('Original sprint layer reference changed')
    sprint='native.'+layer['clip'].lower()
    if sprint not in animations:raise ValueError('Missing composed source sprint layer')
    required.add(sprint);animations['run']=dict(animations[sprint],loop=True)
    proof['run']=dict(layer=layer,mc_input='actual walk distance',cycle_distance=2.)
    resource=dict(schema=1,scheduler='native_full_pose_v1',family=profile['id'],weapon=slug,
        context=context,selectors={k:table[k] for k in ('source','sha256','bank','bank_sha256','registry_source','registry_sha256','actions','token_registry')},
        required_clips=sorted(required),motion_overrides={'sprint_loop':sprint},
        mc_transition_seconds=.12,mc_sprint_cycle_distance=2.,
        original_scheduler_recovered=False,action_evidence=proof)
    write(out/'native'/f'{slug}_runtime.json',resource)
    write(out/'native'/f'{slug}_selection_cases.json',cases)
    target=out/'animations'/f'{slug}.animation.json'
    if not profile_only:write(target,native)
    write(out/'native'/f'{slug}_display_fragment.json',dict(animation=f'destiny2_gunpack:{slug}',
        state_machine='destiny2_gunpack:native_source_state_machine',
        state_machine_param={'native_profile':f'destiny2_gunpack:{slug}'}))
    report=dict(weapon=slug,family=profile['id'],actions=len(proof),required_clips=len(required),
        source_selector=table['source'],source_bytes_verified=True,source_layer_verified=True,
        java_state_machine='native_source_state_machine',original_scheduler_recovered=False,
        mod_install_ready=False,remaining=['weapon gameplay and registration','optic calibration','sound timeline binding'])
    write(out/'native_runtime_report.json',report);print(json.dumps(report))

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--weapon',required=True);p.add_argument('--profile-only',action='store_true')
    a=p.parse_args();build(a.root,a.weapon,a.profile_only)
