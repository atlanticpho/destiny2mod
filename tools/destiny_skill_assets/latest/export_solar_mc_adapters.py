"""Build explicit Minecraft TFX adapters from shader-active native CB lanes.

Generic26 -> valid CPU bank5 lanes and Particle27/77 -> MC visibility are
deliberate MC mappings, not claims of recovered original extern ABI. Unread
TFX lanes retain original static CB bytes; missing live values cause errors.
"""
from pathlib import Path
import argparse
from collections import Counter
import json
import re

from export_solar_batch_materials import EV,ROOT,read,save,text,ref,data,copy
import solar_tfx_bindings as tfx


def shader_reads(code):
    result={};body=code[code.index('void d2Native'):]
    for uniform,index,swizzle in re.findall(r'([VP]_cb\d+)\[(\d+)\](?:\.([xyzw]+))?',body):
        lanes=set('xyzw'.index(c) for c in swizzle) if swizzle else set(range(4))
        result.setdefault(uniform,{}).setdefault(int(index),set()).update(lanes)
    if re.search(r'[VP]_cb\d+\[(?!\d+\])',body):raise ValueError('Dynamic CB index requires explicit full-array liveness review')
    return {k:{str(i):sorted(lanes) for i,lanes in v.items()} for k,v in result.items()}


def dependencies(expr,lanes,requirements):
    op=expr['op']
    if op=='constant':return
    if op=='input':
        key=tfx.input_key(expr);used=[0] if expr['kind']=='float' else lanes
        requirements.setdefault(key,set()).update(used);return
    if op=='swizzle':return dependencies(expr['arg'],[expr['components'][lane] for lane in lanes],requirements)
    if op=='merge':
        n=expr['count'];dependencies(expr['args'][0],[lane for lane in lanes if lane<n],requirements);dependencies(expr['args'][1],[lane-n for lane in lanes if lane>=n],requirements);return
    for arg in expr.get('args',[]):dependencies(arg,lanes,requirements)
    if 'arg'in expr:dependencies(expr['arg'],lanes,requirements)


def live_outputs(native,program,reads):
    uniform='V_cb'+str(native['buffer_slot']) if native['stage_name']=='Vertex' else 'P_cb'+str(native['buffer_slot'])
    requirements={};outputs=[]
    for row,out in program['outputs'].items():
        index=int(row)
        if out['type']=='mat4':
            needed={str(i):reads.get(uniform,{}).get(str(index+i),[]) for i in range(4)}
            if any(needed.values()):
                key=tfx.input_key(out['expression']);requirements[key]=set(range(16));outputs.append(dict(row=index,type='mat4',expression=out['expression'],live_matrix_rows=needed))
        else:
            lanes=reads.get(uniform,{}).get(row,[])
            if lanes:
                dependencies(out['expression'],lanes,requirements)
                outputs.append(dict(row=index,type='vec4',expression=out['expression'],live_lanes=lanes,
                    lane_expressions={str(lane):tfx.base.prune_vector_lanes(dict(op='swizzle',components=[lane]*4,arg=out['expression'])) for lane in lanes}))
    return outputs,{k:sorted(v) for k,v in requirements.items()}


def inputs_from_sample(required,sample,explicit=None,visibility=1.):
    explicit=explicit or {};inputs={};bank5={v['register']:v for v in sample['bank5_vectors']}
    for key,lanes in required.items():
        if key in explicit:inputs[key]=explicit[key];continue
        if key=='27:77:float':inputs[key]=visibility;continue
        if key=='27:71:float':
            # Explicit MC single-birth initial fade control; callers may supply
            # a different phase. The native field producer is not recovered.
            inputs[key]=0.;continue
        if key=='26:0:vec4' and lanes==[1]:
            # Every one of the current 62 programs consumes only this Y lane
            # as the VS opacity/visibility gate. CPU bank5 never writes Y.
            # This is an explicit MC provider, not an inferred native field.
            inputs[key]=[0.,visibility,0.,0.];continue
        if key.startswith('26:') and key.endswith(':vec4'):
            index=int(key.split(':')[1]);row=bank5.get(index)
            if row is None:raise ValueError(f'{key}: no CPU bank5 register {index}')
            missing=[lane for lane in lanes if not row['valid_lanes'][lane]]
            if missing:raise ValueError(f'{key}: missing live CPU bank5 lanes {missing}')
            # Invalid lanes are unused by every selected source output. They are
            # inert evaluation padding, never accepted as live input providers.
            inputs[key]=row['vector'];continue
        raise ValueError('Explicit MC provider still required: '+key)
    return inputs


