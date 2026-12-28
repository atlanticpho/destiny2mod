"""Actual latest owned material graph: acquisition and launch reach original CBs.

This checks resource/math closure, not rendered appearance or native enum parity.
"""
import argparse
from pathlib import Path
from source_motion import read, write, sha
from reticle_material import evaluate

def check(root,output):
    root=Path(root);runtime=read(root/'converted/source_lens_runtime.json')
    graph=runtime['object_graph'];proof={p['material']:p for p in runtime['proof']}
    assert graph['adapter']['rocket_targeting']['native_scalar_enum_verified'] is False
    rows=[]
    for layer in runtime['layers']:
        changed=[];frames=[]
        for progress,fire in ((0,False),(.5,False),(1,False),(1,True)):
            values={key:[float(v)]*4 for key,v in {'32CC5402':1,'59E4FF8D':fire,
                '1067404C':progress,'7B8F8685':0,'79FD498A':1,'9F7F13A9':1,'64590948':1}.items()}
            values.update({'1:0:float':.37,'1:1:float':.37})
            for channel in graph['channels']:
                if channel['status']=='decoded':values[channel['hash']]=evaluate(channel['expression'],values)
            assert values['CF0637C7']==[progress]*4
            constants={}
            for slot,expr in {**layer.get('object_constants',{}),**layer.get('time_constants',{})}.items():
                if 'CF0637C7' not in str(expr):continue
                actual=evaluate(expr,values)
                original=evaluate(proof[layer['material']]['tfx']['outputs'][slot]['expression'],values)
                assert max(abs(a-b) for a,b in zip(actual,original))<1e-6,(layer['material'],slot)
                constants[slot]=actual
            frames.append(dict(progress=progress,fired=fire,constants=constants))
        for slot in frames[0]['constants']:
            if frames[0]['constants'][slot]!=frames[2]['constants'][slot]:changed.append(slot)
        if frames[0]['constants']:
            rows.append(dict(material=layer['material'],acquisition_changed_slots=changed,
                firing_changed_slots=[s for s in frames[2]['constants'] if frames[2]['constants'][s]!=frames[3]['constants'][s]],frames=frames))
    assert any(r['acquisition_changed_slots'] for r in rows),'Target state remains masked'
    assert any(r['firing_changed_slots'] for r in rows),'Per-missile firing state remains masked'
    result=dict(schema=1,pass_=True,source_component=graph['component'],source_sha256=graph['sha256'],
        runtime_sha256=sha((root/'converted/source_lens_runtime.json').read_bytes()),materials=rows,
        native_expressions_unchanged=True,acquisition_values='explicit MC adaptation',
        native_scalar_enum_verified=False,game_render_acceptance=False)
    write(output,result);return result

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--output',required=True,type=Path)
    a=p.parse_args();r=check(a.root,a.output);print({'pass':r['pass_'],'materials':len(r['materials'])})
