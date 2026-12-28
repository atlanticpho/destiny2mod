package com.atlanticpho.destiny2mod.ability;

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
            var root=JsonParser.parseReader(new java.io.InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            var source=root.getAsJsonObject("source_definition");
            var request=root.getAsJsonObject("creation_request");
            byte[] bytes=HexFormat.of().parseHex(request.get("raw_hex").getAsString());
            var raw=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            var gravity=root.getAsJsonObject("gravity");
            return new Source(source.get("initial_speed_source_units_per_second").getAsFloat(),source.get("gravity_scale").getAsFloat(),
                raw.getFloat(0x28),raw.getFloat(0x2C),raw.getFloat(0x30),gravity.get("host_source_units_per_second_squared").getAsDouble());
        }catch(java.io.IOException|RuntimeException error){throw new IllegalStateException("Cannot bind selected Throwing Hammer baseline motion",error);}
    }
    private NativeThrowingHammerSourceMotion(){}
}
