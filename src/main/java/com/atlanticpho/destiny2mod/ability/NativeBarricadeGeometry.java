package com.atlanticpho.destiny2mod.ability;

import com.google.gson.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.world.phys.*;

/** Explicit MC collision on the two stable source render surfaces.
 * This is not the original game's physics mesh. Pixel alpha remains visual. */
public final class NativeBarricadeGeometry {
    public static final long TOWER=2495523340L,RALLY=2495523341L;
    public static final double EPSILON=1e-6;
    private static final String DATA_SHA256="c7b430e2cb1ae86a9c8ba77377fbb9f6881205b4a9674b41fa224bd318b7da5a";
    record Triangle(Vec3 a,Vec3 b,Vec3 c,AABB bounds){}
    record Surface(List<Triangle> triangles,AABB bounds){}
    public static boolean supports(long hash){return NativeTitanBarricadeSources.supports(hash);}
    static Map<Long,Surface> loadDefinitions(GuardianAdditionalComponents.Inputs inputs,Map<Long,NativeTitanBarricadeSources.Source> declarations){
        try{
            var root=inputs.json("/data/destiny2mod/native_barricade_stable_geometry.json");
            if(root.get("schema").getAsInt()!=2||!root.get("policy").getAsString().equals("MC_STABLE_RENDER_SURFACE")||root.get("native_physics_mesh_recovered").getAsBoolean())throw new IOException("Invalid stable barricade geometry provenance");
            var result=new LinkedHashMap<Long,Surface>();
            for(var item:root.getAsJsonArray("surfaces")){
                var row=item.getAsJsonObject();long hash=row.get("inventory_hash").getAsLong();if(!declarations.containsKey(hash))throw new IOException("Unselected stable barricade profile");
                var vertices=new ArrayList<Vec3>(row.getAsJsonArray("vertices_source").size());for(var v:row.getAsJsonArray("vertices_source")){var p=v.getAsJsonArray();
                    // Same yaw-zero X-forward source frame as the original
                    // renderer: source Y->lateral,Z->up,X->forward. Keep all
                    // three translations, including the portion below ground.
                    var point=new Vec3(NativeSkillMetric.blocks(p.get(1).getAsDouble()),NativeSkillMetric.blocks(p.get(2).getAsDouble()),NativeSkillMetric.blocks(p.get(0).getAsDouble()));
                    if(!finite(point))throw new IOException("Nonfinite stable source vertex");vertices.add(point);}
                int expectedVertices=hash==TOWER?477:347,expectedTriangles=hash==TOWER?834:590;
                if(vertices.size()!=expectedVertices||row.getAsJsonArray("triangles").size()!=expectedTriangles)throw new IOException("Changed selected indexed LOD0 geometry");
                var triangles=new ArrayList<Triangle>(row.getAsJsonArray("triangles").size());AABB bounds=null;
                for(var value:row.getAsJsonArray("triangles")){var indices=value.getAsJsonArray();var a=vertices.get(indices.get(0).getAsInt());var b=vertices.get(indices.get(1).getAsInt());var c=vertices.get(indices.get(2).getAsInt());
                    // Degenerate original triangles have no contact surface.
                    if(b.subtract(a).cross(c.subtract(a)).lengthSqr()<1e-20)continue;
                    var box=triangleBounds(a,b,c);triangles.add(new Triangle(a,b,c,box));bounds=bounds==null?box:bounds.minmax(box);
                }
                if(bounds==null||result.putIfAbsent(hash,new Surface(List.copyOf(triangles),bounds))!=null)throw new IOException("Duplicate/empty stable barricade geometry");
            }
            if(!result.keySet().equals(Set.of(TOWER,RALLY)))throw new IOException("Both basic stable surfaces required");return Map.copyOf(result);
        }catch(IOException|RuntimeException error){throw new IllegalStateException("Cannot bind actual stable barricade render geometry",error);}
    }
    private static Surface source(long hash){return Objects.requireNonNull(GuardianSkillDefinitions.additionalComponents().barricadeGeometry().get(NativeTitanBarricadeSources.geometryKey(hash)),"Unselected stable barricade geometry hash");}
    public static AABB localBounds(long hash){return source(hash).bounds();}
    static List<Triangle> localTriangles(long hash){return source(hash).triangles();}
    public static AABB bounds(long hash,Vec3 origin,float yaw){
        var local=source(hash).bounds();
        double radians=Math.toRadians(yaw),c=Math.abs(Math.cos(radians)),s=Math.abs(Math.sin(radians));
        double x=.5*(c*local.getXsize()+s*local.getZsize()),z=.5*(s*local.getXsize()+c*local.getZsize());
        var center=BarricadeGeometry.world(local.getCenter(),origin,yaw);
        return new AABB(center.x-x-EPSILON,origin.y+local.minY-EPSILON,center.z-z-EPSILON,
            center.x+x+EPSILON,origin.y+local.maxY+EPSILON,center.z+z+EPSILON);
    }
    /** Actual surface intersections with the MC placement ground plane. These
     * points check support without substituting a thin rectangle at origin. */
    public static List<Vec3> groundContacts(long hash,Vec3 origin,float yaw){
        var result=new ArrayList<Vec3>();
        for(var triangle:source(hash).triangles()){
            groundEdge(result,triangle.a(),triangle.b(),origin,yaw);
            groundEdge(result,triangle.b(),triangle.c(),origin,yaw);
            groundEdge(result,triangle.c(),triangle.a(),origin,yaw);
        }
        return result;
    }
    private static void groundEdge(List<Vec3> result,Vec3 a,Vec3 b,Vec3 origin,float yaw){
        if(Math.abs(a.y)<=EPSILON)result.add(BarricadeGeometry.world(a.x,0,a.z,origin,yaw));
        if(a.y<0&&b.y>0||a.y>0&&b.y<0){
            double t=-a.y/(b.y-a.y);
            result.add(BarricadeGeometry.world(a.x+(b.x-a.x)*t,0,a.z+(b.z-a.z)*t,origin,yaw));
        }
    }
    /** Nearest point on the same selected triangle surface used by clip and
     * body sweep. Broad bounds and a legacy slab are never the distance shape. */
    public static Vec3 closestPoint(long hash,Vec3 origin,float yaw,Vec3 world){
        if(!finite(world))throw new IllegalArgumentException("Finite actual point required");
        var point=BarricadeGeometry.local(world,origin,yaw);Vec3 nearest=null;double best=Double.POSITIVE_INFINITY;
        for(var triangle:source(hash).triangles()){var candidate=closestTriangle(point,triangle.a(),triangle.b(),triangle.c());double distance=point.distanceToSqr(candidate);if(distance<best){best=distance;nearest=candidate;}}
        return BarricadeGeometry.world(Objects.requireNonNull(nearest),origin,yaw);
    }
    private static Vec3 closestTriangle(Vec3 p,Vec3 a,Vec3 b,Vec3 c){
        var ab=b.subtract(a);var ac=c.subtract(a);var ap=p.subtract(a);double d1=ab.dot(ap),d2=ac.dot(ap);if(d1<=0&&d2<=0)return a;
        var bp=p.subtract(b);double d3=ab.dot(bp),d4=ac.dot(bp);if(d3>=0&&d4<=d3)return b;
        double vc=d1*d4-d3*d2;if(vc<=0&&d1>=0&&d3<=0)return a.add(ab.scale(d1/(d1-d3)));
        var cp=p.subtract(c);double d5=ab.dot(cp),d6=ac.dot(cp);if(d6>=0&&d5<=d6)return c;
        double vb=d5*d2-d1*d6;if(vb<=0&&d2>=0&&d6<=0)return a.add(ac.scale(d2/(d2-d6)));
        double va=d3*d6-d5*d4;if(va<=0&&d4-d3>=0&&d5-d6>=0)return b.add(c.subtract(b).scale((d4-d3)/((d4-d3)+(d5-d6))));
        double inverse=1/(va+vb+vc);return a.add(ab.scale(vb*inverse)).add(ac.scale(vc*inverse));
    }
    public static Optional<Vec3> clip(long hash,Vec3 origin,float yaw,Vec3 from,Vec3 to){
        if(!finite(from)||!finite(to))throw new IllegalArgumentException("Finite actual ray endpoints required");
        var a=BarricadeGeometry.local(from,origin,yaw);var b=BarricadeGeometry.local(to,origin,yaw);var direction=b.subtract(a);var surface=source(hash);
        if(!crosses(surface.bounds(),a,b))return Optional.empty();double closest=Double.POSITIVE_INFINITY;
        for(var triangle:surface.triangles())if(crosses(triangle.bounds(),a,b)){
            double t=segmentTriangle(a,direction,triangle.a(),triangle.b(),triangle.c());if(t<closest)closest=t;
        }
        return Double.isFinite(closest)?Optional.of(BarricadeGeometry.world(a.add(direction.scale(closest)),origin,yaw)):Optional.empty();
    }
    /** Exact continuous triangle/AABB SAT. AABB is always a broad phase only;
     * the segment of body centers does not turn a rally notch into a slab. */
    static Surface place(long hash,Vec3 origin,float yaw){
        var local=source(hash).triangles();
        var triangles=new ArrayList<Triangle>(local.size());
        for(var t:local){
            var a=BarricadeGeometry.world(t.a(),origin,yaw);
            var b=BarricadeGeometry.world(t.b(),origin,yaw);
            var c=BarricadeGeometry.world(t.c(),origin,yaw);
            triangles.add(new Triangle(a,b,c,triangleBounds(a,b,c)));
        }
        return new Surface(triangles,bounds(hash,origin,yaw));
    }
    public static boolean touches(long hash,Vec3 origin,float yaw,AABB body,Vec3 previousCenter){
        return touches(place(hash,origin,yaw),body,previousCenter);
    }
    static boolean touches(Surface placed,AABB body,Vec3 previousCenter){
        var current=body.getCenter();double hx=body.getXsize()/2,hy=body.getYsize()/2,hz=body.getZsize()/2;var previous=body.move(previousCenter.subtract(current));var sweep=body.minmax(previous);
        if(!overlap(placed.bounds(),sweep))return false;
        for(var triangle:placed.triangles()){
            if(overlap(triangle.bounds(),sweep)&&sweptTriangleAabb(triangle.a(),triangle.b(),triangle.c(),previousCenter,current,hx,hy,hz))return true;
        }
        return false;
    }
    private static boolean sweptTriangleAabb(Vec3 a,Vec3 b,Vec3 c,Vec3 previous,Vec3 current,double hx,double hy,double hz){
        double enter=0,leave=1;
        double dx=current.x-previous.x,dy=current.y-previous.y,dz=current.z-previous.z;
        // Test the same 13 SAT axes in order, stopping at the first separating axis.
        for(int i=0;i<13;i++){
            double x,y,z;
            if(i<3){
                x=i==0?1:0;y=i==1?1:0;z=i==2?1:0;
            }else if(i==3){
                double ux=b.x-a.x,uy=b.y-a.y,uz=b.z-a.z,vx=c.x-a.x,vy=c.y-a.y,vz=c.z-a.z;
                x=uy*vz-uz*vy;y=uz*vx-ux*vz;z=ux*vy-uy*vx;
            }else{
                var from=i<7?a:i<10?b:c;
                var to=i<7?b:i<10?c:a;
                double ex=to.x-from.x,ey=to.y-from.y,ez=to.z-from.z;
                switch((i-4)%3){
                    case 0->{x=0;y=ez;z=-ey;}
                    case 1->{x=-ez;y=0;z=ex;}
                    default->{x=ey;y=-ex;z=0;}
                }
            }
            double square=x*x+y*y+z*z;
            if(square<1e-24)continue;
            double length=Math.sqrt(square),margin=EPSILON*length;
            double pa=a.x*x+a.y*y+a.z*z,pb=b.x*x+b.y*y+b.z*z,pc=c.x*x+c.y*y+c.z*z;
            double radius=hx*Math.abs(x)+hy*Math.abs(y)+hz*Math.abs(z);
            double low=Math.min(pa,Math.min(pb,pc))-radius-margin,high=Math.max(pa,Math.max(pb,pc))+radius+margin;
            double start=previous.x*x+previous.y*y+previous.z*z,speed=dx*x+dy*y+dz*z;
            if(Math.abs(speed)<1e-15*length){if(start<low||start>high)return false;continue;}
            double first=(low-start)/speed,last=(high-start)/speed;
            if(first>last){double swap=first;first=last;last=swap;}
            enter=Math.max(enter,first);leave=Math.min(leave,last);if(enter>leave)return false;
        }
        return leave>=0&&enter<=1;
    }
    private static double segmentTriangle(Vec3 start,Vec3 direction,Vec3 a,Vec3 b,Vec3 c){
        var e1=b.subtract(a);var e2=c.subtract(a);var p=direction.cross(e2);double determinant=e1.dot(p);double scale=Math.sqrt(direction.lengthSqr()*e1.cross(e2).lengthSqr());
        if(Math.abs(determinant)<=1e-12*Math.max(1,scale))return coplanarSegmentTriangle(start,direction,a,b,c);
        double inverse=1/determinant;var s=start.subtract(a);double u=s.dot(p)*inverse;if(u<-EPSILON||u>1+EPSILON)return Double.POSITIVE_INFINITY;var q=s.cross(e1);double v=direction.dot(q)*inverse;if(v<-EPSILON||u+v>1+EPSILON)return Double.POSITIVE_INFINITY;double t=e2.dot(q)*inverse;return t>=-EPSILON&&t<=1+EPSILON?Math.clamp(t,0,1):Double.POSITIVE_INFINITY;
    }
    private static double coplanarSegmentTriangle(Vec3 start,Vec3 direction,Vec3 a,Vec3 b,Vec3 c){
        var normal=b.subtract(a).cross(c.subtract(a));double length=normal.length();
        if(length<1e-12||Math.abs(start.subtract(a).dot(normal))>EPSILON*length||Math.abs(direction.dot(normal))>EPSILON*length)return Double.POSITIVE_INFINITY;
        double enter=0,leave=1;
        for(int i=0;i<3;i++){var point=i==0?a:i==1?b:c;var edge=(i==0?b:i==1?c:a).subtract(point);double margin=EPSILON*length*edge.length();double side=normal.dot(edge.cross(start.subtract(point))),speed=normal.dot(edge.cross(direction));
            if(Math.abs(speed)<1e-20){if(side < -margin)return Double.POSITIVE_INFINITY;continue;}
            double crossing=(-margin-side)/speed;if(speed>0)enter=Math.max(enter,crossing);else leave=Math.min(leave,crossing);if(enter>leave)return Double.POSITIVE_INFINITY;
        }return leave>=0&&enter<=1?Math.clamp(enter,0,1):Double.POSITIVE_INFINITY;
    }
    private static boolean crosses(AABB box,Vec3 a,Vec3 b){var padded=box.inflate(EPSILON);return padded.contains(a)||padded.contains(b)||padded.clip(a,b).isPresent();}
    private static boolean overlap(AABB a,AABB b){return a.maxX+EPSILON>=b.minX&&a.minX-EPSILON<=b.maxX&&a.maxY+EPSILON>=b.minY&&a.minY-EPSILON<=b.maxY&&a.maxZ+EPSILON>=b.minZ&&a.minZ-EPSILON<=b.maxZ;}
    private static AABB triangleBounds(Vec3 a,Vec3 b,Vec3 c){return new AABB(Math.min(a.x,Math.min(b.x,c.x)),Math.min(a.y,Math.min(b.y,c.y)),Math.min(a.z,Math.min(b.z,c.z)),Math.max(a.x,Math.max(b.x,c.x)),Math.max(a.y,Math.max(b.y,c.y)),Math.max(a.z,Math.max(b.z,c.z)));}
    private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private NativeBarricadeGeometry(){}
}
