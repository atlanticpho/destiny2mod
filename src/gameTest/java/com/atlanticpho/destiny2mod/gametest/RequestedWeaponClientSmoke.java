package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture;
import com.atlanticpho.destiny2mod.client.sound.NativeSustainedAudio;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.nio.file.*;
import java.util.*;

/** Actual installed source ITEMs, real held/released input, source clips and audio lifecycle. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class RequestedWeaponClientSmoke {
    private static final String[] GUNS=System.getProperty("destiny2mod.sourceSmokeWeapon","weapon_1345867570,weapon_4103414242,weapon_1363238943,weapon_814876685,weapon_3260753130,weapon_720351794,weapon_3354242550").split(",");
    private static int index=-1,tick,wait,shots;private static volatile boolean equipped;
    private static boolean fireSeen;private static Set<String> fireClips=Set.of();
    private static long firstInterval,spunInterval,spunMillis;
    private static boolean sustained,bowCharge;
    private static int grainVoices;
    private static long grainStart;
    private static long hipChargeStart,adsChargeStart,hipChargePoses,adsChargePoses;
    private static float hipChargePhase,adsChargePhase;
    private static boolean hipChargeReleased,adsChargeReleased;
    private static long[] soundStart;private static final JsonArray report=new JsonArray();
    private static boolean active(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&"requested_batch".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    @SubscribeEvent public static void shot(com.atlanticpho.destiny2mod.api.event.common.GunFireEvent e){
        if(active()&&e.getLogicalSide()==net.neoforged.fml.LogicalSide.CLIENT&&e.getShooter()==Minecraft.getInstance().player)shots++;
    }
    @SubscribeEvent public static void frame(net.neoforged.neoforge.client.event.RenderFrameEvent.Post e){
        var mc=Minecraft.getInstance();if(!active()||!equipped||mc.player==null||tick<70)return;
        var display=TimelessAPI.getGunDisplay(mc.player.getMainHandItem());if(display.isEmpty())return;
        var runner=display.get().getAnimationStateMachine().getAnimationController().getAnimation(0);
        while(runner!=null&&runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
        fireSeen|=runner!=null&&fireClips.contains(runner.getAnimation().name);
    }
    private static com.atlanticpho.destiny2mod.client.animation.statemachine.NativeChargeControls charge(Minecraft mc){
        var machine=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
        if(!(machine instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine nativeMachine)
                ||nativeMachine.chargeController()==null)throw new AssertionError("Source bow charge compositor missing: "+GUNS[index]);
        return nativeMachine.chargeController();
    }
    private static void capture(Minecraft mc,String phase){
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            var dir=mc.gameDirectory.toPath().resolve("screenshots/requested-batch");Files.createDirectories(dir);
            image.writeToFile(dir.resolve(GUNS[index]+"-"+phase+".png"));
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    static void tick(Minecraft mc){
        mc.player.getInventory().selected=0;
        if(index<0||tick==280){
            mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
            if(++index==GUNS.length){
                try{Files.writeString(mc.gameDirectory.toPath().resolve("requested-batch-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}
                catch(Exception e){throw new IllegalStateException(e);}
                Destiny2Mod.LOGGER.info("[RequestedBatch] PASS {} real ITEM input cases",report.size());mc.stop();return;
            }
            tick=wait=shots=0;firstInterval=spunInterval=spunMillis=0;bowCharge=false;hipChargeStart=adsChargeStart=hipChargePoses=adsChargePoses=0;hipChargePhase=adsChargePhase=0;hipChargeReleased=adsChargeReleased=false;fireSeen=equipped=false;soundStart=NativeSustainedAudio.counters();
            grainStart=NativeSustainedAudio.grainCount();grainVoices=0;
            var clips=new HashSet<String>();
            try(var resource=mc.getResourceManager().openAsReader(ResourceLocation.parse("destiny2_gunpack:native/"+GUNS[index]+"_runtime.json"))){
                var runtime=JsonParser.parseReader(resource).getAsJsonObject();
                for(var action:runtime.getAsJsonObject("action_evidence").entrySet())if(action.getValue().getAsJsonObject().get("action").getAsString().equals("fire"))
                    for(var candidate:action.getValue().getAsJsonObject().getAsJsonArray("candidates"))clips.add("native."+candidate.getAsJsonObject().get("clip").getAsString().toLowerCase(Locale.ROOT));
                if(runtime.has("mc_ads_fire_clips"))runtime.getAsJsonObject("mc_ads_fire_clips").entrySet().forEach(e->clips.add(e.getValue().getAsString()));
            }catch(Exception e){throw new IllegalStateException(e);}fireClips=Set.copyOf(clips);
            try(var resource=mc.getResourceManager().openAsReader(ResourceLocation.parse("destiny2_gunpack:native/"+GUNS[index]+"_audio_runtime.json"))){
                var audio=JsonParser.parseReader(resource).getAsJsonObject();sustained=audio.has("sustained");
                if(sustained){var local=audio.getAsJsonObject("sustained").getAsJsonObject("local");
                    if(local.has("grains"))grainVoices=local.getAsJsonArray("grains").size();}
            }catch(Exception e){throw new IllegalStateException(e);}
            var uuid=mc.player.getUUID();String slug=GUNS[index];
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());
                ((GunItem)stack.getItem()).initializeStoredComponents(stack);
                com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                stack.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));
                p.getInventory().setItem(0,stack);p.getInventory().selected=0;p.teleportTo(p.serverLevel(),0,80,4,180,0);p.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped||!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(GUNS[index]).value())){if(++wait>1200)throw new AssertionError("Requested ITEM equip timeout");return;}
        tick++;
        if(Boolean.getBoolean("destiny2mod.sourceMaterialDeliveryWitness")&&GUNS[index].equals("weapon_3354242550")&&tick>=105&&tick<130)
            mc.player.turn(5,1); // Actual look input; material values are only observed.
        BowHandClientProbe.tick(tick);
        if(tick==70){
            var stack=mc.player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);
            bowCharge=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData().getSourceBow()!=null;
            JsonObject bowRig=null;
            if(bowCharge)try(var reader=mc.getResourceManager().openAsReader(ResourceLocation.parse("destiny2_gunpack:native/"+GUNS[index]+"_runtime.json"))){
                bowRig=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("source_charge_controls").getAsJsonObject("weapon_rig");
            }catch(Exception e){throw new IllegalStateException(e);}
            BowHandClientProbe.reset(bowCharge,bowRig);
            com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.resetBowMipSamplesForTest();
            if(bowCharge)hipChargeStart=charge(mc).poseEvaluations();
        }
        if(bowCharge){
            if(tick==135){hipChargePhase=charge(mc).phase();hipChargePoses=charge(mc).poseEvaluations()-hipChargeStart;
                if(hipChargePhase<=0||hipChargePoses<=0)throw new AssertionError("Held hip bow did not sample its original charge layer: "+GUNS[index]);}
            if(tick==150){hipChargeReleased=charge(mc).phase()==0;if(!hipChargeReleased)throw new AssertionError("Hip charge retained after release: "+GUNS[index]);}
            if(tick==195)adsChargeStart=charge(mc).poseEvaluations();
            if(tick==245){adsChargePhase=charge(mc).phase();adsChargePoses=charge(mc).poseEvaluations()-adsChargeStart;
                if(adsChargePhase<=0||adsChargePoses<=0)throw new AssertionError("Held ADS bow did not sample its original charge layer: "+GUNS[index]);}
            if(tick==265){adsChargeReleased=charge(mc).phase()==0;if(!adsChargeReleased)throw new AssertionError("ADS charge retained after release: "+GUNS[index]);}
        }
        if(tick==80||tick==135){
            var stack=mc.player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
            var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
            if(data.getSpinUp()!=null){
                long interval=data.getShootInterval(mc.player,gun.getFireMode(stack));
                if(tick==80)firstInterval=interval;
                else{spunInterval=interval;spunMillis=mc.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get());}
            }
        }
        mc.options.keyUse.setDown(tick>=165&&tick<260);
        mc.options.keyAttack.setDown(tick>=80&&tick<140||tick>=195&&tick<255);
        if(tick==65||tick==185){
            var muzzle=ProjectileMuzzleCapture.forShot(mc.player.getMainHandItem());
            if(!com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.valid(muzzle))throw new AssertionError("Requested model has no rendered muzzle: "+GUNS[index]+" "+ProjectileMuzzleCapture.diagnostic());
            float aim=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player).getSynAimingProgress();
            if(tick==185&&aim<.9f||tick==65&&aim>.1f)throw new AssertionError("Requested synchronized hip/ADS state failed: "+GUNS[index]+" aim="+aim);
        }
        if(tick==60)capture(mc,"hip");if(tick==135)capture(mc,"held");if(tick==185)capture(mc,"ads");if(tick==225)capture(mc,"ads-held");if(tick==265)capture(mc,"released");
        if(tick==275){
            if(shots<2||!fireSeen)throw new AssertionError("Requested input/source fire failed "+GUNS[index]+" shots="+shots+" source="+fireSeen);
            var sounds=NativeSustainedAudio.counters();
            if(sustained&&(sounds[0]-soundStart[0]<2||sounds[1]-soundStart[1]<2||sounds[2]-soundStart[2]<2||sounds[3]!=0))
                throw new AssertionError("Original sustain audio did not start/refresh/stop twice: "+GUNS[index]+" "+Arrays.toString(sounds));
            var row=new JsonObject();row.addProperty("weapon",GUNS[index]);row.addProperty("real_client_shots",shots);row.addProperty("owned_fire_clip",fireSeen);
            if(grainVoices>0){long grains=NativeSustainedAudio.grainCount()-grainStart;
                if(grains!=(long)shots*grainVoices)throw new AssertionError("Original TriggerRate grain cadence detached from accepted shots: "+grains+" shots="+shots+" voices="+grainVoices);
                row.addProperty("original_trigger_rate_grains",grains);row.addProperty("grain_round_cadence",true);}
            if(bowCharge){
                row.add("actual_bow_hand_consumer",BowHandClientProbe.result());
                var materialStats=com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.bowMipSamplesForTest();
                try(var reader=mc.getResourceManager().openAsReader(ResourceLocation.parse("destiny2_gunpack:native/"+GUNS[index]+"_lens.json"))){
                    for(var element:JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("layers")){
                        var layer=element.getAsJsonObject();if(!layer.has("gear_variant"))continue;
                        int variant=layer.get("gear_variant").getAsInt();if(variant!=47&&variant!=48&&variant!=49&&variant!=52&&variant!=53&&variant!=54&&variant!=55)continue;
                        var samples=materialStats.get(variant);
                        if(samples==null||samples.get("draws")==0||samples.get("depth_samples")==0||(variant!=47&&variant!=49&&!samples.get("draws").equals(samples.get("query_shader_draws"))))
                            throw new AssertionError("Native bow dependent mip shader did not produce real fragments: "+GUNS[index]+" variant="+variant+" "+samples);
                        if(samples.get("actual_fbo_pixel_probes")==0||samples.get("changed_rgb_pixels")==0)
                            throw new AssertionError("Native bow source layer changed no actual HDR RGB pixels: "+GUNS[index]+" variant="+variant+" "+samples);
                    }
                }catch(java.io.IOException e){throw new IllegalStateException(e);}
                row.add("actual_bow_dependent_mip_materials",new Gson().toJsonTree(materialStats));
                row.addProperty("original_hip_charge_pose_evaluations",hipChargePoses);row.addProperty("original_ads_charge_pose_evaluations",adsChargePoses);
                row.addProperty("hip_charge_phase",hipChargePhase);row.addProperty("ads_charge_phase",adsChargePhase);
                row.addProperty("hip_release_cleared_phase",hipChargeReleased);row.addProperty("ads_release_cleared_phase",adsChargeReleased);
            }
            if(firstInterval>0){
                if(spunInterval>=firstInterval*.6||spunMillis<1300)throw new AssertionError("Sustained fire never accelerated: "+firstInterval+" -> "+spunInterval+" spin="+spunMillis);
                row.addProperty("spin_initial_interval_ms",firstInterval);row.addProperty("spin_sustained_interval_ms",spunInterval);row.addProperty("spin_elapsed_ms",spunMillis);
            }
            SourceMaterialDeliveryWitness.finish(row);
            row.addProperty("rendered_hip_ads_muzzle",true);row.addProperty("original_sustain_lifecycle",sustained);row.addProperty("native_visual_parity",false);report.add(row);
            row.addProperty("synchronized_hip_ads_state",true);
            Destiny2Mod.LOGGER.info("[RequestedBatch] {}",row);
        }
    }
}
