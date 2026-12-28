package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.lwjgl.opengl.*;

/** Native forward shaders produce linear premultiplied HDR. Vanilla's main
 * target contains display-encoded RGB, so blending directly into it is wrong.
 * One float target retains HDR between layers, with one decode/encode per pass.
 * This adapts the transfer function, not Destiny's unrecovered exposure/tone map.
 */
final class NativeLensComposite {
    private static ShaderInstance transfer;
    private static final FrameTarget LINEAR=new FrameTarget(GL30.GL_RGBA16F,GL11.GL_NEAREST);
    private static boolean framebufferSrgb;
    private NativeLensComposite(){}
    static void register(RegisterShadersEvent event)throws IOException{
        LINEAR.close();
        transfer=null;
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_lens_transfer"),DefaultVertexFormat.POSITION_TEX),s->transfer=s);
    }
    static void begin(){
        var main=Minecraft.getInstance().getMainRenderTarget();
        framebufferSrgb=GL11.glIsEnabled(GL30.GL_FRAMEBUFFER_SRGB);
        GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);
        var linear=LINEAR.get(main.width,main.height,true,main.isStencilEnabled());
        linear.copyDepthFrom(main);linear.bindWrite(true);
        draw(main.getColorTextureId(),0);
    }
    static void resolve(){
        var main=Minecraft.getInstance().getMainRenderTarget();main.bindWrite(true);
        var linear=LINEAR.current();
        draw(linear.getColorTextureId(),1);
        // Source opaque specials participate in the same hand/world depth test.
        // Transparent layers had depth writes disabled, just as in the source.
        main.copyDepthFrom(linear);main.bindWrite(true);
        restoreSrgb();
    }
    static void restoreSrgb(){if(framebufferSrgb)GL11.glEnable(GL30.GL_FRAMEBUFFER_SRGB);else GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);}
    private static void draw(int texture,float mode){
        RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableBlend();RenderSystem.disableCull();
        RenderSystem.setShaderTexture(0,texture);transfer.safeGetUniform("TransferMode").set(mode);
        PostProcess.fullscreen(transfer,VertexFormat.Mode.TRIANGLES);
    }
    static void release(){LINEAR.close();}
}
