package com.atlanticpho.destiny2mod.client.effects;

import java.util.ArrayList;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileImpactEvent;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** One-shot meshes outlive the projectile; bounded, client-only and world-scoped. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class WalkerImpactEffects {
    private record Impact(Vec3 position,int kind,long born,long seed) {}
    private static final ArrayList<Impact> IMPACTS=new ArrayList<>();
    private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new ByteBufferBuilder(262144));
    private static ClientLevel level;
    private static long serial;

    private static void sync() {
        var current=Minecraft.getInstance().level;
        if(level!=current){level=current;IMPACTS.clear();}
    }
    @SubscribeEvent public static void impact(WalkerProjectileImpactEvent event) {
        sync();if(level==null)return;
        if(IMPACTS.size()>=64)IMPACTS.remove(0);
        IMPACTS.add(new Impact(event.position(),event.kind(),level.getGameTime(),++serial));
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        sync();if(level!=null)IMPACTS.removeIf(i->level.getGameTime()-i.born()>=(i.kind()==0?16:6));
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        sync();if(level==null||IMPACTS.isEmpty())return;
        var camera=event.getCamera().getPosition();var pose=event.getPoseStack();
        double now=level.getGameTime()+(double)event.getPartialTick().getGameTimeDeltaPartialTick(false);
        boolean drawn=false;
        for(var impact:IMPACTS) {
            if(impact.position().distanceToSqr(camera)>64*64)continue;
            double progress=(now-impact.born())/(impact.kind()==0?16.0:6.0);
            pose.pushPose();
            try {
                var offset=impact.position().subtract(camera);
                pose.translate(offset.x,offset.y,offset.z);
                WalkerEffects.impact(pose,BUFFERS,impact.kind(),progress,impact.seed());drawn=true;
            } finally {pose.popPose();}
        }
        if(drawn)BUFFERS.endBatch();
    }
    private WalkerImpactEffects(){}
}
