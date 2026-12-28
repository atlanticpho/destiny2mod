package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.render.NativeThundercrashStartPresentation;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;

/** One JVM, six ordinary paid F casts. Fixtures select terrain/aim only;
 * production code chooses the source branch, contact, damage and retirement. */
public final class ArcNativeThundercrashClientSegment {
    public static final String FEATURE="arc_thundercrash_complete_owned_phases";
    public enum Trial { GROUND_SUPPORT, AIR_SUPPORT, GROUND_OTHER, AIR_OTHER, NATURAL_END, STOP }
    public interface Host {
        void server(Consumer<ServerPlayer> work);
        void fixture(Trial trial,Consumer<ServerPlayer> ready);
        boolean capture(String label);
    }
    private record State(long tick,int active,int charge,int action,long identity,int body,double x,double y,double z){}
    private final Host host;
    private final List<Trial> trials=Arrays.stream(System.getProperty("destiny2mod.thundercrashTrials",
        "GROUND_SUPPORT,AIR_SUPPORT,GROUND_OTHER,AIR_OTHER,NATURAL_END,STOP").split(",")).map(Trial::valueOf).toList();
    private final ConcurrentLinkedQueue<State> incoming=new ConcurrentLinkedQueue<>(),ready=new ConcurrentLinkedQueue<>();
    private final List<Map<String,Object>> results=new ArrayList<>(),samples=new ArrayList<>();
    private final Map<Long,Object> screenFrames=new LinkedHashMap<>();
    private int activations;
    private final boolean lateContact=Boolean.getBoolean("destiny2mod.thundercrashLateContactTracking");
    private boolean trackingRequested;
    private Map<String,Object> trackingReceipt;
    private double originalActivation;
    private final List<State> server=new ArrayList<>();
    private final Set<String> captures=new LinkedHashSet<>();
    private final List<String> failures=new ArrayList<>();
    private final Set<Integer> actions=new LinkedHashSet<>(),bodies=new LinkedHashSet<>(),phases=new LinkedHashSet<>();
    private final Set<String> sequences=new LinkedHashSet<>(),submitted=new LinkedHashSet<>();
    private State latest;
    private long paid,lastSample=-1,pcm,flightTick=-1;
    private int index,age,total,lastCharge,payments,lastPhase=-1,phaseEntered;
    private boolean awaiting,pressed,stopSent,done,released;
    private String failure;
    public ArcNativeThundercrashClientSegment(Host host){this.host=host;fixture();}
    private Trial trial(){return trials.get(index);}
    private State read(ServerPlayer player){
        var a=GuardianActionAuthority.tracking(player,GuardianActionAuthority.Channel.FISTS);
        return new State(player.level().getGameTime(),player.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),player.getData(ModAttachmentTypes.SUPER_CHARGE.get()),
            a==null?0:a.action(),a==null?0:a.instance(),a==null?0:a.bodyAction(),player.getX(),player.getY(),player.getZ());
    }
    private void fixture(){awaiting=true;host.fixture(trial(),p->{incoming.clear();ready.add(read(p));});}
    private void check(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    public void tick(){if(done)return;try{
        age++;total++;check(age<550&&total<3300,"Thundercrash trial timeout "+trial());
        if(awaiting){var value=ready.poll();if(value==null)return;latest=value;lastCharge=value.charge();awaiting=false;age=0;NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,0,1));}
        host.server(p->incoming.add(read(p)));
        for(State value;(value=incoming.poll())!=null;){latest=value;server.add(value);if(lastCharge>0&&value.charge()==0)payments++;lastCharge=value.charge();if(value.action()>=17&&value.action()<=19){actions.add(value.action());bodies.add(value.body());if(paid==0)paid=GuardianActionIdentity.cast(value.identity());if(value.action()==18&&flightTick<0)flightTick=value.tick();}}
        var mc=Minecraft.getInstance();
        if(!pressed){if(age<10||GuardianSkillClient.loadout==null||GuardianSkillClient.loadout.superType()!=1)return;
            check(latest.charge()==FistsRules.CHARGE&&latest.active()==0,"No fresh paid super budget");
            SuperClient.SUPER.setDown(true);KeyMapping.click(SuperClient.SUPER.getKey());pressed=true;age=0;return;}
        SuperClient.SUPER.setDown(false);
        if(trial()==Trial.STOP&&!stopSent&&flightTick>=0&&latest.tick()-flightTick>=8){stopSent=true;host.server(GuardianAbilities::cancel);}
        Map<String,Object> owned=null;
        for(var state:NativeThundercrashStartPresentation.snapshot())if(state.get("paid") instanceof Number id&&GuardianActionIdentity.cast(id.longValue())==paid)owned=state;
        if(owned!=null){
            int current=((Number)owned.get("phase")).intValue();phases.add(current);released=Boolean.TRUE.equals(owned.get("released"));
            if(lateContact&&current==2&&!trackingRequested&&lastPhase==2&&age-phaseEntered>=3){
                originalActivation=((Number)owned.get("source_seconds")).doubleValue()-((Number)owned.get("source_state_seconds")).doubleValue();
                forgetClientObservation();trackingRequested=true;
                host.server(p->FistsAbilities.track(new net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking(p,p)));
                return;
            }
            if(trackingRequested&&trackingReceipt==null&&current==2){
                double restoredOrigin=((Number)owned.get("source_seconds")).doubleValue()-((Number)owned.get("source_state_seconds")).doubleValue();
                check(((Number)owned.get("source_ability_state")).intValue()==2,"Late CONTACT did not restore active ability state");
                check(Math.abs(restoredOrigin-originalActivation)<1e-5,"Late CONTACT observation lost the accepted activation origin");
                String encoded=ArcIntegrationClientSmoke.recordedJson(owned);
                check(!encoded.contains("80C3DEB0")&&!encoded.contains("80C3DEB1"),"Late CONTACT replayed a startup sequence");
                trackingReceipt=Map.of("original_activation_seconds",originalActivation,"restored_activation_seconds",restoredOrigin,
                    "runtime",com.google.gson.JsonParser.parseString(encoded),"publisher","FistsAbilities.track / StartTracking / actual network packet");
            }
            visit(owned);
            if(current!=lastPhase||age-lastSample>=25||released){samples.add(Map.of("client_tick",mc.level.getGameTime(),"server_tick",latest.tick(),"runtime",com.google.gson.JsonParser.parseString(ArcIntegrationClientSmoke.recordedJson(owned))));lastSample=age;}
            if(current!=lastPhase)phaseEntered=age;
            String picture=trial().name().toLowerCase(Locale.ROOT)+(trackingRequested?"-late-contact":"")+"-phase-"+current+(released?"-retired":age-phaseEntered>=6?"-settled":"");
            if(!captures.contains(picture)&&host.capture("thundercrash-"+picture))captures.add(picture);
            lastPhase=current;
        }
        for(var receipt:ArcNativeRenderObserver.capture()){
            if(paid!=0&&receipt.has("kind")&&receipt.get("kind").getAsString().equals("frame")){
                screenFrames.put(receipt.get("serial").getAsLong(),Map.of("client_age_ticks",age,"frame",receipt));
            }
            if(age%4==0&&receipt.has("kind")&&receipt.get("kind").getAsString().equals("particle")&&receipt.has("cast")){
            var identity=receipt.getAsJsonObject("cast");if(GuardianActionIdentity.cast(identity.get("cast").getAsLong())==paid){submitted.add(receipt.toString());}
            }
        }
        if(paid!=0&&latest.active()==0&&released&&age>25){validate();finishTrial(null);}
    }catch(Throwable error){finishTrial(error.toString());}}
    @SuppressWarnings("unchecked") private void visit(Object value){
        if(value instanceof Map<?,?> map){
            if(map.get("source_sequence") instanceof String sequence)sequences.add(sequence);
            if(map.get("shared_paid_nonzero_pcm_frames") instanceof Number n)pcm=Math.max(pcm,n.longValue());
            if(map.get("selected_ability_activation_count") instanceof Number n)activations=Math.max(activations,n.intValue());
            for(var child:map.values())visit(child);
        }else if(value instanceof Iterable<?> list)for(var child:list)visit(child);
    }
    /** Test-only loss of the local observation; server cast/charge and prepared
     * resources stay intact. The real tracking publisher restores the client. */
    private void forgetClientObservation()throws ReflectiveOperationException{
        var field=NativeThundercrashStartPresentation.class.getDeclaredField("ACCEPTED");field.setAccessible(true);
        var accepted=(Map<?,?>)field.get(null);var entries=accepted.entrySet().iterator();boolean removed=false;
        while(entries.hasNext()){
            var value=entries.next().getValue();var runtimeField=value.getClass().getDeclaredField("runtime");runtimeField.setAccessible(true);var runtime=runtimeField.get(value);
            if(runtime==null)continue;
            var snapshot=runtime.getClass().getDeclaredMethod("snapshot");snapshot.setAccessible(true);
            var state=(Map<?,?>)snapshot.invoke(runtime);
            if(GuardianActionIdentity.cast(((Number)state.get("paid")).longValue())!=paid)continue;
            var close=runtime.getClass().getDeclaredMethod("close");close.setAccessible(true);close.invoke(runtime);entries.remove();removed=true;
        }
        check(removed,"No actual accepted client owner to stop observing");
    }
    private void validate(){
        check(payments==1,"Expected one real F payment; got "+payments);
        if(lateContact)check(trackingReceipt!=null,"Missing late CONTACT tracking receipt");
        check(activations==1,"Expected exactly one bound source Work19 activation; got "+activations);
        check(actions.containsAll(Set.of(17,18)),"Missing server start or flight action");
        boolean air=trial()!=Trial.GROUND_SUPPORT&&trial()!=Trial.GROUND_OTHER;
        check(bodies.contains(air?117:113),"Wrong original ground/air body branch: "+bodies);
        check(sequences.contains(air?"80C3DEB1":"80C3DEB0"),"Wrong original startup source request");
        if(trial()==Trial.NATURAL_END||trial()==Trial.STOP){check(!actions.contains(19),"Unexpected contact in no-contact fixture");check(phases.contains(trial()==Trial.STOP?4:3),"Missing actual terminal publication");}
        else {int body=trial()==Trial.GROUND_SUPPORT||trial()==Trial.AIR_SUPPORT?120:118;
            check(actions.contains(19)&&bodies.contains(body),"Wrong original contact body: "+bodies);
            check(sequences.contains(body==120?"80C3DEC7":"80C3DEC8"),"Missing selected source contact sequence");}
        check(!submitted.isEmpty(),"No actual particle collector receipts for this paid owner");
        check(pcm>0,"No nonzero actual PCM associated with the paid source owner");
        check(released,"Source children/audio/projection tails have not retired");
    }
    private void finishTrial(String error){
        SuperClient.SUPER.setDown(false);if(error!=null){failures.add(trial()+": "+error);failure=error;}
        var out=new LinkedHashMap<String,Object>();out.put("trial",trial().name());out.put("all_logic_passed",error==null);out.put("failure",error);out.put("paid_cast_id",paid);out.put("payments",payments);
        out.put("server",List.copyOf(server));out.put("runtime_samples",List.copyOf(samples));out.put("actions",List.copyOf(actions));out.put("body_branches",List.copyOf(bodies));
        out.put("source_sequences",List.copyOf(sequences));out.put("actual_particle_receipts",List.copyOf(submitted));out.put("nonzero_pcm_frames",pcm);out.put("pictures",List.copyOf(captures));out.put("retired",released);
        out.put("source_ability_activations",activations);out.put("actual_screen_frames",List.copyOf(screenFrames.values()));
        out.put("late_contact_tracking",trackingReceipt);
        results.add(out);ArcNativeStandaloneReceipt.save("thundercrash-trial-"+index,out);
        if(++index==trials.size()){done=true;return;}
        server.clear();samples.clear();actions.clear();bodies.clear();phases.clear();sequences.clear();submitted.clear();captures.clear();incoming.clear();ready.clear();
        screenFrames.clear();activations=0;trackingRequested=false;trackingReceipt=null;paid=pcm=0;lastSample=flightTick=-1;lastPhase=-1;payments=age=0;pressed=stopSent=released=false;fixture();
    }
    public boolean done(){return done;}
    public Map<String,Object> receipt(){var result=new LinkedHashMap<String,Object>();result.put("case",FEATURE);result.put("complete",done);result.put("all_logic_passed",done&&failures.isEmpty());result.put("failure",failure);result.put("failures",List.copyOf(failures));result.put("trials",List.copyOf(results));result.put("visual_acceptance",false);result.put("audible_acceptance",false);return result;}
    public void close(){SuperClient.SUPER.setDown(false);}
}
