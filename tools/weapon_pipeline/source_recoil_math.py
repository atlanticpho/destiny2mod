"""Recovered SK2999 weapon-state math, not a bound MC recoil controller.

The input/output field owners and the current-build invocation path still need
binding. In particular these helpers must not be applied to player rotation
merely because the gun presentation also reads their output.
"""
import math
import struct


def f32(value):
    return struct.unpack('<f', struct.pack('<f', value))[0]


LOW = f32(.9999)
HIGH = f32(1.0001)
EPSILON = f32(.0001)


def spring_impulse(position,velocity,input_angle,input_magnitude,phase_delta,
                phase,recovery,planar_scale,roll_scale,phase_bounds,
                timer_value,timer_bounds,reset_phase_at_one,curve):
    """CB4F00, with caller inputs and unbound scalar limits explicit.

    `curve(name, value)` evaluates the five owned source programs. Input angle
    and position are radians. The direction program returns degrees; its output
    is converted once. This impulse changes velocity, never position directly.
    This is not the script that dispatches this native method. Do not assume
    that every trigger is a fired shot; the event owner remains unbound.
    """
    if len(position)!=3 or len(velocity)!=3:raise ValueError('Three spring axes required')
    numbers=[*position,*velocity,input_angle,input_magnitude,phase_delta,phase,
             recovery,planar_scale,roll_scale,*phase_bounds,timer_value,*timer_bounds]
    if not all(math.isfinite(x) for x in numbers):raise ValueError('Nonfinite spring impulse input')
    if len(phase_bounds)!=2 or len(timer_bounds)!=2 or phase_bounds[0]>phase_bounds[1] or timer_bounds[0]>timer_bounds[1]:
        raise ValueError('Invalid spring scalar bounds')
    if type(reset_phase_at_one) is not bool:raise ValueError('Explicit phase reset flag required')
    position=list(map(f32,position));velocity=list(map(f32,velocity))
    angle=f32(f32(input_angle)*f32(180/math.pi))
    direction=f32(f32(curve('direction',angle))*f32(math.pi/180))
    roll=f32(f32(curve('roll',angle))*f32(roll_scale))
    magnitude=f32(f32(input_magnitude)*f32(curve('magnitude',angle)))
    if abs(position[0])>EPSILON or abs(position[1])>EPSILON:
        turn=f32(2*math.pi)
        def wrap(x):
            x=f32(x)
            if x<0:
                x=f32(x+turn)
                if x<0:x=f32(x+f32(math.ceil(f32(x/-turn))*turn))
                return 0. if x>=turn else x
            if x>=turn:
                x=f32(x-turn)
                if x>=turn:x=f32(x-f32(math.floor(f32(x/turn))*turn))
                return max(0.,x)
            return x
        a=wrap(direction);b=wrap(f32(math.atan2(-position[1],-position[0])))
        distance=f32(a-b)
        if distance<0:distance=f32(distance+turn)
        if distance>turn:distance=f32(distance-turn)
        if f32(distance-f32(math.pi))>=0:distance=f32(turn-distance)
        opposition=f32(distance*f32(180/math.pi))
        magnitude=f32(magnitude*f32(curve('opposition',opposition)))
    recovery=f32(recovery)
    rate=10000000. if abs(recovery)<EPSILON else f32(1./recovery)
    evaluated_phase=f32(min(max(f32(f32(phase)+f32(rate*f32(phase_delta))),phase_bounds[0]),phase_bounds[1]))
    magnitude=f32(magnitude*f32(curve('phase',evaluated_phase)))
    phase=f32(min(max(0.,phase_bounds[0]),phase_bounds[1])) if reset_phase_at_one and evaluated_phase>=1 else evaluated_phase
    velocity[0]=f32(velocity[0]-f32(f32(f32(math.cos(direction))*magnitude)*f32(planar_scale)))
    velocity[1]=f32(velocity[1]-f32(f32(f32(math.sin(direction))*magnitude)*f32(planar_scale)))
    velocity[2]=f32(velocity[2]-f32(roll*magnitude))
    return dict(velocity=velocity,phase=phase,evaluated_phase=evaluated_phase,
                timer=f32(min(max(timer_value,timer_bounds[0]),timer_bounds[1])))


