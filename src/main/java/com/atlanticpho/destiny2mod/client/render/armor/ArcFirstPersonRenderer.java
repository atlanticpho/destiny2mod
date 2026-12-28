package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.ability.HunterActionRules;
import com.atlanticpho.destiny2mod.client.animation.HunterFirstPersonPose;
import com.atlanticpho.destiny2mod.client.render.IrisGunHandCompat;
import net.minecraft.world.item.ItemStack;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** The reference throw stays first person: stow gun, left-arm release, follow-through, draw. */
public final class ArcFirstPersonRenderer {
    private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new ByteBufferBuilder(65536));
    // Reinterpreted dip -> inward rising punch -> retract. Values are camera-space,
    // never Mindbender's absolute hand offsets or its 1.5x forearm scale.
    private static final float[][] PUNCH={
        {0,.52f,-.46f,-.24f,35,18,0},
        {2,.59f,-.59f,-.12f,40,24,-10},
        {3,.50f,-.51f,-.20f,58,15,-5},
        {6,.18f,-.16f,-.58f,100,-18,32},
        {7,.21f,-.23f,-.52f,92,-12,26},
        {10,.47f,-.58f,-.16f,46,15,8},
        {12,.52f,-.46f,-.24f,35,18,0}
    };
    // tick, camera-space shoulder x/y/z, pitch/yaw/roll. Positive X pitch points down-arm forward.
    private static final float[][] ARM={
        {4,-1.0f,-.35f,-.12f,125,-20,-35},
        {6,-.72f,.04f,-.22f,115,-32,-25},
        {7,-.46f,-.20f,-.40f,86,-28,-12},
        {9,-.42f,-.26f,-.36f,78,-22,-8},
        {12,-.46f,-.38f,-.28f,58,-16,5},
        {16,-.62f,-.68f,-.12f,35,-10,16},
        {20,-.95f,-1.15f,0,12,0,24}
    };
    public static boolean renderHand(RenderHandEvent event) {
        var mc=Minecraft.getInstance();var player=mc.player;
        if(player==null||!mc.options.getCameraType().isFirstPerson())return false;
        // The real Golden owned FP route must run before the generic super
        // hand suppression. Its state uses the accepted paid parent and source
        // clock; activation144 still has no fabricated FP clip.
        if(com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.firstPerson(player,event.getPartialTick())!=null
                &&NativeGuardianFirstPersonRenderer.renderHand(event))return true;
        if(com.atlanticpho.destiny2mod.client.SuperClient.active(player)
                ||com.atlanticpho.destiny2mod.ability.NativeDaybreakEquipmentActions.action(GuardianActionClient.actionKind(player))){event.setCanceled(true);return true;}
        if(NativeGuardianFirstPersonRenderer.renderHand(event))return true;
        float melee=GuardianActionClient.meleeTime(player,event.getPartialTick());
        int action=GuardianActionClient.actionKind(player);
        float blinkTime=GuardianActionClient.blinkTime(player,event.getPartialTick());
        if(blinkTime>=0){
            float t=blinkTime;
            // Gun lowers for two ticks, then returns during the last three ticks through castLower.
            if(t<.5f||t>=HunterActionRules.BLINK_FP_TICKS-2)return false;
            event.setCanceled(true);
            if(IrisGunHandCompat.skipCurrentPass(ItemStack.EMPTY))return true;
            if(event.getHand()!=InteractionHand.MAIN_HAND||t>=5)return true;
            drawBlinkLeft(event,t);return true;
        }
        // These charged actions have independent source first-person profiles above.
        if(action==25||action==26||action==40)return false;
        if(melee>=0&&melee<12)return drawRightHand(event,PUNCH,melee,.3f);
        float time=GuardianActionClient.throwTime(player,event.getPartialTick());
        boolean skip=action==SKIP_THROW;
        if(skip?time<.5f||time>=HunterActionRules.SKIP_TICKS
            :!com.atlanticpho.destiny2mod.client.render.NativeGunFov.pulseThrowOwnsHandPass(action,time))return false;
        event.setCanceled(true);
        if(IrisGunHandCompat.skipCurrentPass(ItemStack.EMPTY))return true;
        if(event.getHand()!=InteractionHand.MAIN_HAND||!skip&&time<4||time>=20||player.isInvisible())return true;
        var authored=skip?hunterArm("skip_throw",time):null;
        float armTime=skip?(time<=8?time*7/8:7+(time-8)*13/12):time;
        var pose=event.getPoseStack();pose.pushPose();
        try {
            if(authored!=null){pose.translate(authored.x(),authored.y(),authored.z());pose.mulPose(authored.rotation());}
            else{
                float[] v=sample(armTime);pose.translate(v[0],v[1],v[2]);
                pose.mulPose(Axis.YP.rotationDegrees(v[4]));
                pose.mulPose(Axis.XP.rotationDegrees(v[3]));
                pose.mulPose(Axis.ZP.rotationDegrees(v[5]));
            }
            pose.scale(1,-1,-1);
            pose.translate(-.3125,-.125,0);
            // This invokes RenderArmEvent, preserving equipped gauntlets and skin fallback.
            if(mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)
                renderHandAndCapture(renderer,event,player,true,authored);
            BUFFERS.endBatch();
        } finally {pose.popPose();}
        return true;
    }
    /** Hunter FP clip is a local shoulder rig. Supply the camera anchor; BB owns arm/joint rotation. */
    private static void drawBlinkLeft(RenderHandEvent event,float t){
        var mc=Minecraft.getInstance();var authored=hunterArm("hunter_blink_fp",t);
        if(authored==null)return;
        var pose=event.getPoseStack();pose.pushPose();
        try{
            pose.translate(authored.x(),authored.y(),authored.z());pose.mulPose(authored.rotation());
            pose.scale(1,-1,-1);pose.translate(-.3125,-.125,0);
            if(mc.getEntityRenderDispatcher().getRenderer(mc.player) instanceof PlayerRenderer renderer)renderHandAndCapture(renderer,event,mc.player,true,authored);
            BUFFERS.endBatch();
        }finally{pose.popPose();}
    }
    private static HunterFirstPersonPose drawingLeft;
    public static org.joml.Quaternionf hunterElbow(float partial){
        if(drawingLeft!=null)return drawingLeft.elbow();
        var player=Minecraft.getInstance().player;
        if(player==null)return null;
        int action=GuardianActionClient.actionKind(player);
        var authored=action==HUNTER_BLINK?hunterArm("hunter_blink_fp",GuardianActionClient.blinkTime(player,partial)):
            action==SKIP_THROW?hunterArm("skip_throw",GuardianActionClient.throwTime(player,partial)):null;
        return authored==null?null:authored.elbow();
    }
    private static HunterFirstPersonPose hunterArm(String name,float time){return HunterFirstPersonPose.sample(com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.get(name),time);}
    /** 右手按帧表在相机空间采样绘制；`offsetX` 是肩点在相机空间的原偏移（挥拳 +0.3，施法 0）。 */
    private static boolean drawRightHand(RenderHandEvent event,float[][] frames,float t,float offsetX) {
        var mc=Minecraft.getInstance();var player=mc.player;
        event.setCanceled(true);if(event.getHand()!=InteractionHand.MAIN_HAND)return true;
        float[] punch=sample(frames,t);
        var pose=event.getPoseStack();pose.pushPose();
        try{
            // Keep the right shoulder/hand; reverse the swing toward screen-left.
            // Reflect yaw and roll only, not the shoulder's camera-space side.
            pose.translate(punch[0]+offsetX,punch[1],punch[2]);
            pose.mulPose(Axis.YP.rotationDegrees(-punch[4]));pose.mulPose(Axis.XP.rotationDegrees(punch[3]));pose.mulPose(Axis.ZP.rotationDegrees(-punch[5]));
            pose.scale(1,-1,-1);pose.translate(.3125,-.125,0);
            if(mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)renderHandAndCapture(renderer,event,player,false,null);
            BUFFERS.endBatch();
        }finally{pose.popPose();}return true;
    }
    /** Capture after renderLeft/RightHand has finished setting the skin ModelPart or drawing armor. */
    private static void renderHandAndCapture(PlayerRenderer renderer,RenderHandEvent event,
                                            net.minecraft.client.player.AbstractClientPlayer player,boolean left,HunterFirstPersonPose arm) {
        var pose=event.getPoseStack();
        if(left){
            var previous=drawingLeft;drawingLeft=arm;
            try{renderer.renderLeftHand(pose,BUFFERS,event.getPackedLight(),player);}
            finally{drawingLeft=previous;}
        }
        else renderer.renderRightHand(pose,BUFFERS,event.getPackedLight(),player);
        pose.pushPose();
        try{
            boolean armored=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,
                com.atlanticpho.destiny2mod.armor.ArmorSlot.GAUNTLET))!=null;
            if(armored)pose.translate(left?.3125:-.3125,.125,0);
            else (left?renderer.getModel().leftArm:renderer.getModel().rightArm).translateAndRotate(pose);
            var shoulder=left?com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.LEFT_SHOULDER:
                com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.RIGHT_SHOULDER;
            com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.capture(player,
                com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.View.FIRST_PERSON,shoulder,pose,0,0,0,event.getPartialTick());
            // ArmorFirstPersonRenderer applies this exact elbow only to equipped left forearms.
            // Skin fallback remains the actual straight rendered skin, never an imagined bent arm.
            if(armored&&left&&arm!=null){
                var elbow=arm.elbow();
                if(elbow!=null){pose.translate(0,.25,0);pose.mulPose(elbow);pose.translate(0,-.25,0);}
            }
            var hand=left?com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.LEFT_HAND:
                com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.RIGHT_HAND;
            com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.capture(player,
                com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.View.FIRST_PERSON,hand,pose,0,.5625,0,event.getPartialTick());
        }finally{pose.popPose();}
    }
    private static float[] sample(float t) {return sample(ARM,t);}
    private static float[] sample(float[][] frames,float t) {
        float[] a=frames[0],b=frames[frames.length-1];
        for(int i=1;i<frames.length;i++)if(t<=frames[i][0]){a=frames[i-1];b=frames[i];break;}
        float f=Math.clamp((t-a[0])/(b[0]-a[0]),0,1);f=f*f*(3-2*f);
        float[] result=new float[6];for(int i=0;i<6;i++)result[i]=a[i+1]+(b[i+1]-a[i+1])*f;
        return result;
    }
    public static float gunLower(float time) {
        int duration=currentAction()==SKIP_THROW?HunterActionRules.SKIP_TICKS:26;
        if(time<0||time>=duration)return 0;
        float w=Math.clamp(Math.min(time/3,(duration-time)/3),0,1);return w*w*(3-2*w);
    }
    /** 连锁闪电（16 tick 施法）的枪身下压权重：3 tick 内压下，13 tick 起回位。 */
    public static float castLower(float time) {
        var player=Minecraft.getInstance().player;
        int duration=player!=null&&GuardianActionClient.blinkTime(player,0)>=0?HunterActionRules.BLINK_FP_TICKS:16;
        if(time<0||time>=duration)return 0;
        float w=Math.clamp(Math.min(time/3,(duration-time)/3),0,1);return w*w*(3-2*w);
    }
    private static int currentAction(){var p=Minecraft.getInstance().player;return p==null?0:GuardianActionClient.actionKind(p);}
    private ArcFirstPersonRenderer(){}
}
