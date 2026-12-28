package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio;
import com.atlanticpho.destiny2mod.client.sound.GunSoundInstance;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.*;
import java.nio.file.Files;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/** Exercises the installed Heritage source stages using real reload/shot/slot
 * packets. Only inventory and masterwork fixtures are supplied by the test. */
@EventBusSubscriber(modid="destiny2mod", value=Dist.CLIENT)
public final class SourceHeritageReloadClientSmoke {
    private static final String WEAPON="weapon_4248569242";
    private static int stage,age,scenario,startup,feeds,lastAmmo,baseDuration;
    private static UUID owner;
    private static volatile boolean equipped;
    private static volatile String failure;
    private static volatile Receipt receipt;
    private static boolean intro,loop,blocked,fire;
    private static net.minecraft.world.entity.decoration.ArmorStand remote;
    private static double remoteRate;
    private static final java.util.Map<ResourceLocation,Double> remoteRates=new java.util.HashMap<>();
    private static final java.util.Map<ResourceLocation,Double> creativeRates=new java.util.HashMap<>();
    private static int remoteVoices;
    private static boolean remotePlanVerified;
    private static net.minecraft.world.entity.decoration.ArmorStand wholeRemote;
    private static double wholeRate;
    private static int wholeVoices;
    private static net.minecraft.client.player.RemotePlayer creativeRemote;
    private static java.util.Map<UUID,net.minecraft.client.multiplayer.PlayerInfo> creativeInfoMap;
    private static net.minecraft.client.multiplayer.PlayerInfo previousCreativeInfo;
    private static UUID creativeProfileId;
    private static boolean creativeInfoPresent;
    private static int creativeVoices,creativeDuration;
    private static double creativeRate;
    private record CreativeVoice(GunSoundInstance sound) {}
    private static final java.util.List<CreativeVoice> creativePending=new java.util.ArrayList<>();
    private record PendingVoice(GunSoundInstance sound,double rate,boolean whole) {}
    private static final java.util.List<PendingVoice> pendingVoices=new java.util.ArrayList<>();
    private static String instance;
    private static NativeSourceStateMachine machine;
    private static final JsonArray results=new JsonArray();
    private record Receipt(long tick,long until,int duration,int ammo,int reserve,
                           boolean plan,String instance,int originalAmmo,int originalReserve) {}
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        &&"heritage_reload".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Heritage reload: "+why);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void observe(PlayerTickEvent.Post event){
        if(!enabled()||owner==null||!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)
                ||!owner.equals(p.getUUID()))return;
        var s=p.getMainHandItem();var gun=IGun.getIGunOrNull(s);if(gun==null)return;
        var original=p.getInventory().getItem(0);
        receipt=new Receipt(p.level().getGameTime(),p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()),
            s.getOrDefault(ModDataComponents.GUN_RELOAD_DURATION.get(),0),gun.getCurrentAmmoCount(s),
            s.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0),p.getPersistentData().contains("d2_segmented_reload"),
            ShotContext.weaponId(s),original.getOrDefault(ModDataComponents.GUN_AMMO.get(),0),
            original.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0));
    }
    @SubscribeEvent public static void sound(PlaySoundEvent event){
        if(enabled()&&creativeRemote!=null&&event.getOriginalSound() instanceof GunSoundInstance sound
                &&sound.getRegistryName().getPath().startsWith(WEAPON+".")
                &&Math.abs(sound.getX()-creativeRemote.getX())<.01)
            creativePending.add(new CreativeVoice(sound));
        if(enabled()&&wholeRemote!=null&&event.getOriginalSound() instanceof GunSoundInstance sound
                &&sound.getRegistryName().getPath().startsWith("weapon_4230965989.")
                &&Math.abs(sound.getX()-wholeRemote.getX())<.01){
            pendingVoices.add(new PendingVoice(sound,wholeRate,true));
        }
        if(!enabled()||remote==null||!(event.getOriginalSound() instanceof GunSoundInstance sound)
                ||!sound.getRegistryName().getPath().startsWith(WEAPON+".")
                ||Math.abs(sound.getX()-remote.getX())>.01)return;
            pendingVoices.add(new PendingVoice(sound,remoteRates.get(sound.getRegistryName()),false));
    }
    private static void remoteAudio(Minecraft mc,ItemStack stack){
        remote=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,5,80,.5);
        remote.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,stack.copy());
        var timeline=GunDataAccess.gunData(stack).orElseThrow().getSegmentedReload().withPerks(stack);
        int duration=GunItem.reloadTotalTicks(stack,mc.player,3)*50;
        var clock=timeline.withClock(stack,mc.player);
        remoteRate=timeline.sourceStageSeconds("reload_intro")*1000/clock.stageMillis("reload_intro",3,duration);remoteVoices=0;
        stageRates(remoteRates,stack,clock,3,duration);
        check(NativeWeaponAudio.reload(remote,duration,stack.copy(),clock.loopSeconds),"actual remote audio scheduler accepted authoritative independent stages");
        try{
            var field=NativeWeaponAudio.class.getDeclaredField("RELOADS");field.setAccessible(true);
            var action=((java.util.Map<?,?>)field.get(null)).get(remote.getUUID());check(action!=null,"remote plan exists");
            var markers=action.getClass().getDeclaredField("markers");markers.setAccessible(true);
            var data=NativeWeaponAudio.config(stack).getAsJsonObject("remote_reload_stages");
            int expected=data.getAsJsonArray("reload_intro").size()+timeline.loops(3)*data.getAsJsonArray("reload_loop").size();
            if(data.has("reload_end"))expected+=data.getAsJsonArray("reload_end").size();
            check(expected>0&&((java.util.List<?>)markers.get(action)).size()==expected,"remote loop count matches active per-round perk");
            remotePlanVerified=true;
        }catch(ReflectiveOperationException error){throw new AssertionError(error);}
    }
    private static void stageRates(java.util.Map<ResourceLocation,Double> rates,ItemStack stack,
                                   com.atlanticpho.destiny2mod.combat.SegmentedReload clock,int rounds,int duration){
        rates.clear();
        var stages=NativeWeaponAudio.config(stack).getAsJsonObject("remote_reload_stages");
        for(var stage:stages.entrySet()){
            double rate=clock.sourceStageSeconds(stage.getKey())*1000/clock.stageMillis(stage.getKey(),rounds,duration);
            for(var entry:stage.getValue().getAsJsonArray())rates.put(ResourceLocation.parse(entry.getAsJsonObject().get("effect").getAsString()),rate);
        }
        check(rates.size()==4,"two intro and two loop original sound bindings");
        check(Math.abs(rates.values().stream().mapToDouble(Double::doubleValue).min().orElseThrow()
            -rates.values().stream().mapToDouble(Double::doubleValue).max().orElseThrow())>.1,
            "intro and loop voices use independent playback rates");
    }
    private static void wholeRemoteAudio(Minecraft mc){
        var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_4230965989_gun")));
        ((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),0);stack.set(ModDataComponents.GUN_RESERVE.get(),GunDataAccess.magazineSize(stack));
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty()
            .withMasterworkStat(WeaponPerkData.MasterworkStat.RELOAD).withMasterwork(10,0,0));
        wholeRemote=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,7,80,.5);
        wholeRemote.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,stack.copy());
        int duration=GunDataAccess.reloadTicks(stack,mc.player)*50;
        wholeRate=GunDataAccess.originalReloadSeconds(stack)*1000/duration;wholeVoices=0;
        check(wholeRate>1,"whole-magazine speed fixture actually modified");
        check(NativeWeaponAudio.reload(wholeRemote,duration,stack.copy()),"real whole-magazine remote schedule");
        try{
            var field=NativeWeaponAudio.class.getDeclaredField("RELOADS");field.setAccessible(true);
            var action=((java.util.Map<?,?>)field.get(null)).get(wholeRemote.getUUID());
            var markers=action.getClass().getDeclaredField("markers");markers.setAccessible(true);
            var planned=(java.util.List<?>)markers.get(action);
            var data=NativeWeaponAudio.config(stack);var original=data.getAsJsonArray("remote_reload");
            check(planned.size()==original.size()&&planned.size()>0,"all whole-magazine original markers scheduled");
            for(int i=0;i<planned.size();i++){
                var seconds=planned.get(i).getClass().getDeclaredMethod("seconds");seconds.setAccessible(true);
                check(Math.abs((double)seconds.invoke(planned.get(i))-original.get(i).getAsJsonObject().get("time").getAsDouble()/wholeRate)<1e-6,
                    "each whole-magazine marker follows same clock as actual voice");
            }
            var tail=action.getClass().getDeclaredField("duration");tail.setAccessible(true);
            check((double)tail.get(action)>duration/1000.0,"remote original audio tail survives gameplay completion");
        }catch(ReflectiveOperationException error){throw new AssertionError(error);}
    }
    private static void next(int value){stage=value;age=0;}
    private static void restoreCreativeFixture(){
        if(creativeRemote!=null)NativeWeaponAudio.stopReload(creativeRemote);
        if(creativeInfoMap!=null&&creativeProfileId!=null){
            if(creativeInfoPresent)creativeInfoMap.put(creativeProfileId,previousCreativeInfo);
            else creativeInfoMap.remove(creativeProfileId);
        }
        creativeRemote=null;creativeInfoMap=null;previousCreativeInfo=null;creativeProfileId=null;creativePending.clear();
    }
    @SuppressWarnings("unchecked")
    private static void creativeAudio(Minecraft mc){
        try{
            if(creativeRemote==null){
                var connection=mc.getConnection();check(connection!=null,"creative remote connection");
                var field=connection.getClass().getDeclaredField("playerInfoMap");field.setAccessible(true);
                creativeInfoMap=(java.util.Map<UUID,net.minecraft.client.multiplayer.PlayerInfo>)field.get(connection);
                creativeProfileId=UUID.randomUUID();creativeInfoPresent=creativeInfoMap.containsKey(creativeProfileId);
                previousCreativeInfo=creativeInfoMap.get(creativeProfileId);
                // Decode a normal vanilla ADD_PLAYER/UPDATE_GAME_MODE packet;
                // PlayerInfo is created and assigned CREATIVE by its real handler.
                var buffer=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),mc.level.registryAccess());
                try{
                    buffer.writeEnumSet(java.util.EnumSet.of(
                        net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
                        net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE),
                        net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action.class);
                    buffer.writeVarInt(1);buffer.writeUUID(creativeProfileId);buffer.writeUtf("CreativeAudio");
                    net.minecraft.network.codec.ByteBufCodecs.GAME_PROFILE_PROPERTIES.encode(buffer,new com.mojang.authlib.properties.PropertyMap());
                    buffer.writeVarInt(GameType.CREATIVE.getId());
                    var packet=net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.STREAM_CODEC.decode(buffer);
                    connection.handlePlayerInfoUpdate(packet);
                }finally{buffer.release();}
                check(connection.getPlayerInfo(creativeProfileId)!=null
                    &&connection.getPlayerInfo(creativeProfileId).getGameMode()==GameType.CREATIVE,"vanilla tab game mode is creative");
                creativeRemote=new net.minecraft.client.player.RemotePlayer(mc.level,new com.mojang.authlib.GameProfile(creativeProfileId,"CreativeAudio"));
                creativeRemote.setPos(9,80,.5);creativeRemote.getAbilities().instabuild=false;
                var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+WEAPON+"_gun")));
                ((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
                stack.set(ModDataComponents.GUN_AMMO.get(),0);stack.set(ModDataComponents.GUN_RESERVE.get(),0);
                stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty());
                int capacity=GunDataAccess.magazineSize(stack);check(capacity==6,"creative remote full six-round fixture");
                var timeline=GunDataAccess.gunData(stack).orElseThrow().getSegmentedReload().withPerks(stack);
                creativeDuration=GunItem.reloadTotalTicks(stack,creativeRemote,capacity)*50;
                var clock=timeline.withClock(stack,creativeRemote);
                check(creativeDuration==(int)Math.ceil(clock.seconds(capacity)*20-1e-8)*50,"full six-shell independent native duration");
                stageRates(creativeRates,stack,clock,capacity,creativeDuration);
                creativeRate=clock.sourceIntroSeconds/clock.introSeconds;creativeVoices=0;
                check(creativeRate>=.5&&creativeRate<=2,"creative fixture stays within actual MC audio pitch range");
                creativeRemote.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,stack.copy());
                check(!creativeRemote.getAbilities().instabuild&&stack.get(ModDataComponents.GUN_RESERVE.get())==0,
                    "real remote entity abilities false and zero reserve");
                check(NativeWeaponAudio.reload(creativeRemote,creativeDuration,stack.copy(),clock.loopSeconds),"creative remote schedule accepted");
                var reloads=NativeWeaponAudio.class.getDeclaredField("RELOADS");reloads.setAccessible(true);
                var action=((java.util.Map<?,?>)reloads.get(null)).get(creativeRemote.getUUID());
                var markers=action.getClass().getDeclaredField("markers");markers.setAccessible(true);
                check(((java.util.List<?>)markers.get(action)).size()==14,"creative remote plans intro2 + six loops2 despite zero reserve");
                var duration=action.getClass().getDeclaredField("duration");duration.setAccessible(true);
                check(Math.abs((double)duration.get(action)-creativeDuration/1000.0)<1e-6,"creative remote schedule preserves synchronized server completion");
                next(0);return;
            }
            age++;check(age<200,"creative remote actual audio deadline");
            var iterator=creativePending.iterator();while(iterator.hasNext()){
                var voice=iterator.next();if(voice.sound.getSound()==null)continue;
                check(Math.abs(voice.sound.getPitch()-creativeRates.get(voice.sound.getRegistryName()))<1e-5,"creative actual resolved voice uses its independent stage rate");
                creativeVoices++;iterator.remove();
            }
            if(age<creativeDuration/50+4)return;
            check(creativeVoices==14&&creativePending.isEmpty(),"all fourteen planned creative remote voices actually emitted/resolved");
            var row=new JsonObject();row.addProperty("scenario","remote_creative_zero_reserve");row.addProperty("weapon",WEAPON);
            row.addProperty("server_duration_ms",creativeDuration);row.addProperty("tab_game_mode","creative");
            row.addProperty("remote_abilities_instabuild",false);row.addProperty("reserve",0);row.addProperty("planned_rounds",6);
            row.addProperty("remote_markers",14);row.addProperty("remote_voices_at_matching_rate",creativeVoices);row.addProperty("passed",true);
            results.add(row);restoreCreativeFixture();
            Files.writeString(mc.gameDirectory.toPath().resolve("source-heritage-reload-acceptance.json"),
                new GsonBuilder().setPrettyPrinting().create().toJson(results));
            Destiny2Mod.LOGGER.info("[SourceHeritageReloadClient] scenario PASS remote_creative_zero_reserve {}",row);
            scenario++;next(0);
        }catch(Throwable error){restoreCreativeFixture();throw new AssertionError("Creative remote reload fixture",error);}
    }
    private static ObjectAnimationRunner runner(){
        var r=machine.getAnimationController().getAnimation(0);
        while(r!=null&&r.getTransitionTo()!=null)r=r.getTransitionTo();return r;
    }
    private static String state(){return "scenario="+scenario+" stage="+stage+" age="+age
        +" action="+(machine==null?null:machine.currentSourceAction())+" server="+receipt;}
    private static boolean reloading(){return machine.currentSourceAction()!=null
        &&machine.currentSourceAction().startsWith("reload_");}
    private static void complete(Minecraft mc,String name){
        var row=new JsonObject();row.addProperty("scenario",name);row.addProperty("weapon",WEAPON);
        row.addProperty("server_duration_ms",scenario==3?0:receipt.duration*50);
        row.addProperty("own_intro_seen",intro);row.addProperty("own_loop_seen",loop);
        row.addProperty("separate_client_feed_updates",feeds);row.addProperty("empty_attack_blocked",blocked);
        row.addProperty("actual_shot_seen",fire);row.addProperty("passed",true);results.add(row);
        check(remotePlanVerified&&remoteVoices>0,"actual remote source sounds emitted at matching speed");
        row.addProperty("remote_audio_plan_matches_perk",true);row.addProperty("remote_voices_at_matching_rate",remoteVoices);
        NativeWeaponAudio.stopReload(remote);remote=null;
        if(scenario==0){check(wholeVoices>0,"actual accelerated whole-magazine remote voice emitted");
            row.addProperty("whole_magazine_remote_speed_and_tail_verified",true);NativeWeaponAudio.stopReload(wholeRemote);wholeRemote=null;}
        try{Files.writeString(mc.gameDirectory.toPath().resolve("source-heritage-reload-acceptance.json"),
            new GsonBuilder().setPrettyPrinting().create().toJson(results));}catch(Exception e){throw new IllegalStateException(e);}
        Destiny2Mod.LOGGER.info("[SourceHeritageReloadClient] scenario PASS {} {}",name,state());
        scenario++;machine=null;next(0);
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);
        // PlaySoundEvent precedes SoundEngine.resolve. Observe the same actual
        // instance after resolution rather than asking for pitch too early.
        var voices=pendingVoices.iterator();while(voices.hasNext()){
            var voice=voices.next();if(voice.sound.getSound()==null)continue;
            check(Math.abs(voice.sound.getPitch()-voice.rate)<1e-5,"actual resolved remote voice follows source clock");
            if(voice.whole)wholeVoices++;else remoteVoices++;voices.remove();
        }
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        if(scenario==5){creativeAudio(mc);return;}
        if(scenario==6){if(SourceNativeReloadLiveSmoke.tick(mc)){Destiny2Mod.LOGGER.info("[SourceHeritageReloadClient] PASS original stages and all native live phase scenarios; {}",results);mc.stop();}return;}
        age++;check(age<300,"timeout "+state());
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        switch(stage){
            case 0->{
                mc.setScreen(null);mc.player.getInventory().selected=0;
                mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
                owner=mc.player.getUUID();equipped=false;receipt=null;intro=loop=blocked=fire=remotePlanVerified=false;feeds=lastAmmo=0;
                int selected=scenario;
                mc.getSingleplayerServer().execute(()->{try{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);check(p!=null,"server player");
                    var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                    for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){
                        level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                        for(int y=80;y<84;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
                    }
                    p.setGameMode(GameType.SURVIVAL);p.setHealth(p.getMaxHealth());
                    p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.getInventory().selected=0;
                    var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+WEAPON+"_gun")));
                    ((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
                    stack.set(ModDataComponents.GUN_AMMO.get(),0);stack.set(ModDataComponents.GUN_RESERVE.get(),3);
                    stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty()
                        .withMasterworkStat(WeaponPerkData.MasterworkStat.RELOAD).withMasterwork(selected==1?10:0,0,0));
                    if(selected==4)stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,null,
                        java.util.List.of(ResourceLocation.parse("destiny2mod:source_25606670")),0,java.util.List.of(),0,
                        java.util.List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RELOAD,java.util.List.of()));
                    check(GunDataAccess.magazineSize(stack)>3,"partial-fill fixture");
                    var timeline=GunDataAccess.gunData(stack).orElseThrow().getSegmentedReload();
                    check(timeline!=null&&timeline.schema==2&&timeline.roundsPerLoop==1
                        &&Math.abs(timeline.introSeconds-.5333333611488342)<1e-8
                        &&Math.abs(timeline.loopSeconds-.7214999794960022)<1e-8,"installed original independent source clocks");
                    var replacement=stack.copy();replacement.remove(ModDataComponents.WEAPON_INSTANCE_ID.get());ShotContext.ensureWeaponId(replacement);
                    replacement.set(ModDataComponents.GUN_AMMO.get(),2);replacement.set(ModDataComponents.GUN_RESERVE.get(),7);
                    p.getInventory().setItem(0,stack);p.getInventory().setItem(1,replacement);
                    p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();p.inventoryMenu.broadcastChanges();equipped=true;
                }catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[SourceHeritageReloadClient] SERVER_FAIL",error);}});
                next(1);
            }
            case 1->{
                if(!equipped||receipt==null||age<60||!receipt.instance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                instance=receipt.instance;machine=(NativeSourceStateMachine)TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
                remoteAudio(mc,mc.player.getMainHandItem());if(scenario==0)wholeRemoteAudio(mc);
                op.reload();check(reloading(),"real reload enters source stages");next(2);
            }
            case 2->{
                var r=runner();if(r!=null){
                    intro|="native.80a8a3e8".equals(r.getAnimation().name);
                    loop|="native.80a8a3bf".equals(r.getAnimation().name);
                    check(!"native.80a8a3f1".equals(r.getAnimation().name),"generic magazine fallback removed");
                    if(reloading()){
                        var clock=GunDataAccess.gunData(mc.player.getMainHandItem()).orElseThrow().getSegmentedReload()
                            .withClock(mc.player.getMainHandItem(),mc.player);
                        String phase="native.80a8a3e8".equals(r.getAnimation().name)?"reload_intro":"reload_loop";
                        check(Math.abs(r.getPlaybackRate()-clock.sourceStageSeconds(phase)*1000/clock.stageMillis(phase,3,1))<1e-5,
                            "real local runner uses original independent phase clock without total tick rescaling");
                    }
                }
                int ammo=IGun.getIGunOrNull(mc.player.getMainHandItem()).getCurrentAmmoCount(mc.player.getMainHandItem());
                if(ammo>lastAmmo){check(ammo-lastAmmo==(scenario==4?Math.min(2,3-lastAmmo):1),"source per-loop count with active perk");feeds++;lastAmmo=ammo;}
                if(receipt==null||receipt.duration<=0||!instance.equals(receipt.instance))return;
                if(age>5&&receipt.ammo==0&&!blocked){check(op.shoot()==ShootResult.IS_RELOADING,"empty attack cannot cancel or fire");blocked=true;}
                if(scenario>=2&&scenario<4&&ammo==1&&receipt.ammo==1){
                    check(intro&&loop&&blocked,"source stage evidence before interrupt");
                    if(scenario==2){check(op.shoot()==ShootResult.SUCCESS,"real loaded attack accepted during per-shell reload");next(3);}
                    else{mc.player.getInventory().selected=1;next(4);}return;
                }
                if((scenario<2||scenario==4)&&receipt.ammo==3&&receipt.until<=receipt.tick&&!receipt.plan&&!reloading()){
                    check(intro&&loop&&blocked&&feeds==(scenario==4?2:3),"all owned stages and individual feeds observed");
                    check(ammo==3&&receipt.reserve==0,"finite reserve limits real reload to three rounds");
                    if(scenario==0)baseDuration=receipt.duration;else check(receipt.duration<baseDuration,"masterwork scales stages and feeds together");
                    complete(mc,scenario==0?"original_three_rounds":scenario==1?"masterwork_three_rounds":"dual_loader_three_rounds");
                }
            }
            case 3->{
                fire|="fire".equals(machine.currentSourceAction());
                if(receipt!=null&&receipt.ammo==0&&fire&&!receipt.plan&&receipt.until<=receipt.tick){
                    check(receipt.reserve==2,"only the inserted round consumed by real shot");complete(mc,"shot_interrupt_after_first_feed");
                }
            }
            case 4->{
                if(age<12||receipt==null||instance.equals(receipt.instance))return;
                check(!receipt.plan&&receipt.until<=receipt.tick,"switch clears original reload session");
                check(receipt.originalAmmo==1&&receipt.originalReserve==2,"original instance keeps only inserted round");
                check(receipt.ammo==2&&receipt.reserve==7,"replacement same-model instance unaffected");
                complete(mc,"switch_after_first_feed");
            }
        }
    }
}
