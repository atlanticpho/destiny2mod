"""Carry an already recorded MC ADS holding basis into original ADS actions.

This is the same constant control-space adapter used by shared_player_motion,
not another animation or a recovered native layer. Original sampled controls
and poses remain immutable. Owned (unretargeted) ADS references are identity.
"""
from dataclasses import dataclass
from pathlib import Path
import numpy as np
from source_motion import read, sha, skeleton_rows
from decode_action_selectors import fnv
from player_motion import conditional_choices
from complete_mountaintop_motion import control_matrices, rebase_controls


@dataclass
class Reference:
    evidence: dict
    source_base: object = None
    target_base: object = None

    @property
    def requires_mapping(self):
        return self.source_base is not None


def _checked(path, expected=None):
    path=Path(path); digest=sha(path.read_bytes())
    if expected is not None and digest!=expected:
        raise ValueError('ADS reference provenance changed: '+str(path))
    return dict(path=str(path),sha256=digest)


def load_reference(root):
    """Resolve current raw selector conditions; never trust stale evaluations."""
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from shared_player_motion import compatible_prefix, complete_absolute_prefix
    from inspect_clips import inspect
    root=Path(root);paths=list((root/'converted/native').glob('*_player_selectors.json'))
    if len(paths)!=1:raise ValueError('Expected one source player selector')
    selectors=read(paths[0]);sources=[]
    for key in ('source','bank','registry_source'):
        tag=selectors[key]
        sources.append(_checked(root/'source/player_motion/raw'/f'{tag}.bin',selectors['source_sha256'][tag]))
    rows=[a for a in selectors['actions'] if a['action_hash']==fnv('iron_sight_idle')]
    if len(rows)!=1:raise ValueError('Source ADS idle action is absent or ambiguous')
    variants=conditional_choices(rows[0],{int(k):v for k,v in selectors['source_context'].items()},
        {int(k):v for k,v in selectors['token_registry'].items()})
    if not variants or any(v.get('choices') is None for v in variants):
        raise ValueError('Unresolved source ADS idle condition')
    signatures={tuple((c['bank_row'],c['clip'],c['weight']) for c in v['choices']) for v in variants}
    if len(signatures)!=1:raise ValueError('Distinct ADS idle branches need a live reference choice')
    choices=variants[0]['choices']
    if not choices:raise ValueError('Source ADS idle has no selected clip')
    discovery_path=root/'converted/player_motion_discovery.json';discovery_document=read(discovery_path);discovery=discovery_document['resources']
    owner={}
    for key in ('control','skeleton'):
        tag=discovery[key]['tag']
        owner[key]=_checked(root/'source/player_motion/raw'/f'{tag}.bin',discovery_document.get('source_sha256',{}).get(tag))
        owner[key]['tag']=discovery[key]['tag']
    decoded=root/'animation_research/player_decoded'
    if not (decoded/'decode_report.json').exists():decoded=root/'animation_research/decoded'
    report_path=decoded/'decode_report.json'
    report=read(report_path);by_tag={c['tag']:c for c in report['clips']}
    evidence=dict(schema=1,action='iron_sight_idle',choices=choices,selector=_checked(paths[0]),
        source_tables=sources,owner=owner,discovery=_checked(discovery_path),decode_report=_checked(report_path),
        original_pose_layer_program_recovered=False)
    references=[]
    for tag in sorted({c['clip'] for c in choices}):
        if tag not in by_tag:raise ValueError('Selected ADS idle has no decoded provenance: '+tag)
        row=by_tag[tag];sample_path=decoded/f'{tag}.npz'
        sample_proof=_checked(sample_path,row.get('sample_sha256'))
        sample_proof['prior_sample_digest_recorded']='sample_sha256' in row
        raw_path=root/'source/player_motion/raw'/f'{tag}.bin';raw_proof=_checked(raw_path,row['sha256'])
        if not row.get('shared_control_transfer') and not row.get('retarget_policy'):
            references.append((None,None,dict(clip=tag,policy='identity_owned_ads_reference',sample=sample_proof,source=raw_proof)))
            continue
        # Old dedicated adapters also preserved the same explicit arrays and
        # report policy; their fields are validated, never inferred by ID.
        if not row.get('retarget_policy') or not row.get('common_controls'):
            raise ValueError('ADS idle advertises an incomplete control retarget')
        with np.load(sample_path) as npz:
            required={'source_base_controls','target_base_controls','shared_original_controls','controls'}
            if not required.issubset(npz.files):raise ValueError('ADS reference lacks recorded control bases')
            source_base=np.array(npz['source_base_controls'],copy=True)
            target_base=np.array(npz['target_base_controls'],copy=True)
            original=np.array(npz['shared_original_controls'][0],copy=True)
            transferred=np.array(npz['controls'][0],copy=True)
        count=int(row['common_controls'])
        if source_base.shape!=(count,8) or target_base.shape!=(count,8):
            raise ValueError('ADS holding basis/control prefix mismatch')
        if row['source_hold_clip']!=tag or row.get('source_hold_time')!=0.:
            raise ValueError('ADS holding adapter is not referenced to its declared original idle entry')
        if not np.array_equal(source_base,original[:count]):
            raise ValueError('Recorded ADS source basis differs from the original idle entry')
        target_path=decoded/f"{row['target_hold_clip']}.npz"
        target_row=by_tag.get(row['target_hold_clip'],{})
        target_proof=_checked(target_path,target_row.get('sample_sha256'))
        with np.load(target_path) as npz:target_sample=npz['controls'][0,:count]
        if not np.array_equal(target_base,target_sample):
            raise ValueError('Recorded ADS target basis differs from its declared owned holding sample')
        rebuilt=rebase_controls(original[:count],source_base,target_base)
        error=float(np.max(abs(control_matrices(rebuilt)-control_matrices(transferred[:count]))))
        if error>2e-6:raise ValueError('Recorded ADS transfer cannot be reproduced')
        provider=row.get('provider')
        provider_proof=None
        if provider:
            provider_rig=Path(provider['folder'])/'raw'/f"{provider['rig']}.bin"
            provider_skeleton=Path(provider['folder'])/'raw'/f"{provider['skeleton']}.bin"
            provider_proof=dict(control=_checked(provider_rig,provider['rig_sha256']),
                skeleton=_checked(provider_skeleton,provider['skeleton_sha256']))
            header=inspect(raw_path.read_bytes(),tag)
            independent=bool(provider.get('rest_independent',False))
            if independent and not complete_absolute_prefix(header,count):
                raise ValueError('Shared ADS changed defaults without a complete absolute prefix')
            if not compatible_prefix(Path(owner['control']['path']).read_bytes(),provider_rig.read_bytes(),
                skeleton_rows(Path(owner['skeleton']['path']).read_bytes()),skeleton_rows(provider_skeleton.read_bytes()),
                count,rest_independent=independent):
                raise ValueError('Shared ADS control/skeleton prefix no longer matches its owner')
        elif row.get('source_rig') and row.get('source_skeleton') and row.get('retarget_rig'):
            if row['retarget_rig']!=owner['control']['tag']:raise ValueError('Recorded ADS retarget rig is not this weapon owner')
            provider_rig=root/'source/raw'/f"{row['source_rig']}.bin"
            provider_skeleton=root/'source/raw'/f"{row['source_skeleton']}.bin"
            provider_proof=dict(control=_checked(provider_rig),skeleton=_checked(provider_skeleton),legacy_explicit_rig_record=True)
            target_raw=Path(owner['control']['path']).read_bytes();provider_raw=provider_rig.read_bytes()
            if not compatible_prefix(target_raw,provider_raw,skeleton_rows(Path(owner['skeleton']['path']).read_bytes()),
                    skeleton_rows(provider_skeleton.read_bytes()),count):
                raise ValueError('Recorded original shared ADS descriptors/rest/binds no longer match')
            from source_motion import component_body
            from decode_latest import array
            start=array(provider_raw,component_body(provider_raw)[0]+0xb8)
            if sha(provider_raw[start:start+count*52])!=row['shared_descriptor_sha256']:
                raise ValueError('Recorded original shared ADS descriptor hash changed')
        else:raise ValueError('Shared ADS reference has no source rig ownership')
        references.append((source_base,target_base,dict(clip=tag,policy='recorded_shared_ads_control_basis',
            common_controls=count,sample=sample_proof,source=raw_proof,provider=provider_proof,
            target_hold_sample=target_proof,
            retarget_policy=row['retarget_policy'],source_hold_clip=row['source_hold_clip'],
            target_hold_clip=row['target_hold_clip'],reproduced_reference_error=error,
            source_basis_sha256=sha(source_base.tobytes()),target_basis_sha256=sha(target_base.tobytes()))))
    first=references[0]
    for current in references[1:]:
        if (first[0] is None)!=(current[0] is None):raise ValueError('ADS idle alternatives use different MC bases')
        if first[0] is not None:
            a=control_matrices(first[1])@np.linalg.inv(control_matrices(first[0]))
            b=control_matrices(current[1])@np.linalg.inv(control_matrices(current[0]))
            if a.shape!=b.shape or not np.allclose(a,b,atol=1e-7,rtol=0):
                raise ValueError('ADS idle alternatives require distinct MC bases')
    evidence.update(policy='recorded_shared_ads_control_basis' if first[0] is not None else 'identity_owned_ads_reference',
        references=[r[2] for r in references])
    return Reference(evidence,first[0],first[1])


