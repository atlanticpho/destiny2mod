package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.api.item.IGun;
import java.util.HashMap;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** MC interaction ownership layered over original D2 standing/travel/air clips.
 * Mining, eating, blocking and using a vanilla item keep their actual active
 * hand. The other limbs continue the recovered body cycle. */
final class NativeGuardianHeldItems {
    static GuardianMotionClips.Clip adapt(Player player,GuardianMotionClips.Clip source) {
        if(com.atlanticpho.destiny2mod.client.SuperClient.active(player)||NativeGuardianSuperMotion.goldenPresentation(player,Float.NaN)!=null)return source;
        if(IGun.getIGunOrNull(player.getMainHandItem())!=null)return source;
        boolean left=false,right=false;
        if(player.swinging){
            var arm=player.swingingArm==net.minecraft.world.InteractionHand.OFF_HAND?player.getMainArm().getOpposite():player.getMainArm();
            if(arm==HumanoidArm.LEFT)left=true;else right=true;
        }
        if(player.isUsingItem()) {
            var active=player.getUsedItemHand()==net.minecraft.world.InteractionHand.MAIN_HAND?player.getMainArm():player.getMainArm().getOpposite();
            if(active==HumanoidArm.LEFT)left=true;else right=true;
            var animation=player.getUseItem().getUseAnimation();
            if(animation==net.minecraft.world.item.UseAnim.BOW||animation==net.minecraft.world.item.UseAnim.CROSSBOW)left=right=true;
        }
        if(!player.getOffhandItem().isEmpty()) {
            if(player.getMainArm()==HumanoidArm.LEFT)right=true;else left=true;
        }
        if(!left&&!right)return source;
        var tracks=new HashMap<>(source.tracks());final boolean keepLeft=left,keepRight=right;
        tracks.keySet().removeIf(key->keepLeft&&key.startsWith("leftArm.")||keepRight&&key.startsWith("rightArm."));
        return new GuardianMotionClips.Clip(source.length(),java.util.Map.copyOf(tracks),true,0,0,source.interpolation());
    }
    private NativeGuardianHeldItems(){}
}
