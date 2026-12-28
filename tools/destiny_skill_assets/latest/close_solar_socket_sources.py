"""Preserve actual819C socket tables and their typed pose-provider bindings."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct
from pathlib import Path
from close_solar_grenade_work_clocks import ROOT,BASE,pin,CurrentNativeIndex
from trace_player import resource,array
from inspect_clips import array as wrapper_array
from source_named_fields import decode_interface_accessor
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import registrations


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
    ev=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010');fx=ev/'skill_effects_20261012/native_vfx_port_20261012'
    inventory=_project_path(Path('E:/A2/solar_child_assembly_sources_20261014_run1/report.json'))
    owned=json.loads(inventory.read_text());components={};bindings=[]
    wrappers=[(w['tag'],_project_path(Path(w['source']['path'])))for w in owned['wrappers']]
    wrappers.append(('80C304B0',ev/'raw/80C304B0.bin'))
    target_owners=_project_path(Path('E:/A2/solar_socket_target_owners_20261014_run1'))
    for tag in ['80E1C0B5','80E1C0CA','80E25770','80E25771','80E279F8','80E279FE']:
        wrappers.append((tag,target_owners/'raw'/f'{tag}.bin'))
    for w in owned['wrappers']:
        for c in w['components']:
            if c['runtime_schema']=='8080819C':
                path=_project_path(Path(c['source']['path']))
                if pin(path)['sha256']!=c['source']['sha256']:raise ValueError('Owned socket resource changed')
                components[c['tag']]=path
    components['80C3ACBF']=ev/'raw/80C3ACBF.bin'
    components['80E2549E']=_project_path(Path('E:/A2/solar_socket_target_sources_20261014_run3/raw/80E2549E.bin'))
    definitions=[];tables=[]
    for tag,path in components.items():
        b=path.read_bytes();definition_type,definition=resource(b,24);runtime_type,runtime=resource(b,16)
        if (definition_type,runtime_type)!=(0x8080819D,0x8080819C):raise ValueError('Socket reciprocal types differ')
        embedded=definition+0x68
        if struct.unpack_from('<IIQ',b,embedded)!=(int(tag,16),0x80808202,runtime+0x30):raise ValueError('Original embedded socket differs')
        row_schema,name=struct.unpack_from('<II',b,embedded+0x40)
        if row_schema!=0x808081A9:raise ValueError('Original socket row type differs')
        rows=[];java=[]
        for at in array(b,embedded+0x50,48):
            bits=struct.unpack_from('<8I',b,at);condition,selector,key,unused=struct.unpack_from('<4I',b,at+32)
            rows.append(dict(offset=at,raw48=b[at:at+48].hex(),condition20=condition,pose_selector24=selector,name28=f'{key:08X}'))
            java.append(f'new NativeSolarSockets.Row({at},{condition},{selector},0x{key:08X},pose('+','.join('0x%08X'%x for x in bits)+'))')
        if any(int(rows[i]['name28'],16)>int(rows[i+1]['name28'],16)for i in range(len(rows)-1)):raise ValueError('Source unsigned ordering differs')
        tables.append(dict(component=tag,source=pin(path),definition=definition,runtime=runtime,embedded_definition=embedded,rows=rows))
        count,format,flags=struct.unpack_from('<iiB',b,embedded+0x30)
        tables[-1]['pose_requirement']=dict(count=count,format=format,flags=flags)
        definitions.append(f'        new NativeSolarSockets.Definition(0x{tag},0x{row_schema:08X},0x{name:08X},new NativeSolarSockets.PoseRequirement({count},{format},{flags}),List.of('+','.join(java)+'))')
    tags={int(t,16)for t in components}
    for tag,path in wrappers:
        b=path.read_bytes()
        for at in wrapper_array(b,24,56):
            first=struct.unpack_from('<IIQII',b,at);second=struct.unpack_from('<IIQII',b,at+24)
            if first[0] not in tags or first[1]!=0x80809A9D:continue
            bindings.append(dict(wrapper=tag,source=pin(path),offset=at,raw56=b[at:at+56].hex(),first=[f'{x:X}'for x in first],second=[f'{x:X}'for x in second]))
    n=CurrentNativeIndex();schema=CurrentSchemaIndex(n);native=[]
    for rva in [0x635DF0,0x63A770,0xB9F230,0xB9DF90,0xB9C510,0xB9CD60,0xB9DC90,0xB9D910,0xB9EAF0,0xB9D2B0,0x16463A0,0x1646550,0x1646680,0x16467F0,0x644ED0,0x79C230,0x88070,0x87AF0,0x8AA70,0x8A900,0x8B0A0,0x87890,0x8A880,0x8AB30,0x1648D30,0x8ABD0,0x879B0,0x1649060,0x885F0,0x93370,0x17E6C90]:
        path=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,path);native.append(pin(path))
    for start,end in [(0xDEE10,0xDEE2D),(0x6D1F40,0x6D1F66),(0x233ED0,0x233EFC),(0x644F40,0x644F81),(0x644E60,0x644E79),(0xB9E110,0xB9E265),(0xB9DF80,0xB9DF85)]:
        path=a.out/'native'/f'{start:08X}_bounded.asm';ins=list(n.md.disasm(n.image[start:end],BASE+start))
        if ins[-1].address+ins[-1].size!=BASE+end:raise ValueError('Original bounded consumer changed')
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(path))
    #635DF0 index3 is initialized by63A905 from the819E descriptor, not a guessed namespace number.
    descriptor=struct.unpack_from('<Q',n.image,0x2871900)[0]
    if descriptor!=int(schema.schema('8080819E')['native_identities'][0]['descriptor'],16):raise ValueError('Socket cache type identity changed')
    providers=[]
    for tag,path in [('80C3A558',_project_path(Path('E:/A2/solar_socket_extra_sources_20261014_run1/raw/80C3A558.bin'))),
                     ('80C3A7D0',ev/'raw/80C3A7D0.bin')]:
        providers.append(dict(tag=tag,source=pin(path),accessor=decode_interface_accessor(path.read_bytes())))
    registry=[]
    for lo,hi in [(0xEB9A8C,0xEBAC66),(0x16D76A6,0x16D965D)]:
        registry.extend(r for r in registrations(n,lo,hi)if r['descriptor'] in ['0x1432d3c90','0x1432c2410','0x1432d40f0','0x1432d3a50'])
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSocketSources.java')
    java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\nimport java.util.List;\n\n/** Actual owned and player819C source rows; source-only. */\nfinal class NativeSolarSocketSources {\n    private NativeSolarSocketSources() {}\n    private static NativeSolarWork33.Pose pose(int... b) {\n        float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}\n        return new NativeSolarWork33.Pose(q,p);\n    }\n    static final List<NativeSolarSockets.Definition> ALL=List.of(\n'+',\n'.join(definitions)+');\n    static NativeSolarSockets.Definition require(int component) {return ALL.stream().filter(x->x.componentTag()==component).findFirst().orElseThrow();}\n}\n',encoding='utf8')
    skeletons=[];definitions=[]
    for tag,path in [('80C3727E',_project_path(Path('E:/A2/solar_grenade_component_metadata_20261014_run1/raw/80C3727E.bin'))),
                     ('80C3ABDE',ev/'raw/80C3ABDE.bin'),
                     ('80E253A4',_project_path(Path('E:/A2/solar_socket_target_pose_sources_20261014_run1/raw/80E253A4.bin')))]:
        b=path.read_bytes();rt_type,rt=resource(b,16);definition_type,definition=resource(b,24)
        if rt_type!=0x808081DD:raise ValueError('Original skeleton runtime differs')
        indirect=[dict(offset=o,raw8=b[o:o+8].hex(),words=list(struct.unpack_from('<4H',b,o)))for o in array(b,rt+0x40,8)]
        ranges=[];code=[]
        for at in array(b,rt+0x30,64):
            first=struct.unpack_from('<i',b,at+0x30)[0];poses=array(b,at+0x20,32)
            ranges.append(dict(offset=at,first=first,raw64=b[at:at+64].hex(),poses=[dict(offset=x,bits=list(struct.unpack_from('<8I',b,x)))for x in poses]))
            code.append(f'new NativeSolarSkeletonPose.Range({first},List.of('+','.join('pose('+','.join('0x%08X'%x for x in struct.unpack_from('<8I',b,o))+')'for o in poses)+'))')
        if len(ranges)!=1 or len(indirect)>1:raise ValueError('Additional original range descriptor interleaving is outside the selected source profile')
        descriptors=[dict(index=0,first=ranges[0]['first']&65535,count=len(ranges[0]['poses'])&65535,flags=3)]
        if indirect:descriptors.append(dict(index=1,first=indirect[0]['words'][1],count=indirect[0]['words'][2],flags=0))
        descriptor_code='List.of('+','.join(f'new NativeSolarSkeletonPose.RangeDescription({x["index"]},{x["first"]},{x["count"]},{x["flags"]})'for x in descriptors)+')'
        a4,a8=struct.unpack_from('<ii',b,rt+0xA4)
        skeletons.append(dict(tag=tag,source=pin(path),runtime=rt,ranges=ranges,indirect40=indirect,descriptors879B0=descriptors,flagsF0=b[rt+0xF0],referencesF1=b[rt+0xF1],A4=a4,A8=a8))
        #8ABD0 compares the first range count returned at879B0 output+8.
        #It is not a general comparison against definition90 hierarchy length.
        if not ranges:raise ValueError('Additional uninitialized source admission case')
        first_count=len(ranges[0]['poses'])&65535;format=struct.unpack_from('<i',b,definition+0x8C)[0]
        skeletons[-1].update(admission_first_range_count=first_count,format8C=format)
        definitions.append(f'        new NativeSolarSkeletonPose.Definition(0x{tag},List.of('+','.join(code)+f'),{descriptor_code},{b[rt+0xF0]},{b[rt+0xF1]},{a4},{a8},{first_count},{format})')
    skeleton_java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSkeletonSources.java')
    skeleton_java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\nimport java.util.List;\n\n/** Original81DD range pose templates; source-only. */\nfinal class NativeSolarSkeletonSources {\n    private NativeSolarSkeletonSources() {}\n    private static NativeSolarWork33.Pose pose(int... b) {\n        float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}\n        return new NativeSolarWork33.Pose(q,p);\n    }\n    static final List<NativeSolarSkeletonPose.Definition> ALL=List.of(\n'+',\n'.join(definitions)+');\n    static NativeSolarSkeletonPose.Definition require(int component) {return ALL.stream().filter(x->x.component()==component).findFirst().orElseThrow();}\n}\n',encoding='utf8')
    result=dict(tool=pin(__file__),owned_inventory=pin(inventory),tables=tables,bindings=bindings,providers=providers,registry=registry,
        native=native,current_image=pin(n.path),socket_cache_index3=dict(initializer='63A8EF/63A905',descriptor=f'{descriptor:X}',schema='8080819E'),
        java=[pin(java),pin(skeleton_java)]+[pin(_project_path(ROOT/('src/main/java/com/atlanticpho/destiny2mod/client/render/'+name+'.java')))for name in ['NativeSolarSockets','NativeSolarSkeletonPose','NativeSolarEntityPose','NativeSolarSpawnTransform']],
        math=pin(fx/'solar_socket_math_source_run2/report.json'),skeleton_templates=skeletons,
        entity_pose_provider=pin(ev/'native_locomotion_20261011/rig_variants_run1/small_raw/80C3A559.bin'),
        target_socket_provenance=dict(search=pin(_project_path(Path('E:/A2/solar_socket_target_sources_20261014_run3/reference_search.json'))),owners=pin(target_owners/'reference_search.json'),
            original_six_name='A44CFC92',socket_component='80E2549E',conditional_target_only=True,
            alternate81D5=pin(_project_path(Path('E:/A2/solar_socket_target_pose_sources_20261014_run1/raw/80E255A4.bin'))),
            description='Six819D namedrows belong to this19-pose combatant model; do not attach it to arbitrary targets or require it for original named-query misses.'),
        component_conditions=pin(fx/'solar_component_conditions_source_run1/report.json'),
        remaining=['Actual81DD range pose and attachment publications; original update scheduler registration','Entity pose/799AE0 adjustment scene state','Actual entity model registration and per-component condition change event bindings','Conditional target81D5 query consumer if that original target model is selected','Concrete route/audio bindings'],
        source_only=True,formulas_evaluated=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,whole_skill_test_allowed=False,complete_skill=False)
    path=a.out/'report.json';path.write_text(json.dumps(result,indent=2)+'\n');print(dict(tables=len(tables),rows=sum(len(t['rows'])for t in tables),bindings=len(bindings),source_only=True))


if __name__=='__main__':main()
