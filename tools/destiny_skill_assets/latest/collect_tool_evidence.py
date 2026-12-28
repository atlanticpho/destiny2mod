"""Record installed tools separately from reference-source checkout revisions."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import subprocess


ROOT=_project_path(Path(__file__)).resolve().parents[3]


def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--research-root',type=Path,default=_project_path(Path('C:/Users/Administrator/Documents/ChatGPT/New project/research')))
    a=p.parse_args();lock=json.loads((a.out/'source_lock.json').read_text('utf-8'))
    tiger=_project_path(Path(lock['tiger_path']))
    if sha(tiger)!=lock['tiger_sha256']:raise ValueError('Actual extractor differs from source lock')
    tools=[dict(name='Charm Tiger.dll',path=str(tiger),sha256=sha(tiger),
        role='actual_PKG_metadata_decompression',source_commit_for_this_binary_verified=False)]
    for relative in ('art/characters/animation_extract_20260925/havoklib/destiny_havok.dll',
                     'art/characters/animation_extract_20260925/havoklib/extracted/havok_toolset.exe'):
        path=_project_path(ROOT/relative)
        tools.append(dict(name=path.name,path=str(path),available=path.exists(),sha256=sha(path) if path.exists() else None,
            role='available_but_not_used_for_current_native_control_codec',current_game_format_compatibility_verified=False))
    refs=[]
    for name,relative in (('Charm','Tiger/Schema/Investment/InvestmentStructs.cs'),('alkahest',None),('Dawn',None),('Sunrise',None)):
        repo=a.research_root/name
        if not repo.is_dir():refs.append(dict(name=name,available=False));continue
        commit=subprocess.check_output(['git','-C',str(repo),'rev-parse','HEAD'],text=True).strip()
        row=dict(name=name,path=str(repo),commit=commit,role='reference_source_only_not_proof_of_current_binary_schema')
        if relative:
            path=_project_path(repo/relative);row['referenced_schema']=dict(path=str(path),sha256=sha(path))
        refs.append(row)
    image=_project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')
    metadata=dict(image_path=str(image),available=image.exists(),
        scope='existing partial current-build compiler metadata and bounded current-native function research',
        complete_game_initialization_verified=False,current_clip_control_rig_sampler_verified=False)
    if image.exists():
        digest=sha(image)
        if digest!='351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031':
            raise ValueError('Existing current-build research image changed')
        metadata.update(image_sha256=digest,image_bytes=image.stat().st_size,
            schema_index_path=str(_project_path(ROOT/'tools/weapon_pipeline/current_native_schema_index.py')),
            schema_index_sha256=sha(_project_path(ROOT/'tools/weapon_pipeline/current_native_schema_index.py')),
            native_index_path=str(_project_path(ROOT/'tools/weapon_pipeline/divinity_current_native_index.py')),
            native_index_sha256=sha(_project_path(ROOT/'tools/weapon_pipeline/divinity_current_native_index.py')))
    result=dict(exe_version=lock['exe_version'],installed_tools=tools,reference_checkouts=refs,
        current_native_research=metadata,
        current_project_pose_backend=dict(
            guard_path=str(_project_path(ROOT/'tools/weapon_pipeline/source_export_guards.py')),
            guard_sha256=sha(_project_path(ROOT/'tools/weapon_pipeline/source_export_guards.py')),
            entry_path=str(_project_path(ROOT/'tools/weapon_pipeline/decode_latest.py')),
            entry_sha256=sha(_project_path(ROOT/'tools/weapon_pipeline/decode_latest.py')),
            status='current_sampling_disabled_pending_independently_verified_current_backend',
            historical_SK2999_backend_executed=False,
            research_control_arrays_are_verified_current_bone_poses=False),
        format_note='Current offsets are checked on extracted current-build data; old schema/source revisions alone are not current-format evidence.')
    (a.out/'tool_evidence.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print('actual extractor fingerprint verified; available tools',len(tools),'reference source checkouts',len(refs))


if __name__=='__main__':main()
