import com.atlanticpho.destiny2mod.client.effects.*;
import com.google.gson.*;
import java.nio.file.*;

/** Offline parser fixtures and the current authored-skill retirement contract.
 * These in-memory definitions are not installed effects or native D2 VFX evidence. */
public class SnowstormChecks {
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    static boolean close(double a, double b) {
        return Math.abs(a - b) < 1e-6;
    }

    static JsonObject fixture() {
        return JsonParser.parseString("""
            {"particle_effect":{"description":{"identifier":"test:parser_fixture",
              "basic_render_parameters":{"material":"particles_blend","texture":"test:atlas"}},
              "components":{
                "minecraft:emitter_rate_instant":{"num_particles":16},
                "minecraft:emitter_lifetime_looping":{"active_time":0.65,"sleep_time":0},
                "minecraft:particle_lifetime_expression":{"max_lifetime":0.65},
                "minecraft:particle_motion_parametric":{
                  "relative_position":["variable.particle_random_1-.5","variable.particle_random_2","variable.particle_random_3-.5"],
                  "rotation":"variable.particle_random_3*360"},
                "minecraft:particle_appearance_billboard":{"size":[0.25,0.125],"facing_camera_mode":"lookat_xyz",
                  "uv":{"texture_width":256,"texture_height":128,"flipbook":{
                    "base_UV":[0,0],"size_UV":[64,64],"step_UV":[64,0],"frames_per_second":24,
                    "max_frame":8,"stretch_to_lifetime":false,"loop":true}}},
                "minecraft:particle_appearance_tinting":{"color":[0.62,0.82,1,"math.max(0,1-variable.particle_age/variable.particle_lifetime)"]}
              }}}
            """).getAsJsonObject();
    }

    static JsonObject components(JsonObject root) {
        return root.getAsJsonObject("particle_effect").getAsJsonObject("components");
    }

    static JsonObject flipbook(JsonObject root) {
        return components(root).getAsJsonObject("minecraft:particle_appearance_billboard")
            .getAsJsonObject("uv").getAsJsonObject("flipbook");
    }

    static SnowstormDefinition geometry(String[] position, String alpha, boolean ground) {
        var root = fixture();
        var c = components(root);
        c.getAsJsonObject("minecraft:particle_motion_parametric").add("relative_position", new Gson().toJsonTree(position));
        c.getAsJsonObject("minecraft:particle_appearance_tinting").getAsJsonArray("color").set(3, new JsonPrimitive(alpha));
        if (ground) c.getAsJsonObject("minecraft:particle_appearance_billboard").addProperty("facing_camera_mode", "emitter_transform_xz");
        return new SnowstormDefinition(root);
    }

    static void checkSamples(String name, SnowstormDefinition definition, double endAlpha) {
        for (int i = 0; i < definition.count; i++) {
            for (int t = 0; t <= 10; t++) {
                var sample = definition.sample(definition.lifetime * t / 10, i, 73);
                check(sample != null, "Non-finite fixture particle: " + name);
                check(sample.alpha() >= 0 && sample.alpha() <= 1, "Alpha bounds: " + name);
                for (float uv : definition.uv(sample.frame())) check(uv >= 0 && uv <= 1, "Frame outside atlas: " + name);
            }
        }
        check(close(definition.sample(definition.lifetime, 0, 0).alpha(), endAlpha), "End alpha: " + name);
        var uv = definition.uv(4);
        check(close(uv[0], 0) && close(uv[1], .5) && close(uv[2], .25) && close(uv[3], 1), "Second atlas row broken: " + name);
    }

