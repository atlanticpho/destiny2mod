"""Two selected knives' own named819D grip, not a held-factory inference."""
from pathlib import Path
import gzip,hashlib,json,struct
import numpy as np
from trace_action_graph import typed
from trace_player import resource,array
from decode_action_selectors import fnv
from divinity_current_native_index import CurrentNativeIndex,BASE

ROOT=Path(__file__).resolve().parents[3]
S=Path('E:/A2/solar_hunter_knife_20261017_run1')
C=np.array([[0,1,0],[0,0,-1],[-1,0,0]],float)
ROWS={4016776974:('80C34628','remaining_wrappers','80C33F26','remaining_components','80C3781F','80C33F25'),
      4016776973:('80C3464B','prox_projectile','80C3E52B','prox_components','80C34648','80C3E523')}

def pin(p):
    p=Path(p);b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def checked(p,tag):
    meta=p.with_suffix('.json');j=json.loads(meta.read_bytes());fingerprint=pin(p)
    assert j['hash']==tag and j['sha256'].lower()==fingerprint['sha256']
    assert j['metadata']['Hash']['Hash32']==int(tag,16) and j['metadata']['Size']==fingerprint['bytes']
    freeze=p.parent.parent/'source_freeze_tags.json';f=json.loads(freeze.read_bytes())
    assert f['before_after_frozen'] and f['source_version']=='245048.26.10.05.2202.v500_live.main'
    assert f['game_exe_sha256']=='cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
    assert pin(Path(f['source_lock']))['sha256']==f['source_lock_sha256']
    return dict(source=fingerprint,metadata=pin(meta),freeze_receipt=pin(freeze))

