"""Decode all owned parameter declarations by actual schema, without evaluation."""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from continue_solar_recursive_source import roots
from stage_solar_grenade_light_inputs import parameters

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--queue',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh whole-skill parameter source output required')
    a.out.mkdir(parents=True);raw=roots();q=base.read(a.queue);tags=sorted(set(e['target']for e in q['edges']if 'parameter_buffer'in e['role']))
    rows=[];custom=set()
    for tag in tags:
        folder=next(r for r in raw if Path(base.wp(r/(tag+'.bin'))).exists()and Path(base.wp(r/(tag+'.json'))).exists())
        source=folder/(tag+'.bin');meta=base.read(folder/(tag+'.json'))
        schema=meta['metadata']['Reference']['Hash32'];row=dict(tag=tag,source=base.ref(source),source_metadata=base.ref(folder/(tag+'.json')),actual_schema=f'{schema:08X}',decoded=False)
        if schema==0x80806DA1:
            try:
                decoded=parameters(tag,folder);target=a.out/(tag+'.json');base.save(target,decoded)
                row.update(decoded=True,AST=base.ref(target),output_rows=sorted(decoded['AST']['outputs']))
            except Exception as e:row['error']=f'{type(e).__name__}: {e}'
        else:
            custom.add(f'{schema:08X}');row.update(reason='Actual custom resource schema is not6DA1; preserve original record and require its native consumer',source_raw_hex=base.raw(source).hex())
        rows.append(row)
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_queue=base.ref(a.queue),rows=rows,
        resources=len(rows),decoded_ASTs=sum(r['decoded']for r in rows),custom_resource_schemas=sorted(custom),
        source_only=True,AST_values_evaluated=False,VM_run=False,GL_run=False,MC_run=False,shader_compiled=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    (a.out/'custom_schema_tags.txt').write_text('\n'.join(sorted(custom))+'\n',encoding='ascii')
    print(dict(resources=len(rows),decoded=sum(r['decoded']for r in rows),custom=sorted(custom),errors=[r for r in rows if 'error'in r]))

if __name__=='__main__':main()
