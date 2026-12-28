package com.atlanticpho.destiny2mod.ability;

import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Physical MC inputs to the original Swarm selector. MC actors have no
 * native actor+3C handle or977A tag component. Their body centre is the MC
 * targeting sample; it is not claimed to be Destiny's authored3904 parts. */
public final class NativeSwarmMcTargets implements NativeSwarmTargeting.World<LivingEntity> {
    private static final NativeSwarmSourceTargeting.Facts BASIC_ACTOR=new NativeSwarmSourceTargeting.Facts(){
        public boolean kindMask(int mask){
            // Partial evaluation over the source's entire basic actor-kind
            // domain. Never invent a native category number for an MC mob.
            if(mask==0x1fffffff)return true;
            throw new IllegalStateException("No native category mapping for MC actor mask "+mask);
        }
        public boolean hasField3c(){return false;}
        public boolean requiredTags(){return false;} // Actual optional component absent.
        public boolean ownerReference0(){throw new IllegalStateException("Unselected native owner predicate requires real context");}
    };
    private final ServerPlayer owner;
    private final Vec3 origin;
    public NativeSwarmMcTargets(ServerPlayer owner,Vec3 origin){this.owner=owner;this.origin=origin;}
    public static Vec3 sample(LivingEntity actor){return actor.getBoundingBox().getCenter();}
    @Override public boolean validRetainedTarget(LivingEntity actor){
        return actor.level()==owner.level()&&!actor.isRemoved()&&MeleeCombat.enemy(owner,actor)&&actor.canBeHitByProjectile();
    }
    @Override public Iterable<NativeSwarmTargeting.Candidate<LivingEntity>> sphere(float sourceRadius){
        var result=new ArrayList<NativeSwarmTargeting.Candidate<LivingEntity>>();
        collect(sourceRadius,result,false);
        return result;
    }
    @Override public void collect(float sourceRadius,ArrayList<NativeSwarmTargeting.Candidate<LivingEntity>> result){
        collect(sourceRadius,result,true);
    }
    private void collect(float sourceRadius,ArrayList<NativeSwarmTargeting.Candidate<LivingEntity>> result,boolean ranked){
        double radius=sourceRadius/NativeSwarmMcMotion.SOURCE_UNITS_PER_BLOCK;
        double diameter=2d*radius;
        for(var actor:owner.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(origin,diameter,diameter,diameter),this::validRetainedTarget)){
            var b=actor.getBoundingBox();
            double x=Math.clamp(origin.x,b.minX,b.maxX),y=Math.clamp(origin.y,b.minY,b.maxY),z=Math.clamp(origin.z,b.minZ,b.maxZ);
            if(origin.distanceToSqr(x,y,z)>radius*radius)continue;
            var candidate=new NativeSwarmTargeting.Candidate<>(actor,(float)origin.distanceTo(sample(actor))*NativeSwarmMcMotion.SOURCE_UNITS_PER_BLOCK,BASIC_ACTOR);
            if(!ranked||NativeSwarmTargeting.admitted(candidate))result.add(candidate);
        }

    }
    @Override public boolean reachable(NativeSwarmTargeting.Candidate<LivingEntity> c){
        // BBA70 final acceptance happens after ranking. MC collider and
        // barricade planes supply the selected world's reachability test.
        return MeleeCombat.visible(owner,origin,sample(c.actor()));
    }
    public static double radiusBlocks(){return NativeSkillMetric.blocks((double)(NativeSwarmSourceTargeting.RADIUS*NativeSwarmSourceTargeting.QUERY_SCALE));}
}
