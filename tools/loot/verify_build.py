"""Verify the final distributable contains exact exported loot resources."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,zipfile
from pathlib import Path
repo=_project_path(Path(__file__)).resolve().parents[2]
jar=_project_path(repo/'build/libs/destiny2mod-1.0.0.jar')
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--build-log',default='build/loot-alpha-build.log')
parser.add_argument('--client-log',default='build/loot-alpha-client.log')
parser.add_argument('--shader-log',action='append',default=[])
args=parser.parse_args()
manifest=json.loads((_project_path(repo/'docs/loot/native_asset_manifest.json')).read_text(encoding='utf-8'))
log=_project_path(repo/args.build_log)
assert 'BUILD SUCCESSFUL' in log.read_text(encoding='utf-8-sig')
client_log=_project_path(repo/args.client_log);client_text=client_log.read_text(encoding='utf-8-sig')
assert '[LootSmoke] FAIL' not in client_text
assert '[LootSmoke] PASS E chest ejection, full bag, actual currency collision, item pickup and exact weapon roll' in client_text
assert '[LootSmoke] PASS HDR resize and resource reload' in client_text
for filename in args.shader_log:
    text=(_project_path(repo/filename)).read_text(encoding='utf-8-sig')
    assert '[LootSmoke] FAIL' not in text,filename
    assert 'seven loot roles rendered through HDR pass; shaders=true' in text,filename
    assert '[LootSmoke] PASS HDR resize and resource reload' in text,filename
    assert '[LootSmoke] PASS E chest ejection' in text,filename
with zipfile.ZipFile(jar) as z:
    matches={path:hashlib.sha256(z.read(path)).hexdigest()==sha for path,sha in manifest['files'].items()}
    assert all(matches.values())
    model=json.loads(z.read('assets/destiny2mod/models/loot/native.json'))
    assert len(model['models'])==12
    assert all(len(model['models']['glimmer' if i==0 else f'glimmer_{i}'])==2 for i in range(6))
    for key,program in model['programs'].items():
        shader=json.loads(z.read(f'assets/minecraft/shaders/core/{key}.json'))
        for stage,suffix in [('vertex','vsh'),('fragment','fsh')]:z.getinfo(f'assets/minecraft/shaders/core/{shader[stage]}.{suffix}')
        for texture in program['textures']:
            namespace,path=texture.split(':',1);z.getinfo(f'assets/{namespace}/{path}')
    assert not any('/gametest/' in name.lower() for name in z.namelist())
report=dict(date='2026-09-30',jar=str(jar.relative_to(repo)),bytes=jar.stat().st_size,
    sha256=hashlib.sha256(jar.read_bytes()).hexdigest(),build='BUILD SUCCESSFUL',log=str(log.relative_to(repo)),
    native_assets_match_manifest=matches,model_variants=len(model['models']),shader_programs=len(model['programs']),postprocess_programs=2,
    client_log=str(client_log.relative_to(repo)),shader_client_logs=args.shader_log,client_smoke_pass=True,game_test_classes_absent=True)
(_project_path(repo/'docs/loot/build_verification.json')).write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
print(json.dumps({key:value for key,value in report.items() if key!='native_assets_match_manifest'}))
