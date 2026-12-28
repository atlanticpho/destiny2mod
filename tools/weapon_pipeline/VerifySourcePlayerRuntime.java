import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceProfile;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeActionSelector;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

/** Exercise the real Java state machine with a newly compiled, arbitrary source weapon. */
public class VerifySourcePlayerRuntime {
    static void check(boolean value, String why) { if (!value) throw new AssertionError(why); }
    public static void main(String[] args) throws Exception {
        JsonObject data=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var animations=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject().getAsJsonObject("animations");
        var selector=new NativeActionSelector(new StringReader(data.get("selectors").toString()));
        var expected=new HashMap<String,java.util.Set<String>>();
        for(var entry:data.getAsJsonObject("action_evidence").entrySet()) {
            var proof=entry.getValue().getAsJsonObject();String action=proof.get("action").getAsString();
            var context=new HashMap<Integer,String>();
            proof.getAsJsonObject("context").entrySet().forEach(e->context.put(Integer.valueOf(e.getKey()),e.getValue().getAsString()));
            var actual=selector.choices(action,context);
            var predicted=proof.getAsJsonArray("candidates");
            check(actual.size()==predicted.size(),"candidate count");
            var names=new java.util.HashSet<String>();
            for(int i=0;i<actual.size();i++) {
                check(actual.get(i).clip().equals(predicted.get(i).getAsJsonObject().get("clip").getAsString()),"candidate order");
                check(actual.get(i).weight()==predicted.get(i).getAsJsonObject().get("weight").getAsDouble(),"source weight");
                names.add(actual.get(i).animation());
            }
            expected.put(action,names);
        }
        String sprint=data.getAsJsonObject("motion_overrides").get("sprint_loop").getAsString();
        expected.put("sprint_loop",java.util.Set.of(sprint));
        var sm=new NativeSourceStateMachine(new VerifyNativeStateMachine.Controller(animations.keySet()),new NativeSourceProfile(new StringReader(data.toString())));
        var c=new VerifyNativeStateMachine.Context();sm.setContext(c);sm.initialize();
        java.util.function.Consumer<String> expect=action->check(expected.get(action).contains(c.clip),action+" selected "+c.clip);
        expect.accept("idle");int n=c.plays;sm.update();sm.update();check(n==c.plays,"idle must latch");
        sm.trigger("draw");expect.accept("ready");c.done=true;sm.update();expect.accept("idle");
        sm.trigger("shoot");expect.accept("fire");n=c.plays;sm.trigger("shoot");check(c.plays==n+1,"repeated fire");
        sm.trigger("reload");expect.accept("reload_full");n=c.plays;c.aim=true;sm.update();check(n==c.plays,"ADS interrupted reload");
        sm.trigger("cancel_reload");expect.accept("iron_sight_idle");
        c.aim=false;sm.trigger("run");expect.accept("sprint_enter");c.done=true;sm.update();expect.accept("sprint_loop");
        c.distance=.5f;sm.update();check(c.phase==.25f,"walk distance drives source sprint");
        sm.trigger("idle");expect.accept("sprint_exit");c.done=true;sm.update();expect.accept("idle");
        c.ground=false;sm.update();expect.accept("jump");c.ground=true;sm.update();expect.accept("land_soft");
        c.aim=true;sm.update();expect.accept("iron_sight_idle");n=c.plays;
        c.ground=false;sm.update();c.ground=true;sm.update();check(c.plays==n,"ADS landing shake should be suppressed");
        sm.trigger("shoot");
        // One source-shot runner now samples its paired ADS pose on the live
        // aim clock. The real resource/pose test is NativeFirePoseBlendSmoke.
        expect.accept("fire");
        check(c.aim,"shot must not release ADS");c.done=true;sm.update();expect.accept("iron_sight_idle");
        sm.trigger("put_away");expect.accept("put_away");c.done=true;sm.update();n=c.plays;sm.trigger("shoot");check(n==c.plays,"holstered fire");
        var invalid=data.deepCopy();var first=invalid.getAsJsonObject("action_contexts").entrySet().iterator().next().getValue().getAsJsonObject();
        first.addProperty("3","FFFFFFFF");
        try {new NativeSourceProfile(new StringReader(invalid.toString()));throw new AssertionError("fixed context override accepted");}
        catch(IllegalArgumentException expectedFailure){check(expectedFailure.getMessage().contains("fixed source context"),"wrong validation");}
        var absent=new java.util.HashSet<>(animations.keySet());absent.remove(sprint);
        var missing=new NativeSourceStateMachine(new VerifyNativeStateMachine.Controller(absent),new NativeSourceProfile(new StringReader(data.toString())));
        missing.setContext(new VerifyNativeStateMachine.Context());
        try {missing.initialize();throw new AssertionError("missing sprint accepted");}
        catch(IllegalArgumentException expectedFailure){check(expectedFailure.getMessage().contains("Missing source clip"),"wrong missing clip validation");}
        System.out.println("PASS: "+expected.size()+" source actions; Java/Python branches and weights, latched reload, fire, draw, ADS, distance sprint, jump, landing, holster; guarded missing clips/context");
    }
}
