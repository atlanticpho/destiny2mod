package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.client.animation.listener.model.*;
import com.atlanticpho.destiny2mod.client.bedrock.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector2f;
import org.joml.Vector4f;
import java.util.*;

/** MC adapter for the source reticle's engine-owned screen offset.
 * Uses the rendered pose and the authored ADS pose, never a synthesized recoil
 * curve or the first rendered frame (which may already be firing/equipping).
 */
public final class AdsReticleMotion {
    private record Reference(ObjectAnimation animation, Map<String,Matrix4f> poses) {}
    private static final Map<BedrockGunModel, Reference> references = new WeakHashMap<>();
    private static final Map<float[],Vector4f> centers = new WeakHashMap<>();
    private static Matrix4f delta, handProjection, base;
    private static Matrix4f hudDelta;
    private record HudReference(ObjectAnimation hip,ObjectAnimation ads,List<BedrockPart> bones,List<Runnable> channels){
        Matrix4f pose(){
            for(var update:channels)update.run();
            var neutral=new PoseStack();
            for(var bone:bones)bone.translateAndRotateAndScale(neutral);
            return neutral.last().pose();
        }
    }
    private static final Map<BedrockGunModel,HudReference> hudReferences=new WeakHashMap<>();
    private static float neutralAim;
    private static float depthScale=1;
    private static BedrockGunModel activeModel;
    private static Reference activeReference;
    private static Vector2f opticalOffset;
    private static int opticalPriority;
    private static ItemStack owner;
    private static int ownerSlot=-1;
    private static Object level;
    private static long capturedFrame = Long.MIN_VALUE;
    public static long applied;
    public static float lastX, lastY;
    public static boolean appliedThisFrame;
    public static float alignmentX,alignmentY;
    public static Vector2f actualOpticNdc,neutralOpticNdc;
    public static boolean authoredEyeThisFrame;
    private AdsReticleMotion() {}

    public static void beginFrame() {
        delta=null; hudDelta=null; handProjection=null; owner=null; ownerSlot=-1; level=null; appliedThisFrame=false;
        activeModel=null;activeReference=null;base=null;opticalOffset=null;opticalPriority=0;
        actualOpticNdc=null;neutralOpticNdc=null;
        authoredEyeThisFrame=false;
        alignmentX=0;alignmentY=0;
        capturedFrame=Long.MIN_VALUE;
        depthScale=1;
    }

    public static void capture(PoseStack rendered, BedrockGunModel model, ItemStack stack, ObjectAnimation reference) {
        captureActual(rendered,model,stack,reference);
    }
    private static Matrix4f captureActual(PoseStack rendered,BedrockGunModel model,ItemStack stack,ObjectAnimation reference){
        beginFrame();
        var mc=Minecraft.getInstance();
        var path=model.getMuzzleFlashPosPath();
        if(reference==null || path==null || path.size()<2 || mc.player==null || mc.level==null
                || !mc.options.getCameraType().isFirstPerson() || !NativeWeaponInstance.same(stack,mc.player.getMainHandItem()))return null;
        // Follow the weapon-owned socket's animated parent, not the stationary
        // iron_view camera placement node and not the muzzle-flash effect itself.
        var bones=path.subList(0,path.size()-1);
        var cached=references.get(model);
        if(cached==null || cached.animation()!=reference) {
            cached=new Reference(reference,new HashMap<>());
            references.put(model,cached);
        }
        var actual=new PoseStack();
        for(var bone:bones)bone.translateAndRotateAndScale(actual);
        base=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(rendered.last().pose());
        var rest=new Matrix4f(base).mul(referencePose(model,cached,bones.getLast()));
        if(!rest.isFinite() || Math.abs(rest.determinant())<1e-8f)return null;
        var current=new Matrix4f(base).mul(actual.last().pose());
        delta=new Matrix4f(current).mul(rest.invert());
        handProjection=new Matrix4f(RenderSystem.getProjectionMatrix());
        if(!delta.isFinite() || !handProjection.isFinite()){beginFrame();return null;}
        owner=stack;ownerSlot=mc.player.getInventory().selected;level=mc.level;activeModel=model;activeReference=cached;
        depthScale=com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(stack)
            .map(d->d.getNativeHandFov()==null?1f:d.getNativeHandFov().reticleDepthScale()).orElse(1f);
        capturedFrame=com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq();
        return current;
    }

