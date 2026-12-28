package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

/** Original190F7B0 and1910190/1910420; source conversion, unregistered. */
final class NativeSolarLightView {
    /** The actual selected view, including its658 override's120 flags. */
    record Viewer(int sourceActor350, int effectiveFlags120, float[] cameraPoint141B750) {
        Viewer { cameraPoint141B750 = vector(cameraPoint141B750); }
        @Override public float[] cameraPoint141B750() { return cameraPoint141B750.clone(); }
    }
    /** Original10EC450 writes two independent flag bytes. */
    record RoutedPose(int flags0, int flags1, NativeSolarWork33.Pose pose) {
        RoutedPose {
            if (((flags0 | flags1) & ~255) != 0) throw new IllegalArgumentException("Original route bytes required");
            if ((flags0 & 1) != 0) Objects.requireNonNull(pose);
        }
    }
    @FunctionalInterface interface Routes {
        /** E272E0 through10EC450, count1, mode0 for third person or1 for first. */
        RoutedPose resolve(int originalRoute, int originalViewMode);
    }
    /** Flags1 suppresses the light; flags4 selects the original first-person category. */
    record Instance(int flags, NativeSolarWork33.Pose pose, float age, float intensity) {}

    private NativeSolarLightView() {}

    static Instance sample(NativeSolarWork33 work, NativeSolarActorState.Registry actors,
                           int selectedActor10ED5F0, Viewer view, Routes routes,
                           NativeSolarFloatMath math) {
        Objects.requireNonNull(work); Objects.requireNonNull(actors);
        Objects.requireNonNull(view); Objects.requireNonNull(routes); Objects.requireNonNull(math);
        int flags=work.viewFlags();
        NativeSolarWork33.Pose pose = Objects.requireNonNull(work.currentPose());
        //190F8C2..914: all15 owned98/E0 fade times are zero, and all58/A0/E8
        //programs are constant float4(1). Both finite and indefinite clock paths
        //therefore publish exactly one; the source generator proves this profile.
        float intensity = 1.0f;
        boolean firstPerson = false;
        for (int actor = selectedActor10ED5F0; actor != -1; actor = actors.require(actor).parent3C()) {
            if (actor == view.sourceActor350()) { firstPerson = true; break; }
        }
        //190F995 selects context658 when present, before reading120.
        firstPerson &= (view.effectiveFlags120() & 0xFFFFFFFD) == 0;
        int allowed = firstPerson ? 1 : 2;
        if ((flags & allowed) == 0) return new Instance(1,pose,work.originalNormalizedAge(),intensity);

        RoutedPose route = routes.resolve(work.routeSelector(),firstPerson ? 1 : 0);
        pose=(route.flags0()&1)==0?new NativeSolarWork33.Pose(new float[4],new float[4]):work.place(route.pose(),true,math);
        int outputFlags = 0;
        if (firstPerson && (route.flags1() & 1) != 0) {
            if ((flags & 8) != 0) outputFlags |= 4;
            else if ((flags & 4) != 0) {
                float[] position = pose.positionScale(), camera = view.cameraPoint141B750();
                //190F9FF..FA4A: immutable XYZ mask and CRT39740's XYZ mask;
                //the W lane is retained from the original routed pose.
                for (int i=0;i<3;i++) position[i] += camera[i];
                pose = new NativeSolarWork33.Pose(pose.rotation(),position);
            }
        }
        return new Instance(outputFlags,pose,work.originalNormalizedAge(),intensity);
    }

    private static float[] vector(float[] source) {
        if (source.length != 4) throw new IllegalArgumentException("Original float4 required");
        return source.clone();
    }
}
