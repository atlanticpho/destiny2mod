package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer;
import com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFPGeometry;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3f;

/** Actual TP display-hand center in arm-local MC pixels. The source Hand bone
 * and its animation are independent of this explicit target geometry adapter. */
public final class NativeGuardianHandGeometry {
    public static Vector3f palmPixels(Player player,boolean left) {
        if(!(player instanceof AbstractClientPlayer client))return null;
        var art=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.GAUNTLET));
        if(art!=null){
            // The visible gauntlet hides the skin arm. Do not use a slim skin
            // center for an ordinary-width glove, or guess an unknown art bind.
            var bind=NativeGuardianFPGeometry.currentBind(art,left);
            return bind==null?null:new Vector3f(bind.hand().x()*16,bind.hand().y()*16+1,bind.hand().z()*16);
        }
        float side=client.getSkin().model()==PlayerSkin.Model.SLIM?.5f:1;
        return new Vector3f(left?side:-side,9,0);
    }
    private NativeGuardianHandGeometry(){}
}
