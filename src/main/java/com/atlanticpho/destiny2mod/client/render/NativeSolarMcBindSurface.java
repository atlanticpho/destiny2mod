package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/** Actual MC rest geometry and its actual per-part affine placement. The
 * source rigid shader receives model coordinates again; no body-part names,
 * item selectors, material colours or procedural coverage enter this bridge. */
final class NativeSolarMcBindSurface {
    record Batch(ByteBuffer vertices,float[] objectRows,int bindVertices,int legacyVertices,int stride) {
        int vertexCount(){return vertices.remaining()/stride;}
        boolean surfaceTransport(){return stride==80;}
    }

    /** Common MC model axes: -Z is forward, +X left, -Y up. Source actor
     * transforms use +X forward/+Y left/+Z up. Its actual MC model root is
     * retained, including its initial part hierarchy; no fitted offset. */
    private static Vec3 modelAxes(Vec3 raw){return new Vec3(-raw.z,raw.x,-raw.y);}
    private static final Vec3[] BIND_AXES={new Vec3(0,-0.0,-1),new Vec3(1,-0.0,-0.0),new Vec3(0,-1,-0.0)};
    private static Vec3 direction(org.joml.Matrix4f matrix,Vec3 point){
        var v=new Vector3f((float)point.x,(float)point.y,(float)point.z).mulDirection(matrix);
        return new Vec3(v.x,v.y,v.z);
    }
    private static float[] objectRows(NativeSolarMcSpace space,NativeSolarMcMeshCapture.BindFrame bind){
        var m=bind.worldRelativeFromCommonBind();float[] rows=NativeSongOfFlamePaidBodySurface.mcObjectRows();
        for(int i=0;i<3;i++){
            var axis=BIND_AXES[i];
            var column=space.directionFromMc(direction(m,axis));
            rows[i*4]=(float)column.x;rows[i*4+1]=(float)column.y;rows[i*4+2]=(float)column.z;
        }
        var origin=space.positionFromMc(bind.cameraOrigin().add(m.m30(),m.m31(),m.m32()));
        rows[12]=(float)origin.x;rows[13]=(float)origin.y;rows[14]=(float)origin.z;
        return rows;
    }
    private static Vec3 transform(float[] rows,Vec3 p){
        return new Vec3(Math.fma(rows[8],(float)p.z,Math.fma(rows[4],(float)p.y,Math.fma(rows[0],(float)p.x,rows[12]))),
                Math.fma(rows[9],(float)p.z,Math.fma(rows[5],(float)p.y,Math.fma(rows[1],(float)p.x,rows[13]))),
                Math.fma(rows[10],(float)p.z,Math.fma(rows[6],(float)p.y,Math.fma(rows[2],(float)p.x,rows[14]))));
    }
    static List<Batch> batches(NativeSolarMcSpace space,NativeSolarMcMeshCapture.Surface surface,
            NativeSongOfFlamePaidBodySurface.McSurfaceFrame owner){
        List<Batch> result=new ArrayList<>();var input=surface.vertices();int count=input.size()/4;
        var storage=ByteBuffer.allocateDirect(count*6*64).order(ByteOrder.LITTLE_ENDIAN);
        var inverse=new Matrix3f();var t=new Vector3f();var n=new Vector3f();
        for(int first=0;first<count;){
            var bind=input.get(first*4).bindFrame();int end=first+1;
            if(!rigidFace(input,first*4,bind)){
                // The shared hinge ring and the outer edge have different placements.
                // Each emitted triangle has its own rest-to-posed affine map.
                for(int triangle=0;triangle<2;triangle++){
                    int start=first*4;
                    var a=input.get(start);var b=input.get(start+1+triangle);var c=input.get(start+2+triangle);
                    var vertices=storage.slice((first*6+triangle*3)*64,3*64).order(ByteOrder.LITTLE_ENDIAN);
                    var batch=jointTriangle(space,List.of(a,b,c),localPosition(space,owner,a),
                            localPosition(space,owner,b),localPosition(space,owner,c),vertices);
                    if(batch!=null)result.add(batch);
                }
                first++;
                continue;
            }
            while(end<count&&input.get(end*4).bindFrame()==bind&&rigidFace(input,end*4,bind))end++;
            float[] rows=bind==null?owner.objectRows():objectRows(space,bind);
            inverse.set(rows[0],rows[1],rows[2],rows[4],rows[5],rows[6],rows[8],rows[9],rows[10]).invert();
            if(!inverse.isFinite())throw new IllegalStateException("Actual MC bind placement is singular");
            var vertices=storage.slice(first*6*64,(end-first)*6*64).order(ByteOrder.LITTLE_ENDIAN);
            for(int q=first;q<end;q++){
                var a=input.get(q*4);var b=input.get(q*4+1);var c=input.get(q*4+2);
                Vec3 edge1=b.world().subtract(a.world()),edge2=c.world().subtract(a.world());
                float du1=b.u()-a.u(),dv1=b.v()-a.v(),du2=c.u()-a.u(),dv2=c.v()-a.v(),det=du1*dv2-du2*dv1;
                Vec3 worldTangent=det!=0?edge1.scale(dv2/det).subtract(edge2.scale(dv1/det)):edge1;
                Vec3 sourceTangent=space.directionFromMc(worldTangent.normalize());
                t.set((float)sourceTangent.x,(float)sourceTangent.y,(float)sourceTangent.z).mul(inverse).normalize();
                int quadStart=vertices.position();
                // The two triangles share corners 0 and 2. Convert each actual
                // MC corner once, then copy its exact packed vertex.
                for(int corner=0;corner<4;corner++){
                    if(corner==3){vertices.put(vertices.slice(quadStart,64));vertices.put(vertices.slice(quadStart+128,64));}
                    var v=input.get(q*4+corner);
                    Vec3 p=localPosition(space,owner,v);
                    // NativeSolarMcSpace.directionFromMc maps (x,y,z) to (x,-z,y).
                    n.set(v.nx(),-v.nz(),v.ny()).mul(inverse).normalize();
                    vertices.putFloat((float)p.x).putFloat((float)p.y).putFloat((float)p.z).putFloat(1);
                    vertices.putFloat(n.x).putFloat(n.y).putFloat(n.z).putFloat(0);
                    vertices.putFloat(t.x).putFloat(t.y).putFloat(t.z).putFloat(det<0?-1:1);
                    vertices.putFloat(v.u()).putFloat(v.v()).putFloat(0).putFloat(0);
                }
            }
            int total=(end-first)*6;result.add(new Batch(vertices.flip(),rows,bind==null?0:total,bind==null?total:0,64));first=end;
        }
        return List.copyOf(result);
    }

