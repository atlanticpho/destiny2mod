package com.atlanticpho.destiny2mod.ability;

import com.google.gson.*;
import java.nio.*;
import java.util.*;

/** Own related-heavy C3B4AC W1, not spin's3F34 damage leaf or spin's collider. */
public final class NativeBurningMaulHeavyRegionSource {
    public static final String SHA256="c597ca6ffa19cc482cebd88fe06fb7f402633385ceb11429462b0846d376cc65";
    public static final int SEQUENCE=0x80C3B4AC,WORK=1,WORK_OFFSET=5232,SHAPE_OFFSET=6552,OWN_DAMAGE=0x80C2F314,EVENT5_RESOURCE=0x80C2F300;
    public static final float RADIUS=6f,LENGTH=9f,SPLIT=.1f,OFFSET_X=.8f,OFFSET_Y=0f,OFFSET_Z=.1f;
    public static com.atlanticpho.destiny2mod.client.render.NativeBurningMaulHeavyCombatTimeline.Plan timeline(){
        return GuardianSkillDefinitions.additionalComponents().maul().get(NativeBurningMaulAttackSource.INVENTORY_HASH).heavyRegion();
    }
    public static float scalar(int key){
        if(key==0xCCD7BF3C)return NativeBurningMaulWaveSource.constructorDefaultCCD();
        throw new RequiredUnavailable("Unprovided original heavy scalar "+Integer.toUnsignedString(key,16));
    }
    public static float weight(double radialDistanceSource){
        if(!Double.isFinite(radialDistanceSource)||radialDistanceSource<0)throw new IllegalArgumentException("Actual source radial distance required");
        return NativeBurningMaulHeavyRegionCurves.sample(SEQUENCE,WORK,(float)(radialDistanceSource/RADIUS),0).x();
    }
    public static final class RequiredUnavailable extends IllegalStateException {
        public RequiredUnavailable(String message){super("REQUIRED_INPUT_UNAVAILABLE: "+message);}
    }
    static com.atlanticpho.destiny2mod.client.render.NativeBurningMaulHeavyCombatTimeline.Plan loadDefinitions(com.google.gson.JsonObject root){
        try{
            return new com.atlanticpho.destiny2mod.client.render.NativeBurningMaulHeavyCombatTimeline.Plan(root.getAsJsonObject("C2F32F_sequence"));
        }catch(Exception e){throw new IllegalStateException("Cannot bind original Maul heavy region",e);}
    }
    private NativeBurningMaulHeavyRegionSource(){}
}
