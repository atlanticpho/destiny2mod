"""Bounded pinned-original callback and latest resource producer audit.

No semantic input is installed from a matching name/hash or test fixture.
The old executable is a compatibility reference, not the latest executable.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import hashlib
import json
import re
import struct
import sys
from pathlib import Path

sys.path.insert(0, 'E:/A1/fallen/blockbench_native_animation/recipe')
from original_code_index import OriginalCodeIndex
from native_original_oracle import BASE, IMAGE_SHA256
from native_original_producer_bindings import metadata_identity
from source_named_fields import decode_interface_accessor
from source_barrel_recoil import owned_pair
from hud_graphics import typed
from hud_transition import decode_scalar_curve


BOW_ROOT = _project_path(Path('E:/A1/weapons/workbench/814876685/runs/latest_20261007_814876685'))
DIVINITY_ROOT = _project_path(Path('E:/A1/weapons/workbench/4103414242/runs/latest_20261007_4103414242'))


def verified(path):
    data = path.read_bytes()
    actual = hashlib.sha256(data).hexdigest()
    expected = json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))['sha256']
    if actual.lower() != expected.lower():
        raise ValueError('Changed latest original resource: '+str(path))
    return data, actual


def bow_bindings(accessors):
    """Follow the actual embedded owner, rather than self-component only."""
    tag = '80CEC077'; data, digest = verified(BOW_ROOT/'source/raw'/f'{tag}.bin')
    rows = []
    for key, at, accessor, selector in (
            ('8C2B3422', 35736, '80CEA496', 7),
            ('F7B1BF03', 35776, '80CEA497', 8),
            ('E0DE5647', 35816, '80CEA498', 9)):
        prop = at-32
        relative, stored_accessor, reserved = struct.unpack_from('<qII', data, prop)
        if struct.unpack_from('<II', data, at) != (int(key,16),1) or reserved or any(data[prop+16:at]):
            raise ValueError('Changed original bow scalar interface')
        if stored_accessor != int(accessor,16):
            raise ValueError('Wrong original bow accessor')
        owner = owned_pair(data, prop+relative, tag, 0x80802ce8, 0x80802ce9)
        parent_ref = owner['configuration_offset']+16
        parent_at = parent_ref+struct.unpack_from('<q',data,parent_ref)[0]
        parent = owned_pair(data,parent_at,tag,0x80802a9d,0x80802a9c)
        raw, accessor_sha = verified(_project_path(Path(accessors))/f'{accessor}.bin')
        descriptor = decode_interface_accessor(raw)
        if (descriptor['definition_interface'],descriptor['instance_interface']) != ('808098D2','808098D3'):
            raise ValueError('Wrong bow scalar interface type')
        if [(r['owner_schema'],r['selector']) for r in descriptor['entries']] != [('80802CE8',selector)]:
            raise ValueError('Changed original bow getter declaration')
        rows.append(dict(channel=key, component=tag, component_sha256=digest,
            property_offset=at, scalar_interface_offset=prop, scalar_flags=1,
            native_owner=owner, native_trigger_parent=parent, accessor=accessor, accessor_sha256=accessor_sha,
            accessor_descriptor=descriptor, native_getter_selector=selector,
            getter_body_in_package=False, native_value_domain_verified=False,
            native_update_lifecycle_verified=False, runtime_input_bound=False))
    return rows


def divinity_chain():
    """Trace the other owned raw occurrence through its reciprocal subobjects.

    The same-named exposed property is a dependency, not a value producer.
    The role of the enclosing native group's writes is not inferred here.
    """
    tag = '80CEC377'; data, digest = verified(DIVINITY_ROOT/'source/raw'/f'{tag}.bin')
    member = owned_pair(data, 0x8468, tag, 0x808081b3, 0x808081b4)
    expression = owned_pair(data, 0x8478, tag, 0x8080862f, 0x80808630)
    group_at = member['configuration_offset']+16
    group_at += struct.unpack_from('<q',data,group_at)[0]
    group = owned_pair(data,group_at,tag,0x808081b1,0x808081b0)
    barrel_ref=group_at+16
    barrel_at=barrel_ref+struct.unpack_from('<q',data,barrel_ref)[0]
    barrel=owned_pair(data,barrel_at,tag,0x8080bd8b,0x80802a9b)
    members = typed(data,group['configuration_offset']+16,120,0x808081b4)
    # The typed array records the definition schema even though this side
    # of the reciprocal serialized pair starts with its instance reference.
    if len(members)!=15 or 0x8468 not in members:
        raise ValueError('Changed native group member array')
    namespace,key = struct.unpack_from('<I4xI',data,0x8468+104)
    if (namespace,key)!=(0x811c9dc5,0x9f03b41a):
        raise ValueError('Wrong native member channel label')
    dependencies = typed(data,0x8478+64,40,0x80809591)
    if dependencies != [0x8a70]:
        raise ValueError('Changed native member dependency array')
    dependency = owned_pair(data,dependencies[0],tag,0x80809590,0x80809591)
    kind,dependency_key = struct.unpack_from('<I4xI',data,dependencies[0]+24)
    if (kind,dependency_key)!=(0x808095ce,key):
        raise ValueError('Native member no longer reads the same exposed property')
    curve = decode_scalar_curve(data,0x8478+16,'latest',input_names=['native_caller_input_0','bound_exposed_property_0'])
    if curve['bytecode'] != [0x4a,1,0x4c,0] or curve['expression'] != dict(op='input',hash='bound_exposed_property_0'):
        raise ValueError('Changed original Divinity identity expression')
    return dict(component=tag,component_sha256=digest,channel=f'{key:08X}',namespace=f'{namespace:08X}',
        native_member=member,native_expression=expression,native_group=group,
        native_barrel_parent=barrel,
        group_member_count=len(members),member_label_offset=0x8468+112,
        curve=curve,dependency=dependency,dependency_kind=f'{kind:08X}',
        dependency_channel=f'{dependency_key:08X}',native_group_write_dispatch_verified=False,
        terminal='Unresolved native exposed-property lookup for the same 9F03B41A input.',
        value_producer_recovered=False,runtime_input_bound=False)


def occurrences(blob, needle, start=0, end=None):
    end = len(blob) if end is None else end
    while True:
        start = blob.find(needle, start, end)
        if start < 0:
            return
        yield start
        start += 1


def rip_references(index, targets):
    result = []
    # Candidates are subsequently checked at decoded instruction boundaries.
    pattern = rb'(?:[\x48\x4c])?[\x8b\x8d][\x05\x0d\x15\x1d\x25\x2d\x35\x3d]'
    for match in re.finditer(pattern, index.image):
        at = match.start()
        length = len(match.group())+4
        if at+length > len(index.image):
            continue
        target = at+length+struct.unpack_from('<i', index.image, at+length-4)[0]
        if target not in targets:
            continue
        entry = index.entry(at)
        if entry is None:
            continue
        instruction = next((row for row in index.md.disasm_lite(index.image[entry[0]:entry[1]], BASE+entry[0])
                            if row[0] == BASE+at), None)
        if instruction is None or instruction[2] not in ('mov', 'lea'):
            continue
        result.append(dict(instruction_rva=f'{at:08X}', target_rva=f'{target:08X}',
                           function_rva=f'{index.owners[entry[0]]:08X}',
                           instruction=instruction[2]+' '+instruction[3]))
    return result


def audit(out, accessors):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    index = OriginalCodeIndex()
    identity = metadata_identity(index, 0x1D02D10, 0x38A3DD0, 0x38A3E40, 0x80802CE8)
    descriptor = int(identity['descriptor'], 16)
    pointer_slots = list(occurrences(index.image, struct.pack('<Q', descriptor)))
    references = rip_references(index, set(pointer_slots)|{descriptor-BASE})
    output = _project_path(Path(out)); output.parent.mkdir(parents=True, exist_ok=True)
    functions = []
    for owner in sorted({int(row['function_rva'], 16) for row in references}):
        parts = index.groups[owner]; begin = min(p[0] for p in parts); end = max(p[1] for p in parts)
        path = output.parent/f'original-{owner:08X}.asm'
        path.write_text('\n'.join(f'{a-BASE:08X}: {m} {op}' for a, n, m, op
                                  in index.md.disasm_lite(index.image[begin:end], BASE+begin))+'\n', encoding='utf-8')
        functions.append(dict(rva=f'{owner:08X}', sha256=hashlib.sha256(index.image[begin:end]).hexdigest(),
                              disassembly=str(path.resolve())))
    result = dict(schema=2, image_sha256=IMAGE_SHA256, original_build='SK2999',
                  latest_executable_verified=False, old_same_numeric_schema_candidate=identity,
                  old_candidate_latest_type_identity_verified=False,
                  old_candidate_policy='Equal numeric schemas across builds do not establish native type identity or getter semantics.',
                  descriptor_pointer_slots=[f'{at:08X}' for at in pointer_slots],
                  descriptor_references=references, functions=functions,
                  divinity_input_literal_occurrences=[f'{at:08X}' for at in occurrences(index.image, struct.pack('<I', 0x9F03B41A))],
                  bow_latest_embedded_native_getters=bow_bindings(accessors),
                  divinity_latest_owned_native_chain=divinity_chain(),
                  runtime_modified=False, native_getter_meanings_verified=False,
                  conclusion='Bow exposes exact native selectors but no getter body; Divinity follows an identity expression back to the same unresolved native exposed property. None of these inputs can be wired from proven native values in this audit.',
                  excluded_substitutions=['ADS','firing','charge copied to other getters','cage active','zero/epsilon as recovered producer'])
    output.write_text(json.dumps(result, indent=2)+'\n', encoding='utf-8')
    print(json.dumps({'references': references, 'functions': [row['rva'] for row in functions]}))
    return result


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output', required=True)
    parser.add_argument('--accessors',default='build/divinity-completion-20261008/native-leaves/accessors/raw')
    args=parser.parse_args()
    audit(args.output,args.accessors)
