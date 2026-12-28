"""Publish owned native props with explicit Minecraft attachment adaptation.

This joins current item selector receipts, typed component ownership, exact
hash64 entity references, source mesh/grip receipts and admitted body sockets.
It does not recover live native item selection, visibility or release events.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,shutil,sqlite3,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0,str(_project_path(Path(__file__)).parent))
from collect_named_melee_actions import ref,save
from trace_action_graph import typed
from trace_player import u32
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
BASE=EV/'remaining_actions_mesh_20261012'
MESH=_project_path(BASE/'mesh')
# Exact configured prop literals; duplicate shared/default references are excluded.
PROPS={
 2747500761:[('80C2FA8C','80C3D626',19912,'80C2FAAB','held_prop_equipped_anchor','primary_weapon')],
 2747500760:[('80C2F254','80C3B34B',18952,'80C2F2E9','held_prop_equipped_anchor','primary_weapon')],
 4260353952:[('80A5BB07','80C37C98',21440,'80A5BB42','held_prop_equipped_anchor','secondary_weapon')],
 2722573682:[('80C2E1B9','80C391B1',18280,'80C2E1C2','held_prop_equipped_anchor','primary_weapon')],
 3769507633:[('80C2EA93','80C3A26A',19144,'80C2EAD8','held_prop_equipped_anchor','primary_weapon')],
 3683904166:[('80C38DDB','80C31583',19240,'80C393B8','held_prop_equipped_anchor','primary_weapon')],
 2625980631:[('80C38CF2','80C314D4',70080,'80C392C8','ability_projectile_mesh_reused_for_MC_hand_display','secondary_weapon'),
             ('80C38CF2','80C314D4',70696,'80C392BD','ability_projectile_mesh_reused_for_MC_hand_display','primary_weapon')],
 4016776975:[('80C31036','80C31034',23480,'80CEC971','ability_melee_prop_original_grip_MC_slot_assignment','primary_weapon')],
 4016776972:[('80C31036','80C31034',23480,'80CEC971','ability_melee_prop_original_grip_MC_slot_assignment','primary_weapon')],
}
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--converted',type=Path,default=MESH/'converted_run1');ap.add_argument('--out',type=Path,default=MESH/'publication_run1');ap.add_argument('--additional',action='store_true',help='Stage only owned Gathering Storm and Blade Barrage additions');ap.add_argument('--shield-throw',action='store_true');ap.add_argument('--daybreak',action='store_true');ap.add_argument('--twilight',action='store_true');ap.add_argument('--throwing-hammer',action='store_true');ap.add_argument('--install-sockets',action='store_true');ap.add_argument('--install',action='store_true');a=ap.parse_args()
 out=a.out.resolve();out.mkdir(parents=True,exist_ok=True)
 joinpath=_project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
 join=json.loads(joinpath.read_bytes());items={r['inventory_hash']:r for r in join['records']}
 indexpath=a.converted/'mesh_output_index.json';index=json.loads(indexpath.read_bytes());meshes={r['entity']:r for r in index['meshes']};meshsource=_project_path(Path(index['source']['path'])).parent
 props=PROPS if not a.additional else{
  3769507632:[('80C31029','80C3CC7C',16720,'80C34DEB','ability_projectile_mesh_reused_for_MC_hand_display','primary_weapon')],
  375052471:[('80A5BEDB','80C38AA8',70304,'80CECD75','ability_projectile_mesh_reused_for_MC_hand_display','primary_weapon')]}
 if a.shield_throw:props={4220332374:[('80A5B1F0','80A5B1EE',15176,'80C3114F','ability_projectile_mesh_reused_for_MC_hand_display','secondary_weapon')]}
 if a.daybreak:props={2274196886:[('80A5A9D4','80C3477F',19128,'80A5AA11','held_prop_equipped_anchor','primary_weapon')]}
 if a.twilight:props={4260353955:[('80A5B074','80C345B2',20744,'80C33393','ability_projectile_mesh_reused_for_MC_hand_display','primary_weapon')]}
 if a.throwing_hammer:props={852252789:[('80C30E52','80C30E50',16520,'80C38BC4','ability_projectile_mesh_reused_for_MC_hand_display','primary_weapon')]}
 if(a.additional or a.shield_throw or a.daybreak or a.twilight or a.throwing_hammer)and a.install:raise ValueError('Additional batch must not overwrite active registry; use --install-sockets and parent merge')
 socketpath=_project_path(BASE/'sockets/run1/socket_index.json');sockets=json.loads(socketpath.read_bytes());db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
 dirs=[meshsource/'raw',MESH/'raw',EV/'priority_actions_20261012/owned_run1/raw',EV/'raw',
       EV/'sequence_cast_batch_20261012/owned_run1/raw',EV/'named_melee_batch_20261011/owned_run1/raw',EV/'melee_source_batch_20261011/class_super_source/raw']
 sourcefiles=set();contracts=[];byitem={}
 def raw(h):
  p=next((d/(h+'.bin')for d in dirs if(d/(h+'.bin')).exists()),None)
  if not p:raise ValueError('Missing original raw: '+h)
  sourcefiles.add(p);return p
 for inventory,entries in props.items():
  item=items[inventory];ip=_project_path(Path(item['source']['path']))
  if ref(ip)!=item['source']:raise ValueError('Item source receipt differs')
  sourcefiles.add(ip)
  for wrapper,component,at,entity,role,locator in entries:
   properties=[p for p in item['property_rows']if p['conditional_wrapper']==wrapper]
   if not properties:raise ValueError('Exact item selector does not own wrapper')
   wp=raw(wrapper);cp=raw(component);data=wp.read_bytes();owned=[o for o in typed(data,8,12,0x80809ACD)if u32(data,o)==int(component,16)]
   if len(owned)!=1:raise ValueError('Wrapper component owner ambiguous')
   comp=cp.read_bytes();h64=struct.unpack_from('<Q',comp,at)[0]
   hits=list(db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(f'{h64:016X}',)))
   hits=[h for h in hits if h[0]==int(entity,16)]
   if not hits:raise ValueError('Source literal does not resolve expected entity')
   meta=db.execute('SELECT class,package,entry_index FROM entries WHERE hash=?',(int(entity,16),)).fetchone()
   if meta[0]!=0x80809AD8:raise ValueError('Source mesh owner is not entity')
   mesh=meshes[entity]
   if role=='held_prop_equipped_anchor' and mesh['equipped_anchor']['locator']!=locator:raise ValueError('Prop equipped-anchor literal differs')
   contract=dict(inventory_hash=inventory,item_hash=item['source_hash'],catalog_contexts=item['catalog_contexts'],
    source_item=item['source'],selector_join=ref(joinpath),selector_properties=properties,
    wrapper=ref(wp),wrapper_component_owner_row=owned[0],wrapper_component_owner_raw12_hex=data[owned[0]:owned[0]+12].hex(),
    component=ref(cp),entity_reference_offset=at,entity_reference_hash64=f'{h64:016X}',entity_reference_raw8_hex=comp[at:at+8].hex(),
    hash64_records=[dict(hash32=f'{h[0]:08X}',schema=f'{h[1]:08X}',package=h[2],record_offset=h[3])for h in hits],
    entity=entity,entity_class=f'{meta[0]:08X}',entity_package=meta[1],entity_entry_index=meta[2],
    source_mesh=mesh['source_evidence'],source_role=role,MC_locator_assignment=locator,
    configured_item_to_prop_resource_confirmed=True,actual_item_selected=False,native_phase_visibility_verified=False,
    native_held_prop_selection_verified=False,native_locator_selection_verified=False,
    source_binding_scope='Current item conditional configuration owns exact prop entity and original geometry; native live selector/attachment/visibility remains unverified.')
   if a.throwing_hammer:
    from trace_player import resource
    schema,origin=resource(comp,24)
    if schema!=0x808034BA:raise ValueError('Throwing Hammer modifier schema differs')
    modifier_rows=typed(comp,origin+0xA8,56,0x8080386B)
    exact=[(ordinal,o,resource(comp,o+48))for ordinal,o in enumerate(modifier_rows)
      if u32(comp,o+16)==0xCE3240C0 and resource(comp,o+48)==(0x80803685,16480)]
    if len(exact)!=1 or at!=exact[0][2][1]+40 or not any(p['local_parameter_key']=='CE3240C0'for p in properties):
     raise ValueError('Throwing Hammer item-key-owned entity definition differs')
    ordinal,o,value=exact[0]
    contract['exact_item_key_entity_modifier']=dict(item_local_key='CE3240C0',modifier_array_schema='8080386B',
     ordinal=ordinal,row_offset=o,row_raw56_hex=comp[o:o+56].hex(),value_schema='80803685',value_offset=value[1],
     value_raw80_hex=comp[value[1]:value[1]+80].hex(),entity_literal_offset_in_value=40,
     boundary='The configured Throwing Hammer key owns this entity reference independently of the same entity in the shared default. Live item selection is unverified.')
   ep=out/(str(inventory)+'_'+entity+'_binding_source.json');save(ep,contract);contract['evidence']=ref(ep)
   contracts.append(contract);byitem.setdefault(inventory,[]).append((contract,mesh,locator))
 bindings=[];installed=[];used=set()
 assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod');socketout=assets/'guardian_skill_sockets'
 for row in sockets['curves']:
  body=_project_path(Path(row['body']['path']));doc=json.loads(body.read_bytes());inventory=doc.get('inventory_hash')
  if inventory not in byitem:continue
  if ref(body)!=row['body']:raise ValueError('Body resource differs from socket source')
  for contract,mesh,locator in byitem[inventory]:
   if row['locator']!=locator:continue
   curve=_project_path(Path(row['curve']['path']));cdoc=json.loads(curve.read_bytes())
   if ref(curve)!=row['curve']or cdoc['body_resource']!=row['body']:raise ValueError('Body socket receipt differs')
   slug=_project_path(Path(mesh['runtime']['path'])).stem;curveDest=socketout/curve.name
   binding=dict(body_clip=row['body_clip'],body_sha256=row['body']['sha256'],view='tp',
    mesh='destiny2mod:skill_meshes/'+slug+'.json',mesh_sha256=mesh['runtime']['sha256'],
    texture='destiny2mod:textures/skill_meshes/'+slug+'.png',texture_sha256=mesh['texture']['sha256'],
    socket_curve='destiny2mod:guardian_skill_sockets/'+curve.name,socket_sha256=row['curve']['sha256'],
    hand=row['hand'],locator=locator,mesh_to_locator=mesh['mesh_to_locator'],source_binding_confirmed=True,hide_held=True,
    source_evidence=dict(item_prop=contract['evidence'],mesh=mesh['source_evidence'],socket=row['curve'],source_version=index['source_version']),
    source_role=contract['source_role'],attachment_policy='MC_slot_using_native_locator_and_source_mesh_frame',
    source_frame_kind=mesh['source_frame_kind'],source_mesh_grip_present=mesh['source_mesh_grip_present'],
    source_equipped_anchor_literal_confirmed=mesh['equipped_anchor']is not None,native_locator_selection_verified=False,
    native_held_prop_selection_verified=contract['native_held_prop_selection_verified'],
    native_visibility_timing_verified=False,visible_start_ticks=0,visible_end_ticks=cdoc['source_end_ticks'],
    MC_assignment=('Use prop-owned equipped anchor literal and original source frame on matching native body locator. 'if mesh['equipped_anchor']else
     'Use same-skill original projectile/near-hand prop geometry and original source frame on explicitly assigned MC hand locator. ')+
     'Visibility spans this MC source cast; original live visibility dispatch and exact native hand selection are unresolved.',
    native_base_color_complete=mesh['native_base_color_complete'],native_material_complete=False)
   if mesh.get('source_mesh_display_mode')=='MC_static_object_bind_snapshot':
    binding.update(source_mesh_display_mode=mesh['source_mesh_display_mode'],native_internal_mesh_animation_verified=False,
        source_bind_snapshot=mesh['source_bind_snapshot'])
    binding['MC_assignment']+=' Explicit MC static object-bind snapshot of source entity80C33393 on the existing primary hand socket. Alternate owned entity80C3334E is preserved separately; native live entity selection and internal bone animation are unverified. No duplicated or dual-hand axe assignment is inferred.'
   bindings.append(binding);used.add(contract['entity'])
   if a.install or a.install_sockets:
    curveDest.parent.mkdir(parents=True,exist_ok=True)
    if curveDest.exists()and curveDest.read_bytes()!=curve.read_bytes():raise ValueError('Existing socket differs; refusing user-edited overwrite')
    shutil.copy2(curve,curveDest);installed.append(ref(curveDest))
 registry=dict(schema=1,policy='native_locator_at_MC_articulated_wrist',source_version=index['source_version'],bindings=bindings,
  limitations=['Only source-owned casts with admitted native socket curves are bound. No legacy hand-authored attacks are promoted to native. ',
   'Mesh geometry is original source GBuffer/MostDetailed LOD; original transparent/distortion shaders and dynamic material programs remain partial.',
   'MC attachment assignments and full-cast visibility are explicit adaptations. Source live hand selection, native visibility and game rendering remain unverified.'])
 rp=out/('new_bindings.json'if a.additional or a.shield_throw or a.daybreak or a.twilight or a.throwing_hammer else'guardian_skill_meshes.json');save(rp,registry)
 if a.install:
  dest=assets/'guardian_skill_meshes.json'
  if dest.exists()and dest.read_bytes()!=rp.read_bytes():raise ValueError('Existing mesh registry differs; review before overwriting')
  shutil.copy2(rp,dest);installed.append(ref(dest))
 # Freeze every own raw prop, original shader/texture tag, and item ownership input.
 tags={p.stem for p in sourcefiles};tags.update(p.stem for p in(meshsource/'raw').glob('*.bin'))
 mats=json.loads((meshsource/'materials/materials.json').read_bytes())
 for m in mats:
  for s in m['stages'].values():
   if s.get('shader'):tags.add(s['shader'])
   tags.update(t['tag']for t in s['textures'])
 (out/'source_tags.txt').write_text('\n'.join(sorted(tags))+'\n',encoding='ascii')
 save(out/'publication_index.json',dict(tool=ref(__file__),source_version=index['source_version'],source_lock=ref(EV/'source_lock_extended.json'),
  mesh_index=ref(indexpath),socket_index=ref(socketpath),registry=ref(rp),contracts=contracts,binding_count=len(bindings),body_clip_count=len({b['body_clip']for b in bindings}),
  used_entities=sorted(used),installed=installed,source_tags=len(tags),compiled=False,packaged=False,game_verified=False,multiplayer_verified=False))
 print('bindings',len(bindings),'source entities',len(used),'source tags',len(tags),'installed files',len(installed))
if __name__=='__main__':main()
