"""Bungie-owned downloads, with source hashes; no third-party HUD art."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json, urllib.request, hashlib, io
from PIL import Image, ImageOps
import numpy as np
R=_project_path(Path(__file__)).resolve().parents[1];out=_project_path(R/'src/main/resources/assets/destiny2mod/textures/gui/combat');out.mkdir(parents=True,exist_ok=True)
items=json.loads((_project_path(R/'build/bungie-items.json')).read_text())
manifest=_project_path(R/'docs/combat-hud-official-sources.json')
sources=json.loads(manifest.read_text()) if manifest.exists() else {}
def fetch(key,properties,hash,table):
    url='https://www.bungie.net'+properties['icon'];raw=urllib.request.urlopen(url,timeout=40).read()
    img=Image.open(io.BytesIO(raw)).convert('RGBA');img.save(out/(key+'.png'))
    sources[key]={'url':url,'definitionHash':hash,'table':table,'downloadSha256':hashlib.sha256(raw).hexdigest(),'packagedSha256':hashlib.sha256((out/(key+'.png')).read_bytes()).hexdigest(),'size':img.size}
    return img
for key,hash in [('sunshot','2907129557'),('sweetbusiness','1345867570'),('riskrunner','3089417789'),('hand_cannon','3177548761'),('auto_rifle','3227881622'),('shotgun','3177548763'),('sunburn','4045839491'),('sun_blast','4115637021')]:
    image=fetch(key,items[hash]['displayProperties'],hash,'DestinyInventoryItemDefinition')
    if key=='sunshot':
        for folder in ('hud','slot'):
            target=_project_path(R/f'src/main/resources/assets/destiny2_gunpack/textures/gun/{folder}/sunshot.png');target.parent.mkdir(parents=True,exist_ok=True);image.save(target)
    if key in ('sunburn','sun_blast'):
        image.save(_project_path(R/f'src/main/resources/assets/destiny2mod/textures/gui/inspect/icons/perk/{key}.png'))
    if key in ('hand_cannon','auto_rifle','shotgun'):
        # Official bounty weapon silhouette: remove its flat dark tile/border only.
        a=np.asarray(image).copy();alpha=np.uint8(np.clip((a[:,:,:3].min(2).astype(float)-100)/155,0,1)*255)
        alpha[:3]=0;alpha[-3:]=0;alpha[:,:3]=0;alpha[:,-3:]=0
        glyph=Image.new('RGBA',image.size,'white');glyph.putalpha(Image.fromarray(alpha));glyph=glyph.crop(glyph.getbbox())
        tile=Image.new('RGBA',(96,48));glyph=ImageOps.contain(glyph,(90,42),Image.Resampling.LANCZOS);tile.paste(glyph,((96-glyph.width)//2,(48-glyph.height)//2));tile.save(out/(key+'.png'))
        sources[key]['derivation']='Official weapon glyph; remove flat grey background and 3px border, fit in 96x48 transparent canvas.'
        sources[key]['size']=[96,48];sources[key]['packagedSha256']=hashlib.sha256((out/(key+'.png')).read_bytes()).hexdigest()
for hash,item in json.loads((_project_path(R/'build/DestinyDamageTypeDefinition.json')).read_text()).items():
    p=item['displayProperties']
    if p.get('hasIcon'):fetch(p['name'].lower(),p,hash,'DestinyDamageTypeDefinition')
(_project_path(R/'docs/combat-hud-official-sources.json')).write_text(json.dumps(sources,indent=2))
print('Downloaded',len(sources),'official icons from bungie.net')
