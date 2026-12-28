package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.client.render.HingedMesh;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Matrix4f;

/** Golden-only two-segment MC target: upper arm plus the original continuous
 * forearm/hand surface. Source Hand tracks remain semantic data; the visible
 * lower surface rotates only at the existing elbow, with original UVs/size.
 */
public final class NativeHunterGoldenThirdPersonHands {
    record Vertex(float x,float y,float z,float u,float v,float nx,float ny,float nz) implements HingedMesh.PixelVertex {}
    record Quad(List<Vertex> vertices) implements HingedMesh.PixelQuad { Quad {vertices=List.copyOf(vertices);} }
    record Mesh(List<Quad> upper,List<Quad> forearm,float grow) {
        Mesh {upper=List.copyOf(upper);forearm=List.copyOf(forearm);}
    }
    private record Bridge(Quaternionf originalUpper,Vector3f shoulderShift) {}
    /** Populated only by the actual successful VertexConsumer submission. */
    private static final class UpperCapture {List<Quad> mesh=List.of();int emittedVertices;ModelPart part;}
    private record State(AbstractClientPlayer owner,long parent,Quaternionf elbow,Vector3f palm,
                         long frame,boolean left,Bridge bridge,UpperCapture upperCapture) {}
    private static final Map<ModelPart,State> STATES=new WeakHashMap<>();
    static void endFrame(){STATES.clear();}
    private static final Map<ModelPart,Mesh> MESHES=new WeakHashMap<>();
    private static final float EPS=1e-4f;
    private static final boolean BENDY_CUBE=Arrays.stream(ModelPart.Cube.class.getInterfaces())
        .anyMatch(type->type.getName().equals("io.github.kosmx.bendylib.MutableCuboid"));
    private static final CubeInput ORIGINAL_QUADS=originalQuadsField();
    record CubeInput(java.lang.reflect.Field original,java.lang.reflect.Field vertices,java.lang.reflect.Field normal,
                     java.lang.reflect.Field position,java.lang.reflect.Field u,java.lang.reflect.Field v) {}

    /** Bendy5.1 preserves the unmodified vanilla array in this stable Unique
     * field. Resolve it once; never reset/activate a mutator to collect UVs. */
    private static CubeInput originalQuadsField(){
        if(!BENDY_CUBE)return null;
        try{
            java.lang.reflect.Field found=null;
            for(var field:ModelPart.Cube.class.getDeclaredFields()){
                String name=field.getName();
                // Actual Sponge MethodMapper format: fd{session}${source}originalQuads${hex}.
                if(!name.equals("originalQuads")&&!name.matches("fd[^$]+\\$(?:.*\\$)?originalQuads\\$[0-9a-f]+"))continue;
                if(found!=null)return null;found=field;
            }
            return found==null?null:originalInput(found);
        }catch(ReflectiveOperationException|SecurityException unavailable){return null;}
    }
    /** Fixed MC Polygon/Vertex layout; one-time type-based access avoids mapped private names. */
    static CubeInput originalInput(java.lang.reflect.Field original)throws ReflectiveOperationException{
        if(!original.trySetAccessible()||!original.getType().isArray())return null;
        Class<?> polygon=original.getType().getComponentType();java.lang.reflect.Field vertices=null,normal=null;
        for(var field:polygon.getDeclaredFields()){
            if(field.getType().isArray()){if(vertices!=null)return null;vertices=field;}
            if(field.getType()==Vector3f.class){if(normal!=null)return null;normal=field;}
        }
        if(vertices==null||normal==null||!vertices.trySetAccessible()||!normal.trySetAccessible())return null;
        Class<?> vertex=vertices.getType().getComponentType();java.lang.reflect.Field position=null,u=null,v=null;
        var constructor=vertex.getDeclaredConstructor(Vector3f.class,float.class,float.class);
        if(!constructor.trySetAccessible())return null;
        // Pinned vanilla constructor assigns its second/third arguments to U/V.
        var probe=constructor.newInstance(new Vector3f(),.125f,.875f);
        for(var field:vertex.getDeclaredFields()){
            if(!field.trySetAccessible())return null;
            if(field.getType()==Vector3f.class){if(position!=null)return null;position=field;}
            else if(field.getType()==float.class){float value=field.getFloat(probe);
                if(value==.125f){if(u!=null)return null;u=field;}
                else if(value==.875f){if(v!=null)return null;v=field;}
            }
        }
        return position==null||u==null||v==null?null:new CubeInput(original,vertices,normal,position,u,v);
    }
    static List<Vertex> originalVertices(Object[] polygons,CubeInput input)throws IllegalAccessException{
        var out=new ArrayList<Vertex>();
        for(var polygon:polygons){var normal=(Vector3f)input.normal().get(polygon);
            for(var vertex:(Object[])input.vertices().get(polygon)){var p=(Vector3f)input.position().get(vertex);
                out.add(new Vertex(p.x,p.y,p.z,input.u().getFloat(vertex),input.v().getFloat(vertex),normal.x,normal.y,normal.z));
            }
        }
        return out;
    }

