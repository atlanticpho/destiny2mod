"""Source assertions and adversarial selected-art namespace routing fixtures."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
from pathlib import Path
from source_motion import read,write,sha
from source_material_object_scope import source_objects,resolve
from source_parameter_interpolation import f32,step_state
from reticle_material import evaluate

ROOT=_project_path(Path(__file__)).resolve().parents[2]

def simulate(graph,firing):
    values={p['id']:{c['hash']:copy.deepcopy(c.get('interpolation',{}).get('initial',[0.]*4))for c in p['channels']}for p in graph['objects']}
    samples=[]
    for tick in range(360):
        for p in graph['objects']:
            local=values[p['id']]
            for e in p['imports']:local[e['target_hash']]=values[e['source_object']][e['source_hash']].copy()
            for key,kind in p['engine_inputs'].items():local[key]=[float(firing(tick))]*4 if kind=='weapon_firing'else[30.]*4
            for c in p['channels']:
                if c['status']=='decoded':
                    target=[f32(v)for v in evaluate(c['expression'],local)]
                    local[c['hash']]=step_state(c['interpolation']['spec'],local[c['hash']],target,f32(1/60))['value']if c.get('interpolation')else target
        bound={key:values[b['object']][b['hash']][0]for key,b in graph['bindings'].items()}
        samples.append(dict(tick=tick,values=copy.deepcopy(values),material=bound))
    return samples

def run():
    root=_project_path(Path('E:/A1/weapons/workbench/4103414242/runs/latest_20261007_4103414242'))
    objects,selection=source_objects(root);graph=resolve(objects,'80CFFE88',{'1BB3068B'},selection)
    actual=[(p['owner'],[(c['index'],c['hash'])for c in p['channels']])for p in graph['objects']]
    expected=[('80CED382',[(63,'59E4FF8D'),(82,'F273304A'),(86,'A61C0C39')]),('80CFDDE0',[(2,'F273304A'),(3,'1BB3068B')]),('80CFFE88',[(1,'1BB3068B')])]
    if actual!=expected:raise AssertionError('Original scoped program indices changed')
    fixtures=[]
    def reject(name,alter):
        bad=copy.deepcopy(objects);alter(bad)
        try:resolve(bad,'80CFFE88',{'1BB3068B'},selection)
        except ValueError as error:fixtures.append(dict(name=name,status='rejected',reason=str(error)));return
        raise AssertionError('Unsafe scope accepted: '+name)
    def duplicate_producer(bad):
        writer=copy.deepcopy(next(g for g in bad if g['owner']=='80CFDDE0'));writer['id']+=':duplicate';writer['owner']='AABBCCDD';bad.append(writer)
    reject('two selected namespace producers',duplicate_producer)
    reject('producer outside selected art omitted',lambda bad:bad.__setitem__(slice(None),[g for g in bad if g['owner']!='80CFDDE0']))
    def wrong_namespace(bad):
        writer=next(g for g in bad if g['owner']=='80CFDDE0')
        for entry in writer['namespace_tables']['local']:
            if entry['hash']=='1BB3068B':entry['namespace']='DEADBEEF'
    reject('same hash in wrong namespace is not a provider',wrong_namespace)
    def duplicate_consumer(bad):
        consumer=copy.deepcopy(next(g for g in bad if g['owner']=='80CFFE88'));consumer['id']+=':second_component';bad.append(consumer)
    reject('two material consumer components',duplicate_consumer)
    def missing_external(bad):
        top=next(g for g in bad if g['kind']=='pattern');top['namespace_tables']['external']=[e for e in top['namespace_tables']['external']if e['target_hash']!='59E4FF8D']
    reject('missing original firing extern',missing_external)
    held=simulate(graph,lambda tick:tick<120);pulses=simulate(graph,lambda tick:tick<120 and tick%4==0)
    held_peak=max(s['material']['1BB3068B']for s in held);pulse_peak=max(s['material']['1BB3068B']for s in pulses)
    if held_peak<.99 or held[-1]['material']['1BB3068B']!=0 or pulse_peak>.02:raise AssertionError('Scoped lifecycle/feedback distinction changed')
    for sample in held:
        table=sample['values'];root_value=table[graph['objects'][0]['id']]['F273304A']
        writer_value=table[graph['objects'][1]['id']]['F273304A']
        if root_value!=writer_value:raise AssertionError('Parent edge lost committed source value')
    installed=read(_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_4103414242_lens.json'))
    layer=next(l for l in installed['layers']if l.get('gear_variant')==56)
    if layer['object_scope']!=graph:raise AssertionError('Installed scope differs from selected original sources')
    if set(layer['time_constants'])!={'8','9','10','12','13','14','16'}:raise AssertionError('Original cooldown TFX outputs changed')
    result=dict(status='passed',source_assertions=actual,negative_fixtures=fixtures,held_peak=held_peak,pulse_peak=pulse_peak,
        held_and_release_sequence=held,isolated_values_per_object=True,native_handles_recovered=False,native_cross_object_order_verified=False,
        adapter='selected-art namespace MC routing and dependency topology; original expressions/interpolation/local order retained')
    path=_project_path(ROOT/'build/weapon-visual-repair-20261008/divinity-scope-native/production-object-scope-fixtures.json');write(path,result)
    print(result['status'],len(fixtures),'rejections','held',held_peak,'pulse',pulse_peak)
    return result

if __name__=='__main__':run()
