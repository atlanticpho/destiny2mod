"""MC holding-basis adaptation for source jump/landing responses.

mode_raw describes the decoder stream, not whether a motion includes a weapon
holding basis. Keep original samples immutable and preserve every control delta.
This is an explicit MC composition policy, not recovered native layer execution.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from source_motion import read, write, sha
from decode_action_selectors import fnv
from complete_mountaintop_motion import control_matrices, rebase_controls


def response_clips(selectors, available):
    from build_native_runtime import ALIASES
    roles={}
    wanted={fnv('jump'):'jump',fnv('land_soft'):'land_soft'}
    consumed={fnv(a) for a in (*ALIASES.values(),'sprint_loop')}
    for action in selectors['evaluations']:
        # The source catalog also contains double-jump and other actions that
        # the MC scheduler never dispatches. Shared references there do not
        # make a clip ambiguous in the exported MC action set. Still reject a
        # collision with fire/reload/idle (or any other consumed MC action).
        if action['action_hash'] not in consumed:continue
        for variant in action['variants']:
            for choice in variant.get('choices') or []:
                if choice['clip'] in available:
                    roles.setdefault(choice['clip'],set()).add(action['action_hash'])
    result={}
    for tag,actions in roles.items():
        if actions & wanted.keys():
            if actions - wanted.keys():
                raise ValueError('Locomotion clip also used by a non-locomotion action: '+tag)
            result[tag]=[wanted[a] for a in sorted(actions)]
    return result


def compose_controls(original, holding):
    """The settled endpoint returns to the equipped hold, retaining all deltas."""
    if original.ndim!=3 or original.shape[1:]!=holding.shape or holding.shape[-1]!=8:
        raise ValueError('Incompatible locomotion control arrays')
    base=original[-1]
    values=np.asarray([rebase_controls(row,base,holding) for row in original])
    source_inv=np.linalg.inv(control_matrices(base))
    target_inv=np.linalg.inv(control_matrices(holding))
    error=max(float(np.max(np.abs(target_inv@control_matrices(dst)-source_inv@control_matrices(src))))
              for src,dst in zip(original,values))
    if error>1e-5:raise ValueError('Locomotion composition lost source control deltas')
    return values,error


def prepare(root, selectors, decoded_report, reference, oracle):
    root=_project_path(Path(root));decoded=_project_path(root/'animation_research/player_decoded')
    rows={r['tag']:r for r in decoded_report['clips']}
    clips=response_clips(selectors,rows)
    folder=_project_path(root/'animation_research/player_composed');folder.mkdir(exist_ok=True)
    if not clips:
        report=dict(clips=[],original_layer_program_recovered=False)
        write(folder/'composition_report.json',report)
        return {},report
    if oracle is None:raise ValueError('Locomotion holding-basis composition requires --oracle-directory')
    from decode_latest import LatestRuntime
    runtime=LatestRuntime(_project_path(root/'source/player_motion'),decoded_report['rig'],decoded_report['skeleton'],oracle)
    for key in ('rig_sha256','skeleton_sha256','backend_sha256'):
        if runtime.provenance[key]!=decoded_report[key]:raise ValueError('Changed locomotion evaluator: '+key)
    def load(tag):
        path=decoded/f'{tag}.npz'
        if sha(path.read_bytes())!=rows[tag]['sample_sha256']:raise ValueError('Changed locomotion source samples: '+tag)
        return np.load(path)
    hold=load(reference['clip'])['controls'][reference['sample']]
    overrides={};proof=[]
    for tag,actions in clips.items():
        source=load(tag);controls,error=compose_controls(source['controls'],hold)
        poses=np.asarray([runtime.evaluate(row) for row in controls])
        dest=folder/f'{tag}.npz'
        np.savez_compressed(dest,controls=controls,object_poses=poses,normalized_times=source['normalized_times'])
        overrides[tag]=poses
        proof.append(dict(clip=tag,actions=actions,source_sample_sha256=rows[tag]['sample_sha256'],
            composed_sample_sha256=sha(dest.read_bytes()),samples=len(controls),max_delta_matrix_error=error,
            source_basis_sample=len(controls)-1,target_hold=reference['clip'],target_sample=reference['sample'],
            target_hold_sample_sha256=rows[reference['clip']]['sample_sha256']))
    report=dict(clips=proof,policy='MC: equipped source idle hold * inverse(response settled endpoint) * source response control',
        action_scope='MC scheduler actions only; unconsumed native actions retain original samples but have no MC playback claim',
        original_layer_program_recovered=False,source_samples_modified=False)
    write(folder/'composition_report.json',report)
    return overrides,report


def verify(root, report):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root=_project_path(Path(root));decoded=_project_path(root/'animation_research/player_decoded')
    for row in report['clips']:
        source=decoded/f"{row['clip']}.npz";hold=decoded/f"{row['target_hold']}.npz"
        composed=_project_path(root/'animation_research/player_composed'/f"{row['clip']}.npz")
        for path,digest in ((source,row['source_sample_sha256']),(hold,row['target_hold_sample_sha256']),
                            (composed,row['composed_sample_sha256'])):
            if sha(path.read_bytes())!=digest:raise ValueError('Changed locomotion evidence: '+str(path))
        expected,error=compose_controls(np.load(source)['controls'],np.load(hold)['controls'][row['target_sample']])
        actual=np.load(composed)['controls']
        if not np.allclose(control_matrices(actual.reshape(-1,8)),control_matrices(expected.reshape(-1,8)),atol=1e-5):
            raise ValueError('Changed locomotion composition: '+row['clip'])
    return report
