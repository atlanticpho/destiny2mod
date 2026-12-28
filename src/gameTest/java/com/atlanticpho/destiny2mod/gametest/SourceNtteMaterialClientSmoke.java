package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** NTTE-only actual final-framebuffer evidence, separate from isolated pixel-program parity.
 * The fixture selects existing source layers without changing their shaders, constants,
 * mesh, visibility flags, blend or depth state. Production capture still decides visibility.
 */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceNtteMaterialClientSmoke {
    private static final String SLUG="weapon_1594120904";
    private static final Path OUTPUT=Path.of("E:/destiny2mod-workspace/research/runs/weapon-followup-20261007/ntte-repair-runtime");
    private static final JsonArray cases=new JsonArray();
    private static final JsonObject samplerContracts=new JsonObject();
    private static final JsonArray firingCases=new JsonArray();
    private static UUID localUuid;
    private static volatile int clientFireEvents,serverFireEvents,remotePackets;
    private static final Set<UUID> serverProjectiles=java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static int fireClientBefore,fireServerBefore;
    private static int projectilesBefore;
    private static long effectStartsBefore;
    private static String shootResult;
    private static JsonObject movingMaskSource;
    private static int startup,tick,phase;
    private static volatile boolean prepared,equipped;
    private static volatile String expectedWeaponInstance;
    private static NativeLensRenderer.Profile profile;
    private static NativeLensRenderer.Layer[] original;
    private static NativeLensRenderer.Profile otherProfile;
    private static NativeLensRenderer.Layer[] otherOriginal;
    private static ItemStack preview=ItemStack.EMPTY;
    private static String pending;
    private static long depthBefore,drawsBefore;
    private static int frameWait;
    private static volatile int frameEntity=-1;
    private static volatile int sideEntity=-1;

    @SubscribeEvent public static void fire(com.atlanticpho.destiny2mod.api.event.common.GunFireEvent event) {
        if(!active()||localUuid==null||!localUuid.equals(event.getShooter().getUUID()))return;
        var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(event.getGunItemStack());
        if(gun==null||!gun.getGunId(event.getGunItemStack()).getPath().equals(SLUG))return;
        if(event.getLogicalSide()==net.neoforged.fml.LogicalSide.CLIENT)clientFireEvents++;
    }

    @SubscribeEvent public static void serverShoot(com.atlanticpho.destiny2mod.api.event.common.GunShootEvent event) {
        // Production posts GunFireEvent only on the client. The accepted server
        // path in LivingEntityShoot posts GunShootEvent(SERVER), then creates bullets.
        if(!active()||localUuid==null||event.getLogicalSide()!=net.neoforged.fml.LogicalSide.SERVER
            ||!localUuid.equals(event.getShooter().getUUID()))return;
        var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(event.getGunItemStack());
        if(gun!=null&&gun.getGunId(event.getGunItemStack()).getPath().equals(SLUG))serverFireEvents++;
    }

    @SubscribeEvent public static void projectile(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if(active()&&localUuid!=null&&!event.getLevel().isClientSide()&&!event.loadedFromDisk()
            &&event.getEntity() instanceof com.atlanticpho.destiny2mod.entity.DestinyBullet bullet
            &&bullet.getOwner()!=null&&localUuid.equals(bullet.getOwner().getUUID()))serverProjectiles.add(bullet.getUUID());
    }

    private static boolean active(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        && "ntte_material".equals(System.getProperty("destiny2mod.sourceSmokeScope",""));}

    private static NativeLensRenderer.Profile profile() {
        return profile(ResourceLocation.parse("destiny2_gunpack:"+SLUG));
    }

    private static NativeLensRenderer.Profile profile(ResourceLocation id) {
        try {
            var method=NativeLensRenderer.class.getDeclaredMethod("profile",ResourceLocation.class);
            method.setAccessible(true);
            return (NativeLensRenderer.Profile)method.invoke(null,id);
        } catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot inspect actual loaded NTTE profile",e);}
    }

    private static void select(String material) {
        profile.layers=Arrays.stream(original).filter(l->material==null||material.equals(l.material))
            .toArray(NativeLensRenderer.Layer[]::new);
        if(material!=null&&profile.layers.length!=1)throw new AssertionError("NTTE material binding is missing or ambiguous: "+material);
    }

    private static void freeze(Minecraft mc) {
        var display=TimelessAPI.getGunDisplay(preview).orElseThrow();
        var machine=display.getAnimationStateMachine();
        if(machine.getContext()==null)return;
        for(int track:machine.getContext().getTrackArray()){
            var runner=machine.getAnimationController().getAnimation(track);
            while(runner!=null){runner.pause();runner=runner.getTransitionTo();}
        }
    }

    private static void request(Minecraft mc,String view,String material) {
        if(pending!=null)throw new AssertionError("Previous final-framebuffer probe was not consumed");
        if(mc.screen==null&&mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(SLUG).value()))preview=mc.player.getMainHandItem();
        select(material);freeze(mc);
        pending="body-ntte-"+view+"-"+material;
        NativeLensRenderer.lastProbePixels=-1;
        depthBefore=NativeLensRenderer.passedDepthSamples;drawsBefore=NativeLensRenderer.renderedMeshes;
        frameWait=0;NativeLensRenderer.requestPixelProbe(pending);
    }

    @SubscribeEvent public static void frame(RenderFrameEvent.Post event) {
        if(!active()||pending==null)return;
        if(++frameWait<2)return;
        var mc=Minecraft.getInstance();
        try {
            Files.createDirectories(OUTPUT);
            var row=new JsonObject();row.addProperty("label",pending);
            row.addProperty("actual_final_pass_changed_pixels",NativeLensRenderer.lastProbePixels);
            row.addProperty("depth_samples",NativeLensRenderer.passedDepthSamples-depthBefore);
            row.addProperty("rendered_meshes",NativeLensRenderer.renderedMeshes-drawsBefore);
            row.addProperty("aim",IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(1));
            row.addProperty("source_material",profile.layers[0].material);
            row.addProperty("source_variant",profile.layers[0].gear_variant);
            row.addProperty("sampled_rounds",preview.getOrDefault(ModDataComponents.GUN_AMMO.get(),0));
            row.addProperty("scope",mc.screen==null?mc.options.getCameraType().name():mc.screen.getClass().getSimpleName());
            var held=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(mc.player.getMainHandItem());
            row.addProperty("actual_held_weapon",held==null?"empty":held.getGunId(mc.player.getMainHandItem()).toString());
            row.addProperty("original_scene_tone_map_verified",false);
            if(profile.layers[0].gear_variant==18) {
                samplerContracts.add("mask",samplerContract(mc,profile.layers[0],"mask",true));
                samplerContracts.add("gstack",samplerContract(mc,profile.layers[0],"gstack",false));
            }
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(OUTPUT.resolve(pending+"-final.png"));}
            for(String suffix:List.of("-before.png","-after.png")){
                var from=mc.gameDirectory.toPath().resolve("screenshots/lens-"+pending+suffix);
                if(Files.exists(from))Files.copy(from,OUTPUT.resolve(pending+suffix),StandardCopyOption.REPLACE_EXISTING);
            }
            cases.add(row);Destiny2Mod.LOGGER.info("[NtteMaterialRuntime] {}",row);
            // -1 is retained as evidence when the view never entered the transparent pass.
            // A global mesh counter or opaque material draw is not accepted as visibility proof.
            pending=null;
        }catch(Exception e){throw new IllegalStateException("Cannot save NTTE final-framebuffer evidence",e);}
    }

    static void tick(Minecraft mc) {
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>2400)throw new AssertionError("NTTE fixture startup timeout");return;}
        if(!prepared){
            prepared=true;mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
            mc.options.fov().set(70);mc.options.bobView().set(false);mc.options.cloudStatus().set(CloudStatus.OFF);
            mc.options.setCameraType(CameraType.FIRST_PERSON);mc.player.getInventory().selected=0;
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            var uuid=mc.player.getUUID();localUuid=uuid;mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();
                level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false,mc.getSingleplayerServer());
                for(var entity:level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,new net.minecraft.world.phys.AABB(-10,76,-38,10,88,10)))
                    if(!(entity instanceof net.minecraft.world.entity.player.Player))entity.discard();
                for(int x=-6;x<=6;x++)for(int z=-8;z<=6;z++){
                    level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                    for(int y=80;y<=85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
                }
                var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get(SLUG).value());
                expectedWeaponInstance=com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(gun);
                gun.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun));
                player.setGameMode(GameType.CREATIVE);player.getAbilities().flying=false;player.onUpdateAbilities();
                player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                player.getInventory().setItem(0,gun);player.getInventory().setItem(8,ItemStack.EMPTY);player.getInventory().selected=0;
                player.teleportTo(level,0,80,4,180,0);player.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped)return;
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);
        if(phase<6)mc.player.getInventory().selected=0;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(preview.isEmpty()){
            if(!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(SLUG).value()))return;
            if(expectedWeaponInstance==null||!expectedWeaponInstance.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(mc.player.getMainHandItem())))return;
            preview=mc.player.getMainHandItem();profile=profile();
            if(profile==null)throw new AssertionError("NTTE native material profile did not load");
            original=profile.layers;
            if(original.length!=3)throw new AssertionError("NTTE runtime material count changed: "+original.length);
        }
        if(phase<9||phase==80||phase==81)preview=mc.player.getInventory().getItem(0);
        if(pending!=null)return;
        tick++;
        if(phase==0&&tick>=90){op.aim(false);request(mc,"hip","80CFB67A");phase=1;tick=0;}
        else if(phase==1&&tick>=8){select(null);op.aim(true);phase=2;tick=0;}
        else if(phase==2&&tick>=45){request(mc,"ads-body","80CFB67A");phase=3;tick=0;}
        else if(phase==3&&tick>=5){request(mc,"ads-full","80D0B631");phase=4;tick=0;}
        else if(phase==4&&tick>=5){request(mc,"ads-frame","80D023E7");phase=5;tick=0;}
        else if(phase==5&&tick>=5){
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                player.getInventory().getItem(0).set(ModDataComponents.GUN_AMMO.get(),9);player.inventoryMenu.broadcastChanges();
            });phase=6;tick=0;
        }
        else if(phase==6&&tick>=12){preview=mc.player.getInventory().getItem(0);request(mc,"ads-nine","80D0B631");phase=7;tick=0;}
        else if(phase==7&&tick>=5){
            select("80CFB67A");op.aim(false);mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);phase=8;tick=0;
        }
        else if(phase==8&&tick>=30){request(mc,"third-person","80CFB67A");phase=80;tick=0;}
        else if(phase==80&&tick>=5){
            // The source badge consists of strips on the two +/-X sides of the
            // magazine. A front camera is nearly edge-on. Use a real side-held
            // entity to distinguish ordinary self-occlusion from a missing pass.
            select("80CFB67A");mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.player.setXRot(12);var stack=preview.copy();
            stack.remove(ModDataComponents.WEAPON_INSTANCE_ID.get());
            com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
            var uuid=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();
                level.setBlock(new BlockPos(0,81,0),Blocks.AIR.defaultBlockState(),2);
                var entity=new net.minecraft.world.entity.decoration.ArmorStand(level,-.7,80,1.5);
                entity.setShowArms(true);entity.setNoBasePlate(true);entity.setNoGravity(true);
                entity.setYRot(90);entity.yRotO=90;entity.setYBodyRot(90);
                entity.setRightArmPose(new net.minecraft.core.Rotations(-90,0,0));
                entity.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,stack);
                level.addFreshEntity(entity);sideEntity=entity.getId();
            });phase=81;tick=0;
        }
        else if(phase==81&&tick>=25){
            if(sideEntity<0||mc.level.getEntity(sideEntity)==null)return;
            request(mc,"third-person-side","80CFB67A");phase=9;tick=0;
        }
        else if(phase==9&&tick>=5){
            // Inspect NTTE while actually holding another weapon. Disable only the
            // other weapon's transparent test layers so its pass cannot consume the
            // global probe label. Its real opaque mesh and main-hand identity remain.
            preview=preview.copy();mc.player.getInventory().selected=8;
            otherProfile=profile(ResourceLocation.parse("destiny2_gunpack:weapon_1392919471"));
            if(otherProfile!=null){otherOriginal=otherProfile.layers;otherProfile.layers=new NativeLensRenderer.Layer[0];}
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var side=player.serverLevel().getEntity(sideEntity);if(side!=null)side.discard();
                var other=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_1392919471").value());
                com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(other);
                other.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(other));
                player.getInventory().setItem(8,other);player.getInventory().selected=8;player.inventoryMenu.broadcastChanges();
            });
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.player.setXRot(0);
            var screen=new com.atlanticpho.destiny2mod.client.gui.GunRefitScreen(preview,null,()->preview);
            // This model's existing fixed node already rotates Y by 90 degrees.
            // Zero screen yaw therefore shows the magazine's +/-X side face.
            try {var field=screen.getClass().getDeclaredField("yaw");field.setAccessible(true);field.setFloat(screen,0);}
            catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot select NTTE source badge inspection angle",e);}
            mc.setScreen(screen);phase=10;tick=0;
        }
        else if(phase==10&&tick>=20){request(mc,"inspect-unheld","80CFB67A");phase=11;tick=0;}
        else if(phase==11&&tick>=5){
            mc.setScreen(null);var stack=preview.copy();var uuid=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();
                level.setBlock(new BlockPos(0,81,0),Blocks.STONE.defaultBlockState(),2);
                var entity=new net.minecraft.world.entity.decoration.ItemFrame(level,new BlockPos(0,81,1),net.minecraft.core.Direction.SOUTH);
                entity.setItem(stack);level.addFreshEntity(entity);frameEntity=entity.getId();
            });phase=12;tick=0;
        }
        else if(phase==12&&tick>=20){
            if(frameEntity<0||mc.level.getEntity(frameEntity)==null)return;
            request(mc,"item-frame-unheld","80CFB67A");phase=13;tick=0;
        }
        else if(phase==13&&tick>=5){
            profile.layers=original;
            if(otherProfile!=null)otherProfile.layers=otherOriginal;
            mc.options.setCameraType(CameraType.FIRST_PERSON);mc.player.getInventory().selected=0;
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);player.getInventory().selected=0;
                player.getInventory().getItem(0).set(ModDataComponents.GUN_AMMO.get(),24);
                var entity=player.serverLevel().getEntity(frameEntity);if(entity!=null)entity.discard();
                player.serverLevel().setBlock(new BlockPos(0,81,0),Blocks.AIR.defaultBlockState(),2);
                player.inventoryMenu.broadcastChanges();
            });movingMaskSource=movingMaskSource(mc);phase=14;tick=0;
        }
        else if(phase==14&&tick>=60){
            clearMovingMaskProbe();beginFire();shootResult=op.shoot().toString();phase=15;tick=0;
        }
        else if(phase==15&&tick>=20){
            var row=fireEvidence("first-person-excluded");
            row.addProperty("original_third_person_node_pixel_verified",com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteBillboardPixelVerified(21));
            firingCases.add(row);
            if(clientFireEvents<=fireClientBefore||serverFireEvents<=fireServerBefore||serverProjectiles.size()<=projectilesBefore)
                throw new AssertionError("NTTE first-person actual client/server shot did not execute: "+row);
            if(com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteBillboardPixelVerified(21))
                throw new AssertionError("Original third-person-only node21 appeared in first person");
            saveFiringProgress();Destiny2Mod.LOGGER.info("[NtteMaterialRuntime] First-person source view restriction {}",row);
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);phase=16;tick=0;
        }
        else if(phase==16&&tick>=30){
            clearMovingMaskProbe();beginFire();shootResult=op.shoot().toString();phase=17;tick=0;
        }
        else if(phase==17&&tick>=20){
            var row=fireEvidence("local-third-person-real-shoot");recordMovingMaskPixels(mc,row,"third-person");firingCases.add(row);
            if(clientFireEvents<=fireClientBefore||serverFireEvents<=fireServerBefore||serverProjectiles.size()<=projectilesBefore
                ||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.shotsStarted<=effectStartsBefore)
                throw new AssertionError("NTTE real third-person shot/network/FX dispatch failed: "+row);
            saveFiringProgress();
            mc.options.setCameraType(CameraType.FIRST_PERSON);var stack=mc.player.getMainHandItem().copy();
            stack.remove(ModDataComponents.WEAPON_INSTANCE_ID.get());com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();
                var entity=new net.minecraft.world.entity.decoration.ArmorStand(level,-1.2,80,0);
                entity.setShowArms(true);entity.setNoGravity(true);entity.setYRot(0);
                entity.setRightArmPose(new net.minecraft.core.Rotations(-90,0,0));
                entity.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,stack);
                level.addFreshEntity(entity);sideEntity=entity.getId();
            });phase=18;tick=0;
        }
        else if(phase==18&&tick>=30){
            if(sideEntity<0||mc.level.getEntity(sideEntity)==null)return;
            clearMovingMaskProbe();beginFire();shootResult="production tracking-entity ServerMessageGunShoot";
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var entity=player.serverLevel().getEntity(sideEntity);
                if(entity instanceof net.minecraft.world.entity.LivingEntity living){
                    com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntity(
                        new com.atlanticpho.destiny2mod.network.message.ServerMessageGunShoot(living.getId(),living.getMainHandItem(),com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(living.getMainHandItem()).orElseThrow().getShootInterval(living,com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(living.getMainHandItem()).getFireMode(living.getMainHandItem()))),living);
                    remotePackets++;
                }
            });phase=19;tick=0;
        }
        else if(phase==19&&tick>=20){
            var row=fireEvidence("remote-tracking-packet");row.addProperty("production_tracking_packets_sent",remotePackets);
            recordMovingMaskPixels(mc,row,"remote-packet");firingCases.add(row);
            if(remotePackets!=1||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.shotsStarted<=effectStartsBefore)
                throw new AssertionError("NTTE production remote shoot packet did not start its actual socket-bound effect: "+row);
            saveFiringProgress();
            phase=20;tick=0;
        }
        else if(phase==20&&tick>=5){
            var result=new JsonObject();result.addProperty("weapon",SLUG);result.add("cases",cases);
            result.add("actual_gpu_sampler_contracts",samplerContracts);
            result.add("original_third_person_moving_mask_source",movingMaskSource);result.add("actual_shoot_dispatch_cases",firingCases);
            result.addProperty("method","Actual unmodified source material pass before/after the same framebuffer; explicit per-material source-layer selection only");
            result.addProperty("latest_original_scene_parity",false);
            compareAmmoPixels(result);
            try{Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("client-material-runtime.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));}
            catch(Exception e){throw new IllegalStateException(e);}
            Destiny2Mod.LOGGER.info("[NtteMaterialRuntime] CAPTURED {} exact final-framebuffer cases; inspect per-case pixels, not aggregate draw count",cases.size());mc.stop();
        }
    }

    private static void beginFire(){
        fireClientBefore=clientFireEvents;fireServerBefore=serverFireEvents;
        projectilesBefore=serverProjectiles.size();
        effectStartsBefore=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.shotsStarted;
    }

    private static void saveFiringProgress(){
        try {Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("actual-shoot-dispatch-cases.json"),
            new GsonBuilder().setPrettyPrinting().create().toJson(firingCases));}
        catch(java.io.IOException e){throw new IllegalStateException(e);}
    }

    private static JsonObject fireEvidence(String label){
        var row=new JsonObject();row.addProperty("label",label);row.addProperty("shoot_result",shootResult);
        row.addProperty("actual_client_fire_events",clientFireEvents-fireClientBefore);
        row.addProperty("actual_server_shoot_events",serverFireEvents-fireServerBefore);
        row.addProperty("actual_server_physical_projectiles",serverProjectiles.size()-projectilesBefore);
        row.addProperty("actual_socket_bound_effect_starts",com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.shotsStarted-effectStartsBefore);
        row.addProperty("camera",Minecraft.getInstance().options.getCameraType().name());
        row.addProperty("original_node",21);row.addProperty("original_material","80CF6CF1");
        row.addProperty("native_perk_portal_dispatch_verified",false);return row;
    }

    private static JsonObject movingMaskSource(Minecraft mc){
        try(var reader=mc.getResourceManager().getResource(ResourceLocation.parse("destiny2_gunpack:native/"+SLUG+"_muzzle_flash.json")).orElseThrow().openAsReader()){
            var json=JsonParser.parseReader(reader).getAsJsonObject();
            for(var value:json.getAsJsonArray("layers")){
                var layer=value.getAsJsonObject();if(layer.get("node").getAsInt()!=21)continue;
                if(!layer.get("moving_mask").getAsBoolean()||!layer.get("view").getAsString().equals("third")
                    ||!layer.get("source_billboard").getAsBoolean()||!layer.get("fixed_birth").getAsBoolean()
                    ||!layer.get("material").getAsString().equals("80CF6CF1")||!layer.get("particle").getAsString().equals("80CF6CF3")
                    ||!layer.getAsJsonArray("source_group_path").toString().equals("[16,15,12,1,0]"))
                    throw new AssertionError("NTTE original moving-mask source binding changed");
                var result=layer.deepCopy();result.remove("aim_steps");return result;
            }
            throw new AssertionError("NTTE original third-person moving-mask node21 not installed");
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }

    /** Re-arm only a diagnostic capture label. No effect/shot state is changed. */
    @SuppressWarnings("unchecked") private static void clearMovingMaskProbe(){
        try {
            var field=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.class.getDeclaredField("PIXEL_PROBED");field.setAccessible(true);
            ((Set<String>)field.get(null)).remove("remote-source-billboard-21");
        }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }

    private static void recordMovingMaskPixels(Minecraft mc,JsonObject row,String label){
        if(!com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteBillboardPixelVerified(21))
            throw new AssertionError("NTTE original moving-mask node21 changed no final pixels: "+label);
        try {
            var dir=mc.gameDirectory.toPath().resolve("screenshots");
            var before=dir.resolve("world-remote-source-billboard-21-before.png");var after=dir.resolve("world-remote-source-billboard-21-after.png");
            int changed=0;
            try(var s0=Files.newInputStream(before);var s1=Files.newInputStream(after);
                var a=com.mojang.blaze3d.platform.NativeImage.read(s0);var b=com.mojang.blaze3d.platform.NativeImage.read(s1)){
                for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(a.getPixelRGBA(x,y)!=b.getPixelRGBA(x,y))changed++;
            }
            Files.copy(before,OUTPUT.resolve("moving-mask-"+label+"-before.png"),StandardCopyOption.REPLACE_EXISTING);
            Files.copy(after,OUTPUT.resolve("moving-mask-"+label+"-after.png"),StandardCopyOption.REPLACE_EXISTING);
            var matcher=java.util.regex.Pattern.compile("\\[WorldEffectPixelAcceptance\\] remote-source-billboard-21 changed=(\\d+) depth=(\\d+)")
                .matcher(Files.readString(OUTPUT.resolve("client.log")));
            int depth=0;String evidence="";while(matcher.find())if(Integer.parseInt(matcher.group(1))>0){depth=Integer.parseInt(matcher.group(2));evidence=matcher.group();}
            row.addProperty("actual_node_final_changed_pixels",changed);row.addProperty("actual_node_depth_samples",depth);row.addProperty("production_pixel_log",evidence);
            if(changed<=0||depth<=0)throw new AssertionError("NTTE node21 final-pixel/depth evidence failed: "+row);
            if(!samplerContracts.has("moving_mask_all_mips"))samplerContracts.add("moving_mask_all_mips",movingMaskMipContracts(mc));
            row.add("actual_moving_mask_gpu_mips",samplerContracts.get("moving_mask_all_mips"));
            Destiny2Mod.LOGGER.info("[NtteMaterialRuntime] Moving mask {}",row);
        }catch(java.io.IOException e){throw new IllegalStateException("NTTE real moving-mask framebuffer evidence missing",e);}
    }

    /** Query the texture already used by the actual ADS18 pass. This does not
     * set sampler parameters, replace pixels or modify production uniforms. */
    private static JsonObject samplerContract(Minecraft mc,NativeLensRenderer.Layer layer,String name,boolean srgb) {
        try {
            var texture=(NativeLensRenderer.Texture)layer.getClass().getField(name).get(layer);
            var lod=(float[])layer.getClass().getField(name+"_lod").get(layer);
            int anisotropy=layer.getClass().getField(name+"_anisotropy").getInt(layer);
            if(texture==null||texture.mips==null||texture.mips.length!=5||lod==null||anisotropy!=4)
                throw new AssertionError("ADS18 original five-mip/aniso4 sampler metadata missing: "+name);
            var method=NativeLensRenderer.class.getDeclaredMethod("sampledTexture",NativeLensRenderer.Texture.class,
                boolean.class,float[].class,int.class,boolean[].class);
            method.setAccessible(true);
            var id=(ResourceLocation)method.invoke(null,texture,srgb,lod,anisotropy,layer.pattern_wrap);
            int glId=mc.getTextureManager().getTexture(id).getId();
            if(!org.lwjgl.opengl.GL11.glIsTexture(glId))throw new AssertionError("Actual ADS18 GPU texture missing: "+name);
            var base=ResourceLocation.parse(texture.mips[0].texture);
            var asset=ResourceLocation.fromNamespaceAndPath(base.getNamespace(),"textures/"+base.getPath()+".png");
            int width,height;
            try(var stream=mc.getResourceManager().open(asset);var image=com.mojang.blaze3d.platform.NativeImage.read(stream)){
                width=image.getWidth();height=image.getHeight();
            }
            int previous=org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
            var row=new JsonObject();row.addProperty("texture",id.toString());row.addProperty("gl_texture_id",glId);
            row.addProperty("source_material",layer.material);row.addProperty("source_srgb",srgb);
            try {
                com.mojang.blaze3d.platform.GlStateManager._bindTexture(glId);
                var levels=new JsonArray();int totalMismatches=0;
                for(int level=0;level<texture.mips.length;level++){
                    int w=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,level,org.lwjgl.opengl.GL11.GL_TEXTURE_WIDTH);
                    int h=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,level,org.lwjgl.opengl.GL11.GL_TEXTURE_HEIGHT);
                    int format=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,level,org.lwjgl.opengl.GL11.GL_TEXTURE_INTERNAL_FORMAT);
                    int red=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,level,org.lwjgl.opengl.GL11.GL_TEXTURE_RED_SIZE);
                    int green=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,level,org.lwjgl.opengl.GL11.GL_TEXTURE_GREEN_SIZE);
                    int blue=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,level,org.lwjgl.opengl.GL11.GL_TEXTURE_BLUE_SIZE);
                    int alpha=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,level,org.lwjgl.opengl.GL11.GL_TEXTURE_ALPHA_SIZE);
                    var mip=new JsonObject();mip.addProperty("level",level);mip.addProperty("width",w);mip.addProperty("height",h);
                    mip.addProperty("internal_format",format);mip.addProperty("red_bits",red);mip.addProperty("green_bits",green);
                    mip.addProperty("blue_bits",blue);mip.addProperty("alpha_bits",alpha);levels.add(mip);
                    if(w!=Math.max(1,width>>level)||h!=Math.max(1,height>>level)||red!=8||green!=8||blue!=8||alpha!=8)
                        throw new AssertionError("ADS18 original mip dimensions/8-bit channels changed: "+name+" level "+level);
                    int expected=srgb?org.lwjgl.opengl.GL21.GL_SRGB8_ALPHA8:org.lwjgl.opengl.GL11.GL_RGBA8;
                    if(format!=expected)
                        throw new AssertionError("ADS18 GPU texture color-space mismatch: "+name+" format "+format);
                    var mipBase=ResourceLocation.parse(texture.mips[level].texture);
                    var mipAsset=ResourceLocation.fromNamespaceAndPath(mipBase.getNamespace(),"textures/"+mipBase.getPath()+".png");
                    var readback=org.lwjgl.system.MemoryUtil.memAlloc(w*h*4).order(java.nio.ByteOrder.nativeOrder());
                    try(var stream=mc.getResourceManager().open(mipAsset);var source=com.mojang.blaze3d.platform.NativeImage.read(stream)){
                        org.lwjgl.opengl.GL11.glGetTexImage(3553,level,org.lwjgl.opengl.GL11.GL_RGBA,
                            org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE,readback);
                        int mismatches=0,sourceNonzero=0,gpuNonzero=0;
                        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
                            int a=source.getPixelRGBA(x,y),b=readback.getInt((y*w+x)*4);
                            if(a!=b)mismatches++;
                            if((a&0xffffff)!=0)sourceNonzero++;
                            if((b&0xffffff)!=0)gpuNonzero++;
                        }
                        mip.addProperty("rgba8_readback_mismatches",mismatches);
                        mip.addProperty("source_nonzero_rgb_pixels",sourceNonzero);
                        mip.addProperty("gpu_nonzero_rgb_pixels",gpuNonzero);
                        totalMismatches+=mismatches;
                        if(sourceNonzero==0||gpuNonzero==0)totalMismatches++;
                    }finally{org.lwjgl.system.MemoryUtil.memFree(readback);}
                }
                row.add("mip_levels",levels);
                int maxLevel=org.lwjgl.opengl.GL11.glGetTexParameteri(3553,org.lwjgl.opengl.GL12.GL_TEXTURE_MAX_LEVEL);
                float bias=org.lwjgl.opengl.GL11.glGetTexParameterf(3553,org.lwjgl.opengl.GL14.GL_TEXTURE_LOD_BIAS);
                float minLod=org.lwjgl.opengl.GL11.glGetTexParameterf(3553,org.lwjgl.opengl.GL12.GL_TEXTURE_MIN_LOD);
                float maxLod=org.lwjgl.opengl.GL11.glGetTexParameterf(3553,org.lwjgl.opengl.GL12.GL_TEXTURE_MAX_LOD);
                int wrapS=org.lwjgl.opengl.GL11.glGetTexParameteri(3553,org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_S);
                int wrapT=org.lwjgl.opengl.GL11.glGetTexParameteri(3553,org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_T);
                int min=org.lwjgl.opengl.GL11.glGetTexParameteri(3553,org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER);
                int mag=org.lwjgl.opengl.GL11.glGetTexParameteri(3553,org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER);
                boolean ext=org.lwjgl.opengl.GL.getCapabilities().GL_EXT_texture_filter_anisotropic;
                float actualAniso=ext?org.lwjgl.opengl.GL11.glGetTexParameterf(3553,
                    org.lwjgl.opengl.EXTTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY_EXT):0;
                row.addProperty("max_level",maxLevel);row.addProperty("lod_bias",bias);row.addProperty("min_lod",minLod);
                row.addProperty("max_lod",maxLod);row.addProperty("wrap_s",wrapS);row.addProperty("wrap_t",wrapT);
                row.addProperty("min_filter",min);row.addProperty("mag_filter",mag);row.addProperty("anisotropy_extension",ext);
                row.addProperty("actual_anisotropy",actualAniso);
                samplerContracts.add(name,row);
                Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("actual-gpu-sampler-contracts.json"),
                    new GsonBuilder().setPrettyPrinting().create().toJson(samplerContracts));
                if(totalMismatches!=0)throw new AssertionError("ADS18 actual GPU mip bytes differ from original PNGs: "+name+" "+row);
                if(maxLevel!=4||Math.abs(bias+.5f)>1e-6||Math.abs(bias-lod[0])>1e-6
                    ||Math.abs(minLod-lod[1])>1e-6||Math.abs(maxLod-lod[2])>1e-6
                    ||wrapS!=(layer.pattern_wrap[0]?org.lwjgl.opengl.GL11.GL_REPEAT:org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE)
                    ||wrapT!=(layer.pattern_wrap[1]?org.lwjgl.opengl.GL11.GL_REPEAT:org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE)
                    ||min!=org.lwjgl.opengl.GL11.GL_LINEAR_MIPMAP_LINEAR||mag!=org.lwjgl.opengl.GL11.GL_LINEAR
                    ||!ext||Math.abs(actualAniso-4)>1e-6)
                    throw new AssertionError("ADS18 actual GPU sampler differs from original metadata: "+name+" "+row);
            } finally {com.mojang.blaze3d.platform.GlStateManager._bindTexture(previous);}
            Destiny2Mod.LOGGER.info("[NtteMaterialRuntime] GPU sampler {} {}",name,row);return row;
        }catch(ReflectiveOperationException|java.io.IOException e){throw new IllegalStateException("Cannot inspect actual ADS18 sampler "+name,e);}
    }

    /** Inspect all actual node21 source mip uploads after its real shot has drawn.
     * No sampler values, pixel contents, source uniforms or render targets change. */
    private static JsonObject movingMaskMipContracts(Minecraft mc){
        try{
            var flash=com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.class;
            var load=flash.getDeclaredMethod("profile",ResourceLocation.class);load.setAccessible(true);
            var profile=(com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.Profile)load.invoke(null,ResourceLocation.parse("destiny2_gunpack:"+SLUG));
            var layer=Arrays.stream(profile.layers).filter(l->l.node==21&&l.moving_mask).findFirst().orElseThrow();
            var sample=flash.getDeclaredMethod("sourceTexture",com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.Texture.class,boolean.class);sample.setAccessible(true);
            var result=new JsonObject();int total=0;
            for(var entry:Map.of("texture",layer.texture,"atlas",layer.atlas,"distortion",layer.distortion).entrySet()){
                var reference=entry.getValue();var location=(ResourceLocation)sample.invoke(null,reference,true);
                result.add(entry.getKey(),SourceMaterialMipWitness.check(mc,location,reference.mips,reference.srgb,reference.lod,reference.wrap,1));
                total+=reference.mips.length;
            }
            if(total!=29)throw new AssertionError("Current original node21 10/10/9 mip chain changed: "+total);
            result.addProperty("actual_mip_levels_checked",total);return result;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot inspect actual node21 original texture uploads",e);}
    }

    private static void compareAmmoPixels(JsonObject report) {
        String full="body-ntte-ads-full-80D0B631",nine="body-ntte-ads-nine-80D0B631";
        try(var a0=com.mojang.blaze3d.platform.NativeImage.read(Files.newInputStream(OUTPUT.resolve(full+"-before.png")));
            var a=com.mojang.blaze3d.platform.NativeImage.read(Files.newInputStream(OUTPUT.resolve(full+"-after.png")));
            var b0=com.mojang.blaze3d.platform.NativeImage.read(Files.newInputStream(OUTPUT.resolve(nine+"-before.png")));
            var b=com.mojang.blaze3d.platform.NativeImage.read(Files.newInputStream(OUTPUT.resolve(nine+"-after.png")))) {
            int mask=0,changed=0;
            for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)
                if(a0.getPixelRGBA(x,y)!=a.getPixelRGBA(x,y)||b0.getPixelRGBA(x,y)!=b.getPixelRGBA(x,y)) {
                    mask++;if(a.getPixelRGBA(x,y)!=b.getPixelRGBA(x,y))changed++;
                }
            var row=new JsonObject();row.addProperty("mask_pixels",mask);row.addProperty("different_pixels",changed);
            row.addProperty("scope","Union of actual source glyph overlay pixels, excluding the HUD ammunition display");
            report.add("full_versus_nine_glyph",row);
            if(mask==0||changed==0)throw new AssertionError("NTTE final-framebuffer ammo glyph did not change with carried weapon ammunition");
        }catch(java.io.IOException e){throw new IllegalStateException("Ammo glyph before/after evidence missing",e);}
    }
}
