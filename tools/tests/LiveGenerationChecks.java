package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

/** Client generation ownership, runner parity, and wire-provider round trips. */
public final class LiveGenerationChecks {
    static int tracks, samples, profiles;
    static void check(boolean ok, Object context) {
        if (!ok) throw new AssertionError(context);
    }

    static void clips(Path file) throws Exception {
        try (var reader = Files.newBufferedReader(file)) {
            var templates = BedrockAnimationReader.read(reader).stream().map(ObjectAnimation.Template::new).toList();
            AnimationListenerSupplier none = (node, type) -> null;
            var a = AnimationController.fromTemplates(templates, none);
            var b = AnimationController.fromTemplates(List.of(), none);
            Map<String,ObjectAnimation.Template> byName = new LinkedHashMap<>();
            for (var t : templates) {
                byName.put(t.name(), t);
                a.providePrototypeIfAbsent(t.name(), () -> { throw new AssertionError("shadowed clip"); });
                b.provideTemplateIfAbsent(t);
            }
            for (var t : byName.values()) {
                a.runAnimation(0, t.name(), ObjectAnimation.PlayType.LOOP, 0);
                var runner = a.getAnimation(0).getAnimation();
                var reference = new ObjectAnimation(t.instantiate());
                check(a.prototypes.isEmpty(), "runner retained a second pose");
                check(runner.getMaxEndTimeS() == reference.getMaxEndTimeS(), file);
                check(List.copyOf(runner.getChannels().keySet()).equals(List.copyOf(reference.getChannels().keySet())), file);
                for (var entry : reference.getChannels().entrySet()) {
                    var actual = runner.getChannels().get(entry.getKey());
                    for (int i=0;i<entry.getValue().size();i++) {
                        var x = entry.getValue().get(i);
                        var y = actual.get(i);
                        check(x.type == y.type && x.content == y.content && x.interpolator == y.interpolator, file);
                        tracks++;
                    }
                }
            }
            if (templates.isEmpty()) return;
            var name = templates.getFirst().name();
            var pose = a.getPrototype(name);
            check(pose != b.getPrototype(name) && pose == a.getPrototype(name), file);
            a.runAnimation(0, name, ObjectAnimation.PlayType.LOOP, 0);
            var first = a.getAnimation(0).getAnimation();
            a.runAnimation(1, name, ObjectAnimation.PlayType.PLAY_ONCE_HOLD, 0);
            var second = a.getAnimation(1).getAnimation();
            check(first != second && second != pose, file);
            if (first.getSoundChannel() != null) check(first.getSoundChannel() != second.getSoundChannel(), file);
            for (var entry : first.getChannels().entrySet()) {
                var x = entry.getValue().getFirst();
                var y = second.getChannels().get(entry.getKey()).getFirst();
                var z = pose.getChannels().get(entry.getKey()).getFirst();
                x.amplitude = 0;
                check(y.amplitude == 1 && z.amplitude == 1 && x.getListeners() != y.getListeners(), file);
            }
        }
    }

    static void providers(Path file) throws Exception {
        var gson = CommonAssetsManager.GSON;
        var json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        var data = gson.fromJson(json, GunData.class);
        for (boolean accuracy : new boolean[]{true,false}) {
            String key = accuracy ? "providers" : "provider_branches";
            if (accuracy && data.getSourceAccuracy() == null) continue;
            if (!accuracy && (data.getSourceRecoil()==null || !data.getSourceRecoil().hasAngularMotion()
                    || data.getSourceRecoil().angularMotion.schema!=2)) continue;
            var raw = accuracy ? json.getAsJsonObject("source_accuracy") :
                    json.getAsJsonObject("source_recoil").getAsJsonObject("angular_motion");
            Object spec = accuracy ? data.getSourceAccuracy() : data.getSourceRecoil().angularMotion;
            var field = spec.getClass().getDeclaredField(key);
            field.setAccessible(true);
            Object lanes = field.get(spec);
            var evaluate = lanes.getClass().getDeclaredMethod("evaluate",int.class,float.class);
            evaluate.setAccessible(true);
            var arr = raw.getAsJsonArray(key);
            check(arr.equals(gson.toJsonTree(spec).getAsJsonObject().get(key)), file);
            for (int i=0;i<4;i++) {
                var original = new NativeRecoilProvider(arr.get(i).getAsJsonObject(),
                        accuracy ? "previous_accuracy_fraction" : "previous_recoil_fraction");
                for (int k=0;k<=32;k++) {
                    float x = k/32f;
                    float actual = (float)evaluate.invoke(lanes,i,x);
                    check(Float.floatToRawIntBits(original.evaluate(x)) == Float.floatToRawIntBits(actual), file);
                    samples++;
                }
            }
            profiles++;
            var bad = raw.deepCopy();
            bad.getAsJsonArray(key).remove(0);
            try {
                gson.fromJson(bad,spec.getClass());
                throw new AssertionError("accepted three branches");
            } catch (JsonParseException expected) {}
        }
    }

    public static void main(String[] args) throws Exception {
        Path pack = Path.of(args[0],"destiny2_gunpack");
        try (var paths = Files.walk(pack.resolve("animations"))) {
            for (var file : paths.filter(p -> p.toString().endsWith(".animation.json")).toList()) clips(file);
        }
        try (var paths = Files.walk(pack.resolve("data/guns"))) {
            for (var file : paths.filter(p -> p.toString().endsWith(".json")).toList()) providers(file);
        }
        check(tracks>0 && samples>0, pack);
        System.out.println("PASS tracks="+tracks+" profiles="+profiles+" samples="+samples);
    }
}