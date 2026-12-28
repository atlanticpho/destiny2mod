package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** MC posed surfaces for the original Work5 additional material. Captures the
 * existing player/hand draws; it changes no accepted rig, animation or texture.
 * No source character mesh is inferred from an arbitrary MC player model. */
public final class NativeSolarMcMeshCapture {
    /** One actual ModelPart.compile affine, from common initial-model block
     * coordinates to world-relative coordinates. The double-precision camera
     * origin is added only after the affine. Matrices never escape mutable. */
    record BindFrame(Matrix4f worldRelativeFromCommonBind,Vec3 cameraOrigin) {
        BindFrame { worldRelativeFromCommonBind=new Matrix4f(worldRelativeFromCommonBind); }
        @Override public Matrix4f worldRelativeFromCommonBind(){return new Matrix4f(worldRelativeFromCommonBind);}
    }
    record Vertex(Vec3 world,float u,float v,float nx,float ny,float nz,
                  Vec3 bindModelPosition,BindFrame bindFrame) {
        Vertex(Vec3 world,float u,float v,float nx,float ny,float nz){this(world,u,v,nx,ny,nz,null,null);}
    }
    record Surface(long frame,Object level,List<Vertex> vertices,boolean actualBase) { Surface { vertices=List.copyOf(vertices); } }
    private record Key(UUID actor,GuardianPoseSockets.View view) {}
    private static final class FrameSurface {
        final long frame;
        final Object level;
        final List<Vertex> vertices=new ArrayList<>();
        boolean actualBase;
        Surface snapshot;
        FrameSurface(long frame,Object level){this.frame=frame;this.level=level;}
        Surface current(){
            if(snapshot==null)snapshot=new Surface(frame,level,vertices,actualBase);
            return snapshot;
        }
    }
    private static final Map<Key,FrameSurface> surfaces=new LinkedHashMap<>();
    public interface PartScope extends AutoCloseable {
        /** Select a prepared skin deformation without rebuilding its bind matrix per vertex. */
        default void vertex(boolean atJoint,boolean rotated){}
        @Override void close();
    }
    private static final PartScope NO_PART=()->{};
    private record PartContext(Capture capture,ModelPart part,Matrix4f restGlobal) {}
    private record Binding(BindFrame frame,Matrix4f commonBindFromWorldRelative) {}
    private static final ThreadLocal<PartContext> parts=new ThreadLocal<>();