    /** Common HUD motion uses its own hip/ADS neutral pose. Comparing hip fire
     * with ADS rest incorrectly includes the entire aiming placement offset. */
    public static void capture(PoseStack rendered,BedrockGunModel model,ItemStack stack,
                               ObjectAnimation ads,ObjectAnimation hip,float aim) {
        var actual=captureActual(rendered,model,stack,ads);
        if(actual==null||hip==null)return;
        neutralAim=Math.clamp(aim,0,1);
        var cached=hudReferences.get(model);
        if(cached==null || cached.hip()!=hip || cached.ads()!=ads) {
            if(hip.getMaxEndTimeS()<=0 || ads.getMaxEndTimeS()<=0
                    || !hip.getChannels().keySet().equals(ads.getChannels().keySet()))return;
            for(var entry:hip.getChannels().entrySet()) {
                var other=ads.getChannels().get(entry.getKey());
                if(entry.getValue().size()!=other.size())return;
                for(var channel:entry.getValue()){
                    int matches=0;
                    for(var candidate:other)if(candidate.type==channel.type)matches++;
                    if(matches!=1)return;
                }
            }
            var neutral=new ObjectAnimation(hip);
            neutral.bindPoseBlend(ads,()->neutralAim,true);
            var path=model.getMuzzleFlashPosPath();
            var copies=new ArrayList<BedrockPart>();var updates=new ArrayList<Runnable>();
            for(var bone:path.subList(0,path.size()-1)){
                var copy=new BedrockPart(bone.name);
                copy.setPos(bone.x,bone.y,bone.z);
                copy.xRot=bone.getInitRotX();copy.yRot=bone.getInitRotY();copy.zRot=bone.getInitRotZ();
                copies.add(copy);
                var channels=neutral.getChannels().get(bone.name);if(channels==null)continue;
                var wrapper=new ModelRendererWrapper(copy);
                for(var channel:channels){
                    var listener=switch(channel.type){
                        case TRANSLATION -> new ModelTranslateListener(model,wrapper,bone.name);
                        case ROTATION -> new ModelRotateListener(wrapper);
                        case SCALE -> new ModelScaleListener(wrapper);
                    };
                    updates.add(()->listener.update(channel.getResult(0),false));
                }
            }
            cached=new HudReference(hip,ads,copies,updates);
            hudReferences.put(model,cached);
        }
        var neutral=new Matrix4f(base).mul(cached.pose());
        if(neutral.isFinite()&&Math.abs(neutral.determinant())>=1e-8f)hudDelta=actual.mul(neutral.invert());
    }

    /** CUI/plain sprites have no authored virtual depth. Follow the rendered
     * gun's angular delta instead of inventing a distance or a recoil curve.
     * Native ADS meshes continue to use their own depth/physical optic anchor. */
    public static Vector2f hudOffset() {
        if(!hasCapture() || hudDelta==null)return null;
        var direction=hudDelta.transform(new Vector4f(0,0,-1,0));direction.w=1;
        return projectPoints(handProjection,new Vector4f(0,0,-1,1),direction);
    }

    public static boolean translateHud(net.minecraft.client.gui.GuiGraphics graphics) {
        var motion=hudOffset();
        if(motion==null)return !hasCapture() || hudDelta==null;
        float dx=motion.x*graphics.guiWidth()*.5f,dy=-motion.y*graphics.guiHeight()*.5f;
        graphics.pose().translate(dx,dy,0);
        applied++;lastX=dx;lastY=dy;appliedThisFrame=true;
        return true;
    }

    private static Matrix4f referencePose(BedrockGunModel model,Reference reference,BedrockPart target) {
        return reference.poses().computeIfAbsent(target.name,key->{
            var bones=new ArrayList<BedrockPart>();
            for(var bone=target;bone!=null;bone=bone.getParent())bones.addFirst(bone);
            var neutral=new PoseStack();
            for(var bone:bones) {
                var copy=new BedrockPart(bone.name);
                copy.setPos(bone.x,bone.y,bone.z);
                copy.xRot=bone.getInitRotX();copy.yRot=bone.getInitRotY();copy.zRot=bone.getInitRotZ();
                var wrapper=new ModelRendererWrapper(copy);
                var channels=reference.animation().getChannels().get(bone.name);
                if(channels!=null)for(var channel:channels) {
                    var listener=switch(channel.type) {
                        case TRANSLATION -> new ModelTranslateListener(model,wrapper,bone.name);
                        case ROTATION -> new ModelRotateListener(wrapper);
                        case SCALE -> new ModelScaleListener(wrapper);
                    };
                    listener.update(channel.getResult(0),false);
                }
                copy.translateAndRotateAndScale(neutral);
            }
            return new Matrix4f(neutral.last().pose());
        });
    }

