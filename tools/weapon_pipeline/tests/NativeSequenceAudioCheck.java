import com.atlanticpho.destiny2mod.client.sound.NativeSequenceAudioState;
import com.atlanticpho.destiny2mod.client.sound.NativeSoundGrainSelector;
import com.atlanticpho.destiny2mod.client.sound.NativeAudioListenerInputs;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Source gates and interpolation through the production Java consumer.
 * This is an isolated control check; the real sound engine is tested in-client. */
public final class NativeSequenceAudioCheck {
    static void require(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    // This control fixture declares the local listener to be the weapon owner:
    // current profile semantics require owner-match=1 and allied relation=1.
    // These are explicit test inputs, not a default for unbound source leaves.
    static Map<String,Float> inputs(float firing,float spin,int rounds){return inputs(firing,spin,rounds,new NativeAudioListenerInputs.Sample(1,1));}
    static Map<String,Float> inputs(float firing,float spin,int rounds,NativeAudioListenerInputs.Sample listener){return Map.of(
        "59E4FF8D",firing,"BF74EA1A",spin,"6A1C27EE",1f,"32CC5402",(float)rounds,"9F7F13A9",150f,"79FD498A",0f,
        "39FD3B24",listener.listenerOwner(),"D6FA8024",listener.relation());}
    public static void main(String[] args)throws Exception{
        var profile=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject().getAsJsonObject("sequence_gates");
        require(profile.getAsJsonObject("inputs").keySet().equals(inputs(0,0,150).keySet()),"Control fixture does not declare every current host input");
        var definition=NativeSequenceAudioState.prepare(profile);var state=new NativeSequenceAudioState(definition);
        state.step(0,inputs(0,0,150));require(state.active().stream().noneMatch(Boolean::booleanValue),"Unfired full magazine activated source audio");
        var enters=state.step(1f/60,inputs(1,0,150));require(enters.size()==1&&enters.get(0).index()==0&&enters.get(0).entered(),"Mechanical firing gate not entered");
        float rise=profile.getAsJsonObject("spin_input").get("rise_seconds").getAsFloat();
        for(int frame=1;frame<720;frame++)state.step(1f/60,inputs(1,Math.min(1,frame/60f/rise),150));
        require(state.active().get(0)&&!state.active().get(1)&&state.active().get(2)&&state.active().get(3),"Original heat/fullspeed thresholds not executed");
        float heat=state.values().get("2D540D41");require(Math.abs(heat-.6f)<.0001,"Original .05/s heat interpolation changed: "+heat);
        var exits=state.step(0,inputs(0,0,150));require(exits.size()==2&&!state.active().get(0)&&!state.active().get(3)&&state.active().get(2),"Immediate firing/spin exit lost source heat decay");
        for(int frame=0;frame<120;frame++)state.step(1f/60,inputs(0,0,150));
        require(state.active().stream().noneMatch(Boolean::booleanValue),"Release retained source voice gate");
        float cooled=state.values().get("2D540D41");require(Math.abs(cooled-.43f)<.0001,"Original .085/s heat decay changed");
        state.step(0,inputs(0,0,44));require(!state.active().get(1),"Low-ammo threshold rounded away");
        state.step(0,inputs(0,0,43));require(state.active().get(1),"Latest ammo snapshot not consumed");
        state.step(0,inputs(0,0,150));require(!state.active().get(1),"Restored rounds retained old ammo gate");
        var next=new NativeSequenceAudioState(definition);next.step(0,inputs(0,0,150));
        require(next.values().get("2D540D41")==0,"New weapon inherited prior heat state");
        next.step(0,inputs(0,0,150,new NativeAudioListenerInputs.Sample(0,0)));
        require(next.sample("39FD3B24")==0&&next.sample("D6FA8024")==0,"Other listener input not consumed");
        next.step(0,inputs(0,0,150,new NativeAudioListenerInputs.Sample(1,1)));
        require(next.sample("39FD3B24")==1&&next.sample("D6FA8024")==1,"Owner/allied listener input not consumed");
        var unavailable=NativeAudioListenerInputs.sample(null,null);
        next.step(0,inputs(0,0,150,unavailable));
        require(next.sample("39FD3B24")==0&&next.sample("D6FA8024")==2,"Unavailable listener input contract changed");
        boolean rejected=false;try{next.step(.05f,Map.of());}catch(IllegalArgumentException expected){rejected=true;}
        require(rejected,"Missing host input silently replaced with zero");
        int playlistChecks=0;
        for(var row:profile.getAsJsonArray("voices"))for(var element:row.getAsJsonObject().getAsJsonObject("views").getAsJsonObject("local").getAsJsonArray("entry")){
            var voice=element.getAsJsonObject();if(!"playlist".equals(voice.get("kind").getAsString()))continue;
            var selector=new NativeSoundGrainSelector(voice);var recent=new ArrayDeque<String>();var random=new Random(1403);
            int avoid=voice.get("avoid_repeat").getAsInt();
            for(int i=0;i<100;i++){String chosen=selector.next(random::nextDouble);require(!recent.contains(chosen),"Original avoid-repeat violated");recent.addLast(chosen);while(recent.size()>avoid)recent.removeFirst();playlistChecks++;}
        }
        var output=new JsonObject();output.addProperty("passed",true);output.addProperty("conditional_roles",profile.getAsJsonArray("voices").size());
        output.addProperty("heat_after_12s",heat);output.addProperty("heat_after_2s_release",cooled);
        output.addProperty("source_playlist_avoid_checks",playlistChecks);output.addProperty("latest_rounds_and_capacity_consumed",true);
        output.addProperty("explicit_listener_control_inputs_checked",3);output.addProperty("listener_control_scope","owner/allied, other, unavailable; actual entity adapters require client evidence");
        output.addProperty("source_native_spin_getter_recovered",true);output.addProperty("all_native_getters_recovered",false);output.addProperty("actual_client_test",false);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(output));System.out.println(output);
    }
}
