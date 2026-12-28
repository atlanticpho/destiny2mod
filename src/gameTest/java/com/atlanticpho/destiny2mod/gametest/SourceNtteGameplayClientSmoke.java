package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.entity.DestinyBullet;
import com.atlanticpho.destiny2mod.perk.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Real input/network/accepted hits and natural server clocks. No visual portal
 * is injected, and the receipt explicitly leaves the original FX unresolved. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceNtteGameplayClientSmoke {
    private static final String TAG="D2NtteGameplaySmokeTarget";
    private static int stage,age,startup,requests,negativeHits,slowAmmo,frames,capacity;
    private static UUID owner;
    private static volatile int targetId,primaryHits,precisionHits,portalHits,stacks,ammo,slowCommands;
    private static volatile boolean ready,active,keyword,reset;
    private static volatile long now,opened=-1;
    private static volatile String instance,failure;
    private static volatile String healingInstance;
    private static volatile ServerPlayer healer;
    private static volatile boolean healingReady,guardAccepted,healingAccepted;
    private static volatile float healingHealth;
    private static float healthBefore;
    private static boolean healingRequested;
    private static final List<Long> launches=new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final JsonObject result=new JsonObject();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&"ntte_gameplay".equals(System.getProperty("destiny2mod.sourceSmokeScope",""));}
    private static void check(boolean b,String why){if(!b)throw new AssertionError(why+" stage="+stage+" age="+age+" hits="+primaryHits+" stacks="+stacks+" ammo="+ammo);}
    private static void next(int s){stage=s;age=0;}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> action){mc.getSingleplayerServer().execute(()->{
        try{action.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(owner));}
        catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[NtteGameplay] SERVER_FAIL",e);}
    });}
    @SubscribeEvent public static void damage(LivingDamageEvent.Post e){
        if(!enabled()||owner==null||e.getEntity().getId()!=targetId||!(e.getSource() instanceof ShotContext.GunDamageSource gun)||!owner.equals(gun.shot().shooterId()))return;
        if(SharedPerkEffects.state(gun.shot().weaponSnapshot()).getBoolean("time_slip_projectile"))portalHits++;
        else {primaryHits++;if(gun.precision())precisionHits++;}
    }
    @SubscribeEvent public static void join(EntityJoinLevelEvent e){
        if(!enabled()||owner==null||e.getLevel().isClientSide||!(e.getEntity() instanceof DestinyBullet b)||b.getOwner()==null||!owner.equals(b.getOwner().getUUID()))return;
        try{var f=DestinyBullet.class.getDeclaredField("shotContext");f.setAccessible(true);var shot=(ShotContext)f.get(b);
            if(shot!=null&&SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("time_slip_projectile")){
                check(instance.equals(shot.weaponId()),"secondary keeps actual original-instance identity");
                check(b.getDeltaMovement().length()>0&&Double.isFinite(b.getDeltaMovement().length()),"actual portal projectile has finite original weapon speed");
                launches.add(e.getLevel().getGameTime());
            }
        }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
    }
    @SubscribeEvent public static void observe(PlayerTickEvent.Post e){
        if(!enabled()||owner==null||!(e.getEntity() instanceof ServerPlayer p)||!owner.equals(p.getUUID()))return;
        now=p.level().getGameTime();active=NoTimeToExplainEffects.active(p);
        if(active&&opened<0)opened=now;
        stacks=NoTimeToExplainEffects.stacks(p.getMainHandItem());ammo=p.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
        var target=p.serverLevel().getEntity(targetId);keyword=target instanceof Zombie z&&StasisStatusEffects.slowed(z);
        if(healingReady){guardAccepted=SourceSwordCombat.guarding(p);healingHealth=p.getHealth();healingAccepted=SourceExpandedPerks.lunge(p.getMainHandItem())==1.8f;}
    }
    private static void capture(Minecraft mc,String label){try{
        var path=mc.gameDirectory.toPath().resolve("screenshots/ntte-gameplay-"+label+".png");Files.createDirectories(path.getParent());
        try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(path);}
    }catch(Exception e){throw new IllegalStateException(e);}}
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        if(stage==10){mc.stop();return;}age++;check(age<600,"stage timeout");
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);frames++;
        check(org.lwjgl.opengl.GL11.glGetError()==0,"actual gameplay GL state");
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        switch(stage){
            case 0->{mc.setScreen(null);mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);owner=mc.player.getUUID();
                server(mc,p->{var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                    for(var z:level.getEntitiesOfClass(Zombie.class,new net.minecraft.world.phys.AABB(-5,79,-5,6,86,18)))if(z.getTags().contains(TAG)||z.getTags().contains("D2RangeTarget"))z.discard();
                    for(int x=-3;x<=3;x++)for(int z=-3;z<=15;z++){level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.STONE.defaultBlockState());for(int y=80;y<=85;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());}
                    p.setGameMode(GameType.CREATIVE);p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();
                    var gun=SourceNtteTests.equip(p);capacity=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun);gun.set(ModDataComponents.GUN_AMMO.get(),capacity);gun.set(ModDataComponents.GUN_RESERVE.get(),100);instance=ShotContext.weaponId(gun);
                    p.connection.teleport(.5,80,.5,0,4);p.connection.resetPosition();p.inventoryMenu.broadcastChanges();
                    var target=EntityType.ZOMBIE.create(level);target.setNoAi(true);target.setNoGravity(true);target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100000);target.setHealth(100000);
                    target.addTag(TAG);target.setPos(.5,80,10.5);target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,1200,3));level.addFreshEntity(target);targetId=target.getId();ready=true;});next(1);}
            case 1->{if(!ready)return;mc.player.getInventory().selected=0;
                if(age==1||age%20==0)mc.getConnection().send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(0));
                if(age<60||!instance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                mc.player.setYRot(0);mc.player.setXRot(4);op.aim(true);if(op.shoot()!=ShootResult.SUCCESS)return;requests++;next(2);}
            case 2->{op.aim(true);if(age<30||primaryHits<3)return;
                check(precisionHits==0&&stacks==0&&!active,"real ordinary-Slowness body hits do not grant Rewind Again");negativeHits=primaryHits;slowAmmo=ammo;
                check(ammo==capacity-primaryHits,"negative-control accepted burst actually spends ammunition");
                server(mc,p->{p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(),"effect give @e[tag="+TAG+",limit=1] destiny2mod:stasis_slow 30 0 true");
                    check(StasisStatusEffects.slowed((Zombie)p.serverLevel().getEntity(targetId)),"real /effect command resolves registered semantic Stasis effect");slowCommands=1;
                    p.addEffect(new MobEffectInstance(StasisStatusEffects.SLOW,40,0,false,false,true));});next(3);}
            case 3->{op.aim(true);
                // Vanilla sends full effect instances to the affected player;
                // ordinary observers of an NPC only receive its presentation data.
                if(!keyword||!StasisStatusEffects.slowed(mc.player))return;
                var sprite=mc.getMobEffectTextures().get(StasisStatusEffects.SLOW);
                check(!sprite.contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation()),"effect icon resolves actual shared vanilla sprite");capture(mc,"slow-command-and-icon");next(4);}
            case 4->{op.aim(true);if(active){next(5);return;}if(age%20==1&&op.shoot()==ShootResult.SUCCESS)requests++;}
            case 5->{op.aim(true);if(age<60||launches.size()<6||portalHits<6)return;
                check(stacks==10&&ammo==slowAmmo&&precisionHits==0,"real slowed body hits refund each round and open ten stacks without precision");
                for(int i=1;i<6;i++)check(launches.get(i)-launches.get(i-1)==(i%3==0?21:2),"actual existing three-round portal cadence");
                result.addProperty("slow_body_hits",primaryHits-negativeHits);result.addProperty("ammo_after_refunds",ammo);result.addProperty("portal_damage_hits",portalHits);
                result.add("actual_portal_launch_ticks",new Gson().toJsonTree(launches));capture(mc,"active-bullets-original-portal-unresolved");next(6);}
            case 6->{op.aim(true);if(now<opened+180)return;
                check(!active&&stacks==0,"natural nine-second expiry clears active portal and old stacks");
                result.addProperty("natural_expiry_tick",now);result.addProperty("activation_tick",opened);
                server(mc,p->{var target=(Zombie)p.serverLevel().getEntity(targetId);NoTimeToExplainEffects.hit(p,ShotContext.capture(p,p.getMainHandItem()),target,false);
                    check(!NoTimeToExplainEffects.active(p)&&NoTimeToExplainEffects.stacks(p.getMainHandItem())==1,"post-expiry first qualifying body hit starts at one");
                    SourceNtteTests.open(p,p.getMainHandItem(),target);p.getInventory().selected=1;NoTimeToExplainEffects.tick(new PlayerTickEvent.Post(p));
                    check(!NoTimeToExplainEffects.active(p),"stow clears portal immediately");reset=true;});next(7);}
            case 7->{if(!reset||age<10)return;capture(mc,"expired-and-stowed");
                result.addProperty("status","PASS");result.addProperty("actual_client",true);result.addProperty("actual_shaderpack_enabled",MeshShaders.isIrisShaderPackInUse());
                result.addProperty("weapon","weapon_1594120904");result.addProperty("primary_accepted_hits",primaryHits);result.addProperty("precision_hits",precisionHits);
                result.addProperty("ordinary_slow_negative_hits",negativeHits);result.addProperty("actual_shoot_requests",requests);result.addProperty("semantic_effect_command",slowCommands==1);
                result.addProperty("effect_synced_to_actual_client",true);result.addProperty("natural_expiry_and_first_new_stack",true);result.addProperty("stow_clear",true);
                result.addProperty("effect_sync_scope","affected local player; NPC eligibility is server-authoritative, no second observer tested");
                result.addProperty("observed_gameplay_frames",frames);result.addProperty("original_portal_visual_completed",false);result.addProperty("second_client_covered",false);
                server(mc,p->{var target=p.serverLevel().getEntity(targetId);if(target!=null&&target.getTags().contains(TAG))target.discard();
                    var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("destiny2mod:weapon_1270948323_gun"));
                    var gun=new net.minecraft.world.item.ItemStack(item);((com.atlanticpho.destiny2mod.item.SourceSwordItem)item).initializeStoredComponents(gun);
                    gun.set(ModDataComponents.GUN_RESERVE.get(),20);gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),new com.atlanticpho.destiny2mod.component.WeaponPerkData(null,null,null,
                        List.of(net.minecraft.resources.ResourceLocation.parse("destiny2mod:source_4274614370")),0,List.of(),0,List.of(),0,0,0,0,com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.RELOAD,List.of()));
                    check(SharedPerkEffects.has(gun,"",4274614370L),"actual shared Valiant definition is registered");
                    ShotContext.ensureWeaponId(gun);healingInstance=ShotContext.weaponId(gun);p.getInventory().setItem(0,gun);p.getInventory().selected=0;p.setHealth(p.getMaxHealth()/2);healthBefore=p.getHealth();
                    healer=new net.neoforged.neoforge.common.util.FakePlayer(p.serverLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"HealFixture"));
                    var team=p.getScoreboard().addPlayerTeam("ntteHeal"+UUID.randomUUID().toString().substring(0,5));team.setAllowFriendlyFire(false);
                    p.getScoreboard().addPlayerToTeam(p.getScoreboardName(),team);p.getScoreboard().addPlayerToTeam(healer.getScoreboardName(),team);
                    p.inventoryMenu.broadcastChanges();healingReady=true;});next(8);}
            case 8->{if(!healingReady||age<20||!healingInstance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(true);
                com.atlanticpho.destiny2mod.client.input.SourceSwordInput.poll(mc.player.getMainHandItem());
                if(!guardAccepted)return;
                if(!healingRequested){healingRequested=true;server(mc,p->new SourcePerkBridge().cure(healer,p,1));}
                next(9);}
            case 9->{com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(true);
                com.atlanticpho.destiny2mod.client.input.SourceSwordInput.poll(mc.player.getMainHandItem());
                if(!healingAccepted||healingHealth<=healthBefore||SourceExpandedPerks.lunge(mc.player.getMainHandItem())!=1.8f)return;
                result.addProperty("actual_guard_key_network_accepted",guardAccepted);result.addProperty("actual_allied_cure_lunge_server_and_client",true);
                result.addProperty("allied_healer_scope","server FakePlayer fixture; no second client or co-op rendering claimed");
                capture(mc,"allied-cure-guard");com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(false);
                com.atlanticpho.destiny2mod.client.input.SourceSwordInput.poll(mc.player.getMainHandItem());
                server(mc,p->SourcePerkBridge.clear(p));next(11);}
            case 11->{if(age<10)return;
                try{Files.writeString(mc.gameDirectory.toPath().resolve("ntte-gameplay-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));}catch(Exception e){throw new IllegalStateException(e);}
                Destiny2Mod.LOGGER.info("[NtteGameplay] PASS {}",result);next(10);}
        }
    }
}
