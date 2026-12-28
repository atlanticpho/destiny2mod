"""Describe exact Twilight prop geometry, single-bone binding and open animation scope.

This bounded receipt follows only the already owned item wrapper/entity literals.
It neither applies a guessed bind rotation nor exports frozen dynamic skinning.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json, math, sqlite3, struct, sys
from collections import Counter
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0,str(_project_path(Path(__file__)).parent))
from collect_named_melee_actions import ref,save
from trace_player import resource,u32
from trace_action_graph import typed
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
BASE=EV/'remaining_actions_mesh_20261012/mesh'

def main():
 source=_project_path(BASE/'props_run5');out=_project_path(BASE/'twilight_limits_run1');out.mkdir(parents=True,exist_ok=True)
 wp=EV/'sequence_cast_batch_20261012/owned_run1/raw/80A5B074.bin'
 cp=EV/'melee_source_batch_20261011/class_super_source/raw/80C345B2.bin'
 w=wp.read_bytes();c=cp.read_bytes();owners=[o for o in typed(w,8,12,0x80809ACD)if u32(w,o)==0x80C345B2]
 if len(owners)!=1:raise ValueError('Ambiguous exact owned Twilight component')
 db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
 joinpath=_project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
 item=next(r for r in json.loads(joinpath.read_bytes())['records']if r['inventory_hash']==4260353955)
 properties=[p for p in item['property_rows']if p['conditional_wrapper']=='80A5B074']
 if not properties or ref(item['source']['path'])!=item['source']:raise ValueError('Exact current Twilight selector missing')
 meshrows=json.loads((source/'skill_meshes.json').read_bytes());rows=[]
 for entity,at in [('80C33393',20744),('80C3334E',70016)]:
  h64=struct.unpack_from('<Q',c,at)[0]
  hits=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(f'{h64:016X}',)).fetchall()
  if not any(h[0]==int(entity,16)for h in hits):raise ValueError('Source literal mismatch')
  row=next(r for r in meshrows if r['entity']==entity);parts=[];components=[];markers=[]
  for p in row['parts']:
   dist=Counter();invalid=0
   for weight in p['weights']:
    weighted=[(int(i),v)for i,v in zip(weight['indices'],weight['values'])if v>0]
    if len(weighted)!=1 or not math.isclose(weighted[0][1],255,abs_tol=.02):invalid+=1
    else:dist[weighted[0][0]]+=1
   parts.append(dict(index=p['index'],lod=p['lod'],stage=p['stage'],material=p['material'],vertices=len(p['positions']),
    triangles=len(p['triangles']),source_weight_records=len(p['weights']),rigid_bone_counts=dict(dist),non_rigid_vertex_count=invalid,
    positions_source_min=[min(v[i]for v in p['positions'])for i in range(3)],positions_source_max=[max(v[i]for v in p['positions'])for i in range(3)]))
  ep=source/'raw'/(entity+'.bin');ed=ep.read_bytes();component_owners={u32(ed,o):o for o in typed(ed,8,12,0x80809ACD)}
  for comp in row['components']:
   p=source/'raw'/(comp['hash']+'.bin');b=p.read_bytes();head=resource(b,16);body=resource(b,24)
   receipt=dict(hash=comp['hash'],source=ref(p),head_schema=f'{head[0]:08X}'if head else None,head_offset=head[1]if head else None,
    body_schema=f'{body[0]:08X}'if body else None,body_offset=body[1]if body else None,entity_owner_offset=component_owners[int(comp['hash'],16)],
    reader_recognizes_as_entity_sequence=head is not None and head[0]==0x80809479,internal_animation_decoded=False)
   components.append(receipt)
   if body and body[0]==0x8080819D:
    for off in typed(b,body[1]+0xB8,48,0x808081A9):
     markers.append(dict(source=ref(p),schema='808081A9',offset=off,name_hash=f'{u32(b,off+40):08X}',
      parent=u32(b,off+36),xyzw_xyz_scale=list(struct.unpack_from('<8f',b,off)),raw48_hex=b[off:off+48].hex()))
  grips=[m for m in markers if m['name_hash']=='2E085C75']
  if len(grips)!=1 or grips[0]['parent']!=0:raise ValueError('Original root grip missing/ambiguous')
  rows.append(dict(entity=entity,source_entity=ref(ep),entity_reference_offset=at,entity_reference_hash64=f'{h64:016X}',
   entity_reference_raw16_hex=c[at-8:at+8].hex(),hash64_records=[dict(hash=f'{h[0]:08X}',schema=f'{h[1]:08X}',package=h[2],offset=h[3])for h in hits],
   model=row['model'],model_parent=row['model_parent'],model_rotation_offset=row['model_rotation_offset'],model_translation_offset=row['model_translation_offset'],
   source_skeleton=row['skeleton'],source_object_bind_bones=row['bones'],parts=parts,components=components,markers=markers,original_grip=grips[0],
   source_role='ability_projectile_mesh_reused_for_MC_hand_display',source_equipped_anchor_literal_confirmed=False,
   geometry_exported=True,runtime_converted=False,runtime_bound=False,native_internal_animation_verified=False))
 alt=_project_path(BASE/'props_run6/skill_meshes.json');altrow=next(r for r in json.loads(alt.read_bytes())if r['entity']=='80C30138')
 save(out/'twilight_mesh_limits.json',dict(tool=ref(__file__),source_version='245048.26.10.05.2202.v500_live.main',
  source_freeze=ref(source/'source_freeze_receipt.json'),source_export=ref(source/'skill_meshes.json'),inventory_hash=4260353955,
  source_item=item['source'],source_selector_join=ref(joinpath),selector_properties=properties,wrapper=ref(wp),wrapper_owner_offset=owners[0],component=ref(cp),
  props=rows,remaining_exact_literal=dict(offset=71432,hash64='2BE24F7B65790000',entity='80C30138',source=ref(alt),
   model=altrow['model'],parts=len(altrow['parts']),bones=len(altrow['bones']),conclusion='This exact alternate entity has no exported model.'),
  geometry_space_evidence=[dict(source=ref(_project_path(ROOT/'tools/weapon_pipeline/convert.py')),scope='rig.json note explicitly records object bind space, flat_object_bind_axes'),
   dict(source=ref(_project_path(ROOT/'build/weapon-tools/tiger-source/Tiger.Schema.Entity/DynamicMeshPart.cs')),scope='TransformPositions applies model scale/translation; no bone rotation is multiplied into source vertices.'),
   dict(source=ref(_project_path(ROOT/'build/weapon-tools/tiger-source/Tiger.Schema.Entity/Entity.cs')),scope='Head schema80809479 is recognized by existing reader as EntitySequencer, not proof of recovered internal animation.')],
  limitations=['All native geometry is retained in raw source export. No conversion was rejected merely because the rigid owner index is1.',
   '100 percent single-bone geometry may be shown as an explicitly incomplete object bind snapshot after native bind/inverse consistency is checked.',
   'Do not apply bone1 object bind rotation to already object bind vertices a second time. Dynamic bone motion/sequencer curves and native held-slot selection remain undecoded.',
   'GenerateGbuffer would be the only admitted runtime stage; original transparent/distortion materials require separate support.']))
 print('twilight receipt',len(rows),'source props; single-bone owners',[(r['entity'],r['parts'][0]['rigid_bone_counts'])for r in rows])

if __name__=='__main__':main()
