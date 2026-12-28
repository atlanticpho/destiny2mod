package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.client.render.SourceEffigyOrbRenderer;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.UUID;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Disposable-world real kill/pickup and actual C/LMB/RMB input consumers.
 * The visible sphere/field are explicitly MC adapters, not original FX. */
final class SourceEffigyClientSmoke {
    private static int stage,tick,wait;private static boolean prepared;
    private static volatile boolean ready,picked;private static volatile String failure;
    private static volatile int sphereId;private static volatile String gunId;
    private static long groundStart,heldStart,fieldStart,hudStart;private static float guardedEnergy;
    private static final JsonObject report=new JsonObject();
    private static final class FixtureEnemy extends net.minecraft.world.entity.monster.Zombie {
        FixtureEnemy(net.minecraft.server.level.ServerLevel level){super(EntityType.ZOMBIE,level);}
        @Override protected boolean shouldDropLoot(){return false;}
        @Override public boolean shouldDropExperience(){return false;}
        @Override protected boolean isSunSensitive(){return false;}
    }
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Effigy relic smoke: "+why);}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){
        UUID id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);check(p!=null,"server player");task.accept(p);}
            catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[EffigyRelicSmoke] SERVER_FAIL",error);}
        });
    }
    static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);
        mc.noRender=false;mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        AbilityClient.MELEE.setDown(false);mc.options.pauseOnLostFocus=false;
        if(!prepared){
            prepared=true;mc.setScreen(null);mc.options.fov().set(70);mc.options.framerateLimit().set(60);
            mc.options.setCameraType(CameraType.FIRST_PERSON);mc.setCameraEntity(mc.player);
            groundStart=SourceEffigyOrbRenderer.renderedGround;heldStart=SourceEffigyOrbRenderer.renderedHeld;fieldStart=SourceEffigyOrbRenderer.renderedFields;
            hudStart=AbilityClient.effigyGuardHudFrames;
            server(mc,p->{
                var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                SourceEffigyOrbCombat.clear(p);
                for(var old:level.getEntitiesOfClass(Entity.class,new net.minecraft.world.phys.AABB(-12,75,-12,12,92,12),e->e.getTags().contains("D2EffigySmoke")))old.discard();
                for(int x=-7;x<=7;x++)for(int z=-7;z<=7;z++){
                    level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                    for(int y=80;y<87;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
                }
                p.setGameMode(GameType.SURVIVAL);p.teleportTo(.5,80,.5);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
                p.getInventory().clearContent();p.getInventory().selected=0;
                var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_1363238943").value());
                ((GunItem)gun.getItem()).initializeStoredComponents(gun);gun.set(ModDataComponents.GUN_AMMO.get(),94);gunId=ShotContext.ensureWeaponId(gun);
                p.getInventory().setItem(0,gun);p.getPersistentData().remove("effigy_sphere_cooldown");
                var victim=enemy(p,p.position().add(0,0,4),.01f);aim(p,victim.getBoundingBox().getCenter());
                ((GunItem)gun.getItem()).shoot(null,gun,p::getXRot,p::getYRot,p);check(!victim.isAlive(),"real beam final blow");
                var spheres=level.getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(8),e->e.getItem().is(ModRegistry.EFFIGY_ORB.get())&&SourceEffigyOrbCombat.data(e.getItem()).hasUUID("effigy_creator")&&SourceEffigyOrbCombat.data(e.getItem()).getUUID("effigy_creator").equals(p.getUUID()));
                check(spheres.size()==1,"real final blow spawned one sphere");var sphere=spheres.getFirst();sphere.addTag("D2EffigySmoke");
                sphere.setNoGravity(true);sphere.setDeltaMovement(Vec3.ZERO);sphereId=sphere.getId();
                enemy(p,p.position().add(1,0,2),2000);p.setHealth(p.getMaxHealth()/2);p.inventoryMenu.broadcastChanges();ready=true;
            });return;
        }
        if(!ready){check(++wait<600,"server fixture timeout");return;}
        mc.player.getInventory().selected=0;
        if(stage==0){
            var sphere=mc.level.getEntity(sphereId);if(sphere==null){check(++wait<600,"sphere network spawn");return;}
            var d=sphere.getBoundingBox().getCenter().subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));mc.player.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));
            if(++tick==35){
                check(SourceEffigyOrbRenderer.renderedGround>groundStart,"ground entity submitted actual 3D relic renderer");capture(mc,"ground");
                report.addProperty("ground_draws",SourceEffigyOrbRenderer.renderedGround-groundStart);
                server(mc,p->{var entity=p.serverLevel().getEntity(sphereId);check(entity instanceof ItemEntity,"sphere present for pickup");((ItemEntity)entity).setNoPickUpDelay();
                    check(SourceEffigyOrbCombat.pickUp(p,(ItemEntity)entity),"actual sphere pickup");p.setXRot(0);p.setYRot(0);picked=true;});stage=1;tick=wait=0;
            }
            return;
        }
        if(stage==1){
            if(!picked||tick<95&&!(mc.player.getMainHandItem().getItem() instanceof SourceEffigyOrbItem)){
                if(wait==0||wait==5||wait==30)server(mc,p->Destiny2Mod.LOGGER.info("[EffigyRelicSmoke] equip diagnostic server item={} id={} selected={} energy={} picked={} client item={} id={} selected={}",p.getMainHandItem().getItem(),ShotContext.weaponId(p.getMainHandItem()),p.getInventory().selected,p.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0),picked,mc.player.getMainHandItem().getItem(),ShotContext.weaponId(mc.player.getMainHandItem()),mc.player.getInventory().selected));
                check(++wait<600,"relic item network equip");return;
            }
            mc.player.setXRot(0);mc.player.setYRot(0);
            int age=++tick;if(age>=20&&age<70)AbilityClient.MELEE.setDown(true);
            if(age==18){check(SourceEffigyOrbRenderer.renderedHeld>heldStart,"held 3D relic renderer");capture(mc,"held");report.addProperty("held_draws",SourceEffigyOrbRenderer.renderedHeld-heldStart);}
            if(age==55){
                check(SourceEffigyOrbCombat.guardVisual(mc.player),"actual held C input and server sync");
                check(SourceEffigyOrbRenderer.renderedFields>fieldStart,"real guard state drew field");
                check(AbilityClient.SWORD_GUARD_ICON.equals(AbilityClient.swordGuardIcon(mc.player)),"dedicated guard skill icon selected");
                check(AbilityClient.effigyGuardHudFrames>hudStart,"actual HUD render consumed the Effigy energy/icon branch");
                guardedEnergy=SourceEffigyOrbCombat.energyFraction(mc.player.getMainHandItem());check(guardedEnergy>0&&guardedEnergy<1,"HUD energy consumer sees depleted real energy");
                capture(mc,"guard");report.addProperty("guard_field_draws",SourceEffigyOrbRenderer.renderedFields-fieldStart);report.addProperty("guard_energy_fraction",guardedEnergy);
                report.addProperty("guard_icon",AbilityClient.swordGuardIcon(mc.player).toString());
                report.addProperty("guard_hud_frames",AbilityClient.effigyGuardHudFrames-hudStart);
            }
            if(age==85){check(!SourceEffigyOrbCombat.guardVisual(mc.player),"C release synchronized");capture(mc,"released");}
            if(age==95)mc.options.keyUse.setDown(true);
            if(age==120){
                check(gunId.equals(ShotContext.weaponId(mc.player.getMainHandItem())),"actual RMB heavy consumed relic and restored original gun");
                check(AbilityClient.swordGuardIcon(mc.player)==null,"guard icon reset after relic consumption");
                report.addProperty("real_beam_kill",true);report.addProperty("actual_pickup",true);report.addProperty("held_c_and_rmb_input",true);
                report.addProperty("original_sphere_mesh_material_animation_recovered",false);report.addProperty("presentation","explicit_mc_adapter");
                try{Files.writeString(output(mc).resolve("acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(Exception e){throw new IllegalStateException(e);}
                Destiny2Mod.LOGGER.info("[EffigyRelicSmoke] PASS {}",report);mc.stop();
            }
        }
    }
    private static FixtureEnemy enemy(ServerPlayer p,Vec3 position,float health){
        var enemy=new FixtureEnemy(p.serverLevel());enemy.setPos(position);enemy.setNoAi(true);enemy.setNoGravity(true);enemy.addTag("D2EffigySmoke");
        enemy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        enemy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(Math.max(20,health));enemy.setHealth(health);p.serverLevel().addFreshEntity(enemy);return enemy;
    }
    private static void aim(ServerPlayer p,Vec3 point){var d=point.subtract(p.getEyePosition());p.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));p.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
    private static Path output(Minecraft mc){var folder=mc.gameDirectory.toPath().resolve("effigy-relic");try{Files.createDirectories(folder);}catch(Exception e){throw new IllegalStateException(e);}return folder;}
    private static void capture(Minecraft mc,String name){try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output(mc).resolve(name+".png"));}catch(Exception e){throw new IllegalStateException(e);}}
}