    /** Scope the real render recursion, including independently rendered head
     * and body roots. The immutable initial pose, not current animated fields,
     * supplies the rest hierarchy. Known Cube-derived custom draws supply an
     * explicit geometry scope; other custom draws retain posed capture. */
    public static PartScope beginModelPart(ModelPart part,VertexConsumer buffer) {
        if(!(buffer instanceof Capture capture)||!capture.bindWanted)return NO_PART;
        var previous=parts.get();
        // A custom ModelPart HEAD renderer may run before or inside the
        // render wrapper. Its explicit scope must not apply initialPose twice.
        if(previous!=null&&previous.capture()==capture&&previous.part()==part)return NO_PART;
        var initial=part.getInitialPose();
        var rest=previous!=null&&previous.capture()==capture?new Matrix4f(previous.restGlobal()):new Matrix4f();
        rest.translate(initial.x/16f,initial.y/16f,initial.z/16f)
            .rotate(new Quaternionf().rotationZYX(initial.zRot,initial.yRot,initial.xRot));
        parts.set(new PartContext(capture,part,rest));
        return ()->{if(previous==null)parts.remove();else parts.set(previous);};
    }
    /** Called only around ModelPart's real cube compilation. placedPart is
     * the actual already-composed PoseStack, including parent/entity/FP pose. */
    public static PartScope beginModelPartCompile(ModelPart part,PoseStack.Pose placedPart,VertexConsumer buffer) {
        return beginModelPartGeometry(part,placedPart,buffer);
    }
    /** The actual affine also applies to our Cube-clipped bend renderer. Its
     * upper/lower emission supplies its own final PoseStack after bending. */
    public static PartScope beginModelPartGeometry(ModelPart part,PoseStack.Pose placedPart,VertexConsumer buffer) {
        if(!(buffer instanceof Capture capture)||!capture.bindWanted)return NO_PART;
        var context=parts.get();if(context==null||context.capture()!=capture||context.part()!=part)return NO_PART;
        var next=geometryBinding(context,placedPart.pose());if(next==null)return NO_PART;
        var previous=capture.binding;
        capture.binding=next;
        return ()->capture.binding=previous;
    }
    /** A joined skin has three actual local transforms: stationary segment,
     * rotated segment and shared ring. Keep each vertex's original bind point
     * when its visible position is deformed; surface effects consume both. */
    public static PartScope beginJointModelPartGeometry(ModelPart part,PoseStack.Pose placedPart,VertexConsumer buffer,
            float pivot,Quaternionf rotation,Quaternionf seam){
        if(!(buffer instanceof Capture capture)||!capture.bindWanted)return NO_PART;
        var context=parts.get();if(context==null||context.capture()!=capture||context.part()!=part)return NO_PART;
        var base=geometryBinding(context,placedPart.pose());
        var moved=geometryBinding(context,new Matrix4f(placedPart.pose()).translate(0,pivot,0).rotate(rotation).translate(0,-pivot,0));
        var joined=geometryBinding(context,new Matrix4f(placedPart.pose()).translate(0,pivot,0).rotate(seam).translate(0,-pivot,0));
        var previous=capture.binding;
        return new PartScope(){
            @Override public void vertex(boolean atJoint,boolean rotated){capture.binding=atJoint?joined:rotated?moved:base;}
            @Override public void close(){capture.binding=previous;}
        };
    }
    private static Binding geometryBinding(PartContext context,Matrix4f placedPart){
        var capture=context.capture();
        var relative=new Matrix4f(capture.transform.posedToWorldRelative()).mul(placedPart)
            .mul(new Matrix4f(context.restGlobal()).invert());
        var inverse=new Matrix4f(relative).invert();
        return !relative.isFinite()||!inverse.isFinite()?null:new Binding(new BindFrame(relative,capture.transform.cameraOrigin()),inverse);
    }
    static void beginFrame(){surfaces.clear();}
    static void clear(){surfaces.clear();NativeVoidShieldMaterial.clear();}
    private static boolean wanted(AbstractClientPlayer player) {
        return NativeFistsStartPresentation.hasActiveMcSurface(player)||NativeTripmineRecipientSurface.wanted(player)||NativeProximityKnifeTargetSurface.wanted(player)||NativeHammerStrikePresentation.hasActiveMcSurface(player)||NativeBurningMaulPresentation.hasActiveMcSurface(player)||NativeBladeBarrageFxPresentation.hasActiveMcSurface(player)||NativeSongOfFlamePresentation.hasActiveMcSurface(player)||NativeWellOfRadianceParticles.hasActiveMcSurface(player)||NativeSolarGrenadeFactory.liveCasts().stream().anyMatch(cast->cast.modelOverrides().hasActiveMcSurface(player));
    }
    public static void body(PoseStack pose,PlayerModel<AbstractClientPlayer> model,AbstractClientPlayer player,int light) {
        if(!wanted(player))return;
        var actual=current(player,GuardianPoseSockets.View.THIRD_PERSON);
        if(songOwner(player)&&actual!=null&&actual.actualBase())return;
        var transform=GuardianPoseSockets.modelCaptureTransform(player,GuardianPoseSockets.View.THIRD_PERSON);
        if(transform.isEmpty())return;
        var capture=new Capture(null,player,GuardianPoseSockets.View.THIRD_PERSON,transform.get());
        model.renderToBuffer(pose,capture,light,OverlayTexture.NO_OVERLAY,-1);capture.publish();
    }
    /** Wrap the actual hand consumer, including the already accepted native
     * skill arms. ModelPart's transformed positions/normals are retained. */
    public static VertexConsumer hand(VertexConsumer original,AbstractClientPlayer player) {
        if(!wanted(player))return original;
        var transform=GuardianPoseSockets.modelCaptureTransform(player,GuardianPoseSockets.View.FIRST_PERSON);
        return transform.isEmpty()?original:new Capture(original,player,GuardianPoseSockets.View.FIRST_PERSON,transform.get());
    }
    private static boolean songOwner(LivingEntity actor) {
        return actor instanceof AbstractClientPlayer player&&(NativeSongOfFlamePresentation.hasActiveMcSurface(player)||NativeFistsStartPresentation.hasActiveMcSurface(player));
    }
    /** Song opts into its actual player base draw. Other player abilities keep
     * the existing socket-layer capture; Living target capture is unchanged. */
    public static VertexConsumer living(VertexConsumer original,LivingEntity actor) {
        if((actor instanceof AbstractClientPlayer?!songOwner(actor):!NativeProximityKnifeTargetSurface.wanted(actor))&&!NativeFistsBodyMaterialStack.hasActiveMcSurface(actor))return original;
        var mc=Minecraft.getInstance();
        if(!GuardianPoseSockets.worldPass()||mc.level==null||actor.level()!=mc.level
            ||mc.level.getEntity(actor.getId())!=actor||actor.isRemoved()||!actor.isAlive()
            ||(actor.isInvisible()&&!com.atlanticpho.destiny2mod.client.VoidCloakClient.visibleToViewer(actor))||actor.isSpectator())return original;
        var view=GuardianPoseSockets.currentWorldView();
        if(view.isEmpty()||!RenderSystem.getModelViewMatrix().equals(view.get(),1e-4f))return original;
        var inverse=new org.joml.Matrix4f(view.get()).invert();
        if(!inverse.isFinite())return original;
        var transform=new GuardianPoseSockets.ModelCaptureTransform(inverse.mul(RenderSystem.getModelViewMatrix()),
            mc.gameRenderer.getMainCamera().getPosition(),GuardianPoseSockets.frame(),mc.level);
        return new Capture(original,actor,GuardianPoseSockets.View.THIRD_PERSON,transform,true);
    }
    /** The real outer armor draw, after slot visibility, model hooks and pose.
     * Only Song's active paid owner adds this geometry to its surface. */
    public static VertexConsumer armor(VertexConsumer original,LivingEntity actor) {
        if(!(actor instanceof AbstractClientPlayer)&&NativeFistsBodyMaterialStack.hasActiveMcSurface(actor)){
            var mc=Minecraft.getInstance();var view=GuardianPoseSockets.currentWorldView();
            if(!GuardianPoseSockets.worldPass()||mc.level==null||actor.level()!=mc.level||mc.level.getEntity(actor.getId())!=actor
                    ||actor.isRemoved()||!actor.isAlive()||(actor.isInvisible()&&!com.atlanticpho.destiny2mod.client.VoidCloakClient.visibleToViewer(actor))||actor.isSpectator()||view.isEmpty()
                    ||!RenderSystem.getModelViewMatrix().equals(view.get(),1e-4f))return original;
            var inverse=new Matrix4f(view.get()).invert();if(!inverse.isFinite())return original;
            var transform=new GuardianPoseSockets.ModelCaptureTransform(inverse.mul(RenderSystem.getModelViewMatrix()),
                    mc.gameRenderer.getMainCamera().getPosition(),GuardianPoseSockets.frame(),mc.level);
            return new Capture(original,actor,GuardianPoseSockets.View.THIRD_PERSON,transform);
        }
        if(!songOwner(actor))return original;
        var player=(AbstractClientPlayer)actor;
        var transform=GuardianPoseSockets.modelCaptureTransform(player,GuardianPoseSockets.View.THIRD_PERSON);
        return transform.isEmpty()?original:new Capture(original,player,GuardianPoseSockets.View.THIRD_PERSON,transform.get());
    }
    /** Used around the real vanilla base-armor call, never trim or glint. */
    public static MultiBufferSource armorBuffers(MultiBufferSource original,LivingEntity actor) {
        if(!songOwner(actor)&&!NativeFistsBodyMaterialStack.hasActiveMcSurface(actor))return original;
        return type->armor(original.getBuffer(type),actor);
    }
    /** Ordinary equipped-arm fallback; native skill arms already use hand(). */
    public static VertexConsumer armorHand(VertexConsumer original,AbstractClientPlayer player) {
        return songOwner(player)?hand(original,player):original;
    }
    public static void finishLivingCapture(VertexConsumer consumer) {
        if(consumer instanceof Capture capture)capture.publish();
    }
    static Surface current(AbstractClientPlayer player,GuardianPoseSockets.View view) {
        return current((LivingEntity)player,view);
    }
    static Surface current(LivingEntity player,GuardianPoseSockets.View view) {
        var result=surfaces.get(new Key(player.getUUID(),view));
        return result!=null&&result.frame==GuardianPoseSockets.frame()&&result.level==player.level()?result.current():null;
    }
    private static final class Capture implements VertexConsumer {
        private final VertexConsumer original;
        private final LivingEntity player;
        private final GuardianPoseSockets.View view;
        private final GuardianPoseSockets.ModelCaptureTransform transform;
        private final Matrix4f toWorld;
        private final Key key;
        private final boolean actualBase;
        private final boolean bindWanted;
        private Binding binding;
        private FrameSurface target;
        private int pending;
        private Vec3 point;
        private Vec3 bindPoint;
        private BindFrame bindFrame;
        private float u,v,nx,ny,nz;
        Capture(VertexConsumer original,LivingEntity player,GuardianPoseSockets.View view,
                GuardianPoseSockets.ModelCaptureTransform transform) {
            this(original,player,view,transform,false);
        }
        Capture(VertexConsumer original,LivingEntity player,GuardianPoseSockets.View view,
                GuardianPoseSockets.ModelCaptureTransform transform,boolean actualBase) {
            this.original=original;this.player=player;this.view=view;this.transform=transform;this.actualBase=actualBase;
            key=new Key(player.getUUID(),view);
            toWorld=transform.posedToWorldRelative();
            bindWanted=songOwner(player);
        }
        private void finish(){
            if(point==null)return;
            if(target==null){
                target=original==null?null:surfaces.get(key);
                if(target==null){
                    target=new FrameSurface(transform.frame(),transform.level());
                    surfaces.put(key,target);
                }
            }
            target.vertices.add(new Vertex(point,u,v,nx,ny,nz,bindPoint,bindFrame));
            point=null;
            pending++;
        }
        void publish() {
            finish();
            if(pending==0)return;
            target.actualBase|=actualBase;
            target.snapshot=null;
            pending=0;
        }
        @Override public VertexConsumer addVertex(float x,float y,float z) {
            finish();if(original!=null)original.addVertex(x,y,z);
            var p=new Vector3f(x,y,z).mulPosition(toWorld);
            point=transform.cameraOrigin().add(p.x,p.y,p.z);bindPoint=null;bindFrame=null;
            if(binding!=null){
                var rest=new Vector3f(p).mulPosition(binding.commonBindFromWorldRelative());
                bindPoint=new Vec3(rest.x,rest.y,rest.z);bindFrame=binding.frame();
            }
            u=v=nx=ny=nz=0;return this;
        }
        @Override public VertexConsumer setColor(int r,int g,int b,int a){if(original!=null)original.setColor(r,g,b,a);return this;}
        @Override public VertexConsumer setUv(float u,float v){if(original!=null)original.setUv(u,v);this.u=u;this.v=v;return this;}
        @Override public VertexConsumer setUv1(int u,int v){if(original!=null)original.setUv1(u,v);return this;}
        @Override public VertexConsumer setUv2(int u,int v){if(original!=null)original.setUv2(u,v);return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z) {
            if(original!=null)original.setNormal(x,y,z);
            var n=new Vector3f(x,y,z).mulDirection(toWorld).normalize();nx=n.x;ny=n.y;nz=n.z;
            // MC model quads emit the normal last. Publish the exact completed
            // four vertices without waiting for a later renderer/frame.
            finish();if(original!=null&&pending==4)publish();return this;
        }
    }
    private NativeSolarMcMeshCapture(){}
}
