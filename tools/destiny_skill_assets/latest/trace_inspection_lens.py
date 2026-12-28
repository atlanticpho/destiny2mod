"""Replay detail-scene references and reduce the constant camera to numeric optical parameters."""
from pathlib import Path
import sys,hashlib,json,struct
W=Path(sys.argv[1]).resolve()
output=Path(sys.argv[2]).resolve()
sys.path.insert(0,str(W.parents[1]/"warlock-aim-target"))
from source_refs_v2 import currentkeys,fetch
# Only reuse the pinned two-node camera solver. Do not run the character
# page's publishing code or write clips into its prepared-scene directory.
source=W/'convert-character-scene.py'
__file__=str(source)
sc=source.read_text('utf-8-sig')
exec(sc[:sc.index('resolved={')])
native=cv.CurrentNativeIndex(cv.IMAGE,expected_sha=cv.IMAGE_SHA)
exec(sc[sc.index('rig,skel,descriptors,defs,groups,nodes,binds,inverses=rig_fields'):sc.index("tag='80A5EA7A'")])

payload=fetch(['80A5FC65','80A5FC64','80A5FE91','80A5FE99','80A5FE92','80A5FE93','80A5FC63','80A5FE9A','80A5FC5E'])
payload.update({t:raw(t) for t in ['80C0D789','80C22508','80A682A7']})
def check(t,off,val):
 assert struct.unpack_from('<I',payload[t],off)[0]==int(val,16),(t,hex(off))
def link(t,off,val):
 key='%016X'%struct.unpack_from('<Q',payload[t],off)[0]
 assert currentkeys('w64_sr_ui_012f_1.pkg')[key][0]==val
check('80C0D789',0x11a8,'44EE4598')
check('80C0D789',0x11b4,'80C22508')
link('80C22508',8,'80A5FC5E')
check('80A5FC5E',0xb0,'80A5FE91')
link('80A5FE91',0x4468,'80A5FE9A')
check('80A5FE9A',0xbc,'80A5FE99')
assert payload['80A5FE99'][0x14e0+28]==0x19
check('80A5FE99',0x1500,'D88F8578')
check('80A5FE91',0x4510,'D88F8578')
link('80A5FE91',0x4598,'80A5FC63')
check('80A5FC63',0xbc,'80A5FE93')
check('80A5FE93',0x9a0,'80A5FE92')
check('80A5FE92',0x1d0,'D88F8578')
link('80A5FE92',0x1e0,'80A5FC65')
link('80A5FE92',0x1b0,'80A5FC64')
st=(W/'stage-character-scene.py').read_text('utf-8-sig')
exec(st[st.index('def matrix'):st.index('g=load(')])
cam=None
for t in ('80A5FC64','80A5FC65'):
 b=payload[t]
 clip=cv.decoder.parse_clip(b)
 assert clip['frames']==97 and clip['channel_span']==2
 exec(sc[sc.index('vm.load_source(b,2)'):sc.index("save(out/'camera.json'")])
 assert np.array_equal(poses,np.broadcast_to(poses[0],np.shape(poses)))
 named_values=named['named_source_values_xyzw']
 idx=[list(named['named_source_hashes']).index(int(h,16))for h in ('D64C4197','584602E2','631C6689')]
 optical=named_values[:,idx,0]
 assert (optical==optical[0]).all()
 pose=matrix(poses[0][1])@matrix(struct.unpack_from('<8f',payload['80A682A7'],0x300))
 result=dict(actor=pose.T.reshape(-1).tolist(),filmWidth=24.892000198364258,focalLength=float(optical[0,0]),near=float(optical[0,1]),far=float(optical[0,2]))
 assert cam is None or result==cam
 cam=result
output.write_text(json.dumps(dict(lens=cam,source={t:hashlib.sha256(b).hexdigest()for t,b in payload.items()},samples=len(poses),reader=native.sha256),indent=2))
print(cam)
