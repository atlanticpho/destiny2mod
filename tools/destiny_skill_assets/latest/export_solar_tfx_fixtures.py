"""One small, CPU-only parameter handoff batch; no GPU or MC replay."""
from pathlib import Path
import argparse
from collections import Counter
import json
import re

from export_solar_batch_materials import EV,read,save,ref,data,copy
from export_solar_mc_adapters import bind_live,inputs_from_sample


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--source',type=Path,default=EV/'solar_mc_adapters_run2')
    ap.add_argument('--out',type=Path,default=EV/'solar_tfx_handoff_run1')
    args=ap.parse_args();out=args.out.resolve()
    if out.exists():raise ValueError('Never overwrite evidence')
    out.mkdir(parents=True)
    index=read(args.source/'index.json');fixtures=[]
    explicit={'27:77:float':.85,'26:0:vec4':[0.,.8,0.,0.],
        'global_channel:37':[32.]*4,'global_channel:41':[64.]*4,
        '8:0:mat4':[[.8660254,0.,-.5,0.],[0.,1.,0.,0.],[.5,0.,.8660254,0.],[4.,2.,-3.,1.]]}
    for tag in ['80C32454','80A5BC08','80A5B505','80C32907']:
        row=next(r for r in index if r['material']==tag);profile=read(row['profile']['path']);publication=read(profile['source_publication_profile']['path'])
        cp=publication['closed_cpu_programs'][0];stream=read(cp['stream']['path']);sample=stream['variants'][0]['samples'][21]
        runtime=dict(explicit)
        for stage in profile['stages'].values():runtime.update(inputs_from_sample(stage['required_inputs'],sample,explicit))
        expected=bind_live(profile,sample,runtime)
        used={}
        for stage,contract in profile['stages'].items():
            uniform=contract['material_uniform']
            if uniform not in expected:continue
            used[uniform]={row:{str(lane):expected[uniform][int(row)*4+lane]for lane in lanes} for row,lanes in contract['source_shader_cb_reads'].get(uniform,{}).items()}
        fixtures.append(dict(material=tag,adapter_profile=row['profile'],source_program=cp['program'],source_stream=cp['stream'],source_sample_index=21,source_variant_index=0,
            explicit_inputs=runtime,expected_shader_used_rows=used,expected_complete_material_uniform_arrays=expected,
            native_static_rows_retained=True,source_phase='normalized lifetime sample, not native emitter schedule',
            input_values_are='Explicit MC adapter parameters plus actual CPU bank5 values; not restored native extern providers',
            float_policy='Source constants and final upload are float32; shared Python expression evaluation uses Python arithmetic. Compare Java float intermediates with absolute+relative tolerance 2e-6.'))
    save(out/'tfx_uniform_fixtures.json',fixtures)
    groups={};roles=Counter()
    for row in index:
        profile=read(row['profile']['path']);publication=read(profile['source_publication_profile']['path']);ps=data(publication['stages']['Pixel']['file']['path']).decode('utf8')
        targets=[int(i) for i in re.findall(r'layout\(location=(\d+)\) out',ps)]
        statements=re.findall(r'\b(o\d+)\.([xyzw]+)\s*=\s*([^;]+);',ps)
        signed4=any('vec4(1,1,-1,-1)' in expression for n,mask,expression in statements)
        twoRG=any(mask=='zw' and re.fullmatch(r'vec2\(0,0\)',expression.strip()) for n,mask,expression in statements)
        zeroAlpha=any(mask=='w' and expression.strip()=='0' for n,mask,expression in statements)
        role='rgba_positive_negative_split' if signed4 else 'rg_signed_pair_candidate' if twoRG else 'rgb_zero_alpha' if zeroAlpha else 'color_or_other_unconfirmed'
        roles[role]+=1
        sha=publication['stages']['Pixel']['native_shader']['sha256'];g=groups.setdefault(sha,dict(source_dxbc=publication['stages']['Pixel']['native_shader'],
            source_wrapper=publication['stages']['Pixel']['file'],materials=[],targets=targets,encoding_class=role,final_native_output_assignments=[dict(register=n,lanes=mask,expression=expression.strip()) for n,mask,expression in statements],
            original_blend_states=publication['render_states'],source_consumer_confirmed=False,as_color_admitted=False))
        g['materials'].append(row['material'])
        # Original, unchanged lines preserve actual texture consumption and
        # downstream math for review without recursively following new owners.
        lines=ps.splitlines();ranges=[]
        for i,line in enumerate(lines):
            if re.search(r'\bP_t(?:10|11|13|20|21)[_\w]*',line) and not line.lstrip().startswith('uniform'):
                ranges.append((max(0,i-4),min(len(lines),i+13)))
        selected=sorted(set(j for lo,hi in ranges for j in range(lo,hi)))
        g['source_scene_consumption_lines']=[dict(line=i+1,text=lines[i]) for i in selected]
        if 'P_t20_'in ps and 'P_t21_'in ps:g['visibility_formula']=dict(native='visibility = 1 + sample3D(t21, screenUV, sqrt(min(distance/64,1))).x * (sample2D(t20,screenUV).w - 1)',
            role='multiplicative visibility inferred from shader data flow; resource producer not recovered',
            MC_adapter_options=['bind MC scene-derived screen/distance visibility','explicitly disable optional visibility in adapter as multiplier 1, without pretending a generated white texture is native'],source_sample_locations='unchanged source lines archived above')
    save(out/'native_output_encoding_groups.json',list(groups.values()))
    receipt=dict(fixtures=len(fixtures),GPU_run=False,MC_run=False,material_groups=len(groups),encoding_classes=dict(roles),source=ref(args.source/'batch_receipt.json'),tool=ref(__file__))
    save(out/'receipt.json',receipt);copy(Path(__file__),out/Path(__file__).name);print(json.dumps(receipt))


if __name__=='__main__':main()
