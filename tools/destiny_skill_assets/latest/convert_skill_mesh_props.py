"""Convert native rigid GBuffer skill props, preserving source shader boundaries.

Original faces, UVs and normals are retained. No cubes, generated geometry,
unrelated textures, guessed glow or transparent-as-opaque material substitution.
Dynamic bone freezing is rejected by default. The explicit Twilight-only option
allows an audited object-bind snapshot, retaining its source bone/grip evidence
and declaring that native internal mesh animation is not reconstructed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,base64,hashlib,json,math,shutil,struct,sys,uuid
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from PIL import Image
from scipy.spatial.transform import Rotation
from trace_player import resource,u32
from trace_action_graph import typed
from decode_action_selectors import fnv
from collect_named_melee_actions import ref,save

B=np.array([[0,1,0],[0,0,1],[-1,0,0]],float)
C=np.diag([1,-1,1])@B
SLUGS={'80A5BB42':'sentinel_shield','80C2FAAB':'hammer_of_sol','80C2F2E9':'burning_maul','80C2EAD8':'arc_staff',
 '80C393B8':'winter_wrath_staff','80C393FC':'silence_sickle_projectile','80C39272':'squall_sickle_projectile',
 '80C392C8':'silence_sickle','80C392BD':'squall_sickle','80C37823':'knife_projectile','80C37834':'hunter_knife',
 '80C2E1C2':'spectral_blades','80C39950':'withering_blade_projectile','80CEC971':'hunter_knife_current','80C38BC4':'throwing_hammer_shared_default',
 '80C34DEB':'gathering_storm_staff_source','80CECD75':'blade_barrage_native_knife_fan','80C3114F':'shield_throw_native_projectile',
 '80A5AA11':'daybreak_native_sword','80C33393':'twilight_arsenal_native_axe','80C3334E':'twilight_arsenal_native_axe_alternate'}
TWILIGHT_SNAPSHOT_ENTITIES={'80C33393','80C3334E'}
OPAQUE_COPY={'d07d52fa6bab45dbd4017449a049edeef0926359f48cec3985fc7172cfaaf6fa',
 '7ac1da2b067e40ca08abe613b5c6c38ff548389c756f6deb5ee8af1348bd470d',
 'eb54c9938de993d327c8ab32e63cfb844a0ad280edc992df6e42afd7e987f814',
 '8bf9e60053e2b12893135746b4772ba2f202cde2d8af60cf8f16081a9ae9f123'}
SHIELD='273437a8d1baf02cd89e79070eb26aecc862126d131adb0befdf67f1b9f093c0'
SPECTRAL='cd346447aeaf8a22877bb38537970845b0c8a093d4ba1e995ff2a2e7fa104230'
def srgb(a):return np.where(a<=.0031308,a*12.92,1.055*np.maximum(a,0)**(1/2.4)-.055)
def linear(a):return np.where(a<=.04045,a/12.92,((a+.055)/1.055)**2.4)
def write_image(p,data):Image.fromarray(np.rint(np.clip(data,0,1)*255).astype('uint8'),'RGBA').save(p)
def material(source,mat,out,slug):
    stage=mat['stages']['Pixel'];cb=np.asarray(stage['cbuffer'],float);textures={t['slot']:t for t in stage['textures']}
    program=source/'materials'/(mat['material']+'_Pixel.bin');digest=ref(program)['sha256']
    receipt=dict(material=mat['material'],pixel=ref(program),vertex=ref(source/'materials'/(mat['material']+'_Vertex.bin')),
        source_texture_slots=stage['textures'],source_cbuffer=stage['cbuffer'],source_tfx_bytecode=stage['bytecode'],native_dynamic_shader_recovered=False)
    def tex(slot):
        row=textures[slot];data=np.asarray(Image.open(row['file']).convert('RGBA'),float)/255
        return data
    if digest==SPECTRAL:
        albedo=np.ones((4,4,4));albedo[:,:,:3]=srgb(cb[0,:3]);receipt.update(mode='exact_source_constant_output_o0',base_color_program_evaluated=True)
    else:
        albedo=tex(0).copy();albedo[:,:,3]=1
        receipt.update(mode='original_material_slot0_only',base_color_program_evaluated=False,
            limitations=['Original source texture is retained. View/time/vertex-dependent native material color is not reconstructed.'])
        if digest in OPAQUE_COPY:
            receipt.update(mode='exact_source_t0_to_o0',base_color_program_evaluated=True,limitations=[])
        elif digest==SHIELD:
            original=linear(albedo[:,:,:3]) if textures[0]['srgb'] else albedo[:,:,:3]
            emission=tex(1)[:,:,3,None]*cb[2,:3]*cb[3,:3]
            alpha=1-np.clip((original+emission).max(2,keepdims=True)-1,0,1)
            color=original*alpha+emission;color/=np.maximum(1,color.max(2,keepdims=True))
            albedo[:,:,:3]=srgb(color)
            receipt.update(mode='exact_source_shield_t0_t1_constants_to_o0',base_color_program_evaluated=True,limitations=[])
            emission_image=np.ones_like(albedo);emission_image[:,:,:3]=srgb(emission)
            write_image(out/(slug+'_emission.png'),emission_image)
            receipt['emission_evidence']=ref(out/(slug+'_emission.png'))
    path=out/(slug+'.png');write_image(path,albedo);receipt['output']=ref(path)
    return path,receipt

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--source',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--entities',nargs='+',help='Bounded original entity set; unselected entities remain research only');ap.add_argument('--allow-twilight-object-bind-snapshot',action='store_true',help='Explicit incomplete MC object-bind snapshot for the two audited single-bone Twilight props only');ap.add_argument('--install',action='store_true');a=ap.parse_args()
    out=a.out.resolve();out.mkdir(parents=True,exist_ok=True);(out/'meshes').mkdir(exist_ok=True);(out/'textures').mkdir(exist_ok=True)
    source=a.source.resolve();meshes=json.loads((source/'skill_meshes.json').read_bytes());mats={r['material']:r for r in json.loads((source/'materials/materials.json').read_bytes())}
    labels={int(fnv(n),16):n for n in ['grip','primary_weapon','secondary_weapon']}
    rows=[];files=[]
    for row in meshes:
        if a.entities and row['entity'] not in a.entities:continue
        entity=row['entity'];slug=SLUGS[entity];accepted=[p for p in row['parts'] if p['stage']=='GenerateGbuffer']
        if len({p['material'] for p in accepted})!=1:raise ValueError('GBuffer material atlas required: '+entity)
        snapshot=a.allow_twilight_object_bind_snapshot and entity in TWILIGHT_SNAPSHOT_ENTITIES
        if snapshot:
            limits=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh/twilight_limits_run1/twilight_mesh_limits.json')
            audit=limits.parent/'twilight_rig_audit_run1.json'
            if not audit.exists():raise ValueError('Original bind/inverse audit is required for Twilight snapshot')
            audited=json.loads(audit.read_bytes())
            if audited.get('default_inverse_pair_verified')is not True:raise ValueError('Original bind/inverse matrices are not verified')
            if row['skeleton']!='80C332CE' or len(row['bones'])!=2 or row['bones'][1]['parent']!=0 or row['bones'][0]['parent']!=-1:
                raise ValueError('Whitelisted Twilight source rig changed')
            if not all(math.isclose(b['scale'],1,abs_tol=1e-6)for b in row['bones']):raise ValueError('Source snapshot scale differs')
        mesh_bones=[];weight_proof=[]
        for p in accepted:
            if 'lod' not in p:raise ValueError('Source MostDetailed LOD receipt missing')
            if p['weights']:
                if len(p['weights'])!=len(p['positions']):raise ValueError('Skin weights incomplete')
                for w in p['weights']:
                    weighted=[(int(i),v) for i,v in zip(w['indices'],w['values']) if v>0]
                    if len(weighted)!=1 or weighted[0][0]!=(1 if snapshot else 0) or not (math.isclose(weighted[0][1],255,abs_tol=.02) or math.isclose(weighted[0][1],1,abs_tol=1e-5)):
                        raise ValueError('Articulated/weighted source prop cannot become static: '+entity)
                root=row['bones'][0]
                if root['parent']!=-1 or not np.allclose(root['position'],0,atol=1e-6) or not np.allclose(root['rotation'],[0,0,0,1],atol=1e-6) or not math.isclose(root['scale'],1,abs_tol=1e-6):
                    raise ValueError('Non-identity rigid root requires explicit source frame conversion')
                mode='every_source_vertex_100_percent_bone1_object_bind_snapshot' if snapshot else 'every_source_vertex_100_percent_identity_root0'
            else:mode='native_unskinned_entity_mesh'
            lookup={int(v):i for i,v in enumerate(p['vertex_indices'])};tris=[[lookup[int(v)] for v in tri] for tri in p['triangles']]
            positions=np.asarray(p['positions'],float)@B.T*16;normals=np.asarray(p['normals'],float)@B.T
            mesh_bones.append(dict(name='native_part_'+str(p['index']),pivot=[0,0,0],poly_mesh=dict(normalized_uvs=True,
                positions=positions.round(7).tolist(),normals=normals.round(7).tolist(),uvs=p['uv'],polys=[[[i,i,i] for i in tri] for tri in tris])))
            weight_proof.append(dict(part=p['index'],lod=p['lod'],vertices=len(p['positions']),triangles=len(tris),proof=mode,material=p['material']))
        if not mesh_bones:continue
        image,matreceipt=material(source,mats[accepted[0]['material']],out/'textures',slug);size=Image.open(image).size
        geometry=dict(format_version='1.12.0',**{'minecraft:geometry':[dict(description=dict(identifier='geometry.native_skill_'+slug,
            texture_width=size[0],texture_height=size[1],visible_bounds_width=4,visible_bounds_height=4,visible_bounds_offset=[0,0,0]),bones=mesh_bones)]},
            runtime_length_contract=dict(storage='source_lengths_times_16_Bedrock_pixels',reader='NativeSkillMeshAssets.mesh',conversion='NativeSkillMetric.blocks(position_pixels/16)',source_geometry_unchanged=True))
        if snapshot:
            geometry.update(source_mesh_display_mode='MC_static_object_bind_snapshot',native_internal_mesh_animation_verified=False,
                source_bind_snapshot=dict(schema=1,source_entity=entity,source_skeleton=row['skeleton'],weighted_bone=1,
                    source_object_bind_bones=row['bones'],geometry_space='source_model_object_bind',runtime_palette='bind_times_inverse_bind_identity',
                    source_limits=ref(limits),source_bind_inverse_audit=ref(audit),dynamic_animation_decoded=False,
                    adaptation='Original object bind vertices are preserved. No second bone1 rotation is applied. Native internal mesh animation is not replayed.'))
        gp=out/'meshes'/(slug+'.json');save(gp,geometry)
        # A verified native grip/root frame; never infer a grip from its silhouette.
        frame=np.eye(4);grip=None;anchor=None;locator_sources=[]
        for component in row['components']:
            cp=source/'raw'/(component['hash']+'.bin');data=cp.read_bytes();head=resource(data,16);body=resource(data,24)
            if body and body[0]==0x8080819D:
                for at in typed(data,body[1]+0xB8,48,0x808081A9):
                    if labels.get(u32(data,at+40))!='grip':continue
                    if grip:raise ValueError('Ambiguous native grip')
                    values=struct.unpack_from('<8f',data,at);parent=u32(data,at+36)
                    if parent!=0 or not math.isclose(values[7],1,abs_tol=1e-5):raise ValueError('Non-root grip requires original object transform')
                    frame[:3,:3]=Rotation.from_quat(values[:4]).as_matrix();frame[:3,3]=values[4:7]
                    grip=dict(component=ref(cp),marker_schema='808081A9',offset=at,name_hash=f'{u32(data,at+40):08X}',parent=parent,
                        raw48_hex=data[at:at+48].hex(),xyzw_xyz_scale=list(values),source_owner_entity=entity)
            if head and head[0]==0x80803197:
                value=head[1]+0x360
                if struct.unpack_from('<II',data,value)!=(int(component['hash'],16),0x80803573):raise ValueError('Equipped anchor runtime differs')
                definition=struct.unpack_from('<Q',data,value+8)[0]
                if struct.unpack_from('<IIQ',data,definition)!=(int(component['hash'],16),0x80803572,value):raise ValueError('Equipped anchor reciprocal source differs')
                name=u32(data,definition+16)
                anchor=dict(component=ref(cp),schema='80803197',field_offset='0x360',field_name='m_equipped_item_anchor',field_name_hash=fnv('m_equipped_item_anchor'),
                    runtime_offset=value,source_offset=definition,source_raw160_hex=data[definition:definition+160].hex(),marker_literal=f'{name:08X}',locator=labels.get(name),
                    source_equipped_anchor_literal_confirmed=True,consumer_scope='Prop-owned equipped item anchor declaration; native live actor attachment dispatch not recovered')
        inv=np.linalg.inv(frame);converted=np.eye(4);converted[:3,:3]=C@inv[:3,:3]@C.T;converted[:3,3]=C@inv[:3,3]
        evidence=dict(entity=entity,model=row['model'],model_parent=row['model_parent'],source=ref(source/'skill_meshes.json'),entity_raw=ref(source/'raw'/(entity+'.bin')),
            source_mesh_root=row['bones'][0] if row['bones'] else None,grip=grip,equipped_anchor=anchor,source_frame_kind='original_grip' if grip else 'source_rig_root',
            source_mesh_grip_present=grip is not None,mesh_to_locator=converted.reshape(-1,order='F').tolist(),
            position_basis_before_runtime_Y_reflection=B.tolist(),position_basis_after_runtime_Y_reflection=C.tolist(),units_per_metre=16,
            runtime_length_contract=dict(geometry_storage='source_lengths_times_16_Bedrock_pixels',locator_translation_storage='source_lengths',reader='NativeSkillMeshAssets',conversion='NativeSkillMetric.blocks(source_length)',historical_units_per_metre_is_storage_only=True),
            runtime=ref(gp),texture=ref(image),material=matreceipt,rigid_proof=weight_proof,
            omitted_parts=[dict(index=p['index'],lod=p['lod'],stage=p['stage'],material=p['material'],vertices=len(p['positions']),triangles=len(p['triangles'])) for p in row['parts'] if p['stage']!='GenerateGbuffer'],
            native_locator_selection_verified=False,native_visibility_timing_verified=False,
            native_base_color_complete=matreceipt['base_color_program_evaluated'],native_material_complete=False,
            material_limitations=['Runtime color texture is present. Original normal/material GBuffer programs and any omitted stages are not fully ported.'])
        if snapshot:evidence.update(source_mesh_display_mode='MC_static_object_bind_snapshot',native_internal_mesh_animation_verified=False,
            source_bind_snapshot=geometry['source_bind_snapshot'],snapshot_limitations=['Original source is rigid to bone1, not a native fully static root0 prop. Internal animation/sequencer is not decoded or played.'])
        ep=out/(slug+'_source.json');save(ep,evidence);evidence['source_evidence']=ref(ep);rows.append(evidence)
        if a.install:
            assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod');targets={gp:assets/'skill_meshes'/gp.name,image:assets/'textures/skill_meshes'/image.name}
            for src,dest in targets.items():
                dest.parent.mkdir(parents=True,exist_ok=True)
                if dest.exists() and dest.read_bytes()!=src.read_bytes():raise ValueError('Existing skill mesh asset differs; refusing user modification overwrite: '+str(dest))
                shutil.copy2(src,dest);files.append(ref(dest))
    save(out/'mesh_output_index.json',dict(source_version='245048.26.10.05.2202.v500_live.main',tool=ref(__file__),source=ref(source/'skill_meshes.json'),
        mesh_count=len(rows),meshes=rows,installed=files,limitations=['GBuffer only. Omitted original transparent/distortion parts are explicitly indexed.',
        'Native view/time/vertex shader programs for hammer and Stasis props remain incomplete; source slot0 imagery is retained and labeled.',
        'Grip inverse and equipped-anchor literal are source values. Native live visibility/attachment dispatch is not asserted.']))
    print('converted',len(rows),'installed',len(files))
    for r in rows:print(r['entity'],_project_path(Path(r['runtime']['path'])).name,r['source_frame_kind'],r['equipped_anchor']['locator'] if r['equipped_anchor'] else None,r['material']['mode'])
if __name__=='__main__':main()
