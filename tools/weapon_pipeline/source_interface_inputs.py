"""Owned scalar interface properties, separate from clamped scalar storage.

Resource selectors are preserved, never treated as executable method ordinals.
The two versioned layouts are explicit; default-field metadata is authoritative.
"""
import struct
from pathlib import Path
from source_motion import component_body, read, sha, write
from source_named_fields import decode_class, decode_interface_accessor

PROFILES = {
    'latest': ('80809B23', '808098D2', '808098D3'),
    'sk2999': ('80809C54', '80809AE1', '80809AE2'),
}
INTERFACE_BYTES = {'latest': 32, 'sk2999': 24}


def properties(data, declaration, tag, keys, profile='latest'):
    if profile not in PROFILES:raise ValueError('Unsupported property profile')
    body, schema = component_body(data)
    definition = decode_class(declaration)
    if body + definition['instance_size'] > len(data):
        raise ValueError('Declared instance exceeds component')
    rows = []; seen = set()
    candidates=[]
    for at in range(0, len(declaration) - 43, 4):
        kind, width, offset, key = struct.unpack_from('<IQQI', declaration, at)
        if kind!=0x80800073:continue
        if profile=='latest':
            if width==0x14 and f'{key:08X}' in keys:candidates.append((at,offset,f'{key:08X}',at+20))
        elif 20<=width<=len(declaration)-at-20 and offset+width<=definition['instance_size']:
            # SK2999 coalesces adjacent defaults into a single typed copy.
            # The default copy can cross record boundaries. A property name
            # follows its interface, NOT the interface following the name.
            for p in range(at+20,at+20+width-7,4):
                key,flags=struct.unpack_from('<II',declaration,p)
                if f'{key:08X}' in keys and flags in (0,1):
                    candidates.append((at,offset+p-at-20,f'{key:08X}',p))
    for at,offset,key,default_at in candidates:
        p = body + offset
        width=INTERFACE_BYTES[profile];interface_at=p-width
        if offset < width or offset + 8 > definition['instance_size'] or p + 8 > len(data):
            raise ValueError('Interface property exceeds instance')
        actual,flags=struct.unpack_from('<II',data,p)
        relative,accessor,reserved=struct.unpack_from('<qII',data,interface_at)
        if f'{actual:08X}' != key:raise ValueError('Interface property identity mismatch')
        if flags not in (0, 1) or reserved or any(data[interface_at+16:p]):
            raise ValueError('Unsupported interface property flags')
        if not relative or not 0x80810000 <= accessor < 0x82000000:
            raise ValueError('Unbound interface property')
        owner_at = interface_at + relative
        if owner_at < 0 or owner_at + 16 > len(data):raise ValueError('Interface owner outside component')
        owner, instance, config = struct.unpack_from('<IIQ', data, owner_at)
        if owner != int(tag, 16) or config + 16 > len(data):
            raise ValueError('Interface owner identity or backlink mismatch')
        reverse_owner, owner_definition, reverse = struct.unpack_from('<IIQ', data, config)
        if reverse_owner != owner or reverse != owner_at:
            raise ValueError('Interface owner reciprocal backlink mismatch')
        fields = [f for f in definition['fields'].values()
                  if body + f['offset'] == owner_at and f['schema'] == f'{owner_definition:08X}']
        if len(fields) != 1:raise ValueError('Interface owner has no unique named declaration')
        if key in seen:raise ValueError('Duplicate interface property')
        seen.add(key)
        rows.append(dict(hash=key, flags=flags, component=tag, component_sha256=sha(data),
            definition=f'{schema:08X}', definition_sha256=sha(declaration), class_name=definition['name'],
            metadata_offset=at, default_payload_offset=default_at, body_offset=body, offset=p,
            interface_offset=interface_at, interface_bytes=width, accessor=f'{accessor:08X}',
            owner=dict(field=fields[0]['name'], offset=owner_at, configuration_offset=config,
                       instance_schema=f'{instance:08X}', definition_schema=f'{owner_definition:08X}'),
            runtime_input_bound=False))
    return rows


def attach_accessor(row, data, profile='latest'):
    signature = PROFILES[profile]
    descriptor = decode_interface_accessor(data, profile)
    if (descriptor['definition_interface'], descriptor['instance_interface']) != signature[1:]:
        raise ValueError('Property accessor is not the declared scalar interface')
    entries = [e for e in descriptor['entries'] if e['owner_schema'] == row['owner']['instance_schema']]
    if len(entries) != 1:raise ValueError('Accessor has no unique declaration for property owner')
    return dict(row, accessor_sha256=sha(data), accessor_profile=profile,
                accessor_descriptor=descriptor, selector=entries[0]['selector'],
                binding_status='owned_interface_resolved', producer_formula_decoded=False)


def discover(source, keys=('59E4FF8D', '6379397C', 'BF74EA1A'), profile='latest'):
    source=Path(source);raw=source/'raw';rows=[];missing=set()
    def load(tag, expected=None):
        path=raw/f'{tag}.bin'
        if not path.exists():missing.add(tag);return None
        data=path.read_bytes();meta=read(path.with_suffix('.json'))
        if sha(data).lower()!=meta['sha256'].lower():raise ValueError('Interface input source SHA mismatch')
        if expected and f"{meta['metadata']['Reference']['Hash32']:08X}"!=expected:
            raise ValueError('Interface input source schema mismatch')
        return data
    for component in read(source/'components.json'):
        tag=component['hash'];data=load(tag)
        if data is None:continue
        body,schema=component_body(data)
        if not 0x80810000 <= schema < 0x82000000:continue
        declaration=load(f'{schema:08X}', '80800000')
        if declaration is None:continue
        for row in properties(data,declaration,tag,set(keys),profile):
            blob=load(row['accessor'], PROFILES[profile][0])
            rows.append(attach_accessor(row,blob,profile) if blob is not None
                        else dict(row,binding_status='accessor_not_extracted'))
    return dict(schema=1, profile=profile, properties=rows, required_tags=sorted(missing),
                runtime_installed=False, producer_formula_decoded=False)


def export(root, game, charm, powershell):
    """Fetch only declared dependencies and persist a reviewable binding report."""
    import subprocess
    from source_motion import HERE
    root=Path(root);source=root/'source';report=discover(source)
    # One pass for missing package classes, then one for their accessors.
    for _ in range(2):
        if not report['required_tags']:break
        request=source/'interface_input_requested.txt'
        request.write_text('\n'.join(report['required_tags'])+'\n',encoding='ascii')
        subprocess.run([str(powershell),'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),
            '-Action','tags','-GameDirectory',str(game),'-CharmDirectory',str(charm),
            '-OutputDirectory',str(source),'-TagList',str(request)],check=True)
        report=discover(source)
    if report['required_tags']:raise ValueError('Interface input dependency export incomplete')
    write(root/'converted/source_interface_inputs.json',report)
    return report


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('source',type=Path);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();report=discover(a.source);write(a.output,report)
    print('Properties:',len(report['properties']),'missing:',report['required_tags'])
