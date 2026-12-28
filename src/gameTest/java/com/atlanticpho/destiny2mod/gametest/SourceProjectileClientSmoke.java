package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.nio.file.Files;

/** Exercise real firing, synchronized projectile motion and original world VFX. */
final class SourceProjectileClientSmoke {
    private static final String[] GUNS=System.getProperty("destiny2mod.sourceSmokeWeapon","weapon_2399110176,weapon_370712896").split(",");
    private static int index=-1,tick,wait;private static volatile boolean equipped;
    private static long paths,billboards,ribbons;private static final JsonArray report=new JsonArray();
    static void tick(Minecraft mc){
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.player.getInventory().selected=0;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(index<0||tick==230){
            if(++index==GUNS.length){try{Files.writeString(mc.gameDirectory.toPath().resolve("source-projectile-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(Exception e){throw new IllegalStateException(e);}Destiny2Mod.LOGGER.info("[SourceProjectile] PASS {}",report);mc.stop();return;}
            tick=wait=0;equipped=false;NativeProjectileEffects.resetPixelProbe();paths=NativeProjectileEffects.acceptedEntityPaths+NativeProjectileEffects.acceptedTracerPaths;billboards=NativeProjectileEffects.renderedBillboards;ribbons=NativeProjectileEffects.renderedRibbonSegments;
            op.aim(false);var uuid=mc.player.getUUID();var slug=GUNS[index];
            mc.getSingleplayerServer().execute(()->{var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);if(index==0)SourceBeamClientSmoke.clearFlightCorridor(player.serverLevel());var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));player.getInventory().setItem(0,stack);player.getInventory().selected=0;player.setYRot(0);player.setXRot(-8);player.inventoryMenu.broadcastChanges();equipped=true;});return;
        }
        if(!equipped||!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(GUNS[index]).value())){if(++wait>1200)throw new AssertionError("Projectile equip timeout");return;}
        tick++;
        if(tick==70){
            // A rear-follow camera looks through the shooter into the flight
            // path: correct world depth then hides both source effects. Observe
            // a real shot from the side, without disabling depth or moving VFX.
            var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,6,81.5,0);
            observer.setYRot(15);observer.yRotO=15;observer.setXRot(-6);observer.xRotO=-6;
            observer.xo=observer.xOld=6;observer.yo=observer.yOld=81.5;observer.zo=observer.zOld=0;
            mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);mc.setCameraEntity(observer);
            mc.player.setYRot(0);mc.player.setXRot(-8);
        }
        // Let the real input path pass equip recovery and charge/release gates.
        // A two-tick pulse can end while the new weapon still reports COOl_DOWN.
        if(tick>=100&&tick<130)mc.options.keyAttack.setDown(true);
        if(tick==170){
            var p=NativeProjectileEffects.profile(ResourceLocation.parse("destiny2_gunpack:"+GUNS[index]));
            if(p==null||NativeProjectileEffects.acceptedEntityPaths+NativeProjectileEffects.acceptedTracerPaths<=paths)throw new AssertionError("Original projectile profile did not receive a real shot: "+GUNS[index]);
            if(java.util.Arrays.stream(p.layers).anyMatch(l->l.mode==1||l.mode==3)&&NativeProjectileEffects.renderedBillboards<=billboards)throw new AssertionError("Original projectile billboard not drawn");
            if(java.util.Arrays.stream(p.layers).anyMatch(l->l.mode!=1&&l.mode!=3)&&NativeProjectileEffects.renderedRibbonSegments<=ribbons)throw new AssertionError("Original projectile ribbon not drawn");
            for(var layer:p.layers)if(!NativeProjectileEffects.pixelsVerified(layer.mode))throw new AssertionError("Original projectile pass changed no pixels: mode="+layer.mode);
            var row=new JsonObject();row.addProperty("weapon",GUNS[index]);row.addProperty("actual_shot_paths",NativeProjectileEffects.acceptedEntityPaths+NativeProjectileEffects.acceptedTracerPaths-paths);row.addProperty("billboards",NativeProjectileEffects.renderedBillboards-billboards);row.addProperty("ribbons",NativeProjectileEffects.renderedRibbonSegments-ribbons);row.addProperty("actual_source_pixels",true);row.addProperty("native_scheduler_parity",false);report.add(row);
        }
        if(tick==225){mc.setCameraEntity(mc.player);mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);}
    }
}
