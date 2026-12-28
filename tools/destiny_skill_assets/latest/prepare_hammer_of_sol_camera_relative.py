"""Metadata-only CastHeld5: actual MC world affine -> selected VS camera-relative palette.

Original source4 visual payloads and unrelated parameter descriptors remain
exact. This proves the selected source consumer, not its native palette writer.
"""
from pathlib import Path
import argparse,copy,hashlib,json,struct,sys
ROOT=Path('E:/destiny2mod-template-1.21.10');HERE=Path('E:/A2/hos_camera_relative_20261018_run1')
D=ROOT/'src/main/resources/assets/destiny2mod';R=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
OLD='native_skills/hammer_of_sol_cast_held/source_run4/'
NEW='native_skills/hammer_of_sol_cast_held/source_run5/'
OLD_SHA='14f33076f4b407f9e38e2417fb561fd52c9be41358ef93428f5c2b9630c31579'
POLICY='EXACT_C34226_SINGLE_BONE0_VS_WITH_ACTUAL_MC_CAMERA_RELATIVE_HELD_AFFINE'
PALETTE='MC_ACTUAL_FINAL_HELD_WORLD_AFFINE_MINUS_CURRENT_VIEW7_AND_FLOATING_ORIGIN15_TO_BONE0'
sha=lambda x:hashlib.sha256(x).hexdigest()
def enc(x):return(json.dumps(x,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def read(r):
 b=(D/r['resource'].split(':',1)[1]).read_bytes();assert len(b)==r['bytes']and sha(b)==r['sha256'],r['resource'];return b
def desc(x):
 if isinstance(x,dict):
  if all(k in x for k in('resource','bytes','sha256')):yield x
  for v in x.values():yield from desc(v)
 elif isinstance(x,list):
  for v in x:yield from desc(v)
def export(out):
 out=out.resolve();assert out.is_relative_to(HERE),'Private A2 output only'
 oldbytes=(D/OLD/'catalog.json').read_bytes();assert sha(oldbytes)==OLD_SHA
 old=json.loads(oldbytes);cat=copy.deepcopy(old);held=json.loads(read(old['parameters']['hammer_of_sol_cast_held_held_model']))
 abi=held['skinned_main_view_abi'];assert abi['palette_policy']=='MC_ACTUAL_FINAL_HELD_SOURCE_AFFINE_TO_BONE0_AFTER_MATRIX_OVERRIDE'
 assert abi['palette_rows']=={'8':['m0','m4','m8','m12'],'9':['m1','m5','m9','m13'],'10':['m2','m6','m10','m14']}
 assert abi['selected_parts']==[
  {'part':0,'material':'80C3421E','stage':0,'index_offset':0,'index_count':1622,'non_restart_indices':1520,'unique_vertices':816,'all_position_w_snorm16_zero':True},
  {'part':6,'material':'80C3421A','stage':7,'index_offset':1623,'index_count':607,'non_restart_indices':543,'unique_vertices':272,'all_position_w_snorm16_zero':True},
  {'part':9,'material':'80C34220','stage':7,'index_offset':2231,'index_count':1622,'non_restart_indices':1520,'unique_vertices':816,'all_position_w_snorm16_zero':True}]
 vb=read(old['model_buffers']['80C38C09']['payload']);assert len(vb)==2381*24 and all(struct.unpack_from('<h',vb,i*24+6)[0]==0 for i in range(2381))
 equations=[]
 for material in('80C3421E','80C3421A','80C34220'):
  vs=next(x for x in old['stages']if x['material']==material and x['stage']=='Vertex');ps=next(x for x in old['stages']if x['material']==material and x['stage']=='Pixel')
  vi=[x['source']for x in vs['ABI']['original_instructions']];pi=[x['source']for x in ps['ABI']['original_instructions']]
  begin=max(i for i,x in enumerate(vi)if x=='else');end=next(i for i in range(begin,len(vi))if vi[i].startswith('add o5.'))
  assert not any('-cb12[7]'in x for x in vi[begin:end])
  for line in('mad r0.xyz, v0.xyzx, cb1[5].wwww, cb1[5].xyzx','add r1.xyz, r3.xyzx, cb12[15].xyzx','add o5.xyzw, r0.xyzw, cb12[14].xyzw'):assert line in vi
  if material=='80C3421E':
   assert 'add o4.xyz, r2.xyzx, cb12[7].xyzx'in vi and 'add r0.xyz, -v4.xyzx, cb12[7].xyzx'in pi
   varying='VS o4 = cameraRelativePosition + VS_C_cb12[7].xyz; PS viewDirection = PS_C_cb12[7].xyz - v4'
  else:
   assert 'add r0.xyz, r2.xyzx, cb12[7].xyzx'in vi and 'add r2.xyz, -cb12[7].xyzx, cb12[10].xyzx'in vi and 'add o4.xyz, r0.xyzx, r2.xyzx'in vi and 'add r1.xyz, -v4.xyzx, cb12[14].xyzx'in pi
   varying='VS o4 = cameraRelativePosition + VS_C_cb12[7].xyz + (VS_C_cb12[10].xyz - VS_C_cb12[7].xyz); PS viewDirection = PS_C_cb12[14].xyz - v4'
  equations.append(dict(material=material,vertex_source=vs['source_DXBC'],pixel_source=ps['source_DXBC'],vertex_body_sha256=vs['body_sha256'],pixel_body_sha256=ps['body_sha256'],clip='VP_columns0_1_2 * cameraRelativePosition + actual_rigid_View14; no subtract View7 in this selected source VS',world_varying_and_PS_view_direction=varying))
 solar=json.loads((D/'native_skills/solar_full/source_run12/catalog.json').read_bytes());frame_ref=solar['scene']['frameScopes'];view=json.loads(read(frame_ref))['view']
 v=view['AST']['Vertex']['outputs'];p=view['AST']['Pixel']['outputs']
 assert len(view['source']['stages']['Vertex']['cbuffer'])==16
 assert v['4']['expression']['extern']==2 and v['4']['expression']['index']==12 and v['4']['type']=='mat4'
 assert v['10']['expression']=={'op':'input','kind':'vec4','extern':2,'name':'View','index':2}
 assert v['15']['expression']=={'op':'input','kind':'vec4','extern':2,'name':'View','index':3}
 assert p['4']['expression']['extern']==2 and p['4']['expression']['index']==12 and p['4']['type']=='mat4'
 assert p['14']['expression']==v['10']['expression']
 abi['policy']=POLICY;abi['palette_policy']=PALETTE
 abi['palette_rows']={'8':['m0','m4','m8','m12 - actual_View7.x - actual_View15.x'],'9':['m1','m5','m9','m13 - actual_View7.y - actual_View15.y'],'10':['m2','m6','m10','m14 - actual_View7.z - actual_View15.z']}
 abi['camera_relative_frame_contract']=dict(schema=1,policy='MC_CURRENT_SOURCE_VIEW_CAMERA_RELATIVE_BONE0_ONLY',source_view_scope=frame_ref,
  VS_inverse_view_translation7={'source':'Vertex TFX output4 mat4, last column7','extern':2,'index':12,'MC_provider':'actual current source inverse-view matrix from the same shared frame'},
  VS_camera_position10_PS_camera_position14={'source':'Vertex output10 and Pixel output14','extern':2,'index':2,'MC_provider':'actual current cameraSource from the same shared frame'},
  VS_floating_origin15={'source':'Vertex output15 vec4','extern':2,'index':3,'MC_provider':'2:3:vec4=(0,0,0,0), existing explicit fixed cast-local-origin policy; no native dynamic floating-origin writer claimed','MC_value':[0,0,0,0]},
  palette_translation='worldAffineTranslation - actualCurrentView7 - actualCurrentView15; selected source VS adds View15 back',
  first16_world_affine='Keep original first16 actual source-world held affine untouched; only bone0 W lanes8/9/10 become relative. Source local decode row5/linear axes/UV/materials remain unchanged',
  clip_offset14='Keep existing source rigid camera-relative clip offset; do not apply the rejected geometry-only VP-col3 override',
  actual_readers=equations,native_bone_palette_writer_recovered=False,native_live_view_writer_recovered=False,
  diagnostic='Actual same-paid-cast frame276 indexed decode replay: camera-relative palette gives correct clip and world varying; CPU numeric diagnosis, not GPU transform feedback or user visual acceptance')
 abi['boundary']='The selected source VS expects camera-relative bone0 positions, then restores source world positions in its original varying. MC supplies its actual final held source-world affine minus that same frame actual View7 and explicit View15 to bone0 W only. First16 world affine, source decode/UV/material/texture bytes and source timing remain unchanged. Native live palette/skeleton/view writers remain unrecovered.'
 newheld=enc(held);held_ref=dict(resource='destiny2mod:'+NEW+'parameter/held_model.json',bytes=len(newheld),sha256=sha(newheld))
 cat['parameters']['hammer_of_sol_cast_held_held_model']=held_ref;newcat=enc(cat)
 files={'catalog.json':newcat,'parameter/held_model.json':newheld}
 for name,b in files.items():
  p=out/name;p.parent.mkdir(parents=True,exist_ok=True)
  if p.exists():assert p.read_bytes()==b,('Immutable private source5 differs',p)
  else:p.write_bytes(b)
 for key in('stages','CPU','particles','textures','models','model_buffers','skeletons','scene','dependencies'):assert cat[key]==old[key]
 for key,r in old['parameters'].items():
  if key!='hammer_of_sol_cast_held_held_model':assert cat['parameters'][key]==r;read(r)
 for r in desc(cat):
  if r['resource']==held_ref['resource']:assert r['sha256']==sha(newheld)
  else:read(r)
 manifest=dict(source4_catalog_sha256=OLD_SHA,catalog_sha256=sha(newcat),new_files={k:dict(bytes=len(b),sha256=sha(b))for k,b in files.items()},all_source4_visual_descriptors_and_bytes_unchanged=True,only_changed_parameter='hammer_of_sol_cast_held_held_model',native_palette_writer_recovered=False,production_installed=False)
 (HERE/'source5_manifest.json').write_bytes(enc(manifest));print(json.dumps(manifest,indent=2))
 return cat,held,sha(newcat)
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--out',type=Path,default=HERE/'runtime_final/source_run5');export(p.parse_args().out)
