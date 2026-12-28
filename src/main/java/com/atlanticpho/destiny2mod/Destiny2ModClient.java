package com.atlanticpho.destiny2mod;

import com.atlanticpho.destiny2mod.api.event.common.GunFireEvent;
import com.atlanticpho.destiny2mod.client.InfusionScreen;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.api.client.event.RenderItemInHandBobEvent.BobView;
import com.atlanticpho.destiny2mod.client.render.DestinyBulletRenderer;
import com.atlanticpho.destiny2mod.client.tooltip.ClientGunTooltip;
import com.atlanticpho.destiny2mod.config.ClientConfig;
import com.atlanticpho.destiny2mod.inventory.tooltip.GunTooltip;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.joml.Vector3f;

@Mod(value = Destiny2Mod.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public class Destiny2ModClient {
    public Destiny2ModClient(ModContainer container) {
        // 与 TACZ 一致：客户端按键与独立渲染配置注册为 ModConfig.Type.CLIENT。
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.init());
        net.neoforged.neoforge.common.ModConfigSpec.Builder renderBuilder = new net.neoforged.neoforge.common.ModConfigSpec.Builder();
        com.atlanticpho.destiny2mod.config.client.RenderConfig.init(renderBuilder);
        container.registerConfig(ModConfig.Type.CLIENT, renderBuilder.build(), "destiny2mod-render.toml");
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistry.INFUSION_MENU.get(), InfusionScreen::new);
        event.register(com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchRegistry.MENU.get(), com.atlanticpho.destiny2mod.client.gui.CreativeWeaponBenchScreen::new);
    }

    @SubscribeEvent
    static void onRegisterTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(GunTooltip.class, ClientGunTooltip::new);
        event.register(com.atlanticpho.destiny2mod.inventory.tooltip.ArmorTooltip.class,com.atlanticpho.destiny2mod.client.tooltip.ClientArmorTooltip::new);
    }

    /** 第一人称手持渲染（TACZ FirstPersonRenderGunEvent）。 */
    @SubscribeEvent
    static void onRenderHand(RenderHandEvent event) {
        FirstPersonRenderGunEvent.onRenderHand(event);
    }

    /** 相机骨骼动画消费（TACZ CameraSetupEvent）：换弹/拔枪的视角微动。 */
    @SubscribeEvent
    static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        com.atlanticpho.destiny2mod.client.event.CameraSetupEvent.onComputeCameraAngles(event);
    }

    @SubscribeEvent
    static void onCancelItemInHandViewBobbing(BobView event) {
        FirstPersonRenderGunEvent.cancelItemInHandViewBobbing(event);
    }

    @SubscribeEvent
    static void onGunFire(GunFireEvent event) {
        FirstPersonRenderGunEvent.onGunFire(event);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(()->{
            for(var item:ModRegistry.TECHSEC_ARMOR.values())net.minecraft.client.renderer.item.ItemProperties.register(item.get(),
                net.minecraft.resources.ResourceLocation.parse("destiny2mod:armor_icon"),(stack,level,entity,seed)->{
                    var data=stack.get(com.atlanticpho.destiny2mod.component.ModDataComponents.ARMOR_DATA.get());
                    if(data==null)return 0;
                    if(data.guardianClass()==com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN
                        &&stack.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.ARMOR_APPEARANCE.get(),"techsec").equals("brave_titan"))return 3;
                    return data.guardianClass().ordinal();
                });
        });
        EntityRenderers.register(ModRegistry.VOID_BREACH.get(),com.atlanticpho.destiny2mod.client.render.OrbRenderer::new);
        EntityRenderers.register(ModRegistry.ORB_OF_POWER.get(),com.atlanticpho.destiny2mod.client.render.OrbRenderer::new);
        EntityRenderers.register(ModRegistry.DESTINY_BULLET.get(), DestinyBulletRenderer::new);
        EntityRenderers.register(ModRegistry.MOUNTAINTOP_GRENADE.get(),com.atlanticpho.destiny2mod.client.render.MountaintopGrenadeRenderer::new);
        EntityRenderers.register(ModRegistry.STASIS_CRYSTAL.get(),com.atlanticpho.destiny2mod.client.render.StasisCrystalRenderer::new);
        // No substitute model. Only the server-side ally is available in this asset set.
        EntityRenderers.register(ModRegistry.MINI_SCREEB.get(),com.atlanticpho.destiny2mod.client.render.MiniScreebRenderer::new);
        EntityRenderers.register(ModRegistry.DIVINITY_CAGE.get(),com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer::new);
        EntityRenderers.register(ModRegistry.BARRICADE.get(),com.atlanticpho.destiny2mod.client.render.BarricadeRenderer::new);
        EntityRenderers.register(ModRegistry.PULSE_GRENADE.get(),com.atlanticpho.destiny2mod.client.render.PulseGrenadeRenderer::new);
        EntityRenderers.register(ModRegistry.GUARDIAN_SKILL_PROJECTILE.get(),com.atlanticpho.destiny2mod.client.render.GuardianSkillProjectileRenderer::new);
        EntityRenderers.register(ModRegistry.HAMMER_OF_SOL_FRAGMENT.get(),com.atlanticpho.destiny2mod.client.render.NativeHammerOfSolFragmentRenderer::new);
        for(var slot:new com.atlanticpho.destiny2mod.armor.ArmorSlot[]{com.atlanticpho.destiny2mod.armor.ArmorSlot.GAUNTLET,com.atlanticpho.destiny2mod.armor.ArmorSlot.CLASS_ITEM})
            top.theillusivec4.curios.api.client.CuriosRendererRegistry.register(ModRegistry.TECHSEC_ARMOR.get(slot).get(),com.atlanticpho.destiny2mod.client.render.ArmorCurioRenderer::new);
        for(var item:ModRegistry.GUARDIAN_ARMOR.values())if(item.get() instanceof com.atlanticpho.destiny2mod.armor.D2CurioItem)
            top.theillusivec4.curios.api.client.CuriosRendererRegistry.register(item.get(),com.atlanticpho.destiny2mod.client.render.ArmorCurioRenderer::new);
        // 修复 MC 1.21：RenderSystem.shaderLightDirections 静态数组未初始化（[null,null]），
        // 导致 minecraft_mix_light 收到空方向、所有面亮度恒定（模型平面无立体阴影）。
        // 必须在渲染线程（渲染时）填充，onClientSetup 阶段 GL 渲染线程未就绪。
        // 实际调用放在 GunItemRenderer.renderGun 每次渲染前。
        Destiny2Mod.LOGGER.info("Destiny 2 Mod client setup complete");
        Destiny2Mod.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    /**
     * 修复 MC 1.21.1 bug: entity shader (rendertype_entity_cutout) 的 Light0/Light1 uniform
     * 不会被自动设置（shader json 默认 [0,0,0]），导致 minecraft_mix_light 算出 lightAccum=0.4
     * （ambient），游戏中手持/第三人称模型被压暗到 40% 亮度。
     * 在 entity 渲染前的阶段调用 setupLevelDiffuseLighting 填充有效方向。
     */
    @SubscribeEvent
    static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
            RenderSystem.setupLevelDiffuseLighting(new Vector3f(0.2F, 1.0F, -0.7F), new Vector3f(-0.2F, 1.0F, 0.7F));
        }
    }

    /** 注册 R 键换弹绑定。 */
    @SubscribeEvent
    static void onRegisterKeyMappings(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.register(com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryVendorClient.JOURNAL);
        event.register(com.atlanticpho.destiny2mod.client.GuardianSkillClient.KEY);
        event.register(com.atlanticpho.destiny2mod.client.input.ShootInputHandler.RELOAD_KEY);
        event.register(com.atlanticpho.destiny2mod.client.input.RefitKey.REFIT_KEY);
        event.register(com.atlanticpho.destiny2mod.client.input.ArmorInput.KEY);
        com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.bindings().forEach(event::register);
        event.register(com.atlanticpho.destiny2mod.client.AbilityClient.KEY);
        event.register(com.atlanticpho.destiny2mod.client.AbilityClient.GRENADE);
        event.register(com.atlanticpho.destiny2mod.client.AbilityClient.FINISHER);
        event.register(com.atlanticpho.destiny2mod.client.AbilityClient.MELEE);
        event.register(com.atlanticpho.destiny2mod.client.SuperClient.SUPER);
    }
}
