"""Preserve owned6DA1 defaults/constants and statically construct original ASTs.

No AST, original VM, shader, callback or render frame is evaluated/executed.
"""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from stage_solar_grenade_light_inputs import parameters

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--raw',type=Path,required=True);p.add_argument('--tags',nargs='+',required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh owned parameter ASTs required')
    a.out.mkdir(parents=True);rows=[]
    for tag in a.tags:
        data=parameters(tag,a.raw)
        for value in data['arrays'].values():value['raw_u32_lanes_are_in_raw_bytes']=True
        row=dict(tag=tag,**data)
        base.save(a.out/(tag+'.json'),row);rows.append(dict(tag=tag,resource=base.ref(a.out/(tag+'.json')),
            defaults=len(data['arrays']['defaults']['values']),output_rows=sorted(data['AST']['outputs'])))
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),rows=rows,
        source_only=True,AST_values_evaluated=False,complete_skill=False,whole_skill_test_allowed=False,
        registered=False,runtime_admitted=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False))
    print(rows)

if __name__=='__main__':main()
