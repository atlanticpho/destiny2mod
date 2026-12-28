"""Finite original CD4510 planar kernel, with explicit host/world inputs.

No actor/cache is fabricated. Enter after the real parameter/velocity readers,
stop before world-height/gravity readers. Only CRT sin/cos/acos are substituted
with named float math. The mapped original instructions and SIMD initializers
are otherwise unchanged. This tool does not launch Minecraft or a game DLL.
"""
import argparse,hashlib,json,math,struct,sys,random,subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from divinity_current_native_index import CurrentNativeIndex,BASE
from trace_player import resource
from artifact_store import ArtifactStore
from capstone import x86 as cx
import unicorn as uc
from unicorn import x86_const as ux

IMAGE=Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/native-image/synthetic-image.bin')
SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
RAW=Path('E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/melee_source_batch_20261011/class_super_source/raw')

def f32(x):return struct.unpack('<f',struct.pack('<f',x))[0]
def put(u,at,value):u.mem_write(at,struct.pack('<'+'f'*len(value),*value))
def get(u,at,n=4):return list(struct.unpack('<'+'f'*n,u.mem_read(at,n*4)))

def parameters(style,angle):
    b=(RAW/'80C375E4.bin').read_bytes();_,definition=resource(b,24)
    base=struct.unpack_from('<15f',b,definition+0xE28)
    m=(RAW/'80A5B959.bin').read_bytes();key={'burst':0xF8E9EF0B,'strafe':0xB09D3725,'balanced':0xFB3EFF5E}[style]
    rows=[]
    for runtime in range(0x330,0xD71,64):
        source=struct.unpack_from('<Q',m,runtime+8)[0]
        if struct.unpack_from('<I',m,source+16)[0]!=key:continue
        schema,offset=resource(m,source+48)
        if schema==0x808035A5:rows.append(struct.unpack_from('<15f',m,offset+16))
    if len(rows)!=1:raise ValueError('Selected original glide modifier differs')
    # 667580 converts selected field8;65E410 independently converts base field8.
    return [f32(f32(v*(angle if i==8 else 1))*f32(rows[0][i]*(angle if i==8 else 1))) for i,v in enumerate(base)]