    private static boolean rigidFace(List<NativeSolarMcMeshCapture.Vertex> input,int start,NativeSolarMcMeshCapture.BindFrame bind){
        return input.get(start+1).bindFrame()==bind&&input.get(start+2).bindFrame()==bind&&input.get(start+3).bindFrame()==bind;
    }

    private static V vector(Vec3 p){return new V(p.x,p.y,p.z);}

    private static Vec3 localPosition(NativeSolarMcSpace space,NativeSongOfFlamePaidBodySurface.McSurfaceFrame owner,
            NativeSolarMcMeshCapture.Vertex vertex){
        return vertex.bindFrame()==null?owner.vertexFromWorld(vertex.world()):modelAxes(vertex.bindModelPosition()).scale(space.unitsPerBlock());
    }

    static Batch jointTriangle(NativeSolarMcSpace space,List<NativeSolarMcMeshCapture.Vertex> corners,
            Vec3 localA,Vec3 localB,Vec3 localC,ByteBuffer output){
        var a=corners.get(0);var b=corners.get(1);var c=corners.get(2);
        V[] rest={vector(localA),vector(localB),vector(localC)};
        V[] posed={vector(space.positionFromMc(a.world())),vector(space.positionFromMc(b.world())),vector(space.positionFromMc(c.world()))};
        V re=rest[1].sub(rest[0]),rf=rest[2].sub(rest[0]),pe=posed[1].sub(posed[0]),pf=posed[2].sub(posed[0]);
        V rn=re.cross(rf),pn=pe.cross(pf);
        if(rn.length()==0||pn.length()==0)return null; // Clipped triangles may repeat their last corner.
        M placement=new M(pe,pf,pn.unit()).mul(new M(re,rf,rn.unit()).inverse());
        M inverse=placement.inverse();
        V shift=posed[0].sub(placement.apply(rest[0]));
        float[] rows=NativeSongOfFlamePaidBodySurface.mcObjectRows();
        put(rows,0,placement.x);put(rows,4,placement.y);put(rows,8,placement.z);put(rows,12,shift);
        double du1=b.u()-a.u(),dv1=b.v()-a.v(),du2=c.u()-a.u(),dv2=c.v()-a.v(),det=du1*dv2-du2*dv1;
        V tangent=(det==0?re:re.mul(dv2/det).sub(rf.mul(dv1/det))).unit();
        for(int i=0;i<3;i++){
            var v=corners.get(i);V p=rest[i];
            var normal=new V(v.nx(),-v.nz(),v.ny());
            V n=inverse.apply(normal).unit();
            output.putFloat((float)p.x).putFloat((float)p.y).putFloat((float)p.z).putFloat(1);
            output.putFloat((float)n.x).putFloat((float)n.y).putFloat((float)n.z).putFloat(0);
            output.putFloat((float)tangent.x).putFloat((float)tangent.y).putFloat((float)tangent.z).putFloat(det<0?-1:1);
            output.putFloat(v.u()).putFloat(v.v()).putFloat(0).putFloat(0);
        }
        return new Batch(output.flip(),rows,3,0,64);
    }

