"""Check Snare's actual external-reference table and its current package joins.

The fallback field is an explicit table member, not an arbitrary nearby hash.
Native handle repair, live reference selection and event semantics are separate.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,sqlite3,struct,sys
from pathlib import Path
sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest')]
from divinity_current_native_index import CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields

IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
PINS={IMAGE:'215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
 'build/current-snare-bomb-source-20261011/raw/80C33B64.bin':'794ca27fb608b83df621c7983fa94a2dc6b94871203e418522cdcbcb2c090d4c',
 'art/abilities/d2_skills_245048_20261010/source_lock_extended.json':'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
 'build/current-snare-dispatch-consumer-20261011/permanent_contract1/snare_pending_pattern_source_contract.json':'627d8302d56ae3a44472cf53f0967fc83c809ff720be2ec7919b809bc5876755'}
def sha(b):return hashlib.sha256(b).hexdigest()
def need(b,m):
 if not b:raise ValueError(m)
def pin(p):
 b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=sha(b))

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
 out=ap.parse_args().out.resolve();need(not out.exists(),'Refuse existing output')
 deps={}
 for rel,h in PINS.items():
  deps[rel]=pin(_project_path(ROOT/rel));need(deps[rel]['sha256']==h,'Source evidence drift: '+rel)
 b=(_project_path(ROOT/list(PINS)[1])).read_bytes();need(struct.unpack_from('<Q',b)[0]==len(b),'Actual source header differs')
 lock=json.loads((_project_path(ROOT/list(PINS)[2])).read_text('utf8'))
 need(sha((_project_path(Path(lock['game_path']))/'destiny2.exe').read_bytes())==lock['exe_sha256'],'Installed source EXE changed')
 n=CurrentNativeIndex(_project_path(ROOT/IMAGE),PINS[IMAGE]);s=CurrentSchemaIndex(n)
 rows={t:dict(schema=s.schema(t),declarations=declared_fields(s,s.schema(t))) for t in ('80809B06','8080906D','8080906E')}
 field=[f for f in rows['80809B06']['declarations']['fields'] if f['byte_offset']==0x60]
 need(len(field)==1 and field[0]['type_handle']=='8080906D','Current header60 compiler field differs')
 need(rows['8080906D']['schema']['declared_value_size']==16 and rows['8080906E']['schema']['declared_value_size']==8,'Current array/element stride differs')
 count=struct.unpack_from('<I',b,0x60)[0];table=0x68+struct.unpack_from('<q',b,0x68)[0]
 need((count,table)==(25,27664),'Named source table extent differs')
 need(struct.unpack_from('<QII',b,table)==(count,0x8080906E,0),'Actual typed table header differs')
 db=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/package_index.sqlite3')
 c=sqlite3.connect(f'file:{db.as_posix()}?mode=ro',uri=True);packages={str(_project_path(Path(p['path']))):p for p in lock['package_files']};checked={}
 refs=[]
 for i in range(count):
  at=table+16+i*8;dest=at+struct.unpack_from('<q',b,at)[0]
  need(0<=dest<=len(b)-16,'External reference outside actual source')
  handle,flags,h64=struct.unpack_from('<IIQ',b,dest);matches=c.execute('select hash32,class,package,record_offset from hash64 where hash64=?',(f'{h64:016X}',)).fetchall()
  targets=[]
  for tag,cls,pkg,off in matches:
   p=_project_path(Path(pkg));key=str(p);need(key in packages,'Hash64 record package outside frozen version')
   if key not in checked:
    with p.open('rb') as f:head=f.read(0x130)
    spec=packages[key];need(len(head)==0x130 and sha(head)==spec['header_sha256'] and p.stat().st_size==spec['bytes'],'Current package header changed')
    checked[key]=head
   head=checked[key];num,ptr=struct.unpack_from('<II',head,0xB8)
   with p.open('rb') as f:
    f.seek(ptr);hdr=f.read(0x60);begin=ptr+32+struct.unpack_from('<q',hdr,16)[0]
    need(begin<=off and off+16<=begin+num*16 and (off-begin)%16==0,'Hash64 record extent differs')
    f.seek(off);record=f.read(16)
   need(struct.unpack('<QII',record)==(h64,tag,cls),'Physical hash64 record differs')
   payload=c.execute('select class,size,package,entry_index from entries where hash=?',(tag,)).fetchall()
   targets.append(dict(hash=f'{tag:08X}',package_class=f'{cls:08X}',hash64_table_package=key,hash64_table_offset=off,hash64_table_raw16_hex=record.hex(),payload_entries=[dict(package_class=f'{r[0]:08X}',bytes=r[1],package=r[2],entry_index=r[3]) for r in payload]))
  direct=c.execute('select class,size,package,entry_index from entries where hash=?',(handle,)).fetchall() if h64==0 and handle not in (0,0xFFFFFFFF) else []
  status=('unique_current_hash64_target' if len(targets)==1 else 'unresolved_hash64' if not targets else 'ambiguous_current_hash64_targets') if h64 else ('serialized_non_sentinel_word_with_current_entry' if direct else 'serialized_non_sentinel_word_unresolved') if handle not in (0,0xFFFFFFFF) else 'zero_hash64_and_sentinel_or_zero_word'
  refs.append(dict(ordinal=i,table_relative_field=at,target_source_offset=dest,source_raw16_hex=b[dest:dest+16].hex(),serialized_handle_or_hash32_word=f'{handle:08X}',flags_raw=flags,hash64=f'{h64:016X}',current_hash64_targets=targets,current_entry_for_non_sentinel_word=[dict(package_class=f'{r[0]:08X}',bytes=r[1],package=r[2],entry_index=r[3]) for r in direct],status=status,native_handle_materialized=False,semantic_label=None))
 c.close();fallback=[r for r in refs if r['target_source_offset']==14816+0x68]
 need(len(fallback)==1 and fallback[0]['ordinal']==14 and fallback[0]['hash64']=='309A5F1C3D610000' and len(fallback[0]['current_hash64_targets'])==1 and fallback[0]['current_hash64_targets'][0]['hash']=='80C37823','Named fallback is not the actual reference-table member')
 out.mkdir(parents=True);report=dict(status='current_named_external_reference_table_verified',tool=pin(_project_path(Path(__file__))),inputs=deps,source_version=lock['exe_version'],schemas=rows,actual_array=dict(header_field_offset=0x60,count=count,table_offset=table,element_type='8080906E',element_stride=8),references=refs,named_fallback_ordinal=14,named_fallback_source_offset=14920,boundaries=dict(table_membership_is_source_evidence=True,native_table_interpreter_identified=False,native_hash64_to_handle_writer_executed=False,actual_fallback_admitted=False,actual_pattern_spawn=False,release_or_damage_or_view_semantics=False,formal_raw_count_increment=0,MOD_or_user_artwork_modified=False))
 dest=out/'snare_external_reference_table_contract.json';dest.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n','utf8')
 print(json.dumps(dict(receipt=pin(dest),references=count,unique_current_hash64_targets=sum(r['status']=='unique_current_hash64_target' for r in refs),non_sentinel_source_words_with_current_entries=sum(r['status']=='serialized_non_sentinel_word_with_current_entry' for r in refs),fallback_ordinal=14,native_handle_materialized=False)))
if __name__=='__main__':main()
