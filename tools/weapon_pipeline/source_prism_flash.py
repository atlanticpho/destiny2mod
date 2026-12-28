"""Conditional source radial flare. Native activation remains an external input.

GPU families, material rows and particle programs determine conversion, never
the weapon ID. MC supplies a wrapped game clock and an explicitly bound gain.
"""
import copy
import numpy as np
from particle_curves import Machine,FIELDS
from shared_textures import import_texture

PROGRAMS={
 ('89d0b0c500a51560ce0fea55424dda977f70395c281299f5b568b370d2e4677f','278a16716a8ef990cb1db6d2961a7888137e2945da1e1a6937e29667d804ad8a'):0,
 ('f13300097a813f223200f4af43c222c4b1454e2cdcda6e435176c83e66d9ff37','e66ecfa58beb1ba974ead2e35909e83c2606b47d504e03c03dc21cfbe71c0f2d'):1,
}
GAIN='9F03B41A'
VARIATIONS=(123,456,789,1357,2468,31415,27182,65535)

def parameters(mat,layout,shared):
    ps=mat['stages']['Pixel'];vs=mat['stages']['Vertex']
    targets=[9,10,11,14-layout,15-layout,16-layout,19-layout,20-layout]
    registers=[0,1,2,5-layout,6-layout,7-layout,10-layout,11-layout]
    expected=[91,0,88,33,91,1,88,34,91,2,88,35,91,3,88,36]
    for r,t in zip(registers,targets):expected += [75,26,r,82,t]
    expected += [93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,153]
    if ps['bytecode']!=expected or vs['bytecode']!=[75,26,6-layout,82,15-layout,74,27,77,82,155]:
        raise ValueError('Unsupported radial flare material routing')
    textures={t['slot']:t for t in ps['textures']}
    if any(textures[i]['dimension']!='D2' for i in (0,1,2)) or textures[0]['srgb'] or textures[2]['srgb']:
        raise ValueError('Unsupported radial flare textures')
    c=ps['cbuffer']
    return dict(prism=True,source_billboard=True,source_distance_fade=bool(layout),gain_channel=GAIN,
        gain_binding='external MC channel; native provider meaning unresolved; unbound=disabled',
        clock_adapter='MC unpaused seconds modulo 28800 for native host scalars 0 and 1',
        scene_light_adapter='neutral MC environment and unobstructed soft-depth input; hard world depth retained',
        atlas=import_texture(textures[2]['file'],shared),
        palette=import_texture(textures[1]['file'],shared),palette_srgb=textures[1]['srgb'],
        # Native PS cb100..103 and later constants are shared by both layouts.
        prism_constants={
            'PrismTintA':c[100], 'PrismSatA':c[101], 'PrismTintB':c[102], 'PrismSatB':c[103],
            'PrismShape':[c[110][0],c[115][0],c[126][0],c[129][0]],
            'PrismShape2':[c[130][0],c[134][0],c[140][0],0]},
        prism_registers=registers),textures[0]

def uniform_expressions(program,registers,seed=123):
    """Resolve stage-one writes into closed vector expressions, keeping time.

    Partial stores are explicit lane merges; unresolved bank reads fail export.
    Gain and ADS must not enter these material rows (they belong to particles).
    """
    banks={(6,i):dict(op='constant',value=v) for i,v in enumerate(program['defaults'])}
    for i in range(16):banks[5,i]=dict(op='constant',value=[0]*4)
    rng=Machine(program,{},seed)
    def resolve(n):
        if n['op']=='random':return dict(op='constant',value=rng.evaluate(n).tolist())
        if n['op']=='read':
            b,r,f=n['address'];v=copy.deepcopy(banks[b,r])
            return dict(op='select',arg=v,components=list(FIELDS[f]),splat=f>=4)
        n=copy.deepcopy(n)
        if 'arg' in n:n['arg']=resolve(n['arg'])
        if 'args' in n:n['args']=[resolve(a) for a in n['args']]
        return n
    for stage in (7,0,1):
        for row in program['stages'][stage]:
            if 'target' not in row:raise ValueError('Unexpected radial material transform')
            b,r,f=row['target'];v=resolve(row['expression'])
            banks[b,r]=v if f==0 else dict(op='splice',args=[banks.get((b,r),dict(op='constant',value=[0]*4)),v],components=list(FIELDS[f]))
    result=[banks[5,i] for i in registers]
    def check(n):
        if n['op'] in ('channel','read','random'):raise ValueError('Unbound radial material input '+n['op'])
        if 'arg' in n:check(n['arg'])
        for a in n.get('args',[]):check(a)
    for n in result:check(n)
    return result

def sample(program,aim,seed,gain=1):
    if (program['birth_transform'],program['render_transform'])!=(0,0):raise ValueError('Unsupported radial frames')
    m=Machine(program,{'D9C46BC4':aim,GAIN:gain},seed,{0:0,1:0})
    for bank in (2,5):
        for i in range(16):m.banks[bank,i]=np.zeros(4)
    m.banks[2,2][:3]=[1,0,0]
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported radial lifetime')
    rows=[]
    for age in np.linspace(0,.999,64):
        b,i=program['descriptors'][0];m.banks[b,i//4][i%4]=age;m.stage(4)
        p=m.banks[1,1];a=m.banks[1,3];v=m.banks[1,4]
        row=[life*age,a[3],v[2]*6.282+p[3],1,1,1,v[1],v[0],0,*m.banks[1,2],*p[:3],a[1],VARIATIONS.index(seed)]
        if not np.all(np.isfinite(row)) or not 0<=row[1]<5:raise ValueError('Invalid radial samples')
        rows.append([round(float(x),7) for x in row])
    return dict(lifetime=float(life),samples=rows)
