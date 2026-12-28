package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;

/** Evaluate the native camera and weapon together, before either consumer.
 * RenderHand reuses that evaluation rather than advancing the animation twice.
 * No vertex work, extra render pass, or historical pose is retained here.
 */
public final class NativeFirstPersonFrame {
    private static GunDisplayInstance display;
    private static Object level;
    private static ItemStack owner;
    private static int slot = -1;
    private static long frame = Long.MIN_VALUE;
    private static boolean pendingHand;
    private static final org.joml.Quaternionf cameraRotation = new org.joml.Quaternionf();
    private static WorldPose worldPose;
    private static boolean worldIsolated;
    public static long worldIsolations;
    public record GuardianCameraSample(float depth,org.joml.Matrix4f before,org.joml.Matrix4f after) {}
    public interface Scope extends AutoCloseable { @Override void close(); }
    private static final Scope NOOP=()->{};
    public static long evaluations, reused, cameraFrame = Long.MIN_VALUE, bodyFrame = Long.MIN_VALUE;
    public static float partialTick, inputYaw, inputPitch, legacyLookWeight;
    private NativeFirstPersonFrame() {}

    public static boolean nativePose(GunDisplayInstance value) {
        return value.getAnimationStateMachine() instanceof
            com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
    }

    public static void prepare(GunDisplayInstance value, ItemStack stack, float partial) {
        var mc = Minecraft.getInstance();
        long current = ClientEvent.frameSeq();
        if (current != 0 && frame == current && display == value && level == mc.level
                && mc.player != null && slot == mc.player.getInventory().selected
                && NativeWeaponInstance.same(owner, stack)) {
            reused++;
            return;
        }
        // A skipped hand pass must not leave yesterday's model/camera offsets
        // in the next evaluation. AnimationController writes additive channels.
        if (pendingHand && display != null) {
            display.getGunModel().cleanAnimationTransform();
            display.getGunModel().cleanCameraAnimationTransform();
        }
        var machine = value.getAnimationStateMachine();
        machine.processContextIfExist(context -> {
            context.setCurrentGunItem(stack);
            context.setPartialTicks(partial);
        });
        machine.update();
        cameraRotation.set(value.getGunModel().getCameraAnimationObject().rotationQuaternion);
        frame = current; display = value; level = mc.level; owner = stack;
        slot = mc.player == null ? -1 : mc.player.getInventory().selected;
        partialTick = partial;
        inputYaw = mc.player == null ? 0 : mc.player.getViewYRot(partial);
        inputPitch = mc.player == null ? 0 : mc.player.getViewXRot(partial);
        evaluations++;
        pendingHand = true;
    }

