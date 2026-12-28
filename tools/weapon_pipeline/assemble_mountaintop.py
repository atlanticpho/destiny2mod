"""Add gun-pack anchors and material routing to the classic source mesh.

Minecraft mounting/arm calibration is kept separate from original motion.
This stage never modifies the source mesh, source clip, or source texture.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import numpy as np
from PIL import Image
from scipy.spatial.transform import Rotation
from export_animations import transform, RUNTIME_BASIS, continuous_euler


def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def write(p,v):
    p.parent.mkdir(parents=True,exist_ok=True)
    p.write_text(json.dumps(v,ensure_ascii=False,separators=(',',':')))

from hand_mounts import hand_binding,add_arm_preview_cubes


def main():
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None, None, operation='assemble_mountaintop.main')
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);args=p.parse_args()
    root=args.root;out=_project_path(root/'converted');source=_project_path(root/'source')
    rig=read(out/'rig.json');path=out/'geo_models/gun/mountaintop_geo.json';geo=read(path)
    model_scale=rig['units_per_metre']
    def bb(v):return (np.array([v[1],v[2],-v[0]])*model_scale).tolist()
    bones=geo['minecraft:geometry'][0]['bones'];names={b['name'] for b in bones}
    if 'idle_view' in names:raise ValueError('Run the geometry converter first; refusing duplicate anchors')
    pose=np.load(_project_path(root/'animation_research/decoded/80A8A125.npz'))['object_poses'][0]
    camera=transform(pose[2,:4],pose[2,4:7],pose[2,7]);gun=transform(pose[72,:4],pose[72,4:7],pose[72,7])
    reference=np.linalg.inv(camera)@gun
    rig['reference_camera_gun']=reference.tolist()
    rig['reference_clip']='80A8A125';rig['reference_frame']=0
    c=RUNTIME_BASIS
    def add(name,position,rotation=None,parent=None):
        row=dict(name=name,pivot=bb(position))
        if rotation is not None:row['rotation']=continuous_euler([c@rotation@c.T])[0].tolist()
        if parent:row['parent']=parent
        bones.append(row)
    view=np.linalg.inv(gun)@camera
    add('view',[0,0,0]);add('idle_view',view[:3,3],view[:3,:3],'view');add('camera',view[:3,3],view[:3,:3])
    # The optical plane comes from the actual source lens mesh, not gun bounds.
    lens=read(source/'models/80CF79CD.json')[0]
    lens_center=(np.min(lens['positions'],axis=0)+np.max(lens['positions'],axis=0))/2
    # User calibration: four model units forward from the original eye,
    # not an incremental offset from a previously calibrated result.
    eye=lens_center.copy();eye[0]=view[0,3]+4.0/model_scale
    add('iron_view',eye,np.eye(3),'view')
    add('positioning',[0,0,0])
    all_positions=[]
    for f in (source/'models').glob('*.json'):
        rows=read(f);rows=[rows] if isinstance(rows,dict) else rows
        all_positions.extend(p for row in rows for p in row['positions'])
    minimum=np.min(all_positions,axis=0);maximum=np.max(all_positions,axis=0);center=(minimum+maximum)/2
    add('fixed',center,Rotation.from_euler('z',90,degrees=True).as_matrix(),'positioning')
    ground=center.copy();ground[2]=minimum[2];add('ground',ground,parent='positioning')
    add('thirdperson_hand',[0,0,0],parent='positioning')
    add('scope_pos',lens_center,parent=rig['bone_names']['0'])
    muzzle=np.array([maximum[0],0,rig['source'][1]['position'][2]])
    add('muzzle_flash',muzzle,parent=rig['bone_names']['1'])
    add('muzzle_pos',muzzle,parent=rig['bone_names']['1'])
    rig['hands']={}
    for side,wrist,elbow,contact in [('right',22,20,24),('left',21,19,23)]:
        # Keep the animated parent axes neutral; initial pose is supplied by the clip.
        name=side+'hand';rest=[6 if side=='right' else -6,20,0]
        bones.append(dict(name=name,parent='root',pivot=rest))
        bones.append(dict(name=side+'hand_pos',parent=name,pivot=[0,8,0]))
        rig['hands'][name]=hand_binding(pose,gun,side,wrist,elbow,contact)
    rig['anchors']=dict(hip_source_camera_in_gun=view.tolist(),ads_source_position=eye.tolist(),
                       ads_eye_relief_pixels=float((lens_center[0]-eye[0])*model_scale),
                       ads_forward_offset_pixels=4.0,ads_calibration='Original eye plus 4 model units; ADS suppresses jump/land selection',
                       lens_source_center=lens_center.tolist(),display_center_source=center.tolist())
    add_arm_preview_cubes(bones)
    layout=read(out/'atlas_layout.json');w,h=layout['width'],layout['height']
    # Unused region at the right of the source shelves, with its own UV rectangle.
    tile=(3200,8,128,128)
    if any(not(tile[0]+tile[2]<=x or tile[0]>=x+tw or tile[1]+tile[3]<=y or tile[1]>=y+th)
           for x,y,tw,th in layout['entities'].values()):raise ValueError('Special material tile overlaps source atlas')
    special='mesh_80d085cb_15_1';old=next(b for b in bones if b['name']==special)
    old['name']=special+'_illuminated'
    part=next(x for x in read(source/'models/80D085CB.json') if x['index']==15)
    x,y,tw,th=tile
    old['poly_mesh']['uvs']=[[(x+u*tw)/w,1-(y+(1-v)*th)/h] for u,v in part['uv']]
    # The black-background source card is additive. For the alpha-blended gun
    # renderer, move intensity into alpha instead of displaying a black square.
    raw=Image.open(source/'textures/80A6832B.png').convert('RGBA')
    intensity=raw.convert('RGB').convert('L');card=Image.new('RGBA',raw.size,'white');card.putalpha(intensity)
    # EYES uses ONE + ONE blending: alpha does NOT attenuate RGB. White RGB
    # with a zero alpha still emits a white square. Store radiance in RGB.
    glow=raw.copy();glow.putalpha(intensity)
    color=Image.open(out/'textures/mountaintop_baked_color.png').convert('RGBA')
    color.putalpha(Image.open(out/'textures/mountaintop_baked_alpha.png').convert('L'))
    color.paste(card,(x,y))
    # The lens plate RGB encodes three pattern masks, not final colours. cb0[13]
    # and cb0[15] are written by TFX; their zero initial buffer is not a visible
    # ADS state. The source bytecode writes lerp(constants[12], constants[13], t)
    # into cb0[13]. Use its untargeted endpoint and a fully visible ADS gain for
    # this static Minecraft material; native target-reactive inputs stay separate.
    materials={r['material']:r for r in read(source/'materials/materials.json')}
    stage=materials['80CF79CE']['stages']['Pixel'];cb=stage['cbuffer']
    if bytes([0x43,12,0x52,13]) not in bytes(stage['bytecode']):
        raise ValueError('Source scope tint expression changed; inspect before baking')
    cb[13]=stage['tfx_constants'][12]
    plate=np.asarray(Image.open(source/'textures/80CF79CD_albedo.png').convert('RGB'),dtype=float)/255
    rgb=plate[...,0,None]*np.array(cb[12][:3])+plate[...,1,None]*np.array(cb[13][:3])+plate[...,2,None]*np.array(cb[14][:3])
    alpha=np.asarray(Image.open(source/'textures/80CF79CD_gstack.png').convert('RGBA'))[...,1]
    # Source shader colours are linear; PNG colour is sRGB. Black pattern areas
    # remain transparent through the original gstack green coverage channel.
    rgb=np.clip(rgb,0,1)
    rgb=np.where(rgb<=.0031308,rgb*12.92,1.055*rgb**(1/2.4)-.055)
    rgba=np.concatenate([np.uint8(rgb*255+.5),alpha[...,None]],axis=2)
    lx,ly,lw,lh=layout['entities']['80CF79CD'];color.paste(Image.fromarray(rgba),(lx,ly))
    # A scene-depth highlight pass has no static texture; keep its geometry but
    # route to a transparent texel instead of a random pixel of the gun plate.
    for b in bones:
        if b['name']=='mesh_80cf79cd_2_0':b['poly_mesh']['uvs']=[[3500/w,1-8/h] for _ in b['poly_mesh']['uvs']]
    color.putpixel((3500,8),(0,0,0,0))
    tex=out/'textures/gun/uv';tex.mkdir(parents=True,exist_ok=True)
    color.save(tex/'mountaintop.png');del color
    emission=Image.open(out/'textures/mountaintop_baked_emissive.png').convert('RGBA')
    emission.paste(glow,(x,y));emission.paste(Image.fromarray(rgba),(lx,ly))
    emission.save(tex/'mountaintop_emission.png');del emission
    scope=next(b for b in bones if b['name']=='mesh_80cf79cd_0_0')
    scope['name']+='_illuminated'
    write(tex/'mountaintop.surface.json',dict(translucent=False,
          translucent_bones=[scope['name'],'mesh_80cf79cd_2_0'],aim_only_bones=[scope['name']],
          idle=dict(emission='destiny2_gunpack:textures/gun/uv/mountaintop_emission.png')))
    display=dict(model='destiny2_gunpack:gun/mountaintop_geo',
          texture='destiny2_gunpack:gun/uv/mountaintop',animation='destiny2_gunpack:mountaintop_native',
          show_crosshair=True,iron_zoom=1.2,zoom_model_fov=70,
          transform=dict(scale=dict(thirdperson=[.6]*3,ground=[.6]*3,fixed=[1]*3)))
    from source_camera import build as camera_build, apply as camera_apply
    camera_apply(display,camera_build(root,'mountaintop',out))
    write(out/'display/guns/mountaintop_display.json',display)
    write(path,geo);write(out/'rig.json',rig)
    geometry_report=read(out/'geometry_report.json')
    geometry_report.update(sha256=hashlib.sha256(path.read_bytes()).hexdigest(),
                          material_status='baked dyes, emissive body lights and static source ADS pattern',
                          anchors_assembled=True,animations='see animation provenance')
    write(out/'geometry_report.json',geometry_report)
    write(out/'assembly_report.json',dict(model_scale=model_scale,anchors=rig['anchors'],hands=rig['hands'],
          body_lights=dict(material='80CF7CD4',shader_texture_slot=4,texture='80A6832B',atlas_rect=tile,bone=old['name'],
                       shader_gain=5,adaptation='source additive intensity to alpha plus emissive pass'),
          reticle=dict(material='80CF79CE',entity='80CF79CD',bone=scope['name'],
                       plate='80CF79CD_albedo.png',coverage='80CF79CD_gstack.png green',
                       tint_source='TFX lerp_constant 12 -> cb0[13], endpoint 0',
                       tint=cb[13],ads_gain=1,mode='static ADS profile; target-reactive inputs not reconstructed'),
          limitations=['Lens environment reflection is not reconstructed','Scene-depth target highlighting is not reconstructed',
                       'Rigid Minecraft arm calibration, no native finger IK'],installed=False))
    print('ASSEMBLED: camera, idle_view, iron_view, fixed, ground, thirdperson_hand, left/right hands, source reticle and body lights')


if __name__=='__main__':main()
