"""Read-only audit of current crawl time units and explosion audio routing.
Run with the exported graph folder and local 245298 image. No game process.
"""
import argparse
import hashlib
import json
from pathlib import Path
import struct
from xml.etree import ElementTree

def duration(image, clip):
    import unicorn as u
    from unicorn import x86_const as reg
    code = image.read_bytes()
    assert hashlib.sha256(code).hexdigest() == 'd7619b9c4a6b417e9338d4f65749aca30549af49c5eb16ac9e2bc559706a9580'
    data = clip.read_bytes()
    assert hashlib.sha256(data).hexdigest() == '9b375b1209551f561087ee9a489593103c7c07e5d75c4dba16663e34bddea247'
    start, end = 0x551A10, 0x551A28
    constant = end + struct.unpack_from('<i',code,end-4)[0]
    step = struct.unpack_from('<f',code,constant)[0]
    assert struct.pack('<f',step) == struct.pack('<f',1/30)
    vm = u.Uc(u.UC_ARCH_X86, u.UC_MODE_64)
    for addr in (start,constant):
        base = addr & -4096
        vm.mem_map(base,4096)
        vm.mem_write(base,code[base:base+4096])
    stream = 0x40000000
    vm.mem_map(stream, (len(data)+4095)&-4096)
    vm.mem_write(stream,data)
    def run():
        vm.reg_write(reg.UC_X86_REG_RCX,stream)
        vm.emu_start(start,end,count=10)
        return struct.unpack('<f',struct.pack('<I',vm.reg_read(reg.UC_X86_REG_XMM0)&0xffffffff))[0]
    frames = struct.unpack_from('<H',data,0x140)[0]
    seconds = run()
    assert frames == 17 and seconds == 16*step
    for n in (1,2,17,30,31,61,73,1000):
        vm.mem_write(stream+0x140,struct.pack('<H',n))
        assert run() == struct.unpack('<f',struct.pack('<f',(n-1)*step))[0]
    return dict(frames=frames,base_fps=30,seconds=seconds,step=step,source_function=hex(start),
                scalar_address=hex(constant),runtime_rate_modifier_known=False)

def branches(folder):
    bank=(folder/'raw/80D4946B.bin').read_bytes()
    tree=ElementTree.parse(folder/'explosion-bank.xml')
    def number(field):
        value=int(field.attrib['value'])
        if field.attrib['type'] in ('tid','sid','u32'):
            assert value == struct.unpack_from('<I',bank,int(field.attrib['offset']))[0]
        return value
    def node(kind,ident):
        return next(x for x in tree.iter('object') if x.get('name')==kind and
                    number(x.find(".//field[@name='ulID']"))==ident)
    def field(obj,name):
        return number(obj.find(".//field[@name='%s']"%name))
    action=node('CAkActionPlay',385394285)
    target=field(action,'idExt')
    switch=node('CAkSwitchCntr',target)
    cases=[]
    for x in switch.iter('field'):
        if x.get('name')=='ulSwitchID':
            cases.append(dict(switch=number(x),kind='empty'))
        if x.get('name')=='NodeID':
            ident=number(x)
            sound=node('CAkSound',ident)
            plugin=field(sound,'ulPluginID')
            assert plugin==0x00650002 and field(sound,'uInMemoryMediaSize')==0
            assert field(sound,'bHasSource')==0
            cases[-1].update(node=ident,kind='Wwise Silence',plugin=f'{plugin:08X}')
    assert len(cases)==3 and [x.get('node') for x in cases]==[837233026,842659373,None]
    return dict(id=385394285,target=target,group=field(switch,'ulGroupID'),
                default=field(switch,'ulDefaultSwitch'),branches=cases,
                audible_voices=0,selection_writer_known=False)

