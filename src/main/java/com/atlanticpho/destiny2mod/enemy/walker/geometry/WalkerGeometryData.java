package com.atlanticpho.destiny2mod.enemy.walker.geometry;

import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3d;
import org.joml.Quaterniond;
import org.joml.Vector3d;

/** Versioned common-only data; contains no textures, Gecko classes or client loading. */
final class WalkerGeometryData {
    record Bone(String name, int parent, Vector3d pivot) {}
    record Box(int index, int bone, int zone, Vector3d center, Vector3d half, Matrix3d rotation) {}
    record Anchor(int bone, Vector3d position, Vector3d forward) {}
    record Track(int bone, int channel, float[] values) {
        void sample(double time, double[] out, int offset) {
            int count = values.length / 4;
            int low = 0, high = count - 1;
            while (low < high) {
                int mid = (low + high + 1) >>> 1;
                if (values[mid * 4] <= time) low = mid; else high = mid - 1;
            }
            int i = low * 4, next = Math.min(low + 1, count - 1) * 4;
            double weight = next == i ? 0 : Math.clamp((time - values[i]) / (values[next] - values[i]), 0, 1);
            for (int axis = 0; axis < 3; axis++) out[offset + axis] = values[i + 1 + axis] + weight * (values[next + 1 + axis] - values[i + 1 + axis]);
        }
    }
    record Animation(double length, boolean loop, List<Track> tracks) {}
    final String geoSha256, animationSha256;
    final List<Bone> bones;
    final List<Box> boxes;
    final List<List<Box>> boxesByBone;
    final List<AABB> boneBounds;
    final Map<String, Integer> boneIndices;
    final int turretYaw,turretPitch,chinYaw,chinPitch;
    final Map<WalkerPoseSampler.Socket, Anchor> sockets;
    final Map<String, Animation> animations;

