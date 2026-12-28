"""Fresh selected Maul182/184 Work29 source; no shared files or visual assets change."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,contextlib,hashlib,io,json,struct,sys,tempfile
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p))for p in('tools/weapon_pipeline','tools/destiny_skill_assets/latest','build/weapon-tools/python')]
import prepare_solar_grenade_field_owner as base
from trace_player import resource
from prepare_thermite_continuation import timeline
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex,BASE
from audit_solar_collision_sources import typed_array
from close_solar_work29_curves import typed,ast,emit,JAVA_PREFIX,JAVA_SUFFIX
from hud_transition import decode_scalar_curve
S=_project_path(Path('E:/A2/solar_burning_maul_20261018_run1/melee_damage_followup'))
DATA=_project_path(ROOT/'src/main/resources/data/destiny2mod/native_burning_maul_regions.json')
JAVA=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeBurningMaulRegionCurves.java')

def enc(v):return(json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def pin(p):
 b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def build():
 n=CurrentNativeIndex();idx=CurrentSchemaIndex(n);phases=[];regions=[];cases=[];anchors=[]
 specs=[(182,'80C2F30B','80C3B408',[(1,7568,8888),(3,11376,12696)]),(184,'80C2F325','80C3B4A1',[(1,7904,9224),(4,11744,13064)])]
 for action,actor,seq,expected in specs:
  path=S/'selected_spin_action_components/raw'/(seq+'.bin');b=path.read_bytes();nodes=base.sequence_nodes(b)
  for v in nodes:
   if v['group']=='work':
    a=v['offset'];v.update(kind=b[a+28],flags=f'{base.u32(b,a+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',b,a+12)),configured_duration_range=list(struct.unpack_from('<2f',b,a+20)))
  phases.append(dict(mc_phase=actor,wrapper=actor,sequences=[dict(sequence=seq,source=pin(path),nodes=nodes)]))
  works=[v for v in nodes if v['group']=='work'and v['kind']==29]
  assert[(v['index'],v['offset'])for v in works]==[(i,a)for i,a,q in expected]
  rt=resource(b,16)[1];rtrows=base.array(b,rt+0xD0,48)
  for v,(_,a,q) in zip(works,expected):
   shape,c=resource(b,a+0x28);assert(shape,c)==(0x80809135,q)
   assert b[c:c+4]==bytes.fromhex('03000000')and struct.unpack_from('<3f',b,c+4)==(3.,2.,.5)
   assert resource(b,c+16)is None and b[a+0x70:a+0x80]==bytes(16)
   assert resource(b,a+0x148)is None and base.u32(b,a+0x1C8)==0 and b[a+0x4CA]==1
   curves={hex(o):decode_scalar_curve(b,a+o,'latest',input_names=['normalized_radial_distance','bound'])for o in(0x98,0xC8,0x108)}
   assert all(curves[hex(o)]['expression']==dict(op='constant',value=[1.,1.,1.,1.])for o in(0xC8,0x108))
   code=bytes(b[x]for x in typed(b,a+0x98,1,0x80800009));constants=[list(struct.unpack_from('<4I',b,x))for x in typed(b,a+0xA8,16,0x80800090)]
   tree,_=ast(code,constants);cases.append('            case "'+seq.lower()+':'+str(v['index'])+'" -> '+emit(tree)+';')
   children=[]
   for row in typed_array(b,a+0x160,idx)['rows']:
    off=row['offset'];t,ch=resource(b,off+0x58);assert resource(b,off+0x38)is None
    children.append(dict(row=off,selector=struct.unpack_from('<i',b,off+0x48)[0],schema=f'{t:08X}',offset=ch,raw=b[ch:ch+idx.schema(t)['declared_value_size']].hex()))
   own=[x for x in children if x['schema']=='80803F34'];assert len(own)==1
   assert struct.unpack_from('<I',b,own[0]['offset']+8)[0]==0x80C2F2FF and own[0]['selector']==-1
   rp=rtrows[v['index']]+32;rr=rp+struct.unpack_from('<q',b,rp)[0]
   assert base.u32(b,rr-4)==0x80803F20 and struct.unpack_from('<2i',b,rr+0x2C)==(-1,-1)
   regions.append(dict(action=action,actor=actor,sequence=seq,work=v['index'],source_action_offset=a,source_query_offset=c,shape_schema='80809135',shape_raw=b[c:c+idx.schema(shape)['declared_value_size']].hex(),radius_source=3.,length_source=2.,split=.5,axis_selector=0,offset70=[0.,0.,0.,0.],query_scale=1.,spatial_scale=1.,falloff98=curves['0x98'],falloff_code=code.hex(),falloff_constant_bits=constants,query_scale_C8=curves['0xc8'],spatial_scale_108=curves['0x108'],finish4CA=True,runtime64=b[rr:rr+64].hex(),children=children,damage_override='80C2F2FF',owner_context_offset=-1))
 with tempfile.TemporaryDirectory(prefix='maul_region_')as td:
  out=_project_path(Path(td));(out/'source.json').write_bytes(enc(dict(phases=phases)))
  with contextlib.redirect_stdout(io.StringIO()):timeline(out,'source.json',2747500760)
  timelines=json.loads((out/'native_timeline_v2.json').read_bytes())['sequences']
 for t in timelines:
  assert all(g['start_predicate']is None and g['finish_predicate']is None and g['channel_gate']is None for g in t['groups'])
  assert sum(g['repeat_count']==3 for g in t['groups'])==1
 damage=S/'spin_damage_source/raw/80C2F2FF.bin';db=damage.read_bytes();dt,df=resource(db,24);assert(dt,df)==(0x80803F70,0xE0)
 for at,w in[(0x172A256,'call 0x141726180'),(0x17266C6,'call 0x14028b0c0'),(0x17266CE,'lea rcx, [r14 + 0x98]'),(0x17266D9,'subss xmm1, xmm6'),(0x1729CFC,'call 0x14172c6b0'),(0x172A429,'mov qword ptr [rbx + 8], rcx')]:
  i=next(n.md.disasm(n.image[at:at+16],BASE+at,count=1));actual=i.mnemonic+' '+i.op_str;assert actual==w,(hex(at),actual,w);anchors.append(dict(rva=f'{at:08X}',instruction=actual,raw=i.bytes.hex()))
 contract=dict(schema=1,inventory_hash=2747500760,source_image_sha256=n.sha256,source_actor_pose=pin(S/'native_burning_maul_action_actor_pose.json'),sequences=timelines,regions=regions,own_damage=dict(component='80C2F2FF',source=pin(damage),schema='80803F70',offset=df,raw=db[df:df+idx.schema(dt)['declared_value_size']].hex(),native_values_are_MC_HP=False),readers=anchors,
  MC_policy=dict(geometry='OWNER_ROOT_MC_UP_SOURCE_Z_FINITE_CYLINDER_VS_LIVING_AABB',scale='NativeSkillMetric.SOURCE_UNITS_PER_BLOCK',health='ACTUAL_PROFILE_DAMAGE_MAXIMUM_PER_SOURCE_PULSE',clock='THREE_1_OVER_60_SOURCE_SUBSTEPS_PER_ACTUAL_SERVER_TICK',query_completion='SYNCHRONOUS_MC_QUERY_NORMAL_RETURN_THEN_SOURCE4CA_REMAINING_ZERO',cooldown='LAST_SUCCESSFUL_SAME_OWNER_PARENT_MAUL_EVENT_ONLY_OTHER_SUCCESSFUL_DAMAGE_INVALIDATES',occlusion='SNAPSHOT_ALL_LOS_BEFORE_HURT_BLOCK_COLLIDERS_AND_EXACT_BARRICADES',unported='NON29_WORK_CLOCK_ONLY_NO_BUSINESS_SIDE_EFFECTS; 3F31/3F30_RECIPIENT_FEEDBACK_NOT_CREATED_BY_DAMAGE_HELPER',physics='CURRENT_AUTHORITATIVE_OWNER_ROOT_PER_SERVER_TICK_NO_SYNTHETIC_HISTORY',MC_epsilon_blocks=1e-5),
  remaining=['Native actor kind/classification, native Havok broadphase/ordering and3F70 health conversion are not reconstructed','MC synchronous query completion replaces native shared/local target queues explicitly','The original owner transform manager is hosted by the current MC owner root/up/aim basis; no hand/weapon locator is substituted'])
 prefix=JAVA_PREFIX.replace('NativeSolarFeedbackCurves','NativeBurningMaulRegionCurves').replace("A752's 33 feedback curves",'selected Maul182/184 Work29 falloff98').replace('audit_solar_a752_feedback_curves.py','prepare_burning_maul_region_source.py')
 # Existing key is exact source tag + original work index, not a cross-skill curve alias.
 java=(prefix+'\n'.join(cases)+'\n'+JAVA_SUFFIX).encode()
 return enc(contract),java

def main():
 a=argparse.ArgumentParser();a.add_argument('--verify',action='store_true');args=a.parse_args();data,java=build()
 for target,content in[(DATA,data),(JAVA,java)]:
  if args.verify:assert target.read_bytes()==content,('Changed generated Maul source',target)
  else:
   target.parent.mkdir(parents=True,exist_ok=True);tmp=target.with_suffix(target.suffix+'.tmp');tmp.write_bytes(content);tmp.replace(target)
 print(json.dumps(dict(verify=args.verify,contract=pin(DATA),curve=pin(JAVA))))
if __name__=='__main__':main()
