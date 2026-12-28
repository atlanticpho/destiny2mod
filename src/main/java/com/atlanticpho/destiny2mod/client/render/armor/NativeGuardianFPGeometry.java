package com.atlanticpho.destiny2mod.client.render.armor;
import com.atlanticpho.destiny2mod.client.render.FixedMesh;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.joml.Vector3f;
import org.joml.Quaternionf;

/** MC view-arm geometry with one continuous elbow-to-fingertip surface.
 *
 * Source shoulder/elbow/wrist poses are never moved here. The accepted armor
 * uses an inner-edge arm pivot, while the independent FP skeleton and skin
 * use a central axis. Only render vertices are rebased to that explicit MC
 * frame; the original Art, JSON and artist projects remain unchanged.
 */
public final class NativeGuardianFPGeometry {
    public static final float PIXEL=1f/16;
    public static final float UPPER_PIXELS=4;
    public static final float FOREARM_PIXELS=4;
    public static final float HAND_PIXELS=2;
    public static final float LOWER_PIXELS=FOREARM_PIXELS+HAND_PIXELS;
    private static final float PLANE_EPSILON=1e-6f;

    public record Origin(float x,float y,float z) {
        public Origin {
            if(!Float.isFinite(x)||!Float.isFinite(y)||!Float.isFinite(z))
                throw new IllegalArgumentException("Nonfinite FP geometry origin");
        }
    }
    /** Origins in the original baked ModelPart block coordinates. */
    public record Bind(Origin upper,Origin forearm,Origin hand) {
        public Bind {
            java.util.Objects.requireNonNull(upper);
            java.util.Objects.requireNonNull(forearm);
            java.util.Objects.requireNonNull(hand);
            if(hand.y()<=forearm.y())throw new IllegalArgumentException("FP wrist must follow elbow");
        }
    }
    public record Vertex(float x,float y,float z,float u,float v,float nx,float ny,float nz) {}
    /** Local vertices, already subtracting sourceOriginBlocks. QUADS topology.
     * Triangles produced by clipping are encoded as (a,b,c,c).
     */
    public static final class Part {
        private final Origin origin;
        private final FixedMesh mesh;
        private final float maxX;
        private final List<Vertex> vertices;
        public Part(List<Vertex> source,Origin origin){
            this.origin=java.util.Objects.requireNonNull(origin);
            float[] data=new float[source.size()*8];
            int i=0;
            float right=Float.NEGATIVE_INFINITY;
            for(var v:source){
                right=Math.max(right,v.x);
                data[i++]=v.x;data[i++]=v.y;data[i++]=v.z;
                data[i++]=v.u;data[i++]=v.v;
                data[i++]=v.nx;data[i++]=v.ny;data[i++]=v.nz;
            }
            maxX=right;
            mesh=FixedMesh.quads(data);
            // Geometry diagnostics read the very same packed values. Do not
            // retain a second graph of boxed vertices for every glove variant.
            vertices=new java.util.AbstractList<>(){
                public int size(){return data.length/8;}
                public Vertex get(int index){
                    int k=java.util.Objects.checkIndex(index,size())*8;
                    return new Vertex(data[k],data[k+1],data[k+2],data[k+3],
                        data[k+4],data[k+5],data[k+6],data[k+7]);
                }
            };
        }
        public List<Vertex> vertices(){return vertices;}
        public FixedMesh mesh(){return mesh;}
        public Origin sourceOriginBlocks(){return origin;}
        public float maxX(){return maxX;}
    }
    public record Diagnostics(int sourceUpperQuads,int sourceLowerQuads,int wristCoplanarQuads,
                              int wristStraddlingQuads,int forearmQuads,int handQuads,int sourceOwnedHandQuads) {}
    /** FP drawing uses continuousForearm, including the original glove.
     * The split parts remain available for explicit geometry readers;
     * shield clearance uses the same original binds.
     */
    public record Geometry(Part upper,Part forearm,Part hand,Part continuousForearm,Diagnostics diagnostics) {}
    /** Golden's rigid MC skin pieces, clipped from the original full12px cube.
     * Internal joints remain open; no new cap or texture region is invented.
     */
    public record SkinGeometry(Part upper,Part forearm,Part hand) {}


