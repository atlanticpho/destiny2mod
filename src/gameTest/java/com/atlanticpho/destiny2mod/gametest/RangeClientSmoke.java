package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.range.*;
import net.minecraft.client.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Disposable world only; supplies actual in-game screenshots, never a mockup. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class RangeClientSmoke {
    private static boolean started;
    private static volatile boolean ready;
    private static int ticks,startup;
    private static volatile Vec3 origin;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.rangeClientSmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>2400){Destiny2Mod.LOGGER.error("[RangeSmoke] STARTUP FAILED");mc.stop();}return;}
        if(!started){started=true;mc.setScreen(null);mc.options.renderDistance().set(12);mc.options.framerateLimit().set(60);mc.options.hideGui=true;mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
            var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);p.setGameMode(GameType.CREATIVE);p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);origin=p.position();
                if(RangeService.enter(p)!=1)throw new IllegalStateException("range entry failed");
            });return;}
        if(!ready){
            if(++startup>2400){Destiny2Mod.LOGGER.error("[RangeSmoke] range entity loading timeout");mc.stop();return;}
            if(startup%10==0)server(mc,p->{
                if(ready||!RangeService.inRange(p)||!RangeService.ready(p.serverLevel()))return;
                // Only this opt-in disposable preview world: remove geometry
                // from preceding preview revisions before rebuilding it.
                for(int x=-29;x<=29;x++)for(int z=-18;z<=82;z++)for(int y=62;y<=86;y++)p.serverLevel().setBlock(RangeArchitecture.ORIGIN.offset(x,y,z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),2);
                RangeArchitecture.build(p.serverLevel());var d=RangeData.get(p.serverLevel());d.reset();RangeService.clear(p.serverLevel());d.ai=false;d.attack=false;d.movement=false;d.immortal=true;d.selection="destiny2mod:fallen_dreg";
                int count=p.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.MOB_KILLS));p.awardStat(net.minecraft.stats.Stats.MOB_KILLS);if(p.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.MOB_KILLS))!=count)throw new IllegalStateException("range leaked player statistics");
                RangeService.spawn(p,5);var targets=RangeService.targets(p.serverLevel());if(targets.size()!=5)throw new IllegalStateException("range spawn/restore duplicated targets");targets.getFirst().hurt(p.damageSources().playerAttack(p),8);
                camera(p,local(.5,66,-2),local(.5,68,45));ready=true;Destiny2Mod.LOGGER.info("[RangeSmoke] entered and spawned registry targets; catalog={}",RangeService.catalog(p.serverLevel()).size());
            });return;
        }
        ticks++;
        if(ticks==100){
            if(mc.level.dimensionType().hasSkyLight()||Math.abs(mc.level.dimensionType().ambientLight()-.08f)>.001)throw new IllegalStateException("client dimension retained artificial ambient/skylight");
            var board=mc.level.getBlockEntity(RangeArchitecture.ORIGIN.offset(0,70,17));
            if(!(board instanceof RangeBoardEntity b)||b.damage()<=0)throw new IllegalStateException("client board did not receive real damage");
            var solo=mc.level.getBlockEntity(RangeArchitecture.ORIGIN.offset(10,65,15));
            if(!(solo instanceof RangeBoardEntity soloBoard)||soloBoard.damage()<=0)throw new IllegalStateException("solo counter must be the leftmost fence board");
            Destiny2Mod.LOGGER.info("[RangeSmoke] PASS client block board damage={}",((RangeBoardEntity)board).damage());capture(mc,"01-firing-platform.png");
        }
        if(ticks==120)server(mc,p->camera(p,local(-19,78,4),local(0,67,46)));
        if(ticks==220)capture(mc,"02-range-overview.png");
        if(ticks==240){server(mc,p->camera(p,local(-7,66,12),local(-8,66,15)));}
        if(ticks==280)capture(mc,"04-lever-and-floor.png");
        if(ticks==300)server(mc,p->camera(p,local(10,74,25),local(5.5,72.7,32)));
        if(ticks==340)capture(mc,"06-track-switch-and-joints.png");
        if(ticks==360)server(mc,p->camera(p,local(12,67,10),local(22,66,-1)));
        if(ticks==400)capture(mc,"05-source-cases.png");
        if(ticks==420){org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getWindow().getWindow(),10,10);server(mc,p->{if(RangeService.targets(p.serverLevel()).size()!=5)throw new IllegalStateException("late targets resurrected after clear");RangeService.send(p,true);});}
        if(ticks==460)capture(mc,"03-range-controls.png");
        if(ticks==600){mc.setScreen(null);server(mc,p->{RangeService.leave(p);if(RangeService.inRange(p)||p.position().distanceTo(origin)>.05)throw new IllegalStateException("return position mismatch");Destiny2Mod.LOGGER.info("[RangeSmoke] PASS source layout v3 / entry / registry spawn / damage / screen / return origin");});}
        if(ticks==620)server(mc,p->{
            var level=p.server.getLevel(RangeService.DIMENSION);var d=RangeData.get(level);String generation=d.displayGeneration;
            var marker=RangeArchitecture.ORIGIN.offset(23,64,80);level.setBlock(marker,RangeBlocks.CRATE.get().defaultBlockState(),3);
            RangeService.enter(p);
            if(!generation.equals(d.displayGeneration)||!level.getBlockState(marker).is(RangeBlocks.CRATE.get()))throw new IllegalStateException("reentry rebuilt edited range");
            RangeService.leave(p);if(p.position().distanceTo(origin)>.05)throw new IllegalStateException("second return position mismatch");
            Destiny2Mod.LOGGER.info("[RangeSmoke] PASS reentry preserves edits and layout generation / second return");
        });
        if(ticks==480){mc.setScreen(null);server(mc,p->camera(p,local(8,68,-4),local(0,67,-18)));}
        if(ticks==520)capture(mc,"07-closed-entry.png");
        if(ticks==540)server(mc,p->camera(p,local(-6,67,1),local(0,65,9)));
        if(ticks==580)capture(mc,"08-stair-handrails.png");
        if(ticks==680)mc.stop();
    }
    private static void server(Minecraft mc,java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> f){var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->f.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(id)));}
    private static Vec3 local(double x,double y,double z){return new Vec3(x+RangeArchitecture.ORIGIN.getX(),y,z);}
    private static void camera(net.minecraft.server.level.ServerPlayer p,Vec3 pos,Vec3 target){var d=target.subtract(pos);p.getAbilities().flying=true;p.onUpdateAbilities();p.teleportTo(p.serverLevel(),pos.x,pos.y,pos.z,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),(float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z))));}
    private static void capture(Minecraft mc,String file){Screenshot.grab(mc.gameDirectory,file,mc.getMainRenderTarget(),message->{});Destiny2Mod.LOGGER.info("[RangeSmoke] captured {}",file);}
}
