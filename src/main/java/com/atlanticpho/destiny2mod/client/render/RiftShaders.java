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
 * “治愈裂痕”（Destiny 2 术士 Healing Rift）三种自绘 core shader 的注册与持有。
 *
 * <p>资源位于 {@code assets/minecraft/shaders/core/d2_healing_rift_{ground,vortex,screen}.{json,vsh,fsh}}。
 * 与 {@link MeshShaders} 同一约定：1.21.1 的 {@code ShaderInstance} 按 id 的 namespace 找 json，
 * 但 vsh/fsh 程序固定从 minecraft namespace 读取，所以 id 必须用 {@code ResourceLocation.withDefaultNamespace}，
 * 且文件全部放在 {@code assets/minecraft/shaders/core/} 下。
 *
 * <h2>VertexFormat 与 attribute 的对应关系（关键）</h2>
 * 1.21.1 的 {@code ShaderInstance} 构造<b>并不解析</b> json 里的 {@code attributes} 字段；
 * 顶点属性位置来自 vsh 里 {@code in} 声明顺序（= VertexFormat 元素顺序），
 * 而 {@code VertexBuffer.setVertexAttributes} 用元素在 VertexFormat 中的序号当 GL 属性索引。
 * 因此<b>每个 VertexFormat 的元素顺序必须与 vsh 的声明顺序、json 的 attributes 顺序三者一致</b>：
 * <ul>
 *   <li>ground: Position, Color</li>
 *   <li>vortex: Position, UV0, Color</li>
 *   <li>screen: Position, UV0</li>
 * </ul>
 * 另外 {@code BufferBuilder} 会校验每个顶点的元素是否填满（未填会抛
 * {@code Missing elements in vertex}），所以绘制时必须把格式里的 Color / UV0 都写全。
 *
 * <p>光影（Iris）下的策略集中在 {@link #ALLOW_UNDER_IRIS}：{@link #available()} 是
 * “是否使用自绘 shader”的<b>唯一</b>判定入口，调用方（{@link HealingRiftRenderer}）不得再
 * 自己调用 {@code MeshShaders.isIrisShaderPackInUse()} 之类做二次判定，否则开关会被架空。
 * 默认 {@code ALLOW_UNDER_IRIS = true}（本机日志确认三件套在光影下也能编译成功），
 * 若在光影下画面异常，把它改回 false 即可整体回到“光影下用旧粒子”。
 */
public final class RiftShaders {

    public static final ResourceLocation GROUND_ID = ResourceLocation.withDefaultNamespace("d2_healing_rift_ground");
    public static final ResourceLocation VORTEX_ID = ResourceLocation.withDefaultNamespace("d2_healing_rift_vortex");
    public static final ResourceLocation SCREEN_ID = ResourceLocation.withDefaultNamespace("d2_healing_rift_screen");

    /** Position(3f) + Color(4ub) —— 与 d2_healing_rift_ground.vsh 的 {@code in vec3 Position; in vec4 Color;} 对应。 */
    public static final VertexFormat GROUND_FORMAT = VertexFormat.builder()
        .add("Position", VertexFormatElement.POSITION)
        .add("Color", VertexFormatElement.COLOR)
        .build();

    /** Position(3f) + UV0(2f) + Color(4ub) —— 与 vortex.vsh 的 {@code Position / UV0 / Color} 对应。 */
    public static final VertexFormat VORTEX_FORMAT = VertexFormat.builder()
        .add("Position", VertexFormatElement.POSITION)
        .add("UV0", VertexFormatElement.UV0)
        .add("Color", VertexFormatElement.COLOR)
        .build();

    /** Position(3f) + UV0(2f) —— 与 screen.vsh 的 {@code in vec3 Position; in vec2 UV0;} 对应（无顶点色）。 */
    public static final VertexFormat SCREEN_FORMAT = VertexFormat.builder()
        .add("Position", VertexFormatElement.POSITION)
        .add("UV0", VertexFormatElement.UV0)
        .build();

    @Nullable
    private static volatile ShaderInstance groundShader;
    @Nullable
    private static volatile ShaderInstance vortexShader;
    @Nullable
    private static volatile ShaderInstance screenShader;

    private RiftShaders() {
    }

    /**
     * 在 {@code RegisterShadersEvent} 里登记三件套。构造 {@code ShaderInstance} 时会立即编译，
     * 编译/链接失败会抛 IOException，由调用方捕获并保持 getter 为 null（→ 回退粒子）。
     * 注意：本方法必须由 {@code RegisterShadersEvent} 唯一一处入口调用，不要重复注册。
     */
    public static void register(RegisterShadersEvent event) throws IOException {
        groundShader = vortexShader = screenShader = null;
        if (!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed()) return;
        Destiny2Mod.LOGGER.info("[D2-rift] RegisterShadersEvent：登记治愈裂痕 3 个 core shader");
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), GROUND_ID, GROUND_FORMAT),
            shader -> {
                groundShader = shader;
                Destiny2Mod.LOGGER.info("[D2-rift] d2_healing_rift_ground 编译成功（地面雾/光环）");
            });
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), VORTEX_ID, VORTEX_FORMAT),
            shader -> {
                vortexShader = shader;
                Destiny2Mod.LOGGER.info("[D2-rift] d2_healing_rift_vortex 编译成功（竖直涡流）");
            });
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), SCREEN_ID, SCREEN_FORMAT),
            shader -> {
                screenShader = shader;
                Destiny2Mod.LOGGER.info("[D2-rift] d2_healing_rift_screen 编译成功（屏幕雾）");
            });
    }

    /** 地面圆盘 shader；未注册成功时为 null。 */
    @Nullable
    public static ShaderInstance ground() {
        return groundShader;
    }

    /** 竖直涡流 shader；未注册成功时为 null。 */
    @Nullable
    public static ShaderInstance vortex() {
        return vortexShader;
    }

    /** 全屏雾 shader；未注册成功时为 null。 */
    @Nullable
    public static ShaderInstance screen() {
        return screenShader;
    }

    /**
     * 光影（Iris）启用时是否仍强制使用自绘 core shader。
     * 默认 false：实测（Photon v1.3a）光影下 Iris 会接管世界渲染，世界两层（地面雾/涡流）
     * 要么看不见、要么只剩隐约轮廓，只留屏幕雾会显得割裂 —— 所以光影下整体回退旧粒子，
     * 无光影时才走自绘 shader。想再试光影下绘制把它改成 true 即可（只此一处开关）。
     */
    public static volatile boolean ALLOW_UNDER_IRIS = false;

    /**
     * 三件套是否都注册成功且当前环境可用。这是"是否使用自绘 shader"的<b>唯一</b>判定入口：
     * {@code ALLOW_UNDER_IRIS = true} 时完全不受光影影响（只有 shader 编译失败才为 false）；
     * 为 false 时光影启用即返回 false，调用方回退旧粒子。
     */
    public static boolean available() {
        return groundShader != null && vortexShader != null && screenShader != null
            && (ALLOW_UNDER_IRIS || !MeshShaders.isIrisShaderPackInUse());
    }

    /** 诊断用：一份可读的注册状态。 */
    public static String status() {
        return "ground=" + (groundShader != null)
            + ", vortex=" + (vortexShader != null)
            + ", screen=" + (screenShader != null)
            + ", iris=" + MeshShaders.isIrisShaderPackInUse();
    }
}