def produce():
    assert fnv('grip')=='2E085C75'
    dictionary=Path('D:/download/Charm_Latest/wordlist.txt.gz')
    with gzip.open(dictionary,'rt',encoding='utf-8')as f:assert any(line.rstrip('\r\n')=='grip'for line in f)
    native=CurrentNativeIndex()
    # Fresh real generic named-reader instructions. The actual live held
    # caller selecting this name is explicitly not claimed recovered.
    expected={0xB9F266:'call 0x140635df0',0xB9F2F6:'call 0x140b9df90',
        0xB9C5CC:'call 0x1416463a0',0x164640C:'mov edx, dword ptr [rdx + rcx + 0x38]',
        0xB9C6DC:'call 0x140b9cd60',0xB9CDC1:'mov edx, dword ptr [rbx + 0x20]',
        0xB9CDC7:'call 0x1400dee10',0xB9CE05:'call 0x141646680',0x644F0B:'call 0x14079c230'}
    instructions=[]
    for at,text in expected.items():
        i=next(native.md.disasm(native.image[at:at+16],BASE+at,count=1));assert i.mnemonic+' '+i.op_str==text
        instructions.append(dict(rva=f'{at:08X}',instruction=text,bytes=i.bytes.hex()))
    output=dict(schema=1,scope='Light4016776974 / Proximity4016776973 exact selected projectile owners only',
        policy='OWN_AUTHORED_NAMED_GRIP_INVERSE_TO_EXPLICIT_MC_PALM_SLOT',source_grip_recovered=True,
        native_held_factory_recovered=False,native_held_locator_selection_recovered=False,native_FP_locator_selection_recovered=False,
        source_actions_changed=False,source_geometry_resized=False,
        name=dict(text='grip',hash='2E085C75',algorithm='FNV-1, exact installed source dictionary word',dictionary=pin(dictionary)),
        named_reader=dict(native_image=pin(native.path),instructions=instructions,
            query='B9F230 ->635DF0(entity,3) ->B9DF90 ->B9C510 ->16463A0 unsigned named bounds ->B9CD60 ->1646680 pose0 plus authored local',
            provider='Actual wrapper9A9D field binds C3A559:9AA9@E8 (entity pose provider644ED0/79C230). The local grip below does not assume an offline/live entity pose.',
            condition='row+20 condition0 is a real root-bit query viaDEE10. Its live bit/value is not inferred from0. B9C510 also writes the first matching authored row through its forced-first fallback when none is admitted; positive live query count is not asserted.'),
        source_to_loaded_mesh_rows=C.tolist(),formula='M_mesh_to_locator = C * inverse(G_authored_source_grip) * inverse(C); scale only the resulting translation by1/NativeSkillMetric.SOURCE_UNITS_PER_BLOCK at the existing loader. Actual MC palm and original body/socket action rotations remain unchanged.',models={})
    for item,(wrapper,wdir,component,cdir,socket,model)in ROWS.items():
        wp=S/wdir/'raw'/(wrapper+'.bin');mp=S/cdir/'raw'/(component+'.bin');sp=S/cdir/'raw'/(socket+'.bin')
        extraction=dict(wrapper=checked(wp,wrapper),model_component=checked(mp,component),socket=checked(sp,socket))
        wb=wp.read_bytes();mb=mp.read_bytes();sb=sp.read_bytes()
        members={struct.unpack_from('<I',wb,o)[0]:o for o in typed(wb,8,12,0x80809ACD)}
        assert int(component,16)in members and int(socket,16)in members
        cls,d=resource(mb,24);assert cls==0x80806D8F and struct.unpack_from('<I',mb,d+0x264)[0]==int(model,16)
        rt,r=resource(sb,16);dt,d=resource(sb,24);assert(rt,dt)==(0x8080819C,0x8080819D)
        embedded=d+0x68;assert struct.unpack_from('<IIQ',sb,embedded)==(int(socket,16),0x80808202,r+0x30)
        assert struct.unpack_from('<iiB',sb,embedded+0x30)==(1,-1,0)
        assert struct.unpack_from('<II',sb,embedded+0x40)==(0x808081A9,0x811C9DC5)
        rows=array(sb,embedded+0x50,48)
        assert [struct.unpack_from('<I',sb,o+40)[0]for o in rows]==sorted(struct.unpack_from('<I',sb,o+40)[0]for o in rows)
        selected=[o for o in rows if struct.unpack_from('<I',sb,o+40)[0]==0x2E085C75];assert selected==[0x300]
        at=selected[0];assert struct.unpack_from('<II',sb,at+32)==(0,0)
        q=np.array(struct.unpack_from('<4f',sb,at));p=np.array(struct.unpack_from('<4f',sb,at+16));assert abs(q@q-1)<1e-10 and p[3]>0
        # This is the exact unnormalized rotation equation used by1646680,
        # including the authored local scale. No hand/handle geometry fitting.
        x,y,z=q[:3];cross=np.array([[0,-z,y],[z,0,-x],[-y,x,0]])
        rotation=2*(np.outer(q[:3],q[:3])+(q[3]*q[3]-.5)*np.eye(3)+q[3]*cross)
        g=np.eye(4);g[:3,:3]=rotation*p[3];g[:3,3]=p[:3]
        cb=np.eye(4);cb[:3,:3]=C
        local=cb@g@np.linalg.inv(cb);inverse=np.linalg.inv(local)
        assert np.max(np.abs(inverse@local-np.eye(4)))<1e-12
        grip=C@p[:3];assert np.max(np.abs((inverse@np.r_[grip,1])[:3]))<1e-12
        bindings=[]
        for o in array(wb,24,56):
            first=struct.unpack_from('<IIQII',wb,o);second=struct.unpack_from('<IIQII',wb,o+24)
            if first[0]!=int(socket,16)or first[1]!=0x80809A9D:continue
            assert first[2]==0x220 and second[:3]==(0x80C3A559,0x80809AA9,0xE8)
            bindings.append(dict(offset=o,raw56=wb[o:o+56].hex(),source_provider='80C3A559:80809AA9@E8'))
        assert len(bindings)==1
        output['models'][str(item)]=dict(model=model,wrapper=wrapper,wrapper_source=pin(wp),
            extraction=extraction,
            model_component=component,model_component_source=pin(mp),model_field_file_offset=resource(mb,24)[1]+0x264,
            model_field='EntityModelParent.GetModel -> actual Reader.Model at6D8F source+0x264; exact raw model field and same wrapper owner checked',
            socket_component=socket,socket_source=pin(sp),embedded8202_offset=embedded,
            row_offset=at,raw48=sb[at:at+48].hex(),local_pose_bits=[f'{v:08X}'for v in struct.unpack_from('<8I',sb,at)],
            condition20=0,pose_selector24=0,name28='2E085C75',pose_requirement=[1,-1,0],wrapper_bindings=bindings,
            source_grip_affine_rows=g.tolist(),loaded_mesh_grip_affine_rows=local.tolist(),
            inverse_grip_mesh_to_locator_column_major=inverse.T.reshape(-1).tolist(),
            mesh_grip_point_source_lengths=grip.tolist(),
            inverse_times_grip_max_error=float(np.max(np.abs(inverse@local-np.eye(4)))),
            MC_policy='Both independently selected FP and accepted TP use this same own source grip in the explicit MC palm slot; native held factory, source FP locator and material choice remain unverified.')
    return output
