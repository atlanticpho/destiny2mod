"""Emit the current runtime unit bridge for unchanged historical skill resources.

This is an executable compatibility contract, not a new native scale claim.
The Guardian anchor and numeric world ratio belong to native_skill_metric.json.
"""
import argparse
import hashlib
import json
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
TARGET=ROOT/'src/main/resources/data/destiny2mod/native_skill_source_space_compatibility.json'

def contract():
    return dict(schema=1,metric_authority='com.atlanticpho.destiny2mod.ability.NativeSkillMetric',
        metric_contract='data/destiny2mod/native_skill_metric.json',
        source_length_conversion='NativeSkillMetric.blocks',MC_length_conversion='identity',
        historical_catalog_scale_policy='historical_adapter_metadata_not_a_runtime_scale_input',
        historical_adapter_scales=[dict(family='solar_full',units_per_block=1),
            dict(family='thermite_full',units_per_block=1.875,old_MC_range_blocks=12),
            dict(family='other_integrated_solar_families',units_per_block=2)],
        legacy_geometry_storage='source_lengths_times_16_Bedrock_pixels',
        geometry_read_equation='NativeSkillMetric.blocks(source_bone_composition(position_pixels/16))',
        source_locator_storage='source_wrist_relative_lengths',
        source_locator_read_equation='NativeSkillMetric.blocks(relative_translation)',
        source_geometry_fields=['mesh_to_locator.translation','mesh_grip_point_blocks',
            'disk_center_blocks','min_support_x_blocks','static_socket.position','mesh_endpoints',
            'MC_model_origin_blocks'],
        MC_palm_anchor_kind='source_hand_bind_grip_MC_adapter',MC_palm_storage='actual_MC_palm_offset_blocks',
        MC_unscaled_fields=['actual_MC_world_position','actual_MC_body_and_hand_surface_vertices',
            'actual_MC_palm','MC_forearm_length','clearance_blocks','MC_camera_near_clearance',
            'directions','angles','quaternions','dimensionless_source_pose_scale','time','health'],
        shared_scene=dict(policy='all_cast_spaces_and_commonSpace_use_current_metric',
            origin_offsets='actual_MC_origin_difference_converted_to_common_source_space',
            light='source_position_and_uniform_radius_scale_via_scaleToCommon',
            screen='source_distance_and_cylinder_gate_in_cast_space_then_point_to_common',
            flare='source_route_matrix_and_same_metric_camera; generic_Solar_origin_shift_only',
            distance_fade='source_camera_and_bounds; actual_MC_bounds_lengths_convert_with_sourceUnits'),
        host_particle_gravity=dict(policy='MC_HOST_ACCELERATION_IN_SOURCE_UNITS_PER_SECOND_SQUARED',
            source_units_per_second_squared=9.80665,native_base_gravity_recovered=False,
            source_unit_is_not_automatically_a_metre=True,
            CPU_reader='NativeSolarParticleRecordUpdate: descriptor31 * hostAcceleration * deltaSeconds -> source velocity7',
            GPU_reader='NativeSolarMcParticleScopes: inverse_reference_rotation(0,0,-1) * hostAcceleration -> 27:15:vec4',
            conversion='already_source_units; MC_acceleration_is_value/NativeSkillMetric.SOURCE_UNITS_PER_BLOCK',
            server_payload_gravity='separate_explicit_MC_blocks_per_tick_squared_policy'),
        source_payload_policy='keep_original_bytes_curves_model_decompression_and_work_clocks; do_not_rescale_them_in_place',
        unknown_input_policy='unknown_original_producers_remain_unknown; this_contract_only_assigns_unit_domains')

def encoded():
    return (json.dumps(contract(),ensure_ascii=False,indent=2)+'\n').encode('utf-8')

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check',action='store_true')
    parser.add_argument('--output',type=Path,default=TARGET)
    args=parser.parse_args();payload=encoded()
    if args.check:
        if args.output.read_bytes()!=payload:raise SystemExit('Changed current skill source-space compatibility contract')
    else:
        args.output.parent.mkdir(parents=True,exist_ok=True);args.output.write_bytes(payload)
    print('Skill source-space compatibility '+('PASS ' if args.check else 'saved ')+hashlib.sha256(payload).hexdigest())

if __name__=='__main__':main()
