"""Stage A7BD's exact mesh particle as one explicitly mapped MC event.

Original model buffers, material, curve and texture data are retained. Host1
clock and visibility are declared MC inputs; source dispatch is not inferred.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import inspect
import json
from pathlib import Path
import re
import struct
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import prepare_solar_grenade_field_owner as helper
import publish_solar_grenade_field_layers as base
import publish_solar_grenade_mesh_layers as mesh
from prepare_source_candidate import read,save,ref,native,copy as checked_copy

SOURCE=helper.EV/'solar_grenade_a7bd_candidate_run1'
GEOMETRY=_project_path(Path('E:/A2/solar_grenade_a7bd_geometry_20261013_run1'))
PAIRS={'80C35762':dict(program='80C3575E',material='80C3575F',work=10)}

def once(text,old,new):
    if text.count(old)!=1:raise ValueError('Shared publisher anchor changed: '+old[:100])
    return text.replace(old,new,1)

def environment(code):
    # The depth integer coordinates are before this exact separable block.
    start=code.index('  r2.xyzw = texture(P_t11_s2_s,r3.xy).xyzw;')
    end=code.index('  r0.yzw = r1.xyz * P_cb13[1].xxx + r0.yzw;',start)
    end+=len('  r0.yzw = r1.xyz * P_cb13[1].xxx + r0.yzw;')
    original=code[start:end]
    if 'texelFetch' in original or 'ivec2' in original:raise ValueError('Live depth dependency in environment block')
    changed=code[:start]+'  // MC: source additive environment term unavailable; no replacement texture.\n'+code[end:]
    fog='  r1.x = sourceSat(r1.x * P_cb0[111].x + P_cb0[111].y);'
    changed=once(changed,fog,'')
    changed=re.sub(r'(?m)^uniform sampler2D P_t(?:11|13)_[^;]+;\s*\n','',changed)
    if re.search(r'P_t(?:11|13)_',changed):raise ValueError('Unbound source environment reader remains')
    return changed,dict(mode='explicit_MC_disable_only_additive_environment_contribution',original_block=original,
        source_depth_coordinates_preserved=True,original_RGB_alpha_depth_preserved=True,generated_textures=0)

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);args=ap.parse_args()
    namespace=dict(vars(base));namespace.update(PAIRS=PAIRS,SOURCE=SOURCE,disable_additive_environment=environment)
    # host1 is only used by the source UV scroll/wander expressions. Keep the
    # equations, mapping both source clocks explicitly to elapsed MC seconds.
    symbolic=inspect.getsource(mesh.symbolic)
    symbolic=once(symbolic,"if node['index']!=0:raise ValueError('Unexpected host input')", "if node['index'] not in (0,1):raise ValueError('Unexpected host input')")
    ns=dict(vars(mesh));exec(compile(symbolic,__file__+'::symbolic','exec'),ns);namespace['symbolic']=ns['symbolic']
    lowering=inspect.getsource(base.lower_cpu)
    lowering=once(lowering,"        machine.supply(5,1,(2,),(1,),'Explicit MC initial Generic1.Z; original producer unknown')", "        machine.supply(5,4,(0,),(1,),'Explicit MC initial Generic4.X; source copies to4.W, producer unresolved')\n        machine.host_scalars[1]=0")
    exec(compile(lowering,__file__+'::lowering','exec'),namespace)
    publication=inspect.getsource(base.publish)
    changes={
      "own=read(EV/'solar_grenade_sustain_candidate_run1/source_candidate_run2/owned_particle_dependencies.json')":"own=read(SOURCE/'item_owned_inventory.json')",
      "source_nodes=own['source_sequence']['nodes']":"source_nodes=own['nodes']",
      "folder=EV/f'solar_element_materials_run1/materials/{tag}'":"folder=SOURCE/f'material_stage_run1/materials/{tag}'",
      "program['geometry_mode']!=0":"program['geometry_mode']!=1",
      "            wrapped=wrapped.replace('in vec3 NativeNormal;\\n','')\n            if stage=='Vertex':wrapped=wrapped.replace('uint(gl_VertexID)','uint(Position.x)')\n            else:":"            if stage=='Pixel':",
      "cpu.material_interface(EV,tag)":"cpu.material_interface(EV,tag,[SOURCE/'material_stage_run1/materials'])",
      "mc_generic_lane_overrides={'1':{'3':1.0}}":"mc_generic_lane_overrides={'4':{'1':1.0}}",
      "sequence='80C3474F',wrapper='80A5A74D'":"sequence='80C3576A',wrapper='80A5A7BD'",
      "f'E:/A2/solar_element_inputs_20261013_run1/raw/{program_tag}.bin'":"f'E:/A2/solar_grenade_a7bd_inputs_20261013_run1/raw/{program_tag}.bin'",
      "profile_path='native_skills/vfx/solar_grenade_core_profiles.json'":"profile_path='native_skills/vfx/solar_grenade_a7bd_mesh_candidate.json'",
      "source_reference=ref(EV/'solar_grenade_sustain_candidate_run1/source_candidate_run2/owned_particle_dependencies.json')":"source_reference=ref(SOURCE/'item_owned_inventory.json')",
      "attributes=['Position','UV0']":"attributes=['Position','UV0','NativeNormal']"
    }
    for old,new in changes.items():publication=once(publication,old,new)
    old="EV/f'solar_element_cpu_programs_run3/{program_tag}/decoded.json'"
    if publication.count(old)!=3:raise ValueError('Decoded reference count changed')
    publication=publication.replace(old,"SOURCE/f'cpu/{program_tag}/decoded.json'")
    exec(compile(publication,__file__+'::publication','exec'),namespace)
    namespace['publish'](argparse.Namespace(out=args.out,particle=None,install=False))
    resources=args.out/'resources/assets/destiny2mod';pp=resources/'native_skills/vfx/solar_grenade_a7bd_mesh_candidate.json';profile=read(pp)
    g=read(GEOMETRY/'native_geometry_inputs.json');part,=g['parts']
    if part['source_model']!='80D8A366' or part['vertex_layout_index']!=12 or part['transforms_applied'] or part['UV_flipped']:raise ValueError('Source geometry contract changed')
    vb=next(x for x in g['buffers']if x['role']=='vertex0');ib=next(x for x in g['buffers']if x['role']=='indices')
    vertices=helper.raw(vb['payload_file']);indices=helper.raw(ib['payload_file'])
    if len(vertices)!=559*32 or len(indices)!=960*6:raise ValueError('Native mesh count differs')
    # Typed loader JSON floats have decimal rounding; native payload is the
    # authoritative float32 input, so do not reconstruct bytes from the JSON.
    if max(struct.unpack('<2880H',indices))!=558:raise ValueError('Native index bounds differ')
    names={role:f'native_skills/vfx/solar_a7bd/{tag}' for role,tag in [('vertices','80d8a362_float8.bin'),('indices','80d8a365_u16.bin')]}
    checked_copy(vb['payload_file'],resources/names['vertices'],vb['payload_sha256'])
    checked_copy(ib['payload_file'],resources/names['indices'],ib['payload_sha256'])
    descriptor=dict(mode=1,vertex_count=559,triangle_count=960,index_count=2880,
      vertex_resource='destiny2mod:'+names['vertices'],vertex_sha256=vb['payload_sha256'],index_resource='destiny2mod:'+names['indices'],index_sha256=ib['payload_sha256'],
      source_cb1_rows=[part['source_model_scale'],part['source_model_translation'],part['loader_UV_transform']])
    material,=profile['materials'];material['geometry']=descriptor
    material['geometry_description']='Original80D8A366 raw float8/UInt16 buffers; original model and UV rows applied exactly once by source VS'
    material['source_evidence']['geometry']=ref(GEOMETRY/'native_geometry_inputs.json')
    binding,=profile['bindings'];binding.update(mc_repeat_source_lifetime=False,mc_birth_window_seconds=0.,source_phase_verified=False,
      MC_mapping='actual MC field_start -> owned A7BD creation candidate; native phase/selection unverified',
      MC_policy='one source-life mesh particle; no renewal; field_stop immediately clears')
    program,=profile['programs'];sp=resources/program['resource'].split(':')[1];stream=read(sp)
    stream['MC_adapters']=dict(clock_seconds='MC elapsed event seconds mapped to source host0/host1 UV equations; no native ABI claim',
      initial_Generic4_X=1,Generic4_Y='explicit MC layer visibility1; native producer unresolved',native_source_ABI_recovered=False)
    save(sp,stream);program['sha256']=ref(sp)['sha256']
    profile['mc_adaptations']=dict(scope='A7BD owned source mesh35762/CPU3575E/material3575F',native_phase_and_count_verified=False,
      repeat_policy='single original1.2s particle only',source_clock='MC elapsed seconds for source host1 UV equations',
      source_size_RGB_alpha_depth_preserved=True,source_environment='unbound additive term disabled, no replacement texture')
    profile.update(production_admitted=False,MC_run=False);save(pp,profile)
    checked_copy(GEOMETRY/'native_geometry_inputs.json',args.out/'source/geometry/native_geometry_inputs.json')
    receipt=read(args.out/'receipt.json');receipt.update(adapter_tool=ref(__file__),geometry=descriptor,source_phase_verified=False,production_modified=False,production_admitted=False)
    receipt['files']=[dict(path='src/main/resources/assets/destiny2mod/'+p.relative_to(_project_path(Path(native(resources)))).as_posix(),sha256=ref(p)['sha256'],bytes=p.stat().st_size)
      for p in sorted(_project_path(Path(native(resources))).rglob('*'))if p.is_file()]
    receipt['resources']=len(receipt['files']);save(args.out/'receipt.json',receipt)
    print(json.dumps(dict(receipt=str(args.out/'receipt.json'),resources=receipt['resources'],installed=False)))

if __name__=='__main__':main()
