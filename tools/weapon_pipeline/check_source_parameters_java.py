"""Source float4 fixtures validate independent Java interpolation/parameter runtime."""
import argparse
from pathlib import Path
import struct
import subprocess
import os
import json
from source_motion import read,write
from source_animation_parameters import decode
from source_parameter_interpolation import decode_interpolator,step_state
from source_parameter_runtime import ParameterRuntime,UnavailableInput


def fixtures(root):
    root=Path(root);old=read(root/'converted/source_animation_parameters.json')
    raw=(root/'source/player_layers/raw'/(old['tag']+'.bin')).read_bytes()
    program=decode(raw,old['tag'],old['owner']);interpolation=[]
    specs=[row['interpolation'] for row in program['parameters'].values() if row.get('interpolation')]
    for mode,values in [(3,[1,44.]),(4,[1,3.,6.]),(4,[0,0.,0.]),(5,[0.,1.]),(5,[1.,2.]),(5,[2.,2.])]:
        blob=bytearray(24+4*len(values));struct.pack_into('<I',blob,0,mode)
        for i,value in enumerate(values):struct.pack_into('<I' if mode in (3,4) and i==0 else '<f',blob,24+i*4,value)
        specs.append(decode_interpolator(blob,0,f'{0x808095BB-mode:08X}'))
    for spec in specs:
        for dt in (0.,1/144,1/60,1/30,.25):
            before=[0.,1.,-.5,.75];target=[1.,0.,.75,-.25];velocity=[.2,-.5,0.,.8]
            interpolation.append(dict(spec=spec,before=before,target=target,dt=dt,velocity=velocity,
                                      expected=step_state(spec,before,target,dt,velocity)))
        state=dict(value=[0.,1.,-.5,.75],velocity=[0.]*4)
        for frame in range(120):
            target=[1.,0.,.75,-.25] if frame<60 else [-.25,.75,0.,1.]
            result=step_state(spec,state['value'],target,1/60,state['velocity'])
            interpolation.append(dict(spec=spec,before=state['value'],target=target,dt=1/60,velocity=state['velocity'],expected=result));state=result
    scenarios=[];runtime=ParameterRuntime(program);frames=[]
    keys=['1:75','1:12','1:14','1:53','1:26','1:43','1:20','1:1']
    def readings(vm,reads):
        result=[]
        for key,action in reads:
            row=dict(key=key)
            if action is not None:row['action']=action
            try:
                value=vm.read(key,action);store=vm.state if vm.rows[key]['namespace']==1 else vm.actions[action]
                row.update(value=value,velocity=store[key]['velocity'])
            except UnavailableInput:row['unavailable']=True
            result.append(row)
        return result
    def counts(vm):
        return [dict(key=key,count=n,**({'action':action} if action is not None else {})) for (key,action),n in vm.evaluations.items()]
    for frame in range(180):
        properties={};engine={}
        for key,row in program['parameters'].items():
            value=[.05*(1+i)*(1 if frame//30%2 else 0) for i in range(4)]
            if key=='1:28':value=[float(30<=frame<100)]*4
            if row['status']=='property_input':properties[row['property_hash']]=value
            elif row['status']=='engine_input':engine[row['engine_kind_raw']]=value
        runtime.begin(1/60,properties=properties,engine=engine)
        frames.append(dict(dt=1/60,properties=properties,engine=engine,reads=readings(runtime,[(k,None) for k in keys]),evaluations=counts(runtime)))
    scenarios.append(dict(program=program,frames=frames))
    # Explicit scheduling semantics absent from scalar interpolation tests.
    def expr(key,deps,op):
        ns,i=map(int,key.split(':'));return dict(key=key,namespace=ns,index=i,status='expression',expression_status='decoded',dependencies=deps,
            expression=dict(op=op,args=[dict(op='input',hash=x) for x in deps]))
    synthetic={'1:0':dict(key='1:0',namespace=1,status='property_input',property_hash='aim'),
        '0:0':dict(key='0:0',namespace=0,status='action_input',input_hash='blend'),
        '1:1':expr('1:1',['1:0','1:0'],'add'),'0:1':expr('0:1',['1:1','0:0'],'multiply')}
    synthetic['1:1']['interpolation']=dict(mode=3,accelerations=[3.],reset_opposing_velocity=True,execution_recovered=True)
    p=dict(parameters=synthetic);vm=ParameterRuntime(p);frames=[]
    for frame in range(60):
        properties={'aim':[float(frame>2)]*4};actions={'fire':{'blend':[.25]*4},'ads':{'blend':[.8]*4}}
        if frame==30:vm.release_action('fire')
        vm.begin(1/60,properties=properties,actions=actions)
        record=dict(dt=1/60,properties=properties,actions=actions,reads=readings(vm,[('0:1','fire'),('0:1','ads'),('0:0','missing')]),evaluations=counts(vm))
        if frame==30:record['release_actions']=['fire']
        frames.append(record)
    scenarios.append(dict(program=p,frames=frames))
    boundary={'1:0':dict(key='1:0',namespace=1,status='property_input',property_hash='aim'),
              '1:1':expr('1:1',['1:0','1:0'],'add')}
    boundary['1:1']['interpolation']=dict(mode=1,rates=[1.],execution_recovered=True)
    boundary['1:1']['fallback']=dict(execution_recovered=False,initialization_common_to_vector_fallbacks=True,initial_value_raw=[.3]*4)
    p=dict(parameters=boundary);vm=ParameterRuntime(p);frames=[]
    for properties in ({},{'aim':[1.]*4},{},{'aim':[1.]*4}):
        vm.begin(.1,properties=properties)
        frames.append(dict(dt=.1,properties=properties,reads=readings(vm,[('1:1',None)]),evaluations=counts(vm)))
    scenarios.append(dict(program=p,frames=frames))
    # Every decoded source AST is evaluated with explicit vector leaves, so
    # uncommon math is covered without inventing its live engine input binding.
    expression_cases=0
    for row in program['parameters'].values():
        if row.get('expression_status')!='decoded':continue
        output='1:999999';p={'parameters':{}}
        for dependency in row['dependencies']:
            ns,index=map(int,dependency.split(':'))
            p['parameters'][dependency]=dict(key=dependency,namespace=ns,index=index,status='property_input',property_hash=dependency)
        p['parameters'][output]=dict(key=output,namespace=1,index=999999,status='expression',expression_status='decoded',
                                    dependencies=row['dependencies'],expression=row['expression'])
        vm=ParameterRuntime(p);frames=[]
        for scale in (.01,.125,.5,1.,2.):
            properties={d:[scale*(i+1) for i in range(4)] for d in row['dependencies']}
            vm.begin(1/60,properties=properties)
            try:expected=readings(vm,[(output,'expression_fixture')])
            except (ValueError,ZeroDivisionError):continue
            frames.append(dict(dt=1/60,properties=properties,reads=expected,evaluations=counts(vm)))
        if frames:scenarios.append(dict(program=p,frames=frames));expression_cases+=len(frames)
    return dict(interpolation=interpolation,runtime=scenarios,source_program_sha256=program['sha256'],expression_case_count=expression_cases)


def check(root,output,jdk,gson):
    output=Path(output);output.mkdir(parents=True,exist_ok=True);fixture=fixtures(root);write(output/'fixtures.json',fixture)
    repo=Path(__file__).resolve().parents[2];package=repo/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine'
    source=[package/'NativeParameterInterpolation.java',package/'NativeAnimationParameters.java',Path(__file__).with_name('NativeParameterParity.java')]
    classes=output/'classes';classes.mkdir(exist_ok=True)
    subprocess.run([str(Path(jdk)/'bin/javac.exe'),'-encoding','UTF-8','-cp',str(gson),'-d',str(classes),*[str(x) for x in source]],check=True)
    result=subprocess.run([str(Path(jdk)/'bin/java.exe'),'-cp',str(classes)+os.pathsep+str(gson),'NativeParameterParity',str(output/'fixtures.json')],capture_output=True,text=True,check=True)
    report=json.loads(result.stdout);report.update(source_program_sha256=fixture['source_program_sha256'],expression_case_count=fixture['expression_case_count'],full_gameplay_installed=False)
    write(output/'result.json',report);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--output',required=True);p.add_argument('--jdk',required=True);p.add_argument('--gson',required=True)
    a=p.parse_args();print(check(a.root,a.output,a.jdk,a.gson))
