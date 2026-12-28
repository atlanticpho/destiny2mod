package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.UUID;

/** Opt-in disposable-world visual check; never included in production JAR. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class WalkerClientSmoke {
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile UUID walkerId;
    private static int ticks;
    private static int startupTicks;
    private static String startupScreen="";
    private static volatile UUID targetId;
    private static final java.util.Set<String> capturedCombat = new java.util.HashSet<>();
    private static int landingEvents;
    private static long landingTick;
    private static double peakShake;
    private static final java.util.Map<Integer,Integer> impactCounts=new java.util.HashMap<>();
    private static final java.util.Map<Integer,Integer> pendingImpactCaptures=new java.util.HashMap<>();

    @SubscribeEvent public static void projectileImpact(com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileImpactEvent event) {
        if(!Boolean.getBoolean("destiny2mod.walkerClientSmoke"))return;
        impactCounts.merge(event.kind(),1,Integer::sum);
        if(!capturedCombat.contains("impact-"+event.kind()))pendingImpactCaptures.putIfAbsent(event.kind(),ticks+2);
    }

    @SubscribeEvent public static void landing(com.atlanticpho.destiny2mod.enemy.walker.WalkerLandingImpactEvent event) {
        if(!Boolean.getBoolean("destiny2mod.walkerClientSmoke"))return;
        landingEvents++;landingTick=event.walker().level().getGameTime();
        Destiny2Mod.LOGGER.info("[WalkerSmoke] landing packet count={} scale={}",landingEvents,event.walker().getScale());
    }

    private static void cameraProbe(net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        var mc=Minecraft.getInstance();
        if(mc.level==null||landingEvents==0||mc.level.getGameTime()-landingTick>=24)return;
        double delta=Math.max(Math.abs(event.getPitch()-event.getCamera().getXRot()),Math.abs(event.getRoll()));
        peakShake=Math.max(peakShake,delta);
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if(!Boolean.getBoolean("destiny2mod.walkerClientSmoke"))return;
        var mc=Minecraft.getInstance();
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen) {
            mc.screen.onClose();return; // Continue first-run setup only in this disposable smoke profile.
        }
        if(mc.player==null&&mc.screen!=null) {
            String name=mc.screen.getClass().getSimpleName();
            if(!name.equals(startupScreen)) {
                startupScreen=name;
                Destiny2Mod.LOGGER.info("[WalkerSmoke] startup screen {}",name);
                Screenshot.grab(mc.gameDirectory,"startup-"+name+".png",mc.getMainRenderTarget(),message->{});
            }
            if(++startupTicks>2400){Destiny2Mod.LOGGER.error("[WalkerSmoke] startup timed out at {}",name);mc.stop();}
        }
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        mc.noRender=false;mc.options.pauseOnLostFocus=false;mc.options.hideGui=true;
        if(mc.screen!=null)mc.setScreen(null);
        if(!prepared) {
            prepared=true;mc.options.renderDistance().set(6);mc.options.framerateLimit().set(60);
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
            mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,
                false,net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles.class,WalkerClientSmoke::cameraProbe);
            var playerId=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(playerId);
                var level=player.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                // This opt-in profile reuses a disposable save: remove previous captures' actors.
                var oldActors=new java.util.ArrayList<net.minecraft.world.entity.Entity>();
                for(var e:level.getAllEntities()) if(e instanceof FallenWalkerEntity ||
                    e instanceof com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity ||
                    e instanceof net.minecraft.world.entity.animal.IronGolem ||
                    e instanceof com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileEntity) oldActors.add(e);
                Destiny2Mod.LOGGER.info("[WalkerSmoke] removing {} previous actors",oldActors.size());
                oldActors.forEach(net.minecraft.world.entity.Entity::discard);
                for(int x=-18;x<=18;x++)for(int z=-18;z<=18;z++)
                    level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                player.setGameMode(GameType.SPECTATOR);
                player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                moveCamera(player,new Vec3(24,100,24),new Vec3(0,91,-5));
                var walker=EnemyEntities.FALLEN_WALKER.get().create(level);
                var skiff=EnemyEntities.FALLEN_SKIFF.get().create(level);
                skiff.configureDrop(new Vec3(0,80,0),0,walker);
                level.addFreshEntity(walker);level.addFreshEntity(skiff);walkerId=walker.getUUID();ready=true;
                Destiny2Mod.LOGGER.info("[WalkerSmoke] delivery spawned {}",walkerId);
            });
            return;
        }
        if(!ready)return;
        ticks++;
        if(ticks==120) {
            var playerId=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->moveCamera(mc.getSingleplayerServer().getPlayerList().getPlayer(playerId),
                new Vec3(10,88,12),new Vec3(0,84,0)));
        }
        if(ticks==240) {
            Destiny2Mod.LOGGER.info("[WalkerSmoke] landing camera events={} peakDegrees={}",landingEvents,peakShake);
            if(landingEvents!=1||peakShake<.01)Destiny2Mod.LOGGER.error("[WalkerSmoke] landing camera coverage FAILED");
        }
        if(ticks==90||ticks==135||ticks==170||ticks==365||ticks==550) {
            int captureTick=ticks;
            for(var e:mc.level.entitiesForRendering()) if(e instanceof FallenWalkerEntity walker)
                Destiny2Mod.LOGGER.info("[WalkerSmoke] client actor tick={} uuid={} position={} phase={}",captureTick,e.getUUID(),e.position(),walker.getPhase());
            Screenshot.grab(mc.gameDirectory,"walker-"+ticks+".png",mc.getMainRenderTarget(),
                message->Destiny2Mod.LOGGER.info("[WalkerSmoke] screenshot {} {}",captureTick,message.getString()));
        }
        if(ticks==210||ticks==400) {
            int step=ticks;var playerId=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(playerId);
                moveCamera(player,new Vec3(12,87,16),new Vec3(0,83,0));
                var entity=player.serverLevel().getEntity(walkerId);
                if(step==400&&entity instanceof FallenWalkerEntity walker) {
                    boolean broken=walker.damageLeg(WalkerLifecycle.Leg.LEFT_FRONT,1000);
                    Destiny2Mod.LOGGER.info("[WalkerSmoke] break={} phase={}",broken,walker.getPhase());
                }
            });
        }
        if(ticks==570) {
            mc.getSingleplayerServer().execute(()->{
                var level=mc.getSingleplayerServer().overworld();
                var entity=level.getEntity(walkerId);
                if(entity instanceof FallenWalkerEntity walker)
                    Destiny2Mod.LOGGER.info("[WalkerSmoke] final phase={} broken={} core={}",walker.getPhase(),walker.getBrokenLegMask(),walker.isCoreExposed());
            });
        }
        if(ticks==600) {
            var playerId=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(playerId);
                var level=player.serverLevel();
                player.setGameMode(GameType.CREATIVE);
                player.getAbilities().flying=true;player.onUpdateAbilities();
                var old=level.getEntity(walkerId);if(old!=null)old.discard();
                var walker=EnemyEntities.FALLEN_WALKER.get().create(level);
                walker.moveTo(0,80,0,0,0);
                com.atlanticpho.destiny2mod.enemy.walker.WalkerEncounterSupport.configure(walker,walker.getUUID(),
                    com.atlanticpho.destiny2mod.enemy.walker.WalkerEncounterConfig.BOSS);
                level.addFreshEntity(walker);walkerId=walker.getUUID();
                var target=net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level);
                target.setNoAi(true);target.moveTo(0,80,17,0,0);
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                target.setHealth(1000);level.addFreshEntity(target);targetId=target.getUUID();walker.setTarget(target);
                // Keep both actual impact target and Walker within the combat frame.
                moveCamera(player,new Vec3(16,91,29),new Vec3(0,82,8));
                Destiny2Mod.LOGGER.info("[WalkerSmoke] combat actor={} target={}",walkerId,targetId);
            });
        }
        if(ticks>=610) {
            for(var impact:pendingImpactCaptures.entrySet()) {
                String key="impact-"+impact.getKey();
                if(ticks>=impact.getValue()&&capturedCombat.add(key))
                    Screenshot.grab(mc.gameDirectory,"dusk-"+key+".png",mc.getMainRenderTarget(),message->
                        Destiny2Mod.LOGGER.info("[WalkerSmoke] impact screenshot {} {}",key,message.getString()));
            }
            mc.options.hideGui=false;
            if(ticks<=930&&ticks%25==0)mc.getSingleplayerServer().execute(()->{
                var level=mc.getSingleplayerServer().overworld();
                if(level.getEntity(walkerId) instanceof FallenWalkerEntity walker&&
                    level.getEntity(targetId) instanceof net.minecraft.world.entity.LivingEntity target) {
                    var muzzle=walker.getCombatAI().worldPose().socket(
                        com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler.Socket.MACHINE_GUN_MUZZLE);
                    var direction=target.getBoundingBox().getCenter().subtract(muzzle.position()).normalize();
                    double angle=Math.toDegrees(Math.acos(Math.clamp(direction.dot(muzzle.forward()),-1,1)));
                    Destiny2Mod.LOGGER.info("[WalkerSmoke] aim action={} age={} yaw={} scale={} MGangle={} muzzle={} target={} HP={}",
                        walker.getWalkerAction(),walker.getAnimationElapsedTicks(),walker.yBodyRot,walker.getScale(),angle,muzzle.position(),target.position(),target.getHealth());
                }
            });
            for(var e:mc.level.entitiesForRendering()) {
                String capture=null;
                if(e instanceof com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileEntity p)
                    capture="projectile-"+p.getKind();
                if(e instanceof FallenWalkerEntity w && w.getUUID().equals(walkerId)) {
                    if(w.getWalkerAction()==com.atlanticpho.destiny2mod.enemy.walker.WalkerAction.EMP) {
                        if(w.getAnimationElapsedTicks()>=38&&w.getAnimationElapsedTicks()<=42)capture="emp-wave";
                        else if(w.getAnimationElapsedTicks()>=32&&w.getAnimationElapsedTicks()<38)capture="emp-pulse";
                        else if(w.getAnimationElapsedTicks()>=15&&w.getAnimationElapsedTicks()<30)capture="emp-warning";
                    }
                    if(w.isCoreExposed())capture="combat-core";
                }
                if(capture!=null&&capturedCombat.add(capture)) {
                    String key=capture;
                    Screenshot.grab(mc.gameDirectory,"dusk-"+capture+".png",mc.getMainRenderTarget(),message->
                        Destiny2Mod.LOGGER.info("[WalkerSmoke] combat screenshot {} tick={} {}",key,ticks,message.getString()));
                }
            }
        }
        if(ticks==790||ticks==900||ticks==1010) {
            int step=ticks;var playerId=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(playerId);
                var level=player.serverLevel();var e=level.getEntity(walkerId);var t=level.getEntity(targetId);
                if(e instanceof FallenWalkerEntity walker&&t instanceof net.minecraft.world.entity.LivingEntity target) {
                    if(step<1010) {
                        target.teleportTo(walker.getX(),80,walker.getZ()+(step==790?18:7));
                        target.setDeltaMovement(Vec3.ZERO);walker.setTarget(target);
                    } else {
                        walker.damageLeg(WalkerLifecycle.Leg.LEFT_FRONT,1000);
                        moveCamera(player,new Vec3(10,85,13),new Vec3(walker.getX(),83,walker.getZ()));
                    }
                    Destiny2Mod.LOGGER.info("[WalkerSmoke] combat step={} targetHP={} action={}",step,target.getHealth(),walker.getWalkerAction());
                }
            });
        }
        if(ticks==1180){
            Destiny2Mod.LOGGER.info("[WalkerSmoke] capture sequence complete combat={}",capturedCombat);
            Destiny2Mod.LOGGER.info("[WalkerSmoke] impact packets {}",impactCounts);
            if(!capturedCombat.containsAll(java.util.Set.of("projectile-CANNON","projectile-MACHINE_GUN","emp-pulse","emp-wave","impact-0","impact-1","combat-core")))
                Destiny2Mod.LOGGER.error("[WalkerSmoke] INCOMPLETE combat visual coverage");
            mc.stop();
        }
    }
    private static void moveCamera(net.minecraft.server.level.ServerPlayer player,Vec3 camera,Vec3 target) {
        Vec3 delta=target.subtract(camera);
        float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(delta.y,Math.hypot(delta.x,delta.z)));
        player.teleportTo(player.serverLevel(),camera.x,camera.y,camera.z,yaw,pitch);
    }
}
