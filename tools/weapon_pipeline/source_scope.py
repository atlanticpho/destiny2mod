"""Read named transforms from selected render-entity scope components.

80802B93 owns 80808202 marker providers through the typed instance table.
This path is distinct from the pattern's 8080819D default socket array.
These are provider defaults, not execution of their dynamic program.
source_mounts admits the selected static eye with source-frame focus for dolly
views. Runtime actor-provider overrides are not inferred from these defaults.
"""
import struct
from pathlib import Path
import numpy as np
from source_motion import read,sha,component_body
from hud_graphics import typed
from inspect_clips import array
from decode_action_selectors import fnv
from export_animations import transform
from hud_program_links import checked_raw


def camera_overrides(data):
    """Fixed scope prefix; negative scalars inherit the weapon's camera fields.

    SK2999 CBCA60 reads +80 (angle), CB8670 reads +e4 (dolly distance).
    +e0 is consumed separately by CB2A10 and is NOT an eye coordinate.
    """
    body,schema=component_body(data)
    if schema!=0x80802b93 or body+0x158>len(data):raise ValueError('Unsupported scope camera prefix')
    if struct.unpack_from('<I',data,body+0x154)[0]!=0x80802ba4:
        raise ValueError('Scope aim provider layout differs')
    angle,dolly=struct.unpack_from('<f',data,body+0x80)[0],struct.unpack_from('<f',data,body+0xe4)[0]
    if not np.isfinite(angle) or not -.018<=angle<np.pi or data[body+0x84:body+0x90]!=bytes(12):
        raise ValueError('Invalid scope angle override')
    if not np.isfinite(dolly) or dolly < -1:raise ValueError('Invalid scope dolly override')
    return dict(angle_radians=angle,dolly_metres=dolly,angle_offset=body+0x80,dolly_offset=body+0xe4,
                dolly_consumer_rva='00CB8670',fov_correction_rva='00DE5C10')


def recoil_modifiers(data):
    """Selected 80802B93 fixed prefix, consumed by CB3750/CB36B0/CB3870.

    Unlike the camera overrides these are direct multipliers: zero is valid,
    negative is not an inheritance sentinel. Zoom correction is a separate
    runtime input, used by the cap and shot impulse only, not both speeds.
    """
    camera_overrides(data) # includes the typed trailing-provider layout guard
    body,_=component_body(data)
    result={}
    for name,offset,consumer in (('angle_cap',0xec,'00CB3750'),
                                ('outward_speed',0xf0,'00CB36B0'),
                                ('return_speed',0xf4,'00CB3870')):
        value=struct.unpack_from('<f',data,body+offset)[0]
        if not np.isfinite(value) or value<0:raise ValueError('Invalid scope recoil multiplier '+name)
        result[name]=dict(value=value,offset=body+offset,consumer_rva=consumer)
    return result


def selected_recoil_modifiers(source,rig):
    """Bind the eye owner only when every selected scope agrees on modifiers.

    Some render entities contain an additional provider without eye markers.
    Its values must agree too; coincident eyes alone do not prove equivalence.
    """
    rows=discover(source,rig) if rig is not None else []
    owned=list(scope_components(source))
    if not rows:
        # Recoil reads component fields only. Never synthesize optical markers.
        rows=[dict(owner_entity=entity,source_component=tag)
              for entity,tag,_ in owned]
    tags={r['source_component'] for r in rows}
    if len(tags)!=1:raise ValueError('No unique selected scope for recoil')
    tag=next(iter(tags));data=checked_raw(Path(source),tag,0x80809b06)
    if data is None:raise ValueError('Missing verified selected scope '+tag)
    modifiers=recoil_modifiers(data);candidates=[]
    for entity,candidate,raw in owned:
        values=recoil_modifiers(raw)
        if any(values[k]['value']!=modifiers[k]['value'] for k in modifiers):
            raise ValueError('Selected scope recoil modifiers disagree; resolve inventory scope first')
        candidates.append(dict(owner_entity=entity,source_component=candidate,
                               source_sha256=sha(raw),modifiers=values))
    return dict(source_component=tag,source_sha256=sha(data),
                owner_entities=sorted({r['owner_entity'] for r in rows}),
                modifiers=modifiers,scope_candidates=candidates,
                selection='unique' if len({c['source_component'] for c in candidates})==1 else 'equivalent_modifiers',
                zoom_correction=dict(getter_rva='00DE5CB0',
                    applies_to=['angle_cap','shot_delta'],
                    operation='reciprocal_current_native_zoom',runtime_input_bound=False,
                    ratio_rva='00DE2B20',phase_remap_rva='00DE2A60',
                    ratio_formula='base_angle / lerp(angle_at_64, angle_at_44, remapped_directional_phase)',
                    inventory_zoom_is_direct_input=False))


