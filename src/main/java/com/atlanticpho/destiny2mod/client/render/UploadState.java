package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL42;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;

/** Scope for a sequence of prepared transfers. Keep client pointers separate
 * from any pixel unpack buffer left bound by a shader pack. */
public final class UploadState implements AutoCloseable {
    private final int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
    private final int texture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
    private final Pixels pixels=new Pixels().capture(false,false,true);
    private Object packedRun;
    private final int vao,array;
    public UploadState(){this(true);}
    public static UploadState textures(){return new UploadState(false);}
    private UploadState(boolean geometry){
        vao=geometry?GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING):-1;
        array=geometry?GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING):0;
    }

    // A native image can leave its row offsets installed. A run may span
    // multiple frames, but a state object only lives for one drain.
    void beginPackedRows(Object step){
        if(packedRun!=step){
            tightlyPacked2D(1);
            packedRun=step;
        }
    }
    static void tightlyPacked2D(int alignment){
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT,alignment);
        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS,0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS,0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SWAP_BYTES,0);
    }
    @Override public void close(){
        RenderSystem.activeTexture(active);
        GlStateManager._bindTexture(texture);
        pixels.close();
        if(vao!=-1){
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,array);
        }
    }

    /** Client-pointer transfers. Texture targets, samplers, active unit and
     * texture lifetime stay with their owners. Direct calls do not mutate
     * unpack state themselves, so only non-default values need restoring.
     * Mixed batches include NativeImage/third-party code and restore all rows. */
    static final class Pixels implements AutoCloseable {
        private static final int[] EXTRA={GL12.GL_UNPACK_IMAGE_HEIGHT,GL12.GL_UNPACK_SKIP_IMAGES,
            GL11.GL_UNPACK_LSB_FIRST,GL42.GL_UNPACK_COMPRESSED_BLOCK_WIDTH,GL42.GL_UNPACK_COMPRESSED_BLOCK_HEIGHT,
            GL42.GL_UNPACK_COMPRESSED_BLOCK_DEPTH,GL42.GL_UNPACK_COMPRESSED_BLOCK_SIZE};
        private int pbo,alignment,row,skipRows,skipPixels,swap,count;
        private int[] extra;
        private boolean mixed;
        Pixels packed(){return capture(false,false,false);}
        private Pixels capture(boolean volume,boolean blocks,boolean batch){
            mixed=batch;
            pbo=GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING);
            alignment=GL11.glGetInteger(GL11.GL_UNPACK_ALIGNMENT);
            row=GL11.glGetInteger(GL11.GL_UNPACK_ROW_LENGTH);
            skipRows=GL11.glGetInteger(GL11.GL_UNPACK_SKIP_ROWS);
            skipPixels=GL11.glGetInteger(GL11.GL_UNPACK_SKIP_PIXELS);
            swap=GL11.glGetInteger(GL11.GL_UNPACK_SWAP_BYTES);
            count=volume?2:0;
            if(blocks){
                var caps=org.lwjgl.opengl.GL.getCapabilities();
                count=caps.OpenGL42||caps.GL_ARB_compressed_texture_pixel_storage?EXTRA.length:3;
            }
            if(count!=0){
                extra=new int[count];
                for(int i=0;i<count;i++)extra[i]=GL11.glGetInteger(EXTRA[i]);
            }
            if(pbo!=0)GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);
            if(!batch)apply(false);
            return this;
        }
        private void apply(boolean restore){
            if(mixed||alignment!=1)GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT,restore?alignment:1);
            if(mixed||row!=0)GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,restore?row:0);
            if(mixed||skipRows!=0)GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS,restore?skipRows:0);
            if(mixed||skipPixels!=0)GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS,restore?skipPixels:0);
            if(mixed||swap!=0)GL11.glPixelStorei(GL11.GL_UNPACK_SWAP_BYTES,restore?swap:0);
            for(int i=0;i<count;i++)if(extra[i]!=0)GL11.glPixelStorei(EXTRA[i],restore?extra[i]:0);
        }
        @Override public void close(){
            apply(true);
            if(pbo!=0||mixed)GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,pbo);
        }
    }
    static Pixels littleEndian16(){
        var state=packed2D();
        if(java.nio.ByteOrder.nativeOrder()!=java.nio.ByteOrder.LITTLE_ENDIAN){
            GL11.glPixelStorei(GL11.GL_UNPACK_SWAP_BYTES,1);
            state.mixed=true;
        }
        return state;
    }
    static Pixels packed2D(){return new Pixels().packed();}
    static Pixels packed3D(){return new Pixels().capture(true,false,false);}
    static Pixels blocks(){return new Pixels().capture(true,true,false);}
}
