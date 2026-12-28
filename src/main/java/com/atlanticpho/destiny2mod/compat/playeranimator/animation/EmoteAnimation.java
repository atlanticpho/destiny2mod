package com.atlanticpho.destiny2mod.compat.playeranimator.animation;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
public final class EmoteAnimation implements IAnimation {
    private final AbstractClientPlayer player;
    public EmoteAnimation(AbstractClientPlayer player){this.player=player;}
    private EmoteClient.Sample frame;
    private GuardianActionPlayback.Sample playback;
    @Override public void setupAnim(float partial){
        frame=EmoteClient.presentation(player,partial);
        playback=frame==null?null:new GuardianActionPlayback.Sample(frame.time(),frame.weight(),true);
    }
    @Override public boolean isActive(){return EmoteClient.presentation(player,0)!=null;}
    @Override public Vec3f get3DTransform(String bone,TransformType type,float partial,Vec3f incoming){if(frame==null)return incoming;
        // Exact hinges are drawn by EmoteSkinParts and ArmorAnimatorBridge. Do not
        // add BendyLib's second deformation or automatic upper-body bend on top.
        if(type==TransformType.BEND)return new Vec3f(0,0,0);
        return GuardianClipTransform.sample(frame.clip(),bone,type,playback,incoming);
    }
}
