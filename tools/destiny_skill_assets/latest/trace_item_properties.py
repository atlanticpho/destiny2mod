"""Preserve opaque native item modifier records as next semantic leads.

These are typed arrays, but their member meanings and runtime effects remain
unverified. Numeric/FNV candidates must not become skill or animation claims.
"""
import argparse
import json
from pathlib import Path
import struct
from trace_player import resource,u32
from trace_action_graph import typed


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    inputs=json.loads((a.out/'native_selection_definitions.json').read_text('utf-8'))['item_perks'];rows=[]
    for item in inputs:
        b=(a.out/'raw'/(item['source_hash']+'.bin')).read_bytes();r=resource(b,104)
        if not r:continue
        if r[0]!=0x80807381:raise ValueError('Unexpected item stat/perk block')
        for off in typed(b,r[1]+32,40,0x80807385):
            rows.append(dict(inventory_hash=item['inventory_hash'],source_hash=item['source_hash'],offset=off,
                raw_u32=list(struct.unpack_from('<10I',b,off)),candidate_name_hash=f'{u32(b,off+4):08X}',
                field_semantics_verified=False,skill_animation_binding_verified=False))
    result=dict(records=rows,element_class='80807385',stride=40,item_resource_pointer_offset=104,
        array_offset_in_resource=32,source_items_checked=len(inputs),semantic_binding_verified=False,
        note='Opaque native modifier records. candidate_name_hash is a string-hash hypothesis; do not treat raw integers as damage, cooldown, events or state IDs.')
    (a.out/'native_item_property_candidates.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print('opaque native item records',len(rows),'source items checked',len(inputs),'semantics unverified')


if __name__=='__main__':main()
