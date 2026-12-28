package com.atlanticpho.destiny2mod.client.render;

import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** Smoke-only observation of the actual currently bound linear-HDR draw target. */
final class NativeBowPixelProbe {
    private final int x,y,width,height,framebuffer;
    private final FloatBuffer before;
    private NativeBowPixelProbe(){
        int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        x=viewport[0];y=viewport[1];width=viewport[2];height=viewport[3];
        framebuffer=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);before=read();
    }
    static NativeBowPixelProbe begin(){return new NativeBowPixelProbe();}
    private FloatBuffer read(){
        int oldFramebuffer=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER);
        int row=GL11.glGetInteger(GL11.GL_PACK_ROW_LENGTH),rows=GL11.glGetInteger(GL11.GL_PACK_SKIP_ROWS),pixels=GL11.glGetInteger(GL11.GL_PACK_SKIP_PIXELS);
        var output=BufferUtils.createFloatBuffer(width*height*4);
        try{
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,framebuffer);GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
            GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,0);
            GL11.glReadPixels(x,y,width,height,GL11.GL_RGBA,GL11.GL_FLOAT,output);
            return output;
        }finally{
            GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,row);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,rows);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,pixels);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldFramebuffer);GL11.glReadBuffer(oldBuffer);
        }
    }
    long changedRgbPixels(){
        var after=read();long changed=0;
        for(int i=0;i<width*height;i++){
            boolean differs=false;for(int lane=0;lane<3;lane++){
                float a=before.get(i*4+lane),b=after.get(i*4+lane);
                if(!Float.isFinite(a)||!Float.isFinite(b))throw new AssertionError("Nonfinite actual bow HDR pixel");
                differs|=Float.floatToIntBits(a)!=Float.floatToIntBits(b);
            }
            if(differs)changed++;
        }
        return changed;
    }
}
