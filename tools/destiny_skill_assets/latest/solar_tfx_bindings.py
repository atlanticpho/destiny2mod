"""Explicit native material TFX parameter binding; no implicit runtime providers.

The private 0x57 extension only preserves Charm's known one-byte/pop-one shape.
Its resource role remains opaque and prevents publication admission. TFX 0x1f
is deliberately not borrowed from the unrelated particle expression VM.
"""
from pathlib import Path
import inspect
import math
import struct
import sys

ROOT=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(ROOT/'tools/weapon_pipeline'))
import reticle_material as base

EXTERNS={1:'Frame',2:'View',3:'Deferred',8:'RigidModel',26:'Generic',27:'Particle'}


def decode(stage):
    marker="            elif op in (86,88):"
    source=inspect.getsource(base.decode)
    if source.count(marker)!=1:raise ValueError('Shared TFX decoder changed; extension needs review')
    source=source.replace(marker,"            elif op == 87:\n                target = take(1)[0]\n                result['bindings'].append(dict(kind='opaque_0x57', encoded_target=target, expression=pop(), purpose_confirmed=False))\n"+marker)
    namespace=dict(vars(base));namespace['EXTERNS']={**base.EXTERNS,**EXTERNS}
    exec(compile(source,__file__+'::private_decode','exec'),namespace)
    result=namespace['decode'](dict(stage,tfx_bytecode=stage.get('bytecode',stage.get('tfx_bytecode',[]))))
    result['opaque_binding_present']=any(b['kind']=='opaque_0x57' for b in result['bindings'])
    result['binding_semantics_complete']=result['status']=='decoded' and not result['opaque_binding_present']
    return result


def input_key(node):
    return node['key'] if node['kind']=='object_channel' else (node['kind']+':'+node['key'] if 'key'in node else f"{node['extern']}:{node['index']}:{node['kind']}")


def f32(v):return struct.unpack('<f',struct.pack('<f',float(v)))[0]


def rows4(value):
    if len(value)==16 and not isinstance(value[0],list):value=[value[i:i+4] for i in range(0,16,4)]
    if len(value)!=4 or any(len(row)!=4 for row in value):raise ValueError('Matrix provider must supply exactly four native float4 rows')
    return [[f32(v) for v in row] for row in value]


def bind_stage(stage,program,inputs,shader_rows=None,require_resources=True):
    """Return upload-ready float4 rows. Missing dynamic providers always fail.

    Native static rows are source data, including original zeros. They are not
    used as substitutes for rows written by TFX. Matrices preserve native row
    order; OpenGL matrix transpose conventions do not apply to vec4 arrays.
    """
    if program['status']!='decoded':raise ValueError(program.get('reason','TFX unsupported'))
    if require_resources and program['opaque_binding_present']:raise ValueError('Opaque native resource binding 0x57')
    values=[[f32(v) for v in row] for row in stage.get('cbuffer',[])]
    slot=stage['buffer_slot'];target='cb'+str(slot)
    count=len(values) if shader_rows is None else shader_rows
    if slot<0:
        if program['outputs']:raise ValueError('TFX outputs with negative material cbuffer slot')
        return dict(buffer_slot=slot,rows=[],flat=[],bindings=program['bindings'])
    if len(values)<count:raise ValueError(f'Static native {target} has {len(values)} rows; shader requires {count}')
    for key,output in program['outputs'].items():
        index=int(key);expr=output['expression']
        if output['type']=='mat4':
            if expr['op']!='input' or expr['kind']!='mat4':raise ValueError('Unsupported matrix expression')
            k=input_key(expr)
            if k not in inputs:raise ValueError('Missing runtime input '+k)
            written=rows4(inputs[k])
        else:
            written=[[f32(v) for v in base.evaluate(base.prune_vector_lanes(expr),inputs)]]
        if index+len(written)>len(values):raise ValueError('TFX output outside source static rows')
        values[index:index+len(written)]=written
    if not all(math.isfinite(v) for row in values[:count] for v in row):raise ValueError('Non-finite material parameter output')
    # Resource providers are separate from float4 CB data and cannot be zeroed.
    bindings=[]
    for binding in program['bindings']:
        expr=binding['expression'];row=dict(binding)
        if expr['op']=='input':
            k=input_key(expr)
            if require_resources and k not in inputs:raise ValueError('Missing resource provider '+k)
            row['provider_key']=k
            if k in inputs:row['value']=inputs[k]
        bindings.append(row)
    return dict(buffer_slot=slot,rows=values[:count],flat=[v for row in values[:count] for v in row],bindings=bindings)


def expression_glsl(node,names):
    op=node['op']
    if op=='input':return names[input_key(node)]
    if op=='constant':return 'vec4('+','.join(repr(f32(v)) for v in node['value'])+')'
    if op=='swizzle':return '('+expression_glsl(node['arg'],names)+').'+''.join('xyzw'[i] for i in node['components'])
    if op=='negate':return '(-'+expression_glsl(node['arg'],names)+')'
    if op=='merge':
        a,b=[expression_glsl(v,names) for v in node['args']];n=node['count']
        return 'vec4(('+a+').'+('xyzw'[:n])+',('+b+').'+('xyzw'[:4-n])+')'
    args=[expression_glsl(v,names) for v in node.get('args',[])]
    if op in ('add','subtract','multiply','divide'):return '('+args[0]+dict(add='+',subtract='-',multiply='*',divide='/')[op]+args[1]+')'
    if op in ('min','max'):return op+'('+','.join(args)+')'
    raise ValueError('Unsupported GLSL TFX expression '+op)


def glsl_stage(stage,program,prefix):
    if program['status']!='decoded':raise ValueError(program.get('reason','TFX unsupported'))
    native_inputs=[i for i in program['inputs'] if i['kind']!='texture']
    names={input_key(i):'TfxInput'+str(n) for n,i in enumerate(native_inputs)}
    args=[('vec4 '+names[input_key(i)]+'[4]') if i['kind']=='mat4' else 'vec4 '+names[input_key(i)] for i in native_inputs]
    rows=len(stage.get('cbuffer',[]));lines=[]
    for index,row in enumerate(stage.get('cbuffer',[])):lines.append('values['+str(index)+']=vec4('+','.join(repr(f32(v)) for v in row)+');')
    for key,out in program['outputs'].items():
        if out['type']=='mat4':
            expr=out['expression']
            if expr['op']!='input' or expr['kind']!='mat4':raise ValueError('Unsupported matrix expression')
            lines.extend('values['+str(int(key)+i)+']='+names[input_key(expr)]+'['+str(i)+'];' for i in range(4))
        else:lines.append('values['+key+']='+expression_glsl(base.prune_vector_lanes(out['expression']),names)+';')
    if rows==0:return '// Native stage has no material constant buffer.\n'
    args.append('out vec4 values['+str(rows)+']')
    return '// Explicit source TFX inputs only; no provider defaults.\nvoid '+prefix+'BuildMaterial('+','.join(args)+'){\n'+'\n'.join(lines)+'\n}\n'
