package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket;
import com.atlanticpho.destiny2mod.network.ChaosReachBeamStartPacket;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Runs the body Works owned by the active middle phase of either Arc Warlock super. */
public final class NativeArcWarlockBodyEffect implements NativeThermiteSourceTimeline.Host {
    private static final long SOURCE_STEP=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
    private static final Map<Long,NativeArcWarlockBodyEffect> casts=new HashMap<>();
    private static final Map<Integer,BeamPhase> beams=new HashMap<>();
    private static final class BeamPhase {
        final AbstractClientPlayer owner;
        final NativeSkillCastClock clock;
        final boolean liveActivation;
        ChaosReachBeamStartPacket frame;
        final java.util.ArrayList<Long> damageTicks=new java.util.ArrayList<>();
        void observe(ChaosReachBeamStartPacket packet){
            frame=packet;
            for(long tick:packet.damageTicks())if(damageTicks.isEmpty()||damageTicks.getLast()<tick)damageTicks.add(tick);
        }
        BeamPhase(AbstractClientPlayer owner,ChaosReachBeamStartPacket frame,double now){
            this.owner=owner;observe(frame);
            clock=new NativeSkillCastClock(frame.rayTick(),frame.sampledTick(),now);
            liveActivation=frame.rayTick()==frame.sampledTick();
        }
    }
    static void beamFrame(ChaosReachBeamStartPacket frame){
        var level=Minecraft.getInstance().level;
        if(level==null||!(level.getEntity(frame.actorId()) instanceof AbstractClientPlayer owner)||!owner.isAlive())return;
        var previous=beams.get(frame.actorId());
        double now=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        if(previous!=null&&previous.owner==owner&&previous.frame.castIdentity()==frame.castIdentity()){
            if(previous.frame.sampledTick()>frame.sampledTick())return;
            previous.observe(frame);previous.clock.observePublication(frame.sampledTick(),now);
        }else beams.put(frame.actorId(),new BeamPhase(owner,frame,now));
    }
    /** Source programs are decoded only in resource preparation. Optional global
     * and parent modifiers have no producer in MC: use their authored unbound
     * values, not a guessed activity bonus. */
    static final class BeamProfile {
        final byte[] widthCode;
        final List<NativeSolarNamedGraph.Vec4> widthConstants;
        final NativeParameterInterpolation.Spec interpolation;
        final float[] initial;
        final float widthModifier,modifierInitial,modifierLifetime;
        BeamProfile(JsonObject data){
            var width=data.getAsJsonObject("width");
            widthCode=java.util.HexFormat.of().parseHex(width.get("code").getAsString());
            widthConstants=constants(width);
            var modifier=data.getAsJsonObject("width_modifier");
            float[][] actual={vector(data.get("external_width_initial").getAsFloat()),vector(data.get("parent_width_initial").getAsFloat())};
            widthModifier=NativeSolarGraphExpressions.evaluate(java.util.HexFormat.of().parseHex(modifier.get("bytecode").getAsString()),constants(modifier),i->actual[i])[0];
            modifierInitial=data.get("modifier_initial").getAsFloat();modifierLifetime=data.get("modifier_lifetime").getAsFloat();
            interpolation=new NativeParameterInterpolation.Spec(data.getAsJsonObject("interpolation"));
            var row=data.getAsJsonArray("interpolation_initial");initial=new float[4];
            for(int i=0;i<4;i++)initial[i]=row.get(i).getAsFloat();
        }
        private static List<NativeSolarNamedGraph.Vec4> constants(JsonObject data){
            var result=new java.util.ArrayList<NativeSolarNamedGraph.Vec4>();
            for(var value:data.getAsJsonArray("constants")){
                var row=value.getAsJsonArray();float[] v=new float[4];
                for(int i=0;i<4;i++)v[i]=row.get(i).getAsFloat();
                result.add(NativeSolarGraphExpressions.raw(v));
            }
            return List.copyOf(result);
        }
        float width(float energy){
            float[][] inputs={vector(Math.clamp(1-energy,0,1)),vector(widthModifier)};
            return NativeSolarGraphExpressions.evaluate(widthCode,widthConstants,i->inputs[i])[0];
        }
    }
    private static float[] vector(float value){return new float[]{value,value,value,value};}
    private static final Map<Integer,String> BEAM_CHANNELS=Map.of(
            0x3F0AA68D,"3F0AA68D",0x5033FF29,"5033FF29",0x38A800CB,"38A800CB",
            0xA6FAFA1A,"A6FAFA1A",0x78401F5E,"78401F5E",0x8B399753,"8B399753");
    /** Bounded-linear mode 2 of 80C36179:17, driven by the discharge child's active getter. */
    record DischargeProfile(float initial,float rise,float fall){
        DischargeProfile(JsonObject source){
            this(source.getAsJsonArray("initial").get(0).getAsFloat(),source.get("rise").getAsFloat(),source.get("fall").getAsFloat());
            if(source.get("mode").getAsInt()!=2)throw new IllegalArgumentException("Expected bounded-linear discharge charge");
        }
        float value(float from,boolean on,double elapsedTicks){
            float seconds=(float)(elapsedTicks/20);
            return on?Math.min(1,from+rise*seconds):Math.max(0,from-fall*seconds);
        }
    }
    static final class DischargeCursor {
        final DischargeProfile profile;
        private int edgesApplied,lastEdge;
        private float atEdge,value;
        DischargeCursor(DischargeProfile profile){this.profile=profile;atEdge=profile.initial();}
        void sample(List<Integer> edges,double tick){
            while(edgesApplied<edges.size()&&edges.get(edgesApplied)<=tick){
                int next=edges.get(edgesApplied);
                atEdge=profile.value(atEdge,active(),next-lastEdge);
                lastEdge=next;edgesApplied++;
            }
            value=profile.value(atEdge,active(),tick-lastEdge);
        }
        boolean active(){return (edgesApplied&1)!=0;}
        float value(){return value;}
    }

