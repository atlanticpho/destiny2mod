"""Rasterize weapon HUD glyphs from Bungie's own publicly served symbol font."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import urllib.request, json, hashlib
from fontTools.ttLib import TTFont
from PIL import Image, ImageFont, ImageDraw, ImageOps
R=_project_path(Path(__file__)).resolve().parents[1]
url='https://www.bungie.net/fonts/Destiny_Symbols_PC.woff2'
path=_project_path(R/'build/Destiny_Symbols_PC.woff2')
path.write_bytes(urllib.request.urlopen(url,timeout=40).read())
font=TTFont(path);font.flavor=None;font.save(_project_path(R/'build/Destiny_Symbols_PC.ttf'))
ft=ImageFont.truetype(str(_project_path(R/'build/Destiny_Symbols_PC.ttf')),256)
out=_project_path(R/'src/main/resources/assets/destiny2mod/textures/gui/combat')
manifest=_project_path(R/'docs/combat-hud-official-sources.json');sources=json.loads(manifest.read_text())
# Verified against the silhouettes: Sunshot's split barrel; Sweet Business's
# rotary barrel assembly and carry handle. No Mindbender-specific glyph found.
for name,code in [('sunshot_hud',0xe152),('sweetbusiness_hud',0xe154),('shotgun',0xe104),('hand_cannon',0xe103),('auto_rifle',0xe100)]:
    assert code in font.getBestCmap()
    mask=Image.new('L',(2048,1024));ImageDraw.Draw(mask).text((64,64),chr(code),font=ft,fill=255)
    mask=mask.crop(mask.getbbox());mask=ImageOps.contain(mask,(360,168),Image.Resampling.LANCZOS)
    alpha=Image.new('L',(384,192));alpha.paste(mask,((384-mask.width)//2,(192-mask.height)//2))
    icon=Image.new('RGBA',(384,192),'white');icon.putalpha(alpha);icon.save(out/(name+'.png'))
    if name.endswith('_hud'):
        icon.save(_project_path(R/f'src/main/resources/assets/destiny2_gunpack/textures/gun/hud/{name[:-4]}.png'))
    sources[name]={'url':url,'glyph':hex(code),'downloadSha256':hashlib.sha256(path.read_bytes()).hexdigest(),'packagedSha256':hashlib.sha256((out/(name+'.png')).read_bytes()).hexdigest(),'size':[384,192],'derivation':'Rasterized original Bungie symbol outline, white with transparent antialiasing. No inventory thumbnail conversion.'}
manifest.write_text(json.dumps(sources,indent=2))
print('Installed Bungie Sunshot/Sweet Business silhouettes and official weapon-class fallbacks.')
