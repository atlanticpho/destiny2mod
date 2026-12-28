package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.client.animation.SourceSwordPose;
import com.atlanticpho.destiny2mod.client.input.SourceSwordInput;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.SourceSwordCombat;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.item.SourceSwordItem;
import com.atlanticpho.destiny2mod.perk.ExoticSwordEffects;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Real client clicks -> validated packets -> server combat, observed every
 * server tick. Only enabled by the disposable source smoke's sword_chain scope. */
@EventBusSubscriber(modid="destiny2mod", value=Dist.CLIENT)
public final class SourceSwordChainSmoke {
    private static final String[] IDS={"weapon_1270948323","weapon_3487253372","weapon_3366545721"};
    private static UUID owner;
    private static int stage,elapsed,weapon,startup,windowWeapon,shieldCase;
    private static int cleanedAmmoPickups,cleanedItems,fixtureDropsCanceled,lethalDropEventsCanceled;
    private static final com.google.gson.JsonArray WINDOW_CASES=new com.google.gson.JsonArray();
    private static PendingCapture pendingCapture;
    private static int capturedWindows,glErrors;
    private record PendingCapture(String file,String action,long startTick,com.google.gson.JsonObject row) { }
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile String failure;
    private static volatile Observation observed;
    private static volatile SourceSwordCombat.ActionState previousAction;
    private static volatile long firstStart,nextStart;
    private static volatile boolean firstStopped,secondReset,intermediateIdle;
    private static CountingZombie target;
    private static boolean instanceFixture,lethalFixture,shieldFixture;
    private static final com.google.gson.JsonArray INSTANCE_CASES=new com.google.gson.JsonArray();
    private static final com.google.gson.JsonArray SHIELD_CASES=new com.google.gson.JsonArray();
    private static final class CountingZombie extends net.minecraft.world.entity.monster.Zombie {
        int accepted,attempts,deaths,ammoAtFirstAttempt=-1,ammoAfterFirstAccepted=-1;
        int piercingAttempts,shieldUseTicksAtFirst=-1;boolean blockingAtFirst;
        float initialHealth,initialMaxHealth;
        final java.util.List<String> foreignDamage=new java.util.ArrayList<>();
        CountingZombie(net.minecraft.server.level.ServerLevel level){super(net.minecraft.world.entity.EntityType.ZOMBIE,level);}
        @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount){
            boolean sword=source instanceof ShotContext.GunDamageSource hit&&fixtureStack!=null
                &&hit.shot().weaponId().equals(ShotContext.weaponId(fixtureStack))&&owner!=null
                &&hit.shot().shooterId().equals(owner)&&source.getEntity()!=null&&source.getEntity().getUUID().equals(owner);
            if(sword){if(attempts==0){ammoAtFirstAttempt=AmmoEconomy.count(fixtureStack);blockingAtFirst=isBlocking();shieldUseTicksAtFirst=getTicksUsingItem();}
                attempts++;if(source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD))piercingAttempts++;}
            float before=getHealth();boolean result=super.hurt(source,amount);
            if(sword&&result){if(accepted==0)ammoAfterFirstAccepted=AmmoEconomy.count(fixtureStack);accepted++;}
            String type=source.typeHolder().unwrapKey().map(k->k.location().toString()).orElse(source.getMsgId());
            String attribution="type="+type+", attacker="+(source.getEntity()==null?null:source.getEntity().getUUID())
                +", shot="+(source instanceof ShotContext.GunDamageSource hit?hit.shot().shooterId()+"/"+hit.shot().weaponId():"none")
                +", expected="+owner+"/"+(fixtureStack==null?"none":ShotContext.weaponId(fixtureStack));
            if(!sword){String detail=attribution+", amount="+amount+", accepted="+result+", health="+before+"->"+getHealth();
                foreignDamage.add(detail);Destiny2Mod.LOGGER.error("[SwordChainSmoke] FOREIGN_FIXTURE_HURT {}",detail);}
            else if(shieldFixture)Destiny2Mod.LOGGER.info("[SwordChainSmoke] SHIELD_HURT {} amount={} accepted={} health={}->{} ammo={} useTicks={} blocking={} position={} head={} body={}",
                attribution,amount,result,before,getHealth(),AmmoEconomy.count(fixtureStack),getTicksUsingItem(),isBlocking(),position(),getYHeadRot(),yBodyRot);
            return result;
        }
        @Override public void die(net.minecraft.world.damagesource.DamageSource source){
            if(source instanceof ShotContext.GunDamageSource)deaths++;super.die(source);
        }
    }
    private static ItemStack fixtureStack;
    private static long expectedNext;
    private static final com.google.gson.JsonArray CASES=new com.google.gson.JsonArray();
    private record Observation(SourceSwordCombat.ActionState action,SourceSwordCombat.ActorMotion motion,
            int ammo,int stacks,long tick,String instance,int attempts,int accepted,int deaths,float health,
            int ammoAtFirstAttempt,int ammoAfterFirstAccepted,int tirelessKills,
            SourceSwordCombat.FollowUpTransition transition,int piercingAttempts,boolean shieldBlocking,
            boolean blockingAtFirst,int shieldUseTicksAtFirst,float targetHealth,
            float targetInitialHealth,float targetMaxHealth,int targetUseTicks,boolean targetLoaded,String targetPose,
            java.util.List<String> foreignDamage) { }

    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        &&"sword_chain".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Sword chain: "+why);}
    private static void server(Minecraft mc,java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> task){
        var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{var player=mc.getSingleplayerServer().getPlayerList().getPlayer(id);check(player!=null,"server player exists");task.accept(player);}
            catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[SwordChainSmoke] SERVER_FAIL",error);}
        });
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void observe(PlayerTickEvent.Post event){
        if(!enabled()||owner==null||!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
                ||!owner.equals(player.getUUID()))return;
        var action=SourceSwordCombat.actionState(player);var motion=SourceSwordCombat.actorMotion(player);
        var stack=fixtureStack;
        int ammo=stack==null?0:AmmoEconomy.count(stack),stacks=stack==null?0:SharedPerkEffects.state(stack).getInt("batch_lament_stacks");
        if(action!=null&&action.action()!=null){
            if(firstStart<0){firstStart=action.startTick();previousAction=action;}
            else if(action.startTick()==firstStart&&motion!=null&&motion.stopped())firstStopped=true;
            else if(action.startTick()!=firstStart&&nextStart<0){
                nextStart=action.startTick();secondReset=motion!=null&&!motion.stopped();
            }
        }else if(firstStart>=0&&nextStart<0&&previousAction!=null&&previousAction.action()!=null)intermediateIdle=true;
        observed=new Observation(action,motion,ammo,stacks,player.level().getGameTime(),
            stack==null?"":ShotContext.weaponId(stack),target==null?0:target.attempts,target==null?0:target.accepted,
            target==null?0:target.deaths,player.getHealth(),target==null?-1:target.ammoAtFirstAttempt,
            target==null?-1:target.ammoAfterFirstAccepted,stack==null?0:SharedPerkEffects.state(stack).getInt("batch_tireless_kills"),SourceSwordCombat.followUpTransition(player),
            target==null?0:target.piercingAttempts,target!=null&&target.isBlocking(),target!=null&&target.blockingAtFirst,
            target==null?-1:target.shieldUseTicksAtFirst,target==null?0:target.getHealth(),
            target==null?0:target.initialHealth,target==null?0:target.initialMaxHealth,target==null?0:target.getTicksUsingItem(),
            target!=null&&player.level().getEntity(target.getId())==target,
            target==null?"none":target.position()+" head="+target.getYHeadRot()+" body="+target.yBodyRot,
            target==null?java.util.List.of():java.util.List.copyOf(target.foreignDamage));
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void isolateDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if(enabled()&&!event.getEntity().level().isClientSide()&&event.getEntity().getTags().contains("D2SwordChainSmoke")) {
            event.setCanceled(true);fixtureDropsCanceled++;
        }
    }
    private static void next(int value){stage=value;elapsed=0;}
    private static void inputsOff(Minecraft mc){
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);AbilityClient.MELEE.setDown(false);
        if(mc.player!=null)SourceSwordInput.poll(mc.player.getMainHandItem());
    }
    private static void click(Minecraft mc,boolean heavy){
        var mapping=heavy?mc.options.keyUse:mc.options.keyAttack;
        // The press is already released, exercising the previously discarded
        // consumeClick path as well as the real sword packet handler.
        mapping.setDown(false);KeyMapping.click(mapping.getKey());
        SourceSwordInput.poll(mc.player.getMainHandItem());
    }
    private static void resetObservation(){
        observed=null;previousAction=null;firstStart=nextStart=-1;firstStopped=secondReset=intermediateIdle=false;
    }
    private static void equip(Minecraft mc,String id,boolean enemy){
        inputsOff(mc);SourceSwordInput.cancel();ready=false;resetObservation();owner=mc.player.getUUID();
        mc.player.getInventory().selected=0;
        server(mc,player->{
            var level=player.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
            if(target!=null){target.discard();target=null;}
            var fixtureArea=new net.minecraft.world.phys.AABB(-12,75,-12,12,90,12);
            for(var old:level.getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.AmmoPickupEntity.class,fixtureArea)) {old.discard();cleanedAmmoPickups++;}
            for(var old:level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,fixtureArea)) {old.discard();cleanedItems++;}
            fixtureDropsCanceled=0;
            for(var old:level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                    new net.minecraft.world.phys.AABB(-12,75,-12,12,90,12),entity->entity.getTags().contains("D2SwordChainSmoke")))old.discard();
            for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++){
                level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                for(int y=80;y<86;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
            }
            player.setGameMode(GameType.SURVIVAL);player.setHealth(instanceFixture?player.getMaxHealth()/2:player.getMaxHealth());
            if(instanceFixture)player.getFoodData().setFoodLevel(6);
            player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
            player.getInventory().clearContent();player.getInventory().selected=0;
            var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+id+"_gun"));
            check(item instanceof SourceSwordItem,"real registered sword "+id);
            var stack=new ItemStack(item);((SourceSwordItem)item).initializeStoredComponents(stack);
            stack.set(ModDataComponents.GUN_RESERVE.get(),20);ShotContext.ensureWeaponId(stack);
            fixtureStack=stack;player.getInventory().setItem(0,stack);
            player.connection.teleport(.5,80,.5,180,0);player.connection.resetPosition();
            player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            if(enemy){
                target=new CountingZombie(level);
                target.setNoAi(true);target.setNoGravity(true);target.setSilent(true);
                target.addTag("D2SwordChainSmoke");
                // Vanilla MAX_HEALTH is clamped to 1024; use a legal durable
                // target and prove the actual starting value before any hurt.
                float expectedMax=instanceFixture?1000:200;
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(expectedMax);
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
                float expectedHealth=instanceFixture&&lethalFixture?1:expectedMax;
                target.setHealth(expectedHealth);target.setPos(.5,80,-.35);
                target.initialHealth=target.getHealth();target.initialMaxHealth=target.getMaxHealth();
                check(target.initialMaxHealth==expectedMax&&target.initialHealth==expectedHealth,
                    "actual fixture initial health/maxHealth "+target.initialHealth+"/"+target.initialMaxHealth+" expected "+expectedHealth+"/"+expectedMax);
                // Non-damageable vanilla sunlight protection; no armor or damage immunity.
                target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.CARVED_PUMPKIN));
                check(level.addFreshEntity(target),"fixture target accepted by entity manager");
                Destiny2Mod.LOGGER.info("[SwordChainSmoke] FIXTURE_SPAWN weapon={} instance={} initialHealth={} maxHealth={} target={}",
                    id,ShotContext.weaponId(stack),target.initialHealth,target.initialMaxHealth,target.getUUID());
                if(shieldFixture){target.setYRot(0);target.setYHeadRot(0);target.setYBodyRot(0);target.setXRot(0);
                    target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,new ItemStack(net.minecraft.world.item.Items.SHIELD));
                    target.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);}
            }
            SourceSwordCombat.guard(player,false);player.inventoryMenu.broadcastChanges();ready=true;
        });
    }
    private static boolean equipped(Minecraft mc,String id){return ready&&elapsed>25&&observed!=null
        &&ShotContext.weaponId(mc.player.getMainHandItem()).equals(observed.instance)
        &&mc.player.getMainHandItem().getItem()==BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+id+"_gun"));}
    private static boolean action(String key){var value=observed;return value!=null&&value.action!=null&&key.equals(value.action.action());}
    private static boolean idle(){var value=observed;return value!=null&&value.action!=null&&value.action.action()==null;}
    private static void deadline(){expectedNext=(long)Math.ceil(observed.action.startTick()+observed.action.durationSeconds()*20-1e-8);}
    private static void consecutive(String key){
        check(action(key),"queued original action selected: "+key);
        check(nextStart==expectedNext,"follow-up starts on original completion tick "+nextStart+" vs "+expectedNext);
        check(!intermediateIdle,"no idle server tick between original clips");
        check(!observed.action.queued(),"single queued request consumed once");
        check(observed.ammo==18,"two executed attacks consume exactly two rounds");
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        if(!prepared){prepared=true;mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);runtimeModes(new com.google.gson.JsonObject());}
        elapsed++;check(elapsed<240,"stage "+stage+" timeout");
        switch(stage){
            case 0->{equip(mc,IDS[weapon],true);next(1);}
            case 1->{if(equipped(mc,IDS[weapon])){click(mc,false);next(2);}}
            case 2->{if(action("light_1")&&sourceElapsed(mc)>=.75){
                check(!observed.action.queued(),"one short click does not create a duplicate queue");
                check(observed.ammo==19,"first click consumes one round");deadline();
                click(mc,false);next(3);
            }}
            case 3->{if(observed!=null&&observed.action!=null&&observed.action.queued()){
                check(action("light_1")&&!observed.action.queuedHeavy(),"second light waits during first action");
                check(observed.ammo==19,"queued input does not spend ammunition early");
                if(firstStopped){server(mc,player->{target.discard();target=null;});next(4);}
            }}
            case 4->{if(action("light_2")){
                consecutive("light_2");check(firstStopped&&secondReset,"first enemy stop latch resets for the next attack");
                var row=new com.google.gson.JsonObject();row.addProperty("weapon",IDS[weapon]);row.addProperty("first_tick",firstStart);
                row.addProperty("next_tick",nextStart);row.addProperty("expected_full_clip_completion_tick",expectedNext);
                row.addProperty("ammo",observed.ammo);row.addProperty("stop_latch_reset",secondReset);CASES.add(row);
                check(SourceSwordPose.active(mc.player),"real source player pose remains active through chain");
                Destiny2Mod.LOGGER.info("[SwordChainSmoke] PASS {} queued light_1 -> light_2, ticks {} -> {}, stopped/reset {}, ammo {}",
                    IDS[weapon],firstStart,nextStart,secondReset,observed.ammo);next(5);
            }}
            case 5->{if(idle()){
                check(observed.ammo==18,"queued request never creates a third attack");
                if(++weapon<IDS.length)next(0);else next(10);
            }}
            case 10->{equip(mc,"weapon_3487253372",false);next(11);}
            case 11->{if(equipped(mc,"weapon_3487253372")){
                check(ExoticSwordEffects.lament(mc.player.getMainHandItem()),"installed fixed Banshee identity");
                AbilityClient.MELEE.setDown(true);SourceSwordInput.poll(mc.player.getMainHandItem());next(12);
            }}
            case 12->{if(observed!=null&&observed.stacks>=1){click(mc,false);next(13);}}
            case 13->{if(action("powered_light_1")&&sourceElapsed(mc)>=.95){
                deadline();click(mc,true);next(14);
            }}
            case 14->{if(observed!=null&&observed.action!=null&&observed.action.queued()){
                check(observed.action.queuedHeavy()&&observed.action.queuedGuarded(),"right click keeps guarded click context");
                check(observed.ammo==19,"queued revved heavy has not consumed ammo");
                AbilityClient.MELEE.setDown(false);SourceSwordInput.poll(mc.player.getMainHandItem());next(15);
            }}
            case 15->{if(action("powered_heavy")){
                consecutive("powered_heavy");check("native.80a8ab7e".equals(observed.action.clip()),"queued Lament uses its original revved overhead clip");
                check(observed.stacks==0,"revved heavy consumes Banshee stacks");
                Destiny2Mod.LOGGER.info("[SwordChainSmoke] PASS Lament guarded queued heavy after block release: clip={}, tick={}, stacks={}",
                    observed.action.clip(),observed.action.startTick(),observed.stacks);next(16);
            }}
            case 16->{if(idle()){click(mc,true);next(17);}}
            case 17->{if(action("heavy")){
                check("native.80a8aa40".equals(observed.action.clip()),"uncharged Lament right click retains its different original heavy");
                check(observed.ammo==17,"ordinary heavy consumes one round");next(18);
            }}
            case 18->{if(idle())next(20);}
            case 20->{equip(mc,"weapon_3487253372",false);next(21);}
            case 21->{if(equipped(mc,"weapon_3487253372")){
                AbilityClient.MELEE.setDown(true);SourceSwordInput.poll(mc.player.getMainHandItem());next(22);
            }}
            case 22->{if(observed!=null&&observed.stacks>=1){click(mc,false);next(23);}}
            case 23->{if(action("powered_light_1")){
                AbilityClient.MELEE.setDown(false);SourceSwordInput.poll(mc.player.getMainHandItem());next(24);
            }}
            case 24->{if(idle()){
                check(observed.stacks>0,"active Banshee combo survives releasing block");click(mc,true);next(25);
            }}
            case 25->{if(action("powered_heavy")){
                check("native.80a8ab7e".equals(observed.action.clip()),"active combo right click chooses original overhead even after block release");
                check(observed.stacks==0&&observed.ammo==18,"heavy consumes active combo stacks/ammo once");next(26);
            }}
            case 26->{if(idle())next(30);}
            case 30->{equip(mc,"weapon_1270948323",false);next(31);}
            case 31->{if(equipped(mc,"weapon_1270948323")){click(mc,false);next(32);}}
            case 32->{if(action("light_1")&&sourceElapsed(mc)>=.75){click(mc,false);next(33);}}
            case 33->{if(observed!=null&&observed.action!=null&&observed.action.queued()){
                mc.player.getInventory().selected=1;
                server(mc,player->{player.getInventory().selected=1;player.inventoryMenu.broadcastChanges();});
                SourceSwordInput.poll(mc.player.getMainHandItem());next(34);
            }}
            case 34->{if(elapsed>60){
                check(observed.action==null,"holster invalidates queued server action");
                check(observed.ammo==19,"holstered queued input never consumes ammo or executes");
                check(SourceSwordInput.state(mc.player)==null,"holster removes client sword state");
                next(40);
            }}
            case 40->{instanceFixture=true;lethalFixture=false;equip(mc,"weapon_3487253372",true);next(41);}
            case 41->{if(equipped(mc,"weapon_3487253372")){
                AbilityClient.MELEE.setDown(true);SourceSwordInput.poll(mc.player.getMainHandItem());next(42);
            }}
            case 42->{if(observed.stacks>=1){click(mc,false);next(43);}}
            case 43->{if(action("powered_light_1"))next(44);}
            case 44->{if(idle()){
                check(observed.attempts==3&&observed.accepted==3&&observed.deaths==0,"real revved blade group executes three successful hurts");
                check(observed.stacks==4&&observed.ammo==19,"real three light hits add three stacks and spend one round");
                check(Math.abs(observed.health-(mc.player.getMaxHealth()/2+3*mc.player.getMaxHealth()*7/200))<.0001,"three real instance heals");
                recordInstances("revved_light",observed);
                AbilityClient.MELEE.setDown(false);SourceSwordInput.poll(mc.player.getMainHandItem());click(mc,true);next(45);
            }}
            case 45->{if(action("powered_heavy")){
                check("native.80a8ab7e".equals(observed.action.clip())&&observed.stacks==0,"real finishing heavy snapshots/consumes four stacks on AB7E");next(46);
            }}
            case 46->{if(idle()){
                check(observed.attempts==6&&observed.accepted==6&&observed.deaths==0,"real heavy adds precisely three hurts after light");
                check(observed.stacks==0&&observed.ammo==18,"heavy hits never add stacks or extra ammo costs");
                check(Math.abs(observed.health-(mc.player.getMaxHealth()/2+6*mc.player.getMaxHealth()*7/200))<.0001,"light and heavy heal six real instances");
                recordInstances("special_heavy_after_light",observed);next(47);
            }}
            case 47->{lethalFixture=true;equip(mc,"weapon_3487253372",true);next(48);}
            case 48->{if(equipped(mc,"weapon_3487253372")){
                check(SharedPerkEffects.has(mc.player.getMainHandItem(),"tireless_blade",2590710093L,4183521337L),"registered Lament retains fixed Tireless Blade");
                AbilityClient.MELEE.setDown(true);SourceSwordInput.poll(mc.player.getMainHandItem());next(49);
            }}
            case 49->{if(observed.stacks>=1){click(mc,false);next(50);}}
            case 50->{if(action("powered_light_1")){
                AbilityClient.MELEE.setDown(false);SourceSwordInput.poll(mc.player.getMainHandItem());next(51);
            }}
            case 51->{if(idle()){
                Destiny2Mod.LOGGER.info("[SwordChainSmoke] LAMENT_LETHAL_OBSERVED {}",observed);
                check(observed.attempts==1&&observed.accepted==1&&observed.deaths==1,"lethal main cuts off both secondary hurts and dies once");
                check(observed.stacks==2,"lethal main awards one stack: actual="+observed.stacks);
                check(observed.ammoAtFirstAttempt==19,"one round charged before first contact: actual="+observed.ammoAtFirstAttempt);
                check(observed.tirelessKills==1,"one successful powered kill reaches existing Tireless Blade: actual="+observed.tirelessKills);
                check(observed.ammoAfterFirstAccepted==20&&observed.ammo==20,"existing first-kill refund adds one round: after hurt="+observed.ammoAfterFirstAccepted+", final="+observed.ammo);
                check(Math.abs(observed.health-(mc.player.getMaxHealth()/2+mc.player.getMaxHealth()*7/200))<.0001,"lethal main heals once");
                check(fixtureDropsCanceled==1,"test suppresses one death drop event, preserving death/Tireless: actual="+fixtureDropsCanceled);
                lethalDropEventsCanceled=fixtureDropsCanceled;
                recordInstances("lethal_main",observed);next(60);
            }}
            case 60->{instanceFixture=false;lethalFixture=false;mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);equip(mc,IDS[windowWeapon],false);next(61);}
            case 61->{if(equipped(mc,IDS[windowWeapon])){click(mc,false);next(62);}}
            case 62->{if(action("light_1")&&sourceElapsed(mc)>=.30){
                check(sourceElapsed(mc)<.60,"ordinary click is inside original acceptance window");click(mc,false);next(63);
            }}
            case 63->{if(action("light_2")&&clientAction(mc,"light_2")){
                recordWindow(mc,IDS[windowWeapon]+"_light1_to_light2",18);next(64);
            }}
            case 64->{if(idle()){check(observed.ammo==18,"early window does not repeat queued attack");if(++windowWeapon<IDS.length)next(60);else next(70);}}
            case 70->{equip(mc,"weapon_3487253372",false);next(71);}
            case 71->{if(equipped(mc,"weapon_3487253372")){AbilityClient.MELEE.setDown(true);SourceSwordInput.poll(mc.player.getMainHandItem());next(72);}}
            case 72->{if(observed.stacks>=1){click(mc,false);next(73);}}
            case 73->{if(action("powered_light_1")&&sourceElapsed(mc)>=.50){
                check(sourceElapsed(mc)<.63,"revved first click inside original window");click(mc,false);next(74);
            }}
            case 74->{if(action("powered_light_2")&&clientAction(mc,"powered_light_2")){recordWindow(mc,"lament_powered1_to_powered2",18);next(75);}}
            case 75->{if(action("powered_light_2")&&sourceElapsed(mc)>=.40){
                AbilityClient.MELEE.setDown(false);SourceSwordInput.poll(mc.player.getMainHandItem());click(mc,false);next(76);
            }}
            case 76->{if(action("powered_light_3")&&clientAction(mc,"powered_light_3")){recordWindow(mc,"lament_powered2_to_powered3_guard_released",17);next(77);}}
            case 77->{if(action("powered_light_3")&&sourceElapsed(mc)>=.40){click(mc,false);next(78);}}
            case 78->{if(action("powered_light_2")&&clientAction(mc,"powered_light_2")){recordWindow(mc,"lament_powered3_returns_to_powered2",16);next(79);}}
            case 79->{if(idle()){check(observed.ammo==16,"four accepted revved actions consume four rounds");next(80);}}
            case 80->{shieldFixture=true;instanceFixture=true;lethalFixture=false;
                equip(mc,shieldCase<3?IDS[shieldCase]:"weapon_3487253372",true);next(81);}
            case 81->{if(equipped(mc,shieldCase<3?IDS[shieldCase]:"weapon_3487253372")&&observed.shieldBlocking){
                shieldReady();
                if(shieldCase<3){click(mc,false);next(82);}
                else {AbilityClient.MELEE.setDown(true);SourceSwordInput.poll(mc.player.getMainHandItem());next(83);}
            }}
            case 82->{if(idle()&&observed.attempts>0){
                Destiny2Mod.LOGGER.info("[SwordChainSmoke] SHIELD_ORDINARY_OBSERVED case={} {}",shieldCase,observed);
                check(observed.attempts==1&&observed.accepted==0&&observed.piercingAttempts==0,"ordinary real sword input remains blocked by vanilla shield: "+observed);
                check(observed.targetHealth==1000&&observed.ammo==19,"blocked ordinary swing spends one round and deals no health damage: "+observed);
                recordShield(mc,IDS[shieldCase]+"_ordinary_blocked");shieldCase++;next(80);
            }}
            case 83->{if(observed.stacks>=1){click(mc,false);next(84);}}
            case 84->{if(action("powered_light_1")){AbilityClient.MELEE.setDown(false);SourceSwordInput.poll(mc.player.getMainHandItem());next(85);}}
            case 85->{if(idle()&&observed.attempts>0){
                check(observed.attempts==3&&observed.accepted==3&&observed.piercingAttempts==3,"real revved light passes three instances through raised shield");
                check(observed.stacks==4&&observed.ammo==19&&observed.targetHealth<1000,"revved shield hits retain real stacks/ammo/damage: "+observed);
                recordShield(mc,"lament_revved_light_pierces");click(mc,true);next(86);
            }}
            case 86->{if(action("powered_heavy"))next(87);}
            case 87->{if(idle()){
                check(observed.attempts==6&&observed.accepted==6&&observed.piercingAttempts==6,"released-guard special heavy adds three shield-piercing instances");
                check(observed.stacks==0&&observed.ammo==18,"shield-piercing heavy consumes stacks and ammo once");
                recordShield(mc,"lament_special_heavy_pierces");next(91);
            }}
            case 91->{equip(mc,"weapon_3487253372",true);next(92);}
            case 92->{if(equipped(mc,"weapon_3487253372")&&observed.shieldBlocking){
                shieldReady();
                AbilityClient.MELEE.setDown(true);SourceSwordInput.poll(mc.player.getMainHandItem());next(93);}}
            case 93->{if(observed.stacks>=1){click(mc,true);next(94);}}
            case 94->{if(action("powered_heavy")&&sourceElapsed(mc)>=.30){
                check(sourceElapsed(mc)<.75,"heavy follow-up click before original transition deadline");
                AbilityClient.MELEE.setDown(false);SourceSwordInput.poll(mc.player.getMainHandItem());click(mc,false);next(95);
            }}
            case 95->{if(action("light_3")&&clientAction(mc,"light_3")){
                recordWindow(mc,"lament_powered_heavy_to_normal_light3",18);
                check(observed.stacks==0,"heavy consumption remains cleared in normal third-light action");next(96);
            }}
            case 96->{if(idle()){
                check(observed.attempts==4&&observed.accepted==3&&observed.piercingAttempts==3,"heavy three piercing instances followed by one ordinary shield-blocked instance");
                check(observed.ammo==18&&observed.stacks==0,"original normal next node does not regain revved traits or extra resource cost");
                recordShield(mc,"lament_powered_heavy_to_ordinary_light3_blocked");shieldFixture=false;next(97);
            }}
            case 97->{instanceFixture=false;equip(mc,"weapon_3487253372",false);next(98);}
            case 98->{if(equipped(mc,"weapon_3487253372")){AbilityClient.MELEE.setDown(true);SourceSwordInput.poll(mc.player.getMainHandItem());next(100);}}
            case 100->{if(observed.stacks>=1){click(mc,true);next(101);}}
            case 101->{if(action("powered_heavy")&&sourceElapsed(mc)>=.30){click(mc,false);next(102);}}
            case 102->{if(action("powered_heavy")&&sourceElapsed(mc)>=.90){
                check(observed.action.queued()&&observed.transition==null&&observed.ammo==19,"still-held guard cannot early-transition into ordinary next node");
                Destiny2Mod.LOGGER.info("[SwordChainSmoke] HEAVY_HELD_GUARD_FULL_QUEUE_PASS tick={} ammo={}",observed.tick,observed.ammo);
                inputsOff(mc);next(103);
            }}
            case 103->{if(idle())next(90);}
            case 90->{
                Destiny2Mod.LOGGER.info("[SwordChainSmoke] PASS all 3 swords: real released clicks, first/second original clips, same completion tick, no duplicate ammo, hit-stop reset; Lament active/queued Banshee original AB7E vs ordinary AA40; holster cancels queue; actual three-instance light/heavy callbacks and lethal cutoff");
                var receipt=new com.google.gson.JsonObject();receipt.addProperty("status","PASS");receipt.add("actual_chains",CASES);
                runtimeModes(receipt);
                receipt.addProperty("lament_queued_and_released_guard_heavy_clip","native.80a8ab7e");receipt.addProperty("lament_ordinary_heavy_clip","native.80a8aa40");
                receipt.add("actual_lament_damage_instances",INSTANCE_CASES);receipt.addProperty("mc_same_contact_instance_adapter",true);
                check(capturedWindows==7&&pendingCapture==null,"seven actual post-render action captures completed");
                receipt.add("actual_early_followups",WINDOW_CASES);receipt.addProperty("mc_source_ground_attack_window_adapter",true);
                receipt.add("owned_motion",new com.google.gson.Gson().toJsonTree(com.atlanticpho.destiny2mod.client.render.IrisWeaponMotionBridge.diagnostics()));
                receipt.addProperty("gl_errors",glErrors);check(glErrors==0,"no actual frame GL errors");
                check(SHIELD_CASES.size()==6,"ordinary negative cases, both revved shield cases, and heavy-to-normal trait reset completed");
                receipt.add("actual_mc_shield_cases",SHIELD_CASES);receipt.addProperty("champion_barrier_verified",false);
                receipt.addProperty("held_guard_rejects_heavy_to_normal_early_transition",true);
                receipt.addProperty("cleaned_fixture_ammo_pickups",cleanedAmmoPickups);receipt.addProperty("cleaned_fixture_items",cleanedItems);
                receipt.addProperty("lethal_fixture_drop_events_canceled",lethalDropEventsCanceled);receipt.addProperty("actual_coverage","local integrated server; third-person early-window screenshots; original chains/damage/shields are behavior checks; no remote multiplayer claim");
                receipt.addProperty("original_independent_instance_timing_recovered",false);receipt.addProperty("holster_cancels_pending",true);receipt.addProperty("original_early_cancel_window_recovered",false);
                try{java.nio.file.Files.writeString(mc.gameDirectory.toPath().resolve("source-sword-chain-acceptance.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(receipt));}
                catch(java.io.IOException error){throw new AssertionError("Fresh sword chain receipt",error);}
                inputsOff(mc);mc.stop();next(99);
            }
            case 99->{ }
            default->throw new AssertionError("Unknown sword chain smoke stage "+stage);
        }
    }
    private static void shieldReady() {
        check(observed.targetInitialHealth==1000&&observed.targetMaxHealth==1000&&observed.targetHealth==1000,
            "legal shield fixture starts undamaged at actual max health: "+observed);
        check(observed.targetLoaded&&observed.targetUseTicks>=5&&observed.shieldBlocking,"actual loaded shield user is ready: "+observed);
        check(observed.foreignDamage.isEmpty(),"no environmental or other-owner damage before shield attack: "+observed);
        Destiny2Mod.LOGGER.info("[SwordChainSmoke] SHIELD_READY {}",observed);
    }
    private static void recordShield(Minecraft mc,String name) {
        check(observed.foreignDamage.isEmpty(),"no environmental or other-owner damage during shield case: "+observed);
        check(observed.blockingAtFirst&&observed.shieldUseTicksAtFirst>=5,"vanilla shield was genuinely raised before actual contact");
        check(observed.shieldBlocking,"sword piercing leaves shield use enabled");
        var row=new com.google.gson.JsonObject();row.addProperty("case",name);row.addProperty("attempted_hurts",observed.attempts);
        row.addProperty("accepted_hurts",observed.accepted);row.addProperty("piercing_attempts",observed.piercingAttempts);
        row.addProperty("blocking_at_first_hurt",observed.blockingAtFirst);row.addProperty("shield_use_ticks_at_first_hurt",observed.shieldUseTicksAtFirst);
        row.addProperty("shield_still_blocking",observed.shieldBlocking);row.addProperty("target_health",observed.targetHealth);
        row.addProperty("target_initial_health",observed.targetInitialHealth);row.addProperty("target_max_health",observed.targetMaxHealth);
        row.addProperty("target_loaded",observed.targetLoaded);row.addProperty("current_shield_use_ticks",observed.targetUseTicks);
        row.addProperty("target_pose",observed.targetPose);row.add("foreign_damage",new com.google.gson.Gson().toJsonTree(observed.foreignDamage));
        row.addProperty("ammo",observed.ammo);row.addProperty("stacks",observed.stacks);row.addProperty("actual_camera",mc.options.getCameraType().name());
        SHIELD_CASES.add(row);Destiny2Mod.LOGGER.info("[SwordChainSmoke] MC_SHIELD_PASS {}",row);
    }
    private static void recordInstances(String name,Observation value) {
        var row=new com.google.gson.JsonObject();row.addProperty("case",name);row.addProperty("attempted_hurts",value.attempts);
        row.addProperty("accepted_hurts",value.accepted);row.addProperty("deaths",value.deaths);row.addProperty("stacks",value.stacks);
        row.addProperty("ammo",value.ammo);row.addProperty("player_health",value.health);row.addProperty("tick",value.tick);INSTANCE_CASES.add(row);
        row.addProperty("ammo_before_first_hurt",value.ammoAtFirstAttempt);row.addProperty("ammo_after_first_accepted_hurt",value.ammoAfterFirstAccepted);
        row.addProperty("tireless_powered_kills",value.tirelessKills);
        row.addProperty("fixture_drop_events_canceled",fixtureDropsCanceled);
        Destiny2Mod.LOGGER.info("[SwordChainSmoke] LAMENT_INSTANCE_PASS {} attempts={} accepted={} deaths={} stacks={} ammo={} health={}",
            name,value.attempts,value.accepted,value.deaths,value.stacks,value.ammo,value.health);
    }
    private static double sourceElapsed(Minecraft mc) {
        var source=SourceSwordCombat.profile(mc.player.getMainHandItem()).actions.get(observed.action.action());
        return (observed.tick-observed.action.startTick())/20.0*source.durationSeconds/observed.action.durationSeconds();
    }
    private static boolean clientAction(Minecraft mc,String key) {
        var client=SourceSwordInput.state(mc.player);return client!=null&&key.equals(client.action());
    }
    private static void recordWindow(Minecraft mc,String name,int ammo) {
        var t=observed.transition;check(t!=null,"real accepted transition record exists: "+name);
        var profile=SourceSwordCombat.profile(mc.player.getMainHandItem());var old=profile.actions.get(t.fromAction());
        var window=old.followUps.stream().filter(w->w.sourceWindow.equals(t.sourceWindow())).findFirst().orElseThrow();
        double received=(t.receivedTick()-t.fromTick())/20.0/t.timeScale();
        check(window.accepts(received),"server received actual click inside original window");
        long expected=(long)Math.ceil(Math.max(t.receivedTick(),t.fromTick()+window.transitionSeconds*t.timeScale()*20)-1e-8);
        check(t.deadlineTick()==expected&&t.executedTick()==expected&&observed.action.startTick()==expected,"exact independent original-window deadline: "+t);
        check(expected<(long)Math.ceil(t.fromTick()+old.durationSeconds*t.timeScale()*20-1e-8),"actual transition precedes full clip end");
        double cutoff=Math.max(received,window.transitionSeconds);
        int expectedContacts=(int)old.contacts.stream().filter(c->c.timeSeconds<=cutoff+1e-9).count();
        check(t.oldContactsConsumed()==expectedContacts&&t.oldContactsConsumed()<t.oldContactCount(),"no old contact tail after early boundary");
        check(window.nextAction.equals(observed.action.action())&&profile.actions.get(window.nextAction).clip.equals(observed.action.clip()),"original next node and actual clip");
        check(observed.ammo==ammo&&!observed.action.queued(),"early transition consumes one input and one round");
        check(SourceSwordPose.active(mc.player),"actual source pose active through early transition");
        var row=new com.google.gson.Gson().toJsonTree(t).getAsJsonObject();row.addProperty("case",name);row.addProperty("ammo",ammo);
        row.addProperty("client_action",SourceSwordInput.state(mc.player).action());row.addProperty("actual_clip",observed.action.clip());
        String capture="source-sword-chain-"+name+".png";
        check(pendingCapture==null,"previous rendered action capture completed");
        pendingCapture=new PendingCapture(capture,observed.action.action(),observed.action.startTick(),row);
        row.addProperty("screenshot",capture);WINDOW_CASES.add(row);
        Destiny2Mod.LOGGER.info("[SwordChainSmoke] EARLY_WINDOW_PASS {} {}",name,row);
    }
    @SubscribeEvent public static void captureRenderedWindow(net.neoforged.neoforge.client.event.RenderFrameEvent.Post event) {
        if(!enabled())return;
        while(org.lwjgl.opengl.GL11.glGetError()!=org.lwjgl.opengl.GL11.GL_NO_ERROR)glErrors++;
        if(pendingCapture==null)return;
        var mc=Minecraft.getInstance();var capture=pendingCapture;var client=SourceSwordInput.state(mc.player);
        check(client!=null&&capture.action.equals(client.action())&&capture.startTick==client.startTick(),"same original action remains active in rendered capture frame");
        try(var image=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(mc.gameDirectory.toPath().resolve(capture.file));}
        catch(java.io.IOException error){throw new AssertionError("Early source action screenshot",error);}
        capture.row.addProperty("capture_phase","RenderFrameEvent.Post");capture.row.addProperty("captured_current_action",true);
        capture.row.add("owned_motion",new com.google.gson.Gson().toJsonTree(com.atlanticpho.destiny2mod.client.render.IrisWeaponMotionBridge.diagnostics()));
        capturedWindows++;pendingCapture=null;
    }
    private static void runtimeModes(com.google.gson.JsonObject receipt) {
        boolean iris;
        try{iris=(boolean)Class.forName("net.irisshaders.iris.Iris").getMethod("isPackInUseQuick").invoke(null);}
        catch(ClassNotFoundException absent){iris=false;}
        catch(ReflectiveOperationException error){throw new AssertionError("Read actual Iris mode",error);}
        boolean expectedIris=Boolean.getBoolean("destiny2mod.sourceSwordRenderIris");
        boolean animator=com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled();
        boolean expectedAnimator=Boolean.getBoolean("destiny2mod.sourceSwordExpectedPlayerAnimator");
        receipt.addProperty("actual_shaderpack_enabled",iris);receipt.addProperty("expected_shaderpack_enabled",expectedIris);
        receipt.addProperty("actual_player_animator_installed",animator);receipt.addProperty("expected_player_animator_installed",expectedAnimator);
        check(iris==expectedIris,"requested shader mode active: actual="+iris+", expected="+expectedIris);
        check(animator==expectedAnimator,"requested PlayerAnimator mode loaded: actual="+animator+", expected="+expectedAnimator);
    }
    private SourceSwordChainSmoke() { }
}
