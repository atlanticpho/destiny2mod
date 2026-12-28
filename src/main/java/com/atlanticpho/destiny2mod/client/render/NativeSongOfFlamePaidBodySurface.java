package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;

/** MC paid-owner lifetime for Song's own indefinite34B19/Work0 material.
 * This does not extend or recreate the original0.8s30359 actor. The original
 * recovered actor-property getters consume an explicit live MC owner bridge;
 * the native owner factory itself is not recreated here.
 */
final class NativeSongOfFlamePaidBodySurface {
    private static final List<String> PARENT_KEYS=List.of("6A1BA590","A7A7FE43","B2EBA402");
    private static float strength;
    record Frame(String material,Map<String,float[]> inputs,Map<String,Boolean> queryFound,
                 NativeSolarObjectChannels.Snapshot objectChannels) {}

    static void install(JsonObject original)throws IOException {
        strength=new NativeHudCurve(original.getAsJsonObject("strength").getAsJsonObject("expression")).evaluate(0)[0];
    }

    /** Historical query-miss control for offline source comparisons. Runtime
     * draws use the same-frame owner snapshot below, never this control. */
    static Frame current(boolean actualDamageOwnerIsLocalPlayer) {
        return current(actualDamageOwnerIsLocalPlayer,List.of());
    }
    private static Frame current(boolean actualDamageOwnerIsLocalPlayer,List<NativeSolarObjectChannels.Row> ownerRows) {
        int bits=Float.floatToRawIntBits(actualDamageOwnerIsLocalPlayer?1f:0f);
        var rows=new java.util.ArrayList<>(ownerRows);
        rows.add(new NativeSolarObjectChannels.Row(0xDC44E70B,NativeSolarNamedGraph.Vec4.broadcastBits(bits)));
        var channels=NativeSolarObjectChannels.writeOriginal(rows);
        var inputs=new LinkedHashMap<String,float[]>();var found=new LinkedHashMap<String,Boolean>();
        for(String key:PARENT_KEYS){
            int hash=Integer.parseUnsignedInt(key,16);found.put(key,channels.query(hash).isPresent());
            inputs.put(key,vector(channels.originalOp92(hash)));
        }
        found.put("DC44E70B",channels.query(0xDC44E70B).isPresent());
        inputs.put("DC44E70B",vector(channels.originalOp92(0xDC44E70B)));
        //An original flags8 indefinite Work has no finite duration progress.
        //Frame extern1 remains the live host clock; no material clock loops.
        NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",0);
        NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",strength);
        return new Frame("80A5A64E",Map.copyOf(inputs),Map.copyOf(found),channels);
    }
    /** Unit decompression/UV rows for the explicit MC geometry bridge. Actual
     * ModelPart draws replace the affine rows with their rest-to-world pose;
     * custom emissions without a bind scope use the legacy posed surface.
     * A64E PS reads row5.w as its position-driven texture coordinate scale.
     * This unit MC policy does not recover a native Guardian model bound.
     */
    static float[] mcObjectRows(){
        float[] rows=new float[28];
        rows[0]=rows[5]=rows[10]=rows[15]=rows[16]=rows[17]=rows[18]=1;
        rows[23]=rows[24]=rows[25]=1;
        return rows;
    }
    /** Capture the root once beside the actual TP/FP surface draw. Both the
     * vertex conversion and original object rows consume this same immutable
     * value, so caller timing cannot move the geometry away from its camera. */
    static McSurfaceFrame mcSurfaceFrame(LivingEntity actualOwner,NativeSolarMcSpace space,float partialTick){
        return new McSurfaceFrame(space,actualOwner,partialTick,GuardianPoseSockets.frame());
    }
    /** One live owner snapshot for every actual part draw. A64E passes input
     * POSITION to TEXCOORD5 unchanged, so ModelPart geometry uses its common
     * initial-model frame through NativeSolarMcBindSurface. This owner-local
     * posed conversion remains only for emissions without an actual bind
     * scope; no native Guardian mesh or palette is inferred from that case. */
    static final class McSurfaceFrame {
        private final NativeSolarMcSpace space;
        private final Vec3 actualRootWorld,actualRootSource;
        private final long actualPoseFrame;
        private final UUID actualOwner;
        private final Vec3 actualLinearVelocitySource;
        private final boolean actualCrouching;
        private final Frame materialFrame;
        private McSurfaceFrame(NativeSolarMcSpace space,LivingEntity owner,float partialTick,long frame){
            Vec3 rootWorld=owner.getPosition(partialTick);
            this.space=space;actualRootWorld=rootWorld;actualRootSource=space.positionFromMc(rootWorld);
            actualPoseFrame=frame;actualOwner=owner.getUUID();
            // The native physics getter26EE10 returns a world vector with W0.
            // MC's collision-resolved tick displacement supplies its rate;
            // getDeltaMovement may retain gravity after a ground collision.
            // This per-simulation-second conversion is an explicit MC bridge.
            Vec3 old=new Vec3(owner.xo,owner.yo,owner.zo);
            actualLinearVelocitySource=space.vectorFromMc(owner.position().subtract(old)
                    .scale(net.minecraft.SharedConstants.TICKS_PER_SECOND));
            actualCrouching=owner.isCrouching();
            var viewer=Minecraft.getInstance().player;
            materialFrame=current(viewer!=null&&actualOwner.equals(viewer.getUUID()),List.of(
                    vectorRow(0x6A1BA590,actualLinearVelocitySource,0f),
                    vectorRow(0xA7A7FE43,actualRootSource,1f),
                    new NativeSolarObjectChannels.Row(0xB2EBA402,NativeSolarNamedGraph.Vec4.broadcastBits(
                            Float.floatToRawIntBits(actualCrouching?1f:0f)))));
        }
        private boolean atCastOrigin(){return actualRootSource.x==0&&actualRootSource.y==0&&actualRootSource.z==0;}
        Vec3 vertexFromWorld(Vec3 capturedWorld){var position=space.positionFromMc(capturedWorld);return atCastOrigin()?position:position.subtract(actualRootSource);}
        float[] objectRows(){var rows=mcObjectRows();if(!atCastOrigin()){rows[12]=(float)actualRootSource.x;rows[13]=(float)actualRootSource.y;rows[14]=(float)actualRootSource.z;}return rows;}
        long actualPoseFrame(){return actualPoseFrame;}
        UUID actualOwner(){return actualOwner;}
        Vec3 actualRootWorld(){return actualRootWorld;}
        Vec3 actualRootSource(){return actualRootSource;}
        Frame materialFrame(){return materialFrame;}
    }
    private static NativeSolarObjectChannels.Row vectorRow(int key,Vec3 xyz,float w){
        return new NativeSolarObjectChannels.Row(key,new NativeSolarNamedGraph.Vec4(
                Float.floatToRawIntBits((float)xyz.x),Float.floatToRawIntBits((float)xyz.y),
                Float.floatToRawIntBits((float)xyz.z),Float.floatToRawIntBits(w)));
    }
    private static float[] vector(NativeSolarNamedGraph.Vec4 v){return new float[]{Float.intBitsToFloat(v.xBits()),Float.intBitsToFloat(v.yBits()),Float.intBitsToFloat(v.zBits()),Float.intBitsToFloat(v.wBits())};}
    private NativeSongOfFlamePaidBodySurface(){}
}