def scope_parameters(base, modifiers, native_zoom=None):
    """CB3750/CB36B0/CB3870; native_zoom is DE5CB0's result, not API zoom.

    The scope's three independent factors apply directly, even in hip fire.
    Only cap and the separate per-shot delta use the inverse zoom input.
    A missing camera owner differs from an existing owner returning zero.
    """
    if len(base)!=3 or len(modifiers)!=3:raise ValueError('Three scope parameters required')
    values=list(map(f32,base));factors=list(map(f32,modifiers))
    if not all(math.isfinite(v) and v>=0 for v in values+factors):raise ValueError('Invalid scope parameters')
    inverse=1.
    if native_zoom is not None:
        zoom=f32(native_zoom)
        if not math.isfinite(zoom):raise ValueError('Invalid native zoom')
        if abs(zoom)>=EPSILON:inverse=f32(1./zoom)
    cap,kick,recovery=[f32(v*f) for v,f in zip(values,factors)]
    return f32(cap*inverse),kick,recovery,inverse


def native_zoom_ratio(phase, endpoint_a, endpoint_b, base_angle, forward=True):
    """DE2B20 after DE2A60 curve remapping; inputs are native angle fields.

    This is a ratio of angles, not tan(FOV/2) and not an inventory zoom stat.
    The transition direction flag can invert phase before interpolation.
    """
    phase,a,b,base=map(f32,(phase,endpoint_a,endpoint_b,base_angle))
    if not all(math.isfinite(v) for v in (phase,a,b,base)):raise ValueError('Invalid zoom inputs')
    if not forward:phase=f32(1.-phase)
    angle=f32(a+f32(f32(b-a)*phase))
    return f32(base/angle) if abs(angle)>=EPSILON else 1.


def recoil_fraction_shot(base, provider_value, multiplier, lower, upper):
    """CAF544 -> DAAF20. Provider already consumed the previous fraction.

    Do not add the previous fraction again here; that is up to the source
    provider curve. The clamp bounds come from the scalar property's resource.
    """
    base,curve,multiplier,lower,upper=map(f32,(base,provider_value,multiplier,lower,upper))
    if not all(math.isfinite(v) for v in (base,curve,multiplier,lower,upper)) or lower>upper:
        raise ValueError('Invalid recoil fraction inputs')
    return min(upper,max(lower,f32(f32(base+curve)*multiplier)))


def recoil_fraction_decay(current, dt, recovery_time, lower, upper, suspended=False):
    """CCED10 -> CBC5B0 -> DABD90 -> DAAF20, excluding notifications."""
    current,dt,recovery_time,lower,upper=map(f32,(current,dt,recovery_time,lower,upper))
    if not all(math.isfinite(v) for v in (current,dt,recovery_time,lower,upper)) or dt<0 or lower>upper:
        raise ValueError('Invalid recoil decay inputs')
    if suspended or current<=0:return current
    rate=10000000. if abs(recovery_time)<EPSILON else f32(1./recovery_time)
    return min(upper,max(lower,f32(current-f32(dt*rate))))


def spring_step(position, velocity, target, damping, omega, dt):
    """34C690 coefficients + 351810 scalar update; omega is radians/second.

    Preserves the original near-critical branch band and zero-frequency no-op.
    This is the analytic solver recovered from instructions, not Euler motion.
    """
    damping = max(0., damping)
    x = position-target
    if damping < LOW:
        decay = damping*omega
        frequency = math.sqrt(1-damping*damping)*omega
        if abs(frequency) <= EPSILON:
            return position, velocity
        c, s, e = math.cos(frequency*dt), math.sin(frequency*dt), math.exp(-decay*dt)
        b = (decay*x+velocity)/frequency
        return target+e*(x*c+b*s), -e*((decay*x-b*frequency)*c+(b*decay+frequency*x)*s)
    if damping > HIGH:
        root = math.sqrt(damping*damping-1)*omega
        a, b = -damping*omega-root, -damping*omega+root
        if abs(a-b) <= EPSILON:
            return position, velocity
        u = (velocity-b*x)/(a-b)
        v = x-u
        ea, eb = math.exp(a*dt), math.exp(b*dt)
        return target+u*ea+v*eb, u*a*ea+v*b*eb
    b = omega*x+velocity
    e = math.exp(-omega*dt)
    return target+(x+b*dt)*e, ((1-omega*dt)*b-omega*x)*e