    public static long preparedFrame() { return frame; }
    public static void cameraConsumed() { cameraFrame = frame; }
    public static void bodyConsumed(float lookWeight) { bodyFrame = frame; legacyLookWeight = lookWeight; }
    /** ItemInHandRenderer applies Rx then Ry before posting RenderHandEvent.
     * Remove that host-only delayed look in reverse order. The authored native
     * pose and camera remain intact, including recoil and movement layers. */
    public static void neutralizeVanillaLook(com.mojang.blaze3d.vertex.PoseStack pose,
            net.minecraft.client.player.LocalPlayer player,float partial) {
        float pitch=player.getViewXRot(partial)-net.minecraft.util.Mth.lerp(partial,player.xBobO,player.xBob);
        float yaw=player.getViewYRot(partial)-net.minecraft.util.Mth.lerp(partial,player.yBobO,player.yBob);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-yaw*.1f));
        pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-pitch*.1f));

    }
    /** Apply one camera-space eye separation to arms, held props and captured
     * sockets together. Conjugate through the actual hand parent: host bob or
     * a shader's model-view matrix must not rotate this into a shoulder shift.
     * Only translation changes; source curves, arm widths and lengths do not. */
    public static void guardianCameraSpace(com.mojang.blaze3d.vertex.PoseStack pose,float depth){
        if(!Float.isFinite(depth)||depth<0||depth>2)throw new IllegalArgumentException("Invalid guardian FP eye depth");
        var before=new org.joml.Matrix4f(com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix()).mul(pose.last().pose());
        if(!before.isFinite()||Math.abs(before.determinant())<1e-8f)return;
        var local=new org.joml.Vector3f(0,0,-depth).mulDirection(new org.joml.Matrix4f(before).invert());
        pose.translate(local.x,local.y,local.z);

    }
    /** RenderHand already performs the normal cleanup. Only a skipped hand
     * requires cleanup at the next prepare, avoiding a second bone traversal. */
    public static void finished(GunDisplayInstance value) { if(display==value)pendingHand=false; }
    public static org.joml.Quaternionf cameraRotation(GunDisplayInstance value) {
        return display==value?cameraRotation:value.getGunModel().getCameraAnimationObject().rotationQuaternion;
    }

    /** Shared models drawn between CameraSetup and RenderHand must see their
     * world pose. Snapshot only when such a world draw actually occurs; reuse
     * its storage and never rebuild vertices or advance the animation. */
    public static Scope worldScope(BedrockGunModel model) {
        if(!pendingHand||worldIsolated||display==null||display.getGunModel()!=model)return NOOP;
        if(worldPose==null||worldPose.model!=model)worldPose=new WorldPose(model);
        worldPose.save();worldIsolated=true;worldIsolations++;
        model.cleanAnimationTransform();model.cleanCameraAnimationTransform();

        return worldPose;
    }
    private static final class WorldPose implements Scope {
        private final BedrockGunModel model;
        private final BedrockPart[] parts;
        private final float[] values;
        private final boolean[] visible;
        private final org.joml.Quaternionf camera=new org.joml.Quaternionf();
        private final org.joml.Vector3f rotation=new org.joml.Vector3f(),translation=new org.joml.Vector3f();
        WorldPose(BedrockGunModel model){
            this.model=model;var nodes=new java.util.LinkedHashSet<BedrockPart>();
            for(String name:model.getIndexBones().keySet()){var part=model.getNode(name);if(part!=null)nodes.add(part);}
            if(model.getRootNode()!=null)nodes.add(model.getRootNode());
            parts=nodes.toArray(BedrockPart[]::new);values=new float[parts.length*10];visible=new boolean[parts.length];
        }
        void save(){
            for(int i=0;i<parts.length;i++){var p=parts[i];int n=i*10;
                values[n]=p.offsetX;values[n+1]=p.offsetY;values[n+2]=p.offsetZ;
                values[n+3]=p.additionalQuaternion.x;values[n+4]=p.additionalQuaternion.y;values[n+5]=p.additionalQuaternion.z;values[n+6]=p.additionalQuaternion.w;
                values[n+7]=p.xScale;values[n+8]=p.yScale;values[n+9]=p.zScale;visible[i]=p.visible;
            }
            camera.set(model.getCameraAnimationObject().rotationQuaternion);
            var constraint=model.getConstraintObject();if(constraint!=null){rotation.set(constraint.rotationConstraint);translation.set(constraint.translationConstraint);}
        }
        @Override public void close(){
            try{
                for(int i=0;i<parts.length;i++){var p=parts[i];int n=i*10;
                    p.offsetX=values[n];p.offsetY=values[n+1];p.offsetZ=values[n+2];
                    p.additionalQuaternion.set(values[n+3],values[n+4],values[n+5],values[n+6]);
                    p.xScale=values[n+7];p.yScale=values[n+8];p.zScale=values[n+9];p.visible=visible[i];
                }
                model.getCameraAnimationObject().rotationQuaternion.set(camera);
                var constraint=model.getConstraintObject();if(constraint!=null){constraint.rotationConstraint.set(rotation);constraint.translationConstraint.set(translation);}

            }finally{worldIsolated=false;}
        }
    }
    static void releaseWorld(Object world){if(level==world){display=null;level=null;owner=null;slot=-1;pendingHand=false;worldPose=null;worldIsolated=false;frame=Long.MIN_VALUE;}}
}
