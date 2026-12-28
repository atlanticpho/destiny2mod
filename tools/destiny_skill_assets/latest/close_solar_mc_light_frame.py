"""Freeze the MC light adapter source and its owned-resource dependencies.
Only reads/decodes source records and hashes files. No formulas or shaders run.
"""
from pathlib import Path
import hashlib,json,re,struct

ROOT=Path(__file__).resolve().parents[3]
JAVA=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
ASSETS=ROOT/'src/main/resources/assets/destiny2mod/native_skills/solar_full/source_run6'
OUT=Path('E:/A2/solar_mc_light_frame_20261014_run3')
def pin(path):
    path=Path(path);raw=path.read_bytes()
    return dict(path=str(path),bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())
def main():
    OUT.mkdir(parents=True,exist_ok=True)
    catalog=json.loads((ASSETS/'catalog.json').read_text())
    rows=[]
    for line in (JAVA/'NativeSolarWork33Sources.java').read_text().splitlines():
        if 'new NativeSolarWork33.Definition(' not in line:continue
        head=re.search(r'Definition\(0x([0-9A-F]+),(\d+),(\d+),0x([0-9A-F]+)',line)
        values=re.findall(r'bytes\("([0-9a-f]+)"\)',line)
        data=bytes.fromhex(values[-1])
        rows.append(dict(sequence=head[1],work=int(head[2]),definition=head[4],
                         raster=f'{struct.unpack_from("<I",data,0xd0)[0]:08X}',
                         compute=f'{struct.unpack_from("<I",data,0xe0)[0]:08X}',
                         parameters=[f'{struct.unpack_from("<I",data,at)[0]:08X}'for at in (0xe8,0xec)],
                         original_sha256=hashlib.sha256(data).hexdigest()))
    mats=sorted({r[k]for r in rows for k in ('raster','compute')}|{'80C0D1F5','80C0D1F1'})
    stage_refs=[dict(material=s['material'],stage=s['stage'],shader=s['material_stage']['shader'])
                for s in catalog['stages'] if s['material'] in mats]
    report=dict(item=2216698406,tool=pin(__file__),works=rows,work_count=len(rows),
        definition_count=len({r['definition']for r in rows}),stages=stage_refs,
        java=[pin(JAVA/(x+'.java'))for x in ['NativeSolarMcLightFrame','NativeSolarMcLightRenderer',
              'NativeSolarLightGridFrame','NativeSolarGrenadeSourceLighting','NativeSolarLightView','NativeSolarWork33Sources']],
        source_catalog=pin(ASSETS/'catalog.json'),
        scene={key:pin(ASSETS/'scene'/f'{key}.json')for key in ['lightGridPipeline','lightGridScope','frameScopes','renderStates']},
        source_chain=['Work33 routes, source normalized clock and envelope',
            '19000A0 actual source scalar/matrix inputs; E8 and EC original parameters',
            'owned raster VS/PS two outputs and same-light compute',
            'D1F5 cascade blend then D1F1 signed four-coefficient SH encode'],
        mc_facilities=dict(surface_probe='32x32 source-world XYZ reconstructed from actual MC hardware depth; W encodes projected half-cell radius, negative for sky',
            multiple_casts='Each Group uses its actual registry/viewer/cast camera; poses shift to one stable common Space. All lights accumulate before one grid resolve.',
            separate_surface_raster='prepareGrid samples lights and resolves once. raster reuses GridResult, re-reads actual surface resources and only clears/draws two viewport MRTs. Root can publish mesh stage0 between these calls.',
            innermost_grid_cell='one MC block converted by shared Space',cascades=4,
            unsigned_volumes='3 x192x32x65 R32UI',resolved_volumes='3 x32x32x65 RGBA16F',
            visible_output='2 full-viewport RGBA16F additive diffuse/specular contributions',
            raster_geometry='full-screen triangle; original pixel attenuation/cookie retained',
            additional_view_distance_fade=1,
            ambient_scene='MC scene is retained; no original ambient/sky registry recreated'),
        source_only=True,compiled=False,shader_compiled=False,expressions_executed=False,
        native_executed=False,VM_run=False,GL_run=False,MC_run=False,complete_skill=False,
        remaining=['Whole-frame caller publishes mesh stage0 surface before raster and consumes returned MRT and SH products','Whole-skill verification gate remains closed'])
    path=OUT/'report.json';path.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(path),works=len(rows),definitions=report['definition_count']),ensure_ascii=False))
if __name__=='__main__':main()
