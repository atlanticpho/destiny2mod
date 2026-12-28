"""Bind Throwing Hammer's selected 2AA1 baseline to the common MC metric.

Only original baseline speed and gravity *scale* are recovered here. The
acceleration supplied by the MC host, integration and absent authority features
are explicit adapters. No source visual payload or catalog is regenerated.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse, hashlib, json, struct, sys

ROOT = _project_path(Path('E:/destiny2mod-template-1.21.10'))
sys.path[:0] = [str(_project_path(ROOT / p)) for p in
    ('tools/weapon_pipeline', 'tools/destiny_skill_assets/latest', 'build/weapon-tools/python')]
from divinity_current_native_index import CurrentNativeIndex, BASE
from trace_player import resource

RAW = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh/locked_prop_raw_run1')
CAST = _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw'))
DATA = _project_path(Path('src/main/resources/data/destiny2mod/native_throwing_hammer_source_motion.json'))
JAVA = _project_path(Path('src/main/java/com/atlanticpho/destiny2mod/ability/NativeThrowingHammerSourceMotion.java'))


def pin(p):
    p = _project_path(Path(p)); b = p.read_bytes()
    return dict(path=str(p.resolve()), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())


def produce():
    n = CurrentNativeIndex(); source = RAW / '80C38B8F.bin'; b = source.read_bytes()
    kind, definition = resource(b, 24)
    request_kind, request = resource(b, 8)
    assert (kind, definition) == (0x80802AA1, 0x1360)
    assert (request_kind, request) == (0x808029C1, 0xB0)
    size = struct.unpack_from('<Q', b, 0x90)[0]
    assert size == 188  # Actual component allocation/copy length; not the declared type size176.
    assert struct.unpack_from('<II', b, definition) == (0x80C38B8F, 0x80802DCC)
    assert struct.unpack_from('<I', b, definition + 0xF0)[0] == 0x42400000
    assert struct.unpack_from('<I', b, definition + 0xF4)[0] == 0x3F800000
    assert struct.unpack_from('<I', b, definition + 0x180)[0] == 0x3F8CCCCD
    assert struct.unpack_from('<3I', b, request + 0x28) == (0x3F800000,) * 3
    assert b[request + 0x41] == 0
    modifier = CAST / '80C30E50.bin'; m = modifier.read_bytes()
    assert struct.unpack_from('<II', m, 0x3188 + 16) == (0xCE3240C0, 0x811C9DC5)
    assert resource(m, 0x3188 + 48) == (0x80803685, 0x4060)
    assert struct.unpack_from('<IIQ', m, 0x4060 + 0x20) == (0xFFFFFFFF, 0, 0xCA7D21F2931E0000)
    # Original little-endian bytes00001E93F2217DCA, selected hash64CA7D21F2931E0000.
    expected = {
        0x188392D: 'mov dword ptr [rbx + 0x48], eax',
        0x1883938: 'mov dword ptr [rcx + rbx + 0x50], eax',
        0xCD2BC3: 'mov rdi, qword ptr [rsi + 0x90]',
        0xCD2C32: 'lea rdx, [r15 + 8]',
        0xCD2C36: 'add rdx, rsi',
        0xCD2C46: 'call 0x141aafe3e',
        0x662217: 'mov rcx, qword ptr [rip + 0x2432712]',
        0x662221: 'mov rdx, qword ptr [rip + 0x2432e38]',
        0x662236: 'call 0x140cd28b0',
        0xBE6DAE: 'call 0x140bdff90',
        0xBD1A3D: 'mov eax, dword ptr [rdi + 0xf0]',
        0xBD1A43: 'mov dword ptr [rbx + 0x190], eax',
        0xBD1A49: 'movss xmm1, dword ptr [rdi + 0x180]',
        0xBD1A77: 'movss dword ptr [rbx + 0x194], xmm2',
        0xBE03C6: 'movss xmm0, dword ptr [r14 + 0x28]',
        0xBE03CC: 'mulss xmm0, dword ptr [rsi + 0x190]',
        0xBE03DF: 'movss xmm2, dword ptr [r15 + 0xf4]',
        0xBE03E8: 'movss xmm1, dword ptr [r14 + 0x2c]',
        0xBE03EE: 'call 0x1410d39f0',
        0xBE040B: 'mulss xmm0, dword ptr [rsi + 0x190]',
        0xBE0432: 'movss xmm1, dword ptr [r14 + 0x30]',
        0xBE0438: 'mulss xmm1, dword ptr [rsi + 0x194]',
        0xBE0A39: 'movss dword ptr [rsi + 0x18c], xmm7',
        0xBE0AC2: 'movss xmm7, dword ptr [rsi + 0x18c]',
        0xBE0ACA: 'mulss xmm7, dword ptr [rsi + 0x190]',
        0xBE0B5F: 'mulps xmm5, xmmword ptr [rbp]',
        0xBE0B8B: 'movups xmmword ptr [r14 + 0x40], xmm5',
        0xBD9376: 'movss xmm7, dword ptr [r15 + 0x194]',
        0xBD93EB: 'mulss xmm2, dword ptr [rax]',
        0xBD940B: 'mulss xmm2, xmm7',
        0xBD9425: 'mulss xmm2, xmm11',
        0xBD9438: 'mulps xmm10, xmm0',
        0xBD9440: 'addps xmm10, xmm8',
        0xBD9444: 'addps xmm12, xmm10',
        0xBD9448: 'mulps xmm12, xmmword ptr [rip + 0x2456570]',
        0xBD9548: 'mulss xmm6, xmm5',
        0xBD9553: 'mulps xmm0, xmm12',
    }
    instructions = []
    for at, text in expected.items():
        i = next(n.md.disasm(n.image[at:at+16], BASE + at, count=1))
        assert i.mnemonic + ' ' + i.op_str == text, (hex(at), i.mnemonic, i.op_str)
        instructions.append(dict(rva=f'{at:08X}', instruction=text, bytes=i.bytes.hex()))
    for start, literal, destination, bits in [
        (0x39820, 0x21D61F0, 0x302F9C0, 0x3F000000),
        (0x46CF0, 0x2248B20, 0x335C690, 0x461C3C00),
    ]:
        rows = list(n.md.disasm(n.image[start:start+15], BASE+start))
        assert [i.mnemonic for i in rows] == ['movaps', 'movaps', 'ret']
        assert rows[0].address + rows[0].size + rows[0].operands[1].mem.disp == BASE + literal
        assert rows[1].address + rows[1].size + rows[1].operands[0].mem.disp == BASE + destination
        assert struct.unpack_from('<4I', n.image, literal) == (bits,) * 4
    return dict(
        schema=1, inventory_hash=852252789, source_wrapper='80C38BC4', source_controller='80C38B8F',
        native_image_sha256=n.sha256, controller_source=pin(source), modifier_source=pin(modifier),
        selected_modifier=dict(local='CE3240C0', row=31, schema='80803685', definition_offset=0x4060,
            projectile_hash64='CA7D21F2931E0000', wrapper='80C38BC4',
            callback='18836A0 selected3685 ->output48/50; actual34B1 creator662F20 ->661FA0 ->29C1 ->BE6CD0 ->BDFF90'),
        source_definition=dict(schema='80802AA1', offset=definition,
            initial_speed_bits='42400000', initial_speed_source_units_per_second=48.0,
            request_lerp_weight_bits='3F800000', gravity_scale_bits='3F8CCCCD', gravity_scale=1.100000023841858,
            speed_equation='F0 * request28 * lerp(1,request2C,F4) * runtime18C'),
        creation_request=dict(schema='808029C1', file_offset=request, copy_bytes=size,
            declared_native_value_size=176, raw_hex=b[request:request+size].hex(),
            speed_multiplier_offset=0x28, speed_lerp_input_offset=0x2C, gravity_multiplier_offset=0x30,
            copy_reader='CD28B0: componentresource90 size; componentresource8 relative template ->CD2C46 memcpy. Actual frozen resource template, never offline dynamic storage.',
            selected_creator_overwrites='661FA0 writes owner10, optional14/18 and41/A4; no writer to28/2C/30 before641D60 activation.',
            existing_override_boundary='CD28B0 can return an existing matching override. This MC basic bridge creates no native29C1 override nodes.'),
        authority_velocity_feature=dict(policy='MC_NO_NATIVE_AUTHORITY_VELOCITY_FEATURE',
            selected_multiplier=1.0,
            reader='BE029D initializesxmm7=1; BE09ED context3C; absent160owner ->BA3220 feature lookup; only17746A0 true and feature8>0 replaces it; BE0A39 writes18C.',
            native_live_feature_recovered=False, reason='MC GuardianSkillProjectileEntity does not instantiate that native actor-feature registry. Preserve the actual absent-feature fallback, not an unknown input filled1.'),
        gravity=dict(native_global_acceleration_recovered=False,
            native_reader='BD9376 runtime194; target160bit7 selectsA38680 config20 or1C; config0 multiplication;194; actualstepdt; down-axis velocity addition.',
            host_policy='MC_HOST_ACCELERATION_IN_SOURCE_UNITS_PER_SECOND_SQUARED',
            host_source_units_per_second_squared=9.80665,
            equation='hostAcceleration * sourceGravityScale * request30 / (MC_TICKS_PER_SECOND^2 * SOURCE_UNITS_PER_BLOCK)',
            source_scale_is_acceleration=False),
        mc_policy=dict(ticks_per_second=20,
            integration='NATIVE_TRAPEZOIDAL_POSITION_ON_MC_20HZ_STEP',
            native_integration='BD9444/48 (oldVelocity+newVelocity)*initializedHalf; BD9548/9553 timesstepdt forposition. This equation is used at the explicit MC20Hz step; native optional forces/progress drag and global acceleration remain separate.',
            optional_progress_drag='Originalrequest41 ->BE057F instance1E1; template41=0, creator6626D7 can overwrite frommain283. 662D1E writerinput+8 remains a separate live-input boundary; MC does not submit this native steering/progress state.',
            native_motion_hooks='Optional BD8F80 context10/18/20/28 native motion callbacks remain separate; no complete native physics-runtime claim.'),
        immutable_initializers=dict(half=dict(initializer='00039820', literal='021D61F0', destination='0302F9C0', value=0.5),
            speed_cap=dict(initializer='00046CF0', literal='02248B20', destination='0335C690', value=9999.0, baseline48_capped=False)),
        instructions=instructions)


JAVA_TEXT = '''package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonParser;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/** Selected C38B8F/29C1 source baseline. Native gravity is a scale; the
 * acceleration, absent native actor feature and MC tick integrator are adapters. */
public final class NativeThrowingHammerSourceMotion {
    private record Source(double speed,double gravityScale,double speedMultiplier,
                          double lerpInput,double gravityMultiplier,double hostAcceleration) {}
    private static final Source SOURCE=load();
    public static double initialSpeedBlocksPerTick(){
        return NativeSkillMetric.blocks(SOURCE.speed*SOURCE.speedMultiplier*SOURCE.lerpInput)/20.0;
    }
    public static double hostGravityBlocksPerTickSquared(){
        return NativeSkillMetric.blocks(SOURCE.hostAcceleration*SOURCE.gravityScale*SOURCE.gravityMultiplier)/400.0;
    }
    private static Source load(){
        try(var stream=NativeThrowingHammerSourceMotion.class.getResourceAsStream("/data/destiny2mod/native_throwing_hammer_source_motion.json")){
            if(stream==null)throw new IllegalStateException("Missing Throwing Hammer source motion");
            var root=JsonParser.parseString(new String(stream.readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject();
            if(root.get("schema").getAsInt()!=1||root.get("inventory_hash").getAsLong()!=852252789L
                ||!root.get("source_wrapper").getAsString().equals("80C38BC4")
                ||!root.get("source_controller").getAsString().equals("80C38B8F"))throw new IllegalStateException("Changed Hammer motion owner");
            var source=root.getAsJsonObject("source_definition");
            if(!source.get("schema").getAsString().equals("80802AA1")||source.get("offset").getAsInt()!=0x1360
                ||!source.get("initial_speed_bits").getAsString().equals("42400000")
                ||!source.get("request_lerp_weight_bits").getAsString().equals("3F800000")
                ||!source.get("gravity_scale_bits").getAsString().equals("3F8CCCCD"))throw new IllegalStateException("Changed Hammer source motion fields");
            var request=root.getAsJsonObject("creation_request");
            byte[] bytes=HexFormat.of().parseHex(request.get("raw_hex").getAsString());
            if(!request.get("schema").getAsString().equals("808029C1")||request.get("file_offset").getAsInt()!=0xB0
                ||request.get("copy_bytes").getAsInt()!=188||bytes.length!=188)throw new IllegalStateException("Changed actual Hammer creation template");
            var raw=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            if(raw.getInt(0x28)!=0x3F800000||raw.getInt(0x2C)!=0x3F800000||raw.getInt(0x30)!=0x3F800000)
                throw new IllegalStateException("Unbound Hammer creation multiplier");
            var authority=root.getAsJsonObject("authority_velocity_feature");
            var gravity=root.getAsJsonObject("gravity");
            var mc=root.getAsJsonObject("mc_policy");
            if(!authority.get("policy").getAsString().equals("MC_NO_NATIVE_AUTHORITY_VELOCITY_FEATURE")
                ||authority.get("selected_multiplier").getAsDouble()!=1||authority.get("native_live_feature_recovered").getAsBoolean()
                ||gravity.get("native_global_acceleration_recovered").getAsBoolean()
                ||!gravity.get("host_policy").getAsString().equals("MC_HOST_ACCELERATION_IN_SOURCE_UNITS_PER_SECOND_SQUARED")
                ||gravity.get("host_source_units_per_second_squared").getAsDouble()!=9.80665
                ||gravity.get("source_scale_is_acceleration").getAsBoolean()||mc.get("ticks_per_second").getAsInt()!=20
                ||!mc.get("integration").getAsString().equals("NATIVE_TRAPEZOIDAL_POSITION_ON_MC_20HZ_STEP"))
                throw new IllegalStateException("Unrecorded Hammer host motion policy");
            return new Source(Float.intBitsToFloat(0x42400000),Float.intBitsToFloat(0x3F8CCCCD),
                raw.getFloat(0x28),raw.getFloat(0x2C),raw.getFloat(0x30),gravity.get("host_source_units_per_second_squared").getAsDouble());
        }catch(java.io.IOException|RuntimeException error){throw new IllegalStateException("Cannot bind selected Throwing Hammer baseline motion",error);}
    }
    private NativeThrowingHammerSourceMotion(){}
}
'''


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--destination-root',type=Path,default=ROOT)
    ap.add_argument('--check',action='store_true'); args=ap.parse_args()
    payload=(json.dumps(produce(),ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
    for relative,content in [(DATA,payload),(JAVA,JAVA_TEXT.encode('utf8'))]:
        p=args.destination_root/relative
        if args.check:
            assert p.read_bytes()==content, f'Stale source motion output: {p}'
        else:p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(content)
        print(pin(p))


if __name__=='__main__':main()
