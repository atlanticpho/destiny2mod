package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/**
 * “脉冲手雷”（Destiny 2 电弧脉冲）三种自绘 core shader 的注册与持有。
 *
 * <p>完全照 {@link RiftShaders} 踩通的约定来，避免重复踩坑：
 * <ul>
 *   <li>1.21.1 的 {@code ShaderInstance} 按传入 id 的 namespace 找 json，但 vsh/fsh 程序<b>固定从
 *       minecraft namespace</b> 读取（{@code withDefaultNamespace}）。所以 id 必须用
 *       {@code ResourceLocation.withDefaultNamespace(...)}，三个文件全部放在
 *       {@code assets/minecraft/shaders/core/} 下。</li>
 *   <li>1.21.1 的 {@code ShaderInstance} <b>不解析</b> json 的 {@code attributes} 字段；顶点属性位置来自
 *       vsh 里 {@code in} 声明的顺序（= VertexFormat 元素顺序 = json attributes 顺序）。三者必须一致：
 *       <ul>
 *         <li>core  : Position, Color  → {@code in vec3 Position; in vec4 Color;}</li>
 *         <li>ground: Position, Color  → {@code in vec3 Position; in vec4 Color;}</li>
 *         <li>screen: Position, UV0    → {@code in vec3 Position; in vec2 UV0;}</li>
 *       </ul>
 *   </li>
 *   <li>{@code BufferBuilder} 校验每个顶点的元素是否填满，漏写 Color / UV0 会抛
 *       {@code Missing elements in vertex}。</li>
 * </ul>
 *
 * <p>几何/半径约定（见 {@code PulseVfx}）：顶点永远是<b>单位圆 / 单位球</b>，真实半径只由
 * {@code RenderSystem.getModelViewStack()} 上的缩放承载。vsh 里<b>没有</b> Radius 之类的放大 uniform，
 * 想靠 uniform 放大几何是徒劳的（裂痕踩过这个坑）。
 */
public final class PulseShaders {

    public static final ResourceLocation CORE_ID = ResourceLocation.withDefaultNamespace("d2_pulse_core");
    public static final ResourceLocation GROUND_ID = ResourceLocation.withDefaultNamespace("d2_pulse_ground");
    public static final ResourceLocation BOLT_ID = ResourceLocation.withDefaultNamespace("d2_pulse_bolt");
    public static final ResourceLocation SCREEN_ID = ResourceLocation.withDefaultNamespace("d2_pulse_screen");

    /** Position(3f) + Color(4ub) + UV0(2f) —— 对应 {@code d2_pulse_core.vsh}；UV0 给 D2 原版贴图采样。 */
    public static final VertexFormat CORE_FORMAT = VertexFormat.builder()
        .add("Position", VertexFormatElement.POSITION)
        .add("Color", VertexFormatElement.COLOR)
        .add("UV0", VertexFormatElement.UV0)
        .build();

    /** Position(3f) + Color(4ub) + UV0(2f) —— 对应 {@code d2_pulse_ground.vsh}，与 core 同布局但分开持有便于各自演进。 */
    public static final VertexFormat GROUND_FORMAT = VertexFormat.builder()
        .add("Position", VertexFormatElement.POSITION)
        .add("Color", VertexFormatElement.COLOR)
        .add("UV0", VertexFormatElement.UV0)
        .build();

    /** Position(3f) + UV0(2f) —— 对应 {@code d2_pulse_screen.vsh}（整屏四边形无顶点色）。 */
    public static final VertexFormat SCREEN_FORMAT = VertexFormat.builder()
        .add("Position", VertexFormatElement.POSITION)
        .add("UV0", VertexFormatElement.UV0)
        .build();

    @Nullable
    private static volatile ShaderInstance coreShader;
    @Nullable
    private static volatile ShaderInstance groundShader;
    @Nullable
    private static volatile ShaderInstance boltShader;
    @Nullable
    private static volatile ShaderInstance screenShader;

    private PulseShaders() {
    }

    /**
     * 在 {@code RegisterShadersEvent} 里登记四件套（唯一入口）。构造 {@code ShaderInstance} 会立即编译，
     * 编译/链接失败会抛 {@link IOException}，由调用方（{@code Destiny2Mod}）捕获并让 getter 保持 null
     * → {@link #available()} 为 false → 脉冲自动回退旧的 {@code SnowstormEffects} 粒子路径。
     */
    public static void register(RegisterShadersEvent event) throws IOException {
        coreShader = groundShader = boltShader = screenShader = null;
        if (!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed()) return;
        Destiny2Mod.LOGGER.info("[D2-pulse] RegisterShadersEvent：登记脉冲手雷 4 个 core shader");
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), CORE_ID, CORE_FORMAT),
            shader -> {
                coreShader = shader;
                Destiny2Mod.LOGGER.info("[D2-pulse] d2_pulse_core 编译成功（球形爆闪核心）");
            });
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), GROUND_ID, GROUND_FORMAT),
            shader -> {
                groundShader = shader;
                Destiny2Mod.LOGGER.info("[D2-pulse] d2_pulse_ground 编译成功（地面扩散环 + 放射电弧）");
            });
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), BOLT_ID, CORE_FORMAT),
            shader -> {
                boltShader = shader;
                Destiny2Mod.LOGGER.info("[D2-pulse] d2_pulse_bolt 编译成功（核心向外打出的蓝色电弧）");
            });
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), SCREEN_ID, SCREEN_FORMAT),
            shader -> {
                screenShader = shader;
                Destiny2Mod.LOGGER.info("[D2-pulse] d2_pulse_screen 编译成功（全屏闪光）");
            });
    }

    /** 球形爆闪核心 shader；未注册成功时为 null。 */
    @Nullable
    public static ShaderInstance core() {
        return coreShader;
    }

    /** 地面扩散环 / 放射电弧 shader；未注册成功时为 null。 */
    @Nullable
    public static ShaderInstance ground() {
        return groundShader;
    }

    /** 放射电弧 shader；未注册成功时为 null。 */
    @Nullable
    public static ShaderInstance bolt() {
        return boltShader;
    }

    /** 全屏闪光 shader；未注册成功时为 null。 */
    @Nullable
    public static ShaderInstance screen() {
        return screenShader;
    }

    /**
     * 光影（Iris）启用时是否仍强制使用自绘 core shader。
     * 默认 {@code false}：与裂痕同一策略 —— 光影下 Iris 接管世界渲染，自绘 core shader 表现不可靠，
     * 所以光影下自动回退旧的粒子路径，无光影才走新 shader。想再试光影下绘制把它改成 true 即可。
     */
    public static volatile boolean ALLOW_UNDER_IRIS = false;

    /**
     * 四件套是否都注册成功且当前环境可用。<b>这是“是否使用自绘 shader”的唯一判定入口</b>：
     * 调用方（{@code PulseVfx}）不得再自己调用 {@code MeshShaders.isIrisShaderPackInUse()} 做二次判定，
     * 否则 {@link #ALLOW_UNDER_IRIS} 这个开关会被架空。
     */
    public static boolean available() {
        return coreShader != null && groundShader != null && boltShader != null && screenShader != null
            && (ALLOW_UNDER_IRIS || !MeshShaders.isIrisShaderPackInUse());
    }

    /** 诊断用：一份可读的注册状态。 */
    public static String status() {
        return "core=" + (coreShader != null)
            + ", ground=" + (groundShader != null)
            + ", bolt=" + (boltShader != null)
            + ", screen=" + (screenShader != null)
            + ", iris=" + MeshShaders.isIrisShaderPackInUse();
    }
}