def verify_rig(clip,actor,geometry,rig):
    import numpy as np
    import sys
    sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'destiny_skill_assets/latest'))
    from current_control_codec import parse_clip,evaluate_clip
    parsed=parse_clip(clip.read_bytes())
    mapping=json.loads(rig.read_bytes())['channel_to_bone']
    assert sorted(mapping)==list(range(77))
    controls=[]
    for frame in range(17):
        pose,mask=evaluate_clip(parsed,frame)
        assert mask.all()
        controls.append(pose)
    scales=np.stack(controls)[:,:,7]
    assert scales.shape==(17,77) and np.max(abs(scales-1))<1e-6
    bones=json.loads(geometry.read_bytes())['bones']
    def fnv(label):
        h=2166136261
        for c in label.encode():h=((h*16777619)^c)&0xffffffff
        return h
    def position(label,palette):
        i=next(i for i,b in enumerate(bones) if b['Hash']['Hash32']==fnv(label))
        x,y,z=bones[i]['DefaultObjectSpaceTransform']['Translation']
        return palette[:,i]@np.array([y,z,-x,1])
    for part in actor['crawl']['parts']:
        palette=np.asarray(part['palettes']).reshape(17,77,3,4)
        forward=position('b_head',palette)-position('b_pelvis',palette)
        assert np.max(forward[:,2])<0
        for yaw in np.arange(-180,180,15):
            theta=np.radians(180-yaw)
            world=forward[:,[0,2]]@np.array([[np.cos(theta),-np.sin(theta)],[np.sin(theta),np.cos(theta)]])
            direction=np.array([-np.sin(np.radians(yaw)),np.cos(np.radians(yaw))])
            assert np.min(world@direction/np.linalg.norm(world,axis=1))>.97
    return dict(samples=scales.size,min_scale=float(scales.min()),max_scale=float(scales.max()),
                head_delta_z=[forward[:,2].min(),forward[:,2].max()],source_forward='-Z',yaw_offset=180)

def references(folder):
    """In-memory test vectors for the Java evaluator, never a runtime asset."""
    from source_projectile_kinetic import machine,SEEDS
    from particle_curves import decode
    programs=[]
    for name in ('80A5C295','80A5C463'):
        data=(folder/'raw'/(name+'.bin')).read_bytes()
        parsed=decode(data) if name=='80A5C295' else json.loads((folder/'programs'/(name+'.json')).read_bytes())
        assert hashlib.sha256(data).hexdigest()==parsed['source_sha256']
        programs.append(parsed)
    first,second=programs
    flash,shell=(machine(p,SEEDS[0],4) for p in programs)
    for m in (flash,shell):
        for st in (7,0,1,6,2,3):m.stage(st)
    samples=[i/1024 for i in range(1025)]
    for prog,indices in ((first,(4,13,18)),(second,(19,))):
        for i in indices:
            samples.extend(t for t in prog['constants'][i] if t<1 and (prog is first or t>0))
    for u in samples:
        for m,p in zip((flash,shell),programs):
            bank,index=p['descriptors'][0]
            m.banks[bank,index//4][index%4]=u
            m.stage(4)
        a,b,c=[flash.banks[1,i]for i in (1,2,3)]
        x,y,z,d,e=[shell.banks[1,i]for i in (0,4,5,8,9)]
        yield struct.pack('<16f',u*.5,b[1],a[3],b[2],b[3],c[0],u,x[0],x[3],(y[0]-.5)/3,d[3],e[0],e[1],e[2],z[0],z[1])

if __name__=='__main__':
    ap=argparse.ArgumentParser()
    for name in ('image','clip','folder','actor'):ap.add_argument('--'+name,type=Path,required=True)
    ap.add_argument('--test-vectors',type=Path,help="New temporary file for FikrulSourcePreparationChecks")
    args=ap.parse_args()
    actor=json.loads(args.actor.read_bytes())
    clock=duration(args.image,args.clip)
    source=args.clip.parent.parent
    rig=verify_rig(args.clip,actor,source/'geometry/80C3B343.json',source/'skeleton/rig-bindings.json')
    assert rig==actor['crawl_source']['skeleton_evidence']
    routes=branches(args.folder)
    assert actor['source']['second_action']==routes
    assert actor['crawl_source']['authored_fps']==clock['base_fps']
    assert len(actor['crawl']['seconds'])==clock['frames']
    for i,s in enumerate(actor['crawl']['seconds']):
        assert struct.pack('<f',s)==struct.pack('<f',i*clock['step'])
    assert struct.pack('<f',actor['crawl']['duration'])==struct.pack('<f',clock['seconds'])
    if args.test_vectors:
        values=b''.join(references(args.folder))
        with args.test_vectors.open('xb') as stream:stream.write(values)
    print(json.dumps(dict(clock=clock,rig=rig,second_action=routes)))

