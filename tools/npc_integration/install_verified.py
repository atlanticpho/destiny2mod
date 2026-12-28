"""Verify the release payload, preserve installed JAR, and replace atomically."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from install_managed_jar import install as managed_install
from pathlib import Path
import datetime,hashlib,json,os,shutil,zipfile

REPO=_project_path(Path(__file__)).resolve().parents[2]
STAGE=_project_path(REPO/'art/npcs/tower_runtime_20261018')
SOURCE=_project_path(REPO/'build/libs/destiny2mod-1.0.0.jar')
TARGET=_project_path(Path('E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar'))

def sha(path):
    h=hashlib.sha256()
    with path.open('rb') as f:
        for block in iter(lambda:f.read(8*1024*1024),b''):h.update(block)
    return h.hexdigest()

validation=json.loads((STAGE/'validation_receipt.json').read_text(encoding='utf8'))
assert validation['rendered']==validation['animated']==16
assert 'BUILD SUCCESSFUL' in (STAGE/'release_build.log').read_text(encoding='utf8',errors='replace')
rows=json.loads((STAGE/'inputs.json').read_text(encoding='utf8'))
for row in rows:
    assert sha(_project_path(Path(row['path'])))==row['sha256'],f"Source model changed: {row['id']}"
payload=[]
with zipfile.ZipFile(SOURCE) as jar:
    names=set(jar.namelist())
    for row in rows:
        for relative in [f"geo/npc/{row['id']}.geo.json",f"textures/entity/npc/{row['id']}.png",f"animations/npc/{row['id']}.animation.json"]:
            entry='assets/destiny2mod/'+relative
            actual=hashlib.sha256(jar.read(entry)).hexdigest()
            assert actual==sha(_project_path(REPO/'src/main/resources'/entry)),entry
            payload.append(dict(entry=entry,sha256=actual))
    for entry in [
        'com/atlanticpho/destiny2mod/sanctuary/SanctuaryNpcEntity.class',
        'com/atlanticpho/destiny2mod/sanctuary/SanctuaryNpcRegistry.class',
        'com/atlanticpho/destiny2mod/client/sanctuary/SanctuaryNpcRenderer.class',
        'com/atlanticpho/destiny2mod/mixin/client/GeckoLibGunAnimationIsolationMixin.class']:
        assert entry in names
    assert not any('/gametest/' in n or n.endswith('.bbmodel') for n in names)
    for locale in ['zh_cn','en_us']:
        lang=json.loads(jar.read(f'assets/destiny2mod/lang/{locale}.json'))
        assert all('entity.destiny2mod.npc_'+r['id'] in lang for r in rows)

before=sha(TARGET);new=sha(SOURCE)
installed=managed_install(SOURCE,TARGET,before,new,STAGE/'managed-install-receipt.json')
backup=installed['backup']
receipt=dict(date=datetime.datetime.now().isoformat(timespec='seconds'),
    built_jar=str(SOURCE),installed_jar=str(TARGET),sha256=new,
    previous_sha256=before,backup=str(backup),size=TARGET.stat().st_size,
    character_count=16,resources=payload,test_classes_packaged=False)
(STAGE/'install_receipt.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2),encoding='utf8')
print(json.dumps({k:v for k,v in receipt.items() if k!='resources'},ensure_ascii=False,indent=2))
