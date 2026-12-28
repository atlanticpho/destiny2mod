package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.ArcExpansionRules;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.PulseGrenadeEntity;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket;
import com.atlanticpho.destiny2mod.network.VoidGrenadeHand;
import com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage;
import com.atlanticpho.destiny2mod.network.BallLightningWavePacket;
import com.atlanticpho.destiny2mod.network.ChainLightningHitPacket;
import com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.*;
import com.atlanticpho.destiny2mod.network.ArcAspectEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Source schedules driven by the actual MC projectile lifetime or its paid contact. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeArcGrenadePhases {
    private static final float[] LOCAL_FORWARD={1,0,0,0};
    private enum Role { STASIS_EVENT, STASIS_SHROUD, STASIS_SHARD, STASIS_LANCE, STASIS_BOLT_HIT, STASIS_BODY, CRYSTAL, ACTION_FX, CRACKSHOT, SUNSPOT, HELLION, FIRESPRITE, ASPECT, SOUL_ARRIVE, SOUL_DRAIN, SOUL_END, SOUL_LINK, SOUL_MARK, SOUL_TARGET, SIPHON_LINK, GUARD_HANDS, GUARD_CAST, GUARD_HIT, GUARD_BODY, GUARD_END, GUARD_WAVE, SIPHON, SIPHON_VIEW, SOUL_APPEAR, SOUL_SPARK, SOUL_EXIT, SOUL_FADE, SOUL_WAIT, SOUL_FLIGHT, SOUL_CAST, AXE_STATE, AXE_EQUIP, AXE_EFFECT, AXE_AIR, AXE_RELEASE, AXE_CLASH, AXE_HELD, WARD_BASE, WARP_TAP, WARP_FULL, VOID_TRAP, VOID_BASH, VOID_SPIKE_VIEW, VOID_HAND, VOID_HIT, VOID_STEP, VOID_TIP, VOID_EDGE, VOID_FIELD, VOID_END, FLIGHT, GROUNDED_DEPLOYMENT, CONTACT, CHILD, IMPACT_CHILD, CONTACT_MAIN, SOURCE_CHILD, DETONATION, RECIPIENT, RECIPIENT_BODY, PULSE_RECIPIENT, FLASH_RECIPIENT, FLASH_RECIPIENT_PARTICLES, PROJECTION_CHILD, SURFACE_CHILD, SPATIAL_RECIPIENT, CHILD_TERMINAL, WAVE_START, WAVE_REPEAT, PAID_BODY, COMMITTED, CHAIN_PRIMARY, CHAIN_SECONDARY, CHAIN_BEAM, STORM_PRIMARY_ARC, STORM_CHAIN_ARC, ROAMING_BODY, CHAOS_BEAM, STORM_PALMS, CHAOS_MAIN, SUPER_TERMINAL }
    record Key(long inventory,Role role,int wrapper){Key(long inventory,Role role){this(inventory,role,0);}}
    record FlightClock(float minimum,float maximum,boolean retain_at_attachment){
        float elapsed(Entity carrier,long sourceTick){
            long start,birth;
            if(carrier instanceof PulseGrenadeEntity visual){start=visual.firstSupportTick();birth=visual.birthTick();}
            else{var projectile=(GuardianSkillProjectileEntity)carrier;start=projectile.restStartTick();birth=projectile.birthGameTime();}
            return start<0?-1f:Math.max(0,NativeSolarWorkClock.ticksToSeconds(sourceTick)-(start-birth)/20f);
        }
    }
    record FlashQuery(float radius,NativeThundercrashEffects.ContactCurve distance,NativeThundercrashEffects.ContactCurve angle,
                      NativeFistsAllocationLifetime.Definition timer,float parentValue,float unboundTargetValue){
        static FlashQuery read(com.google.gson.JsonObject data){
            return new FlashQuery(data.get("radius").getAsFloat(),curve(data.getAsJsonObject("distance")),data.has("angle")?curve(data.getAsJsonObject("angle")):null,
                    new NativeFistsAllocationLifetime.Definition(data.getAsJsonObject("timer")),data.get("parent_value").getAsFloat(),data.get("unbound_target_value").getAsFloat());
        }
        private static NativeThundercrashEffects.ContactCurve curve(com.google.gson.JsonObject data){
            var values=new ArrayList<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4>();
            for(var entry:data.getAsJsonArray("constants")){
                var v=entry.getAsJsonArray();
                values.add(constant(v));
            }
            return new NativeThundercrashEffects.ContactCurve(HexFormat.of().parseHex(data.get("code").getAsString()),List.copyOf(values),new int[0]);
        }
        long lifetime(boolean guardian){
            float duration=timer.duration(key->{
                float value=switch(key){
                    case "4A1485CB" -> parentValue;
                    case "E0862153" -> guardian?1f:unboundTargetValue;
                    default -> throw new IllegalArgumentException("Unknown Flashbang recipient timer input "+key);
                };
                return new float[]{value,value,value,value};
            });
            return NativeSolarGrenadePhaseClock.toSourceTicks(duration);
        }
        float strength(float sourceDistance,float viewDot){
            float strength=distance.sample(Math.clamp(sourceDistance/radius,0f,1f),null);
            return angle==null?strength:strength*angle.sample(viewDot,null);
        }
    }
    record SpatialQuery(int work,int selector,int wrapper,float radius,NativeThundercrashEffects.ContactCurve angle){
        static SpatialQuery read(com.google.gson.JsonObject data){
            return new SpatialQuery(data.get("work").getAsInt(),data.get("selector").getAsInt(),Integer.parseUnsignedInt(data.get("wrapper").getAsString(),16),
                    data.get("radius").getAsFloat(),FlashQuery.curve(data.getAsJsonObject("angle")));
        }
    }
    record RigidOverlay(int work,Map<Integer,String> stages,float strength){
        RigidOverlay { stages=Map.copyOf(stages); }
    }
    // 80C3A88D, selector 16. +220 counts controller records, not nearby
    // targets. Map the native actor parent (+3C) to an attached MC carrier,
    // independently of the thrower. A free projectile has no such parent.
    record SnareFlight(int count,int reference,int firstFlags){
        SnareFlight {
            if(count<0||count>255)throw new IllegalArgumentException("Invalid 2DCC record count");
        }
        float sample(boolean parented){
            return count>0&&((reference==-1&&parented)||(firstFlags&2)!=0)?1f:0f;
        }
    }
    record Definition(int sequence,int actionActor,Set<Integer> timingOnly,Set<Integer> recipientQueries,Set<Integer> auxiliaryWorks,NativeThermiteSourceTimeline.Plan plan,NativeSolarRoutes.Definition routes,
                      Map<Integer,List<NativeSolarWork33.Pose>> rootSockets,String rigidModel,boolean sourceOpaqueModel,Set<String> rigidMaterials,RigidOverlay rigidOverlay,NativeObjectChannels.Expression guidance,NativeObjectChannels.Expression distanceGate,
                      Map<String,Float> named,NativeSolarObjectChannels.Snapshot channels,boolean trackedTargetDistance,FlightClock clock,long lifetimeTicks,FlashQuery flash,SpatialQuery spatial,byte[] orientation,int[] constantParticleSlots,boolean projectileSpeedInput,boolean casterSurface,boolean guardianBody,NativeFistsAllocationLifetime.Definition recipientTimer,boolean audioChest,int audioSelector,Map<String,List<String>> recipientImports,int recipientTimerChannel,SnareFlight snareFlight,boolean arcAspect,boolean stasisLights,SolarHellionChannels.Source mortar){
        boolean ownsRigidOverlay(int work){return rigidOverlay!=null&&rigidOverlay.work()==work;}
        boolean startTimingWork(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
            if(!timingOnly.contains(work.index()))return false;
            // 172A1D0 releases an empty target queue at start. In the split MC
            // adapter the server resolves combat, so this presentation owns no targets.
            if(work.kind()==29)clock.remainingTicks=0;
            return true;
        }
    }
    /** The accepted MC charge is grounded and outside a super. Evaluate the three original
     * inputs on that domain and prepare the response once per resource version. */
    record ChargeResponse(int writer,int sourceFrameTicks,float[] values){
        static ChargeResponse read(JsonObject data){
            var constants=new ArrayList<NativeSolarNamedGraph.Vec4>();
            for(var value:data.getAsJsonArray("constants")){
                var row=value.getAsJsonArray();
                constants.add(constant(row));
            }
            var code=HexFormat.of().parseHex(data.get("bytecode").getAsString());
            float[] zero=new float[4],one={1,1,1,1};
            var target=NativeSolarGraphExpressions.evaluate(code,constants,index->index==2?zero:one);
            var interpolation=new com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.Spec(
                    data.getAsJsonObject("interpolation"));
            var values=new float[1+3*ArcExpansionRules.THUNDER_CHARGE];
            float[] previous=zero,velocity=zero;
            for(int i=1;i<values.length;i++){
                var next=com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.step(
                        interpolation,previous,target,1f/60,velocity);
                values[i]=next.value()[0];previous=next.value();velocity=next.velocity();
            }
            return new ChargeResponse(data.get("writer").getAsInt(),(int)NativeSolarGrenadePhaseClock.toSourceTicks(1f/60),values);
        }
        float sample(long elapsed){return values[(int)Math.clamp(elapsed/sourceFrameTicks,0L,values.length-1L)];}
        float atRelease(int heldTicks){return sample((3L*heldTicks-1)*sourceFrameTicks);}
    }
    static final class Definitions {
        final java.util.Set<Long> stasisScreenOwners=new java.util.HashSet<>();
        private int novaChargeTicks;
        private NativeTwilightHeldSource.Model twilight;
        private EquippedCamera equippedCamera;
        private SurgeCamera surgeCamera;
        private final Map<Long,NativeFistsHudOwnership.Settings> hudSettings=new HashMap<>();
        private final Map<Integer,NativeArcSurgeImpact> impacts=new HashMap<>();
        private int equippedControl;
        private RelicButtons equippedButtons;
        final Map<Integer,NativeTwilightHeldSource.Surface> relicSurfaces=new HashMap<>();
        private record LocalWrite(NativeSolarWork2.Definition work,String key,byte[] code,
                                  List<NativeSolarNamedGraph.Vec4> constants){}
        private final Map<Long,LocalWrite> localWrites=new HashMap<>();
        private NativeSolarWork2.Definition wardProgress;
        private float anchorWrite,attachedWrite;
        private record Write(String key,float value){}
        private Map<Integer,Write> novaWrites=Map.of();
        private Map<Integer,String> novaChargePorts=Map.of();
        Definition chaosChest,stormBody,chaosBeam,stormPalms,chaosMain;
        NativeArcWarlockBodyEffect.BeamProfile beamInputs;
        NativeArcWarlockBodyEffect.DischargeProfile stormCharge;
        ChargeResponse chargeResponse;
        NativeChainLightningBeam.Source chainBeam;
        NativeFistsMcAudioPlayback.PreparedSource surfaceSounds;
        final Map<Long,NativeFistsWork13.Definition> actorFeedback=new HashMap<>();
        final Map<Integer,NativeFistsVisualChannels.Graph> bodyMaterialGraphs=new HashMap<>();
        final Map<Integer,NativeFistsMcFeedback.SourceSet> feedbackSources=new HashMap<>();
        final Map<Long,NativeThundercrashEffects.Contact> contactFeedback=new HashMap<>();
        final Map<Integer,Map<Integer,NativeFistsSurfaceResponse.Definition>> surfaceRequests=new HashMap<>();
        final Map<Integer,NativeFistsSurfaceProjection.Sources> surfaceProjections=new HashMap<>();
        final Map<Integer,NativeFistsSurfaceSequenceSettings.Source> surfaceSettings=new HashMap<>();
        final Map<Key,Definition> values=new HashMap<>();
        final Map<Long,List<Placement>> placements=new HashMap<>();
        final Map<Long,List<Definition>> bodies=new HashMap<>();
        final Map<Role,List<Definition>> chainHits=new EnumMap<>(Role.class);
        record Scatter(int angular,int radial,float lo,float hi,float exponent,float jitter,float offset,
                       float[] rotation,float[] speed){
            Scatter{
                if(angular<1||radial<1||(long)angular*radial>25||rotation.length!=4||speed.length!=2||
                        !(lo>=0&&hi>=lo&&exponent>0&&speed[0]>=0&&speed[1]>=speed[0]))
                    throw new IllegalArgumentException("Invalid 80808492 scatter");
            }
        }
        record Creation(Definition child,Scatter scatter,int selector,float[] displacement,boolean related,float[] rotation,float waveSpeed,ArcAspectTarget.Source motion){}
        void bindCreation(Definition child,JsonObject request,com.google.gson.Gson gson)throws IOException {
            long edge=creationKey(Integer.parseUnsignedInt(request.get("seq").getAsString(),16),request.get("work").getAsInt());
            float[] displacement=null;
            if(request.has("displacement")){
                var xyz=request.getAsJsonArray("displacement");
                displacement=new float[]{xyz.get(0).getAsFloat(),xyz.get(1).getAsFloat(),xyz.get(2).getAsFloat(),0};
            }
            float[] rotation=null;
            float speed=0;
            var motion=ArcAspectTarget.Source.read(request);
            if(request.has("local_rotation")){
                var q=request.getAsJsonArray("local_rotation");
                rotation=new float[]{q.get(0).getAsFloat(),q.get(1).getAsFloat(),q.get(2).getAsFloat(),q.get(3).getAsFloat()};
                if(request.has("wave_speed")){
                    speed=request.get("wave_speed").getAsFloat();
                    if(!(speed>0)||!Float.isFinite(speed))throw new IOException("Invalid source wave speed");
                }else if(motion==null)throw new IOException("Unspecified child rotation source");
            }
            creations.putIfAbsent(edge,new Creation(child,gson.fromJson(request.get("scatter"),Scatter.class),request.has("selector")?request.get("selector").getAsInt():-1,displacement,request.has("related")&&request.get("related").getAsBoolean(),rotation,speed,motion));
        }
        final Map<Long,Creation> creations=new HashMap<>();
    }
    static void aspect(net.minecraft.client.player.AbstractClientPlayer owner,com.atlanticpho.destiny2mod.network.VoidAspectEvent event,float elapsed){
        switch(event.kind()){
            case RELEASE,CLASH -> {
                long inventory=NativeTwilightHeldSource.INVENTORY;
                var role=event.kind()==com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.RELEASE
                        ?Role.AXE_RELEASE:Role.AXE_CLASH;
                var def=definitions.values.get(new Key(inventory,role));
                if(def==null)return;
                var phase=new Phase(owner,inventory,event.id(),null,event.point(),def);
                if(role==Role.AXE_RELEASE){
                    phase.releaseSeconds=event.amount();
                    for(var previous:contacts)if(previous.owner==owner&&previous.paid==event.id()
                            &&previous.definition.sequence()==0x80C35A29){
                        // Event 35EFB1E6 has an external Stop targeting the
                        // countdown container 1C723191, then Play 36AE5552.
                        previous.stop();
                        phase.audio.takePlayback(previous.audio);
                        break;
                    }
                }else if(phase.particles!=null)phase.particles.contactFrame(event.axis());
                phase.start(elapsed);
                contacts.add(phase);
                return;
            }
            case AXE,CARRY -> {
                if(event.kind()==com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.CARRY)
                    relicCue(owner,event,Role.AXE_HELD);
                relicCue(owner,event,Role.AXE_STATE);
                relicCue(owner,event,Role.AXE_EQUIP);
                relicCue(owner,event,Role.AXE_EFFECT);
                return;
            }
            case TETHER -> {
                var target=owner.level().getEntity(event.target());
                if(target==null||target.isRemoved())return;
                if(event.amount()>0){
                    linkCue(owner,event,Role.SIPHON_LINK,target,elapsed);
                }else{
                    linkCue(owner,event,Role.SOUL_LINK,target,elapsed);
                    linkCue(owner,event,Role.SOUL_TARGET,target,elapsed);
                    linkCue(owner,event,Role.SOUL_MARK,target,elapsed);
                }
                return;
            }
            case GUARD -> {
                guardCue(owner,event,Role.GUARD_CAST,elapsed);
                guardCue(owner,event,Role.GUARD_BODY,elapsed);
                return;
            }
            case BLOCK -> {
                for(var phase:contacts)if(phase.owner==owner&&phase.guardHeld&&phase.definition.sequence()==0x80C31A64)
                    phase.guardAmount(event.amount());
                guardCue(owner,event,Role.GUARD_HIT,elapsed);
                return;
            }
            case WAVE -> {
                guardCue(owner,event,Role.GUARD_END,elapsed);
                guardCue(owner,event,Role.GUARD_WAVE,elapsed);
                guardCue(owner,event,Role.GUARD_HANDS,elapsed);
                return;
            }
            default -> {}
        }
        if(event.kind()==com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.SIPHON){
            startSiphon(owner,event.id(),Role.SIPHON,elapsed);
            if(owner==Minecraft.getInstance().player)startSiphon(owner,event.id(),Role.SIPHON_VIEW,elapsed);
            return;
        }
        boolean summon=event.kind()==com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.SOUL;
        long inventory=summon?(event.amount()>0?2209081649L:2209081648L):NativeTwilightHeldSource.INVENTORY;
        var def=definitions.values.get(new Key(inventory,summon?Role.SOUL_CAST:Role.AXE_AIR));
        if(def==null)return;
        var phase=new Phase(owner,inventory,event.id(),null,owner.position(),def);
        phase.recipient=owner;
        if(phase.particles!=null)phase.particles.recipient(owner,0,-1);
        phase.start(elapsed);
        contacts.add(phase);
        if(summon){
            var anchor=soulPoint(owner,event);
            soulCue(owner,inventory,event.id(),Role.SOUL_APPEAR,anchor);
            soulCue(owner,inventory,event.id(),Role.SOUL_WAIT,anchor);
        }
    }
    private static void relicCue(AbstractClientPlayer owner,com.atlanticpho.destiny2mod.network.VoidAspectEvent event,Role role){
        long inventory=NativeTwilightHeldSource.INVENTORY;
        var def=definitions.values.get(new Key(inventory,role));
        if(def==null)return;
        var phase=new Phase(owner,inventory,event.id(),null,VoidAspectView.relicOrigin(event.id(),owner),def);
        phase.relic=event;
        if(phase.particles!=null)phase.particles.bindDynamicScalars(Map.of(
                0x6A1C27EE,"6A1C27EE",0x6530DAFC,"6530DAFC",0x5F6E9D04,"5F6E9D04",0xE1D79A7C,"E1D79A7C"));
        phase.updateRelic();
        phase.start(0);
        contacts.add(phase);
    }
    private static void linkCue(AbstractClientPlayer owner,com.atlanticpho.destiny2mod.network.VoidAspectEvent event,
                                Role role,Entity target,float elapsed){
        boolean siphon=role==Role.SIPHON_LINK;
        var companion=VoidAspectView.get(owner,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.DRAIN);
        if(!siphon&&companion==null)return;
        long inventory=siphon?com.atlanticpho.destiny2mod.ability.VoidPassives.SIPHON:companion.amount()>0?2209081649L:2209081648L;
        var def=definitions.values.get(new Key(inventory,role));
        if(def==null)return;
        var phase=new Phase(owner,inventory,event.id(),null,target.getBoundingBox().getCenter(),def);
        phase.linkTarget=target;
        phase.linkOwner=siphon?0:companion.id();
        phase.linkSource=event.point();
        phase.linkEnd=event.end();
        if(phase.particles!=null){
            phase.particles.fieldTimer(NativeSolarGrenadePhaseClock.toSourceTicks((event.end()-event.start())/20f));
            if(siphon){
                phase.particles.bindDynamicScalars(Map.of(0xC60D8FA2,"C60D8FA2",0x22EA6EF4,"22EA6EF4"));
                phase.particles.scalar("C60D8FA2",1);
                phase.particles.scalar("22EA6EF4",1);
            }
        }
        phase.updateLink();
        phase.start(elapsed);
        contacts.add(phase);
    }
    private static Vec3 guardOrigin(Entity owner){
        // The mesh is Z-up, centred 0.92 source units above its root.
        return owner.position().add(owner.getLookAngle().scale(.65));
    }
    private static void guardCue(Entity owner,com.atlanticpho.destiny2mod.network.VoidAspectEvent event,Role role,float elapsed){
        long inventory=com.atlanticpho.destiny2mod.ability.VoidGrenadeCharge.SHIELD;
        var def=definitions.values.get(new Key(inventory,role));
        if(def==null)return;
        // Release is a separate payload on 80C38F42, never re-attach it to
        // the moving player after the server accepted the discharge.
        Vec3 point=switch(role){
            case GUARD_HANDS -> owner.position();
            case GUARD_WAVE -> event.point().add(event.axis().scale(.65));
            default -> guardOrigin(owner);
        };
        var phase=new Phase(owner,inventory,event.id(),null,point,def);
        phase.guardHeld=role==Role.GUARD_BODY||role==Role.GUARD_CAST;
        phase.voidField=phase.guardHeld;
        phase.guardPulse=role==Role.GUARD_HIT||role==Role.GUARD_END;
        phase.guardUntil=event.end();
        if(phase.particles!=null){
            if(role==Role.GUARD_HANDS){
                phase.recipient=owner;
                phase.particles.recipient(owner,0,-1);
            }else phase.particles.fixedDirection(event.axis());
            if(role==Role.GUARD_WAVE){
                phase.particles.bindDynamicScalars(Map.of(0x98377E21,"98377E21",0xEBC0A6ED,"EBC0A6ED"));
                phase.particles.scalar("98377E21",1-event.amount());
                phase.particles.scalar("EBC0A6ED",event.amount());
                phase.blocked=event.amount();
            }else if(role==Role.GUARD_BODY||role==Role.GUARD_HIT||role==Role.GUARD_END){
                phase.particles.bindDynamicScalars(Map.of(0x2750200B,"2750200B",0x98377E21,"98377E21",
                        0xB6362D8F,"B6362D8F",0xC8AAA48A,"C8AAA48A",0x9D16778B,"9D16778B"));
                phase.guardAmount(event.amount());
            }
        }
        phase.start(elapsed);
        contacts.add(phase);
    }
    private static void startSiphon(Entity owner,long id,Role role,float elapsed){
        long inventory=com.atlanticpho.destiny2mod.ability.VoidPassives.SIPHON;
        var def=definitions.values.get(new Key(inventory,role));
        if(def==null)return;
        var phase=new Phase(owner,inventory,id,null,owner.position(),def);
        phase.recipient=owner;
        phase.siphon=true;
        if(phase.particles!=null){
            phase.particles.recipient(owner,0,-1);
            if(role==Role.SIPHON){
                phase.particles.bindDynamicScalars(Map.of(0xBF54EA70,"BF54EA70",0x29BA1F3B,"29BA1F3B",0xDC44E70B,"DC44E70B"));
                phase.particles.scalar("DC44E70B",owner==Minecraft.getInstance().player?1:0);
            }
        }
        phase.sampleDrain();
        phase.start(elapsed);
        contacts.add(phase);
    }
    // The original object graph separates the rift cue, orbiting companion
    // and launched actor. Map MC state edges once, never per flight packet.
    static void soulTransition(net.minecraft.client.player.AbstractClientPlayer owner,
                               com.atlanticpho.destiny2mod.network.VoidAspectEvent previous,
                               com.atlanticpho.destiny2mod.network.VoidAspectEvent next){
        long inventory=previous.amount()>0?2209081649L:2209081648L;
        Vec3 point=soulPoint(owner,previous);
        boolean launch=previous.kind()==com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.SOUL&&next!=null;
        boolean arrived=next!=null&&next.kind()==com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.DRAIN;
        if(next==null||launch||arrived){
            for(var it=contacts.iterator();it.hasNext();){
                var phase=it.next();
                if(phase.owner==owner&&(phase.paid==previous.id()&&phase.soulActor||phase.linkOwner==previous.id())){
                    phase.close();it.remove();
                }
            }
        }
        if(next==null){
            if(owner.isAlive()&&!owner.isRemoved())soulCue(owner,inventory,previous.id(),
                    previous.kind()==com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.DRAIN?Role.SOUL_END:Role.SOUL_FADE,point);
        }else if(launch){
            soulCue(owner,inventory,previous.id(),Role.SOUL_EXIT,point);
            soulCue(owner,inventory,next.id(),Role.SOUL_FLIGHT,soulPoint(owner,next));
        }
        if(arrived){
            // 80C3400F: unset 52005018 selects group 2 (80C38B04).
            var anchor=soulPoint(owner,next);
            soulCue(owner,inventory,next.id(),Role.SOUL_SPARK,anchor);
            soulCue(owner,inventory,next.id(),Role.SOUL_ARRIVE,anchor);
            soulCue(owner,inventory,next.id(),Role.SOUL_DRAIN,anchor);
        }
    }
    private static Vec3 soulPoint(Entity owner,com.atlanticpho.destiny2mod.network.VoidAspectEvent e){
        return switch(e.kind()){
            case SOUL -> owner.getEyePosition().add(new Vec3(-.64,.32,0).yRot((float)Math.toRadians(-owner.getYRot())));
            case DRAIN -> e.point().add(0,1.45,0);
            default -> e.point();
        };
    }
    static void endAspect(Entity owner,long id,boolean broken){
        for(var it=contacts.iterator();it.hasNext();){
            var phase=it.next();
            if(phase.owner==owner&&phase.aspect!=null&&phase.paid==id){
                if(phase.aspect==ArcAspectEvent.Kind.SURGE_RELEASE&&owner.isAlive()&&!owner.isRemoved()){
                    // This STOP only retires the amplified actor. Impacts and
                    // victim timers belong to the release, including on recast.
                    phase.amplificationEnded=true;
                    phase.children.removeIf(child->{
                        if(child.definition.sequence()!=0x80C311B3&&child.definition.sequence()!=0x80C311D2)return false;
                        child.close();
                        return true;
                    });
                    continue;
                }
                if(phase.aspect==ArcAspectEvent.Kind.SHIELD&&owner.isAlive()&&!owner.isRemoved()){
                    phase.finishShield(broken);
                    continue;
                }
                phase.close();it.remove();
            }
        }
    }
    static void soulExit(AbstractClientPlayer owner,long id,Vec3 point){
        aspectLayer(owner,id,ArcAspectEvent.Kind.SOUL_EXIT,point,1293395731L,0x80C337C5);
    }
    private static void aspectLayer(AbstractClientPlayer owner,long id,ArcAspectEvent.Kind kind,Vec3 point,long inventory,int sequence){
        var def=Objects.requireNonNull(definitions.values.get(new Key(inventory,Role.ASPECT,sequence)));
        var layer=new Phase(owner,inventory,id,null,point,def);
        layer.aspect=kind;
        layer.aspectPose();
        layer.start(0);
        contacts.add(layer);
    }
    static void restoreAspect(AbstractClientPlayer owner,ArcAspectEvent e,Vec3 point){
        aspect(owner,e,point,true);
    }
    static void aspect(AbstractClientPlayer owner,ArcAspectEvent e,Vec3 point){
        aspect(owner,e,point,false);
    }
    private static void aspect(AbstractClientPlayer owner,ArcAspectEvent e,Vec3 point,boolean restoring){
        var target=owner.level().getEntity(e.target());
        if(e.target()>=0&&(target==null||!target.getUUID().equals(e.targetUuid())))target=null;
        switch(e.kind()){
            case SURGE_HIT, SURGE_ABSORBED -> {
                if(target==null)return;
                for(var phase:contacts)if(phase.owner==owner&&phase.paid==e.id()&&phase.aspect==ArcAspectEvent.Kind.SURGE_RELEASE){
                    var bounds=target.getBoundingBox();
                    phase.surgeHits.putIfAbsent(target.getUUID(),new SurgeHit(target,bounds.move(e.point().subtract(bounds.getCenter())),
                            e.kind()==ArcAspectEvent.Kind.SURGE_ABSORBED));
                    break;
                }
                return;
            }
            case BLIND -> {
                if(target==null)return;
                for(var key:List.of(Role.FLASH_RECIPIENT_PARTICLES,Role.FLASH_RECIPIENT)){
                    var def=definitions.values.get(new Key(2909720723L,key));
                    if(def==null)continue;
                    var phase=new Phase(owner,4194622038L,e.id(),null,target.position(),def,target.getId());
                    if(phase.particles!=null)phase.particles.aspectOwner=true;
                    phase.recipient=target;phase.audio.bindRecipient(target);
                    phase.flashStrength=1;phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(3);
                    if(phase.particles!=null)phase.particles.recipient(target,phase.flashStrength,phase.lifetime);
                    phase.start(0);contacts.add(phase);
                }
                return;
            }
            case JOLT -> {
                if(target==null)return;
                for(var def:definitions.chainHits.getOrDefault(Role.CHAIN_PRIMARY,List.of())){
                    if(def.sequence()!=0x80C311F6)continue;
                    var phase=new Phase(owner,4194622038L,e.id(),null,target.position(),def,target.getId());
                    if(phase.particles!=null)phase.particles.aspectOwner=true;
                    phase.bindJolt(target);
                    phase.start(0);contacts.add(phase);
                }
                return;
            }
            default -> {}
        }
        Key key=switch(e.kind()){
            case SOUL -> new Key(1293395731L,Role.ASPECT,0x80C33853);
            case SOUL_SHOT, SOUL_AMPLIFIED -> new Key(1293395731L,Role.ASPECT,0x80C337DE);
            case ASCEND -> new Key(4194622039L,Role.ASPECT,0x80C36277);
            case SENTRY -> new Key(1293395728L,Role.ASPECT,0x80C3C8F7);
            case TRACE -> new Key(1293395729L,Role.ASPECT,0x80C34D63);
            case SHIELD -> new Key(1656549673L,Role.ASPECT,0x80C3B7CD);
            case TEMPEST -> new Key(4194622037L,Role.ASPECT,0x80C33654);
            case TEMPEST_RELEASE -> new Key(4194622037L,Role.ASPECT,0x80C32EDB);
            case SURGE -> new Key(1293395730L,Role.ASPECT,0x80C32ECA);
            case SURGE_RELEASE -> new Key(1293395730L,Role.ASPECT,0x80C32ED3);
            case SHOCK -> new Key(4194622038L,Role.ASPECT,0x80C34DC9);
            default -> null;
        };
        if(key==null)return;
        var def=definitions.values.get(key);
        if(def==null)return;
        boolean bolt=e.kind()==ArcAspectEvent.Kind.SOUL_SHOT||e.kind()==ArcAspectEvent.Kind.SOUL_AMPLIFIED;
        var phase=new Phase(owner,key.inventory(),e.id(),null,bolt?ArcAspectView.soulPoint(owner):e.releaseOrigin(),def);
        phase.aspect=e.kind();
        if(e.kind()==ArcAspectEvent.Kind.SURGE_RELEASE)phase.surgeHits=new LinkedHashMap<>();
        if(e.kind()==ArcAspectEvent.Kind.TEMPEST_RELEASE){
            phase.sweep=point.subtract(e.releaseOrigin());
            phase.particles.fixedDirection(phase.sweep);
        }else if(e.kind()==ArcAspectEvent.Kind.SURGE_RELEASE)phase.particles.fixedDirection(Vec3.directionFromRotation(0,owner.getYRot()));
        if(e.kind()==ArcAspectEvent.Kind.ASCEND||e.kind()==ArcAspectEvent.Kind.TEMPEST||e.kind()==ArcAspectEvent.Kind.SURGE){
            var clip=ArcAspectView.sample(owner,0);
            if(clip==null){phase.close();return;}
            phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks((clip.clip().length()-clip.time())/20f);
        }
        phase.aspectPose();
        phase.start(0);contacts.add(phase);
        // One continuous actor plus its independently timed cast or shot.
        if(e.kind()==ArcAspectEvent.Kind.SHIELD)
            aspectLayer(owner,e.id(),e.kind(),point,key.inventory(),0x80C3B84C);
        if(restoring)return;
        switch(e.kind()){
            case SOUL -> aspectLayer(owner,e.id(),e.kind(),point,key.inventory(),0x80C337C4);
            case SOUL_SHOT, SOUL_AMPLIFIED -> {
                boolean amplified=e.kind()==ArcAspectEvent.Kind.SOUL_AMPLIFIED;
                var boltDef=definitions.values.get(new Key(key.inventory(),Role.ASPECT,amplified?0x80C341EF:0x80C33E31));
                Vec3 start=ArcAspectView.soulPoint(owner);
                if(start.distanceToSqr(point)<1e-8)return;
                var shot=new Phase(owner,key.inventory(),e.id(),null,start,boltDef);
                shot.aspect=e.kind();
                // 80802AA1 80C3888D / 80C388B7 +0x300 and +0xB20. The MC hit
                // is resolved on the server. Only the visual travels to its hit sample.
                shot.boltStart=start;
                shot.boltHit=point;
                double length=com.atlanticpho.destiny2mod.ability.NativeSkillMetric.sourceUnits(start.distanceTo(point));
                shot.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks((float)(length/(amplified?30:25)));
                shot.particles.fixedDirection(point.subtract(start));
                shot.start(0);
                contacts.add(shot);
            }
            case ASCEND -> aspectLayer(owner,e.id(),e.kind(),owner.position(),key.inventory(),0x80C362B4);
            case SENTRY -> aspectLayer(owner,e.id(),e.kind(),owner.position(),key.inventory(),0x80C3C8D5);
            default -> {}
        }
    }
    // 80C3008D -> 80C2F3DE. G5 tests remaining seconds before admitting
    // the light, surface and particle groups. The host owns each field id.
    public static void gamble(Entity owner,long inventory,long event,Vec3 point,long tick,boolean shot){
        if(resources==null||owner==null||owner.level()!=Minecraft.getInstance().level)return;
        var def=definitions.values.get(new Key(inventory,Role.DETONATION));
        if(def==null)return;
        var blast=new Phase(owner,inventory,event,null,point,def);
        // 80C33E88 imports the fourth field as one. 80C33E90 supplies only the first three.
        blast.gambleShot=shot;
        blast.start(Math.max(0,owner.level().getGameTime()-tick)/20f);
        contacts.add(blast);
    }
    // These two action rows own the source sequence. Only the accepted motion,
    // including its server epoch on late tracking, can start or stop this phase.
    public static void solarMotion(Entity owner,long event,long start,long end,boolean rising){
        if(resources==null||owner==null||owner.level()!=Minecraft.getInstance().level)return;
        int seq=rising?0x80C32DF1:0x80C32295;
        long inventory=rising?2984351206L:3066103997L;
        long now=owner.level().getGameTime();
        for(var old:contacts)if(old.owner==owner&&old.definition.sequence()==seq){
            if(old.paid==event&&end>now)return;
            if(old.paid==event||end>now)old.stop();
        }
        if(now>=end)return;
        var def=definitions.values.get(new Key(inventory,Role.ACTION_FX,seq));
        if(def==null)return;
        var phase=new Phase(owner,inventory,event,null,owner.position(),def);
        phase.recipient=owner;
        phase.motionEnd=end;
        if(phase.particles!=null)phase.particles.recipient(owner,0,-1);
        float elapsed=Math.max(0,now-start)/20f;
        phase.audioVisibleFrom=NativeSolarGrenadePhaseClock.toSourceTicks(elapsed);
        phase.start(elapsed);
        contacts.add(phase);
    }
    public static void marks(com.atlanticpho.destiny2mod.network.SolarMark packet){
        var player=Minecraft.getInstance().player;
        if(player==null||resources==null)return;
        var wanted=new LinkedHashSet<Entity>();
        for(int id:new int[]{packet.first(),packet.second(),packet.third()}){
            if(id>=0&&player.level().getEntity(id) instanceof net.minecraft.world.entity.Mob target&&target.isAlive())
                wanted.add(target);
        }
        if(!wanted.isEmpty())wanted.add(player);
        for(var it=contacts.iterator();it.hasNext();){
            var phase=it.next();
            if(phase.owner!=player||!phase.marked())continue;
            if(!wanted.remove(phase.recipient)){phase.close();it.remove();}
        }
        long inventory=com.atlanticpho.destiny2mod.ability.SolarPassives.CRACK;
        for(var target:wanted){
            var def=definitions.values.get(new Key(inventory,Role.CRACKSHOT,target==player?0x80C3D100:0x80C3D0E4));
            if(def==null)continue;
            var phase=new Phase(player,inventory,packet.event(),null,target.getBoundingBox().getCenter(),def);
            phase.recipient=target;
            phase.start(0);
            contacts.add(phase);
        }
    }
    public static void sunspot(Entity owner,long inventory,long id,Vec3 point,long tick,int duration,boolean stop){
        if(resources==null)return;
        for(var field:contacts)if(field.paid==id&&field.definition.sequence()==0x80C3B4EE){
            if(stop&&field.voidField)field.endField();
            return;
        }
        if(stop||owner==null||owner.level()!=Minecraft.getInstance().level)return;
        var def=definitions.values.get(new Key(inventory,Role.SUNSPOT,0x80C3B4EE));
        if(def==null)return;
        var field=new Phase(owner,inventory,id,null,point,def);
        field.voidField=true;
        field.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(duration/20f);
        field.particles.fieldTimer(field.lifetime);
        field.start(Math.max(0,owner.level().getGameTime()-tick)/20f);
        contacts.add(field);
    }
    public static void hellion(long inventory,Entity owner,long id,String event,Vec3 origin,long tick,int duration,boolean replay){
        if(owner==null||resources==null||owner.level()!=Minecraft.getInstance().level)return;
        if(event.equals("field_start")){
            var def=definitions.values.get(new Key(inventory,Role.HELLION,0x80C3CB7D));
            if(def==null)return;
            var actor=new Phase(owner,inventory,id,null,replay?com.atlanticpho.destiny2mod.ability.SolarPassives.mortarPoint(owner):origin,def);
            actor.voidField=true;
            actor.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(duration/20f);
            float age=Math.max(0,owner.level().getGameTime()-tick)/20f;
            actor.hellionSpawned=replay&&age>=.4f;
            actor.start(age);
            contacts.add(actor);
            return;
        }
        for(var actor:contacts){
            if(actor.owner!=owner||actor.definition.sequence()!=0x80C3CB7D||!actor.voidField)continue;
            if(event.equals("field_stop")&&actor.paid==id)actor.endField();
            if(event.equals("impact_child")&&!replay){
                actor.mortar.fire();
                actor.lastMortarShot=actor.sourceTime;
                actor.mortarCue(0x80C3CBBB,id);
            }
        }
    }
    /** Only the accepted animation selects the 520F02FD/BCC952E0 and
     * C6A11D39/F328EF74 variants. Never run both on a single cast. */
    static void chestPublished(net.minecraft.client.player.AbstractClientPlayer player,Vec3 world){
        for(var cast:contacts){
            if(cast.owner!=player||cast.chestCues==null||!cast.voidField||cast.closed)continue;
            if(com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player)!=cast.paid)continue;
            var cues=cast.chestCues;
            cast.chestCues=null;
            for(var cue:cues)cue.accept(world);
        }
    }
    public static void stasisAction(net.minecraft.client.player.AbstractClientPlayer player,
                                    com.atlanticpho.destiny2mod.network.GuardianActionPacket packet){
        int sequence=switch(packet.action()){
            case 122 -> 0x80C31662;
            case 126 -> 0x80C31665;
            case 123 -> 0x80C315E2;
            case 124 -> 0x80C315E6;
            case com.atlanticpho.destiny2mod.network.GuardianActionPacket.NATIVE_SHIVER_STRIKE -> 0x80C31717;
            case com.atlanticpho.destiny2mod.network.GuardianActionPacket.NATIVE_PENUMBRAL_BLAST -> 0x80C32988;
            case com.atlanticpho.destiny2mod.network.GuardianActionPacket.NATIVE_SILENCE_AND_SQUALL -> 0x80C31556;
            default -> 0;
        };
        if(sequence==0)return;
        long item=switch(sequence){
            case 0x80C31662,0x80C31665 -> 2021620139L;
            case 0x80C315E2,0x80C315E6 -> 3683904166L;
            case 0x80C31717 -> 2028772231L;
            case 0x80C32988 -> 2543177538L;
            default -> 2625980631L;
        };
        stasisActor(player,item,packet.instance(),sequence,packet.start(),packet.duration(),true,false);
    }
    public static void wrath(Entity owner,long event,Vec3 at,Vec3 direction,long tick,int sequence){
        final long item=3683904166L;
        stasisEvent(owner,item,event,at,direction,tick,sequence,false,false);
        // Staff 80C393B8 rows 21/22 and 3197F+9480. The area emitter
        // belongs to the bearer, not the staff muzzle or the projectile.
        if(sequence==0x80C319D6&&owner!=null){
            stasisEvent(owner,item,event,at,direction,tick,0x80C319D9,false,false);
            stasisEvent(owner,item,event,owner.getBoundingBox().getCenter(),direction,tick,0x80C31A9E,false,false);
        }
        // 3196B+9176 -> 39780. Its two Work16 spawns are server-owned.
        if(sequence==0x80C3197D)stasisEvent(owner,item,event,at,direction,tick,0x80C31A93,false,false);
    }
    public static void stasisEvent(Entity owner,long item,long event,Vec3 at,Vec3 direction,long tick,int sequence,boolean winterImpact,boolean attachedSplinter){
        stasisEvent(owner,item,event,at,direction,tick,sequence,winterImpact,attachedSplinter,0);
    }
    public static void stasisEvent(Entity owner,long item,long event,Vec3 at,Vec3 direction,long tick,int sequence,boolean winterImpact,boolean attachedSplinter,int classifiedContacts){
        if(owner==null||resources==null||owner.level()!=Minecraft.getInstance().level)return;
        var def=definitions.values.get(new Key(item,Role.STASIS_EVENT,sequence));
        if(def==null)return;
        var phase=new Phase(owner,item,event,null,at,def);
        if(phase.particles!=null&&direction.lengthSqr()>1e-8)phase.particles.contactFrame(direction.normalize());
        if(sequence==0x80C3D31C||sequence==0x80C3D4AF||sequence==0x80C3D2CC){
            phase.attachedSplinter=attachedSplinter;
            if(phase.particles!=null)phase.particles.crystalInput("E9C34CB6",attachedSplinter?1:0);
        }
        if(sequence==0x80C3D2CC){
            // This contact is a snapshot. Both zero-delay Work6 choices are
            // one-shots, but the source gates keep listening for input changes.
            // Sample once and release the gates. The anchored mixer owns the tail.
            try{
                phase.start(0);
                phase.advance(Phase.FRAME_TICKS);
            }finally{phase.close();}
            return;
        }
        if(sequence==0x80C3D31C||sequence==0x80C3D4AF){
            phase.winterImpact=winterImpact;
            phase.splinterContacts=classifiedContacts;
            phase.particles.crystalInput("B785655A",classifiedContacts);
            phase.particles.crystalInput("70B31B9D",winterImpact?1:0);
        }
        if(item==2021620139L){
            phase.recipient=owner;
            phase.particles.recipient(owner,0,-1);
        }
        phase.startTracked(Math.max(0,owner.level().getGameTime()-tick),false);
        contacts.add(phase);
    }
    // Body-attached 31019 / 30FFE continue across status refreshes. Their
    // Work6 rows are owned by the receiver mixer and remain timing-only here.
    static void stasisVictim(Entity target,long event,int sequence,long until,boolean frozen){
        if(resources==null||target.level()!=Minecraft.getInstance().level)return;
        boolean live=sequence==0x80C31019||sequence==0x80C30FFE;
        long left=until-target.level().getGameTime();
        if(live){
            for(var p:contacts)if(p.owner==target&&p.definition.sequence()==sequence&&p.voidField){
                if(left<=0)p.endStatus();
                else{
                    p.lifetime=p.sourceTime+NativeSolarGrenadePhaseClock.toSourceTicks(left/20f);
                    p.particles.renewStatus(p.lifetime);
                    p.victimFrozen=frozen;
                }
                return;
            }
            if(left<=0)return;
        }
        var def=definitions.values.get(new Key(1399218L,Role.STASIS_EVENT,sequence));
        if(def==null)return;
        var phase=new Phase(target,1399218L,event,null,target.position(),def);
        phase.victimFrozen=frozen;
        if(live){
            phase.stasisActor=phase.voidField=true;
            phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(left/20f);
        }
        if(live||sequence==0x80C3102F||sequence==0x80A5B978){
            phase.recipient=target;
            phase.particles.timedRecipient(target,live?phase.lifetime:-1);
        }
        phase.startTracked(0,false);
        contacts.add(phase);
    }

    public static void iceflareImpact(Entity owner,long id,Vec3 point,Vec3 direction,long birth){
        if(owner==null||owner.level()!=Minecraft.getInstance().level||resources==null)return;
        var def=definitions.values.get(new Key(668903196L,Role.STASIS_BOLT_HIT));
        if(def==null)return;
        var phase=new Phase(owner,668903196L,id,null,point,def);
        phase.particles.contactFrame(direction);
        phase.startTracked(Math.max(0,owner.level().getGameTime()-birth),false);
        contacts.add(phase);
    }
    public static void stasisAspect(Entity player,long inventory,long id,long start,int duration,boolean stop,boolean replay){
        if(stop){
            for(var phase:contacts)if(phase.owner==player&&phase.inventory==inventory&&phase.paid==id&&phase.stasisActor)phase.endField();
        }else stasisActor(player,inventory,id,inventory==1341767667L?0x80C33BCE:0x80C3D7D4,start,duration,false,replay);
    }
    private static void stasisActor(Entity player,long item,long id,int sequence,long start,int duration,boolean motion,boolean replay){
        if(!(player instanceof net.minecraft.client.player.AbstractClientPlayer)||resources==null||player.level()!=Minecraft.getInstance().level)return;
        long age=Math.max(0,player.level().getGameTime()-start);
        if(age>=duration)return;
        var def=definitions.values.get(new Key(item,Role.STASIS_BODY,sequence));
        if(def==null)return;
        for(var p:contacts)if(p.stasisActor&&p.owner==player&&p.paid==id&&p.inventory==item)return;
        var phase=new Phase(player,item,id,null,player.position(),def);
        phase.recipient=player;
        phase.stasisMotion=motion;
        phase.voidField=phase.stasisActor=true;
        phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(duration/20f);
        phase.particles.recipient(player,0,-1);
        phase.particles.fieldTimer(phase.lifetime);
        // MC cast inputs. These are the start predicates of the ordinary
        // release groups. No inferred impact or alternate-target branches.
        if(def.named().containsKey("8B399753"))phase.superState(1);
        if(sequence==0x80C33BCE){
            phase.particles.crystalInput("19C4F9C0",1);
            phase.particles.crystalInput("9E20CC5F",1);
        }
        if(sequence==0x80C32988){
            phase.particles.crystalInput("E7A6D9A5",1);
            // 39466 property 0 (3849 range 0..1) and 39C80 +832 identify
            // the Stasis variant. 9C33629B belongs to the 30F5D Arc path.
            phase.particles.crystalInput("827ADD28",1);
            phase.particles.crystalInput("9C33629B",0);
        }
        if(sequence==0x80C3D7D4)phase.particles.crystalInput("5A5137D7",1);
        phase.startTracked(age,replay);
        contacts.add(phase);
        // 39466 +7496 -> 39992. Emit only once per accepted AB56, after
        // duplicate/late packet checks. Its own timeline samples the held rig.
        if(sequence==0x80C32988)
            stasisEvent(player,item,id,player.position(),player.getLookAngle(),start,0x80C31A7B,false,false);
    }
    // 80C396E0 W3, 80C3D7D9 W1 and 80C38F7A W5 via 80D82ED5 W0 all
    // create 80D909D3. Each cast retains its own owner, sound and release time.
    public static void stasisWave(Entity owner,long item,long id,Vec3 point,Vec3 look,long birth,boolean child){
        if(owner==null||resources==null||owner.level()!=Minecraft.getInstance().level)return;
        if(!child){
            boolean rift=item==668903197L;
            int parent=rift?0x80C38F7A:item==2934767476L?0x80C3D7D9:0x80C396E0;
            NativeArcSkillAudio.iceActor(owner,id,item,parent,rift?6:0,()->point);
            if(rift)return;
        }
        var def=definitions.values.get(new Key(2934767477L,Role.STASIS_SHROUD,0x80D917DC));
        if(def==null)return;
        var phase=new Phase(owner,item,id,null,point,def);
        phase.particles.fixedDirection(look);
        phase.startTracked(Math.max(0,owner.level().getGameTime()-birth),false);
        contacts.add(phase);
    }
    public static void sickleImpact(Entity owner,long event,Vec3 point,Vec3 normal,long birth,boolean expiry){
        if(owner==null||!owner.isAlive()||owner.level()!=Minecraft.getInstance().level||resources==null)return;
        // MC routing: 31EC4 at first impact, 31F7D -> 31F7F at storm expiry.
        stasisEvent(owner,2625980631L,event,point,normal,birth,expiry?0x80D92334:0x80D922DF,false,false);
        if(expiry)NativeArcSkillAudio.iceActor(owner,event,2625980631L,0x80C31FC2,1,()->point);
    }
    public static void squall(Entity owner,long event,Vec3 point,Vec3 normal,long birth,int duration,boolean stop,boolean replay){
        final long item=2625980631L;
        if(owner==null||resources==null||owner.level()!=Minecraft.getInstance().level)return;
        boolean found=false;
        for(var p:contacts)if(p.stasisField&&p.voidField&&p.inventory==item&&p.paid==event&&p.owner==owner){
            found=true;
            if(stop)p.endField();
            else{
                p.point=point;
                if(p.particles!=null)p.particles.updatePose(point);
            }
        }
        long age=Math.max(0,owner.level().getGameTime()-birth);
        if(found||stop||age>=duration)return;
        if(!replay){
            stasisEvent(owner,item,event,point,normal,birth,0x80C31F3F,false,false);
            stasisEvent(owner,item,event,point,normal,birth,0x80D8D786,false,false);
        }
        // Separate sequence clocks, one moving entity 39A19. Tracking updates
        // only move existing instances, never re-trigger the contact or entry sound.
        for(int seq:new int[]{0x80C31FBB,0x80C31FBC}){
            var def=definitions.values.get(new Key(item,Role.STASIS_EVENT,seq));
            if(def==null)continue;
            var p=new Phase(owner,item,event,null,point,def);
            p.voidField=p.stasisField=true;
            p.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(duration/20f);
            if(p.particles!=null)p.particles.fieldTimer(p.lifetime);
            p.startTracked(age,replay);
            contacts.add(p);
        }
    }
    public static void stasisPickup(Entity owner,long item,long id,Vec3 point,Vec3 direction,long birth,int duration,boolean hit,boolean carried,boolean stop,boolean replay){
        if(owner==null||resources==null||owner.level()!=Minecraft.getInstance().level)return;
        for(var phase:contacts)if(phase.stasisField&&phase.owner==owner&&phase.inventory==item&&phase.paid==id&&phase.voidField){
            if(stop)phase.endField();
            else{
                phase.point=point;
                phase.particles.updatePose(point);
            }
            return;
        }
        long age=Math.max(0,owner.level().getGameTime()-birth);
        if(stop||!hit&&age>=duration)return;
        boolean shard=item==2031919264L;
        var def=definitions.values.get(new Key(item,shard?Role.STASIS_SHARD:Role.STASIS_LANCE,
            shard?0x80C35C4B:hit?0x80C379B0:0x80C37A38));
        if(def==null)return;
        var phase=new Phase(owner,item,id,null,point,def);
        if(hit){
            var normal=direction.lengthSqr()>1e-8?direction.normalize():new Vec3(0,1,0);
            // The lance's local +X follows the incoming axis. The negative
            // longitudinal Work16 offsets sit outside the contacted surface.
            phase.lanceNormal=normal;
            phase.particles.contactFrame(normal.reverse());
        }
        if(!hit){
            phase.voidField=phase.stasisField=true;
            if(!shard){
                // G8 (<.9901) is the world drop. G15 (>=.9999) follows the carried lance.
                phase.lanceHeld=carried;
                phase.particles.scalar("6A1C27EE",carried?1:0);
                if(carried)phase.followLance();
            }
            phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(duration/20f);
            phase.particles.fieldTimer(phase.lifetime);
        }
        phase.startTracked(age,replay);
        contacts.add(phase);
    }
    public static void stasisField(Entity owner,long event,Vec3 point,long birth,int duration,boolean winter,boolean stop,boolean replay){
        if(owner==null||resources==null||owner.level()!=Minecraft.getInstance().level)return;
        for(var phase:contacts)if(phase.stasisField&&phase.owner==owner&&phase.paid==event&&phase.voidField){
            if(stop)phase.endField();else return;
        }
        long age=Math.max(0,owner.level().getGameTime()-birth);
        if(stop||age>=duration)return;
        // 80C30E56 Work16 creates D2AF. Both actors share one field lifetime.
        duskLayer(owner,event,point,age,duration,winter,replay,0x80C30F73,2);
        duskLayer(owner,event,point,age,duration,winter,replay,0x80C30E5D,3);
    }
    private static void duskLayer(Entity owner,long event,Vec3 point,long age,int duration,boolean winter,boolean replay,int sequence,int cue){
        var def=definitions.values.get(new Key(1399217L,Role.CRYSTAL,sequence));
        if(def==null)return;
        var phase=new Phase(owner,1399217L,event,null,point,def);
        phase.voidField=phase.stasisField=true;
        phase.chargedField=winter;
        phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(duration/20f);
        phase.particles.fieldTimer(phase.lifetime);
        phase.particles.crystalInput("942FC478",winter?1:0);
        phase.startTracked(age,replay);
        if(!replay&&phase.voidField)phase.actorVoice=NativeArcSkillAudio.crystal(owner,event,0x80C30E57,cue,point);
        contacts.add(phase);
    }
    static void crystalLink(com.atlanticpho.destiny2mod.entity.StasisCrystalEntity block){
        if(resources==null||block.level()!=Minecraft.getInstance().level)return;
        var owner=block.level().getEntity(block.planter());
        if(owner==null)return;
        var def=definitions.values.get(new Key(1399217L,Role.CRYSTAL,0x80C3146B));
        if(def==null)return;
        var start=block.linkOrigin();
        var phase=new Phase(owner,1399217L,Integer.toUnsignedLong(block.getId()),null,start,def);
        phase.linkFrom=start;
        phase.linkTo=block.position();
        phase.crystal=block;
        phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(Math.abs(block.travel())/20f);
        phase.particles.fixedDirection(phase.linkTo.subtract(start));
        phase.particles.crystalInput("70B31B9D",block.travel()<0?1:0);
        phase.startTracked(block.age()+Math.abs(block.travel()));
        contacts.add(phase);
    }
    static void crystal(com.atlanticpho.destiny2mod.entity.StasisCrystalEntity block,boolean removed){
        if(resources==null||block.level()!=Minecraft.getInstance().level)return;
        var owner=block.level().getEntity(block.planter());
        long id=Integer.toUnsignedLong(block.getId());
        if(removed){
            for(var phase:contacts)if(phase.crystal==block){
                phase.endField();
                phase.crystal=null;
            }
            if(!block.fractured())return;
        }
        if(owner==null)return;
        // 80C39EF7 / 80C39EFA placement records dispatch 80C39F0F /
        // 80C39F13. Server planting already consumed their Work16[7].
        if(!removed&&block.site()){
            var site=definitions.values.get(new Key(1399217L,Role.CRYSTAL,block.travel()<0?0x80C314CB:0x80C314CD));
            var landing=new Phase(owner,1399217L,id,null,block.position(),site);
            landing.particles.fixedDirection(block.position().subtract(block.linkOrigin()));
            landing.startTracked(Math.clamp(block.age(),0,block.lifetime()));
            contacts.add(landing);
        }
        int tag=removed?0x80A5B2EE:block.wall()?0x80A5B11D:block.quake()?0x80C30E63:0x80A5B256;
        var def=definitions.values.get(new Key(1399217L,Role.CRYSTAL,tag));
        if(def==null)return;
        var phase=new Phase(owner,1399217L,id,null,block.position(),def);
        // 80C3BADE / 80C3D2C2 +1632 bind 23FE9F72 to the vector at +1648.
        phase.crystalSize=block.wall()?1f:block.quake()?.8f:.4f;
        if(!removed){
            phase.crystal=block;
            phase.voidField=true;
            phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(block.lifetime()/20f);
            phase.particles.fieldTimer(phase.lifetime);
        }
        phase.particles.crystalInput("D56F3508",1);
        if(removed){
            int sequence=block.wall()?0x80A5B123:block.quake()?0x80C30EAA:0x80A5B220;
            var burst=new Phase(owner,1399217L,id,null,block.position(),definitions.values.get(new Key(1399217L,Role.CRYSTAL,sequence)));
            burst.crystalSize=phase.crystalSize;
            burst.crystalYaw=(float)Math.toRadians(block.getYRot());
            burst.particles.crystalInput("D56F3508",1);
            burst.start(0);
            contacts.add(burst);
            phase.particles.crystalInput("23FE9F72",phase.crystalSize);
            phase.start(0);
        }else phase.startTracked(Math.clamp(block.age(),0,block.lifetime()),block.age()>0);
        contacts.add(phase);
    }
    public static void firesprite(Entity owner,long inventory,long id,Vec3 point,String event,long tick,int duration){
        if(owner==null||resources==null||owner.level()!=Minecraft.getInstance().level)return;
        boolean start=event.equals("field_start");
        if(event.equals("field_stop")){
            for(var phase:contacts)if(phase.definition.sequence()==0x80C34F34&&phase.owner==owner&&phase.paid==id&&phase.voidField){
                phase.endField();
            }
        }
        int sequence=switch(event){
            case "field_start" -> 0x80C34F34;
            case "impact_child" -> 0x80C34EEA;
            case "impact" -> 0x80D82610;
            default -> 0;
        };
        if(sequence==0)return;
        var def=definitions.values.get(new Key(inventory,Role.FIRESPRITE,sequence));
        if(def==null)return;
        var phase=new Phase(owner,inventory,id,null,point,def);
        if(start){
            phase.voidField=true;
            phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(duration/20f);
            phase.particles.fieldTimer(phase.lifetime);
        }else if(sequence==0x80C34EEA){
            phase.particles.fieldTimer(NativeSolarGrenadePhaseClock.toSourceTicks(duration/20f));
        }
        phase.start(Math.max(0,owner.level().getGameTime()-tick)/20f);
        contacts.add(phase);
    }
    private static void soulCue(Entity owner,long inventory,long id,Role role,Vec3 point){
        var def=definitions.values.get(new Key(inventory,role));
        if(def==null)return;
        var phase=new Phase(owner,inventory,id,null,point,def);
        phase.soulActor=role==Role.SOUL_WAIT||role==Role.SOUL_FLIGHT||role==Role.SOUL_DRAIN;
        phase.voidField=phase.soulActor;
        if(role==Role.SOUL_DRAIN&&phase.particles!=null){
            var state=VoidAspectView.companion(id);
            if(state!=null)phase.particles.fieldTimer(NativeSolarGrenadePhaseClock.toSourceTicks(
                    Math.max(0,state.end()-owner.level().getGameTime())/20f));
        }
        phase.start(0);
        contacts.add(phase);
    }
    private record Placement(Role role,double fraction,int delay){}
    private record PendingWall(Entity owner,com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.NativeEvent event,
                               Vec3 point,Vec3 axis,Role role,long start){}
    private static final List<PendingWall> pendingWalls=new ArrayList<>();
    private static Definitions definitions=new Definitions();
    // Exact scalar reduction of Work2[2] followed by Work21[0] on 2D5FD4EB.
    record RelicLens(float seconds,float amplitude,float scale,float slope,float knot,float start,float end){
        RelicLens {
            if(!(seconds>0&&seconds<=1&&amplitude>0&&scale>0&&slope>0&&knot>0&&knot<1
                    &&start>0&&start<180&&end>0&&end<180&&Float.isFinite(amplitude*scale*slope)))
                throw new IllegalArgumentException("Invalid relic lens");
        }
        float horizontal(float elapsed){
            float x=Math.clamp(Math.clamp(elapsed/seconds,0f,1f)*amplitude*scale,0f,1f);
            return start+(end-start)*(x>=knot?1f:Math.min(1f,x*slope));
        }
    }
    record EquippedCamera(String track,float transition,RelicLens lens,com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.Source samples){}
    private record RelicButtons(int light,int heavy){
        static RelicButtons prepare(com.google.gson.JsonObject context)throws IOException{
            if(!context.get("context").getAsString().equals("sword_equipped_PC")||context.get("inherited").getAsInt()!=27)
                throw new IOException("Invalid equipped input context");
            int removed=0;
            for(var old:context.getAsJsonArray("removed"))removed|=1<<old.getAsInt();
            if(removed!=0x3B)throw new IOException("Unexpected first-person bindings");
            int light=-1,heavy=-1;boolean block=false;
            for(var entry:context.getAsJsonArray("routes")){
                var row=entry.getAsJsonObject();
                String action=row.get("action").getAsString();
                int command=switch(row.get("output").getAsString()){
                    case "melee_PC"->com.atlanticpho.destiny2mod.ability.VoidAspectRuntime.SWING;
                    case "fire_primary_PC"->com.atlanticpho.destiny2mod.ability.VoidAspectRuntime.HURL;
                    case "block_PC"->-1;
                    default->throw new IOException("Unexpected sword input");
                };
                switch(action){
                    case "light_attack"->light=command;
                    case "heavy_attack"->heavy=command;
                    case "block"->block=command==-1;
                    default->throw new IOException("Unknown sword action");
                }
            }
            if(!block||light<0||heavy<0||light==heavy)throw new IOException("Incomplete sword input context");
            return new RelicButtons(light,heavy);
        }
    }
    static int relicCommand(boolean light){
        return light?definitions.equippedButtons.light:definitions.equippedButtons.heavy;
    }
    static NativeTwilightHeldSource.Model twilightModel(){return definitions.twilight;}
    private static final Set<Entity> tracked=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Map<Entity,Phase> flights=new IdentityHashMap<>();
    private static final List<Phase> contacts=new ArrayList<>();
    private static NativeSolarNamedGraph.Vec4 constant(com.google.gson.JsonArray row){
        return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(row.get(0).getAsFloat()),
                Float.floatToRawIntBits(row.get(1).getAsFloat()),Float.floatToRawIntBits(row.get(2).getAsFloat()),
                Float.floatToRawIntBits(row.get(3).getAsFloat()));
    }
    private record SurgeCamera(String track,float transition,
            com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.Source samples,
            byte[] code,List<NativeSolarNamedGraph.Vec4> constants){
        static SurgeCamera prepare(JsonObject row)throws IOException {
            float transition=row.get("transition").getAsFloat();
            if(!Float.isFinite(transition)||transition<0||row.get("work").getAsInt()!=4)
                throw new IOException("Invalid Surge Work21");
            var constants=new ArrayList<NativeSolarNamedGraph.Vec4>();
            for(var vector:row.getAsJsonArray("constants"))
                constants.add(constant(vector.getAsJsonArray()));
            return new SurgeCamera(row.get("track").getAsString(),transition,
                    com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.prepareTrack(row),
                    HexFormat.of().parseHex(row.get("code").getAsString()),List.copyOf(constants));
        }
        float horizontal(float seconds){
            return NativeSolarGraphExpressions.evaluate(code,constants,index->{
                if(index!=0)throw new IllegalArgumentException("Unbound Surge lens input");
                return new float[]{seconds,seconds,seconds,seconds};
            })[0];
        }
    }
    private static Phase surgeRequest(Entity owner){
        for(int i=contacts.size()-1;i>=0;i--){
            var phase=contacts.get(i);
            if(phase.owner==owner&&phase.surgeCameraAt>=0&&!phase.closed)return phase;
        }
        return null;
    }
    static NativeArcStartCameraWork.Selection surgeCamera(Entity owner,float pitch){
        var phase=surgeRequest(owner);
        if(phase==null)return null;
        var source=definitions.surgeCamera;
        return new NativeArcStartCameraWork.Selection(source.track(),"Surge_Work21",phase.paid,phase.definition.sequence(),4,
                com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.sample(source.samples(),pitch),
                phase,source.transition(),phase.inventory);
    }
    static float surgeHorizontal(Entity owner){
        var phase=surgeRequest(owner);
        return phase==null?0:phase.surgeFov;
    }

    static Definitions prepare(ResourceProvider provider)throws IOException{
        NativeRenderLayout.link(Phase.class);
        var data=new Definitions();
        var surfaceProfiles=new ArrayList<JsonObject>();
        readPhases(provider,data,"native_skills/void_grenades/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/void_supers/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/void_actors/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/arc/aspects/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/solar/firesprite/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/solar/hellion/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/solar/gamble/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/solar/action_fx/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/stasis/flight/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/stasis/crystal/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/arc/grenades/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/arc/small_abilities/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/arc/small_abilities/movement/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/arc/small_abilities/air/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/arc/chaos_reach_work13/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/arc/chaos_reach_endpoint/phase_sequences.json",surfaceProfiles);
        data.chaosBeam=data.values.get(new Key(NativeChaosReachMotion.INVENTORY,Role.CHAOS_BEAM));
        readPhases(provider,data,"native_skills/arc/warlock_cast_screen/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/arc/stormtrance_body/phase_sequences.json",surfaceProfiles);
        data.stormBody=data.values.get(new Key(com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STORMTRANCE,Role.ROAMING_BODY));
        data.chaosChest=data.values.get(new Key(com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion.INVENTORY,Role.ROAMING_BODY));
        readPhases(provider,data,"native_skills/arc/warlock_sustain_layers/phase_sequences.json",surfaceProfiles);
        readPhases(provider,data,"native_skills/arc/gathering_storm/phase_sequences.json",surfaceProfiles);
        data.stormPalms=data.values.get(new Key(com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STORMTRANCE,Role.STORM_PALMS));
        data.chaosMain=data.values.get(new Key(NativeChaosReachMotion.INVENTORY,Role.CHAOS_MAIN));
        data.surfaceSounds=NativeFistsMcAudioPlayback.prepareProfiles(provider,surfaceProfiles);
        return data;
    }
    private static Map<String,JsonObject> sequenceTable(ResourceProvider provider,String location)throws IOException{
        if(location==null)return Map.of();
        try(var reader=provider.getResourceOrThrow(ResourceLocation.parse(location)).openAsReader()){
            var bySequence=new HashMap<String,JsonObject>();
            for(var value:JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("sequences")){
                var row=value.getAsJsonObject();
                bySequence.put(row.get("sequence").getAsString(),row);
            }
            return bySequence;
        }
    }
    // 80803849 mode zero broadcasts the selected property value. The MC equip
    // adapter joins the item's own 7385 keys and its 8080387A link, per inventory.
    private record PropertyWrite(String event,String link,int property,float base,float value){}
    private record ItemModifiers(long inventory,Set<String> keys,List<PropertyWrite> writes){
        Map<String,Float> resolve()throws IOException{
            var values=new HashMap<String,Float>();
            for(var w:writes){
                if(w.property()<0||!Float.isFinite(w.base())||!Float.isFinite(w.value())
                        ||values.putIfAbsent(w.event(),keys.contains(w.event())&&keys.contains(w.link())?w.value():w.base())!=null)
                    throw new IOException("Invalid item property "+inventory+"/"+w.event());
            }
            return Map.copyOf(values);
        }
    }
    private static final com.google.gson.Gson gson=new com.google.gson.Gson();
    private record PhaseTable(JsonObject[] rows,ItemModifiers[] item_modifiers,
            String shared_timelines,String shared_routes,JsonObject shared_children,
            String surface_sound_profile,JsonObject surface_projections,JsonObject surface_settings,
            JsonObject beam_inputs,JsonObject discharge_charge){}
    private static Set<Integer> workSet(com.google.gson.JsonArray values){
        if(values==null||values.isEmpty())return Set.of();
        if(values.size()==1)return Set.of(values.get(0).getAsInt());
        var result=HashSet.<Integer>newHashSet(values.size());
        for(var value:values)result.add(value.getAsInt());
        return result;
    }
    private static void readPhases(ResourceProvider provider,Definitions data,String path,List<JsonObject> surfaceProfiles)throws IOException{
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod",path);
        try(var reader=provider.getResourceOrThrow(id).openAsReader()){
            var document=gson.fromJson(reader,PhaseTable.class);
            if(document.surface_projections!=null){
                var projections=NativeFistsSurfaceProjection.prepare(document.surface_projections);
                var settings=NativeFistsSurfaceSequenceSettings.prepare(document.surface_settings);
                for(int sequence:settings.keySet())data.surfaceProjections.put(sequence,projections);
                data.surfaceSettings.putAll(settings);
            }
            if(document.beam_inputs!=null)data.beamInputs=new NativeArcWarlockBodyEffect.BeamProfile(document.beam_inputs);
            if(document.discharge_charge!=null)data.stormCharge=new NativeArcWarlockBodyEffect.DischargeProfile(document.discharge_charge);
            if(document.surface_sound_profile!=null){
                var profile=ResourceLocation.parse(document.surface_sound_profile);
                try(var sound=provider.getResourceOrThrow(profile).openAsReader()){
                    surfaceProfiles.add(JsonParser.parseReader(sound).getAsJsonObject());
                }
            }
            Map<Long,Map<String,Float>> itemInputs=document.item_modifiers==null?Map.of():HashMap.newHashMap(document.item_modifiers.length);
            if(document.item_modifiers!=null)for(var item:document.item_modifiers){
                itemInputs.put(item.inventory(),item.resolve());
            }
            var sharedTimelines=sequenceTable(provider,document.shared_timelines);
            var sharedRoutes=sequenceTable(provider,document.shared_routes);
            // Modifiers and shared table locations may follow rows in the file.
            for(int ordinal=0;ordinal<document.rows.length;ordinal++){
                var row=document.rows[ordinal];
                document.rows[ordinal]=null;
                var sharedTag=row.has("shared_sequence")?row.get("shared_sequence").getAsString():null;
                var source=sharedTag==null?row.getAsJsonObject("sequence"):sharedTimelines.get(sharedTag);
                var routes=sharedTag==null?row.getAsJsonObject("routes"):sharedRoutes.get(sharedTag);
                int seq=Integer.parseUnsignedInt(source.get("sequence").getAsString(),16);
                var key=new Key(row.get("inventory").getAsLong(),Role.valueOf(row.get("phase").getAsString().toUpperCase(Locale.ROOT)),
                        row.has("wrapper")&&!row.get("wrapper").isJsonNull()?Integer.parseUnsignedInt(row.get("wrapper").getAsString(),16):0);
                if(row.has("local_writes"))for(var localEntry:row.getAsJsonArray("local_writes")){
                    var rec=localEntry.getAsJsonObject();
                    var constants=new ArrayList<NativeSolarNamedGraph.Vec4>(rec.getAsJsonArray("constants").size());
                    for(var vector:rec.getAsJsonArray("constants"))
                        constants.add(constant(vector.getAsJsonArray()));
                    data.localWrites.put(creationKey(seq,rec.get("index").getAsInt()),new Definitions.LocalWrite(
                            NativeSolarWork2.Definition.read(HexFormat.of().parseHex(rec.get("header").getAsString())),
                            rec.get("key").getAsString(),HexFormat.of().parseHex(rec.get("code").getAsString()),constants));
                }
                if(row.has("local_progress"))data.wardProgress=NativeSolarWork2.Definition.read(
                        HexFormat.of().parseHex(row.get("local_progress").getAsString()));
                if(seq==0x80C3B6E8){
                    var profile=com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.profile(row.get("inventory").getAsLong());
                    if(profile==null||profile.chargeTicks()<=0)throw new IOException("Missing Nova Warp host charge time");
                    data.novaChargeTicks=profile.chargeTicks();
                    var writes=new HashMap<Integer,Definitions.Write>();
                    for(var entry:row.getAsJsonObject("channel_writes").entrySet()){
                        var write=entry.getValue().getAsJsonObject();
                        String port=write.get("key").getAsString();
                        writes.put(Integer.parseInt(entry.getKey()),new Definitions.Write(port,write.get("value").getAsFloat()));
                    }
                    data.novaWrites=writes;
                    var ports=new HashMap<Integer,String>();
                    ports.put(0x6CDEE74E,"6CDEE74E");
                    for(var entry:row.getAsJsonObject("flight_expressions").entrySet()){
                        var expr=entry.getValue().getAsJsonObject();
                        if("input".equals(expr.get("op").getAsString())&&"object_channel".equals(expr.get("kind").getAsString())
                                &&"6CDEE74E".equals(expr.get("key").getAsString()))
                            ports.put(Integer.parseUnsignedInt(entry.getKey(),16),entry.getKey());
                    }
                    data.novaChargePorts=ports;
                }
                if(row.has("placement_events")){
                    var events=row.getAsJsonArray("placement_events");
                    var places=new ArrayList<Placement>(events.size());
                    double rate=row.get("placement_rate").getAsDouble();
                    double extent=events.get(events.size()-1).getAsJsonObject().get("threshold").getAsDouble();
                    for(var entry:events){
                        var spec=entry.getAsJsonObject();
                        double threshold=spec.get("threshold").getAsDouble();
                        var role=Role.valueOf(spec.get("phase").getAsString().toUpperCase(Locale.ROOT));
                        places.add(new Placement(role,threshold/extent,(int)Math.round(20*threshold/rate)));
                    }
                    data.placements.put(row.get("inventory").getAsLong(),places);
                }
                if(row.has("surface_requests")&&!row.get("surface_requests").isJsonNull()){
                    for(var entry:row.getAsJsonObject("surface_requests").entrySet()){
                        int index=Integer.parseInt(entry.getKey());var request=entry.getValue().getAsJsonObject();
                        data.surfaceRequests.computeIfAbsent(seq,k->new HashMap<>()).put(index,NativeFistsSurfaceResponse.prepare(seq,index,request.get("offset").getAsInt(),
                                HexFormat.of().parseHex(request.get("raw").getAsString()),request.getAsJsonObject("tree"),
                                !request.has("include_water")||request.get("include_water").getAsBoolean()));
                    }
                }
                if(row.has("feedback_sources"))data.feedbackSources.put(seq,NativeFistsMcFeedback.SourceSet.prepare(row.getAsJsonObject("feedback_sources")));
                if(row.has("actor_feedback"))for(var item:row.getAsJsonArray("actor_feedback")){
                    var actorFeedback=NativeFistsWork13.prepare(item.getAsJsonObject());
                    data.actorFeedback.put(creationKey(seq,actorFeedback.work()),actorFeedback);
                }
                if(row.has("contact_feedback"))for(var item:row.getAsJsonArray("contact_feedback")){
                    var input=item.getAsJsonObject();int work=input.get("work").getAsInt();
                    var shape=java.nio.ByteBuffer.wrap(HexFormat.of().parseHex(input.get("source_shape").getAsString())).order(java.nio.ByteOrder.LITTLE_ENDIAN);
                    var contact=new NativeThundercrashEffects.Contact(seq,work,input.get("frame").getAsInt(),shape.getInt(),shape.getFloat(),shape.getFloat(),shape.getFloat(),
                            List.of(),List.of(),Map.of(),null,null,FlashQuery.curve(input.getAsJsonObject("weight")),null,
                            Integer.parseUnsignedInt(input.get("feedback").getAsString(),16),input.get("feedback_scale").getAsFloat(),NativeFistsWork13.prepareCurves(input));
                    data.contactFeedback.put(creationKey(seq,work),contact);
                }
                // Evaluate initial channel values and keep the prepared distance
                // predicate for the server-selected tracking target.
                if(row.has("charge_graph"))data.chargeResponse=ChargeResponse.read(row.getAsJsonObject("charge_graph"));
                var vectors=new LinkedHashMap<String,float[]>();
                for(var input:row.getAsJsonObject("flight_inputs").entrySet()){
                    var lanes=input.getValue().getAsJsonArray();
                    float[] vector=new float[lanes.size()];
                    for(int i=0;i<vector.length;i++)vector[i]=lanes.get(i).getAsFloat();
                    vectors.put(input.getKey(),vector);
                }
                if(row.has("contact_writes")){
                    var writes=row.getAsJsonObject("contact_writes");
                    data.anchorWrite=writes.get("80C3A08A").getAsFloat();
                    data.attachedWrite=writes.get("80C3A1C6").getAsFloat();
                }
                if(row.has("local_progress")){
                    // MC field is deployed and intact until its server-owned stop.
                    // The original health and deployment writers are not replicated.
                    Arrays.fill(vectors.get("623951CE"),1f);
                    Arrays.fill(vectors.get("E1FC95BB"),1f);
                }
                for(var entry:itemInputs.getOrDefault(key.inventory(),Map.of()).entrySet()){
                    var vector=vectors.get(entry.getKey());
                    if(vector!=null)Arrays.fill(vector,entry.getValue());
                }
                NativeObjectChannels.Expression distanceGate=null;
                for(var input:row.getAsJsonObject("flight_expressions").entrySet()){
                    var program=input.getValue().getAsJsonObject();
                    if(program.has("bytecode")){
                        var constants=new ArrayList<NativeSolarNamedGraph.Vec4>();
                        for(var vector:program.getAsJsonArray("constants"))
                            constants.add(constant(vector.getAsJsonArray()));
                        var args=program.getAsJsonArray("inputs");
                        var code=HexFormat.of().parseHex(program.get("bytecode").getAsString());
                        vectors.put(input.getKey(),NativeSolarGraphExpressions.evaluate(code,constants,
                                i->vectors.get(args.get(i).getAsString())));
                        continue;
                    }
                    var expr=gson.fromJson(input.getValue(),NativeObjectChannels.Expression.class);
                    vectors.put(input.getKey(),expr.evaluate(vectors));
                    if(input.getKey().equals("118C9247")&&row.get("tracked_target_distance").getAsBoolean())
                        distanceGate=expr;
                }
                var channelRows=new ArrayList<NativeSolarObjectChannels.Row>(vectors.size());
                var named=HashMap.<String,Float>newHashMap(vectors.size());
                for(var input:vectors.entrySet()){
                    var v=input.getValue();int name=Integer.parseUnsignedInt(input.getKey(),16);
                    channelRows.add(new NativeSolarObjectChannels.Row(name,new com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4(
                            Float.floatToRawIntBits(v[0]),Float.floatToRawIntBits(v[1]),Float.floatToRawIntBits(v[2]),Float.floatToRawIntBits(v[3]))));
                    named.put(input.getKey(),v[0]);
                }
                var channels=NativeSolarObjectChannels.writeOriginal(channelRows);
                var roots=row.getAsJsonObject("root_sockets");
                Map<Integer,List<NativeSolarWork33.Pose>> sockets=roots.size()==0?Map.of():HashMap.newHashMap(roots.size());
                for(var entry:roots.entrySet()){
                    var poses=new ArrayList<NativeSolarWork33.Pose>(entry.getValue().getAsJsonArray().size());
                    for(var raw:entry.getValue().getAsJsonArray()){
                        var v=raw.getAsJsonArray();
                        poses.add(new NativeSolarWork33.Pose(v.get(0).getAsFloat(),v.get(1).getAsFloat(),
                            v.get(2).getAsFloat(),v.get(3).getAsFloat(),v.get(4).getAsFloat(),
                            v.get(5).getAsFloat(),v.get(6).getAsFloat(),v.get(7).getAsFloat()));
                    }
                    sockets.put(Integer.parseUnsignedInt(entry.getKey(),16),List.copyOf(poses));
                }
                var timingOnly=workSet(row.getAsJsonArray("timing_only"));
                var queries=workSet(row.getAsJsonArray("recipient_queries"));
                var aux=workSet(row.getAsJsonArray("auxiliary_works"));
                var rigid=row.getAsJsonArray("rigid_materials");
                Set<String> materials=Set.of();
                if(rigid!=null&&!rigid.isEmpty()){
                    materials=HashSet.newHashSet(rigid.size());
                    for(var material:rigid)materials.add(material.getAsString());
                }
                var guidance=gson.fromJson(row.get("guidance_expression"),NativeObjectChannels.Expression.class);
                var slots=row.getAsJsonArray("constant_particle_slots");
                Map<String,List<String>> recipientImports=Map.of();
                if(row.has("recipient_imports")){
                    recipientImports=HashMap.newHashMap(row.getAsJsonObject("recipient_imports").size());
                    for(var entry:row.getAsJsonObject("recipient_imports").entrySet()){
                        var targets=new ArrayList<String>(entry.getValue().getAsJsonArray().size());
                        for(var hash:entry.getValue().getAsJsonArray())targets.add(hash.getAsString());
                        recipientImports.put(entry.getKey(),List.copyOf(targets));
                    }
                }
                var constants=new int[slots==null?0:slots.size()];
                if(row.has("body_material_graph"))
                    data.bodyMaterialGraphs.put(seq,new NativeFistsVisualChannels.Graph(row.getAsJsonObject("body_material_graph")));
                for(int i=0;i<constants.length;i++)constants[i]=Integer.parseUnsignedInt(slots.get(i).getAsString(),16);
                var definition=new Definition(seq,row.has("action_actor")?row.get("action_actor").getAsInt():0,timingOnly,queries,aux,new NativeThermiteSourceTimeline.Plan(source,false),
                        NativeSolarRoutes.read(routes),sockets,row.has("rigid_model")?row.get("rigid_model").getAsString():null,row.has("source_opaque_model")&&row.get("source_opaque_model").getAsBoolean(),materials,gson.fromJson(row.get("rigid_overlay"),RigidOverlay.class),guidance,distanceGate,named,channels,row.get("tracked_target_distance").getAsBoolean(),gson.fromJson(row.get("flight_clock"),FlightClock.class),row.has("lifetime_seconds")?NativeSolarGrenadePhaseClock.toSourceTicks(row.get("lifetime_seconds").getAsFloat()):0,row.has("flash")&&!row.get("flash").isJsonNull()?FlashQuery.read(row.getAsJsonObject("flash")):null,
                        row.has("spatial_query")?SpatialQuery.read(row.getAsJsonObject("spatial_query")):null,
                        row.has("orientation")?HexFormat.of().parseHex(row.get("orientation").getAsString()):null,constants,row.has("projectile_speed_input")&&row.get("projectile_speed_input").getAsBoolean(),row.has("caster_surface")&&row.get("caster_surface").getAsBoolean(),row.has("guardian_body")&&row.get("guardian_body").getAsBoolean(),
                        row.has("recipient_timer")?new NativeFistsAllocationLifetime.Definition(row.getAsJsonObject("recipient_timer")):null,
                        row.has("audio_chest")&&row.get("audio_chest").getAsBoolean(),row.has("audio_selector")?row.get("audio_selector").getAsInt():-1,recipientImports,
                        row.has("recipient_timer_channel")?Integer.parseUnsignedInt(row.get("recipient_timer_channel").getAsString(),16):0x414428AF,
                        gson.fromJson(row.get("snare_flight"),SnareFlight.class),key.role()==Role.ASPECT,
                        path.startsWith("native_skills/stasis/"),seq==0x80C3CB7D?SolarHellionChannels.Source.read(row.getAsJsonObject("hellion_inputs")):null);
                for(var creation:row.getAsJsonArray("creation_works")){
                    data.bindCreation(definition,creation.getAsJsonObject(),gson);
                }
                if(key.role()==Role.STASIS_EVENT||key.role()==Role.CRYSTAL||key.role()==Role.STASIS_BODY||key.role()==Role.STASIS_LANCE||key.role()==Role.STASIS_SHARD||key.role()==Role.STASIS_SHROUD){
                    if(key.role()!=Role.CRYSTAL)data.stasisScreenOwners.add(key.inventory());
                    key=new Key(key.inventory(),key.role(),seq);
                }
                if(key.role()==Role.PAID_BODY){
                    var inventories=row.getAsJsonArray("inventories");
                    if(inventories!=null){
                        for(var inventory:inventories)data.bodies.computeIfAbsent(inventory.getAsLong(),k->new ArrayList<>()).add(definition);
                    }else data.bodies.computeIfAbsent(key.inventory(),k->new ArrayList<>()).add(definition);
                    key=new Key(key.inventory(),key.role(),seq);
                }
                if(key.role()==Role.CHAIN_BEAM)data.chainBeam=gson.fromJson(row.get("beam"),NativeChainLightningBeam.Source.class);
                if(key.role()==Role.CHAIN_PRIMARY||key.role()==Role.CHAIN_SECONDARY)
                    data.chainHits.computeIfAbsent(key.role(),ignored->new ArrayList<>()).add(definition);
                if(row.has("hud_settings")){
                    var hud=row.getAsJsonObject("hud_settings");
                    int slot=hud.get("work").getAsInt();
                    var work=row.getAsJsonObject("sequence").getAsJsonArray("works").get(slot).getAsJsonObject();
                    data.hudSettings.put(creationKey(seq,slot),NativeFistsHudOwnership.Settings.prepare(hud,work));
                }
                if(row.has("impact_actions")){
                    data.impacts.put(seq,new NativeArcSurgeImpact(seq,row.getAsJsonObject("impact_actions"),path));
                }
                if(row.has("surge_camera")){
                    data.surgeCamera=SurgeCamera.prepare(row.getAsJsonObject("surge_camera"));
                }
                if(key.role()==Role.AXE_HELD){
                    data.equippedButtons=RelicButtons.prepare(row.getAsJsonObject("controls"));
                    data.equippedControl=Integer.parseUnsignedInt(row.get("control_tag").getAsString(),16);
                    var camera=row.getAsJsonObject("equipped_camera");
                    float transition=camera.get("transition").getAsFloat();
                    data.equippedCamera=new EquippedCamera(camera.get("track").getAsString(),transition,
                            gson.fromJson(camera.getAsJsonObject("fov"),RelicLens.class),
                            com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.prepareTrack(camera));
                }
                if(key.role()==Role.AXE_EFFECT){
                    for(var layer:row.getAsJsonObject("relic_surfaces").entrySet()){
                        var surface=gson.fromJson(layer.getValue(),NativeTwilightHeldSource.Surface.class);
                        int work=Integer.parseInt(layer.getKey());
                        data.relicSurfaces.put(work,surface);
                    }
                }
                if(key.inventory()==NativeTwilightHeldSource.INVENTORY&&key.role()==Role.FLIGHT)
                    data.twilight=NativeTwilightHeldSource.prepare(definition,row.getAsJsonObject("relic"));
                data.values.put(key,definition);
                if(key.role()!=Role.PAID_BODY&&row.has("inventories")){
                    for(var inventory:row.getAsJsonArray("inventories")){
                        var shared=new Key(inventory.getAsLong(),key.role(),key.wrapper());
                        data.values.putIfAbsent(shared,definition);
                    }
                }
            }
            if(document.shared_children!=null)for(var entry:document.shared_children.entrySet()){
                int sequence=Integer.parseUnsignedInt(entry.getKey(),16);
                Definition match=null;
                for(var candidate:data.values.values()){
                    if(candidate.sequence()!=sequence)continue;
                    match=candidate;break;
                }
                if(match==null)throw new IOException("Expected one shared child sequence "+entry.getKey());
                for(var edge:entry.getValue().getAsJsonArray())data.bindCreation(match,edge.getAsJsonObject(),gson);
            }
        }
    }
    public interface PulseViewProbe {
        void sample(int selected,int viewer,float distance,float facing,float age,float weight,float radial);
        void composed(int selected,float strength);
    }
    public interface RasterProbe {void accept(long inventory,int sequence,String material);}
    public interface ParticleWorkProbe {void accept(long inventory,int sequence,int index);}
    public interface SurfaceProbe {void accept(int sequence,int wrapper,Map<String,Object> receipt);}
    public interface SurgeProbe {void sample(int sequence,int work,int tag,double value);}
    @FunctionalInterface public interface TargetEndProbe {
        void end(int sequence,int sourceWork,Vec3 position);
    }
    private static NativeSolarGrenadeFactory.Resources resources;
    static void graphics(NativeSolarGrenadeFactory.Resources value){
        if(value!=resources){retirePhases();resources=value;if(value!=null)ArcAspectView.rebind();}
    }
    static List<NativeArcGrenadeParticles> particleScenes(float partial,List<NativeArcPulsePresentation.Cast> pulses){
        boolean chest=NativeArcWarlockBodyEffect.refresh(definitions,resources,partial);
        if(!chest&&flights.isEmpty()&&contacts.isEmpty()&&pulses.isEmpty())return List.of();
        var scenes=new ArrayList<NativeArcGrenadeParticles>();
        if(chest)NativeArcWarlockBodyEffect.collect(scenes);
        for(var cast:pulses)if(cast.child!=null)cast.child.collect(partial,scenes);
        for(var phase:flights.values())phase.collect(partial,scenes);
        for(var phase:contacts)phase.collect(partial,scenes);
        return scenes;
    }
    /** Endpoints are owned by the accepted MC discharge. The source Works and their
     * particle tails run in the same collection as the other projectile children. */
    static Phase stormArc(AbstractClientPlayer caster,long cast,boolean primary,int seed,Vec3 from,Vec3 to,float ageSeconds){
        var role=primary?Role.STORM_PRIMARY_ARC:Role.STORM_CHAIN_ARC;
        var source=definitions.values.get(new Key(com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STORMTRANCE,role));
        if(resources==null||source==null)return null;
        var phase=new Phase(caster,com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STORMTRANCE,
                cast,null,to,source,seed);
        phase.particles.chainEndpoints(from,to);
        phase.start(ageSeconds);
        contacts.add(phase);
        return phase;
    }
    static boolean ownsImpact(PulseGrenadeEntity carrier){
        return carrier.paidCast()>0&&definitions.values.containsKey(new Key(carrier.inventoryHash(),Role.CONTACT_MAIN));
    }
    static void install(Definitions data){
        if(definitions!=null&&definitions.surfaceSounds!=null)SkillAudioMedia.retire(definitions.surfaceSounds.clips().values());
        if(data!=null&&data.surfaceSounds!=null)SkillAudioMedia.publish(data.surfaceSounds.clips().values());
        retirePhases();definitions=data;
        // A carrier ignored by the preceding resource version may acquire a phase on reload.
        var level=Minecraft.getInstance().level;
        if(level!=null)for(var entity:level.entitiesForRendering())trackCarrier(entity);
    }
    public static Map<String,Object> flightDraws(GuardianSkillProjectileEntity carrier){
        var phase=flights.get(carrier);
        if(phase==null||!phase.definition.sourceOpaqueModel())return Map.of();
        return Map.of("entity",carrier.getId(),"owner",phase.owner.getId(),"cast",phase.paid,
                "sequence",Integer.toUnsignedString(phase.definition.sequence(),16),
                "model",phase.definition.rigidModel(),"opaque_draws",phase.particles.opaqueFlightDraws,
                "transparent_draws",phase.particles.transparentFlightDraws,"particle_starts",phase.particleStarts);
    }
    public static Map<String,Object> groundedDraws(GuardianSkillProjectileEntity carrier){
        var phase=flights.get(carrier);
        if(phase==null||!carrier.restingOnBlock()||
                phase.definition!=definitions.values.get(new Key(carrier.inventoryHash(),Role.GROUNDED_DEPLOYMENT)))return Map.of();
        return Map.of("entity",carrier.getId(),"owner",phase.owner.getId(),"cast",phase.paid,
                "sequence",Integer.toUnsignedString(phase.definition.sequence(),16),"work_starts",phase.workStarts,
                "particle_starts",phase.particleStarts,"light_starts",phase.lightStarts);
    }
    static boolean attachedMesh(GuardianSkillProjectileEntity entity){
        var phase=flights.get(entity);
        return phase!=null&&!phase.carrierEnded&&phase.definition.clock()!=null&&phase.definition.clock().retain_at_attachment();
    }
    static boolean ownsAirborneMesh(GuardianSkillProjectileEntity entity){
        if(entity.isResting())return false;
        var definition=definitions.values.get(new Key(entity.inventoryHash(),entity.isDerivedProjectile()?Role.CHILD:Role.FLIGHT));
        return definition!=null&&definition.sourceOpaqueModel();
    }
    static Definitions currentDefinitions(){return definitions;}
    static void releaseSurfaceChildren(Entity owner,List<Phase> children){
        // These independent allocations retain their original finite tails
        // when the creating super ends. World/entity disposal still owns them.
        if(owner.level()==Minecraft.getInstance().level&&!owner.isRemoved()){
            for(var child:children)child.lastGameTick=owner.level().getGameTime();
            contacts.addAll(children);
        }
        else children.forEach(Phase::close);
        children.clear();
    }
    private record Exposure(Entity owner,Entity target,long field,long inventory){}
    private static final Set<Exposure> exposures=new HashSet<>();
    private static void spikeViews(ClientLevel level){
        Entity viewer=Minecraft.getInstance().getCameraEntity();
        exposures.removeIf(x->x.owner.level()!=level||x.owner.isRemoved()||x.target.isRemoved()||!x.target.isAlive());
        for(var phase:contacts)if(phase.exposure!=null&&(phase.recipient!=viewer||!exposures.contains(phase.exposure))){
            phase.stop();phase.exposure=null;
        }
        exposureLoop: for(var exposure:exposures){
            if(exposure.target!=viewer)continue;
            for(int i=0;i<contacts.size();i++)if(exposure.equals(contacts.get(i).exposure))continue exposureLoop;
            var source=definitions.values.get(new Key(exposure.inventory,Role.VOID_SPIKE_VIEW));
            if(source==null)continue;
            var phase=new Phase(exposure.owner,exposure.inventory,exposure.field,null,viewer.position(),source,viewer.getId());
            phase.exposure=exposure;
            phase.recipient=viewer;
            phase.voidRecipient=true;
            phase.audio.bindRecipient(viewer);
            phase.particles.timedRecipient(viewer,-1);
            phase.start(0);
            contacts.add(phase);
        }
    }
    private static void retirePhases(){
        NativeArcWarlockBodyEffect.clear();
        flights.values().forEach(Phase::close);flights.clear();
        contacts.forEach(Phase::close);contacts.clear();pendingWalls.clear();
    }
    @SubscribeEvent public static void joined(EntityJoinLevelEvent event){
        var entity=event.getEntity();
        if(event.getLevel().isClientSide())trackCarrier(entity);
    }
    private record HeldCast(VoidGrenadeHand event,int start){}
    private static final Map<AbstractClientPlayer,HeldCast> heldActors=new IdentityHashMap<>();
    public static Stage heldStage(AbstractClientPlayer player){
        var state=heldActors.get(player);
        return state==null?Stage.END:state.event().stage();
    }
    private static final Map<AbstractClientPlayer,Long> chargedThrows=new IdentityHashMap<>();
    public static boolean chargedThrow(AbstractClientPlayer player){
        Long id=chargedThrows.get(player);
        return id!=null&&id==com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player);
    }
    public static float heldTime(AbstractClientPlayer player,float partial){
        var state=heldActors.get(player);
        return state==null?0:Math.max(0,player.tickCount-state.start()+partial);
    }
    public static void held(VoidGrenadeHand event){
        var level=Minecraft.getInstance().level;
        if(level==null||!(level.getEntity(event.player()) instanceof AbstractClientPlayer player)
                ||!player.getUUID().equals(event.subject()))return;
        if(event.stage()==Stage.CHARGED_THROW){
            chargedThrows.put(player,event.cast());
            return;
        }
        var current=heldActors.get(player);
        if(event.stage()==Stage.END||event.stage()==Stage.CANCEL){
            if(current==null||current.event().cast()!=event.cast())return;
            if(event.stage()==Stage.CANCEL)heldActors.put(player,new HeldCast(event,player.tickCount));
            else heldActors.remove(player);
        }else heldActors.put(player,new HeldCast(event,
            current!=null&&current.event().cast()==event.cast()?current.start():player.tickCount));
        for(var phase:contacts)if(phase.hand!=null&&phase.owner==player){
            if(phase.paid==event.cast()&&event.stage()!=Stage.END&&event.stage()!=Stage.CANCEL){
                phase.hand=event.stage();
                phase.consumeStarted|=phase.hand==Stage.CONSUMING;
            }
            else {phase.stop();phase.hand=null;}
        }
    }
    private static GuardianPoseSockets.View handView(AbstractClientPlayer player){
        var mc=Minecraft.getInstance();
        return mc.getCameraEntity()==player&&mc.options.getCameraType().isFirstPerson()
            ?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
    }
    // Original 819C @2224 maps fx_left_hand to joint 21 with identity transform.
    // Delay allocation until that hand has actually been drawn. World rendering
    // precedes the first-person pass, so the captured frame may be one frame old.
    private static boolean cancelFinished(AbstractClientPlayer actor,int start){
        var clip=com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets.get(
                com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets.CHARGE_CANCEL);
        return clip==null||actor.tickCount-start>=clip.end();
    }
    private static void startHeld(ClientLevel level){
        heldActors.entrySet().removeIf(row->row.getKey().level()!=level||row.getKey().isRemoved()||!row.getKey().isAlive()||
                row.getValue().event().stage()==Stage.CANCEL&&cancelFinished(row.getKey(),row.getValue().start()));
        heldLoop: for(var entry:heldActors.entrySet()){
            var owner=entry.getKey();var event=entry.getValue().event();
            if(event.stage()==Stage.CANCEL)continue;
            for(int i=0;i<contacts.size();i++){
                var q=contacts.get(i);
                if(q.hand!=null&&q.owner==owner&&q.paid==event.cast())continue heldLoop;
            }
            var definition=definitions.values.get(new Key(event.inventory(),Role.VOID_HAND));
            if(definition==null)continue;
            var pos=NativeSolarMcSockets.phaseHandPosition(owner,handView(owner),GuardianPoseSockets.Socket.LEFT_HAND_EFFECT);
            if(pos.isEmpty())continue;
            var phase=new Phase(owner,event.inventory(),event.cast(),null,pos.get(),definition);
            phase.hand=event.stage();phase.consumeStarted=phase.hand==Stage.CONSUMING;phase.followHand();
            phase.start(0);contacts.add(phase);
        }
    }
    // Only deduplicated server events create detached effects. Flight is owned by
    // the actual tracked projectile, so charge casts and child carriers never
    // create a second copy of the parent through the generic effect transport.
    public static void voidEvent(com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.NativeEvent event){
        var level=Minecraft.getInstance().level;
        if(level==null||resources==null||Minecraft.getInstance().player==null)return;
        var owner=level.getEntity(event.ownerId());
        if(owner==null)return;
        long item=event.inventoryHash();
        switch(event.phase()){
            case "field_trap" -> startVoid(owner,event,Role.VOID_TRAP,event.position(),event.direction());
            case "void_contact","void_shield_modified" -> {
                startVoid(owner,event,Role.CONTACT,event.position(),event.direction());
                if(item==4260353955L)startVoid(owner,event,Role.IMPACT_CHILD,event.position(),event.direction());
            }
            case "field_start","field_charged","field_actor" -> {
                if(item!=com.atlanticpho.destiny2mod.ability.VoidHunterAbilities.SNARE)
                    startVoid(owner,event,Role.CONTACT,event.position(),event.direction());
                if(item==4260353953L){
                    startVoid(owner,event,Role.WARD_BASE,event.position(),new Vec3(0,1,0));
                    startVoid(owner,event,Role.VOID_FIELD,event.position(),new Vec3(0,1,0));
                }else startVoid(owner,event,Role.VOID_FIELD,event.position(),event.direction());
                if(definitions.values.containsKey(new Key(item,Role.VOID_EDGE))){
                    var axis=new Vec3(-event.direction().z,0,event.direction().x).normalize();
                    startVoid(owner,event,Role.VOID_EDGE,event.position(),axis);
                    startVoid(owner,event,Role.VOID_EDGE,event.position(),axis.reverse());
                    // MC uses the actual damage footprint. Interpret the authored thresholds
                    // as progress along each half and the constant controller curve as speed.
                    for(var step:definitions.placements.get(item))for(int side=-1;side<=1;side+=2){
                        Vec3 ray=axis.scale(side);
                        long start=event.serverStart()+step.delay();
                        var point=event.position().add(ray.scale(event.radius()*step.fraction()));
                        pendingWalls.add(new PendingWall(owner,event,point,ray,step.role(),start));
                    }
                }
            }
            case "field_stop" -> {
                pendingWalls.removeIf(w->w.owner()==owner&&w.event().eventId()==event.eventId());
                for(var phase:contacts)if(phase.voidField&&phase.owner==owner&&phase.inventory==item&&phase.paid==event.eventId()){
                    phase.endField();
                }
                if(event.direction().lengthSqr()>0)startVoid(owner,event,Role.VOID_END,event.position(),event.direction());
            }
            case "impact" -> {
                startVoid(owner,event,Role.DETONATION,event.position(),event.direction());
                startVoid(owner,event,Role.VOID_BASH,event.position(),event.direction());
            }
            case "impact_child" -> startVoid(owner,event,Role.IMPACT_CHILD,event.position(),event.direction());
            case "impact_guided" -> startVoid(owner,event,Role.CHILD_TERMINAL,event.position(),event.direction());
        }
    }
    private static void startVoid(Entity owner,com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.NativeEvent event,
                                  Role role,Vec3 point,Vec3 direction){
        startVoid(owner,event,role,point,direction,event.serverStart());
    }
    private static void startVoid(Entity owner,com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.NativeEvent event,
                                  Role role,Vec3 point,Vec3 direction,long start){
        var def=definitions.values.get(new Key(event.inventoryHash(),role));
        if(def==null)return;
        var phase=new Phase(owner,event.inventoryHash(),event.eventId(),null,point,def,direction.hashCode());
        if(def.casterSurface()&&(def.sequence()==0x80C3E1DA||def.sequence()==0x80C3E2AD)){
            phase.surgeSweep=direction;
            direction=direction.normalize();
        }
        phase.voidField=role==Role.WARD_BASE||role==Role.VOID_TRAP||role==Role.VOID_STEP||role==Role.VOID_TIP||role==Role.VOID_FIELD||role==Role.VOID_EDGE||
                role==Role.CONTACT&&(definitions.values.containsKey(new Key(event.inventoryHash(),Role.VOID_EDGE))
                    ||def.sequence()==0x80C3A08A||def.sequence()==0x80C356CE);
        if(phase.particles!=null){
            phase.particles.contactFrame(direction);
            if(def.sequence()==0x80C3A08A){
                phase.arrowVariant=event.phase().equals("field_actor")?definitions.attachedWrite:definitions.anchorWrite;
                phase.particles.bindDynamicScalars(Map.of(0xBCBE4D73,"BCBE4D73"));
            }
            if(def.sequence()==0x80C37F67)phase.particles.fitWard(event.radius());
            // The contact controller contains an infinite group of repeated Work29 queries.
            // Its MC owner is the published contact, not the roaming cast or the next shield.
            if(def.sequence()==0x80C37DC2){
                phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks((event.serverEnd()-start)/20f);
                if(event.phase().equals("void_shield_modified")){
                    phase.modifiedShield=true;
                    phase.particles.scalar("7417499F",1f);
                    phase.particles.bindDynamicScalars(Map.of(0x7417499F,"7417499F"));
                }
            }
            if(role==Role.VOID_STEP)phase.wallDirection=direction;
            if(event.phase().equals("field_charged")&&def.named().containsKey("72AC5D68")){
                phase.chargedField=true;
                phase.particles.scalar("72AC5D68",1f);
                phase.particles.bindDynamicScalars(Map.of(0x72AC5D68,"72AC5D68"));
            }
            if(phase.voidField){
                long ticks=event.serverEnd()-start;
                phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(ticks/20f);
                phase.particles.fieldTimer(phase.lifetime);
            }
        }
        phase.startTracked(Math.max(0,owner.level().getGameTime()-start),event.trackingReplay());
        contacts.add(phase);
    }
    // A short flight can spawn, hit and be removed between two client ticks.
    // Use the same instance map for the data callback and normal tracking.
    public static void sickleSynced(GuardianSkillProjectileEntity projectile){
        var mc=Minecraft.getInstance();
        if(mc.level!=projectile.level()||mc.player==null||resources==null||projectile.isRemoved()||
            projectile.isResting()||!tracked.contains(projectile)||flights.containsKey(projectile)||
            projectile.castIdentity()<=0||projectile.birthGameTime()<0)return;
        Entity owner=projectile.getOwner();
        if(owner==null)return;
        var def=definitions.values.get(new Key(projectile.inventoryHash(),Role.STASIS_EVENT,
                projectile.stormSickle()?0x80C31EEC:0x80C31EB3));
        if(def==null)return;
        var phase=new Phase(owner,projectile.inventoryHash(),projectile.castIdentity(),projectile,projectile.position(),def);
        flights.put(projectile,phase);
        phase.start(Math.max(0,mc.level.getGameTime()-projectile.birthGameTime())/20f);
    }
    private static void trackCarrier(Entity entity){
        if(entity instanceof PulseGrenadeEntity||entity instanceof GuardianSkillProjectileEntity)tracked.add(entity);
    }
    private static final List<ArcGrenadeContactPacket> incoming=new ArrayList<>();
    private static ClientLevel incomingLevel;
    public static void contact(ArcGrenadeContactPacket event){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(level!=incomingLevel){incoming.clear();incomingLevel=level;}
        incoming.add(event);
    }
    public static void stormPhase(net.minecraft.client.player.AbstractClientPlayer owner,com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket event){
        NativeArcWarlockBodyEffect.stormPhase(owner,event);
    }
    public static void superReleased(Entity owner,long cast,long inventory){
        for(var phase:contacts)if((phase.voidSuper||phase.stasisActor&&phase.stasisMotion&&phase.voidField)&&phase.owner==owner&&phase.paid==cast&&phase.inventory==inventory)
            phase.superState(2);
    }
    public static void paidBody(Entity owner,com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket event){
        var bindings=definitions.bodies.get(event.inventoryHash());
        if(bindings!=null)for(var binding:bindings)paidBody(owner,event,binding);
    }
    private static void paidBody(Entity owner,com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket event,Definition binding){
        var active=contacts.stream().filter(p->p.owner==owner&&p.paid==event.castId()&&p.definition==binding).findFirst();
        if(event.phase()==com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.END||
                event.phase()==com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STOP){
            active.ifPresent(Phase::stop);
            return;
        }
        if(event.phase()==com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.LIFT_INPUT){
            active.ifPresent(p->{p.liftAppliedZ=event.liftAppliedZ();p.liftInputZ=event.liftInputZ();});
            return;
        }
        if(active.isPresent())return;
        var phase=new Phase(owner,event.inventoryHash(),event.castId(),null,owner.position(),binding);
        // Paid action interval in the MC host. This is not an inferred native
        // state writer. Only this allocation changes, never the shared plan.
        phase.voidSuper=com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.voidSuper(event.inventoryHash());
        if(phase.voidSuper){phase.superState(1);phase.chestSound=binding.audioChest();}
        if(phase.voidSuper&&binding.sequence()==0x80C3B6E8){
            phase.particles.bindDynamicScalars(definitions.novaChargePorts);
            phase.particles.bindDynamicScalars(Map.of(0xCD022767,"CD022767",0x4A505223,"4A505223"));
        }
        phase.liftAppliedZ=event.liftAppliedZ();phase.liftInputZ=event.liftInputZ();
        phase.recipient=owner;
        if(phase.particles!=null)phase.particles.recipient(owner,0,-1);
        phase.start(Math.max(0,event.publishedTick()-event.serverTick())/20f);
        contacts.add(phase);
    }
    public static void committed(Entity owner,com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket event){
        var release=event.release();
        var binding=definitions.values.get(new Key(event.inventoryHash(),Role.COMMITTED));
        if(binding==null)return;
        var phase=new Phase(owner,event.inventoryHash(),event.castId(),null,release.origin(),binding);
        if(phase.particles!=null){
            phase.particles.fixedDirection(release.direction());
            var response=definitions.chargeResponse;
            if(binding.actionActor()==15){
                phase.committedStrength=response.atRelease(release.chargeTicks());
                phase.particles.chargeInputs(phase.committedStrength,0);
            }
        }
        phase.start(0);
        contacts.add(phase);
    }
    public static void chainHit(ChainLightningHitPacket hit){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        var owner=level.getEntity(hit.owner());
        if(!(owner instanceof net.minecraft.world.entity.LivingEntity caster)||!hit.ownerUuid().equals(owner.getUUID()))return;
        if(hit.primary()&&resources!=null&&definitions.chainBeam!=null&&hit.start().distanceToSqr(hit.end())>0){
            var source=definitions.values.get(new Key(1232050831L,Role.CHAIN_BEAM));
            float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            double started=level.getGameTime()+partial;
            for(int branch=0;branch<2;branch++){
                var beam=new NativeChainLightningBeam(definitions.chainBeam,branch,hit.start(),hit.end(),started);
                var phase=new Phase(owner,1232050831L,hit.cast(),null,hit.start(),source,branch);
                phase.particles.chainBeam=beam;
                beam.place(phase.particles,caster,partial,started);
                phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(beam.seconds);
                phase.start(0);
                contacts.add(phase);
            }
        }
        if(hit.target()<0)return;
        var target=level.getEntity(hit.target());
        if(target==null||!hit.targetUuid().equals(target.getUUID()))return;
        var role=hit.primary()?Role.CHAIN_PRIMARY:Role.CHAIN_SECONDARY;
        for(var source:definitions.chainHits.getOrDefault(role,List.of())){
            var phase=new Phase(owner,1232050831L,hit.cast(),null,hit.end(),source,target.getId());
            phase.recipient=target;
            phase.chestSound=source.audioChest();
            float seconds=source.recipientTimer().duration(key->{
                float value=phase.scalar(Integer.parseUnsignedInt(key,16));
                return new float[]{value,value,value,value};
            });
            phase.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(seconds);
            if(phase.particles!=null){
                phase.particles.fixedDirection(hit.end().subtract(hit.start()));
                // First contact: 80C311F7 channel 0 binds 80C311E1's selector 10
                // (B80960, remaining time) and forwards it to local 414428AF.
                phase.particles.timedRecipient(target,phase.lifetime,source.recipientTimerChannel());
            }
            phase.audio.bindRecipient(target);
            phase.start(0);
            contacts.add(phase);
        }
    }
    public static void discharge(BallLightningWavePacket event){
        var level=Minecraft.getInstance().level;
        if(level==null||Minecraft.getInstance().player==null)return;
        var owner=level.getEntity(event.owner());
        if(owner==null||!event.ownerUuid().equals(owner.getUUID()))return;
        long inventory=1232050830L;
        var field=contacts.stream().filter(p->event.projectile().equals(p.ballProjectile)).findFirst().orElse(null);
        if(event.wave()==BallLightningWavePacket.FIELD_CANCELLED){
            if(field!=null){field.ballProjectile=null;field.stop();}
            return;
        }
        if(event.wave()>1)NativeArcSkillAudio.placedWork(inventory,0x80C3B07C,8,owner,event.cast(),event.point(),event.wave());
        if(field==null){
            field=new Phase(owner,inventory,event.cast(),null,event.point(),definitions.values.get(new Key(inventory,Role.CONTACT)),event.projectile().hashCode());
            field.ballProjectile=event.projectile();
            if(field.particles!=null)field.particles.fixedDirection(event.direction());
            contacts.add(field);
            field.start(0);
        }
        var role=event.wave()==1?Role.WAVE_START:Role.WAVE_REPEAT;
        var wave=new Phase(owner,inventory,event.cast(),null,event.point(),definitions.values.get(new Key(inventory,role)),event.projectile().hashCode()^event.wave());
        if(wave.particles!=null)wave.particles.fixedDirection(event.direction());
        if(event.last()){
            field.ballProjectile=null;
            wave.retireField=field;
        }
        contacts.add(wave);
        wave.start(0);
    }
    private static void dispatch(ArcGrenadeContactPacket event){
        var level=Minecraft.getInstance().level;
        if(level==null||Minecraft.getInstance().player==null)return;
        var owner=level.getEntity(event.owner());

        if(owner==null||!owner.getUUID().equals(event.ownerUuid()))return;
        if(event.kind()==ArcGrenadeContactPacket.Kind.SPIKE_ENTER||event.kind()==ArcGrenadeContactPacket.Kind.SPIKE_EXIT){
            var subject=level.getEntity(event.targetId());
            if(subject==null||!subject.getUUID().equals(event.subject()))return;
            var exposure=new Exposure(owner,subject,event.paid(),event.inventory());
            if(event.kind()==ArcGrenadeContactPacket.Kind.SPIKE_ENTER)exposures.add(exposure);
            else exposures.remove(exposure);
            return;
        }
        if(event.kind()==ArcGrenadeContactPacket.Kind.CHILD_TERMINAL){
            var definition=definitions.values.get(new Key(event.inventory(),Role.CHILD_TERMINAL));
            if(definition==null)return;
            var phase=new Phase(owner,event.inventory(),event.paid(),null,event.point(),definition,event.subject().hashCode());
            if(phase.particles!=null)phase.particles.fixedDirection(event.direction());
            phase.start(0);
            contacts.add(phase);
            return;
        }
        if(event.kind()==ArcGrenadeContactPacket.Kind.RECIPIENT){
            if(!(level.getEntity(event.targetId()) instanceof net.minecraft.world.entity.LivingEntity target)||!target.getUUID().equals(event.subject()))return;
            var hit=definitions.values.get(new Key(event.inventory(),Role.VOID_HIT));
            if(hit!=null){
                // Work29 -> 3F31 creates the timed actor on the accepted target,
                // including independent hits on different targets of a single cast.
                var phase=new Phase(owner,event.inventory(),event.paid(),null,target.position(),hit,target.getId());
                phase.recipient=target;
                phase.voidRecipient=true;
                phase.chestSound=hit.audioChest();
                phase.audio.bindRecipient(target);
                phase.particles.timedRecipient(target,phase.lifetime);
                phase.start(0);
                contacts.add(phase);
                return;
            }
            if(event.fieldAge()<0)createRecipient(owner,target,event,contacts);
            else if(!NativeArcPulsePresentation.receiveHit(event)){
                for(var phase:contacts)if(!phase.definition.recipientQueries().isEmpty()&&phase.owner==owner&&phase.paid==event.paid()&&phase.inventory==event.inventory()){
                    phase.selected(event);break;
                }
            }
            return;
        }
        for(var role:List.of(Role.CONTACT,Role.CONTACT_MAIN)){
            var definition=definitions.values.get(new Key(event.inventory(),role));
            if(definition!=null){
                var phase=new Phase(owner,event.inventory(),event.paid(),null,event.point(),definition);
                // Both branches belong to the same field. CONTACT group 1 repeats
                // forever; its Work23 must retire when this field leaves tracking.
                if(event.kind()==ArcGrenadeContactPacket.Kind.TRACKED_FIELD){
                    phase.fieldAnchor=event;
                    phase.followField=role==Role.CONTACT_MAIN;
                }
                if(definition.guardianBody()){
                    phase.recipient=owner;
                    if(phase.particles!=null)phase.particles.recipient(owner,0,-1);
                }else if(phase.particles!=null)phase.particles.contactFrame(event.direction());
                phase.start(0);contacts.add(phase);
            }
        }
    }
    private static void createRecipient(Entity owner,Entity target,ArcGrenadeContactPacket event,List<Phase> destination){
        // Both flash phases use the first phase's source query, in declaration order.
        FlashQuery flash=null;
        float sourceDistance=(float)(event.distanceToBounds()*com.atlanticpho.destiny2mod.ability.NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
        for(var role:List.of(Role.RECIPIENT_BODY,Role.PULSE_RECIPIENT,Role.RECIPIENT,Role.FLASH_RECIPIENT,Role.FLASH_RECIPIENT_PARTICLES)){
            if(role==Role.RECIPIENT&&target!=Minecraft.getInstance().player)continue;
            var definition=definitions.values.get(new Key(event.inventory(),role));
            if(definition==null)continue;
            if(role==Role.FLASH_RECIPIENT)flash=definition.flash();
            if(flash!=null&&sourceDistance>flash.radius())continue;
            var phase=new Phase(owner,event.inventory(),event.paid(),null,target.position(),definition,event.subject().hashCode()^event.fieldAge());
            phase.recipient=target;
            phase.audio.bindRecipient(target);
            if(flash!=null){
                phase.flashStrength=flash.strength(sourceDistance,event.viewDot());
                phase.lifetime=flash.lifetime(target instanceof net.minecraft.world.entity.player.Player);
            }
            phase.chestSound=role==Role.RECIPIENT_BODY;
            if(phase.particles!=null)phase.particles.recipient(target,phase.flashStrength,phase.lifetime);
            if(role==Role.PULSE_RECIPIENT&&phase.particles!=null)phase.particles.beam(target,event.point());
            phase.start(0);destination.add(phase);
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();if(mc.isPaused())return;
        ClientLevel level=mc.level;
        ArcAspectView.tick(level);
        NativeArcWarlockBodyEffect.prune(level);
        if(incomingLevel!=level){incoming.clear();incomingLevel=level;}
        if(level==null){heldActors.clear();exposures.clear();}
        chargedThrows.keySet().removeIf(pl->pl.level()!=level||pl.isRemoved()||!chargedThrow(pl));
        if(mc.player!=null&&!incoming.isEmpty()){
            incoming.forEach(NativeArcGrenadePhases::dispatch);
            incoming.clear();
        }
        for(var iter=tracked.iterator();iter.hasNext();){
            Entity e=iter.next();
            if(e.isRemoved()||e.level()!=level){
                var phase=flights.remove(e);
                if(phase!=null){
                    phase.stop();
                    if(e.level()==level){
                        // Removal ends 3987B's attachment. Slot18 alone leaves
                        // 31D32's core at the hit point after its carrier is gone.
                        if(phase.particles!=null&&(phase.definition.sequence()==0x80C31D32
                                ||com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.voidSuper(phase.inventory)))
                            phase.particles.detachCarrier();
                        contacts.add(phase);
                    }else phase.close();
                }
                iter.remove();continue;
            }
            if(mc.player==null)continue;
            long inventory,paid,birth;Entity owner;boolean landed,derived;
            if(e instanceof PulseGrenadeEntity carrier){
                derived=carrier.isDerivedProjectile();
                inventory=carrier.inventoryHash();paid=carrier.paidCast();birth=carrier.birthTick();
                owner=level.getEntity(carrier.ownerId());landed=carrier.detonated();
            }else{
                var carrier=(GuardianSkillProjectileEntity)e;
                derived=carrier.isDerivedProjectile();
                inventory=carrier.inventoryHash();paid=carrier.castIdentity();birth=carrier.birthGameTime();
                owner=carrier.getOwner();landed=carrier.isResting();
            }
            if(landed){
                var binding=definitions.values.get(new Key(inventory,derived?Role.CHILD:Role.FLIGHT));
                if(binding!=null&&binding.clock()!=null){
                    boolean attached=e instanceof GuardianSkillProjectileEntity&&binding.clock().retain_at_attachment();
                    boolean contactTimer=e instanceof PulseGrenadeEntity visual&&visual.firstSupportTick()>=0
                            &&level.getGameTime()-visual.firstSupportTick()<=Math.ceil(binding.clock().maximum()*20);
                    if(attached||contactTimer)landed=false;
                }
            }
            if(landed){
                if(e instanceof GuardianSkillProjectileEntity carrier&&carrier.restingOnBlock()){
                    var grounded=definitions.values.get(new Key(inventory,Role.GROUNDED_DEPLOYMENT));
                    if(grounded!=null){
                        var phase=flights.get(e);
                        if(paid<=0||owner==null)continue;
                        if(phase==null||phase.definition!=grounded){
                            if(phase!=null){phase.stop();contacts.add(phase);}
                            phase=new Phase(owner,inventory,paid,e,e.position(),grounded);
                            flights.put(e,phase);
                            phase.startTracked(level.getGameTime()-carrier.restStartTick());
                        }
                        phase.tick();continue;
                    }
                }
                var phase=flights.remove(e);
                if(phase!=null){phase.stop();contacts.add(phase);}
                iter.remove();continue;
            }
            if(paid<=0||birth<0||owner==null)continue;
            var phase=flights.get(e);
            if(phase==null){
                var definition=definitions.values.get(inventory==2625980631L&&e instanceof GuardianSkillProjectileEntity sickle
                        ?new Key(inventory,Role.STASIS_EVENT,sickle.stormSickle()?0x80C31EEC:0x80C31EB3)
                        :new Key(inventory,derived?Role.CHILD:Role.FLIGHT));
                if(definition==null){if(inventory!=0)iter.remove();continue;}
                phase=new Phase(owner,inventory,paid,e,e.position(),definition);
                flights.put(e,phase);
                long age=Math.max(0,level.getGameTime()-birth);
                if(definitions.values.containsKey(new Key(inventory,Role.GROUNDED_DEPLOYMENT)))phase.startTracked(age);
                else phase.start(age/20f);
            }
            phase.tick();
        }
        spikeViews(level);
        if(!heldActors.isEmpty())startHeld(level);
        for(var it=pendingWalls.iterator();it.hasNext();){
            var wall=it.next();
            if(wall.owner().level()!=level||wall.owner().isRemoved()||mc.player==null||level.getGameTime()>=wall.event().serverEnd()){
                it.remove();continue;
            }
            if(level.getGameTime()<wall.start())continue;
            it.remove();
            startVoid(wall.owner(),wall.event(),wall.role(),wall.point(),wall.axis(),wall.start());
        }
        for(var it=contacts.iterator();it.hasNext();){
            var phase=it.next();
            if(phase.hand!=null&&!heldActors.containsKey(phase.owner)||phase.owner.level()!=level||mc.player==null||phase.owner.isRemoved()||phase.recipient!=null&&phase.recipient.isRemoved()){phase.close();it.remove();continue;}
            if(phase.stasisActor&&phase.voidField&&!phase.stasisOwnerActive())phase.endField();
            if(phase.fieldAnchor!=null&&!phase.updateFieldAnchor()){
                phase.close();it.remove();continue;
            }
            if(phase.relic!=null&&!VoidAspectView.relicActive(phase.paid)){
                phase.close();it.remove();continue;
            }
            phase.tick();
            if(phase.finished()){phase.close();it.remove();}
        }
    }
    private static long creationKey(int parent,int work){return ((long)parent<<32)|Integer.toUnsignedLong(work);}
    public static void chaosBeamFrame(com.atlanticpho.destiny2mod.network.ChaosReachBeamStartPacket packet){
        NativeArcWarlockBodyEffect.beamFrame(packet);
        if(packet.spawnEndpointChild())chaosBeamEndpoint(packet.actorId(),packet.castIdentity(),packet.rayTick(),packet.sampledTick(),packet.endpoint(),packet.direction());
    }
    /** The first paid beam ray starts G11. Its W19 samples the later authoritative target on birth. */
    public static void chaosBeamEndpoint(int actorId,long paid,long rayTick,long sampledTick,Vec3 endpoint,Vec3 direction){
        var client=Minecraft.getInstance();
        if(resources==null||client.level==null||!(client.level.getEntity(actorId) instanceof AbstractClientPlayer owner)
                ||!owner.isAlive()||!NativeChaosReachMotion.active(actorId,paid,client.getTimer().getGameTimeDeltaPartialTick(false)))return;
        var definition=definitions.chaosBeam;
        for(var existing:contacts)if(existing.owner==owner&&existing.paid==paid&&existing.definition==definition)return;
        var phase=new Phase(owner,NativeChaosReachMotion.INVENTORY,paid,null,endpoint,definition);
        var delta=phase.particles.space.vectorFromMc(direction);
        float[] rotation=NativeSolarSpawnTransform.fromBeamTargetDelta(
                new float[]{(float)delta.x,(float)delta.y,(float)delta.z,0},resources.math());
        // The beam component writes selector 7; W19's kind-25 query reads its slot zero.
        phase.particles.routes.storeOriginalExternalPose(7,new NativeSolarWork33.Pose(rotation,phase.particles.ownerPose().positionScale()));
        phase.start(0);
        long step=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        for(long frame=0;frame<3*(sampledTick-rayTick)&&!phase.finished();frame++)phase.advance(step);
        contacts.add(phase);
    }
    static Phase createImpactChild(Entity owner,long inventory,long cast,Vec3 point,int parent,int work,float observedAge){
        var source=Objects.requireNonNull(definitions.creations.get(creationKey(parent,work)),"Missing grenade child definition");
        var child=new Phase(owner,inventory,cast,null,point,source.child());
        child.audioVisibleFrom=NativeSolarGrenadePhaseClock.toSourceTicks(observedAge);
        child.start(0);
        return child;
    }
    static void surfaceChild(Phase parent,int wrapper,NativeSolarWork16.Frame frame,Map<Integer,NativeSolarWork33.Pose> external){
        surfaceChild(parent.owner,parent.inventory,parent.paid,parent.particles.space,parent.children,parent.particles.aspectOwner,wrapper,frame,external);
    }
    static void surfaceChild(Entity owner,long inventory,long paid,NativeSolarMcSpace from,List<Phase> children,
                             boolean aspectOwner,int wrapper,NativeSolarWork16.Frame frame,Map<Integer,NativeSolarWork33.Pose> external){
        var definition=definitions.values.get(new Key(inventory,Role.SURFACE_CHILD,wrapper));
        if(definition==null)throw new IllegalStateException("Surface wrapper was not prepared: "+Integer.toHexString(wrapper));
        var p=frame.positionAndScale();
        var point=from.positionToMc(p[0],p[1],p[2]);
        var child=new Phase(owner,inventory,paid,null,point,definition,children.size()^wrapper);
        if(child.particles!=null){
            child.particles.aspectOwner=aspectOwner;
            child.particles.fixedRotation(new NativeSolarWork33.Pose(frame.quaternion(),p));
            for(var entry:external.entrySet()){
                var location=entry.getValue().positionScale();
                var world=from.positionToMc(location[0],location[1],location[2]);
                var local=child.particles.space.positionFromMc(world);
                child.particles.routes.storeOriginalExternalPose(entry.getKey(),new NativeSolarWork33.Pose(entry.getValue().rotation(),
                        new float[]{(float)local.x,(float)local.y,(float)local.z,location[3]}));
            }
            child.particles.independentActorFrame();
        }
        child.start(0);children.add(child);
    }
    static Phase detonation(Entity owner,long inventory,long paid,Vec3 point){
        var definition=Objects.requireNonNull(definitions.values.get(new Key(inventory,Role.DETONATION)));
        var phase=new Phase(owner,inventory,paid,null,point,definition);phase.start(0);return phase;
    }
    private record SurgeHit(Entity target,net.minecraft.world.phys.AABB bounds,boolean absorbed){}
    @NativeRenderLayout.Root
    static final class Phase implements NativeThermiteSourceTimeline.Host {
        boolean amplificationEnded;
        Map<UUID,SurgeHit> surgeHits;
        SurgeHit surgeHit;
        float surgeWeight;
        final Entity owner,carrier;
        Entity recipient;
        boolean chestSound;
        float flashStrength,liftAppliedZ,liftInputZ;
        long chargeWriterAt=-1;
        float committedStrength;
        float[] creationDirection;
        NativeFistsWholeAudio.Unit flashAudio;
        NativeArcGrenadeSurface surfaceResponse;
        boolean closed;
        UUID ballProjectile;
        Phase retireField;
        NativeFistsSurfaceLocalChannels projectionChannel;
        // 80C3B50B channels 0/1 come from two independent 91D1 works.
        // Channel 2 supplies the center in the same coordinates as the view matrix.
        private float[][] spotInputs;
        private Phase spotDecal;
        List<NativeFistsSurfaceProjection.Unit> projections;
        Map<Integer,NativeFistsWork29BodySurface> surfaces;
        // A query epoch exists only when its original Work29 actually starts.
        boolean queryStarted;
        final Map<Integer,Set<UUID>> actualWaveHits=new HashMap<>();
        final List<ArcGrenadeContactPacket> selectedHits=new ArrayList<>();
        final long inventory,paid;
        final List<Phase> children=new ArrayList<>();
        final Definition definition;
        final NativeArcGrenadeParticles particles;
        long sourceTime,lastGameTick,audioVisibleFrom;
        long lifetime;
        final float clockDuration;
        boolean carrierEnded;
        int particleStarts,particleEnds,workStarts,lightStarts;
        Vec3 point;
        ArcGrenadeContactPacket fieldAnchor;
        boolean followField;
        ArcAspectEvent.Kind aspect;
        int shieldExitGroup;
        private void finishShield(boolean broken){
            // MC adapter. Retire the model, then let the source channel gates
            // start the matching parallel child. G3 -> G4, G10 -> G11.
            aspect=null;
            shieldExitGroup=broken?11:4;
            if(particles!=null)particles.flightEnded=true;
        }
        Vec3 boltStart,boltHit,sweep,waveOrigin;
        ArcAspectTarget movingTarget;
        void aspectPose(){
            var forward=Vec3.directionFromRotation(0,owner.getYRot());
            switch(aspect){
                case TRACE -> {
                    var diff=owner.position().subtract(point);
                    point=point.add(diff.normalize().scale(Math.min(com.atlanticpho.destiny2mod.ability.ArcPassives.TRACE_SPEED,diff.length())));
                }
                case SHIELD -> point=owner.position();
                case SOUL_SHOT, SOUL_AMPLIFIED -> {
                    if(boltHit==null)return;
                    point=boltStart.lerp(boltHit,Math.min(1,(sourceTime+NativeSolarGrenadePhaseClock.toSourceTicks(.05f))/(double)Math.max(1,lifetime)));
                    particles.updatePose(point);
                    return;
                }
                case SOUL -> point=ArcAspectView.soulPoint(owner);
                case SENTRY -> {
                    if(definition.sequence()!=0x80C3C8D5)return;
                    point=owner.position();
                }
                case ASCEND, TEMPEST, SURGE -> point=owner.position();
                default -> {return;}
            }
            if(particles!=null){particles.updatePose(point);particles.fixedDirection(forward);}
        }
        com.atlanticpho.destiny2mod.entity.StasisCrystalEntity crystal;
        float crystalSize,crystalYaw;
        Vec3 lanceNormal;
        boolean victimFrozen;
        boolean stasisField,stasisActor,stasisMotion,lanceHeld,winterImpact,attachedSplinter;
        int splinterContacts;
        private void followLance(){
            if(owner instanceof AbstractClientPlayer player){
                var socket=GuardianPoseSockets.current(player,handView(player),GuardianPoseSockets.Socket.RIGHT_HAND);
                if(socket.isPresent()){
                    point=socket.get().worldPosition();
                    particles.updatePose(point);
                }
            }
        }
        Vec3 linkFrom,linkTo;
        boolean voidField,voidRecipient,chargedField,soulActor,siphon;
        boolean hellionSpawned;
        final SolarHellionChannels mortar;
        long lastMortarShot=-1;
        private void mortarCue(int sequence,long id){
            var next=definitions.values.get(new Key(inventory,Role.HELLION,sequence));
            if(next==null)return;
            var child=new Phase(owner,inventory,id,null,point,next);
            if(child.particles!=null)child.particles.mortarChannels(mortar);
            startChild(child);
        }
        private void sampleMortar(){
            mortar.update();
            particles.mortarChannels(mortar);
            // 80C3CBBB W1 and W2 write inverse 1.5 s and linear 1.1 s progress.
            // MC owns the shot epoch. All followers sample the same two channels.
            float elapsed=lastMortarShot<0?Float.POSITIVE_INFINITY:
                    NativeSolarWorkClock.ticksToSeconds(sourceTime-lastMortarShot);
            float flash=Math.max(0,1-elapsed/1.5f);
            float progress=lastMortarShot<0?0:Math.min(1,elapsed/1.1f);
            float timer=NativeSolarWorkClock.ticksToSeconds(Math.max(0,lifetime-sourceTime));
            particles.mortarInputs(timer,flash,progress);
            for(var child:children)if(child.particles!=null){
                child.particles.mortarChannels(mortar);
                child.particles.mortarInputs(timer,flash,progress);
            }
        }
        Entity linkTarget;
        Vec3 linkSource;
        long linkEnd,linkOwner;
        private void updateLink(){
            point=linkTarget.getBoundingBox().getCenter();
            if(particles==null)return;
            if(definition.sequence()==0x80C3411C)particles.chainEndpoints(linkSource.add(0,1.45,0),point);
            else if(definition.sequence()==0x80C3C684)particles.chainEndpoints(owner.getEyePosition(),point);
            else particles.updatePose(point);
        }
        boolean guardHeld,guardPulse;
        com.atlanticpho.destiny2mod.network.VoidAspectEvent relic;
        // MC lifetime supplies the countdown port on 80C35A35. A refreshed
        // ammo value is not a new equipment instance or a new timer.
        private NativeFistsControlTagStorage.State inputOwner;
        private int heldControl;
        private NativeFistsHudOwnership.Unit hud;
        private long surgeCameraAt=-1;
        private float surgeFov;
        private void endEquipped(int kind){
            if(kind==21)VoidAspectView.equippedCamera(paid,null);
            if(kind==65&&inputOwner!=null){
                inputOwner.actualChange(heldControl,false);
                inputOwner=null;
            }
        }
        float releaseSeconds;
        float relicSeconds(){return Math.max(0,VoidAspectView.relicEnd(paid)-owner.level().getGameTime())/20f;}
        float equipped(){return relic.kind()==com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.CARRY?1:0;}
        void updateRelic(){
            point=VoidAspectView.relicOrigin(paid,(AbstractClientPlayer)owner);
            if(particles!=null){
                particles.scalar("6A1C27EE",equipped());
                particles.scalar("6530DAFC",relicSeconds());
                VoidAspectView.placeRelic(paid,particles,point);
            }
        }
        float blocked;
        long guardUntil;
        void guardAmount(float amount){
            blocked=amount;
            if(particles!=null)particles.guardAmount(blocked,definition.sequence());
        }
        int drainTargets;
        private boolean sampleDrain(){
            int count=VoidAspectView.siphonTargets(paid);
            if(count<0)return false;
            drainTargets=count;
            if(particles!=null&&definition.sequence()==0x80C3C588){
                particles.scalar("BF54EA70",count>0?1:0);
                particles.scalar("29BA1F3B",count);
            }
            return true;
        }
        float arrowVariant;
        boolean modifiedShield;
        Stage hand;
        Exposure exposure;
        boolean consumeStarted;
        private void followHand(){
            var player=(AbstractClientPlayer)owner;
            var joint=NativeSolarMcSockets.phaseHandPose(player,handView(player),GuardianPoseSockets.Socket.LEFT_HAND_EFFECT,particles.space);
            if(joint.isEmpty())return;
            point=particles.heldPose(joint.get());
        }
        Vec3 wallDirection;
        final NativeSolarGrenadeAudio audio;
        final NativeThermiteSourceTimeline timeline;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new HashMap<>();
        Phase(Entity owner,long inventory,long paid,Entity carrier,Vec3 point,Definition definition){
            this(owner,inventory,paid,carrier,point,definition,carrier==null?0:carrier.getUUID().hashCode());
        }
        Phase(Entity owner,long inventory,long paid,Entity carrier,Vec3 point,Definition definition,int allocationSeed){
            this.inventory=inventory;this.paid=paid;this.owner=owner;this.carrier=carrier;this.point=point;this.definition=definition;
            mortar=definition.mortar()==null?null:new SolarHellionChannels(definition.mortar());
            lifetime=definition.lifetimeTicks()>0?definition.lifetimeTicks():-1;
            var clock=definition.clock();
            clockDuration=clock==null?0:new NativeSolarWorkClock.SharedRandom((int)(paid^allocationSeed)).range(clock.minimum(),clock.maximum());
            var emitters=resources==null?Map.<Integer,NativeSolarWork4.Definition>of():resources.assets().arcGrenadeEmitters(definition.sequence());
            var kinds=definition.plan().workKinds();
            boolean needsPlacements=definition.sequence()==0x80C33690||definition.audioSelector()>=0||!definition.auxiliaryWorks().isEmpty()
                    ||kinds.contains(16)||kinds.contains(30)||kinds.contains(34);
            particles=resources!=null&&(needsPlacements||!emitters.isEmpty())
                    ?new NativeArcGrenadeParticles(owner,paid,carrier,point,resources,definition,allocationSeed):null;
            if(particles!=null)particles.inventory=inventory;
            audio=new NativeSolarGrenadeAudio(owner,paid,inventory,definition.sequence(),owner.getId()^allocationSeed,this::audioPoint,this::scalar);
            timeline=new NativeThermiteSourceTimeline(definition.plan(),(int)(paid^definition.sequence()^allocationSeed),this);
        }
        private Vec3 audioPoint(){
            if(definition.audioSelector()>=0){
                if(particles==null)return null;
                var placements=particles.particlePoses(definition.audioSelector(),null);
                if(placements.isEmpty())return null;
                var pose=placements.getFirst().positionScale();
                return particles.space.positionToMc(pose[0],pose[1],pose[2]);
            }
            if(recipient==null)return point;
            if(chestSound&&recipient instanceof net.minecraft.client.player.AbstractClientPlayer player){
                var mc=Minecraft.getInstance();
                var view=mc.getCameraEntity()==player&&mc.options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                return GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.CHEST).map(GuardianPoseSockets.Sample::worldPosition).orElse(null);
            }
            if(chestSound&&voidRecipient)return recipient.getBoundingBox().getCenter();
            // The original no-model socket lookup supplies the selected actor frame.
            return recipient.position();
        }
        void selected(ArcGrenadeContactPacket event){
            selectedHits.add(event);
        }
        private void consumeHits(){
            if(selectedHits.isEmpty()||!queryStarted)return;
            for(var it=selectedHits.iterator();it.hasNext();){
                var hit=it.next();
                long at=NativeSolarGrenadePhaseClock.toSourceTicks(hit.fieldAge()/20f);
                if(at>sourceTime)continue;
                var target=owner.level().getEntity(hit.targetId());
                if(target!=null&&!target.isRemoved()&&target.getUUID().equals(hit.subject())&&actualWaveHits.computeIfAbsent(hit.fieldAge(),age->new HashSet<>()).add(hit.subject()))
                    createRecipient(owner,target,hit,children);
                it.remove();
            }
        }
        private Vec3 surgeSweep;
        private NativeFistsVisualChannels.Context bodyMaterialGraph;
        private float bodyGraphStep;
        private void startBodyGraph(){
            var graph=definitions.bodyMaterialGraphs.get(definition.sequence());
            if(graph==null||particles==null)return;
            var programs=new NativeFistsVisualSourcePrograms(resources.math(),ignored->bodyGraphStep);
            bodyMaterialGraph=new NativeFistsVisualChannels.Context("arc_body/"+paid,graph.component(),graph,null,Map.of(),(context,key)->{
                if(key.equals("8B399753")){
                    float glide=scalar(0x8B399753);
                    return new float[]{glide,glide,glide,glide};
                }
                if(owner instanceof net.minecraft.client.player.AbstractClientPlayer player){
                    var parent=NativeFistsPlayerParentChannels.publishedContext(player);
                    if(parent!=null)return parent.exportedValue(key);
                }
                return null;
            },programs);
            // E17A0 keeps the original local cell when no current player exporter supplies it.
            var imports=bodyMaterialGraph.originalImportedEngineKeys("811C9DC5");
            bodyMaterialGraph.bindOriginalImportDomains(List.of(new NativeFistsVisualChannels.OriginalImportDomain(
                    "811C9DC5",List.of(),imports,"Current player export queried before local storage")));
            bodyMaterialGraph.beginFrame(sourceTime);
        }
        @NativeRenderLayout.FrameEntry
        void start(float age){
            lastGameTick=owner.level().getGameTime();
            sourceTime=NativeSolarGrenadePhaseClock.toSourceTicks(age);
            startBodyGraph();
            updateFlightClock();
            if(particles!=null)particles.time(sourceTime);
            if(definition.actionActor()==14&&age>0){
                // G15 evaluates and W31 writes on the first 60 Hz update of the accepted hold.
                chargeWriterAt=definitions.chargeResponse.sourceFrameTicks();sampleChargeInputs();
            }
            if(definition.sequence()==0x80C3CB7D)sampleMortar();
            if(!carrierEnded)timeline.start(age);
            // 39A3F shares 312C8 with 39A4E but owns one extra immediate
            // controlled W6. Its stop is attached to this carrier's Phase.stop.
            if(!carrierEnded&&definition.sequence()==0x80C312C8
                    &&carrier instanceof GuardianSkillProjectileEntity bolt&&bolt.wrathVoice())
                actorVoice=NativeArcSkillAudio.iceActor(owner,paid,inventory,0x80C31FD3,0,bolt::position,this);
            // 39466 +7640 -> 3987B. 31D7C W0 starts with this carrier,
            // separately from the visual sequence. stop() owns the companion.
            if(!carrierEnded&&carrier!=null&&definition.sequence()==0x80C31D32)
                actorVoice=NativeArcSkillAudio.flight(owner,paid,inventory,0x80C31D7C,0,carrier);
            // Flight sound is an independent component on each of 392BD and 393FC.
            if(!carrierEnded&&carrier!=null&&(definition.sequence()==0x80C31EB3||definition.sequence()==0x80C31EEC))
                actorVoice=NativeArcSkillAudio.iceActor(owner,paid,inventory,
                        definition.sequence()==0x80C31EB3?0x80C31EB6:0x80C31EED,0,carrier::position,this);
            // Each controlled cue follows the MC actor that owns its lifetime.
            if(inventory==com.atlanticpho.destiny2mod.ability.SolarPassives.GAMBLE&&!carrierEnded){
                if(definition.sequence()==0x80C33E7E&&carrier!=null)
                    actorVoice=NativeArcSkillAudio.gamble(owner,paid,NativeArcSkillAudio.GambleSound.FLIGHT,carrier::position);
                if(definition.sequence()==0x80C33EA2&&gambleShot)
                    NativeArcSkillAudio.gamble(owner,paid,NativeArcSkillAudio.GambleSound.SHOT,()->point);
                if(definition.sequence()==0x80C33EC1)
                    actorVoice=NativeArcSkillAudio.gamble(owner,paid,NativeArcSkillAudio.GambleSound.BURN,()->point);
            }
        }
        private static final long FRAME_TICKS=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        void startTracked(long ageGameTicks){startTracked(ageGameTicks,true);}
        void startTracked(long ageGameTicks,boolean trackingReplay){
            long observedAt=3*Math.max(0,ageGameTicks)*FRAME_TICKS;
            // Catch up the simulation for both cases. A live packet arriving after the
            // server tick still owns its initial sound. Only tracking replays skip it.
            audioVisibleFrom=trackingReplay?observedAt:0;
            start(0);
            restoreToObservation(observedAt,this::finished,this::advance);
        }
        static void restoreToObservation(long observedAt,java.util.function.BooleanSupplier finished,java.util.function.LongConsumer advance){
            // Sequential blocking groups start their next child on a source frame boundary.
            // Passing a single elapsed value to the root loses these birth times.
            for(long at=0;at<observedAt&&!finished.getAsBoolean();at+=FRAME_TICKS)advance.accept(FRAME_TICKS);
        }
        // Server receipts are shared only within this release. Consume a target
        // once, at the first authored contact volume that actually contains it.
        private void surgeContact(NativeThundercrashEffects.Contact contact){
            if(surgeHits==null||surgeHits.isEmpty()||particles==null)return;
            var poses=particles.poses(contact.frame());
            if(poses.isEmpty())return;
            var pose=poses.getFirst();
            var frame=new NativeSolarWork16.Frame(pose.rotation(),pose.positionScale());
            for(var it=surgeHits.values().iterator();it.hasNext();){
                var hit=it.next();
                var target=hit.target();
                if(target.isRemoved()){it.remove();continue;}
                Float weight=NativeThundercrashContacts.proximity(contact,frame,hit.bounds(),particles.space,resources.math());
                if(weight==null||!(weight>0))continue;
                it.remove();
                int sequence=contact.sequence()==0x80C3369F?0x80C3391E:0x80C33DF3;
                var action=definitions.values.get(new Key(inventory,Role.ASPECT,sequence));
                var child=new Phase(owner,inventory,paid,null,hit.bounds().getCenter(),action,target.getId());
                child.surgeHit=hit;
                child.surgeWeight=weight;
                startChild(child);
                var body=definitions.values.get(new Key(inventory,Role.RECIPIENT_BODY));
                surgeRecipient(body,target,body.lifetimeTicks(),true);
                // Both Work29 definitions reference 80C3B959. The server marks
                // the victim before the confirmed impact. Use its timer, never
                // send a blind event or start the flash recipient screen.
                for(var mark:definitions.chainHits.getOrDefault(Role.CHAIN_PRIMARY,List.of())){
                    if(mark.sequence()!=0x80C311F6)continue;
                    var jolted=new Phase(owner,inventory,paid,null,target.position(),mark,target.getId());
                    jolted.bindJolt(target);
                    startChild(jolted);
                    surgeRecipient(definitions.values.get(new Key(inventory,Role.FLASH_RECIPIENT_PARTICLES)),
                            target,jolted.lifetime,false);
                }
                if(target==Minecraft.getInstance().player)
                    surgeRecipient(definitions.values.get(new Key(inventory,Role.RECIPIENT)),target,body.lifetimeTicks(),false);
            }
        }
        private void bindJolt(Entity target){
            recipient=target;
            audio.bindRecipient(target);
            float seconds=definition.recipientTimer().duration(key->{
                float value=scalar(Integer.parseUnsignedInt(key,16));
                return new float[]{value,value,value,value};
            });
            lifetime=NativeSolarGrenadePhaseClock.toSourceTicks(seconds);
            if(particles!=null)particles.timedRecipient(target,lifetime,definition.recipientTimerChannel());
        }
        private void surgeRecipient(Definition source,Entity target,long duration,boolean chest){
            var phase=new Phase(owner,inventory,paid,null,target.position(),source,target.getId());
            phase.recipient=target;
            phase.audio.bindRecipient(target);
            phase.chestSound=chest;
            phase.lifetime=duration;
            if(phase.particles!=null)phase.particles.recipient(target,0,duration);
            startChild(phase);
        }
        private void startChild(Phase child){
            child.surgeHits=surgeHits;
            if(child.particles!=null&&(definition.arcAspect()||particles!=null&&particles.aspectOwner))
                child.particles.aspectOwner=true;
            child.audioVisibleFrom=Math.max(0,audioVisibleFrom-sourceTime);
            child.start(0);
            children.add(child);
        }
        private boolean updateFieldAnchor(){
            var actor=owner.level().getEntity(fieldAnchor.targetId());
            if(!(actor instanceof PulseGrenadeEntity field)||field.isRemoved()
                    ||!field.getUUID().equals(fieldAnchor.subject())||field.ownerId()!=owner.getId()
                    ||field.paidCast()!=paid||field.inventoryHash()!=inventory)return false;
            if(followField&&field.detonated()){
                point=field.position();
                if(particles!=null)particles.updatePose(point);

            }
            return true;
        }
        private void followMortar(float partial){
            float elapsed=lastMortarShot<0?-1f:
                    NativeSolarWorkClock.ticksToSeconds(sourceTime-lastMortarShot)+partial/20f;
            point=com.atlanticpho.destiny2mod.ability.SolarHellionPose.follow(owner,partial,elapsed);
            particles.updatePose(point);
            for(var child:children)if(child.particles!=null)child.particles.updatePose(point);
        }
        void collect(float partial,List<NativeArcGrenadeParticles> result){
            if(voidField&&definition.sequence()==0x80C3CB7D)followMortar(partial);
            if(hand!=null)followHand();
            if(particles!=null&&particles.chainBeam!=null)advanceBeam(partial);
            if(definition.audioSelector()>=0)audio.publishPending();
            if(particles!=null&&(!particles.batch.empty()||particles.hasFlightModel()||particles.auxiliary!=null&&particles.auxiliary.hasLive())){particles.renderFrame(partial);result.add(particles);}
            for(var child:children)child.collect(partial,result);
        }
        boolean finished(){
            if(voidField&&(stasisField||roamingBound||crystal!=null&&!crystal.isRemoved()))return false;
            if(spotInputs!=null&&sourceTime<lifetime&&!closed)return false;
            if(projections!=null)for(var projection:projections)if(projection.pendingRenderer())return false;
            return movingTarget==null&&!((voidField||aspect==ArcAspectEvent.Kind.SOUL||aspect==ArcAspectEvent.Kind.SHIELD)&&definition.rigidModel()!=null)&&children.isEmpty()&&!timeline.active()&&audio.idle()&&(flashAudio==null||flashAudio.released())&&(surfaceResponse==null||surfaceResponse.released())&&(particles==null||particles.batch.empty());}
        // Work16 creates independent actors. Only the MC collision query and the
        // random seed are host-owned. The axes, speed range and count are authored.
        Vec3 fragmentVelocity;
        private void scatter(Definitions.Creation creation,NativeSolarWork33.Pose attachment,Vec3 origin,int work){
            var spec=creation.scatter();
            var math=resources.math();
            var axes=NativeSolarSpawnTransform.axes(NativeSolarSpawnTransform.compose(attachment.rotation(),spec.rotation(),math));
            var random=new NativeSolarWorkClock.SharedRandom((int)(paid^definition.sequence()^work));
            for(int i=0;i<spec.angular()*spec.radial();i++){
                var direction=NativeSolarSpawnDistribution.sample(axes.forward(),axes.perpendicular(),
                        i/spec.angular(),spec.radial(),i%spec.angular(),spec.angular(),spec.lo(),spec.hi(),
                        spec.exponent(),spec.jitter(),spec.jitter(),spec.offset(),random,math);
                random.range(1,1);
                float speed=random.range(spec.speed()[0],spec.speed()[1]);
                var velocity=particles.space.vectorToMc(direction[0],direction[1],direction[2],speed);
                var fragment=new Phase(owner,inventory,paid,null,origin,creation.child(),i+1);
                fragment.fragmentVelocity=velocity;
                fragment.particles.independentActorFrame();
                fragment.particles.fixedDirection(velocity);
                startChild(fragment);
            }
        }
        private void advanceFragment(long step){
            // 80C34185 +70/+74 controls the time limit. Resolve earlier MC contacts on the swept segment.
            double dt=NativeSolarWorkClock.ticksToSeconds(step);
            var nextVelocity=fragmentVelocity.add(0,-com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(
                    com.atlanticpho.destiny2mod.ability.NativeSkillMetric.HOST_ACCELERATION)*dt,0);
            var to=point.add(fragmentVelocity.add(nextVelocity).scale(.5*dt));
            var hit=owner.level().clip(new net.minecraft.world.level.ClipContext(point,to,
                    net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,owner));
            boolean contact=hit.getType()!=net.minecraft.world.phys.HitResult.Type.MISS;
            if(contact)to=hit.getLocation();
            var bodies=owner.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                    new net.minecraft.world.phys.AABB(point,to).inflate(.01),e->e!=owner&&e.isAlive()&&!e.isSpectator());
            for(var body:bodies){
                var box=body.getBoundingBox();
                if(box.contains(point))continue;
                var clip=box.clip(point,to);
                if(clip.isPresent()){to=clip.get();contact=true;}
            }
            point=to;
            particles.updatePose(to);
            particles.fixedDirection(nextVelocity);
            if(!contact&&sourceTime<lifetime){fragmentVelocity=nextVelocity;return;}
            fragmentVelocity=null;
            stop();
            var end=definitions.values.get(new Key(inventory,Role.SOURCE_CHILD,0x80C3418F));
            var impact=new Phase(owner,inventory,paid,null,to,end);
            impact.particles.fixedDirection(nextVelocity);
            impact.particles.routes.storeOriginalExternalPose(13,impact.particles.ownerPose());
            startChild(impact);
        }
        boolean gambleShot;
        private List<java.util.function.Consumer<Vec3>> chestCues;
        void awaitChest(java.util.function.Consumer<Vec3> cue){
            if(chestCues==null)chestCues=new ArrayList<>();
            chestCues.add(cue);
        }
        NativeArcSkillAudio.ActorVoice actorVoice;
        // The grounded stride playlist has its own companion, independent of the super bed.
        NativeArcSkillAudio.ActorVoice strideVoice;
        private boolean roamingBound;
        private boolean stasisOwnerActive(){
            if(!owner.isAlive())return false;
            if(!stasisMotion||!(owner instanceof net.minecraft.world.entity.LivingEntity player))return true;
            if(iceSuperBody()){
                // Initial animation owns the windup. On payment the same cast's server
                // reservoir takes over, independent of its subsequent attack animations.
                var live=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
                if(live!=null&&live.inventoryHash()==inventory&&live.castId()==paid){
                    long now=owner.level().getGameTime();
                    long remaining=live.remaining()-Math.max(0,now-live.serverTick());
                    if(remaining<=0)return false;
                    roamingBound=true;
                    long until=sourceTime+3*FRAME_TICKS*(Math.max(0,now-lastGameTick)+remaining);
                    if(lifetime!=until){
                        lifetime=until;
                        particles.renewStatus(until);
                    }
                    return true;
                }
                if(roamingBound)return false;
            }
            return com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player)==paid;
        }
        private boolean quakeBody(){
            return definition.sequence()==0x80C31662||definition.sequence()==0x80C31665;
        }
        private boolean iceSuperBody(){
            return quakeBody()||definition.sequence()==0x80C315E2||definition.sequence()==0x80C315E6;
        }
        private void stopStride(){
            if(strideVoice!=null){
                strideVoice.stop();
                strideVoice=null;
            }
        }
        private long motionEnd;
        boolean marked(){return definition.sequence()==0x80C3D100||definition.sequence()==0x80C3D0E4;}
        void tick(){
            if(motionEnd!=0&&(owner.level().getGameTime()>=motionEnd||owner.isRemoved()||!owner.isAlive())){
                motionEnd=0;
                stop();
            }
            if(marked()){
                point=recipient.getBoundingBox().getCenter();
                if(particles!=null)particles.updatePose(point);
            }
            if(aspect!=null)aspectPose();
            if(relic!=null)updateRelic();
            if(linkTarget!=null){
                if(linkTarget.isRemoved()||!linkTarget.isAlive()||owner.level().getGameTime()>=linkEnd){
                    linkTarget=null;
                    stop();
                }else updateLink();
            }
            if(guardHeld){
                if(!VoidAspectView.guarding(paid)){
                    guardHeld=false;
                    endField();
                }else{
                    point=guardOrigin(owner);
                    if(particles!=null){particles.updatePose(point);particles.fixedDirection(owner.getLookAngle());}
                }
            }
            if(guardPulse&&owner.level().getGameTime()>=guardUntil){
                guardPulse=false;
                stop();
            }
            if(siphon&&!sampleDrain()){
                siphon=false;
                stop();
            }

            if(soulActor){
                var track=VoidAspectView.companion(paid);
                if(track==null){endField();return;}
                point=soulPoint(owner,track);
                if(particles!=null)particles.updatePose(point);
            }
            if(hand!=null)followHand();
            if(lanceHeld)followLance();
            Entity moving=carrier!=null?carrier:definition.guardianBody()||definition.recipientTimer()!=null||voidRecipient?recipient:null;
            if(moving!=null&&!moving.isRemoved()){point=moving.position();if(particles!=null)particles.updatePose(point);}
            long tick=owner.level().getGameTime(),elapsed=tick-lastGameTick;
            if(elapsed<=0)return;
            lastGameTick=tick;
            if(particles!=null&&particles.chainBeam!=null){
                advanceBeam(0);
                return;
            }
            for(long remaining=3*elapsed;remaining>0;remaining--){
                advance(FRAME_TICKS,remaining-1);
            }
            advanceAudio(elapsed/20f);
        }
        private void advanceBeam(float partial){
            var beam=particles.chainBeam;
            double tick=owner.level().getGameTime()+partial;
            long elapsed=NativeSolarGrenadePhaseClock.toSourceTicks((float)(Math.max(0,tick-beam.startTick)/20));
            if(elapsed<=sourceTime)return;
            while(timeline.active()&&sourceTime<lifetime){
                long next=NativeChainLightningBeam.nextSourceSample(sourceTime,elapsed,lifetime);
                if(next==sourceTime)break;
                double sampleTick=beam.startTick+20d*NativeSolarWorkClock.ticksToSeconds(next);
                beam.place(particles,(net.minecraft.world.entity.LivingEntity)owner,partial,sampleTick);
                long delta=next-sourceTime;
                sourceTime=next;
                particles.time(next);
                timeline.advance(delta);
            }
            if(elapsed<lifetime){
                beam.place(particles,(net.minecraft.world.entity.LivingEntity)owner,partial,tick);
                return;
            }
            if(timeline.active())timeline.stopAll();
            // The emitter ends at impact; previously born particles retain their own expiry clocks.
            if(elapsed>sourceTime){
                sourceTime=elapsed;
                particles.time(elapsed);
            }
        }
        void advanceAudio(float dt){
            if(actorVoice!=null){
                if(iceSuperBody())actorVoice.audio().parameter(actorVoice.handle(),0x5033FF29,particles.superEnergy());
                if(lanceHeld)actorVoice.audio().parameter(actorVoice.handle(),0x414428AF,particles.fieldSeconds());
                if(definition.sequence()==0x80C31717){
                    actorVoice.audio().parameter(actorVoice.handle(),0x1161C1AC,scalar(0x1161C1AC));
                    actorVoice.audio().parameter(actorVoice.handle(),0xD16E1FA3,scalar(0xD16E1FA3));
                }
            }
            audio.frame(dt);
            if(surfaceResponse!=null)surfaceResponse.frame();
            if(flashAudio!=null){
                if(!timeline.active())flashAudio.endPaidOwner("recipient sequence ended");
                flashAudio.frame(sourceTime);
            }
            for(var child:children)child.advanceAudio(dt);
        }
        private void updateFlightClock(){
            if(definition.clock()==null||carrierEnded)return;
            float elapsed=definition.clock().elapsed(carrier,sourceTime);
            if(particles!=null)particles.flightClock(elapsed,clockDuration);
            if(elapsed>=0&&elapsed>=clockDuration){
                carrierEnded=true;
                if(particles!=null)particles.flightEnded=true;
                stop();
            }
        }
        float chargeStrength(){
            return chargeWriterAt<0?committedStrength:definitions.chargeResponse.sample(sourceTime-chargeWriterAt);
        }
        void sampleChargeInputs(){
            if(particles!=null)particles.chargeInputs(chargeStrength(),sourceTime/NativeSolarGrenadePhaseClock.SOURCE_UNITS_TO_TICKS);
        }
        void advance(long step){advance(step,0);}
        void advance(long step,long remainingFrames){
            if(linkFrom!=null&&sourceTime<lifetime){
                point=linkFrom.lerp(linkTo,Math.min(1,(sourceTime+step)/(double)lifetime));
                particles.updatePose(point);
            }
            for(var it=children.iterator();it.hasNext();){
                var child=it.next();
                if(child.recipient!=null&&child.recipient.isRemoved()){child.close();it.remove();continue;}
                child.advance(step,remainingFrames);
                if(child.finished()){child.close();it.remove();}
            }
            if(definition.sequence()==0x80C311B3||definition.sequence()==0x80C311D2){
                point=owner.position();
                particles.updatePose(point);
                particles.fixedDirection(Vec3.directionFromRotation(0,owner.getYRot()));
            }
            if(movingTarget!=null){
                var motion=movingTarget;
                boolean terminal=motion.advance(owner,NativeSolarWorkClock.ticksToSeconds(step));
                point=motion.point;
                particles.updatePose(point);
                boolean delayed=motion.source.terminal()==definition.sequence();
                if(terminal){
                    movingTarget=null;

                    if(delayed){
                        start(0);
                        return;
                    }
                    particles.flightEnded=true;
                    stop();
                    var target=definitions.values.get(new Key(inventory,Role.ASPECT,motion.source.terminal()));
                    startChild(new Phase(owner,inventory,paid,null,point,target,motion.seed));
                    return;
                }
                if(delayed)return;
            }
            sourceTime+=step;
            if(fragmentVelocity!=null)advanceFragment(step);
            if(definition.sequence()==0x80C3CB7D&&voidField){
                followMortar(1f);
                if(!hellionSpawned&&sourceTime>=NativeSolarGrenadePhaseClock.toSourceTicks(.4f)){
                    hellionSpawned=true;
                    mortarCue(0x80C3CBF0,paid);
                }
                sampleMortar();
            }
            if(waveOrigin!=null&&sourceTime-step<lifetime){
                point=waveOrigin.add(sweep.scale(Math.min(1.0,sourceTime/(double)lifetime)));
                particles.updatePose(point);
            }
            if(bodyMaterialGraph!=null){
                bodyGraphStep=NativeSolarWorkClock.ticksToSeconds(step);
                bodyMaterialGraph.beginFrame(sourceTime);
            }
            if(chargeWriterAt>=0)sampleChargeInputs();
            if(lifetime>=0&&sourceTime>=lifetime&&(timeline.active()||voidField)){
                if(voidField)endStatus();else timeline.stopAll();
            }
            updateFlightClock();
            if(particles!=null)particles.time(sourceTime);
            if(timeline.active()&&voidSuper&&definition.sequence()==0x80C3B6E8)sampleNovaCharge(remainingFrames);
            // W1 is a one-shot. The only controlled voice of 31717 is
            // W28, whose companion event belongs to the airborne interval.
            if(definition.sequence()==0x80C31717&&actorVoice!=null&&owner.onGround()){
                actorVoice.stop();
                actorVoice=null;
            }
            if(timeline.active())timeline.advance(step);
            if(surgeCameraAt>=0)surgeFov=definitions.surgeCamera.horizontal(
                    NativeSolarWorkClock.ticksToSeconds(sourceTime-surgeCameraAt));
            if(shieldExitGroup!=0&&!timeline.subtreeActive(false,shieldExitGroup)){
                shieldExitGroup=0;
                timeline.stopAll();
            }
            consumeHits();
            if(surfaceResponse!=null)surfaceResponse.dispatch();
        }
        void endStatus(){
            // 30FFE G15 opens below .0099s. Deliver the zero sample to the
            // existing sequence before retiring it so G17 can release W9.
            // Teardown on entity removal, death or reload does not run this edge.
            if(definition.sequence()==0x80C30FFE&&timeline.active()&&owner.isAlive()){
                particles.renewStatus(sourceTime);
                timeline.advance(FRAME_TICKS);
            }
            endField();
        }
        void endField(){
            if(spotDecal!=null){children.remove(spotDecal);spotDecal.close();spotDecal=null;}
            if(particles!=null)particles.flightEnded=true;
            stop();
            // DD74 includes 100 s markers and DDB6 includes a 20 s emitter.
            // Retire each batch with its actual server field, independently.
            if((stasisField||inventory==com.atlanticpho.destiny2mod.ability.VoidHunterAbilities.SNARE||definition.sequence()==0x80C3A08A
                    ||definition.sequence()==0x80C356CE||definition.sequence()==0x80C37F67)&&particles!=null)
                particles.close();
            voidField=false;
        }
        void stop(){
            chestCues=null;
            stopStride();
            if(actorVoice!=null){actorVoice.stop();actorVoice=null;}
            if(timeline.active())timeline.stopAll();if(wallDirection!=null)children.forEach(Phase::stop);selectedHits.clear();actualWaveHits.clear();queryStarted=false;}
        void close(){closed=true;stop();if(hud!=null)hud.close("phase disposed");if(surfaceResponse!=null)surfaceResponse.close();if(projections!=null)projections.forEach(NativeFistsSurfaceProjection.Unit::disposeOriginal28);children.forEach(Phase::close);children.clear();if(flashAudio!=null)flashAudio.hardStop("recipient removed");audio.close();if(particles!=null)particles.close();}
        private float guidanceCurve(){
            long acquired,birth;
            if(carrier instanceof PulseGrenadeEntity bolt){acquired=bolt.firstGuidanceTick();birth=bolt.birthTick();}
            else {var bolt=(GuardianSkillProjectileEntity)carrier;acquired=bolt.firstGuidanceTick();birth=bolt.birthGameTime();}
            float elapsed=acquired<0?0:Math.max(0,NativeSolarWorkClock.ticksToSeconds(sourceTime)-(acquired-birth)/20f);
            if(elapsed!=lastGuidanceSeconds){
                lastGuidanceSeconds=elapsed;
                guidanceValue=definition.guidance().evaluate(Map.of("EDF46392",new float[]{elapsed,elapsed,elapsed,elapsed}))[0];
            }
            return guidanceValue;
        }
        private float lastGuidanceSeconds=Float.NaN,guidanceValue;
        private boolean voidSuper;
        // MC adapter. The source gates read normalized charge and its aliases.
        // Consume this cast's published hold and paid release, never raw input.
        private float novaCharge,novaBurst,novaTier;
        private long novaHoldStart=-1,novaHoldFrame;
        private void sampleNovaCharge(long remainingFrames){
            var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state((net.minecraft.world.entity.LivingEntity)owner);
            boolean same=state!=null&&state.castId()==paid&&state.inventoryHash()==inventory;
            // One source sample per 1/60 s. Subtract whole game ticks before converting
            // to float, including during catch-up. Do not round the release backwards
            // over the two source samples immediately preceding the packet tick.
            if(!same)novaHoldStart=-1;
            else if(state.charging()){
                // Anchor once per press. A periodic budget packet can arrive ahead
                // of the local level tick; re-anchoring would replay earlier frames.
                if(novaHoldStart!=state.chargeStart()){
                    novaHoldStart=state.chargeStart();
                    long observed=Math.max(state.serverTick(),owner.level().getGameTime());
                    novaHoldFrame=sourceTime/FRAME_TICKS-3*(observed-novaHoldStart)+remainingFrames;
                }
            }else if(remainingFrames==0||3*(owner.level().getGameTime()-state.serverTick())>=remainingFrames
                    ||sourceTime/FRAME_TICKS-novaHoldFrame>=3*(state.serverTick()-novaHoldStart)){
                novaHoldStart=-1;
            }
            long age=novaHoldStart<0?0:sourceTime/FRAME_TICKS-novaHoldFrame;
            novaCharge=Math.clamp(age/(3f*definitions.novaChargeTicks),0f,1f);
            for(String name:definitions.novaChargePorts.values())particles.scalar(name,novaCharge);

        }
        private float superState;
        private void superState(float state){
            superState=state;
            if(particles!=null&&definition.named().containsKey("8B399753"))particles.superState(state);
        }
        public boolean sourcePredicate(int group,NativeSolarSourceGroup.Predicate pred,boolean finish){
            // MC actors lack 977A. Only G18 of this sequence has the unconditional
            // include flag and an empty exclusion intersection on a missing component.
            if(definition.sequence()==0x80C311F6&&pred.kind()==3&&!finish)
                return group==18&&recipient!=null;
            if((definition.sequence()==0x80A5BA8C||definition.sequence()==0x80A5BA87)&&recipient!=null)
                return NativeFistsActionTagPredicates.test(definition.sequence(),group,pred,
                    NativeFistsActionTagPredicates.ActualTags.actualMCIdentity(recipient.getId(),false,false));
            return NativeThermiteSourceTimeline.Host.super.sourcePredicate(group,pred,finish);
        }
        public float scalar(int key){
            if(definition.sequence()==0x80C30FFE){
                if(key==0x2B03C6A5)return particles.fieldSeconds();
                if(key==0xE0862153)return victimFrozen?1:0;
            }
            if(stasisActor){
                if(key==0x8B399753)return superState;
                if(iceSuperBody()&&key==0x5033FF29)return particles.superEnergy();
                if(quakeBody()){
                    // G27..29 use the same MC motion/visibility inputs as the body material.
                    if(key==0x6A68789F)return owner.onGround()?0:1;
                    if(key==0x978987E2)return owner.isInvisible()?0:1;
                    if(key==0x5C6FEDF6){
                        // G29 is the grounded stride. A landing tick still includes the
                        // previous airborne descent in y-yo, even on a stationary landing.
                        float x=(float)com.atlanticpho.destiny2mod.ability.NativeSkillMetric.sourceUnits((owner.getX()-owner.xo)*20);
                        float z=(float)com.atlanticpho.destiny2mod.ability.NativeSkillMetric.sourceUnits((owner.getZ()-owner.zo)*20);
                        return particles.originalLength().length(x,z,0);
                    }
                }
                // 31717 G5 -> G17 tests "airborne" before W28. Read the
                // moving caster, including remote actors, not the listener.
                if(definition.sequence()==0x80C31717&&key==0x6A68789F)return owner.onGround()?0:1;
                if(definition.sequence()==0x80C33BCE&&(key==0x9E20CC5F||key==0x19C4F9C0))return 1;
                if(definition.sequence()==0x80C32988){
                    if(key==0xE7A6D9A5||key==0x827ADD28)return 1;
                    if(key==0x9C33629B)return 0;
                }
                if(definition.sequence()==0x80C3D7D4&&key==0x5A5137D7)return voidField?1:0;
            }
            // 39403 rows 22/31/53 share slot 55 between launch and cast.
            // Deliver the same paid-use flag to 37823 row 16 for this blade only.
            if(definition.sequence()==0x80C33F49&&key==0x19C4F9C0)
                return carrier instanceof GuardianSkillProjectileEntity blade&&blade.castIdentity()==paid&&paid>0?1:0;
            if((definition.sequence()==0x80C3D31C||definition.sequence()==0x80C3D4AF||definition.sequence()==0x80C3D2CC)&&key==0xE9C34CB6)
                return attachedSplinter?1:0;
            if((definition.sequence()==0x80C3D31C||definition.sequence()==0x80C3D4AF)&&key==0xB785655A)return splinterContacts;
            // G4/G26 test the Touch of Winter modifier, not the detonation edge.
            if((definition.sequence()==0x80C3D31C||definition.sequence()==0x80C3D4AF)&&key==0x70B31B9D)return winterImpact?1:0;
            if(definition.sequence()==0x80C37A38&&key==0x6A1C27EE)return lanceHeld?1:0;
            // MC timer adapter for 31FBF slot 5. Preserve G3's original
            // < 2.0001 edge and its non-restarting controlled lifetime.
            if(stasisField&&definition.sequence()==0x80C31FBC&&key==0x0D737905)
                return NativeSolarWorkClock.ticksToSeconds(Math.max(0,lifetime-sourceTime));
            if(stasisField&&key==0x942FC478)return chargedField?1:0;
            if(key==0x23FE9F72&&definition.sequence()==0x80A5B2EE)return crystalSize;
            if(crystalSize>0&&key==0xD56F3508)return 1;
            // 80C3B50B parent D004E927:414428AF -> 59EC5041.
            if(spotInputs!=null&&key==0x59EC5041)return NativeSolarWorkClock.ticksToSeconds(Math.max(0,lifetime-sourceTime));
            if(definition.sequence()==0x80C33EA2&&key==0x140C7177)return gambleShot?1:0;
            if(definition.sequence()==0x80C3CB7D&&(key==0xA20BC4EB||key==0xC4450C81||key==0x11BEAB47))
                return Float.intBitsToFloat(particles.channels().originalOp92(key).xBits());
            if(relic!=null){
                if(key==0x6A1C27EE)return equipped();
                if(key==0x6530DAFC)return relicSeconds();
            }
            if(definition.sequence()==0x80C35B0D){
                if(key==0x6A1C27EE)return 0;
                if(key==0x6530DAFC)return releaseSeconds;
            }
            if(linkTarget!=null){
                if(key==0xC60D8FA2||key==0x22EA6EF4)return 1;
                if(key==0xE0862153)return linkTarget instanceof net.minecraft.world.entity.player.Player?1:0;
                if(key==0x414428AF)return (linkEnd-owner.level().getGameTime())/20f;
            }
            if(inventory==com.atlanticpho.destiny2mod.ability.VoidGrenadeCharge.SHIELD){
                if(key==0x2750200B||key==0xEBC0A6ED||key==0xC8AAA48A)return blocked;
                if(key==0x98377E21)return 1-blocked;
                if(key==0xB6362D8F)return definition.sequence()==0x80C31A59&&guardPulse?blocked:0;
                if(key==0x9D16778B)return definition.sequence()==0x80C31A65&&guardPulse?1:0;
            }
            if(definition.sequence()==0x80C3C588){
                // MC host inputs come from accepted drain contacts. Keep
                // the exported ranges and B80927B5 add expression intact.
                if(key==0xA0004B74)return drainTargets;
                if(key==0xEE373A6A)return Math.min(2,drainTargets);
                if(key==0xB80927B5)return (drainTargets>0?1:0)+Math.min(2,drainTargets);
            }
            if(key==0xFCE565B9&&definition.snareFlight()!=null)
                return definition.snareFlight().sample(carrier!=null&&carrier.getVehicle()!=null);
            if(voidSuper&&definition.sequence()==0x80C3B6E8){
                if(definitions.novaChargePorts.containsKey(key))return novaCharge;
                if(key==0xCD022767)return novaBurst;
                if(key==0x4A505223)return novaTier;
            }
            if(voidSuper&&key==0xBBE0B10F)return owner.isInvisible()?1:0;
            if(voidSuper&&key==0x5033FF29)return particles.superEnergy();
            if(voidSuper&&key==0x5C6FEDF6)return NativeFistsNamedSemanticInputs.mcEntityPhysics(owner,particles.originalLength()).sourceLinearSpeed();
            if(voidSuper&&key==0x8B399753)return superState;
            if(voidSuper&&key==0xD16E1FA3&&definition.sequence()==0x80C3B6E8)return Math.clamp(superState,0f,1f);
            var viewer=Minecraft.getInstance().player;
            if(exposure!=null&&key==0xDC44E70B)return 1;
            if(hand!=null){
                switch(key){
                    case 0xB71F848E: return hand==Stage.CHARGE||hand==Stage.CHARGED?1:0;
                    case 0x89A94D7D: return hand==Stage.BLAST||hand==Stage.BLAST_READY?1:0;
                    case 0x9A1662C3: return hand==Stage.CHARGE||hand==Stage.BLAST?1:0;
                    case 0x72AC5D68: return hand==Stage.CHARGED||hand==Stage.BLAST_READY?1:0;
                    case 0x937C38FC,0x3D728E83: return hand==Stage.CONSUMING?1:0;
                    // consume_begin is a retained start value, not a repeating pulse.
                    // The original consume modifier is dormant. Its two source
                    // actors publish a constant 1 via Work2, with no stop clear.
                    case 0x3C584D93: return consumeStarted?1:0;
                    // EE02C835 has no bound parent writer. The default arm
                    // below reads 9405A3D1 from the original 80C31829 storage.
                }
            }
            if(key==0x7417499F&&modifiedShield)return 1f;
            if(key==0xBCBE4D73&&definition.sequence()==0x80C3A08A)return arrowVariant;
            if(key==0x72AC5D68&&chargedField)return 1f;
            if(key==0x1AACA139&&definition.sequence()==0x80C3DD74)return voidField?0:1;
            if(key==0x414428AF&&(voidField||voidRecipient))return particles.fieldSeconds();
            if(shieldExitGroup!=0){
                if(key==0xCD3BBF34)return shieldExitGroup==11?0:1;
                if(key==0xB1A4884C)return shieldExitGroup==4?1:0;
                if(key==0xCF4BD6E8||key==0x390851E8)return shieldExitGroup==4?0:1;
            }
            if(key==0xE0862153&&definition.recipientTimer()!=null)return recipient instanceof net.minecraft.world.entity.player.Player?1:0;
            if(definition.actionActor()!=0){
                if(key==0x68B203A3)return chargeStrength();
                if(key==0xA069DD59||key==0x1161C1AC)return NativeSolarWorkClock.ticksToSeconds(sourceTime);
                if(key==0xF945EB1F)return chargeWriterAt<0?0:1;
                if(particles!=null&&definition.channels().query(key).isPresent())
                    return Float.intBitsToFloat(particles.channels().originalOp92(key).xBits());
            }
            return switch(key){
                case 0x75BF3D18 -> {
                    var aim=particles.space.directionFromMc(recipient.getViewVector(1));
                    var facing=new float[]{(float)aim.x,(float)aim.y,(float)aim.z,0};
                    yield NativeSolarGraphExpressions.evaluate(definition.orientation(),List.of(),i->i==0?facing:creationDirection)[0];
                }
                case 0xBAEDBE79 -> liftAppliedZ;
                case 0x3009292F -> liftInputZ;
                case 0x42AAE780 -> flashStrength;
                case 0x8A4DE2D7 -> recipient!=null&&recipient==viewer?1:0;
                case 0x1AACA139 -> definition.named().containsKey("1AACA139")?definition.named().get("1AACA139"):carrier==null?1:0;
                case 0x69420EF1 -> particles==null?definition.named().get("69420EF1"):particles.motionFraction();
                case 0x27D02012 -> guidanceCurve();
                case 0x118C9247 -> particles==null?definition.named().get("118C9247"):Float.intBitsToFloat(particles.channels().originalOp92(key).xBits());
                case 0xFF04497C -> definition.trackedTargetDistance()
                        ?(particles==null?NativeArcGrenadeParticles.guidanceDistance(carrier,point):particles.namedDistance())
                        :definition.named().get("FF04497C");
                case 0xDC44E70B -> owner==viewer?1:0;
                case 0xE729F6E8 -> NativeFistsFactionRelationship.sample(owner,viewer).value();
                default -> Float.intBitsToFloat(definition.channels().query(key).orElseThrow(()->new IllegalArgumentException(
                        "Unbound grenade phase channel "+Integer.toHexString(key))).xBits());
            };
        }
        public float selectDuration(NativeThermiteSourceTimeline.Work w,float duration){return duration;}
        private static float[] motionVector(Vec3 source){
            return new float[]{(float)source.x,(float)source.y,(float)source.z,0};
        }
        private Map<String,float[]> bodyMaterialInputs(net.minecraft.world.entity.LivingEntity target,List<String> requested){
            if(requested.isEmpty())return Map.of();
            var values=new HashMap<String,float[]>();
            for(String key:requested){
                float scalar;
                switch(key){
                    case "414428AF" -> scalar=particles.fieldSeconds();
                    case "270E8F60" -> scalar=Float.intBitsToFloat(particles.channels().originalOp92(0x270E8F60).xBits());
                    case "D3583E54" -> scalar=NativeFistsBodyMaterialInputs.originalActorUniqueId(target.getId());
                    case "DC44E70B" -> scalar=owner==Minecraft.getInstance().player?1:0;
                    case "B2EBA402" -> scalar=target.isCrouching()?1:0;
                    case "BAEDBE79" -> scalar=liftAppliedZ;
                    case "5C6FEDF6" -> scalar=NativeFistsNamedSemanticInputs.mcEntityPhysics(target,particles.originalLength()).sourceLinearSpeed();
                    // 80C311AF imports the parent's scalar. MC exposes visible
                    // amplification for this layer, speed is a separate TFX input.
                    case "978987E2" -> scalar=target.isInvisible()?0:1;
                    case "98553192" -> {
                        var aim=particles.space.directionFromMc(target.getViewVector(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
                        values.put(key,new float[]{(float)aim.x,(float)aim.y,(float)aim.z,0});continue;
                    }
                    case "5033FF29" -> scalar=particles.superEnergy();
                    case "BBE0B10F" -> scalar=target.isInvisible()?1:0;
                    case "ADDC0801","E60B72D8" -> scalar=Float.intBitsToFloat(
                            particles.channels().originalOp92(Integer.parseUnsignedInt(key,16)).xBits());
                    case "A7A7FE43" -> {
                        var root=particles.space.positionFromMc(target.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
                        values.put(key,new float[]{(float)root.x,(float)root.y,(float)root.z,1});continue;
                    }
                    case "6A1BA590","87847466" -> {
                        var displacement=surgeSweep!=null&&target==owner?surgeSweep:target.position().subtract(target.xo,target.yo,target.zo);
                        var delta=particles.space.vectorFromMc(displacement);
                        values.put(key,motionVector(key.equals("6A1BA590")?delta.scale(net.minecraft.SharedConstants.TICKS_PER_SECOND):delta));continue;
                    }
                    default -> {
                        if(bodyMaterialGraph==null)throw new NullPointerException("Missing body material graph for "+key);
                        values.put(key,bodyMaterialGraph.value(key));continue;
                    }
                }
                values.put(key,new float[]{scalar,scalar,scalar,scalar});
            }
            return values;
        }
        private NativeArcGrenadeSurface surfaceOwner(){
            if(surfaceResponse==null)surfaceResponse=new NativeArcGrenadeSurface(this,definitions.surfaceRequests.getOrDefault(definition.sequence(),Map.of()),definitions.surfaceSounds,definitions.feedbackSources.get(definition.sequence()));
            return surfaceResponse;
        }
        public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State state,float elapsed){

            if(w.kind()==14&&owner instanceof net.minecraft.world.entity.LivingEntity living){
                var settings=definitions.hudSettings.get(creationKey(definition.sequence(),w.index()));
                if(settings!=null){
                    hud=new NativeFistsHudOwnership.Unit(living,paid,definition.sequence(),w.index(),()->sourceTime,settings);
                    callbacks.put(w.index(),hud.callbacks(w,state));
                    hud.start(w,state,elapsed);
                    return;
                }
            }
            if(w.kind()==27&&surgeHit!=null){
                definitions.impacts.get(definition.sequence()).play(audio,owner,surgeHit.target(),surgeWeight,surgeHit.absorbed());
                state.remainingTicks=0;
                return;
            }
            if(w.kind()==21&&definition.sequence()==0x80C32ECA){
                surgeCameraAt=sourceTime;
                surgeFov=definitions.surgeCamera.horizontal(elapsed);
                return;
            }
            if(definition.sequence()==0x80C35B17){
                if(w.kind()==21){
                    VoidAspectView.equippedCamera(paid,definitions.equippedCamera);
                    return;
                }
                if(w.kind()==65){
                    if(owner==Minecraft.getInstance().player){
                        inputOwner=NativeFistsControlTagStorage.forActualPlayer((AbstractClientPlayer)owner);
                        heldControl=definitions.equippedControl;
                        inputOwner.actualChange(heldControl,true);
                    }
                    return;
                }
            }
            if(definition.sequence()==0x80C3A08A&&w.index()==1&&w.kind()==2){
                particles.scalar("BCBE4D73",arrowVariant);
                state.remainingTicks=0;
                return;
            }
            if(definition.sequence()==0x80C3B6E8&&w.kind()==3){
                // This Work3 executes on entry into its source group. Work78 owns the reset delay.
                var write=definitions.novaWrites.get(w.index());
                if(write.key().equals("CD022767"))novaBurst=write.value();
                else novaTier=write.value();
                particles.scalar(write.key(),write.value());
                state.remainingTicks=0;
                return;
            }
            if(w.kind()==3&&definition.actionActor()==14&&w.index()==definitions.chargeResponse.writer()){
                if(chargeWriterAt<0){chargeWriterAt=sourceTime;sampleChargeInputs();}
                state.remainingTicks=0;
                return;
            }
            if(w.kind()==5){
                if(definition.sequence()==0x80C36277||definition.sequence()==0x80C33654){
                    NativeArcStaffHeldSource.aspect(paid,definition.sequence(),w.index(),state);return;
                }
                if(relic!=null){
                    var layer=new NativeTwilightHeldSource.Layer(definitions.relicSurfaces.get(w.index()),state);
                    VoidAspectView.relicLayer(paid,w.index(),layer);
                    return;
                }
                if(definition.ownsRigidOverlay(w.index())){
                    particles.rigidOverlayVisible=true;
                    return;
                }
                // Surface ownership is distinct from the fixed world impact and its audio emitter.
                Entity target=definition.casterSurface()?owner:recipient;
                if(particles!=null&&target instanceof net.minecraft.world.entity.LivingEntity living){
                    var source=particles.resources.assets().arcRecipientMaterial(definition.sequence(),w.index());
                    if(source==null)return;
                    var surface=new NativeFistsWork29BodySurface(owner.getUUID(),paid,living,particles.space,
                            Integer.toHexString(definition.sequence())+"/"+living.getUUID()+"/"+sourceTime+"/"+w.index(),
                            "Guardian surface Work "+w.index(),source);
                    surface.startOriginalWork1(state,()->bodyMaterialInputs(living,source.requiredKeys()));
                    if(surfaces==null)surfaces=new HashMap<>();
                    surfaces.put(w.index(),surface);
                }
                return;
            }
            if(w.kind()==13&&particles!=null){
                var actorFeedback=definitions.actorFeedback.get(creationKey(definition.sequence(),w.index()));
                if(actorFeedback!=null){
                    var cb=surfaceOwner().actorFeedback(actorFeedback);
                    callbacks.put(w.index(),cb);
                    cb.start08(w.index(),state,elapsed);
                    return;
                }
            }
            if(w.kind()==29){
                var contact=definitions.contactFeedback.get(creationKey(definition.sequence(),w.index()));
                if(contact!=null){
                    surgeContact(contact);
                    if(particles!=null)surfaceOwner().feedback(contact,w.offset());
                    state.remainingTicks=0;
                    return;
                }
            }
            var query=definition.spatial();
            if(query!=null&&query.work()==w.index()){
                var child=definitions.values.get(new Key(inventory,Role.SPATIAL_RECIPIENT,query.wrapper()));
                NativeArcGrenadeSurface.selectRecipients(this,query,child);
                state.remainingTicks=0;
                return;
            }
            if(definition.recipientQueries().contains(w.index())){
                queryStarted=true;
                state.remainingTicks=0;
                return;
            }
            // Source Work16 target at +0x70. Keep the two 4A505223 gates and serial delays in the parent.
            if(definition.sequence()==0x80C3B6E8&&w.kind()==16&&(w.index()==74||w.index()==77)){
                var role=w.index()==74?Role.WARP_TAP:Role.WARP_FULL;
                var child=new Phase(owner,inventory,paid,null,owner.position(),definitions.values.get(new Key(inventory,role)));
                startChild(child);
                state.remainingTicks=0;
                return;
            }
            if(wallDirection!=null&&w.kind()==16&&w.index()==8){
                // 80C36391 work 8 creates the same local field actor as the central hit.
                // This is presentation-only. Damage remains owned by the one server field.
                var segment=new Phase(owner,inventory,paid,null,point,definitions.values.get(new Key(inventory,Role.CONTACT)),point.hashCode());
                segment.voidField=true;
                segment.lifetime=Math.max(0,lifetime-sourceTime);
                segment.particles.contactFrame(wallDirection);
                segment.particles.fieldTimer(segment.lifetime);
                startChild(segment);
                return;
            }
            if(definition.sequence()==0x80C33E7E&&w.index()==13&&sourceTime>=audioVisibleFrom){
                // Only the original FCE565B9 group entry owns this one-shot.
                NativeArcSkillAudio.gamble(owner,paid,NativeArcSkillAudio.GambleSound.ATTACHED,()->point);
                return;
            }
            boolean iceGround=crystal!=null&&w.index()==15&&w.kind()==16;
            if(iceGround||definition.sequence()==0x80C3B4EE&&w.index()==6&&w.kind()==16){
                // Work16 creates the ground actor. Its Work34 projection and Work2
                // progress live on the same instance, independently for each block.
                var layer=definitions.values.get(iceGround?new Key(inventory,Role.CRYSTAL,
                    definition.sequence()==0x80A5B256?0x80A5B221:0x80A5B8BD):new Key(inventory,Role.SUNSPOT,0x80C3B50A));
                spotDecal=new Phase(owner,inventory,paid,null,point,layer);
                spotDecal.lifetime=lifetime;
                // 1AEDB0 mode 1 projects along actor +X. MC sunspots use the
                // top surface, not the default horizontal projectile frame.
                spotDecal.particles.fixedDirection(new Vec3(0,1,0));
                var center=spotDecal.particles.space.positionFromMc(point);
                spotDecal.spotInputs=new float[][]{new float[4],new float[4],
                        {(float)center.x,(float)center.y,(float)center.z,1}};
                spotDecal.start(NativeSolarWorkClock.ticksToSeconds(sourceTime));
                children.add(spotDecal);
                return;
            }
            if(definition.sequence()==0x80C32295&&w.kind()==16){
                // +26720 and +27472 are admitted by their own group predicates.
                if(w.index()==23){
                    var sub=definitions.values.get(new Key(inventory,Role.ACTION_FX,0x80C325CD));
                    startChild(new Phase(owner,inventory,paid,null,point,sub));
                }else if(w.index()==25&&sourceTime>=audioVisibleFrom)
                    NativeArcSkillAudio.solarMotion(owner,paid,inventory,0x80C325DD,1);
            }
            if(w.kind()==6&&sourceTime>=audioVisibleFrom&&crystalSize==0&&NativeArcSkillAudio.hasIceTrack(inventory)){
                // W5 belongs to creation, never to the transition to the carried branch.
                if(lanceHeld&&w.index()==5)return;
                var voice=NativeArcSkillAudio.iceActor(owner,paid,inventory,definition.sequence(),w.index(),
                        carrier!=null?carrier::position:stasisActor?owner::position:()->point,
                        this);
                if(voice!=null){
                    if(quakeBody()&&w.index()==57){
                        stopStride();
                        strideVoice=voice;
                    }else{
                        if(actorVoice!=null)actorVoice.stop();
                        actorVoice=voice;
                    }
                }
            }
            if(crystalSize>0&&w.kind()==6&&sourceTime>=audioVisibleFrom){
                var voice=NativeArcSkillAudio.crystal(owner,paid,definition.sequence(),w.index(),point);
                if(voice!=null)actorVoice=voice;
            }
            // Work6 has a matching stop event for each Stasis grenade. Bind the
            // controlled source to this projectile, independently of particle tails.
            if(w.kind()==6&&actorVoice==null&&carrier instanceof GuardianSkillProjectileEntity&&sourceTime>=audioVisibleFrom)
                actorVoice=NativeArcSkillAudio.flight(owner,paid,inventory,definition.sequence(),w.index(),carrier);
            if(w.kind()==6&&(definition.sequence()==0x80C32295||definition.sequence()==0x80C32DF1||definition.sequence()==0x80C325CD)
                &&sourceTime>=audioVisibleFrom)NativeArcSkillAudio.solarMotion(owner,paid,inventory,definition.sequence(),w.index());
            if(definition.sequence()==0x80C35C4B&&w.kind()==16&&w.index()==9){
                // Work16 points at 80D8718D. Keep its burst anchored at the
                // point of creation, distinct from the moving pickup loop.
                var source=definitions.values.get(new Key(inventory,Role.STASIS_SHARD,0x80D82886));
                if(source!=null)startChild(new Phase(owner,inventory,paid,null,point,source));
                return;
            }
            if(w.kind()==16&&(crystalSize>0&&crystal==null||definition.sequence()==0x80C379B0)){
                StasisDebris.spawn(definition.sequence(),w.index(),point,crystalYaw,lanceNormal,paid,resources.math());
                return;
            }
            if(w.kind()==0||definition.startTimingWork(w,state)||w.kind()==6&&sourceTime<audioVisibleFrom)return;
            if(w.kind()==16){
                if(definition.sequence()==0x80C32EDB&&w.index()==2){
                    // Related entity 80C38648. Only the source G1 threshold on
                    // AE957A39 may start its visual and sound components.
                    for(int sequence:new int[]{0x80C33915,0x80C32EFD}){
                        var layer=new Phase(owner,inventory,paid,null,owner.position(),
                                definitions.values.get(new Key(inventory,Role.ASPECT,sequence)));
                        if(layer.particles!=null){
                            layer.aspect=ArcAspectEvent.Kind.TEMPEST;
                            layer.aspectPose();
                        }
                        startChild(layer);
                    }
                    return;
                }
                if(definition.sequence()==0x80C32ED3&&w.index()==10){
                    if(amplificationEnded)return;
                    // 80C3B86E is the related arc_supercharged actor. Its sustained
                    // component retires with the server's amplified state.
                    for(int sequence:new int[]{0x80C311B3,0x80C311D2}){
                        var child=new Phase(owner,inventory,paid,null,owner.position(),
                                definitions.values.get(new Key(inventory,Role.ASPECT,sequence)));
                        child.recipient=owner;
                        child.particles.fixedDirection(Vec3.directionFromRotation(0,owner.getYRot()));
                        startChild(child);
                    }
                    return;
                }
                if(definition.sequence()==0x80C32EDB&&w.index()==0){
                    int child=0x80C33699;
                    startChild(new Phase(owner,inventory,paid,null,point,definitions.values.get(new Key(inventory,Role.ASPECT,child))));
                    return;
                }
                var creation=Objects.requireNonNull(definitions.creations.get(creationKey(definition.sequence(),w.index())));
                if(creation.related()){
                    // Work16 creationKind 0 links the selected actor; it never executes
                    // the independent placement loop or reads its frame selector.
                    var selected=recipient!=null?recipient:carrier!=null?carrier:owner;
                    var child=new Phase(owner,inventory,paid,selected==carrier?carrier:null,selected.position(),creation.child());
                    child.recipient=selected;
                    if(child.particles!=null)child.particles.recipient(selected,0,-1);
                    startChild(child);
                    return;
                }
                if(particles==null)return;
                for(var attachment:particles.particlePoses(creation.selector(),null)){
                    var pos=attachment.positionScale();
                    double x=pos[0],y=pos[1],z=pos[2];
                    if(creation.displacement()!=null){
                        var delta=NativeSolarSpawnTransform.rotate(attachment.rotation(),creation.displacement());
                        x+=delta[0];y+=delta[1];z+=delta[2];
                    }
                    var location=particles.space.positionToMc(x,y,z);
                    if(creation.scatter()!=null){
                        scatter(creation,attachment,location,w.index());
                        continue;
                    }
                    var child=new Phase(owner,inventory,paid,null,location,creation.child(),
                            creation.rotation()!=null&&creation.waveSpeed()==0?w.index():0);
                    if(child.particles!=null){
                        if(creation.rotation()!=null){
                            // Only W1 follows the swept path. W3/W4 have paired
                            // fixed angular ranges on the 80808491 descriptor.
                            if(creation.waveSpeed()>0){
                                child.waveOrigin=location;
                                child.sweep=Objects.requireNonNull(sweep);
                                double distance=com.atlanticpho.destiny2mod.ability.NativeSkillMetric.sourceUnits(sweep.length());
                                child.lifetime=NativeSolarGrenadePhaseClock.toSourceTicks((float)(distance/creation.waveSpeed()));
                            }
                            var rotation=NativeSolarSpawnTransform.compose(attachment.rotation(),creation.rotation(),resources.math());
                            child.particles.fixedRotation(new NativeSolarWork33.Pose(rotation,attachment.positionScale()));
                            if(creation.motion()!=null){
                                var axis=NativeSolarSpawnTransform.rotate(rotation,LOCAL_FORWARD);
                                var forward=particles.space.vectorToMc(axis[0],axis[1],axis[2]);
                                child.movingTarget=new ArcAspectTarget(creation.motion(),w.index(),location,forward);
                            }
                        }else child.particles.fixedRotation(attachment);
                        child.particles.independentActorFrame();
                        if(creation.displacement()!=null){
                            child.particles.routes.storeOriginalExternalPose(13,child.particles.ownerPose());
                        }
                    }
                    if(child.movingTarget!=null&&child.movingTarget.source.terminal()==child.definition.sequence()){
                        // The motion component precedes its +248 visual sequence.
                        child.surgeHits=surgeHits;
                        child.audioVisibleFrom=Math.max(0,audioVisibleFrom-sourceTime);
                        children.add(child);
                    }else startChild(child);
                }
                return;
            }
            NativeSolarSequenceOwner.Callbacks cb;
            if(w.kind()==30){
                if(particles!=null&&owner instanceof net.minecraft.world.entity.LivingEntity){
                    cb=surfaceOwner().callbacks(w,state);callbacks.put(w.index(),cb);cb.start08(w.index(),state,elapsed);
                }
                return;
            }
            if(w.kind()==3&&definition.sequence()==0x80C33690){
                // W1 stores 42004C00 with zero constant after the .7s W0.
                particles.scalar("2D343CAB",0);

                state.remainingTicks=0;
                return;
            }
            if(w.kind()==2&&definitions.localWrites.containsKey(creationKey(definition.sequence(),w.index()))){
                var write=definitions.localWrites.get(creationKey(definition.sequence(),w.index()));
                var local=new NativeSolarWork2.Channel(new float[4],0);
                if(spotInputs!=null)spotInputs[write.work().targetIndex28()]=local.value;
                cb=NativeSolarWork2.callbacks(write.work(),new NativeSolarWork2.Inputs(){
                    public void activateOriginalSourceChannel(int index,boolean active){}
                    public NativeSolarWork2.Channel originalOwnerChannel(int index){return local;}
                    public float[] evaluateOriginal9205(float[] progress){
                        var value=NativeSolarGraphExpressions.evaluate(write.code(),write.constants(),i->progress);
                        if(definition.sequence()==0x80C35B17)VoidAspectView.equippedProgress(paid,value[0]);
                        else if(spotInputs==null)particles.localWrite(write.key(),value);
                        return value;
                    }
                });
                callbacks.put(w.index(),cb);
                cb.start08(w.index(),state,elapsed);return;
            }
            if(w.kind()==2&&definition.sequence()==0x80C37F67){
                var local=new NativeSolarWork2.Channel(new float[4],0);
                cb=NativeSolarWork2.callbacks(definitions.wardProgress,new NativeSolarWork2.Inputs(){
                    public void activateOriginalSourceChannel(int index,boolean active){}
                    public NativeSolarWork2.Channel originalOwnerChannel(int index){return local;}
                    public float[] evaluateOriginal9205(float[] progress){
                        // Source polynomial [0,0,1,0] on progress.x, broadcast.
                        particles.materialProgress(progress[0]);
                        return new float[]{progress[0],progress[0],progress[0],progress[0]};
                    }
                });
                callbacks.put(w.index(),cb);
                cb.start08(w.index(),state,elapsed);return;
            }
            if(w.kind()==2&&particles!=null){
                projectionChannel=new NativeFistsSurfaceLocalChannels("Storm/"+owner.getUUID()+"/"+paid);
                cb=projectionChannel.sourceCallbacks();callbacks.put(w.index(),cb);
                cb.start08(w.index(),state,elapsed);return;
            }
            if(w.kind()==34){
                if(particles==null)return;
                var preparedSettings=definitions.surfaceSettings.get(definition.sequence());
                var settings=preparedSettings==null?NativeFistsSurfaceSequenceSettings.copyForAllocation(this,definition.sequence())
                        :new NativeFistsSurfaceSequenceSettings.State(this,preparedSettings);
                var host=new NativeFistsSurfaceProjection.ActualHost(){
                    public Object actualAllocation(){return Phase.this;}
                    public boolean receiverPlaneAnchor(){return definition.sequence()==0x80D86431;}
                    public Object actualPaidOwner(){return Phase.this;}
                    public int sequence(){return definition.sequence();}
                    public NativeSolarMcSpace space(){return particles.space;}
                    public com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath math(){return resources.math();}
                    public NativeSolarWork33.Pose originalPose(int selector){return particles.poses(selector).getFirst();}
                    public boolean sourceSequence380EqualsOne(){return settings.sourceSequence380EqualsOne();}
                    public float[] actualMaterialChannel(int key){
                        if(spotInputs!=null)return switch(key){
                            case 0x346002F9,0x612EF603->spotInputs[0];
                            case 0xB5AB9993->spotInputs[1];
                            case 0xE02C4AAC->spotInputs[2];
                            default->throw new IllegalArgumentException("Unbound surface channel "+Integer.toHexString(key));
                        };
                        return projectionChannel.value(Integer.toUnsignedString(key,16).toUpperCase(Locale.ROOT));}
                };
                var prepared=definitions.surfaceProjections.get(definition.sequence());
                var projection=prepared==null?new NativeFistsSurfaceProjection.Unit(host,NativeFistsHostFacts.surfacePool(),w.index())
                        :new NativeFistsSurfaceProjection.Unit(host,NativeFistsHostFacts.surfacePool(),w.index(),prepared);
                if(projections==null)projections=new ArrayList<>();
                projections.add(projection);
                cb=projection.callbacks();callbacks.put(w.index(),cb);cb.start08(w.index(),state,elapsed);

                return;
            }
            if(w.kind()==2)return;
            if(definition.auxiliaryWorks().contains(w.index())){
                if(particles==null)return;
                cb=particles.auxiliary.create(w,state);callbacks.put(w.index(),cb);
            }else if(w.kind()==4){
                if(particles==null)return;
                particleStarts++;cb=particles.start(w.index(),state);callbacks.put(w.index(),cb);

            }else if(w.kind()==6&&definition.flash()!=null){
                if(flashAudio==null)flashAudio=new NativeFistsWholeAudio.Unit(new NativeFistsWholeAudio.Host(){
                    final NativeSolarMcSpace soundSpace=particles!=null?particles.space:new NativeSolarMcSpace(point,
                            com.atlanticpho.destiny2mod.ability.NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
                    public int sequence(){return definition.sequence();}
                    public long sourceNow(){return sourceTime;}
                    public long actualSourceOwner(){return Integer.toUnsignedLong(recipient.getId())+1;}
                    public long actualPaidCast(){return paid;}
                    public UUID actualPaidOwnerUuid(){return owner.getUUID();}
                    public net.minecraft.world.entity.LivingEntity actualControlledSourceActor(){return (net.minecraft.world.entity.LivingEntity)recipient;}
                    public NativeSolarMcSpace space(){return soundSpace;}
                    public NativeSolarWork33.Pose actualSelectedActorFrame(){
                        var position=soundSpace.positionFromMc(recipient.getBoundingBox().getCenter());
                        return new NativeSolarWork33.Pose(0,0,0,1, (float)position.x,(float)position.y,(float)position.z,1);
                    }
                    public float[] currentBoundInput(int index){
                        float value=scalar(definition.plan().boundKey(index));
                        return new float[]{value,value,value,value};
                    }
                    public NativeSolarRoutes.Socket bindSocket(int name,int selector){return particles.bindSocket(name,selector);}
                },NativeFistsWork6Sources::require,null,inventory);
                cb=flashAudio.create(w,state);callbacks.put(w.index(),cb);
            }else cb=callbacks.computeIfAbsent(w.index(),audio::create);
            if(cb.hasStart08())cb.start08(w.index(),state,elapsed);
        }
        public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){
            if(w.kind()==6&&w.index()==57&&quakeBody())stopStride();
            if(w.kind()==21)surgeCameraAt=-1;
            if(definition.sequence()==0x80C35B17)endEquipped(w.kind());
            if(w.kind()==5&&(definition.sequence()==0x80C36277||definition.sequence()==0x80C33654))
                NativeArcStaffHeldSource.aspect(paid,definition.sequence(),w.index(),null);
            if(relic!=null&&w.kind()==5)VoidAspectView.relicLayer(paid,w.index(),null);
            if(definition.ownsRigidOverlay(w.index()))particles.rigidOverlayVisible=false;
            if(w.kind()==5&&surfaces!=null){var surface=surfaces.remove(w.index());if(surface!=null)surface.endOriginalWork1("source Work ended");}
            var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);
            if(cb!=null&&w.kind()==4){particleEnds++;particles.stop(w.index());}
        }
        public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){
            if(w.kind()==6&&w.index()==57&&quakeBody())stopStride();
            if(w.kind()==21)surgeCameraAt=-1;
            if(definition.sequence()==0x80C35B17)endEquipped(w.kind());
            if(w.kind()==5&&(definition.sequence()==0x80C36277||definition.sequence()==0x80C33654))
                NativeArcStaffHeldSource.aspect(paid,definition.sequence(),w.index(),null);
            if(relic!=null&&w.kind()==5)VoidAspectView.relicLayer(paid,w.index(),null);
            if(definition.ownsRigidOverlay(w.index()))particles.rigidOverlayVisible=false;
            if(w.kind()==5&&surfaces!=null){var surface=surfaces.remove(w.index());if(surface!=null)surface.endOriginalWork1("source Work stopped");}
            var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);
            if(cb!=null&&w.kind()==4){particleEnds++;particles.stop(w.index());}
        }
        public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){
            var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);
        }
        public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean hidden){
            if(relic!=null&&w.kind()==5)VoidAspectView.hideRelicLayer(paid,w.index(),hidden);
            if(definition.ownsRigidOverlay(w.index()))particles.rigidOverlayVisible=!hidden;
            var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,hidden);
        }
        public void completed(){
            if(retireField!=null){retireField.stop();retireField=null;}
        }
    }
    private NativeArcGrenadePhases(){}
}
