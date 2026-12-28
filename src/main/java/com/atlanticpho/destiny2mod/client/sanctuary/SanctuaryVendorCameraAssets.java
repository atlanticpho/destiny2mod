package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import org.joml.Matrix3f;
import org.joml.Quaternionf;

/** Source decoding and basis conversion belong to resource preparation, not screen opening. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class SanctuaryVendorCameraAssets extends SimplePreparableReloadListener<Map<String, SanctuaryVendorCameraAssets.Profile>> {
    public record Profile(String sequence, String clip, Vec3 localPosition,
                          float qx, float qy, float qz, float qw, double verticalDegrees) {
        public Quaternionf rotation() { return new Quaternionf(qx, qy, qz, qw); }
    }
    private static volatile Map<String, Profile> current = Map.of();
    public static Profile get(String vendor) { return current.get(vendor); }
    @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SanctuaryVendorCameraAssets());
    }
    @Override protected Map<String, Profile> prepare(ResourceManager manager, ProfilerFiller profiler) {
        var id = ResourceLocation.parse("destiny2mod:sanctuary/vendor_camera.json");
        var profiles = new HashMap<String, Profile>();
        // Columns of export_idle.py's D2 -> Blockbench basis C.
        var basis = new Quaternionf().setFromNormalized(new Matrix3f(0, 0, -1, -1, 0, 0, 0, 1, 0));
        var inverseBasis=new Quaternionf(basis).conjugate();
        var source=new Quaternionf();
        try (var reader = manager.getResourceOrThrow(id).openAsReader()) {
            var root = JsonParser.parseReader(reader).getAsJsonObject();
            double aspect = root.get("reference_aspect").getAsDouble();
            for (var value : root.getAsJsonArray("vendors")) {
                var row = value.getAsJsonObject();
                var adapter = row.getAsJsonObject("mc_adapter");
                double scale = adapter.get("blocks_per_source_unit").getAsDouble();
                double origin = adapter.get("vertical_origin_blocks").getAsDouble();
                var qts = row.getAsJsonArray("local_qts");
                source.set(qts.get(0).getAsFloat(),qts.get(1).getAsFloat(),qts.get(2).getAsFloat(),qts.get(3).getAsFloat());
                var rotation = basis.mul(source,source).mul(inverseBasis).normalize();
                var position = new Vec3(-qts.get(5).getAsFloat()*scale, qts.get(6).getAsFloat()*scale+origin, -qts.get(4).getAsFloat()*scale);
                double horizontal = row.get("reference_horizontal_radians").getAsDouble();
                double vertical = Math.toDegrees(2 * Math.atan(Math.tan(horizontal / 2) / aspect));
                var profile = new Profile(row.get("sequence").getAsString(), row.get("clip").getAsString(), position,
                        rotation.x, rotation.y, rotation.z, rotation.w, vertical);
                profiles.put(row.get("id").getAsString(), profile);
            }
        } catch (IOException error) { throw new UncheckedIOException("Reading " + id, error); }
        return profiles;
    }
    @Override protected void apply(Map<String, Profile> prepared, ResourceManager manager, ProfilerFiller profiler) {
        current = prepared;
    }
}
