"""Regenerate every whole-skill source wrapper without compiling or running it."""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from solar_particle_dxbc_source import source_canvas_wrapper


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh complete source wrapper generation required')
    a.out.mkdir(parents=True);rows=[];dormant=[];bad_referenced_samplers=[];unreferenced_non_sampler_rows=[]
    for stage in base.read(a.source)['stages']:
        abi=stage['actual_stage_register_ABI'];body=base.raw(stage['source_body']['path']).decode('utf8')
        destination=a.out/(stage['material']+'_'+stage['stage']+'.glsl')
        destination.write_text(source_canvas_wrapper(body,abi,stage['stage']),encoding='utf8')
        for row in abi['signature']:
            if not row['output']and row['name']not in abi['inputs']:
                dormant.append(dict(material=stage['material'],stage=stage['stage'],row=row))
        active={r['expression']['index']for r in stage['original_resource_binding_order']if r['expression'].get('op')=='sampler'}
        for sampler in stage['explicit_original_sampler_states']:
            if sampler['filter']not in [0,20,21]:
                record=dict(material=stage['material'],stage=stage['stage'],source_row=sampler)
                (bad_referenced_samplers if sampler['index']in active else unreferenced_non_sampler_rows).append(record)
        converted=dict(stage);converted['source_canvas_wrapper']=base.ref(destination);rows.append(converted)
    if bad_referenced_samplers:raise ValueError('Actual TFX sampler descriptor unresolved')
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source=base.ref(a.source),stages=rows,
        dormant_signature_rows_not_bound=dormant,actual_TFX_sampler_missing=bad_referenced_samplers,
        unconsumed_source_sampler_table_rows_preserved=unreferenced_non_sampler_rows,
        source_interface_corrections=dict(inputs='Only actualDXBC dcl_input registers bind stage inputs; signature-only unused rows remain undefinedlocals',
            separate_program_constant_buffers='Device builds distinct VS/PS programs with explicit shared semanticlocations',
            vertex_builtin='Device adds source-required gl_PerVertex redeclaration for separableprograms'),
        no_DXBC_arithmetic_changed=True,compiled=False,formulas_evaluated=False,VM_run=False,GL_run=False,MC_run=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(stages=len(rows),dormant_signature_inputs=len(dormant),actual_missing_samplers=len(bad_referenced_samplers),source_only=True))


if __name__=='__main__':main()
