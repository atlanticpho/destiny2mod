"""Read-only source ownership and installed-resource closure audit."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json
from pathlib import Path
from recluse_current_dye_resources import ROOT,SOURCE,WEAPON,SLUG,read,digest
from source_dye_materials import vertex_slot,base_metallic_scale_bias
from source_dye_recipes import PROGRAMS

def main():
    resource=_project_path(ROOT/'src/main/resources');out=_project_path(ROOT/'build/recluse-dye-current-20261009');out.mkdir(exist_ok=True)
    plan=read(SOURCE.parent/'converted/material_plan.json');manifest=read(resource/WEAPON/(SLUG+'.dye.json'))
    stage=next(r for r in read(SOURCE/'materials/materials.json') if r['material']=='80CF83A7')['stages']['Pixel']
    pixel=SOURCE/'materials/80CF83A7_Pixel.bin';identity=digest(pixel);recipe=PROGRAMS[identity]
    ps=(SOURCE/'materials/80CF83A7_Pixel.hlsl').read_text(encoding='utf-8-sig')
    vs=(SOURCE/'materials/80CF83A7_Vertex.hlsl').read_text(encoding='utf-8-sig')
    assert 'r0.w = (int)r0.w & 7;' in vs and 'o2.w = 0.100000001 + r0.w;' in vs
    assert 'r0.y = (uint)v2.w;' in ps and 'mad(int4(9,9,9,9), (int4)r0.yyyy' in ps
    assert base_metallic_scale_bias(stage,ps,recipe)==[10.0,-0.225]
    generated=next(r for r in read(resource/'assets/destiny2mod/generated_weapons.json') if r['id']==SLUG)
    assert generated['rarity']=='LEGENDARY'
    dyes=read(SOURCE/'dyes.json');assert len(dyes)==3 and all(row['locked']==False for row in dyes)
    rows=[]
    for record in plan['charts']:
        part=record['part']
        if part['material']!='80CF83A7':continue
        source_model=SOURCE/'models'/(record['entity']+'.json')
        original=next(p for p in read(source_model) if p['index']==part['index'])
        # Reject stale/mutated chart geometry even if its material name matches.
        equal={key:original.get(key)==part.get(key) for key in ('vertex_indices','triangles','colour_slots','uv','uv1','uv1_provenance','material','source_part')}
        assert all(equal.values())
        chart=next(c for c in manifest['charts'] if c['rect']==record['rect'])
        assert chart['source_program']==identity and chart['base_metallic_scale_bias']==stage['cbuffer'][2][:2]
        assert len(chart['triangles'])==len(original['triangles'])
        rows.append(dict(entity=record['entity'],part=part['index'],triangles=len(part['triangles']),rect=record['rect'],
            source_model=str(source_model),source_model_sha256=digest(source_model),exact_source_fields=equal,
            slots=sorted({vertex_slot(v) for v in original['colour_slots']}),detail_uv_proof=original['uv1_provenance']))
    assert len(rows)==len(manifest['charts'])==5 and sum(r['triangles'] for r in rows)==15172
    missing=[]
    for ref in list(manifest['inputs'].values())+[t for d in manifest['default_dyes'] for t in d['textures']]+list(manifest['factory'].values()):
        namespace,name=ref.split(':',1);path=resource/'assets'/namespace/name
        if not path.exists():missing.append(str(path))
    assert not missing
    staged=read(out/'resource-stage.json');installed={k:digest(resource/k) for k in staged['files']}
    assert all(installed[k]==v['after'] for k,v in staged['files'].items())
    result=dict(status='passed',identity='The Recluse / 隐士 / inventory3354242550; player nickname 蜘蛛隐士 is not identified by this audit',
        source=str(SOURCE),pixel_sha256=identity,vertex_sha256=digest(SOURCE/'materials/80CF83A7_Vertex.bin'),
        allowed_rarity=generated['rarity'],default_dye_locks={d['channel']:d['locked'] for d in dyes},
        vertex_selector='int(normal.w*32767.0996)&7 -> VS o2.w=slot+.1 -> PS uint(v2.w) -> 9-row primary/secondary fields',
        static_owned_fields={'metallic':'t2.A * cb0[2].x + cb0[2].y','normal':'t1.xy * cb0[16].xx + cb0[16].yy',
            'material_index':'cb0[3].x+128.5, native metal gate<=.05','emission':'cb0[15].x * source mask * selected dye emissive * wear * active'},
        body_charts=rows,installed_resources=installed,
        scope='Latest own models and source material only; placement equals installed geometry contract. No historical export is a visual/equation reference.',
        remaining=['Actual Minecraft rendering/shader selection belongs to the independent client acceptance.',
            'Independent transparent/decal source programs are outside this opaque dye producer.'])
    (out/'source-closure.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf-8');print('PASS current source closure: 5 charts,15172 triangles,21 resources')
if __name__=='__main__':main()
