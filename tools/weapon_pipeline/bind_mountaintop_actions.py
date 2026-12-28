"""Stage source-selected animations and generate the Java selector resource."""
import argparse
import hashlib
import json
from pathlib import Path
from decode_action_selectors import select


def main():
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None, None, operation='bind_mountaintop_actions.main')
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path)
    p.add_argument('--staging-only',action='store_true',help='Do not update the repository selector resource')
    args=p.parse_args();root=args.root;out=root/'converted'
    table=json.loads((root/'animation_research/action_selectors.json').read_text())
    native_path=out/'animations/mountaintop_native.animation.json'
    native=json.loads(native_path.read_text());animations=native['animations']
    registry={int(k):v for k,v in table['token_registry'].items()}
    context={3:'7227540F',4:'811C9DC5',10:'A4C2F6BD',12:'81808481'}
    aliases={'idle':'idle','draw':'ready','shoot':'fire','reload_empty':'reload_empty',
             'reload_tactical':'reload_full','put_away':'put_away','idle_aim':'iron_sight_idle',
             'jump':'jump','run_enter':'sprint_enter','run_exit':'sprint_exit','land':'land_soft'}
    evidence={}
    for alias,action in aliases.items():
        row=next(x for x in table['actions'] if action in x['names'])
        selected=select(row,context,registry)
        if not selected['choices']:raise ValueError('Unresolved required source action '+action)
        for choice in selected['choices']:
            if 'native.'+choice['clip'].lower() not in animations:
                raise ValueError('Unconverted source action '+choice['clip'])
        choice=selected['choices'][0];tag=choice['clip'];source=root/'source/raw'/f'{tag}.bin'
        animations[alias]=dict(animations['native.'+tag.lower()],loop=alias in ('idle','idle_aim'))
        evidence[alias]=dict(source_clip=tag,source_sha256=hashlib.sha256(source.read_bytes()).hexdigest(),
            selection_evidence=dict(source=table['source'],sha256=table['sha256'],action=action,
                                    context=context,path=selected['path'],candidates=selected['choices']))
    animations['run']=dict(animations['native.80a8a111'],loop=True)
    evidence['run']=dict(source_clip='80A8A111',base_clip='80A8A109',
        source_sha256=hashlib.sha256((root/'source/raw/80A8A111.bin').read_bytes()).hexdigest(),
        layer_source='80C3E6AE',layer_name='sprint',node_offset=576,clip_reference_offset=648,
        phase_input='Minecraft actual walk distance; 2 walk-distance units per cycle (adapter setting)')
    target=out/'animations/mountaintop.animation.json'
    target.write_text(json.dumps(native,separators=(',',':')))
    target.with_suffix('.provenance.json').write_text(json.dumps(dict(strategy='DESTINY2_LATEST',
        animation_sha256=hashlib.sha256(target.read_bytes()).hexdigest(),rig_binding_verified=True,
        actions=evidence,original_scheduler_recovered=False,latest_executable_parity_verified=False,
        hand_contact='native hand attachment 23/24; wrist orientation 21/22',
        fps=30,fps_origin='explicit_preview_setting'),indent=2))
    resource={k:table[k] for k in ('source','sha256','bank','bank_sha256','registry_source','registry_sha256',
                                  'actions','token_registry')}
    paths=[out/'native/mountaintop_selectors.json',
           Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2_gunpack/native/mountaintop_selectors.json']
    if args.staging_only:paths=paths[:1]
    for path in paths:
        path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(resource,separators=(',',':')))
    path=out/'display/guns/mountaintop_display.json';display=json.loads(path.read_text())
    display.update(animation='destiny2_gunpack:mountaintop',
        state_machine='destiny2_gunpack:mountaintop_source_state_machine',
        state_machine_param=dict(native_reload_token='811C9DC5',mc_transition_seconds=.12,mc_sprint_cycle_distance=2.))
    path.write_text(json.dumps(display,indent=2))
    print('Bound',len(evidence),'aliases; Java selects source actions and the sprint motion layer; staged display updated')


if __name__=='__main__':main()
