"""Source animation parameter interpolation, with native float32 state.

The SK2999 dispatcher and all seven kernels are recovered independently. Latest
serialized descriptors insert sixteen zero extension bytes after the old header;
this adapter is checked against the pinned old executable, not latest code.
"""
import math
import struct

EPSILON = struct.unpack('<f',struct.pack('<f',1e-4))[0]
FLOAT_MAX = struct.unpack('<f',bytes.fromhex('ffff7f7f'))[0]


def f32(x):
    return struct.unpack('<f',struct.pack('<f',x))[0]


def decode_interpolator(data, offset, schema):
    profiles={f'{0x808095BB-i:08X}':i for i in range(1,8)}
    if schema not in profiles:return None
    mode=profiles[schema]
    size={1:28,2:32,3:32,4:36,5:32,6:32,7:40}[mode]
    if offset<0 or offset+size>len(data):raise ValueError('Truncated animation interpolator')
    if struct.unpack_from('<I',data,offset)[0]!=mode or any(data[offset+4:offset+24]):
        raise ValueError('Unsupported interpolation header extension')
    spec=dict(mode=mode,bytes_hex=data[offset:offset+size].hex(),
              compatibility_backend='SK2999 599020; latest base extension removed',
              latest_executable_parity_verified=False)
    count=2 if mode in (2,4,5,7) else 1
    at=offset+24
    if mode in (3,4):
        reset=struct.unpack_from('<I',data,at)[0]
        if reset not in (0,1):raise ValueError('Unsupported interpolation velocity-reset flag')
        spec['reset_opposing_velocity']=bool(reset);at+=4
    values=list(struct.unpack_from('<'+'f'*count,data,at))
    if any(not math.isfinite(v) or v<0 for v in values):raise ValueError('Unsupported interpolation parameter domain')
    if mode<=2:spec.update(algorithm='bounded_linear',rates=values)
    elif mode<=4:spec.update(algorithm='bounded_acceleration',accelerations=values)
    elif mode==5:spec.update(algorithm='damped_spring',damping_ratio=values[0],frequency=values[1])
    else:
        half_lives=list(struct.unpack_from('<'+'f'*count,data,at+count*4))
        for a,h in zip(values,half_lives):
            if a<=0 or not math.isfinite(h) or h<0:raise ValueError('Unsupported exponential response domain')
            cooked=0. if a>=1 else f32(f32(-f32(math.log(2))/f32(math.log(f32(1-a))))/30)
            if abs(cooked-h)>2e-6*max(abs(h),1e-6):
                raise ValueError('Stored half-life disagrees with serialized response coefficient')
        spec.update(algorithm='exponential_half_life',response_coefficients=values,
                    half_lives=half_lives,cached_coefficient_relation_verified=True)
    return spec


def exponential(data, offset, schema):
    """Compatibility entry point for the existing exponential-only decoder."""
    if schema not in ('808095B5','808095B4'):return None
    return decode_interpolator(data,offset,schema)


def _clamp(x,lo,hi):return min(max(x,lo),hi)


def _spring(damping,frequency,dt,before,target,velocity):
    # 34C690 builds analytical coefficients; 352640 advances displacement/velocity.
    z=f32(max(0.,damping));omega=f32(f32(frequency)*f32(2*math.pi))
    low=f32(.9999);high=f32(1.0001)
    delta=f32(before-target)
    if z<low:
        damp=f32(z*omega);w=f32(f32(math.sqrt(f32(1-f32(z*z))))*omega)
        if abs(w)<=EPSILON:return before,velocity
        phase=f32(w*dt);cos=f32(math.cos(phase));sin=f32(math.sin(phase))
        decay=f32(math.exp(f32(-f32(damp*dt))))
        c=f32(f32(f32(damp*delta)+velocity)/w)
        x=f32(f32(f32(c*sin)+f32(delta*cos))*decay)
        v=f32(-f32(f32(f32(f32(c*damp)+f32(w*delta))*sin)+f32(f32(f32(damp*delta)-f32(c*w))*cos)))
        return f32(target+x),f32(v*decay)
    if z>high:
        root=f32(f32(math.sqrt(f32(f32(z*z)-1)))*omega)
        negative=f32(-f32(z*omega));r1=f32(negative-root);r2=f32(root+negative)
        divisor=f32(r1-r2)
        if abs(divisor)<=EPSILON:return before,velocity
        e1=f32(math.exp(f32(r1*dt)));e2=f32(math.exp(f32(r2*dt)))
        c1=f32(f32(velocity-f32(r2*delta))/divisor);c2=f32(delta-c1)
        x=f32(f32(c2*e2)+f32(c1*e1))
        v=f32(f32(f32(c2*r2)*e2)+f32(f32(c1*r1)*e1))
        return f32(target+x),v
    decay=f32(math.exp(f32(-f32(omega*dt))))
    c=f32(f32(omega*delta)+velocity)
    x=f32(f32(f32(c*dt)+delta)*decay)
    v=f32(f32(f32(f32(1-f32(dt*omega))*c)-f32(omega*delta))*decay)
    return f32(target+x),v


