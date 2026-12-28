package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Object-space source poses to the exact unrounded export_animations contract. */
public final class NativeObjectPoseMapper {
    private static final Matrix4d BASIS = matrix(new double[][]{
            {0,1,0,0}, {0,0,-1,0}, {-1,0,0,0}, {0,0,0,1}});
    private static final Matrix4d BASIS_INVERSE = new Matrix4d(BASIS).transpose();
    private final List<WeaponBone> bones = new ArrayList<>();
    private final List<Hand> hands = new ArrayList<>();
    private final Matrix4d referenceInverse;
    private final Matrix4d actorCameraInverse;
    private final int cameraIndex;
    private final double units;

    private record WeaponBone(String name, int index, int parent, int sourceIndex,
                              Matrix4d inverseBindPivot, Vector3d rest) { }
    private record Hand(String name, int sourceIndex, int contactIndex, int rotationIndex, int elbowIndex,
                        boolean sourceAxis, Vector3d bindContact,
                        Matrix4d correction, Vector3d rest, Vector3d wrist) { }

    /**
     * matrixPixels includes the fixed parent-relative rest/pivot translation.
     * positionPixels is the JSON channel offset, with its Y reflection.
     * rotationXyzw goes directly to a rotation listener, without reflection.
     */
    public record LocalPose(double[] positionPixels, double[] rotationXyzw,
                            double[] scale, double[] restPixels, double[][] matrixPixels) { }

    public static NativeObjectPoseMapper fromJson(JsonObject mapping) {
        return new NativeObjectPoseMapper(mapping.getAsJsonObject("weapon_rig"),
                mapping.getAsJsonObject("source_rig").getAsJsonArray("skeleton"),
                mapping.has("camera_index") ? mapping.get("camera_index").getAsInt() : 2);
    }

    public NativeObjectPoseMapper(JsonObject weaponRig, JsonArray sourceSkeleton, int cameraIndex) {
        java.util.function.IntUnaryOperator sourceBone = slot -> sourceSkeleton.get(slot).getAsJsonObject().get("index").getAsInt();
        units = weaponRig.has("units_per_metre") ? weaponRig.get("units_per_metre").getAsDouble() : 16;
        if (!(units > 0) || !Double.isFinite(units)) throw new IllegalArgumentException("Invalid model units");
        referenceInverse = weaponRig.has("reference_camera_gun")
                ? matrix(weaponRig.getAsJsonArray("reference_camera_gun")).invert() : new Matrix4d();
        actorCameraInverse = weaponRig.has("actor_camera") ? camera(weaponRig.getAsJsonObject("actor_camera")) : null;
        this.cameraIndex = cameraIndex < 0 || actorCameraInverse != null ? cameraIndex : sourceBone.applyAsInt(cameraIndex);
        Map<Long, Integer> indices = new HashMap<>();
        for (JsonElement item : sourceSkeleton) {
            JsonObject bone = item.getAsJsonObject();
            if (indices.put(Long.parseUnsignedLong(bone.get("hash").getAsString(),16), bone.get("index").getAsInt()) != null) {
                throw new IllegalArgumentException("Ambiguous source bone hash");
            }
        }
        JsonArray source = weaponRig.getAsJsonArray("source");
        JsonObject names = weaponRig.getAsJsonObject("bone_names");
        for (int i = 0; i < source.size(); i++) {
            JsonObject bone = source.get(i).getAsJsonObject();
            int index = bone.get("index").getAsInt(), parent = bone.get("parent").getAsInt();
            if (index != i || parent >= i || parent < -1) throw new IllegalArgumentException("Unordered weapon hierarchy");
            Integer sourceIndex = indices.get(Long.parseUnsignedLong(bone.get("hash").getAsString(),16));
            if (sourceIndex == null) throw new IllegalArgumentException("Weapon bone is absent from the source rig");
            Vector3d position = vector(bone.getAsJsonArray("position"));
            Matrix4d bind = transform(values(bone.getAsJsonArray("rotation")), position,
                    bone.get("scale").getAsDouble());
            Matrix4d inverseBindPivot = bind.invert().translate(position);
            Vector3d rest = new Vector3d(position);
            if (parent != -1) rest.sub(vector(source.get(parent).getAsJsonObject().getAsJsonArray("position")));
            BASIS.transformDirection(rest).mul(units);
            bones.add(new WeaponBone(names.get(Integer.toString(index)).getAsString(), index, parent,
                    sourceIndex, inverseBindPivot, rest));
        }
        if (weaponRig.has("hands")) {
            for (Map.Entry<String, JsonElement> entry : weaponRig.getAsJsonObject("hands").entrySet()) {
                JsonObject hand = entry.getValue().getAsJsonObject();
                if (!hand.has("rest_pivot_pixels") || !hand.has("wrist_point_pixels")) {
                    throw new IllegalArgumentException("Hand proxy lacks its recorded editor pivot/contact");
                }
                int index = hand.get("source_bone").getAsInt();
                int contact = hand.has("source_contact_bone") ? hand.get("source_contact_bone").getAsInt() : index;
                Vector3d bindContact=hand.has("source_contact_bind_local")
                        ?vector(hand.getAsJsonArray("source_contact_bind_local")):null;
                int rotationIndex=hand.has("source_rotation_bone")?hand.get("source_rotation_bone").getAsInt():index;
                int elbow=hand.has("source_elbow")?hand.get("source_elbow").getAsInt():index;
                boolean sourceAxis=hand.has("source_arm_axis_from_elbow_contact")&&hand.get("source_arm_axis_from_elbow_contact").getAsBoolean();
                hands.add(new Hand(entry.getKey(), sourceBone.applyAsInt(index), sourceBone.applyAsInt(bindContact==null?contact:index),
                        sourceBone.applyAsInt(rotationIndex),sourceBone.applyAsInt(sourceAxis?elbow:index),sourceAxis,bindContact,
                        matrix(hand.getAsJsonArray("runtime_rotation_correction")),
                        reflect(vector(hand.getAsJsonArray("rest_pivot_pixels"))),
                        reflect(vector(hand.getAsJsonArray("wrist_point_pixels")))));
            }
        }
    }