    /** MC flat-surface transport for the original source's effective XY
     * branch. A single physical UV metric is measured over the entire actual
     * bind surface; atlas origins, source material parameters and clocks are
     * retained. Unscoped emissions keep their existing posed 64-byte path. */
    static List<Batch> surfaceBatches(List<Batch> original){
        List<Quad> quads=new ArrayList<>();Map<Batch,List<Quad>> byBatch=new java.util.IdentityHashMap<>();
        double area=0,weightU=0,weightV=0,magnitude=1;
        for(var batch:original){
            if(batch.stride()!=64||batch.legacyVertices()>0)continue;
            var source=batch.vertices().duplicate().order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer();
            List<Quad> local=new ArrayList<>();byBatch.put(batch,local);
            while(source.hasRemaining()){
                int length=Math.min(source.remaining(),96);var q=new Quad(batch,source,source.position(),length);source.position(source.position()+length);local.add(q);quads.add(q);
                for(int i=0;i<q.shade.length;i++)magnitude=Math.max(magnitude,q.point(i).maxAbs());
                for(int first=0;first<q.shade.length;first+=3){
                    var edge1=q.point(first+1).sub(q.point(first));var edge2=q.point(first+2).sub(q.point(first));
                    double a=.5*edge1.cross(edge2).length();
                    double du1=(double)q.raw((first+1)*16+12)-q.raw(first*16+12),dv1=(double)q.raw((first+1)*16+13)-q.raw(first*16+13);
                    double du2=(double)q.raw((first+2)*16+12)-q.raw(first*16+12),dv2=(double)q.raw((first+2)*16+13)-q.raw(first*16+13);
                    double determinant=du1*dv2-du2*dv1;
                    double x=du1*du1+dv1*dv1,y=du1*du2+dv1*dv2,z=du2*du2+dv2*dv2;
                    double largest=(x+z+Math.hypot(x-z,2*y))*.5;
                    if(!(a>0)||!(Math.abs(determinant)>2*Math.ulp(1.)*largest))continue;
                    var ju=edge1.mul(dv2).sub(edge2.mul(dv1)).mul(1/determinant);
                    var jv=edge2.mul(du1).sub(edge1.mul(du2)).mul(1/determinant);
                    area+=a;weightU+=a*ju.dot(ju);weightV+=a*jv.dot(jv);
                    if(q.ju==null){q.ju=ju;q.jv=jv;q.first=first;}
                }
            }
        }
        double scaleU=Math.sqrt(weightU/area),scaleV=Math.sqrt(weightV/area);
        if(!Double.isFinite(scaleU)||!Double.isFinite(scaleV)||scaleU<=0||scaleV<=0)return original;
        for(var q:quads)q.chart(scaleU,scaleV);
        smooth(quads,32*Math.ulp((float)magnitude));
        int bytes=0;for(var q:quads)bytes+=q.shade.length*(q.coded==null?64:80);
        var storage=ByteBuffer.allocateDirect(bytes).order(ByteOrder.LITTLE_ENDIAN);int cursor=0;
        List<Batch> result=new ArrayList<>();
        for(var batch:original){
            var local=byBatch.get(batch);if(local==null){result.add(batch);continue;}
            for(var q:local){int size=q.shade.length*(q.coded==null?64:80);result.add(q.output(storage.slice(cursor,size).order(ByteOrder.LITTLE_ENDIAN)));cursor+=size;}
        }
        return List.copyOf(result);
    }

