"""Close original owned848E spawn-direction sampling by source reads only."""
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from trace_player import array
from current_native_schema_index import CurrentSchemaIndex


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--recursive-report',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=False)
    n=CurrentNativeIndex();schemas=CurrentSchemaIndex(n)
    graph=json.loads(a.recursive_report.read_text(encoding='utf8'));works=[];distributions=[]
    for owner in graph['expanded']:
        for work in owner.get('works',[]):
            if work['kind']!=16:continue
            p=Path(owner['source']['path']);source=pin(p)
            if source['sha256']!=owner['source']['sha256']:raise ValueError('Source drift')
            b=p.read_bytes();at=work['offset'];raw=b[at:at+272]
            relative=struct.unpack_from('<q',b,at+0xc8)[0]
            record=dict(owner=owner['tag'],source=source,work=work,raw272=raw.hex(),
                creation_kind67=b[at+0x67],selector20=b[at+0x20],authority_selector68=b[at+0x68],
                displacement30_bits=list(struct.unpack_from('<4I',b,at+0x30)),
                rotation40_bits=list(struct.unpack_from('<4I',b,at+0x40)),
                transform_selector_b0=struct.unpack_from('<i',b,at+0xb0)[0],
                lifetime_range_b4_bits=list(struct.unpack_from('<2I',b,at+0xb4)),
                scale_range_bc_bits=list(struct.unpack_from('<2I',b,at+0xbc)),
                random_rotation_d0=b[at+0xd0],distribution_c8=relative,
                inherited_field_80=struct.unpack_from('<q',b,at+0x80)[0],
                local_substitution_104=f'{struct.unpack_from("<I",b,at+0x104)[0]:08X}')
            if (record['selector20']!=255 or record['authority_selector68']!=255
                or record['local_substitution_104']!='811C9DC5' or record['inherited_field_80']!=0
                or work['flags']&0x18 or work['duration_range'][1]!=0):
                raise ValueError('New owned lifecycle branch needs source recovery')
            works.append(record)
            if not relative:continue
            distribution=at+0xc8+relative
            if struct.unpack_from('<I',b,distribution-4)[0]!=0x8080848e:raise ValueError('New distribution class')
            refs=[]
            for ordinal in range(3):
                schema,method,tag,cls,offset=struct.unpack_from('<IIIIQ',b,distribution+ordinal*24)
                if (schema,method,tag,cls,offset)!=(0x8080848e,ordinal,int(owner['tag'],16),0x8080848e,distribution):
                    raise ValueError('Original distribution method reference differs')
                refs.append(dict(ordinal=ordinal,schema=f'{schema:08X}',owner=f'{tag:08X}',offset=offset))
            rows=[]
            for row in array(b,distribution+72,20):
                if struct.unpack_from('<I',b,row-8)[0]!=0x80808490:raise ValueError('Distribution row schema differs')
                words=list(struct.unpack_from('<5I',b,row));rows.append(dict(offset=row,bits=words,raw20=b[row:row+20].hex()))
            count=struct.unpack_from('<I',b,distribution+96)[0]
            if count!=1 or len(rows)!=1 or rows[0]['bits'][3]!=1:raise ValueError('New multi-projectile source')
            distributions.append(dict(owner=owner['tag'],work_index=work['index'],offset=distribution,
                raw104=b[distribution:distribution+104].hex(),methods=refs,rows=rows,count60=count,
                angle58_5c_bits=list(struct.unpack_from('<2I',b,distribution+88))))
    native=[]
    for rva in (0x10f05e0,0x142e3c0,0x142fed0,0x142ff00,0x142fea0,0x1430040,
                0x1115d30,0x1115dd0,0x6d1e50,0x16cb550,0x142e210,0x8a1090,
                0x1042c50,0x10438c0,0x1042620):
        p=a.out/f'{rva:08X}.asm';n.dump(rva,p);native.append(pin(p))
    bounded=[]
    for start,end in ((0xeba109,0xeba147),(0x21e370,0x21e374),(0x1116180,0x1116189),
                      (0x10d24d0,0x10d24ef),(0x10d2560,0x10d2578),
                      (0x39670,0x3967f),(0x397e0,0x397ef)):
        code=list(n.md.disasm(n.image[start:end],BASE+start))
        if code[-1].address+code[-1].size!=BASE+end:raise ValueError('Source boundary differs')
        p=a.out/f'{start:08X}_bounded.asm';p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in code)+'\n')
        bounded.append(pin(p))
    schema=schemas.schema('8080848E');pointer=struct.unpack_from('<Q',n.image,0x286fd40)[0]
    if pointer!=int(schema['native_identities'][0]['descriptor'],16):raise ValueError('Method type differs')
    methods=[]
    for ordinal in range(3):
        entry=0x2225860+16*ordinal;callback,signature,x,y=struct.unpack_from('<QIHH',n.image,entry)
        methods.append(dict(ordinal=ordinal,callback=f'{callback-BASE:08X}',signature=f'{signature:08X}',flags=[x,y]))
    if [x['callback']for x in methods]!=['0021E370','0142E210','01116180']:raise ValueError('Original callback changed')
    constants={f'{rva:08X}':dict(raw=n.image[rva:rva+16].hex(),bits=list(struct.unpack_from('<4I',n.image,rva)))
        for rva in (0x21ba260,0x21d9890,0x219fc04,0x218c2e8,0x21ddf00,0x21b1178,
                    0x219fc68,0x21d61f0,0x218e6d0,0x21ddea0,0x218b580,0x21de1d0)}
    result=dict(schema=1,skill=2216698406,source_only=True,tool=pin(__file__),image=pin(n.path),
        recursive_source=pin(a.recursive_report),works=works,distributions=distributions,
        distribution_schema=schema,registration=dict(pointer='0286FD40',type_read='00EBA120',
            type_write='00EBA137',count_write='00EBA13D',table='02225860',methods=methods),
        work16_registry=dict(initializer='010F05E0',table='032AAC20',duration00=None,
            start08='0142FED0',end10='0142FEA0',stop18='0142FEA0',tick30='0142FF00',visibility48=None,category58='01430040'),
        owned_lifecycle=dict(runtime64=False,proof='142E496flags18 clear and source18duration0 for all30;1115DD0 returns at1115DF8',
            tick='source80 relativepointer0 for all30;142FF65 skips10EFDD0 regardless of runtime65',
            source67_counts={str(k):sum(w['creation_kind67']==k for w in works)for k in sorted({w['creation_kind67']for w in works})}),
        native=native,bounded=bounded,constants=constants,
        sampling=dict(count='848E method0 reads source60;24owned have1 each',
            row='all24 have one84890 row,count1; preserve8distinctangleoffsets and originalangle58 bits3F1C61AA',
            sample='142E210 selects ordinal%count, calls8A1090 with actual frame vectors, lower/upper scales, exponent.5,jitter,offset',
            RNG='8A1090 consumes2 sharedLCG draws even when row jitter0. Factory142F0FA consumes another for scaleBC..C0 even when1..1.',
            native_math='originalpowf/cosf/sinf/RSQRTPS supplied by explicit whole-skill NativeSolarFloatMath; no substitute',
            normalization='ordered(y2+x2)+z2;Newton RSQRT refinement;originalforward fallback only length<=.0001'),
        Java=pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSpawnDistribution.java'),
        remaining=['Full142E3C0 admitted actor factory and exact prepared frame transforms',
            'Source1435B90 entity creation and branch0 relationship',
            'Source shared RNG, actual scene contacts and complete actor lifecycle integration'],
        formulas_executed=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,registered=False,
        whole_skill_complete=False,whole_skill_test_allowed=False)
    p=a.out/'report.json';p.write_text(json.dumps(result,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))


if __name__=='__main__':main()
