package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
public final class MeshDebugCommands {
    public static int togglePbr(CommandSourceStack src) {
        boolean on = !Destiny2Mod.USE_MESH_PBR;
        Destiny2Mod.USE_MESH_PBR = on;
        net.minecraft.client.renderer.ShaderInstance sh =
            com.atlanticpho.destiny2mod.client.render.MeshShaders.getMeshShader();
        final boolean fOn = on;
        final net.minecraft.client.renderer.ShaderInstance fSh = sh;
        final boolean iris = com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse();
        src.sendSuccess(() -> Component.literal("[Destiny2Mod] 网格 PBR: "
            + (fOn ? "开" : "关")
            + " | 着色器: " + (fSh != null ? "已加载" : "未加载(null)")
            + " | Iris光影: " + (iris ? "启用中(自动回退原版)" : "未启用")
            + " | VBO: " + (com.atlanticpho.destiny2mod.Destiny2Mod.USE_MESH_VBO ? "开" : "关")), true);
        return fOn ? 1 : 0;
    }

}
