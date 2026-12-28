package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.item.ItemStack;
import java.nio.file.*;

/** Static camera evidence: no firing/reloading may contaminate the settled ADS frame. */
final class SourceCameraClientSmoke {
    private static final String[] GUNS=System.getProperty("destiny2mod.sourceSmokeWeapon").split(",");
    private static final boolean MATERIAL_VIEWS="material_views".equals(System.getProperty("destiny2mod.sourceSmokeScope"));
    private static int index=-1,tick,wait;
    private static volatile boolean equipped;
    private static boolean finished;
    private static volatile int viewEntity=-1;
    private static long fallbackStart;
    private static long gearStart;
    private static long viewColorStart;
    private static JsonObject current;
    private static final JsonArray report=new JsonArray();
    private static void capture(Minecraft mc,String phase){
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            var dir=mc.gameDirectory.toPath().resolve(MATERIAL_VIEWS?"screenshots/source-material-views":"screenshots/source-camera");Files.createDirectories(dir);
            image.writeToFile(dir.resolve(GUNS[index]+"-"+phase+".png"));
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    private static long fallbackDraws(){return com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback.selectedDraws();}
    private static void spawnView(Minecraft mc,boolean frame){
        var stack=mc.player.getMainHandItem().copy();var uuid=mc.player.getUUID();viewEntity=-1;
        mc.getSingleplayerServer().execute(()->{
            var level=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid).serverLevel();
            if(frame){
                level.setBlock(new net.minecraft.core.BlockPos(0,81,0),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);
                var item=new net.minecraft.world.entity.decoration.ItemFrame(level,new net.minecraft.core.BlockPos(0,81,1),net.minecraft.core.Direction.SOUTH);
                item.setItem(stack);level.addFreshEntity(item);viewEntity=item.getId();
            }else{
                var item=new net.minecraft.world.entity.item.ItemEntity(level,0,81.5,1.5,stack);
                item.setNoGravity(true);item.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);item.setPickUpDelay(32767);
                level.addFreshEntity(item);viewEntity=item.getId();
            }
        });
    }
    private static void clearView(Minecraft mc){
        int id=viewEntity;var uuid=mc.player.getUUID();
        mc.getSingleplayerServer().execute(()->{
            var level=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid).serverLevel();
            var entity=level.getEntity(id);if(entity!=null)entity.discard();
            level.setBlock(new net.minecraft.core.BlockPos(0,81,0),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),2);
        });viewEntity=-1;
    }
    private static void checkFallback(Minecraft mc,String phase,boolean entity){
        if(entity&&(viewEntity<0||mc.level.getEntity(viewEntity)==null))throw new AssertionError("Missing viewport entity: "+phase);
        // The live MOD intentionally replaces dropped guns with rarity engrams.
        // Do not bypass that production rule just to exercise a mesh fallback.
        if("ground".equals(phase)){
            var dropped=(net.minecraft.world.entity.item.ItemEntity)mc.level.getEntity(viewEntity);
            if(!com.atlanticpho.destiny2mod.loot.LootDrops.represented(dropped)
                ||!com.atlanticpho.destiny2mod.client.render.LootDropRenderer.ready())
                throw new AssertionError("Dropped gun did not enter native loot presentation");
            current.addProperty("ground_presentation","native_loot_engram");
            current.addProperty("ground_weapon_mesh_tested",false);
            capture(mc,phase);return;
        }
        if("inspect".equals(phase)&&!(mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.GunRefitScreen))
            throw new AssertionError("Weapon inspection screen closed before material capture");
        boolean fallbackRequired=mc.getResourceManager().getResource(net.minecraft.resources.ResourceLocation.parse("destiny2_gunpack:textures/gun/uv/"+GUNS[index]+".opaque_fallback.json")).isPresent();
        long draws=fallbackDraws()-fallbackStart;
        long gearDraws=com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.configuredDraws()-gearStart;
        if(fallbackRequired&&draws<=0)throw new AssertionError("Opaque fallback was not selected: "+GUNS[index]+" "+phase);
        if(!fallbackRequired&&gearDraws<=0)throw new AssertionError("Ordinary native material was not drawn: "+GUNS[index]+" "+phase);
        current.addProperty(phase+"_fallback_required",fallbackRequired);
        current.addProperty(phase+"_fallback_draws",draws);current.addProperty(phase+"_native_gear_draws",gearDraws);capture(mc,phase);
    }
    static void tick(Minecraft mc){
        if(finished)return;
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        // A previous smoke (notably the sword switch test) may save selected=1.
        // Server inventory contents do not synchronize the local hotbar selection.
        mc.player.getInventory().selected=0;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(index<0||tick==(MATERIAL_VIEWS?250:170)){
            if(++index==GUNS.length){
                finished=true;
                try{Files.writeString(mc.gameDirectory.toPath().resolve(MATERIAL_VIEWS?"source-material-views-acceptance.json":"source-camera-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}
                catch(Exception e){throw new IllegalStateException(e);}
                Destiny2Mod.LOGGER.info("[SourceCamera] CAPTURED {} settled camera states; visual parity requires review",report.size());mc.stop();return;
            }
            tick=wait=0;equipped=false;op.aim(false);viewColorStart=com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.configuredDraws();
            var uuid=mc.player.getUUID();String slug=GUNS[index];
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());
                com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                stack.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));
                p.getInventory().setItem(0,stack);p.getInventory().selected=0;p.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped)return;
        var stack=mc.player.getMainHandItem();var display=TimelessAPI.getGunDisplay(stack).orElse(null);
        if(display==null||!stack.is(ModRegistry.GENERATED_GUNS.get(GUNS[index]).value())){if(++wait>1200)throw new AssertionError("Camera equip timed out");return;}
        tick++;
        if(tick==100){capture(mc,"hip");op.aim(true);}
        if(tick==160){
            var reload=IGunOperator.fromLivingEntity(mc.player).getSynReloadState().getStateType();
            if(reload.isReloading()||op.getClientAimingProgress(1)<.999f)throw new AssertionError("Unsettled ADS evidence: "+GUNS[index]+" "+reload);
            int ammo=stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
            if(ammo!=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack))throw new AssertionError("Camera smoke unexpectedly fired");
            capture(mc,"ads");var row=new JsonObject();row.addProperty("weapon",GUNS[index]);row.addProperty("reload",reload.name());row.addProperty("ammo",ammo);
            row.addProperty("aim",op.getClientAimingProgress(1));row.addProperty("hand_fov",SourceWeaponClientSmoke.handFov);row.addProperty("world_fov",SourceWeaponClientSmoke.worldFov);
            row.addProperty("zoom",display.getIronZoom(stack));row.addProperty("native_gear_draws",com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.configuredDraws());
            long viewDraws=com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.configuredDraws()-viewColorStart;
            row.addProperty("native_view_color_draws",viewDraws);
            if(mc.getResourceManager().getResource(net.minecraft.resources.ResourceLocation.parse("destiny2_gunpack:textures/gun/uv/"+GUNS[index]+".view.json")).isPresent()&&viewDraws<=0)
                throw new AssertionError("Native shell view colour was not consumed: "+GUNS[index]);
            report.add(row);Destiny2Mod.LOGGER.info("[SourceCamera] {}",row);
            current=row;
        }
        if(MATERIAL_VIEWS){
            if(tick==165){op.aim(false);mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);}
            if(tick==175)capture(mc,"third-person");
            if(tick==178){mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);fallbackStart=fallbackDraws();gearStart=com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.configuredDraws();mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.GunRefitScreen(stack));}
            if(tick==198)checkFallback(mc,"inspect",false);
            if(tick==200)mc.setScreen(null);
            if(tick==205){fallbackStart=fallbackDraws();spawnView(mc,false);}
            if(tick==220)checkFallback(mc,"ground",true);
            if(tick==222)clearView(mc);
            if(tick==225){fallbackStart=fallbackDraws();gearStart=com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.configuredDraws();spawnView(mc,true);}
            if(tick==242)checkFallback(mc,"item-frame",true);
            if(tick==244)clearView(mc);
        }
    }
}
