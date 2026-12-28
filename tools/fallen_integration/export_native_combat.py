"""Bake original executable poses for Minecraft AI, without touching BB geometry.

Original clip sampling, layer application, control evaluation and default IK run
in the recovered executable. Minecraft supplies activity selection and timing.
The neutral/default external-input scenario is explicit, not a D2 AI emulator.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse, gzip, hashlib, json, shutil, struct, sys
import numpy as np
from scipy.spatial.transform import Rotation as R

HERE = _project_path(Path(__file__)).resolve().parent
REPO = HERE.parents[1]
SOURCE = _project_path(Path('E:/A1/fallen/blockbench_native_animation'))
DATA = _project_path(REPO/'src/main/resources/data/destiny2mod/fallen')
STAGE = _project_path(REPO/'build/fallen-native-combat')
sys.path.insert(0, str(SOURCE/'recipe'))
from native_states import state_for, RAW
from native_contexts import read_contexts, select_event
from parse_selectors import parse
from native_motion import NativeRig, CAT
from assemble_native_review import C, eulers
from native_trajectory import read_trajectory
from native_sample_domain import read_sample_domain
from probe_original_clip_layer import OriginalClipLayer, OriginalAnimationRuntime
from native_layout_adapter import MinecraftLayoutAdapter

def read(p): return json.loads(p.read_text(encoding='utf8'))
def dump(p, value):
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(value, separators=(',', ':'), allow_nan=False), encoding='utf8')
def sha(p): return hashlib.sha256(p.read_bytes()).hexdigest()

class Baker:
    def __init__(self, binding):
        self.binding = binding
        self.rig = NativeRig(binding['source_skeleton'], binding['source_control']) # bind metadata only
        self.runtime = OriginalAnimationRuntime(binding['source_control'], binding['source_skeleton'])
        self.layer = OriginalClipLayer(self.runtime)
        self.adapter = MinecraftLayoutAdapter(self.layer,self.rig)
        source_bones = read(SOURCE.parent/'blockbench_rigged_weapons/research/native_skeletons.json')[binding['source_skeleton']]['bones']
        self.order = [next(i for i,b in enumerate(source_bones) if b['name']==bone['name']) for bone in self.rig.bones]

    def solve(self, tag, base=None, base_frame=None):
        key = self.binding['source_control']+'_'+tag+('_'+base if base else '')+('_frame'+str(base_frame)if base_frame is not None else'')
        cache = STAGE/'cache'/('v2_'+key+'.npz')
        meta_path = cache.with_suffix('.json')
        if cache.exists() and meta_path.exists():
            meta=read(meta_path)
            assert meta['source_sha256']==sha(RAW/(tag+'.bin')),'Stale source cache'
            values = np.load(cache); return values['pose'], values['trajectory'], meta
        raw = (RAW/(tag+'.bin')).read_bytes()
        if read_sample_domain(raw)['domain']!='no_parameter_table':
            raise ValueError('Parameter pose must not be played as a timeline: '+tag)
        n = struct.unpack_from('<H',raw,0x13c)[0]
        poses=[]; scale=None
        for frame in range(n):
            initial = None
            if base:
                initial,base_meta = self.adapter.sample(base,base_frame if base_frame is not None else frame % (CAT[base]['frames']-1))
                scale=base_meta['scale']
            controls,meta = self.adapter.sample(tag,frame,initial=initial,scale=scale)
            scale=meta['scale']
            pose,_ = self.layer.ik.solve_selected(self.runtime.solve(controls))
            assert np.isfinite(pose).all(), (tag,frame)
            poses.append(pose[self.order])
        tr,rr,trmeta=read_trajectory(tag,n,scale)
        heading=np.unwrap(np.arctan2(rr[:,1,0],rr[:,0,0]));heading-=heading[0]
        trajectory=np.c_[np.stack([tr[:,1]-tr[0,1],tr[:,2]-tr[0,2],tr[:,0]-tr[0,0]],axis=1),-np.degrees(heading)]
        # Full trajectory stays outside pose samples: applied by server movement.
        result=np.asarray(poses)
        meta.update(source_sha256=hashlib.sha256(raw).hexdigest(),frames=n,base_source=base,base_frame=base_frame,
            scale=scale,trajectory=trmeta,external_inputs='neutral direction; original default endpoint IK',
            functions=['1044FE0','F61420','C7DA20','C7BCD0'])
        cache.parent.mkdir(parents=True,exist_ok=True)
        np.savez_compressed(cache,pose=result,trajectory=trajectory);dump(meta_path,meta)
        return result,trajectory,meta

    def convert(self, pose, trajectory):
        b=self.binding; indices=[x['native_index'] for x in b['bones']]
        matrices=R.from_quat(pose[:,:,:4].reshape(-1,4)).as_matrix().reshape(len(pose),77,3,3)
        wm=C@(matrices[:,indices]@np.swapaxes(self.rig.q[indices],1,2))@C.T
        wp=pose[:,indices,4:7]@C.T*16*b['source_to_body_scale']
        rest=np.array([x['pivot_bb'] for x in b['bones']]); lp=np.zeros_like(wp);lm=np.zeros_like(wm)
        for i,bone in enumerate(b['bones']):
            pa=bone['parent']
            if pa<0:lp[:,i]=wp[:,i]-rest[i];lm[:,i]=wm[:,i]
            else:
                inv=wm[:,pa].transpose(0,2,1)
                lp[:,i]=np.einsum('fij,fj->fi',inv,wp[:,i]-wp[:,pa])-(rest[i]-rest[pa])
                lm[:,i]=inv@wm[:,i]
        angles=np.stack([np.radians(eulers(lm[:,i])) for i in range(77)],axis=1)
        frames=np.concatenate([lp,angles],axis=2)
        trajectory=trajectory.copy();trajectory[:,:3]*=b['source_to_body_scale']
        return dict(length=(len(pose)-1)/30,loop=False,frames=np.round(frames,7).tolist(),trajectory=np.round(trajectory,7).tolist()),wp,wm

def socket_anchor(data, bank, binding, side):
    """Recover the already installed muzzle anchor, preserving authored locators."""
    bones=binding['bones'];pivots=np.array([b['pivot_bb']for b in bones])
    grip=next(i for i,b in enumerate(bones)if b['uuid']==side['equipment'][0]['parent_native_grip_uuid'])
    neutral=np.array(bank['clips'][data['idle']]['frames'][0]);q=R.from_euler('xyz',neutral[:,3:]).as_matrix();p=np.zeros((77,3))
    for i,b in enumerate(bones):
        pa=b['parent']
        if pa<0:p[i]=pivots[i]+neutral[i,:3]
        else:p[i]=p[pa]+q[pa]@(pivots[i]-pivots[pa]+neutral[i,:3]);q[i]=q[pa]@q[i]
    socket=np.array(data['sockets'][data['idle']][0])*[-16,16,-16]
    return grip,q[grip].T@(socket-p[grip])

def main():
    ap=argparse.ArgumentParser();ap.add_argument('--install',action='store_true');args=ap.parse_args()
    variants=read(DATA/'variants.json');banks={};report=[];baker=None;last_rig=None
    original_hashes={p.name:sha(p)for p in DATA.iterdir()if p.name=='variants.json' or p.name.endswith('.json.gz')}
    for unit in ['dreg','marauder','vandal','wretch','captain']:
        binding=read(SOURCE/'models'/unit/'rig_binding.json')
        if last_rig!=binding['source_control']:
            baker=Baker(binding);last_rig=binding['source_control']
        else:baker.binding=binding
        bank=json.loads(gzip.decompress((DATA/(unit+'.json.gz')).read_bytes()));banks[unit]=bank
        bank['pivots']=[b['pivot_bb']for b in binding['bones']]
        bank['parents']=[b['parent']for b in binding['bones']]
        context=read_contexts('80FEF5B4'if unit=='captain'else'80FEF6DC')
        selectors=parse('80FE33CC'if unit=='captain'else'80FEF6DD','80FE335E'if unit=='captain'else'80FEF6B7')
        built={}
        for key,data in variants.items():
            if data['unit']!=unit:continue
            family=data['family'];weapon='sword'if family in ['sword','knife']else'staff'if'staff'in family else'pistol'if family=='pistol'else'rifle'
            state=state_for(unit,weapon); assert state
            side=read(SOURCE/'models'/unit/(unit+'_'+data['tag']+'.json'))
            grip,anchor=socket_anchor(data,bank,binding,side)
            data['muzzle_bone']=grip;data['muzzle_anchor']=anchor.tolist()
            requests={};notes=[]
            if family=='knife':notes.append('Minecraft custom knife loadout uses original sword class; not a recovered knife context')
            for direction in state['directions']:
                dx,dy=direction['direction'];label=('front'if dx>0 else'back')if abs(dx)>.5 else('left'if dy>0 else'right')
                for speed,choice in enumerate(direction['samples']):
                    requests['move_'+label+('_slow'if speed==0 else'_fast')]=[dict(choice,weight=1.)]
            for event in ['melee','fire_1','flinch']:
                row=next(r for r in selectors if r['name']==event)
                values={3:weapon,23:'slag'if unit=='wretch'else unit,15:'',16:'floor'}
                choices,trace=select_event(row,values,context)
                if family=='knife'and unit=='wretch'and event=='melee':
                    # Custom Wretch knife has no source Slag sword branch. Reuse
                    # Dreg blade clips on the same skeleton, explicitly labelled.
                    choices,trace=select_event(row,values|{23:'dreg'},context)
                    notes.append('Wretch knife retargets original Dreg sword attack on shared 77-bone skeleton')
                if choices:requests[event]=choices
            additions=[]
            for role,choices in requests.items():
                mapped=[];previous=0.
                for choice in choices:
                    tag=choice['clip'];weight=choice['weight']-previous;previous=choice['weight']
                    raw=(RAW/(tag+'.bin')).read_bytes();base=state['idle'][0]['clip']if raw[0x181]else None
                    base_frame=None
                    if base and data['idle'].startswith('source_pose.'):
                        base=data['idle'].split('.')[-2];base_frame=0
                    name='native.runtime.'+role+'.'+tag+('.base_'+base if base else'')
                    if base_frame is not None:name+='.frame'+str(base_frame)
                    if name not in built:
                        pose,tr,meta=baker.solve(tag,base,base_frame);item,wp,wm=baker.convert(pose,tr)
                        item['loop']=role.startswith('move_') and bool(raw[0x180])
                        item['source']=meta
                        bank['clips'][name]=item;built[name]=(wp,wm)
                        print(unit,role,tag,len(pose),'frames',flush=True)
                    wp,wm=built[name];socket=wp[:,grip]+np.einsum('fij,j->fi',wm[:,grip],anchor)
                    data['sockets'][name]=np.round(socket*[-1,1,-1]/16,7).tolist()
                    mapped.append(dict(clip=name,weight=weight,bank_row=choice['row']))
                    additions.append(name)
                data['roles'][role]=mapped
            data['walk']=data['roles']['move_front_slow'][0]['clip']
            if family in ['sword','knife','staff','charged_staff']:
                assert data['roles'].get('melee'),key
                data['attack']=data['roles']['melee'][0]['clip']
            data['runtime_notes']=notes
            report.append(dict(variant=key,roles={k:[c['clip']for c in data['roles'][k]]for k in requests},notes=notes))
        # Repair all already-installed legacy finger samples as well, including
        # native idle/taunt and reference endpoints. Keep body/root trajectories
        # and authored geometry unchanged. These were generated before the new
        # original-executable exporter and may still contain the wrong tail.
        finger_indices=[i for i,b in enumerate(binding['bones'])if b['native_index']>=41]
        for name,item in bank['clips'].items():
            if name.startswith('native.runtime.')or name.startswith('reference.'):continue
            tokens=name.split('.');tags=[t for t in tokens if len(t)==8 and all(c in '0123456789ABCDEF'for c in t)]
            if len(tags)!=1:continue
            tag=tags[0];raw=(RAW/(tag+'.bin')).read_bytes()
            if raw[0x181]or (read_sample_domain(raw)['domain']!='no_parameter_table'and not name.startswith('source_pose.')):continue
            frames=np.asarray(item['frames']);n=struct.unpack_from('<H',raw,0x13c)[0]
            for f in range(len(frames)):
                source_frame=n-1 if name.endswith('.end')else 0 if len(frames)==1 else f
                controls,_=baker.adapter.sample(tag,source_frame)
                # Finger descriptors are local bind-relative FK. Convert their
                # source local transforms directly; no body/IK regeneration.
                for i in finger_indices:
                    bone=binding['bones'][i]['native_index'];parent=baker.rig.pa[bone];ch=baker.rig.bc[bone]
                    qlocal=baker.rig.lq[bone]@R.from_quat(controls[ch,:4]).as_matrix()
                    local=C@baker.rig.q[parent]@qlocal@baker.rig.q[bone].T@C.T
                    translation=C@baker.rig.q[parent]@(baker.rig.lp[bone]+controls[ch,4:7])*16*binding['source_to_body_scale']
                    translation-=np.array(binding['bones'][i]['pivot_bb'])-np.array(binding['bones'][binding['bones'][i]['parent']]['pivot_bb'])
                    frames[f,i,:3]=translation
                    frames[f,i,3:]=R.from_matrix(local).as_euler('xyz')
            for i in finger_indices:frames[:,i,3:]=np.radians(eulers(R.from_euler('xyz',frames[:,i,3:]).as_matrix()))
            item['frames']=np.round(frames,7).tolist()
        print(unit,'existing finger tracks repaired',flush=True)
    for unit,bank in banks.items():
        payload=json.dumps(bank,separators=(',',':'),allow_nan=False).encode()
        (STAGE/(unit+'.json.gz')).write_bytes(gzip.compress(payload,mtime=0))
    dump(STAGE/'variants.json',variants)
    dump(STAGE/'manifest.json',dict(variants=report,source='Original executable sampling and default IK',
        preserved='BB models, geometry, materials and existing mounted idle poses',
        limitations=['Neutral external aim inputs','Layout adaptation is a Minecraft retarget, not recovered D2 retarget-resource dispatch',
            'Fire and flinch baked over named original idle base; Minecraft stops navigation during these actions',
            'Minecraft damage phase is gameplay policy, not a decoded D2 event code'],input_sha256=original_hashes))
    if args.install:
        backup=STAGE/'before';backup.mkdir(exist_ok=True)
        for name,digest in original_hashes.items():
            assert sha(DATA/name)==digest,'Resource changed during bake: '+name
            if not (backup/name).exists():shutil.copy2(DATA/name,backup/name)
        for name in original_hashes:shutil.copy2(STAGE/name,DATA/name)
        shutil.copy2(STAGE/'manifest.json',HERE/'native_combat_manifest.json')
    print('COMPLETE',len(report),'variants',sum(len(b['clips'])for b in banks.values()),'species clips; installed',args.install,flush=True)

if __name__=='__main__':main()