class Kernel:
    def __init__(self):
        self.n=CurrentNativeIndex(IMAGE,SHA);self.u=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
        u=self.u;n=self.n;u.mem_map(BASE,(len(n.image)+4095)&~4095);u.mem_write(BASE,n.image)
        self.initializers=[]
        for start in range(0x39000,0x3A000,0x10):
            ins=list(n.md.disasm(n.image[start:start+32],BASE+start))
            if len(ins)<3:continue
            a,b,c=ins[:3]
            if a.mnemonic not in ('movaps','movdqa','movups') or b.mnemonic!=a.mnemonic or c.mnemonic!='ret':continue
            if not(a.operands[1].type==cx.X86_OP_MEM and b.operands[0].type==cx.X86_OP_MEM
                    and a.operands[1].mem.base==b.operands[0].mem.base==cx.X86_REG_RIP):continue
            source=a.address+a.size+a.operands[1].mem.disp-BASE
            target=b.address+b.size+b.operands[0].mem.disp-BASE
            u.emu_start(a.address,c.address,count=4)
            if bytes(u.mem_read(BASE+target,16))!=n.image[source:source+16]:raise ValueError('SIMD initializer differs')
            self.initializers.append(dict(start=f'{start:X}',source=f'{source:X}',target=f'{target:X}'))
        self.stack,self.data=0x50000000,0x51000000;u.mem_map(self.stack,0x20000);u.mem_map(self.data,0x10000)
        self.allowed=[(0xCD464F,0xCD4D76),(0xCD4E1A,0xCD4F9F),(0xCD5303,0xCD531D),(0x22CA90,0x22CAB5),(0x22BBA0,0x22BDBE),(0x22DFA0,0x22E205),
                      (0x1042620,0x10426C8),(0x10426D0,0x10426F6),(0x1042C50,0x1042C76),(0x10438C0,0x10438E6)]
        self.calls=[];u.hook_add(uc.UC_HOOK_CODE,self.code)

    def ret(self):
        sp=self.u.reg_read(ux.UC_X86_REG_RSP);to=struct.unpack('<Q',self.u.mem_read(sp,8))[0]
        self.u.reg_write(ux.UC_X86_REG_RSP,sp+8);self.u.reg_write(ux.UC_X86_REG_RIP,to)

    def code(self,u,address,size,data):
        at=address-BASE
        if at==0x1AAE150:self.ret();return # original security-cookie check, no math
        if at==0xA38680:
            u.reg_write(ux.UC_X86_REG_RAX,self.data+0x3000);self.ret();return
        if at in (0x10426D0,0x1042C50,0x10438C0):
            out=u.reg_read(ux.UC_X86_REG_RCX);inp=u.reg_read(ux.UC_X86_REG_RDX);v=get(u,inp,1)[0]
            op={0x10426D0:lambda x:math.acos(max(-1,min(1,x))),0x1042C50:math.cos,0x10438C0:math.sin}[at]
            put(u,out,[f32(op(v))]*4);u.reg_write(ux.UC_X86_REG_RAX,out);self.calls.append(at);self.ret();return
        if not any(a<=at<b for a,b in self.allowed):raise ValueError(f'Unadmitted original kernel instruction {at:X}')

    def catches(self,params,up):
        u=self.u;sp=self.stack+0x10000;state=self.data;profile=self.data+0x2000
        put(u,profile,params);put(u,sp+0x68,[up]);u.mem_write(state+0xC0,b'\0')
        for reg,value in ((ux.UC_X86_REG_RSP,sp),(ux.UC_X86_REG_RSI,state),(ux.UC_X86_REG_RAX,profile)):u.reg_write(reg,value)
        u.emu_start(BASE+0xCD5303,BASE+0xCD531D,count=20)
        return bool(u.mem_read(state+0xC0,1)[0])

    def horizontal(self,params,velocity,keys,dt=.05,catch=False,heading=0,carry=(0,0,0)):
        u=self.u;sp=self.stack+0x10000;bp=sp+0x100;state=self.data;inputs=self.data+0x1000;profile=self.data+0x2000
        u.mem_write(self.data,b'\0'*0x4000);u.mem_write(sp-0x1000,b'\0'*0x2000)
        put(u,profile,params);put(u,bp-0x60,[*velocity,0]);put(u,inputs+0x30,[*keys,0,0]);put(u,inputs+0x50,[math.cos(heading),math.sin(heading),0,0])
        if any(carry):
            u.mem_write(state+0x68,b'\x08');put(u,state+0x20,[*carry,0]);put(u,state+0x4C,[1])
        u.mem_write(state+0xC0,bytes([int(catch)]))
        for reg,value in ((ux.UC_X86_REG_RSP,sp),(ux.UC_X86_REG_RBP,bp),(ux.UC_X86_REG_RSI,state),
                          (ux.UC_X86_REG_R15,inputs),(ux.UC_X86_REG_R14,profile)):
            u.reg_write(reg,value)
        u.reg_write(ux.UC_X86_REG_XMM12,int.from_bytes(struct.pack('<4f',dt,dt,dt,dt),'little'))
        end=0xCD4F9F if catch else 0xCD4D76
        u.emu_start(BASE+0xCD464F,BASE+end,count=10000)
        if u.reg_read(ux.UC_X86_REG_RIP)!=BASE+end:raise ValueError('Kernel did not reach finite stop')
        return get(u,sp+0x60,3)

    def vertical(self,params,oldUp,currentUp,height,previousScale,gravity,ascendingWorldScale,fallingWorldScale,dt=.05,x=0,y=0):
        u=self.u;sp=self.stack+0x10000;bp=sp+0x100;state=self.data;profile=self.data+0x2000
        u.mem_write(self.data,b'\0'*0x4000);u.mem_write(sp-0x1000,b'\0'*0x2000)
        put(u,profile,params);put(u,bp-0x60,[0,0,oldUp,0]);put(u,sp+0x60,[x,y,currentUp,0]);put(u,state+0xC4,[previousScale])
        put(u,self.data+0x3000,[gravity,0,0,0,ascendingWorldScale,fallingWorldScale]);put(u,self.data+0x3100,[0,0,height,0])
        for reg,value in ((ux.UC_X86_REG_RSP,sp),(ux.UC_X86_REG_RBP,bp),(ux.UC_X86_REG_RSI,state),
                          (ux.UC_X86_REG_R14,profile),(ux.UC_X86_REG_RDI,self.data+0x3200),(ux.UC_X86_REG_RAX,self.data+0x3100)):
            u.reg_write(reg,value)
        for reg,value in ((ux.UC_X86_REG_XMM12,[dt]*4),(ux.UC_X86_REG_XMM11,[0]*4),
                          (ux.UC_X86_REG_XMM15,[1]*4),(ux.UC_X86_REG_XMM8,[params[10] if oldUp>=0 else params[9]]*4)):
            u.reg_write(reg,int.from_bytes(struct.pack('<4f',*value),'little'))
        u.reg_write(ux.UC_X86_REG_XMM13,int.from_bytes(struct.pack('<4I',*([0xFFFFFFFF]*4 if oldUp>=0 else[0]*4)),'little'))
        u.emu_start(BASE+0xCD4E1A,BASE+0xCD4F9F,count=10000)
        if u.reg_read(ux.UC_X86_REG_RIP)!=BASE+0xCD4F9F:raise ValueError('Vertical kernel did not reach finite stop')
        velocity=get(u,sp+0x60,3)
        return dict(x=velocity[0],y=velocity[1],up=velocity[2],gravity_scale=get(u,state+0xC4,1)[0])

