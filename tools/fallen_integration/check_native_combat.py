"""Independent FK check against cached original executable outputs, all frames."""
from export_native_combat import *

def main():
    variants=read(DATA/'variants.json');count=0;max_position=max_rotation=0.
    for unit in ['dreg','marauder','vandal','wretch','captain']:
        binding=read(SOURCE/'models'/unit/'rig_binding.json');rig=NativeRig(binding['source_skeleton'],binding['source_control'])
        bank=json.loads(gzip.decompress((DATA/(unit+'.json.gz')).read_bytes()))
        pivots=np.array([b['pivot_bb']for b in binding['bones']]);indices=[b['native_index']for b in binding['bones']]
        for name,clip in bank['clips'].items():
            if not name.startswith('native.runtime.'):continue
            meta=clip['source'];tag=meta['source'];base=meta['base_source']
            assert sha(RAW/(tag+'.bin'))==meta['source_sha256']
            original=np.load(STAGE/'cache'/('v2_'+binding['source_control']+'_'+tag+('_'+base if base else'')+('_frame'+str(meta['base_frame'])if meta.get('base_frame') is not None else'')+'.npz'))['pose']
            frames=np.array(clip['frames']);n=len(frames)
            q=R.from_euler('xyz',frames[:,:,3:].reshape(-1,3)).as_matrix().reshape(n,77,3,3);p=np.zeros((n,77,3))
            for i,b in enumerate(binding['bones']):
                parent=b['parent']
                if parent<0:p[:,i]=pivots[i]+frames[:,i,:3]
                else:
                    p[:,i]=p[:,parent]+np.einsum('fij,fj->fi',q[:,parent],pivots[i]-pivots[parent]+frames[:,i,:3]);q[:,i]=q[:,parent]@q[:,i]
            expected_p=original[:,indices,4:7]@C.T*16*binding['source_to_body_scale']
            expected_q=R.from_quat(original[:,:,:4].reshape(-1,4)).as_matrix().reshape(n,77,3,3)[:,indices]
            expected_q=C@(expected_q@rig.q[indices].transpose(0,2,1))@C.T
            dp=float(np.abs(p-expected_p).max());dq=float(np.abs(q-expected_q).max())
            assert dp<.0001 and dq<.00001,(unit,name,dp,dq)
            assert np.max(abs(np.array(clip['trajectory'])[0]))<.0001
            max_position=max(max_position,dp);max_rotation=max(max_rotation,dq);count+=n*77
        for data in [v for v in variants.values()if v['unit']==unit]:
            for role,choices in data['roles'].items():
                for choice in choices:
                    assert choice['clip']in bank['clips']and choice['weight']>0
                    assert choice['clip']in data['sockets']
    report=dict(status='PASS',variants=len(variants),bone_samples=count,max_position_error_blocks=max_position/16,max_rotation_matrix_error=max_rotation,
        scope='All new original executable poses survive local-channel conversion and FK. Does not establish dynamic aim or external IK inputs.')
    dump(HERE/'native_combat_validation.json',report);print(json.dumps(report,indent=2))

if __name__=='__main__':main()
