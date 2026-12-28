"""Bind the actual default Hammer of Sol/FAB1 motion, without its conditional FAF5.

The positive shared2AA1 readers are rechecked from the frozen native image.
Only authored speed/gravity scale and real29C1 request multipliers are source;
host acceleration,20Hz stepping and absent native actor features are MC policy.
"""
from pathlib import Path
import argparse,copy,hashlib,json,struct
import prepare_hammer_of_sol_attack_source as own
import prepare_throwing_hammer_source_motion as common

ROOT=own.ROOT
DATA=ROOT/'src/main/resources/data/destiny2mod/native_hammer_of_sol_source_motion.json'
JAVA=ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeHammerOfSolSourceMotion.java'

def produce():
    # This validates common2AA1 writers/readers and their original immutable
    # initializers; its other skill's selected factory is not transferred.
    proof=common.produce()
    path=own.raw('80C2FAB1');b=path.read_bytes();kind,de=own.base.resource(b,24);rk,request=own.base.resource(b,8)
    assert(kind,de,rk,request)==(0x80802AA1,0x1500,0x808029C1,0xB0)
    assert struct.unpack_from('<Q',b,0x90)[0]==188
    assert struct.unpack_from('<I',b,de+0xF0)[0]==0x42180000
    assert struct.unpack_from('<I',b,de+0xF4)[0]==0x3F800000
    assert struct.unpack_from('<I',b,de+0x180)[0]==0x3F666666
    assert struct.unpack_from('<3I',b,request+0x28)==(0x3F800000,)*3 and b[request+0x41]==0
    main=own.raw('80C3D63D').read_bytes();embedded=own.base.resource(main,24)[1]+0x8F0
    assert embedded==0x2C20 and struct.unpack_from('<IIQ',main,embedded+0x68)==(0xFFFFFFFF,0,0xF591C937E3EC0000)
    result=dict(schema=1,inventory_hash=own.ITEM,source_wrapper='80C2FADB',source_controller='80C2FAB1',
        native_image_sha256=proof['native_image_sha256'],controller_source=own.base.ref(path),
        selected_default=dict(main=own.base.ref(own.raw('80C3D63D')),embedded364D=embedded,field_offset=embedded+0x68,
            reference_raw16=main[embedded+0x68:embedded+0x78].hex(),hash64='F591C937E3EC0000',wrapper='80C2FADB',
            conditional3685_FA_F5_not_selected_by_this_default=True,live_D18_modifier_producer_recovered=False,
            actual_creator='364D selector14/662F20→6642E2→661FA0; its actual defaultactor request remains independent of D18 conditional3685'),
        source_definition=dict(schema='80802AA1',offset=de,initial_speed_bits='42180000',initial_speed_source_units_per_second=38.0,
            request_lerp_weight_bits='3F800000',gravity_scale_bits='3F666666',gravity_scale=struct.unpack_from('<f',b,de+0x180)[0],
            speed_equation=proof['source_definition']['speed_equation']),
        creation_request=dict(schema='808029C1',file_offset=request,copy_bytes=188,declared_native_value_size=176,
            raw_hex=b[request:request+188].hex(),speed_multiplier_offset=0x28,speed_lerp_input_offset=0x2C,gravity_multiplier_offset=0x30,
            copy_reader=proof['creation_request']['copy_reader'],selected_creator_overwrites=proof['creation_request']['selected_creator_overwrites'],
            existing_override_boundary='MC basic default FADB bridge creates no native29C1 override nodes; conditional FAF5/controller is not substituted'),
        authority_velocity_feature=copy.deepcopy(proof['authority_velocity_feature']),gravity=copy.deepcopy(proof['gravity']),
        mc_policy=copy.deepcopy(proof['mc_policy']),immutable_initializers=copy.deepcopy(proof['immutable_initializers']),
        instructions=proof['instructions'],common_reader_verifier=own.base.ref(Path(common.__file__)),
        boundary='No original motion is inferred from serialized runtime18C/194 zeros. Native host acceleration and optional live actor-feature providers remain open. Source speed38 and scale.9 are not original meters/second or acceleration.')
    result['gravity'].pop('host_source_units_per_second_squared')
    result['gravity'].update(host_contract_resource='data/destiny2mod/native_skill_source_space_compatibility.json',
        host_contract_field='host_particle_gravity.source_units_per_second_squared',
        host_contract_policy='host_particle_gravity.policy = MC_HOST_ACCELERATION_IN_SOURCE_UNITS_PER_SECOND_SQUARED',
        numeric_authority_is_shared=True)
    return result

