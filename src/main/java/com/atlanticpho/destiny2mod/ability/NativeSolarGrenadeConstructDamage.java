package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorEffects;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** MC construct receiver for three independent Solar grenade events.
 * Native Work29 actor-kind correspondence to BarricadeEntity is unknown.
 * Preserve the existing MC policy: an alive barrier can receive damage from
 * its owner or either team. Native status/construct multipliers are not guessed.
 * Called at the actual skill event tick, never at parent projectile contact. */
public final class NativeSolarGrenadeConstructDamage {
    public record Seen(int target,NativeSolarGrenadeDamage.Event event,float before,float after,float weight,boolean accepted){}
    private record Key(UUID owner,long cast,NativeSolarGrenadeDamage.Kind kind,long tick){}
    private record Pending(BarricadeEntity target,float weight){}
    private static final Map<Key,Set<UUID>> DELIVERED=new LinkedHashMap<>();

    public static void fusion(ServerPlayer owner,NativeGrenadeGameplay.Profile profile,long cast,Vec3 point,Vec3 normal,Entity direct){
        require(profile,NativeSolarGrenadeDamage.Kind.FUSION);
        sphere(owner,profile,cast,point,normal,direct,profile.radius(),false);
    }
    public static void incendiary(ServerPlayer owner,NativeGrenadeGameplay.Profile profile,long cast,Vec3 point,Vec3 normal,Entity direct){
        require(profile,NativeSolarGrenadeDamage.Kind.INCENDIARY);
        sphere(owner,profile,cast,point,normal,direct,NativeSolarGrenadeDamage.incendiaryRadiusBlocks(),true);
    }
    private static void sphere(ServerPlayer owner,NativeGrenadeGameplay.Profile profile,long cast,Vec3 point,Vec3 normal,Entity direct,double radius,boolean ownCurve){
        var pending=new ArrayList<Pending>();
        for(var wall:owner.level().getEntitiesOfClass(BarricadeEntity.class,AABB.ofSize(point,2.0*radius,2.0*radius,2.0*radius),Entity::isAlive)){
            var closest=closestPoint(wall,point);double distance=closest.distanceTo(point);
            if(distance>radius||!visible(owner,point.add(normal.scale(.08)),closest,wall))continue;
            float weight=NativeSolarGrenadeDamageCurves.sample(ownCurve?"incendiary":"fusion",(float)(distance/radius),0).x();
            pending.add(new Pending(wall,weight));
        }
        // Resolve this event's visibility before any recipient can be destroyed.
        // Entity iteration order must not expose a second pane to the same burst.
        for(var hit:pending)apply(owner,hit.target,profile,cast,direct,hit.weight);
    }
    static void tripmine(ServerPlayer owner,NativeGrenadeGameplay.Profile profile,long cast,Vec3 point,Vec3 normal,Entity direct,Vec3 origin,NativeTripmineMcTrigger worldVolume){
        var pending=new ArrayList<Pending>();
        for(var wall:owner.level().getEntitiesOfClass(BarricadeEntity.class,worldVolume.bounds(),Entity::isAlive)){
            // Rotate the original damage convex into the barrier frame.
            // This preserves the actual thin pane and rally firing notch;
            // its broad-phase world AABB must not become the physical target.
            var localVolume=new LocalDamageVolume(origin,normal,wall);
            boolean intersects=false;
            if(wall.nativeStableGeometryEnabled()){
                for(var triangle:NativeBarricadeGeometry.localTriangles(wall.rally()?NativeBarricadeGeometry.RALLY:NativeBarricadeGeometry.TOWER))
                    if(localVolume.intersectsTriangle(triangle)){intersects=true;break;}
            }else for(var slab:slabs(wall))if(localVolume.intersects(slab)){intersects=true;break;}
            if(!intersects)continue;
            var closest=closestPoint(wall,origin);
            if(!visible(owner,point.add(normal.scale(.08)),closest,wall))continue;
            float proximity=NativeSolarGrenadeDamage.tripmineProximity(closest.subtract(origin).scale(NativeTripmineMcTrigger.SOURCE_UNITS_PER_BLOCK),normal);
            pending.add(new Pending(wall,NativeSolarGrenadeDamageCurves.sample("tripmine",1-proximity,0).x()));
        }
        for(var hit:pending)apply(owner,hit.target,profile,cast,direct,hit.weight);
    }
    private static void require(NativeGrenadeGameplay.Profile p,NativeSolarGrenadeDamage.Kind kind){
        if(p.inventoryHash()!=kind.inventoryHash)throw new IllegalArgumentException("Construct receiver requires this skill's own event");
    }
    /** Preserve the complete original world orientation before changing
     * coordinate frames. Reconstructing rotationTo from a rotated normal
     * alone would change roll for slanted normals and non-cardinal panes. */
    private static final class LocalDamageVolume {
        private record Axis(Vec3 direction,double minimum,double maximum){}
        private final List<Axis> axes=new ArrayList<>();
        private final List<Vec3> vertices=new ArrayList<>();
        LocalDamageVolume(Vec3 origin,Vec3 normal,BarricadeEntity wall){
            if(normal.lengthSqr()<1e-10)throw new IllegalArgumentException("Actual Tripmine surface normal required");
            var n=normal.normalize();var rotation=new Quaternionf().rotationTo(1,0,0,(float)n.x,(float)-n.z,(float)n.y);
            for(var v:NativeTripmineDamageShape.VERTICES){
                var world=origin.add(rotate(rotation,v).scale(1/NativeTripmineMcTrigger.SOURCE_UNITS_PER_BLOCK));
                vertices.add(BarricadeGeometry.local(world,wall.position(),wall.getYRot()));
            }
            var boxAxes=List.of(new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1));
            for(var axis:boxAxes)addAxis(axis,vertices);
            for(var p:NativeTripmineDamageShape.PLANES){
                var world=rotate(rotation,p);
                addAxis(BarricadeGeometry.local(wall.position().add(world),wall.position(),wall.getYRot()),vertices);
            }
            for(var edge:NativeTripmineDamageShape.EDGES){var direction=vertices.get(edge[1]).subtract(vertices.get(edge[0]));for(var axis:boxAxes)addAxis(direction.cross(axis),vertices);}
        }
        private static Vec3 rotate(Quaternionf q,float[] v){var out=q.transform(new Vector3f(v[0],v[1],v[2]));return new Vec3(out.x,out.z,-out.y);}
        private void addAxis(Vec3 vector,List<Vec3> vertices){
            if(vector.lengthSqr()<1e-12)return;var direction=vector.normalize();
            for(var axis:axes)if(Math.abs(axis.direction.dot(direction))>1-1e-10)return;
            double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
            for(var p:vertices){double projection=p.dot(direction);min=Math.min(min,projection);max=Math.max(max,projection);}
            axes.add(new Axis(direction,min,max));
        }
        boolean intersects(AABB box){
            var centre=box.getCenter();double hx=box.getXsize()/2,hy=box.getYsize()/2,hz=box.getZsize()/2;
            for(var axis:axes){var d=axis.direction;double projection=centre.dot(d),radius=Math.abs(d.x)*hx+Math.abs(d.y)*hy+Math.abs(d.z)*hz;
                if(projection+radius<axis.minimum-1e-6||projection-radius>axis.maximum+1e-6)return false;}
            return true;
        }
        /** Full convex/triangle SAT. Vertex samples or an enclosing box would
         * fill the authored rally opening and miss edge/face intersections. */
        boolean intersectsTriangle(NativeBarricadeGeometry.Triangle triangle){
            for(var axis:axes)if(separated(axis.direction,axis.minimum,axis.maximum,triangle))return false;
            var ab=triangle.b().subtract(triangle.a());
            var bc=triangle.c().subtract(triangle.b());
            var ca=triangle.a().subtract(triangle.c());
            if(separated(ab.cross(bc),triangle))return false;
            for(var edge:NativeTripmineDamageShape.EDGES){
                var d=vertices.get(edge[1]).subtract(vertices.get(edge[0]));
                if(separated(d.cross(ab),triangle)||separated(d.cross(bc),triangle)||separated(d.cross(ca),triangle))return false;
            }
            return true;
        }
        private boolean separated(Vec3 direction,NativeBarricadeGeometry.Triangle triangle){
            if(direction.lengthSqr()<1e-20)return false;direction=direction.normalize();
            double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
            for(var p:vertices){double d=p.dot(direction);min=Math.min(min,d);max=Math.max(max,d);}
            return separated(direction,min,max,triangle);
        }
        private static boolean separated(Vec3 direction,double minimum,double maximum,NativeBarricadeGeometry.Triangle triangle){
            double a=triangle.a().dot(direction),b=triangle.b().dot(direction),c=triangle.c().dot(direction);
            return Math.max(Math.max(a,b),c)<minimum-1e-6||Math.min(Math.min(a,b),c)>maximum+1e-6;
        }
    }
    private static void apply(ServerPlayer owner,BarricadeEntity wall,NativeGrenadeGameplay.Profile p,long cast,Entity direct,float weight){
        if(!Float.isFinite(weight)||weight<=0||!wall.isAlive()||wall.level()!=owner.level())return;
        var kind=Objects.requireNonNull(NativeSolarGrenadeDamage.kind(p.inventoryHash()));long now=owner.level().getGameTime();
        var key=new Key(owner.getUUID(),cast,kind,now);
        if(!DELIVERED.computeIfAbsent(key,k->new HashSet<>()).add(wall.getUUID()))return;
        while(DELIVERED.size()>256)DELIVERED.remove(DELIVERED.keySet().iterator().next());
        var event=new NativeSolarGrenadeDamage.Event(kind,cast,now);
        var source=new ArmorEffects.AbilityDamageSource(owner.damageSources().indirectMagic(direct,owner),ArmorStat.GRENADE,true,event);
        float before=wall.health();boolean accepted=wall.hurt(source,p.damage()*weight);
        // BarricadeEntity is not LivingEntity: it has no scorch status adapter
        // or NeoForge LivingDamageEvent. Retain its own health/Techsec path.

    }
    /** Match BarricadeGeometry.clip/clipRally, including its72 authoring slabs. */
    private static List<AABB> slabs(BarricadeEntity wall){
        double width=wall.wallWidth();
        if(!wall.rally())return List.of(new AABB(-width/2,0,-.02,width/2,wall.wallHeight(),.02));
        return BarricadeGeometry.rallySlabs(width);
    }
    /** Closest point on the actual oriented wall, not its enclosing world box. */
    public static Vec3 closestPoint(BarricadeEntity wall,Vec3 point){
        if(wall.nativeStableGeometryEnabled())return NativeBarricadeGeometry.closestPoint(wall.rally()?NativeBarricadeGeometry.RALLY:NativeBarricadeGeometry.TOWER,wall.position(),wall.getYRot(),point);
        var local=BarricadeGeometry.local(point,wall.position(),wall.getYRot());AABB best=null;double distance=Double.POSITIVE_INFINITY;
        for(var slab:slabs(wall)){
            double d=slab.distanceToSqr(local);if(d<distance){distance=d;best=slab;}
        }
        Objects.requireNonNull(best);
        return BarricadeGeometry.world(Math.clamp(local.x,best.minX,best.maxX),Math.clamp(local.y,best.minY,best.maxY),
                Math.clamp(local.z,best.minZ,best.maxZ),wall.position(),wall.getYRot());
    }
    /** The recipient must not shield itself. Blocks and every other actual
     * barrier still use their existing physical clips, including rally gaps. */
    public static boolean visible(ServerPlayer owner,Vec3 from,Vec3 to,BarricadeEntity recipient){
        if(owner.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner)).getType()!=HitResult.Type.MISS)return false;
        for(var other:owner.level().getEntitiesOfClass(BarricadeEntity.class,new AABB(from,to).inflate(.001),Entity::isAlive))
            if(other!=recipient&&other.clip(from,to).isPresent())return false;
        return true;
    }
    private NativeSolarGrenadeConstructDamage(){}
}
