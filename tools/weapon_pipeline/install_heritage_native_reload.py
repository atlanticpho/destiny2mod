"""Install only the proven Heritage independent native reload stage contract.

No animation keys, source samples, markers, sounds, or unrelated gun fields
are rebuilt. Original clips remain .5/.9 seconds; phase retiming is Java's job.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
from pathlib import Path

from source_motion import read, write, sha
from source_reload_timing import compile_curve_slots

SOURCE = _project_path(Path('E:/A1/weapons/workbench/4248569242/runs/latest_20261006_4248569242'))
PROOF = _project_path(Path('docs/evidence/heritage-current-native-reload-translation-20261008.json'))
SLUG = 'weapon_4248569242'


def compile_contract(previous, proof, proof_path=PROOF, shared_proof=None):
    if proof['inventory_hash'] != 4248569242 or proof['current_image']['sha256'] != '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031':
        raise ValueError('Foreign or changed native proof')
    if proof['bulk_setter']['native_callback'] != '93F6E0' or proof['bulk_setter']['property_offsets'] != [0xe0,0x118,0x150]:
        raise ValueError('Unproved reload property setter')
    if not proof.get('callback_publication',{}).get('fully_joined'):
        raise ValueError('Accessor publication is not proved')
    if previous['rounds_per_loop'] != 1 or previous['actions'] != dict(reload_intro='reload_enter',reload_loop='reload_continue_empty'):
        raise ValueError('Foreign segmented action contract')
    intro = proof['independent_phase_contract']['intro_seconds']
    loop = proof['independent_phase_contract']['loop_seconds']
    if (intro,loop) != (.5333333611488342,.7214999794960022):
        raise ValueError('Native phase field changed; re-audit before installing')
    stage = copy.deepcopy(previous)
    stage.update(schema=2,intro_seconds=intro,loop_seconds=loop,end_seconds=0.,feed_seconds=loop*.4,
        source_intro_seconds=.5,source_loop_seconds=.9,source_end_seconds=0.,
        phase_clock='native_independent',feed_fraction=.4,
        feed_policy='Original ordinary mode2 content fraction; MC invokes its existing authoritative ammo setter at this deadline',
        native_gameplay_duration_policy='Independent native intro and each native loop duration; original full clip retimed per phase',
        modifier_policy='Native dynamic property applies to loop only; supported MOD perk numerics remain an explicit MC adapter',
        provenance=dict(translation_audit=dict(path=str(proof_path),sha256=sha(_project_path(Path(proof_path)).read_bytes())),
            source_image_sha256=proof['current_image']['sha256'],
            intro=dict(component='80CEB645',sha256=proof['source_files']['80CEB645']['sha256'],
                definition_schema='80802A47',raw_offset=0x6d78,mode=1,action='12CFA0E5',clip='80A8A3E8'),
            loop=dict(component='80CEB688',sha256=proof['source_files']['80CEB688']['sha256'],
                group='1014007F',table_offset=21744,initial_reload_stat=45,
                bulk_setter='93F6E0',runtime_properties=[0x118,0x150],mode=2,
                action='6C41757C',clip='80A8A3BF',elapsed_fraction=0,special_flag=False),
            feed=dict(component='80CEB67F',content_group='57E4BD8E',row=37,raw_offset=0xc288,
                original_fraction_f32=.4000000059604645,serialized_fraction=.4,
                special_flag_overrides='Original special flag can override fraction; this owned action passes false'),
            protected_boundary='Original final ammo store remains protected; native deadline and call-level ammo min/setter are proved'))
    path=_project_path(Path(shared_proof or proof['callback_publication']['path']))
    if sha(path.read_bytes())!=proof['callback_publication']['sha256']:
        raise ValueError('Shared writer proof changed; preserve the audited frozen snapshot')
    stage['provenance']['accessor_postload_audit']=dict(path=str(path),sha256=sha(path.read_bytes()))
    return stage


def compile_loop_curve(item, report, stage):
    if item['hash'] != 4248569242 or stage.get('schema') != 2 or stage.get('phase_clock') != 'native_independent':
        raise ValueError('Native per-round timing is not authorized')
    timing = compile_curve_slots(item,report)
    if timing['source']['component'] != '80CEB688' or timing['source']['group'] != '1014007F':
        raise ValueError('Foreign reload curve')
    if timing['source']['sha256'] != stage['provenance']['loop']['sha256']:
        raise ValueError('Original translation resource changed')
    timing['scope']='native_segmented_loop_only'
    timing['policy']='selected_curve_over_initial_curve; native independent loop clock; intro remains original immutable field'
    timing['source']['native_stage_provenance']=copy.deepcopy(stage['provenance'])
    return timing


def isolation(before,after,kind):
    """Compare every unrelated JSON value, including composed clip closure."""
    clean=copy.deepcopy(after)
    if kind=='gun':
        for field in ('segmented_reload','source_reload_timing'):
            if field in before:clean[field]=copy.deepcopy(before[field])
            else:clean.pop(field,None)
        for field in ('feed','cooldown'):
            for mode in ('empty','tactical'):
                clean['reload'][field][mode]=before['reload'][field][mode]
    else:
        clean['segmented_reload']=copy.deepcopy(before['segmented_reload'])
        if kind=='audio':clean['reload_length']=before['reload_length']
    if clean != before:raise ValueError('Unrelated '+kind+' fields changed')


def install(repo, source=SOURCE, scratch=_project_path(Path('build/heritage-segmented-20261008/native-clock-install')),shared_proof=None):
    repo,source,scratch=map(Path,(repo,source,scratch))
    proof_path=_project_path(repo/PROOF);proof=read(proof_path)
    assets=_project_path(repo/'src/main/resources/assets/destiny2_gunpack')
    runtime_path=assets/'native'/f'{SLUG}_runtime.json'
    previous=read(runtime_path)['segmented_reload']
    stage=compile_contract(previous,proof,proof_path,shared_proof)
    from source_gameplay import inspect
    item=read(source/'api_inventory.json');report=inspect(source,item)
    timing=compile_loop_curve(item,report,stage)
    if proof['original_outputs']['empty']['base_seconds'] != stage['loop_seconds']:
        raise ValueError('Source base changed')
    destinations=[(_project_path(repo/'src/main/resources/data/destiny2_gunpack/data/guns'/f'{SLUG}_data.json'),'gun'),
        (assets/'data/guns'/f'{SLUG}_data.json','gun'),(runtime_path,'runtime'),
        (assets/'native'/f'{SLUG}_audio_runtime.json','audio')]
    for base in (source/'converted/first_person',source/'converted'):
        for rel,kind in ((f'data/guns/{SLUG}_data.json','gun'),
                         (f'native/{SLUG}_runtime.json','runtime'),
                         (f'native/{SLUG}_audio_runtime.json','audio')):
            path=base/rel
            if path.exists():destinations.append((path,kind))
    pending=[]
    for path,kind in destinations:
        before=read(path);after=copy.deepcopy(before)
        if kind=='gun' and after.get('source_inventory_hash') != 4248569242:
            raise ValueError('Wrong destination identity '+str(path))
        after['segmented_reload']=copy.deepcopy(stage)
        if kind=='gun':
            after['source_reload_timing']=copy.deepcopy(timing)
            full=stage['intro_seconds']+after['ammo_amount']*stage['loop_seconds']
            for field in ('feed','cooldown'):
                for mode in ('empty','tactical'):after['reload'][field][mode]=full
        elif kind=='audio':after['reload_length']=stage['intro_seconds']
        isolation(before,after,kind)
        pending.append((path,kind,before,after))
    resources=[]
    scratch.mkdir(parents=True,exist_ok=True)
    write(scratch/'source-gameplay.json',report)
    # All source/provenance and unrelated-value checks finish before mutation.
    for i,(path,kind,before,after) in enumerate(pending):
        backup=scratch/'backup'/f'{i:02d}.json'
        if not backup.exists():backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(path.read_bytes())
        old_sha=sha(path.read_bytes());write(path,after)
        resources.append(dict(path=str(path),kind=kind,before_sha256=old_sha,sha256=sha(path.read_bytes()),backup=str(backup)))
    result=dict(schema=1,weapon=SLUG,stage=stage,source_reload_timing=timing,
        source_curve_compile='Shared curve/socket compiler; ordinary whole-mag per_round guard remains unchanged',
        resources=resources,isolation_passed=True,animation_audio_markers_and_nonreload_fields_unchanged=True,
        runtime_verified=False,installer=dict(path=str(_project_path(Path(__file__))),sha256=sha(_project_path(Path(__file__)).read_bytes())))
    write(scratch/'installation.json',result)
    print(dict(installed=len(resources),stage_schema=2,intro=stage['intro_seconds'],loop=stage['loop_seconds'],feed=stage['feed_seconds'],receipt=str(scratch/'installation.json')))
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--repo',type=Path,default=_project_path(Path('.')))
    parser.add_argument('--source',type=Path,default=SOURCE)
    parser.add_argument('--scratch',type=Path,default=_project_path(Path('build/heritage-segmented-20261008/native-clock-install')))
    parser.add_argument('--shared-proof',type=Path)
    args=parser.parse_args();install(args.repo,args.source,args.scratch,args.shared_proof)
