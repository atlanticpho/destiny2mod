"""Keep native model part flags, stage ranges and stream-header identities."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,sqlite3,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0,str(_project_path(Path(__file__)).parent))
from collect_named_melee_actions import ref,save
from trace_action_graph import typed
from trace_player import u32
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010');BASE=EV/'remaining_actions_mesh_20261012/mesh'
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--source',type=Path,default=_project_path(BASE/'props_run3'));ap.add_argument('--out',type=Path,default=_project_path(BASE/'source_parts_run1'));ap.add_argument('--header-dir',type=Path,default=_project_path(BASE/'locked_prop_raw_run1'));ap.add_argument('--entities',nargs='+');a=ap.parse_args()
 source=a.source;db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
 rows=[];tags=set()
 for entity in json.loads((source/'skill_meshes.json').read_bytes()):
  if a.entities and entity['entity']not in a.entities:continue
  p=source/'raw'/(entity['model']+'.bin');data=p.read_bytes();parts=[];streams=[]
  for mi,mo in enumerate(typed(data,16,128,0x80806EC5)):
   ranges=list(struct.unpack_from('<25H',data,mo+48))
   for field,off in [('Vertices1',0),('Vertices2',4),('OldWeights',8),('Indices',16),('VertexColour',20),('SinglePassSkinningBuffer',24)]:
    h=u32(data,mo+off);meta=db.execute('SELECT class,type,subtype,package,entry_index FROM entries WHERE hash=?',(h,)).fetchone()
    if not meta:continue
    if meta[1]!=32:raise ValueError('Source model stream is not typed buffer header')
    payload=db.execute('SELECT type,size,package,entry_index FROM entries WHERE hash=?',(meta[0],)).fetchone()
    if not payload or payload[0]!=40:raise ValueError('Native model stream payload differs')
    tags.update([f'{h:08X}',f'{meta[0]:08X}']);streams.append(dict(mesh_index=mi,source_field=field,source_offset=mo+off,header=f'{h:08X}',header_type=meta[1],
     header_subtype=meta[2],header_package=meta[3],header_entry_index=meta[4],payload=f'{meta[0]:08X}',payload_bytes=payload[1],payload_package=payload[2],payload_entry_index=payload[3]))
   for pi,at in enumerate(typed(data,mo+32,36,0x80806ECB)):
    stages=[s for s in range(24)if ranges[s]<=pi<ranges[s+1]]
    exported=[p for p in entity['parts']if p['index']==pi]
    if not exported:continue
    # Entity export uses this native part array, with MostDetailed LOD filtering.
    if any(p['material']!=f'{u32(data,at):08X}'for p in exported):raise ValueError('Native source material/part receipt differs')
    parts.append(dict(mesh_index=mi,part=pi,source_offset=at,raw36_hex=data[at:at+36].hex(),material=f'{u32(data,at):08X}',
     primitive_type=struct.unpack_from('<h',data,at+6)[0],index_offset=u32(data,at+8),index_count=u32(data,at+12),source_part_flags=u32(data,at+24),
     source_lod_category_byte=data[at+29],native_stage_indices=stages,source_stage_ranges25=ranges,
     exported_lod=exported[0]['lod'],exported_stage=exported[0]['stage'],runtime_admitted=exported[0]['stage']=='GenerateGbuffer'))
  rows.append(dict(entity=entity['entity'],model=entity['model'],source_model=ref(p),parts=parts,streams=streams))
 # Source shader and texture headers carry actual raw payload file references.
 extraction=next(a.header_dir.glob('extraction_*.json'));headers=json.loads(extraction.read_text('utf-8-sig'));payloads=[]
 for h in headers:
  if h['type']not in[32,33]:continue
  raw=int(h['class'],16);m=db.execute('SELECT type,size,package,entry_index FROM entries WHERE hash=?',(raw,)).fetchone()
  if m and m[0]in[40,41]:
   tags.add(h['class']);payloads.append(dict(header=h['hash'],header_type=h['type'],header_receipt=ref(extraction),payload=h['class'],payload_type=m[0],payload_bytes=m[1],payload_package=m[2],payload_entry_index=m[3]))
 out=a.out;out.mkdir(exist_ok=False)
 save(out/'source_parts.json',dict(tool=ref(__file__),source_version='245048.26.10.05.2202.v500_live.main',models=rows,shader_texture_payloads=payloads,
  lod_policy='Existing native EntityModel.MostDetailed: categories <= InternalGeom0 or Detail0; selected native stage ranges retained.',
  source_layout='SEntityModelMeshes typed80806EC5 stride128; Parts typed80806ECB stride36; FlagsD2@24, LodCategory@29 from current Tiger schemas.'))
 (out/'source_buffer_tags.txt').write_text('\n'.join(sorted(tags))+'\n',encoding='ascii');print('native models',len(rows),'buffer inputs',len(tags))
if __name__=='__main__':main()
