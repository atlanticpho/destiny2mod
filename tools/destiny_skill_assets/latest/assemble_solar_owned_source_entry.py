"""Assemble the current whole-skill source entry; never run or compile effects."""
from pathlib import Path
import argparse
import prepare_solar_grenade_field_owner as base
from continue_solar_recursive_source import FULL, roots, run


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    args=['--inventory',FULL/'recursive_owned_work_run20/report.json','--queue',FULL/'recursive_dependency_queue_run18/report.json',
        '--cpu',FULL/'recursive_particle_CPU_decode_run9/report.json','--cpu-source',FULL/'recursive_CPU_source_run4/report.json',
        '--compute',FULL/'all_particle_compute_port_run2/report.json','--compute',FULL/'all_light_DXBC_port_run2/report.json',
        '--parameters',FULL/'all_owned_parameters_run3/report.json','--audio-port',FULL/'recursive_audio_port_run7/report.json',
        '--skeleton',FULL/'owned_skeleton_source_run1/report.json','--renderer-assembly',FULL/'renderer_device_wrappers_run1/report.json','--out',a.out]
    args +=[x for r in roots()for x in ['--raw',r]]
    for name in ['raster_DXBC_source_run6','type24_extra_raster_DXBC_run1','recursive_extra_raster_DXBC_run3',
            'recursive_extra_raster_DXBC_run5','recursive_extra_raster_DXBC_run6','recursive_extra_raster_DXBC_run7']:
        args+=['--raster',FULL/name/'report.json']
    args +=[x for r in [Path('E:/A2/solar_grenade_all_native_texture_payloads_20261013_run3/receipt.json'),
        Path('E:/A2/solar_grenade_all_native_texture_payloads_20261013_run4/receipt.json')]for x in ['--texture',r]]
    args +=[x for r in sorted(Path('E:/A2').glob('solar_grenade*/complete_model_buffers.json'))for x in ['--models',r]]
    args +=[x for r in sorted(Path('E:/A2/solar_grenade_terminal_audio_defs_20261013_run1/raw').glob('*.bin'))for x in ['--extra-sound',r]]
    contracts={
        'geometry':FULL/'recursive_geometry_port_run3/report.json',
        'material_binding':FULL/'material_binding_order_closure_run1/report.json',
        'external_vector4':FULL/'material_external_vector4_closure_run1.json',
        'material_original_uint_bits':Path('E:/A2/solar_grenade_original_material_bits_20261013_run2/receipt.json'),
        'audio_PCM':Path('E:/A2/solar_grenade_all_audio_PCM_20261014_run1/report.json'),
        'B11F_definition_frontier':FULL/'b11f_source_closure_run2/report.json',
        'B11F_actual_lifecycle':Path('E:/A2/solar_b11f_lifecycle_closure_20261014_run1/report.json'),
        'particle_CPU_GPU_assembly':FULL/'particle_runtime_assembly_source_run1/report.json',
        'particle_prepare_assembly':FULL/'particle_prepare_assembly_source_run2/report.json',
        'whole_renderer_device_source':FULL/'renderer_device_assembly_source_run1/report.json',
        'native_texture_upload':Path('E:/A2/solar_grenade_native_texture_upload_20261014_run1/report.json'),
        'A752_actual_dispatch':Path('E:/A2/solar_a752_dispatch_contract_20261013_run4/a752_dispatch_contract.json'),
        'A752_feedback':Path('E:/A2/solar_a752_feedback_curves_20261013_run2/feedback_curves_contract.json'),
        'child_feedback':Path('E:/A2/solar_child_feedback_curves_20261013_run4/report.json'),
        'AD9E_colour_screen':Path('E:/A2/solar_ad9e_screen_closure_20261013_run3/report.json'),
        'child_adjustment_independent_resources':Path('E:/A2/solar_child_adjustment_closure_20261013_run3/report.json'),
        'kind5_27_38':base.EV/'solar_grenade_owned_work27_38_5_closure_run6/report.json',
        'kind5_model_provider':base.EV/'solar_grenade_kind5_model_provider_closure_run3/report.json',
        'CPU_scene135':base.EV/'solar_cpu54_closure_run2/report.json',
        'TFX_extra_operations':base.EV/'solar_tfx_extra_closure_run1/report.json',
        'emitter_distance':base.EV/'solar_emitter_distance_closure_run3/report.json',
        'Work2':base.EV/'solar_work2_closure_run1/report.json',
        'Work29':FULL/'work29_consumer_closure_run3/report.json',
        'Work75_producer_receiver_frontier':base.EV/'solar_work75_closure_run1/report.json',
        'Work16_actor_factory':Path('E:/A2/solar_work16_factory_closure_20261014_run4/report.json'),
        'CPU_stream_upload':FULL/'frame_upload_closed_run2/report.json',
        'owned_light_inputs':FULL/'light_inputs_port_run3/receipt.json',
        'owned_light_grid_dispatch':FULL/'light_owned_dispatch_run2/report.json',
        'four_MRT_and_resolve':FULL/'mrt_compositor_closure_run3/report.json'}
    for key,path in contracts.items():args+=['--contract',key+'='+str(path)]
    run('write_solar_grenade_runtime_source_manifest.py',args)


if __name__=='__main__':main()
