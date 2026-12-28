"""Audit the owned prism input without substituting firing or ADS.

The selected-art resolver remains the runtime authority. Additional owned raw
files are inspected only to check that an unselected expression was not missed;
their mere presence never grants them a runtime object registration.
"""
import argparse
import struct
from pathlib import Path
from source_motion import read,write,sha,component_body
from source_object_channels import component
from source_material_object_scope import source_objects,resolve
from inspect_source_object_gate import providers

KEY='9F03B41A'


def audit(root,out):
    root=Path(root);source=root/'source';objects,selection=source_objects(root)
    consumers=[]
    for obj in objects:
        if KEY not in obj['channels']:continue
        try:
            scope=resolve(objects,obj['owner'],{KEY},selection)
            error=None
        except ValueError as failure:scope=None;error=str(failure)
        consumers.append(dict(object=obj['id'],owner=obj['owner'],component=obj['component'],
            sha256=obj['sha256'],channel=obj['channels'][KEY],namespace_tables=obj['namespace_tables'],
            resolved_scope=scope,gap=error))
    hits=[];exports=[];needle=struct.pack('<I',int(KEY,16));raw=source/'raw'
    for path in sorted(raw.glob('*.bin')):
        data=path.read_bytes();at=data.find(needle)
        if at<0:continue
        meta=read(path.with_suffix('.json'))
        if sha(data).lower()!=meta['sha256'].lower():raise ValueError('Changed raw source '+path.name)
        offsets=[]
        while at>=0:offsets.append(at);at=data.find(needle,at+4)
        body,schema=component_body(data)
        row=dict(resource=path.stem,sha256=sha(data),body_schema=f'{schema:08X}',occurrences=offsets)
        if schema==0x80809597:
            graph=component(data,path.stem);row['channel']=graph['channels'].get(KEY)
            row['namespace_entries']={kind:[r for r in values if r['hash']==KEY or r['target_hash']==KEY]
                for kind,values in graph['namespace_tables'].items()}
            exports.extend(dict(resource=path.stem,**r)for r in row['namespace_entries']['local'])
        hits.append(row)
    beam=read(root/'converted/source_beam_effects.json')
    omitted=[r for r in beam.get('omitted',[]) if 'prism' in r.get('path',[])]
    self_providers=providers(source,raw,[KEY])
    result=dict(status='source_producer_unresolved',channel=KEY,selection=selection,
        selected_art_consumers=consumers,all_current_owned_raw_occurrences=hits,
        original_local_namespace_exports=exports,declared_self_scalar_providers=self_providers,
        source_prism_omissions=omitted,native_getter_recovered=False,runtime_changed=False,
        conclusion='The original pattern channel and auxiliary sequence graph both import the same empty-namespace engine input; current owned bytes contain no local exporter or declared self scalar provider for it.',
        missing='Original engine publisher/getter for namespace 811C9DC5 channel 9F03B41A, including value domain and update lifecycle.',
        excluded=['A missing selected-art object that uniquely exports the input.',
                  'An alternative currently exported raw object-channel expression that computes the input.',
                  'A declared weapon self scalar accessor that exposes its value.'],
        adapter_policy='Unbound remains disabled; accepted firing, charge and ADS do not prove prism activation.')
    if exports or self_providers or any(c['resolved_scope'] for c in consumers):
        raise AssertionError('Producer candidate requires review; unresolved conclusion is no longer valid')
    write(out,result);print(result['status'],len(hits),len(consumers),len(omitted));return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--out',required=True)
    a=p.parse_args();audit(a.root,a.out)
