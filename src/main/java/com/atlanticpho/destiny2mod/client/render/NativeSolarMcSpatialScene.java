package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Actual MC world collision inputs for the source Work29 query/filter. Unregistered. */
final class NativeSolarMcSpatialScene implements NativeSolarWork29SpatialFilter.Scene {
    /** Scene adapter publishes the original layers and live actor bits explicitly. */
    record Collider(int entity2C,int sourceCollisionLayers,BooleanSupplier disabled288,
                    IntSupplier originalType8,BooleanSupplier excluded1743860,BooleanSupplier priority32a3680) {
        Collider {
            Objects.requireNonNull(disabled288);Objects.requireNonNull(originalType8);
            Objects.requireNonNull(excluded1743860);Objects.requireNonNull(priority32a3680);
        }
    }
    private final NativeSolarActorScene actors;
    private final Level level;
    private final Entity collisionContext;
    private final int solidBlockSourceLayers,fluidSourceLayers;
    private final Map<Integer,Collider> colliders=new LinkedHashMap<>();
    NativeSolarMcSpatialScene(NativeSolarActorScene actualActors,Level actualLevel,Entity actualCollisionContext,
                             int actualSolidBlockSourceLayers,int actualFluidSourceLayers) {
        actors=Objects.requireNonNull(actualActors);level=Objects.requireNonNull(actualLevel);
        collisionContext=Objects.requireNonNull(actualCollisionContext);
        if(collisionContext.level()!=level)throw new IllegalArgumentException("Collision context belongs to another MC level");
        solidBlockSourceLayers=actualSolidBlockSourceLayers;fluidSourceLayers=actualFluidSourceLayers;
    }
    void bindOriginalCollider(Collider actual) {
        Entity entity=Objects.requireNonNull(actors.originalMcColliderForEntity(actual.entity2C()),"Bind the shared actual MC collider first");
        if(entity.level()!=level||colliders.putIfAbsent(actual.entity2C(),actual)!=null)
            throw new IllegalArgumentException("Duplicate collider or different actual MC world");
    }
    void retireOriginalCollider(int entity2C) { colliders.remove(entity2C); }
    int originalType8(int entity2C) { return require(entity2C).originalType8().getAsInt()&255; }
    boolean excludedOriginal1743860(int entity2C) { return require(entity2C).excluded1743860().getAsBoolean(); }
    boolean originalPriority32a3680(int entity2C) { return require(entity2C).priority32a3680().getAsBoolean(); }

