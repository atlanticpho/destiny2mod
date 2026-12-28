package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;

/** Real driver, hidden context. No game window or synthetic input. */
public final class NativeQuadBatchChecks {
    static void check(boolean value){if(!value)throw new AssertionError();}
    static void read(NativeQuadBatch<?> batch,int width,int rows,int pbo){
        check(GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING)==pbo);
        check(GL11.glGetInteger(GL11.GL_UNPACK_ROW_LENGTH)==41);
        check(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE)==GL13.GL_TEXTURE2);
        check(batch.parameterUploads==1 && batch.uploads==2 && batch.size()==2);
        check(batch.uploadedVertices==rows*4L);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,batch.texture());
        check(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH)==width);
        float[] actual=new float[width*512*4];
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_FLOAT,actual);
        for(int i=0;i<rows*width*4;i++)check(actual[i]==batch.parameters.get(i));
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,0);
    }
    public static void main(String[] args){
        check(GLFW.glfwInit());
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long w=GLFW.glfwCreateWindow(16,16,"ordered effect streams",0,0);
        check(w!=0);
        try{
            GLFW.glfwMakeContextCurrent(w);
            GL.createCapabilities();
            RenderSystem.initRenderThread();
            var beam=new NativeBeamBatch();
            var projectile=new NativeProjectileBatch();
            var pose=new Matrix4f();
            var corners=new Vec3[]{Vec3.ZERO,new Vec3(1,0,0),new Vec3(1,1,0),new Vec3(0,1,0)};
            var params=new float[20];
            var palette=new float[1][4];
            beam.begin(pose);
            projectile.begin(pose);
            for(int i=0;i<3;i++){
                for(int k=0;k<params.length;k++)params[k]=i+k*.125f;
                int b=beam.segment(null,i==2?2:1,params,1,2,3,4,params,null,i);
                int p=projectile.particle(null,params,null,i==2?palette:null);
                check(b==i&&p==i);
                beam.quad(corners,0,1,b);
                projectile.quad(new double[]{0,0,0,1,0,0,1,1,0,0,1,0},0,0,1,1,p);
            }
            int pbo=GL15.glGenBuffers();
            GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,pbo);
            GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,41);
            RenderSystem.activeTexture(GL13.GL_TEXTURE2);
            try(var state=new UploadState()){
                check(GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING)==0);
                GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,0);
            }
            beam.finish();
            projectile.finish();
            read(beam,5,3,pbo);
            read(projectile,6,3,pbo);
            check(beam.get(0).quads==2&&beam.get(1).quads==1);
            check(projectile.get(0).particles==2&&projectile.get(1).particles==1);
            check(beam.texture()!=projectile.texture());
            beam.reset();
            check(GL11.glIsTexture(projectile.texture()));
            projectile.reset();
            GL15.glDeleteBuffers(pbo);
            check(GL11.glGetError()==GL11.GL_NO_ERROR);
            System.out.println("PASS RGBA32F 5/6, adjacent groups, order, unpack PBO, lifetime, "+GL11.glGetString(GL11.GL_RENDERER));
        }finally{GLFW.glfwDestroyWindow(w);GLFW.glfwTerminate();}
    }
}
