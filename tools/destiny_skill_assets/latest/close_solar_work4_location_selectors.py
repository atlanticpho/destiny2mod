"""Read owned Work4 location-selector arrays and generate their exact source table.

Static source bytes only; no expression/clock/native/shader/device is executed.
"""
import argparse,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as b

FULL=b.EV/'solar_grenade_full_source_closure_run1'
JAVA=b.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh original location-binding receipt required')
    a.out.mkdir(parents=True)
    graph=b.read(FULL/'recursive_owned_work_run23/report.json');rows=[];cases=[]
    for seq in graph['expanded']:
        if seq['role']!='sequence':continue
        source=None
        for work in seq['works']:
            if work['kind']!=4:continue
            if source is None:source=b.raw(seq['source']['path'])
            at=work['offset'];count=struct.unpack_from('<i',source,at+0x28)[0]
            base=at+0x40+struct.unpack_from('<q',source,at+0x30)[0]
            for index in range(count):
                row=base+index*24;declared=struct.unpack_from('<I',source,row)[0]
                header=row+16+struct.unpack_from('<q',source,row+8)[0]
                if struct.unpack_from('<I',source,header)[0]!=0x80800009:raise ValueError('Original Work4 selector type changed')
                stored=struct.unpack_from('<I',source,header-8)[0]
                if stored!=declared:raise ValueError('Original Work4 selector counts differ')
                payload=source[header+8:header+8+stored]
                if len(payload)!=stored:raise ValueError('Truncated original Work4 selector array')
                key=f'{seq["tag"]}:{work["index"]}:{index}'
                cases.append(f'            case "{key}" -> new int[]{{'+','.join(str(x)for x in payload)+'};')
                rows.append(dict(sequence=seq['tag'],work=work['index'],ordinal=index,source=seq['source'],row=row,
                    selector_count=declared,header=header,payload_offset=header+8,selectors=list(payload),raw=payload.hex(),
                    previous_incorrect_label='routeGroup',actual_consumer='18FCF50/18FD8A0 u8 mapping into sequence original location groups'))
    code='''package com.atlanticpho.destiny2mod.client.render;

/** Actual per-Work4 u8 location selectors, not a scalar route-group number. */
final class NativeSolarWork4LocationSources {
    private NativeSolarWork4LocationSources() {}
    static int[] require(int sequence,int work,int ordinal) {
        return switch(String.format("%08X:%d:%d",sequence,work,ordinal)) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Unowned original Work4 selector array");
        };
    }
}
'''
    target=JAVA/'NativeSolarWork4LocationSources.java';target.write_text(code,encoding='utf8')
    b.save(a.out/'report.json',dict(item=2216698406,source_graph=b.ref(FULL/'recursive_owned_work_run23/report.json'),
        tool=b.ref(__file__),source_table=b.ref(target),rows=rows,count=len(rows),
        correction='ParticleRow+0 is selector array count; +8 points at the typed u8 array. It is not a route index.',
        source_only=True,formulas_evaluated=False,native_executed=False,Java_compiled=False,VM_run=False,GL_run=False,MC_run=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(owned_location_arrays=len(rows),source_only=True))

if __name__=='__main__':main()
