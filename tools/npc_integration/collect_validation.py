"""Collect real-client captures only after all 16 animated NPCs pass."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import datetime, hashlib, json, re, shutil
from PIL import Image, ImageDraw, ImageFont

REPO=_project_path(Path(__file__)).resolve().parents[2]
STAGE=_project_path(REPO/'art/npcs/tower_runtime_20261018')
log=(STAGE/'final_validation.log').read_text(encoding='utf8',errors='replace')
assert 'BUILD SUCCESSFUL' in log
assert '[NpcSmoke] COMPLETE rendered=16 animated=16 expected=16' in log
assert '2 required tests passed' in log
assert 'COVERAGE FAILED' not in log
assert 'Unable to find animation' not in log
assert 'Error loading animation file' not in log
ids=re.findall(r'\[NpcSmoke\] character ([a-z0-9]+)',log)
assert len(ids)==len(set(ids))==16
first=re.search(r'\[(\d\d:\d\d:\d\d)\].*\[NpcSmoke\] character',log)[1]
start=datetime.datetime.combine(datetime.date.today(),datetime.time.fromisoformat(first)).timestamp()
folder=STAGE/'client_screenshots';folder.mkdir(exist_ok=True)
captures=[]
for who in ids:
    for frame in [35,100,145]:
        path=_project_path(REPO/'build/npc-client-smoke/screenshots'/f'npc-{who}-{frame}.png')
        assert path.stat().st_mtime>=start, f'Stale capture: {path}'
        target=folder/path.name;shutil.copy2(path,target)
        captures.append(dict(id=who,frame=frame,file=target.name,sha256=hashlib.sha256(target.read_bytes()).hexdigest()))
font=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',20)
for frame,view in [(35,'front_quarter'),(100,'side'),(145,'rear_quarter')]:
    sheet=Image.new('RGB',(1280,1856),'#17242b');draw=ImageDraw.Draw(sheet)
    for i,who in enumerate(ids):
        im=Image.open(folder/f'npc-{who}-{frame}.png').convert('RGB')
        # Identical camera crop for every character; no individual rescaling.
        crop=im.crop((510,280,930,850));crop.thumbnail((320,434))
        x=(i%4)*320;y=(i//4)*464
        sheet.paste(crop,(x+(320-crop.width)//2,y))
        draw.text((x+12,y+438),who,fill='white',font=font)
    sheet.save(STAGE/f'client_{view}.jpg',quality=93)
receipt=dict(date=datetime.datetime.now().isoformat(timespec='seconds'),
    runtime='Minecraft 1.21.1 / NeoForge 21.1.233 / GeckoLib 4.9.2 / Java 21',
    world='Disposable copy: build/npc-client-smoke/saves/npc-preview',
    game_tests=2,rendered=16,animated=16,minimum_complete_cycles=2,
    screenshots=captures,source_models_modified=False,
    user_visual_acceptance=False,
    note='Screenshots and dynamic bone observations are development-client evidence, not user acceptance.')
(STAGE/'validation_receipt.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2),encoding='utf8')
print('Collected 48 current-run client captures; 16 rendered/animated, 2 server tests passed.')
