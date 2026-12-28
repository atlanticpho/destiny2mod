package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.network.DaybreakFxPacket;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The sword actor starts its own 80C34D11 sequence. Group 1 owns the light,
 * while the sibling beam group has separate Work4 resources. */
final class NativeDaybreakHeldLight implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeAuxiliary.Host {
    private static final int SEQUENCE=0x80C34D11;
    private static final long STEP=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
    private static final NativeSolarObjectChannels.Snapshot CHANNELS=
            NativeSolarObjectChannels.writeOriginal(List.of());
    record Source(NativeThermiteSourceTimeline.Plan plan,NativeSolarWork33.Pose socket){}
    private final NativeSolarWork33.Pose socket;
    private final NativeDaybreakFxPresentation.Cast cast;
    private final NativeSolarGrenadeFactory.Resources resources;
    private final NativeThermiteSourceTimeline timeline;
    private final NativeSolarWarlockMeleeAuxiliary auxiliary;
    private NativeSolarSequenceOwner.Callbacks light;
    private List<NativeSolarWork33.Pose> poses=List.of();

    static Source prepare(NativeSolarSourceAssets assets)throws IOException{
        var definition=assets.parameter("daybreak_held_light");
        var attachment=definition.getAsJsonObject("socket");
        var transform=attachment.getAsJsonArray("rotation_position_scale");
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"daybreak_held_light");
        return new Source(new NativeThermiteSourceTimeline.Plan(definition.getAsJsonObject("timeline")),
                new NativeSolarWork33.Pose(transform.get(0).getAsFloat(),transform.get(1).getAsFloat(),
                    transform.get(2).getAsFloat(),transform.get(3).getAsFloat(),transform.get(4).getAsFloat(),
                    transform.get(5).getAsFloat(),transform.get(6).getAsFloat(),transform.get(7).getAsFloat()));
    }

    static boolean ownsSword(NativeDaybreakFxPresentation.Cast cast){
        return NativeDaybreakHeldOwner.ownsSword(cast.owner,cast.id.cast(),cast.renderPartial);
    }

    NativeDaybreakHeldLight(NativeDaybreakFxPresentation.Cast cast,NativeSolarGrenadeFactory.Resources resources,Source source){
        this.cast=cast;this.resources=resources;socket=source.socket();
        auxiliary=new NativeSolarWarlockMeleeAuxiliary(this);
        timeline=new NativeThermiteSourceTimeline(source.plan(),(int)cast.id.cast(),this);
        var activation=cast.event(DaybreakFxPacket.ACTIVATION,-1);
        float elapsed=activation==null?0f:(float)Math.max(0,cast.simulationTime-activation.serverTick()/20.);
        timeline.start(elapsed);
    }
    void updateSocket(){
        var held=NativeSkillHeldSourceCapture.current(cast.owner,DaybreakFxPacket.INVENTORY,NativeSkillMeshAssets.View.TP);
        if(held==null||NativeDaybreakHeldOwner.materialParent(cast.owner,held.cast(),cast.renderPartial)!=cast.id.cast()){
            poses=List.of();return;
        }
        var matrix=new Matrix4f().set(NativeHammerOfSolHeldSource.sourceModelToSourceWorld(held,cast.space));
        var q=matrix.getUnnormalizedRotation(new Quaternionf()).normalize();
        var p=matrix.getTranslation(new Vector3f());
        var model=new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, p.x,p.y,p.z,matrix.getScale(new Vector3f()).x);
        poses=List.of(NativeSolarSocketMath.compose(model,socket));
        if(light instanceof NativeSolarSequenceOwner.PoseCallbacks pending)pending.modelPosePublished();
    }
    void advance(){timeline.advance(STEP);}
    void close(){timeline.stopAll();}
    List<NativeSolarMcLightFrame.Input> lights(){return auxiliary.lights();}
    @Override public float scalar(int key){throw new IllegalArgumentException("Unbound Daybreak held sequence gate "+key);}
    @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
    @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(work.kind()==33){
            light=auxiliary.create(work,clock);light.start08(work.index(),clock,elapsed);
        }
    }
    @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock){
        if(w.kind()==33&&light!=null&&light.hasEnd10())light.end10(w.index(),clock);
    }
    @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock){
        if(w.kind()==33&&light!=null&&light.hasStop18())light.stop18(w.index(),clock);
    }
    @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float delta){
        if(w.kind()==33&&light!=null&&light.hasTick30())light.tick30(w.index(),clock,delta);
    }
    @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,boolean hidden){
        if(w.kind()==33&&light!=null&&light.hasVisibility48())light.visibility48(w.index(),clock,hidden);
    }
    @Override public void completed(){}
    @Override public NativeSolarGrenadeFactory.Resources resource(){return resources;}
    @Override public int sequence(){return SEQUENCE;}
    @Override public int actorId(){return 0;}
    @Override public long sourceNow(){return cast.sourceNow();}
    @Override public List<NativeSolarWork33.Pose> poses(int selector){return selector==0?poses:List.of();}
    @Override public NativeSolarObjectChannels.Snapshot channels(){return CHANNELS;}
    @Override public NativeSolarMcSpace space(){return cast.space;}
    @Override public int ownerViewClass(){return 0;}
    @Override public int ownerViewMask(){return 255;}
    @Override public int sourceWrapper(){return 0x80A5AA11;}
}
