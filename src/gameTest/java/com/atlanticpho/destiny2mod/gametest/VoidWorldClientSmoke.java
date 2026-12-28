package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.network.GuardianLoadoutRequest;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import java.nio.file.*;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Run only in the dedicated QA save. Test fixtures are server-side. All actions
 * use real client bindings and the production packets. No test renders an effect. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class VoidWorldClientSmoke {
    private static final boolean ACTIVE=Boolean.getBoolean("destiny2mod.voidWorldClientSmoke");
    private static final String PREFIX="[VoidWorld] ";
    private static final int Y=170;
    private static int step,age,total,frames;
    private static boolean done;
    private static Path output;
    private static String capture;
    private static volatile Throwable failure;
    private record Sample(GuardianClass kind,int id,float health,float other,float shield,int cooldown,
                          boolean volatileOther,boolean weakened,boolean disoriented,boolean invisible,boolean prowl){}
    private static volatile Sample sample;
    // Integrated server thread only.
    private static Mob target,other;
    private static void check(boolean condition,String message){
        if(!condition)throw new IllegalStateException(message);
    }
    private static void onServer(Minecraft mc,Consumer<ServerPlayer> work){
        var server=mc.getSingleplayerServer();var id=mc.player.getUUID();
        server.execute(()->{
            try{work.accept(java.util.Objects.requireNonNull(server.getPlayerList().getPlayer(id)));}
            catch(Throwable ex){failure=ex;}
        });
    }
    private static void observe(ServerPlayer p){
        sample=new Sample(GuardianLoadouts.current(p).guardianClass(),target.getId(),target.getHealth(),other.getHealth(),
            SourcePerkBridge.overshieldAmount(p),p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),
            SkillElementCombat.volatileMarked(other),SkillElementCombat.abilityWeakened(other),target.hasEffect(MobEffects.BLINDNESS),
            p.hasEffect(MobEffects.INVISIBILITY),p.hasEffect(VoidStatusEffects.PROWL));
    }
    private static Mob mob(ServerPlayer p,double x,double z,float hp){
        var m=EntityType.HUSK.create(p.serverLevel());
        m.setNoAi(true);m.setPersistenceRequired();m.setPos(x,Y,z);m.setHealth(hp);m.addTag("void_world_fixture");
        check(p.serverLevel().addFreshEntity(m),"spawn fixture");return m;
    }
    private static void learn(ServerPlayer p,String category,long hash){
        var l=GuardianLoadouts.current(p);
        if(IkoraLearning.learned(p,l.guardianClass(),l.element(),category,hash))return;
        var entry=GuardianSkillDefinitions.find(l.guardianClass(),l.element(),category,hash).orElseThrow();
        check(IkoraLearning.learn(p,IkoraLearning.id(entry)).accepted(),"learn "+hash);
    }
    private static void configure(ServerPlayer p,GuardianClass kind){
        GuardianAbilities.cancel(p);
        p.removeAllEffects();
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.setNoGravity(false);
        p.getInventory().clearContent();p.inventoryMenu.broadcastChanges();
        p.getInventory().selected=8;
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(8));
        p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,GuardianElement.VOID));
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
        PlayerWallet.setGlimmer(p,30000);
        var level=p.serverLevel();
        p.server.setDifficulty(net.minecraft.world.Difficulty.NORMAL,true);
        level.getGameRules().getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(false,p.server);
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        p.teleportTo(level,.5,Y,3.5,180,5);
        for(var e:level.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(30),m->m.getTags().contains("void_world_fixture")))e.discard();
        for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++){
            level.setBlock(new BlockPos(x,Y-1,z),(x%4==0||z%4==0?Blocks.POLISHED_ANDESITE:Blocks.SMOOTH_STONE).defaultBlockState(),2);
            for(int y=Y;y<Y+5;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        long aspect=switch(kind){case HUNTER->187655375L;case TITAN->VoidGrenadeCharge.SHIELD;case WARLOCK->VoidGrenadeCharge.CHAOS;};
        learn(p,"aspect",aspect);check(GuardianLoadouts.selectAspect(p,0,aspect).accepted(),"equip "+aspect);
        if(kind==GuardianClass.HUNTER)for(long hash:new long[]{2661180602L,3854948620L}){
            learn(p,"fragment",hash);check(GuardianLoadouts.selectFragment(p,hash,true).accepted(),"fragment "+hash);
        }
        long grenade=kind==GuardianClass.WARLOCK?1547656727L:1016030582L;
        learn(p,"grenade",grenade);
        var options=NativeGrenadeAnimations.options(kind,GuardianElement.VOID);
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==grenade)NativeGrenadeAnimations.select(p,i);
        target=mob(p,.5,kind==GuardianClass.HUNTER?1:0,kind==GuardianClass.HUNTER?3:20);
        other=kind==GuardianClass.HUNTER?mob(p,2.6,-.5,20):mob(p,.5,7,20);
        GuardianMovementEvents.sync(p,"");GuardianSkillSelection.sync(p);GuardianAbilities.sync(p);
        observe(p);
    }
    private static void stage(Minecraft mc,GuardianClass kind,int next){
        sample=null;onServer(mc,p->configure(p,kind));advance(next);
    }
    private static void advance(int next){step=next;age=0;Destiny2Mod.LOGGER.info(PREFIX+"phase={} {}",step,sample);}
    private static void shot(String label,int next){capture=label;frames=0;advance(next);}
    private static void hold(){
        AbilityClient.GRENADE.setDown(true);KeyMapping.click(AbilityClient.GRENADE.getKey());
    }
    private static void finish(Minecraft mc,Throwable error){
        done=true;AbilityClient.GRENADE.setDown(false);
        if(error!=null)Destiny2Mod.LOGGER.error(PREFIX+"FAIL phase="+step+" sample="+sample+" charge="+AbilityClient.voidCharge()+" screen="+mc.screen,error);
        else Destiny2Mod.LOGGER.info(PREFIX+"PASS output={}",output);
        mc.stop();
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!ACTIVE||done||capture==null||++frames<3)return;
        var mc=Minecraft.getInstance();
        try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            pixels.writeToFile(output.resolve(capture+".png"));
            Destiny2Mod.LOGGER.info(PREFIX+"capture={} state={} {}",capture,AbilityClient.voidCharge(),sample);
            capture=null;
        }catch(Throwable ex){finish(mc,ex);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!ACTIVE||done)return;
        var mc=Minecraft.getInstance();
        try{
            if(failure!=null)throw failure;
            mc.options.pauseOnLostFocus=false;
            if(++total>4000||++age>900)throw new IllegalStateException("timeout "+GuardianSkillClient.elementalLoadout);
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.getSingleplayerServer()==null||mc.level==null||mc.getOverlay()!=null||capture!=null)return;
            if(step==0){
                check(mc.getMobEffectTextures().get(com.atlanticpho.destiny2mod.ability.VoidStatusEffects.PROWL)
                    .contents().name().toString().equals("destiny2mod:void_prowl"),"missing priority buff atlas sprite");
                var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();
                var save=mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
                check(game.endsWith(Path.of("validation/runs/guardian-loadout-client-smoke"))&&save.equals(game.resolve("saves/void-fields-qa")),"isolated QA save");
                output=Files.createDirectories(game.resolve("void-evidence-"+System.currentTimeMillis()));
                mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.guiScale().set(2);mc.resizeDisplay();
                mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=false;
                stage(mc,GuardianClass.HUNTER,1);return;
            }
            if(mc.screen!=null){mc.setScreen(null);return;}
            var s=sample;var l=GuardianSkillClient.elementalLoadout;
            if(step==18){
                if(l!=null&&l.element()==GuardianElement.ARC&&AbilityClient.voidCharge().equals(com.atlanticpho.destiny2mod.network.VoidChargeState.IDLE))
                    finish(mc,null);
                return;
            }
            if(s==null||l==null||l.guardianClass()!=s.kind()||l.element()!=GuardianElement.VOID)return;
            if(age%2==0)onServer(mc,VoidWorldClientSmoke::observe);
            var targetClient=mc.level.getEntity(s.id());
            var charge=AbilityClient.voidCharge();
            switch(step){
                case 1->{
                    if(age<45||targetClient==null||!mc.shouldEntityAppearGlowing(targetClient)
                        ||!(mc.hitResult instanceof EntityHitResult hit)||hit.getEntity()!=targetClient)return;
                    check(!targetClient.isCurrentlyGlowing(),"priority must be viewer-local");
                    shot("01-hunter-priority",2);
                }
                case 2->{KeyMapping.click(AbilityClient.FINISHER.getKey());advance(3);}
                case 3->{
                    if(s.health()>0||!s.invisible()||!s.prowl()||!s.volatileOther()||!s.weakened()
                        ||!mc.player.hasEffect(MobEffects.INVISIBILITY)||!mc.player.hasEffect(VoidStatusEffects.PROWL))return;
                    shot("02-hunter-finisher",4);
                }
                case 4->{stage(mc,GuardianClass.TITAN,5);}
                case 5->{
                    if(age<25||targetClient==null||AbilityClient.arcBusy())return;
                    check(!s.invisible()&&!s.prowl()&&!mc.shouldEntityAppearGlowing(targetClient),"retire hunter");
                    hold();advance(6);
                }
                case 6->{if(s.shield()>0&&charge.progress()<0&&s.cooldown()>0)shot("03-titan-guard",7);}
                case 7->{AbilityClient.GRENADE.setDown(false);advance(8);}
                case 8->{if(s.health()<20&&s.other()==20&&s.disoriented()&&charge.progress()==0)shot("04-titan-release",9);}
                case 9->{stage(mc,GuardianClass.WARLOCK,10);}
                case 10->{if(age>=25&&targetClient!=null&&!AbilityClient.arcBusy()){check(s.shield()==0,"retire shield");hold();advance(11);}}
                case 11->{if(charge.progress()==100&&!charge.spareCharging())shot("05-warlock-full",12);}
                case 12->{mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);advance(20);}
                case 20->{if(age>=8)shot("05b-warlock-third-person",21);}
                case 21->{AbilityClient.GRENADE.setDown(false);advance(13);}
                case 13->{if(s.health()<20&&s.other()==20&&charge.spareCharging()&&charge.progress()==0&&s.cooldown()==0)shot("06-warlock-release",14);}
                case 14->{if(!AbilityClient.arcBusy()){mc.options.setCameraType(CameraType.FIRST_PERSON);hold();advance(15);}}
                case 15->{if(charge.progress()>0){AbilityClient.GRENADE.setDown(false);advance(16);}}
                case 16->{if(s.cooldown()>0&&charge.progress()==0&&charge.spareCharging())shot("07-warlock-second",17);}
                case 17->{
                    if(AbilityClient.arcBusy())return;
                    onServer(mc,p->{target.discard();other.discard();});
                    NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.ARC.ordinal()));
                    advance(18);
                }
                default->{}
            }
        }catch(Throwable ex){finish(mc,ex);}
    }
    private VoidWorldClientSmoke(){}
}
