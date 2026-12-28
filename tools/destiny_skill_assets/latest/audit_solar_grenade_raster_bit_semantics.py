"""Inventory original typed textures/register casts without compiling/evaluating.

3Dmigoto HLSL is evidence, not proof that numeric GLSL casts preserve DXBC raw
register lanes. Keep all source bodies and gate their generic translations.
"""
import argparse,re
from pathlib import Path
import prepare_solar_grenade_field_owner as base

FULL=base.EV/'solar_grenade_full_source_closure_run1'

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh static shader audit required')
    a.out.mkdir(parents=True)
    source=FULL/'full_raster_port_run5/receipt.json';receipt=base.read(source);rows=[]
    for material in receipt['materials']:
        for stage,record in material['stages'].items():
            path=record['source_hlsl']['original']['path'];code=base.raw(path).decode()
            typed=[dict(dimension=m[0],type=m[1],slot=m[2])for m in re.findall(
                r'Texture(\w+)<\s*(\w+)\s*>\s+(t\d+)\s*:',code)]
            integer_textures=[x for x in typed if x['type'].startswith(('uint','int'))]
            casts=[];loads=[];bitwise=[]
            for number,line in enumerate(code.splitlines(),1):
                if re.search(r'\((?:u?int)[234]?\)|\bas(?:u?int|float)\s*\(',line):
                    casts.append(dict(line=number,source=line.strip()))
                if '.Load('in line:loads.append(dict(line=number,source=line.strip()))
                if re.search(r'(?<!&)&(?!&)|(?<!\|)\|(?!\|)|\^|<<|>>',line):
                    bitwise.append(dict(line=number,source=line.strip()))
            rows.append(dict(material=material['material'],stage=stage,source=base.ref(path),
                source_DXBC=record['source_dxbc']['original'],typed_textures=typed,
                integer_textures=integer_textures,register_cast_lines=casts,load_lines=loads,
                bitwise_lines=bitwise,raw_register_semantics_static_verified=False,
                generic_translation_runtime_admitted=False))
    report=dict(schema=1,item=2216698406,tool=base.ref(__file__),source_port=base.ref(source),rows=rows,
        counts=dict(stages=len(rows),integer_texture_stages=sum(bool(r['integer_textures'])for r in rows),
            cast_stages=sum(bool(r['register_cast_lines'])for r in rows),
            load_stages=sum(bool(r['load_lines'])for r in rows),bitwise_stages=sum(bool(r['bitwise_lines'])for r in rows)),
        remaining=['Verify every HLSL integer cast against original DXBC opcode/type semantics',
            'Direct DXBC translation must preserve uint register bits, typed textures and instruction modifiers',
            'D3D Texture.Load out-of-bounds zero and mip ABI require explicit native-semantic lowering'],
        source_only=True,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False)
    base.save(a.out/'report.json',report)
    print(report['counts'])
    for kind in ('integer_textures','register_cast_lines','load_lines','bitwise_lines'):
        print(kind,[(r['material'],r['stage'],len(r[kind]))for r in rows if r[kind]])

if __name__=='__main__':main()
