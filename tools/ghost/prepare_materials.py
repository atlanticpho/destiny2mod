"""Stage Generalist Shell in the existing rigid mesh / PlayerGear bake workflow."""
import json,shutil,sys
from pathlib import Path
ROOT=Path('E:/A1/ghost');SOURCE=ROOT/'generalist';STAGED=ROOT/'material_work/source'
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
write=lambda p,x:p.write_text(json.dumps(x),encoding='utf-8')
STAGED.mkdir(parents=True,exist_ok=True)
for name in ['models','textures']:(STAGED/name).mkdir(exist_ok=True)
entities=['80D0E90A','80CF7110'];manifest=[];excluded=[]
for entity in entities:
    parts=read(SOURCE/entity/'mesh.json')
    for p in parts:
        if p['render_stage']!='GenerateGbuffer':excluded.append(dict(entity=entity,part=p['index'],stage=p['render_stage'],material=p['material']))
    parts=[p for p in parts if p['render_stage']=='GenerateGbuffer']
    write(STAGED/'models'/f'{entity}.json',parts);manifest.append(dict(entity=entity,parts=len(parts)))
    for p in (SOURCE/entity/'textures').glob(f'{entity}_*.png'):shutil.copy2(p,STAGED/'textures'/p.name)
for p in (SOURCE/'textures').glob('*.png'):shutil.copy2(p,STAGED/'textures'/p.name)
shutil.copy2(SOURCE/'native_shader.py',STAGED/'native_shader.py')
shutil.copy2(SOURCE/'dyes.json',STAGED/'dyes.json')
shutil.copy2(ROOT/'source/80BFC873/skeleton.json',STAGED/'skeleton.json')
write(STAGED/'catalog.json',dict(items=[dict(name='Generalist Shell',inventory_hash=1715842350,pattern=None,entities=entities)]))
write(STAGED/'models.json',manifest);write(STAGED/'excluded_custom_surfaces.json',excluded)
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
from convert import convert_geometry
from material_pipeline import prepare
convert_geometry(STAGED,ROOT/'material_work/converted','generalist',16)
prepare(ROOT/'material_work','generalist')
print('STAGED',manifest,'custom shader surfaces omitted:',excluded)
