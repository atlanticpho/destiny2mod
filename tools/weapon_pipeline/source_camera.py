"""Read camera fields from each weapon's own BScript declaration.

Raw render angles are horizontal radians at the native 16:9 reference aspect.
Selected-scope dolly uses the source sampling-camera frame for focus. Runtime
fp_camera provider overrides remain unresolved.
Zero render FOV is a native global-default sentinel, never a zero-degree projection.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import math
import struct
from pathlib import Path
from source_motion import read, write, sha, component_body
from source_named_fields import decode_class, weapon_curves
from hud_program_links import checked_raw
from source_camera_math import first_person_curve,vertical_degrees

NATIVE_DEFAULT_EPSILON=struct.unpack('<f',struct.pack('<f',.001))[0]


def focus_reference_matrix(rig):
    """Animated Bedrock object frame -> source sampling-camera frame, in blocks.

    Focus is evaluated BEFORE the ADS view, not from the final hand draw. The
    assembled clips declare their camera basis in rig.json. New exports use
    the actor fp_camera selected-row local; older exports retain b_utility.
    This does not execute runtime selection of a different provider row.
    """
    import numpy as np
    from export_animations import RUNTIME_BASIS
    ref=np.asarray(rig['reference_camera_gun'],dtype=float)
    units=float(rig['units_per_metre'])
    if ref.shape!=(4,4) or not np.isfinite(ref).all() or not math.isfinite(units) or units<=0:
        raise ValueError('Invalid source focus reference')
    result=np.eye(4)
    result[:3,:3]=RUNTIME_BASIS@ref[:3,:3]@RUNTIME_BASIS.T
    result[:3,3]=RUNTIME_BASIS@ref[:3,3]*units/16
    origin=np.eye(4);origin[1,3]=-1.5 # Bedrock root pivot includes 24 pixels.
    return (result@origin).tolist()

def render_degrees(value):
    # SK2999 CBCA60 compares abs(angle) against this f32 constant before
    # dispatching to the hip/ADS global table. Preserve the raw field separately.
    return math.degrees(value) if abs(value)>=NATIVE_DEFAULT_EPSILON else None


def fields(data, body, definition):
    result={}
    for name in ('first_person_render_fov','aim_down_sights_render_fov','aim_down_sights_dolly_zoom_distance'):
        field=definition['fields'].get(name)
        if field is None:raise ValueError('Missing declared camera member '+name)
        if field['schema']!='8080000F' or field['flags']!=0x1000b:
            raise ValueError('Unsupported camera scalar declaration '+name)
        off=field['offset'];at=body+off
        if off+4>definition['instance_size'] or at<0 or at+4>len(data):
            raise ValueError('Camera field outside declared instance')
        value=struct.unpack_from('<f',data,at)[0]
        if not math.isfinite(value):raise ValueError('Nonfinite camera field')
        if name.endswith('fov') and not 0<=value<math.pi:raise ValueError('Invalid source render angle')
        result[name]=dict(value=value,offset=at,declared_member=field)
    return result


def discover(source):
    source=_project_path(Path(source));item=read(source/'catalog.json')['items'][0];found=[];missing=[]
    for tag in item['resources']:
        data=checked_raw(source,tag,0x80809b06)
        if data is None:raise ValueError('Missing owned component '+tag)
        body,schema=component_body(data)
        if not 0x80810000<=schema<0x82000000:continue
        type_tag=f'{schema:08X}';raw=checked_raw(source,type_tag,0x80800000)
        if raw is None:missing.append(type_tag);continue
        try:definition=decode_class(raw)
        except ValueError:continue
        if 'aim_down_sights_render_fov' not in definition['fields']:continue
        values=fields(data,body,definition)
        hip=values['first_person_render_fov']['value'];ads=values['aim_down_sights_render_fov']['value']
        curves=[r for r in weapon_curves(data,body,definition) if r['field']=='aim_down_sights_parameters']
        found.append(dict(component=tag,source_sha256=sha(data),type_tag=type_tag,type_sha256=sha(raw),
            class_name=definition['name'],fields=values,ads_fov_degrees=render_degrees(ads),
            hip_fov_degrees=render_degrees(hip),
            curves=curves,first_person_zoom_curve=first_person_curve(data,body,definition,curves),
            camera_pose_curve=first_person_curve(data,body,definition,curves,0)))
    if len(found)!=1:raise ValueError('No unique declared weapon camera; missing types: '+','.join(missing))
    defaults=read(_project_path(Path(__file__)).with_name('native_camera_defaults.json'))
    globals_report=None
    if (source/'camera_globals/camera_globals_binding.json').exists():
        from source_camera_globals import inspect as inspect_globals
        globals_report=inspect_globals(source/'camera_globals')
    return dict(schema=3,inventory_hash=item['inventory_hash'],**found[0],
        default_fov_policy=dict(native_lookup_verified=True,lookup_rva=defaults['weapon_lookup_rva'],
            global_read_rva=defaults['fov_reader_rva'],global_hip_offset=defaults['global_hip_offset'],
            global_ads_offset=defaults['global_ads_offset'],
            native_global_values_recovered=bool(globals_report and globals_report['native_global_values_recovered']),
            current_native_defaults=defaults,
            latest_global_resource=globals_report,
            mc_default_vertical_degrees=vertical_degrees(defaults['ads_horizontal_degrees']),
            applied_to=[name for name in ('hip','ads') if found[0][name+'_fov_degrees'] is None]),
        fov_axis='horizontal_16_9',
        mapping='source reference-horizontal angle and first-person zoom curve to MC vertical hand FOV',
        projection_evidence=dict(profile='SK2999',aspect_adapter_rva='012D6520',
            horizontal_to_vertical_rva='011D7890',reference_aspect_rva='01BD39C0',
            latest_executable_tested=False,
            image_sha256='05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c'),
        native_projection_convention_verified=True,native_focus_is_eye_verified=False,
        native_camera_program_recovered=False,visual_parity_verified=False)


def apply(display,report):
    # Dedicated mode preserves existing third-party pack behavior. Do not clamp
    # authored 72-degree pistol FOV to the legacy 70-degree TACZ ceiling.
    display['native_hand_fov']={k:report[k] for k in ('ads_fov_degrees','hip_fov_degrees')}
    display['native_hand_fov']['ads_uses_engine_default']=report['ads_fov_degrees'] is None
    if 'model_units_per_metre' in report:display['native_hand_fov']['model_units_per_metre']=report['model_units_per_metre']
    defaults=read(_project_path(Path(__file__)).with_name('native_camera_defaults.json'))
    global_report=report.get('default_fov_policy',{}).get('latest_global_resource')
    if global_report and global_report.get('native_global_values_recovered'):
        defaults={**defaults,**global_report['decoded_fov']}
    display['native_hand_fov']['default_hip_horizontal_degrees']=defaults['hip_horizontal_degrees']
    display['native_hand_fov']['default_ads_horizontal_degrees']=defaults['ads_horizontal_degrees']
    calibration=report.get('mc_projection_calibration')
    if calibration and report['ads_fov_degrees'] is None and (calibration.get('method')=='mc_client_reference_image' or not (global_report and global_report.get('native_global_values_recovered'))):
        display['native_hand_fov']['mc_projection_calibration']=calibration
    report['default_fov_policy']=dict(report.get('default_fov_policy',{}),
        current_native_defaults=defaults,mc_default_vertical_degrees=vertical_degrees(defaults['ads_horizontal_degrees']))
    if report.get('fov_axis')=='horizontal_16_9':
        display['native_hand_fov'].update(fov_axis=report['fov_axis'],
            ads_curve_samples=report['first_person_zoom_curve']['samples'])
        if report.get('camera_pose_curve'):
            display['native_hand_fov']['pose_curve_samples']=report['camera_pose_curve']['samples']
        display['zoom_model_fov']=vertical_degrees(report['ads_fov_degrees'] if report['ads_fov_degrees'] is not None else defaults['ads_horizontal_degrees'])
    else:
        display['zoom_model_fov']=report['ads_fov_degrees'] if report['ads_fov_degrees'] is not None else 70
    if report.get('dolly_runtime'):
        display['native_hand_fov']['dolly']=report['dolly_runtime']
    else:
        display['native_hand_fov'].pop('dolly',None)
    return display


def build(root,slug,out=None):
    root=_project_path(Path(root));out=_project_path(Path(out)) if out else _project_path(root/'converted/first_person')
    report=discover(_project_path(root/'source'))
    if (out/'rig.json').exists():
        rig=read(out/'rig.json')
        report['model_units_per_metre']=rig['units_per_metre']
        if rig.get('actor_camera'):
            report['sampling_camera']=dict(kind='actor_fp_camera_local',source_component=rig['actor_camera']['component'],
                dynamic_row_selection_executed=False)
        from source_scope import discover as scope_markers
        try:
            markers=scope_markers(_project_path(root/'source'),read(out/'rig.json'))
            report['scope_marker_audit']=dict(status='decoded_defaults',markers=markers,
                applied_to_camera=False,reason='Native provider evaluation and camera composition unresolved')
            components={m['source_component'] for m in markers}
            if len(components)==1:
                from source_scope import camera_overrides
                import numpy as np
                tag=next(iter(components));payload=checked_raw(_project_path(root/'source'),tag,0x80809b06)
                overrides=camera_overrides(payload)
                report['selected_scope_camera']=dict(component=tag,source_sha256=sha(payload),**overrides)
                if overrides['angle_radians']>=0:
                    report['ads_fov_degrees']=render_degrees(overrides['angle_radians'])
                    report['default_fov_policy']['applied_to']=[x for x in report['default_fov_policy']['applied_to'] if x!='ads']
                    if report['ads_fov_degrees'] is None:report['default_fov_policy']['applied_to'].append('ads')
                distance=overrides['dolly_metres']
                if distance<0:distance=report['fields']['aim_down_sights_dolly_zoom_distance']['value']
                if distance>0:
                    # The projection's focus input precedes ADS placement. Do
                    # not infer runtime provider overrides from static markers.
                    # All source distances remain in metres.
                    rig=read(out/'rig.json');scale=rig['units_per_metre']
                    geo=read(out/'geo_models/gun'/f'{slug}_geo.json')['minecraft:geometry'][0]
                    focus=next(m for m in markers if m['name']=='aim_down_sights_focus')
                    source=checked_raw(_project_path(root/'source'),report['component'],0x80809b06)
                    body,_=component_body(source)
                    definition=decode_class(checked_raw(_project_path(root/'source'),report['type_tag'],0x80800000))
                    curve=first_person_curve(source,body,definition,report['curves'],3)
                    report['dolly_runtime']=dict(distance_metres=distance,
                        model_units_per_metre=scale,curve_samples=curve['samples'])
                    # Bedrock meshes and source markers share object-space pivots.
                    # Express this point in its animated parent's local render frame,
                    # including the parser's Y reflection and pixel-to-block ratio.
                    from convert import vector
                    parent=rig['bone_names'][str(focus['parent_index'])]
                    bone=next(b for b in geo['bones'] if b['name']==parent)
                    local=np.asarray(vector(np.asarray(focus['object_matrix'])[:3,3],scale))-bone['pivot']
                    local[1]*=-1
                    report['dolly_runtime']['focus_binding']=dict(bone=parent,point_blocks=(local/16).tolist(),
                        reference_matrix=focus_reference_matrix(rig))
                    report['dolly_evidence']=dict(curve=curve,focus=focus,
                        focus_consumer_rva='0129341B-0129346F',
                        focus_method='dot(animated_focus-current_camera_position,camera_forward), before dolly',
                        eye_basis=('actor fp_camera local frame before ADS positioning' if rig.get('actor_camera') else
                            'source sampling-camera frame before ADS positioning; not the rendered iron_view'),
                        dynamic_fp_camera_overrides_recovered=False)
        except ValueError as error:
            report['scope_marker_audit']=dict(status='unresolved',reason=str(error),applied_to_camera=False)
    from source_camera_calibration import compile_reference
    globals_report=report.get('default_fov_policy',{}).get('latest_global_resource')
    calibration=None if globals_report and globals_report.get('native_global_values_recovered') else compile_reference(root,slug,report,out)
    # A user reference can establish MC framing even when the native global
    # default is known: the weapon-specific inherited provider remains separate.
    from current_camera_reference import compile_reference as current_reference
    calibration=current_reference(root,out,report) or calibration
    if calibration:report['mc_projection_calibration']=calibration
    write(out/'native'/f'{slug}_camera.json',report)
    return report
