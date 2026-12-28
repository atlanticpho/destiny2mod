package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.nio.*;
import java.util.*;

/** The two actual D91E05 Work23 instances. No borrowed light/flare layers. */
final class NativeHammerStrikeAuxiliary implements NativeSolarLightView.Routes {
    private static NativeSolarSourceAssets catalog;
    static void retireResources(){catalog=null;DEFINITIONS.clear();}
    private static Map<Integer,NativeSolarWork23.Definition> DEFINITIONS=new LinkedHashMap<>();
    private static int nextHandle=1;
    static java.util.Collection<NativeSolarWork23.Definition> screenDefinitions(NativeSolarSourceAssets assets)throws IOException{if(catalog!=assets){var nextDefinitions=new LinkedHashMap<Integer,NativeSolarWork23.Definition>();
        for(var v:assets.parameter("hammer_strike_auxiliary").getAsJsonArray("works")){var r=v.getAsJsonObject();int seq=Integer.parseUnsignedInt(r.get("sequence").getAsString(),16),index=r.get("work").getAsInt();nextDefinitions.put(index,NativeSolarWork23.Definition.read(seq,index,r.get("offset").getAsInt(),Integer.parseUnsignedInt(r.get("tag").getAsString(),16),r));}
        DEFINITIONS=nextDefinitions;nextHandle=1;catalog=assets;}return DEFINITIONS.values();}
    private static final class Screen {final int handle=nextHandle++;final NativeSolarWork23.Definition definition;final NativeSolarWorkClock.State clock;NativeSolarWork23 state;boolean allocated,started,wanted;Screen(NativeSolarWork23.Definition d,NativeSolarWorkClock.State c){definition=d;clock=c;}}
    private final NativeHammerStrikePresentation.Phase phase;
    private final Map<Integer,Screen> screens=new LinkedHashMap<>();
    private final NativeSolarWork23.OwnerReferences references=new NativeSolarWork23.OwnerReferences(0,()->false,()->{},()->{});
    NativeHammerStrikeAuxiliary(NativeHammerStrikePresentation.Phase phase){this.phase=phase;}
    NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var entry=new Screen(Objects.requireNonNull(DEFINITIONS.get(work.index())),clock);screens.put(work.index(),entry);var scene=new NativeSolarWork23.Scene(){@Override public boolean originalScreenType(int tag){return tag==entry.definition.sourceScreen();}@Override public float[] cameraPoint(){var p=phase.cast.space().positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new float[]{(float)p.x,(float)p.y,(float)p.z,1};}@Override public double currentSeconds(){return phase.cast.simulationTime;}@Override public float[] routePoint(int selector){return phase.poses(selector).getFirst().positionScale();}@Override public int allocate(NativeSolarWork23.Definition d,float duration,int owner,int index){entry.allocated=true;return entry.handle;}@Override public void release(int handle){entry.allocated=false;}@Override public int sequenceOwner(){return phase.actorId;}};entry.state=new NativeSolarWork23(entry.definition,scene,references,phase.cast.resource().originalMath());var cb=entry.state.callbacks();return new NativeSolarSequenceOwner.Callbacks(cb.hasDuration00()?cb::duration00:null,(i,c,t)->{entry.wanted=true;start(entry,cb,i,c,t);},(i,c)->{entry.wanted=false;if(entry.started&&cb.hasEnd10())cb.end10(i,c);entry.started=false;},(i,c)->{entry.wanted=false;if(entry.started&&cb.hasStop18())cb.stop18(i,c);entry.started=false;},(i,c,dt)->{start(entry,cb,i,c,Math.max(0,c.selectedDuration-NativeSolarWorkClock.ticksToSeconds(c.remainingTicks)));if(entry.started&&cb.hasTick30()&&!phase.poses(0).isEmpty())cb.tick30(i,c,dt);},(i,c,v)->{if(entry.started&&cb.hasVisibility48())cb.visibility48(i,c,v);});}
    private void start(Screen s,NativeSolarSequenceOwner.Callbacks cb,int i,NativeSolarWorkClock.State clock,float elapsed){if(s.wanted&&!s.started&&!phase.poses(0).isEmpty()){cb.start08(i,clock,elapsed);s.started=true;}}
    @Override public NativeSolarLightView.RoutedPose resolve(int selector,int mode){var poses=phase.poses(selector);return poses.isEmpty()?new NativeSolarLightView.RoutedPose(0,0,null):new NativeSolarLightView.RoutedPose(1,0,poses.getFirst());}
    boolean released(){return screens.values().stream().noneMatch(s->s.allocated);}
    void screens(List<NativeSolarMcScreenFrame.Input> out){if(screens.isEmpty()||phase.poses(0).isEmpty())return;for(var s:screens.values())if(s.allocated)out.add(new NativeSolarMcScreenFrame.Input(s.handle,s.definition,s.clock.selectedDuration,s.state,s.clock,phase.channels(),phase.actorId,this));}
}
