package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.phys.Vec3;

/** OriginalCD4510 glide math in source world space: X/Y horizontal,
 * Z up, distance/second. Source80A5B926 ->35F8#6 ->664F90
 * exposes the selected35A5/base3598 block through2BC8/CD50A0/CD5370.
 * Host world gravity, axis/units, moving platforms and fixed step are inputs;
 * their MC values are not claimed to be recovered D2 world configuration. */
public final class NativeWarlockGlidePhysics {
    public record Parameters(float forwardSpeed,float reverseSpeed,float lateralSpeed,float verticalSoftCap,
        float sourceField4,float acceleration,float signedSlowAcceleration,float capRecoveryAcceleration,
        float momentumTurnPerSecond,float fallingGravityScale,float risingGravityScale,
        float fastFallThreshold,float fastFallCatchUp,float ascentHeight,float gravityRestoreLerp) {}
    public record Step(double x,double y,double z,float gravityScale) {
        public Vec3 velocity(){return new Vec3(x/20,z/20,y/20);}
    }

    private static final float ANGLE=Float.intBitsToFloat(0x3c8efa35);
    static it.unimi.dsi.fastutil.longs.Long2ObjectMap<Parameters> loadDefinitions(GuardianAdditionalComponents.Inputs inputs) throws java.io.IOException {
        var doc=inputs.json("/data/destiny2mod/warlock_glide_parameters.json");
        var base=doc.getAsJsonArray("base");
        var rows=doc.getAsJsonArray("owners");
        var owners=new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<Parameters>(rows.size());
        var modifiers=doc.getAsJsonObject("modifiers");
        var profiles=new java.util.HashMap<String,Parameters>(modifiers.size());
        for(var row:modifiers.entrySet())
            profiles.put(row.getKey(),selected(base,row.getValue().getAsJsonArray()));
        for(var value:rows){
            var owner=value.getAsJsonObject();
            owners.put(owner.get("inventory").getAsLong(),profiles.get(owner.get("key").getAsString()));
        }
        return owners;
    }

    public static Parameters parameters(long inventoryHash){
        return GuardianSkillDefinitions.additionalComponents().glides().get(inventoryHash);
    }

    private static float selected(com.google.gson.JsonArray original,com.google.gson.JsonArray modifier,int i){
        // Both original667580 and65E410 convert their own field8 before
        // multiplying. Keep those distinct rounded source operations.
        float base=original.get(i).getAsFloat();
        float factor=modifier.get(i).getAsFloat();
        if(i==8){base*=ANGLE;factor*=ANGLE;}
        return base*factor;
    }
    private static Parameters selected(com.google.gson.JsonArray b,com.google.gson.JsonArray m){
        return new Parameters(selected(b,m,0),selected(b,m,1),selected(b,m,2),selected(b,m,3),selected(b,m,4),
            selected(b,m,5),selected(b,m,6),selected(b,m,7),selected(b,m,8),selected(b,m,9),
            selected(b,m,10),selected(b,m,11),selected(b,m,12),selected(b,m,13),selected(b,m,14));
    }

    /** CD50A0 compares actual world up velocity, before any first-step catch. */
    public static boolean catchesFastFall(Parameters p,double actualUpPerSecond){
        return (float)actualUpPerSecond < -p.fastFallThreshold();
    }

    public static Step step(Parameters p,NativeWarlockSuperMovement.Tuning tuning,
                            double vx,double vy,double vz,double headingRadians,double forwardInput,double lateralInput,
            Vec3 carriedTargetVelocity,float dt,float heightGainFromStart,float previousGravityScale,
            float gravityDown,float worldAscendingGravityScale,float worldFallingGravityScale,boolean catchFirstStep){
        double headingCos=Math.cos(headingRadians),headingSin=Math.sin(headingRadians);
        double x=vx*headingCos+vy*headingSin;
        double y=vy*headingCos-vx*headingSin;
        double carryX=carriedTargetVelocity.x*headingCos+carriedTargetVelocity.y*headingSin;
        double carryY=carriedTargetVelocity.y*headingCos-carriedTargetVelocity.x*headingSin;
        float forwardSpeed=forwardInput>=0?p.forwardSpeed():p.reverseSpeed();
        float lateralSpeed=p.lateralSpeed(),acceleration=p.acceleration(),slow=p.signedSlowAcceleration();
        // Keep the same float rounding as the paid Daybreak parameters, before integration.
        if(tuning!=null){
            forwardSpeed*=tuning.glideCapScale();
            lateralSpeed*=tuning.glideCapScale();
            acceleration*=tuning.glideControlScale();
            slow*=tuning.glideControlScale();
        }
        double horizontalSpeed=Math.hypot(x,y);
        double capX=horizontalSpeed==0?0:x/horizontalSpeed*forwardSpeed;
        double capY=horizontalSpeed==0?0:y/horizontalSpeed*lateralSpeed;
        // CD4A6F..4AC8: the slower negative-component rate is selected only
        // when both source capped-velocity differences are within1e-4.
        double negativeRate=Math.abs(x-capX)<=1.0e-4&&Math.abs(y-capY)<=1.0e-4
            ?slow:acceleration;
        double dx=forwardInput*forwardSpeed+carryX-x;
        double dy=lateralInput*lateralSpeed+carryY-y;
        double difference=Math.hypot(dx,dy),ax=0,ay=0;
        if(difference!=0){
            ax=dx/difference*Math.min(difference,(dx>0?acceleration:negativeRate)*dt);
            ay=dy/difference*Math.min(difference,(dy>0?acceleration:negativeRate)*dt);
        }
        double angle=y==0?(x<0?Math.PI:0):Math.atan2(y,x);
        double turn=Math.clamp(angle,-p.momentumTurnPerSecond()*dt,p.momentumTurnPerSecond()*dt);
        double cosine=Math.cos(turn),sine=Math.sin(turn);
        double localX=x*cosine+y*sine+ax,localY=y*cosine-x*sine+ay;
        double nextX=localX*headingCos-localY*headingSin,nextY=localX*headingSin+localY*headingCos;
        if(catchFirstStep){
            // Original first-step branch skips gravity and cap recovery.
            return new Step(nextX,nextY,p.fastFallCatchUp(),previousGravityScale);
        }
        boolean rising=vz>=0;
        float gravityScale=rising?p.risingGravityScale():p.fallingGravityScale();
        if(vz>0&&p.ascentHeight()>0&&heightGainFromStart>=p.ascentHeight())
            gravityScale=previousGravityScale+(1-previousGravityScale)*p.gravityRestoreLerp();
        double up=vz-gravityDown*(rising?worldAscendingGravityScale:worldFallingGravityScale)*dt*gravityScale;
        double recovery=p.capRecoveryAcceleration()*dt;
        // CD4F3D..4F5A masks the recovery vector to worldZ. Although the
        // following SSE clamp builds all three bounds, X/Y recovery is zero.
        up=softCap(up,-p.verticalSoftCap(),p.verticalSoftCap(),recovery);
        return new Step(nextX,nextY,up,gravityScale);
    }

    private static double softCap(double velocity,double low,double high,double recovery){
        return velocity+Math.clamp(Math.clamp(velocity,low,high)-velocity,-recovery,recovery);
    }

    private NativeWarlockGlidePhysics(){}
}
