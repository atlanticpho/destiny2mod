package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Actual registered resources and real network input in a disposable client world.
 * No gun-data reflection, substituted model, or synthetic heat tuning. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class RenegadesClientValidation {
    private static final List<String> weapons=List.of(System.getProperty("destiny2mod.renegadesWeapons","3146657388").split(","));
    private static final List<Map<String,Object>> evidence=new ArrayList<>();
    private static final Set<String> phases=new HashSet<>();
    private static int weapon,stage,age,startup,shots;
    private static int reticleDraws;
    private static final Set<String> thermalStages=new HashSet<>();
    private static String thermalCapture;
    private static boolean thermalBody,thermalParts;
    private static long thermalDrawsBefore,thermalPartsBefore;
    private static volatile String failure,instance;
    private static volatile boolean ready;
    private static String capture;
    private static volatile int targetId;
    private static volatile float targetHealth,initialTargetHealth;
    private static float hitHealthBefore,hitHealthAfter;
    private static boolean airReplay;
    private static boolean sizeCamera;
    private static float sizeCameraYaw;
    private static CameraType sizeCameraBefore;
    private static volatile float blastNearHealth,blastOutsideHealth;
    private static volatile int initialReserve;
    private static int hitShots;
    private static boolean heatReward;
    private static volatile int allyId,heals;
    private static volatile int outsideId;
    private static volatile boolean exoticPassed;
    private static int chargeTier,chargeTicks,actionNumber;
    private static int soundBurstShots;
    private static long insideTailBefore;
    private static long humBeforeReload;
    private static volatile com.atlanticpho.destiny2mod.entity.MountaintopGrenade.Ballistics ballistics;
    private static volatile boolean observed;
    private static float baselineDamage;private static double baselineRadius;
    private static final List<Map<String,Object>> exoticEvidence=new ArrayList<>();
    private static final List<Map<String,Object>> combatEvidence=new ArrayList<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.renegadesClientValidation");}
    private static String slug(){return "weapon_"+weapons.get(weapon);}
    private static void check(boolean ok,String why){if(!ok)throw new AssertionError(slug()+" stage="+stage+" age="+age+": "+why);}
    private static void next(int n){stage=n;age=0;}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){
        var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{task.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(id));}catch(Throwable e){failure=e.toString();}
        });
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) throws Exception {
        if(!enabled())return;var mc=Minecraft.getInstance();
        if(failure!=null)throw new AssertionError(failure);
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        // Multiple client ticks can run before the next rendered frame. A
        // pending screenshot must observe its own state before a later step
        // rotates the preview, swaps cameras or equips the next weapon.
        if(capture!=null)return;
        check(++age<1600,"stage timeout");
        var stack=mc.player.getMainHandItem();var state=HeatWeapons.state(stack);
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(stage>=2&&stage<=7&&HeatWeapons.isHeat(stack)&&state.animationStage()!=null){
            if(phases.add(state.animationStage()))capture=state.animationStage();
        }
        switch(stage){
            case 0->{
                check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"established native body animation runtime is installed");
                if(Boolean.getBoolean("destiny2mod.renegadesThermalIrisValidation"))check(com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse(),"requested actual Iris shader pack enabled");
                check(ModRegistry.GENERATED_GUNS.containsKey(slug()),"actual item registered");
                if(Boolean.getBoolean("destiny2mod.requirePackagedValidation"))check(
                    Destiny2Mod.class.getProtectionDomain().getCodeSource().getLocation().toString().contains("destiny2mod-1.0.0.jar"),
                    "production classes loaded from the packaged JAR");
                ready=false;shots=0;exoticPassed=false;heatReward=false;phases.clear();
                thermalBody=false;thermalParts=false;
                thermalDrawsBefore=com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.thermalDraws;
                thermalPartsBefore=com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.appliedFrames;
                reticleDraws=0;
                com.atlanticpho.destiny2mod.client.render.NativeReticleRenderer.drawnMeshProbe=(shader,points)->reticleDraws++;
                mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
                mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.hideGui=false;
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
                mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                mc.player.getInventory().selected=0;mc.player.connection.send(new ServerboundSetCarriedItemPacket(0));
                var s=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug()).value());
                ((GunItem)s.getItem()).initializeStoredComponents(s);instance=ShotContext.ensureWeaponId(s);
                s.set(ModDataComponents.GUN_RESERVE.get(),500);
                server(mc,p->{
                    p.setGameMode(GameType.SURVIVAL);p.setHealth(p.getMaxHealth());p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                    // Random ammo bricks from fixture kills must not disguise
                    // or inflate the exotic's one-round refund assertion.
                    p.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT).set(false,p.server);
                    p.getInventory().clearContent();p.getInventory().selected=0;p.getInventory().setItem(0,s);
                    p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);GunItem.clearReloadSession(p);
                    for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)p.serverLevel().setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                    p.serverLevel().setDayTime(6000);p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();
                    p.inventoryMenu.broadcastChanges();ready=true;
                });next(1);
            }
            case 1->{if(ready&&age>(weapon==0&&Boolean.getBoolean("destiny2mod.renegadesScaleValidation")?600:50)&&instance.equals(ShotContext.weaponId(stack))){
                if(stack.getItem() instanceof SourceSwordItem){capture="praxic-idle";next(260);break;}
                check(TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine() instanceof NativeSourceStateMachine,"current native runtime selected");
                check(GunDataAccess.gunData(stack).orElseThrow().getSourceInventoryHash()==Long.parseLong(weapons.get(weapon)),"actual source data identity");
                var lens=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2_gunpack","native/"+slug()+"_lens.json");
                try(var reader=mc.getResourceManager().getResourceOrThrow(lens).openAsReader()){
                    var profile=new Gson().fromJson(reader,com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.Profile.class);
                    com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.prepare(profile);
                    thermalBody=Arrays.stream(profile.layers).anyMatch(l->l.gear_variant==87);
                    for(var layer:profile.layers)if(layer.gear_variant==87)for(var texture:layer.pattern_textures){
                        var id=net.minecraft.resources.ResourceLocation.parse(texture.texture);
                        check(mc.getResourceManager().getResource(id.withPath("textures/"+id.getPath()+".png")).isPresent(),"thermal texture exists: "+id);
                    }
                }
                thermalParts=mc.getResourceManager().getResource(lens.withPath("native/"+slug()+"_thermal_parts.json")).isPresent();
                if(Boolean.getBoolean("destiny2mod.renegadesThermalBodyValidation")&&Set.of("71057630","1685137410","3146657388","3984776322","2819552809","1863583117","2873508409","4062069077","954563454").contains(weapons.get(weapon)))
                    check(thermalBody,"expected thermal material missing from frozen resources");
                capture="idle";next(260);
            }}
            case 260->{if(age>5){
                sizeCameraBefore=mc.options.getCameraType();
                op.aim(false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);mc.options.fov().set(45);
                sizeCamera=true;sizeCameraYaw=60;next(261);
            }}
            case 261->{if(age>25){capture="world-scale-side";sizeCameraYaw=60;next(262);}}
            case 262->{if(age==2)sizeCameraYaw=120;if(age>25){capture="world-scale-reverse";next(Boolean.getBoolean("destiny2mod.renegadesNativeBodyValidation")&&!(stack.getItem() instanceof SourceSwordItem)?285:263);}}
            case 285->{if(age>15&&op.shoot()==ShootResult.SUCCESS){shots++;next(286);}}
            case 286->{if(age==2)capture="native-body-fire";if(age>12){mc.options.keyUp.setDown(true);next(287);}}
            case 287->{if(age==8)capture="native-body-walk";if(age>12){mc.options.keyUp.setDown(false);mc.options.keyShift.setDown(true);next(288);}}
            case 288->{if(age==12)capture="native-body-crouch";if(age>18){mc.options.keyShift.setDown(false);next(263);}}
            case 263->{if(age>5){
                if(Boolean.getBoolean("destiny2mod.renegadesHeldContinuity")&&!(stack.getItem() instanceof SourceSwordItem)){RenegadesHeldContinuityProbe.begin(slug());next(320);break;}
                next(321);
            }}
            case 320->{sizeCamera=!RenegadesHeldContinuityProbe.firstPerson();if(RenegadesHeldContinuityProbe.tick(mc)){
                if(Boolean.getBoolean("destiny2mod.renegadesRotorOnly")){mc.stop();break;}
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);sizeCamera=true;next(321);}}
            case 321->{if(age>5){
                if(Boolean.getBoolean("destiny2mod.renegadesThermalBodyValidation")&&HeatWeapons.isHeat(stack)&&state.heat()>0){op.reload();next(322);break;}
                if(Boolean.getBoolean("destiny2mod.renegadesThermalBodyValidation")&&HeatWeapons.isHeat(stack)&&thermalBody){
                    thermalStages.clear();sizeCameraYaw=100;
                    if(Boolean.getBoolean("destiny2mod.renegadesThermalDetail"))mc.options.fov().set(35);
                    next(299);break;
                }
                sizeCamera=false;mc.options.setCameraType(sizeCameraBefore);mc.options.fov().set(70);
                if(slug().equals("weapon_1085743380")){mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);actionNumber=0;next(400);break;}
                if(Boolean.getBoolean("destiny2mod.renegadesFirstPersonValidation")&&!(stack.getItem() instanceof SourceSwordItem)){
                    mc.options.setCameraType(CameraType.FIRST_PERSON);RenegadesFirstPersonProbe.begin(slug());next(340);break;
                }
                next(Boolean.getBoolean("destiny2mod.renegadesScaleValidation")&&!(stack.getItem() instanceof SourceSwordItem)?330:
                    Boolean.getBoolean("destiny2mod.renegadesInspectOnly")?8:stack.getItem() instanceof SourceSwordItem?100:240);
            }}
            case 330->{if(age>20){capture="scale-first-person-idle";op.aim(true);next(331);}}
            case 340->{if(RenegadesFirstPersonProbe.tick(mc))next(8);}
            case 331->{if(age>25){capture="scale-ads";op.aim(false);next(332);}}
            case 332->{if(age>25&&op.shoot()==ShootResult.SUCCESS){shots++;capture="scale-fire";next(333);}}
            case 333->{if(age>25){op.reload();next(334);}}
            case 334->{if(age>100&&!state.venting()){capture="scale-recovered";next(8);}}
            case 322->{if(age>10&&!state.venting()&&state.heat()==0)next(321);}
            case 299->{if(age>20){check(state.heat()==0,"actual cold thermal starting frame");capture="thermal-third-cold";next(300);}}
            case 300->{if(age>15){
                if(Boolean.getBoolean("destiny2mod.renegadesThermalDetail")&&!state.overheated()){
                    String threshold=state.heat()>=.9f?"near-limit":state.heat()>=.65f?"hot":state.heat()>=.25f?"warm":null;
                    if(threshold!=null&&thermalStages.add(threshold)){thermalCapture=threshold;next(303);break;}
                }
                if(state.heat()>=.25f&&thermalStages.add("warm"))capture="thermal-third-warm";
                if(state.heat()>=.65f&&thermalStages.add("hot"))capture="thermal-third-hot";
                if(state.overheated()){capture="thermal-third-overheat";next(301);}
                else if(op.shoot()==ShootResult.SUCCESS)shots++;
            }}
            case 301->{
                if(state.animationStage()!=null&&thermalStages.add(state.animationStage()))capture="thermal-third-"+state.animationStage();
                if(!state.venting()&&age>10){capture="thermal-third-recovered";next(302);}
            }
            case 302->{if(age>10){
                if(thermalParts){
                    check(com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.appliedFrames>thermalPartsBefore,"thermal body mechanical consumer rendered");
                    check(com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.lastOpening==0,"thermal body closes after recovery");
                }
                check(com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.thermalDraws>thermalDrawsBefore,"thermal body source material rendered");
                sizeCamera=false;mc.options.setCameraType(sizeCameraBefore);mc.options.fov().set(70);next(240);
            }}
            case 303->{if(age>8){capture="thermal-third-"+thermalCapture;next(300);}}
            case 2->{if(age==5)op.aim(true);if(age>30){capture="ads";next(230);}}
            case 230->{if(age>5&&op.shoot()==ShootResult.SUCCESS){shots++;next(231);}}
            case 231->{if(age==4)capture="ads-fire";if(age>20){op.aim(false);next(3);}}
            case 240->{
                if(age==1){mc.options.keyUp.setDown(true);mc.player.setSprinting(true);}
                if(age==12)capture="sprint";
                if(age==15){mc.options.keyUp.setDown(false);mc.player.setSprinting(false);}
                if(age>25)next(241);
            }
            case 241->{
                if(age==1)mc.options.keyJump.setDown(true);
                if(age==3)mc.options.keyJump.setDown(false);
                if(age==6)capture="jump";
                if(age>15&&mc.player.onGround()){
                    ready=false;server(mc,p->{p.teleportTo(.5,80,.5);ready=true;});next(242);
                }
            }
            case 242->{if(ready&&age>15)next(2);}
            case 3->{if(age==1)op.aim(false);if(age>15){
                var result=op.shoot();if(result==ShootResult.SUCCESS)shots++;
                if(HeatWeapons.isHeat(stack)&&state.overheated()){
                    check(shots>0,"heat generated by actual client shots");
                    check(op.shoot()!=ShootResult.SUCCESS,"forced overheat cannot dispatch another shot");capture="overheat";next(4);
                }else if(!HeatWeapons.isHeat(stack)&&shots>=5){capture="fire";op.reload();next(12);}
            }}
            case 4->{
                if(age%10==0&&state.overheated()){
                    var blocked=op.shoot();
                    check(blocked==ShootResult.OVER_HEAT||blocked==ShootResult.COOL_DOWN,"forced vent blocks firing, including weapons whose cadence exceeds the vent entry");
                }
                if(!state.venting()&&age>10){check(phases.containsAll(Set.of("vent_enter","vent_loop","vent_exit")),"all authored vent stages ran");next(5);}
            }
            case 5->{if(age>15){
                var heat=HeatWeapons.profile(stack);
                if(state.heat()>=(heat.dynamic()?.25f:heat.perfectVentThreshold)){op.reload();next(6);}else if(op.shoot()==ShootResult.SUCCESS)shots++;
            }}
            case 6->{if(state.mode()==HeatWeaponState.VENTING||state.mode()==HeatWeaponState.PERFECT_VENT){
                if(!HeatWeapons.profile(stack).dynamic()){check(state.perfect(),"high heat reload uses balanced perfect vent");heatReward=true;}
                capture="manual-vent";next(7);}}
            case 7->{
                var heat=HeatWeapons.profile(stack);
                if(heat.dynamic()&&state.limiterWindow(heat))op.reload();
                if(state.limiter()>0){heatReward=true;capture="dynamic-limiter";}
                if(!state.venting()&&age>10){
                check(heatReward,"actual weapon intrinsic heat reward reached");
                var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
                check(((NativeSourceStateMachine)display.getAnimationStateMachine()).currentHeatStage()==null,"animation resumes after server recovery");
                if(op.shoot()==ShootResult.SUCCESS)next(12);
            }}
            case 8->{if(age>40){mc.options.guiScale().set(3);mc.resizeDisplay();capture="gui-scale-3";next(9);}}
            case 9->{if(age>20){mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.GunRefitScreen(stack));next(10);}}
            case 10->{if(age>20){capture="refit";next(270);}}
            case 270->{if(age==2){mc.options.guiScale().set(2);mc.resizeDisplay();}
                if(age>12){capture="refit-scale-2";next(271);}}
            case 271->{if(age==2){
                double scale=Math.min(mc.getWindow().getGuiScaledWidth()/640.,mc.getWindow().getGuiScaledHeight()/360.);
                double ox=(mc.getWindow().getGuiScaledWidth()-640*scale)/2,oy=(mc.getWindow().getGuiScaledHeight()-360*scale)/2;
                check(mc.screen.mouseDragged(ox+465*scale,oy+150*scale,0,150*scale,0),"actual preview drag accepted");
            }if(age>12){capture="refit-rotated";next(272);}}
            case 272->{if(age==2){mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_R,0,0);mc.options.guiScale().set(3);mc.resizeDisplay();}
                if(age>12)next(11);}
            case 11->{if(age>10){
                mc.setScreen(null);Destiny2Mod.LOGGER.info("RENEGADES_WEAPON_CLIENT_PASS hash={} shots={} phases={}",weapons.get(weapon),shots,phases);
                Files.writeString(mc.gameDirectory.toPath().resolve("renegades-client-receipt.json"),new GsonBuilder().setPrettyPrinting().create().toJson(
                    Map.of("actual_registered_weapons",weapons.subList(0,weapon+1),"synthetic_tuning",false,"frames",evidence,
                        "main_code_source",Destiny2Mod.class.getProtectionDomain().getCodeSource().getLocation().toString(),
                        "combat",combatEvidence,"exotics",exoticEvidence,
                        "exotic_audio",com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics(),
                        "secondary_energy_draws",com.atlanticpho.destiny2mod.client.render.RenegadesEnergyRenderer.secondaryDraws,
                        "scope",Boolean.getBoolean("destiny2mod.renegadesInspectOnly")?
                            "actual packaged selected-weapon scale/inspection run; scale-validation additionally captures first-person, ADS, accepted shot and recovery; native-body-validation checks standing, hip fire, walk and crouch, not ADS/reload body layers; not full combat or exotic acceptance":
                            "native model/action loading, ADS, actual fire, heat three-phase vent, overheat, recovery, HUD/refit, actual projectile hits, reserve payment, stack serialization and identical-copy isolation; additional exotic cases reported separately")));
                if(weapon+1==weapons.size()&&Boolean.getBoolean("destiny2mod.renegadesExoticFxValidation")){
                    mc.player.getInventory().selected=8;mc.player.connection.send(new ServerboundSetCarriedItemPacket(8));next(280);break;
                }
                if(++weapon==weapons.size()){mc.stop();return;}next(0);
            }}
            case 280->{if(age>30){
                var audio=com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics();
                check(((Number)audio.get("loops")).intValue()==0,"stow stops exotic loops");
                check(((Number)audio.get("sessions")).intValue()==0,"stow clears exotic sessions");
                check(((Number)audio.get("stopped_channels_pending")).intValue()==0,"OpenAL stopped channels released");
                Files.writeString(mc.gameDirectory.toPath().resolve("exotic-fx-lifecycle.json"),new GsonBuilder().setPrettyPrinting().create().toJson(audio));
                com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.clear();
                check(((Number)com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics().get("tails")).intValue()==0,"resource reload closes tails");
                Destiny2Mod.LOGGER.info("RENEGADES_EXOTIC_FX_LIFECYCLE_PASS {}",audio);next(281);
            }}
            case 281->{
                ready=false;server(mc,p->{
                    var blade=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_3049715579").value());
                    ((GunItem)blade.getItem()).initializeStoredComponents(blade);ShotContext.ensureWeaponId(blade);
                    blade.set(ModDataComponents.GUN_RESERVE.get(),100);p.getInventory().setItem(0,blade);ready=true;
                });mc.player.getInventory().selected=0;mc.player.connection.send(new ServerboundSetCarriedItemPacket(0));next(282);
            }
            case 282->{if(ready&&age>25){
                var audio=com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics();
                check(((Number)audio.get("loops")).intValue()==1,"one actual held blade hum before resource reload");
                humBeforeReload=((Number)((Map<?,?>)audio.get("openal_playing")).get("3049715579:hum:entry")).longValue();
                ready=false;mc.reloadResourcePacks().whenComplete((unused,error)->{if(error!=null)failure=error.toString();ready=true;});next(283);
            }}
            case 283->{if(ready&&age>25){
                var audio=com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics();
                check(((Number)audio.get("loops")).intValue()==1,"resource reload resumes exactly one held blade hum");
                check(((Number)((Map<?,?>)audio.get("openal_playing")).get("3049715579:hum:entry")).longValue()>humBeforeReload,"new hum reaches actual OpenAL after resource reload");
                mc.player.getInventory().selected=8;mc.player.connection.send(new ServerboundSetCarriedItemPacket(8));next(284);
            }}
            case 284->{if(age>30){
                var audio=com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics();
                check(((Number)audio.get("loops")).intValue()==0&&((Number)audio.get("sessions")).intValue()==0,"stow after actual resource reload closes session");
                check(((Number)audio.get("stopped_channels_pending")).intValue()==0,"reloaded hum releases its actual channel");
                Files.writeString(mc.gameDirectory.toPath().resolve("exotic-fx-resource-reload.json"),new GsonBuilder().setPrettyPrinting().create().toJson(audio));
                Destiny2Mod.LOGGER.info("RENEGADES_EXOTIC_FX_RELOAD_PASS {}",audio);mc.stop();
            }}
            case 12->{
                ready=false;hitShots=0;targetId=0;
                server(mc,p->{
                    p.server.getWorldData().setDifficulty(net.minecraft.world.Difficulty.NORMAL);
                    var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());
                    target.setNoAi(true);target.setPersistenceRequired();target.setSilent(true);
                    target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(512);
                    target.setHealth(512);target.moveTo(.5,80,-3,0,0);
                    target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                    p.serverLevel().addFreshEntity(target);targetId=target.getId();initialTargetHealth=target.getHealth();targetHealth=initialTargetHealth;
                    initialReserve=AmmoEconomy.count(p.getMainHandItem());ready=true;
                });next(13);
            }
            case 13->{if(ready&&age>50){mc.player.setYRot(180);mc.player.setXRot(0);op.aim(true);next(14);}}
            case 14->{if(age>15){
                boolean luzaku=RenegadesExotics.is(stack,RenegadesExotics.LUZAKU);
                int required=luzaku?15:2;
                if(hitShots<(luzaku?20:5)&&op.shoot()==ShootResult.SUCCESS)hitShots++;
                if(age%5==0)server(mc,p->{var target=p.serverLevel().getEntity(targetId);
                    targetHealth=target instanceof net.minecraft.world.entity.LivingEntity living?living.getHealth():0;});
                if(hitShots>=required&&targetHealth<initialTargetHealth&&(!luzaku||com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(stack).getInt("renegades_healing")>=75)){
                    check(initialTargetHealth-targetHealth>0,"actual target accepted damage");
                    hitHealthBefore=initialTargetHealth;hitHealthAfter=targetHealth;
                    capture="actual-hit";op.aim(false);next(luzaku?19:RenegadesExotics.is(stack,RenegadesExotics.HEIRLOOM)?30:15);
                }
                if(hitShots>=5&&age>250)check(targetHealth<initialTargetHealth,"actual shots must hit target");
            }}
            case 15->{
                ready=false;server(mc,p->{
                    var original=p.getMainHandItem();var heat=HeatWeapons.state(original);
                    if(HeatWeapons.isHeat(original))check(AmmoEconomy.infinite(GunDataAccess.ammoType(original))
                        ?AmmoEconomy.count(original)==Integer.MAX_VALUE:AmmoEconomy.count(original)<initialReserve,"accepted shots obey reserve economy");
                    var saved=ItemStack.parse(p.registryAccess(),original.save(p.registryAccess())).orElseThrow();
                    check(HeatWeapons.state(saved).equals(heat),"actual component save/load preserves heat and phase");
                    check(ShotContext.weaponId(saved).equals(instance),"serialized weapon keeps its identity");
                    var second=original.copy();second.remove(ModDataComponents.WEAPON_INSTANCE_ID.get());
                    second.remove(ModDataComponents.GUN_HEAT.get());second.remove(ModDataComponents.PERK_ACTIVE.get());
                    ShotContext.ensureWeaponId(second);second.set(ModDataComponents.GUN_RESERVE.get(),500);
                    ((GunItem)second.getItem()).setCurrentAmmoCount(second,GunDataAccess.magazineSize(second));
                    check(!ShotContext.weaponId(second).equals(instance),"identical copies retain separate identities");
                    p.getInventory().setItem(1,second);p.inventoryMenu.broadcastChanges();ready=true;
                });next(16);
            }
            case 16->{if(ready&&age>15){mc.player.getInventory().selected=1;mc.player.connection.send(new ServerboundSetCarriedItemPacket(1));next(17);}}
            case 17->{if(age>40){
                check(!ShotContext.weaponId(stack).equals(instance),"actually switched to distinct same-model gun");
                if(HeatWeapons.isHeat(stack))check(HeatWeapons.state(stack).heat()==0,"second copy does not inherit heat");
                if(op.shoot()==ShootResult.SUCCESS){capture="second-copy-fire";next(18);}
            }}
            case 18->{if(age>20){
                if(HeatWeapons.isHeat(stack))check(HeatWeapons.state(stack).heat()>0,"second copy acquired its own heat");
                combatEvidence.add(Map.of("inventory_hash",weapons.get(weapon),"client_shots",hitShots,
                    "target_health_before",hitHealthBefore,"target_health_after",hitHealthAfter,
                    "save_load",true,"identical_copy_isolation",true,"exotic_workflow_passed",exoticPassed));
                server(mc,p->{var target=p.serverLevel().getEntity(targetId);if(target!=null)target.discard();});
                mc.player.getInventory().selected=0;mc.player.connection.send(new ServerboundSetCarriedItemPacket(0));next(8);
            }}
            case 19->{
                ready=false;heals=0;exoticPassed=false;server(mc,p->{
                    var previous=p.serverLevel().getEntity(targetId);if(previous!=null)previous.discard();
                    var ally=net.minecraft.world.entity.EntityType.WOLF.create(p.serverLevel());
                    ally.setOwnerUUID(p.getUUID());ally.setTame(true,false);ally.setNoAi(true);ally.setPersistenceRequired();
                    ally.moveTo(.5,80,-3,0,0);ally.setHealth(1);p.serverLevel().addFreshEntity(ally);allyId=ally.getId();ready=true;
                });next(20);
            }
            case 20->{if(ready&&age>30){mc.player.setXRot(17);next(21);}}
            case 21->{if(age>8){
                var target=RenegadesExotics.healingTarget(mc.player,stack);
                if(target!=null&&age%8==0&&op.shoot()==ShootResult.SUCCESS)heals++;
                if(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(stack).getLong("renegades_luzaku_boost")>mc.level.getGameTime()&&age>35){ready=false;server(mc,p->{
                    var ally=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(allyId);
                    var active=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(p.getMainHandItem());
                    check(ally!=null&&ally.getHealth()>ally.getMaxHealth()*.8f,"real hip-fire heals wounded ally: "+(ally==null?"missing":ally.getHealth()+" / "+ally.getMaxHealth())+" heals="+heals+" state="+active);
                    check(active.getLong("renegades_luzaku_boost")>p.level().getGameTime(),"rapid healing grants timed damage buff");
                    check(RenegadesExotics.effects(p).threadlings()>=3,"rapid healing creates three threadlings");
                    check(((GunItem)stack.getItem()).getCurrentAmmoCount(p.getMainHandItem())==GunDataAccess.magazineSize(p.getMainHandItem()),"heal refills magazine from reserve");
                    ready=true;
                });capture="luzaku-heal-and-threadlings";next(22);}
            }}
            case 22->{if(ready&&age>130){
                ready=false;server(mc,p->{
                    var ally=p.serverLevel().getEntity(allyId);if(ally!=null)ally.discard();
                    var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);
                    target.moveTo(.5,80,-3,0,0);target.setHealth(1);
                    target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                    p.serverLevel().addFreshEntity(target);targetId=target.getId();ready=true;
                });mc.player.setXRot(0);op.aim(true);next(23);
            }}
            case 23->{if(ready&&age>25){
                if(op.shoot()==ShootResult.SUCCESS)next(24);
            }}
            case 24->{if(age>15){ready=false;server(mc,p->{
                check(RenegadesExotics.effects(p).nests()==1,"actual weapon final blow creates one nest");
                exoticPassed=true;ready=true;
            });capture="luzaku-nest";next(25);}}
            case 25->{if(ready&&age>20){
                check(exoticPassed,"Luzaku intrinsic client workflow");ready=false;server(mc,p->{
                    var weak=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());weak.setNoAi(true);weak.moveTo(.5,80,-3,0,0);weak.setHealth(1);
                    weak.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                    p.serverLevel().addFreshEntity(weak);allyId=weak.getId();
                    var receiver=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());receiver.setNoAi(true);receiver.moveTo(2.5,80,-4,0,0);
                    receiver.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                    p.serverLevel().addFreshEntity(receiver);targetId=receiver.getId();initialTargetHealth=receiver.getHealth();ready=true;
                });next(26);
            }}
            case 26->{if(ready&&age>15&&op.shoot()==ShootResult.SUCCESS)next(27);}
            case 27->{if(age>45){ready=false;server(mc,p->{
                var weak=p.serverLevel().getEntity(allyId);var receiver=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(targetId);
                check(weak==null||!weak.isAlive(),"actual second final blow near existing nest");
                check(RenegadesExotics.effects(p).nests()==1,"nearby final blow does not create a duplicate nest");
                check(receiver!=null&&receiver.getHealth()<initialTargetHealth,"spawned threadlings seek and damage a separate enemy");
                ready=true;
            });capture="luzaku-nest-threadling-hit";next(28);}}
            case 28->{if(ready&&age>210){ready=false;server(mc,p->{
                check(RenegadesExotics.effects(p).nests()==0,"nest lifetime expires");
                check(RenegadesExotics.damageMultiplier(p.getMainHandItem(),p.level().getGameTime())==1,"rapid healing buff expires");ready=true;
            });next(29);}}
            case 29->{if(ready){exoticEvidence.add(Map.of("weapon","luzaku","actual_healing",true,"rapid_heal_buff",true,"magazine_refill",true,"three_threadlings",true,"nest_kill",true,"near_nest_kill",true,"threadling_damage",true,"expiry",true));op.aim(false);next(Boolean.getBoolean("destiny2mod.renegadesExoticFxValidation")?290:15);}}
            case 290->{
                soundBurstShots=0;
                var previous=(Map<?,?>)com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics().get("played");
                insideTailBefore=previous.containsKey("4284533075:firing_inside:exit")?((Number)previous.get("4284533075:firing_inside:exit")).longValue():0;
                ready=false;server(mc,p->{
                    for(int x=-3;x<=3;x++)for(int y=80;y<=84;y++)for(int z=-3;z<=3;z++)
                        if(y==84||x==-3||x==3||z==-3||z==3)p.serverLevel().setBlockAndUpdate(new BlockPos(x,y,z),Blocks.SMOOTH_STONE.defaultBlockState());
                    ready=true;
                });next(291);
            }
            case 291->{if(ready&&age>20){
                check(com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.enclosed(mc.player),"actual room selects inside audio");
                var played=(Map<?,?>)com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics().get("played");
                long tails=played.containsKey("4284533075:firing_inside:exit")?((Number)played.get("4284533075:firing_inside:exit")).longValue():0;
                check(tails==insideTailBefore,"continuous actual fire must not emit stop tails between shots");
                if(op.shoot()==ShootResult.SUCCESS&&++soundBurstShots>=10){capture="luzaku-inside-audio";next(292);}
            }}
            case 292->{if(age>30){
                var audio=com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics();
                var playing=(Map<?,?>)audio.get("openal_playing");
                check(playing.containsKey("4284533075:firing_inside:exit"),"inside native tail reaches OpenAL");
                check(playing.containsKey("4284533075:firing_outside:exit"),"outside native tail reaches OpenAL");
                var environmentProof=new LinkedHashMap<String,Object>(audio);
                environmentProof.put("continuous_burst_accepted_shots",soundBurstShots);environmentProof.put("no_mid_burst_tails",true);
                Files.writeString(mc.gameDirectory.toPath().resolve("exotic-fx-environment.json"),new GsonBuilder().setPrettyPrinting().create().toJson(environmentProof));
                ready=false;server(mc,p->{
                    for(int x=-3;x<=3;x++)for(int y=80;y<=84;y++)for(int z=-3;z<=3;z++)
                        if(y==84||x==-3||x==3||z==-3||z==3)p.serverLevel().setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
                    ready=true;
                });next(293);
            }}
            case 293->{if(ready&&age>20){
                check(!com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.enclosed(mc.player),"room removal restores outside audio");next(15);
            }}
            case 30->{chargeTier=0;chargeTicks=0;op.aim(false);op.reload();next(31);}
            case 31->{if(age>60&&!state.venting()){
                mc.player.setYRot(180);mc.player.setXRot(-25);op.aim(chargeTier>0);chargeTicks=0;next(32);
            }}
            case 32->{
                if(chargeTier==0||RenegadesExotics.heirloomTier(RenegadesExotics.aimCharge(stack))>=chargeTier){
                    if(chargeTier>0)check(RenegadesExotics.heirloomTier(RenegadesExotics.aimCharge(stack))==chargeTier,"requested ADS charge tier before discharge");
                    ballistics=null;
                    if(op.shoot()==ShootResult.SUCCESS){capture="heirloom-tier-"+chargeTier;next(33);}
                }
            }
            case 33->{
                if(age<=10)server(mc,p->{for(var e:p.serverLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.MountaintopGrenade.class,p.getBoundingBox().inflate(50)))
                    if(e.gunId().getPath().equals(slug())&&e.getOwner()==p)ballistics=e.ballistics();});
                if(ballistics!=null&&age>12){
                    check(ballistics.heirloomTier()==chargeTier,"server projectile snapshots the requested ADS tier");
                    if(chargeTier==0){baselineDamage=ballistics.directDamage();baselineRadius=ballistics.radius();}
                    check(Math.abs(ballistics.directDamage()/baselineDamage-RenegadesExotics.heirloomDamage(chargeTier))<.0001,"actual charged projectile damage");
                    check(Math.abs(ballistics.radius()-RenegadesExotics.heirloomRadius(chargeTier,baselineRadius))<.0001,"actual charged projectile radius");
                    check(RenegadesExotics.aimCharge(stack)<.5,"next shot consumes ADS charge");
                    exoticEvidence.add(Map.of("weapon","heirloom","tier",chargeTier,"direct_damage",ballistics.directDamage(),"blast_radius",ballistics.radius()));
                    op.aim(false);op.reload();if(++chargeTier>3){exoticPassed=true;next(34);}else next(31);
                }
            }
            case 34->{if(age>70&&!state.venting()){
                check(com.atlanticpho.destiny2mod.client.render.RenegadesEnergyRenderer.boltDraws>0,"actual bolt rendered in client");
                op.aim(true);next(35);
            }}
            case 35->{if(RenegadesExotics.aimCharge(stack)>=.5){op.aim(false);next(36);}}
            case 36->{if(age>15){check(RenegadesExotics.aimCharge(stack)==0,"ADS cancel discards unspent charge");mc.player.setXRot(0);op.reload();next(37);}}
            case 37->{if(age>70&&!state.venting()){
                ready=false;server(mc,p->{
                    var old=p.serverLevel().getEntity(targetId);if(old!=null)old.discard();
                    for(int i=0;i<3;i++){
                        var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);target.setNoGravity(true);
                        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(512);target.setHealth(512);
                        target.moveTo(.5+(i==0?0:i==1?3:5),80,-4,0,0);
                        target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));p.serverLevel().addFreshEntity(target);
                        if(i==0){targetId=target.getId();initialTargetHealth=target.getHealth();}else if(i==1){allyId=target.getId();blastNearHealth=target.getHealth();}else{outsideId=target.getId();blastOutsideHealth=target.getHealth();}
                    }ready=true;
                });op.aim(true);next(38);
            }}
            case 38->{if(ready&&RenegadesExotics.aimCharge(stack)>=1&&op.shoot()==ShootResult.SUCCESS){capture="heirloom-full-charge-impact";next(39);}}
            case 39->{if(age>25){ready=false;server(mc,p->{
                var direct=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(targetId);
                var near=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(allyId);
                var far=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(outsideId);
                check(direct.getHealth()<initialTargetHealth&&near.getHealth()<blastNearHealth,"charged explosion damages direct and nearby targets: "+direct.getHealth()+"/"+initialTargetHealth+", "+near.getHealth()+"/"+blastNearHealth);
                check(far.getHealth()==blastOutsideHealth,"charged explosion respects outer radius: direct="+direct.getHealth()+" @"+direct.position()+", near="+near.getHealth()+" @"+near.position()+", far="+far.getHealth()+"/"+blastOutsideHealth+" @"+far.position()+", radius="+baselineRadius*1.6);
                check(direct.getPersistentData().getLong("renegades_stagger_immune")>p.level().getGameTime(),"actual explosive impact triggers stagger and immunity clock");
                exoticEvidence.add(Map.of("weapon","heirloom","actual_direct_health",direct.getHealth(),"actual_near_health",near.getHealth(),"outside_health",far.getHealth(),"stagger",true));
                near.discard();far.discard();ready=true;
            });next(40);}}
            case 40->{if(ready){op.aim(false);next(15);}}
            case 400->{if(age>(actionNumber==0?25:3)){
                check(SourceSwordCombat.profile(stack).actions.keySet().containsAll(List.of("light_1","light_2","light_3","heavy")),"Sullen owned attack set registered");
                ready=false;server(mc,p->{p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();sweepTarget(p,actionNumber<3?"light_"+(actionNumber+1):"heavy");ready=true;});next(401);
            }}
            case 401->{if(ready&&age>5){if(actionNumber<3)mc.options.keyAttack.setDown(true);else mc.options.keyUse.setDown(true);next(402);}}
            case 402->{
                if(age==3){mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);}
                if(age==8){capture=actionNumber<3?"sullen-light-"+(actionNumber+1):"sullen-heavy";}
                if(age>32){ready=false;server(mc,p->{
                    var target=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(targetId);
                    check(target!=null&&target.getHealth()<initialTargetHealth,"Sullen actual source sweep hits: "+actionNumber);
                    check(AmmoEconomy.count(p.getMainHandItem())==initialReserve-1,"Sullen heavy-reserve payment");
                    combatEvidence.add(Map.of("inventory_hash",weapons.get(weapon),"action",actionNumber<3?"light_"+(actionNumber+1):"heavy","target_health_before",initialTargetHealth,"target_health_after",target.getHealth(),"reserve_before",initialReserve,"reserve_after",AmmoEconomy.count(p.getMainHandItem())));
                    target.discard();ready=true;
                });next(403);}
            }
            case 403->{if(ready){if(++actionNumber<4)next(400);else{com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(true);next(404);}}}
            case 404->{if(age>12){capture="sullen-guard";ready=false;server(mc,p->{check(SourceSwordCombat.guarding(p),"Sullen actual held guard input");ready=true;});next(405);}}
            case 405->{if(ready&&age>8){com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(false);next(406);}}
            case 406->{if(age>20){ready=false;server(mc,p->{check(!SourceSwordCombat.guarding(p),"Sullen guard release");ready=true;});next(407);}}
            case 407->{if(ready)next(8);}
            case 100->{if(age>35){
                check(com.atlanticpho.destiny2mod.client.render.RenegadesEnergyRenderer.bladeDraws>0,"actual visible blade renderer dispatched");
                check(SourceSwordCombat.profile(stack).actions.size()==9,"all nine owned action clips bound");
                actionNumber=0;next(101);
            }}
            case 101->{
                ready=false;server(mc,p->{
                    p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();
                    var old=p.serverLevel().getEntity(targetId);if(old!=null)old.discard();
                    var profile=SourceSwordCombat.profile(p.getMainHandItem());var action=profile.actions.get("light_"+(actionNumber+1));
                    var contact=action.contacts.get(action.contacts.size()/3);var point=contact.sweep[3];
                    var actor=action.actorTrajectory==null?new double[]{0,0,0}:action.actorTrajectory.sample(contact.timeSeconds);
                    var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);target.setNoGravity(true);
                    target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(512);target.setHealth(512);
                    target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                    target.setPos(p.getX()-point[0]-actor[1],Math.max(80,p.getY()+point[1]-.8+actor[2]),p.getZ()-point[2]-actor[0]);
                    p.serverLevel().addFreshEntity(target);targetId=target.getId();initialTargetHealth=target.getHealth();initialReserve=AmmoEconomy.count(p.getMainHandItem());ready=true;
                });next(102);
            }
            case 102->{if(ready&&age>8){mc.options.keyAttack.setDown(true);next(103);}}
            case 103->{
                if(age==3)mc.options.keyAttack.setDown(false);
                if(age==10)capture="praxic-light-"+(actionNumber+1);
                if(age>28){ready=false;server(mc,p->{
                    var target=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(targetId);
                    check(target!=null&&target.getHealth()<initialTargetHealth,"actual sword sweep deals damage for chain "+actionNumber+": "+(target==null?"missing":target.getHealth())+"/"+initialTargetHealth);
                    check(AmmoEconomy.count(p.getMainHandItem())==initialReserve-1,"light attack pays one special reserve");
                    ready=true;
                });next(104);}
            }
            case 104->{if(ready){if(++actionNumber<3)next(101);else if(airReplay)next(135);else{
                ready=false;server(mc,p->{sweepTarget(p,"heavy");ready=true;});next(138);
            }}}
            case 138->{if(ready&&age>5){mc.options.keyUse.setDown(true);next(105);}}
            case 105->{
                if(age==3)mc.options.keyUse.setDown(false);
                if(age==8){ready=false;server(mc,p->{check(SourceSwordCombat.actionState(p).action().equals("heavy"),"three lights select heavy combo finisher");ready=true;});capture="praxic-heavy-finisher";}
                if(ready&&age>42){ready=false;server(mc,p->{
                    var target=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(targetId);
                    check(target!=null&&target.getHealth()<initialTargetHealth,"ground heavy source sweep actually hits");
                    check(AmmoEconomy.count(p.getMainHandItem())==initialReserve,"owned ground combo finisher has zero additional ammo cost");target.discard();ready=true;
                });next(106);}
            }
            case 106->{if(age>25){ready=false;server(mc,p->{
                var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);target.setNoGravity(true);target.moveTo(p.position().add(p.getLookAngle().scale(4)));target.setHealth(20);
                target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));p.serverLevel().addFreshEntity(target);targetId=target.getId();ready=true;
            });mc.options.keyUse.setDown(true);next(107);}}
            case 107->{if(age==3)mc.options.keyUse.setDown(false);
                if(age==20){ready=false;server(mc,p->{var f=PraxicBladeCombat.flightState(p);check(f.away()&&!f.charged(),"tap launches tracking light blade");
                    var target=p.serverLevel().getEntity(targetId);check(target==null||target instanceof net.minecraft.world.entity.LivingEntity living&&living.getHealth()<20,"tracking blade actually damages the target");ready=true;});capture="praxic-tracking-throw";}
                if(ready&&age>22){mc.options.keyAttack.setDown(true);next(108);}}
            case 108->{if(age==3)mc.options.keyAttack.setDown(false);
                if(age>60){ready=false;server(mc,p->{check(!PraxicBladeCombat.away(p),"attack recalls tracking blade");ready=true;});next(109);}}
            case 109->{if(ready&&age>25){ready=false;server(mc,p->{
                var old=p.serverLevel().getEntity(targetId);if(old!=null)old.discard();
                var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);target.setNoGravity(true);
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(512);target.setHealth(512);
                target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                target.moveTo(p.position().add(p.getLookAngle().scale(4)));p.serverLevel().addFreshEntity(target);
                targetId=target.getId();initialTargetHealth=target.getHealth();ready=true;
            });next(139);}}
            case 139->{if(ready&&age>5){mc.options.keyUse.setDown(true);next(110);}}
            case 110->{if(age==35){ready=false;server(mc,p->{var f=PraxicBladeCombat.flightState(p);check(f.away()&&f.charged()&&!f.returning(),"held heavy sustains charged straight throw");
                    var target=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(targetId);
                    check(target!=null&&target.getHealth()<initialTargetHealth,"charged straight throw actually damages target");target.discard();ready=true;
                });capture="praxic-charged-throw";}
                if(ready&&age>40){mc.options.keyUse.setDown(false);next(111);}}
            case 111->{if(age>65){ready=false;server(mc,p->{check(!PraxicBladeCombat.away(p),"release recalls charged blade");ready=true;});next(112);}}
            case 112->{if(ready){com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(true);next(113);}}
            case 113->{if(age>25){
                ready=false;server(mc,p->{
                    check(SourceSwordCombat.guarding(p),"held guard reaches active state");
                    var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);target.setNoGravity(true);target.moveTo(p.position().add(p.getLookAngle().scale(4)));target.setHealth(20);
                    target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));p.serverLevel().addFreshEntity(target);targetId=target.getId();
                    var arrow=new net.minecraft.world.entity.projectile.Arrow(p.serverLevel(),p.getX(),p.getEyeY(),p.getZ()-2,new ItemStack(net.minecraft.world.item.Items.ARROW),null);
                    arrow.setDeltaMovement(0,0,.45);p.serverLevel().addFreshEntity(arrow);initialTargetHealth=p.getHealth();ready=true;
                });capture="praxic-guard";next(114);
            }}
            case 114->{if(ready&&age>25){ready=false;server(mc,p->{
                var target=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(targetId);
                check(target!=null&&target.getHealth()<20,"incoming arrow reflects toward aimed enemy");
                check(p.getHealth()>=initialTargetHealth,"reflection prevents incoming damage");ready=true;
            });capture="praxic-reflection";next(115);}}
            case 115->{if(ready){com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(false);next(116);}}
            case 116->{if(age>30){ready=false;server(mc,p->{
                var old=p.serverLevel().getEntity(targetId);if(old!=null)old.discard();
                p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();p.setHealth(p.getMaxHealth()-8);initialTargetHealth=p.getHealth();
                var action=SourceSwordCombat.profile(p.getMainHandItem()).actions.get("light_1");var contact=action.contacts.get(action.contacts.size()/3);var point=contact.sweep[3];
                var actor=action.actorTrajectory==null?new double[]{0,0,0}:action.actorTrajectory.sample(contact.timeSeconds);
                for(int i=0;i<3;i++){
                    var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);target.setNoGravity(true);target.setHealth(1);
                    target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                    target.setPos(p.getX()-point[0]-actor[1]+(i-1)*.08,Math.max(80,p.getY()+point[1]-.8+actor[2]),p.getZ()-point[2]-actor[0]);p.serverLevel().addFreshEntity(target);
                }
                // A refill cannot increase the deliberately over-cap setup
                // reserve. Exercise the perk with genuine available capacity.
                p.getMainHandItem().set(ModDataComponents.GUN_RESERVE.get(),Math.max(1,Math.min(20,AmmoEconomy.cap(p.getMainHandItem())/2)));
                p.inventoryMenu.broadcastChanges();
                initialReserve=AmmoEconomy.count(p.getMainHandItem());ready=true;
            });next(117);}}
            case 117->{if(ready&&age>10){mc.options.keyAttack.setDown(true);next(118);}}
            case 118->{if(age==3)mc.options.keyAttack.setDown(false);if(age>40){ready=false;server(mc,p->{
                check(p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION),"three actual rapid sword kills grant regeneration");
                check(AmmoEconomy.count(p.getMainHandItem())==initialReserve,"three kills return one reserve after paying for the swing: before="+initialReserve+", after="+AmmoEconomy.count(p.getMainHandItem())+", cap="+AmmoEconomy.cap(p.getMainHandItem()));
                check(p.getHealth()>initialTargetHealth,"granted regeneration actually heals player");ready=true;
            });capture="praxic-rapid-kill-reward";next(119);}}
            case 119->{if(ready&&age>30){mc.options.keyUse.setDown(true);next(120);}}
            case 120->{if(age>35){ready=false;server(mc,p->{check(PraxicBladeCombat.away(p),"blade launched before stow cleanup");ready=true;});
                mc.options.keyUse.setDown(false);mc.player.getInventory().selected=1;mc.player.connection.send(new ServerboundSetCarriedItemPacket(1));next(121);}}
            case 121->{if(ready&&age>25){ready=false;server(mc,p->{
                check(!PraxicBladeCombat.away(p),"stowing cleans up the actual thrown blade");
                check(!com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(p.getInventory().getItem(0)).getBoolean("renegades_praxic_out"),"stowed original stack clears its flight visibility flag");ready=true;
            });next(122);}}
            case 122->{if(ready){mc.player.getInventory().selected=0;mc.player.connection.send(new ServerboundSetCarriedItemPacket(0));
                exoticPassed=true;exoticEvidence.add(Map.of("weapon","praxic","light_chain",true,"heavy_finisher",true,"tracking_damage",true,"tracking_recall",true,"charged_hold_release",true,"guard_reflection",true,"rapid_kill_ammo_return",true,"regeneration",true,"stow_cleanup",true));
                actionNumber=0;next(Boolean.getBoolean("destiny2mod.renegadesExtraAir")?130:8);}}
            case 130->{if(age>45){
                mc.player.setNoGravity(true);ready=false;
                server(mc,p->{airTarget(p,"air_light_"+(actionNumber+1));ready=true;});next(131);
            }}
            case 131->{if(ready&&age>5){mc.options.keyAttack.setDown(true);next(132);}}
            case 132->{
                if(age==3)mc.options.keyAttack.setDown(false);
                if(age==8){ready=false;server(mc,p->{
                    check(SourceSwordCombat.actionState(p).action().equals("air_light_"+(actionNumber+1)),"actual airborne light action selected");ready=true;
                });capture="praxic-air-light-"+(actionNumber+1);}
                if(ready&&age>25){ready=false;server(mc,p->{
                    var target=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(targetId);
                    check(target!=null&&target.getHealth()<initialTargetHealth,"airborne source sweep actually hits");
                    check(AmmoEconomy.count(p.getMainHandItem())==initialReserve-1,"airborne light pays reserve");ready=true;
                });next(133);}
            }
            case 133->{if(ready){
                if(++actionNumber<2){ready=false;server(mc,p->{airTarget(p,"air_light_2");ready=true;});next(131);}
                else{mc.player.setNoGravity(false);ready=false;server(mc,p->{p.setNoGravity(false);p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();ready=true;});next(134);}
            }}
            case 134->{if(ready&&age>15){airReplay=true;actionNumber=0;next(101);}}
            case 135->{
                if(age==1){mc.player.setNoGravity(true);ready=false;server(mc,p->{airTarget(p,"air_heavy");ready=true;});}
                if(ready&&age>5){mc.options.keyUse.setDown(true);next(136);}
            }
            case 136->{
                if(age==3)mc.options.keyUse.setDown(false);
                if(age==8){ready=false;server(mc,p->{check(SourceSwordCombat.actionState(p).action().equals("air_heavy"),"three-light chain selects authored airborne finisher");ready=true;});capture="praxic-air-heavy";}
                if(ready&&age>40){ready=false;server(mc,p->{
                    var target=(net.minecraft.world.entity.LivingEntity)p.serverLevel().getEntity(targetId);
                    check(target!=null&&target.getHealth()<initialTargetHealth,"airborne heavy source sweep actually hits");
                    check(AmmoEconomy.count(p.getMainHandItem())<initialReserve,"airborne heavy pays reserve");
                    target.discard();p.setNoGravity(false);p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();ready=true;
                });next(137);}
            }
            case 137->{if(ready){mc.player.setNoGravity(false);airReplay=false;
                exoticEvidence.add(Map.of("weapon","praxic","air_light_1",true,"air_light_2",true,"air_heavy",true,"airborne_actual_damage",true));next(8);}}
        }
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event) throws Exception {
        if(!enabled())return;var mc=Minecraft.getInstance();
        if(mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen)
            for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.Button button
                &&button.getMessage().getString().equals("I know what I'm doing!")){button.onPress();break;}
        if(stage==320&&mc.player!=null)RenegadesHeldContinuityProbe.frame(mc);
        if(stage==340&&mc.player!=null)RenegadesFirstPersonProbe.frame(mc);
        if(capture==null)return;check(org.lwjgl.opengl.GL11.glGetError()==0,"actual render GL state");
        var name=capture;capture=null;var path=mc.gameDirectory.toPath().resolve("screenshots/"+slug()+"-"+name+".png");Files.createDirectories(path.getParent());
        try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(path);}
        var stack=mc.player.getMainHandItem();var machine=TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine();
        var row=new LinkedHashMap<String,Object>();row.put("inventory_hash",weapons.get(weapon));row.put("stage",name);
        row.put("heat",HeatWeapons.state(stack));if(machine instanceof NativeSourceStateMachine nativeGun){row.put("animation_heat_stage",nativeGun.currentHeatStage());row.put("confirmed_local_shots",nativeGun.confirmedLocalShots);}
        row.put("gui_scale",mc.getWindow().getGuiScale());row.put("screenshot",path.toAbsolutePath().toString());
        row.put("native_body",com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.diagnostic(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false)));
        row.put("owned_grip_draws",com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.ownedGripDraws);
        row.put("owned_grip_error",com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.lastGripError);
        row.put("owned_support_fits",com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.supportFits);
        row.put("owned_support_error_pixels",com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.lastSupportError);
        row.put("owned_support_shift_pixels",com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.lastSupportShift);
        if(Boolean.getBoolean("destiny2mod.renegadesNativeBodyValidation")&&(name.startsWith("world-scale-")||name.startsWith("native-body-"))&&!(stack.getItem() instanceof SourceSwordItem)){
            check(Boolean.TRUE.equals(com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.diagnostic(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false)).get("native_base_selected")),"actual native body presentation selected");
            check(com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.lastOwnedGripGun.equals("destiny2_gunpack:"+slug()),"this weapon actually used the native body grip");
            check(com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.lastGripError<1e-5,"owned grip coincides with articulated MC palm");
            var left=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.current(mc.player,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.View.THIRD_PERSON,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.LEFT_HAND).orElseThrow();
            check(com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.renderedSupportFrame==left.frame(),"support and left palm were rendered in the same main-camera frame");
            var support=com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.renderedSupportCamera;
            double error=left.cameraPosition().distanceTo(new net.minecraft.world.phys.Vec3(support.x,support.y,support.z));
            row.put("rendered_support_error_blocks",error);
            row.put("rendered_support_camera",List.of(support.x,support.y,support.z));
            var right=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.current(mc.player,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.View.THIRD_PERSON,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.RIGHT_HAND).orElseThrow();
            check(right.frame()==left.frame(),"both palms were rendered in the same main-camera frame");
            var grip=com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.renderedGripCamera;
            double gripError=right.cameraPosition().distanceTo(new net.minecraft.world.phys.Vec3(grip.x,grip.y,grip.z));
            row.put("rendered_grip_error_blocks",gripError);
            row.put("rendered_grip_camera",List.of(grip.x,grip.y,grip.z));
            for(var socket:List.of(com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.LEFT_HAND,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.RIGHT_HAND,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.LEFT_SHOULDER,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.Socket.RIGHT_SHOULDER)){
                var point=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.current(mc.player,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.View.THIRD_PERSON,socket).orElseThrow().cameraPosition();
                row.put(socket.toString(),List.of(point.x,point.y,point.z));
            }
            var sample=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false));
            row.put("sampled_pose",com.atlanticpho.destiny2mod.client.animation.GuardianPoseComposition.snapshot(sample.clip(),sample.time()));
            Files.writeString(mc.gameDirectory.toPath().resolve("support-last-frame.json"),new GsonBuilder().setPrettyPrinting().create().toJson(row));
            check(error<.005,"actual rendered left palm meets owned support: "+error);
            check(gripError<.005,"actual rendered right palm meets owned grip: "+gripError);
        }
        row.put("rendered_muzzle",com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture.diagnostic());
        if(Boolean.getBoolean("destiny2mod.renegadesScaleValidation")&&name.startsWith("world-scale-")&&!(stack.getItem() instanceof SourceSwordItem))
            check(com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture.diagnostic().startsWith("third_person_rendered:"),"scaled third-person muzzle admitted by server bounds");
        row.put("exotic_audio",com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.diagnostics());
        row.put("secondary_energy_draws",com.atlanticpho.destiny2mod.client.render.RenegadesEnergyRenderer.secondaryDraws);
        if(Boolean.getBoolean("destiny2mod.renegadesThermalBodyValidation")){
            row.put("thermal_material_bound",thermalBody);row.put("thermal_motion_bound",thermalParts);
            row.put("thermal_world_scale",com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.thermalWorldScale);
            row.put("thermal_part_opening",com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.lastOpening);
            row.put("thermal_part_displacement_pixels",com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.lastDisplacement);
            row.put("thermal_material_draws",com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.thermalDraws);
            if(Boolean.getBoolean("destiny2mod.renegadesThermalIrisValidation")){
                var atlas=com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas.snapshotForTest();
                check(!Boolean.TRUE.equals(atlas.get("failed")),"actual Iris thermal producer healthy");row.put("iris_thermal_atlas",atlas);
            }
        }
        row.put("aim_progress",IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(true)));
        if(name.equals("ads")){
            var set=TimelessAPI.getGunDisplay(stack).orElseThrow().getCrosshairs();
            var style=set==null?null:set.select(false,1);
            int layers=style==null?0:style.layers.size();
            check(weapons.get(weapon).equals("2819552809")||layers>0,"owned ADS reticle installed");
            check(layers==0||reticleDraws>0,"owned ADS reticle submitted through the actual GL renderer");
            row.put("reticle_layers",layers);row.put("reticle_gl_draws",reticleDraws);
        }
        evidence.add(row);
    }
    private static void airTarget(ServerPlayer p,String key){
        p.setNoGravity(true);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.connection.teleport(.5,82,.5,180,0);p.connection.resetPosition();p.setOnGround(false);
        sweepTarget(p,key);
    }
    private static void sweepTarget(ServerPlayer p,String key){
        var old=p.serverLevel().getEntity(targetId);if(old!=null)old.discard();
        var action=SourceSwordCombat.profile(p.getMainHandItem()).actions.get(key);var contact=action.contacts.get(action.contacts.size()/3);var point=contact.sweep[3];
        var actor=action.actorTrajectory==null?new double[]{0,0,0}:action.actorTrajectory.sample(contact.timeSeconds);
        var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);target.setNoGravity(true);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(512);target.setHealth(512);
        target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
        target.setPos(p.getX()-point[0]-actor[1],Math.max(80,p.getY()+point[1]-.8+actor[2]),p.getZ()-point[2]-actor[0]);
        p.serverLevel().addFreshEntity(target);targetId=target.getId();initialTargetHealth=target.getHealth();initialReserve=AmmoEconomy.count(p.getMainHandItem());
    }
    /** Observer camera only: the real player, held item and body pose are untouched. */
    @SubscribeEvent public static void scaleCamera(ViewportEvent.ComputeCameraAngles event) throws Exception {
        if(!enabled()||!sizeCamera)return;var mc=Minecraft.getInstance();if(mc.player==null)return;
        float yaw=mc.player.getYRot()+sizeCameraYaw,pitch=8;double y=Math.toRadians(yaw),p=Math.toRadians(pitch),distance=3.8;
        var target=mc.player.position().add(0,1.0,0);
        if(Boolean.getBoolean("destiny2mod.renegadesRotorDetail")&&stage==320){
            mc.options.fov().set(30);distance=2.2;target=mc.player.position().add(0,1.32,-.5);
        }
        var position=net.minecraft.client.Camera.class.getDeclaredMethod("setPosition",double.class,double.class,double.class);
        position.setAccessible(true);position.invoke(event.getCamera(),target.x+Math.sin(y)*Math.cos(p)*distance,
            target.y+Math.sin(p)*distance,target.z-Math.cos(y)*Math.cos(p)*distance);
        event.setYaw(yaw);event.setPitch(pitch);
    }
    private RenegadesClientValidation(){}
}
