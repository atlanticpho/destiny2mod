"""Export Golden's actual marker/reference eye, without changing its gun/arms.

D80F70 selects iron_sight_idle at time zero; D80B30 stores the marker parent's
original reference bone. 17E80E0 composes that bone with the actual iron_sight
provider, blends against the actor fp_camera, then inverts the eye. Only the
real ADS endpoints are currently consumed; the continuous actor clock is open.
"""
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),
             str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from scipy.spatial.transform import Rotation
from unicorn import Uc,UC_ARCH_X86,UC_MODE_64
from unicorn.x86_const import *
from source_hunter_golden_fp import WORK,source
from source_hunter_golden_export import IMAGE,matrix
from source_fp_camera import socket
from source_motion import component_body
from source_named_fields import decode_class
from trace_action_graph import typed
from decode_action_selectors import fnv
from retarget_native_melee_fp import E
from divinity_current_native_index import CurrentNativeIndex,BASE
from probe_current_default_solver import INITIALIZERS

IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
RESOURCE='native_skills/hunter/golden_gun/fp_camera.json'

def pin(path):
    raw=path.read_bytes()
    return dict(path=str(path),bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())

def provider(data,component,name):
    found=[]
    for at in typed(data,0x40,16,0x8080907C):
        relative,schema=struct.unpack_from('<qI',data,at)
        if schema!=0x80808202:continue
        instance=at+relative;owner,kind,config=struct.unpack_from('<IIQ',data,instance)
        if owner!=int(component,16) or kind!=0x80808201:raise ValueError('Foreign marker instance')
        if struct.unpack_from('<IIQ',data,config)!=(owner,schema,instance):raise ValueError('Missing reciprocal marker config')
        declared,key=struct.unpack_from('<II',data,config+0x40)
        if declared!=0x80809AC9 or key!=int(fnv(name),16):continue
        rows=typed(data,config+0x50,48,0x80809AC9)
        mode=struct.unpack_from('<I',data,config+0x30)[0]
        if mode!=1 or len(rows)!=1:raise ValueError('Golden marker no longer has its unique original default')
        row=rows[0];srt=np.array(struct.unpack_from('<8f',data,row));space,parent,label,opaque=struct.unpack_from('<4I',data,row+32)
        if space!=0 or label!=key or not np.isfinite(srt).all() or abs(np.linalg.norm(srt[:4])-1)>1e-5:raise ValueError('Unsupported original marker space')
        found.append(dict(component=component,name=name,name_hash=fnv(name),instance=instance,config=config,
                          row=row,parent=parent,mode=mode,srt=srt.tolist(),opaque_raw=opaque))
    if len(found)!=1:raise ValueError('Missing unique owned Golden '+name)
    return found[0]

