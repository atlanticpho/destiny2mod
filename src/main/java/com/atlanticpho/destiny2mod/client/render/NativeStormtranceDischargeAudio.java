package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.client.sound.NativeAudioListenerInputs;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

/** The one-shot bank in the default discharge child's DA025F51 threshold group. */
final class NativeStormtranceDischargeAudio implements NativeThermiteSourceTimeline.Host {
    record Source(ResourceLocation profile, NativeThermiteSourceTimeline.Plan plan, NativeSolarWork6.Definition sound,NativeSolarSourceGroup.Range threshold){
        long historicalCutoff(long observed,boolean held,float initial,long step){
            return held&&threshold.contains(initial)?Math.max(step,observed):observed;
        }
    }
    static Source prepare(ResourceLocation id,JsonObject json){
        var row=json.getAsJsonArray("works").get(0).getAsJsonObject();
        var sequence=json.getAsJsonObject("discharge_child_sequence");
        int tag=hex(sequence,"sequence");
        var plan=new NativeThermiteSourceTimeline.Plan(sequence);
        var route=row.getAsJsonArray("routes").get(0).getAsJsonObject();
        var param=row.getAsJsonArray("parameters").get(0).getAsJsonObject();
        int bound=param.get("bound_input").getAsInt();
        if(row.get("inventory_hash").getAsLong()!=NativeArcAbilityAudioPacket.STORMTRANCE||hex(row,"sequence")!=tag
                ||hex(row,"companion_event")!=NativeSolarWork6.EMPTY_NAME||route.get("kind").getAsInt()!=0
                ||hex(param,"name")!=plan.boundKey(bound)||plan.boundKey(bound)!=0xE729F6E8)
            throw new IllegalArgumentException("Stormtrance discharge one-shot source route changed");
        var sound=new NativeSolarWork6.Definition(tag,row.get("work").getAsInt(),row.get("offset").getAsInt(),
                hex(row,"sound"),hex(row,"entry_event"),hex(row,"companion_event"),
                List.of(new NativeSolarWork6.Route(route.get("offset").getAsInt(),0,hex(route,"socket_name"))),
                List.of(new NativeSolarWork6.Parameter(param.get("offset").getAsInt(),hex(param,"name"),bound)));
        var gate=sequence.getAsJsonArray("groups").get(row.get("parent_group").getAsInt()).getAsJsonObject().getAsJsonObject("channel_gate");
        if(hex(gate,"key")!=0xDA025F51)throw new IllegalArgumentException("Expected the discharge charge gate");
        return new Source(id,plan,sound,new NativeSolarSourceGroup.Range(gate.get("minimum").getAsFloat(),gate.get("maximum_exclusive").getAsFloat()));
    }
    private static int hex(JsonObject row,String key){return Integer.parseUnsignedInt(row.get(key).getAsString(),16);}
    private static final Map<Integer,NativeStormtranceDischargeAudio> children=new HashMap<>();
    private static final List<NativeStormtranceDischargeAudio> tails=new ArrayList<>();
    private static Source prepared;
    private static final long STEP=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
    static void install(Source value){
        if(value==null){clear();prepared=null;return;}
        prepared=value;
        if(!children.isEmpty()){
            var mc=Minecraft.getInstance();
            double now=com.atlanticpho.destiny2mod.client.NativeSkillClientClock.eventOrdinal(mc.getTimer().getGameTimeDeltaPartialTick(false));
            for(var child:children.values()){
                child.close();
                child.mixer=null;
                // An active cast owns its timeline and charge cursor until retirement.
            child.quietThrough=Math.max(child.quietThrough,child.sourceAge(now));
            child.last=now;
            }
        }
        tails.forEach(NativeStormtranceDischargeAudio::close);
        tails.clear();
    }
    static void clear(){
        children.values().forEach(NativeStormtranceDischargeAudio::close);
        tails.forEach(NativeStormtranceDischargeAudio::close);
        children.clear();tails.clear();
    }

