"""Export frozen native TFX CB builders and Minecraft explicit-input wrappers.

Does not publish production resources, guess extern meanings, or fabricate an
emitter. Optional GPU linking checks new MC wrapper interfaces once only.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
from collections import Counter
import json
import re
import sys

from export_solar_batch_materials import ROOT,EV,read,save,text,ref,copy,data
import solar_tfx_bindings as tfx


def wrapper(code,abi,stage):
    declarations=[];call=[];assign=[];inputs=[]
    if stage=='Vertex':declarations+=['in vec3 Position;','in vec2 UV0;']
    for row in abi['signature']:
        n,typ,semantic=row['name'],row['type'],row['semantic']
        if row['output']:
            declarations.append(typ+' '+n+';');call.append(n)
            if stage=='Vertex' and semantic.startswith('SV_POSITION'):
                assign.append('gl_Position='+n+'; gl_Position.z=2.0*gl_Position.z-gl_Position.w;')
            else:
                qualifier='out '
                if stage=='Pixel':qualifier='layout(location='+re.search(r'\d+$',semantic)[0]+') out '
                declarations.append(qualifier+typ+' Native_'+semantic+';');assign.append('Native_'+semantic+'='+n+';')
        elif semantic.startswith('SV_VERTEXID'):
            # Position.x is an explicit corner ID, rather than GL buffer offset.
            call.append('uint(Position.x)')
        elif semantic.startswith('SV_InstanceID'):call.append('uint(gl_InstanceID)')
        elif semantic.startswith('SV_isFrontFace'):call.append('(gl_FrontFacing?1u:0u)')
        elif semantic.startswith('SV_POSITION'):call.append('gl_FragCoord')
        elif stage=='Vertex':
            index=int(re.search(r'\d+$',semantic)[0]);inputs.append(dict(semantic=semantic,index=index,type=typ))
            base='V_inputs['+str(index)+']';call.append(base if typ=='vec4' else base+'.'+{'float':'x','vec2':'xy','vec3':'xyz'}[typ])
        else:
            declarations.append('in '+typ+' Native_'+semantic+';');call.append('Native_'+semantic)
    if inputs:declarations.append('uniform vec4 V_inputs['+str(max(i['index'] for i in inputs)+1)+'];')
    return '#version 330\n'+code+'\n'+'\n'.join(declarations)+'\nvoid main(){'+abi['function']+'('+','.join(call)+');'+''.join(assign)+'}\n',inputs


def needed_inputs(program):
    return [dict(i,provider_key=tfx.input_key(i),native_byte_offset=i['index']*({'float':4,'vec4':16,'mat4':64}.get(i['kind'],1)) if 'index'in i else None,
                 original_field_meaning_confirmed=False) for i in program['inputs']]


def export(args):
    out=args.out.resolve()
    if out.exists():raise ValueError('Never overwrite previous source/validation evidence')
    out.mkdir(parents=True)
    datasets=[args.material_source, args.prop_material_source]
    materials={};source_records=[]
    for dataset in datasets:
        records=read(dataset/'materials/materials.json');source_records.append(ref(dataset/'source_freeze_materials.json'))
        for mat in records:
            tag=mat['material']
            if tag in materials:
                old=materials[tag][0]
                if any(old['stages'][k]['shader']!=v['shader'] for k,v in mat['stages'].items()):raise ValueError('Material source union mismatch '+tag)
            else:materials[tag]=(mat,dataset)
    decoded_rows=[];inputs=Counter();statuses=Counter();ast_by_tag={};profiles={}
    for tag,(mat,dataset) in sorted(materials.items()):
        folder=out/'materials'/tag;programs={};builders={}
        for stage,native in mat['stages'].items():
            program=tfx.decode(native);programs[stage]=program
            statuses[program['status']]+=1
            if program['opaque_binding_present']:statuses['opaque_0x57_stage']+=1
            for i in program['inputs']:inputs[tfx.input_key(i)]+=1
            builder=None;error=None
            if program['status']=='decoded':
                try:
                    p=folder/(stage+'_tfx.glsl');text(p,tfx.glsl_stage(native,program,'V' if stage=='Vertex' else 'P'));builder=ref(p)
                except Exception as exc:error=str(exc)
            save(folder/(stage+'_tfx.json'),program)
            builders[stage]=dict(builder=builder,error=error)
            decoded_rows.append(dict(material=tag,stage=stage,status=program['status'],reason=program.get('reason'),
                bindings_complete=program['binding_semantics_complete'],program=ref(folder/(stage+'_tfx.json')),builder=builder,builder_failure=error))
        ast_by_tag[tag]=programs
        profile=dict(material=tag,source_materials_index=ref(dataset/'materials/materials.json'),source_material=mat,programs=programs,
                     inputs={stage:needed_inputs(p) for stage,p in programs.items()},builders=builders,
                     runtime_providers_bound=False,original_field_meanings_bound=False,production_admitted=False)
        save(folder/'tfx_profile.json',profile);profiles[tag]=profile
    save(out/'tfx_index.json',decoded_rows)
    closed=read(args.cpu_stage/'batch_receipt.json');interfaces={r['material']:r for r in read(args.cpu_stage/'material_interfaces.json')}
    cpu_evidence=[ref(args.cpu_stage/'batch_receipt.json')]
    for extra in args.extra_cpu_stage or []:
        extra_receipt=read(extra/'batch_receipt.json');closed['rows'].extend(extra_receipt['rows']);cpu_evidence.append(ref(extra/'batch_receipt.json'))
        interfaces.update({r['material']:r for r in read(extra/'material_interfaces.json')})
    effective={m['material']:m for m in read(args.material_index)}
    for prop in read(args.prop_staged_materials/'index.json')['materials']:
        tag=prop['material']
        if tag in effective:continue
        profile_path=args.prop_staged_materials/prop['profile'];profile=read(profile_path)
        effective[tag]=dict(material=tag,profile=ref(profile_path),stages={stage:dict(translated_function=sr['translated_function'],source_dxbc=sr['original_dxbc']) for stage,sr in profile['stages'].items()})
    eligible={m for row in closed['rows'] if row['status']=='closed_CPU_stream' for m in row['interface_materials']}
    results=[];ctx=None
    if args.gpu_link:
        sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')));import moderngl;ctx=moderngl.create_standalone_context(require=330)
    for tag in sorted(eligible):
        source=effective[tag];material=read(source['profile']['path']);folder=out/'mc_wrappers'/tag;required={};stages={};register_arrays={};stage_inputs=[]
        blockers=[]
        for stage,p in ast_by_tag[tag].items():
            required[stage]=needed_inputs(p)
            if p['status']!='decoded':blockers.append(stage+' unsupported TFX '+p.get('reason',''))
            if p['opaque_binding_present']:blockers.append(stage+' opaque resource binding 0x57')
        for stage,record in source['stages'].items():
            original=material['stages'][stage];abi=original['abi'];nativecode=data(record['translated_function']['path']).decode('utf8')
            code,vinputs=wrapper(nativecode,abi,stage);suffix='vsh' if stage=='Vertex' else 'fsh';path=folder/('native_solar_'+tag.lower()+'.'+suffix);text(path,code)
            register_arrays.update({c['uniform']:c['rows'] for c in abi['cbuffers']})
            if vinputs:register_arrays['V_inputs']=max(i['index'] for i in vinputs)+1;stage_inputs=vinputs
            samplers=[]
            bindings=ast_by_tag[tag][stage]['bindings']
            for pair in abi['texture_sampler_pairs']:
                source_slot=int(re.search(r'\d+',pair['source_texture'])[0]);shader_sampler=int(re.search(r'\d+',pair['source_sampler'])[0]);binding=[b for b in bindings if b['kind']=='sampler' and b['encoded_target']&31==shader_sampler]
                matching=[tx for tx in original['texture_inputs'] if tx['slot']==source_slot]
                row=dict(pair,texture=matching[0] if len(matching)==1 else None,native_sampler_binding=binding)
                if len(binding)==1 and binding[0]['expression']['op']=='sampler':
                    source_index=binding[0]['expression']['index'];native_samplers=original['original_material_stage']['samplers'];resolved=[s for s in native_samplers if s['index']==source_index]
                    row['native_sampler']=resolved[0] if len(resolved)==1 else None
                else:row['native_sampler']=None
                if not row['texture']:blockers.append(stage+' external texture '+pair['source_texture'])
                if not row['native_sampler']:blockers.append(stage+' unresolved source sampler '+pair['source_sampler'])
                samplers.append(row)
            if abi['texture_loads']:blockers.append(stage+' original Texture.Load resource view unresolved')
            stages[stage]=dict(file=ref(path),cbuffers=abi['cbuffers'],native_samplers_and_textures=samplers,
                 texture_loads=abi['texture_loads'],native_shader=record['source_dxbc'])
        targets=material['native_outputs']['targets']
        if targets!=[0]:blockers.append('Native MRT compositor role unbound')
        blend=material['original_render_states'];description=(blend.get('blend') or {}).get('BlendDesc',[{}])[0]
        allowed=(description.get('SourceBlend'),description.get('DestinationBlend'),description.get('BlendOperation')) in [(2,6,1),(5,6,1)]
        if not allowed or blend.get('blend_enabled')is not True:blockers.append('Source blend unresolved or outside initial alpha/one-over class')
        dynamic=sorted(set(i['provider_key'] for values in required.values() for i in values))
        if dynamic:blockers.append('Explicit native TFX providers required: '+','.join(dynamic))
        sampler_names=[p['uniform'] for stage in stages.values() for p in stage['native_samplers_and_textures']]+[p['uniform'] for stage in stages.values() for p in stage['texture_loads']]
        shadername='destiny2mod:native_solar_'+tag.lower()
        save(folder/('native_solar_'+tag.lower()+'.json'),dict(vertex=shadername,fragment=shadername,attributes=['Position','UV0'],samplers=[dict(name=n) for n in sampler_names],uniforms=[]))
        programs=[dict(program=row['program'],particles=row['eligible_particles'],stream=row['stream'],lifetime_range=row['source_lifetime_range']) for row in closed['rows'] if row['status']=='closed_CPU_stream' and tag in row['interface_materials']]
        profile=dict(schema=1,material=tag,shader=shadername,vertex_format='POSITION_TEX',registerArrays=register_arrays,stages=stages,
            tfx_profile=ref(out/'materials'/tag/'tfx_profile.json'),required_tfx_inputs=required,material_parameter_buffers='Native static rows followed by exact TFX writes; no zero input substitution',
            bank1_interface=interfaces.get(tag),source_vertex_inputs=stage_inputs,closed_cpu_programs=programs,render_states=blend,
            single_target=targets==[0],initial_blend_class=allowed,no_unresolved_resource_bindings=not any('texture' in b or 'sampler' in b or '0x57' in b or 'resource view' in b for b in blockers),
            source_vertex_id='Position.x must carry explicit native corner IDs 0,1,2,3; triangle strip triangles 0,1,2 and 2,1,3; not implicit current GL baseVertex',
            coordinate_adapter='Original native VS output retained; wrapper remaps D3D clip z [0,w] to OpenGL [-w,w]. Caller supplies verified native source-frame/model/view arrays.',
            blockers=blockers,production_admitted=False,MC_run=False,native_engine_input_layout_recovered=False,
            syntax_linked=False,source_emission_rate_bound=False)
        prior_path=args.prior_wrapper_stage/'mc_wrappers'/tag/'publication_profile.json' if args.prior_wrapper_stage else None
        prior=read(prior_path) if prior_path and prior_path.exists() else None
        if prior and prior['syntax_linked'] and all(prior['stages'][s]['file']['sha256']==stages[s]['file']['sha256'] for s in stages):
            profile['syntax_linked']=True;profile['link_reused_from']=ref(prior_path)
        elif ctx:
            try:
                gl=ctx.program(vertex_shader=data(stages['Vertex']['file']['path']).decode('utf8'),fragment_shader=data(stages['Pixel']['file']['path']).decode('utf8'));gl.release();profile['syntax_linked']=True
            except Exception as exc:profile['link_error']=str(exc)
        save(folder/'publication_profile.json',profile)
        results.append(dict(material=tag,profile=ref(folder/'publication_profile.json'),programs=[p['program'] for p in programs],required_tfx_inputs=dynamic,
            single_target=profile['single_target'],initial_blend_class=allowed,no_unresolved_resource_bindings=profile['no_unresolved_resource_bindings'],
            syntax_linked=profile['syntax_linked'],link_error=profile.get('link_error'),blockers=blockers,production_admitted=False))
    save(out/'mc_publication_index.json',results)
    receipt=dict(schema=1,source_freezes=source_records,source_cpu_streams=cpu_evidence,materials=len(materials),TFX_stage_statuses=dict(statuses),
        input_families=dict(inputs),uniform_builder_count=sum(r['builder']is not None for r in decoded_rows),wrapper_materials=len(results),wrapper_linked=sum(r['syntax_linked'] for r in results),
        first_blend_single_target_resource_closed=sum(r['single_target']and r['initial_blend_class']and r['no_unresolved_resource_bindings'] for r in results),
        production_admitted=0,MC_run=False,production_changed=False,resource_binding_0x57='Shape only: one operand byte/pop one. Role unknown. Prevents admission.',
        unsupported_0x1F='TFX handler semantics unverified; do not copy particle VM opcode 0x1F',tool=ref(__file__),runtime_helper=ref(tfx.__file__))
    save(out/'batch_receipt.json',receipt)
    copy(_project_path(Path(__file__)),out/'tools'/_project_path(Path(__file__)).name);copy(_project_path(Path(tfx.__file__)),out/'tools'/_project_path(Path(tfx.__file__)).name)
    print(json.dumps(receipt,ensure_ascii=False))
    if ctx:ctx.release()


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,default=EV/'solar_tfx_bindings_run1')
    parser.add_argument('--material-source',type=Path,default=_project_path(Path('E:/A2/solar_element_materials_20261013_run2')))
    parser.add_argument('--prop-material-source',type=Path,default=_project_path(Path('E:/A2/solar_native_mips_20261013_run1')))
    parser.add_argument('--material-index',type=Path,default=EV/'solar_element_materials_report_run1/effective_material_index.json')
    parser.add_argument('--prop-staged-materials',type=Path,default=EV/'solar_batch_materials_run1')
    parser.add_argument('--cpu-stage',type=Path,default=EV/'solar_closed_cpu_streams_run1/output_run2')
    parser.add_argument('--extra-cpu-stage',type=Path,action='append')
    parser.add_argument('--gpu-link',action='store_true')
    parser.add_argument('--prior-wrapper-stage',type=Path,help='Reuse only byte-identical successfully linked wrapper pairs')
    export(parser.parse_args())


if __name__=='__main__':main()
