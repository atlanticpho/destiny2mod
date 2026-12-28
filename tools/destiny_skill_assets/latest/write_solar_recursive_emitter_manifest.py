"""Copy actual descriptor headers into a source-only emitter assembly inventory."""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--cpu',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh source emitter manifest required')
    cpu=base.read(a.cpu);rows=[];missing=[]
    for row in cpu['rows']:
        record=cpu['programs'][row['program']]
        if not record.get('decoded'):
            missing.append(dict(particle=row['particle'],CPU=row['program']));continue
        data=base.raw(record['source']['path']);program=base.read(record['decoded_program']['path'])
        descriptors=[list(data[0x88+i*2:0x8A+i*2])for i in range(56)]
        assert len(descriptors)==56 and all(len(d)==2 for d in descriptors)
        rows.append(dict(particle=row['particle'],CPU=row['program'],particle_source=row['particle_source'],
            CPU_source=record['source'],source_slots=row['source_slots'],descriptors=descriptors,
            geometry=program['geometry_mode'],distance_rate=descriptors[49],distance_minimum=descriptors[50],
            distance_rate_present=descriptors[49][0]!=255,next_position_descriptor=descriptors[28],
            next_position_present=descriptors[28][0]!=255,raw_header_0_to_0x158=data[:0x158].hex()))
    base.save(a.out,dict(item=2216698406,tool=base.ref(__file__),source_inventory=base.ref(a.cpu),rows=rows,
        missing_programs=missing,declared_particles=cpu['particle_count'],source_only=True,VM_run=False,
        shader_compiled=False,GL_run=False,MC_run=False,whole_skill_test_allowed=False,runtime_admitted=False))
    print(dict(rows=len(rows),missing=len(missing),distance=[r['particle']for r in rows if r['distance_rate_present']]))

if __name__=='__main__':main()
