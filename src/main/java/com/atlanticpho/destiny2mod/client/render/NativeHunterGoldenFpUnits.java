package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Explicit MC weapon/viewmodel target convention for Golden FP only.
 * This is not a recovered D2 camera, FOV or native metre contract.
 * Source resources, source rotations and source clocks remain unchanged.
 */
public final class NativeHunterGoldenFpUnits {
    public static final String POLICY="MC_GOLDEN_FP_VIEWMODEL_38PX_PER_SOURCE_UNIT";
    public static final float SOURCE_PIXELS_PER_SOURCE_UNIT=16f;
    public static final float TARGET_PIXELS_PER_SOURCE_UNIT=38f;
    public static final float SOURCE_TO_TARGET=TARGET_PIXELS_PER_SOURCE_UNIT/SOURCE_PIXELS_PER_SOURCE_UNIT;

    /** Input is the original unscaled Clip sample; X/Z skin dimensions are not pose lengths. */
    public static NativeGuardianFPAssets.Pose targetPose(NativeGuardianFPAssets.Pose source){
        return new NativeGuardianFPAssets.Pose(new Vector3f(source.shoulder()).mul(SOURCE_TO_TARGET),
            new Quaternionf(source.upper()),new Quaternionf(source.elbow()),
            source.upperLength()*SOURCE_TO_TARGET,source.lowerLength()*SOURCE_TO_TARGET,new Quaternionf(source.wrist()));
    }
    /** Original curve positions already are source16 MC-block offsets from the wrist. */
    static Vector3f targetSocketOffset(Vector3f sourceBlocks){return new Vector3f(sourceBlocks).mul(SOURCE_TO_TARGET);}

    static float[] sourceModelToSourceWorld(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space){
        return gunAffine(NativeHammerOfSolHeldSource.sourceModelToSourceWorld(held,space),held.view()==NativeSkillMeshAssets.View.FP);
    }
    /** The base bridge displays source geometry at 1/U MC block per source unit.
     * Replace only its linear unit conversion by 38/16; translation already
     * contains the target wrist/socket. One attachment*palette multiplication
     * scales original mesh positions AND internal palette translations once.
     * No source decode, palette SRT, root translation or TP matrix is rescaled.
     */
    static float[] gunAffine(float[] sourceWorld,boolean firstPerson){
        float[] target=sourceWorld;
        if(firstPerson){float scale=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK*SOURCE_TO_TARGET;
            for(int column=0;column<3;column++)for(int row=0;row<3;row++)target[column*4+row]*=scale;}
        return target;
    }
    private NativeHunterGoldenFpUnits(){}
}
