package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** MC cast clock, initially enabled only for Solar Warlock action64/65.
 * Genuine ClientLevel.tickTime advances the ordinal. A SetTime packet changes
 * world time but cannot seek an already accepted action or its source Works. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeSkillClientClock {
    public record FrameTime(long frame,long simulationOrdinal,double elapsedTicks,double serverSeconds,float deltaSeconds) {}
    private record Key(int owner,long cast) {}
    private static final class Entry {
        final NativeSkillCastClock clock;
        final Map<Class<?>,java.util.function.BooleanSupplier> owners=new IdentityHashMap<>();
        long latestPublication,pendingPublication=-1;
        double lastFrameSeconds=Double.NaN;FrameTime frame;
        Entry(long start,long publication,double ordinal){clock=new NativeSkillCastClock(start,publication,ordinal);latestPublication=publication;}
    }
    private static final Set<Entry> PENDING=new LinkedHashSet<>();
    private static final Map<Key,Entry> CASTS=new LinkedHashMap<>();
    private static ClientLevel level;private static long ordinal,renderFrame;
    private static double hostTime,renderTime;private static boolean inFrame;
    private static void sync(ClientLevel actual){if(actual!=level){CASTS.clear();PENDING.clear();level=actual;ordinal=renderFrame=0;hostTime=renderTime=0;inFrame=false;}}
    private static double localTime(float partial){
        sync(Minecraft.getInstance().level);if(level==null)throw new IllegalStateException("An actual client world is required");
        if(inFrame)return renderTime;
        if(!Float.isFinite(partial))throw new IllegalArgumentException("Actual MC fractional tick required");
        if(!Minecraft.getInstance().isPaused())hostTime=Math.max(hostTime,ordinal+(double)partial);return hostTime;
    }
    /** Called solely at the real vanilla tickTime tail, not every setGameTime. */
    public static void simulationTick(ClientLevel actual){sync(actual);ordinal++;hostTime=Math.max(hostTime,ordinal);
        CASTS.values().removeIf(e->{
            e.owners.values().removeIf(owner->!owner.getAsBoolean());
            if(!e.owners.isEmpty())return false;
            PENDING.remove(e);
            return true;
        });
    }
    // Only release15 opts in: charge14 and release15 share a cast but have distinct starts.
    // Binding charge14 here would cause the existing exact-start cast contract to reject release15.
    public static boolean ownAction(int action){return com.atlanticpho.destiny2mod.ability.NativeCastTranslations.vertical(action)||action==15||action==64||action==65||action==86||action==119||action==179||action==180||action==181||action>=182&&action<=188||action==141||action==144;}
    /** Same continuous local ordinal for bounded pending packets received even
     * before their action START. World-time correction cannot expire them. */
    static double receiptOrdinal(){return localTime(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));}
    /** Read the same frame-frozen local simulation clock for accepted MC event
     * records which have no dedicated server publication clock. World-time
     * packets cannot seek this ordinal; it carries no invented server age. */
    public static double eventOrdinal(float partial){return localTime(partial);}
    public static boolean bind(int owner,long identity,long start,long publication,Class<?> source,java.util.function.BooleanSupplier live){
        if(owner<0||!GuardianActionIdentity.valid(identity)||start<0||publication<start)return false;
        double now=localTime(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));var key=new Key(owner,GuardianActionIdentity.cast(identity));
        var e=CASTS.computeIfAbsent(key,k->new Entry(start,publication,now));
        if(e.clock.serverStart()!=start)return false;
        e.owners.put(source,live);
        return true;
    }
    public static void retain(int owner,long identity,Class<?> source,java.util.function.BooleanSupplier live){
        require(owner,identity).owners.put(source,live);
    }
    public static boolean bound(int owner,long identity){sync(Minecraft.getInstance().level);return GuardianActionIdentity.valid(identity)&&CASTS.containsKey(new Key(owner,GuardianActionIdentity.cast(identity)));}
    /** Opt-in authority floor used by Hammer of Sol's actual lifecycle stream.
     * Client tick catch-up may be capped after a long frame while the server
     * already advanced. Never let that discard a real short carrier phase. */
    public static void observePublication(int owner,long identity,long publication){
        var e=require(owner,identity);if(publication<=e.latestPublication)return;
        if(inFrame){PENDING.add(e);e.pendingPublication=Math.max(e.pendingPublication,publication);return;}
        applyPublication(e,publication,localTime(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
    }
    private static void applyPublication(Entry e,long publication,double now){
        if(publication<=e.latestPublication)return;
        e.clock.observePublication(publication,now);
        e.latestPublication=publication;
    }
    private static Entry require(int owner,long identity){sync(Minecraft.getInstance().level);var value=CASTS.get(new Key(owner,GuardianActionIdentity.cast(identity)));if(value==null)throw new IllegalStateException("A source-published MC cast clock is required");return value;}
    /** Motion retains its own measured clock when its old world is disposed;
     * cleanup can freeze that last sample without looking up a new world/cast. */
    public static java.util.function.DoubleUnaryOperator elapsedProvider(int owner,long identity){
        var e=require(owner,identity);var actualLevel=level;
        return partial->Minecraft.getInstance().level==actualLevel?e.clock.elapsedTicks(localTime((float)partial)):e.clock.lastElapsedTicks();
    }
    public static java.util.function.DoubleUnaryOperator serverProvider(int owner,long identity){
        long start=require(owner,identity).clock.serverStart();
        var elapsed=elapsedProvider(owner,identity);
        return partial->start+elapsed.applyAsDouble(partial);
    }
    public static double elapsedTicks(int owner,long identity,float partial){return require(owner,identity).clock.elapsedTicks(localTime(partial));}
    public static double serverTicks(int owner,long identity,float partial){var e=require(owner,identity);return e.clock.serverStart()+e.clock.elapsedTicks(localTime(partial));}
    public static FrameTime frame(int owner,long identity,float partial){
        var e=require(owner,identity);double time=e.clock.elapsedTicks(localTime(partial));
        if(e.frame!=null&&e.frame.frame()==renderFrame)return e.frame;
        double seconds=e.clock.serverStart()/20.0+time/20.0;
        float delta=Double.isNaN(e.lastFrameSeconds)?0:(float)Math.max(0,seconds-e.lastFrameSeconds);
        e.lastFrameSeconds=seconds;return e.frame=new FrameTime(renderFrame,ordinal,time,seconds,delta);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void beginFrame(RenderFrameEvent.Pre event){
        sync(Minecraft.getInstance().level);if(level==null)return;renderFrame++;inFrame=false;
        double publicationTime=localTime(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        for(var e:PENDING){applyPublication(e,e.pendingPublication,publicationTime);e.pendingPublication=-1;}
        PENDING.clear();
        renderTime=localTime(event.getPartialTick().getGameTimeDeltaPartialTick(false));inFrame=true;

    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void endFrame(RenderFrameEvent.Post event){inFrame=false;}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){sync(null);}
    private NativeSkillClientClock(){}
}
