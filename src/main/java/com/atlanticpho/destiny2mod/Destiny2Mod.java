package com.atlanticpho.destiny2mod;

import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData;
import com.atlanticpho.destiny2mod.entity.sync.core.DataHolderCapabilityProvider;
import com.atlanticpho.destiny2mod.event.CommonEvent;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(Destiny2Mod.MODID)
public class Destiny2Mod {
    public static final String MODID = "destiny2mod";
    public static final Logger LOGGER = LogUtils.getLogger();

    /**
     * W-mesh 诊断模式（/d2 mesh debug 循环切换）：
     * <ul>
     *   <li>0 = 关闭（正常渲染）</li>
     *   <li>1 = UV 当颜色（R=u, G=v）：平滑红绿渐变 = UV 连续正确；突变色块 = UV 破碎</li>
     *   <li>2 = 局部坐标当颜色（按部件包围盒归一化）：平滑渐变 = 顶点位置正确；突变色块 = 顶点错位</li>
     * </ul>
     */
    public static volatile int DEBUG_MESH_MODE = 0;

    /**
     * W-mesh：渲染时是否翻转 UV 的 V 分量。Blockbench 烘焙的 UV 默认 V 从上往下，
     * 而 MC 的 setUv 期望从下往上，故默认 true。由 /d2 mesh vflip 实时切换以便对比。
     */
    public static volatile boolean INVERT_MESH_V = true;

    /**
     * W-mesh VBO 渲染上下文：当前模型正在使用的 RenderType。
     * 网格用 VBO 绘制时借它 setupRenderState() 来绑定 shader/贴图/光照，
     * 由 {@code BedrockModel.render()} 在进入时设置、退出时清空。渲染为单线程，故无需同步。
     */
    @javax.annotation.Nullable
    public static volatile net.minecraft.client.renderer.RenderType MESH_RENDER_TYPE = null;

    /**
     * 网格 PBR 附加贴图（法线 / 粗糙度），由渲染入口按主贴图路径推导后设置。
     * 两者都非 null 且 PBR 着色器注册成功时才启用 PBR，否则回退纯主贴图。
     */
    @javax.annotation.Nullable
    public static volatile net.minecraft.resources.ResourceLocation MESH_NORMAL_TEXTURE = null;
    @javax.annotation.Nullable
    public static volatile net.minecraft.resources.ResourceLocation MESH_ROUGH_TEXTURE = null;
    @javax.annotation.Nullable
    public static volatile net.minecraft.resources.ResourceLocation MESH_METAL_TEXTURE = null;

    /**
     * W-mesh 是否启用自绘 PBR 着色器。
     * 默认关闭：与 TACZ 行为对齐——金属质感由 Iris 光影包读取贴图目录下的
     * sweetbussiness_n.png（法线）与 sweetbussiness_s.png（labPBR specular，
     * R=平滑度、G=金属标志230/F0、A=无发光）自动实现，关光影时为原版观感。
     * 自绘着色器保留用于无光影环境下的可选增强，由 /d2 mesh pbr 切换；
     * Iris 光影启用时会强制回退（Iris 重写 core shader 导致绘制异常）。
     */
    public static volatile boolean USE_MESH_PBR = false;

    /**
     * W-mesh 是否走 VBO 绘制路径（顶点数据驻留显存，每帧只传骨骼矩阵）。
     * 实现要点参考 TacZMeshLoader：QUADS 模式上传（三角形 padding 成退化四边形）、
     * pose.pose() 直接作为 modelView（渲染实体时它已含视图变换，不可再乘视图矩阵）、
     * 上传前后 bind/unbind、按 packedLight 做 LRU 缓存。
     * 由 /d2 mesh vbo 切换；若显卡驱动仍报 GL 错误可关掉回退到顶点消费者路径。
     */
    public static volatile boolean USE_MESH_VBO = true;

