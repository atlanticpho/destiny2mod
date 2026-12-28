package com.atlanticpho.destiny2mod.client.mobility;
import com.atlanticpho.destiny2mod.client.gui.CharacterCollectionScreen;

import java.util.*;
import com.atlanticpho.destiny2mod.mobility.*;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import net.minecraft.client.*;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class EmoteClient {
    public static final KeyMapping KEY=new KeyMapping("key.destiny2mod.emote",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_B,"key.categories.destiny2mod");
    private static final Map<UUID,EmotePacket> STATES=new HashMap<>();
    private static net.minecraft.client.multiplayer.ClientLevel level;
    private static final Map<net.minecraft.client.model.HumanoidModel<?>,net.minecraft.client.model.geom.PartPose[]> SAVED=new WeakHashMap<>();
    private static final String[] POSITION_KEYS={"head.position","torso.position","leftArm.position","rightArm.position","leftLeg.position","rightLeg.position"};
    private static final String[] ROTATION_KEYS={"head.rotation","torso.rotation","leftArm.rotation","rightArm.rotation","leftLeg.rotation","rightLeg.rotation"};
    private static net.minecraft.client.model.geom.ModelPart[] parts(net.minecraft.client.model.HumanoidModel<?> m){return new net.minecraft.client.model.geom.ModelPart[]{m.head,m.body,m.leftArm,m.rightArm,m.leftLeg,m.rightLeg};}
    public static void resetModel(net.minecraft.client.model.HumanoidModel<?> m){var saved=SAVED.remove(m);if(saved!=null){var parts=parts(m);for(int i=0;i<parts.length;i++)parts[i].loadPose(saved[i]);}}
    public static void applyModel(net.minecraft.world.entity.LivingEntity entity,net.minecraft.client.model.HumanoidModel<?> m,float partial){
        if(!(entity instanceof Player p))return;
        var s=presentation(p,partial);
        if(s==null)
            s=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(p,partial);
        EmoteSkinParts.track(m,s,entity,partial);
        // The optional library applies the same sibling transforms. Skin and armor
        // still share our exact joint rotation, rather than two different bend solvers.
        if(s==null||com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())return;
        var parts=parts(m);var saved=new net.minecraft.client.model.geom.PartPose[parts.length];
        for(int i=0;i<parts.length;i++)saved[i]=parts[i].storePose();
        SAVED.put(m,saved);
        for(int i=0;i<parts.length;i++){var part=parts[i];var r=s.clip.sample(ROTATION_KEYS[i],s.time);var pos=s.clip.sample(POSITION_KEYS[i],s.time);float w=s.weight;
            if(r!=null){part.xRot+=(r[0]*(float)Math.PI/180-part.xRot)*w;part.yRot+=(r[1]*(float)Math.PI/180-part.yRot)*w;part.zRot+=(r[2]*(float)Math.PI/180-part.zRot)*w;}
            if(pos!=null){
                if(s.clip.localRig()){
                    float bx=switch(i){case 2->5;case 3->-5;case 4->1.9f;case 5->-1.9f;default->0;};
                    float by=i<2?0:i<4?2:12;
                    part.x+=(bx+pos[0]-part.x)*w;part.y+=(by+pos[1]-part.y)*w;part.z+=(pos[2]-part.z)*w;
                }else{part.x+=pos[0]*w;part.y+=pos[1]*w;part.z+=pos[2]*w;}
            }
        }m.hat.copyFrom(m.head);
    }
    public record Sample(GuardianMotionClips.Clip clip,float time,float weight,Toast toast){
        public Sample(GuardianMotionClips.Clip clip,float time,float weight){this(clip,time,weight,null);}
    }
    /** Pose-only Ghost overlay must not trigger emote camera or first-person cancellation. */
    public static Sample presentation(Player player,float partial){var action=sample(player,partial);if(action!=null)return action;
        var arrival=com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.presentation(player,partial);if(arrival!=null)return arrival;
        var solar=com.atlanticpho.destiny2mod.client.animation.NativeGuardianSuperMotion.fullBodyPresentation(player,partial);
        if(solar!=null)return solar;
        var relic=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.presentation(player,partial);
        if(relic!=null)return relic;
        var sword=com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.sample(player,partial);
        return sword!=null?sword:com.atlanticpho.destiny2mod.client.ghost.GhostThirdPerson.sample(player,partial);}
    /** Same exact hinge for skin, rigid armor and socket transforms. */
    public static org.joml.Quaternionf joint(Sample sample,String bone){
        if(sample==null)return null;
        var exact=com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.joint(sample.clip(),bone,
            new com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.Sample(sample.time(),sample.weight(),true),false);
        if(exact!=null)return exact;
        var bend=sample.clip().sample(bone+".bend",sample.time());if(bend==null)return null;
        float axis=-bend[0]*(float)Math.PI/180,angle=bend[1]*(float)Math.PI/180*sample.weight();
        return new org.joml.Quaternionf().rotationAxis(angle,(float)Math.cos(axis),0,(float)Math.sin(axis));
    }
    public static void receive(EmotePacket p){
        var mc=Minecraft.getInstance();
        if(level!=mc.level){STATES.clear();level=mc.level;}
        if(p.kind()<0){STATES.remove(p.player());return;}
        if(com.atlanticpho.destiny2mod.mobility.EmoteDefinitions.variant(p.kind(),p.variant())==null)return;
        // Reject unknown network variants before selecting any timed track.
        for(var kind:com.atlanticpho.destiny2mod.armor.GuardianClass.values()){
            if(kind.getSerializedName().equals(p.variant())){STATES.put(p.player(),p);return;}
        }
    }
    static float age(Player player,float partial){
        var state=STATES.get(player.getUUID());
        return level==player.level()&&state!=null?player.level().getGameTime()-state.start()+partial:-1;
    }
    static int activeKind(Player player){
        var state=STATES.get(player.getUUID());
        return level==player.level()&&state!=null?state.kind():-1;
    }
    public static boolean playing(Player player,int action,String variant){
        var current=STATES.get(player.getUUID());
        return level==player.level()&&current!=null&&current.kind()==action&&current.variant().equals(variant);
    }
    public static void request(int kind){NetworkHandler.sendToServer(new EmotePacket.Action(kind));}
    /** Server-authored facing survives enter/loop/exit and late tracking; the camera stays independent. */
    public static Float facingYaw(Player p,float partial){
        var arrival=com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.facingYaw(p,partial);if(arrival!=null)return arrival;
        var staffFacing=com.atlanticpho.destiny2mod.client.animation.NativeArcStaffTravelMotion.facingYaw(p,partial);if(staffFacing!=null)return staffFacing;
        if(p.level()!=level||!p.isAlive()||p.isPassenger())return null;
        var state=STATES.get(p.getUUID());
        if(state!=null&&sample(p,partial)!=null)return state.facingYaw();
        var chaosFacing=com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion.facingYaw(p,partial);
        if(chaosFacing!=null)return chaosFacing;
        // Original sword tracks and their server collision sweep share the
        // player's facing. Vanilla idle body-yaw lag must not rotate the blade
        // away from the authoritative contact region.
        if(com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.active(p)
            ||com.atlanticpho.destiny2mod.client.animation.NativeGuardianAirPose.actionFrame(p,partial)!=null)
            return net.minecraft.util.Mth.rotLerp(partial,p.yRotO,p.getYRot());
        return com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.facingYaw(p,partial);
    }
    public record Toast(String clip,float time,float age,boolean exiting){}
    public static Toast toast(Player p,float partial){
        if(p.level()!=level||!p.isAlive()||p.isPassenger())return null;
        var s=STATES.get(p.getUUID());if(s==null)return null;
        float age=p.level().getGameTime()-s.start()+partial;if(age<0)return null;
        return toastAt(s.kind(),age);
    }
    private static Toast toastAt(int action,float age){
        if(action==EmoteService.TOAST_EXIT)return age<EmoteService.TOAST_EXIT_TICKS?new Toast("toast_exit",age,age,true):null;
        if(action!=EmoteService.TOAST)return null;
        return age<EmoteService.TOAST_ENTER_TICKS?new Toast("toast_enter",age,age,false):new Toast("toast_loop",(age-EmoteService.TOAST_ENTER_TICKS)%EmoteService.TOAST_LOOP_TICKS,age,false);
    }
    @SubscribeEvent public static void removed(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e){if(e.getLevel().isClientSide&&e.getEntity() instanceof Player p)STATES.remove(p.getUUID());}
    @SubscribeEvent public static void hands(RenderHandEvent e){var p=Minecraft.getInstance().player;if(p!=null&&(sample(p,0)!=null||p.getVehicle() instanceof SparrowEntity||com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.active(p)))e.setCanceled(true);}
    public static Sample sample(Player p,float partial){
        if(p.getVehicle() instanceof SparrowEntity)return SparrowPresentationClient.sample(p,partial);
        if(p.level()!=level||!p.isAlive()||p.isPassenger())return null;
        var s=STATES.get(p.getUUID());if(s==null)return null;
        float age=p.level().getGameTime()-s.start()+partial;if(age<0)return null;
        return sampleAt(s.kind(),s.variant(),age);
    }
    /** Pure playback selection shared with the collection. Preview never
     * enrolls a world player in STATES or acquires a third-person camera. */
    public static Sample sampleAt(int action,String variant,float age){
        if(age<0||!Float.isFinite(age))return null;
        var phase=EmoteService.phase(action,variant,age);if(phase==null)return null;
        String name=phase.clip();float time=phase.time();
        var toast=toastAt(action,age);
        var clip=GuardianMotionClips.get("emotes/"+name);return clip==null?null:new Sample(EmotePose.sample(clip,time,action==EmoteService.TOAST_EXIT?1:Math.min(1,age/2)),0,1,toast);
    }
    @EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {@SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(KEY);}}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();
        if(level!=mc.level){STATES.clear();level=mc.level;}
        while(KEY.consumeClick())if(mc.player!=null&&mc.screen==null)mc.setScreen(new CharacterCollectionScreen(null));
        boolean now=mc.player!=null&&!mc.player.isPassenger()&&sample(mc.player,0)!=null;
        if(now&&mc.screen==null&&(mc.options.keyUp.isDown()||mc.options.keyDown.isDown()||mc.options.keyLeft.isDown()||mc.options.keyRight.isDown()||mc.options.keyJump.isDown()||mc.options.keyAttack.isDown()||mc.options.keyUse.isDown())){
            // Server also validates actual movement/damage. This releases pose promptly for local input.
            request(-2);STATES.remove(mc.player.getUUID());
        }
    }
}