    record StormPhase(AbstractClientPlayer owner,long cast,NativeSkillCastClock clock,boolean liveActivation,
                              java.util.ArrayList<Integer> dischargeEdges,int targetId,NativeStormtranceLinks links){
        boolean discharging(){return (dischargeEdges.size()&1)!=0;}
    }
    private static final Map<Integer,StormPhase> sustained=new HashMap<>();
    public record DischargeAim(net.minecraft.world.phys.Vec3 direction,boolean hit){}
    public static DischargeAim dischargeAim(net.minecraft.world.entity.player.Player owner,float partial,float holdSeconds){
        var phase=sustained.get(owner.getId());
        if(phase==null||phase.owner()!=owner)return new DischargeAim(owner.getViewVector(partial),false);
        return new DischargeAim(phase.links().direction(phase.owner(),partial,holdSeconds),phase.targetId()>=0);
    }
    static StormPhase stormForAction(AbstractClientPlayer owner,long cast){
        var phase=sustained.get(owner.getId());
        return phase!=null&&phase.owner()==owner&&com.atlanticpho.destiny2mod.network.GuardianActionIdentity.cast(phase.cast())==cast?phase:null;
    }
    private static long observation;
    static void stormPhase(AbstractClientPlayer owner,NativeArcAbilityAudioPacket packet){
        var phase=sustained.get(owner.getId());
        if(packet.phase()==NativeArcAbilityAudioPacket.SUSTAIN&&owner.isAlive()&&!owner.isRemoved()){
            double now=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
            if(phase!=null&&phase.owner()==owner&&phase.cast()==packet.castId()){
                phase.clock().observePublication(packet.publishedTick(),now);
                var history=packet.dischargeEdges();
                if(history.size()>phase.dischargeEdges().size())
                    phase.dischargeEdges().addAll(history.subList(phase.dischargeEdges().size(),history.size()));
            }else{
                var clock=new NativeSkillCastClock(packet.serverTick(),packet.publishedTick(),now);
                sustained.put(owner.getId(),new StormPhase(owner,packet.castId(),clock,packet.serverTick()==packet.publishedTick(),
                        new java.util.ArrayList<>(packet.dischargeEdges()),-1,new NativeStormtranceLinks()));
                if(phase!=null)phase.links().stop();
            }
        }else if(phase!=null&&phase.owner()==owner&&phase.cast()==packet.castId()
                &&(packet.phase()>=NativeArcAbilityAudioPacket.DISCHARGE_ON)){
            phase.links().strike(packet);
            boolean active=packet.phase()!=NativeArcAbilityAudioPacket.DISCHARGE_OFF;
            if(phase.discharging()!=active)phase.dischargeEdges().add(Math.toIntExact(packet.serverTick()-phase.clock().serverStart()));
            sustained.put(owner.getId(),new StormPhase(owner,phase.cast(),phase.clock(),phase.liveActivation(),
                    phase.dischargeEdges(),packet.targetId(),phase.links()));
        }else if(phase!=null&&phase.owner()==owner&&
                 (packet.phase()==NativeArcAbilityAudioPacket.START&&phase.cast()!=packet.castId()
                 ||(packet.phase()==NativeArcAbilityAudioPacket.END||packet.phase()==NativeArcAbilityAudioPacket.STOP)&&phase.cast()==packet.castId())){
            phase.links().stop();
            sustained.remove(owner.getId());
        }
    }
    static void prune(net.minecraft.client.multiplayer.ClientLevel level){
        if(!sustained.isEmpty())sustained.values().removeIf(phase->{
            if(phase.owner().level()==level&&phase.owner().isAlive()&&!phase.owner().isRemoved())return false;
            phase.links().stop();return true;
        });
        beams.values().removeIf(phase->phase.owner.level()!=level||!phase.owner.isAlive()
                ||!NativeChaosReachMotion.active(phase.owner.getId(),phase.frame.castIdentity(),0));
    }

