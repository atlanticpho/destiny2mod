package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.google.gson.JsonObject;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Per-allocation MC transport for the mode-1 targets used by Arc slide actions.
 * Definition fields come from 80802AA1 and 808029C1 during asset conversion.
 * Counts advance at the effect simulation rate. MC supplies terrain contact and
 * the gravity constant, independent of the server's melee damage decisions. */
final class ArcAspectTarget {
    record Source(int terminal,float speed,float gravity,float hold,float limit,int count) {
        static Source read(JsonObject row)throws IOException{
            if(!row.has("motion"))return null;
            var m=row.getAsJsonObject("motion");
            var source=new Source(Integer.parseUnsignedInt(m.get("terminal").getAsString(),16),
                    m.get("speed").getAsFloat(),m.get("gravity").getAsFloat(),
                    m.get("hold").getAsFloat(),m.get("limit").getAsFloat(),m.get("count").getAsInt());

            return source;
        }
    }
    final Source source;
    final int seed;
    private final double gravity;
    Vec3 point;
    private Vec3 velocity;
    private int updates;
    private float elapsed, contactAge;
    private boolean grounded;

    ArcAspectTarget(Source source,int seed,Vec3 point,Vec3 forward){
        this.source=source;
        this.seed=seed;
        this.point=point;
        velocity=forward.normalize().scale(NativeSkillMetric.blocks(source.speed));
        gravity=NativeSkillMetric.blocks(source.gravity*NativeSkillMetric.HOST_ACCELERATION);
    }

    boolean advance(Entity owner,float dt){
        updates++;
        elapsed+=dt;
        if(grounded)contactAge+=dt;
        else{
            Vec3 to=point.add(velocity.scale(dt)).add(0,-.5*gravity*dt*dt,0);
            var hit=owner.level().clip(new ClipContext(point,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));
            if(hit.getType()==HitResult.Type.BLOCK){
                point=hit.getLocation();
                grounded=true;
            }else{
                point=to;
                velocity=velocity.add(0,-gravity*dt,0);
            }
        }
        // +74 selects a count when present, otherwise +70 supplies the age limit.
        // For the paired actors +64/+68/+6C all encode 0.5s. MC uses this
        // as a contact hold. The original contact response is not reproduced.
        return (source.count>=0?updates>=source.count:elapsed>=source.limit)
                ||grounded&&contactAge>=source.hold;
    }
}
