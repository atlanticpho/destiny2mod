"""Explicit MC framing from a frozen real-client image and user reference.

This does not label a screenshot-derived angle as recovered native camera data.
"""
import math
from pathlib import Path
from source_motion import read,sha

def compile_reference(root,out,report):
    registry=Path(__file__).with_name('profiles')/'current_camera_reference.json'
    entry=read(registry).get(str(Path(root).name)) if registry.exists() else None
    if entry is None:return None
    if report['ads_fov_degrees'] is not None:raise ValueError('Reference may only replace inherited MC framing')
    rig=Path(out)/'rig.json'
    if sha(rig.read_bytes())!=entry['rig_sha256']:raise ValueError('Reference rig changed; remeasure scope framing')
    for record in (entry['reference'],entry['client']):
        path=Path(record['path'])
        if sha(path.read_bytes())!=record['sha256']:raise ValueError('Camera reference evidence changed')
    observed=entry['client']['white_ring_width']/entry['client']['image_width']
    target=entry['reference']['white_ring_width']/entry['reference']['image_width']
    angle=math.degrees(2*math.atan(math.tan(math.radians(entry['client']['horizontal_fov'])/2)*observed/target))
    return dict(schema=1,method='mc_client_reference_image',ads_horizontal_degrees=angle,
        native_formula_recovered=False,source_fields_preserved=True,world_zoom_unchanged=True,
        reference=entry,equation='2 atan(tan(old_hFov/2) * observed_width_fraction / target_width_fraction)',
        remaining='Weapon-specific native inherited camera provider is unresolved; explicit user-reference MC framing')
