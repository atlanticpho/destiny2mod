package com.atlanticpho.destiny2mod.enemy.walker.geometry;

import java.io.*;
import java.util.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector3d;

/** Common/server pose sampling. Seconds are explicit clip time, not entity age.
 * This class does not load Gecko, renderers, Minecraft client or resource textures.
 */
public final class WalkerPoseSampler {
    public static final String RESOURCE = "/data/destiny2mod/walker/fallen_walker_combat.bin.gz";
    public enum Playback { AUTO, LOOP, HOLD }
    public enum Socket { CANNON_MUZZLE, MACHINE_GUN_MUZZLE, MACHINE_GUN_1, MACHINE_GUN_2, MACHINE_GUN_3, MACHINE_GUN_4, TURRET_PIVOT }
    public record Clip(String name, double seconds, Playback playback) {
        public Clip { Objects.requireNonNull(name); Objects.requireNonNull(playback); finite(seconds); if (seconds < 0) throw new IllegalArgumentException("Negative clip time"); }
        public Clip(String name, double seconds) { this(name, seconds, Playback.AUTO); }
    }
    /** MC degrees relative to body/mechanical parent: positive yaw follows body yaw, positive pitch points down. */
    public record Aim(double turretYawDegrees, double turretPitchDegrees, double machineGunYawDegrees, double machineGunPitchDegrees) {
        public static final Aim ZERO = new Aim(0,0,0,0);
        public Aim(double yaw, double pitch) { this(yaw,pitch,0,0); }
        public Aim { finite(turretYawDegrees); finite(turretPitchDegrees); finite(machineGunYawDegrees); finite(machineGunPitchDegrees); }
    }
    public record SocketPose(Vec3 position, Vec3 forward) {}
    /** Local animation channels AFTER aim, excluding pivot/bind position.
     * Translation is in renderer-coordinate blocks; GeoBone position X has the
     * opposite sign, so copy as (-x*16,y*16,z*16). Rotation is already radians
     * in GeoBone's render axes. This schema permits only unit bone scale.
     */
    public record LocalPose(Vec3 translationBlocks, Vec3 rotationRadians, Vec3 scale) {}
    private final WalkerGeometryData data;
    private WalkerPoseSampler(WalkerGeometryData data) { this.data = data; }
    private static class DefaultHolder {
        static final WalkerPoseSampler INSTANCE = read();
        private static WalkerPoseSampler read() {
            InputStream in = WalkerPoseSampler.class.getResourceAsStream(RESOURCE);
            if (in == null) throw new IllegalStateException("Missing packaged Walker geometry " + RESOURCE);
            try { return load(in); } catch (IOException e) { throw new IllegalStateException("Invalid packaged Walker geometry", e); }
        }
    }
    public static WalkerPoseSampler loadDefault() { return DefaultHolder.INSTANCE; }
    /** Takes ownership of the stream. Can load an explicitly selected server data-pack resource. */
    public static WalkerPoseSampler load(InputStream in) throws IOException { return new WalkerPoseSampler(WalkerGeometryData.load(in)); }
    public String geoSha256() { return data.geoSha256; }
    public String animationSha256() { return data.animationSha256; }
    public Set<String> animationNames() { return data.animations.keySet(); }
    public int cubeCount() { return data.boxes.size(); }
    public int boneCount() { return data.bones.size(); }
    public double clipDuration(String name) { return animation(name).length(); }

