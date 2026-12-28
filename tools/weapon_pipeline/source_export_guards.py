"""Retired export routes may never regenerate or install weapon resources."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
from pathlib import Path

RETIRED_JOB_KINDS=frozenset(('grenade','rebuild','install_build','native','actions','audio'))
POSE_JOB_KINDS=frozenset(('source','source_actions','source_runtime','source_package','direct'))


def pipeline_status():
    """Current capability, never inferred from historical success reports."""
    return dict(retired_jobs=sorted(RETIRED_JOB_KINDS),blocked_pose_jobs=sorted(POSE_JOB_KINDS),
        independent_complete_actor=dict(entry='tools/weapon_pipeline/current_weapon_motion.py',
            assembly='tools/weapon_pipeline/assemble_current_weapon.py',
            package='tools/weapon_pipeline/package_current_weapon.py',
            source_backend_version='245048',uses_retired_workbench_jobs=False,
            current_install_compatibility_requires_validation=True),
        current_pose_decoder_available=False,current_primary_decoder_available=True,current_named_channels_available=True,
        source_auxiliary_rows_available=True,source_auxiliary_active_selection_available=True,
        primary_decoder_entry='tools/weapon_pipeline/current_pose_decoder.py',
        whole_clip_blend_aux_available=False,historical_outputs_are_validation_reference=False,
        reason='旧工作台 source/direct 入口尚未迁移。独立 current_weapon_motion/assemble_current_weapon/package_current_weapon 已有完整 MC 动作路径；其默认后端绑定 245048，新版本资源兼容需按证据核对。')


def native_runtime_evidence(root, slug, resources=None):
    root = _project_path(Path(root))
    bases = [_project_path(root / 'converted'), _project_path(root / 'converted/first_person')]
    if resources is not None:
        resources = _project_path(Path(resources))
        bases += [resources / 'assets/destiny2_gunpack', resources / 'data/destiny2_gunpack']
    evidence = []
    for base in bases:
        for path, keys in (
            (base / 'native' / f'{slug}_runtime.json', ('source_ads_fire_dispatch', 'source_ads_dispatch', 'source_recoil', 'source_progressive')),
            (base / 'data/guns' / f'{slug}_data.json', ('source_recoil',)),
        ):
            if not path.is_file():
                continue
            data = json.loads(path.read_text(encoding='utf-8-sig'))
            for key in keys:
                if key in data:
                    evidence.append(dict(path=str(path), field=key))
    return evidence


def require_legacy_export_safe(root, slug, resources=None, operation='legacy export'):
    # This is a policy boundary, including empty/fresh destinations. Do not
    # inspect prior exports to decide whether an obsolete route is acceptable.
    raise ValueError(f'PIPE-01: {operation} 已停用；source/direct 仅允许最新版原始资源，当前动作解码边界另见 PIPE-02。')


def require_current_pose_decoder():
    """Fail before compatibility sampling or reusing its cached output.

    Current resource inspection remains available. Sampling/rig evaluation needs
    an independently verified current executable implementation first.
    """
    raise NotImplementedError(
        'PIPE-02: 完整动作转换暂不支持；SK2999 compatibility 后端已移除，旧采样缓存停用。'
        '当前primary采样请使用current_pose_decoder；完整blend/aux及组合契约仍缺，不能用primary替代整clip。'
        '既有模型、动画与用户手改文件保持不变。')
