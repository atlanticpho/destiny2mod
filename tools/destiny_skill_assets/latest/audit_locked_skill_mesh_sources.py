"""Verify own export inputs against locked package rereads, preserving receipts."""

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
 source=_project_path(BASE/'props_run3');header=_project_path(BASE/'locked_prop_raw_run1');buffer=_project_path(BASE/'locked_prop_buffers_run1');large=_project_path(BASE/'locked_prop_textures_run1')
 receipts=[next(p.glob('extraction_*.json'))for p in[header,buffer,large]];entries={r['hash']:r for p in receipts for r in json.loads(p.read_text('utf-8-sig'))}
 if any(r['status']!='extracted'for r in entries.values()):raise ValueError('Locked source extraction failed')
 raw=[];shaders=[];textures=[]
 for p in sorted((source/'raw').glob('*.bin')):
  if ref(p)['sha256']!=entries[p.stem]['sha256']:raise ValueError('Native raw prop source differs: '+p.stem)
  raw.append(dict(hash=p.stem,source=ref(p),locked=entries[p.stem]))
 for m in json.loads((source/'materials/materials.json').read_bytes()):
  for stage,s in m['stages'].items():
   tag=s['shader'];p=source/'materials'/(m['material']+'_'+stage+'.bin');native=buffer/(entries[tag]['class']+'.bin')
   if p.read_bytes()!=native.read_bytes():raise ValueError('Original shader payload differs')
   shaders.append(dict(material=m['material'],stage=stage,shader_header=entries[tag],native_payload=entries[native.stem],exported_program=ref(p)))
   for t in s['textures']:
    h=(header/(t['tag']+'.bin')).read_bytes();small=buffer/(entries[t['tag']]['class']+'.bin')
    largehash=f'{struct.unpack_from("<I",h,60)[0]:08X}'if len(h)==64 else None
    high=large/(largehash+'.bin')if largehash else None
    payload=high if high and high.exists()else small
    digest=hashlib.sha256(h+payload.read_bytes()).hexdigest()
    if digest!=t['source_sha256']:raise ValueError('Original texture input digest differs: '+t['tag'])
    textures.append(dict(material=m['material'],stage=stage,slot=t['slot'],texture_header=entries[t['tag']],native_payload=entries[payload.stem],
     original_source_digest=digest,exported_image=ref(t['file']),native_payload_policy='Large native mip payload when present, otherwise original small native payload; exact source digest matches extractor.'))
 out=_project_path(BASE/'locked_source_proof.json');save(out,dict(tool=ref(__file__),source_version='245048.26.10.05.2202.v500_live.main',
  source_lock=ref(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),extraction_receipts=[ref(p)for p in receipts],
  extracted_unique_tags=len(entries),raw_prop_files=raw,shader_programs=shaders,texture_inputs=textures,
  source_part_flags=ref(_project_path(BASE/'source_parts_run1/source_parts.json')),large_texture_links=ref(_project_path(BASE/'source_parts_run1/large_texture_links.json')),
  summary=dict(raw_prop_files_exact=len(raw),shader_payloads_exact=len(shaders),texture_input_digests_exact=len(textures)),
  limits=['Package source lock uses complete header/length fingerprints, not whole-package hashes except supplemental entries.',
   'Raw/package provenance checks are not in-game rendering, skill timing, complete native material restoration or multiplayer acceptance.']))
 print('locked input source proof',len(entries),'tags;',len(raw),'raw props;',len(shaders),'DXBC payloads;',len(textures),'texture input digests')
if __name__=='__main__':main()
