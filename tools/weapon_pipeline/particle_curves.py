"""Latest particle VM expressions. Material TFX opcodes are not interchangeable.

Bank reads, random draws and named channels stay explicit. Callers must supply
engine inputs; an unread bank or channel is an error, never an implicit zero.
"""
import struct
import numpy as np
from inspect_clips import array
from source_motion import sha

FIELDS=((0,1,2,3),(0,1,2),(0,1),(2,3),(0,),(1,),(2,),(3,))


def decode(data):
    if len(data) < 0x158 or struct.unpack_from('<Q', data)[0] != len(data):
        raise ValueError('Invalid latest particle program')
    constants=[list(struct.unpack_from('<4f',data,p)) for p in array(data,0x68,16)]
    defaults=[list(struct.unpack_from('<4f',data,p)) for p in array(data,8,16)]
    code=bytes(data[p] for p in array(data,0x58,1))
    lengths=struct.unpack_from('<8H',data,0x78)
    if sum(lengths)!=len(code):raise ValueError('Particle stage lengths disagree')
    stages=[];pos=0
    for length in lengths:
        end=pos+length;stack=[];writes=[]
        def take(n):
            nonlocal pos
            if pos+n>end:raise ValueError('Operand crosses particle stage boundary')
            value=code[pos:pos+n];pos+=n;return value
        def pop():
            if not stack:raise ValueError('Particle stack underflow')
            return stack.pop()
        while pos<end:
            at=pos;op=take(1)[0]
            if op in (0x4c,0x4d):
                address=list(take(3))
                if address[2]>7:raise ValueError('Unknown particle lane shape')
                if op==0x4c:stack.append(dict(op='read',address=address))
                else:
                    expression=pop()
                    if stack:raise ValueError('Unexpected stack at particle store')
                    writes.append(dict(offset=at,target=address,expression=expression))
            elif op==0x42:stack.append(dict(op='constant',value=constants[take(1)[0]]))
            elif op==0x4b:stack.append(dict(op='random'))
            elif op==0x55:stack.append(dict(op='channel',key=take(4).hex().upper()))
            elif op==0x51:stack.append(dict(op='host_scalar',index=take(1)[0]))
            elif op==0x5e:stack.append(dict(op='read_transform',arg=pop()))
            elif op in (0x57,0x58):
                offset=pop();transform=pop()
                # 245298 dispatch D52D3C: 57 adds masked XYZ in the parent
                # frame (D51C64); 58 rotates the offset by the quaternion.
                stack.append(dict(op='offset_world_transform' if op==0x57 else 'offset_transform',
                                  args=[transform,offset]))
            elif op==0x4e:
                target=take(1)[0];expression=pop()
                if stack:raise ValueError('Unexpected stack at particle transform store')
                writes.append(dict(offset=at,target_transform=target,expression=expression))
            elif op==0x47:
                # Spline8ConstChain consumes fallback, then curve input. The
                # original 86657 handler 39 calls RVA 3B7750 and pops both.
                arg=take(1)[0];x=pop();fallback=pop()
                if arg+10>len(constants):raise ValueError('Curve constants outside program')
                stack.append(dict(op='spline8_chain',constants=constants[arg:arg+10],args=[fallback,x]))
            elif op in (0x29,0x43,0x45,0x46,0x48,0x49):
                arg=take(1)[0];x=pop()
                if op==0x29:stack.append(dict(op='swizzle',components=[(arg>>s)&3 for s in (6,4,2,0)],arg=x))
                else:
                    count={0x43:2,0x45:5,0x46:10,0x48:6,0x49:11}[op]
                    if arg+count>len(constants):raise ValueError('Curve constants outside program')
                    stack.append(dict(op={0x43:'lerp_const',0x45:'spline4',0x46:'spline8',0x48:'gradient4',0x49:'gradient8'}[op],constants=constants[arg:arg+count],arg=x))
            elif op in (0x2a,0x20,0x1d,0x28,0x2f,0x31,0x22,0x23,0x30):stack.append(dict(op={0x2a:'saturate',0x20:'negate',0x1d:'fraction',0x28:'splat_x',0x2f:'jitter',0x31:'indexed_random',0x22:'cos_rotations',0x23:'sincos_rotations',0x30:'wander'}[op],arg=pop()))
            elif op in (1,2,3,4,8,9,11,12,13,15,19,21):
                count=3 if op in (19,21) else 2
                args=[pop() for _ in range(count)][::-1]
                stack.append(dict(op={1:'add',2:'subtract',3:'multiply',4:'divide',8:'min',9:'max',11:'dot',12:'merge13',13:'merge22',15:'cubic',19:'lerp',21:'mad'}[op],args=args))
            else:raise ValueError(f'Unsupported particle opcode {op:02x} at {at:x}')
        if stack:raise ValueError('Unconsumed particle stack')
        stages.append(writes)
    return dict(schema=1,source_sha256=sha(data),constants=constants,defaults=defaults,stages=stages,
                birth_transform=data[0x40],render_transform=data[0x41],
                geometry_mode=data[0x154],emission_span_bound=struct.unpack_from('<f',data,0x124)[0],
                descriptors=[list(data[o:o+2]) for o in range(0x88,0xf8,2)])


