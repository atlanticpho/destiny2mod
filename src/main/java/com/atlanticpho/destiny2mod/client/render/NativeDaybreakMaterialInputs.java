package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeDaybreakActions;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** The sword's A98CE5CA port (actor binding 41, selector 20) reads WeaponInput.
 * The MC adapter drives its rising ramp from the accepted attack's elapsed time,
 * shared by the controlling player and observers. It ends with that action.
 * The source WeaponInput caller's float and bit 22 remain unidentified. */
final class NativeDaybreakMaterialInputs {
    private static final float RAMP_SECONDS=Float.intBitsToFloat(0x3EB33333);
    private static final float FULL_THRESHOLD=Float.intBitsToFloat(0x3F7FF972);
    private static final Map<String,float[]> IDLE=channel(0), FULL=channel(1);

    private static Map<String,float[]> channel(float value){
        return Map.of("A98CE5CA",new float[]{value,value,value,value});
    }

    static Map<String,float[]> current(int ownerId,long heldIdentity,float partial){
        var level=Minecraft.getInstance().level;
        if(level==null||!(level.getEntity(ownerId) instanceof AbstractClientPlayer player)
                ||NativeDaybreakHeldOwner.materialParent(player,heldIdentity,partial)<=0)return Map.of();
        var motion=GuardianActionClient.motion(player);
        if(motion==null||!NativeDaybreakActions.isFire(motion.definition().action()))return IDLE;
        float elapsed=motion.elapsedTicks(level.getGameTime(),partial);
        if(elapsed<=0||elapsed>=motion.duration()||!motion.sample(level.getGameTime(),partial,true).active())return IDLE;
        float strength=elapsed/(20*RAMP_SECONDS);
        return strength>FULL_THRESHOLD?FULL:channel(strength);
    }

    private NativeDaybreakMaterialInputs(){}
}
