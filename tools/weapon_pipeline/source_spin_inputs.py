"""Owned current-native barrel spin getter and its source clock/rate curve.

The native firing-phase decision is adapted from MC's actual trigger and fire
eligibility. The original fraction producer, rise/fall coefficients and RPM
blend curve are decoded independently of the previously published rate cap.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import math
import struct
from pathlib import Path
from source_motion import read,sha

CURRENT_SHA='351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'


def native_profile(root):
    from source_interface_inputs import discover as interfaces
    from source_barrel_recoil import owned_pair,property_default
    from hud_transition import decode_scalar_curve
    from hud_graphics import vector_evaluate
    root=_project_path(Path(root));source=_project_path(root/'source')
    report=interfaces(source,keys=('BF74EA1A',))
    rows=report['properties']
    if not rows:return None
    if len(rows)!=1:raise ValueError('Ambiguous owned barrel spin property')
    row=rows[0]
    if row.get('binding_status')!='owned_interface_resolved':
        raise ValueError('Original spin getter accessor must be extracted: '+row['accessor'])
    if (row['owner']['instance_schema'],row['owner']['definition_schema'],row['selector'])!=('80802A9B','8080BD8B',12):
        raise ValueError('Unrecognized owned current-native spin getter')
    data=(source/'raw'/(row['component']+'.bin')).read_bytes();base=row['owner']['offset']
    owner=owned_pair(data,base,row['component'],0x80802a9b,0x8080bd8b)
    rise,threshold=struct.unpack_from('<2f',data,base+0xd50)
    rpm_curve=decode_scalar_curve(data,base+0xd60,'latest',input_name='spin_fraction')
    fall_curve=decode_scalar_curve(data,base+0xd98,'latest',input_name='spin_fraction')
    if fall_curve['expression']['op']!='constant' or len(set(fall_curve['expression']['value']))!=1:
        raise ValueError('Current spin fall expression is not a constant; preserve the full evaluator')
    fall=vector_evaluate(fall_curve['expression'],{'spin_fraction':0.})[0]
    # Admission is structural: the original bytecode supplies a saturated
    # spline4 of the native fraction. Do not select a familiar-looking curve.
    expected=[0x4a,0,0x29,0,0x2a,0x2a,0x29,0,0x45,0,0x2a,0x29,0,0x4c,0]
    if rpm_curve['normalized_bytecode']!=expected or len(rpm_curve['constants'])!=5:
        raise ValueError('Unsupported source spin RPM blend program')
    if not all(math.isfinite(v) for v in (rise,fall,threshold)) or rise<=0 or fall<0:
        raise ValueError('Invalid original barrel spin coefficients')
    gameplay=read(_project_path(root/'converted/source_gameplay.json'))
    assignment=gameplay['barrel_assignments']['assignments']['rate']
    if assignment['status'] not in ('evaluated_channel','constant','final_unconditional_literal_copy'):
        raise ValueError('Native base rate has no selected source writer')
    if assignment['destination_indices']!=[0,1,2,3] or not assignment['value']>0:
        raise ValueError('Native spin rate property translation mismatch')
    rate=float(assignment['value'])
    gun_paths=list((_project_path(root/'converted/first_person/data/guns')).glob('*_data.json'))
    if len(gun_paths)!=1:raise ValueError('Spin profile requires one current converted gun')
    gun=read(gun_paths[0]);supplement=gun.get('source_spin_up')
    # This cap remains explicitly supplemental until its native perk modifier
    # writer is recovered. It cannot establish the meaning of native fields.
    if not supplement or supplement.get('base_rpm')!=rate*60 or supplement.get('maximum_rpm',0)<=0:
        raise ValueError('Current supported spin maximum requires its existing provenance')
    maximum=supplement['maximum_rpm']/60.
    return dict(schema=1,kind='native_barrel_spinup',source_channel='BF74EA1A',native_producer_recovered=True,
        native_build='245048.26.10.05.2202.v500_live.main',current_image_sha256=CURRENT_SHA,
        native_schema='80802A9B',getter_rva='006EDCA0',writer_rva='006EE150',rate_consumer_rva='006EFF30',
        fraction_state_offset='0x1318',firing_phase_state_offset='0x1A29',active_firing_phase=1,
        rise_seconds=rise,fall_scale=fall,fall_seconds=rise/fall if fall else 0.,rate_threshold=threshold,
        rpm_spline_constants=rpm_curve['constants'],base_rate_per_second=rate,max_rate_per_second=maximum,
        original_unmodified_max_rate_per_second=rate,native_max_rate_recovered=False,
        rate_bound_provenance=dict(base='Original selected translator writes barrel properties0/1/2/3',
            maximum='Existing authorized supplementary cap; original native perk modifier writer not recovered',
            supplementary_rule=supplement),
        trigger_object_branch_enabled=bool(data[base+0xc79]&1),source_component=row['component'],
        source_component_sha256=sha(data),interface=row,owner=owner,
        source_offsets=dict(rise=base+0xd50,threshold=base+0xd54,rpm_expression=base+0xd60,fall_expression=base+0xd98),
        source_rate_assignment=gameplay['barrel_assignments'],
        default_rate_properties=[property_default(data,base+0x10+index*0x20) for index in (0,1)],
        rate_runtime_property_offsets=['0xE0','0x118'],source_rpm_curve=rpm_curve,source_fall_curve=fall_curve,
        native_getter_valid_when='0 < fraction < 1; output float4 is always written',
        adapter='MC actual trigger and firing eligibility map to native barrel phase1; other phases use original fall clock; original full firing scheduler and native perk rate modifier are not transplanted',
        full_native_engine_executed=False)


def discover(root,graphs):
    owners=[g for g in graphs if 'BF74EA1A' in g['channels'] and g['channels']['BF74EA1A']['status']=='engine_leaf']
    if len(owners)!=1:return None
    paths=[p for p in (_project_path(Path(root)/'converted/first_person/data/guns')).glob('*_data.json') if read(p).get('spin_up')]
    if len(paths)!=1:return None
    profile=native_profile(root)
    if profile is None:raise ValueError('Spin consumer has no original owned producer')
    profile.update(consumer_component=owners[0]['component'],consumer_component_sha256=owners[0]['sha256'])
    return profile
