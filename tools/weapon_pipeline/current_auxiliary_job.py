"""Current native auxiliary collection and IK, with explicit MC actor inputs.

The caller must resolve every external target from the weapon's owned socket
data. No identity/fallback target is supplied for an unresolved physical owner.
This runs current code only; live Destiny actor scheduling is not emulated.
"""
import struct
from current_layer_composition import CurrentLayerVM,BASE,np,uc,resource,typed

IDENTITY=struct.pack('<8f',0,0,0,1,0,0,0,1)

class CurrentAuxiliaryJobVM(CurrentLayerVM):
    RIG,SKEL,JOB,CONTROL_OWNER,SKELETON_OWNER,POSE,ACTIVITY,INDEX_VIEW=(
        0x51000000,0x52000000,0x53000000,0x53004000,0x53005000,0x53006000,0x53008000,0x53009000)

    def __init__(self,native,rig,skeleton):
        super().__init__(native)
        self.rig,self.skeleton=rig,skeleton
        for a,s in ((self.RIG,0x100000),(self.SKEL,0x100000),(self.JOB,0x10000)):
            self.u.mem_map(a,s);self.regions.append((a,s))
        for page,addr,data in ((2,self.RIG,rig),(3,self.SKEL,skeleton)):
            if len(data)>0x100000:raise ValueError('Auxiliary owned source extent')
            self.u.mem_write(addr,data)
            self.u.mem_protect(addr,0x100000,uc.UC_PROT_READ)
            self.u.mem_write(self.PAGES+0x1008+page*0x40,struct.pack('<Q',addr))
            self.u.mem_write(self.PAGES+0x1030+page*0x40,struct.pack('<Ii',0x100000,0))
        self.rb=resource(rig,24)[1];self.sb=resource(skeleton,24)[1]
        self.nodes=typed(skeleton,self.sb+0x90,16,0x80808642)
        self.count=len(self.nodes)
        if not 1<=self.count<=128:raise ValueError('Auxiliary bone count')
        self.u.mem_write(self.CONTROL_OWNER,struct.pack('<IIQ',0x4000,0,self.rb))
        self.u.mem_write(self.CONTROL_OWNER+0x44,struct.pack('<f',1.))
        self.u.mem_write(self.CONTROL_OWNER+0x50,struct.pack('<f',1.))
        self.u.mem_write(self.SKELETON_OWNER,struct.pack('<IIQ',0x6000,0,self.sb))
        self.u.mem_write(self.SKELETON_OWNER+0x90,struct.pack('<i',-1))
        self.u.mem_write(self.SKELETON_OWNER+0xA8,struct.pack('<i',-1))
        self.u.mem_write(self.SKELETON_OWNER+0xB0,IDENTITY)
        self.u.mem_write(self.SKELETON_OWNER+0xD0,IDENTITY)
        self.globals.append((BASE+0x2882370,BASE+0x2882374))
        # Original CRT entry and copy leaf, not pre-init snapshot zeros.
        for fn,entry,target,literal,length in (
                (0x398C0,0x2161EC0,0x302F9D0,0x21D55B0,15),
                (0x39780,0x2161E20,0x302F890,0x21DE270,17),
                (0x39720,0x2161E38,0x302F8C0,0x21A46E0,17),
                (0x39760,0x2161E40,0x302F8D0,0x21DE2A0,17),
                (0x397A0,0x2161E48,0x302F8E0,0x21DE2B0,17),
                (0x397C0,0x2161E28,0x302F8A0,0x21DE290,17),
                (0x39700,0x2161E18,0x302F880,0x21DE260,17),
                (0x39680,0x2161E70,0x302F930,0x21DE320,15),
                (0x39830,0x2161EB0,0x302F9B0,0x21D61B0,15)):
            if struct.unpack_from('<Q',self.n.image,entry)[0]!=BASE+fn:raise ValueError('IK constant CRT entry changed')
            ins=list(self.n.md.disasm(self.n.image[fn:fn+length],BASE+fn))
            if len(ins)!=3 or ins[-1].mnemonic!='ret' or \
                ins[0].address+ins[0].size+ins[0].operands[1].mem.disp!=BASE+literal or \
                ins[1].address+ins[1].size+ins[1].operands[0].mem.disp!=BASE+target:
                raise ValueError('IK constant copy leaf changed')
            self.globals.append((BASE+target,BASE+target+16))
            self.initializing=True;self.initializer_target=(BASE+target,BASE+target+16)
            self.u.mem_protect((BASE+target)&~4095,4096,uc.UC_PROT_READ|uc.UC_PROT_WRITE)
            try:self.call(fn,{})
            finally:
                self.initializing=False;self.u.mem_protect((BASE+target)&~4095,4096,uc.UC_PROT_READ)
        p=self.rb+0x100;count,offset=struct.unpack_from('<QQ',rig,p)
        if count!=self.count:raise ValueError('Auxiliary control/bone index extent')
        self.u.mem_write(self.INDEX_VIEW,struct.pack('<QQ',count,self.RIG+p+24+offset))

    def build(self,clip,time,weight=1.):
        return self.build_stack([dict(layer_id=0,weight=weight,
            sources=[dict(clip=clip,frame=time,weight=1.)])])

    def build_stack(self,layers):
        # The exact same ordered layer/source records feed 51AD70 and 519D60.
        # Native collection retains each layer's weighted auxiliary requests.
        ordered=self.stage_source_stack(layers)
        a=self.ACTIVITY;j=self.JOB
        self.u.mem_write(a,bytes(0x100))
        for off,value in ((0x30,self.WEIGHTS-a-0x40),(0x40,self.LAYERS-a-0x50),(0x50,self.RESOURCES-a-0x60)):
            self.u.mem_write(a+off,struct.pack('<q',value))
        self.u.mem_write(a+0x58,struct.pack('<I',len(ordered)))
        self.u.mem_write(j,bytes(0x3500))
        self.u.mem_write(j+0x10,struct.pack('<3Q',a,self.CONTROL_OWNER,self.SKELETON_OWNER))
        self.u.mem_write(j+0x60,struct.pack('<i',-1))
        self.u.mem_write(j+0x6C,struct.pack('<f',1.))
        self.call(0x519D60,dict(RCX=a,XMM1=0x3F800000,R8=1,R9=self.INDEX_VIEW),
            struct.pack('<QQ',self.RIG+self.rb+0xB8,j+0x70))
        n=struct.unpack('<I',self.u.mem_read(j+0x70,4))[0]
        return [bytes(self.u.mem_read(j+0x80+i*0xD0,0xD0)) for i in range(n)]

    def compose_target(self,parent,local):
        at=self.ARENA+0xA000
        self.u.mem_write(at,np.asarray(parent,dtype='<f4').tobytes())
        self.u.mem_write(at+32,np.asarray(local,dtype='<f4').tobytes())
        self.call(0x59E8C0,dict(RCX=at,RDX=at+32,R8=at+64))
        return np.frombuffer(self.u.mem_read(at+64,32),'<f4').copy()

    def solve(self,clip,time,before,targets,poison=0xA5,preserve_bone=-1,first_person=True):
        return self.solve_stack([dict(layer_id=0,weight=1.,
            sources=[dict(clip=clip,frame=time,weight=1.)])],before,targets,
            poison=poison,preserve_bone=preserve_bone,first_person=first_person)

    def solve_stack(self,layers,before,targets,poison=0xA5,preserve_bone=-1,first_person=True):
        before=np.asarray(before,dtype='<f4')
        if before.shape!=(self.count,8) or not np.isfinite(before).all():raise ValueError('Auxiliary input pose')
        self.u.mem_write(self.STACK,bytes([poison])*0x200000)
        rows=self.build_stack(layers)
        if not -1<=preserve_bone<self.count:raise ValueError('Invalid physical owner bone')
        self.u.mem_write(self.JOB+0x60,struct.pack('<i',preserve_bone))
        # 16E239A -> 089CE0 -> 08B0A0 selects the actor transform view.
        # Both explicit MC owner world transforms are identity; body exports
        # must still select their own view instead of inheriting the FP flag.
        self.u.mem_write(self.JOB+0x64,bytes([int(first_person)]))
        bindings=[]
        for i,row in enumerate(rows):
            parent,space,flags,key=struct.unpack_from('<hBBI',row,0x10)
            # Preserve the actual source target-space key in the audit.
            if (space,key) not in targets:raise ValueError(f'Unresolved auxiliary target space={space} name={key:08X}')
            transform,bone=targets[(space,key)]
            transform=np.asarray(transform,dtype='<f4')
            if transform.shape!=(8,) or not np.isfinite(transform).all() or not -1<=bone<self.count:
                raise ValueError('Invalid auxiliary owned target')
            self.u.mem_write(self.JOB+0x80+i*0xD0+0x80,transform.tobytes())
            self.u.mem_write(self.JOB+0x80+i*0xD0+0xA0,struct.pack('<i',bone))
            bindings.append(dict(space=space,key=f'{key:08X}',pose_bone=bone))
        self.call(0x16E22C0,dict(RCX=self.JOB))
        n=struct.unpack('<I',self.u.mem_read(self.JOB+0x70,4))[0]
        self.u.mem_write(self.JOB+0x28,struct.pack('<IHHHBB',1,0,0,self.count,3,0))
        self.u.mem_write(self.JOB+0x3488,struct.pack('<Q',self.POSE))
        self.u.mem_write(self.POSE,before.tobytes())
        self.call(0x16E0850,dict(RCX=self.JOB))
        value=np.frombuffer(self.u.mem_read(self.POSE,self.count*32),'<f4').reshape(-1,8).copy()
        if not np.isfinite(value).all():raise ValueError('Nonfinite native IK pose')
        return value,dict(source_rows=len(rows),requests=n,bindings=bindings,
            entries=['00519D60','016E22C0','01751000','016E0850'],
            source_layer_count=len(layers),
            actor_context='MC single action with owned targets, identity world and explicit render pose buffer')
