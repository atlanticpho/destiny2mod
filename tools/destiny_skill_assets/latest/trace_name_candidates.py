"""Find exact FNV1-32 word-list candidates without promoting skill bindings.

All collisions are retained. A dictionary match is only a label hypothesis;
the string is not present in the source tag and does not prove ownership.
"""
import argparse
import gzip
import hashlib
import json
from pathlib import Path


def fnv(text):
    value=0x811C9DC5
    for c in text:value=((value*0x01000193)&0xFFFFFFFF)^ord(c)
    return value


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--wordlist',type=Path,default=Path('D:/download/Charm_Latest/wordlist.txt.gz'));a=p.parse_args()
    graph=json.loads((a.out/'native_action_graph_structure.json').read_text('utf-8'));wanted={}
    def add(h,ref):wanted.setdefault(int(h,16),[]).append(ref)
    for r in graph['pool_descriptors']:add(r['name_hash'],dict(source='80C2FF98',offset=r['offset']+16,kind='descriptor_label',index=r['index']))
    for r in graph['pool_group_names']:add(r['name_hash'],dict(source='80C2FF98',offset=r['offset'],kind='pool_group_name',index=r['index']))
    for r in graph['groups']:
        add(r['name_hash'],dict(source='80C2FFB7',offset=r['offset']+16,kind='group_name'))
        for record in r['records']:
            for condition in record['conditions']:add(f"{condition['raw_u32'][1]:08X}",dict(source='80C2FFB7',offset=condition['offset']+4,kind='opaque_condition_value'))
    controls=json.loads((a.out/'decoded_controls/catalog.json').read_text('utf-8'))
    for r in controls:add(r['name_hash'],dict(source=r['hash'],offset=0x120,kind='control_name'))
    rig=json.loads((a.out/'native_control_rig_structure.json').read_text('utf-8'))
    for r in rig['auxiliary_name_entries']:add(r['name_hash'],dict(source=rig['component'],offset=r['offset'],kind='rig_group_name_unverified'))
    for r in rig['controls']:add(r['name_hash'],dict(source=rig['component'],offset=r['descriptor_offset'],kind='rig_control_name',index=r['index']))
    lookup=json.loads((a.out/'action_lookup_probe.json').read_text('utf-8'))
    for r in lookup['lookup_rows']:add(r['name_hash'],dict(source=lookup['lookup'],offset=r['offset'],kind='lookup_label',definition_index=r['definition_index']))
    for r in lookup['definitions']:
        for condition in r['conditions']:add(condition['name_hash'],dict(source=lookup['lookup'],offset=condition['offset']+24,kind='lookup_condition_name_unverified'))
    for dim,tokens in lookup['token_registry'].items():
        for h in tokens:add(h,dict(source=lookup['registry'],kind='registry_token_name_unverified',dimension=dim))
    skeleton=json.loads((a.out/'player_structure.json').read_text('utf-8'))['skeletons'][0]
    for r in skeleton['bones']:add(r['name_hash'],dict(source=skeleton['component'],kind='skeleton_bone_name',index=r['index']))
    properties=json.loads((a.out/'native_item_property_candidates.json').read_text('utf-8'))
    for r in properties['records']:
        if r['candidate_name_hash']!='811C9DC5':add(r['candidate_name_hash'],dict(source=r['source_hash'],offset=r['offset']+4,kind='opaque_item_property_name',inventory_hash=r['inventory_hash']))
    semantic=json.loads((a.out/'semantic_hash_candidates.json').read_text('utf-8'))
    for r in semantic['hits']:add(f"{r['value_u32']:08X}",dict(source=r['source'],offset=r['offset'],kind='untyped_semantic_hit_value'))
    matches={};count=0
    with gzip.open(a.wordlist,'rt',encoding='utf-8-sig') as f:
        for line in f:
            word=line.rstrip('\r\n');count+=1;h=fnv(word)
            if h in wanted:matches.setdefault(h,set()).add(word)
    rows=[dict(hash=f'{h:08X}',candidate_strings=sorted(words),references=wanted[h],skill_binding_verified=False) for h,words in sorted(matches.items())]
    report=dict(dictionary=str(a.wordlist),dictionary_sha256=hashlib.sha256(a.wordlist.read_bytes()).hexdigest(),lines_checked=count,
        algorithm='FNV1-32 over exact decoded characters; no case folding or suffix guessing',target_hashes=len(wanted),matched_hashes=len(matches),
        unresolved_hashes=[f'{h:08X}' for h in sorted(wanted.keys()-matches.keys())],records=rows,
        source_strings_verified=False,skill_animation_bindings_confirmed=0)
    (a.out/'name_candidates.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print('dictionary lines',count,'target hashes',len(wanted),'matched candidate hashes',len(matches),'skill bindings 0')


if __name__=='__main__':main()
