"""Static source consumer closure for C304BF and A782; never run original code."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,sqlite3,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from audit_bow_scalar_writer_dispatch_current import direct_calls
from audit_solar_collision_sources import typed_array
from trace_player import resource,array
import prepare_solar_grenade_field_owner as base
SOURCE=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run3'))

def pin(p):
    p=_project_path(Path(p)).resolve();b=p.read_bytes()
    return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh static source receipt required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
    db=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    def reference(b,at):
        d,f,h=struct.unpack_from('<IIQ',b,at);matches=[]
        if f&1:matches=[]if d==0xffffffff else [(d,None)]
        elif h:matches=db.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',)).fetchall()
        return dict(offset=at,raw=b[at:at+16].hex(),direct=f'{d:08X}',flags=f,hash64=f'{h:016X}',
            matches=[dict(tag=f'{x:08X}',schema=None if y is None else f'{y:08X}')for x,y in sorted(set(matches))],
            hash_unresolved=bool(not f&1 and h and not matches))
    components=[];schemas={}
    for tag in ['80C304BF','80A5A782']:
        path=SOURCE/'raw'/f'{tag}.bin';b=path.read_bytes();assert resource(b,24)==(0x80803F70,224)
        assert resource(b,16)==(0x80803F6F,176)
        body=224;payloads=[]
        for row in typed_array(b,body+176,s)['rows']:
            schema,at=resource(b,row['offset']);size=s.schema(schema)['declared_value_size']
            r=dict(pointer_offset=row['offset'],schema=f'{schema:08X}',offset=at,raw=b[at:at+size].hex())
            if schema==0x80803FB6:
                ar=typed_array(b,at,s);assert ar['element_schema']=='80803FB8'and ar['count']==5
                for x in ar['rows']:
                    p=x['offset'];x['positive']=reference(b,p+8);x['nonpositive']=reference(b,p+32)
                    x['type_filter']=reference(b,p+56);x['condition_pointer']=resource(b,p+48)
                    x['flags48_4B']=list(b[p+72:p+76]);x['input_names']=typed_array(b,p+80,s)
                    assert resource(b,p+48) is None and b[p+56:p+72]==bytes.fromhex('ffffffff010000000000000000000000')
                    assert b[p+32:p+48]==bytes.fromhex('ffffffff010000000000000000000000')
                    assert not x['input_names']['rows']
                r['actions']=ar
            elif schema==0x80803FC6:
                r['source_values']=list(struct.unpack_from('<Iff',b,at))
                assert r['source_values']==([1,50.0,50.0]if tag=='80C304BF'else[1,100.0,100.0])
            elif schema==0x80803FB5:
                r['source_values']=list(struct.unpack_from('<8f',b,at));assert tag=='80C304BF'
            elif schema==0x80803FC7:
                r['bytes0_3']=list(b[at:at+4]);r['floats4_14']=list(struct.unpack_from('<5f',b,at+4))
                r['optional_body_resource']=reference(b,at+32)
                assert b[at:at+4]==bytes(4)and struct.unpack_from('<f',b,at+16)[0]==0
            else:raise ValueError(f'New child feedback payload{schema:08X}')
            schemas[f'{schema:08X}']=dict(metadata=s.schema(schema),fields=declared_fields(s,s.schema(schema)))
            payloads.append(r)
        feedback=typed_array(b,body+192+32,s)
        assert feedback['element_schema']=='8080211E'and feedback['count']==1
        assert struct.unpack_from('<I',b,body+192+8)[0]==0
        feedback['resource']=reference(b,feedback['rows'][0]['offset']+8)
        named=typed_array(b,body+136,s)
        for x in named['rows']:x['resource']=reference(b,x['offset']+16)
        components.append(dict(tag=tag,source=pin(path),definition_raw=b[body:body+304].hex(),
            body=body,payloads=payloads,feedback=feedback,named_resources=named,
            separate_3F71_raw=b[body+272:body+288].hex(),
            source_3F82_raw=b[body+16:body+136].hex(),source_3F79_raw=b[body+240:body+272].hex()))
    native=[]
    functions=[0xEDB830,0xEDB360,0xEDBDE0,0xEDB990,0xEDC220,0xECDF20,0xEDCF70,0xEDC9C0,0xEDD3E0,
        0x848F90,0x16EB590,0x1742F20,0xED3E40]
    for f in functions:
        dest=a.out/'native'/f'{f:08X}.asm';n.dump(f,dest);native.append(pin(dest))
    for start,end,last in [(0x10D39F0,0x10D3A00,'ret'),(0xFA2C70,0xFA2C93,'jmp')]:
        ins=list(n.md.disasm(n.image[start:end],BASE+start))
        assert ins[-1].mnemonic==last and ins[-1].address+ins[-1].size==BASE+end
        dest=a.out/'native'/f'{start:08X}.asm';dest.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n',encoding='utf8');native.append(pin(dest))
    report=dict(schema=1,item=2216698406,tool=pin(__file__),native_image=pin(n.path),source_freeze=pin(SOURCE/'source_freeze_tags.json'),
        components=components,payload_schemas=schemas,native=native,
        consumers=direct_calls(n,[0xEDB360,0xEDBDE0,0xEDC220,0xECDF20,0xEDC9C0]),
        source_java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarChildFeedbackSource.java')),
        rules=dict(payload_lookup='EDB830 searches definition3F70+B0 in source order and compares actual schema header; first matching payload returned',
            action_selection='848F90@849D99 ->EDC9C0; total12+14 determines positive/nonpositive reference; first available andEDD3E0-admitted row wins ->AB7C60. No all-rows dispatch.',
            action_filters='All actual type/condition filters empty. flags4A use actor1612350 Flag40,643220 interface2C3E,846A40 and!1743860; flags48 use854730 sourceownerFlag40; flags49 usecontext54 orcontext60bit0; selector4B=1 requires854750valid.',
            action_context='source selector4B picks actual854750 actor or receiver; actualcontext60 choosesoriginaldirection/transform branch; sourceowner added viaAAB000; all actual imported-name arrays empty',
            feedback_multiplier='16EB590@16EBB47 EDB360 applies3FB5 beforeE88E70; actualC304BF tenfactors .5,.5,.5,.5,.25,.2,1,.1,1,1. A782 no3FB5.',
            response3FC6='EDB990@EDBA17 ->EDBDE0; actual50/100degree endpoints multiplyliteral21DE1F0 bits3C8EFA35, originalincomingweight andcontext20, admitted >epsilon plusentitybit/context60/interfaces, projectedheading andamplitude ->2C2F interfaceFA2C70.',
            impulse3FC7='EDC220 interpolates original+4/+8 withcontext1C, multipliescontext20; actualbyte0/byte2=0; playerreceiver multipliesauthored+10=0. Nonplayer actualbody/direction rules ->144D550/144D900; C304+Ccanted0, A782+C=.4; optional+20bodyresource absent.',
            relatedActor3FC7='ECDF20 related410 = clamp12(context20 * lerp(source4,source8,context1C)/source8), associated414=context18; this is distinct from ED C220 impulse'),
        engine_bridges=['Original actor query booleans andcontext54/5C/60 (no invented defaults)',
            'Resource availability foractual313B9EDEC96D0000 unresolved in currentpackage index; retain authoredref',
            'Actualactortransform/orientation/context40/50 for2C2Fdirectionresponse andphysicsbodydirection outputs',
            'Actual3F70receiver/range/authority selection from shareddispatch controller andAB7C60 action publication'],
        remaining_skill_logic=['A78231DE A71D recursivefeedback resources/curves and6new9738 actionresources extraction/consumer expansion in progress',
            'C304BF313B9EDEC96D0000 has no packageindexhash64 mapping; frozenraw source unresolved, not replaced'],
        source_only=True,native_VM_run=False,expression_programs_executed=False,compiled=False,registered=False,GL_MC_run=False,whole_skill_test_allowed=False)
    dest=a.out/'report.json';dest.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(dest)))

if __name__=='__main__':main()
