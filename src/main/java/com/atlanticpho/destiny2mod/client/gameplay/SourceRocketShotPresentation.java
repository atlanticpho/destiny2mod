package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.event.common.GunFireEvent;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects;
import com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles;
import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/** One accepted server bolt owns one shot presentation for owner and observers.
 * This does not schedule projectiles, spend ammunition, or advance source clocks. */
public final class SourceRocketShotPresentation {
    public static void acceptedLaunch(LivingEntity owner,ItemStack stack){
        if(SourceRocketTrackingProfile.of(stack)==null)throw new IllegalArgumentException("Not a source rocket volley");
        var data=GunDataAccess.gunData(stack).orElseThrow();
        var volley=data.getSourceRocketVolley();
        if(volley==null)throw new IllegalStateException("Authoritative rocket presentation has no owned cadence");
        var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
        var mc=Minecraft.getInstance();
        if(owner==mc.player){
            LocalPlayerRecoil.beforeShot(mc.player);
            LocalPlayerShoot.presentLocalShot(mc.player,stack,data,display,Math.round(volley.intervalMillis));
        }else if(!NeoForge.EVENT_BUS.post(new GunFireEvent(owner,stack,LogicalSide.CLIENT)).isCanceled()){
            // The first-person event listener only emits the local muzzle.
            NativeWeaponEffects.onShot(owner,stack);
            GunSurfaceProfiles.fired(stack);
            SoundPlayManager.playShootSound(owner,display,stack);
        }
    }
    private SourceRocketShotPresentation(){}
}