    /** Called by the existing real setupAnim consumer, including installed PlayerAnimator. */
    public static void track(HumanoidModel<?> model,EmoteClient.Sample sample,LivingEntity entity) {
        STATES.remove(model.leftArm);STATES.remove(model.rightArm);
        if(model instanceof PlayerModel<?> p){STATES.remove(p.leftSleeve);STATES.remove(p.rightSleeve);}
        if(!(entity instanceof AbstractClientPlayer player)||!(model instanceof PlayerModel<?> p)||sample==null)return;
        var active=com.atlanticpho.destiny2mod.client.animation.NativeGuardianSuperMotion.goldenPresentation(player,Float.NaN);
        if(active==null||!golden(active.inventoryHash())
            ||ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.GAUNTLET))!=null)return;
        var clip=sample.clip();float time=sample.time();
        var contract=clip.sample("weapon.mc_hand_anchor_contract",time);
        var lp=clip.sample("weapon.mc_left_hand_anchor_pixels",time);var rp=clip.sample("weapon.mc_right_hand_anchor_pixels",time);
        if(!eligible(active.inventoryHash(),contract,lp,rp))return;
        var leftJoint=EmoteClient.joint(sample,"leftArm");var rightJoint=EmoteClient.joint(sample,"rightArm");
        if(leftJoint==null||rightJoint==null)return;
        var shift=clip.sample("weapon.mc_golden_contact_shoulder_shift_pixels",time);
        var shoulder=shift==null?null:new Vector3f(shift);
        long frame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();
        for(int side=0;side<2;side++){
            boolean isLeft=side==0;
            var joint=isLeft?leftJoint:rightJoint;
            var original=clip.sample(isLeft?"weapon.mc_golden_contact_original_left_upper_rotation":"weapon.mc_golden_contact_original_right_upper_rotation",time);
            Bridge bridge=null;
            if(shoulder!=null&&original!=null&&shoulder.lengthSquared()>1e-8f){
                float rad=(float)Math.PI/180;
                bridge=new Bridge(new Quaternionf().rotationZYX(original[2]*rad,original[1]*rad,original[0]*rad),shoulder);
            }
            var palm=new Vector3f(isLeft?lp:rp);
            STATES.put(isLeft?model.leftArm:model.rightArm,new State(player,active.castId(),joint,palm,frame,isLeft,bridge,new UpperCapture()));
            STATES.put(isLeft?p.leftSleeve:p.rightSleeve,new State(player,active.castId(),joint,palm,frame,isLeft,bridge,new UpperCapture()));
        }
    }
    static boolean golden(long inventory){return inventory==375052468L||inventory==375052469L;}
    static boolean eligible(long inventory,float[] contract,float[] left,float[] right){
        return golden(inventory)&&contract!=null&&left!=null&&right!=null
            &&contract[0]==4&&contract[1]==16&&contract[2]==9&&left[1]==9&&right[1]==9;
    }
    /** Geometry point only: the socket capture retains its existing forearm
     * basis. No native Hand full-SRT/translation or new pose is sampled here. */
    public static Vector3f actualPalmPixels(AbstractClientPlayer actor,ModelPart part){
        var state=STATES.get(part);
        if(state==null||state.owner()!=actor
            ||state.frame()!=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame()
            ||!actor.isAlive()||actor.isRemoved()||!part.visible||part.skipDraw)return null;
        var active=com.atlanticpho.destiny2mod.client.animation.NativeGuardianSuperMotion.goldenPresentation(actor,Float.NaN);
        if(active==null||active.castId()!=state.parent()||!golden(active.inventoryHash())
            ||ArmorPlayerLayer.art(actor,ArmorPlayerLayer.visibleStack(actor,ArmorSlot.GAUNTLET))!=null
            ||MESHES.computeIfAbsent(part,NativeHunterGoldenThirdPersonHands::mesh)==null)return null;
        return canonicalPalm(part,state.palm())?new Vector3f(state.palm()):null;
    }
    /** No animation/pose publication: read the final posed part and emit only this target surface. */
    public static boolean render(ModelPart part,PoseStack pose,VertexConsumer buffer,int light,int overlay,int color){
        var state=STATES.get(part);if(state==null)return false;
        var active=com.atlanticpho.destiny2mod.client.animation.NativeGuardianSuperMotion.goldenPresentation(state.owner(),Float.NaN);
        if(active==null||active.castId()!=state.parent()||!golden(active.inventoryHash())||!state.owner().isAlive()||state.owner().isRemoved())return false;
        if(state.frame()!=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame()
            ||ArmorPlayerLayer.art(state.owner(),ArmorPlayerLayer.visibleStack(state.owner(),ArmorSlot.GAUNTLET))!=null)return false;
        return drawGoldenSurface(part,pose,buffer,light,overlay,color,state);
    }
    /** Same deformed upper-skin point used by the shoulder socket consumer. */
    public static Vector3f actualShoulderPixels(AbstractClientPlayer actor,ModelPart part){
        var state=STATES.get(part);
        if(state==null||state.owner()!=actor||state.bridge()==null
            ||state.frame()!=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame()
            ||!part.visible||part.skipDraw||!actor.isAlive()||actor.isRemoved()
            ||ArmorPlayerLayer.art(actor,ArmorPlayerLayer.visibleStack(actor,ArmorSlot.GAUNTLET))!=null)return null;
        var active=com.atlanticpho.destiny2mod.client.animation.NativeGuardianSuperMotion.goldenPresentation(actor,Float.NaN);
        if(active==null||active.castId()!=state.parent()||!golden(active.inventoryHash()))return null;
        var mesh=MESHES.computeIfAbsent(part,NativeHunterGoldenThirdPersonHands::mesh);if(mesh==null)return null;
        return com.atlanticpho.destiny2mod.client.animation.NativeHunterGoldenUpperBridge.position(new Vector3f(),-2-mesh.grow(),capFrame(part,state.bridge()),elbowFrame(state.elbow()));
    }
    private static Matrix4f elbowFrame(Quaternionf elbow){return new Matrix4f().translate(0,4,0).rotate(elbow).translate(0,-4,0);}
    private static Matrix4f capFrame(ModelPart part,Bridge bridge){
        var upper=new Quaternionf().rotationZYX(part.zRot,part.yRot,part.xRot);
        return com.atlanticpho.destiny2mod.client.animation.NativeHunterGoldenUpperBridge.capFrame(
            bridge.originalUpper(),bridge.shoulderShift(),upper,new Vector3f(part.xScale,part.yScale,part.zScale));
    }
    private static boolean drawGoldenSurface(ModelPart part,PoseStack pose,VertexConsumer buffer,int light,int overlay,int color,State state){
        if(!part.visible||part.skipDraw)return true;
        var mesh=MESHES.computeIfAbsent(part,NativeHunterGoldenThirdPersonHands::mesh);if(mesh==null)return false;
        var capture=state.upperCapture();capture.mesh=List.of();capture.emittedVertices=0;capture.part=part;
        var upper=state.bridge()==null?mesh.upper():bridge(mesh.upper(),-2-mesh.grow(),capFrame(part,state.bridge()),elbowFrame(state.elbow()));
        pose.pushPose();
        try{
            part.translateAndRotate(pose);
            capture.emittedVertices=HingedMesh.drawPixels(upper,pose.last(),buffer,color,overlay,light);
            capture.mesh=upper;
            pose.translate(0,.25,0);pose.mulPose(state.elbow());pose.translate(0,-.25,0);
            HingedMesh.drawPixels(mesh.forearm(),pose.last(),buffer,color,overlay,light);
        }finally{pose.popPose();}
        return true;
    }
    private static List<Quad> bridge(List<Quad> original,float capY,Matrix4f frame,Matrix4f elbow){
        var out=new ArrayList<Quad>(original.size()*2);
        var a=new Vector3f();var b=new Vector3f();var c=new Vector3f();var d=new Vector3f();
        var secondary=new Vector3f();
        for(var quad:original){
            var vertices=quad.vertices();
            deform(vertices.get(0),a,secondary,capY,frame,elbow);
            deform(vertices.get(1),b,secondary,capY,frame,elbow);
            deform(vertices.get(2),c,secondary,capY,frame,elbow);
            deform(vertices.get(3),d,secondary,capY,frame,elbow);
            var x=vertices.get(0);var y=vertices.get(1);var z=vertices.get(2);
            var oldNormal=secondary.set(y.x()-x.x(),y.y()-x.y(),y.z()-x.z()).cross(z.x()-x.x(),z.y()-x.y(),z.z()-x.z());
            boolean reverse=oldNormal.dot(x.nx(),x.ny(),x.nz())<0;
            addBridgeTriangle(out,a,b,c,x,y,z,reverse,secondary);
            addBridgeTriangle(out,a,c,d,x,z,vertices.get(3),reverse,secondary);
        }
        return List.copyOf(out);
    }
    private static void deform(Vertex vertex,Vector3f dest,Vector3f secondary,float capY,Matrix4f frame,Matrix4f elbow){
        com.atlanticpho.destiny2mod.client.animation.NativeHunterGoldenUpperBridge.position(
                dest.set(vertex.x(),vertex.y(),vertex.z()),capY,frame,elbow,dest,secondary);
    }
    private static void addBridgeTriangle(List<Quad> out,Vector3f a,Vector3f b,Vector3f c,
            Vertex u,Vertex v,Vertex w,boolean reverse,Vector3f normal){
        normal.set(b).sub(a).cross(c.x-a.x,c.y-a.y,c.z-a.z);
        if(normal.lengthSquared()<1e-12f)return;
        normal.normalize();
        if(reverse)normal.negate();
        var va=normal(a,u,normal);var vb=normal(b,v,normal);var vc=normal(c,w,normal);
        out.add(new Quad(List.of(va,vb,vc,vc)));
    }
    private static Vertex normal(Vector3f p,Vertex v,Vector3f n){return new Vertex(p.x,p.y,p.z,v.u(),v.v(),n.x,n.y,n.z);}
    /** Shared MC surface only. Each owned action retains its independent admission/lifecycle. */
    static boolean drawContinuousSurface(ModelPart part,PoseStack pose,VertexConsumer buffer,int light,int overlay,int color,
                                         Quaternionf elbow){
        if(!part.visible||part.skipDraw)return true;
        var mesh=MESHES.computeIfAbsent(part,NativeHunterGoldenThirdPersonHands::mesh);if(mesh==null)return false;
        pose.pushPose();
        try {
            part.translateAndRotate(pose);HingedMesh.drawPixels(mesh.upper(),pose.last(),buffer,color,overlay,light);
            pose.translate(0,.25,0);pose.mulPose(elbow);pose.translate(0,-.25,0);
            HingedMesh.drawPixels(mesh.forearm(),pose.last(),buffer,color,overlay,light);
        }finally{pose.popPose();}
        return true;
    }
    static boolean canonicalPalm(ModelPart part,Vector3f palm){
        var mesh=MESHES.computeIfAbsent(part,NativeHunterGoldenThirdPersonHands::mesh);if(mesh==null||palm==null)return false;
        float min=Float.POSITIVE_INFINITY,max=Float.NEGATIVE_INFINITY;
        for(var q:mesh.forearm())for(var v:q.vertices()){min=Math.min(min,v.x());max=Math.max(max,v.x());}
        return Math.abs((min+max)*.5f-palm.x)<EPS&&palm.y==9&&palm.z==0;
    }
    /** Actual vanilla3/4px skin or.25inflated sleeve only. Original children stay with their renderer. */
    static Mesh mesh(ModelPart part){
        var collector=new Collector();boolean[] unsupported={false};var identity=new PoseStack();
        part.visit(new PoseStack(),(pose,path,index,cube)->{
            if(!path.isEmpty()){unsupported[0]=true;return;}
            if(BENDY_CUBE){
                if(ORIGINAL_QUADS==null){unsupported[0]=true;return;}
                try{
                    var polygons=(Object[])ORIGINAL_QUADS.original().get(cube);
                    if(polygons==null){unsupported[0]=true;return;}
                    collector.vertices.addAll(originalVertices(polygons,ORIGINAL_QUADS));
                }catch(IllegalAccessException unreadable){unsupported[0]=true;}
            }else cube.compile(identity.last(),collector,0,0,-1);
        });
        if(unsupported[0]||collector.vertices.size()!=24)return null;
        var v=collector.vertices;float lo=Float.POSITIVE_INFINITY,hi=Float.NEGATIVE_INFINITY,minX=lo,maxX=hi,minZ=lo,maxZ=hi;
        for(var a:v){lo=Math.min(lo,a.y());hi=Math.max(hi,a.y());minX=Math.min(minX,a.x());maxX=Math.max(maxX,a.x());minZ=Math.min(minZ,a.z());maxZ=Math.max(maxZ,a.z());}
        float grow=(hi-lo-12)/2,width=maxX-minX-2*grow;
        if(Math.abs(grow)>EPS&&Math.abs(grow-.25f)>EPS||Math.abs(lo+2+grow)>EPS||Math.abs(hi-10-grow)>EPS
            ||Math.abs(width-3)>EPS&&Math.abs(width-4)>EPS||Math.abs(maxZ-minZ-4-2*grow)>EPS)return null;
        // Same single elbow cut as the accepted two-segment skin path.
        // The lower batch keeps every original row/vertex through the tip;
        // no wrist cut, Hand block, cap, warp or size substitution is added.
        List<Quad> upper=new ArrayList<>(),forearm=new ArrayList<>();
        for(int i=0;i<v.size();i+=4){
            var q=v.subList(i,i+4);
            add(upper,clip(q,4,true));
            add(forearm,clip(q,4,false));
        }
        return new Mesh(upper,forearm,grow);
    }
    private static void add(List<Quad> out,List<Vertex> input){
        if(input.size()<3)return;var q=new ArrayList<>(input);if(q.size()==3)q.add(q.getLast());
        if(q.size()!=4)throw new IllegalArgumentException("Unexpected MC skin clip topology");
        // Plane-only remnants of a side are zero area, not an extra joint cap.
        var a=q.get(0);var b=q.get(1);var c=q.get(2);var ab=new Vector3f(b.x()-a.x(),b.y()-a.y(),b.z()-a.z());
        if(ab.cross(new Vector3f(c.x()-a.x(),c.y()-a.y(),c.z()-a.z())).lengthSquared()<1e-12f)return;
        out.add(new Quad(q));
    }
    private static List<Vertex> clip(List<Vertex> in,float y,boolean before){
        if(in.isEmpty())return List.of();var result=new ArrayList<Vertex>();var previous=in.getLast();boolean pi=before?previous.y()<=y:previous.y()>=y;
        for(var current:in){boolean ci=before?current.y()<=y:current.y()>=y;
            if(ci!=pi){float t=(y-previous.y())/(current.y()-previous.y());result.add(new Vertex(lerp(previous.x(),current.x(),t),y,lerp(previous.z(),current.z(),t),lerp(previous.u(),current.u(),t),lerp(previous.v(),current.v(),t),previous.nx(),previous.ny(),previous.nz()));}
            if(ci)result.add(current);previous=current;pi=ci;
        }return result;
    }
    private static float lerp(float a,float b,float t){return a+(b-a)*t;}
    private static final class Collector implements VertexConsumer {
        final List<Vertex> vertices=new ArrayList<>();float x,y,z,u,v,nx,ny,nz;boolean pending;
        private void finish(){if(pending){vertices.add(new Vertex(x,y,z,u,v,nx,ny,nz));pending=false;}}
        public VertexConsumer addVertex(float x,float y,float z){finish();this.x=x*16;this.y=y*16;this.z=z*16;pending=true;return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        public VertexConsumer setUv(float u,float v){this.u=u;this.v=v;return this;}
        public VertexConsumer setUv1(int u,int v){return this;}
        public VertexConsumer setUv2(int u,int v){return this;}
        public VertexConsumer setNormal(float x,float y,float z){nx=x;ny=y;nz=z;if(pending){vertices.add(new Vertex(this.x,this.y,this.z,u,v,nx,ny,nz));pending=false;}return this;}
    }
    private NativeHunterGoldenThirdPersonHands(){}
}
