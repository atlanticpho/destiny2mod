package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.sound.GunSoundInstance;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.SourceReloadClock;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Resends an actual A reload acknowledgement through the server connection
 * after the real client has switched to same-item instance B. No direct call to
 * the payload handler, identity predicate, animation trigger or client flags. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceReloadAckIdentityClientSmoke {
    private static final String WEAPON="weapon_4230965989",BARRIER="D2ReloadIdentityBarrier:";
    private static final Map<String,Object> receipt=new LinkedHashMap<>();
    private static final AtomicInteger sourceSounds=new AtomicInteger();
    private static UUID owner;
    private static int stage,age,startup,quietSounds,positiveSounds;
    private static boolean prepared;
    private static volatile boolean ready,aStarted;
    private static volatile String failure,aId,bId;
    private static volatile int receivedBarrier;
    private static volatile ServerMessageGunReload delayedA;
    private static volatile ServerState serverState;
    private static NativeSourceStateMachine bMachine;
    private static ObjectAnimationRunner bRunner;
    private static SourceReloadClock bClock;
    private static long quietIntentTimestamp;
    private static double quietRate;
    private record ServerState(String instance,long tick,long until,int duration,int ammo,int reserve) {}
    private SourceReloadAckIdentityClientSmoke() {}
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&"reload_identity".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Reload ACK identity: "+why);}
    private static void next(int value){stage=value;age=0;}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){
        var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);check(p!=null,"real integrated server owner exists");task.accept(p);}
            catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[SourceReloadAckIdentity] SERVER_FAIL",error);}
        });
    }
    @SubscribeEvent public static void barrier(ClientChatReceivedEvent.System event){
        if(!enabled())return;String value=event.getMessage().getString();
        if(value.startsWith(BARRIER)){receivedBarrier=Integer.parseInt(value.substring(BARRIER.length()));event.setCanceled(true);}
    }
    @SubscribeEvent public static void sound(PlaySoundEvent event){
        if(enabled()&&event.getOriginalSound() instanceof GunSoundInstance sound&&sound.getRegistryName()!=null
                &&sound.getRegistryName().getPath().startsWith(WEAPON+".")){
            sourceSounds.incrementAndGet();Destiny2Mod.LOGGER.info("[SourceReloadAckIdentity] SOURCE_SOUND stage={} name={}",stage,sound.getRegistryName());
        }
    }
    @SubscribeEvent public static void observe(PlayerTickEvent.Post event){
        if(!enabled()||owner==null||!(event.getEntity() instanceof ServerPlayer p)||!owner.equals(p.getUUID()))return;
        var stack=p.getMainHandItem();if(!(stack.getItem() instanceof GunItem gun))return;
        serverState=new ServerState(ShotContext.weaponId(stack),p.level().getGameTime(),p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()),
            stack.getOrDefault(ModDataComponents.GUN_RELOAD_DURATION.get(),0),gun.getCurrentAmmoCount(stack),stack.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0));
    }
    private static void send(ServerPlayer p,ServerMessageGunReload message,int barrier){
        NetworkHandler.sendToClientPlayer(message,p);p.sendSystemMessage(Component.literal(BARRIER+barrier));
        Destiny2Mod.LOGGER.info("[SourceReloadAckIdentity] SERVER_SEND barrier={} announced={} held={} cancelled={} duration={}",
            barrier,ShotContext.weaponId(message.gunItemStack()),ShotContext.weaponId(p.getMainHandItem()),message.cancelled(),message.durationMs());
    }
    private static NativeSourceStateMachine machine(ItemStack stack){return (NativeSourceStateMachine)TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine();}
    private static ObjectAnimationRunner runner(NativeSourceStateMachine machine){
        var result=machine.getAnimationController().getAnimation(0);while(result!=null&&result.getTransitionTo()!=null)result=result.getTransitionTo();return result;
    }
    private static boolean reloadAction(NativeSourceStateMachine machine){return "reload_full".equals(machine.currentSourceAction())||"reload_empty".equals(machine.currentSourceAction());}
    private static void sameB(Minecraft mc){
        check(bId.equals(ShotContext.weaponId(mc.player.getMainHandItem())),"same-item B remains actually held");
        check(machine(mc.player.getMainHandItem())==bMachine&&bMachine.isInitialized(),"B retains its initialized shared native machine");
        check(bId.equals(ShotContext.weaponId(bMachine.getContext().getCurrentGunItem())),"B currentContext is never replaced by stale A");
    }
    private static void unchangedIdleB(Minecraft mc){
        sameB(mc);var holder=IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder();
        check(!holder.clientReloading&&holder.clientReloadingSinceMs==quietIntentTimestamp,"old A ACK cannot set B reload intent or its timestamp");
        check(bMachine.magazineReloadClock()==null&&!reloadAction(bMachine),"old A ACK cannot create B reload clock/action");
        check(runner(bMachine)==bRunner&&Double.compare(bRunner.getPlaybackRate(),quietRate)==0,"old A ACK cannot replace or retime B runner");
        check(sourceSounds.get()==quietSounds,"old A ACK emits no source weapon sound");
    }
    private static ItemStack gun(){
        var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+WEAPON+"_gun"));check(item instanceof GunItem,"real source gun registered");
        var stack=new ItemStack(item);((GunItem)item).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),GunDataAccess.magazineSize(stack));return stack;
    }
    private static void prepare(Minecraft mc){
        prepared=true;owner=mc.player.getUUID();mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
        mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        mc.player.getInventory().selected=0;
        server(mc,p->{
            var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
            for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
                level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                for(int y=80;y<=84;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
            }
            p.setGameMode(GameType.SURVIVAL);p.setHealth(p.getMaxHealth());p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
            p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);GunItem.clearReloadSession(p);p.getInventory().clearContent();p.getInventory().selected=0;
            var a=gun();var b=gun();aId=ShotContext.weaponId(a);bId=ShotContext.weaponId(b);
            check(ItemStack.isSameItem(a,b)&&!aId.equals(bId),"fixture uses same item with two genuine unique weapon UUIDs");
            p.getInventory().setItem(0,a);p.getInventory().setItem(1,b);p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();
            p.inventoryMenu.broadcastChanges();ready=true;
        });next(1);
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        if(!prepared){prepare(mc);return;}check(++age<400,"stage "+stage+" timeout");
        switch(stage){
            case 1->{if(ready&&age>60&&aId.equals(ShotContext.weaponId(mc.player.getMainHandItem()))){
                server(mc,p->{var a=p.getMainHandItem();GunItem.reload(p,a);int ticks=a.getOrDefault(ModDataComponents.GUN_RELOAD_DURATION.get(),0);
                    check(ticks>0&&p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>p.level().getGameTime(),"A actually starts server reload");
                    delayedA=new ServerMessageGunReload(p.getId(),a.copy(),ticks*50,false);aStarted=true;});next(2);
            }}
            case 2->{if(aStarted&&reloadAction(machine(mc.player.getMainHandItem()))&&age>3){
                receipt.put("a_original_reload_duration_ms",delayedA.durationMs());
                mc.player.getInventory().selected=1;mc.player.connection.send(new ServerboundSetCarriedItemPacket(1));next(3);
            }}
            case 3->{if(age>60&&serverState!=null&&bId.equals(serverState.instance)&&bId.equals(ShotContext.weaponId(mc.player.getMainHandItem()))){
                bMachine=machine(mc.player.getMainHandItem());check(bMachine.isInitialized(),"real B draw initialized native machine");
                check(bId.equals(ShotContext.weaponId(bMachine.getContext().getCurrentGunItem()))&&"idle".equals(bMachine.currentSourceAction()),"real switch settles into B original idle");
                check(bMachine.magazineReloadClock()==null,"switch cleared A reload clock");bRunner=runner(bMachine);check(bRunner!=null,"B idle runner exists");
                var holder=IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder();check(!holder.clientReloading,"switch clears old reload intent");
                quietIntentTimestamp=holder.clientReloadingSinceMs;quietRate=bRunner.getPlaybackRate();quietSounds=sourceSounds.get();
                server(mc,p->{check(bId.equals(ShotContext.weaponId(p.getMainHandItem())),"server also holds B before delayed A ACK");send(p,delayedA,1);});next(4);
            }}
            case 4->{unchangedIdleB(mc);if(receivedBarrier>=1&&age>12){
                receipt.put("stale_a_start_rejected",true);receipt.put("stale_a_start_emitted_sounds",sourceSounds.get()-quietSounds);positiveSounds=sourceSounds.get();
                server(mc,p->{check(bId.equals(ShotContext.weaponId(p.getMainHandItem())),"positive control starts actual B");GunItem.reload(p,p.getMainHandItem());
                    check(p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>p.level().getGameTime(),"B actually starts normal server reload");p.sendSystemMessage(Component.literal(BARRIER+2));});next(5);
            }}
            case 5->{sameB(mc);if(receivedBarrier>=2&&reloadAction(bMachine)&&bMachine.magazineReloadClock()!=null&&age>8){
                check(IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder().clientReloading,"current B normal ACK sets reload intent");
                check(serverState!=null&&bId.equals(serverState.instance)&&bMachine.magazineReloadClock().completionMillis()==serverState.duration*50,"current B ACK installs actual server duration");
                bRunner=runner(bMachine);bClock=bMachine.magazineReloadClock();receipt.put("b_normal_ack_accepted",true);receipt.put("b_original_reload_duration_ms",bClock.completionMillis());
                server(mc,p->send(p,new ServerMessageGunReload(delayedA.entityId(),delayedA.gunItemStack(),0,true),3));next(6);
            }}
            case 6->{sameB(mc);
                check(reloadAction(bMachine)&&bMachine.magazineReloadClock().equals(bClock)&&runner(bMachine)==bRunner,"old A cancel ACK cannot cancel or replace active B clock/runner");
                check(IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder().clientReloading,"old A cancel ACK cannot clear active B intent");
                if(receivedBarrier>=3&&age>8){receipt.put("stale_a_cancel_rejected_while_b_reloading",true);next(7);}
            }
            case 7->{sameB(mc);if(serverState!=null&&bId.equals(serverState.instance)&&serverState.until==0
                    &&serverState.ammo==GunDataAccess.magazineSize(mc.player.getMainHandItem())
                    &&mc.player.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==serverState.ammo){
                check(serverState.reserve==1,"actual B tactical reload consumes only missing rounds");
                check(sourceSounds.get()>positiveSounds,"normal B reload emitted real source audio events; negative audio observation was live");
                receipt.put("same_item",true);receipt.put("a_uuid",aId);receipt.put("b_uuid",bId);receipt.put("same_b_context_and_clock_preserved",true);
                receipt.put("b_server_feed_completed",true);receipt.put("b_server_ammo",serverState.ammo);receipt.put("b_server_reserve",serverState.reserve);
                receipt.put("normal_b_source_audio_events",sourceSounds.get()-positiveSounds);receipt.put("ordered_network_barriers_received",receivedBarrier);receipt.put("status","PASS");
                try{Files.writeString(mc.gameDirectory.toPath().resolve("source-reload-ack-identity-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt));}
                catch(Exception error){throw new IllegalStateException(error);}Destiny2Mod.LOGGER.info("[SourceReloadAckIdentity] PASS {}",receipt);next(99);mc.stop();
            }}
            case 99->{}
            default->throw new AssertionError("Unknown reload ACK stage "+stage);
        }
    }
}