def original_math(native,parent,marker,hip):
    """Execute only current original compose/mix/inverse; actual provider inputs.

    The selected resource and original parent are supplied explicitly. Runtime
    actor lookup/ADS transition state is not replaced with pretend fixtures.
    """
    u=Uc(UC_ARCH_X86,UC_MODE_64);u.mem_map(BASE,(len(native.image)+4095)&~4095);u.mem_write(BASE,native.image)
    initialized=[]
    for address,(end,origin,target,raw) in INITIALIZERS.items():
        if native.image[address:end].hex()!=raw:raise ValueError('Changed current original SIMD initializer')
        u.emu_start(BASE+address,BASE+end-1,count=16)
        actual=bytes(u.mem_read(BASE+target,16))
        if actual!=native.image[origin:origin+16]:raise ValueError('Original SIMD initializer did not copy its source')
        initialized.append(dict(rva=f'{address:08X}',source=f'{origin:08X}',target=f'{target:08X}',actual=actual.hex()))
    stack,data=0x50000000,0x51000000
    u.mem_map(stack,0x20000);u.mem_map(data,0x10000);sp=stack+0x10000
    def put(at,value):u.mem_write(at,np.asarray(value,dtype='<f4').tobytes())
    def xmm(reg,value):u.reg_write(reg,int.from_bytes(np.asarray(value,dtype='<f4').tobytes(),'little'))
    put(data,parent);put(data+0x40,marker)
    initial=next(native.md.disasm(native.image[0x17E813C:0x17E8145],BASE+0x17E813C))
    const=initial.address+initial.size+initial.operands[-1].mem.disp-BASE
    for reg in [UC_X86_REG_XMM0,UC_X86_REG_XMM1,UC_X86_REG_XMM2,UC_X86_REG_XMM3,UC_X86_REG_XMM4,
                UC_X86_REG_XMM5,UC_X86_REG_XMM6,UC_X86_REG_XMM7,UC_X86_REG_XMM8,UC_X86_REG_XMM9,
                UC_X86_REG_XMM10,UC_X86_REG_XMM11,UC_X86_REG_XMM13,UC_X86_REG_XMM14]:u.reg_write(reg,0)
    u.reg_write(UC_X86_REG_XMM12,int.from_bytes(native.image[const:const+16],'little'))
    u.mem_write(sp+0xC0,struct.pack('<Q',data+0x40))
    u.reg_write(UC_X86_REG_RSP,sp);u.reg_write(UC_X86_REG_RBP,data);u.reg_write(UC_X86_REG_RAX,data+0x40)
    u.emu_start(BASE+0x17E81C5,BASE+0x17E82F3,count=1000)
    target=np.array(struct.unpack('<8f',u.mem_read(sp+0x80,32)),float)
    expected_target=matrix(parent)@matrix(marker)
    if np.max(abs(matrix(target)-expected_target))>2e-6:raise ValueError(f'Original marker composition differs: {target.tolist()} vs {expected_target.tolist()}')
    rows=[]
    for weight in [0.,.25,.5,.75,1.]:
        xmm(UC_X86_REG_XMM3,hip[:4]);xmm(UC_X86_REG_XMM13,hip[4:]);xmm(UC_X86_REG_XMM0,[weight,0,0,0]);u.reg_write(UC_X86_REG_XMM14,0)
        xmm(UC_X86_REG_XMM12,[1,1,1,1]);u.reg_write(UC_X86_REG_RSP,sp);u.reg_write(UC_X86_REG_R14,data+0x100)
        u.emu_start(BASE+0x17E8444,BASE+0x17E861D,count=1000)
        result=np.array(struct.unpack('<8f',u.mem_read(data+0x100,32)),float)
        q=target[:4] if np.dot(target[:4],hip[:4])>=0 else -target[:4]
        q=(1-weight)*hip[:4]+weight*q;q/=np.linalg.norm(q)
        expected=np.linalg.inv(matrix(np.r_[q,(1-weight)*hip[4:]+weight*target[4:]]))
        error=float(np.max(abs(matrix(result)-expected)))
        if error>3e-6:raise ValueError(f'Current original camera mix/inverse differs weight={weight}: {result.tolist()} expected {expected.tolist()}')
        rows.append(dict(weight=weight,original_inverse_srt=result.tolist(),independent_matrix_max_error=error))
    return dict(current_original_slices=['017E81C5..017E82F3','017E8444..017E861D'],
                actual_provider_fixture_only=True,actor_lookup_or_transition_clock_executed=False,
                actual_original_SIMD_initializers=initialized,composed_eye_srt=target.tolist(),rows=rows)