    /** No holding-basis retarget occurs here; that adapter acts on controls before FK. */
    public Map<String, LocalPose> map(double[][] objectPoses) {
        Matrix4d camera = cameraIndex < 0 ? new Matrix4d()
                : actorCameraInverse != null ? new Matrix4d(actorCameraInverse) : transform(objectPoses[cameraIndex]).invert();
        Matrix4d referenceCamera = new Matrix4d(referenceInverse).mul(camera);
        Matrix4d basisCamera = new Matrix4d(BASIS).mul(referenceCamera);
        Matrix4d[] global = new Matrix4d[bones.size()];
        Map<String, LocalPose> result = new LinkedHashMap<>();
        Matrix4d local = new Matrix4d();
        for (WeaponBone bone : bones) {
            var source = transform(objectPoses[bone.sourceIndex]);
            global[bone.index] = basisCamera.mul(source,source)
                    .mul(bone.inverseBindPivot).mul(BASIS_INVERSE);
            if (bone.parent == -1) local.set(global[bone.index]);
            else local.set(global[bone.parent]).invert().mul(global[bone.index]);
            local.m30(local.m30() * units).m31(local.m31() * units).m32(local.m32() * units);
            result.put(bone.name, pose(local, bone.rest));
        }
        for (Hand hand : hands) {
            Matrix4d nativePose = transform(objectPoses[hand.sourceIndex]);
            referenceCamera.mul(nativePose,nativePose);
            Matrix4d orientation=nativePose;
            if(hand.rotationIndex!=hand.sourceIndex){
                orientation=transform(objectPoses[hand.rotationIndex]);
                referenceCamera.mul(orientation,orientation);
            }
            Matrix4d rotation = BASIS.mul(orientation,local).mul(BASIS_INVERSE).mul(hand.correction);
            rotation.m30(0).m31(0).m32(0);
            double[] contact = objectPoses[hand.contactIndex];
            Vector3d position = hand.bindContact!=null
                    ?nativePose.transformPosition(new Vector3d(hand.bindContact))
                    :referenceCamera.transformPosition(new Vector3d(contact[4], contact[5], contact[6]));
            if(hand.sourceAxis) {
                double[] elbow=objectPoses[hand.elbowIndex];
                Vector3d up=referenceCamera.transformPosition(new Vector3d(elbow[4],elbow[5],elbow[6])).sub(position);
                BASIS.transformDirection(up);
                if (!up.isFinite() || up.lengthSquared()<=1e-20) continue;
                up.normalize();
                Vector3d z=rotation.transformDirection(new Vector3d(0,0,1));
                z.fma(-z.dot(up),up);
                if (!z.isFinite() || z.lengthSquared()<=1e-20) continue;
                z.normalize();Vector3d x=up.cross(z,new Vector3d());
                Vector3d scale=rotation.getScale(new Vector3d());
                rotation.identity().m00(x.x*scale.x).m01(x.y*scale.x).m02(x.z*scale.x)
                    .m10(up.x*scale.y).m11(up.y*scale.y).m12(up.z*scale.y)
                    .m20(z.x*scale.z).m21(z.y*scale.z).m22(z.z*scale.z);
            }
            BASIS.transformDirection(position).mul(units);
            // The MC arm endpoint follows the recorded physical contact policy,
            // which may be an authored bind offset on its own animated wrist.
            // Account for rotation about the MC arm's fixed editor pivot.
            position.sub(rotation.transformDirection(new Vector3d(hand.wrist).sub(hand.rest)));
            rotation.setTranslation(position);
            result.put(hand.name, pose(rotation, hand.rest));
        }
        return result;
    }

