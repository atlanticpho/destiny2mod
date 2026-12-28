"""Convert admitted source billboard flash layers with an explicit MC emitter.

The source mask, GPU math, colour/size/opacity/lifetime curves are retained.
MC supplies the confirmed-shot trigger, muzzle anchor, clock and random seed.
This is a partial effect: native branch VM, axial mesh jets and scene
fog/depth/exposure are not presented as recovered engine behaviour. Smoke and
casings are compiled separately by source_world_effects.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from source_motion import read,write,sha,u32
from decode_action_selectors import fnv
from particle_curves import decode,Machine
from shared_textures import import_texture
import source_axial_flash
import source_brake_flash
import source_additive_flash
import source_thermal_flash
import source_spatial_flash
import source_distorted_flare
import source_prism_flash
import source_elliptic_flash
import source_moving_mask_flash
from source_fire_effects import view_ancestry

PROGRAMS={
 ('81d17cccf31866a8116cfdd420f0c7882b5ac48b749e7837c3ae9c2f867e45fa','6adb4cbe7bb8357f9ce9e692934626ece62431316f4d0594c327aee66784a951'):103,
 ('d7ca983f441a82c8e0c4af187bf23e5380014df1c39792a558c5988df0aa8741','a748e45fb90953a2051db498e06a8ceadd161e6c6a735ce94b85c9b8e3d1c45a'):None,
}
REMOTE_PROGRAMS={('abfccf9ac42e99cbb27664758018a11c06496aea8f53d4587a6cc9279e29b5e0','366905c78c63e37fe2716fe8d2579feea0cd66d4d841019023cf64d775e37e3e'):111}


def dynamic_targets(code):
    """Walk the admitted material TFX, so operand bytes are not mistaken for ops."""
    widths={91:1,88:1,93:1,41:1,66:1,85:1,84:1,82:1,1:0,4:0,32:0,12:0}
    targets=[];at=0
    while at<len(code):
        op=code[at];at+=1
        if op not in widths:raise ValueError('Unsupported flash material TFX opcode '+str(op))
        size=widths[op]
        if at+size>len(code):raise ValueError('Truncated material TFX')
        if op==82:targets.append(code[at])
        at+=size
    return targets


def sample(program,aim,seed):
    machine=Machine(program,{'D9C46BC4':aim},seed) # original channel: iron_sights
    # MC emitter: new shot at t=0, stationary at the animated muzzle. These are
    # explicit host inputs, not bank-6 defaults masquerading as particle state.
    for i in range(8):machine.banks[5,i]=np.zeros(4)
    for i in range(7):machine.banks[2,i]=np.zeros(4)
    for stage in (7,0,1,6,2,3):machine.stage(stage)
    life=machine.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported billboard lifetime')
    records=[]
    for age in np.linspace(0,.999,64):
        bank,scalar=program['descriptors'][0]
        machine.banks[bank,scalar//4][scalar%4]=age
        machine.stage(4)
        p={i:machine.banks[1,i] for i in (1,2,3,4)}
        # Original VS: radius=v3.z, angle=v4.z*6.282+v1.w;
        # PS: colour=v2.xyz, brightness=v4.y, mask gain=v4.x, bias=v3.w.
        row=[age*life,p[3][2],p[4][2]*6.282+p[1][3],*p[2][:3],p[4][1],p[4][0],p[3][3]]
        if not np.all(np.isfinite(row)) or not 0<=row[1]<5:raise ValueError('Invalid source flash samples')
        records.append([round(float(x),7) for x in row])
    return dict(lifetime=float(life),samples=records)


def build(root,slug,shared,item=None):
    root=_project_path(Path(root));folder=_project_path(root/'source/fire_effects');manifest=folder/'materials/materials.json'
    out=_project_path(root/'converted/first_person');report=read(_project_path(root/'converted/source_fire_effects.json'))
    materials={m['material']:m for m in read(manifest)} if manifest.exists() else {}
    groups={n['index']:n for n in report['nodes'] if n['group']=='group'}
    layers=[];omitted=[];excluded=[]
    for node in report['nodes']:
        if not node.get('particles'):continue
        try:view,ancestry=view_ancestry(node,groups)
        except ValueError as error:
            omitted.append(dict(node=node['index'],reason=str(error)));continue
        if view=='third' and node['name_hash']==fnv('flash_brake'):
            excluded.append(dict(node=node['index'],role='flash_brake',view=view,reason='excluded_by_project_scope'))
            continue
        if view is None:
            omitted.append(dict(node=node['index'],reason='outside admitted billboard roles'));continue
        try:
            if node['start']!=0 or len(node['particles'])!=1:raise ValueError('Unsupported delayed/multiple particle node')
            tag=node['particles'][0];raw=(folder/'raw'/f'{tag}.bin').read_bytes()
            material=f'{u32(raw,24):08X}';mat=materials[material]
            pair=tuple(sha((folder/'materials'/f'{material}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'))
            thermal_layout=source_thermal_flash.PROGRAMS.get(pair)
            spatial=pair==source_spatial_flash.PROGRAM
            distorted_flare=pair==source_distorted_flare.PROGRAM
            moving_mask=pair==source_moving_mask_flash.PROGRAM
            prism_layout=source_prism_flash.PROGRAMS.get(pair)
            prism=prism_layout is not None
            elliptic=pair==source_elliptic_flash.PROGRAM
            brake=node['name_hash']==fnv('flash_brake')
            axial=(spatial or bool(thermal_layout) or brake or node['name_hash']==fnv('flash_long')) and not elliptic
            admitted=PROGRAMS if view=='first' else REMOTE_PROGRAMS
            additive_layout=source_additive_flash.PROGRAMS.get(pair)
            # A first-view sequence may use a differently named sibling flare.
            # Admit it only by a decoded shader pair, not by visual resemblance
            # or an assumed name hash. Unknown work roles remain explicit gaps.
            if node['name_hash'] not in (fnv('flash_round'),fnv('flash_round_spikes'),fnv('flash_long'),fnv('flash_brake')) and pair not in admitted and not additive_layout and not thermal_layout and not spatial and not distorted_flare and not moving_mask and not prism and not elliptic:
                raise ValueError('Unsupported particle GPU family: '+pair[0]+'/'+pair[1])
            if thermal_layout or spatial or distorted_flare or moving_mask or prism or elliptic:pass
            elif brake:
                if pair!=source_brake_flash.PROGRAM or view!='first':raise ValueError('Unsupported first-view brake GPU program')
            elif (axial and (pair!=source_axial_flash.PROGRAM or view!='third')) or (not axial and pair not in admitted and not additive_layout):raise ValueError('Unsupported source flash GPU program')
            inherited_brake=brake and mat['render_states']['blend_index']==-1 and mat['render_states']['blend'] is None
            if not inherited_brake:
                blend=(mat['render_states'].get('blend') or {}).get('BlendDesc',[{}])[0]
                if mat['render_states'].get('blend_enabled') is not True or any(blend.get(k)!=v for k,v in dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):
                    raise ValueError('Unsupported source blend')
            pixel=mat['stages']['Pixel']
            if moving_mask:params,moving_texture=source_moving_mask_flash.parameters(mat,shared)
            elif prism:params,thermal_mask=source_prism_flash.parameters(mat,prism_layout,shared)
            elif distorted_flare:params,thermal_mask=source_distorted_flare.parameters(mat,shared)
            elif spatial:params,thermal_mask=source_spatial_flash.parameters(mat)
            elif thermal_layout:params,thermal_mask=source_thermal_flash.parameters(mat,thermal_layout,shared)
            elif brake:params,brake_gamma=source_brake_flash.material_parameters(mat)
            else:params=source_axial_flash.material_parameters(mat) if axial else {}
            if elliptic:params=source_elliptic_flash.parameters(mat)
            if not axial and not additive_layout and not distorted_flare and not moving_mask and not prism and not elliptic:
                targets=dynamic_targets(pixel['bytecode'])
                if any(target!=(101 if view=='first' else 109) for target in targets):raise ValueError('Unsupported dynamic flash mask parameter')
            tex=[thermal_mask] if thermal_layout or spatial or distorted_flare or prism else [t for t in mat['stages']['Pixel']['textures'] if t['slot']==0]
            if len(tex)!=1 or tex[0]['dimension']!='D2' or (tex[0]['srgb'] and not distorted_flare and not moving_mask):raise ValueError('Unsupported mask texture')
            reference=moving_texture if moving_mask else import_texture(tex[0]['file'],shared)
            program_tag=f'{u32(raw,0):08X}'
            if read(folder/'raw'/f'{program_tag}.json')['metadata']['Reference']['Hash32']!=0x80806927:
                raise ValueError('Unsupported particle-program schema')
            program=decode((folder/'raw'/f'{program_tag}.bin').read_bytes())
            denominator=pixel['cbuffer'][admitted[pair]][0] if not axial and not additive_layout and not distorted_flare and not moving_mask and not prism and not elliptic and admitted[pair] is not None else 1
            if not .01<denominator<100:raise ValueError('Invalid source mask exponent')
            gamma=2.2/denominator
            sampler=(lambda p,a,s:source_brake_flash.sample(p,a,s,brake_gamma)) if brake else source_axial_flash.sample if axial else sample
            if elliptic:sampler=source_elliptic_flash.sample
            if moving_mask:gamma=1.;sampler=source_moving_mask_flash.sample
            if additive_layout or thermal_layout or distorted_flare:
                from source_world_effects import DAMAGE_CHANNEL
                inventory=item if item is not None else read(out/'native'/f'{slug}_inventory.json')
                damage_type=DAMAGE_CHANNEL[inventory['element']]
            if distorted_flare:
                gamma=2.2;sampler=lambda p,a,s:source_distorted_flare.sample(p,a,s,damage_type)
            if prism:
                sampler=source_prism_flash.sample
                registers=params.pop('prism_registers')
                params['prism_uniforms']=[source_prism_flash.uniform_expressions(program,registers,seed) for seed in source_prism_flash.VARIATIONS]
            if thermal_layout:
                gamma=2.2
                sampler=lambda p,a,s:source_thermal_flash.sample(p,a,s,thermal_layout,damage_type)
                params['damage_channel_adapter']=damage_type
            if spatial:
                gamma=2.2;sampler=source_spatial_flash.sample
            if additive_layout:
                tint,gamma=source_additive_flash.parameters(mat,additive_layout)
                sampler=lambda p,a,s:source_additive_flash.sample(p,a,s,additive_layout,tint,damage_type)
                params.update(additive=additive_layout not in ('environment_halo','uniform_environment','ice_environment','ice_environment_remote'),rectangle=True,damage_channel_adapter=damage_type)
                if additive_layout in ('uniform_environment','ice_environment','ice_environment_remote'):params.update(uniform_opacity=True,scene_light_adapter='MC neutral ambient/exposure and emitter visibility=1; original particle tint/size/lifetime retained; native visibility dispatch unverified')
                if additive_layout=='ice_environment_remote':params.update(source_billboard=True,source_distance_fade=True)
                if additive_layout=='remote_colour':params.update(source_billboard=True,camera_offset=.1,source_distance_fade=True)
                if additive_layout=='environment_halo':params['scene_light_adapter']='neutral MC environment; native light MRT not imported'
            anchors=[n for n in read(out/'native'/f'{slug}_mounts.json')['mounts'] if n.startswith('source_brake_')] if brake else ['muzzle_flash']
            if not anchors:raise ValueError('No source fx_muzzle_brake sockets')
            layer=dict(node=node['index'],view=view,source_group_path=[r['index'] for r in ancestry],axial=axial,brake=brake,source_blend_inherited=inherited_brake,
                mc_output_adapter='single spatial straight-alpha pass; native hand/world MRT separation not implemented' if inherited_brake else None,
                **params,particle=tag,material=material,program=program_tag,
                program_sha256=program['source_sha256'],pixel_sha256=pair[0],vertex_sha256=pair[1],
                texture=reference,mask_gamma=gamma,aim_steps=[
                    [sampler(program,aim,seed) for seed in (123,456,789,1357,2468,31415,27182,65535)]
                    for aim in np.linspace(0,1,11)])
            layers.extend(dict(layer,anchor=anchor) for anchor in anchors)
        except (ValueError,KeyError,FileNotFoundError) as error:
            omitted.append(dict(node=node['index'],reason=str(error)))
    result=dict(schema=1,source_sequence=report['component'],layers=layers,omitted=omitted,excluded=excluded,
        units_per_metre=read(out/'rig.json')['units_per_metre'],partial_effect=True,
        adapter='MC confirmed shot, one birth per admitted source node/GPU program; source mode-5 spatial point expansion where declared, otherwise one billboard; nearest 0.1 ADS input and source-curve random sample; RGBA16F source mask with explicit additive/translucent blending and separate world/hand depth under vanilla; final MC display exposure, no native emission branching or soft depth',
        native_emitter_complete=False,native_sequence_execution=False)
    result['axial_adapter']='MC birth direction follows animated muzzle; visibility externs=1; source axial strip/atlas/curves/angular fade; no native branch/soft-depth/fog/HDR'
    from source_trace_flash import layers as trace_layers
    trace=trace_layers(root,slug,shared);trace_nodes={l['node'] for l in trace}
    result['layers'].extend(trace)
    result['omitted']=[row for row in result['omitted'] if row['node'] not in trace_nodes]
    write(out/'native'/f'{slug}_muzzle_flash.json',result)
    write(_project_path(root/'converted/source_muzzle_flash.json'),result)
    return result
