import com.atlanticpho.destiny2mod.client.animation.PreparedGeoAnimations;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import software.bernie.geckolib.loading.FileLoader;
import software.bernie.geckolib.loading.object.BakedAnimations;

/** Run offline against a processed, bundled animation. No game or GL state. */
public final class PreparedGeoAnimationsChecks {
    static int bakes;
    static String pack = "mod/destiny2mod";
    static boolean changed;
    static final ResourceLocation id = ResourceLocation.fromNamespaceAndPath("destiny2mod", "animations/test.animation.json");

    static BakedAnimations load(ResourceManager manager) {
        return PreparedGeoAnimations.load(id, manager, () -> {
            bakes++;
            return FileLoader.loadAnimationsFile(id, manager);
        });
    }

    public static void main(String[] args) {
        var loader = PreparedGeoAnimationsChecks.class.getClassLoader();
        var source = (PackResources) Proxy.newProxyInstance(loader, new Class[]{PackResources.class},
            (o, m, a) -> { if ("packId".equals(m.getName())) return pack; throw new AssertionError(m); });
        var resource = new Resource(source, () -> changed
            ? new ByteArrayInputStream("""
                {"animations":{"replacement":{"animation_length":1,"bones":{"x":{"rotation":[1,2,3]}}}}}
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8))
            : Files.newInputStream(Path.of(args[0])));
        var manager = (ResourceManager) Proxy.newProxyInstance(loader, new Class[]{ResourceManager.class},
            (o, m, a) -> switch(m.getName()) {
                case "getResource" -> Optional.of(resource);
                case "getResourceOrThrow" -> resource;
                default -> throw new AssertionError(m);
            });
        var a = load(manager);
        var b = load(manager);
        if (bakes != 1 || a.animations() == b.animations()) throw new AssertionError("bakes " + bakes);
        int count = 0;
        for (var entry : a.animations().entrySet()) {
            var x = entry.getValue();
            var z = b.getAnimation(entry.getKey());
            if (x == z || x.boneAnimations() == z.boneAnimations() || x.keyFrames().sounds() == z.keyFrames().sounds())
                throw new AssertionError("mutable state");
            for (int i = 0; i < x.boneAnimations().length; i++) {
                var u = x.boneAnimations()[i];
                var v = z.boneAnimations()[i];
                var us = List.of(u.positionKeyFrames(), u.rotationKeyFrames(), u.scaleKeyFrames());
                var vs = List.of(v.positionKeyFrames(), v.rotationKeyFrames(), v.scaleKeyFrames());
                if (!us.equals(vs)) throw new AssertionError("channels");
                for (int n = 0; n < us.size(); n++) {
                    var f = us.get(n);
                    var g = vs.get(n);
                    var left = List.of(f.xKeyframes(), f.yKeyframes(), f.zKeyframes());
                    var right = List.of(g.xKeyframes(), g.yKeyframes(), g.zKeyframes());
                    for (int h = 0; h < 3; h++) {
                        if (left.get(h) == right.get(h)) throw new AssertionError("axis");
                        for (int k = 0; k < left.get(h).size(); k++) {
                            if (left.get(h).get(k) != right.get(h).get(k)) throw new AssertionError("sample");
                            count++;
                        }
                        left.get(h).clear();
                    }
                }
            }
        }
        a.animations().clear();
        if (count == 0 || load(manager).animations().size() != b.animations().size()) throw new AssertionError();
        changed = true;
        var replacement = load(manager);
        if (replacement.getAnimation("replacement") == null || bakes != 2) throw new AssertionError("changed input");
        pack = "override";
        load(manager);
        if (bakes != 3) throw new AssertionError("pack override");
        System.out.println("Verified " + b.animations().size() + " animations and " + count + " samples, independent lists, replacement and override");
    }
}
