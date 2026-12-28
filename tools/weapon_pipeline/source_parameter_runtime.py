"""Lazy state/action float4 parameter execution recovered from 104E720.

Engine, exposed-property and action-curve values are supplied by their owners.
Missing inputs stay unavailable; there is no implicit zero or blend=1 binding.
State values are shared, action values belong to the action instance. A value is
committed once per update, so two layers cannot smooth the same input twice.
"""
import math
from hud_graphics import vector_evaluate, f32
from source_parameter_interpolation import step_state


class UnavailableInput(ValueError):
    pass


def vector(value):
    result=list(value) if isinstance(value,(tuple,list)) else [value]*4
    if len(result)!=4 or not all(math.isfinite(x) for x in result):
        raise ValueError('Parameter input must be a finite float4')
    return [f32(x) for x in result]


class ParameterRuntime:
    def __init__(self,program):
        self.rows=program['parameters'];self.state={};self.actions={};self.epoch=0
        self.dt=0.;self.properties={};self.engine={};self.action_inputs={}
        self.resolving=set();self.evaluations={}

    def begin(self,dt,*,properties=None,engine=None,actions=None):
        if not math.isfinite(dt) or dt<0:raise ValueError('Invalid parameter update dt')
        self.dt=f32(dt);self.epoch+=1
        self.properties=properties or {};self.engine=engine or {};self.action_inputs=actions or {}
        self.evaluations={}

    def release_action(self,action):
        self.actions.pop(action,None)

    def _storage(self,key,action):
        if self.rows[key]['namespace']==1:return self.state
        if action is None:raise UnavailableInput('No active action for '+key)
        return self.actions.setdefault(action,{})

    def _fallback(self,row,old):
        fallback=row.get('fallback')
        if (old is None and fallback and
                fallback.get('initialization_common_to_vector_fallbacks')):
            return vector(fallback['initial_value_raw'])
        if not fallback or not fallback.get('execution_recovered'):
            raise UnavailableInput('No recovered fallback for '+row['key'])
        mode=fallback['algorithm']
        if mode=='previous_or_default' and old is not None:return list(old['value'])
        if mode in ('previous_or_default','constant'):return vector(fallback['value_raw'])
        if mode=='zero':return [0.]*4
        raise ValueError('Unsupported fallback '+mode)

    def read(self,key,action=None):
        if key not in self.rows:raise ValueError('Unknown owned parameter '+key)
        row=self.rows[key];storage=self._storage(key,action);old=storage.get(key)
        if old and old['epoch']==self.epoch:return list(old['value'])
        identity=(key,None if row['namespace']==1 else action)
        if identity in self.resolving:raise ValueError('Cyclic live parameter dependency '+key)
        self.resolving.add(identity)
        try:
            spec=row.get('interpolation')
            if old is None and spec and row.get('fallback'):
                result=self._fallback(row,None);velocity=[0.]*4
            else:
                try:
                    if row['status']=='expression':
                        if row.get('expression_status')!='decoded':
                            raise UnavailableInput('Unsupported expression '+key)
                        inputs={dep:self.read(dep,action) for dep in row['dependencies']}
                        result=vector(vector_evaluate(row['expression'],inputs))
                    elif row['status']=='property_input':
                        result=vector(self.properties[row['property_hash']])
                    elif row['status']=='action_input':
                        result=vector(self.action_inputs[action][row['input_hash']])
                    elif row['status']=='engine_input':
                        result=vector(self.engine[row['engine_kind_raw']])
                    else:raise UnavailableInput('Unsupported parameter '+key)
                except (KeyError,UnavailableInput) as error:
                    try:result=self._fallback(row,old)
                    except UnavailableInput:raise UnavailableInput(key+' input unavailable') from error
                velocity=[0.]*4 if old is None else old['velocity']
                if old is not None and spec:
                    if not spec.get('execution_recovered'):
                        raise UnavailableInput('Unsupported interpolation '+key)
                    update=step_state(spec,old['value'],result,self.dt,velocity)
                    result=update['value'];velocity=update['velocity']
            storage[key]=dict(value=result,velocity=velocity,epoch=self.epoch)
            self.evaluations[identity]=self.evaluations.get(identity,0)+1
            return list(result)
        finally:self.resolving.remove(identity)