    private static LocalPose pose(Matrix4d local, Vector3d rest) {
        Vector3d size = local.getScale(new Vector3d());
        if (!(size.x > 0 && size.y > 0 && size.z > 0)) throw new IllegalArgumentException("Singular local pose");
        Matrix4d rotation = new Matrix4d(local).scale(1 / size.x, 1 / size.y, 1 / size.z);
        Vector3d x = new Vector3d(rotation.m00(),rotation.m01(),rotation.m02());
        Vector3d y = new Vector3d(rotation.m10(),rotation.m11(),rotation.m12());
        Vector3d z = new Vector3d(rotation.m20(),rotation.m21(),rotation.m22());
        if (Math.max(Math.abs(x.dot(y)),Math.max(Math.abs(x.dot(z)),Math.abs(y.dot(z)))) > 2e-5) {
            throw new IllegalArgumentException("Source mapping produced shear");
        }
        Quaterniond q = rotation.getNormalizedRotation(new Quaterniond()).normalize();
        Vector3d offset = reflect(local.getTranslation(new Vector3d()).sub(rest));
        return new LocalPose(array(offset), new double[]{q.x,q.y,q.z,q.w}, array(size), array(rest), rows(local));
    }

    private static Matrix4d camera(JsonObject binding) {
        if (!binding.has("provider_default_verified") || !binding.get("provider_default_verified").getAsBoolean()
                || !binding.has("actors") || binding.getAsJsonArray("actors").isEmpty()
                || !"fp_camera".equals(binding.get("name").getAsString())) {
            throw new IllegalArgumentException("Unverified actor camera binding");
        }
        return matrix(binding.getAsJsonArray("local_matrix")).invert();
    }

    private static Matrix4d transform(double[] pose) {
        if (pose.length != 8) throw new IllegalArgumentException("Wrong source pose width");
        return transform(pose, new Vector3d(pose[4],pose[5],pose[6]),pose[7]);
    }
    private static Matrix4d transform(double[] q, Vector3d position, double scale) {
        Quaterniond rotation = new Quaterniond(q[0],q[1],q[2],q[3]);
        if (!(rotation.lengthSquared() > 0) || !Double.isFinite(scale)) throw new IllegalArgumentException("Invalid source transform");
        return new Matrix4d().translationRotateScale(position,rotation.normalize(),scale);
    }
    private static Matrix4d matrix(JsonArray array) {
        double[][] rows = new double[array.size()][];
        for (int i = 0; i < rows.length; i++) rows[i] = values(array.get(i).getAsJsonArray());
        return matrix(rows);
    }
    private static Matrix4d matrix(double[][] rows) {
        if (rows.length != 3 && rows.length != 4) throw new IllegalArgumentException("Wrong matrix height");
        Matrix4d result = new Matrix4d();
        for (int r = 0; r < rows.length; r++) {
            if (rows[r].length != rows.length) throw new IllegalArgumentException("Wrong matrix width");
            for (int c = 0; c < rows.length; c++) {
                if (!Double.isFinite(rows[r][c])) throw new IllegalArgumentException("Nonfinite matrix");
                result.set(c,r,rows[r][c]);
            }
        }
        return result.determineProperties();
    }
    private static double[][] rows(Matrix4d matrix) {
        double[][] rows = new double[4][4];
        for (int r = 0; r < 4; r++) for (int c = 0; c < 4; c++) rows[r][c] = matrix.get(c,r);
        return rows;
    }
    private static double[] values(JsonArray array) {
        double[] values = new double[array.size()];
        for (int i = 0; i < values.length; i++) values[i] = array.get(i).getAsDouble();
        return values;
    }
    private static Vector3d vector(JsonArray array) {
        return new Vector3d(array.get(0).getAsDouble(),array.get(1).getAsDouble(),array.get(2).getAsDouble());
    }
    private static Vector3d reflect(Vector3d value) { return value.set(value.x,-value.y,value.z); }
    private static double[] array(Vector3d v) { return new double[]{v.x,v.y,v.z}; }
}