    /** MC broadphase order is retained as the actual scene input; source reordering happens afterward. */
    List<Integer> queryOriginalSphere(float[] sourceCenter,float sourceRadius,int mask,int capacity) {
        if(capacity<0)throw new IllegalArgumentException();
        Vec3 center=source(sourceCenter),mcCenter=actors.sourceSpace().positionToMc(center);
        // The shared space can permute or rotate axes. Transform all eight source bounding corners.
        double minX=Double.POSITIVE_INFINITY,minY=minX,minZ=minX;
        double maxX=Double.NEGATIVE_INFINITY,maxY=maxX,maxZ=maxX;
        for(int x=-1;x<=1;x+=2)for(int y=-1;y<=1;y+=2)for(int z=-1;z<=1;z+=2) {
            Vec3 corner=actors.sourceSpace().positionToMc(center.add(x*sourceRadius,y*sourceRadius,z*sourceRadius));
            minX=Math.min(minX,corner.x);minY=Math.min(minY,corner.y);minZ=Math.min(minZ,corner.z);
            maxX=Math.max(maxX,corner.x);maxY=Math.max(maxY,corner.y);maxZ=Math.max(maxZ,corner.z);
        }
        List<Integer> result=new ArrayList<>();
        for(Entity entity:level.getEntities((Entity)null,new AABB(minX,minY,minZ,maxX,maxY,maxZ),e->!e.isRemoved())) {
            Integer target=admitted(entity,mask);if(target==null)continue;
            //1452CA0 copies the literal1FFFFFFF type mask to both parent/nonparent paths.
            if(((0x1fffffff>>>originalType8(Objects.requireNonNull(target)))&1)==0)continue;
            Vec3 nearest=actors.sourceSpace().positionFromMc(closest(entity.getBoundingBox(),mcCenter));
            if(nearest.distanceToSqr(center)>(double)sourceRadius*sourceRadius)continue;
            if(result.size()==capacity)break;
            result.add(target);
        }
        return List.copyOf(result);
    }
    @Override public float[] closestOriginal26eb50(int target,float[] origin) {
        Collider binding=colliders.get(target);
        if(binding==null||binding.disabled288().getAsBoolean())return null;
        Entity entity=actualEntity(binding);
        Vec3 mcOrigin=actors.sourceSpace().positionToMc(source(origin));
        return point(actors.sourceSpace().positionFromMc(closest(entity.getBoundingBox(),mcOrigin)));
    }
    @Override public float[] originalEntityPosition50(int target) {
        float[] original=actors.originalEntityPose(target).positionScale();
        return new float[]{original[0],original[1],original[2],1};
    }
    @Override public float[] originalTargetPosition2812a0(int target) {
        Collider binding=colliders.get(target);
        if(binding==null)return originalEntityPosition50(target);
        // MC's actual collision body is its AABB.2660A0 is a body position, not the closest-point query.
        return point(actors.sourceSpace().positionFromMc(actualEntity(binding).getBoundingBox().getCenter()));
    }
    @Override public NativeSolarWork29SpatialFilter.Hit castOriginal145cc40(NativeSolarWork29SpatialFilter.Ray request) {
        if(request.mode20()!=1||request.knownFlags28()!=0x07ffffff||request.valueFlags28()!=0x00ffffff)
            throw new IllegalArgumentException("Unrestored ray request mode");
        Vec3 from=actors.sourceSpace().positionToMc(source(request.from()));
        Vec3 to=actors.sourceSpace().positionToMc(source(request.to()));
        Vec3 delta=to.subtract(from),hitPoint=to,normal=Vec3.ZERO;
        double fraction=1.0;boolean hit=false;int sourceEntity=-1;
        boolean solid=(request.mask24()&solidBlockSourceLayers)!=0;
        boolean fluid=(request.mask24()&fluidSourceLayers)!=0;
        if(solid||fluid) {
            BlockHitResult block=solid?level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,
                    fluid?ClipContext.Fluid.ANY:ClipContext.Fluid.NONE,collisionContext)):clipFluids(from,to);
            if(block!=null&&block.getType()!=HitResult.Type.MISS) {
                hit=true;hitPoint=block.getLocation();fraction=fraction(from,delta,hitPoint);
                normal=new Vec3(block.getDirection().getStepX(),block.getDirection().getStepY(),block.getDirection().getStepZ());
            }
        }
        for(Entity entity:level.getEntities((Entity)null,new AABB(from,to),e->!e.isRemoved())) {
            Integer target=admitted(entity,request.mask24());if(target==null)continue;
            BoxHit candidate=clip(entity.getBoundingBox(),from,to);
            if(candidate==null||hit&&candidate.fraction()>=fraction)continue;
            fraction=candidate.fraction();normal=candidate.normal();hitPoint=from.add(delta.scale(fraction));hit=true;
            sourceEntity=target;
        }
        Vec3 sourceNormal=actors.sourceSpace().directionFromMc(normal);
        return new NativeSolarWork29SpatialFilter.Hit(hit,sourceEntity,
                point(actors.sourceSpace().positionFromMc(hitPoint)),
                new float[]{(float)sourceNormal.x,(float)sourceNormal.y,(float)sourceNormal.z,0},(float)fraction);
    }
    private BlockHitResult clipFluids(Vec3 from,Vec3 to) {
        BlockHitResult nearest=null;double distance=Double.POSITIVE_INFINITY;
        BlockPos low=BlockPos.containing(Math.min(from.x,to.x),Math.min(from.y,to.y),Math.min(from.z,to.z));
        BlockPos high=BlockPos.containing(Math.max(from.x,to.x),Math.max(from.y,to.y),Math.max(from.z,to.z));
        for(BlockPos position:BlockPos.betweenClosed(low,high)) {
            var state=level.getFluidState(position);if(state.isEmpty())continue;
            var hit=state.getShape(level,position).clip(from,to,position);
            if(hit!=null) {
                double next=hit.getLocation().distanceToSqr(from);
                if(next<distance) { nearest=hit;distance=next; }
            }
        }
        return nearest;
    }
    private Integer admitted(Entity entity,int mask) {
        Integer id=actors.originalEntityForMcCollider(entity);if(id==null)return null;
        Collider binding=colliders.get(id);
        return binding!=null&&!binding.disabled288().getAsBoolean()
                &&(binding.sourceCollisionLayers()&mask)!=0?id:null;
    }
    private Collider require(int id) { return Objects.requireNonNull(colliders.get(id),"Actual original collider metadata absent"); }
    private Entity actualEntity(Collider binding) {
        return Objects.requireNonNull(actors.originalMcColliderForEntity(binding.entity2C()),"Actual collider was removed without publication");
    }
    private static Vec3 closest(AABB box,Vec3 p) {
        return new Vec3(Math.max(box.minX,Math.min(box.maxX,p.x)),Math.max(box.minY,Math.min(box.maxY,p.y)),
                Math.max(box.minZ,Math.min(box.maxZ,p.z)));
    }
    private record BoxHit(double fraction,Vec3 normal) {}
    /** Segment versus the actual MC collision AABB, including an inside start at fraction0. */
    private static BoxHit clip(AABB b,Vec3 from,Vec3 to) {
        if(b.contains(from))return new BoxHit(0.0,Vec3.ZERO);
        double enter=0.0,exit=1.0,sign=0;
        int axisHit=-1;
        for(int axis=0;axis<3;axis++) {
            double start=axis==0?from.x:axis==1?from.y:from.z;
            double delta=(axis==0?to.x:axis==1?to.y:to.z)-start;
            double low=axis==0?b.minX:axis==1?b.minY:b.minZ;
            double high=axis==0?b.maxX:axis==1?b.maxY:b.maxZ;
            if(delta==0.0) { if(start<low||start>high)return null;continue; }
            double first=(low-start)/delta,last=(high-start)/delta;
            double side=-1.0;
            if(first>last){ double swap=first;first=last;last=swap;side=1.0; }
            if(first>enter){enter=first;axisHit=axis;sign=side;}
            exit=Math.min(exit,last);if(enter>exit)return null;
        }
        return enter>=0.0&&enter<=1.0?new BoxHit(enter,axisHit<0?Vec3.ZERO:
                new Vec3(axisHit==0?sign:0,axisHit==1?sign:0,axisHit==2?sign:0)):null;
    }
    private static double fraction(Vec3 from,Vec3 delta,Vec3 point) {
        double square=delta.lengthSqr();return square==0.0?0.0:point.subtract(from).dot(delta)/square;
    }
    private static Vec3 source(float[] p) { if(p.length!=4)throw new IllegalArgumentException();return new Vec3(p[0],p[1],p[2]); }
    private static float[] point(Vec3 p) { return new float[]{(float)p.x,(float)p.y,(float)p.z,1}; }
}
