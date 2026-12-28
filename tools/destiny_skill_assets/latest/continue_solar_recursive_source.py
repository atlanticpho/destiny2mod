"""Source-only convenience runner; it constructs graphs/AST and never evaluates FX."""
import argparse
import runpy
import sys
from collections import Counter
from pathlib import Path
import prepare_solar_grenade_field_owner as base

FULL=base.EV/'solar_grenade_full_source_closure_run1'

def roots():
    return sorted(set(Path('E:/A2').glob('solar_grenade*/raw'))|set(Path('E:/A2').glob('solar_element*/raw'))|{
        base.EV/'solar_grenade_ff_package_sources_run1/raw',base.EV/'solar_grenade_ff_package_sources_run1/wrappers'})

def run(name,args):
    sys.argv=[name]+[str(x)for x in args]
    runpy.run_path(str(Path(__file__).parent/name),run_name='__main__')

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--graph',type=int,required=True);p.add_argument('--queue',type=int,required=True)
    p.add_argument('--cpu',type=int);a=p.parse_args();raw=roots()
    graph=FULL/f'recursive_owned_work_run{a.graph}'
    run('audit_solar_grenade_recursive_owned_work.py',['--out',graph,'--extra-wrapper','80C3293C']+[x for r in raw for x in ['--extra-raw',r]])
    queue=FULL/f'recursive_dependency_queue_run{a.queue}'
    run('stage_solar_grenade_recursive_dependency_queue.py',['--inventory',graph/'report.json','--out',queue,'--raw',raw[0]]+[x for r in raw[1:]for x in ['--extra-raw',r]])
    data=base.read(queue/'report.json');missing=[]
    for tag in data['extraction_tags']:
        if not any(Path(base.wp(r/(tag+'.bin'))).exists()for r in raw):missing.append(tag)
    (queue/'missing_dependency_tags.txt').write_text('\n'.join(missing)+'\n',encoding='ascii')
    g=base.read(graph/'report.json')
    print(dict(graph=str(graph/'report.json'),unique_definitions=dict(Counter(g['definitions'].values())),typed_missing=len(missing),typed_missing_tags=missing))
    if a.cpu:
        run('decode_solar_grenade_recursive_particles.py',['--queue',queue/'report.json','--out',FULL/f'recursive_particle_CPU_decode_run{a.cpu}']+[x for r in raw for x in ['--raw',r]])

if __name__=='__main__':main()
