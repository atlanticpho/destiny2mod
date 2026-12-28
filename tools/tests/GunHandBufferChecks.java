import com.atlanticpho.destiny2mod.client.render.GunHandRenderContext;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.lang.reflect.Field;
import net.minecraft.client.renderer.RenderType;

/** CPU BufferBuilder checks only: does not create Minecraft, a window, or an OpenGL context. */
public class GunHandBufferChecks {
    private static String phase = "hand";

    private static final class RecordingType extends RenderType {
        int vertices;
        RecordingType(String name) {
            super(name, DefaultVertexFormat.POSITION, VertexFormat.Mode.TRIANGLES,
                256, false, false, () -> {}, () -> {});
        }
        @Override public void draw(MeshData data) {
            if (!phase.equals("hand")) throw new AssertionError("Flushed outside hand projection");
            vertices += data.drawState().vertexCount();
            data.close();
        }
    }

    private static void triangle(VertexConsumer consumer) {
        consumer.addVertex(0, 0, 0);
        consumer.addVertex(1, 0, 0);
        consumer.addVertex(0, 1, 0);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        var body = new RecordingType("body");
        var glow = new RecordingType("glow");
        for (int frame = 0; frame < 3; frame++) {
            phase = "hand";
            try (var scope = GunHandRenderContext.begin()) {
                var buffers = GunHandRenderContext.buffers();
                var retainedBody = buffers.getBuffer(body);
                triangle(retainedBody);
                try (var nested = GunHandRenderContext.begin()) {
                    check(GunHandRenderContext.buffers() == buffers, "Nested delegate changed buffer owner");
                    triangle(buffers.getBuffer(glow));
                }
                check(body.vertices == frame * 6, "Type switch or nested scope flushed retained consumer");
                triangle(retainedBody); // The old single shared immediate builder fails here.
            }
            phase = "world";
            check(body.vertices == (frame + 1) * 6, "Body delayed or duplicated");
            check(glow.vertices == (frame + 1) * 3, "Delegate delayed or duplicated");
        }
        phase = "hand";
        try {
            try (var scope = GunHandRenderContext.begin()) {
                triangle(GunHandRenderContext.buffers().getBuffer(glow));
                throw new IllegalStateException("simulated delegate failure");
            }
        } catch (IllegalStateException expected) {}
        Field depth = GunHandRenderContext.class.getDeclaredField("depth");
        depth.setAccessible(true);
        check(depth.getInt(null) == 0, "Exception leaked first-person context");
        check(glow.vertices == 12, "Exception left queued geometry for next frame");
        System.out.println("PASS: retained consumers, nested delegates, once-only hand flush, frame reuse, exception cleanup");
    }
}