    /** Align only the authored neutral ADS pose. Using the current firing pose
     * here would cancel source recoil and freeze the luminous sight again. */
    public static boolean alignOptic(PoseStack rendered,String bone,float[] point,float aim) {
        if(!hasCapture() || point==null || point.length!=3 || aim<=0)return false;
        var part=activeModel.getNode(bone);if(part==null)return false;
        var rest=new Matrix4f(base).mul(referencePose(activeModel,activeReference,part))
            .transform(new Vector4f(point[0],point[1],point[2],1));
        if(!rest.isFinite() || rest.z>=0)return false;
        float weight=Math.clamp(aim,0f,1f);weight=weight*weight*(3-2*weight);
        alignmentX=-rest.x*weight;alignmentY=-rest.y*weight;
        var view=new Matrix4f(RenderSystem.getModelViewMatrix());
        var adjustment=new Matrix4f(view).invert().translate(alignmentX,alignmentY,0).mul(view);
        rendered.last().pose().set(adjustment.mul(rendered.last().pose()));
        return true;
    }

    /** A decoded lens surface supplies its own physical plane. A generic virtual
     * depth would move a scoped dot differently from its luminous sight surface.
     * Only verified optical material programs qualify; body emission/flow does not.
     */
    public static void captureOptic(String bone,Matrix4fc rendered,float[] vertices,String program) {
        captureOptic(bone,rendered,vertices,program,null);
    }
    public static void captureOptic(String bone,Matrix4fc rendered,float[] vertices,String program,float[] anchor) {
        captureOptic(bone,rendered,vertices,program,anchor,false);
    }
    public static void captureOptic(String bone,Matrix4fc rendered,float[] vertices,String program,float[] anchor,boolean authoredEye) {
        int priority="d2_lens_radial_cube_v1".equals(program)?2:"d2_lens_gear_cube_v1".equals(program)?1:0;
        if(anchor!=null)priority=3;
        if(activeModel==null || priority==0 || priority<=opticalPriority || vertices.length<8)return;
        var part=activeModel.getNode(bone);if(part==null)return;
        var center=anchor!=null?new Vector4f(anchor[0],anchor[1],anchor[2],1):centers.computeIfAbsent(vertices,v->{
            float[] lo={Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY};
            float[] hi={Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY};
            for(int k=0;k+7<v.length;k+=8)for(int axis=0;axis<3;axis++) {
                lo[axis]=Math.min(lo[axis],v[k+axis]);hi[axis]=Math.max(hi[axis],v[k+axis]);
            }
            return new Vector4f((lo[0]+hi[0])/32f,(lo[1]+hi[1])/32f,(lo[2]+hi[2])/32f,1);
        });
        var rest=new Matrix4f(base).mul(referencePose(activeModel,activeReference,part)).transform(new Vector4f(center));
        var current=rendered.transform(new Vector4f(center));
        if(anchor!=null){
            var a=handProjection.transform(new Vector4f(current));var b=handProjection.transform(new Vector4f(rest));
            if(a.w>0&&b.w>0){actualOpticNdc=new Vector2f(a.x/a.w,a.y/a.w);neutralOpticNdc=new Vector2f(b.x/b.w,b.y/b.w);}
        }
        var value=projectPoints(handProjection,rest,current);
        // The HUD reticle's neutral origin is the eye's forward axis, not the
        // luminous artwork centroid. Follow the surface's motion relative to
        // its authored rest position without baking that artwork offset into
        // the screen reticle. This also preserves recoil on an offset sight.
        authoredEyeThisFrame=authoredEye;
        opticalOffset=value;opticalPriority=priority;
    }

    /** The source HUD mesh keeps its own projection/size. Its motion anchor,
     * however, must use the same metre-to-block scale as the moving weapon.
     * Physical optic anchors already inherit that scale through their mesh.
     */
    public static Vector2f offset(float depth) {
        if(!hasCapture())return null;
        return opticalPriority>0?(opticalOffset==null?null:new Vector2f(opticalOffset)):projectOffset(delta,handProjection,depth*depthScale);
    }

    public static boolean hasCapture() {
        var mc=Minecraft.getInstance();
        return delta!=null && capturedFrame==com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq()
                && mc.player!=null && mc.level==level && mc.player.getInventory().selected==ownerSlot
                && NativeWeaponInstance.same(owner,mc.player.getMainHandItem())
                && mc.options.getCameraType().isFirstPerson();
    }
    public static long capturedFrame() { return capturedFrame; }

    public static Vector2f projectOffset(Matrix4fc motion, Matrix4fc projection, float depth) {
        if(!Float.isFinite(depth) || depth<=0)return null;
        var origin=new Vector4f(0,0,-depth,1);
        return projectPoints(projection,new Vector4f(origin),motion.transform(origin));
    }

    private static Vector2f projectPoints(Matrix4fc projection,Vector4f rest,Vector4f current) {
        projection.transform(rest);projection.transform(current);
        if(!rest.isFinite() || !current.isFinite() || rest.w<=0 || current.w<=0 || current.z < -current.w)return null;
        return new Vector2f(current.x/current.w-rest.x/rest.w,current.y/current.w-rest.y/rest.w);
    }
}