def java_text():
    text=common.JAVA_TEXT.replace('NativeThrowingHammerSourceMotion','NativeHammerOfSolSourceMotion')
    for a,b in [('C38B8F','C2FAB1'),('C38BC4','C2FADB'),('852252789','2747500761'),('native_throwing_hammer_source_motion.json','native_hammer_of_sol_source_motion.json'),('0x1360','0x1500'),('42400000','42180000'),('3F8CCCCD','3F666666'),('Throwing Hammer','Hammer of Sol')]:text=text.replace(a,b)
    text=text.replace('if(raw.getInt(0x28)!=0x3F800000||raw.getInt(0x2C)!=0x3F800000||raw.getInt(0x30)!=0x3F800000)',
        'if(raw.getInt(0x28)!=0x3F800000||raw.getInt(0x2C)!=0x3F800000||raw.getInt(0x30)!=0x3F800000||raw.get(0x41)!=0)')
    text=text.replace('||gravity.get("host_source_units_per_second_squared").getAsDouble()!=9.80665',
        '||!gravity.get("host_contract_resource").getAsString().equals("data/destiny2mod/native_skill_source_space_compatibility.json")\n                ||!gravity.get("host_contract_field").getAsString().equals("host_particle_gravity.source_units_per_second_squared")\n                ||!gravity.get("numeric_authority_is_shared").getAsBoolean()')
    text=text.replace('gravity.get("host_source_units_per_second_squared").getAsDouble()', 'hostAcceleration()')
    helper='''    private static double hostAcceleration(){
        try(var stream=NativeHammerOfSolSourceMotion.class.getResourceAsStream("/data/destiny2mod/native_skill_source_space_compatibility.json")){
            if(stream==null)throw new IllegalStateException("Missing common source-space host authority");
            var root=JsonParser.parseString(new String(stream.readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject();
            if(root.get("schema").getAsInt()!=1||!root.get("metric_authority").getAsString().equals(NativeSkillMetric.class.getName())
                ||!root.get("source_length_conversion").getAsString().equals("NativeSkillMetric.blocks"))throw new IllegalStateException("Changed common source metric authority");
            var gravity=root.getAsJsonObject("host_particle_gravity");
            float acceleration=gravity.get("source_units_per_second_squared").getAsFloat();
            if(!gravity.get("policy").getAsString().equals("MC_HOST_ACCELERATION_IN_SOURCE_UNITS_PER_SECOND_SQUARED")
                ||gravity.get("native_base_gravity_recovered").getAsBoolean()
                ||!gravity.get("source_unit_is_not_automatically_a_metre").getAsBoolean()
                ||!Float.isFinite(acceleration)||acceleration<0)throw new IllegalStateException("Changed common host acceleration policy");
            return acceleration;
        }catch(java.io.IOException|RuntimeException error){throw new IllegalStateException("Cannot bind common source host acceleration",error);}
    }
'''
    text=text.replace('    private NativeHammerOfSolSourceMotion(){}',helper+'    private NativeHammerOfSolSourceMotion(){}')
    return text

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--verify',action='store_true');a=ap.parse_args()
    data=(json.dumps(produce(),ensure_ascii=False,indent=2)+'\n').encode('utf8');java=java_text().encode('utf8')
    for path,value in[(DATA,data),(JAVA,java)]:
        if a.verify:assert path.read_bytes()==value,path
        else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(value)
    print(dict(contract=own.base.ref(DATA),java=own.base.ref(JAVA),source_speed=38,source_gravity_scale=.8999999761581421,MC_host_acceleration='shared compatibility resource authority',game_run=False))
if __name__=='__main__':main()
