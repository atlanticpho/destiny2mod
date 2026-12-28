package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.client.render.SourceEffigyOrbRenderer;
import com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat;
import com.atlanticpho.destiny2mod.network.ServerEffigyAction;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Quaternionf;

/** 80CEF859: carry_object, primary_weapon and 80CEF7DC / 80CEF7DE.
 * Selection of this entity for Effigy is an MC association. The actor is
 * identified by its combined carry, void, disorient, guard and slam data. */
public final class SourceEffigyMotion {
    private SourceEffigyMotion(){}
    private record Swing(String clip,long start,boolean consumes,float energy,boolean impact){}
    private static final WeakHashMap<Player,Swing> swings=new WeakHashMap<>();
    public static long heldFrames,guardFrames,lightFrames,slamFrames,raisedFrames,airSlamFrames;
    // The transformed 80A8AAF2 primary_weapon passes the floor between
    // samples 18 and 19. A 0.2 m radius contacts it at 12.37 MC ticks.
    // Pose time in the ground clip, never a delay applied to server damage.
    private static final float FLOOR_CONTACT=12.37f;
    public static void receive(ServerEffigyAction packet){
        var level=Minecraft.getInstance().level;
        if(level==null||!(level.getEntity(packet.entity()) instanceof Player p))return;
        var old=swings.get(p);
        if(old!=null&&old.start>packet.start())return;
        String name=switch(packet.move()){
            case LIGHT_LEFT -> "void_roaming/80a8a79a";
            case LIGHT_RIGHT -> "void_roaming/80a8a7b7";
            case AIR_LIGHT -> "effigy/80a8a7a2";
            case GROUND_SLAM, SLAM_IMPACT -> "effigy/80a8aaf2";
            case AIR_SLAM -> "effigy/80a8ab84";
        };
        boolean impact=packet.move()==ServerEffigyAction.Move.SLAM_IMPACT;
        if(impact&&old!=null&&old.impact&&old.start==packet.start())return;
        swings.put(p,new Swing(name,packet.start(),impact||packet.move()==ServerEffigyAction.Move.GROUND_SLAM
                ||packet.move()==ServerEffigyAction.Move.AIR_SLAM,packet.energy(),impact));
    }
    private static boolean thirdPerson(Player p){
        var mc=Minecraft.getInstance();
        return p.isAlive()&&!p.isRemoved()&&!p.isSpectator()&&!p.isPassenger()&&!p.isSleeping()
                &&(mc.player!=p||!mc.options.getCameraType().isFirstPerson())
                &&!com.atlanticpho.destiny2mod.client.SuperClient.active(p);
    }
    private static EmoteClient.Sample attack(Player p,float partial){
        Swing swing=swings.get(p);
        if(swing==null)return null;
        var action=GuardianMotionClips.get(swing.clip);
        float age=Math.max(0,p.level().getGameTime()-swing.start+partial);
        if(swing.impact){
            // Both attacks enter recovery on the exact same server event.
            age+=FLOOR_CONTACT;
        }else if(swing.consumes){
            if(!SourceEffigyOrbCombat.holding(p)){
                swings.remove(p);return null;
            }
            if(swing.clip.equals("effigy/80a8ab84")&&action!=null){
                // The lift ends on the ground clip's frame 12. Play the descent
                // BEFORE contact, never restart it when the feet touch down.
                // Hold the final pre-contact sample if the fall lasts longer.
                age=Math.min(FLOOR_CONTACT-20f/30,age*FLOOR_CONTACT/SourceEffigyOrbCombat.LIFT_TICKS);
                if(age>=action.length())action=GuardianMotionClips.get("effigy/80a8aaf2");
            }else age=Math.min(FLOOR_CONTACT,age*FLOOR_CONTACT/SourceEffigyOrbCombat.SLAM_TICKS);
        }
        if(action==null||age>=action.length()||!p.isAlive()||(!swing.consumes&&!SourceEffigyOrbCombat.holding(p))){
            swings.remove(p);return null;
        }
        return new EmoteClient.Sample(action,age,1);
    }
    public static EmoteClient.Sample presentation(Player p,float partial){
        boolean holding=SourceEffigyOrbCombat.holding(p);
        if(!holding&&!swings.containsKey(p)||!thirdPerson(p))return null;
        var action=attack(p,partial);
        return action!=null?action:holding?heldPose(p,partial):null;
    }
    private static EmoteClient.Sample heldPose(Player p,float partial){
        var data=SourceEffigyOrbCombat.data(p.getMainHandItem());
        boolean guard=SourceEffigyOrbCombat.guardVisual(p);
        boolean changed=data.contains("effigy_guard_change");
        long start=data.getLong(changed?"effigy_guard_change":"effigy_pickup_tick");
        float age=Math.max(0,p.level().getGameTime()-start+partial);
        var upper=GuardianMotionClips.get(!changed?"effigy/80a8a703":guard?"effigy/80a8aa05":"effigy/80a8aa07");
        if(upper==null)return null;
        if(age>=upper.length()){
            if(!guard)return null;
            age-=upper.length();
            upper=GuardianMotionClips.get("effigy/80a8aa24");
            if(upper==null)return null;
            age%=upper.length();
        }
        var base=NativeGuardianGroundPose.base(p,partial);
        return base==null?null:new EmoteClient.Sample(GuardianPoseComposition.upperBody(base,upper,age,1),0,1);
    }
    private static Quaternionf rotation(EmoteClient.Sample s,String key){
        float[] r=s.clip().sample(key,s.time());
        float d=(float)Math.PI/180;
        return new Quaternionf().rotationZYX(r[2]*d,r[1]*d,r[0]*d);
    }
    // Model pixels, y down. The 80A8AAF2 recovery raises both hips again
    // even though the physical actor has already landed. Constrain the whole
    // pose once, after PlayerRenderer.scale, never individual armor or limbs.
    private static float support(EmoteClient.Sample s,String bone,boolean leg){
        float hip=(leg?12:2)+s.clip().sample(bone+".position",s.time())[1];
        var upper=rotation(s,bone+".rotation");
        var lower=new Quaternionf(upper).mul(EmoteClient.joint(s,bone));
        float joint=hip+(leg?6:4)*upper.transform(0,1,0,new org.joml.Vector3f()).y;
        // The seam uses the half rotation in EmoteSkinParts. Include its
        // corners when a bent knee or a supporting hand sits below the sole.
        var seam=new Quaternionf(upper).slerp(lower,.5f);
        return joint+Math.max(bottom(seam,0),bottom(lower,6));
    }
    private static float bottom(Quaternionf q,float length){
        var down=q.transformInverse(0,1,0,new org.joml.Vector3f());
        return length*down.y+2*(Math.abs(down.x)+Math.abs(down.z));
    }
    public static void groundRecovery(Player player,float partial,PoseStack pose){
        var swing=swings.get(player);
        if(swing==null||!thirdPerson(player))return;
        var sample=EmoteClient.presentation(player,partial);
        if(sample==null||sample.clip()!=GuardianMotionClips.get("effigy/80a8aaf2")
                ||(!swing.impact&&!SourceEffigyOrbCombat.supported(player)))return;
        // Lift and the approach to contact are intentional. Start correcting
        // at the shared lift/landing boundary and finish by the strike.
        float u=Math.clamp((sample.time()-SourceEffigyOrbCombat.LIFT_TICKS)/(FLOOR_CONTACT-SourceEffigyOrbCombat.LIFT_TICKS),0,1);
        if(u<=0)return;
        float legs=Math.max(support(sample,"leftLeg",true),support(sample,"rightLeg",true));
        float hands=Math.max(support(sample,"leftArm",false),support(sample,"rightArm",false));
        float offset=(24-Math.max(legs,hands))*u*u*(3-2*u);
        pose.translate(0,offset/16f,0);
    }
    public static boolean renderHeld(Player p,float partial,PoseStack pose,MultiBufferSource buffers){
        boolean holding=SourceEffigyOrbCombat.holding(p);
        if(!holding&&!swings.containsKey(p))return false;
        if(!thirdPerson(p)||EmoteClient.sample(p,partial)!=null)return false;
        var action=attack(p,partial);
        Swing swing=action==null?null:swings.get(p);
        boolean slam=swing!=null&&swing.consumes;
        if(slam){
            slamFrames++;
            if(swing.clip.equals("effigy/80a8ab84"))airSlamFrames++;
            // Keep the recovery pose, but stop drawing the consumed item as
            // soon as the server restores the weapon after an air contact.
            if(swing.impact||!holding)return true;
        }else if(!holding)return false;
        var s=action!=null?action:heldPose(p,partial);
        if(s==null)s=NativeGuardianGroundPose.presentation(p,partial);
        if(s==null)return false;
        float[] arm=s.clip().sample("rightArm.position",s.time());
        float[] socket=s.clip().sample("weapon.position",s.time());
        if(arm==null||socket==null)return false;
        // The same articulated arm as the skin and armor. The item origin is
        // the locator in the forearm frame, without vanilla hand transforms.
        pose.pushPose();try{
        pose.translate((arm[0]-5)/16,(arm[1]+2)/16,arm[2]/16);
        pose.mulPose(rotation(s,"rightArm.rotation"));
        pose.translate(0,.25,0);
        pose.mulPose(rotation(s,"rightArm.joint_rotation"));
        pose.translate(socket[0]/16,(5+socket[1])/16,socket[2]/16);
        pose.mulPose(rotation(s,"weapon.rotation"));
        // 80CEF792 stores a centred model with radius approximately .20 m.
        pose.scale(.64f,.64f,.64f);
        pose.translate(-.5,-.5,-.5);
        SourceEffigyOrbRenderer.renderBall(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,pose,buffers,
                slam?swing.energy:SourceEffigyOrbCombat.energyFraction(p.getMainHandItem()));
        }finally{pose.popPose();}heldFrames++;
        if(slam)raisedFrames++;else if(action!=null)lightFrames++;
        if(SourceEffigyOrbCombat.guardVisual(p))guardFrames++;
        return true;
    }
}