def bind_live(profile,sample,explicit=None,visibility=1.):
    result={}
    for stage,contract in profile['stages'].items():
        inputs=inputs_from_sample(contract['required_inputs'],sample,explicit,visibility)
        rows=[row[:] for row in contract['source_static_rows']]
        for output in contract['live_tfx_outputs']:
            index=output['row']
            if output['type']=='mat4':
                matrix=tfx.rows4(inputs[tfx.input_key(output['expression'])])
                for r,lanes in output['live_matrix_rows'].items():
                    for lane in lanes:rows[index+int(r)][lane]=matrix[int(r)][lane]
            else:
                for lane,expr in output['lane_expressions'].items():rows[index][int(lane)]=tfx.f32(tfx.base.evaluate(expr,inputs)[0])
        if contract['material_uniform']in profile['registerArrays']:
            count=profile['registerArrays'][contract['material_uniform']]
            if len(rows)<count:raise ValueError('Source static CB does not cover shader declared rows')
            result[contract['material_uniform']]=[v for row in rows[:count] for v in row]
    return result


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source',type=Path,default=EV/'solar_tfx_bindings_run3')
    parser.add_argument('--out',type=Path,default=EV/'solar_mc_adapters_run2')
    parser.add_argument('--bind-profile',type=Path)
    parser.add_argument('--sample-json',type=Path)
    parser.add_argument('--explicit-inputs',type=Path)
    parser.add_argument('--visibility',type=float,default=1.)
    args=parser.parse_args()
    if args.bind_profile:
        values=bind_live(read(args.bind_profile),read(args.sample_json),read(args.explicit_inputs) if args.explicit_inputs else None,args.visibility)
        if args.out.exists():raise ValueError('Output already exists')
        save(args.out,values);print(json.dumps(dict(uniforms={k:len(v)//4 for k,v in values.items()})));return
    out=args.out.resolve()
    if out.exists():raise ValueError('Never overwrite prior stage')
    out.mkdir(parents=True)
    rows=[];stream_cache={};input_counts=Counter();failed=Counter();familygroups={}
    for entry in read(args.source/'mc_publication_index.json'):
        source=read(entry['profile']['path']);tf=read(source['tfx_profile']['path']);tag=entry['material'];stages={};requirements={};static_data=[]
        for stage,sr in source['stages'].items():
            original=tf['source_material']['stages'][stage];prefix='V' if stage=='Vertex' else 'P';native=dict(original,stage_name=stage)
            shader=data(sr['file']['path']).decode('utf8');reads=shader_reads(shader);outputs,required=live_outputs(native,tf['programs'][stage],reads)
            for key,lanes in required.items():requirements.setdefault(key,set()).update(lanes);input_counts[key]+=1
            stages[stage]=dict(material_uniform=prefix+'_cb'+str(original['buffer_slot']),source_static_rows=original['cbuffer'],
                live_tfx_outputs=outputs,required_inputs=required,source_shader_cb_reads=reads,resource_bindings=tf['programs'][stage]['bindings'])
        configs={}
        for key,lanes in requirements.items():
            if key=='27:77:float':configs[key]=dict(mode='mc_visibility_multiplier',value=1.,source_field_meaning_confirmed=False)
            elif key=='27:71:float':configs[key]=dict(mode='mc_single_birth_fade_control',value=0.,source_field_meaning_confirmed=False,
                source_formula='TFX threshold=.3-1.301*input; VS gate=saturate(3.333333*(1+threshold-fract(.28*birthOrdinal)))',
                configured_MC_birth_ordinal=0,override='explicit input map may supply runtime fade control')
            elif key=='26:0:vec4' and lanes=={1}:configs[key]=dict(mode='mc_visibility_multiplier_y',value=1.,required_lanes=[1],unused_lanes='not consumed; inert evaluation padding only',source_field_meaning_confirmed=False,
                source_formula_role='source VS opacity gate: source Particle77 * Generic0.y, sometimes multiplied by source near/far fade; bank5 reg0.y is not initialized')
            elif key.startswith('26:')and key.endswith(':vec4'):configs[key]=dict(mode='mc_cpu_bank5_same_index',register=int(key.split(':')[1]),required_lanes=sorted(lanes),missing_live_lanes='error',source_engine_ABI_recovered=False)
            elif key in ('global_channel:37','global_channel:41'):configs[key]=dict(mode='mc_runtime_fog',MC_runtime_provider='source-unit fog start vec4' if key.endswith(':37') else 'source-unit fog range vec4',
                source_formula='CB row.xy = (1/(channel41+0.001), -channel37/(channel41+0.001))',missing_provider='error',source_field_meaning_confirmed=False)
            elif key=='8:0:mat4':configs[key]=dict(mode='mc_runtime_actor_rigid_matrix',native_rows=4,source_field_meaning_confirmed=False,missing_provider='error')
            else:configs[key]=dict(mode='explicit_provider_required',source_field_meaning_confirmed=False)
        profile=dict(schema=1,material=tag,source_publication_profile=entry['profile'],registerArrays=source['registerArrays'],stages=stages,MC_adapter_inputs=configs,
            original_TFX_and_shader_arithmetic_retained=True,source_ABI_meaning_claimed=False,dead_dynamic_lanes='retain source static row; no missing live provider replaced',
            source_stages=source['stages'],render_states=source['render_states'],source_vertex_inputs=source['source_vertex_inputs'],
            external_uniform_arrays={k:v for k,v in source['registerArrays'].items() if k not in [s['material_uniform'] for s in stages.values()]},
            production_admitted=False,MC_run=False)
        success=[];bad=[]
        for cp in source['closed_cpu_programs']:
            path=cp['stream']['path']
            if path not in stream_cache:stream_cache[path]=read(path)
            stream=stream_cache[path];error=None;samplecount=0
            try:
                for variant in stream['variants']:
                    for sample in variant['samples']:bind_live(profile,sample);samplecount+=1
            except Exception as exc:error=str(exc)
            record=dict(program=cp['program'],particles=cp['particles'],stream=cp['stream'],samples_checked=samplecount,material_parameter_adapter_closed=error is None,error=error)
            (bad if error else success).append(record)
            if error:failed[error]+=1
        profile['cpu_material_parameter_closed']=success;profile['cpu_material_parameter_blocked']=bad
        # Preserve full original external scene consumption formulas by shader
        # identity. These are candidate visibility/fog/compositor roles only.
        ps=data(source['stages']['Pixel']['file']['path']).decode('utf8')
        external=sorted(set(int(re.search(r'\d+',p['source_texture'])[0]) for p in source['stages']['Pixel']['native_samplers_and_textures'] if not p['texture']))
        loads=source['stages']['Pixel']['texture_loads']
        signedrg=bool(re.search(r'o\d+\.zw\s*=\s*vec2\(0,0\)',ps)) or ('vec4(1,1,-1,-1)'in ps)
        profile['output_domain']=dict(single_target=source['single_target'],MRT_targets=[int(i) for i in re.findall(r'layout\(location=(\d+)\) out',ps)],
            candidate_signed_RG_encoding=signedrg,direct_color_admission=False if signedrg else None,
            native_outputs_preserved=True,consumer_role_confirmed=False)
        key=source['stages']['Pixel']['native_shader']['sha256'];familygroups.setdefault(key,dict(materials=[],source_dxbc=source['stages']['Pixel']['native_shader'],source_function=source['stages']['Pixel']['file'],external_texture_slots=external,texture_loads=loads,
            t20_t21_consumption='See unchanged source shader: actual final multiplicative screen/distance visibility; MC provider or explicit bypass adapter must preserve/document this boundary; no generated white texture is an original asset'))['materials'].append(tag)
        save(out/'materials'/tag/'adapter_profile.json',profile)
        rows.append(dict(material=tag,profile=ref(out/'materials'/tag/'adapter_profile.json'),closed_programs=[r['program'] for r in success],blocked_programs=bad,
            single_target=entry['single_target'],initial_blend_class=entry['initial_blend_class'],source_external_resources_closed=entry['no_unresolved_resource_bindings'],candidate_signed_RG_encoding=signedrg,
            required_inputs={k:sorted(v) for k,v in requirements.items()},production_admitted=False))
    save(out/'index.json',rows);save(out/'shader_consumption_groups.json',list(familygroups.values()))
    receipt=dict(schema=1,source=ref(args.source/'batch_receipt.json'),materials=len(rows),closed_material_parameters=sum(bool(r['closed_programs'])for r in rows),
        closed_program_material_pairs=sum(len(r['closed_programs']) for r in rows),blocked_program_material_pairs=sum(len(r['blocked_programs'])for r in rows),input_families=dict(input_counts),failures=dict(failed),
        visibility_adapter=1.,Generic_adapter='Generic0.y explicit MC visibility where only Y is live; remaining Generic fields CPU bank5 same index with valid live lanes',production_admitted=0,MC_run=False,tool=ref(__file__))
    save(out/'batch_receipt.json',receipt);copy(Path(__file__),out/'tools'/Path(__file__).name)
    print(json.dumps(receipt,ensure_ascii=False))


if __name__=='__main__':main()