    private record V(double x,double y,double z){
        V add(V b){return new V(x+b.x,y+b.y,z+b.z);}V sub(V b){return new V(x-b.x,y-b.y,z-b.z);}
        V mul(double s){return new V(x*s,y*s,z*s);}double dot(V b){return x*b.x+y*b.y+z*b.z;}
        V cross(V b){return new V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
        double length(){return Math.sqrt(dot(this));}V unit(){return mul(1/length());}
        double maxAbs(){return Math.max(Math.abs(x),Math.max(Math.abs(y),Math.abs(z)));}
    }
    private record M(V x,V y,V z){
        V apply(V p){return x.mul(p.x).add(y.mul(p.y)).add(z.mul(p.z));}
        M mul(M b){return new M(apply(b.x),apply(b.y),apply(b.z));}
        M inverse(){
            double determinant=x.dot(y.cross(z));
            var a=y.cross(z).mul(1/determinant);var b=z.cross(x).mul(1/determinant);var c=x.cross(y).mul(1/determinant);
            return new M(new V(a.x,b.x,c.x),new V(a.y,b.y,c.y),new V(a.z,b.z,c.z));
        }
    }
    private static M matrix(float[] r){return new M(new V(r[0],r[1],r[2]),new V(r[4],r[5],r[6]),new V(r[8],r[9],r[10]));}
    private static V vector(float[] r,int at){return new V(r[at],r[at+1],r[at+2]);}
    private static void put(float[] r,int at,V v){r[at]=(float)v.x;r[at+1]=(float)v.y;r[at+2]=(float)v.z;}
    private static final class Quad {
        final Batch original;final java.nio.FloatBuffer data;final int base;final V[] shade;
        V ju,jv;int first;M basis,inverse;float[] coded,rows;
        Quad(Batch original,java.nio.FloatBuffer data,int base,int length){
            this.original=original;this.data=data;this.base=base;
            shade=new V[length/16];
            for(int i=0;i<shade.length;i++)shade[i]=normal(i).unit();
        }
        float raw(int index){return data.get(base+index);}
        V triple(int i){return new V(raw(i),raw(i+1),raw(i+2));}
        V point(int i){return triple(i*16);}
        V normal(int i){return triple(i*16+4);}
        void chart(double su,double sv){
            if(ju==null)return;
            var n=ju.cross(jv).unit();basis=new M(ju.mul(1/su),jv.mul(1/sv),n);inverse=basis.inverse();
            var origin=point(first).sub(ju.mul(raw(first*16+12))).sub(jv.mul(raw(first*16+13)));
            var shift=origin.sub(n.mul(n.dot(origin)));double error=0,size=1;
            coded=new float[shade.length*16];data.get(base,coded);
            for(int i=0;i<shade.length;i++){
                var p=point(i);var q=new V(raw(i*16+12)*su,raw(i*16+13)*sv,p.dot(n));
                size=Math.max(size,p.maxAbs());error=Math.max(error,basis.apply(q).add(shift).sub(p).maxAbs());
                put(coded,i*16,q);put(coded,i*16+4,inverse.apply(normal(i)));put(coded,i*16+8,inverse.apply(triple(i*16+8)));
            }
            if(!(error<=64*Math.ulp(1f)*size)){basis=inverse=null;coded=null;return;}
            rows=original.objectRows().clone();var m=matrix(rows).mul(basis);
            var translation=matrix(rows).apply(shift).add(vector(rows,12));
            put(rows,0,m.x);put(rows,4,m.y);put(rows,8,m.z);put(rows,12,translation);
        }
        Batch output(ByteBuffer bytes){
            int stride=coded==null?64:80;
            for(int i=0;i<shade.length;i++){
                for(int k=0;k<16;k++)bytes.putFloat(coded==null?raw(i*16+k):coded[i*16+k]);
                if(coded!=null){var s=inverse.apply(shade[i]);bytes.putFloat((float)s.x).putFloat((float)s.y).putFloat((float)s.z).putFloat(0);}
            }
            return new Batch(bytes.flip(),coded==null?original.objectRows():rows,shade.length,0,stride);
        }
    }
    private record Corner(Quad quad,int index){V point(){return quad.point(index);}}
    private record Edge(int a,int b){static Edge of(int a,int b){return a<b?new Edge(a,b):new Edge(b,a);}}
    private record FaceKey(int lo,int mid,int hi){
        static FaceKey of(int a,int b,int c){
            int lo=Math.min(a,b),hi=Math.max(a,b);
            return new FaceKey(Math.min(lo,c),Math.max(lo,Math.min(hi,c)),Math.max(hi,c));
        }
    }
    private record Triangle(int[] ids,V normal,double a,double b,double c){
        // Last occurrence wins for coincident welded corners, as with Map.put.
        double angle(int id){return id==ids[2]?c:id==ids[1]?b:a;}
    }
    private static double angle(V p,V q,V r){
        var x=q.sub(p);var y=r.sub(p);
        return Math.atan2(x.cross(y).length(),x.dot(y));
    }
    private static int root(int[] parents,int i){while(parents[i]!=i){parents[i]=parents[parents[i]];i=parents[i];}return i;}
    private record Cell(int x,int y,int z) {}
    /** Weld exactly the same Chebyshev neighbours as the source-space tolerance
     * test. An exact duplicate has the same neighbours as its first occurrence. */
    private static int[] weld(List<Corner> corners,double tolerance){
        int[] parents=new int[corners.size()];
        var unique=new HashMap<V,Integer>();
        var cells=new HashMap<Cell,List<Integer>>();
        var points=new V[corners.size()];
        for(int i=0;i<corners.size();i++){
            V point=corners.get(i).point();points[i]=point;parents[i]=i;
            Integer same=unique.putIfAbsent(point,i);
            if(same!=null){parents[i]=root(parents,same);continue;}
            int x=(int)Math.floor(point.x/tolerance),y=(int)Math.floor(point.y/tolerance),z=(int)Math.floor(point.z/tolerance);
            for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++){
                var neighbours=cells.get(new Cell(x+dx,y+dy,z+dz));if(neighbours==null)continue;
                for(int j:neighbours)if(point.sub(points[j]).maxAbs()<=tolerance)parents[root(parents,i)]=root(parents,j);
            }
            cells.computeIfAbsent(new Cell(x,y,z),unused->new ArrayList<>()).add(i);
        }
        for(int i=0;i<parents.length;i++)parents[i]=root(parents,i);
        return parents;
    }
    private static void smooth(List<Quad> quads,double tolerance){
        Map<java.nio.IntBuffer,List<Quad>> frames=new LinkedHashMap<>();
        Batch prior=null;List<Quad> frameQuads=null;
        for(var q:quads){
            if(q.original!=prior){
                prior=q.original;
                int[] bits=new int[16];
                for(int i=0;i<16;i++)bits[i]=Float.floatToRawIntBits(prior.objectRows()[i]);
                frameQuads=frames.computeIfAbsent(java.nio.IntBuffer.wrap(bits),ignored->new ArrayList<>());
            }
            frameQuads.add(q);
        }
        for(var frame:frames.values()){
            List<Corner> corners=new ArrayList<>();for(var q:frame)for(int k=0;k<q.shade.length;k++)corners.add(new Corner(q,k));
            int count=corners.size();int[] ids=weld(corners,tolerance),cornerTriangle=new int[count];
            Arrays.fill(cornerTriangle,-1);
            List<Triangle> triangles=new ArrayList<>();Map<FaceKey,Integer> duplicates=new LinkedHashMap<>();Map<Edge,List<Integer>> edges=new LinkedHashMap<>();
            for(int start=0;start<count;start+=3){
                var a=corners.get(start).point();var b=corners.get(start+1).point();var c=corners.get(start+2).point();
                var e1=b.sub(a);var e2=c.sub(a);var cross=e1.cross(e2);double length=cross.length();
                if(length<=Math.ulp(1.)*Math.max(1,e1.dot(e1)+e2.dot(e2)))continue;
                var n=cross.mul(1/length);var corner=corners.get(start);if(n.dot(corner.quad.normal(corner.index))<0)n=n.mul(-1);
                var key=FaceKey.of(ids[start],ids[start+1],ids[start+2]);
                Integer duplicate=duplicates.get(key);int ti;
                if(duplicate!=null&&triangles.get(duplicate).normal.dot(n)>1-32*Math.ulp(1f))ti=duplicate;
                else{
                    int[] triIds={ids[start],ids[start+1],ids[start+2]};
                    ti=triangles.size();triangles.add(new Triangle(triIds,n,angle(a,b,c),angle(b,c,a),angle(c,a,b)));duplicates.put(key,ti);
                    for(int k=0;k<3;k++)edges.computeIfAbsent(Edge.of(triIds[k],triIds[(k+1)%3]),ignored->new ArrayList<>()).add(ti);
                }
                for(int k=0;k<3;k++)cornerTriangle[start+k]=ti;
            }
            var pending=new java.util.ArrayDeque<Integer>();var fan=new LinkedHashSet<Integer>();
            for(int i=0;i<count;i++){
                if(cornerTriangle[i]<0)continue;
                int id=ids[i];fan.clear();pending.push(cornerTriangle[i]);boolean bad=false;
                while(!pending.isEmpty()){
                    int ti=pending.pop();if(!fan.add(ti))continue;
                    for(int other:triangles.get(ti).ids){if(other==id)continue;var touching=edges.get(Edge.of(id,other));if(touching==null){bad=true;continue;}if(touching.size()>2)bad=true;for(int next:touching)if(!fan.contains(next))pending.push(next);}
                }
                if(bad)continue;
                double sx=0,sy=0,sz=0;
                for(int ti:fan){var triangle=triangles.get(ti);var normal=triangle.normal;double weight=triangle.angle(id);
                    sx+=normal.x*weight;sy+=normal.y*weight;sz+=normal.z*weight;}
                V sum=new V(sx,sy,sz);
                if(sum.length()<=32*Math.ulp(1.))continue;
                var corner=corners.get(i);corner.quad.shade[corner.index]=sum.unit();
            }
        }
    }
    private NativeSolarMcBindSurface(){}
}
