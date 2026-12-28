package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim;
import com.atlanticpho.destiny2mod.client.render.NativeSuperReticle;
import com.atlanticpho.destiny2mod.client.render.SourceHudReticleRenderer;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeSuperReticleObserver;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Motion feedback only. Each draw and selection still executes once. */
@Mixin(value=NativeSuperReticle.class,remap=false)
public abstract class FeedbackSuperReticleProbe {
    @Unique private static NativeSuperReticle.Selection feedbackSelection;
    @Unique private static SourceHudReticleRenderer.DrawReceipt feedbackDraw;
    @Unique private static boolean feedbackHidden;

    @Redirect(method="render",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSuperReticle;selection(Lnet/minecraft/client/player/LocalPlayer;)Lcom/atlanticpho/destiny2mod/client/render/NativeSuperReticle$Selection;"),require=1)
    private static NativeSuperReticle.Selection selectForFeedback(LocalPlayer player){
        feedbackDraw=null;
        feedbackHidden=false;
        return feedbackSelection=NativeSuperReticle.selection(player);
    }

    @Redirect(method="render",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/NativeHunterGoldenAim;aiming(Lnet/minecraft/world/entity/player/Player;)Z"),require=1)
    private static boolean aimingForFeedback(Player player){
        return feedbackHidden=NativeHunterGoldenAim.aiming(player);
    }

    @Redirect(method="render",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/SourceHudReticleRenderer;draw(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atlanticpho/destiny2mod/client/resource/pojo/display/gun/ReticleProgram;FF)V"),require=1)
    private static void drawForFeedback(GuiGraphics graphics, ReticleProgram program,float bloom,float fov){
        feedbackDraw=SourceHudReticleRenderer.drawWithReceipt(graphics,program,bloom,fov);
    }

    @Inject(method="render",at=@At("RETURN"),require=1)
    private static void reportFeedback(GuiGraphics graphics,LocalPlayer player,CallbackInfoReturnable<Boolean> result){
        NativeSuperReticleObserver.publish(graphics,player,feedbackSelection,feedbackDraw,feedbackHidden);
        feedbackDraw=null;
        feedbackSelection=null;
    }
}