def adapt_controls(reference, original_controls, accepted_controls, source_rest=None):
    """Map the recorded common frame, retaining all weapon-internal tail bits.

    Controls excluded by the clip may still belong to that common frame. They
    can be mapped only when the compositor returned the target rig's exact
    default values, not inferred provider keys or an unverified pose.
    """
    values=np.asarray(original_controls)
    if values.ndim not in (2,3) or values.shape[-1]!=8 or not np.isfinite(values).all():
        raise ValueError('Expected finite source controls [N,8] or [T,N,8]')
    if not 0<accepted_controls<=values.shape[-2]:raise ValueError('Invalid original accepted control prefix')
    if not reference.requires_mapping:
        return values.copy(),dict(policy='identity',relative_control_delta_error=0.,tail_bitwise_unchanged=True)
    common=len(reference.source_base);count=common
    if common>values.shape[-2]:raise ValueError('Recorded ADS prefix exceeds target rig')
    transform=control_matrices(reference.target_base)@np.linalg.inv(control_matrices(reference.source_base))
    batch=values[None,...] if values.ndim==2 else values
    default_count=max(0,common-int(accepted_controls))
    if default_count:
        if source_rest is None:raise ValueError('Excluded common controls need verified source rig defaults')
        rest=np.asarray(source_rest)
        if rest.shape!=values.shape[-2:]:raise ValueError('Source rest does not match original compositor rig')
        inherited=batch[:,accepted_controls:common]
        if not np.array_equal(inherited,np.broadcast_to(rest[accepted_controls:common],inherited.shape)):
            raise ValueError('Excluded common controls are not the original rig defaults')
    mapped=batch.copy()
    for i,sample in enumerate(batch):
        mapped[i,:count]=rebase_controls(sample[:count],reference.source_base[:count],reference.target_base[:count])
    source_m=np.asarray([control_matrices(v[:count]) for v in batch])
    mapped_m=np.asarray([control_matrices(v[:count]) for v in mapped])
    expected=transform[None,:count]@source_m
    basis_error=float(np.max(abs(expected-mapped_m),initial=0))
    source_delta=np.linalg.inv(source_m[0])[None,...]@source_m
    mapped_delta=np.linalg.inv(mapped_m[0])[None,...]@mapped_m
    delta_error=float(np.max(abs(source_delta-mapped_delta),initial=0))
    unchanged=np.array_equal(mapped[:,count:],batch[:,count:])
    if basis_error>2e-6 or delta_error>2e-6 or not unchanged:
        raise ValueError('ADS basis changed original control dynamics or weapon internals')
    return (mapped[0] if values.ndim==2 else mapped),dict(policy=reference.evidence['policy'],
        common_controls=common,accepted_controls=int(accepted_controls),mapped_controls=count,
        default_controls_mapped=default_count,default_controls_bitwise_verified=True,
        default_control_basis_distance=float(np.max(abs(transform[accepted_controls:]-np.eye(4)),initial=0)),
        constant_basis_error=basis_error,
        relative_control_delta_error=delta_error,tail_bitwise_unchanged=unchanged)


def prepare_poses(root, runtime, original_controls, accepted_controls, reference=None):
    """Return MC-basis poses and evidence without writing either source cache."""
    reference=load_reference(root) if reference is None else reference
    mapped,checks=adapt_controls(reference,original_controls,accepted_controls,runtime.rest)
    if mapped.ndim!=3:raise ValueError('Pose preparation requires a full sampled control batch')
    poses=np.asarray([runtime.evaluate(frame) for frame in mapped])
    return poses,dict(reference=reference.evidence,checks=checks,
        source_controls_sha256=sha(np.asarray(original_controls).tobytes()),
        mapped_controls_sha256=sha(mapped.tobytes()),original_source_cache_modified=False)