    public Destiny2Mod(IEventBus modEventBus, ModContainer modContainer) {
        ModRegistry.register(modEventBus);
        com.atlanticpho.destiny2mod.building.BuildParts.register(modEventBus);
        com.atlanticpho.destiny2mod.world.quarry.QuarryStructure.register(modEventBus);
        com.atlanticpho.destiny2mod.world.vex.VexMasonry.register(modEventBus);
        com.atlanticpho.destiny2mod.world.vex.VexDevices.register(modEventBus);
        com.atlanticpho.destiny2mod.world.plasma.VexPlasma.register(modEventBus);
        com.atlanticpho.destiny2mod.ability.GuardianSkillDefinitions.register(modEventBus);
        com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.register(modEventBus);
        com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorService.initialize();
        com.atlanticpho.destiny2mod.ghost.GhostEntities.register(modEventBus);
        com.atlanticpho.destiny2mod.mobility.MobilityEntities.register(modEventBus);
        com.atlanticpho.destiny2mod.loot.LootDrops.register(modEventBus);
        com.atlanticpho.destiny2mod.enemy.EnemyEntities.register(modEventBus);
        com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcRegistry.register(modEventBus);
        ModDataComponents.register(modEventBus);
        com.atlanticpho.destiny2mod.ability.VoidStatusEffects.register(modEventBus);
        com.atlanticpho.destiny2mod.combat.StasisStatusEffects.register(modEventBus);
        // W4.2：武器 Trait 运行时状态 Attachment（狂暴/杀戮弹夹/不法之徒/以一敌百）
        com.atlanticpho.destiny2mod.perk.PlayerPerkState.ATTACHMENT_TYPES.register(modEventBus);
        // Gameplay configs must exist on dedicated servers and synchronize to joining clients.
        var syncBuilder = new net.neoforged.neoforge.common.ModConfigSpec.Builder();
        com.atlanticpho.destiny2mod.config.sync.SyncConfig.init(syncBuilder);
        var syncSpec = syncBuilder.build();
        com.atlanticpho.destiny2mod.config.sync.RarityDamageConfig.bindSpec(syncSpec);
        modContainer.registerConfig(ModConfig.Type.SERVER, syncSpec, "destiny2mod-sync.toml");
        var gunBuilder = new net.neoforged.neoforge.common.ModConfigSpec.Builder();
        com.atlanticpho.destiny2mod.config.common.GunConfig.init(gunBuilder);
        modContainer.registerConfig(ModConfig.Type.SERVER, gunBuilder.build(), "destiny2mod-gun.toml");

        // RarityCore 联动：物品注册完成后把枪械注册进 RarityCore 稀有度系统（未安装则跳过）
        modEventBus.addListener(com.atlanticpho.destiny2mod.compat.RarityCoreCompat::onCommonSetup);
        // TACZ 创造模式填充：遍历枪械 index 用 GunItemBuilder 填充
        modEventBus.addListener(ModRegistry::onBuildCreativeTab);
        // TACZ 实体数据同步：注册 SyncedDataKey（ReloadState/瞄准进度/冷却等）
        ModSyncedEntityData.init();
        // TACZ 实体同步 Capability（DataHolder）
        modEventBus.addListener((RegisterCapabilitiesEvent event) -> DataHolderCapabilityProvider.registerCapability(event));
        // TACZ 网络：PayloadRegistrar 注册消息
        modEventBus.addListener(NetworkHandler::register);
        // TACZ 实体同步数据发送（服务端 tick）
        NeoForge.EVENT_BUS.addListener(CommonEvent::onServerTick);
        NeoForge.EVENT_BUS.addListener(CommonEvent::onServerStopped);
        NeoForge.EVENT_BUS.addListener(CommonEvent::onServerAboutToStart);
        // TACZ gunpack 数据同步（玩家加入 / 数据包重载后下发到客户端）
        NeoForge.EVENT_BUS.addListener(CommonEvent::onDatapackSync);
        // TACZ 渲染/资源系统接入：
        // 1) 服务端/公共侧：枪械属性修改器（RpmModifier 等）
        CommonEvent.init();
        // 2) 资源重载（服务端+客户端）：CommonAssetsManager / ClientAssetsManager / ClientIndexManager
        NeoForge.EVENT_BUS.addListener(CommonEvent::onAddReloadListener);
        // 3) 客户端：模型类型 / 第三人称动画 / 客户端资源加载
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientEvent.init();
            modEventBus.addListener(com.atlanticpho.destiny2mod.world.vex.client.VexDeviceRenderers::register);
            com.atlanticpho.destiny2mod.world.plasma.client.PlasmaClient.register(modEventBus);
            modEventBus.addListener(ClientEvent::onResourceReload);
            // W-mesh PBR 着色器（法线 + 粗糙度）；注册失败时网格自动回退到原版着色器
            modEventBus.addListener((net.neoforged.neoforge.client.event.RegisterShadersEvent event) -> {
                try {
                    com.atlanticpho.destiny2mod.client.render.MeshShaders.register(event);
                } catch (Exception e) {
                    LOGGER.error("[W-mesh] PBR 着色器注册失败，网格将回退到原版 entityCutout 着色器", e);
                }
            });
            // 4) PlayerAnimator 兼容层（安装了 playeranimator mod 时启用第三身动画）
            PlayerAnimatorCompat.init();
        }
        LOGGER.info("Destiny 2 Mod initialized");
    }
}
