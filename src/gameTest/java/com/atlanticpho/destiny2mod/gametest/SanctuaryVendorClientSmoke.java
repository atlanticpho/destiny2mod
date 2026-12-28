package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.armor.GuardianMovementEvents;
import com.atlanticpho.destiny2mod.client.gui.SanctuaryVendorScreen;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryVendorInteraction;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryVendorCameraAssets;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.light.PlayerWallet;
import com.atlanticpho.destiny2mod.sanctuary.*;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import com.atlanticpho.destiny2mod.sanctuary.quest.QuestCatalog;
import com.atlanticpho.destiny2mod.sanctuary.quest.QuestSavedData;
import net.minecraft.core.registries.BuiltInRegistries;
import com.atlanticpho.destiny2mod.sanctuary.quest.QuestService;
import com.google.gson.GsonBuilder;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** Opt-in real GUI/C2S/S2C vendor acceptance in a disposable integrated-server world. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SanctuaryVendorClientSmoke {
    private static final List<String> VENDORS=List.of("zavala","shaxx","banshee44","hawthorne","drifter","saladin","ikora");
    private static final String QUEST="zavala_clear";
    private static final String RUN="sanctuary-vendor-"+System.currentTimeMillis();
    private static final List<String> checks=new ArrayList<>(),actions=new ArrayList<>();
    private static final List<Map<String,Object>> captures=new ArrayList<>();
    private static final Set<String> homes=new LinkedHashSet<>();
    private record Probe(int glimmer,int grenadeChoice,boolean learned,String questStatus,int kills,int kinds,int reputation,int beef) {}
    private record Capture(String label,int phase,Screen screen,long frame) {}
    private static volatile Map<String,Integer> actors=Map.of();
    private static volatile boolean ready;
    private static volatile String serverFailure,positioned="";
    private static volatile Probe probe;
    private static volatile String learningId;
    private static volatile long learningHash;
    private static volatile int killTarget,kindTarget,rewardGlimmer,rewardReputation,rewardBeef;
    private static volatile int deathsCreated;
    private static boolean prepared,finished,submitted,accepted,progressed,claimed,learned;
    private static int phase,age,total,homeIndex,homeSample;
    private static long frames;
    private static String captured="",taskId="";
    private static Capture capture;
    private static Path output;
    private static Field stateField;
    private static Screen transactionScreen;
    private static Probe beforeReward,beforeLearning;
    private static net.minecraft.client.CameraType cameraPreference;
    private static Object retainedCameraProfile;
    private static int suppressedHudFrames,suppressedPlayerDraws,leakedHudPosts,restoredHudFrames;

    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
    public static void observeHud(RenderGuiEvent.Pre event){
        if(active()&&!finished&&Minecraft.getInstance().screen instanceof SanctuaryVendorScreen&&event.isCanceled())suppressedHudFrames++;
    }
    @SubscribeEvent public static void observeHudPost(RenderGuiEvent.Post event){
        if(!active()||finished)return;
        if(Minecraft.getInstance().screen instanceof SanctuaryVendorScreen)leakedHudPosts++;
        else if(phase>=36&&Minecraft.getInstance().screen==null)restoredHudFrames++;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
    public static void observePlayer(RenderPlayerEvent.Pre event){
        if(active()&&!finished&&SanctuaryVendorInteraction.active()
                &&event.getEntity()==Minecraft.getInstance().player&&event.isCanceled())suppressedPlayerDraws++;
    }

    private static boolean active(){return Boolean.getBoolean("destiny2mod.sanctuaryVendorSmoke");}
    private static void check(boolean value,String why){if(!value)throw new IllegalStateException(why);checks.add(why);}
    private static void next(int value){phase=value;age=0;submitted=false;}
    private static void server(Minecraft mc,Consumer<ServerPlayer> task){
        var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
        server.execute(()->{try{task.accept(Objects.requireNonNull(server.getPlayerList().getPlayer(uuid)));}
            catch(Throwable error){serverFailure=error.toString();Destiny2Mod.LOGGER.error("[SanctuaryVendorSmoke] SERVER_FAIL",error);}});
    }
    private static CompoundTag view(Minecraft mc){
        if(!(mc.screen instanceof SanctuaryVendorScreen))return new CompoundTag();
        try{
            if(stateField==null){stateField=SanctuaryVendorScreen.class.getDeclaredField("state");stateField.setAccessible(true);}
            return (CompoundTag)stateField.get(mc.screen);
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Reading production screen state",error);}
    }
    private static CompoundTag row(CompoundTag view,String key,String value){
        for(var tag:view.getList("Entries",Tag.TAG_COMPOUND)){var row=(CompoundTag)tag;if(row.getString(key).equals(value))return row;}
        return new CompoundTag();
    }
    private static CompoundTag quest(Minecraft mc){return row(view(mc),"Definition",QUEST);}
    private static boolean at(Minecraft mc,String vendor){
        return mc.screen instanceof SanctuaryVendorScreen screen&&Objects.equals(actors.get(vendor),screen.entityId())
                &&view(mc).getString("Vendor").equals(vendor)&&!view(mc).getBoolean("Journal");
    }
    private static Button button(Minecraft mc,String label,boolean prefix){
        return Objects.requireNonNull(mc.screen).children().stream().filter(child->child instanceof Button b&&b.visible
                &&(prefix?b.getMessage().getString().startsWith(label):b.getMessage().getString().equals(label)))
            .map(child->(Button)child).findFirst().orElseThrow(()->new IllegalStateException("Production button missing: "+label));
    }
    private static void click(Minecraft mc,String label,boolean prefix){
        var button=button(mc,label,prefix);check(button.active,"production button enabled: "+label);
        check(mc.screen.mouseClicked(button.getX()+button.getWidth()/2d,button.getY()+button.getHeight()/2d,0),"production mouse click: "+label);
        actions.add("screen.mouseClicked:"+label);
    }
    private static void clickEngram(Minecraft mc) throws ReflectiveOperationException{
        hiddenRankRewards(view(mc));
        transactionScreen=(SanctuaryVendorScreen)mc.screen;
        var field=SanctuaryVendorScreen.class.getDeclaredField("nativeWidgets");field.setAccessible(true);
        var w=(com.atlanticpho.destiny2mod.client.gui.NativeVendorWidgets)field.get(mc.screen);
        var theme=new com.atlanticpho.destiny2mod.client.gui.InspectTheme(mc.screen.width,mc.screen.height);
        check(mc.screen.mouseClicked(theme.ox+theme.scale*(w.rewardX()+w.rewardSize()/2),
                theme.oy+theme.scale*(w.rewardY()+w.rewardSize()/2),0),"actual header engram accepts a click");
        var selected=SanctuaryVendorScreen.class.getDeclaredField("selectedId");selected.setAccessible(true);
        check(mc.screen==transactionScreen&&"".equals(selected.get(mc.screen)),"no secondary view opened");
        actions.add("direct-engram:"+view(mc).getString("Vendor"));
    }
    private static boolean card(Minecraft mc,CompoundTag entry){
        check(!entry.isEmpty(),"server supplies requested entry");
        String title=entry.getString("Title")+" · ";
        if(mc.screen.children().stream().noneMatch(child->child instanceof Button b&&b.getMessage().getString().startsWith(title))) {
            var forward=button(mc,"下一页",false);
            if(forward.active)click(mc,"下一页",false);
            return false; // Wait for the production exit/entry transitions, never mutate the page index.
        }
        var forward=mc.screen.children().stream().filter(child->child instanceof Button b&&b.getMessage().getString().equals("下一页")).map(child->(Button)child).findFirst();
        var backward=mc.screen.children().stream().filter(child->child instanceof Button b&&b.getMessage().getString().equals("上一页")).map(child->(Button)child).findFirst();
        if(forward.isPresent()&&backward.isPresent()&&!forward.get().active&&!backward.get().active)return false;
        click(mc,title,true);return true;
    }
    /** Teleport only the fixture actor; opening itself uses the normal client interaction packet. */
    private static boolean openNpc(Minecraft mc,String vendor){
        if(!submitted){
            submitted=true;positioned="";
            if(mc.screen!=null)mc.screen.onClose();
            server(mc,p->{var npc=(SanctuaryNpcEntity)p.level().getEntity(actors.get(vendor));
                p.teleportTo(p.serverLevel(),npc.getX(),80,npc.getZ()+2.5,180,0);positioned=vendor;});
            return false;
        }
        if(age<5||!positioned.equals(vendor)||mc.player==null||mc.level==null)return false;
        var entity=mc.level.getEntity(actors.get(vendor));
        if(!(entity instanceof SanctuaryNpcEntity npc)||mc.player.distanceToSqr(npc)>9)return false;
        check(mc.screen==null,"world input is available before "+vendor+" interaction");
        var result=Objects.requireNonNull(mc.gameMode).interact(mc.player,npc,InteractionHand.MAIN_HAND);
        check(result.consumesAction(),"production Entity.interact accepted for "+vendor);
        actions.add("MultiPlayerGameMode.interact:"+vendor);return true;
    }
    private static Probe probe(ServerPlayer p){
        var state=QuestService.snapshot(p,"zavala");var task=row(state,"Definition",QUEST);
        var objectives=task.getList("Objectives",Tag.TAG_COMPOUND);int beef=0;
        for(var stack:p.getInventory().items)if(stack.is(Items.COOKED_BEEF))beef+=stack.getCount();
        return new Probe(PlayerWallet.glimmer(p),NativeGrenadeAnimations.choice(p),
            IkoraLearning.learned(p,GuardianClass.TITAN,GuardianElement.ARC,"grenade",learningHash),task.getString("Status"),
            objectives.isEmpty()?0:objectives.getCompound(0).getInt("Progress"),objectives.size()<2?0:objectives.getCompound(1).getInt("Progress"),
            state.getInt("Reputation"),beef);
    }
    private static final Map<String,String> sealedChecks=new LinkedHashMap<>();
    private static int focusBalance;
    private static String focusedItem;
    private static void hiddenRankRewards(CompoundTag page){
        checkServer(row(page,"Id","rank_preview_each").isEmpty()&&row(page,"Id","rank_rewards").isEmpty(),
                "Unopened rank rewards must not be part of catalogue or details");
    }
    private static void hiddenArmor(CompoundTag page){
        hiddenRankRewards(page);
        checkServer(row(page,"Id","rank_preview_13").isEmpty(),"No random armor milestone preview");
        var lines=row(page,"Definition","zavala_weekly").getList("Rewards",Tag.TAG_COMPOUND);
        checkServer(!lines.isEmpty(),"Missing weekly reward categories");
        var last=lines.getCompound(lines.size()-1);
        checkServer(!last.contains("Item")&&!last.contains("Icon")&&last.getString("Text").equals("随机传奇护甲 ×1（阶级 3）"),
                "No armor slot, item or image before delivery");
    }
    private static void verifyFocusCost(ServerPlayer p,QuestSavedData data,QuestSavedData.Account account){
        var f=new com.atlanticpho.destiny2mod.sanctuary.quest.ArmorFocus();
        var page=QuestService.snapshot(p,"zavala");f.append(p,"zavala",page);
        var offer=focusOffer(page);
        var selection=offer.getString("Id");
        checkServer(offer.getInt("Price")==1000&&offer.getInt("EngramCost")==1,"Published focus cost");
        account.rankRewards.put("shaxx",new ArrayList<>(List.of(Items.EMERALD.getDefaultInstance())));
        PlayerWallet.setGlimmer(p,1000);
        f.confirm(p,"zavala",selection);
        checkServer(PlayerWallet.glimmer(p)==1000&&account.engrams("shaxx")==1&&account.rankBonuses.get("zavala").size()==1,"Wrong vendor and milestone cannot pay");
        for(int level=1;level<=2;level++){
            account.reputation.put("zavala",QuestService.RANKS[level]-1);
            QuestService.activityCompleted(p,"patrol",UUID.randomUUID());
        }
        PlayerWallet.setGlimmer(p,999);
        f.confirm(p,"zavala",selection);
        checkServer(account.engrams("zavala")==2&&PlayerWallet.glimmer(p)==999,"Insufficient glimmer cannot spend engrams");
        PlayerWallet.setGlimmer(p,1000);
        for(int i=0;i<p.getInventory().items.size();i++)p.getInventory().items.set(i,new net.minecraft.world.item.ItemStack(Items.STONE,64));
        f.confirm(p,"zavala",selection);f.confirm(p,"zavala",selection);
        checkServer(account.engrams("zavala")==1&&PlayerWallet.glimmer(p)==0&&account.focusOrders.size()==1,"One fully paid pending order");
        var registry=p.registryAccess();
        var restored=QuestSavedData.load(data.save(new CompoundTag(),registry),registry).account(p.getUUID());
        data.accounts.put(p.getUUID(),restored);
        var order=restored.focusOrders.get("zavala");
        p.getInventory().clearContent();
        f.confirm(p,"zavala",order.getUUID("Id")+"/claim");
        f.confirm(p,"zavala",order.getUUID("Id")+"/claim");
        checkServer(restored.engrams("zavala")==1&&restored.engrams("shaxx")==1&&restored.rankBonuses.get("zavala").size()==1
                &&restored.focusOrders.isEmpty()&&PlayerWallet.glimmer(p)==0&&p.getInventory().items.get(0).save(registry).equals(order.getCompound("Item")),
                "Paid order survives reload and retry with no additional debit");
        p.getInventory().clearContent();PlayerWallet.setGlimmer(p,10000);
    }
    private static CompoundTag focusOffer(CompoundTag page){
        for(var raw:page.getList("ArmorOffers",Tag.TAG_COMPOUND)){
            var offer=(CompoundTag)raw;
            if(offer.getString("Kind").equals("focus")&&offer.getInt("Price")>0)return offer;
        }
        throw new IllegalStateException("Missing targeted focus offer");
    }
    private static void verifySealedRewards(ServerPlayer p,QuestSavedData data){
        var id=p.getUUID();var original=data.account(id);
        var originalClass=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        try{
            for(var clazz:GuardianClass.values()){
                p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),clazz);
                var a=new QuestSavedData.Account(data);data.accounts.put(id,a);
                QuestService.meet(p,"zavala");
                a.reputation.put("zavala",QuestService.RANKS[12]-1);
                var view=QuestService.snapshot(p,"zavala");
                hiddenArmor(view);
                checkServer(row(view,"Id","rank_preview_7").getList("Rewards",Tag.TAG_COMPOUND).getCompound(0).contains("Item"),"Fixed materials remain visible");
                checkServer(a.rankRewards.isEmpty()&&a.tasks.values().stream().allMatch(t->t.pending.isEmpty()),"Reading pages never grants loot");
                var registry=p.registryAccess();
                a=QuestSavedData.load(data.save(new CompoundTag(),registry),registry).account(id);
                data.accounts.put(id,a);
                hiddenArmor(QuestService.journal(p));
                for(int i=0;i<3;i++)QuestService.activityCompleted(p,"patrol",UUID.randomUUID());
                var earned=a.rankRewards.get("zavala");
                var task=a.tasks.values().stream().filter(t->t.definition.id().equals("zavala_weekly")).findFirst().orElseThrow();
                var bonus=a.rankBonuses.get("zavala").getFirst();
                checkServer(a.engrams("zavala")==1&&task.complete,"Rank 13 gives one engram and an independent milestone");
                for(var stack:List.of(earned.getFirst(),bonus,task.pending.getLast()))
                    checkServer(stack.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece
                            &&BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains(clazz.getSerializedName()),"Server rolled class equipment");
                hiddenArmor(QuestService.snapshot(p,"zavala"));
                hiddenArmor(QuestService.journal(p));
                for(int i=0;i<p.getInventory().items.size();i++)p.getInventory().items.set(i,new net.minecraft.world.item.ItemStack(Items.STONE,64));
                var saved=earned.getFirst().save(registry);
                var extra=bonus.save(registry);
                QuestService.action(p,"zavala","rank_rewards","claim");
                var old=data.save(new CompoundTag(),registry);
                for(var raw:old.getList("Accounts",Tag.TAG_COMPOUND)){
                    var account=(CompoundTag)raw;
                    if(!account.getUUID("Player").equals(id))continue;
                    account.remove("RankBonuses");
                    var mixed=account.getCompound("RankRewards").getList("zavala",Tag.TAG_COMPOUND);
                    mixed.add(extra.copy());
                    mixed.add(new net.minecraft.world.item.ItemStack(com.atlanticpho.destiny2mod.workshop.Workshop.material("enhancement_core"),3).save(registry));
                }
                a=QuestSavedData.load(old,registry).account(id);
                data.accounts.put(id,a);
                a.reputation.put("zavala",QuestService.RANKS[QuestService.RANKS.length-1]);
                QuestService.action(p,"zavala","","reset");
                hiddenArmor(QuestService.snapshot(p,"zavala"));
                checkServer(a.engrams("zavala")==1&&a.rankBonuses.get("zavala").size()==2
                        &&a.rankRewards.get("zavala").getFirst().save(registry).equals(saved),"Legacy milestone split, full bag and reset preserve original item");
                p.getInventory().items.set(0,net.minecraft.world.item.ItemStack.EMPTY);
                QuestService.action(p,"zavala","rank_rewards","claim");
                checkServer(a.engrams("zavala")==0&&p.getInventory().items.get(0).save(registry).equals(saved),"One free slot receives one original grant");
                p.getInventory().clearContent();
                QuestService.action(p,"zavala","rank_rewards","claim");
                checkServer(p.getInventory().isEmpty(),"Empty engram click cannot consume a bonus");
                QuestService.action(p,"zavala","rank_bonus","claim");
                checkServer(a.rankBonuses.get("zavala").size()==1&&p.getInventory().items.get(0).save(registry).equals(extra),"Milestone claim does not leak other rewards");
                p.getInventory().clearContent();
                verifyFocusCost(p,data,a);
                sealedChecks.put(clazz.name(),"hidden; full, legacy split, reset, single claim, focus cost, retry and duplicate passed");
            }
            var a=new QuestSavedData.Account(data);data.accounts.put(id,a);
            QuestService.meet(p,"banshee44");
            hiddenRankRewards(QuestService.snapshot(p,"banshee44"));
            var report=UUID.randomUUID();
            a.reportKills.put(report,new HashMap<>(Map.of("fixture",15)));
            QuestService.activityCompleted(p,"patrol",report);
            hiddenRankRewards(QuestService.snapshot(p,"banshee44"));
            var pool=QuestCatalog.current().rankWeapons().get("banshee44");
            checkServer(pool.contains(a.rankRewards.get("banshee44").getFirst().getItem()),"Banshee awards a catalogue weapon");
            sealedChecks.put("banshee44","hidden; pool size "+pool.size());
        }finally{
            data.accounts.put(id,original);
            p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),originalClass);
        }
    }
    private static void prepare(ServerPlayer p){
        checkServer(QuestService.journal(p).getList("Entries",Tag.TAG_COMPOUND).isEmpty(),"Fixture world already contains accepted quests");
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.setHealth(20);p.getFoodData().setFoodLevel(20);
        p.getInventory().clearContent();p.getAbilities().flying=false;p.onUpdateAbilities();GuardianAbilities.cancel(p);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.ARC));
        p.setData(ModAttachmentTypes.ARC_GRENADE.get(),0);p.getPersistentData().putInt("d2_native_grenade_TITAN_arc",0);
        p.getPersistentData().remove("d2_ikora_learning");IkoraLearning.initialize(p);PlayerWallet.setGlimmer(p,10000);
        var lesson=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.ARC).get(1);
        learningId=IkoraLearning.id(lesson);learningHash=lesson.inventoryHash();
        checkServer(!IkoraLearning.learned(p,GuardianClass.TITAN,GuardianElement.ARC,"grenade",learningHash),"Fixture lesson must start unlearned");
        var definition=Objects.requireNonNull(QuestCatalog.current().definitions().get(QUEST));
        checkServer(definition.available()&&definition.objectives().size()==2
                &&definition.objectives().stream().allMatch(o->o.event().equals("kill")),"Fixture requires the published two-objective combat bounty");
        killTarget=definition.objectives().get(0).target();kindTarget=definition.objectives().get(1).target();
        checkServer(killTarget<=100&&kindTarget==2,"Fixture combat count outside bounded two-enemy setup");
        rewardGlimmer=definition.reward().glimmer();rewardReputation=definition.reward().reputation();
        rewardBeef=definition.reward().items().stream().filter(item->item.resolved()==Items.COOKED_BEEF).mapToInt(item->item.count()).sum();
        // Initial fixture reputation only: the production bounty claim must
        // cross the first rank and create the pending equipment itself.
        var questData=com.atlanticpho.destiny2mod.sanctuary.quest.QuestSavedData.get(p.serverLevel());
        verifySealedRewards(p,questData);
        questData.account(p.getUUID()).reputation.put("zavala",QuestService.RANKS[1]-1);questData.setDirty();
        var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,p.server);
        for(int x=-3;x<=27;x++)for(int z=-6;z<=5;z++){
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        var made=new LinkedHashMap<String,Integer>();
        for(int i=0;i<VENDORS.size();i++){
            String id=VENDORS.get(i);var npc=Objects.requireNonNull(SanctuaryNpcRegistry.TYPES.get(id).get().create(level));
            npc.moveTo(i*4,80,0,0,0);checkServer(level.addFreshEntity(npc),"NPC fixture could not spawn "+id);made.put(id,npc.getId());
        }
        actors=Map.copyOf(made);p.teleportTo(level,0,80,2.5,180,0);p.inventoryMenu.broadcastChanges();
        GuardianMovementEvents.sync(p,"");GuardianAbilities.sync(p);IkoraLearning.sendState(p);probe=probe(p);ready=true;
    }
    private static void checkServer(boolean condition,String message){if(!condition)throw new IllegalStateException(message);}
    /** Real server entity damage/death events; never writes a quest progress field or calls record(). */
    private static void defeatFixtureEnemies(ServerPlayer p){
        for(int i=0;i<killTarget;i++){
            var type=i%2==0?EntityType.ZOMBIE:EntityType.SKELETON;
            var mob=Objects.requireNonNull(type.create(p.serverLevel()));mob.setNoAi(true);mob.moveTo(.5,80,-30.5,0,0);
            checkServer(p.serverLevel().addFreshEntity(mob),"Combat fixture enemy did not spawn");
            checkServer(mob.hurt(p.damageSources().playerAttack(p),1000)&&mob.isDeadOrDying(),"Player-attributed fixture damage did not kill enemy");
            deathsCreated++;
        }
    }
    private static boolean capture(String label){
        String key=phase+":"+label;if(captured.equals(key))return true;
        if(capture==null)capture=new Capture(label,phase,Minecraft.getInstance().screen,frames);
        return false;
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!active()||finished)return;frames++;var request=capture;if(request==null||frames<request.frame()+2)return;
        var mc=Minecraft.getInstance();
        try{
            check(mc.screen==request.screen()&&phase==request.phase(),"capture retains the requested rendered screen: "+request.label());
            var file=output.resolve(RUN+"-"+request.label()+".png");
            try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(file);}
            var state=view(mc);var evidence=new LinkedHashMap<String,Object>();
            evidence.put("label",request.label());evidence.put("file",file.toString());evidence.put("phase",phase);
            evidence.put("screen",mc.screen.getClass().getSimpleName());evidence.put("vendor",state.getString("Vendor"));
            evidence.put("journal",state.getBoolean("Journal"));evidence.put("glimmer",state.getInt("Glimmer"));
            if (!state.getBoolean("Journal")) {
                var pose=SanctuaryVendorInteraction.lastPose();
                var camera=mc.gameRenderer.getMainCamera();
                check(SanctuaryVendorInteraction.active()&&pose!=null,"world camera owns vendor presentation: "+request.label());
                check(camera.getPosition().distanceToSqr(pose.position())<1e-10&&camera.isDetached(),
                    "actual Camera.setup publishes the NPC-anchored detached pose: "+request.label());
                var expected=new org.joml.Quaternionf().rotationYXZ((float)Math.PI-pose.yaw()*net.minecraft.util.Mth.DEG_TO_RAD,
                    -pose.pitch()*net.minecraft.util.Mth.DEG_TO_RAD,-pose.roll()*net.minecraft.util.Mth.DEG_TO_RAD);
                check(Math.abs(camera.rotation().dot(expected))>.99999f,"actual camera rotation retains all three source axes: "+request.label());
                evidence.put("world_camera",pose);
                evidence.put("vertical_fov_degrees",pose.verticalDegrees());
                evidence.put("native_transition_and_full_page_verified",false);
            } else check(!SanctuaryVendorInteraction.active(),"journal releases NPC camera ownership");
            evidence.put("engrams",state.getInt("PendingRankItems"));evidence.put("entry_count",state.getList("Entries",Tag.TAG_COMPOUND).size());evidence.put("notice",state.getString("Notice"));
            evidence.put("server",probe);captures.add(evidence);captured=phase+":"+request.label();capture=null;
        }catch(Throwable error){finish(mc,error);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!active()||finished)return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        try{
            if(serverFailure!=null)throw new IllegalStateException(serverFailure);
            if(++total>4800)throw new IllegalStateException("Smoke total timeout phase="+phase);
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(!prepared){
                if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;
                var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();
                check(game.getFileName().toString().equals("sanctuary-vendor-smoke"),"explicit isolated vendor game directory");
                var save=mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
                check(save.startsWith(game.resolve("saves"))&&save.getFileName().toString().equals(System.getProperty("destiny2mod.sanctuaryVendorSmokeWorld","sanctuary-vendor-smoke")),
                    "fixture world is the explicitly named isolated copy");
                output=game.resolve("vendor-evidence");Files.createDirectories(output);prepared=true;mc.setScreen(null);
                mc.options.hideGui=false;mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.guiScale().set(2);mc.resizeDisplay();
                mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);cameraPreference=mc.options.getCameraType();
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                server(mc,SanctuaryVendorClientSmoke::prepare);next(0);return;
            }
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)throw new IllegalStateException("Integrated fixture disconnected unexpectedly");
            if(++age>400)throw new IllegalStateException("Phase timeout "+phase+" probe="+probe+" view="+view(mc));
            if(ready&&age%5==0)server(mc,p->probe=probe(p));
            switch(phase){
                case 0->{if(ready&&age>10){check(actors.size()==7,"all seven real NPC entities spawned");next(10);}}
                case 10->{if(openNpc(mc,VENDORS.get(homeIndex))){homeSample=0;next(11);}}
                case 11->{String vendor=VENDORS.get(homeIndex);if(!at(mc,vendor)||age<60*(homeSample+1))return;
                    check(((SanctuaryNpcEntity)mc.level.getEntity(actors.get(vendor))).vendorPresentation(),
                        "actual client NPC owns source vendor body animation: "+vendor);
                    check(!view(mc).getList("Entries",Tag.TAG_COMPOUND).isEmpty(),"server-populated homepage: "+vendor);
                    if(homeSample==0)for(String suffix:List.of("返回","打开角色")) {
                        var control=mc.screen.children().stream().filter(c->c instanceof Button b&&b.getMessage().getString().endsWith(suffix))
                                .map(c->(Button)c).findFirst().orElseThrow(()->new IllegalStateException("Native footer action missing: "+suffix));
                        check(control.getWidth()>0&&control.getHeight()>0&&control.getX()>=0&&control.getY()>=0
                                &&control.getX()+control.getWidth()<=mc.screen.width&&control.getY()+control.getHeight()<=mc.screen.height,
                                "native footer action stays inside viewport: "+vendor+":"+suffix);
                    }
                    hiddenRankRewards(view(mc));
                    String label=String.format("%02d-%s-home",homeIndex+1,vendor)+(homeSample==0?"":"-pose-"+(homeSample+1));
                    if(!capture(label))return;
                    if(++homeSample<3)return;
                    homes.add(vendor);homeIndex++;next(homeIndex<VENDORS.size()?10:58);}
                case 58->{
                    var source=com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets.widgets();
                    check(source.mask()!=null&&source.dots()!=null&&source.emptyReward()!=null
                            &&source.headers().get("hawthorne").rewardSprite()!=null,"page pack provides rank mask, tile and both engrams");
                    // A fixture-only pending item exercises the current Hawthorne image.
                    // Her normal permanent contribution progression gives no rank item.
                    server(mc,p->{
                        var data=com.atlanticpho.destiny2mod.sanctuary.quest.QuestSavedData.get(p.serverLevel());
                        var rewards=data.account(p.getUUID()).rankRewards;
                        checkServer(rewards.getOrDefault("hawthorne",List.of()).isEmpty(),"empty Hawthorne fixture");
                        rewards.put("hawthorne",new ArrayList<>(List.of(Items.EMERALD.getDefaultInstance())));
                        data.setDirty();
                    });
                    next(59);}
                case 59->{if(openNpc(mc,"hawthorne"))next(60);}
                case 60->{
                    if(!at(mc,"hawthorne")||age<85||view(mc).getInt("PendingRankItems")!=1)return;
                    if(!capture("23-hawthorne-pending-fixture"))return;
                    server(mc,p->{
                        var data=com.atlanticpho.destiny2mod.sanctuary.quest.QuestSavedData.get(p.serverLevel());
                        data.account(p.getUUID()).rankRewards.get("hawthorne").add(new net.minecraft.world.item.ItemStack(Items.IRON_INGOT,8));
                        data.setDirty();
                    });
                    next(61);}
                case 61->{if(openNpc(mc,"hawthorne"))next(62);}
                case 62->{
                    if(!at(mc,"hawthorne")||age<85||view(mc).getInt("PendingRankItems")!=2)return;
                    if(!capture("24-hawthorne-two-pending"))return;
                    clickEngram(mc);next(63);}
                case 63->{
                    if(age<60||view(mc).getInt("PendingRankItems")!=1)return;
                    check(mc.screen==transactionScreen&&at(mc,"hawthorne")&&mc.player.getInventory().countItem(Items.EMERALD)==1
                            &&mc.player.getInventory().countItem(Items.IRON_INGOT)==0,"one click takes only the first of two engrams");
                    if(!capture("25-hawthorne-direct-claim"))return;
                    next(12);}
                case 12->{if(openNpc(mc,"banshee44"))next(13);}
                case 13->{if(!at(mc,"banshee44")||age<5)return;
                    // Native catalogue wraps after seven items; no invented six-item page.
                    next(14);}
                case 14->{if(age<3)return;var entry=row(view(mc),"Definition","banshee_ore");
                    check(entry.getBoolean("CanAccept"),"published Banshee material bounty is available");if(card(mc,entry))next(15);}
                case 15->{if(age<60||!capture("08-banshee-coal-reward"))return;
                    check(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE,0,0),"return to Banshee catalogue");
                    next(64);}
                case 64->{if(age<65)return;var weekly=row(view(mc),"Definition","banshee_weekly");
                    check(weekly.getString("Kind").equals("weekly"),"Banshee weekly available");
                    if(card(mc,weekly))next(65);}
                case 65->{if(age<60)return;
                    mc.screen.mouseScrolled(0,0,0,-row(view(mc),"Definition","banshee_weekly").getList("Rewards",Tag.TAG_COMPOUND).size());
                    next(66);}
                case 66->{if(age<5||!capture("26-banshee-weekly-items"))return;
                    check(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE,0,0),"return from Banshee weekly");next(16);}
                case 16->{if(openNpc(mc,"saladin"))next(17);}
                case 17->{if(!at(mc,"saladin")||age<5)return;var entry=row(view(mc),"Definition","saladin_iron_banner");
                    check(entry.getString("Status").equals("locked")&&!entry.getBoolean("CanAccept"),"Iron Banner weekly remains visibly unavailable");
                    if(card(mc,entry))next(18);}
                case 18->{if(age<60||!capture("09-saladin-weekly-detail"))return;next(20);}
                case 20->{if(openNpc(mc,"zavala"))next(21);}
                case 21->{if(!at(mc,"zavala")||age<5)return;var task=quest(mc);check(task.getBoolean("CanAccept"),"published bounty is available before acceptance");if(card(mc,task))next(22);}
                case 22->{if(age<60||!capture("10-bounty-details-before"))return;transactionScreen=mc.screen;click(mc,"接取任务",false);next(23);}
                case 23->{var task=quest(mc);if(!task.getString("Status").equals("active")||age<4)return;
                    check(mc.screen==transactionScreen,"acceptance refreshes the existing production view");
                    taskId=task.getString("Id");check(!taskId.equals(QUEST)&&!taskId.isBlank(),"C2S acceptance creates a server-owned task instance");
                    accepted=true;if(card(mc,task))next(24);}
                case 24->{if(age<4||!capture("11-bounty-accepted"))return;server(mc,SanctuaryVendorClientSmoke::defeatFixtureEnemies);next(25);}
                case 25->{var task=quest(mc);if(age<10||!task.getBoolean("CanClaim")||probe==null||!probe.questStatus().equals("complete"))return;
                    check(mc.screen==transactionScreen,"real combat progress refreshes the open detail view");
                    check(probe.kills()==killTarget&&probe.kinds()==kindTarget&&deathsCreated==killTarget,"real MC death events complete both published bounty objectives");
                    progressed=true;if(!capture("12-bounty-complete"))return;
                    beforeReward=probe;click(mc,"领取奖励",false);next(26);}
                case 26->{if(age<5||probe==null||!probe.questStatus().isBlank()||!quest(mc).isEmpty())return;
                    check(mc.screen==transactionScreen,"claim refreshes the existing production view");
                    check(probe.glimmer()==beforeReward.glimmer()+rewardGlimmer&&probe.reputation()==beforeReward.reputation()+rewardReputation
                            &&probe.beef()==beforeReward.beef()+rewardBeef,"C2S claim awards the actual defined currency, reputation and vanilla items exactly once");
                    check(view(mc).getInt("Glimmer")==probe.glimmer(),"claimed wallet is reflected in the vendor view");claimed=true;next(27);}
                case 27->{if(age<40)return;
                    check(view(mc).getInt("Rank")==2&&view(mc).getInt("PendingRankItems")==1,"actual bounty claim crosses rank and creates one pending equipment item");
                    server(mc,p->{
                        var a=QuestSavedData.get(p.serverLevel()).account(p.getUUID());
                        a.reputation.put("zavala",QuestService.RANKS[2]-1);
                        QuestService.activityCompleted(p,"patrol",UUID.randomUUID());
                    });
                    next(67);}
                case 67->{
                    if(age<60||view(mc).getInt("PendingRankItems")!=2)return;
                    if(!capture("13-reward-claimed"))return;
                    focusBalance=view(mc).getInt("Glimmer");
                    clickEngram(mc);next(69);}
                case 69->{
                    if(age<60||view(mc).getInt("PendingRankItems")!=1)return;
                    check(mc.screen==transactionScreen&&at(mc,"zavala")&&view(mc).getInt("Glimmer")==focusBalance
                            &&mc.player.getInventory().items.stream().filter(stack->stack.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece).count()==1,
                            "one header click delivers one actual armor without payment or a second page");
                    if(!capture("28-zavala-direct-claim"))return;
                    var offer=focusOffer(view(mc));
                    focusedItem=offer.getList("Rewards",Tag.TAG_COMPOUND).getCompound(0).getString("Item");
                    check(offer.getInt("EngramCost")==1&&offer.getInt("Price")==1000,"C2S focus quote from the same vendor");
                    var request=new SanctuaryVendorPacket.Action(actors.get("zavala"),"zavala",offer.getString("Id"),"focus");
                    com.atlanticpho.destiny2mod.network.NetworkHandler.sendToServer(request);
                    com.atlanticpho.destiny2mod.network.NetworkHandler.sendToServer(request);
                    actions.add("focus-via-packet:zavala:replay");
                    next(68);}
                case 68->{
                    if(age<60||view(mc).getInt("PendingRankItems")!=0)return;
                    check(mc.screen==transactionScreen&&at(mc,"zavala")&&view(mc).getInt("Glimmer")==focusBalance-1000
                            &&mc.player.getInventory().items.stream().filter(stack->BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(focusedItem)).count()==1,
                            "focus spends last engram and 1000 glimmer once, delivering the quoted item");
                    if(!capture("29-zavala-focused"))return;
                    // The native vendor footer has no journal button. Exercise
                    // the production journal key after closing the interaction.
                    mc.screen.onClose();
                    net.minecraft.client.KeyMapping.click(com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryVendorClient.JOURNAL.getKey());
                    next(28);}
                case 28->{if(age<30||!(mc.screen instanceof SanctuaryVendorScreen screen)||screen.entityId()!=-1||!view(mc).getBoolean("Journal"))return;
                    check(!view(mc).getList("Entries",Tag.TAG_COMPOUND).isEmpty(),"production journal shows encountered vendors' active weeklies");
                    if(capture("14-quest-journal"))next(30);}
                case 30->{if(openNpc(mc,"ikora"))next(31);}
                case 31->{if(!at(mc,"ikora")||age<5)return;click(mc,"电弧",false);next(43);}
                case 43->{if(age<60||!capture("17-ikora-categories"))return;click(mc,"手雷",false);next(44);}
                case 44->{if(age<5||!capture("18-ikora-offers"))return;next(32);}
                case 32->{if(age<3)return;var entry=row(view(mc),"Id",learningId);
                    check(entry.getBoolean("CanLearn")&&entry.getInt("Price")==3000,"real Ikora offer is unlearned and costs 3000");if(card(mc,entry))next(33);}
                case 33->{if(age<4||!capture("15-ikora-learning-before"))return;
                    check(probe!=null&&!probe.learned()&&probe.grenadeChoice()==0,"lesson starts unlearned with the starter equipped");
                    beforeLearning=probe;transactionScreen=mc.screen;click(mc,"学习 · 3000 微光",false);next(34);}
                case 34->{var entry=row(view(mc),"Id",learningId);
                    if(age<5||!entry.getString("Status").equals("learned")||probe==null||!probe.learned())return;
                    check(mc.screen==transactionScreen,"learning refreshes the existing production detail view");
                    check(probe.glimmer()==beforeLearning.glimmer()-3000&&probe.grenadeChoice()==beforeLearning.grenadeChoice(),"C2S learning charges 3000 and does not equip the purchased grenade");
                    check(view(mc).getInt("Glimmer")==probe.glimmer()&&!entry.getBoolean("CanLearn")&&!button(mc,"已学习",false).active,
                        "server-confirmed learned state disables a second purchase and updates the displayed balance");
                    learned=true;if(capture("16-ikora-learning-after"))next(49);}
                case 49,52->{
                    check(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE,0,0),"leave selected lesson");
                    check(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE,0,0),"leave lesson catalogue");
                    check(mc.screen.children().stream().noneMatch(c->c instanceof Button b&&b.getMessage().getString().endsWith("打开角色")),
                        "preview owner exposes dismiss only");
                    click(mc,phase==49?"星相":"碎片",false);next(phase+1);}
                case 50,53->{if(age<5)return;
                    String kind=phase==50?"aspect":"fragment";
                    var entry=view(mc).getList("Entries",Tag.TAG_COMPOUND).stream().map(CompoundTag.class::cast)
                        .filter(t->t.getString("GuardianClass").equals("titan")&&t.getString("Element").equals("arc")&&t.getString("Kind").equals(kind))
                        .findFirst().orElseThrow();
                    check(entry.getInt("Price")==1500,"arc "+kind+" price");
                    if(card(mc,entry))next(phase+1);}
                case 51,54->{if(age<12||!capture(phase==51?"19-ikora-aspect":"20-ikora-fragment"))return;next(phase==51?52:55);}
                case 55->{
                    for(int step=0;step<3;step++)
                        check(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE,0,0),"return from arc to element list "+step);
                    click(mc,"虚空",false);next(56);}
                case 56->{if(age<20||!capture("21-ikora-void-categories"))return;click(mc,"碎片",false);next(57);}
                case 57->{if(age<20||!capture("22-ikora-void-fragments"))return;next(35);}
                case 35->{check(homes.size()==7&&captures.size()==VENDORS.size()*3+21&&accepted&&progressed&&claimed&&learned,
                    "required seven-vendor, selected reward-icon screenshots and actual transaction coverage is complete");
                    retainedCameraProfile=SanctuaryVendorCameraAssets.get("ikora");mc.screen.onClose();next(36);}
                case 36->{if(age<5)return;
                    check(mc.screen==null&&!SanctuaryVendorInteraction.active(),"explicit close releases vendor session");
                    check(mc.options.getCameraType()==cameraPreference&&!mc.gameRenderer.getMainCamera().isDetached(),
                        "closing restores vanilla camera without changing player preference");
                    check(retainedCameraProfile==SanctuaryVendorCameraAssets.get("ikora"),"closing preserves shared prepared camera resources");next(37);}
                case 37->{if(openNpc(mc,"zavala"))next(38);}
                case 38->{if(!at(mc,"zavala")||age<5)return;
                    server(mc,p->p.teleportTo(p.serverLevel(),100,80,100,0,0));next(39);}
                case 39->{if(mc.screen!=null||age<8)return;
                    check(!SanctuaryVendorInteraction.active(),"leaving the server interaction range closes the camera and page");next(46);}
                case 46->{if(openNpc(mc,"zavala"))next(47);}
                case 47->{if(!at(mc,"zavala")||age<20)return;
                    var control=mc.screen.children().stream().filter(c->c instanceof Button b&&b.getMessage().getString().endsWith("打开角色"))
                            .map(c->(Button)c).findFirst().orElseThrow();
                    click(mc,control.getMessage().getString(),false);next(48);}
                case 48->{if(age<5)return;
                    check(mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.ArmorOverviewScreen
                            &&!SanctuaryVendorInteraction.active(),"native footer character action opens actual character screen and releases vendor camera");
                    mc.screen.onClose();next(40);}
                // Character onClose completes through its native exit sequence.
                // Wait for the owner to release the screen before a new world interaction.
                case 40->{if(mc.screen!=null)return;if(openNpc(mc,"shaxx"))next(41);}
                case 41->{if(!at(mc,"shaxx")||age<5)return;
                    server(mc,p->Objects.requireNonNull(p.level().getEntity(actors.get("shaxx"))).discard());next(42);}
                case 42->{if(mc.screen!=null||age<8)return;
                    check(!SanctuaryVendorInteraction.active()&&!mc.gameRenderer.getMainCamera().isDetached(),
                        "NPC removal releases camera and HUD without waiting for quest changes");
                    check(suppressedHudFrames>0&&leakedHudPosts==0,"vendor owner suppresses the actual HUD pass including Post overlays");
                    check(suppressedPlayerDraws>0,"vendor camera suppresses the actual local player model draw");
                    check(restoredHudFrames>0,"normal HUD Post rendering resumes after vendor close");finish(mc,null);}
                default->throw new IllegalStateException("Unknown smoke phase "+phase);
            }
        }catch(Throwable error){finish(mc,error);}
    }
    private static void finish(Minecraft mc,Throwable failure){
        if(finished)return;finished=true;
        try{
            if(output==null){output=mc.gameDirectory.toPath().resolve("vendor-evidence");Files.createDirectories(output);}
            var report=new LinkedHashMap<String,Object>();report.put("run_id",RUN);report.put("time_utc",Instant.now().toString());
            report.put("passed",failure==null);report.put("phase",phase);report.put("error",failure==null?null:failure.toString());
            report.put("checks",checks);report.put("actions",actions);report.put("homepages",homes);report.put("captures",captures);
            report.put("accepted_via_production_button",accepted);report.put("completed_from_actual_mc_death_events",progressed);
            report.put("claimed_via_production_button",claimed);report.put("learned_via_production_button_without_equipping",learned);
            report.put("sealed_reward_checks",sealedChecks);
            report.put("task_instance",taskId);report.put("fixture_enemy_deaths",deathsCreated);report.put("server_final",probe);
            report.put("combat_input","server fixture spawned enemies and applied player-attributed Entity.hurt; no quest progress mutation");
            report.put("captures_waited_two_rendered_frames",true);report.put("same_save_rejoin_verified",false);
            report.put("multiplayer_verified",false);report.put("visual_acceptance",false);
            report.put("suppressed_hud_frames",suppressedHudFrames);report.put("suppressed_player_draws",suppressedPlayerDraws);
            report.put("leaked_hud_posts",leakedHudPosts);report.put("restored_hud_frames",restoredHudFrames);
            Files.writeString(output.resolve(RUN+"-report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));
        }catch(Exception error){Destiny2Mod.LOGGER.error("[SanctuaryVendorSmoke] report write failed",error);}
        if(failure==null)Destiny2Mod.LOGGER.info("[SanctuaryVendorSmoke] PASS homes={} captures={} actual_accept={} actual_claim={} actual_learning={}",homes.size(),captures.size(),accepted,claimed,learned);
        else Destiny2Mod.LOGGER.error("[SanctuaryVendorSmoke] FAIL phase="+phase,failure);
        mc.stop();
    }
    private SanctuaryVendorClientSmoke(){}
}
