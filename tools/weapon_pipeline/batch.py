"""Repeatable extraction/conversion with explicit incomplete-animation reporting."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys

HERE=_project_path(Path(__file__)).resolve().parent


def sha(path): return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def native_animation_status(path, geometry):
    if not path.exists():
        return dict(ready=False, reason='Verified latest native pose conversion is not available')
    content=json.loads(path.read_text(encoding='utf-8-sig'))
    anims=content.get('animations',{})
    required={'idle','draw','shoot','reload_empty','put_away'}
    missing=sorted(required-set(anims))
    if missing: return dict(ready=False,reason='Missing required native actions',missing=missing)
    bones={b['name'] for b in json.loads(geometry.read_text())['minecraft:geometry'][0]['bones']}
    for name, clip in anims.items():
        if not clip.get('bones'):
            return dict(ready=False,reason=f'Empty clip is not a native animation: {name}')
        if set(clip['bones'])-bones:
            return dict(ready=False,reason=f'Unbound animation bones: {name}')
    evidence=path.with_suffix('.provenance.json')
    if not evidence.exists(): return dict(ready=False,reason='Missing native action provenance')
    evidence=json.loads(evidence.read_text())
    if evidence.get('animation_sha256')!=sha(path):
        return dict(ready=False,reason='Animation content differs from its provenance')
    if evidence.get('strategy')!='DESTINY2_LATEST' or not evidence.get('rig_binding_verified'):
        return dict(ready=False,reason='Latest-build skeleton binding has not been verified')
    for name in required:
        row=evidence.get('actions',{}).get(name,{})
        if not row.get('source_clip') or not row.get('source_sha256') or not row.get('selection_evidence'):
            return dict(ready=False,reason=f'No original resource/selection evidence for {name}')
    return dict(ready=True, file=str(path), sha256=sha(path))


def run(command):
    subprocess.run([str(x) for x in command],check=True)


def main():
    raise SystemExit('旧 batch 导出入口已停用；请使用武器工作台 source/direct 最新资源流程。')
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('manifest',type=Path)
    parser.add_argument('--skip-extract',action='store_true')
    parser.add_argument('--assets-only',action='store_true',help='Export model/audio; do not claim a playable weapon')
    args=parser.parse_args()
    config=json.loads(args.manifest.read_text(encoding='utf-8-sig'))
    if config.get('python_dependencies'):
        os.environ['PYTHONPATH']=str(config['python_dependencies'])+os.pathsep+os.environ.get('PYTHONPATH','')
    results=[]
    for weapon in config['weapons']:
        ident=weapon['id']
        if not re.fullmatch('[a-z0-9_]+',ident): raise ValueError('Unsafe weapon id')
        root=_project_path(Path(config['output_root']))/ident;source=_project_path(root/'source');target=_project_path(root/'converted')
        try:
            if not args.skip_extract:
                run([shutil.which('pwsh') or 'pwsh','-NoProfile','-File',HERE/'charm_bridge.ps1',
                     '-Action','extract','-InventoryHash',weapon['inventory_hash'],
                     '-GameDirectory',config['game_directory'],'-CharmDirectory',config['charm_directory'],
                     '-OutputDirectory',source])
                if weapon.get('native_preview'):
                    native=weapon['native_preview']
                    tags=_project_path(root/'native_tags.txt')
                    requested=[native['rig'],native['skeleton'],*native['clips']]
                    shared=native.get('shared_player')
                    if shared:requested.extend([shared['rig'],shared['skeleton'],*shared['clips']])
                    action_sources=native.get('action_sources')
                    if action_sources:requested.extend(action_sources.values())
                    tags.write_text('\n'.join(dict.fromkeys(requested))+'\n')
                    run([shutil.which('pwsh') or 'pwsh','-NoProfile','-File',HERE/'charm_bridge.ps1',
                         '-Action','tags','-TagList',tags,'-GameDirectory',config['game_directory'],
                         '-CharmDirectory',config['charm_directory'],'-OutputDirectory',source])
                    if action_sources:
                        banks=_project_path(root/'action_bank_tags.txt');banks.write_text(action_sources['bank']+'\n')
                        run([shutil.which('pwsh') or 'pwsh','-NoProfile','-File',HERE/'charm_bridge.ps1',
                             '-Action','links','-TagList',banks,'-GameDirectory',config['game_directory'],
                             '-CharmDirectory',config['charm_directory'],'-OutputDirectory',source])
            catalog=json.loads((source/'catalog.json').read_text(encoding='utf-8-sig'))
            if [r['inventory_hash'] for r in catalog['items']] != [weapon['inventory_hash']]:
                raise ValueError('Selected inventory item differs from manifest; refusing a different appearance')
            run([sys.executable,HERE/'convert.py',source,target,'--weapon',ident,'--audio',
                 '--model-scale',weapon.get('model_scale',16),
                 '--vgmstream',config['vgmstream'],'--dependency-path',config['python_dependencies']])
            native=weapon.get('native_preview')
            if native:
                decoded=_project_path(root/'animation_research/decoded')
                run([sys.executable,HERE/'decode_latest.py',source,'--rig',native['rig'],
                     '--skeleton',native['skeleton'],'--oracle-directory',config['oracle_directory'],
                     '--clips',*native['clips'],'--output',decoded])
                if native.get('shared_player') and ident=='mountaintop':
                    run([sys.executable,HERE/'complete_mountaintop_motion.py',root,
                         '--oracle-directory',config['oracle_directory']])
                if ident=='mountaintop' and (target/'bake_report.json').exists():
                    run([sys.executable,HERE/'assemble_mountaintop.py',root])
                    run([sys.executable,HERE/'export_labpbr.py',root])
                run([sys.executable,HERE/'export_animations.py',root,'--fps',native['preview_fps'],
                     '--camera-index',native['camera_index'],'--weapon',ident])
                if ident=='mountaintop' and (target/'bake_report.json').exists():
                    run([sys.executable,HERE/'export_blockbench.py',root])
                if native.get('action_sources') and ident=='mountaintop':
                    action=native['action_sources']
                    run([sys.executable,HERE/'decode_action_selectors.py',root,
                         '--selector',action['selector'],'--bank',action['bank'],'--registry',action['registry']])
                    run([sys.executable,HERE/'bind_mountaintop_actions.py',root])
                    run([sys.executable,HERE/'bind_mountaintop_audio.py',root,
                         '--wwiser',config['wwiser'],'--vgmstream',config['vgmstream']])
            geometry=target/'geo_models/gun'/f'{ident}_geo.json'
            status=native_animation_status(target/'animations'/f'{ident}.animation.json',geometry)
            game=_project_path(Path(config['game_directory']))
            stamp=dict(strategy='DESTINY2_LATEST',game_directory=str(game),
                       executable_sha256=sha(game/'destiny2.exe'),
                       tiger_sha256=sha(_project_path(Path(config['charm_directory']))/'Tiger.dll'),
                       inventory_hash=weapon['inventory_hash'],appearance=weapon.get('appearance'),
                       steam_build_id=config.get('steam_build_id'),
                       public_latest_build_verified=False)
            (_project_path(root/'source_provenance.json')).write_text(json.dumps(stamp,indent=2))
            result=dict(id=ident,model_audio_converted=True,native_animations=status,
                        native_preview=(str(target/'animations'/f'{ident}_native.animation.json') if native else None),
                        java_adapter=('destiny2_gunpack:mountaintop_source_state_machine'
                                      if ident=='mountaintop' and native and native.get('action_sources')
                                      else 'destiny2_gunpack:native_weapon_state_machine'),
                        installed=False,playable_weapon_ready=False,
                        remaining=['original scheduler timing and continuous layers, latest executable parity, native finger IK',
                                   'rear-sight detail UV, lens environment reflection and target-reactive inputs',
                                   ('Wwise DSP/RTPC and remote draw timing; MC tails/remote reload adapter implemented'
                                    if ident=='mountaintop' else 'Wwise environmental tails, DSP and remote reload/draw audio'),
                                   'Minecraft weapon data, item and in-game validation'])
            # This entrypoint stages artifacts only; readiness must never imply an installation.
            (_project_path(root/'pipeline_status.json')).write_text(json.dumps(result,ensure_ascii=False,indent=2))
            results.append(result)
        except (OSError,ValueError,subprocess.CalledProcessError) as exc:
            results.append(dict(id=ident,error=str(exc),playable_weapon_ready=False))
    report=_project_path(Path(config['output_root']))/'batch_report.json'
    report.parent.mkdir(parents=True,exist_ok=True)
    report.write_text(json.dumps(results,ensure_ascii=False,indent=2))
    print(json.dumps(results,ensure_ascii=False,indent=2))
    if any('error' in r for r in results): return 1
    if not args.assets_only and any(not r['playable_weapon_ready'] for r in results): return 2
    return 0


if __name__=='__main__': sys.exit(main())