def step_state(spec, previous, target, dt, velocity=None):
    """Return {value, velocity, active}; retain velocity between calls for modes 3..5.

    Completion is a float4-wide predicate as in native 599020. A completed
    vector snaps to the target. Inputs and state are never mutated.
    """
    if len(previous)!=4 or len(target)!=4:raise ValueError('Interpolation requires float4 values')
    if not math.isfinite(dt) or dt<0:raise ValueError('Invalid interpolation delta time')
    dt=f32(dt);before=[f32(x) for x in previous];goal=[f32(x) for x in target]
    speeds=[0.]*4 if velocity is None else [f32(x) for x in velocity]
    if len(speeds)!=4:raise ValueError('Interpolation requires float4 velocity')
    if not all(math.isfinite(x) for x in before+goal+speeds):raise ValueError('Nonfinite interpolation input')
    mode=spec['mode'];result=[];next_speed=list(speeds);finished=[]
    if mode in (1,2):
        rates=spec['rates']
        if len(rates)!=mode:raise ValueError('Invalid linear interpolation rates')
        for b,g in zip(before,goal):
            rate=f32(rates[0] if mode==1 or g>b else rates[1]);limit=f32(rate*dt)
            result.append(f32(b+_clamp(f32(g-b),-limit,limit)))
        active=any(abs(f32(g-x))>EPSILON for g,x in zip(goal,result))
    elif mode in (3,4):
        accels=spec['accelerations']
        if len(accels)!=mode-2:raise ValueError('Invalid acceleration interpolation parameters')
        selected=[f32(accels[0] if mode==3 or g>b else accels[1]) for b,g in zip(before,goal)]
        if mode==4 and all(abs(a)<=EPSILON for a in selected):
            return dict(value=goal,velocity=[0.]*4,active=False)
        for i,(b,g,v,a) in enumerate(zip(before,goal,speeds,selected)):
            delta=f32(g-b)
            if f32(v*delta)<0:
                if spec['reset_opposing_velocity']:v=0.
                elif mode==4:a=f32(max(accels))
            if dt<=EPSILON:
                result.append(b);next_speed[i]=v;finished.append(False);continue
            desired=f32(math.sqrt(f32(f32(2*a)*abs(delta))))
            if delta<0:desired=-desired
            wanted=f32(f32(desired-v)*f32(1/dt))
            acceleration=_clamp(wanted,-a,a)
            v1=_clamp(f32(v+f32(acceleration*dt)),-FLOAT_MAX,FLOAT_MAX)
            p1=_clamp(f32(b+f32(f32(v1+f32(f32(.5*acceleration)*dt))*dt)),-FLOAT_MAX,FLOAT_MAX)
            done=abs(wanted)<=f32(2*a) and f32(f32(g-p1)*delta)<=EPSILON
            result.append(g if done else p1);next_speed[i]=0. if done else v1;finished.append(done)
        active=not all(finished)
    elif mode==5:
        for i,(b,g,v) in enumerate(zip(before,goal,speeds)):
            x,v1=_spring(spec['damping_ratio'],spec['frequency'],dt,b,g,v)
            result.append(x);next_speed[i]=v1
        active=any(abs(f32(g-x))>EPSILON for g,x in zip(goal,result)) or any(abs(v)>EPSILON for v in next_speed)
    elif mode in (6,7):
        halves=spec['half_lives']
        if len(halves)!=mode-5:raise ValueError('Invalid exponential half-lives')
        for b,g in zip(before,goal):
            h=halves[0] if mode==6 or g>b else halves[1]
            alpha=1. if h<=0 else f32(1-f32(math.exp(f32(f32(dt*f32(-math.log(2)))/h))))
            result.append(f32(b+f32(alpha*f32(g-b))))
        active=any(abs(f32(g-x))>EPSILON for g,x in zip(goal,result))
    else:raise ValueError('Unsupported interpolation execution mode')
    return dict(value=result if active else goal,velocity=next_speed,active=active)


def step(spec, previous, target, dt):
    """Value-only compatibility API. Use step_state for stateful modes 3..5."""
    return step_state(spec,previous,target,dt)['value']