    public Pose sample(String bodyClip, double bodySeconds, String weaponClip, double weaponSeconds) {
        return sample(bodyClip,bodySeconds,weaponClip,weaponSeconds,Aim.ZERO);
    }
    public Pose sample(String bodyClip, double bodySeconds, String weaponClip, double weaponSeconds, float yaw, float pitch) {
        return sample(bodyClip,bodySeconds,weaponClip,weaponSeconds,new Aim(yaw,pitch));
    }
    public Pose sample(String bodyClip, double bodySeconds, String weaponClip, double weaponSeconds, Aim aim) {
        return sample(new Clip(bodyName(bodyClip), bodySeconds), weaponClip == null ? List.of() : List.of(new Clip(weaponName(weaponClip),weaponSeconds)), aim);
    }
    /** Later layers override only channels actually present; no synthetic zero tracks reset the body. */
    public Pose sample(Clip body, List<Clip> weapons, Aim aim) {
        Objects.requireNonNull(body); Objects.requireNonNull(weapons); Objects.requireNonNull(aim);
        double[] positions = new double[data.bones.size()*3], rotations = new double[positions.length];
        apply(body,body.name,positions,rotations);
        for (Clip clip : weapons) apply(clip,weaponName(clip.name),positions,rotations);
        return new Pose(data,positions,rotations,aim);
    }
    /** Replace, never accumulate, the aim overlay on an immutable sampled/blended pose.
     * For renderer parity, sample/blend animation first with Aim.ZERO, then apply current aim.
     */
    public Pose withAim(Pose pose, Aim aim) {
        own(pose);Objects.requireNonNull(aim);
        return new Pose(data,pose.positions,pose.nativeRotations,aim);
    }
    /** Frozen native (pre-aim) transition source for tracking/late-join sync.
     * Contains both asset hashes and 63 * 6 floats; caller owns synchronization and elapsed time.
     */
    public byte[] encodeNativePose(Pose pose) {
        own(pose);
        try {
            var bytes=new ByteArrayOutputStream(4+66+66+4+pose.positions.length*8);var out=new DataOutputStream(bytes);
            out.writeInt(0x57505331);out.writeUTF(data.geoSha256);out.writeUTF(data.animationSha256);out.writeInt(data.bones.size());
            for(int i=0;i<pose.positions.length;i++) {
                float position=(float)pose.positions[i],rotation=(float)pose.nativeRotations[i];
                if(!Float.isFinite(position)||!Float.isFinite(rotation))throw new IllegalArgumentException("Pose exceeds snapshot float range");
                out.writeFloat(position);out.writeFloat(rotation);
            }
            out.flush();return bytes.toByteArray();
        } catch(IOException impossible) { throw new UncheckedIOException(impossible); }
    }
    /** Fails closed on different assets, malformed length or nonfinite channels. Returned aim is ZERO. */
    public Pose decodeNativePose(byte[] bytes) throws IOException {
        Objects.requireNonNull(bytes);
        int expected=4+66+66+4+data.bones.size()*6*4;
        if(bytes.length!=expected)throw new IOException("Invalid Walker pose snapshot length");
        try(var in=new DataInputStream(new ByteArrayInputStream(bytes))) {
            if(in.readInt()!=0x57505331 || !in.readUTF().equals(data.geoSha256) || !in.readUTF().equals(data.animationSha256)
                    || in.readInt()!=data.bones.size())throw new IOException("Walker pose snapshot asset/schema mismatch");
            double[] p=new double[data.bones.size()*3],r=new double[p.length];
            for(int i=0;i<p.length;i++) {
                p[i]=in.readFloat();r[i]=in.readFloat();
                if(!Double.isFinite(p[i])||!Double.isFinite(r[i]))throw new IOException("Nonfinite pose snapshot");
            }
            return new Pose(data,p,r,Aim.ZERO);
        }
    }
    /** Explicit local-channel transition; caller owns source pose snapshot and alpha clock.
     * Shortest-angle Euler interpolation is not a claim of exact Gecko transition equivalence.
     */
    public Pose sampleBlend(Pose from, Pose to, double alpha) {
        own(from); own(to); finite(alpha); alpha=Math.clamp(alpha,0,1);
        if (alpha == 0) return from; if (alpha == 1) return to;
        double[] p=new double[from.positions.length],r=new double[p.length];
        for(int i=0;i<p.length;i++) {
            p[i]=from.positions[i]+alpha*(to.positions[i]-from.positions[i]);
            double delta=Math.IEEEremainder(to.nativeRotations[i]-from.nativeRotations[i],Math.PI*2);
            r[i]=from.nativeRotations[i]+alpha*delta;
        }
        Aim a=from.aim,b=to.aim;
        Aim blended=new Aim(a.turretYawDegrees+alpha*(b.turretYawDegrees-a.turretYawDegrees),
            a.turretPitchDegrees+alpha*(b.turretPitchDegrees-a.turretPitchDegrees),
            a.machineGunYawDegrees+alpha*(b.machineGunYawDegrees-a.machineGunYawDegrees),
            a.machineGunPitchDegrees+alpha*(b.machineGunPitchDegrees-a.machineGunPitchDegrees));
        return new Pose(data,p,r,blended);
    }
    public WorldPose world(Pose pose, Vec3 entityOrigin, double bodyYawDegrees, double entityScale) {
        own(pose); finite(entityOrigin); finite(bodyYawDegrees); finite(entityScale);
        if(entityScale<=0)throw new IllegalArgumentException("Non-positive entity scale");
        return new WorldPose(pose,entityOrigin,bodyYawDegrees,entityScale);
    }
    private void own(Pose pose) { if(pose==null || pose.data!=data)throw new IllegalArgumentException("Pose belongs to another geometry asset"); }
    private void apply(Clip clip,String name,double[] p,double[] r) {
        var a=animation(name);double t=clip.seconds;
        boolean loop=clip.playback==Playback.LOOP || clip.playback==Playback.AUTO && a.loop();
        t=loop?t%a.length():Math.min(t,a.length());
        for(var track:a.tracks())track.sample(t,track.channel()==0?p:r,track.bone()*3);
    }
    private WalkerGeometryData.Animation animation(String name) {
        var a=data.animations.get(bodyName(name));
        if(a==null)throw new IllegalArgumentException("Unknown Walker clip: "+name);return a;
    }
    private static String bodyName(String n) { Objects.requireNonNull(n);return n.startsWith("animation.")?n:"animation.fallen_walker."+n; }
    private static String weaponName(String n) { Objects.requireNonNull(n);return n.startsWith("animation.fallen_walker.weapon.")?n:"animation.fallen_walker.weapon."+n; }

