package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import org.joml.Matrix4f;
import org.lwjgl.opengl.*;

/** Work[62]: native six-vector dynamics and seven-vector render preparation. */
final class NativeGrenadeSecondarySpark {
    private static final int COUNT=25;
    private static final double STEP=1.0/60.0;
    private static int birth,update,prepare,render;
    private NativeGrenadeSecondarySpark() {}

    static void load() throws IOException {
        birth=NativeGrenadeExplosionPreview.program("secondary_spark/birth.comp");
        update=NativeGrenadeExplosionPreview.program("secondary_spark/update.comp");
        prepare=NativeGrenadeExplosionPreview.program("secondary_spark/prepare.comp");
        render=NativeGrenadeExplosionPreview.program("secondary_spark/vertex.vert","secondary_spark/pixel.frag");
    }

    static void release() {
        for(int id:new int[]{birth,update,prepare,render})if(id!=0)GL20.glDeleteProgram(id);
        birth=update=prepare=render=0;
    }

    /** Buffers belong to one explosion; the owner supplies texture, VAO and GL state protection. */
    static final class Particles implements AutoCloseable {
        private int a,b,vertices,steps,preparedStep=-1;
        void draw(double age,int seed,Matrix4f clip,float[] camera) {
            if(a==0) {
                a=buffer(COUNT*6*16);b=buffer(COUNT*6*16);vertices=buffer(COUNT*7*16);
                GL20.glUseProgram(birth);
                float[] cb=new float[80*4];cb[77*4]=COUNT;cb[14*4]=seed&0x007fffff;
                float[] transforms=new float[64*4];for(int i=32;i<64;i++)transforms[i*4+3]=1;
                uniform(birth,"cb0",cb);uniform(birth,"cb9",transforms);uniform(birth,"cb10",new float[12]);
                dispatch(0,a);
            }
            // Birth DXBC sets a 3..8 second lifetime. Keep the full native age curve.
            int target=Math.min(486,(int)Math.floor(age/STEP));
            if(steps<target) {
                float[] cb=new float[135*4];cb[77*4]=COUNT;cb[0]=1e-6f;
                float[] view=identity(new float[13*4]);view[7*4+2]=8;
                GL20.glUseProgram(update);
                NativeGrenadeStepBindings.apply62(cb,(float)STEP);
                NativeGrenadeSceneDepth.bindCollision(update,clip,cb,view,camera);
                uniform(update,"cb12",view);
                // The secondary program has no changing host clock within this dispatch sequence.
                uniform(update,"cb0",cb);
                do {
                    dispatch(a,b);
                    int swap=a;a=b;b=swap;steps++;
                }while(steps<target);
            }
            if(preparedStep!=steps) {
                GL20.glUseProgram(prepare);
                float[] cb=new float[79*4];cb[76*4]=COUNT;
                uniform(prepare,"cb0",cb);dispatch(a,vertices);preparedStep=steps;
            }
            GL20.glUseProgram(render);
            float[] cb=new float[77*4];cb[2*4+1]=1;cb[76*4]=1;
            uniform(render,"vs_cb0",cb);uniform(render,"vs_cb11",identity(new float[16]));uniform(render,"vs_cb12",camera);
            uniform(render,"ps_cb13",new float[]{1,1,1,1,1,1,1,1});
            GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(render,"HostClip"),false,clip.get(new float[16]));
            // Original BC4 R001 texture on unit 0: no RGB expansion or recoloring.
            GL20.glUniform1i(GL20.glGetUniformLocation(render,"t0"),0);
            GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,vertices);
            GL31.glDrawArraysInstanced(GL11.GL_TRIANGLE_STRIP,0,4,COUNT);
        }
        @Override public void close() {
            for(int id:new int[]{a,b,vertices})if(id!=0)GL15.glDeleteBuffers(id);
            a=b=vertices=steps=0;preparedStep=-1;
        }
    }

    private static int buffer(int size) {
        int id=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,id);
        GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,size,GL15.GL_DYNAMIC_DRAW);return id;
    }
    private static void dispatch(int input,int output) {
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,input);GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,1,output);
        GL43.glDispatchCompute((COUNT+63)/64,1,1);GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);
    }
    private static float[] identity(float[] values){for(int i=0;i<4;i++)values[i*4+i]=1;return values;}
    private static void uniform(int program,String name,float[] values){GL20.glUniform4fv(GL20.glGetUniformLocation(program,name),values);}
}
