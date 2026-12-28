"""Adapt five source-closed A7BD CPU layers to one MC event, without installing.

Reuses the existing native shader publisher and live CPU lowering. This declares
one MC birth with source-local delay/lifetime, never an original ground-field
phase assertion or a repeated substitute for an unidentified native main layer.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import inspect
from pathlib import Path
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import prepare_solar_grenade_field_owner as helper
import publish_solar_grenade_field_layers as base
from prepare_source_candidate import read,save,ref,native

SOURCE=helper.EV/'solar_grenade_a7bd_candidate_run1'
PAIRS={'80C35731':dict(program='80C3572A',material='80C3572B',work=3),
       '80C3573C':dict(program='80C3573B',material='80C3572B',work=4),
       '80C35743':dict(program='80C3573E',material='80C35740',work=5),
       '80C3574A':dict(program='80C35744',material='80C35747',work=6),
       '80C3574C':dict(program='80C3574B',material='80C35747',work=7),
       '80C3574E':dict(program='80C3574D',material='80C330C8',work=8),
       '80C35769':dict(program='80C35763',material='80C35764',work=11)}

def replace_once(text,old,new):
    if text.count(old)!=1:raise ValueError('Shared source anchor changed: '+old[:90])
    return text.replace(old,new,1)

def scene_adapter(code):
    if 'uniform sampler2D P_t10_s1_s;'in code:
        old='texture(P_t10_s1_s,r1.xy)'
        if code.count(old)!=1:raise ValueError('35747 exact depth consumer changed')
        changed=code.replace(old,'NativeMcOpaqueDepthXYW(r1.xy)',1).replace('uniform sampler2D P_t10_s1_s;',
            'uniform sampler2D P_t10_load;\nvec4 NativeMcOpaqueDepthXYW(vec2 uv);',1)
        changed+='''
// Explicit MC actual opaque-depth mapping. Four original outputs remain.
vec4 NativeMcOpaqueDepthXYW(vec2 uv){
 float d=texture(P_t10_load,uv).x;
 float clipW=1.0/(P_cb2[0].x+d*P_cb2[0].y);
 return vec4(clipW,clipW,0.0,1.0);
}
'''
        return changed,dict(mode='MC_primary_target0_actual_opaque_depth',source_depth_read=old,
            MC_consumed_outputs=[0],source_four_outputs_preserved=True,native_multilayer_compositor_restored=False,
            depth_mapping='actual copied opaque depth -> clip-w xy,w1; native depth comparisons retained',generated_textures=0)
    if 'P_t11_'not in code and 'P_t13_'not in code:
        return code,dict(mode='source_has_no_additive_scene_environment',source_body_changed=False)
    # Only3572B uses the same established separable environment pattern. Its
    # fog-only row is108; the depth-coordinate computations precede the block.
    source=inspect.getsource(base.disable_additive_environment)
    if source.count('(?:100|109)')!=2:raise ValueError('Shared fog row dependency changed')
    source=source.replace('(?:100|109)','(?:108)')
    namespace=dict(vars(base));exec(compile(source,__file__+'::scene_adapter','exec'),namespace)
    changed,proof=namespace['disable_additive_environment'](code)
    proof['shader_family']='80C3572B own native PS'
    return changed,proof

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,default=SOURCE/'runtime_candidate_run1');args=ap.parse_args()
    mrt_sources={read(SOURCE/f'cpu/{tag}/decoded.json')['source_sha256']for tag in ['80C35744','80C3574B']}
    namespace=dict(vars(base));namespace.update(PAIRS=PAIRS,SOURCE=SOURCE,MRT_SOURCES=mrt_sources,disable_additive_environment=scene_adapter)
    # The five programs have no unresolved CPU birth read. Do not seed unused
    # Generic1.Z as older, unrelated own layers required.
    lowering=inspect.getsource(base.lower_cpu)
    lowering=replace_once(lowering,"        machine.supply(5,1,(2,),(1,),'Explicit MC initial Generic1.Z; original producer unknown')\n",
        "        if program['source_sha256']in MRT_SOURCES:machine.supply(5,1,(2,),(1,),'Explicit MC initial Generic1.Z; source producer unknown')\n")
    exec(compile(lowering,__file__+'::shared_live_lowering','exec'),namespace)
    publication=inspect.getsource(base.publish)
    publication=replace_once(publication,"own=read(EV/'solar_grenade_sustain_candidate_run1/source_candidate_run2/owned_particle_dependencies.json')","own=read(SOURCE/'item_owned_inventory.json')")
    publication=replace_once(publication,"source_nodes=own['source_sequence']['nodes']","source_nodes=own['nodes']")
    publication=replace_once(publication,"folder=EV/f'solar_element_materials_run1/materials/{tag}'","folder=SOURCE/f'material_stage_run1/materials/{tag}'")
    # Replaces the three exact references to this batch's decoded source.
    decoded_old="EV/f'solar_element_cpu_programs_run3/{program_tag}/decoded.json'"
    if publication.count(decoded_old)!=3:raise ValueError('Decoded-source reference count changed')
    publication=publication.replace(decoded_old,"SOURCE/f'cpu/{program_tag}/decoded.json'")
    publication=replace_once(publication,"or material['native_outputs']['zero_alpha_registers']",'')
    publication=replace_once(publication,"material['native_outputs']['targets']!=[0]","material['native_outputs']['targets']not in ([0],[0,1,2,3])")
    publication=replace_once(publication,"blend=state['blend']['BlendDesc'][0]",
        "blend=state['blend']['BlendDesc'][0] if state['blend'] else dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1) # explicit MC target0-only blend; unknown source state retained")
    publication=replace_once(publication,"if slot in [11,13,20,21]:continue","if slot in [10,11,13,20,21]:continue")
    publication=replace_once(publication,"cpu.material_interface(EV,tag)","cpu.material_interface(EV,tag,[SOURCE/'material_stage_run1/materials'])")
    publication=replace_once(publication,"mc_generic_lane_overrides={'1':{'3':1.0}}","mc_generic_lane_overrides={'0':{'1':1.0}}")
    publication=replace_once(publication,"output='source_color_native_alpha'","output='source_color_original_ps'")
    publication=replace_once(publication,"sequence='80C3474F',wrapper='80A5A74D'","sequence='80C3576A',wrapper='80A5A7BD'")
    publication=replace_once(publication,"f'E:/A2/solar_element_inputs_20261013_run1/raw/{program_tag}.bin'","f'E:/A2/solar_grenade_a7bd_inputs_20261013_run1/raw/{program_tag}.bin'")
    publication=replace_once(publication,"profile_path='native_skills/vfx/solar_grenade_core_profiles.json'","profile_path='native_skills/vfx/solar_grenade_source_event_profiles.json'")
    publication=replace_once(publication,"source_reference=ref(EV/'solar_grenade_sustain_candidate_run1/source_candidate_run2/owned_particle_dependencies.json')","source_reference=ref(SOURCE/'item_owned_inventory.json')")
    exec(compile(publication,__file__+'::shared_publication','exec'),namespace)
    namespace['publish'](argparse.Namespace(out=args.out,particle=None,install=False))
    resources=args.out/'resources/assets/destiny2mod';pp=resources/'native_skills/vfx/solar_grenade_source_event_profiles.json';profile=read(pp)
    # Two independent CPU programs share exact material3572B. Keep both source
    # work proofs; publish a unique material object with one original shader.
    unique={}
    for material in profile['materials']:
        if material['tag']in unique:
            unique[material['tag']]['source_evidence'].setdefault('additional_own_works',[]).append(material['source_evidence']['work'])
        else:unique[material['tag']]=material
    profile['materials']=list(unique.values())
    for material in profile['materials']:
        source_material=read(SOURCE/f'material_stage_run1/materials/{material["tag"]}/material.json')
        if material['tag']=='80C35747':
            material['output']='source_color_mc_primary_target';material['source_native_outputs']=[0,1,2,3]
            material['mc_generic_lane_overrides']={'1':{'3':1.0}}
            material['MC_compositor']=dict(mode='single_opaque_depth_primary_target0',consumed_outputs=[0],unused_outputs=[1,2,3],
                native_multilayer_compositor_restored=False,MC_premultiplied_blend=[2,6,1,2,6,1],original_blend_binding_unknown=True,
                P_cb2_rows=6,MC_cb2_row0='actual near/far depth decode constants',MC_cb2_row5_X=1.,row5_role='MC scene gate; supplied depth.w=1')
            material['sampler_count']+=1
            jp=resources/'shaders/core'/(material['shader'].split(':')[1]+'.json');shader=read(jp);shader['samplers'].append(dict(name='P_t10_load'));save(jp,shader)
        else:material['output']='source_color_additive'if source_material['native_outputs']['zero_alpha_registers']else'source_color_native_alpha'
    owner=read(SOURCE/'item_owned_inventory.json');nodes={n['index']:n for n in owner['nodes']if n['group']=='work'}
    for binding in profile['bindings']:
        config=PAIRS[binding['particle']];work=nodes[config['work']]
        binding.update(mc_repeat_source_lifetime=False,mc_birth_window_seconds=0.,mc_birth_count=1,mc_delay_seconds=work['start'],
            source_work_tag=work['name_hash'],source_work_index=work['index'],source_work_offset=work['offset'],source_sequence='80C3576A',
            source_work_duration_seconds=work['configured_duration'],source_phase_verified=False,source_count_verified=False,
            MC_mapping='actual MC field_start -> owned A7BD creation candidate; native phase/selection unverified',
            MC_policy='one source-life particle at source-local work delay; no repeated birth or field-subject claim; real field_stop clears immediately')
    profile['mc_adaptations']=dict(scope='7 A7BD own CPU layers,5 unique original materials',native_phase_and_count_verified=False,
        source_sequence='80C3576A',source_wrapper='80A5A7BD',MC_event='field_start',repeat_policy='single birth only; original source delay/life retained',
        additive_scene_environment='3572B separable t11/t13 term explicitly disabled; exact block archived; no substitute texture',
        visibility='Missing material Generic0.Y or Generic1.W and Particle77 receive explicit MC1;44/4B also need source-missing initialGeneric1.Z=MC1; no known CPU equation replaced',
        original_RGB_alpha_size_life_depth_preserved=True)
    profile.update(production_admitted=False,MC_run=False);save(pp,profile)
    for program in profile['programs']:
        sp=resources/program['resource'].split(':')[1];stream=read(sp)
        stream['MC_adapters'].pop('initial_Generic1_Z',None);stream['MC_adapters'].pop('Generic1_W',None)
        if program['tag']in ['80C35744','80C3574B']:
            stream['MC_adapters']['initial_Generic1_Z']=1.
            stream['MC_adapters']['Generic1_W']='explicit MC layer visibility1; source CPU leaves this material lane unwritten'
        else:stream['MC_adapters']['Generic0_Y']='explicit MC layer visibility1; source CPU leaves this material lane unwritten'
        stream['MC_adapters']['phase_assignment']='MC event adaptation only; native original phase unverified'
        save(sp,stream);program['sha256']=ref(sp)['sha256']
    save(pp,profile)
    receipt=read(args.out/'receipt.json');receipt.update(materials=len(profile['materials']),programs=len(profile['programs']),bindings=len(profile['bindings']),production_modified=False,production_admitted=False,
        reused_shared_publisher=ref(base.__file__),adapter_tool=ref(__file__),source_event_single_birth=True,source_phase_verified=False)
    receipt['files']=[dict(path='src/main/resources/assets/destiny2mod/'+p.relative_to(_project_path(Path(native(resources)))).as_posix(),sha256=ref(p)['sha256'],bytes=p.stat().st_size)
        for p in sorted(_project_path(Path(native(resources))).rglob('*'))if p.is_file()]
    receipt['resources']=len(receipt['files']);save(args.out/'receipt.json',receipt)
    print(dict(receipt=str(args.out/'receipt.json'),sha256=ref(args.out/'receipt.json')['sha256'],resources=receipt['resources'],materials=len(profile['materials']),programs=len(profile['programs']),bindings=len(profile['bindings']),installed=False))
if __name__=='__main__':main()
