package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid=Destiny2Mod.MODID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class EnemyClientEvents {
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EnemyEntities.PATROL_STATION.get(),com.atlanticpho.destiny2mod.client.patrol.PatrolStationRenderer::new);
        event.registerEntityRenderer(EnemyEntities.AMMO_PICKUP.get(),com.atlanticpho.destiny2mod.client.render.AmmoPickupRenderer::new);
        com.atlanticpho.destiny2mod.enemy.cabal.CabalRegistry.ALL.values().forEach(type -> event.registerEntityRenderer(type.get(),CompanyRenderer::new));
        event.registerEntityRenderer(EnemyEntities.FALLEN_WALKER.get(),CompanyRenderer::new);
        event.registerEntityRenderer(EnemyEntities.FALLEN_SKIFF.get(),CompanyRenderer::new);
        event.registerEntityRenderer(com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.SCORN.get(),CompanyRenderer::new);
        com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.UNITS.values().forEach(type->
                event.registerEntityRenderer(type.get(),CompanyRenderer::new));
        event.registerEntityRenderer(EnemyEntities.CAPTAIN_PROJECTILE.get(),net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(EnemyEntities.WALKER_PROJECTILE.get(),WalkerProjectileRenderer::new);
        com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.SPECIES.forEach((species,type)->{
            event.registerEntityRenderer(type.get(),context->new CaptainMeshRenderer(context,species));
        });
        com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.SHANKS.forEach((kind,type)->
                event.registerEntityRenderer(type.get(),context->new ShankRenderer(context,kind)));
        event.registerEntityRenderer(com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.PORTAL.get(),FallenPortalRenderer::new);
    }
    @SubscribeEvent public static void reload(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event) {
        CaptainMeshRenderer.reload(event);
    }
    @SubscribeEvent public static void shaders(net.neoforged.neoforge.client.event.RegisterShadersEvent event) throws java.io.IOException {
        CaptainMeshRenderer.shaders(event);
    }
    private EnemyClientEvents() {}
}
