package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * 网格专用 RenderType：与 {@link RenderType#entityCutout} 参数完全一致，
 * 仅把顶点组装模式从 QUADS 换成 {@link VertexFormat.Mode#TRIANGLES}。
 *
 * <p>立方体每个面天然是四边形，走 entityCutout（QUADS）；多边形网格是三角形，
 * 若共用 QUADS 批次，顶点会按 4 个一组错位组装。两者用各自的批次即可互不干扰。
 */
public final class MeshRenderTypes {

    private static final Map<ResourceLocation, RenderType> CACHE = new HashMap<>();
    private static final Map<ResourceLocation, RenderType> TRANSLUCENT = new HashMap<>();
    private static final Map<ResourceLocation, RenderType> EMISSIVE = new HashMap<>();
    static void retire(ResourceLocation id){EMISSIVE.remove(id);}
    static void clear(){CACHE.clear();TRANSLUCENT.clear();EMISSIVE.clear();}
    public static boolean residentSupported(RenderType type,boolean emission){
        return ResidentEntityShader.available(emission)&&(emission?EMISSIVE:CACHE).containsValue(type);
    }
    public static RenderType emissiveTriangles(ResourceLocation texture) {
        return EMISSIVE.computeIfAbsent(texture,t->RenderType.create("destiny2mod_mesh_emission",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,256,false,false,
            RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(()->ResidentEntityShader.select(true))).setTextureState(new RenderStateShard.TextureStateShard(t,false,false)).setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL).setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false)));
    }

    /**
     * 发光通道：EYES 着色器 + **叠加混合**（叠加发光）。所有光影包与无光影下统一使用，**不做任何分支**。
     *
     * <p><b>光影下发黑的关键原因（2026-09-12 十七轮，已查原版着色器源码确认）</b>：
     * {@code assets/minecraft/shaders/core/rendertype_eyes.fsh} **没有 alpha 剔除**，
     * 只做 {@code color = texture(Sampler0, uv0) * vertexColor}。
     * 光影下叠加混合若被忽略（Photon 会关掉 {@code blend.gbuffers_entities} 等），片元会被直接写入缓冲，
     * 于是**贴图里"不透明黑"的区域就变成黑板**：
     * <ul>
     *   <li>{@code sunshot_fire_*} / {@code sunshot_cool_*} / {@code sunshot_muzzle} 的黑底是
     *       <b>alpha≈0</b> → 看起来是正常的（用户实测：开火/冷却期间没有黑块）；</li>
     *   <li>旧版 {@code sunshot_idle.png} 是**整图 rgb=0 且 alpha=255** 的"不透明黑"
     *       → 常态（idle）下就是一块黑板。</li>
     * </ul>
     * 所以正确的修法在**贴图**：把所有"纯黑底"的 alpha 归零（`*_idle.png` 等已处理），
     * 叠加模式下黑底贡献本来就是 0，因此对无光影与其它光影包的观感**零影响**。
     *
     * <p>已否决、不要再试的做法：alpha 裁剪（观感差、变硬变瘦）；粒子程序材质（光影中丢相机空间与深度）；
     * 信标光束等"换程序"（Photon 下只拿到普通 alpha 混合 → 半透明块）；
     * 光影包内容判定（关闭光影/切换光影时误命中，导致其它情形也变透明）。
     */
    public static RenderType emissive(ResourceLocation texture) {
        return emissiveTriangles(EmissionCoverageTextures.forHandEyes(texture));
    }

    /*
     * 【待修复】光影下枪身发光通道的两个问题（细节见 docs/PENDING_FIXES.md「枪身发光通道」）：
     *   1) 其它光影包：本通道写在实体渲染阶段，会被光影包的延迟光照/半透明分阶段合成覆盖 → 被枪身遮挡；
     *   2) Photon：它关掉了实体通道的 blend，而 rendertype_eyes.fsh 没有 alpha 剔除 → "不透明黑"被画成黑块。
     * 已验证的正确做法（屏障）是把这类半透明绘制搬到光照之后的半透明阶段：
     * RenderLevelStageEvent.AFTER_PARTICLES + 私有 MultiBufferSource.immediate + 手写顶点，
     * 但枪身发光贴着手部骨骼，暂时无法搬过去。**本通道目前仍照常绘制**（用户决定），仅记录待修复。
     */

    public static RenderType entityTranslucentTriangles(ResourceLocation texture) {
        return TRANSLUCENT.computeIfAbsent(texture, t -> RenderType.create("destiny2mod_mesh_translucent",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,256,true,false,
            RenderType.CompositeState.builder().setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER).setTextureState(new RenderStateShard.TextureStateShard(t,false,false)).setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL).setLightmapState(RenderStateShard.LIGHTMAP).setOverlayState(RenderStateShard.OVERLAY).createCompositeState(true)));
    }

    private MeshRenderTypes() {
    }

    public static RenderType entityCutoutTriangles(ResourceLocation texture) {
        return CACHE.computeIfAbsent(texture, t -> RenderType.create(
            "destiny2mod_mesh_triangles",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.TRIANGLES,
            256,
            true,
            false,
            RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(()->ResidentEntityShader.select(false)))
                .setTextureState(new RenderStateShard.TextureStateShard(t, false, false))
                .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .createCompositeState(true)));
    }
}
