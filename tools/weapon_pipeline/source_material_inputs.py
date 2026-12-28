"""Shared closure of verified material outputs, without freezing live inputs."""
import copy
from reticle_material import evaluate,prune_vector_lanes

LIVE={'79FD498A','32CC5402','9F7F13A9','64590948','0F148B54'}

def compile_outputs(vm,cb,mapping=None):
    if vm['status']!='decoded':raise ValueError(vm.get('reason','Unresolved material TFX'))
    inputs={};neutral=[]
    for v in vm['inputs']:
        if v['kind']=='object_channel':
            inputs[v['key']]=[1. if v['key'] in ('9F7F13A9','64590948') else 0.]*4
            if v['key'] not in LIVE:neutral.append(v)
        elif v.get('kind')=='float' and v.get('extern')==1 and v.get('index') in (0,1,8):inputs[f"1:{v['index']}:float"]=0.
        elif v['kind']=='global_channel' and v['key']=='25':inputs['global_channel:25']=[0.]*4
        elif v['kind']=='texture_dimensions':inputs['texture_dimensions:'+v['key']]=[1,1,1,1]
        else:raise ValueError('Unbound material input '+str(v))
    def live(e):return e.get('op')=='input' and ((e.get('kind')=='object_channel' and e.get('key') in LIVE) or(e.get('kind')=='float'and e.get('extern')==1 and e.get('index')in(0,1)))
    def contains(e,kind):return (live(e)and(kind=='all'or(kind=='time')==(e.get('kind')=='float')))or any(contains(a,kind)for a in e.get('args',[]))or('arg'in e and contains(e['arg'],kind))
    def fold(e):
        if e['op']=='input':return copy.deepcopy(e)if live(e)else dict(op='constant',value=evaluate(e,inputs))
        out=copy.deepcopy(e)
        if 'args'in out:out['args']=[fold(a)for a in out['args']]
        if 'arg'in out:out['arg']=fold(out['arg'])
        return out if contains(out,'all')else dict(op='constant',value=evaluate(out,{}))
    mapping=mapping or {int(k):int(k) for k in vm['outputs']}
    programs={}
    for target,source in mapping.items():
        e=dict(op='constant',value=[1.]*4)if source is None else vm['outputs'].get(str(source),dict(expression=dict(op='constant',value=cb[source])))['expression']
        programs[str(target)]=prune_vector_lanes(e)
    curves={k:[]for k in programs}
    for step in range(1001):
        inputs['79FD498A']=[step/1000]*4
        for k,e in programs.items():curves[k].append(evaluate(e,inputs))
    return curves,{k:fold(e)for k,e in programs.items()if contains(e,'time')},{k:fold(e)for k,e in programs.items()if contains(e,'object')and not contains(e,'time')},neutral
