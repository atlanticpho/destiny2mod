package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import sun.misc.Unsafe;
import static org.lwjgl.opengl.GL43C.*;

/** Finite ownership regression: actual collector cache/CastState/record removal
 * and actual GL arena allocations. No game/client, shader effects or pictures.
 * Constructor bypass is confined to this tool so the unrelated full skill
 * renderer/prewarm is not initialized just to test record/storage ownership. */
public final class SolarParticleSourceIsolationCheck {
    private static final NativeSkillParticleBatch EMPTY=new NativeSkillParticleBatch(){
        private final NativeSolarWork4.Effects effects=new NativeSolarWork4.Effects();
        @Override public NativeSolarWork4.Effects effects(){return effects;}
        @Override public NativeSolarSourceAssets sourceAssets(){throw new AssertionError("Empty batch has no source assets");}
        @Override public NativeSolarWork4.Definition sourceDefinition(int sequence,int work){throw new AssertionError("Empty batch has no original source declarations");}
        @Override public List<NativeSolarMcParticleScene.Collected> collect(float delta){return List.of();}
        @Override public void retireRendered(NativeSolarWork4.Effect effect){throw new AssertionError("Empty controlled batch retired another Source's effect");}
    };
    private static final class Source implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity paid;
        Source(NativeSolarGrenadeOwner.Identity paid){this.paid=paid;}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return paid;}
        @Override public NativeSkillParticleBatch particles(){return EMPTY;}
        @Override public void refreshParticlePlacements(){}
        // Distinct component objects deliberately share paid-value equality.
        @Override public boolean equals(Object other){return other instanceof Source source&&paid.equals(source.paid);}
        @Override public int hashCode(){return paid.hashCode();}
    }
    private static Field field(Class<?> owner,String name)throws Exception {var f=owner.getDeclaredField(name);f.setAccessible(true);return f;}
    private static float read(int buffer){glBindBuffer(GL_COPY_READ_BUFFER,buffer);FloatBuffer data=ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder()).asFloatBuffer();glGetBufferSubData(GL_COPY_READ_BUFFER,0,data);return data.get(0);}
    private static void write(NativeSolarMaterialGl device,int buffer,float marker){var data=ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder());data.putFloat(marker).putFloat(2).putFloat(3).putFloat(4).flip();device.uploadMcStorage(buffer,0,data);}
    public static void main(String[] args)throws Exception {
        var unsafe=(Unsafe)field(Unsafe.class,"theUnsafe").get(null);
        if(!GLFW.glfwInit())throw new AssertionError("GLFW unavailable");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long window=GLFW.glfwCreateWindow(16,16,"Particle source storage",0,0);
        if(window==0)throw new AssertionError("Hidden GL context unavailable");
        GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
        try {
            var nativeMath=new NativeSolarFloatMath(Path.of(args[0]));var math=new NativeSolarOriginalMath(nativeMath);
            var device=new NativeSolarMaterialGl();
            var collector=(NativeSolarMcParticleCollector)unsafe.allocateInstance(NativeSolarMcParticleCollector.class);
            field(NativeSolarMcParticleCollector.class,"device").set(collector,device);
            field(NativeSolarMcParticleCollector.class,"math").set(collector,math);
            field(NativeSolarMcParticleCollector.class,"casts").set(collector,new IdentityHashMap<>());
            var stateFor=NativeSolarMcParticleCollector.class.getDeclaredMethod("stateFor",NativeSolarMcParticleCollector.Source.class);stateFor.setAccessible(true);
            var paid=new NativeSolarGrenadeOwner.Identity(7,1234);var first=new Source(paid);var second=new Source(paid);
            var stateA=stateFor.invoke(collector,first);var stateB=stateFor.invoke(collector,second);
            if(stateA==stateB||stateFor.invoke(collector,first)!=stateA)throw new AssertionError("Same-paid Source components share or lose actual collector state");
            var recordsA=(NativeSolarMcParticleRecords)field(stateA.getClass(),"records").get(stateA);
            var recordsB=(NativeSolarMcParticleRecords)field(stateB.getClass(),"records").get(stateB);
            if(recordsA==recordsB)throw new AssertionError("Record ownership collapsed");
            // Controlled identity-only membership fixture. These objects are
            // never executed as source programs or interpreted as native data.
            var membership=(Map)field(NativeSolarMcParticleRecords.class,"effects").get(recordsA);
            var effect=unsafe.allocateInstance(NativeSolarWork4.Effect.class);
            var record=unsafe.allocateInstance(NativeSolarMcParticleRecords.Effect.class);
            membership.put(effect,record);
            recordsB.advance(EMPTY,null,1f/60,0);
            if(membership.get(effect)!=record)throw new AssertionError("Advancing Source B erased Source A's real record table");
            var buffersA=(NativeSolarMcParticleBuffers)field(stateA.getClass(),"buffers").get(stateA);
            var buffersB=(NativeSolarMcParticleBuffers)field(stateB.getClass(),"buffers").get(stateB);
            int arenaA=buffersA.arenaBuffer(0),arenaB=buffersB.arenaBuffer(0);
            if(arenaA==arenaB)throw new AssertionError("Distinct Sources share the actual GL arena");
            write(device,arenaA,13);write(device,arenaB,37);
            if(read(arenaA)!=13||read(arenaB)!=37)throw new AssertionError("Source B cursor zero overwrote Source A GPU storage");
            var shared=new NativeSolarMcSharedBindings.Frame(null,Map.of(),Map.of(),Map.of(),new float[3]);
            var viewA=new NativeSolarMcParticleCollector.View(first,shared,new float[3]);var viewB=new NativeSolarMcParticleCollector.View(second,shared,new float[3]);
            var views=NativeSolarMcParticleCollector.distinctSources(List.of(viewA,viewA,viewB,viewB));
            if(views.size()!=2||views.get(0)!=viewA||views.get(1)!=viewB)throw new AssertionError("Duplicate Source views can advance one record table more than once");
            collector.retireAbsent(Set.of(paid));
            var cache=(Map)field(NativeSolarMcParticleCollector.class,"casts").get(collector);
            if(cache.size()!=2||membership.get(effect)!=record||read(arenaA)!=13)throw new AssertionError("Paid keepAlive lost a world/late-FP component");
            collector.retireAbsent(Set.of());
            if(!cache.isEmpty()||!membership.isEmpty()||glIsBuffer(arenaA)||glIsBuffer(arenaB))throw new AssertionError("Actual paid retirement retained a source state or buffer");
            if(glGetError()!=GL_NO_ERROR)throw new AssertionError("GL storage check error");
            System.out.println("PASS_actual_collector_same_paid_two_Source_record_membership_and_GL_arenas duplicate_views=4 unique_sources=2 cross_clear=false cursor_zero_overwrite=false paid_keepAlive=true final_retirement=true MC=false visual=false");
        } finally {GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
