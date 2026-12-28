"""Static ABI audit of every installed CUI/reticle AST and its actual Java consumer.

This does not launch Minecraft, build a jar, or count as visual acceptance.
Run before a combined client candidate is frozen; write the receipt externally.
"""
import argparse, collections, hashlib, json, re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT/'src/main/java/com/atlanticpho/destiny2mod/client'


def inspect(resources):
    program_path=JAVA/'resource/pojo/display/gun/ReticleProgram.java'
    material_path=JAVA/'resource/pojo/display/gun/ReticleMaterial.java'
    time_path=JAVA/'render/NativeMaterialTime.java'
    source=program_path.read_text(encoding='utf-8')
    arity_block=source.split('int arity = switch (op) {',1)[1].split('default ->',1)[0]
    arities={op:int(count) for names,count in re.findall(r'case\s+(.*?)\s*->\s*(\d+)\s*;',arity_block,re.S)
             for op in re.findall(r'"([^"]+)"',names)}
    inputs=set(re.findall(r'"([0-9A-F]{8})"',source.split('INPUTS = Set.of(',1)[1].split(');',1)[0]))
    material_source=material_path.read_text(encoding='utf-8')
    material_ops=set(re.findall(r'op\.equals\("([^"]+)"\)',material_source))
    for group in re.findall(r'Set\.of\((.*?)\)\.contains\(op\)',material_source):
        material_ops.update(re.findall(r'"([^"]+)"',group))
    time_source=time_path.read_text(encoding='utf-8').split('public void validate(int depth,',1)[1].split('public float[] evaluate',1)[0]
    time_ops=set()
    for group in re.findall(r'case\s+(.*?)\s*->',time_source,re.S):time_ops.update(re.findall(r'"([^"]+)"',group))
    errors=[];counts=collections.Counter();ops=collections.defaultdict(collections.Counter);used_inputs=collections.defaultdict(collections.Counter)

    def fail(path,where,reason):errors.append(dict(file=str(path),where=where,reason=reason))
    def walk_ast(node,path,consumer,where,depth=0,arrow=False):
        if not isinstance(node,dict) or depth>64:
            fail(path,where,'invalid AST/depth');return
        op=node.get('op');ops[consumer][op]+=1
        allowed=arities if consumer=='ReticleProgram' else material_ops if consumer=='ReticleMaterial' else time_ops
        if op not in allowed:fail(path,where,'unsupported '+str(op));return
        if consumer=='ReticleProgram':
            count=arities[op]
            args=node.get('args',[])
            if not isinstance(args,list) or len(args)!=count:fail(path,where,'arity '+str(op));return
            if op=='input':
                key=node.get('hash');used_inputs[consumer][str(key)]+=1
                if key not in inputs:fail(path,where,'unbound input '+str(key))
            if op in ('lerp_const','spline4_const'):
                rows=2 if op=='lerp_const' else 5
                if len(node.get('constants',[]))!=rows:fail(path,where,'curve row count')
        else:
            args=node.get('args',[])
            if 'arg' in node:args=[node['arg']]+args
            if op=='input':
                key=node.get('key');used_inputs[consumer][str(key)]+=1
                if consumer=='ReticleMaterial' and (node.get('kind')!='object_channel' or key not in ({'79FD498A','97394C37'} if arrow else {'79FD498A'})):
                    fail(path,where,'unbound material input '+str(key))
        for i,arg in enumerate(args):walk_ast(arg,path,consumer,where+f'.arg{i}',depth+1,arrow)

    def walk(node,path,where='root'):
        if isinstance(node,dict):
            if node.get('adapter')=='mc_three_state_v1':
                counts['ReticleProgram']+=1
                for i,row in enumerate(node.get('expressions',[])):
                    walk_ast(row.get('expression'),path,'ReticleProgram',where+f'.expression{i}')
                return
            if str(node.get('program','')).startswith('d2_reticle_'):
                counts['ReticleMaterial']+=1
                walk_ast(node.get('control'),path,'ReticleMaterial',where+'.control',arrow=node.get('arrow_load_input',False))
                for key,ast in node.get('dynamic_parameters',{}).items():
                    counts['NativeMaterialTime']+=1
                    walk_ast(ast,path,'NativeMaterialTime',where+'.dynamic'+key)
                return
            for key,value in node.items():walk(value,path,where+'.'+key)
        elif isinstance(node,list):
            for i,value in enumerate(node):walk(value,path,where+f'[{i}]')

    paths=sorted(set(resources.glob('assets/*/display/**/*.json'))|set(resources.glob('assets/*/reticle_programs/**/*.json')))
    for path in paths:walk(json.loads(path.read_text(encoding='utf-8-sig')),path.relative_to(resources))
    return dict(kind='static_resource_consumer_abi_audit',client_launched=False,visual_acceptance=False,
        files=len(paths),programs=dict(counts),operations={c:dict(v) for c,v in ops.items()},
        inputs={c:dict(v) for c,v in used_inputs.items()},runtime_arities=arities,
        consumer_sources=[dict(path=str(p.relative_to(ROOT)),sha256=hashlib.sha256(p.read_bytes()).hexdigest()) for p in (program_path,material_path,time_path)],
        errors=errors,status='compatible' if not errors else 'incompatible')


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--resources',type=Path,default=ROOT/'src/main/resources')
    parser.add_argument('--output',type=Path,required=True)
    args=parser.parse_args();report=inspect(args.resources)
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(report['status'],report['programs'],'errors',len(report['errors']))
    raise SystemExit(bool(report['errors']))