    private final AbstractClientPlayer owner;
    private final long paid;
    private final NativeArcGrenadeParticles particles;
    private final NativeThermiteSourceTimeline timeline;
    private long sourceTime,lastObservation;
    private final NativeArcGrenadePhases.Definition definition;
    private final Map<Integer,BodyWork> bodyWorks=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> lights=new HashMap<>();
    private NativeFistsBodyMaterialStack.Unit bodyMaterial;
    private Map<String,float[]> bodyMaterialInputs;
    private NativeChaosReachMotion.Session chaosBodyOwner;
    private NativeArcGrenadeSurface surface;
    private final List<NativeArcGrenadePhases.Phase> surfaceChildren=new java.util.ArrayList<>();
    private boolean bodyDrawn,released=true,timelineStarted,recovering;
    private final boolean liveActivation;
    private BeamPhase beam;
    private BeamProfile beamProfile;
    private StormPhase storm;
    private DischargeCursor charge;
    private float[] modifierValue,modifierVelocity;

    private static final class BodyWork {
        final NativeSolarWorkClock.State clock;
        NativeSolarSequenceOwner.Callbacks callback;
        boolean visible=true;
        BodyWork(NativeSolarWorkClock.State clock){this.clock=clock;}
    }

    private NativeArcWarlockBodyEffect(AbstractClientPlayer owner,long paid,
            NativeArcGrenadePhases.Definition definition,NativeSolarGrenadeFactory.Resources resources,boolean liveActivation,
            NativeArcGrenadePhases.Definitions definitions) {
        this.owner=owner;
        this.definition=definition;
        this.paid=paid;
        this.liveActivation=liveActivation;
        particles=new NativeArcGrenadeParticles(owner,paid,null,owner.position(),resources,definition,0);
        particles.recipient(owner,0,-1);
        timeline=new NativeThermiteSourceTimeline(definition.plan(),(int)(paid^definition.sequence()),this);
        var surfaceRequests=definitions.surfaceRequests.get(definition.sequence());
        if(surfaceRequests!=null)surface=new NativeArcGrenadeSurface(owner,NativeChaosReachMotion.INVENTORY,paid,
                definition,particles,timeline,this,surfaceChildren,surfaceRequests,definitions.surfaceSounds,null);
    }

