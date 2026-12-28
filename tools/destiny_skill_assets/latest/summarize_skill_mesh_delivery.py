"""Count source exports, runtime conversions and current mesh registry separately."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0,str(_project_path(Path(__file__)).parent))
from collect_named_melee_actions import ref,save
BASE=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh')

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
 exports=[];requests=[]
 for name in ['props_run3','props_run4','props_run5','props_run6']:
  p=_project_path(BASE/name/'skill_meshes.json');rows=json.loads(p.read_bytes());requests.extend(rows)
  exports.append(dict(source=ref(p),requests=len(rows),drawable_entities=sum(bool(r['parts'])for r in rows),
   entities=[dict(entity=r['entity'],model=r['model'],source_parts=len(r['parts']))for r in rows]))
 conversions=[];converted=[]
 for name in ['converted_run1','converted_additional_run1','converted_shield_throw_run1','converted_daybreak_run1','converted_twilight_run1']:
  p=_project_path(BASE/name/'mesh_output_index.json');d=json.loads(p.read_bytes());converted.extend(d['meshes'])
  conversions.append(dict(source=ref(p),mesh_count=d['mesh_count'],entities=[m['entity']for m in d['meshes']]))
 rp=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_skill_meshes.json');registry=json.loads(rp.read_bytes());bindings=registry['bindings']
 boundnames={_project_path(Path(b['mesh'])).stem for b in bindings};convertedunbound=[dict(entity=m['entity'],mesh=_project_path(Path(m['runtime']['path'])).stem,
  reason='Converted original research/alternate mesh is not selected by the current runtime registry.')for m in converted if _project_path(Path(m['runtime']['path'])).stem not in boundnames]
 summary=dict(source_entity_requests=len(requests),unique_requested_entities=len({r['entity']for r in requests}),
  source_drawable_entity_exports=sum(bool(r['parts'])for r in requests),unique_source_models=len({r['model']for r in requests if r['parts']}),
  converted_mesh_files=len(converted),converted_unique_source_models=len({r['model']for r in converted}),
  current_registry_bindings=len(bindings),current_registry_tp=sum(b['view']=='tp'for b in bindings),current_registry_fp=sum(b['view']=='fp'for b in bindings),
  current_registry_unique_mesh_files=len(boundnames),converted_unbound_mesh_files=len(convertedunbound))
 save(a.out,dict(tool=ref(__file__),source_version='245048.26.10.05.2202.v500_live.main',source_exports=exports,conversions=conversions,
  observed_runtime_registry=ref(rp),summary=summary,converted_unbound=convertedunbound,
  material_gaps=[dict(entity=m['entity'],mesh=_project_path(Path(m['runtime']['path'])).stem,mode=m['material']['mode'],
   native_base_color_complete=m['native_base_color_complete'],native_material_complete=m['native_material_complete'],
   omitted_parts=m['omitted_parts'])for m in converted],
  lifecycle_gaps=['Source cast bindings do not prove native persistent-super attack/guard/idle/end model visibility or complete skill logic.',
   'Arc Staff continuous hand-authored MC phases, when present, use explicitly marked MC static adapters; they are not recovered native phase animation.',
   'Twilight original bone1 geometry is an explicit MC static object-bind snapshot; native internal mesh animation is not decoded.',
   'All listed native materials remain incomplete beyond the specifically evaluated source color output. Original omitted transparent/distortion stages are indexed.'],
  validation=dict(source_geometry_exported=True,current_registry_admission_and_compile_owned_by_parent=True,
   game_rendering_verified=False,first_person_game_verified=False,third_person_game_verified=False,multiplayer_game_verified=False)))
 print(json.dumps(summary,ensure_ascii=False))

if __name__=='__main__':main()
