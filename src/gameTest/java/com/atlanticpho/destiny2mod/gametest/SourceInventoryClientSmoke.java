package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner;
import com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeActionSelector;
import com.atlanticpho.destiny2mod.client.gui.GuardianInventoryScreen;
import com.atlanticpho.destiny2mod.client.gui.GuardianMenuSession;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.item.SourceSwordItem;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.StringReader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Real inventory menu packets and entity/render ticks in the disposable client
 * world. This fixture belongs to gameTest and is excluded from the release JAR. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceInventoryClientSmoke {
    private static final String RIFLE="weapon_1392919471", OTHER="weapon_3281285075";
    private static final boolean ADS_ONLY=Boolean.getBoolean("destiny2mod.inventoryAdsOnly");
    private static final JsonArray results=new JsonArray();
    private static final List<Scenario> scenarios=new ArrayList<>();
    private static boolean prepared,started,verifying;
    private static volatile boolean fixtureReady,serverVerified;
    private static volatile String failure;
    private static int scenario,elapsed,totalTicks;
    private static final java.util.concurrent.atomic.AtomicInteger assertions=new java.util.concurrent.atomic.AtomicInteger();
    private static long frames,scenarioFrames;
    private static String firstInstance,secondInstance,otherInstance;
    private static AnimationStateMachine<GunAnimationStateContext> detached;
    private static ObjectAnimationRunner detachedRunner;
    private static String detachedSlug;
    private record Scenario(String name,Runnable begin,Runnable verify,int settleTicks,String waitAction){}

    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
            &&"inventory".equals(System.getProperty("destiny2mod.sourceSmokeScope","")))frames++;
    }
    private static void check(boolean value,String detail){
        assertions.incrementAndGet();
        if(!value)throw new AssertionError("Inventory smoke ["+(scenario<scenarios.size()?scenarios.get(scenario).name():"fixture")+"]: "+detail);
    }
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> action){
        var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                if(player==null)throw new AssertionError("Missing server player");action.accept(player);
            }catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[SourceInventorySmoke] SERVER_FAIL",error);}
        });
    }
    private static ItemStack gun(String slug){
        var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());
        ((GunItem)stack.getItem()).initializeStoredComponents(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),100);
        ShotContext.ensureWeaponId(stack);return stack;
    }
    private static AnimationStateMachine<GunAnimationStateContext> machine(Minecraft mc){
        return TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
    }
    private static ObjectAnimationRunner runner(AnimationStateMachine<GunAnimationStateContext> state){
        var context=state.getContext();check(context!=null,"active context exists");
        var runner=state.getAnimationController().getAnimation(context.getTrack(0,0));
        while(runner!=null&&runner.getTransitionTo()!=null)runner=runner.getTransitionTo();return runner;
    }
    private static void remember(Minecraft mc){
        detached=machine(mc);detachedRunner=runner(detached);
        detachedSlug=IGun.getIGunOrNull(mc.player.getMainHandItem()).getGunId(mc.player.getMainHandItem()).getPath();
    }
    private static void click(Minecraft mc,int slot,ClickType type){
        check(mc.gameMode!=null,"game mode available");
        check(mc.screen instanceof InventoryScreen||mc.screen instanceof GuardianInventoryScreen,"real inventory screen open");
        check(!mc.screen.isPauseScreen(),"inventory keeps entity ticks running");
        mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId,slot,0,type,mc.player);
    }
    private static void open(Minecraft mc){if(!(mc.screen instanceof InventoryScreen))mc.setScreen(new InventoryScreen(mc.player));}
    private static void detach(Minecraft mc,int slot,ClickType type){open(mc);remember(mc);click(mc,slot,type);}
    private static void restore(Minecraft mc,int slot){open(mc);click(mc,slot,ClickType.PICKUP);click(mc,36,ClickType.PICKUP);}
    private static void detached(){
        check(detached!=null&&!detached.isInitialized(),"old state machine exited");
        // KeepingItemRenderer may retain the authored holster clip on a snapshot
        // after exit. It must not leave the former idle/reload/draw driving the
        // now-empty selected slot, and its context must remain a valid weapon.
        var allowed=clips(Minecraft.getInstance(),detachedSlug,"put_away");
        for(int track=0;track<64;track++){
            var active=detached.getAnimationController().getAnimation(track);
            if(active==null)continue;
            while(active.getTransitionTo()!=null)active=active.getTransitionTo();
            check(allowed.contains(active.getAnimation().name),"only the source snapshot holster may remain on old track "+track);
            check(IGun.getIGunOrNull(detached.getContext().getCurrentGunItem())!=null,"holster uses a live detached weapon snapshot");
        }
    }
    private static void noGun(Minecraft mc){check(IGun.getIGunOrNull(mc.player.getMainHandItem())==null,"selected slot no longer owns a gun");detached();}
    private static Set<String> clips(Minecraft mc,String slug,String action){
        try(var reader=mc.getResourceManager().getResourceOrThrow(ResourceLocation.parse("destiny2_gunpack:native/"+slug+"_runtime.json")).openAsReader()){
            var data=JsonParser.parseReader(reader).getAsJsonObject();var inputs=new HashMap<Integer,String>();
            data.getAsJsonObject("context").entrySet().forEach(e->inputs.put(Integer.valueOf(e.getKey()),e.getValue().getAsString()));
            if(data.has("action_contexts")&&data.getAsJsonObject("action_contexts").has(action))
                data.getAsJsonObject("action_contexts").getAsJsonObject(action).entrySet().forEach(e->inputs.put(Integer.valueOf(e.getKey()),e.getValue().getAsString()));
            var selector=new NativeActionSelector(new StringReader(data.get("selectors").toString()));var expected=new HashSet<String>();
            selector.choices(action,inputs).forEach(c->expected.add(c.animation()));
            if(data.getAsJsonObject("motion_overrides").has(action))expected.add(data.getAsJsonObject("motion_overrides").get(action).getAsString());
            return expected;
        }catch(java.io.IOException error){throw new AssertionError(error);}
    }
    private static void active(Minecraft mc,String slug,String instance,String action){
        var stack=mc.player.getMainHandItem();check(instance.equals(ShotContext.weaponId(stack)),"expected weapon instance in main hand");
        var state=machine(mc);check(state.isInitialized(),"new state machine initialized");
        check(instance.equals(ShotContext.weaponId(state.getContext().getCurrentGunItem())),"context belongs to current weapon instance");
        var current=runner(state);check(current!=null,"current weapon has active track");
        check(clips(mc,slug,action).contains(current.getAnimation().name),"original "+action+" selected, actual="+current.getAnimation().name);
        check(current.isRunning()||current.isHolding()||current.isTransitioning(),"current source runner active");
        if(action.equals("idle"))check(current.getProgressNs()>0,"idle advanced through render clock");
    }
    private static void replacement(Minecraft mc,String slug,String instance){
        active(mc,slug,instance,"ready");var state=machine(mc);
        if(state!=detached)detached();
        var current=state.getAnimationController().getAnimation(state.getContext().getTrack(0,0));
        while(current!=null){check(current!=detachedRunner,"old instance runner cannot leak into new draw");current=current.getTransitionTo();}
    }
    private static void add(String name,Runnable begin,Runnable verify,int settleTicks){scenarios.add(new Scenario(name,begin,verify,settleTicks,null));}
    private static void addAction(String name,Runnable begin,Runnable verify,int settleTicks,String action){scenarios.add(new Scenario(name,begin,verify,settleTicks,action));}
    private static void guardianClick(Minecraft mc,int index){
        check(mc.screen instanceof GuardianInventoryScreen,"actual MOD inventory page open");
        var screen=(GuardianInventoryScreen)mc.screen;var slot=screen.getMenu().getSlot(index);
        double x=screen.getGuiLeft()+slot.x+8,y=screen.getGuiTop()+slot.y+8;
        screen.mouseClicked(x,y,0);screen.mouseReleased(x,y,0);
    }
    private static void prepare(Minecraft mc){
        prepared=true;mc.player.getInventory().selected=0;mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        server(mc,p->{
            p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();p.getInventory().selected=0;
            p.inventoryMenu.setCarried(ItemStack.EMPTY);var first=gun(RIFLE);var second=gun(RIFLE);var other=gun(OTHER);
            firstInstance=ShotContext.weaponId(first);secondInstance=ShotContext.weaponId(second);otherInstance=ShotContext.weaponId(other);
            p.getInventory().setItem(0,first);p.getInventory().setItem(10,second);p.getInventory().setItem(11,other);
            p.getInventory().setItem(12,new ItemStack(Items.STONE));
            var swordItem=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_1270948323_gun"));
            check(swordItem instanceof SourceSwordItem,"source sword fixture registered");var sword=new ItemStack(swordItem);
            ((SourceSwordItem)swordItem).initializeStoredComponents(sword);sword.set(ModDataComponents.GUN_RESERVE.get(),100);
            ShotContext.ensureWeaponId(sword);p.getInventory().setItem(13,sword);
            p.inventoryMenu.broadcastChanges();fixtureReady=true;
        });
        add("original_idle",()->open(mc),()->active(mc,RIFLE,firstInstance,"idle"),100);
        add("pickup_selected_gun",()->detach(mc,36,ClickType.PICKUP),()->{
            noGun(mc);check(firstInstance.equals(ShotContext.weaponId(mc.player.inventoryMenu.getCarried())),"original weapon on cursor");
        },8);
        add("place_in_backpack",()->click(mc,9,ClickType.PICKUP),()->{
            noGun(mc);check(mc.player.inventoryMenu.getCarried().isEmpty(),"cursor empty after placement");
            check(firstInstance.equals(ShotContext.weaponId(mc.player.getInventory().getItem(9))),"original weapon in backpack");
        },8);
        add("restore_from_backpack",()->restore(mc,9),()->active(mc,RIFLE,firstInstance,"idle"),100);
        addAction("swap_same_type_distinct_instance",()->detach(mc,10,ClickType.SWAP),()->replacement(mc,RIFLE,secondInstance),1,"ready");
        add("same_type_new_idle",()->{},()->active(mc,RIFLE,secondInstance,"idle"),100);
        add("swap_to_non_gun",()->detach(mc,12,ClickType.SWAP),()->{noGun(mc);check(mc.player.getMainHandItem().is(Items.STONE),"ordinary item equipped");},8);
        add("restore_from_non_gun",()->click(mc,12,ClickType.SWAP),()->active(mc,RIFLE,secondInstance,"idle"),100);
        add("swap_to_source_sword",()->detach(mc,13,ClickType.SWAP),()->{detached();check(mc.player.getMainHandItem().getItem() instanceof SourceSwordItem,"source sword equipped");},8);
        add("restore_from_sword",()->click(mc,13,ClickType.SWAP),()->active(mc,RIFLE,secondInstance,"idle"),100);
        addAction("swap_different_gun_type",()->detach(mc,11,ClickType.SWAP),()->replacement(mc,OTHER,otherInstance),1,"ready");
        add("different_type_idle",()->{},()->active(mc,OTHER,otherInstance,"idle"),100);
        add("restore_rifle",()->click(mc,11,ClickType.SWAP),()->active(mc,RIFLE,secondInstance,"idle"),100);
        add("quick_move_selected_gun",()->detach(mc,36,ClickType.QUICK_MOVE),()->{
            noGun(mc);check(secondInstance.equals(ShotContext.weaponId(mc.player.getInventory().getItem(9))),"quick move reaches empty backpack slot");
        },8);
        add("restore_after_quick_move",()->restore(mc,9),()->active(mc,RIFLE,secondInstance,"idle"),100);
        addAction("reload_is_actually_playing",()->{mc.setScreen(null);IClientPlayerGunOperator.fromLocalPlayer(mc.player).reload();},()->active(mc,RIFLE,secondInstance,"reload_full"),4,"reload_full");
        add("pickup_during_reload",()->detach(mc,36,ClickType.PICKUP),()->noGun(mc),8);
        addAction("restore_starts_original_draw",()->click(mc,36,ClickType.PICKUP),()->active(mc,RIFLE,secondInstance,"ready"),1,"ready");
        add("pickup_during_draw",()->detach(mc,36,ClickType.PICKUP),()->noGun(mc),8);
        add("place_after_draw_interruption",()->click(mc,9,ClickType.PICKUP),()->noGun(mc),8);
        add("final_restore_idle",()->restore(mc,9),()->active(mc,RIFLE,secondInstance,"idle"),100);
        add("guardian_page_pickup",()->{
            new GuardianMenuSession(null).open(1);remember(mc);guardianClick(mc,36);
        },()->{noGun(mc);check(secondInstance.equals(ShotContext.weaponId(mc.player.inventoryMenu.getCarried())),"MOD page weapon on cursor");},8);
        add("guardian_page_place_in_backpack",()->guardianClick(mc,9),()->{
            noGun(mc);check(secondInstance.equals(ShotContext.weaponId(mc.player.getInventory().getItem(9))),"MOD page weapon placed in backpack");
        },8);
        add("guardian_page_restore",()->{guardianClick(mc,9);guardianClick(mc,36);},()->active(mc,RIFLE,secondInstance,"idle"),100);
        if(ADS_ONLY){
            scenarios.clear();
            add("ads_only_fixture_idle",()->{},()->active(mc,RIFLE,firstInstance,"idle"),100);
        }
        addAction("ads_is_actually_playing",()->{
            mc.setScreen(null);mc.options.keyUse.setDown(true);
        },()->{
            var operator=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
            check(operator.isAim(),"actual held aim input accepted");
            check(operator.getClientAimingProgress(1)>0.99f,"actual ADS clock reached aimed pose");
            active(mc,RIFLE,ADS_ONLY?firstInstance:secondInstance,"iron_sight_idle");
        },40,"iron_sight_idle");
        add("pickup_during_ads",()->{
            mc.options.keyUse.setDown(false);detach(mc,36,ClickType.PICKUP);
        },()->{
            noGun(mc);var operator=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
            check(!operator.isAim(),"inventory move cancels aim intent");
            check(operator.getClientAimingProgress(1)==0,"empty hand releases ADS clock");
            check((ADS_ONLY?firstInstance:secondInstance).equals(ShotContext.weaponId(mc.player.inventoryMenu.getCarried())),"aimed weapon on cursor");
        },8);
        add("restore_after_ads_interruption",()->click(mc,36,ClickType.PICKUP),()->{
            active(mc,RIFLE,ADS_ONLY?firstInstance:secondInstance,"idle");
            check(!IClientPlayerGunOperator.fromLocalPlayer(mc.player).isAim(),"restored weapon has no stale aim input");
        },100);
    }
    private static String signature(ItemStack stack){
        return stack.isEmpty()?"empty":BuiltInRegistries.ITEM.getKey(stack.getItem())+"#"+ShotContext.weaponId(stack)+"#"+stack.getCount();
    }
    private static void verifyServer(Minecraft mc){
        var expected=new String[36];for(int i=0;i<expected.length;i++)expected[i]=signature(mc.player.getInventory().getItem(i));
        String cursor=signature(mc.player.inventoryMenu.getCarried());serverVerified=false;
        server(mc,p->{
            for(int i=0;i<expected.length;i++)check(expected[i].equals(signature(p.getInventory().getItem(i))),"authoritative server inventory slot "+i);
            check(cursor.equals(signature(p.inventoryMenu.getCarried())),"authoritative server cursor");
            check(p.getInventory().selected==0,"authoritative selected hotbar slot");serverVerified=true;
        });
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);
        check(++totalTicks<3200,"overall regression timeout");mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(!prepared){prepare(mc);return;}
        mc.player.getInventory().selected=0;
        if(!fixtureReady||firstInstance==null||!started&&scenario==0&&!firstInstance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
        if(scenario>=scenarios.size()){finish(mc);return;}
        var current=scenarios.get(scenario);
        if(!started){started=true;elapsed=0;scenarioFrames=frames;current.begin().run();return;}
        if(!verifying){
            if(++elapsed<current.settleTicks())return;
            if(current.waitAction()!=null){
                check(elapsed<200,"original "+current.waitAction()+" became active before interruption");
                var held=mc.player.getMainHandItem();var display=TimelessAPI.getGunDisplay(held).orElse(null);
                if(display==null||!display.getAnimationStateMachine().isInitialized())return;
                var state=display.getAnimationStateMachine();var currentRunner=runner(state);
                if(currentRunner==null||!clips(mc,IGun.getIGunOrNull(held).getGunId(held).getPath(),current.waitAction()).contains(currentRunner.getAnimation().name))return;
            }
            check(frames>scenarioFrames,"screen/render frames ran during inventory ticks");current.verify().run();verifyServer(mc);verifying=true;return;
        }
        if(!serverVerified){check(++elapsed<400,"server inventory acknowledgement timeout");return;}
        var result=new JsonObject();result.addProperty("scenario",current.name());result.addProperty("passed",true);
        result.addProperty("entity_ticks",elapsed);result.addProperty("render_frames",frames-scenarioFrames);result.addProperty("server_inventory_confirmed",true);
        results.add(result);Destiny2Mod.LOGGER.info("[SourceInventorySmoke] SCENARIO_PASS {} ticks={} frames={} server=true",current.name(),elapsed,frames-scenarioFrames);
        scenario++;started=false;verifying=false;
    }
    private static void finish(Minecraft mc){
        try{
            var report=new JsonObject();report.addProperty("passed",true);report.addProperty("scenario_count",results.size());
            report.addProperty("ads_only",ADS_ONLY);
            report.addProperty("assertions",assertions.get());report.addProperty("entity_ticks",totalTicks);report.addProperty("render_frames",frames);report.add("scenarios",results);
            var folder=mc.gameDirectory.toPath().resolve("reports");Files.createDirectories(folder);
            Files.writeString(folder.resolve("source-inventory-regression.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));
            Destiny2Mod.LOGGER.info("[SourceInventorySmoke] PASS scenarios={} assertions={} entityTicks={} renderFrames={} report={}",results.size(),assertions.get(),totalTicks,frames,folder.resolve("source-inventory-regression.json"));
            mc.setScreen(null);mc.stop();
        }catch(java.io.IOException error){throw new AssertionError(error);}
    }
    private SourceInventoryClientSmoke(){}
}
