package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases;
import com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;

/** 80C2FF9C selectors 229/230/228. No synthetic action or gameplay clock. */
final class VoidChargePose {
    static EmoteClient.Sample sample(Player subject,float partial){
        if(!(subject instanceof AbstractClientPlayer player))return null;
        var stage=NativeArcGrenadePhases.heldStage(player);
        String name;
        float time=NativeArcGrenadePhases.heldTime(player,partial);
        switch(stage){
            case CHARGE,CHARGED,BLAST,BLAST_READY -> {
                name="native_245048_void_hold_a9bc";
                time%=40f*20/30;
            }
            case CANCEL -> name="native_245048_void_cancel_a9c7";
            case END -> {
                if(!NativeArcGrenadePhases.chargedThrow(player))return null;
                var motion=GuardianActionClient.motion(player);
                if(motion==null||motion.duration()<=0)return null;
                float t=motion.elapsedTicks(player.level().getGameTime(),partial)/motion.duration();
                if(t<0||t>=1)return null;
                time=t*19*20/30;
                name="native_245048_void_exit_a9bb";
            }
            default -> {return null;}
        }
        var clip=GuardianMotionClips.get(name);
        return clip==null?null:new EmoteClient.Sample(clip,time,1);
    }
}
