package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeBladeBarrageBodyControls;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeBladeBarrageBodyPose;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import java.util.HashMap;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Real accepted141 owns this completed AD86 pose. Gameplay, source release
 * dispatch and player root movement are not inferred from animation progress. */
public final class NativeBladeBarrageMotion {
    private static final String CLIP="native_245048_priority_action_f0640b4c_ad86";
    private static NativeBladeBarrageBodyControls controls;
    private record Committed(Object level,long cast,long frame,float time,float weight,GuardianActionClient.MotionFrame result,double[][] completed,Map<String,float[]> displayed) {}
    private static final Map<Player,Committed> COMMITTED=new WeakHashMap<>();
    public static void clear(){COMMITTED.clear();}
    public static boolean owns(String clip){return CLIP.equals(clip);}
    static void resources(NativeBladeBarrageBodyControls prepared){clear();controls=prepared;}
    public static GuardianActionClient.MotionFrame complete(Player player,GuardianActionClient.MotionFrame frame){
        if(frame==null||!owns(frame.definition().clip())||!frame.sample().active())return frame;
        long cast=GuardianActionClient.actionInstance(player);if(cast<=0||GuardianActionClient.actionKind(player)!=141)return frame;
        long actualFrame=GuardianPoseSockets.frame();var sample=frame.sample();var old=COMMITTED.get(player);
        if(old!=null&&old.level()==player.level()&&old.cast()==cast&&old.frame()==actualFrame&&old.time()==sample.time()&&old.weight()==sample.weight())return old.result();
        float partial=SourceSwordPoseCache.partial(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));var view=player.getViewVector(partial);
        double yaw=Math.toRadians(Mth.rotLerp(partial,player.yRotO,player.getYRot()));
        float[] direction={(float)(Math.cos(yaw)*view.z-Math.sin(yaw)*view.x),(float)(Math.cos(yaw)*view.x+Math.sin(yaw)*view.z),(float)view.y,0};
        var actual=controls.sample(sample.time(),direction);var values=new HashMap<>(actual.channels());values.put("weapon.blade_current_body_contract",new float[]{141,sample.time(),1});
        // The Blade lumbar adapter and the source pelvis own different bases.
        // Keep its completed sibling pivots, including during the STOP fade.
        var displayed=NativeBladeBarrageBodyPose.fade(values,sample.weight());
        var body=GuardianPoseComposition.frozen(displayed);
        var result=new GuardianActionClient.MotionFrame(frame.definition(),body,new GuardianActionPlayback.Sample(sample.time(),1,true));
        COMMITTED.put(player,new Committed(player.level(),cast,actualFrame,sample.time(),sample.weight(),result,actual.completed(),displayed));return result;
    }
    public static Map<String,Object> snapshot(Player player){var row=COMMITTED.get(player);if(row==null||row.level()!=player.level()||row.frame()!=GuardianPoseSockets.frame()||GuardianActionClient.actionInstance(player)!=row.cast()||GuardianActionClient.actionKind(player)!=141)return Map.of("consumed",false);var out=new LinkedHashMap<String,Object>();out.put("consumed",true);out.put("cast",row.cast());out.put("frame",row.frame());out.put("time",row.time());out.put("weight",row.weight());out.put("actual_completed_clip",System.identityHashCode(row.result().clip()));out.put("source","80A8AD86");out.put("original_primary_and_default_auxiliary",true);out.put("body_proportion_adapter",controls.evidence(row.completed(),row.displayed()));return Map.copyOf(out);}
    private NativeBladeBarrageMotion(){}
}