    private WalkerGeometryData(DataInputStream in) throws IOException {
        if (in.readInt() != 0x57474D31 || in.readInt() != 1) throw new IOException("Unsupported Walker geometry schema");
        geoSha256 = in.readUTF(); animationSha256 = in.readUTF();
        int boneCount = count(in, 512);
        var boneList = new ArrayList<Bone>(boneCount); var indices = HashMap.<String,Integer>newHashMap(boneCount);
        for (int i = 0; i < boneCount; i++) {
            String name = in.readUTF(); int parent = in.readInt();
            indices.put(name, i);
            boneList.add(new Bone(name, parent, vector(in)));
        }
        bones = Collections.unmodifiableList(boneList); boneIndices = Collections.unmodifiableMap(indices);
        turretYaw=Objects.requireNonNull(indices.get("turret_B5F0FE15"),"turret_B5F0FE15")*3+1;
        turretPitch=Objects.requireNonNull(indices.get("turret_C7B53401"),"turret_C7B53401")*3+0;
        chinYaw=Objects.requireNonNull(indices.get("chin_B5F0FE15"),"chin_B5F0FE15")*3+1;
        chinPitch=Objects.requireNonNull(indices.get("chin_34632D75"),"chin_34632D75")*3+0;
        int cubeCount = count(in, 10000);
        var boxList = new ArrayList<Box>(cubeCount); var grouped = new ArrayList<List<Box>>(boneCount);
        for (int i = 0; i < boneCount; i++) grouped.add(new ArrayList<>());
        var q=new Quaterniond();
        for (int i = 0; i < cubeCount; i++) {
            int bone = index(in, boneCount); int zone = in.readInt();
            Vector3d center = vector(in), half = vector(in);
            q.set(number(in), number(in), number(in), number(in));
            Box box = new Box(i, bone, zone, center, half, new Matrix3d().rotation(q.normalize()));
            boxList.add(box); grouped.get(bone).add(box);
        }
        boxes = Collections.unmodifiableList(boxList);
        var bounds = new ArrayList<AABB>(boneCount);
        for (int i = 0; i < boneCount; i++) {
            List<Box> group = grouped.get(i);
            grouped.set(i, Collections.unmodifiableList(group));
            double minX=Double.POSITIVE_INFINITY,minY=minX,minZ=minX;
            double maxX=Double.NEGATIVE_INFINITY,maxY=maxX,maxZ=maxX;
            for (Box box : group) {
                Matrix3d r = box.rotation; Vector3d h = box.half, c = box.center;
                double x = Math.abs(r.m00()) * h.x + Math.abs(r.m10()) * h.y + Math.abs(r.m20()) * h.z;
                double y = Math.abs(r.m01()) * h.x + Math.abs(r.m11()) * h.y + Math.abs(r.m21()) * h.z;
                double z = Math.abs(r.m02()) * h.x + Math.abs(r.m12()) * h.y + Math.abs(r.m22()) * h.z;
                minX=Math.min(minX,c.x-x);minY=Math.min(minY,c.y-y);minZ=Math.min(minZ,c.z-z);
                maxX=Math.max(maxX,c.x+x);maxY=Math.max(maxY,c.y+y);maxZ=Math.max(maxZ,c.z+z);
            }
            bounds.add(group.isEmpty()?null:new AABB(minX,minY,minZ,maxX,maxY,maxZ));
        }
        boxesByBone = Collections.unmodifiableList(grouped);
        boneBounds = Collections.unmodifiableList(bounds);
        var anchorMap = new EnumMap<WalkerPoseSampler.Socket, Anchor>(WalkerPoseSampler.Socket.class);
        int socketCount = count(in, 32);
        for (int i = 0; i < socketCount; i++) {
            WalkerPoseSampler.Socket socket;
            try { socket = WalkerPoseSampler.Socket.valueOf(in.readUTF()); }
            catch (IllegalArgumentException e) { throw new IOException("Unknown socket", e); }
            Anchor anchor = new Anchor(index(in, boneCount), vector(in), vector(in));
            anchorMap.put(socket, anchor);
            anchor.forward.normalize();
        }
        sockets = Collections.unmodifiableMap(anchorMap);
        int animationCount = count(in, 256), totalKeys = 0;
        var animMap = HashMap.<String,Animation>newHashMap(animationCount);
        for (int i = 0; i < animationCount; i++) {
            String name = in.readUTF(); double duration = number(in); boolean loop = in.readBoolean();
            int trackCount = count(in, 1024); var tracks = new ArrayList<Track>(trackCount);
            for (int j = 0; j < trackCount; j++) {
                int bone = index(in, boneCount), channel = in.readUnsignedByte();
                int keys = count(in, 20000); totalKeys += keys;
                if (keys == 0 || totalKeys > 2000000) throw new IOException("Invalid keyframe count");
                float[] values = new float[keys * 4];
                for (int k = 0; k < values.length; k++) values[k] = number(in);
                tracks.add(new Track(bone, channel, values));
            }
            animMap.put(name, new Animation(duration, loop, Collections.unmodifiableList(tracks)));
        }
        animations = Collections.unmodifiableMap(animMap);
    }
    static WalkerGeometryData load(InputStream input) throws IOException {
        Objects.requireNonNull(input, "geometry input");
        try (input; var in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(input)))) { return new WalkerGeometryData(in); }
    }
    private static int count(DataInputStream in, int max) throws IOException {
        int n = in.readInt(); if (n < 0 || n > max) throw new IOException("Invalid collection size " + n); return n;
    }
    private static int index(DataInputStream in, int count) throws IOException {
        int n = in.readInt(); if (n < 0 || n >= count) throw new IOException("Invalid bone index"); return n;
    }
    private static float number(DataInputStream in) throws IOException {
        float n = in.readFloat(); if (!Float.isFinite(n)) throw new IOException("Nonfinite geometry scalar"); return n;
    }
    private static Vector3d vector(DataInputStream in) throws IOException { return new Vector3d(number(in), number(in), number(in)); }
}
