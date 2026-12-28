"""Three original clip-layer clocks (104C9D0), with persistent sample time.

Clip length is supplied by the resolved clip, not taken from serialized speed.
Latest nonzero instance/reselection flags remain unsupported until their loader
mapping is recovered. Parameters are queried through the shared lazy evaluator.
"""
import math
import struct
from hud_graphics import f32
from source_parameter_runtime import UnavailableInput


def decode_time(data,at):
    if at<0 or at+80>len(data):raise ValueError('Clip layer node truncated')
    mode=data[at+60]
    if mode not in (1,2,3):raise ValueError('Unknown source clip clock')
    speed=struct.unpack_from('<f',data,at+48)[0]
    index,namespace=struct.unpack_from('<HH',data,at+54)
    if mode!=1 and (index==65535 or namespace not in (0,1)):
        raise ValueError('Parameterized clock missing its input')
    return dict(mode=mode,speed=speed,
        parameter=None if index==65535 else f'{namespace}:{index}',
        instance_flags_raw=list(data[at+52:at+54]),
        clock_executable=not any(data[at+52:at+54]),
        abi_mapping='latest speed+48, parameter+54, mode+60; zero flags only',
        native_function='0104C9D0')


def advance(spec,previous,duration,dt,*,new=False,parameter=None):
    if not all(math.isfinite(x) for x in (previous,duration,dt)) or duration<=0 or dt<0:
        raise ValueError('Invalid layer clock input')
    if not spec.get('clock_executable'):raise ValueError('Unrecovered layer clock flags')
    before=f32(previous);duration=f32(duration);dt=f32(dt);mode=spec['mode']
    if mode==2:
        if parameter is None:return 0. if new else before
        return f32(min(max(f32(parameter),0.),1.)*duration)
    if new:return 0.
    if mode==1:delta=f32(dt*f32(spec['speed']))
    elif mode==3:
        if parameter is None:return before
        limit=f32(duration*.5);delta=max(-limit,min(limit,f32(f32(parameter)*dt)))
        if abs(delta)<=f32(.0001):return before
    else:raise ValueError('Unknown source clip clock')
    result=f32(math.fmod(f32(before+delta),duration))
    return f32(duration+result) if result<0 else result


class LayerClock:
    def __init__(self):self.values={};self.updated=set()
    def begin(self):self.updated.clear()
    def release(self,identity):self.values.pop(identity,None)
    def sample(self,identity,spec,duration,dt,parameters,activity):
        if identity not in self.updated:
            value=None
            if spec['mode']!=1:
                try:value=parameters.read(spec['parameter'],activity)[0]
                except UnavailableInput:pass
            self.values[identity]=advance(spec,self.values.get(identity,0.),duration,dt,
                new=identity not in self.values,parameter=value)
            self.updated.add(identity)
        return self.values[identity]
