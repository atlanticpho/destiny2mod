package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.event.common.GunDrawEvent;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerDrawGun;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Actual client hotbar keys -> ShootInputHandler -> draw payload -> real server
 * perk state. Setup uses real gun-attributed damage/death events. No FakePlayer. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceWeaponSwitchPerkClientSmoke {
    private static volatile int stage;
    private static int age,startup,frames,keyPresses,drawBeforeInvalid,drawBeforeTransition;
    private static long invalidSentTick,duplicateSentTick;
    private static UUID owner;
    private static volatile boolean ready;
    private static boolean initialKeySent;
    private static volatile String failure,held="",lastKill="",drawn="";
    private static volatile long now,killTick,assassinDeadline,combatTick,discordDeadline,frenzyDeadline,combatStart=-1;
    private static volatile double movementBonus;
    private static volatile float serverDiscordAim=1;
    private static volatile String serverDiscordState="",serverDiscordPerks="";
    private static volatile int serverDraws,clientDraws,realKills,realCombatHits;
    private static volatile Zombie target;
    private static final String[] instances=new String[5];
    private static final List<JsonObject> samples=new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final JsonObject result=new JsonObject();
    private static final ResourceLocation MOVE=ResourceLocation.fromNamespaceAndPath("destiny2mod","source_movement_perks");
    private static long expectedKillTick,expectedAssassinDeadline,expectedDiscordDeadline,expectedCombatTick;
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&"weapon_switch_perks".equals(System.getProperty("destiny2mod.sourceSmokeScope",""));}
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why+" stage="+stage+" age="+age+" tick="+now);}
    private static void next(int value){stage=value;age=0;progress(Minecraft.getInstance(),"RUNNING",null);}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> action){mc.getSingleplayerServer().execute(()->{
        try{action.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(owner));}
        catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[WeaponSwitchPerks] SERVER_FAIL",e);}
    });}
    @SubscribeEvent public static void draw(GunDrawEvent event){
        if(!enabled()||owner==null||!event.getEntity().getUUID().equals(owner))return;
        if(event.getLogicalSide()==LogicalSide.SERVER){serverDraws++;drawn=ShotContext.weaponId(event.getCurrentGunItem());}
        else clientDraws++;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void observe(PlayerTickEvent.Post event){
        if(!enabled()||owner==null||!(event.getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(owner))return;
        try{
            now=p.level().getGameTime();held=ShotContext.weaponId(p.getMainHandItem());
            var data=p.getPersistentData();lastKill=data.getString("d2_x_last_kill_weapon");killTick=data.getLong("d2_x_last_weapon_kill");
            assassinDeadline=data.getLong("d2_x_assassin_until");combatTick=data.getLong("d2_perk_combat_last");
            var discord=p.getInventory().getItem(1);discordDeadline=SharedPerkEffects.state(discord).getLong("batch_x_discord_until");
            serverDiscordAim=SharedPerkEffects.time(discord,"aim");serverDiscordState=SharedPerkEffects.state(discord).toString();serverDiscordPerks=String.valueOf(discord.get(ModDataComponents.WEAPON_PERK_DATA.get()));
            frenzyDeadline=SharedPerkEffects.state(p.getInventory().getItem(2)).getLong("batch_frenzy_until");
            var modifier=p.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(MOVE);movementBonus=modifier==null?0:modifier.amount();
            if(stage==8&&combatStart>=0&&now-combatStart<=260&&(now-combatStart)%40==0){
                check(target!=null&&target.isAlive(),"natural combat fixture remains alive");target.invulnerableTime=0;
                check(target.hurt(ShotContext.capture(p,p.getMainHandItem()).damageSource(p.damageSources().playerAttack(p),false),1),"real periodic gun damage accepted");realCombatHits++;
            }
        }catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[WeaponSwitchPerks] OBSERVER_FAIL",e);}
    }
    private static void key(Minecraft mc,int slot){KeyMapping.click(mc.options.keyHotbarSlots[slot].getKey());keyPresses++;}
    private static boolean selected(Minecraft mc,int slot){return instances[slot].equals(held)&&instances[slot].equals(drawn)&&instances[slot].equals(ShotContext.weaponId(mc.player.getMainHandItem()));}
    private static void sample(String name){var row=new JsonObject();row.addProperty("case",name);row.addProperty("tick",now);row.addProperty("held",held);row.addProperty("last_kill",lastKill);row.addProperty("kill_tick",killTick);row.addProperty("assassin_deadline",assassinDeadline);row.addProperty("discord_deadline",discordDeadline);row.addProperty("combat_tick",combatTick);row.addProperty("frenzy_deadline",frenzyDeadline);row.addProperty("server_draw_events",serverDraws);samples.add(row);}
    private static void capture(Minecraft mc,String label){try{var path=mc.gameDirectory.toPath().resolve("screenshots/weapon-switch-perks-"+label+".png");Files.createDirectories(path.getParent());try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(path);}}catch(Exception e){throw new IllegalStateException(e);}}
    public static void tick(Minecraft mc){
        try{runTick(mc);}catch(RuntimeException|Error error){progress(mc,"FAIL",error.toString());throw error;}
    }
    private static void progress(Minecraft mc,String status,String reason){
        var row=new JsonObject();row.addProperty("status",status);row.addProperty("stage",stage);row.addProperty("age",age);row.addProperty("world_tick",now);
        row.addProperty("server_held",held);row.addProperty("last_server_drawn",drawn);row.addProperty("server_draw_events",serverDraws);row.addProperty("client_draw_events",clientDraws);row.addProperty("actual_hotbar_key_clicks",keyPresses);
        row.add("expected_instances",new Gson().toJsonTree(instances));row.addProperty("last_kill",lastKill);row.addProperty("kill_tick",killTick);row.addProperty("assassin_deadline",assassinDeadline);row.addProperty("discord_deadline",discordDeadline);row.addProperty("combat_tick",combatTick);row.addProperty("frenzy_deadline",frenzyDeadline);row.addProperty("movement_bonus",movementBonus);
        row.addProperty("server_discord_aim",serverDiscordAim);row.addProperty("server_discord_state",serverDiscordState);row.addProperty("server_discord_perks",serverDiscordPerks);row.addProperty("screen",mc.screen==null?"none":mc.screen.getClass().getName());row.addProperty("paused",mc.isPaused());
        if(mc.player!=null){var gun=mc.player.getMainHandItem();row.addProperty("client_selected_slot",mc.player.getInventory().selected);row.addProperty("client_held",ShotContext.weaponId(gun));row.addProperty("client_aim_scalar",SharedPerkEffects.time(gun,"aim"));row.addProperty("client_state",SharedPerkEffects.state(gun).toString());row.addProperty("client_perks",String.valueOf(gun.get(ModDataComponents.WEAPON_PERK_DATA.get())));}
        if(reason!=null)row.addProperty("failure",reason);row.add("completed_cases",new Gson().toJsonTree(samples));
        try{Files.writeString(mc.gameDirectory.toPath().resolve("weapon-switch-perks-progress.json"),new GsonBuilder().setPrettyPrinting().create().toJson(row));}catch(Exception e){Destiny2Mod.LOGGER.error("[WeaponSwitchPerks] progress receipt failed",e);}
        Destiny2Mod.LOGGER.info("[WeaponSwitchPerks] PROGRESS {}",row);
    }
    private static void runTick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"client world startup");return;}
        if(stage==12){mc.stop();return;}age++;frames++;if(age%40==0)progress(mc,"RUNNING",null);check(age<700,"stage timeout");
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);check(org.lwjgl.opengl.GL11.glGetError()==0,"actual client GL state");
        switch(stage){
            case 0->{mc.setScreen(null);owner=mc.player.getUUID();mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
                server(mc,p->{var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                    for(int x=-3;x<=3;x++)for(int z=-3;z<=6;z++){level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.STONE.defaultBlockState());for(int y=80;y<85;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());}
                    p.setGameMode(GameType.CREATIVE);p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();
                    ItemStack[] guns={weapon("weapon_3366545721",354401740L),weapon("weapon_2990047042",3978468247L),weapon("weapon_3281285075",4104185692L)};
                    for(int i=0;i<guns.length;i++){p.getInventory().setItem(i,guns[i]);instances[i]=ShotContext.weaponId(guns[i]);}
                    instances[3]="";var sameModel=weapon("weapon_2990047042",3978468247L);p.getInventory().setItem(4,sameModel);instances[4]=ShotContext.weaponId(sameModel);
                    check(!instances[4].equals(instances[1]),"same-model client fixture has another weapon UUID");
                    p.getInventory().selected=0;p.connection.teleport(.5,80,.5,0,0);p.connection.resetPosition();p.inventoryMenu.broadcastChanges();ready=true;});next(1);}
            case 1->{if(!ready)return;if(!initialKeySent){key(mc,0);initialKeySent=true;}if(age<40||!selected(mc,0))return;
                server(mc,p->{var victim=EntityType.ZOMBIE.create(p.serverLevel());victim.setNoAi(true);victim.setNoGravity(true);victim.setPos(.5,80,4.5);victim.setHealth(1);p.serverLevel().addFreshEntity(victim);
                    check(victim.hurt(ShotContext.capture(p,p.getMainHandItem()).damageSource(p.damageSources().playerAttack(p),false),1000)&&!victim.isAlive(),"actual server gun-attributed death triggers original perk consumers");realKills++;victim.discard();});next(2);}
            case 2->{if(realKills<1||!instances[0].equals(lastKill)||assassinDeadline<=now)return;
                expectedKillTick=killTick;expectedAssassinDeadline=assassinDeadline;sample("real-kill-before-switch");key(mc,1);next(3);}
            case 3->{if(!selected(mc,1)||discordDeadline<=now)return;
                check(lastKill.equals(instances[0])&&killTick==expectedKillTick,"network draw preserves actual other-weapon kill");
                check(assassinDeadline==expectedAssassinDeadline&&movementBonus>0,"network draw preserves actual assassin movement modifier and deadline");
                if(SharedPerkEffects.time(mc.player.getMainHandItem(),"aim")!=.75f)return;
                expectedDiscordDeadline=discordDeadline;check(expectedDiscordDeadline>expectedKillTick&&expectedDiscordDeadline<=expectedKillTick+240,"Discord follows existing ready/window contracts");
                sample("discord-client-server-active");capture(mc,"discord-active");drawBeforeInvalid=serverDraws;
                invalidSentTick=now;NetworkHandler.sendToServer(new ClientMessagePlayerDrawGun("invalid",mc.player.getInventory().selected));next(4);}
            case 4->{if(age<8||now<=invalidSentTick)return;
                check(serverDraws==drawBeforeInvalid,"invalid equipment draw payload is rejected before draw event");
                check(discordDeadline==expectedDiscordDeadline&&assassinDeadline==expectedAssassinDeadline,"invalid draw never refreshes either deadline");
                sample("invalid-draw-keeps-deadlines");duplicateSentTick=now;
                com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player).draw(mc.player.getMainHandItem().copy());next(20);}
            case 20->{if(age<5||now<=duplicateSentTick||serverDraws<=drawBeforeInvalid)return;
                check(discordDeadline==expectedDiscordDeadline&&assassinDeadline==expectedAssassinDeadline,"later valid duplicate draw preserves original deadlines");
                sample("later-valid-duplicate-draw");key(mc,0);next(5);}
            case 5->{if(!selected(mc,0))return;
                check(assassinDeadline==expectedAssassinDeadline,"switching back never renews original assassin window");check(discordDeadline==0,"stowing Discord clears its item buff");
                sample("switch-back-original-instance");key(mc,1);next(6);}
            case 6->{if(!selected(mc,1)||age<5)return;check(assassinDeadline==expectedAssassinDeadline,"second real network switch still preserves exact assassin expiry");
                check(killTick==expectedKillTick&&discordDeadline>expectedDiscordDeadline&&discordDeadline<=expectedKillTick+100+140,"true stow/ready within opportunity can rearm without extending the kill opportunity");
                sample("true-stow-ready-rearms-within-opportunity");next(7);}
            case 7->{if(now<expectedAssassinDeadline+2)return;check(movementBonus==0,"natural assassin expiry removes actual movement modifier");sample("natural-assassin-expiry");capture(mc,"assassin-expired");key(mc,0);next(21);}
            case 21->{if(!selected(mc,0)||age<3)return;key(mc,1);next(22);}
            case 22->{if(!selected(mc,1)||age<5)return;check(now-expectedKillTick>100&&discordDeadline==0,"actual stow/ready after natural opportunity expiry cannot rearm Discord");sample("natural-opportunity-expiry");
                server(mc,p->{target=EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(.5,80,4.5);target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1024);target.setHealth(1024);p.serverLevel().addFreshEntity(target);combatStart=p.level().getGameTime();});next(8);}
            case 8->{if(combatStart<0||now<combatStart+260||frenzyDeadline<=now)return;
                check(realCombatHits>=6,"Frenzy used natural combat duration with actual periodic damage");expectedCombatTick=combatTick;sample("frenzy-ready-while-stowed");key(mc,2);next(9);}
            case 9->{if(!selected(mc,2)||age<5)return;
                check(combatTick==expectedCombatTick&&frenzyDeadline>now,"actual ready preserves original combat clock and active Frenzy");
                if(Math.abs(SourcePerkEffects.damage(mc.player.getMainHandItem(),mc.level.getGameTime())-1.15f)>1e-5)return;
                sample("frenzy-client-server-active");capture(mc,"frenzy-active");key(mc,1);next(10);}
            case 10->{if(!selected(mc,1)||age<5)return;check(combatTick==expectedCombatTick,"switching away still preserves same combat event time");sample("frenzy-switch-away");
                drawBeforeTransition=serverDraws;key(mc,3);next(23);}
            case 23->{if(age<5||!selected(mc,3)||serverDraws<=drawBeforeTransition)return;
                check(mc.player.getInventory().selected==3&&mc.player.getMainHandItem().isEmpty(),"real hotbar draw synchronizes empty slot on client and server");
                check(combatTick==expectedCombatTick,"empty-hand draw preserves original combat event");sample("gun-to-empty-real-hotbar-draw");
                drawBeforeTransition=serverDraws;key(mc,4);next(24);}
            case 24->{if(age<5||!selected(mc,4)||serverDraws<=drawBeforeTransition)return;
                check(mc.player.getInventory().selected==4&&mc.player.getMainHandItem().getItem()==mc.player.getInventory().getItem(1).getItem(),"empty-to-another-instance uses the same real gun definition");
                check(!instances[4].equals(instances[1])&&combatTick==expectedCombatTick,"another same-model UUID preserves only the original player combat clock");sample("empty-to-same-model-other-uuid");
                drawBeforeTransition=serverDraws;key(mc,1);next(25);}
            case 25->{if(age<5||!selected(mc,1)||serverDraws<=drawBeforeTransition)return;
                check(mc.player.getInventory().selected==1&&combatTick==expectedCombatTick,"direct same-model UUID switch reaches correct server draw identity");sample("same-model-direct-return-original-uuid");
                result.addProperty("status","PASS");result.addProperty("actual_client",true);result.addProperty("actual_shaderpack_enabled",MeshShaders.isIrisShaderPackInUse());result.addProperty("actual_client_hotbar_key_clicks",keyPresses);
                result.addProperty("actual_client_draw_events",clientDraws);result.addProperty("actual_server_draw_events",serverDraws);result.addProperty("actual_gun_attributed_deaths",realKills);result.addProperty("actual_gun_combat_hits",realCombatHits);result.addProperty("observed_frames",frames);
                result.addProperty("trigger_scope","server real hurt/death fixture; client hotbar keys use ordinary slot/draw network path");result.addProperty("second_client_covered",false);result.addProperty("new_native_parameters_added",false);result.add("cases",new Gson().toJsonTree(samples));
                server(mc,p->{if(target!=null)target.discard();});next(11);}
            case 11->{if(age<5)return;try{Files.writeString(mc.gameDirectory.toPath().resolve("weapon-switch-perks-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));}catch(Exception e){throw new IllegalStateException(e);}Destiny2Mod.LOGGER.info("[WeaponSwitchPerks] PASS {}",result);next(12);}
        }
    }
    private static ItemStack weapon(String id,long perk){var item=ModRegistry.GENERATED_GUNS.get(id).value();var stack=new ItemStack(item);((GunItem)item).initializeStoredComponents(stack);
        var source=ResourceLocation.parse("destiny2mod:source_"+perk);check(WeaponPerkRegistry.getPerk(source.getPath())!=null,"actual source perk registered "+source);
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,null,List.of(source),0,List.of(),0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RELOAD,List.of()));
        stack.set(ModDataComponents.GUN_AMMO.get(),20);stack.set(ModDataComponents.GUN_RESERVE.get(),100);ShotContext.ensureWeaponId(stack);return stack;}
}