def build(audit=None):
    data=source('80C38C70');body,definition=component_body(data)
    if definition!=0x80C39F8A:raise ValueError('Changed Golden own BScript type')
    declared=decode_class(source('80C39F8A'))
    if declared['fields']['markers']['offset']!=3312:raise ValueError('Golden marker declaration moved')
    eye=provider(data,'80C38C70','iron_sight');focus=provider(data,'80C38C70','aim_down_sights_focus')
    selection=json.loads((WORK/'fp-selection.json').read_text())
    selected=[v for v in selection['actions'] if v['action']=='iron_sight_idle']
    if len(selected)!=1 or selected[0]['choice']['clip']!='80A8A579':raise ValueError('Changed original Golden iron_sight_idle choice')
    primary=WORK/'fp-converted/80A8A579.npz';z=np.load(primary)
    if eye['parent']!=0 or z['name_hashes'][72]!=0xC410084A:raise ValueError('Changed actual marker parent/suffix identity')
    reference=z['object_poses'][0,72].astype(float)
    hip_matrix=np.array(socket(source('80C3ACBF'),'fp_camera')['local_matrix'])
    hip=np.r_[Rotation.from_matrix(hip_matrix[:3,:3]).as_quat(),hip_matrix[:3,3],1.]
    composed=matrix(reference)@matrix(eye['srt']);rotation=composed[:3,:3];rotation/=np.linalg.norm(rotation[:,0])
    # This is the already existing MC38 unit bridge, applied to a camera point
    # once. The loaded source arms, gun root and palette are left unchanged.
    target=np.eye(4);target[:3,:3]=E@rotation@E.T;target[:3,3]=E@(composed[:3,3]-hip_matrix[:3,3])*(38/16)
    native=CurrentNativeIndex(IMAGE,IMAGE_SHA)
    if struct.unpack_from('<I',native.image,0xD80FFA+6+0x1B128CC)[0]!=int(fnv('iron_sight_idle'),16):raise ValueError('Current original reference action differs')
    expected={0xD80E04:'movups xmmword ptr [rbx + 0x30], xmm0',0xD80E08:'movups xmmword ptr [rbx + 0x40], xmm1',
              0xD7EBBA:'lea r8, [rsi + 0x30]',0xD7EBC4:'call 0x1417e80e0',0x17E8987:'jmp 0x1406faa50'}
    for address,text in expected.items():
        ins=next(native.md.disasm(native.image[address:address+16],BASE+address))
        if ins.mnemonic+' '+ins.op_str!=text:raise ValueError('Changed current original camera consumer')
    proof=original_math(native,reference,np.array(eye['srt']),hip)
    result=dict(schema=1,actor='80C3C21E',held_actor='80C2E045',weapon_component='80C38C70',
        source_clip='80A8A579',source_action='iron_sight_idle',source_action_hash=fnv('iron_sight_idle'),
        source_sample_time=0.,source_reference_kind='original_single_primary_reference_before_selected_FP_layers',
        source_parent_index=eye['parent'],source_suffix_start=72,source_reference_bone=72,
        source_reference_srt=reference.tolist(),iron_sight=eye,focus=focus,source_hip_eye_srt=hip.tolist(),
        source_ADS_eye_matrix=composed.tolist(),MC_ADS_eye_matrix_column_major=target.reshape(-1,order='F').tolist(),
        source_to_MC_camera_basis=E.tolist(),MC_source_units_to_blocks=38/16,
        provider_consumer=['00D80F70','00D80B30','017E88A0','006FAA50','017E80E0'],
        source_native_image_sha256=IMAGE_SHA,
        source_pins=dict(weapon_sha256=hashlib.sha256(data).hexdigest(),primary=pin(primary),selection=pin(WORK/'fp-selection.json')),
        runtime_input='actual_cast_owned_Golden_ADS_boolean_endpoints',
        continuous_native_ADS_transition_clock_bound=False,
        no_source_pose_palette_geometry_or_root_changed=True,client_verified=False)
    if audit is not None:
        for f in [0xD80F70,0xD80B30,0x17E88A0,0x6FAA50,0x17E80E0]:native.dump(f,audit/f'{f:08X}.asm')
        (audit/'golden-fp-camera-native-math.json').write_text(json.dumps(proof,indent=2)+'\n')
    return result

def export(assets,audit=None):
    result=build(audit);path=assets/RESOURCE;path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
    return dict(resource='destiny2mod:'+RESOURCE,sha256=pin(path)['sha256'])

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--assets',type=Path,required=True);p.add_argument('--audit',type=Path)
    p.add_argument('--update-held-pin',action='store_true');a=p.parse_args()
    if a.audit is not None and not a.audit.is_dir():raise ValueError('Use the existing registered Golden directory')
    resource=export(a.assets,a.audit)
    if a.update_held_pin:
        path=a.assets/'native_skills/hunter/golden_gun/held.json';held=json.loads(path.read_text());held['first_person_camera']=resource
        path.write_text(json.dumps(held,indent=2)+'\n',encoding='utf8')
    print(json.dumps(resource))
