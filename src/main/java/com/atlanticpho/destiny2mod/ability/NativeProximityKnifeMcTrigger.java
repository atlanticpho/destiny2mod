package com.atlanticpho.destiny2mod.ability;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** MC contact pose, physical bounds, teams and world occlusion supplied to
 * C33F2C's selected source query. */
public final class NativeProximityKnifeMcTrigger {
    public static final float SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    private record Axis(Vec3 direction,double minimum,double maximum){}
    private final Vec3 origin;
    private final List<Axis> axes=new ArrayList<>();
    private final AABB bounds;
    public NativeProximityKnifeMcTrigger(Vec3 origin,Vec3 outward,double explicitMcQueryScale){
        this(origin,outward,scaled(NativeProximityKnifeSourcePolicy.VERTICES,explicitMcQueryScale),NativeProximityKnifeSourcePolicy.PLANES,NativeProximityKnifeSourcePolicy.EDGES);
    }
    private static float[][] scaled(float[][] source,double scale){
        if(!Double.isFinite(scale)||scale<=0)throw new IllegalArgumentException("Explicit finite positive MC query scale required");
        var out=new float[source.length][3];for(int i=0;i<source.length;i++)for(int k=0;k<3;k++)out[i][k]=(float)(source[i][k]*scale);return out;
    }
    private NativeProximityKnifeMcTrigger(Vec3 origin,Vec3 outward,float[][] sourceVertices,float[][] sourcePlanes,int[][] sourceEdges){
        this.origin=origin;
        if(outward.lengthSqr()<1e-10)throw new IllegalArgumentException("Proximity Knife requires actual surface normal");
        var n=outward.normalize();var q=new Quaternionf().rotationTo(1,0,0,(float)n.x,(float)-n.z,(float)n.y);
        var vertices=new ArrayList<Vec3>();
        for(var v:sourceVertices)vertices.add(rotate(q,v[0],v[1],v[2]).scale(1/SOURCE_UNITS_PER_BLOCK));
        double minX=Double.POSITIVE_INFINITY,minY=minX,minZ=minX,maxX=-minX,maxY=maxX,maxZ=maxX;
        for(var v:vertices){minX=Math.min(minX,v.x);minY=Math.min(minY,v.y);minZ=Math.min(minZ,v.z);maxX=Math.max(maxX,v.x);maxY=Math.max(maxY,v.y);maxZ=Math.max(maxZ,v.z);}
        bounds=new AABB(origin.x+minX,origin.y+minY,origin.z+minZ,origin.x+maxX,origin.y+maxY,origin.z+maxZ);
        var boxAxes=List.of(new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1));
        for(var a:boxAxes)addAxis(a,vertices);
        for(var p:sourcePlanes)addAxis(rotate(q,p[0],p[1],p[2]),vertices);
        for(var edge:sourceEdges){var d=vertices.get(edge[1]).subtract(vertices.get(edge[0]));for(var a:boxAxes)addAxis(d.cross(a),vertices);}
    }
    private static Vec3 rotate(Quaternionf q,float x,float y,float z){var v=q.transform(new Vector3f(x,y,z));return new Vec3(v.x,v.z,-v.y);}
    private void addAxis(Vec3 v,List<Vec3> vertices){
        if(v.lengthSqr()<1e-12)return;v=v.normalize();
        for(var a:axes)if(Math.abs(a.direction.dot(v))>1-1e-10)return;
        double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
        for(var p:vertices){double d=p.dot(v);min=Math.min(min,d);max=Math.max(max,d);}
        axes.add(new Axis(v,min,max));
    }
    public AABB bounds(){return bounds;}
    /** Full convex/AABB separating axes, including edge cross axes. */
    public boolean intersects(AABB box){
        var c=box.getCenter().subtract(origin);double hx=box.getXsize()/2,hy=box.getYsize()/2,hz=box.getZsize()/2;
        for(var a:axes){var d=a.direction;double centre=c.dot(d),radius=Math.abs(d.x)*hx+Math.abs(d.y)*hy+Math.abs(d.z)*hz;
            if(centre+radius<a.minimum-1e-6||centre-radius>a.maximum+1e-6)return false;}
        return true;
    }
    public LivingEntity firstEligible(ServerPlayer owner,Vec3 normal){
        for(var actor:owner.level().getEntitiesOfClass(LivingEntity.class,bounds)){
            if(actor==owner||!actor.isAlive()||actor.isRemoved()||actor.isSpectator()||!actor.canBeHitByProjectile())continue;
            // MC has no native actor kind8. Its living-hostile admission is
            // an explicit host bridge; do not assign a fabricated numeric kind
            // just to make the source predicate return the desired result.
            if(MeleeCombat.enemy(owner,actor)&&intersects(actor.getBoundingBox())
                &&MeleeCombat.visible(owner,origin.add(normal.scale(.08)),actor.getBoundingBox().getCenter()))return actor;
        }
        return null;
    }
}
