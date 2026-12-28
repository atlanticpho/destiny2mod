"""Compare ShankPoseChecks output to solved J4 animation samples, including the fire layer."""
import csv,struct,sys,json
import numpy as np
from pathlib import Path
from compile_shank import world,local,evaluate,read

def verify(source,work):
    report={}
    for name in ('shank','heavy'):
        folder=source/name
        schema=read(folder/'binding.json')['schema']
        parents=[b['parent'] for b in schema['hierarchy']]
        bind=world(np.asarray(schema['bind']))
        with (folder/'actions.csv').open() as csv_file:
            labels={a['label']:a['clip'] for a in csv.DictReader(csv_file) if a['label']}
        report[name]={}
        with (work/(name+'.bin')).open('rb') as f:
            for role in ('idle','new_target','evade_left','evade_right','fire_1'):
                tag,n=struct.unpack('>II',f.read(8))
                tag=f'{tag:08X}'
                assert tag==labels[role]
                actual=np.frombuffer(f.read(n*len(bind)*12*4),'>f4').reshape(n,len(bind),3,4)
                layer=role=='fire_1'
                target=world(np.load(folder/(tag+('.layer.npy' if layer else '.npy'))))
                assert n==len(target)
                if layer:
                    rest=world(evaluate(schema,np.asarray(schema['rest'],np.float32)))[None]
                    idle=world(np.load(folder/(labels['idle']+'.npy'))[:n])
                    target=local(idle,parents)@np.linalg.inv(local(rest,parents))@local(target,parents)
                    for i in range(1,len(bind)):target[:,i]=target[:,parents[i]]@target[:,i]
                diff=np.abs(actual-(target@np.linalg.inv(bind))[:,:,:3])
                assert np.isfinite(diff).all() and diff.max()<1e-5,(name,role,diff.max())
                report[name][role]=dict(tag=tag,frames=n,maxError=float(diff.max()))
            assert not f.read(1)
        print(name,sum(r['frames'] for r in report[name].values()),max(r['maxError'] for r in report[name].values()))
    (work/'shank-parity.json').write_text(json.dumps(report,indent=2))

if __name__=='__main__':verify(*map(Path,sys.argv[1:]))