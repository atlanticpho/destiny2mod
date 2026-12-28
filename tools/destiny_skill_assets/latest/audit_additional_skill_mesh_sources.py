"""Record locked raw provenance for the bounded Gathering/Blade mesh batch."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0,str(_project_path(Path(__file__)).parent))
from collect_named_melee_actions import ref,save
BASE=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh')
def main():
 dirs=[_project_path(BASE/d) for d in['locked_prop_raw_run1','locked_prop_buffers_run1','locked_prop_textures_run1','locked_additional_raw_run1','locked_additional_buffers_run1']]
 receipts=[next(d.glob('extraction_*.json'))for d in dirs];entries={};paths={}
 for d,rp in zip(dirs,receipts):
  for r in json.loads(rp.read_text('utf-8-sig')):
   if r['status']!='extracted':raise ValueError('Source extraction failed')
   if r['hash']in entries and entries[r['hash']]['sha256']!=r['sha256']:raise ValueError('Repeated frozen input differs')
   entries[r['hash']]=r;paths[r['hash']]=d/(r['hash']+'.bin')
 source=_project_path(BASE/'props_run4');raw=[];shaders=[];textures=[]
 for p in(source/'raw').glob('*.bin'):
  if ref(p)['sha256']!=entries[p.stem]['sha256']:raise ValueError('Original raw source differs')
  raw.append(dict(source=ref(p),locked=entries[p.stem]))
 selected_materials={p['material']for r in json.loads((source/'skill_meshes.json').read_bytes())if r['entity']in['80C34DEB','80CECD75']for p in r['parts']if p['stage']=='GenerateGbuffer'}
 for m in json.loads((source/'materials/materials.json').read_bytes()):
  if m['material']not in selected_materials:continue
  for stage,s in m['stages'].items():
   tag=s['shader'];payload=entries[tag]['class'];p=source/'materials'/(m['material']+'_'+stage+'.bin')
   if p.read_bytes()!=paths[payload].read_bytes():raise ValueError('Original DXBC differs')
   shaders.append(dict(material=m['material'],stage=stage,source=ref(p),payload=entries[payload]))
   for t in s['textures']:
    h=paths[t['tag']].read_bytes();small=paths[entries[t['tag']]['class']].read_bytes();largehash=f'{struct.unpack_from("<I",h,60)[0]:08X}'if len(h)==64 else None
    large=paths[largehash].read_bytes()if largehash in paths else b''
    candidates={'native_large':large,'native_small':small,'native_large_and_small_mips':large+small}
    modes=[k for k,v in candidates.items()if hashlib.sha256(h+v).hexdigest()==t['source_sha256']]
    if not modes:raise ValueError('Original material texture input differs: '+t['tag'])
    textures.append(dict(material=m['material'],stage=stage,slot=t['slot'],texture=t['tag'],native_input_sha256=t['source_sha256'],native_payload_extent=modes,
     header=entries[t['tag']],small_payload=entries[entries[t['tag']]['class']],large_payload=entries.get(largehash),image=ref(t['file'])))
 save(_project_path(BASE/'additional_locked_source_proof.json'),dict(tool=ref(__file__),source_version='245048.26.10.05.2202.v500_live.main',
  freeze_before_and_after=ref(source/'source_freeze_receipt.json'),locked_receipts=[ref(p)for p in receipts],
  unique_original_tags_across_batches=len(entries),raw=raw,shaders=shaders,textures=textures,
  parts=ref(_project_path(BASE/'additional_source_parts_run1/source_parts.json')),publication=ref(_project_path(BASE/'additional_run1/publication_index.json')),
  summary=dict(raw_files_exact=len(raw),DXBC_payloads_exact=len(shaders),texture_source_digests_exact=len(textures)),
  limitations=['Bounded batch publishes only80C34DEB and80CECD75. Other source-export requests remain research-only and are not bound.',
   'Source bytes/geometry provenance does not verify Minecraft rendering, native live prop visibility, complete original shaders or skill execution.']))
 print('additional source proof',len(raw),'raw files',len(shaders),'DXBC',len(textures),'texture inputs;',len(entries),'unique locked tags across both batches')
if __name__=='__main__':main()
