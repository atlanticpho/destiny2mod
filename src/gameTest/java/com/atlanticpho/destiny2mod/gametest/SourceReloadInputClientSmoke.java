package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.event.common.GunShootEvent;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** One real attack edge during mandatory feeding; no direct shoot call, server
 * time change, animation trigger, completion guess or ammunition injection after equip. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceReloadInputClientSmoke {
    private static final String[] WEAPONS={"weapon_1946491241","weapon_4230965989","weapon_4248569242",
        "weapon_720351794","weapon_1345867570","weapon_4103414242","weapon_4230965989","weapon_4230965989",
        "weapon_4248569242","weapon_4248569242"};
    private static int scenario,stage,age,startup,shots;
    private static java.util.UUID owner;
    private static volatile boolean equipped;
    private static volatile String failure,instance;
    private static volatile State server;
    private static boolean sent,heldAfterTap,rejected;
    private static boolean noticeProbe;
    private static volatile boolean noticeBarrier;
    private static volatile boolean delayArmed,oldCancelBarrier,newStartBarrier;
    private static volatile com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload delayedCancel,delayedStart,delayedReplacement;
    private static final java.util.Queue<com.atlanticpho.destiny2mod.network.message.ServerMessageGunReloadStage> delayedStages=new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static final java.util.Queue<com.atlanticpho.destiny2mod.network.message.ServerMessageUpdateEntityData> delayedSync=new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static String oldIntent,newIntent;
    private static long quietIntent;
    private static com.atlanticpho.destiny2mod.combat.SourceReloadClock quietClock;
    private static final JsonArray cases=new JsonArray();
    private record State(long tick,long until,int ammo,int reserve,int duration,long revision) {}
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        &&"reload_input".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    public static boolean holdActualReply(com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload message,ServerPlayer player){
        if(!enabled()||!delayArmed||owner==null||!owner.equals(player.getUUID()))return false;
        if(scenario==8&&!message.cancelled()&&delayedStart==null){delayedStart=message;return true;}
        if(scenario==9&&!message.cancelled()){
            if(!message.supersedes().isEmpty()){delayedReplacement=message;return true;}
            if(delayedStart==null){delayedStart=message;return true;}
        }
        if(scenario!=7)return false;
        if(message.cancelled()&&delayedCancel==null){delayedCancel=message;return true;}
        if(!message.cancelled()&&delayedCancel!=null&&delayedStart==null){delayedStart=message;return true;}
        return false;
    }
    public static boolean holdActualStage(com.atlanticpho.destiny2mod.network.message.ServerMessageGunReloadStage message,ServerPlayer player){
        if(!enabled()||scenario<8||!delayArmed||owner==null||!owner.equals(player.getUUID()))return false;
        delayedStages.add(message);return true;
    }
    public static boolean holdActualSync(com.atlanticpho.destiny2mod.network.message.ServerMessageUpdateEntityData message,net.minecraft.world.entity.Entity player){
        if(!enabled()||scenario!=9||!delayArmed||owner==null||!owner.equals(player.getUUID()))return false;
        // Entries are mutable server dirty-data objects. Preserve their actual
        // wire snapshot before the normal tick mutates the next state.
        var buffer=new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        try{com.atlanticpho.destiny2mod.network.message.ServerMessageUpdateEntityData.STREAM_CODEC.encode(buffer,message);
            delayedSync.add(com.atlanticpho.destiny2mod.network.message.ServerMessageUpdateEntityData.STREAM_CODEC.decode(buffer));}
        finally{buffer.release();}return true;
    }
    private static void releasePhases(ServerPlayer p){
        for(var phase=delayedStages.poll();phase!=null;phase=delayedStages.poll())com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(phase,p);
        for(var state=delayedSync.poll();state!=null;state=delayedSync.poll())com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(state,p);
    }
    private static void check(boolean yes,String why){if(!yes)throw new AssertionError("Reload input: scenario="+scenario+" stage="+stage+" age="+age+" "+why+" server="+server);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void shot(GunShootEvent event){
        if(!enabled()||owner==null||!event.getShooter().getUUID().equals(owner))return;
        if(event.getLogicalSide()==LogicalSide.CLIENT&&scenario==6&&sent&&!rejected){event.setCanceled(true);rejected=true;}
        else if(event.getLogicalSide()==LogicalSide.SERVER&&!event.isCanceled())shots++;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void observe(PlayerTickEvent.Post event){
        if(!enabled()||owner==null||!(event.getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(owner))return;
        var s=p.getMainHandItem();if(!instance.equals(ShotContext.weaponId(s)))return;
        server=new State(p.level().getGameTime(),p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()),
            s.getOrDefault(ModDataComponents.GUN_AMMO.get(),0),s.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0),
            s.getOrDefault(ModDataComponents.GUN_RELOAD_DURATION.get(),0),p.getPersistentData().getLong(com.atlanticpho.destiny2mod.combat.ReloadNotificationOrder.KEY));
    }
    @SubscribeEvent public static void barrier(net.neoforged.neoforge.client.event.ClientChatReceivedEvent.System event){
        if(enabled()&&event.getMessage().getString().equals("D2ReloadInputNoticeBarrier")){noticeBarrier=true;event.setCanceled(true);}
        if(enabled()&&event.getMessage().getString().equals("D2ReloadDelayedOldCancel")){oldCancelBarrier=true;event.setCanceled(true);}
        if(enabled()&&event.getMessage().getString().equals("D2ReloadDelayedNewStart")){newStartBarrier=true;event.setCanceled(true);}
    }
    private static void next(int value){stage=value;age=0;}
    private static void complete(Minecraft mc)throws Exception{
        var row=new JsonObject();row.addProperty("weapon",WEAPONS[scenario]);row.addProperty("scenario",scenario==9?"automatic_reload_supersedes_denied_prediction":scenario==8?"same_uuid_re_equip_rejects_first_old_start":scenario==7?"late_prior_cancel_during_new_unacknowledged_prediction":scenario==6?"rejected_attack_preserves_optional_reload":"short_attack_edge_waits_for_required_feed");
        row.addProperty("only_one_physical_attack_edge",sent);row.addProperty("required_reload_observed_after_release",heldAfterTap);
        row.addProperty("accepted_server_shots",shots);row.addProperty("event_rejection_observed",rejected);row.addProperty("passed",true);cases.add(row);
        if(scenario==6)row.addProperty("same_instance_duplicate_start_and_old_cancel_rejected_via_connection",noticeProbe&&noticeBarrier);
        if(scenario==7){row.addProperty("actual_old_cancel_first_delivery_after_new_prediction",oldCancelBarrier);row.addProperty("matching_new_start_delivered_after_old_cancel",newStartBarrier);}
        if(scenario==8)row.addProperty("actual_first_old_start_and_phases_rejected_after_same_uuid_re_equip",oldCancelBarrier);
        if(scenario==9){row.addProperty("actual_last_round_started_server_automatic_reload",true);row.addProperty("rejected_prediction_transferred_to_same_actual_session",newStartBarrier);}
        java.nio.file.Files.writeString(mc.gameDirectory.toPath().resolve("source-reload-input-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(cases));
        Destiny2Mod.LOGGER.info("[SourceReloadInput] PASS {}",row);scenario++;next(0);
    }
    public static void tick(Minecraft mc){
        try {
            if(failure!=null)throw new AssertionError(failure);mc.noRender=false;mc.options.pauseOnLostFocus=false;
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"startup");return;}
            mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
            if(scenario==WEAPONS.length){Destiny2Mod.LOGGER.info("[SourceReloadInput] ALL_PASS {}",cases);mc.stop();return;}
            check(++age<400,"timeout");
            var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
            if(stage==0){
                mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);owner=mc.player.getUUID();
                equipped=false;server=null;instance="";shots=0;sent=heldAfterTap=rejected=noticeProbe=noticeBarrier=false;
                delayArmed=oldCancelBarrier=newStartBarrier=false;delayedCancel=delayedStart=delayedReplacement=null;delayedStages.clear();delayedSync.clear();int current=scenario;
                mc.getSingleplayerServer().execute(()->{try{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);var level=p.serverLevel();
                    level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                    for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
                        level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                        for(int y=80;y<84;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
                    }
                    p.setGameMode(GameType.SURVIVAL);p.setHealth(p.getMaxHealth());p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                    p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);GunItem.clearReloadSession(p);p.getInventory().clearContent();p.getInventory().selected=0;
                    var s=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+WEAPONS[current]+"_gun")));
                    ((GunItem)s.getItem()).initializeStoredComponents(s);ShotContext.ensureWeaponId(s);
                    s.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty());s.set(ModDataComponents.GUN_AMMO.get(),current==6||current==9?1:0);
                    s.set(ModDataComponents.GUN_RESERVE.get(),GunDataAccess.magazineSize(s));instance=ShotContext.weaponId(s);
                    p.getInventory().setItem(0,s);p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();p.inventoryMenu.broadcastChanges();equipped=true;
                }catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[SourceReloadInput] SERVER_FAIL",error);}});
                next(1);return;
            }
            if(stage==1){
                if(!equipped||server==null||age<40||!instance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                if(scenario==9){delayArmed=true;mc.options.keyAttack.setDown(true);next(30);return;}
                if(scenario==8)delayArmed=true;
                op.reload();next(2);return;
            }
            if(stage==2){
                if(scenario==8){
                    if(delayedStart==null)return;
                    oldIntent=op.getDataHolder().reloadIntent.current();check(delayedStart.intent().equals(oldIntent),"held actual start belongs to the first predicted equipment lifetime");
                    mc.player.getInventory().selected=1;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(1));next(20);return;
                }
                if(scenario==7){
                    if(server==null||server.until<=server.tick+3||!op.getDataHolder().clientReloading
                            ||!com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player).getSynReloadState().getStateType().isReloading())return;
                    oldIntent=op.getDataHolder().reloadIntent.current();check(!oldIntent.isEmpty(),"actual first ACK installed logical intent");
                    delayArmed=true;
                    new com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerReload(op.getDataHolder(),mc.player).cancelReload();
                    next(10);return;
                }
                if(!sent&&server!=null&&server.until>server.tick+3&&op.getDataHolder().clientReloading){
                    mc.options.keyAttack.setDown(true);sent=true;next(3);return;
                }
            } else if(stage==20){
                if(age>12&&mc.player.getMainHandItem().isEmpty()&&!op.getDataHolder().clientReloading){
                    check(!op.getDataHolder().reloadIntent.current().equals(oldIntent),"real switch retires local intent");
                    mc.player.getInventory().selected=0;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(0));next(21);
                }
            } else if(stage==21){
                if(age>40&&instance.equals(ShotContext.weaponId(mc.player.getMainHandItem()))&&server!=null&&server.until==0){
                    var machine=(com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine)
                        com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
                    check(!op.getDataHolder().clientReloading&&op.getDataHolder().reloadIntent.current().isEmpty()&&"idle".equals(machine.currentSourceAction()),"same UUID re-equips into its actual idle before the first old start is delivered");
                    delayArmed=false;mc.getSingleplayerServer().execute(()->{
                        var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);
                        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(delayedStart,p);releasePhases(p);
                        p.sendSystemMessage(net.minecraft.network.chat.Component.literal("D2ReloadDelayedOldCancel"));
                    });next(22);
                }
            } else if(stage==22){
                var machine=(com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine)
                    com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
                check(!op.getDataHolder().clientReloading&&op.getDataHolder().reloadIntent.current().isEmpty()&&"idle".equals(machine.currentSourceAction()),"retired start and native phases cannot restart a re-equipped same UUID");
                if(oldCancelBarrier){op.reload();mc.options.keyAttack.setDown(true);sent=heldAfterTap=true;next(23);}
            } else if(stage==23){
                if(shots>0){check(shots==1&&sent&&heldAfterTap,"new same UUID equipment lifetime feeds and accepts its single queued attack");complete(mc);}
            } else if(stage==30){
                if(delayedStart!=null&&server!=null&&server.until>server.tick+3&&mc.player.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==0){
                    check(shots==1&&!op.getDataHolder().clientReloading&&!com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player).getSynReloadState().getStateType().isReloading(),"last real round started automatic server action while actual ACK/state were delayed");
                    // The real automatic start uses server ticks, while local
                    // admission uses elapsed wall time since its accepted shot.
                    // At the same native-recovery boundary these can differ by
                    // a frame. Wait for the original admission contract before
                    // testing a rejected prediction; do not shorten recovery.
                    var sourceData=com.atlanticpho.destiny2mod.api.TimelessAPI.getClientGunIndex(
                        ((com.atlanticpho.destiny2mod.api.item.IGun)mc.player.getMainHandItem().getItem()).getGunId(mc.player.getMainHandItem())).orElseThrow().getGunData();
                    if(op.getDataHolder().clientShootTimestamp>0&&System.currentTimeMillis()-op.getDataHolder().clientShootTimestamp
                            <sourceData.getNativeFireRecoveryTicks()*50L)return;
                    oldIntent=delayedStart.intent();op.reload();newIntent=op.getDataHolder().reloadIntent.current();
                    check(op.getDataHolder().clientReloading&&!oldIntent.equals(newIntent),"R predicts B before automatic A was delivered");
                    mc.options.keyAttack.setDown(true);sent=true;next(31);
                }
            } else if(stage==31){
                if(delayedReplacement!=null){
                    check(delayedReplacement.supersedes().equals(newIntent)&&delayedReplacement.intent().equals(oldIntent),"real refusal carries existing A clock and rejected B input");
                    mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);
                        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(delayedStart,p);
                        p.sendSystemMessage(net.minecraft.network.chat.Component.literal("D2ReloadDelayedOldCancel"));});next(32);
                }
            } else if(stage==32){
                check(op.getDataHolder().clientReloading&&op.getDataHolder().reloadIntent.current().equals(newIntent),"older auto start cannot erase a pending local prediction or its attack edge");
                if(oldCancelBarrier){heldAfterTap=true;delayArmed=false;mc.getSingleplayerServer().execute(()->{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);
                    com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(delayedReplacement,p);releasePhases(p);
                    p.sendSystemMessage(net.minecraft.network.chat.Component.literal("D2ReloadDelayedNewStart"));});next(33);}
            } else if(stage==33){
                if(newStartBarrier&&shots==1)check(op.getDataHolder().reloadIntent.current().equals(oldIntent),"B reconciliation adopts actual A rather than cancelling its source loop");
                if(shots>1){check(newStartBarrier&&shots==2&&sent&&heldAfterTap,"one subsequent physical edge survives automatic-action reconciliation and shoots after original feed");complete(mc);}
            } else if(stage==10){
                if(delayedCancel!=null&&server!=null&&server.until<=server.tick
                        &&!com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player).getSynReloadState().getStateType().isReloading()){
                    check(delayedCancel.intent().equals(oldIntent),"held genuine old cancellation owns original session");
                    op.reload();newIntent=op.getDataHolder().reloadIntent.current();
                    check(!newIntent.equals(oldIntent)&&op.getDataHolder().clientReloading,"new R predicts a different intent before old cancellation is delivered");
                    quietIntent=op.getDataHolder().clientReloadingSinceMs;
                    quietClock=((com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine)
                        com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine()).magazineReloadClock();
                    check(quietClock!=null,"new prediction installed original gameplay clock");
                    mc.options.keyAttack.setDown(true);sent=true;next(11);return;
                }
            } else if(stage==11){
                if(delayedStart!=null){
                    check(delayedStart.intent().equals(newIntent),"genuine next start ACK carries new request intent");
                    delayArmed=false;mc.getSingleplayerServer().execute(()->{
                        var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);
                        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(delayedCancel,p);
                        p.sendSystemMessage(net.minecraft.network.chat.Component.literal("D2ReloadDelayedOldCancel"));
                    });next(12);
                }
            } else if(stage==12){
                var machine=(com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine)
                    com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
                check(op.getDataHolder().clientReloading&&op.getDataHolder().reloadIntent.current().equals(newIntent)
                    &&op.getDataHolder().clientReloadingSinceMs==quietIntent&&quietClock.equals(machine.magazineReloadClock()),
                    "late prior cancel first receipt cannot clear or retime new unacknowledged prediction");
                if(oldCancelBarrier){heldAfterTap=true;mc.getSingleplayerServer().execute(()->{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);
                    com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(delayedStart,p);
                    p.sendSystemMessage(net.minecraft.network.chat.Component.literal("D2ReloadDelayedNewStart"));
                });next(13);}
            } else if(stage==13){
                if(shots>0){check(newStartBarrier&&shots==1&&sent&&heldAfterTap,"one buffered physical edge survived prior cancellation and matching new ACK");complete(mc);}
            } else if(stage==3){
                // The production input handler consumes this press on its
                // following tick. There is no second click or held retry.
                next(4);
            } else if(stage==4){
                int readyAmmo=mc.player.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
                if(age>1&&server!=null&&server.until>server.tick&&(scenario==6||server.ammo==0&&readyAmmo==0)){
                    heldAfterTap=true;check(op.getDataHolder().clientReloading,"tap cannot prematurely clear required/denied reload");
                }
                if(scenario==6){
                    if(age>3&&rejected&&!noticeProbe){
                        noticeProbe=true;quietIntent=op.getDataHolder().clientReloadingSinceMs;
                        var machine=(com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine)
                            com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
                        quietClock=machine.magazineReloadClock();check(quietClock!=null,"actual original completion clock exists before replay controls");
                        mc.getSingleplayerServer().execute(()->{try{
                            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);var s=p.getMainHandItem();
                            long revision=p.getPersistentData().getLong(com.atlanticpho.destiny2mod.combat.ReloadNotificationOrder.KEY);
                            check(revision>1,"prior owned notifications supplied live order");
                            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(
                                new com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload(p.getId(),s.copy(),1,false,0,0,revision),p);
                            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(
                                new com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload(p.getId(),s.copy(),0,true,0,0,revision-1),p);
                            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("D2ReloadInputNoticeBarrier"));
                        }catch(Throwable error){failure=error.toString();}});
                    }
                    if(noticeProbe){
                        var machine=(com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine)
                            com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
                        check(op.getDataHolder().clientReloadingSinceMs==quietIntent&&quietClock.equals(machine.magazineReloadClock()),"same UUID replay cannot restart or retime clock");
                    }
                    if(age>10&&noticeBarrier){check(rejected&&shots==0,"actual client event denial emitted no server shot");
                        check(server.until>server.tick,"denied loaded attack preserved active optional reload");complete(mc);}
                } else if(shots>0){
                    check(shots==1,"exactly one queued physical edge reached authoritative shot admission");
                    check(heldAfterTap,"test observed active required feed after physical release");complete(mc);
                }
            }
        }catch(Throwable error){throw new AssertionError("Source reload input client smoke",error);}
    }
}
