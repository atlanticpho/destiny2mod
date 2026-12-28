"""Inventory shipped numerical counters and original ammo-responsive surfaces.

Resource facts only: a responsive colour/screen is not automatically a numeral.
No authored source constants or material assets are modified.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse, ast, hashlib, json, re

ROOT=_project_path(Path(__file__)).resolve().parents[2]
ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack')
NUMERICAL_VARIANTS={14,23,31,36,37,38,39}

def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def keys(value):
    if isinstance(value,dict):
        if value.get('op')=='input':yield str(value.get('key',''))
        for child in value.values():yield from keys(child)
    elif isinstance(value,list):
        for child in value:yield from keys(child)

def run(out):
    numeric=[];responsive=[];text=[];static=[]
    for p in sorted((ASSETS/'native').glob('*_lens.json')):
        j=read(p);slug=p.stem.removesuffix('_lens')
        graph={row['hash']:set(row.get('inputs',[])) for row in (j.get('object_graph') or {}).get('channels',[])}
        def ammo_dependency(key,seen=None):
            if key in ('32CC5402','rounds_loaded'):return True
            seen=set() if seen is None else seen
            if key in seen:return False
            seen.add(key)
            return any(ammo_dependency(x,seen) for x in graph.get(key,()))
        for layer in j.get('layers',[]):
            inputs=set(keys([layer.get('object_constants',{}),layer.get('time_constants',{})]))
            live=bool(layer.get('rounds_loaded_constants')) or any(ammo_dependency(x) for x in inputs)
            variant=layer.get('gear_variant')
            row=dict(slug=slug,material=layer.get('material'),program=layer.get('program'),variant=variant,
                     source_opaque=bool(layer.get('source_opaque')),bones=layer.get('bones',[]),
                     ammo_live=live,inputs=sorted(inputs),profile=str(p.relative_to(ROOT)),
                     mask=(layer.get('mask') or {}).get('texture'),body_views=bool(layer.get('body_views')))
            if variant in NUMERICAL_VARIANTS:numeric.append(row)
            elif live:responsive.append(row)
    for p in sorted((ASSETS/'display').rglob('*.json')):
        j=read(p)
        if j.get('text_show'):
            model=j.get('model','').split(':')[-1]
            geometry=ASSETS/'geo_models'/(model+'.json')
            bones={b['name'] for g in read(geometry).get('minecraft:geometry',[]) for b in g.get('bones',[])} if geometry.exists() else set()
            translations={k for lang in (ASSETS/'lang').glob('*.json') for k in read(lang)}
            text.append(dict(display=str(p.relative_to(ROOT)),entries=j['text_show'],
                model=str(geometry.relative_to(ROOT)),
                anchor_present={key:key in bones for key in j['text_show']},
                text_key_present={key:value.get('text') in translations for key,value in j['text_show'].items()},
                active=all(key in bones and value.get('text') in translations for key,value in j['text_show'].items())))
    for p in sorted((ASSETS/'textures').rglob('*.view.json')):
        j=read(p)
        for i,row in enumerate(j.get('emission_programs',[])):
            if any(k in ('32CC5402','rounds_loaded') for k in keys(row.get('expression',{}))):
                responsive.append(dict(kind='native_shell_emission',texture_view=str(p.relative_to(ROOT)),
                                       program_index=i,ammo_live=True,numerical_glyph_proven=False))
    for p in sorted((ASSETS/'textures').rglob('*.opaque_fallback.json')):
        j=read(p)
        if j.get('source_inventory_hash') in {int(r['slug'].removeprefix('weapon_')) for r in numeric if r['slug'].startswith('weapon_')}:
            static.append(dict(file=str(p.relative_to(ROOT)),metadata=j))
    result=dict(installed_index_count=len(list((ASSETS/'index/guns').glob('*.json'))),
                numerical_source_layers=numeric,font_text_show=text,
                other_ammo_responsive_surfaces=responsive,numeric_static_opaque_fallbacks=static,
                claims='Bytecode-identified variants 14/23/31/36/37/38/39 are source numerical glyphs. Other ammo-driven emission is listed separately and is not claimed to be a numerical counter.')
    out.parent.mkdir(parents=True,exist_ok=True);out.write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf-8')
    print('Numerical:',[(r['slug'],r['material'],r['variant'],r['ammo_live'],r['source_opaque']) for r in numeric])
    print('Font text_show:',len(text),'Other responsive:',len(responsive),'Numeric static fallbacks:',len(static))

def source_families(out):
    """Trace only materials actually selected in the installed 51 models.

    Installed source_part records are exact chart identities. When several
    historical exports contain that identity, require identical shader bytes
    rather than guessing a run by modification time. Legacy hand-authored
    meshes without source identity remain explicitly unauditable.
    """
    program_tree=ast.parse((_project_path(ROOT/'tools/weapon_pipeline/source_gear_pattern.py')).read_text(encoding='utf-8'))
    programs=next(ast.literal_eval(n.value) for n in program_tree.body if isinstance(n,ast.Assign) and any(isinstance(t,ast.Name) and t.id=='PROGRAMS' for t in n.targets))
    rows=[];numerical=[];missing=[];legacy=[];unknown_signatures=[]
    workbench=_project_path(Path('E:/A1/weapons/workbench'))
    for index in sorted((ASSETS/'index/guns').glob('*.json')):
        slug=index.stem
        data_path=ASSETS/f'data/guns/{slug}_data.json'
        data=read(data_path) if data_path.exists() else {}
        inventory=data.get('source_inventory_hash')
        geometry=ASSETS/f'geo_models/gun/{slug}_geo.json'
        if not geometry.exists():
            rows.append(dict(slug=slug,inventory=inventory,status='no_installed_geometry'));continue
        parts={}
        for g in read(geometry).get('minecraft:geometry',[]):
            for b in g.get('bones',[]):
                if not b.get('poly_mesh'):continue
                identity=b.get('source_part')
                if identity and identity.get('material'):
                    parts.setdefault(identity['material'],[]).append(identity)
        if not parts:
            row=dict(slug=slug,inventory=inventory,status='legacy_mesh_has_no_source_chart_identity',
                     claim='No source shader coverage claim; no new counter inferred from a static image.')
            rows.append(row);legacy.append(row);continue
        runs=workbench/str(inventory)/'runs'
        candidates=sorted(p for p in runs.glob('*') if (p/'source/catalog.json').exists())
        shaders=[]
        for tag,identities in sorted(parts.items()):
            paths=[]
            for root in candidates:
                for folder in ('source/materials','source/lens_effects/materials'):
                    pixel=_project_path(root/folder/(tag+'_Pixel.bin'))
                    if pixel.exists():paths.append(pixel)
            # Bounded latest-source re-export of only missing material tags
            # actually referenced by these installed charts (21 unique tags).
            fresh=out.parent/'missing-selected-materials/materials'/f'{tag}_Pixel.bin'
            if fresh.exists():paths.append(fresh)
            hashes={hashlib.sha256(p.read_bytes()).hexdigest() for p in paths}
            if len(hashes)!=1:
                record=dict(slug=slug,inventory=inventory,material=tag,source_parts=identities,
                    status='missing_exported_program' if not hashes else 'historical_program_bytes_disagree',
                    program_hashes=sorted(hashes),files=[str(p) for p in paths])
                missing.append(record);shaders.append(record);continue
            digest=next(iter(hashes));variant=programs.get(digest,(None,None))[0]
            sources=[]
            for p in paths:
                hlsl=p.with_suffix('.hlsl')
                if hlsl.exists():sources.append(hlsl)
            signature=any('3.321928' in p.read_text(encoding='utf-8-sig',errors='replace') for p in sources)
            row=dict(slug=slug,inventory=inventory,material=tag,source_parts=identities,
                pixel_sha256=digest,known_pattern_variant=variant,
                numerical_glyph=variant in NUMERICAL_VARIANTS,decimal_digit_hlsl_signature=signature,
                source_first_person_hip=any(p.get('flags',0)&1 for p in identities),
                source_first_person_ads=any(p.get('flags',0)&4 for p in identities),
                status='byte_identical_export_consensus',files=[str(p) for p in paths])
            shaders.append(row)
            if row['numerical_glyph']:numerical.append(row)
            elif signature:unknown_signatures.append(row)
        rows.append(dict(slug=slug,inventory=inventory,status='selected_installed_source_charts',materials=shaders))
    result=dict(installed_weapons=len(rows),scope='Exact installed selected geometry material identities; no package-wide scan and no run chosen by mtime.',
        weapons=rows,numerical_source_glyphs=numerical,
        unclassified_decimal_hlsl_signatures=unknown_signatures,
        missing_or_ambiguous_programs=missing,legacy_models_without_source_chart_identity=legacy,
        claim='Known original digit programs plus a decimal-place HLSL signature audit. Unknown source programs are not claimed to have been semantically decoded.')
    out.parent.mkdir(parents=True,exist_ok=True);out.write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf-8')
    print('Source audit:',len(rows),'weapons,',sum(len(x.get('materials',[])) for x in rows),'materials, numerical',[(x['slug'],x['material']) for x in numerical],
          'unclassified decimal',len(unknown_signatures),'missing/ambiguous',len(missing),'legacy',len(legacy))

if __name__=='__main__':
    ap=argparse.ArgumentParser();ap.add_argument('--out',type=Path,default=_project_path(ROOT/'build/weapon-followup-20261007/counter-iris-runtime/runtime-counter-inventory.json'))
    ap.add_argument('--source-families',action='store_true');args=ap.parse_args();run(args.out)
    if args.source_families:source_families(args.out.with_name('selected-source-counter-families.json'))