def planar(params,velocity,keys,dt=.05,heading=0,carry=(0,0,0)):
    cosine=math.cos(heading);sine=math.sin(heading)
    x=velocity[0]*cosine+velocity[1]*sine;y=-velocity[0]*sine+velocity[1]*cosine;z=velocity[2]
    forward,left=keys;sx=params[0] if forward>=0 else params[1];sy=params[2]
    speed=math.hypot(x,y)
    if speed:
        limitX=x/speed*sx;limitY=y/speed*sy
    else:limitX=limitY=0
    slowing=params[6] if abs(x-limitX)<=1e-4 and abs(y-limitY)<=1e-4 else params[5]
    dx=forward*sx+carry[0]*cosine+carry[1]*sine-x;dy=left*sy-carry[0]*sine+carry[1]*cosine-y;difference=math.hypot(dx,dy)
    if difference:
        ax=dx/difference*min(difference,(params[5] if dx>0 else slowing)*dt)
        ay=dy/difference*min(difference,(params[5] if dy>0 else slowing)*dt)
    else:ax=ay=0
    turn=max(-params[8]*dt,min(params[8]*dt,math.atan2(y,x)))
    c=math.cos(turn);s=math.sin(turn);localX=x*c+y*s+ax;localY=y*c-x*s+ay
    return [localX*cosine-localY*sine,localX*sine+localY*cosine,z]

def vertical(params,oldUp,currentUp,height,previousScale,gravity,ascendingWorldScale,fallingWorldScale,dt=.05,x=0,y=0):
    scale=params[10] if oldUp>=0 else params[9]
    if oldUp>0 and params[13]>0 and height>=params[13]:scale=previousScale+(1-previousScale)*params[14]
    up=currentUp-gravity*(ascendingWorldScale if oldUp>=0 else fallingWorldScale)*dt*scale
    correction=max(-params[3],min(params[3],up))-up
    up+=max(-params[7]*dt,min(params[7]*dt,correction))
    return dict(x=x,y=y,up=up,gravity_scale=scale)

