package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.NativeBeamEffects;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.nio.file.Files;

/** Real continuous trigger packets, original first/third-person beam pixels. */
final class SourceBeamClientSmoke {
    private static final String[] GUNS=System.getProperty("destiny2mod.sourceSmokeWeapon","weapon_4103414242,weapon_1363238943").split(",");
    private static int index=-1,tick,wait;private static volatile boolean equipped;
    private static long packets,segments;private static final JsonArray report=new JsonArray();
    static void tick(Minecraft mc){
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.player.getInventory().selected=0;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(index<0||tick==250){
            mc.setCameraEntity(mc.player);mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            if(++index==GUNS.length*2){try{Files.writeString(mc.gameDirectory.toPath().resolve("source-beam-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(Exception e){throw new IllegalStateException(e);}Destiny2Mod.LOGGER.info("[SourceBeam] PASS {}",report);mc.stop();return;}
            tick=wait=0;equipped=false;packets=NativeBeamEffects.acceptedPackets;segments=NativeBeamEffects.renderedSegments;
            op.aim(false);var uuid=mc.player.getUUID();String slug=GUNS[index/2];
            NativeBeamEffects.resetSmokeMetrics(ResourceLocation.parse("destiny2_gunpack:"+slug),index%2==0?"first_person":"third_person");
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                if(index==0)clearFlightCorridor(player.serverLevel());
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                stack.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));player.getInventory().setItem(0,stack);player.getInventory().selected=0;
                player.setYRot(0);player.setXRot(-8);player.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped||!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(GUNS[index/2]).value())){if(++wait>1800)throw new AssertionError("Beam equip timeout");return;}
        tick++;String perspective=index%2==0?"first_person":"third_person";
        if(tick==70){mc.player.setYRot(0);mc.player.setXRot(-8);if(index%2==1)sideCamera(mc);}
        if(tick==125&&index%2==0)op.aim(true);
        if(tick>=100&&tick<155)mc.options.keyAttack.setDown(true);
        if(tick==165){
            var id=ResourceLocation.parse("destiny2_gunpack:"+GUNS[index/2]);
            if(NativeBeamEffects.profile(id)==null||NativeBeamEffects.acceptedPackets-packets<5)throw new AssertionError("Original beam did not consume sustained real trigger packets");
            if(NativeBeamEffects.renderedSegments<=segments||!NativeBeamEffects.pixelsVerified(id,perspective))throw new AssertionError("Original beam has no actual source pixels "+id+" "+perspective);
            var geometry=NativeBeamEffects.smokeMetrics(id,perspective);
            if(geometry.frames()<10||geometry.socketFrames()!=geometry.frames()||geometry.ribbonSamples()<10||geometry.maxSocketError()>1e-5)throw new AssertionError("Beam does not follow the current rendered muzzle "+id+" "+perspective+" "+geometry);
            if(NativeBeamEffects.profile(id).world_metres_per_source_metre!=1||geometry.maxWidthMetreError()>1e-5)throw new AssertionError("Beam width does not preserve source world metres "+geometry);
            if(geometry.wallFrames()<10||geometry.maxEndpointExtension()>1e-5||geometry.maxEndpointOffAxis()>1e-5)throw new AssertionError("Beam extends its accepted endpoint or intervening wall "+geometry);
            var row=new JsonObject();row.addProperty("weapon",GUNS[index/2]);row.addProperty("perspective",perspective);row.addProperty("real_packets",NativeBeamEffects.acceptedPackets-packets);row.addProperty("segments",NativeBeamEffects.renderedSegments-segments);row.addProperty("source_pixels",true);row.add("rendered_geometry",new Gson().toJsonTree(geometry));row.addProperty("native_emitter_parity",false);report.add(row);
        }
        if(tick==190&&NativeBeamEffects.activeCount(ResourceLocation.parse("destiny2_gunpack:"+GUNS[index/2]))!=0)throw new AssertionError("Beam remains after trigger release");
    }
    static void sideCamera(Minecraft mc){
        var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,6,81.5,0);observer.setYRot(15);observer.yRotO=15;observer.setXRot(-6);observer.xRotO=-6;
        observer.xo=observer.xOld=6;observer.yo=observer.yOld=81.5;observer.zo=observer.zOld=0;mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);mc.setCameraEntity(observer);
    }
    static void clearFlightCorridor(net.minecraft.server.level.ServerLevel level){
        for(int x=-8;x<=8;x++)for(int z=7;z<=90;z++)for(int y=80;y<=99;y++){
            var pos=new net.minecraft.core.BlockPos(x,y,z);if(!level.isEmptyBlock(pos))level.setBlock(pos,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),2);
        }
        // A real server collider terminates each sustained ray in every view.
        for(int x=-6;x<=6;x++)for(int y=80;y<=92;y++)level.setBlock(new net.minecraft.core.BlockPos(x,y,24),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);
    }
}