    static boolean refresh(NativeArcGrenadePhases.Definitions definitions,NativeSolarGrenadeFactory.Resources resources,float partial) {
        var mc=Minecraft.getInstance();
        if(resources==null||mc.level==null) {clear();return false;}
        observation++;
        boolean hasDraw=false;
        if(definitions.chaosChest!=null)for(var state:NativeChaosReachMotion.releasedCasts()){
            if(!(mc.level.getEntity(state.ownerId()) instanceof AbstractClientPlayer owner)||!owner.isAlive()||owner.isRemoved())continue;
            double age=state.ageTicks(partial);
            if(age>=0)hasDraw|=observeCast(owner,state.paidCast(),definitions.chaosChest,resources,age,partial,false,null,null,null,state);
        }
        for(var phase:beams.values()){
            if(phase.owner.level()!=mc.level||!NativeChaosReachMotion.active(phase.owner.getId(),phase.frame.castIdentity(),partial))continue;
            double age=phase.clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial));
            hasDraw|=observeCast(phase.owner,phase.frame.castIdentity(),definitions.chaosMain,resources,age,partial,
                    phase.liveActivation,phase,definitions.beamInputs,null,null);
        }
        if(definitions.stormBody!=null&&!sustained.isEmpty()){
            double now=NativeSkillClientClock.eventOrdinal(partial);
            for(var state:sustained.values()){
                var owner=state.owner();
                if(owner.level()==mc.level&&owner.isAlive()&&!owner.isRemoved()){
                    state.links().frame(owner,state.cast(),partial);
                    double age=state.clock().elapsedTicks(now);
                    hasDraw|=observeCast(owner,state.cast(),definitions.stormBody,resources,age,partial,false,null,null,state,null);
                    hasDraw|=observeCast(owner,state.cast(),definitions.stormPalms,resources,age,partial,state.liveActivation());
                }
            }
        }
        for(var it=casts.values().iterator();it.hasNext();){
            var effect=it.next();
            if(effect.lastObservation!=observation){effect.close();it.remove();}
        }
        return hasDraw;
    }

    private static boolean observeCast(AbstractClientPlayer owner,long paid,NativeArcGrenadePhases.Definition definition,
            NativeSolarGrenadeFactory.Resources resources,double age,float partial,boolean liveActivation){
        return observeCast(owner,paid,definition,resources,age,partial,liveActivation,null,null,null,null);
    }
    private static boolean observeCast(AbstractClientPlayer owner,long paid,NativeArcGrenadePhases.Definition definition,
            NativeSolarGrenadeFactory.Resources resources,double age,float partial,boolean liveActivation,BeamPhase beam,BeamProfile beamProfile,
            StormPhase storm,NativeChaosReachMotion.Session chaosBodyOwner){
        long key=((long)owner.getId()<<32)|Integer.toUnsignedLong(definition.sequence());
        var effect=casts.get(key);
        if(effect==null||effect.owner!=owner||effect.paid!=paid||effect.definition!=definition){
            if(effect!=null)effect.close();
            effect=new NativeArcWarlockBodyEffect(owner,paid,definition,resources,liveActivation,NativeArcGrenadePhases.currentDefinitions());
            if(storm!=null){
                effect.particles.bindDynamicScalars(Map.of(0xAA44923D,"AA44923D",0x4CB26149,"4CB26149",0xDA025F51,"DA025F51"));
                effect.charge=new DischargeCursor(NativeArcGrenadePhases.currentDefinitions().stormCharge);
            }
            if(beam!=null){
                effect.beamProfile=beamProfile;effect.modifierValue=beamProfile.initial.clone();effect.modifierVelocity=new float[4];
                effect.particles.bindDynamicScalars(BEAM_CHANNELS);
            }
            casts.put(key,effect);
        }
        effect.beam=beam;
        effect.storm=storm;
        effect.chaosBodyOwner=chaosBodyOwner;
        if(storm!=null){
            effect.particles.scalar("4CB26149",storm.targetId()>=0?1:0);
        }
        var mc=Minecraft.getInstance();
        effect.lastObservation=observation;
        effect.bodyDrawn=(owner!=mc.getCameraEntity()||!mc.options.getCameraType().isFirstPerson())
                &&NativeSolarMcSockets.matchesCurrentDraw(owner,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.CHEST);
        effect.particles.particleViewAvailable=effect.bodyDrawn;
        effect.observe(age,partial);
        return effect.hasFrame();
    }
    static void collect(List<NativeArcGrenadeParticles> result) {
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        for(var effect:casts.values()){
            if(effect.hasFrame())result.add(effect.particles);
            for(var child:effect.surfaceChildren)child.collect(partial,result);
        }
    }

    private boolean hasFrame(){return bodyDrawn&&!particles.batch.empty()||particles.auxiliary!=null&&particles.auxiliary.hasLive()||!surfaceChildren.isEmpty();}

    static void retainOwners(Set<NativeSolarGrenadeOwner.Identity> retained) {
        for(var effect:casts.values())retained.add(effect.particles.identity());
    }

    private void observe(double ageTicks,float partial){
        // Keep cast and time across camera changes. Only a captured third-person
        // chest may start a Work or submit it in the current view.
        particles.renderFrame(partial);
        if(beam!=null){
            particles.beamEndpoint(beam.frame.endpoint(),beam.frame.direction());
            beamInputs(sourceTime,0);
        }
        long now=NativeSolarGrenadePhaseClock.toSourceTicks((float)(ageTicks/20));
        if(storm!=null)stormInputs(sourceTime);
        if(!timelineStarted){recovering=!liveActivation;timelineStarted=true;timeline.start(0);}
        if(surface!=null)surface.dispatch();
        // Recover the original clocks at 60 Hz. A tracking snapshot resumes
        // current Works without replaying past bursts; a live activation keeps
        // short Work births even if their end falls before this world's draw.
        while(sourceTime+SOURCE_STEP<=now){
            for(var it=surfaceChildren.iterator();it.hasNext();){
                var child=it.next();child.advance(SOURCE_STEP);child.advanceAudio(NativeSolarWorkClock.ticksToSeconds(SOURCE_STEP));
                if(child.finished()){child.close();it.remove();}
            }
            sourceTime+=SOURCE_STEP;
            particles.time(sourceTime);
            if(beam!=null)beamInputs(sourceTime,NativeSolarWorkClock.ticksToSeconds(SOURCE_STEP));
            if(storm!=null)stormInputs(sourceTime);
            timeline.advance(SOURCE_STEP);
            if(surface!=null){surface.dispatch();surface.frame();}
        }
        recovering=false;
        if(bodyDrawn)for(var entry:bodyWorks.entrySet()){
            var body=entry.getValue();
            if(body.callback!=null)continue;
            int index=entry.getKey();
            var clock=body.clock;
            body.callback=particles.start(index,clock);
            float remaining=NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);
            body.callback.start08(index,clock,Math.max(0,clock.selectedDuration-remaining));
            if(body.callback.hasVisibility48())body.callback.visibility48(index,clock,body.visible);
        }
    }

    private void stormInputs(long sourceTick){
        double tick=NativeSolarWorkClock.ticksToSeconds(sourceTick)*20d;
        charge.sample(storm.dischargeEdges(),tick);
        particles.scalar("AA44923D",charge.active()?1:0);
        particles.scalar("DA025F51",charge.value());
    }

    private void beamInputs(long at,float dt){
        var frame=beam.frame;
        double tick=frame.rayTick()+NativeSolarWorkClock.ticksToSeconds(at)*20d;
        float target=beamProfile.modifierInitial;
        var history=beam.damageTicks;
        int index=java.util.Collections.binarySearch(history,(long)Math.floor(tick));
        if(index<0)index=-index-2;
        if(index>=0&&tick-history.get(index)<beamProfile.modifierLifetime*20d)target=1;
        if(dt>0){
            var state=NativeParameterInterpolation.step(beamProfile.interpolation,modifierValue,vector(target),dt,modifierVelocity);
            modifierValue=state.value();modifierVelocity=state.velocity();
        }
        particles.scalar("A6FAFA1A",target);particles.scalar("78401F5E",modifierValue[0]);
        particles.scalar("5033FF29",frame.energyFraction());particles.scalar("3F0AA68D",beamProfile.width(frame.energyFraction()));
        particles.scalar("38A800CB",(float)(frame.direction().length()*com.atlanticpho.destiny2mod.ability.NativeSkillMetric.SOURCE_UNITS_PER_BLOCK));
        particles.scalar("8B399753",released?2:0);
    }

    private void close(){
        released=false;
        timeline.stopAll();
        if(surface!=null)surface.close();
        NativeArcGrenadePhases.releaseSurfaceChildren(owner,surfaceChildren);
        particles.close();
    }
    static void clear(){
        for(var effect:casts.values())effect.close();
        casts.clear();
        beams.clear();
        for(var state:sustained.values())state.links().stop();
        sustained.clear();
    }
    public float scalar(int key){
        if(key==0x8B399753)return released?2:0;
        if(storm!=null&&key==0xDA025F51)return charge.value();
        var initial=definition.named().get(Integer.toHexString(key).toUpperCase(java.util.Locale.ROOT));
        if(initial!=null)return initial;
        throw new IllegalArgumentException("Unknown Arc Warlock body input "+Integer.toHexString(key));
    }
    public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
    /** Actor-space inputs belong to the current posed player. The two Warlock
     * overlays use the MC remaining-super fraction for the native 2E05:8 value.
     * 4CB26149 is the same parent import the particles see for this cast. */
    private Map<String,float[]> sampleBodyMaterial(){
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        var position=particles.space.positionFromMc(owner.getPosition(partial));
        var direction=particles.space.directionFromMc(owner.getViewVector(partial));
        var root=bodyMaterialInputs.get("A7A7FE43");
        root[0]=(float)position.x;root[1]=(float)position.y;root[2]=(float)position.z;root[3]=1;
        var aim=bodyMaterialInputs.get("98553192");
        aim[0]=(float)direction.x;aim[1]=(float)direction.y;aim[2]=(float)direction.z;
        java.util.Arrays.fill(bodyMaterialInputs.get("B2EBA402"),owner.isCrouching()?1:0);
        float energy=storm==null?chaosBodyOwner.remainingFraction()
                :com.atlanticpho.destiny2mod.client.SuperClient.remaining(owner)/(float)com.atlanticpho.destiny2mod.ability.ArcClassAbilities.DURATION;
        java.util.Arrays.fill(bodyMaterialInputs.get("5033FF29"),energy);
        var input=particles.channels().originalOp92(0x4CB26149);
        var target=bodyMaterialInputs.get("4CB26149");
        target[0]=Float.intBitsToFloat(input.xBits());target[1]=Float.intBitsToFloat(input.yBits());
        target[2]=Float.intBitsToFloat(input.zBits());target[3]=Float.intBitsToFloat(input.wBits());
        return bodyMaterialInputs;
    }
    public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(definition.timingOnly().contains(work.index()))return;
        if(work.kind()==5){
            var source=particles.resources.assets().arcBodyMaterial(definition.sequence(),work.index());
            if(bodyMaterialInputs==null){
                bodyMaterialInputs=new HashMap<>();
                for(String key:source.requiredKeys())bodyMaterialInputs.put(key,new float[4]);
            }
            bodyMaterial=new NativeFistsBodyMaterialStack.Unit(paid,source);
            var target=new NativeFistsBodyMaterialStack.Target(owner,owner,particles.space,
                    "Warlock:"+paid,Integer.toHexString(source.sequence())+"/Work"+work.index(),source.origin(),false);
            bodyMaterial.start(target,clock,this::sampleBodyMaterial);
            return;
        }
        if(work.kind()==30){
            // A late tracking snapshot must not raycast today's position for a
            // request that belonged to the original activation frame.
            if(recovering)return;
            var callback=surface.callbacks(work,clock);
            lights.put(work.index(),callback);callback.start08(work.index(),clock,elapsed);
            return;
        }
        if(definition.auxiliaryWorks().contains(work.index())){
            var light=particles.auxiliary.create(work,clock);
            lights.put(work.index(),light);
            light.start08(work.index(),clock,elapsed);
            return;
        }
        var body=new BodyWork(clock);
        bodyWorks.put(work.index(),body);
        // Birth is a Work callback, not a scan of Works left active after the
        // frame. A 0.0001 s Work can end in this update and still owns a tail.
        if(bodyDrawn&&!recovering){
            body.callback=particles.start(work.index(),clock);
            body.callback.start08(work.index(),clock,elapsed);
        }
    }
    public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        finish(work,clock,false);
    }
    public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        finish(work,clock,true);
    }
    private void finish(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean stopped){
        int index=work.index();
        if(work.kind()==5&&!definition.timingOnly().contains(index)){
            bodyMaterial.end(stopped?"source Work stopped":"source Work ended");
            bodyMaterial=null;
            return;
        }
        var body=bodyWorks.remove(index);
        var callback=body==null?lights.remove(index):body.callback;
        if(callback==null)return;
        if(stopped){if(callback.hasStop18())callback.stop18(index,clock);}
        else if(callback.hasEnd10())callback.end10(index,clock);
        if(body!=null)particles.stop(index);
    }
    public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){
        int index=work.index();
        var body=bodyWorks.get(index);
        var callback=body==null?lights.get(index):body.callback;
        if(callback!=null&&callback.hasTick30())callback.tick30(index,clock,dt);
    }
    public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean value){
        int index=work.index();
        var body=bodyWorks.get(index);
        if(body!=null)body.visible=value;
        var callback=body==null?lights.get(index):body.callback;
        if(callback!=null&&callback.hasVisibility48())callback.visibility48(index,clock,value);
    }
    public void completed(){}
}
