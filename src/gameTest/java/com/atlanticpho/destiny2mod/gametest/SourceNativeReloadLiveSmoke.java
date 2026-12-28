package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.event.common.GunReloadEvent;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.sound.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.*;

/** Real native-loop packets plus bounded late/duplicate input controls. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceNativeReloadLiveSmoke {
    private static boolean enabled(){return "heritage_reload".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    private static int scenario,stage,age,localVoices,remoteVoices;
    private static volatile boolean equipped,changed,reject;
    private static volatile String failure;
    private record Receipt(long tick,long until,int loop,double seconds,int ammo,int reserve){}
    private static volatile Receipt receipt;
    private static NativeSourceStateMachine machine;
    private static double firstLoop;
    private static boolean faster;
    private static final Set<ResourceLocation> sounds=new HashSet<>();
    private record Voice(GunSoundInstance sound,double rate,boolean remote){}
    private static final List<Voice> pending=new ArrayList<>();
    private static net.minecraft.world.entity.decoration.ArmorStand remote;
    private static final Map<ResourceLocation,Double> remoteRates=new HashMap<>();
    private static long remoteSession;
    private static final JsonArray results=new JsonArray();
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Native live reload: "+why+" scenario="+scenario+" age="+age+" receipt="+receipt);}
    @SubscribeEvent public static void cancel(GunReloadEvent event){
        if(enabled()&&reject&&event.getLogicalSide()==net.neoforged.fml.LogicalSide.SERVER)event.setCanceled(true);
    }
    @SubscribeEvent public static void server(PlayerTickEvent.Post event){
        if(!enabled()||!equipped||event.getEntity().level().isClientSide())return;
        var p=event.getEntity();var stack=p.getMainHandItem();
        var plan=p.getPersistentData().getCompound("d2_segmented_reload");
        receipt=new Receipt(p.level().getGameTime(),p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()),
            plan.contains("loop_index")?plan.getInt("loop_index"):-1,plan.getDouble("loop_seconds"),
            stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0),stack.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0));
    }
    @SubscribeEvent public static void sound(PlaySoundEvent event){
        if(!enabled()||!(event.getOriginalSound() instanceof GunSoundInstance sound)||!sounds.contains(sound.getRegistryName()))return;
        var mc=Minecraft.getInstance();
        if(remote!=null&&Math.abs(sound.getX()-remote.getX())<.01)
            pending.add(new Voice(sound,remoteRates.get(sound.getRegistryName()),true));
        else if(machine!=null&&mc.player!=null&&Math.abs(sound.getX()-mc.player.getX())<.01){
            var runner=runner();check(runner!=null,"local source runner at sound dispatch");
            pending.add(new Voice(sound,runner.getPlaybackRate(),false));
        }
    }
    private static ObjectAnimationRunner runner(){
        var r=machine.getAnimationController().getAnimation(0);
        while(r!=null&&r.getTransitionTo()!=null)r=r.getTransitionTo();return r;
    }
    private static void complete(Minecraft mc,String name)throws Exception {
        check(pending.isEmpty(),"voices actually resolved");
        var row=new JsonObject();row.addProperty("scenario",name);row.addProperty("passed",true);
        row.addProperty("local_resolved_voices",localVoices);row.addProperty("remote_resolved_voices",remoteVoices);
        results.add(row);Destiny2Mod.LOGGER.info("[SourceNativeReloadLive] PASS {}",row);
        java.nio.file.Files.writeString(mc.gameDirectory.toPath().resolve("source-native-reload-live-acceptance.json"),
            new GsonBuilder().setPrettyPrinting().create().toJson(results));
        scenario++;stage=age=0;equipped=changed=reject=false;receipt=null;machine=null;localVoices=remoteVoices=0;
        if(remote!=null)NativeWeaponAudio.stopReload(remote);remote=null;
    }
    public static boolean tick(Minecraft mc){
        try {
            if(failure!=null)throw new AssertionError(failure);
            var it=pending.iterator();while(it.hasNext()) {
                var voice=it.next();if(voice.sound.getSound()==null)continue;
                check(Math.abs(voice.sound.getPitch()-Math.clamp(voice.rate,.5,2))<1e-5,"actual resolved voice pitch follows its stage clock");
                if(voice.remote)remoteVoices++;else localVoices++;it.remove();
            }
            if(scenario==4)return true;
            check(++age<240,"client phase timeout");
            if(stage==0){
                equipped=false;receipt=null;sounds.clear();
                mc.getSingleplayerServer().execute(()->{try{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                    var stack=new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_4248569242_gun")));
                    ((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
                    stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty().withMasterworkStat(WeaponPerkData.MasterworkStat.RELOAD));
                    stack.set(ModDataComponents.GUN_AMMO.get(),0);stack.set(ModDataComponents.GUN_RESERVE.get(),3);
                    p.getInventory().setItem(0,stack);p.getInventory().selected=0;p.inventoryMenu.broadcastChanges();equipped=true;
                }catch(Throwable error){failure=error.toString();}});
                stage=1;age=0;return false;
            }
            var held=mc.player.getMainHandItem();
            if(stage==1){
                if(!equipped||receipt==null||age<40)return false;
                machine=(NativeSourceStateMachine)TimelessAPI.getGunDisplay(held).orElseThrow().getAnimationStateMachine();
                var stages=NativeWeaponAudio.config(held).getAsJsonObject("remote_reload_stages");
                for(var row:stages.entrySet())for(var entry:row.getValue().getAsJsonArray())sounds.add(ResourceLocation.parse(entry.getAsJsonObject().get("effect").getAsString()));
                for(String clip:List.of("native.80a8a3e8","native.80a8a3bf"))
                    sounds.addAll(Arrays.asList(machine.getAnimationController().getPrototype(clip).getSoundChannel().content.keyframeSoundName));
                if(scenario==1)machine.trigger("reload"); // No ACK: must not speculate a loop.
                else if(scenario==2){reject=true;IClientPlayerGunOperator.fromLocalPlayer(mc.player).reload();}
                else if(scenario==3){
                    remote=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,9,80,.5);
                    remote.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,held.copy());remoteSession=mc.level.getGameTime();
                    var clock=GunDataAccess.gunData(held).orElseThrow().getSegmentedReload();
                    for(var row:stages.entrySet())for(var entry:row.getValue().getAsJsonArray())remoteRates.put(
                        ResourceLocation.parse(entry.getAsJsonObject().get("effect").getAsString()),clock.sourceStageSeconds(row.getKey())/(row.getKey().equals("reload_intro")?clock.introSeconds:clock.loopSeconds));
                    check(NativeWeaponAudio.reload(remote,2700,held.copy(),clock.loopSeconds,remoteSession),"confirmed-phase remote start");
                } else IClientPlayerGunOperator.fromLocalPlayer(mc.player).reload();
                stage=2;age=0;return false;
            }
            if(scenario==0){
                if(receipt.loop==0&&receipt.ammo==1&&!changed){
                    firstLoop=receipt.seconds;changed=true;
                    mc.getSingleplayerServer().execute(()->{
                        var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());var s=p.getMainHandItem();
                        s.set(ModDataComponents.WEAPON_PERK_DATA.get(),s.get(ModDataComponents.WEAPON_PERK_DATA.get()).withMasterwork(10,0,0));p.inventoryMenu.broadcastChanges();
                    });
                }
                if(changed&&receipt.loop==0)check(receipt.seconds==firstLoop,"current loop deadline unaffected");
                if(changed&&receipt.loop>=1&&"native.80a8a3bf".equals(runner().getAnimation().name)){
                    faster|=receipt.seconds<firstLoop;
                    check(Math.abs(runner().getPlaybackRate()-.9/receipt.seconds)<1e-5,"actual network-confirmed new loop rate");
                }
                if(changed&&receipt.ammo==3&&receipt.until==0&&"idle".equals(machine.currentSourceAction())&&pending.isEmpty()){
                    check(faster&&receipt.reserve==0,"later loops use changed source investment and conserve reserve");
                    check(localVoices==8,"intro2 and all three loop2 local voices, no skipped or duplicate marker; actual="+localVoices);
                    complete(mc,"live_modifier_actual_packets_and_local_voices");
                }
            } else if(scenario==1){
                if(age==22){
                    check("native.80a8a3e8".equals(runner().getAnimation().name),"no unconfirmed loop beyond intro duration");
                    check(localVoices==2,"only two original intro sounds while ACK pending");
                    var clock=GunDataAccess.gunData(held).orElseThrow().getSegmentedReload();long session=mc.level.getGameTime()-40;
                    machine.synchronizeReloadDuration(2700,clock.loopSeconds,session);
                    double elapsed=(mc.level.getGameTime()-session)/20.0;
                    check(machine.synchronizeReloadStage(held,session,0,elapsed-.3,clock.loopSeconds,3),"delayed confirmed loop accepted");
                    check(!machine.synchronizeReloadStage(held,session,0,elapsed-.3,clock.loopSeconds,3),"duplicate loop rejected");
                    check(!machine.synchronizeReloadStage(held,session-1,1,elapsed,clock.loopSeconds,3),"old session rejected");
                }
                if(age==40){check(localVoices==4,"late seek catches both crossed/current loop sounds once");
                    machine.trigger("cancel_reload");complete(mc,"delayed_ack_seek_duplicate_and_stale_session");}
            } else if(scenario==2){
                if(age>5&&!IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder().clientReloading){
                    check(receipt.until==0&&receipt.ammo==0&&receipt.reserve==3,"real server event cancellation has no ammo effects");
                    check(!machine.currentSourceAction().startsWith("reload_"),"negative ACK releases predicted phase");
                    complete(mc,"server_event_rejection_releases_prediction");
                }
            } else if(scenario==3){
                var clock=GunDataAccess.gunData(held).orElseThrow().getSegmentedReload();
                if(age==11){
                    check(NativeWeaponAudio.reloadStage(remote,held,remoteSession,0,clock.introSeconds,clock.loopSeconds,3),"first confirmed remote loop");
                    check(!NativeWeaponAudio.reloadStage(remote,held,remoteSession,0,clock.introSeconds,clock.loopSeconds,3),"duplicate remote loop rejected");
                }
                if(age==26){
                    var stages=NativeWeaponAudio.config(held).getAsJsonObject("remote_reload_stages");
                    for(var entry:stages.getAsJsonArray("reload_loop"))remoteRates.put(ResourceLocation.parse(entry.getAsJsonObject().get("effect").getAsString()),.9/.5);
                    check(NativeWeaponAudio.reloadStage(remote,held,remoteSession,1,clock.introSeconds+clock.loopSeconds,.5,2),"changed-speed confirmed remote loop");
                    check(!NativeWeaponAudio.reloadStage(remote,held,remoteSession-1,2,2,.5,1),"stale remote session rejected");
                }
                if(age==42){
                    check(remoteVoices==6,"only intro and two confirmed remote loops emitted, all at stage rates");
                    check(NativeWeaponAudio.reloadStage(remote,held,remoteSession,2,clock.introSeconds+clock.loopSeconds+.5,.5,0),"remote completion");
                    complete(mc,"confirmed_remote_phases_changed_speed_and_no_replay");
                }
            }
            return false;
        }catch(Throwable error){throw new AssertionError("Native live client smoke",error);}
    }
}