    static void action(AbstractClientPlayer owner,GuardianActionPacket action,double now){
        if(prepared==null)return;
        var child=children.get(owner.getId());
        long cast=GuardianActionIdentity.cast(action.instance());
        boolean same=child!=null&&child.owner==owner&&child.cast==cast;
        if(same&&(action.action()==36||action.action()==33&&action.start()==child.clock.serverStart()))return;
        if(child!=null){
            if(action.action()==37&&!same)return;
            children.remove(owner.getId());
            child.advance(now,NativeArcWarlockBodyEffect.stormForAction(child.owner,child.cast));
            child.retire();
        }
        if(action.action()==33||action.action()==36){
            children.put(owner.getId(),new NativeStormtranceDischargeAudio(owner,action,now));
        }
    }
    static void frame(ClientLevel level,double now){
        if(children.isEmpty()&&tails.isEmpty())return;
        for(var it=children.values().iterator();it.hasNext();){
            var child=it.next();
            if(child.owner.level()!=level||!child.owner.isAlive()||child.owner.isRemoved()){it.remove();child.close();continue;}
            var kind=GuardianActionClient.actionKind(child.owner);
            var phase=NativeArcWarlockBodyEffect.stormForAction(child.owner,child.cast);
            if((kind!=33&&kind!=36)||(phase==null&&child.timeline!=null)){it.remove();child.retire();continue;}
            child.advance(now,phase);
        }
        for(var it=tails.iterator();it.hasNext();){
            var child=it.next();
            if(child.owner.level()==level&&!child.owner.isRemoved())child.mix(now);
            if(child.mixer.idle()||child.owner.level()!=level||child.owner.isRemoved()){child.close();it.remove();}
        }
    }

    private final AbstractClientPlayer owner;
    private final long cast;
    private final Source source=prepared;
    private final NativeSkillCastClock clock;
    private long quietThrough;
    private final boolean observedHold;
    private NativeThermiteSourceTimeline timeline;
    private NativeArcWarlockBodyEffect.DischargeCursor charge;
    private NativeSolarMcAudioPlayback mixer;
    private NativeArcWarlockBodyEffect.StormPhase phase;
    private long sourceTime;
    private double last;
    private NativeStormtranceDischargeAudio(AbstractClientPlayer owner,GuardianActionPacket action,double now){
        this.owner=owner;cast=GuardianActionIdentity.cast(action.instance());
        clock=new NativeSkillCastClock(action.start(),action.serverPublishedTick(),now);
        // Observing a hold never replays a threshold that was open on arrival.
        observedHold=action.action()==36;
        quietThrough=observedHold||action.serverPublishedTick()>action.start()
                ? NativeSolarGrenadePhaseClock.toSourceTicks((action.serverPublishedTick()-action.start())/20f):-1;
        last=now;
    }
    private void advance(double now,NativeArcWarlockBodyEffect.StormPhase current){
        phase=current;
        if(phase==null)return;
        if(timeline==null){
            charge=new NativeArcWarlockBodyEffect.DischargeCursor(NativeArcGrenadePhases.currentDefinitions().stormCharge);
            timeline=new NativeThermiteSourceTimeline(source.plan(),(int)(cast^clock.serverStart()),this);
            inputs();
            quietThrough=source.historicalCutoff(quietThrough,observedHold,charge.value(),STEP);
            timeline.start(0);
        }
        long time=sourceAge(now);
        while(sourceTime+STEP<=time){sourceTime+=STEP;inputs();timeline.advance(STEP);}
        mix(now);
    }
    private long sourceAge(double now){
        return NativeSolarGrenadePhaseClock.toSourceTicks((float)(clock.elapsedTicks(now)/20));
    }
    private void inputs(){
        double parentTick=clock.serverStart()-phase.clock().serverStart()+NativeSolarWorkClock.ticksToSeconds(sourceTime)*20d;
        charge.sample(phase.dischargeEdges(),parentTick);
    }
    private void mix(double now){if(mixer!=null)mixer.frame((float)(Math.max(0,now-last)/20));last=now;}
    private void retire(){if(mixer!=null&&!mixer.idle())tails.add(this);else close();}
    private void close(){if(mixer!=null)mixer.close();}
    public float scalar(int key){
        return switch(key){
            case 0xAA44923D -> charge.active()?1:0;
            case 0xDA025F51 -> charge.value();
            default -> throw new IllegalArgumentException("Unbound discharge group input "+Integer.toHexString(key));
        };
    }
    public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        var sound=source.sound();
        if(work.index()!=sound.workIndex()||sourceTime<=quietThrough)return;
        if(mixer==null)mixer=new NativeSolarMcAudioPlayback(owner,phase.cast()^this.clock.serverStart(),source.profile(),owner::position);
        float relation=NativeAudioListenerInputs.sample(owner,Minecraft.getInstance().player).relation();
        var values=List.of(new NativeSolarWork6.ParameterValue(sound.parameters().get(0).originalName(),relation));
        mixer.playOneShot(sound,null,NativeSolarAudioParameters.ownedWork6(values,-1,null));

    }
    public float selectDuration(NativeThermiteSourceTimeline.Work work,float duration){return duration;}
    public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,float dt){}
    public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state){}
    public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state){}
    public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,boolean hidden){}
    public void completed(){}
}

