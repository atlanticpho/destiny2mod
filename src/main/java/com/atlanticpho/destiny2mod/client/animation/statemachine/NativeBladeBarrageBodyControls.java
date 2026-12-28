package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import org.joml.Quaternionf;

/** Blade's own AD86 controls, complete current rig/default chains, and the
 * existing source Hand semantic basis. No Golden control curve/contact enters. */
public final class NativeBladeBarrageBodyControls {
    public record Sample(double[][] primary,double[][] completed,Map<String,float[]> channels) {}
    private final NativeCurrentBodyRig rig;
    private final NativeCurrentBodyAuxiliary auxiliary;
    private final NativeCurrentBodyRetarget mapper;
    private final NativeBladeBarrageBodyPose bodyPose;
    private final NativeControlClip clip;
    private final int accepted,frames,weaponParent;
    private record Hand(String arm,String joint,String rotation,int bone,Quaternionf semantic,Quaternionf geometry){}
    private final List<Hand> hands;
    private final Quaternionf basis;
    public NativeBladeBarrageBodyControls(JsonObject source){
        var schema=source.getAsJsonObject("rig");rig=NativeCurrentBodyRig.fromJson(schema);auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        weaponParent=source.get("weapon_parent").getAsInt();double[] locator=new double[8];for(int i=0;i<8;i++)locator[i]=source.getAsJsonArray("weapon_locator").get(i).getAsDouble();
        mapper=new NativeCurrentBodyRetarget(schema,weaponParent,locator);bodyPose=new NativeBladeBarrageBodyPose(schema);var data=source.getAsJsonObject("curve");clip=new NativeControlClip(data);
        accepted=data.get("accepted_controls").getAsInt();frames=data.get("source_frames").getAsInt();
        basis=quaternion(source,"source_to_MC_basis_quaternion");
        var bindings=new Hand[rig.boneCount()];
        for(var item:source.getAsJsonArray("hands")){
            var row=item.getAsJsonObject();
            int bone=row.get("bone").getAsInt();
            String side=row.get("side").getAsString();
            bindings[bone]=new Hand(side+"Arm.rotation",side+"Arm.joint_rotation",side+"Hand.rotation",bone,quaternion(row,"semantic_basis"),quaternion(row,"MC_geometry"));
        }
        hands=java.util.Arrays.stream(bindings).filter(java.util.Objects::nonNull).toList();
    }
    public Sample sample(float elapsedTicks,float[] actualDirection){
        if(!Float.isFinite(elapsedTicks)||actualDirection.length!=4)throw new IllegalArgumentException("Actual Blade time/direction required");
        float phase=frames<=1?0:Math.clamp(elapsedTicks*1.5f/(frames-1),0,1);
        var controls=NativeControlCompositor.composeCurrent(rig.rest(),List.of(new NativeControlCompositor.Layer(0,1,List.of(new NativeControlCompositor.Source(clip.sample(phase,accepted),1)))));
        var primary=rig.evaluate(controls,actualDirection,actualDirection);var completed=auxiliary.evaluate(primary,weaponParent);
        var channels=mapper.map(completed,false);
        var world=new Quaternionf();
        for(var hand:hands){
            var lower=rotation(channels.get(hand.arm())).mul(rotation(channels.get(hand.joint())));
            var nativeHand=completed[hand.bone()];world.set((float)nativeHand[0],(float)nativeHand[1],(float)nativeHand[2],(float)nativeHand[3]);
            basis.mul(world,world).mul(hand.semantic());
            var local=lower.invert().mul(world).mul(hand.geometry()).normalize();
            double x=local.x,y=local.y,z=local.z,w=local.w;
            channels.put(hand.rotation(),new float[]{(float)Math.toDegrees(Math.atan2(2*(w*x+y*z),1-2*(x*x+y*y))),
                (float)Math.toDegrees(Math.asin(Math.clamp(2*(w*y-z*x),-1,1))),
                (float)Math.toDegrees(Math.atan2(2*(w*z+x*y),1-2*(y*y+z*z)))});
        }
        return new Sample(primary,completed,bodyPose.retarget(completed,channels));
    }
    public Map<String,Object> evidence(Sample actual,Map<String,float[]> displayed){return bodyPose.evidence(actual.completed(),displayed);}
    public Map<String,Object> evidence(double[][] completed,Map<String,float[]> displayed){return bodyPose.evidence(completed,displayed);}
    private static Quaternionf rotation(float[] angles){return new Quaternionf().rotationZYX((float)Math.toRadians(angles[2]),(float)Math.toRadians(angles[1]),(float)Math.toRadians(angles[0]));}
    private static Quaternionf quaternion(JsonObject row,String key){var a=row.getAsJsonArray(key);return new Quaternionf(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat(),a.get(3).getAsFloat());}
}
