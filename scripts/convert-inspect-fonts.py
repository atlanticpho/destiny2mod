"""Convert Charm CFF outlines to Minecraft-compatible TrueType (offline asset build)."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json, hashlib
from pathlib import Path
from fontTools.ttLib import TTFont
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.pens.cu2quPen import Cu2QuPen
from fontTools import subset

root=_project_path(Path(__file__)).resolve().parents[1]
assets=_project_path(root/'src/main/resources/assets/destiny2mod')
chars=set(range(32,256))
for folder in ['src/main/java','src/main/resources']:
    for p in (_project_path(root/folder)).rglob('*'):
        if p.suffix in ('.java','.json'):
            text=p.read_text(encoding='utf-8',errors='replace')
            chars.update(ord(c) for c in text)
            # API imports often store Chinese as JSON \u escapes. Scan decoded
            # string values too; otherwise new weapon/perk names silently fall
            # back to Minecraft's smaller glyphs inside a single title.
            if p.suffix=='.json':
                def strings(value):
                    if isinstance(value,str):chars.update(map(ord,value))
                    elif isinstance(value,dict):
                        for key,item in value.items():strings(key);strings(item)
                    elif isinstance(value,list):
                        for item in value:strings(item)
                try:strings(json.loads(text))
                except ValueError:pass
records=json.loads((_project_path(root/'docs/ui-asset-sources.json')).read_text(encoding='utf-8'))
for record in records:
    if not record['source'].endswith('.otf'): continue
    source=_project_path(Path(record['source'])); old=_project_path(root/record['target']); target=old.with_suffix('.ttf')
    font=TTFont(source)
    selected=chars | set(font.getBestCmap()) if source.name.startswith("notosanssc") else chars
    sub=subset.Subsetter();sub.populate(unicodes=selected);sub.subset(font)
    glyphset=font.getGlyphSet();order=font.getGlyphOrder();glyphs={}
    for name in order:
        pen=TTGlyphPen(glyphset)
        glyphset[name].draw(Cu2QuPen(pen,1.0,reverse_direction=True))
        glyphs[name]=pen.glyph()
    fb=FontBuilder(font['head'].unitsPerEm,isTTF=True)
    fb.setupGlyphOrder(order);fb.setupCharacterMap(font.getBestCmap());fb.setupGlyf(glyphs)
    fb.setupHorizontalMetrics(font['hmtx'].metrics)
    fb.setupHorizontalHeader(ascent=font['hhea'].ascent,descent=font['hhea'].descent)
    fb.setupNameTable({'familyName':'D2 Inspect '+target.stem,'styleName':'Regular'})
    fb.setupOS2(sTypoAscender=font['OS/2'].sTypoAscender,sTypoDescender=font['OS/2'].sTypoDescender,usWinAscent=font['OS/2'].usWinAscent,usWinDescent=font['OS/2'].usWinDescent)
    fb.setupPost();fb.setupMaxp();fb.save(target)
    record['target']=str(target.relative_to(root));record['sha256']=hashlib.sha256(target.read_bytes()).hexdigest()
    record['conversion']='CFF to quadratic TrueType, 1 font-unit error; full source Chinese coverage; Latin subset from project Java/JSON'
    print(target.name,len(order),flush=True)
(_project_path(root/'docs/ui-asset-sources.json')).write_text(json.dumps(records,ensure_ascii=False,indent=2),encoding='utf-8')
for p in (assets/'font').glob('inspect*.json'):
    p.write_text(p.read_text(encoding='utf-8').replace('.otf','.ttf'),encoding='utf-8')
