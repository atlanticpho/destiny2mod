"""Rasterize verified original HUD outlines; never whiten inventory thumbnails.

The common native font does not contain every modern weapon class/exotic. Only
the explicitly identified glyphs below are admitted. Missing identities remain
open rather than being assigned a visually similar glyph.
"""
import argparse, hashlib, json, shutil
from pathlib import Path
from fontTools.ttLib import TTFont
from PIL import Image, ImageDraw, ImageFont, ImageOps

ROOT=Path(__file__).resolve().parents[2]
FONT_SHA='9bf6e684856440704992bdcd6cf3412fb8e18abf3cbf595c221db961aad2b8be'
# Identity comes from the font's authored PostScript glyph names. An older
# website font's numeric codepoints must never identify a different native font.
GLYPH_NAMES={name:name for name in ('auto_rifle','pulse_rifle','scout_rifle',
    'hand_cannon','shotgun','sniper_rifle','fusion_rifle','rocket_launcher',
    'sidearm','bow','smg','grenade_launcher')}
GLYPH_NAMES.update(machine_gun='machinegun',sword='sword_heavy')


def install(font_path,output):
    font_path=Path(font_path);output=Path(output)
    raw=font_path.read_bytes()
    if hashlib.sha256(raw).hexdigest()!=FONT_SHA:raise ValueError('Original named common font SHA mismatch')
    font=TTFont(font_path);cmap=font.getBestCmap()
    codepoints={}
    for name,glyph_name in GLYPH_NAMES.items():
        candidates=[cp for cp,glyph in cmap.items() if glyph==glyph_name]
        if len(candidates)!=1:raise ValueError('Original named glyph missing/ambiguous: '+glyph_name)
        codepoints[name]=candidates[0]
    drawing_font=ImageFont.truetype(str(font_path),256)
    target=ROOT/'src/main/resources/assets/destiny2mod/textures/gui/combat'
    output.mkdir(parents=True,exist_ok=True);receipt=[]
    for name,code in codepoints.items():
        mask=Image.new('L',(2048,1024));ImageDraw.Draw(mask).text((64,64),chr(code),font=drawing_font,fill=255)
        mask=mask.crop(mask.getbbox());mask=ImageOps.contain(mask,(360,168),Image.Resampling.LANCZOS)
        alpha=Image.new('L',(384,192));alpha.paste(mask,((384-mask.width)//2,(192-mask.height)//2))
        image=Image.new('RGBA',(384,192),'white');image.putalpha(alpha)
        destination=target/(name+'.png')
        backup=output/'before'/destination.relative_to(ROOT/'src/main/resources')
        if destination.exists() and not backup.exists():
            backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(destination,backup)
        image.save(destination)
        receipt.append(dict(name=name,codepoint=f'{code:04X}',native_glyph_name=cmap[code],font_tag='80A0200C',font_sha256=FONT_SHA,
            texture=str(destination.relative_to(ROOT)),texture_sha256=hashlib.sha256(destination.read_bytes()).hexdigest(),
            method='rasterized original vector outline; no traced geometry or thumbnail conversion',size=[384,192]))
    report=dict(source_font=str(font_path),source_font_name='destiny_symbols_common.otf',glyphs=receipt,
        unresolved_classes=['linear_fusion_rifle','trace_rifle'],
        unresolved_exotics='Native common font has no dedicated playable exotic glyph names. Legacy website-font exotic aliases are not certified by this tool.',
        installed=True,client_verified=False)
    (output/'native-hud-glyph-install.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print('Installed',len(receipt),'verified original outlines; missing class/exotic assets remain listed')


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--font',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();install(a.font,a.output)
