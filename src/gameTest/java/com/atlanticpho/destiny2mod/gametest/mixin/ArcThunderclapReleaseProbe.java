package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer;
import com.atlanticpho.destiny2mod.gametest.ArcNativeThunderclapClientSegment;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=GuardianActionClient.class,remap=false)
public abstract class ArcThunderclapReleaseProbe {
    @Inject(method="receive",at=@At("HEAD"),require=1)
    private static void actualPacket(GuardianActionPacket packet,CallbackInfo ci){ArcNativeThunderclapClientSegment.packet(packet);}
    @Mixin(value=NativeSkillMeshRenderer.class,remap=false)
    public static class Model {
        @Inject(method="thirdPerson",at=@At("HEAD"),require=1)
        private static void actualModel(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,PlayerModel<AbstractClientPlayer> model,float partial,CallbackInfo ci){ArcNativeThunderclapClientSegment.model(player,model,partial);}
    }
}
