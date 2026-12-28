import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext;
import com.atlanticpho.destiny2mod.client.animation.statemachine.MountaintopSourceStateMachine;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeActionSelector;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceProfile;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/** Runs real selector and state classes with controlled Minecraft input signals. */
public class VerifyNativeStateMachine {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    static class Controller extends AnimationController {
        final Set<String> names;
        Controller(Set<String> names) {
            super(names.stream().map(n -> (com.atlanticpho.destiny2mod.client.animation.ObjectAnimation)
                new com.atlanticpho.destiny2mod.client.animation.ObjectAnimation(n) {}).toList(), (n,t) -> null);
            this.names = names;
        }
        @Override public boolean containPrototype(String name) { return names.contains(name); }
        @Override public void update() { }
    }
    static class Context extends GunAnimationStateContext {
        boolean ground = true, aim, done;
        String clip;
        int plays;
        float distance, phase;
        @Override public void anchorWalkDist() { distance = 0; }
        @Override public float getWalkDist() { return distance; }
        @Override public void setAnimationProgress(int track, float p, boolean normalized) { check(normalized); phase = p; }
        @Override public boolean isOnGround() { return ground; }
        @Override public boolean isAiming() { return aim; }
        @Override public float getAimingProgress() { return aim ? 1 : 0; }
        @Override public Map<String, Object> getStateMachineParams() { return Map.of(); }
        @Override public boolean isHolding(int track) { return done; }
        @Override public boolean isStopped(int track) { return false; }
        @Override public void runAnimation(String n, int t, boolean b, int p, float blend) {
            clip = n; plays++; done = false;
            check(blend >= 0 && blend <= 1);
            getStateMachine().getAnimationController().runAnimation(t,n,
                com.atlanticpho.destiny2mod.client.animation.ObjectAnimation.PlayType.values()[p],blend);
        }
    }
    public static void main(String[] args) throws Exception {
        NativeActionSelector selector;
        try (var reader = Files.newBufferedReader(Path.of(args[0]))) { selector = new NativeActionSelector(reader); }
        var cases = JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonArray();
        int count = 0;
        for (var test : cases) {
            var row = test.getAsJsonObject(); var context = new HashMap<Integer, String>();
            for (var e : row.getAsJsonObject("context").entrySet()) context.put(Integer.valueOf(e.getKey()), e.getValue().getAsString());
            var actual = selector.choices(row.get("action").getAsString(), context).stream().map(NativeActionSelector.Choice::clip).toList();
            var expected = new java.util.ArrayList<String>();
            for (var e : row.getAsJsonArray("clips")) expected.add(e.getAsString());
            check(actual.equals(expected)); count++;
        }
        try { selector.choices("reload_full", Map.of(3, "7227540F")); throw new AssertionError(); }
        catch (IllegalArgumentException expected) { check(expected.getMessage().contains("dimension 4")); }
        var names = JsonParser.parseString(Files.readString(Path.of(args[2]))).getAsJsonObject().getAsJsonObject("animations").keySet();
        NativeSourceStateMachine sm;
        if (args.length > 3) {
            try (var reader = Files.newBufferedReader(Path.of(args[3]))) {
                sm = new NativeSourceStateMachine(new Controller(names), new NativeSourceProfile(reader));
            }
        } else sm = new MountaintopSourceStateMachine(new Controller(names));
        var c = new Context();
        sm.setContext(c); sm.initialize();
        check(c.clip.equals("native.80a8a10b") || c.clip.equals("native.80a8a0f5"));
        int before = c.plays; sm.update(); sm.update(); check(c.plays == before);
        sm.trigger("draw"); check(c.clip.equals("native.80a8a0fa")); c.done = true; sm.update();
        sm.trigger("shoot"); check(c.clip.equals("native.80a8a133")); before = c.plays;
        sm.trigger("shoot"); check(c.plays == before + 1);
        sm.trigger("reload"); check(c.clip.equals("native.80a8a126")); before = c.plays;
        c.aim = true; sm.update(); sm.trigger("reload"); check(c.plays == before);
        sm.trigger("cancel_reload"); check(c.clip.equals("native.80a8a0eb"));
        c.aim = false; sm.trigger("run"); check(c.clip.equals("native.80a8a112"));
        c.done = true; sm.update(); check(c.clip.equals("native.80a8a111"));
        c.distance = .5f; sm.update(); check(c.phase == .25f);
        before = c.plays; sm.update(); check(c.plays == before && c.phase == .25f);
        c.distance = 2.5f; sm.update(); check(c.phase == .25f);
        c.aim = true; sm.update(); check(c.clip.equals("native.80a8a0eb"));
        c.aim = false; sm.update(); check(c.clip.equals("native.80a8a112"));
        c.done = true; sm.update(); check(c.clip.equals("native.80a8a111"));
        c.ground = false; sm.trigger("idle"); sm.update(); check(c.clip.equals("native.80a8a116"));
        c.ground = true; sm.update(); check(c.clip.equals("native.80a8a10f"));
        // Enter ADS during landing, then jump/land without switching clips.
        c.aim = true; sm.update(); check(c.clip.equals("native.80a8a0eb")); before = c.plays;
        c.ground = false; sm.update(); check(c.clip.equals("native.80a8a0eb") && c.plays == before);
        c.ground = true; sm.update(); check(c.clip.equals("native.80a8a0eb") && c.plays == before);
        c.aim = false; sm.update(); check(c.clip.equals("native.80a8a10b"));
        c.aim = true; c.ground = false; sm.update();
        sm.trigger("shoot"); check(c.clip.equals("native.80a8a133"));
        c.done = true; sm.update(); check(c.clip.equals("native.80a8a0eb"));
        sm.trigger("reload"); check(c.clip.equals("native.80a8a126"));
        c.done = true; sm.update(); check(c.clip.equals("native.80a8a0eb"));
        c.aim = false; sm.update(); check(c.clip.equals("native.80a8a116"));
        c.ground = true; sm.update(); check(c.clip.equals("native.80a8a10f"));
        c.done = true; sm.update(); sm.trigger("run"); c.done = true; sm.update();
        check(c.clip.equals("native.80a8a111"));
        sm.trigger("idle"); check(c.clip.equals("native.80a8a0f1")); c.done = true; sm.update();
        c.ground = false; sm.update(); check(c.clip.equals("native.80a8a116"));
        c.ground = true; sm.update(); check(c.clip.equals("native.80a8a10f"));
        sm.trigger("put_away"); check(c.clip.equals("native.80a8a0ea")); before = c.plays;
        c.done = true; sm.update(); sm.trigger("shoot"); check(c.plays == before);
        System.out.println(count + " Java/Python source selection cases match; state routing and clip latching passed");
    }
}