def weapon_spring_step(position, velocity, damping, frequency_hz, planar_cap_degrees, roll_cap_degrees, dt):
    """CCC610: three scalar springs, planar norm cap, independent roll cap.

    The original terminal check compares squared norms to 1e-4. Caps change
    position only; they do not zero or rescale the stored velocity.
    """
    if sum(v*v for v in velocity) <= EPSILON and sum(p*p for p in position) <= EPSILON:
        return [0., 0., 0.], [0., 0., 0.]
    pairs = [spring_step(p, v, 0., damping, frequency_hz*f32(2*math.pi), dt)
             for p, v in zip(position, velocity)]
    p, v = [x[0] for x in pairs], [x[1] for x in pairs]
    cap = planar_cap_degrees*f32(math.pi/180)
    length = math.hypot(p[0], p[1])
    if length > cap:
        scale = cap/length if length > EPSILON else 0.
        p[0] *= scale
        p[1] *= scale
    cap = roll_cap_degrees*f32(math.pi/180)
    length = abs(p[2])
    if length > cap:
        p[2] *= cap/length if length > EPSILON else 0.
    return p, v


def target_return_step(current, target, remaining, return_speed, dt, zero_tolerance):
    """CCED10 vector leg only; current/target are two angular components.

    Reaching a nonzero target schedules a new zero-target leg. A large dt does
    not spend its remainder on that new leg in the same call. Zero return speed
    schedules a zero-duration leg and does not immediately clear the position.
    Notification, separate timer, and external return-speed getter are omitted.
    """
    if len(current) != 2 or len(target) != 2:
        raise ValueError('Native target motion interpolates two angular lanes')
    if remaining <= 0.:
        return list(current), list(target), remaining
    weight = min(dt/remaining, 1.)
    candidate = [p+(t-p)*weight for p, t in zip(current, target)]
    if any(abs(a-b) > zero_tolerance for a, b in zip(candidate, current)):
        current = candidate
    remaining = max(remaining-dt, 0.)
    if remaining == 0. and any(abs(t) > zero_tolerance for t in target):
        remaining = math.sqrt(sum(p*p for p in current))/return_speed if return_speed > 0. else 0.
        target = [0., 0.]
    return list(current), list(target), remaining


def angular_shot_target(current, minimum, maximum, state_fraction, seed,
                        multiplier, angle_cap, outward_speed, shot_period):
    """CAF55F..CAF907, with upstream engine getters supplied explicitly.

    Four lanes are [base x, base y, radial x, radial y]. The same state
    fraction interpolates all four pairs; it is NOT an independent random
    sample for each axis. Its engine producer and latest field binding remain
    external. Units match the source getters (no implicit degrees conversion).
    Return the uncapped shot delta, capped target, outward duration and RNG.
    """
    if len(current)!=2 or len(minimum)!=4 or len(maximum)!=4:
        raise ValueError('Native angular shot requires two state/four parameter lanes')
    values=[f32(f32(b-a)*state_fraction+a) for a,b in zip(minimum,maximum)]
    seed=(int(seed)*0x19660d+0x3c6ef35f)&0xffffffff
    phase=f32(f32((seed>>16)*f32(1/65535))*f32(2*math.pi))
    delta=[f32(f32(values[0]+f32(f32(math.cos(phase))*values[2]))*multiplier),
           f32(f32(values[1]+f32(f32(math.sin(phase))*values[3]))*multiplier)]
    target=[f32(p+d) for p,d in zip(current,delta)]
    length=math.hypot(*target)
    if length>angle_cap:
        target=[v/length*angle_cap for v in target] if length else target
        length=angle_cap
    duration=length/outward_speed if outward_speed>0 else shot_period
    return delta,target,duration,seed
