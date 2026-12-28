"""Thermite's seven actual Work23/33/39 edges, without expanding engine systems."""
import argparse,json,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from stage_solar_grenade_light_inputs import parameters

def main():
    p=argparse.ArgumentParser();p.add_argument('action',choices=['plan','decode']);p.add_argument('--source',type=Path,required=True);p.add_argument('--out',type=Path);a=p.parse_args();s=a.source
    edges=base.read(s/'stage2/auxiliary_edges.json');catalog=base.read(base.ROOT/'src/main/resources/assets/destiny2mod/native_skills/solar_full/source_run12/catalog.json')
    mats,params=set(),set();works=[]
    for edge in edges:
        original=base.raw(edge['source']['path']);at=edge['offset'];raw=(s/'auxiliary_sources/raw'/(edge['tag']+'.bin')).read_bytes();kind=edge['kind']
        #Reader structs differ:91CF is256 bytes;6A52 is304. Do not infer
        #the screen body size from a neighbouring light's record.
        size=256 if kind==23 else 304 if kind==33 else 56
        row=dict(edge,original_work=original[at:at+size].hex(),original_resource=raw.hex())
        if kind==33:
            for curve in (0x58,0xA0,0xE8):
                code=bytes(original[x] for x in base.array(original,at+curve,1))
                values=[struct.unpack_from('<4f',original,x) for x in base.array(original,at+curve+16,16)]
                if code!=bytes.fromhex('42004c00') or values!=[(1,1,1,1)]:raise ValueError('New light envelope needs its actual evaluator')
            if any(struct.unpack_from('<f',original,at+x)[0]!=0 for x in (0x98,0xE0)):raise ValueError('New light fade branch needs its actual evaluator')
            if len(raw)!=272:raise ValueError('Original light body changed')
            raster,compute,shading,visibility=[f'{base.u32(raw,x):08X}' for x in (0xD0,0xE0,0xE8,0xEC)]
            mats.update([raster,compute]);params.update([shading,visibility]);row.update(raster=raster,compute=compute,shading=shading,visibility=visibility)
        elif kind==23:
            if len(raw)!=80 or any(raw[x:x+4]!=bytes(4) for x in range(0x18,0x28,4)) or base.u32(raw,0x28)!=0xFFFFFFFF or base.u32(raw,0x3c)!=0xFFFFFFFF:raise ValueError('New screen cylinder/external colour program needs its actual consumer')
            weight,effect=[f'{base.u32(raw,x):08X}' for x in (0x40,0x44)];params.update([weight,effect]);row.update(weight=weight,effect=effect)
        else:
            elements=base.array(raw,0x20,12)
            if elements:raise ValueError('A selected flare has actual material elements; include their exact dependencies')
            row['selected_resource_element_count']=0
        works.append(row)
    new_mats=mats-{r['material'] for r in catalog['stages']};new_params=params-set(catalog['parameters'])
    if a.action=='plan':
        (s/'stage2/auxiliary_material_tags.txt').write_text('\n'.join(sorted(new_mats))+'\n');(s/'stage2/auxiliary_parameter_tags.txt').write_text('\n'.join(sorted(new_params))+'\n')
        print(dict(actual_works=len(works),new_materials=sorted(new_mats),new_parameters=sorted(new_params),flare_elements=0));return
    out=a.out or s/'auxiliary_parameters';out.mkdir(exist_ok=False)
    for tag in new_params:
        meta=base.read(s/'auxiliary_inputs/raw'/(tag+'.json'))
        if meta['metadata']['Reference']['Hash32']!=0x80806DA1:raise ValueError('Actual parameter schema differs: '+tag)
        value=parameters(tag,s/'auxiliary_inputs/raw');value['tag']=tag;base.save(out/(tag+'.json'),value)
    base.save(out/'definitions.json',dict(item=3969294337,works=works,MC_boundary='MC allocation identities and phase/socket/terrain routes; source light/screen arithmetic retained',visual_acceptance_passed=False))
    print(dict(works=len(works),converted_parameters=len(new_params)))

if __name__=='__main__':main()