    public static float upperScale(float upperLengthPixels) {return length(upperLengthPixels)/UPPER_PIXELS;}
    public static float lowerScale(float lowerLengthPixels) {return length(lowerLengthPixels)/FOREARM_PIXELS;}
    /** Read the actual baked cube's original quads/UVs once, before splitting.
     * Original side rows0..4/4..10/10..12 become physical4/4/2px. The original
     * top and bottom caps stay with their original endpoint and original UV.
     */
    public static SkinGeometry skin(net.minecraft.client.model.geom.ModelPart fullArm) {
        var source=new SkinVertices();
        fullArm.render(new com.mojang.blaze3d.vertex.PoseStack(),source,0,0,-1);source.finish();
        var upper=new ArrayList<Vertex>();var forearm=new ArrayList<Vertex>();var hand=new ArrayList<Vertex>();
        float low=Float.POSITIVE_INFINITY,high=Float.NEGATIVE_INFINITY;
        for(var v:source.vertices){low=Math.min(low,v.y());high=Math.max(high,v.y());}
        // CubeDeformation stretches the original twelve UV rows across the
        // inflated Y extent. Split at UV row4/10, not physical Y4/10, so a
        // transparent glove never borrows the preceding cuff texture row.
        float row=(high-low)/12,elbow=low+4*row,wrist=low+10*row;
        var topOrigin=new Origin(0,0,0);var elbowOrigin=new Origin(0,elbow,0);var wristOrigin=new Origin(0,wrist,0);
        for(int offset=0;offset<source.vertices.size();offset+=4) {
            var quad=source.vertices.subList(offset,offset+4);
            int top=upper.size();
            emit(upper,clip(quad,elbow,true),topOrigin);
            skinY(upper,top,low*(1-(4*PIXEL-low)/(elbow-low)),(4*PIXEL-low)/(elbow-low));
            var lower=clip(quad,elbow,false);
            if(!lower.isEmpty()) {
                int start=forearm.size();
                emit(forearm,clip(lower,wrist,true),elbowOrigin);
                skinY(forearm,start,0,4*PIXEL/(wrist-elbow));
            }
            int start=hand.size();
            emit(hand,clip(quad,wrist,false),wristOrigin);
            skinY(hand,start,0,(2*PIXEL+high-12*PIXEL)/(high-wrist));
        }
        return new SkinGeometry(new Part(upper,topOrigin),
            new Part(forearm,elbowOrigin),new Part(hand,wristOrigin));
    }
    private static void skinY(List<Vertex> vertices,int start,float offset,float scale) {
        for(int i=start;i<vertices.size();i++) {
            var v=vertices.get(i);
            vertices.set(i,new Vertex(v.x(),offset+v.y()*scale,v.z(),v.u(),v.v(),v.nx(),v.ny(),v.nz()));
        }
    }
    private static final class SkinVertices implements com.mojang.blaze3d.vertex.VertexConsumer {
        private final List<Vertex> vertices=new ArrayList<>();
        private float x,y,z,u,v,nx,ny,nz;private boolean pending;
        void finish(){if(pending){vertices.add(new Vertex(x,y,z,u,v,nx,ny,nz));pending=false;}}
        @Override public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x,float y,float z) {
            finish();this.x=x;this.y=y;this.z=z;pending=true;return this;
        }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r,int g,int b,int a){return this;}
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv(float u,float v){this.u=u;this.v=v;return this;}
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int u,int v){return this;}
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int u,int v){return this;}
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float x,float y,float z){nx=x;ny=y;nz=z;return this;}
    }
    /** Before geometry scale, one canonical pixel beyond the wrist. The
     * continuous display hand keeps this offset on the forearm axis.
     */
    public static Vector3f handCenter(float lowerLengthPixels) {
        return new Vector3f(0,length(lowerLengthPixels)*PIXEL/FOREARM_PIXELS,0);
    }
    /** Elbow-relative block position of the canonical continuous MC palm.
     * The existing geometric contract has a 6px continuous lower segment
     * and a palm point 5px from the elbow, scaled by lowerLength/4.
     * This is not the texture center of its final two UV rows: the eight
     * lower rows map to 6px, independently of any custom skin artwork.
     * Source Hand rotation remains semantic, without a separate hand mesh.
     * Socket and held-source consumers share this single position contract.
     */
    public static Vector3f continuousPalm(float lowerLengthPixels) {
        return handCenter(lowerLengthPixels).add(0,length(lowerLengthPixels)*PIXEL,0);
    }
    /** Compatibility entry for existing continuous-forearm consumers. */
    public static Vector3f forearmPalm(float lowerLengthPixels) {
        return continuousPalm(lowerLengthPixels);
    }
    /** Geometry bind only, after the independent source Hand rotation.
     * Authored hand_back/knuckles: right -X, left +X; thumbs: both -Z.
     * Source semantic frame: palmar -Z, thumb right -X / left +X.
     * These proper quarter turns match both landmarks while retaining +Y.
     * Socket/prop rotations already contain Hand R and must not consume this.
     * Skin has no anatomical mesh landmarks: its body-inner face uses this
     * explicit MC palm convention, independent of arbitrary custom skin art.
     */
    public static Quaternionf handModelRotation(boolean left) {
        return new Quaternionf().rotationY((left?-1:1)*(float)Math.PI/2);
    }
    /** Two canonical forearm pixels from the source elbow. */
    public static float shieldElbowCenterY(float lowerLengthPixels) {
        return 2*length(lowerLengthPixels)*PIXEL/FOREARM_PIXELS;
    }
    private static float length(float value) {
        if(!Float.isFinite(value)||value<=0||value>32)throw new IllegalArgumentException("Invalid FP limb length");
        return value;
    }

    /** Every listed model has its own checked artist hand origin (+/-1,8,0)
     * relative to arm, with glove wrist8/tip10. Techsec was checked separately.
     * Evidence: held_grip_camera_20261012/client_batch_run1/
     * arm_bind_geometry_audit_run1/arm_bind_geometry_evidence.json.
     * Unknown geometry receives no guessed binding.
     */
    public static Bind currentBind(ArmorArtAssets.Art art,boolean left) {
        if(art==null||!art.texture().getNamespace().equals("destiny2mod"))return null;
        if(!art.armBinds().isEmpty())return art.armBinds().get(left?"left_arm":"right_arm");
        boolean admitted=switch(art.texture().getPath()) {
            case "textures/armor/brave_titan/male.png","textures/armor/brave_titan/female.png",
                 "textures/armor/techsec/male.png","textures/armor/techsec/female.png",
                 "textures/armor/daring_hunter/male.png","textures/armor/daring_hunter/female.png",
                 "textures/armor/wise_warlock/male.png","textures/armor/wise_warlock/female.png" -> true;
            default -> false;
        };
        if(!admitted)return null;
        float x=left?PIXEL:-PIXEL;
        return new Bind(new Origin(x,0,0),new Origin(x,UPPER_PIXELS*PIXEL,0),
                        new Origin(x,(UPPER_PIXELS+FOREARM_PIXELS)*PIXEL,0));
    }

    public static Geometry armor(ArmorArtAssets.Art art,boolean left) {
        return art==null?null:art.firstPerson().get(left);
    }

    static Geometry split(ArmorArtAssets.Art art,boolean left,Bind bind) {
        String bone=left?"left_arm":"right_arm";
        var upper=new ArrayList<Vertex>();var forearm=new ArrayList<Vertex>();var hand=new ArrayList<Vertex>();
        var continuousForearm=new ArrayList<Vertex>();
        int upperQuads=0,lowerQuads=0,coplanar=0,straddling=0,ownedHand=0;
        float wristPlane=bind.hand().y();
        // Brave/Techsec's original named hand/palm cube starts atY7.94,
        // crossing the wrist by0.06px. Its original SIX closed faces belong
        // together to the hand; slicing its four sides would open the cube.
        // Admit the exact source-derived box only when every face is present
        // once. No general tolerance classifies an unknown cuff as a hand.
        boolean wholePalm=completeOriginalPalm(art,bone,bind);
        var quad=new ArrayList<Vertex>(4);
        for(var batch:art.batches()) {
            if(!batch.bone().equals(bone)||!(batch.segment().equals("upper")||batch.segment().equals("lower")))continue;
            float[] values=batch.vertices();

            for(int offset=0;offset<values.length;offset+=32) {
                quad.clear();
                for(int i=0;i<4;i++)quad.add(vertex(values,offset+i*8));
                if(batch.segment().equals("upper")) {
                    upperQuads++;emit(upper,quad,bind.upper());continue;
                }
                lowerQuads++;
                // Preserve each original lower-arm/glove face exactly once.
                // FP drawing retains this complete continuous lower surface.
                // The optional wrist-split readers below do not change it.
                emit(continuousForearm,quad,bind.forearm());
                float low=Float.POSITIVE_INFINITY,high=Float.NEGATIVE_INFINITY;
                for(var v:quad){low=Math.min(low,v.y());high=Math.max(high,v.y());}
                if(Math.abs(low-wristPlane)<=PLANE_EPSILON&&Math.abs(high-wristPlane)<=PLANE_EPSILON)coplanar++;
                if(low<wristPlane-PLANE_EPSILON&&high>wristPlane+PLANE_EPSILON)straddling++;
                if(wholePalm&&originalPalmFace(quad,bind)>=0) {
                    emit(hand,quad,bind.hand());ownedHand++;continue;
                }
                // A whole face on the wrist plane is intentionally retained in
                // BOTH parts, providing each independent rigid piece its face.
                emit(forearm,clip(quad,wristPlane,true),bind.forearm());
                emit(hand,clip(quad,wristPlane,false),bind.hand());
            }
        }
        return new Geometry(new Part(upper,bind.upper()),new Part(forearm,bind.forearm()),new Part(hand,bind.hand()),
            new Part(continuousForearm,bind.forearm()),
            new Diagnostics(upperQuads,lowerQuads,coplanar,straddling,forearm.size()/4,hand.size()/4,ownedHand));
    }
    private static boolean completeOriginalPalm(ArmorArtAssets.Art art,String bone,Bind bind) {
        String texture=art.texture().getPath();
        if(!(texture.startsWith("textures/armor/brave_titan/")||texture.startsWith("textures/armor/techsec/")))return false;
        int[] faces=new int[6];
        for(var batch:art.batches())if(batch.bone().equals(bone)&&batch.segment().equals("lower")) {
            var v=batch.vertices();
            for(int offset=0;offset<v.length;offset+=32) {
                var quad=List.of(vertex(v,offset),vertex(v,offset+8),vertex(v,offset+16),vertex(v,offset+24));
                int face=originalPalmFace(quad,bind);if(face>=0)faces[face]++;
            }
        }
        for(int count:faces)if(count!=1)return false;
        return true;
    }
    /** Exact authored palm component: X side1+/-2.04px, Y7.94..10px,
     * Z+/-2.04px. Artist cube UUIDs and bake-matched original quads are saved
     * in the independent arm-bind evidence directory. Plane epsilon is only
     * the exporter's float rounding tolerance, not a cuff reach allowance.
     */
    private static int originalPalmFace(List<Vertex> quad,Bind bind) {
        float[] low={bind.hand().x()-2.04f*PIXEL,7.94f*PIXEL,-2.04f*PIXEL};
        float[] high={bind.hand().x()+2.04f*PIXEL,10*PIXEL,2.04f*PIXEL};
        int corners=0;
        for(var v:quad) {
            int corner=0;
            for(int axis=0;axis<3;axis++) {
                float coordinate=axis==0?v.x():axis==1?v.y():v.z();
                if(Math.abs(coordinate-low[axis])<=PLANE_EPSILON)continue;
                if(Math.abs(coordinate-high[axis])<=PLANE_EPSILON)corner|=1<<axis;
                else return -1;
            }
            if((corners&(1<<corner))!=0)return -1;
            corners|=1<<corner;
        }
        for(int axis=0;axis<3;axis++)for(int side=0;side<2;side++) {
            int plane=0;
            for(int corner=0;corner<8;corner++)if(((corner>>axis)&1)==side)plane|=1<<corner;
            if(corners==plane)return axis*2+side;
        }
        return -1;
    }
    private static Vertex vertex(float[] v,int i) {
        return new Vertex(v[i],v[i+1],v[i+2],v[i+3],v[i+4],v[i+5],v[i+6],v[i+7]);
    }
    /** Convex polygon clipping preserves original winding and all attributes.
     * It clips existing surfaces; it does not invent new cap geometry.
     */
    private static List<Vertex> clip(List<Vertex> input,float plane,boolean below) {
        var result=new ArrayList<Vertex>(5);
        var a=input.getLast();boolean aInside=inside(a,plane,below);
        for(var b:input) {
            boolean bInside=inside(b,plane,below);
            if(aInside!=bInside)result.add(intersection(a,b,plane));
            if(bInside)result.add(b);
            a=b;aInside=bInside;
        }
        // Plane vertices can be emitted as both a retained endpoint and an
        // intersection. Remove adjacent identical attributes, not UV seams.
        for(int i=result.size()-1;i>0;i--)if(same(result.get(i),result.get(i-1)))result.remove(i);
        if(result.size()>1&&same(result.getFirst(),result.getLast()))result.removeLast();
        return result;
    }
    private static boolean inside(Vertex v,float plane,boolean below) {
        return below?v.y()<=plane+PLANE_EPSILON:v.y()>=plane-PLANE_EPSILON;
    }
    private static Vertex intersection(Vertex a,Vertex b,float plane) {
        float denominator=b.y()-a.y();
        float t=denominator==0?0:Math.clamp((plane-a.y())/denominator,0,1);
        float nx=lerp(a.nx(),b.nx(),t),ny=lerp(a.ny(),b.ny(),t),nz=lerp(a.nz(),b.nz(),t);
        float n=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
        if(n>1e-8f){nx/=n;ny/=n;nz/=n;}else{nx=a.nx();ny=a.ny();nz=a.nz();}
        return new Vertex(lerp(a.x(),b.x(),t),plane,lerp(a.z(),b.z(),t),
            lerp(a.u(),b.u(),t),lerp(a.v(),b.v(),t),nx,ny,nz);
    }
    private static float lerp(float a,float b,float t) {return a+(b-a)*t;}
    private static boolean same(Vertex a,Vertex b) {
        return Math.abs(a.x()-b.x())<PLANE_EPSILON&&Math.abs(a.y()-b.y())<PLANE_EPSILON
            &&Math.abs(a.z()-b.z())<PLANE_EPSILON&&Math.abs(a.u()-b.u())<PLANE_EPSILON
            &&Math.abs(a.v()-b.v())<PLANE_EPSILON&&Math.abs(a.nx()-b.nx())<PLANE_EPSILON
            &&Math.abs(a.ny()-b.ny())<PLANE_EPSILON&&Math.abs(a.nz()-b.nz())<PLANE_EPSILON;
    }
    private static void emit(List<Vertex> output,List<Vertex> polygon,Origin origin) {
        if(polygon.size()<3)return;
        if(polygon.size()==4){for(var v:polygon)output.add(local(v,origin));return;}
        for(int i=1;i<polygon.size()-1;i++) {
            var a=local(polygon.getFirst(),origin);var b=local(polygon.get(i),origin);var c=local(polygon.get(i+1),origin);
            output.add(a);output.add(b);output.add(c);output.add(c);
        }
    }
    private static Vertex local(Vertex v,Origin origin) {
        return new Vertex(v.x()-origin.x(),v.y()-origin.y(),v.z()-origin.z(),v.u(),v.v(),v.nx(),v.ny(),v.nz());
    }
    private NativeGuardianFPGeometry() {}
}
