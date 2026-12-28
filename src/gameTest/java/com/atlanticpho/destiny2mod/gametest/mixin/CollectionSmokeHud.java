package com.atlanticpho.destiny2mod.gametest.mixin;

import net.minecraft.client.gui.GuiGraphics;
import com.atlanticpho.destiny2mod.client.render.SourceHudReticleRenderer;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=SourceHudReticleRenderer.class, remap=false)
public abstract class CollectionSmokeHud {
    @Inject(method="draw(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atlanticpho/destiny2mod/client/resource/pojo/display/gun/ReticleProgram;FFF)V", at=@At("RETURN"), remap=false)
    private static void collectionSmoke$hud(GuiGraphics graphics, ReticleProgram program,
            float bloom,float fov,float angle, CallbackInfo info) {
        com.atlanticpho.destiny2mod.gametest.CollectionBatchSmoke.hudDraw(program,fov,angle);
    }
}
