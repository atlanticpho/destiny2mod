package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.client.render.FixedMesh;

import com.google.gson.Gson;
import java.io.IOException;
import java.util.Map;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.*;
import java.lang.Math;

/** Original rigid skin and decoded native poses; scene placement is a separate adapter. */
public final class GhostNativeAssets extends SimplePreparableReloadListener<GhostNativeAssets.Model> {
    private static volatile Model current;
    public static Model current() { return current; }
    private static final class MeshFile { float[][] vertices; int[][] triangles; Surface[] layers; int bones; float display_scale; }
    private static final class AnimationFile { Map<String, Clip> clips; }
    private static final class AudioFile { Map<String, List<GhostSoundTimeline.Marker>> timelines; }
    private static final class EyeFile { Map<String, EyeClip> timelines; }
    public record Surface(String texture, boolean emissive, int[][] triangles) {}
    private record Source(float[][] vertices,int[][] triangles) implements FixedMesh.TriangleInput {}
    public record Layer(ResourceLocation texture,boolean eye,boolean emissive,FixedMesh.Range range){}
    public record Model(FixedMesh.RigidSkin geometry,Layer[] layers, Map<String, Clip> clips, Map<String, List<GhostSoundTimeline.Marker>> audio, Map<String,net.minecraft.sounds.SoundEvent> sounds, Map<String, EyeClip> eyes, float scale) {}
    public record Pose(Matrix4f[] transforms, Matrix3f[] normals) {}
    public static final class EyeClip {
        float duration; float[] eyelid;
        public float sample(double seconds, boolean loop) {
            double t = loop ? Math.max(0, seconds) % duration : Math.clamp(seconds, 0, duration);
            double frame = t / duration * (eyelid.length - 1);
            int lo = Math.min((int) frame, eyelid.length - 1), hi = Math.min(lo + 1, eyelid.length - 1);
            return (float) (eyelid[lo] + (eyelid[hi] - eyelid[lo]) * (frame - lo));
        }
    }
    public static final class Clip {
        String tag; float duration; float[][][] frames;
        public Pose sample(double seconds, boolean loop) {
            float t = (float)(loop ? Math.max(0,seconds)%duration : Math.clamp(seconds,0,duration));
            float frame = t / duration * (frames.length - 1);
            int lo = (int) frame, hi = Math.min(lo + 1, frames.length - 1); float alpha = frame - lo;
            Matrix4f[] transforms = new Matrix4f[frames[lo].length]; Matrix3f[] normals = new Matrix3f[frames[lo].length];
            var q=new Quaternionf();var other=new Quaternionf();
            var p=new Vector3f();var target=new Vector3f();
            for (int bone = 0; bone < transforms.length; bone++) {
                float[] a = frames[lo][bone], b = frames[hi][bone];
                q.set(a[0],a[1],a[2],a[3]).slerp(other.set(b[0],b[1],b[2],b[3]),alpha).normalize();
                p.set(a[4],a[5],a[6]).lerp(target.set(b[4],b[5],b[6]),alpha);
                transforms[bone] = new Matrix4f().translation(p).rotate(q).scale(a[7] + (b[7] - a[7]) * alpha);
                normals[bone] = new Matrix3f().rotation(q);
            }
            return new Pose(transforms, normals);
        }
    }
    static void normalizeRotation(float[] bone) {
        double length = Math.hypot(Math.hypot(bone[0], bone[1]), Math.hypot(bone[2], bone[3]));
        for (int i=0; i<4; i++) bone[i]=(float)(bone[i]/length);
    }
    private static <T> T read(Gson gson,ResourceManager resources, String path, Class<T> type) throws IOException {
        try (var reader = resources.getResourceOrThrow(ResourceLocation.fromNamespaceAndPath("destiny2mod", path)).openAsReader()) {
            return gson.fromJson(reader, type);
        }
    }
    @Override protected Model prepare(ResourceManager resources, ProfilerFiller profiler) {
        try {
            var gson=new Gson();
            var mesh = read(gson,resources, "models/ghost/generalist.json", MeshFile.class);
            var animation = read(gson,resources, "animations/ghost/native.json", AnimationFile.class);
            var audio = read(gson,resources, "animations/ghost/audio.json", AudioFile.class);
            var eyes = read(gson,resources, "animations/ghost/eye.json", EyeFile.class);
            var sounds=new java.util.HashMap<String,net.minecraft.sounds.SoundEvent>();
        for (String role : new String[]{"summon", "idle", "recall", "scan_start", "scan_loop", "scan_end"}) {
                Clip clip = animation.clips.get(role);
                var markers = audio.timelines.get(role);
                for (var marker : markers) {
                    sounds.computeIfAbsent(marker.sound(),name->net.minecraft.sounds.SoundEvent.createVariableRangeEvent(ResourceLocation.parse(name)));
                }
                for (float[][] frame : clip.frames) {
                    for (float[] bone : frame) {
                        normalizeRotation(bone);
                    }
                }
            }
            var layers=new Layer[mesh.layers.length];
            for(int i=0;i<layers.length;i++){
                var source=mesh.layers[i];
                var texture=ResourceLocation.fromNamespaceAndPath("destiny2mod","textures/entity/ghost/"+source.texture()+".png");
                layers[i]=new Layer(texture,"generalist_eye".equals(source.texture()),source.emissive(),FixedMesh.Range.layer(source.triangles()));
            }
            var geometry=new FixedMesh.RigidSkin(new Source[]{new Source(mesh.vertices,mesh.triangles)});
            return new Model(geometry,layers, Map.copyOf(animation.clips), Map.copyOf(audio.timelines),Map.copyOf(sounds), Map.copyOf(eyes.timelines), mesh.display_scale);
        } catch (IOException | RuntimeException ex) { throw new IllegalStateException("Cannot load original Generalist Shell assets", ex); }
    }
    @Override protected void apply(Model model, ResourceManager resources, ProfilerFiller profiler) { current = model; }
}
