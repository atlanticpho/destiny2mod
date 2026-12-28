package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Runs the shared auxiliary's actual Work23 factory over pinned source data.
 * Two explicit owning clocks exercise START, age, END, restart and STOP.
 * No game world, framebuffer, audio device or alternate screen implementation. */
public final class NativeSolarSharedScreenClockChecks {
    private static int checks;
    private static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    private static void near(float actual,float expected,String message){check(Math.abs(actual-expected)<0.0001f,message+": "+actual);}
    private static class ClockHost implements NativeSolarWarlockMeleeAuxiliary.Host {
        final NativeSolarOriginalMath math;
        final int sequence,actor;
        long now;
        ClockHost(NativeSolarOriginalMath math,int sequence,int actor,float seconds){this.math=math;this.sequence=sequence;this.actor=actor;seconds(seconds);}
        void seconds(float actual){now=NativeSolarGrenadePhaseClock.toSourceTicks(actual);}
        @Override public long sourceNow(){return now;}
        @Override public int sequence(){return sequence;}
        @Override public int actorId(){return actor;}
        @Override public NativeSolarOriginalMath originalMath(){return math;}
        @Override public float[] cameraPoint(){return new float[]{0,0,0,1};}
        @Override public List<NativeSolarWork33.Pose> poses(int selector){return List.of(new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1}));}
        @Override public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
        @Override public NativeSolarGrenadeFactory.Resources resource(){throw new AssertionError("CPU screen clock check must not require a render resource factory");}
        @Override public NativeSolarMcSpace space(){throw new AssertionError("Explicit source-space camera/route require no Minecraft world");}
        @Override public int ownerViewClass(){return 0;}
        @Override public int ownerViewMask(){return 255;}
        @Override public int sourceWrapper(){return sequence;}
    }
    private static final class WellHost extends ClockHost {
        private final int screenRoute;
        private NativeSolarLightView.RoutedPose placement=new NativeSolarLightView.RoutedPose(0,0,null);
        WellHost(NativeSolarOriginalMath math,int screenRoute){super(math,0x80C3BDCA,31,0);this.screenRoute=screenRoute;}
        @Override public List<NativeSolarWork33.Pose> poses(int selector){
            throw new AssertionError("Well Work23 consulted a particle pose selector "+selector);
        }
        @Override public NativeSolarLightView.RoutedPose screenPlacement(int selector,int mode){
            check(selector==screenRoute&&mode==0,"Well Work23 uses its own screen route and third-person view");
            return placement;
        }
    }
    private static NativeSolarWorkClock.State sourceClock(JsonObject row,boolean indefinite){
        var raw=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("original_work").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
        var definition=new NativeSolarWorkClock.SourceDefinition(Byte.toUnsignedInt(raw.get(28)),raw.getInt(8),
            raw.getFloat(12),raw.getFloat(16),raw.getFloat(20),raw.getFloat(24));
        check(definition.kind()==23,"Actual screen Work required");
        var clock=new NativeSolarWorkClock.State(0);
        clock.started(NativeSolarWorkClock.start(definition,new NativeSolarWorkClock.SharedRandom(17),0,0,duration->duration));
        check((clock.remainingTicks==NativeSolarWorkClock.INDEFINITE)==indefinite,"Selected source clock type differs");
        return clock;
    }
    private static void wellScreenPlacement(NativeSolarSourceAssets assets,NativeSolarOriginalMath math)throws Exception {
        var key="well_bdca_auxiliary";
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,key);
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{1,0,0,1});
        int exercised=0;
        for(var value:assets.parameter(key).getAsJsonArray("works")){
            var row=value.getAsJsonObject();
            int index=row.get("work").getAsInt();
            if(!row.get("sequence").getAsString().equals("80C3BDCA")||(index!=1&&index!=7))continue;
            int selector=index==1?1:2;
            var host=new WellHost(math,selector);
            var auxiliary=new NativeSolarWarlockMeleeAuxiliary(host);
            var clock=sourceClock(row,false);
            var work=new NativeThermiteSourceTimeline.Work(index,23,List.of(),row);
            var cb=auxiliary.create(work,clock);
            if(index==1)host.placement=new NativeSolarLightView.RoutedPose(0,0,pose);
            cb.start08(index,clock,0);
            if(index==7){
                check(auxiliary.screens().isEmpty(),"A missing Well screen pose waits without allocating");
                cb.tick30(index,clock,.05f);
                check(auxiliary.screens().isEmpty(),"A missing pose stays pending across an update");
                host.placement=new NativeSolarLightView.RoutedPose(1,0,pose);
                cb.tick30(index,clock,.05f);
            }
            check(auxiliary.screens().size()==1,"Well screen starts once its routed pose exists");
            var screen=auxiliary.screens().getFirst();
            check(screen.source().originalRoute()==selector&&screen.clock()==clock,"Well screen retains source route and clock");
            cb.stop18(index,clock);
            check(screen.work().originalHandle()==-1&&auxiliary.screens().isEmpty(),"Well STOP releases the finite screen");
            host.placement=new NativeSolarLightView.RoutedPose(0,0,null);
            cb.start08(index,clock,0);
            cb.end10(index,clock);
            host.placement=new NativeSolarLightView.RoutedPose(0,0,pose);
            cb.tick30(index,clock,.05f);
            check(auxiliary.screens().isEmpty(),"A pose published after END cannot revive a pending Well screen");
            exercised++;
        }
        check(exercised==2,"Both source Well screen selectors were exercised");
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=2)throw new IllegalArgumentException("Actual assets directory and existing source math DLL required");
        Path root=Path.of(args[0]);
        ResourceProvider provider=location->{Path file=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file))):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);
        String parameter="arc_fists_model_linked_runtime_auxiliary";
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,parameter);
        JsonObject source=null;
        for(var raw:assets.parameter(parameter).getAsJsonArray("works")){
            var row=raw.getAsJsonObject();
            if(row.get("sequence").getAsString().equals("80C3D8AF")&&row.get("work").getAsInt()==0)source=row;
        }
        check(source!=null&&source.get("kind").getAsInt()==23&&source.get("offset").getAsInt()==2848,
            "Pinned D8AF Work0 source identity differs");
        var math=new NativeSolarOriginalMath(new NativeSolarFloatMath(Path.of(args[1]).toAbsolutePath()));
        wellScreenPlacement(assets,math);
        var first=new ClockHost(math,0x80C3D8AF,19,100.0f);
        var second=new ClockHost(math,0x80C3D8AF,27,700.0f);
        var auxiliary=new NativeSolarWarlockMeleeAuxiliary(first);
        var other=new NativeSolarWarlockMeleeAuxiliary(second);
        var clock=sourceClock(source,true);var otherClock=sourceClock(source,true);
        var definition=new NativeThermiteSourceTimeline.Work(0,23,List.of(),source);
        var callbacks=auxiliary.create(definition,clock);var otherCallbacks=other.create(definition,otherClock);
        callbacks.start08(0,clock,0);otherCallbacks.start08(0,otherClock,0);
        check(auxiliary.screens().size()==1&&other.screens().size()==1,"Actual shared screen factory did not allocate both source Works");
        var screen=auxiliary.screens().getFirst();var otherScreen=other.screens().getFirst();
        check(screen.source().sourceScreen()==Integer.parseUnsignedInt(source.get("tag").getAsString(),16)
            &&screen.clock()==clock&&screen.selectedActor()==19,"Actual screen data/clock/owner were substituted");
        check(screen.work().originalStartClock()==-1&&screen.work().originalHandle()>0,"Indefinite original clock was replaced with a fixed duration");
        near(screen.work().originalElapsed(clock),0,"Screen did not begin at its actual owning clock");
        first.seconds(101.25f);second.seconds(700.5f);
        near(screen.work().originalElapsed(clock),1.25f,"Shared auxiliary did not forward its advancing scene clock");
        near(otherScreen.work().originalElapsed(otherClock),.5f,"A different screen borrowed the first scene's clock");
        near(screen.work().originalElapsed(clock),1.25f,"Reading screen age advanced its owning scene");
        callbacks.end10(0,clock);
        check(auxiliary.released()&&auxiliary.screens().isEmpty()&&screen.work().originalHandle()==-1,"END did not release the actual screen pool/reference lease");
        check(!other.released()&&other.screens().size()==1,"END crossed to another owning scene");
        callbacks.end10(0,clock);check(auxiliary.released(),"Repeated END reactivated a released screen");
        first.seconds(112f);callbacks.start08(0,clock,0);
        screen=auxiliary.screens().getFirst();near(screen.work().originalElapsed(clock),0,"A new START retained the preceding episode's screen age");
        first.seconds(114.5f);near(screen.work().originalElapsed(clock),2.5f,"Restarted screen did not follow its own source clock");
        callbacks.stop18(0,clock);otherCallbacks.stop18(0,otherClock);
        check(auxiliary.released()&&other.released()&&auxiliary.screens().isEmpty()&&other.screens().isEmpty(),"STOP left an indefinite screen allocated");
        first.seconds(120);callbacks.tick30(0,clock,1);
        check(auxiliary.released()&&auxiliary.screens().isEmpty(),"An update after STOP restarted the screen");
        System.out.println("PASS: shared Work23 "+checks+" checks; Well screen routes and finite pose readiness; independent indefinite START/age/END/restart/STOP; MC=false GL=false");
    }
}