    /** Immutable posed skeleton; safe to cache once per entity/tick and reuse for pellets. */
    public static final class Pose {
        final WalkerGeometryData data;
        final double[] positions,rotations,nativeRotations;
        private final Aim aim;
        final Matrix4d[] transforms;
        private Pose(WalkerGeometryData data,double[] positions,double[] nativeRotations,Aim aim) {
            this.data=data;this.positions=positions;this.nativeRotations=nativeRotations;this.aim=aim;
            double[] rotations=nativeRotations.clone();this.rotations=rotations;
            rotations[data.turretYaw]-=Math.toRadians(aim.turretYawDegrees);
            rotations[data.turretPitch]-=Math.toRadians(aim.turretPitchDegrees);
            rotations[data.chinYaw]-=Math.toRadians(aim.machineGunYawDegrees);
            rotations[data.chinPitch]-=Math.toRadians(aim.machineGunPitchDegrees);
            transforms=new Matrix4d[data.bones.size()];
            for(int i=0;i<transforms.length;i++) {
                var b=data.bones.get(i);var p=b.pivot();int k=i*3;
                Matrix4d m=b.parent()<0?new Matrix4d():new Matrix4d(transforms[b.parent()]);
                m.translate(positions[k],positions[k+1],positions[k+2]).translate(p)
                    .rotateZYX(rotations[k+2],rotations[k+1],rotations[k]).translate(-p.x,-p.y,-p.z);
                transforms[i]=m;
            }
        }
        /** All 63 retained animated bones, including zero/default channels. */
        public Set<String> boneNames() { return data.boneIndices.keySet(); }
        public LocalPose localPose(String bone) {
            Integer index=data.boneIndices.get(bone);
            if(index==null)throw new IllegalArgumentException("Unknown retained bone "+bone);
            int i=index*3;
            return new LocalPose(new Vec3(positions[i],positions[i+1],positions[i+2]),
                new Vec3(rotations[i],rotations[i+1],rotations[i+2]),new Vec3(1,1,1));
        }
        /** Bind point uses Gecko renderer coordinates in BLOCKS (X already reflected by baker). */
        public Vec3 transformPoint(String bone,Vec3 bindPoint) {
            finite(bindPoint);Integer i=data.boneIndices.get(bone);if(i==null)throw new IllegalArgumentException("Unknown retained bone "+bone);
            return transform(transforms[i],bindPoint,false);
        }
    }
    public static final class WorldPose {
        final WalkerGeometryData data;
        final Matrix4d[] toWorld,toBone;
        private final AABB bounds;
        private WorldPose(Pose pose,Vec3 origin,double yaw,double scale) {
            data=pose.data;toWorld=new Matrix4d[pose.transforms.length];toBone=new Matrix4d[toWorld.length];
            Matrix4d world=new Matrix4d().translation(origin.x,origin.y,origin.z).rotateY(Math.toRadians(180-yaw)).scale(scale);
            Vector3d corner=new Vector3d();
            double minX=Double.POSITIVE_INFINITY,minY=minX,minZ=minX;
            double maxX=Double.NEGATIVE_INFINITY,maxY=maxX,maxZ=maxX;
            for(int i=0;i<toWorld.length;i++) {
                toWorld[i]=new Matrix4d(world).mul(pose.transforms[i]);toBone[i]=new Matrix4d(toWorld[i]).invert();
                AABB local=data.boneBounds.get(i);if(local==null)continue;
                for(int j=0;j<8;j++) {
                    corner.set((j&1)==0?local.minX:local.maxX,(j&2)==0?local.minY:local.maxY,(j&4)==0?local.minZ:local.maxZ);
                    toWorld[i].transformPosition(corner);
                    minX=Math.min(minX,corner.x);minY=Math.min(minY,corner.y);minZ=Math.min(minZ,corner.z);
                    maxX=Math.max(maxX,corner.x);maxY=Math.max(maxY,corner.y);maxZ=Math.max(maxZ,corner.z);
                }
            }
            if(minX==Double.POSITIVE_INFINITY)throw new NullPointerException("empty collision geometry");
            bounds=new AABB(minX,minY,minZ,maxX,maxY,maxZ);
        }
        /** Conservative animated bounds for bullet broad-phase; includes all damage states. */
        public AABB bounds() { return bounds; }
        public SocketPose socket(Socket socket) {
            var anchor=data.sockets.get(Objects.requireNonNull(socket));
            Vec3 position=transform(toWorld[anchor.bone()],vec(anchor.position()),false);
            Vec3 forward=transform(toWorld[anchor.bone()],vec(anchor.forward()),true).normalize();
            return new SocketPose(position,forward);
        }
    }
    static Vec3 transform(Matrix4d matrix,Vec3 v,boolean direction) {
        Vector3d q=new Vector3d(v.x,v.y,v.z);if(direction)matrix.transformDirection(q);else matrix.transformPosition(q);return vec(q);
    }
    static Vec3 vec(Vector3d v) { return new Vec3(v.x,v.y,v.z); }
    static void finite(double v) { if(!Double.isFinite(v))throw new IllegalArgumentException("Nonfinite geometry argument"); }
    static void finite(Vec3 v) { Objects.requireNonNull(v);finite(v.x);finite(v.y);finite(v.z); }
}
