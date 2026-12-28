package com.atlanticpho.destiny2mod.client.sanctuary;

import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Independent source-axis and reference-lens checks; no claim of Minecraft rendering or visual acceptance. */
public final class SanctuaryVendorCameraChecks {
    private static int reads;
    private static double maxAxisError;
    private static ResourceManager resource(byte[] data) {
        return (ResourceManager) Proxy.newProxyInstance(ResourceManager.class.getClassLoader(), new Class<?>[]{ResourceManager.class},
                (proxy, method, args) -> {
                    if (!method.getName().equals("getResourceOrThrow")) throw new AssertionError(method);
                    if (!args[0].toString().equals("destiny2mod:sanctuary/vendor_camera.json")) throw new AssertionError(args[0]);
                    return new Resource(null, () -> { reads++; return new ByteArrayInputStream(data); });
                });
    }
    private static void near(double actual, double expected) {
        if (Math.abs(actual - expected) > 2e-6) throw new AssertionError(actual + " != " + expected);
    }
    private static void near(Vec3 actual, Vec3 expected) {
        near(actual.x, expected.x); near(actual.y, expected.y); near(actual.z, expected.z);
    }
    private static void axis(Vec3 actual, Vec3 expected) {
        double error=actual.distanceTo(expected);maxAxisError=Math.max(maxAxisError,error);
        // Camera's float quaternion -> YXZ degrees -> float quaternion round trip.
        if(error>2e-5)throw new AssertionError("Camera axis error="+error);
    }
    private static Vec3 converted(Vec3 source, double angle) {
        // Independently expand C and the renderer Y rotation (not the production quaternion conversion).
        double x=-source.y, y=source.z, z=-source.x;
        return new Vec3(Math.cos(angle)*x + Math.sin(angle)*z, y, -Math.sin(angle)*x + Math.cos(angle)*z);
    }
    public static void main(String[] args) throws Exception {
        byte[] bytes=Files.readAllBytes(Path.of(args[0]));
        var data=JsonParser.parseString(new String(bytes,StandardCharsets.UTF_8)).getAsJsonObject();
        var loader=new SanctuaryVendorCameraAssets();
        var manager=resource(bytes);
        var prepared=loader.prepare(manager, InactiveProfiler.INSTANCE);
        loader.apply(prepared,manager,InactiveProfiler.INSTANCE);
        var proofs=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject().getAsJsonArray("rows");
        int cases=0;
        for(var raw:data.getAsJsonArray("vendors")) {
            var row=raw.getAsJsonObject(); String id=row.get("id").getAsString();
            var profile=SanctuaryVendorCameraAssets.get(id);var qts=row.getAsJsonArray("local_qts");
            var sourceRotation=new Quaternionf(qts.get(0).getAsFloat(),qts.get(1).getAsFloat(),qts.get(2).getAsFloat(),qts.get(3).getAsFloat()).normalize();
            var adapter=row.getAsJsonObject("mc_adapter");double scale=adapter.get("blocks_per_source_unit").getAsDouble();
            double origin=adapter.get("vertical_origin_blocks").getAsDouble();
            var from=adapter.getAsJsonArray("source_height_bounds");var to=adapter.getAsJsonArray("mc_height_bounds");
            for(int i=0;i<2;i++) near(from.get(i).getAsDouble()*scale+origin,to.get(i).getAsDouble());
            for(var proof:proofs) if(proof.getAsJsonObject().get("npc").getAsString().equals(id))
                near(Math.toRadians(profile.verticalDegrees()),proof.getAsJsonObject().get("native_vertical").getAsDouble());
            for(float yaw:new float[]{-180,0,90,179}) for(Vec3 feet:new Vec3[]{Vec3.ZERO,new Vec3(120,80,-75)}) {
                double angle=Math.toRadians(180-yaw);
                var actual=SanctuaryVendorInteraction.transform(profile,feet,yaw);
                var translation=new Vec3(qts.get(4).getAsDouble(),qts.get(5).getAsDouble(),qts.get(6).getAsDouble());
                near(actual.position(),feet.add(converted(translation,angle).scale(scale)).add(0,origin,0));
                var mcRotation=new Quaternionf().rotationYXZ((float)Math.PI-actual.yaw()*(float)(Math.PI/180),
                        -actual.pitch()*(float)(Math.PI/180),-actual.roll()*(float)(Math.PI/180));
                var sourceForward=sourceRotation.transform(new Vector3f(1,0,0));
                var sourceUp=sourceRotation.transform(new Vector3f(0,0,1));
                axis(new Vec3(mcRotation.transform(new Vector3f(0,0,-1))),converted(new Vec3(sourceForward),angle));
                axis(new Vec3(mcRotation.transform(new Vector3f(0,1,0))),converted(new Vec3(sourceUp),angle));
                cases++;
            }
        }
        if(reads!=1)throw new AssertionError("Frame transforms performed resource I/O");
        var previous=SanctuaryVendorCameraAssets.get("zavala");
        var invalid=data.deepCopy();invalid.getAsJsonArray("vendors").get(0).getAsJsonObject().getAsJsonArray("local_qts").set(3,new com.google.gson.JsonPrimitive(4));
        try { loader.prepare(resource(invalid.toString().getBytes(StandardCharsets.UTF_8)),InactiveProfiler.INSTANCE);throw new AssertionError("Invalid source quaternion accepted"); }
        catch(IllegalArgumentException expected) {}
        if(SanctuaryVendorCameraAssets.get("zavala")!=previous)throw new AssertionError("Failed prepare damaged installed resource version");
        var replacement=loader.prepare(manager,InactiveProfiler.INSTANCE);loader.apply(replacement,manager,InactiveProfiler.INSTANCE);
        if(SanctuaryVendorCameraAssets.get("zavala")==previous)throw new AssertionError("Reload did not publish new resource version");
        System.out.println("PASS vendor camera: "+prepared.size()+" source profiles, "+cases+" source/world axis cases, max_axis_error="+maxAxisError
                +", original projection comparisons, prepare/apply ownership. No live rendering.");
    }
}