def main():
    p=argparse.ArgumentParser();p.add_argument('--out',type=Path,required=True);p.add_argument('--java-check',action='store_true');a=p.parse_args()
    store=ArtifactStore();store.depend_on([a.out.parent,IMAGE])
    vm=Kernel();rows=[];comparisons=[];worst=None;maximum=0;verticalWorst=None;verticalMaximum=0;fixtures=[]
    angle=struct.unpack_from('<f',vm.n.image,0x21DE1F0)[0]
    for style in ('burst','strafe','balanced'):
        params=parameters(style,angle)
        for v,keys in [([0,0,2],[1,0]),([3,0,2],[0,0]),([3,1,-2],[0,1]),([3,-1,-2],[-1,0]),([0,0,0],[0,-1])]:
            actual=vm.horizontal(params,v,keys);rows.append(dict(style=style,parameters=params,velocity=v,keys=keys,actual=actual))
        rng=random.Random(41923)
        for index in range(96):
            v=[rng.uniform(-15,15),rng.uniform(-15,15),rng.uniform(-8,8)]
            keys=[rng.choice([-1,0,1]),rng.choice([-1,0,1])]
            v=[f32(x) for x in v];dt=f32(rng.choice([1/20,1/30,1/60]))
            heading=f32(rng.uniform(-math.pi,math.pi));carry=[f32(rng.uniform(-2,2)),f32(rng.uniform(-2,2)),0]
            actual=vm.horizontal(params,v,keys,dt,heading=heading,carry=carry);expected=planar(params,v,keys,dt,heading,carry)
            error=max(abs(a-b) for a,b in zip(actual,expected))
            if error>=maximum:maximum=error;worst=dict(style=style,index=index,velocity=v,keys=keys,dt=dt,heading=heading,carry=carry,actual=actual,expected=expected,error=error)
        comparisons.append(dict(style=style,cases=96))
        for index in range(96):
            args=[f32(rng.uniform(-12,12)),f32(rng.uniform(-12,12)),f32(rng.uniform(-2,15)),f32(rng.uniform(0,1)),
                  f32(rng.uniform(9,30)),f32(rng.uniform(.8,1.2)),f32(rng.uniform(.8,1.2)),f32(rng.choice([1/20,1/30,1/60])),
                  f32(rng.uniform(-15,15)),f32(rng.uniform(-15,15))]
            actual=vm.vertical(params,*args);expected=vertical(params,*args)
            error=max(abs(actual[k]-expected[k]) for k in actual)
            if error>=verticalMaximum:verticalMaximum=error;verticalWorst=dict(style=style,index=index,inputs=args,actual=actual,expected=expected,error=error)
        for index in range(128):
            v=[f32(rng.uniform(-15,15)),f32(rng.uniform(-15,15)),f32(rng.uniform(-12,12))]
            keys=[rng.choice([-1,0,1]),rng.choice([-1,0,1])];heading=f32(rng.uniform(-math.pi,math.pi))
            carry=[f32(rng.uniform(-2,2)),f32(rng.uniform(-2,2)),0];dt=f32(rng.choice([1/20,1/30,1/60]))
            height=f32(rng.uniform(-2,15));previous=f32(rng.uniform(0,1));gravity=f32(rng.uniform(9,30))
            ascending=f32(rng.uniform(.8,1.2));falling=f32(rng.uniform(.8,1.2));first=index%4==0
            catch=first and vm.catches(params,v[2])
            actual=vm.horizontal(params,v,keys,dt,catch=catch,heading=heading,carry=carry)
            if catch:expected=actual;scale=previous
            else:
                actualVertical=vm.vertical(params,v[2],actual[2],height,previous,gravity,ascending,falling,dt,actual[0],actual[1])
                expected=[actualVertical['x'],actualVertical['y'],actualVertical['up']];scale=actualVertical['gravity_scale']
            fixtures.append(dict(inventory={'burst':3686638442,'strafe':3686638443,'balanced':3686638441}[style],
                velocity=v,keys=keys,heading=heading,carry=carry,dt=dt,height=height,previous_scale=previous,gravity=gravity,
                ascending_world_scale=ascending,falling_world_scale=falling,first=first,catch=catch,expected=expected,expected_scale=scale))
    a.out.write_text(json.dumps(dict(native_image_sha256=vm.n.sha256,source_parameters='selected35A5 plus base3598',
        initializers=vm.initializers,cases=rows,host_game_or_DLL_execution=False,MC_started=False,
        world_gravity_reader_executed=False,world_height_and_gravity_inputs='explicit finite input; original world configuration values are not claimed',
        CRT_trig_boundary='float acos/cos/sin; original argument and outputs',semantic_planar_comparisons=comparisons,
        maximum_error=maximum,worst=worst,vertical_cases=288,vertical_maximum_error=verticalMaximum,vertical_worst=verticalWorst),indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(cases=len(rows),comparisons=comparisons,maximum_error=maximum,vertical_cases=288,vertical_maximum_error=verticalMaximum,vertical_worst=verticalWorst),indent=2))
    if a.java_check:
        fixture=a.out.parent/'kernel-java-inputs.json';fixture.write_text(json.dumps(dict(cases=fixtures),indent=2),encoding='utf8')
        old=Path('E:/destiny2mod-workspace/research/runs/solar-super-feedback-20261025/continuation-20261026e/integration/R42-addon-preflight/compile.args')
        args=[json.loads(line) for line in old.read_text('utf8').splitlines()];classpath=args[args.index('-classpath')+1]
        out=a.out.parent/'finite-classes';out.mkdir(exist_ok=True)
        source=ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeWarlockGlidePhysics.java'
        runner=ROOT/'tools/destiny_skill_assets/latest/WarlockGlidePhysicsCheck.java';jdk=Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin')
        result=subprocess.run([str(jdk/'javac.exe'),'-proc:none','--release','21','-encoding','UTF-8','-classpath',classpath,'-d',str(out),str(source),str(runner)],capture_output=True,text=True,encoding='utf8')
        (a.out.parent/'finite-javac.log').write_text(result.stdout+result.stderr,encoding='utf8')
        if result.returncode:raise RuntimeError(result.stderr)
        result=subprocess.run([str(jdk/'java.exe'),'-cp',str(out)+';'+classpath,'WarlockGlidePhysicsCheck',str(fixture)],capture_output=True,text=True,encoding='utf8')
        (a.out.parent/'finite-java.log').write_text(result.stdout+result.stderr,encoding='utf8')
        if result.returncode:raise RuntimeError(result.stderr)
        receipt=json.loads(result.stdout);receipt['production_sha256']=hashlib.sha256(source.read_bytes()).hexdigest()
        (a.out.parent/'finite-java-result.json').write_text(json.dumps(receipt,indent=2),encoding='utf8');print(result.stdout)

if __name__=='__main__':main()