class Machine:
    def __init__(self, program, channels, seed, host_scalars=None, transforms=None):
        self.program=program;self.channels=channels;self.seed=seed;self.banks={}
        # Indexed engine scalars are separate from hash-addressed channels.
        # Decoding an index does not establish which MC input should drive it.
        self.host_scalars={} if host_scalars is None else host_scalars
        # External transform slots are not numeric banks. Rows are position,
        # quaternion (xyzw); the source stores quaternion first in memory.
        # Never invent an identity frame when an engine input is missing.
        self.transforms={} if transforms is None else {k:np.asarray(v,dtype=np.float32).copy() for k,v in transforms.items()}
        for i,v in enumerate(program['defaults']):self.banks[6,i]=np.array(v,dtype=float)

    def evaluate(self, node):
        op=node['op']
        if op=='constant':return np.array(node['value'],dtype=float)
        if op=='read_transform':
            value=self.evaluate(node['arg'])
            if value.shape!=(4,) or not np.isfinite(value[0]):raise ValueError('Invalid particle transform index')
            index=int(value[0])
            if index not in self.transforms:raise ValueError('Missing particle transform '+str(index))
            result=self.transforms[index]
            if result.shape!=(2,4) or not np.all(np.isfinite(result)):raise ValueError('Invalid particle transform')
            return result.copy()
        if op=='offset_world_transform':
            transform,offset=[self.evaluate(x).astype(np.float32) for x in node['args']]
            if transform.shape!=(2,4) or offset.shape!=(4,):
                raise ValueError('Invalid particle world offset')
            masked=offset.copy();masked[3]=np.float32(0)
            return np.stack((np.float32(transform[0]+masked),transform[1]))
        if op=='offset_transform':
            transform,offset=[self.evaluate(x).astype(np.float32) for x in node['args']]
            if transform.shape!=(2,4) or offset.shape!=(4,):raise ValueError('Invalid particle local offset')
            q=transform[1];v=offset[:3]
            # 86657 handlers 49/4d/40, paired with latest 5e/58/4e by the
            # homologous source program stages. No quaternion normalization.
            rotated=np.float32(2)*(np.dot(q[:3],v)*q[:3]+(q[3]*q[3]-np.float32(.5))*v+q[3]*np.cross(q[:3],v))
            transform[0,:3]+=rotated
            return transform
        if op=='channel':
            if node['key'] not in self.channels:raise ValueError('Missing source channel '+node['key'])
            return np.full(4,self.channels[node['key']],dtype=float)
        if op=='host_scalar':
            if node['index'] not in self.host_scalars:raise ValueError('Missing particle host scalar '+str(node['index']))
            value=float(self.host_scalars[node['index']])
            if not np.isfinite(value):raise ValueError('Non-finite particle host scalar')
            return np.full(4,value,dtype=float)
        if op=='random':
            self.seed=(1664525*self.seed+1013904223)&0xffffffff
            return np.full(4,(self.seed>>16)*struct.unpack('<f',bytes.fromhex('80008037'))[0])
        if op=='read':
            bank,reg,field=node['address'];value=self.banks.get((bank,reg))
            if value is None:raise ValueError(f'Missing particle bank {bank}:{reg}')
            lanes=FIELDS[field]
            return np.full(4,value[lanes[0]]) if field>=4 else np.r_[value[list(lanes)],np.zeros(4-len(lanes))]
        if 'args' in node:
            a=[self.evaluate(x) for x in node['args']]
            if op=='spline8_chain':
                # Preserve the preceding chain value below the first knot;
                # unlike ordinary spline8 this includes a second stack input.
                # Original SSE helper selects all lanes from x[0]'s comparisons.
                fallback,x=a;c=np.asarray(node['constants'],dtype=np.float32)
                return self._spline8(c,x) if np.float32(x[0])>=c[8,0] else fallback.astype(np.float32).copy()
            if op=='cubic':return (a[1][0]*a[0]+a[1][1])*a[0]*a[0]+a[1][2]*a[0]+a[1][3]
            if op=='lerp':return a[1]+(a[0]-a[1])*a[2]
            if op=='mad':return a[0]*a[1]+a[2]
            if op=='merge13':return np.r_[a[0][0],a[1][:3]]
            if op=='merge22':return np.r_[a[0][:2],a[1][:2]]
            if op=='dot':
                v=np.float32(a[0])*np.float32(a[1])
                return np.full(4,(v[0]+v[2])+(v[1]+v[3]))
            return {'add':np.add,'subtract':np.subtract,'multiply':np.multiply,'divide':np.divide,'min':np.minimum,'max':np.maximum}[op](*a)
        value=self.evaluate(node['arg'])
        if op=='swizzle':return value[node['components']]
        if op=='saturate':return np.clip(value,0,1)
        if op=='negate':return -value
        if op=='fraction':return value-np.floor(value)
        if op=='splat_x':return np.full(4,value[0])
        if op in ('cos_rotations','sincos_rotations'):
            # Native SSE uses cycles, nearest-even rounding and polynomial
            # sine. SinCos shuffles x,x,y,y before adding quarter cycles.
            x=np.float32(value)
            x=x+np.float32(.25) if op=='cos_rotations' else x[[0,0,1,1]]+np.array([0,.25,0,.25],np.float32)
            x=x-np.rint(x);v=(np.abs(x)*np.float32(-16)+np.float32(8))*x
            return (np.abs(v)*np.float32(.225)+np.float32(.775))*v
        if op=='wander':
            x=np.float32(value[0])
            a=x*np.array([4.08,1.02,3/5.37,3/9.67],np.float32)+np.array([.92,.33,.26,.54],np.float32)
            b=x*np.array([1.83,3.09,.39,.87],np.float32)+np.array([.12,.37,.16,.79],np.float32)
            a-=np.rint(a);b-=np.rint(b)
            a=(np.abs(a)*np.float32(-16)+np.float32(8))*a
            b=(np.abs(b)*np.float32(-16)+np.float32(8))*b
            v=(b*np.array([.02,.02,.28,.28],np.float32))*a
            return np.full(4,(v[0]+v[2])+(v[1]+v[3])+np.float32(.5))
        if op=='jitter':
            x=np.float32(value[0])
            rotations=x*np.array([4.67,2.99,1.08,1.35],dtype=np.float32)+np.array([.52,.37,.16,.79],dtype=np.float32)
            a=rotations-np.rint(rotations)
            products=(np.abs(a)*np.float32(-16)+np.float32(8))*(a*np.float32(.25))
            v=(products[0]+products[2])+(products[1]+products[3])+np.float32(.5)
            return np.full(4,(np.float32(-2)*v+np.float32(3))*(v*v))
        if op=='indexed_random':
            # Deterministic time-indexed noise, distinct from the seeded birth RNG.
            x=np.floor(np.float32(value[0]))
            products=x*np.array([1/1.043501,1/.794471,1/.113777,1/.015101],dtype=np.float32)
            v=(products[0]+products[2])+(products[1]+products[3]);v=v-np.floor(v)
            v=v*v*np.float32(251)
            return np.full(4,v-np.floor(v))
        c=np.asarray(node['constants'])
        if op=='lerp_const':return c[0]+value*(c[1]-c[0])
        if op=='spline4':
            return self._spline_lanes(c[:4],c[4],value)
        if op=='spline8':
            # Original SSE helper (86657 RVA 3B7880): select lanes with XOR,
            # then XOR-reduce the selected float bits. Addition only happens
            # to agree for scalar inputs with monotonically ordered thresholds.
            return self._spline8(c,value)
        if op=='gradient4':
            # Original helper uses an epsilon test on interval length; a
            # collapsed interval is a step, including equality at its edge.
            x=value.astype(np.float32);c=c.astype(np.float32)
            offsets=x-c[5];span=np.r_[c[5,1:],np.float32(1)]-c[5]
            weights=np.clip(np.divide(offsets,span,out=(offsets>=0).astype(np.float32),where=np.abs(span)>np.float32(1e-4)),0,1)
            products=c[1:5]*weights
            sums=(products[:,0]+products[:,2])+(products[:,1]+products[:,3])
            return c[0]+sums
        if op=='gradient8':
            result=c[0].copy()
            for rows,thresholds in ((c[1:5],c[9]),(c[5:9],c[10])):
                span=np.r_[thresholds[1:],1.]-thresholds
                weights=np.clip(np.divide(value-thresholds,span,out=(value>=thresholds).astype(float),where=span!=0),0,1)
                result+=rows@weights
            return result
        raise ValueError('Unsupported particle expression '+op)

    @staticmethod
    def _spline_lanes(coefficients,thresholds,value):
        x=np.asarray(value,dtype=np.float32);c=np.asarray(coefficients,dtype=np.float32)
        passed=x>=np.asarray(thresholds,dtype=np.float32)
        selected=passed ^ np.r_[passed[1:],False]
        polynomial=(c[0]*x+c[1])*(x*x)+(c[2]*x+c[3])
        bits=np.where(selected,polynomial.view(np.uint32),np.uint32(0))
        return np.full(4,np.bitwise_xor.reduce(bits).view(np.float32),dtype=np.float32)

    @classmethod
    def _spline8(cls,constants,value):
        x=np.asarray(value,dtype=np.float32);c=np.asarray(constants,dtype=np.float32)
        return cls._spline_lanes(c[4:8],c[9],x) if x[0]>=c[9,0] else cls._spline_lanes(c[:4],c[8],x)

    def stage(self,index):
        for row in self.program['stages'][index]:
            v=self.evaluate(row['expression'])
            if not np.all(np.isfinite(v)):raise ValueError('Non-finite particle result')
            if 'target_transform' in row:
                if v.shape!=(2,4):raise ValueError('Invalid particle transform result')
                self.transforms[row['target_transform']]=v.copy()
                continue
            if v.shape!=(4,):raise ValueError('Invalid particle vector result')
            bank,reg,field=row['target']
            if field==0:self.banks[bank,reg]=v.copy()
            else:
                old=self.banks.setdefault((bank,reg),np.zeros(4))
                lanes=FIELDS[field];old[list(lanes)]=v[:len(lanes)]

    def scalar(self,descriptor):
        bank,index=self.program['descriptors'][descriptor//2]
        return self.evaluate(dict(op='read',address=[bank,index//4,4+index%4]))[0]
