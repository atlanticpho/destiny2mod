package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.resources.ResourceLocation;
import com.google.gson.Gson;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.nio.file.*;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;

/** Exercise actual VBO/IBO uploads, both index widths, and GPU fetch order. */
public final class FixedMeshGpuChecks {
    record Geometry(float[][] vertices,int[][] triangles) implements FixedMesh.TriangleInput {}
    static void check(boolean condition,String why){if(!condition)throw new AssertionError(why);}
    static int program(){
        var p=GL20.glCreateProgram();
        int vs=GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
        GL20.glShaderSource(vs,"#version 330 core\nlayout(location=0) in vec3 Position;out vec3 point;"
            +"void main(){point=Position;gl_Position=vec4(Position,1);}");
        GL20.glCompileShader(vs);
        check(GL20.glGetShaderi(vs,GL20.GL_COMPILE_STATUS)!=0,GL20.glGetShaderInfoLog(vs));
        GL20.glAttachShader(p,vs);
        GL30.glTransformFeedbackVaryings(p,new String[]{"point"},GL30.GL_INTERLEAVED_ATTRIBS);
        GL20.glLinkProgram(p);
        GL20.glDeleteShader(vs);
        check(GL20.glGetProgrami(p,GL20.GL_LINK_STATUS)!=0,GL20.glGetProgramInfoLog(p));
        return p;
    }
    static void exercise(ResidentEntityMesh cache,float[] data,int[] indices,int indexSize){
        long before=RenderUploads.submitted();
        try(cache){
            check(cache.requestFixed()==null,"cold upload in draw");
            cache.stage(DefaultVertexFormat.NEW_ENTITY,false).join();
            var resident=cache.prepare(DefaultVertexFormat.NEW_ENTITY,false);
            long size=RenderUploads.submitted()-before;
            check(size==data.length/8*36L+indices.length*indexSize,"byte accounting "+size);
            int p=program(),out=GL15.glGenBuffers();
            try{
                GL20.glUseProgram(p);
                GL15.glBindBuffer(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,out);
                GL15.glBufferData(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,indices.length*12L,GL15.GL_DYNAMIC_READ);
                GL30.glBindBufferBase(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,0,out);
                GL11.glEnable(GL30.GL_RASTERIZER_DISCARD);
                resident.vertices().bind();
                for(int light:new int[]{0xf00030,0xf000f0}){
                    check(cache.requestFixed()==resident,"chart duplicated for light");
                    resident.attributes().update(new SourceMeshDrawAttributes.Values(light,0,-1,null));
                    GL30.glBeginTransformFeedback(GL11.GL_TRIANGLES);
                    resident.vertices().draw();
                    GL30.glEndTransformFeedback();
                    float[] points=new float[indices.length*3];
                    GL15.glGetBufferSubData(GL30.GL_TRANSFORM_FEEDBACK_BUFFER,0,points);
                    for(int i=0;i<indices.length;i++)for(int c=0;c<3;c++)
                        if(points[i*3+c]!=data[indices[i]*8+c])throw new AssertionError("corner "+i+" component "+c);
                }
                check(RenderUploads.submitted()-before==size,"static repeat");
                check(GL11.glGetError()==0,"GL error");
                System.out.printf("PASS vertices=%d corners=%d index=%d bytes=%d%n",data.length/8,indices.length,indexSize,size);
            }finally{
                GL11.glDisable(GL30.GL_RASTERIZER_DISCARD);
                VertexBuffer.unbind();GL20.glUseProgram(0);
                GL15.glDeleteBuffers(out);GL20.glDeleteProgram(p);
            }
        }
    }
    public static void main(String[] args)throws Exception{
        check(GLFW.glfwInit(),"GLFW");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long w=GLFW.glfwCreateWindow(16,16,"Fixed geometry readback",0,0);
        check(w!=0,"context");
        try{
            GLFW.glfwMakeContextCurrent(w);GL.createCapabilities();RenderSystem.initRenderThread();
            var src=new Gson().fromJson(Files.readString(Path.of(args[0],"models/sparrow/wayfarer_zero.json")),Geometry.class);
            var mesh=FixedMesh.triangles(new Geometry[]{src},0,1);
            float[] data=new float[src.vertices.length*8];
            for(int i=0;i<src.vertices.length;i++){
                var v=src.vertices[i];
                System.arraycopy(v,0,data,i*8,3);System.arraycopy(v,6,data,i*8+3,2);System.arraycopy(v,3,data,i*8+5,3);
            }
            int[] indices=new int[src.triangles.length*3];
            for(int i=0;i<src.triangles.length;i++)System.arraycopy(src.triangles[i],0,indices,i*3,3);
            check(mesh.vertexCount()==src.vertices.length&&mesh.cornerCount()==indices.length,"source counts");
            var chart=new FixedMesh.Chart(mesh,ResourceLocation.parse("test:base"),ResourceLocation.parse("test:glow"),0);
            check(chart.bytes()==data.length/8*36L+indices.length*2L,"static reservation");
            exercise(chart.resident,data,indices,2);
            var wide=new float[65538*8];wide[65537*8]=7;wide[8]=5;
            int[] wideIndices={65537,1,0};
            exercise(ResidentEntityMesh.trianglesInBlocks(wide,wideIndices),wide,wideIndices,4);
        }finally{GLFW.glfwDestroyWindow(w);GLFW.glfwTerminate();}
    }
}
