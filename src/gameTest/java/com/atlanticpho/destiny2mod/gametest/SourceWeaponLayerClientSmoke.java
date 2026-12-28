package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponLayers;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.world.item.ItemStack;
import java.nio.file.Files;

/** Actual accepted firing and scoped model poses, with a separate native math fixture. */
final class SourceWeaponLayerClientSmoke {
    private static final String SLUG=System.getProperty("destiny2mod.sourceSmokeWeapon","weapon_1345867570");
    private static int view=-1,tick,wait;
    private static volatile boolean equipped;
    private static long serial,shots,frames;
    private static float phase,releaseSpeed;
    private static JsonObject row;
    private static final JsonArray report=new JsonArray();
    static void tick(Minecraft mc){
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(view<0||tick==375){
            if(++view==2){
                try{Files.writeString(mc.gameDirectory.toPath().resolve("source-weapon-layer-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(Exception error){throw new IllegalStateException(error);}
                Destiny2Mod.LOGGER.info("[SourceWeaponLayer] PASS {}",report);mc.stop();return;
            }
            tick=wait=0;equipped=false;mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);op.aim(false);
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(SLUG).value());com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                stack.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));
                player.getInventory().setItem(0,stack);player.getInventory().setItem(1,ItemStack.EMPTY);player.getInventory().selected=0;
                player.setYRot(0);player.setXRot(-8);player.inventoryMenu.broadcastChanges();equipped=true;
            });mc.player.getInventory().selected=0;return;
        }
        if(!equipped||tick==0&&!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(SLUG).value())){if(++wait>1200)throw new AssertionError("Owned layer equip timeout");return;}
        tick++;
        if(tick==50){mc.player.setYRot(0);mc.player.setXRot(-8);if(view==1)SourceBeamClientSmoke.sideCamera(mc);}
        if(tick==60){var s=state(mc);serial=s.serial();shots=s.shots();frames=s.frames();require(s.speed()==0,"Idle rotates before a real shot");row=new JsonObject();row.addProperty("perspective",view==0?"first_person":"third_person");}
        if(tick>=80&&tick<130||tick>=200&&tick<235)mc.options.keyAttack.setDown(true);
        if(tick==110){var s=state(mc);require(s.shots()>shots&&s.speed()>.9,"Real successful shots did not drive original owner layer");phase=s.phase();capture(mc,"held-a");}
        if(tick==117){var s=state(mc);require(Math.abs(s.phase()-phase)>.01,"Original layer phase did not advance");capture(mc,"held-b");row.addProperty("real_shots",s.shots()-shots);row.addProperty("render_frames",s.frames()-frames);row.addProperty("continuous_phase",true);}
        if(tick==133){var s=state(mc);releaseSpeed=s.speed();require(releaseSpeed>0&&releaseSpeed<1,"Release must preserve native half-life coasting");row.addProperty("release_speed",releaseSpeed);}
        if(tick==190){require(state(mc).speed()<releaseSpeed*.1,"Original owner input did not decay");op.aim(true);}
        if(tick==225){var s=state(mc);require(s.speed()>.9,"ADS disabled independent weapon layer");capture(mc,"ads");row.addProperty("ads_rotates",true);}
        if(tick==235)op.reload();
        if(tick==285){require(state(mc).speed()<.05,"Reload retained firing input");row.addProperty("reload_coasts",true);op.aim(false);mc.player.getInventory().selected=1;}
        if(tick==300){require(NativeWeaponLayers.snapshot(mc.player)==null,"Switch leaked previous source session");mc.player.getInventory().selected=0;}
        if(tick==355){var s=state(mc);require(s.serial()!=serial&&s.speed()==0&&s.phase()==0,"Reequip did not reset original owner session");row.addProperty("switch_reset",true);row.addProperty("native_math_fixture","sweet-rotation-runtime/java-fixture.json");row.addProperty("weapon_firing_producer","MC confirmed-shot adapter");report.add(row);}
    }
    private static NativeWeaponLayers.Snapshot state(Minecraft mc){var s=NativeWeaponLayers.snapshot(mc.player);if(s==null)throw new AssertionError("Original owner profile is not actually applied to rendered model");return s;}
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static void capture(Minecraft mc,String suffix){Screenshot.grab(mc.gameDirectory,"source-weapon-layer-"+view+"-"+suffix+".png",mc.getMainRenderTarget(),message->{});}
}
