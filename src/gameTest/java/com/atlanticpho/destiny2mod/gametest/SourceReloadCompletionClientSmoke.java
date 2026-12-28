package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.api.event.common.GunShootEvent;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.*;
import java.nio.file.Files;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Real reload input/ACK, actual server magazine transfers, frame-level ready
 * admission and a real server shot while the untouched visual clip has time left.
 * No game clock, animation progress, loaded data or completion event is injected. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceReloadCompletionClientSmoke {
    private static final String[] WEAPONS={"mountaintop","weapon_4230965989"};
    private static int stage,age,startup,scenario,naturalTailTicks;
    private static UUID owner;
    private static volatile boolean equipped;
    private static volatile String failure;
    private static volatile ServerReceipt receipt;
    private static volatile Plan plan;
    private static final AtomicInteger serverShots=new AtomicInteger();
    private static NativeSourceStateMachine machine;
    private static String aId,bId;
    private static int capacity,reserveAfterFeed;
    private static boolean preFeed,postFeed,preReady,queued,sawTail;
    private static long preReadyRemaining,queuedAtTick;
    private static double queuedPhase,queuedClip,readyPhase;
    private static final JsonArray rows=new JsonArray();
    private record Plan(long start,long feed,long ready,long end,int duration) {}
    private record ServerReceipt(long tick,long until,int ammo,int reserve,String instance,
                                 int aAmmo,int aReserve,int bAmmo,int bReserve) {}
    private static String weapon(){return WEAPONS[scenario/3];}
    private static int kind(){return scenario%3;}
    private static boolean enabled(){String scope=System.getProperty("destiny2mod.sourceSmokeScope","");
        return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&(scope.equals("reload_completion")||scope.equals("reload_deadline"));}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Reload completion: "+why+"; "+state());}
    private static String state(){return "weapon="+(scenario<6?weapon():"done")+" kind="+(scenario%3)+" stage="+stage+" age="+age
        +" plan="+plan+" server="+receipt+" shots="+serverShots+" action="+(machine==null?"none":machine.currentSourceAction());}
    private static void next(int value){stage=value;age=0;}
    private static ObjectAnimationRunner runner(){var r=machine.getAnimationController().getAnimation(0);
        while(r!=null&&r.getTransitionTo()!=null)r=r.getTransitionTo();return r;}
    private static boolean reloadAction(){return "reload_full".equals(machine.currentSourceAction())||"reload_empty".equals(machine.currentSourceAction());}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> action){
        mc.getSingleplayerServer().execute(()->{try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);
            check(p!=null,"server owner exists");action.accept(p);
        }catch(Throwable t){failure=t.toString();Destiny2Mod.LOGGER.error("[SourceReloadCompletionClient] SERVER_FAIL",t);}});
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void observe(PlayerTickEvent.Post event){
        if(!enabled()||owner==null||!(event.getEntity() instanceof ServerPlayer p)||!owner.equals(p.getUUID()))return;
        var stack=p.getMainHandItem();if(!(stack.getItem() instanceof GunItem gun))return;
        var tag=p.getPersistentData().getCompound("d2_magazine_reload");
        if(tag.contains("feed"))plan=new Plan(tag.getLong("start"),tag.getLong("feed"),tag.getLong("ready"),tag.getLong("end"),
            stack.getOrDefault(ModDataComponents.GUN_RELOAD_DURATION.get(),0));
        var a=p.getInventory().getItem(0);var b=p.getInventory().getItem(1);
        receipt=new ServerReceipt(p.level().getGameTime(),p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()),gun.getCurrentAmmoCount(stack),
            stack.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0),ShotContext.weaponId(stack),
            a.getOrDefault(ModDataComponents.GUN_AMMO.get(),0),a.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0),
            b.getOrDefault(ModDataComponents.GUN_AMMO.get(),0),b.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0));
    }
    @SubscribeEvent public static void accepted(GunShootEvent event){
        if(enabled()&&event.getLogicalSide()==LogicalSide.SERVER&&owner!=null&&owner.equals(event.getShooter().getUUID()))serverShots.incrementAndGet();
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!enabled()||stage!=2||kind()!=1||plan==null||!postFeed||queued)return;
        var mc=Minecraft.getInstance();if(mc.player==null||receipt==null)return;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        long remaining=op.getDataHolder().clientReloadReadyTimestamp-System.currentTimeMillis();
        // At 60 FPS this samples the last one or two rendered frames before
        // readiness rather than rounding the assertion to a 20 Hz client tick.
        if(!preReady&&remaining>0&&remaining<=40){
            check(op.shoot()==ShootResult.IS_RELOADING,"last rendered frame before native readiness rejects attack");
            preReady=true;preReadyRemaining=remaining;
        }
        if(preReady&&remaining<=0&&receipt.tick>=plan.ready){
            var r=runner();check(reloadAction()&&r!=null&&!r.isHolding(),"visual tail remains at the actual readiness gate");
            queuedPhase=r.getProgressNs()/1e9;queuedClip=r.getAnimation().getMaxEndTimeS();
            check(queuedPhase<queuedClip-.03,"readiness occurs before the untouched visual clip ends");
            var result=op.shoot();check(result==ShootResult.SUCCESS,"single short attack immediately after readiness accepted: "+result);
            queued=true;queuedAtTick=receipt.tick;sawTail=true;next(3);
        }
    }
    private static ItemStack create(String slug,boolean modified){
        var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+slug+"_gun")));
        check(stack.getItem() instanceof GunItem,"actual weapon registered");
        ((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),0);stack.set(ModDataComponents.GUN_RESERVE.get(),2*GunDataAccess.magazineSize(stack));
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty().withMasterworkStat(WeaponPerkData.MasterworkStat.RELOAD)
            .withMasterwork(modified?10:0,0,0));return stack;
    }
    private static void complete(Minecraft mc){
        var row=new JsonObject();row.addProperty("weapon",weapon());row.addProperty("scenario",switch(kind()){
            case 0->"natural_visual_tail";case 1->"modified_short_attack_at_readiness";default->"switch_after_feed_same_item_identity";});
        row.add("server_plan",new Gson().toJsonTree(plan));row.addProperty("feed_ticks",plan.feed-plan.start);
        row.addProperty("ready_ticks",plan.ready-plan.start);row.addProperty("full_ticks",plan.end-plan.start);
        row.addProperty("pre_feed_attack_blocked",preFeed);row.addProperty("post_feed_pre_ready_attack_blocked",postFeed);
        row.addProperty("last_pre_ready_rendered_frame_ms",preReadyRemaining);row.addProperty("real_server_shots",serverShots.get());
        row.addProperty("shot_source_phase",queuedPhase);row.addProperty("shot_source_clip_end",queuedClip);
        row.addProperty("shot_server_tick",queuedAtTick);row.addProperty("ready_source_phase",readyPhase);
        row.addProperty("natural_tail_ticks",naturalTailTicks);row.addProperty("passed",true);rows.add(row);
        try{String name=System.getProperty("destiny2mod.sourceSmokeScope","").equals("reload_deadline")?"source-reload-deadline-acceptance.json":"source-reload-completion-acceptance.json";
            Files.writeString(mc.gameDirectory.toPath().resolve(name),new GsonBuilder().setPrettyPrinting().create().toJson(rows));}
        catch(Exception e){throw new IllegalStateException(e);}
        Destiny2Mod.LOGGER.info("[SourceReloadCompletionClient] SCENARIO_PASS {}",row);scenario++;next(0);
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        if(scenario==6){Destiny2Mod.LOGGER.info("[SourceReloadCompletionClient] PASS both source weapons, exact feed, readiness, full visual clocks, short attack and identity: {}",rows);mc.stop();return;}
        age++;check(age<450,"stage timeout");var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        switch(stage){
            case 0->{
                mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.player.getInventory().selected=0;
                owner=mc.player.getUUID();equipped=false;receipt=null;plan=null;machine=null;serverShots.set(0);
                preFeed=postFeed=preReady=queued=sawTail=false;preReadyRemaining=queuedAtTick=0;queuedPhase=queuedClip=readyPhase=0;naturalTailTicks=0;
                String selected=weapon();boolean modified=kind()==1;
                server(mc,p->{var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                    for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
                        level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                        for(int y=80;y<=84;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());}
                    p.setGameMode(GameType.SURVIVAL);p.setHealth(p.getMaxHealth());p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                    p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);GunItem.clearReloadSession(p);p.getInventory().clearContent();p.getInventory().selected=0;
                    var a=create(selected,modified);var b=create(selected,false);aId=ShotContext.weaponId(a);bId=ShotContext.weaponId(b);
                    check(!aId.equals(bId),"same-item fixture has independent instance identity");
                    p.getInventory().setItem(0,a);p.getInventory().setItem(1,b);p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();p.inventoryMenu.broadcastChanges();equipped=true;});next(1);
            }
            case 1->{
                if(!equipped||receipt==null||age<60||!aId.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                var stack=mc.player.getMainHandItem();capacity=GunDataAccess.magazineSize(stack);reserveAfterFeed=capacity;
                check(GunDataAccess.hasNativeMagazineCompletion(stack),"owned current original completion is loaded");
                machine=(NativeSourceStateMachine)TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine();
                op.reload();check(reloadAction(),"real local reload request enters native machine");next(2);
            }
            case 2->{
                if(plan==null||receipt==null||!aId.equals(receipt.instance))return;
                var stack=mc.player.getMainHandItem();var p=plan;var s=receipt;
                check(p.feed-p.start==GunDataAccess.magazineFeedTicks(stack,p.duration),"actual original feed timestamp");
                check(p.ready-p.start==GunDataAccess.magazineReadyTicks(stack,p.duration)&&p.end-p.start==p.duration,"independent readiness/full deadline");
                check(p.feed<p.ready&&p.ready<p.end,"source provides three distinct points");
                var clock=machine.magazineReloadClock();
                if(s.tick<p.ready){check(clock!=null,"source clock survives its gameplay phase");
                    check(clock.completionMillis()==p.duration*50,"actual server ACK controls full visual duration");}
                var r=runner();check(r!=null&&Math.abs(r.getPlaybackRate()-r.getAnimation().getMaxEndTimeS()*1000/(p.duration*50))<1e-6,"full original clip / evaluated D rate");
                if(s.tick<p.feed){
                    check(s.ammo==0&&s.reserve==2*capacity&&serverShots.get()==0,"no pre-feed ammo or reserve consumption");
                    if(!preFeed&&age>2){check(op.shoot()==ShootResult.IS_RELOADING,"real pre-feed attack preserves empty reload");preFeed=true;}
                    return;
                }
                check(preFeed,"pre-feed actual input exercised");
                check(s.ammo==capacity&&s.reserve==reserveAfterFeed&&serverShots.get()==0,"feed happens exactly once before readiness");
                if(s.tick<p.ready){
                    check(s.until==p.ready,"server remains blocked only until native readiness");
                    if(!postFeed&&stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==capacity){
                        check(op.shoot()==ShootResult.IS_RELOADING,"filled magazine still waits for independent original readiness");postFeed=true;
                        if(kind()==2){mc.player.getInventory().selected=1;mc.player.connection.send(new ServerboundSetCarriedItemPacket(1));next(4);}
                    }
                    return;
                }
                check(postFeed,"post-feed/pre-ready actual input exercised");
                if(kind()==1){check(preReady||age<200,"last pre-ready frame must be sampled");return;}
                check(s.until<=s.tick,"original readiness releases server lock before full clip");
                check(reloadAction()&&!r.isHolding()&&r.getProgressNs()/1e9<r.getAnimation().getMaxEndTimeS(),"natural visual tail is still playing after readiness");
                readyPhase=r.getProgressNs()/1e9;sawTail=true;next(5);
            }
            case 3->{
                if(receipt==null||serverShots.get()==0)return;
                if(receipt.ammo!=capacity-1){check(age<10,"server shot reaches atomic post-tick ammo receipt");return;}
                check(serverShots.get()==1&&receipt.ammo==capacity-1&&receipt.reserve==reserveAfterFeed,"one short attack produces exactly one server shot without another reserve transfer");
                check(queuedAtTick<plan.end&&sawTail&&preReady,"server accepts the short attack before full visual end");
                check(!reloadAction(),"actual accepted shot cancels only the remaining visual tail");complete(mc);
            }
            case 4->{
                if(receipt==null||age<30||!bId.equals(receipt.instance)||!bId.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                check(receipt.until==0&&receipt.aAmmo==capacity&&receipt.aReserve==reserveAfterFeed,"switch preserves old instance's earned feed exactly once");
                check(receipt.bAmmo==0&&receipt.bReserve==2*capacity&&serverShots.get()==0,"same-item replacement never inherits old feed");
                check(!op.getDataHolder().clientReloading,"switch retires old local reload intent");
                mc.player.getInventory().selected=0;mc.player.connection.send(new ServerboundSetCarriedItemPacket(0));next(6);
            }
            case 5->{
                naturalTailTicks++;check(serverShots.get()==0&&receipt.ammo==capacity&&receipt.reserve==reserveAfterFeed,"natural tail never repeats transfer");
                if(!reloadAction()){check(sawTail&&naturalTailTicks>=2,"full visual tail finishes naturally after ready");complete(mc);}
            }
            case 6->{
                if(receipt==null||age<20||!aId.equals(receipt.instance))return;
                check(receipt.ammo==capacity&&receipt.reserve==reserveAfterFeed&&receipt.until==0,"return to old instance preserves settled ammo and cleared session");complete(mc);
            }
        }
    }
}
