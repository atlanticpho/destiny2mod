package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class ArmorArtClient {
    private static final Model EMPTY=new Model(RenderType::entityCutoutNoCull) {
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer buffer,int light,int overlay,int color) {}
    };
    @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers event) {
        ArmorFirstPersonRenderer.prepareLegs();
        NativeGuardianFirstPersonRenderer.prepareSkin();
        for(var skin:event.getSkins()){
            PlayerRenderer renderer=event.getSkin(skin);
            if(renderer!=null){
                com.atlanticpho.destiny2mod.client.mobility.EmoteSkinParts.prepare(renderer.getModel());
                renderer.addLayer(new ArmorPlayerLayer(renderer));
            }
        }
    }
    @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(ArmorArtAssets.INSTANCE);
    }
    @SubscribeEvent public static void extensions(RegisterClientExtensionsEvent event) {
        for(var item:com.atlanticpho.destiny2mod.armor.ArmorCatalog.items().filter(x->x instanceof com.atlanticpho.destiny2mod.armor.D2PlateItem).toList())
            event.registerItem(new IClientItemExtensions() {
                @Override public Model getGenericArmorModel(LivingEntity entity,ItemStack stack,EquipmentSlot equipmentSlot,HumanoidModel<?> original) {
                    return ArmorPlayerLayer.art(entity,stack)!=null?EMPTY:original;
                }
            },item);
    }
}
