"""Verify shipped base64 float32 streams against their original sampled curves."""
import argparse
import base64
import copy
from pathlib import Path
import numpy as np
from source_motion import read,write,sha


def verify(source,bundles,resources,output):
    source=source if isinstance(source,dict) else read(source)
    bundles,resources=Path(bundles),Path(resources)
    checked={};weapons=[]
    for row in source['weapons']:
        if row['status']!='original_control_curves_exported':continue
        bundle=read(bundles/(row['weapon']+'.json'))
        for c in bundle['clips']:
            digest=c['source_sha256'];original=Path(c['path']);raw=original.read_bytes()
            if sha(raw)!=c['sha256']:raise ValueError('Changed original sampled control file')
            expected='destiny2_gunpack:native/controls/'+digest+'.json'
            if c['resource']!=expected:raise ValueError('Foreign packed control resource')
            packed_path=resources/'assets/destiny2_gunpack/native/controls'/(digest+'.json')
            packed_raw=packed_path.read_bytes()
            if sha(packed_raw)!=c['resource_sha256']:raise ValueError('Changed packed control stream')
            if digest in checked:
                if checked[digest]['resource_sha256']!=c['resource_sha256']:raise ValueError('Conflicting shared control resource')
                continue
            doc=read(original);packed=read(packed_path);words=0
            if packed.pop('runtime_encoding')!='sparse_float32_le_base64':raise ValueError('Unknown packed encoding')
            if packed['components'].keys()!=doc['components'].keys():raise ValueError('Sparse component set changed')
            for name,component in doc['components'].items():
                actual=packed['components'][name]
                source_values=np.asarray(component['values'],dtype='<f4')
                encoded=base64.b64decode(actual.pop('values_f32_le_base64'),validate=True)
                if source_values.tobytes()!=encoded:raise ValueError('Packed float32 bits differ: '+digest+'/'+name)
                words+=source_values.size
                actual['values']=copy.deepcopy(component['values'])
            if packed!=doc:raise ValueError('Packed metadata changed')
            checked[digest]=dict(source_sha256=digest,document_sha256=c['sha256'],resource_sha256=c['resource_sha256'],
                                 components=len(doc['components']),float32_words=words,all_bits_equal=True)
        weapons.append(row['weapon'])
    report=dict(passed=True,weapons=weapons,unique_streams=len(checked),
                float32_words=sum(x['float32_words'] for x in checked.values()),
                raw_stream_to_packed_bits_equal=True,streams=list(checked.values()))
    write(output,report);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('source','bundles','resources','output'):p.add_argument('--'+name,type=Path,required=True)
    a=p.parse_args();r=verify(a.source,a.bundles,a.resources,a.output)
    print(dict(passed=r['passed'],unique_streams=r['unique_streams'],float32_words=r['float32_words']))