def markers(data,tag,bones):
    if component_body(data)[1]!=0x80802b93:raise ValueError('Unsupported scope component')
    names={fnv(n):n for n in ('iron_sight','aim_down_sights_focus')};result=[]
    for at in typed(data,0x40,16,0x8080907c):
        rel,cls=struct.unpack_from('<qI',data,at)
        if cls!=0x80808202:continue
        instance=at+rel
        if not 0<=instance<=len(data)-16:raise ValueError('Scope instance outside component')
        owner,kind,config=struct.unpack_from('<IIQ',data,instance)
        if owner!=int(tag,16) or kind!=0x80808201 or not 0<=config<=len(data)-0x60:
            raise ValueError('Invalid scope marker instance')
        if struct.unpack_from('<IIQ',data,config)!=(owner,0x80808202,instance):
            raise ValueError('Scope marker has no reciprocal reference')
        schema,name=struct.unpack_from('<II',data,config+0x40);key=f'{name:08X}'
        if schema!=0x80809ac9 or key not in names:continue
        mode=struct.unpack_from('<I',data,config+0x30)[0]
        rows=typed(data,config+0x50,48,0x80809ac9)
        if not rows and mode==0:continue
        if mode not in (1,2) or len(rows)!=1:raise ValueError('Ambiguous scope marker provider')
        off=rows[0];q=struct.unpack_from('<8f',data,off);space,parent,label,opaque=struct.unpack_from('<4I',data,off+32)
        if space!=0 or parent>=len(bones) or label!=name or not np.all(np.isfinite(q)):
            raise ValueError('Unsupported scope marker frame')
        if abs(np.linalg.norm(q[:4])-1)>1e-4 or q[7]<=0:raise ValueError('Invalid scope marker rotation/scale')
        b=bones[parent];local=transform(q[:4],q[4:7],q[7]);world=transform(b['rotation'],b['position'],b['scale'])@local
        result.append(dict(name=names[key],name_hash=key,parent_index=parent,parent_hash=b['hash'],
            local_matrix=local.tolist(),object_matrix=world.tolist(),offset=off,
            provider_instance=instance,provider_config=config,provider_declaration=at,
            provider_mode_raw=mode,source_uniform_scale=q[7],
            source_component=tag,source_sha256=sha(data),
            camera_use_verified=False,provider_execution_recovered=False))
    return result


def scope_components(source):
    source=Path(source)
    for entity in read(source/'catalog.json')['items'][0]['entities']:
        ep=source/'raw'/f'{entity}.bin'
        if not ep.exists():raise ValueError('Missing render entity '+entity)
        ed=checked_raw(source,entity,0x80809ad8)
        if ed is None:raise ValueError('Missing verified render entity '+entity)
        for at in array(ed,8,12):
            tag=f'{struct.unpack_from("<I",ed,at)[0]:08X}';p=source/'raw'/f'{tag}.bin'
            if not p.exists():raise ValueError('Missing render-entity component '+tag)
            data=checked_raw(source,tag,0x80809b06)
            if data is None:raise ValueError('Missing verified render component '+tag)
            if component_body(data)[1]!=0x80802b93:continue
            yield entity,tag,data


def discover(source,rig):
    found=[]
    for entity,tag,data in scope_components(source):
        for row in markers(data,tag,rig['source']):found.append(dict(row,owner_entity=entity))
    by={}
    for row in found:
        previous=by.get(row['name'])
        if previous and not np.allclose(previous['object_matrix'],row['object_matrix'],atol=1e-5):
            raise ValueError('Multiple selected scope markers disagree; resolve inventory scope variant first')
        by[row['name']]=row
    return list(by.values())
