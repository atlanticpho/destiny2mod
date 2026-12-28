package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.nio.file.Files;
import java.util.Arrays;

/** Actual successful shot events, world-space muzzle materials and live sockets. */
final class SourceTraceMuzzleClientSmoke {
    private static final String[] GUNS=System.getProperty("destiny2mod.sourceSmokeWeapon","weapon_4103414242,weapon_1363238943").split(",");
    private static int index=-1,tick,wait;private static volatile boolean equipped;
    private static long shots;private static final JsonArray report=new JsonArray();
    static void tick(Minecraft mc){
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.player.getInventory().selected=0;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(index<0||tick==250){
            mc.setCameraEntity(mc.player);mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            if(++index==GUNS.length*3){try{Files.writeString(mc.gameDirectory.toPath().resolve("source-trace-muzzle-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(Exception e){throw new IllegalStateException(e);}Destiny2Mod.LOGGER.info("[SourceTraceMuzzle] PASS {}",report);mc.stop();return;}
            tick=wait=0;equipped=false;shots=NativeWeaponEffects.shotsStarted;op.aim(false);
            var uuid=mc.player.getUUID();String slug=GUNS[index/3];var id=ResourceLocation.parse("destiny2_gunpack:"+slug);
            NativeWeaponEffects.resetTraceMuzzleMetrics(id,index%3!=2);
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                if(index==0)SourceBeamClientSmoke.clearFlightCorridor(player.serverLevel());
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                stack.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));player.getInventory().setItem(0,stack);player.getInventory().selected=0;
                player.setYRot(0);player.setXRot(-8);player.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped||!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(GUNS[index/3]).value())){if(++wait>1800)throw new AssertionError("Trace muzzle equip timeout");return;}
        tick++;boolean first=index%3!=2;String view=index%3==0?"hip":index%3==1?"ads":"third";
        if(tick==70){mc.player.setYRot(0);mc.player.setXRot(-8);if(!first)SourceBeamClientSmoke.sideCamera(mc);else if(index%3==1)op.aim(true);}
        if(tick>=100&&tick<180)mc.options.keyAttack.setDown(true);
        // Current camera turns during fire; attachment cannot retain a shot's old origin.
        if(tick==140&&first){mc.player.setYRot(3);mc.player.setXRot(-6);}
        if(tick==200){
            var id=ResourceLocation.parse("destiny2_gunpack:"+GUNS[index/3]);var expected=NativeWeaponEffects.traceMuzzleNodes(id,first);var actual=NativeWeaponEffects.traceMuzzleMetrics(id,first);
            int minimum=id.getPath().equals("weapon_4103414242")?(first?2:3):(first?3:4);
            if(expected.length!=minimum||!Arrays.equals(expected,actual.stream().mapToInt(NativeWeaponEffects.TraceMuzzleMetrics::node).toArray()))throw new AssertionError("Missing source trace muzzle layer "+id+" "+view+" "+actual);
            if(NativeWeaponEffects.shotsStarted-shots<10)throw new AssertionError("Trace muzzle lacks sustained successful shots");
            for(var layer:actual){
                if(layer.draws()<5||layer.maxOriginError()>1e-5||layer.maxScaleError()>1e-6||layer.maxSocketAge()>.15)throw new AssertionError("Trace muzzle does not preserve current socket/source metres "+layer);
                // The source axial VS may reject an entire view by its original angle gate.
                if(layer.visibleDraws()>0&&(layer.changedPixels()==0||layer.depthSamples()==0))throw new AssertionError("Visible source trace muzzle has no actual pixels "+id+" "+view+" "+layer);
                if(layer.mode()<7&&layer.changedPixels()==0)throw new AssertionError("Round/needle trace muzzle disappeared "+layer);
            }
            var row=new JsonObject();row.addProperty("weapon",GUNS[index/3]);row.addProperty("view",view);row.addProperty("successful_shots",NativeWeaponEffects.shotsStarted-shots);row.add("layers",new Gson().toJsonTree(actual));row.addProperty("native_emitter_dispatch_parity",false);report.add(row);
        }
    }
}
