"""Append corrected translations only for failed full-element raster stages.

The frozen original material stage remains intact. No successful shader is
recompiled and no source mip is recopied or modified. An explicit overlay index
points to the repaired stages; production admission stays false.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import importlib.util
import json
import shutil
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
spec=importlib.util.spec_from_file_location('solar_export',_project_path(ROOT/'tools/destiny_skill_assets/latest/export_solar_batch_materials.py'))
m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--base',type=Path,default=m.EV/'solar_element_materials_run1')
    ap.add_argument('--out',type=Path,default=m.EV/'solar_element_materials_repairs_run1')
    args=ap.parse_args();out=args.out.resolve();base=args.base.resolve()
    if out.exists():raise ValueError('Preserve prior repair output')
    out.mkdir(parents=True)
    sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')));import moderngl
    ctx=moderngl.create_standalone_context(require=330)
    receipt=m.read(base/'batch_receipt.json');rows=[]
    for failure in receipt['failures']:
        tag=failure['material'];stage=failure['stage']
        original=base/'materials'/tag/'source'/(stage+'.hlsl')
        source=m.data(original).decode('utf8')
        code,abi=m.translate(source,stage)
        folder=out/'materials'/tag
        m.text(folder/(stage+'.glsl'),code)
        shader=m.make_stage(code,abi,stage)
        target=folder/('stage.vert' if stage=='Vertex' else 'stage.frag')
        m.text(target,shader)
        row=dict(material=tag,stage=stage,base_failure=failure,original_source=m.ref(original),
            translated_function=m.ref(folder/(stage+'.glsl')),stage_wrapper=m.ref(target),abi=abi,
            native_nonfinite_constant='1.#INF' in source,
            nonfinite_scope='Positive infinity bit pattern preserved; D3D saturate-NaN / GLSL clamp-NaN equivalence is not verified' if '1.#INF' in source else None,
            shader_compiled=False,production_admitted=False)
        try:
            p=ctx.program(**{'vertex_shader' if stage=='Vertex' else 'fragment_shader':shader});p.release();row['shader_compiled']=True
        except Exception as exc:row['failure']=str(exc)
        m.save(folder/(stage+'_repair.json'),row);rows.append(row)
    m.copy(__file__,out/'repair_solar_material_stage.py')
    m.copy(_project_path(ROOT/'tools/destiny_skill_assets/latest/export_solar_batch_materials.py'),out/'export_solar_batch_materials.py')
    result=dict(schema=1,base_receipt=m.ref(base/'batch_receipt.json'),repaired_stages=rows,
        prior_successful_stages_recompiled=0,actual_compile_count=len(rows),compiled=sum(r['shader_compiled'] for r in rows),
        total_syntax_compiled_with_base=receipt['compiled_stages']+sum(r['shader_compiled'] for r in rows),
        mip_modified=False,production_modified=False,mc_run=False,visual_acceptance=False)
    m.save(out/'batch_receipt.json',result)
    m.save(out/'overlay_index.json',dict(base_index=m.ref(base/'index.json'),
        overlays=[dict(material=r['material'],stage=r['stage'],compiled=r['shader_compiled'],profile='materials/'+r['material']+'/'+r['stage']+'_repair.json') for r in rows]))
    print(json.dumps(dict(actual_compile_count=len(rows),compiled=result['compiled'],total_syntax_compiled_with_base=result['total_syntax_compiled_with_base'],
        failures=[r.get('failure') for r in rows if not r['shader_compiled']]),ensure_ascii=False))
    ctx.release()


if __name__=='__main__':main()
