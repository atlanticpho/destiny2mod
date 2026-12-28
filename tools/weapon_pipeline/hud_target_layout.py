"""Current HUD target-layout predicates (80803B64), separate from material TFX.

1142BB0 reads inline uint16 bit indices at +34 and supplies float4(bit,0,0,0)
to 443750. DA4A50 chooses the first matching row. This module does not infer
target styles, project world anchors, run CUI animations or create widgets.
"""
import math
import struct

from hud_graphics import decode, vector_evaluate
from source_damage_labels import typed_rows


def decode_predicates(data, header=0x600):
    result=[]
    for index, at in enumerate(typed_rows(data,header,80,0x80803b64)):
        code=bytes(data[p] for p in typed_rows(data,at,1,0x80800009))
        constants=[list(struct.unpack_from('<4f',data,p))
                   for p in typed_rows(data,at+16,16,0x80800090)]
        if any(not math.isfinite(v) for row in constants for v in row):
            raise ValueError('Nonfinite target predicate constant')
        # +2C is the native VM fast path, not a bit index or source pointer.
        if struct.unpack_from('<I',data,at+44)[0]:
            raise ValueError('Unsupported target predicate native fast path')
        count=struct.unpack_from('<I',data,at+48)[0]
        if count>8:raise ValueError('Target predicate exceeds native input buffer')
        bits=list(struct.unpack_from(f'<{count}H',data,at+52))
        if any(bit>=512 for bit in bits):
            raise ValueError('Target predicate exceeds 512-bit HUD context')
        result.append(dict(index=index,offset=at,layout_key=f'{struct.unpack_from("<I",data,at+72)[0]:08X}',
                           bytecode=list(code),constants=constants,input_bits=bits,
                           **decode(code,constants,[str(bit) for bit in bits])))
    return result


def predicate_matches(row, context):
    if len(context)!=64:raise ValueError('HUD target context must contain 64 bytes')
    values={str(bit):[float(bool(context[bit>>3] & (1<<(bit&7)))),0,0,0]
            for bit in row['input_bits']}
    lanes=vector_evaluate(row['expression'],values)
    return all(math.isfinite(v) for v in lanes) and lanes[0]!=0


def select_layout(rows, context):
    """Return the first match; absence is explicit, never a borrowed layout."""
    for row in rows:
        if predicate_matches(row,context):return row
    return None


def target_subtree(master, tree, layout, layout_tag):
    """Preserve an imported template's actual ancestry, without cloning widgets."""
    from hud_cui_node_tree import ancestry
    imports=[r for r in master['imports'] if r['layout']==layout_tag]
    if len(imports)!=1:raise ValueError('Target template import must be unique')
    imported=imports[0];base=imported['node_base']
    local={r['node'] for r in layout['nodes']}
    if local!=set(range(1,imported['node_count']+1)):
        raise ValueError('Target template declarations do not cover its import range')
    parents={r['node']:r['parent'] for r in tree['edges']}
    root=base+1;expected={base+node for node in local}
    descendants={node for node in parents if root in ancestry(parents,node)}
    if descendants!=expected:raise ValueError('Target tree and imported template disagree')
    return dict(import_record=imported,root_global_node=root,root_ancestry=ancestry(parents,root),
                nodes=[dict(node=node,global_node=base+node,
                            parent=None if node==1 else parents[base+node]-base) for node in sorted(local)],
                source_hierarchy_decoded=True,native_widget_instantiation_verified=False)