    static void checkRetirement() throws Exception {
        check(!GuardianElementEffects.authoredSkillEffectsAllowed(), "Retired authored skill admission reopened");
        // Matches the reviewed retiredSkillAtlases in build.gradle; unrelated
        // native, weapon and Walker textures are outside this finite contract.
        var retiredAtlases = new String[]{"guardian_arc", "rift_field", "storm_bolt", "storm_burst",
            "light_core", "lift_wisp", "impact_sparks", "energy_ring"};
        for (String directory : new String[]{"src/main/resources", "build/resources/main"}) {
            Path root = Path.of(directory, "assets/destiny2mod");
            check(Files.isDirectory(root), "Missing current resource root: " + root);
            Path effects = root.resolve("guardian_effects");
            if (Files.exists(effects)) {
                try (var files = Files.walk(effects)) {
                    check(files.noneMatch(p -> p.toString().endsWith(".particle.json")), "Retired authored emitters returned: " + effects);
                }
            }
            for (String atlas : retiredAtlases) {
                check(Files.notExists(root.resolve("textures/particle/" + atlas + ".png")), "Retired authored atlas returned: " + atlas);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        double[] vars = {.325, .65, .25, .5, .75, .3, .325};
        check(close(ParticleExpression.compile("math.sin(90)+2*3-(8/4)").eval(vars), 5), "Arithmetic/degree trig");
        check(close(ParticleExpression.compile("math.max(0,1-variable.particle_age/variable.particle_lifetime)").eval(vars), .5), "Lifetime fade");
        try {
            ParticleExpression.compile("query.player_health");
            throw new AssertionError("Unsupported expression accepted");
        } catch (IllegalArgumentException expected) {}

        var fading = new SnowstormDefinition(fixture());
        checkSamples("fading billboard", fading, 0);
        check(close(fading.sample(.325, 0, 73).alpha(), .5), "Half-life fade");
        check(fading.sample(.325, 3, 73).equals(fading.sample(.325, 3, 73)), "Seeded sample is not reproducible");
        check(!fading.sample(.325, 3, 73).equals(fading.sample(.325, 3, 74)), "Different seeds produce identical particles");
        check(fading.sample(.5, 0, 73).frame() == 4, "FPS flipbook did not wrap");
        var stretchedRoot = fixture();
        flipbook(stretchedRoot).addProperty("stretch_to_lifetime", true);
        flipbook(stretchedRoot).addProperty("loop", false);
        var stretched = new SnowstormDefinition(stretchedRoot);
        check(stretched.sample(.325, 0, 73).frame() == 4, "Lifetime stretch frame");
        check(stretched.sample(stretched.lifetime, 0, 73).frame() == 7, "Nonlooping flipbook end clamp");

        // Preserve the old geometric parser checks as explicit fixtures, rather
        // than requiring the retired skill/orb/rift exports to be installed.
        String radius = "(3*math.sqrt(variable.particle_age/variable.particle_lifetime))";
        String azimuth = "(variable.particle_random_1*360)", elevation = "(variable.particle_random_2*90)";
        var hemisphere = geometry(new String[]{radius + "*math.cos(" + azimuth + ")*math.cos(" + elevation + ")",
            radius + "*math.sin(" + elevation + ")", radius + "*math.sin(" + azimuth + ")*math.cos(" + elevation + ")"},
            "math.max(0,1-variable.particle_age/variable.particle_lifetime)", false);
        checkSamples("expanding hemisphere", hemisphere, 0);
        for (int i = 0; i < hemisphere.count; i++) for (int t = 0; t <= 10; t++) {
            var s = hemisphere.sample(hemisphere.lifetime * t / 10, i, 73);
            check(s.y() >= 0, "Hemisphere below ground");
            check(close(Math.sqrt(s.x() * s.x() + s.y() * s.y() + s.z() * s.z()), 3 * Math.sqrt(t / 10.)), "Hemisphere radius");
        }
        String cosine = "math.cos(" + azimuth + ")", sine = "math.sin(" + azimuth + ")";
        String denominator = "math.max(math.abs(" + cosine + "),math.abs(" + sine + "))";
        var perimeter = geometry(new String[]{"1.48*" + cosine + "/" + denominator, "1+.98*" + sine + "/" + denominator, "0"},
            "math.max(0,1-variable.particle_age/variable.particle_lifetime)", false);
        checkSamples("perimeter", perimeter, 0);
        for (int i = 0; i < perimeter.count; i++) {
            var s = perimeter.sample(.325, i, 73);
            check(Math.abs(s.x()) > 1.47 || s.y() < .021 || s.y() > 1.979, "Perimeter particle in center");
        }
        var ground = geometry(new String[]{"0", "0", "0"}, ".325", true);
        check(ground.groundPlane, "Ground-plane facing mode");
        checkSamples("persistent ground plane", ground, .325);
        for (double alpha : new double[]{.95, .35, 1}) {
            checkSamples("persistent billboard " + alpha, geometry(new String[]{"0", "0", "0"}, Double.toString(alpha), false), alpha);
        }
        checkRetirement();
        System.out.println("PASS: in-memory Snowstorm parser fixtures (expressions, seeded sampling, geometry, fade, ground plane and atlas wrapping); retired authored emitters/atlases absent from source and processed resources. No native-VFX or live-render acceptance.");
    }
}
