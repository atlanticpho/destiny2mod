"""Cross-resource tests of layout adaptation, separate from exporter roundtrip."""
from export_native_combat import *

def main():
    records=[]
    for unit in ['dreg','captain','wretch']:
        baker=Baker(read(SOURCE/'models'/unit/'rig_binding.json'))
        a,meta=baker.adapter.sample('80C1A913',0)
        reference,_=baker.adapter.sample('80C0FD9A',0)
        error=np.degrees((R.from_quat(a[27:63,:4])*R.from_quat(reference[27:63,:4]).inv()).magnitude()).max()
        translation=np.abs(a[27:63,4:7]-reference[27:63,4:7]).max()
        assert error<.01 and translation<.00004,(unit,error,translation)
        assert np.max(np.abs(a[27:63]-baker.runtime.rest[27:63]))>.1,'Not an empty default tail'
        for tag in ['80C1A913','80C18306','80FE323E','80FE323F']:
            raw=(RAW/(tag+'.bin')).read_bytes();n=struct.unpack_from('<H',raw,0x13c)[0]
            for frame in [0,n//2,n-1]:
                converted,m=baker.adapter.sample(tag,frame)
                old,_=baker.layer.sample(tag,frame);old[:,4:7]/=m['scale']
                assert np.max(np.abs(converted[:27]-old[:27]))<.000001,'Adapter must not change body decoding'
                assert np.isfinite(converted).all()
        for frame in range(16):
            fire,_=baker.adapter.sample('80C1A915',frame,initial=a,scale=meta['scale'])
            assert np.max(np.abs(fire[27:63]-a[27:63]))<.000001,'Sparse firing layer must preserve source base fingers'
        records.append(dict(rig=unit,independent_reference='80C0FD9A',source='80C1A913',finger_controls=36,
            max_rotation_error_degrees=float(error),max_translation_error=float(translation)))
    report=dict(status='PASS',rigs=records,scope='Source-layout adapter, independent original reference, body-prefix invariance and sparse firing preservation. Not full D2 retarget dispatch.')
    dump(HERE/'native_finger_validation.json',report);print(json.dumps(report,indent=2))

if __name__=='__main__':main()
