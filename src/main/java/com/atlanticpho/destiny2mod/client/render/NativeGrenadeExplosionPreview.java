package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.ArcAbilityRules;
import com.atlanticpho.destiny2mod.ability.PulseGrenadeEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.arguments.BoolArgumentType;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.*;

/** Native material probes. Minecraft scene inputs and emitter bindings are explicit adapters. */
public final class NativeGrenadeExplosionPreview {
    // Host batch/budget, not a decoded native emitter count. Native shaders own all trajectories and curves.
    private static final int COUNT=25, MAX_BURSTS=16;
    private static final double STEP=1.0/60.0, MAX_AGE=8.1, PRIMARY_SPARK_AGE=1.6;
    private static final List<Burst> BURSTS=new ArrayList<>();
    private static final Map<UUID,Integer> PULSES=new HashMap<>();
    private static int birth, update, prepare, render, vao;
    private static NativeDdsTexture mask;
    private static ClientLevel level;
    private static boolean grenades, failed;
    private static int serial;
    private NativeGrenadeExplosionPreview() {}

    public static final class Registration {
        @SubscribeEvent public static void shaders(RegisterShadersEvent event) {
            // This event is on the render thread and runs again on resource reload.
            release();
        }
    }

    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("d2native").then(Commands.literal("explosion")
            .executes(context->start())
            .then(Commands.literal("bolts").executes(context->start(true)))
            .then(Commands.literal("stop").executes(context->{clear();message("原版爆炸分层验证已停止。");return 1;}))
            .then(Commands.literal("grenades").then(Commands.argument("enabled",BoolArgumentType.bool())
                .executes(context->{
                    boolean enabled=BoolArgumentType.getBool(context,"enabled");
                    if(!enabled){clear();message("已关闭手雷起爆联调。");return 1;}
                    if(!ready())return 0;
                    clear();level=Minecraft.getInstance().level;grenades=true;
                    message("已启用脉冲手雷八层联调，包含独立中心闪电候选层；使用原版材质与贴图，发射参数及技能映射仍为实验适配。");
                    return 1;
                })))));
    }

    private static int start() {
        return start(false);
    }

    private static int start(boolean boltsOnly) {
        if(!ready())return 0;
        var mc=Minecraft.getInstance();level=mc.level;
        if(boltsOnly){clear();level=mc.level;}
        spawn(mc.player.getEyePosition().add(mc.player.getLookAngle().scale(8)),level.getGameTime(),++serial,boltsOnly);
        message(boltsOnly?"前方 8 格单独播放原版闪电候选层；未叠加旧 arc sheet。":"八层原版资源爆炸在前方 8 格播放，含独立中心闪电候选层；使用 Minecraft 场景适配。");
        return 1;
    }

    private static boolean ready() {
        if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.nativeSkillEmittersAdmitted()){message("原版技能发射器/材质调度尚未确认；分层研究保留，运行绘制关闭。");return false;}
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.level==null)return false;
        if(MeshShaders.isIrisShaderPackInUse() || !GL.getCapabilities().OpenGL43) {
            message("动态验证需要 OpenGL 4.3 且关闭 Iris 光影包。");return false;
        }
        if(failed){message("原版动态程序加载失败；请查看日志，修复后重载资源再试。");return false;}
        if(render!=0)return true;
        try {
            birth=program("spark/birth.comp");update=program("spark/update.comp");prepare=program("spark/prepare.comp");
            render=program("spark/vertex.vert","spark/spark.frag");vao=GL30.glGenVertexArrays();
            mask=NativeDdsTexture.bc4(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_vfx/textures/80c70c86.dds"));
            mask.load(mc.getResourceManager());
            NativeGrenadeShockwave.load();
            NativeGrenadeCore.load();
            NativeGrenadeCenterBolts.load();
            NativeGrenadeSecondarySpark.load();
            NativeGrenadeSmoke.load();
            NativeGrenadeLitLayers.load();
            return true;
        } catch(IOException | RuntimeException error) {
            release();failed=true;Destiny2Mod.LOGGER.error("Native explosion pipeline failed",error);
            message("原版动态程序加载失败，未替换手雷爆炸层。");return false;
        }
    }

    /** Suppress the old pulse blast only during explicit native-layer integration testing. */
    public static boolean replaces(PulseGrenadeEntity entity) {
        if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.nativeSkillEmittersAdmitted())return false;
        return grenades && render!=0 && !failed && Minecraft.getInstance().level==level
            && !MeshShaders.isIrisShaderPackInUse() && entity.detonated() && entity.style()==0 && !entity.impact();
    }

    private static void spawn(Vec3 origin,double tick,int seed) {
        spawn(origin,tick,seed,false);
    }
    private static void spawn(Vec3 origin,double tick,int seed,boolean boltsOnly) {
        if(BURSTS.size()>=MAX_BURSTS)BURSTS.removeFirst().close();
        BURSTS.add(new Burst(origin,tick,seed,boltsOnly));
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();
        if(level==null)return;
        if(mc.level!=level || MeshShaders.isIrisShaderPackInUse()){clear();return;}
        BURSTS.removeIf(b->{if((level.getGameTime()-b.tick)/20.0>MAX_AGE){b.close();return true;}return false;});
        if(!grenades)return;
        Set<UUID> active=new HashSet<>();
        for(var entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(level).grenades())if(entity instanceof PulseGrenadeEntity grenade && replaces(grenade)) {
            UUID id=grenade.getUUID();active.add(id);
            float age=grenade.pulseAge(0);
            int pulse=(int)Math.floor(age/ArcAbilityRules.PULSE_INTERVAL);
            Integer previous=PULSES.put(id,pulse);
            if(pulse<0 || pulse>=ArcAbilityRules.PULSE_COUNT || Objects.equals(previous,pulse))continue;
            double pulseAge=age-pulse*ArcAbilityRules.PULSE_INTERVAL;
            // Joining/tracking an already active grenade catches up the latest live pulse only.
            if(pulseAge/20.0<MAX_AGE && mc.player!=null && grenade.distanceToSqr(mc.player)<128*128)
                spawn(grenade.position(),level.getGameTime()-pulseAge,id.hashCode()+pulse*7919);
        }
        PULSES.keySet().retainAll(active);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}

    @SubscribeEvent public static void world(RenderLevelStageEvent event) {
        if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.nativeSkillEmittersAdmitted()){clear();return;}
        if(BURSTS.isEmpty() || event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        var mc=Minecraft.getInstance();
        if(mc.level!=level || MeshShaders.isIrisShaderPackInUse()){clear();return;}
        if(render==0)return;
        double now=level.getGameTime()+event.getPartialTick().getGameTimeDeltaPartialTick(false);
        // Raw GL calls are contained and restored; Minecraft's cached RenderSystem state stays untouched.
        try(State saved=new State()) {
            NativeGrenadeSceneDepth.capture();
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,mc.getMainRenderTarget().frameBufferId);
            GL30.glBindVertexArray(vao);GL11.glEnable(GL11.GL_BLEND);GL14.glBlendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE,GL11.GL_ZERO,GL11.GL_ONE);
            GL20.glBlendEquationSeparate(GL14.GL_FUNC_ADD,GL14.GL_FUNC_ADD);
            GL11.glDisable(GL11.GL_CULL_FACE);GL11.glEnable(GL11.GL_DEPTH_TEST);GL11.glDepthFunc(GL11.GL_LEQUAL);GL11.glDepthMask(false);
            GL11.glColorMask(true,true,true,false);GL13.glActiveTexture(GL13.GL_TEXTURE0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,mask.getId());GL33.glBindSampler(0,0);
            var clip=new Matrix4f();var clipValues=new float[16];var camera=identity(new float[8*4]);
            for(Burst burst:BURSTS) {
                double age=(now-burst.tick)/20.0;
                if(age<0 || age>MAX_AGE)continue;
                Vec3 delta=burst.origin.subtract(event.getCamera().getPosition());
                if(delta.lengthSqr()>128*128)continue;
                if(burst.boltsOnly){NativeGrenadeCenterBolts.draw(delta,age,burst.seed,event);continue;}
                camera[7*4]=(float)-delta.x;camera[7*4+1]=(float)-delta.y;camera[7*4+2]=(float)-delta.z;
                clip.set(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix()).mul(event.getPoseStack().last().pose())
                    .translate((float)delta.x,(float)delta.y,(float)delta.z);
                NativeGrenadeLitLayers.draw(burst.origin,delta,age,event);
                GL13.glActiveTexture(GL13.GL_TEXTURE0);GL11.glBindTexture(GL11.GL_TEXTURE_2D,mask.getId());
                if(age<=PRIMARY_SPARK_AGE) {
                    burst.advance(age,clip,camera);
                    GL20.glUseProgram(render);uniform(render,"cb0",SPARK_RENDER);uniform(render,"cb11",IDENTITY);uniform(render,"cb12",camera);
                    GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(render,"HostClip"),false,clip.get(clipValues));
                    // Neutral exposure inputs; source adaptive exposure/tonemapping is unresolved.
                    GL20.glUniform4f(GL20.glGetUniformLocation(render,"CB13"),1,1,1,1);
                    GL20.glUniform1i(GL20.glGetUniformLocation(render,"NativeMask"),0);
                    GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,burst.vertices);
                    GL31.glDrawArraysInstanced(GL11.GL_TRIANGLE_STRIP,0,4,COUNT);
                }
                burst.secondary.draw(age,burst.seed,clip,camera);
                NativeGrenadeShockwave.draw(delta,age,event);
                NativeGrenadeCore.draw(delta,age,event);
                NativeGrenadeSmoke.draw(delta,age,event);
                NativeGrenadeCenterBolts.draw(delta,age,burst.seed,event);
                // The next burst's original spark material needs unit 0 again.
                GL13.glActiveTexture(GL13.GL_TEXTURE0);GL11.glBindTexture(GL11.GL_TEXTURE_2D,mask.getId());
            }
        } catch(RuntimeException error) {
            Destiny2Mod.LOGGER.error("Native explosion draw failed",error);clear();failed=true;
            message("原版动态绘制失败，起爆联调已关闭；请查看日志并重载资源。");
        }
    }

    private static final class Burst implements AutoCloseable {
        final Vec3 origin;final double tick;final int seed;final boolean boltsOnly;
        final NativeGrenadeSecondarySpark.Particles secondary=new NativeGrenadeSecondarySpark.Particles();
        int a,b,vertices,steps;boolean initialized;
        Burst(Vec3 origin,double tick,int seed,boolean boltsOnly){this.origin=origin;this.tick=tick;this.seed=seed;this.boltsOnly=boltsOnly;}
        void advance(double age,Matrix4f clip,float[] camera) {
            if(!initialized) {
                a=buffer(COUNT*5*16);b=buffer(COUNT*5*16);vertices=buffer(COUNT*7*16);
                GL20.glUseProgram(birth);
                float[] cb=new float[80*4];cb[77*4]=COUNT;cb[14*4]=seed&0x007fffff;
                float[] transforms=new float[64*4];for(int i=32;i<64;i++)transforms[i*4+3]=1;
                uniform(birth,"cb0",cb);uniform(birth,"cb9",transforms);uniform(birth,"cb10",new float[12]);
                dispatch(0,a);initialized=true;
            }
            // A fixed simulation clock makes the native trajectory independent of render frame rate.
            int target=Math.min(96,(int)Math.floor(age/STEP));
            if(steps<target) {
                float[] cb=new float[152*4];cb[77*4]=COUNT;cb[0]=1e-6f;
                float[] view=identity(new float[13*4]);view[7*4+2]=8;
                GL20.glUseProgram(update);
                NativeGrenadeStepBindings.apply61(cb,(float)STEP);
                NativeGrenadeSceneDepth.bindCollision(update,clip,cb,view,camera);
                uniform(update,"cb12",view);
                do {
                    cb[3*4+2]=(float)(steps*STEP);
                    uniform(update,"cb0",cb);
                    dispatch(a,b);
                    int swap=a;a=b;b=swap;steps++;
                }while(steps<target);
            }
            GL20.glUseProgram(prepare);
            float[] cb=new float[79*4];cb[76*4]=COUNT;cb[4]=3;
            uniform(prepare,"cb0",cb);dispatch(a,vertices);
        }
        @Override public void close(){secondary.close();if(a!=0)GL15.glDeleteBuffers(a);if(b!=0)GL15.glDeleteBuffers(b);if(vertices!=0)GL15.glDeleteBuffers(vertices);a=b=vertices=0;}
    }

    private static int buffer(int size){int id=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,id);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,size,GL15.GL_DYNAMIC_DRAW);return id;}
    private static void dispatch(int input,int output){
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,input);GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,1,output);
        GL43.glDispatchCompute((COUNT+63)/64,1,1);GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);
    }
    private static final float[] IDENTITY=identity(new float[16]),SPARK_RENDER=new float[93*4];
    static {SPARK_RENDER[5]=1;SPARK_RENDER[77*4]=1;SPARK_RENDER[88*4]=1;SPARK_RENDER[92*4+1]=1;}
    private static float[] identity(float[] values){for(int i=0;i<4;i++)values[i*4+i]=1;return values;}
    private static void uniform(int program,String name,float[] values){GL20.glUniform4fv(GL20.glGetUniformLocation(program,name),values);}
    static int program(String... files) throws IOException {
        int result=GL20.glCreateProgram();List<Integer> stages=new ArrayList<>();boolean ok=false;
        try {
            for(String file:files) {
                int kind=file.endsWith("comp")?GL43.GL_COMPUTE_SHADER:file.endsWith("vert")?GL20.GL_VERTEX_SHADER:GL20.GL_FRAGMENT_SHADER;
                int shader=GL20.glCreateShader(kind);stages.add(shader);
                try(var input=Minecraft.getInstance().getResourceManager().open(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_vfx/"+file))) {
                    GL20.glShaderSource(shader,new String(input.readAllBytes(),StandardCharsets.US_ASCII));
                }
                GL20.glCompileShader(shader);
                if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)==0)throw new IOException(file+": "+GL20.glGetShaderInfoLog(shader));
                GL20.glAttachShader(result,shader);
            }
            GL20.glLinkProgram(result);
            if(GL20.glGetProgrami(result,GL20.GL_LINK_STATUS)==0)throw new IOException(GL20.glGetProgramInfoLog(result));
            ok=true;return result;
        } finally {for(int shader:stages)GL20.glDeleteShader(shader);if(!ok)GL20.glDeleteProgram(result);}
    }
    private static void clear(){for(Burst b:BURSTS)b.close();BURSTS.clear();PULSES.clear();NativeGrenadeSceneDepth.release();grenades=false;level=null;}
    private static void release(){clear();NativeGrenadeShockwave.release();NativeGrenadeCore.release();NativeGrenadeCenterBolts.release();NativeGrenadeSecondarySpark.release();NativeGrenadeSmoke.release();NativeGrenadeLitLayers.release();for(int p:new int[]{birth,update,prepare,render})if(p!=0)GL20.glDeleteProgram(p);birth=update=prepare=render=0;if(vao!=0)GL30.glDeleteVertexArrays(vao);vao=0;if(mask!=null)mask.releaseId();mask=null;failed=false;}
    private static void message(String text){var p=Minecraft.getInstance().player;if(p!=null)p.displayClientMessage(Component.literal("[D2 Native] "+text),false);}

    private static final class State implements AutoCloseable {
        final int framebuffer=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        final int program=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM),vertexArray=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        final int storage=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
        final int[] buffers={GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,0),GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,1)};
        final long[] starts={GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,0),GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,1)};
        final long[] sizes={GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,0),GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,1)};
        final int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        final int[] samplers=new int[11],textures=new int[11],textures3d=new int[11];
        final boolean blend=GL11.glIsEnabled(GL11.GL_BLEND),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),depthWrite=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        final int depthFunction=GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        final int srcRgb=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dstRgb=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB),srcAlpha=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),dstAlpha=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        final int equationRgb=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB),equationAlpha=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
        final java.nio.ByteBuffer colors=org.lwjgl.BufferUtils.createByteBuffer(4);
        State(){GL11.glGetBooleanv(GL11.GL_COLOR_WRITEMASK,colors);for(int i=0;i<11;i++){GL13.glActiveTexture(GL13.GL_TEXTURE0+i);textures[i]=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);textures3d[i]=GL11.glGetInteger(GL12.GL_TEXTURE_BINDING_3D);samplers[i]=GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,i);}}
        public void close(){
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,framebuffer);
            GL20.glUseProgram(program);GL30.glBindVertexArray(vertexArray);
            for(int i=0;i<2;i++)if(buffers[i]!=0 && sizes[i]>0)GL30.glBindBufferRange(GL43.GL_SHADER_STORAGE_BUFFER,i,buffers[i],starts[i],sizes[i]);else GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,i,buffers[i]);
            GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,storage);
            for(int i=0;i<11;i++){GL13.glActiveTexture(GL13.GL_TEXTURE0+i);GL11.glBindTexture(GL11.GL_TEXTURE_2D,textures[i]);GL11.glBindTexture(GL12.GL_TEXTURE_3D,textures3d[i]);GL33.glBindSampler(i,samplers[i]);}GL13.glActiveTexture(active);
            toggle(GL11.GL_BLEND,blend);toggle(GL11.GL_CULL_FACE,cull);toggle(GL11.GL_DEPTH_TEST,depth);GL11.glDepthFunc(depthFunction);GL11.glDepthMask(depthWrite);
            GL14.glBlendFuncSeparate(srcRgb,dstRgb,srcAlpha,dstAlpha);GL20.glBlendEquationSeparate(equationRgb,equationAlpha);
            GL11.glColorMask(colors.get(0)!=0,colors.get(1)!=0,colors.get(2)!=0,colors.get(3)!=0);
        }
        private static void toggle(int flag,boolean enabled){if(enabled)GL11.glEnable(flag);else GL11.glDisable(flag);}
    }
}
