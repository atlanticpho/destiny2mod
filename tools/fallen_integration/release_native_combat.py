"""Publish a checked test JAR and report. Never make a model ZIP."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib,json,re,shutil,zipfile

HERE=_project_path(Path(__file__)).resolve().parent
REPO=HERE.parents[1]
OUT=_project_path(Path('E:/A1/fallen/minecraft_integration'))
sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()

def main():
    for file,marker in [('native-combat-build.log','BUILD SUCCESSFUL'),
                        ('native-combat-gametest.log','All 5 required tests passed'),
                        ('native-combat-regression.log','All 53 required tests passed'),
                        ('native-combat-client.log','NATIVE COMBAT COMPLETE variants=22 attacks=22'),
                        ('native-grip-client.log','GRIP TRANSITIONS COMPLETE cases=3')]:
        log=(HERE/file).read_text(encoding='utf8',errors='replace')
        assert marker in log,(file,marker)
        assert 'COVERAGE FAILED'not in log
    qa=json.loads((HERE/'native_combat_validation.json').read_text());assert qa['status']=='PASS'
    fingers=json.loads((HERE/'native_finger_validation.json').read_text());assert fingers['status']=='PASS'
    coverage=re.search(r'NATIVE COMBAT COMPLETE variants=(\d+) attacks=(\d+) gaits=(\d+) flinches=(\d+)',(HERE/'native-combat-client.log').read_text(encoding='utf8',errors='replace'))
    assert coverage,'Missing actual client coverage'
    variants,attacks,gaits,flinches=map(int,coverage.groups())
    assert variants==attacks==flinches==22
    jar=_project_path(REPO/'build/libs/destiny2mod-1.0.0.jar');resources={};classes={}
    root=_project_path(REPO/'src/main/resources')
    with zipfile.ZipFile(jar)as z:
        assert not any('/gametest/'in n.lower()or'FallenClientSmoke'in n for n in z.namelist())
        for file in (_project_path(root/'data/destiny2mod/fallen')).glob('*'):
            name=file.relative_to(root).as_posix();assert hashlib.sha256(z.read(name)).hexdigest()==sha(file);resources[name]=sha(file)
        for name in ['enemy/fallen/FallenInfantryEntity','enemy/fallen/FallenAssets','enemy/fallen/FallenPoseMixer','client/render/enemy/FallenInfantryModel']:
            path='com/atlanticpho/destiny2mod/'+name+'.class'
            assert hashlib.sha256(z.read(path)).hexdigest()==sha(_project_path(REPO/'build/classes/java/main'/path))
            classes[path]=hashlib.sha256(z.read(path)).hexdigest()
    OUT.mkdir(parents=True,exist_ok=True);target=OUT/'destiny2mod-1.0.0-fallen-native-combat-20260927-r2.jar';shutil.copy2(jar,target)
    shutil.copy2(_project_path(REPO/'docs/FALLEN_NATIVE_COMBAT_2026-09-27.md'),OUT/'FALLEN_NATIVE_COMBAT_2026-09-27.md')
    report=dict(status='PASS',jar=str(target),sha256=sha(target),bytes=target.stat().st_size,
        minecraft='1.21.1',neoforge='21.1.233',geckolib='4.9.2',java=21,
        variants=22,melee_variants=7,ranged_variants=15,server_tests=5,regression_tests=53,
        client=dict(attacks=attacks,flinches=flinches,gaits=gaits,grip_transition_cases=3),resources=resources,classes=classes,
        complete_d2_animation_fidelity=False,limitations=['Neutral dynamic aim/external IK inputs',
            'Stop-to-fire and stop-to-flinch policy; no moving additive runtime layer',
            'Minecraft layout adapter is validated separately; full D2 retarget-resource dispatch is not reconstructed',
            'Minecraft event timing and custom knife-to-source-blade mapping',
            'Multiplayer, performance and shader compatibility untested'])
    (HERE/'native_combat_release.json').write_text(json.dumps(report,indent=2),encoding='utf8')
    (OUT/'native_combat_release.json').write_text(json.dumps(report,indent=2),encoding='utf8')
    print(json.dumps({k:v for k,v in report.items()if k not in ['resources','classes']},ensure_ascii=False,indent=2))

if __name__=='__main__':main()
