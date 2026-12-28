package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.google.gson.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.IntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** All nine original Work+118 programs and their actual positive-FOV reader.
 * Source hFOV is at16:9. MC keeps its incoming user/environment baseline
 * through the explicitly declared90-degree reference lens adapter. Native
 * ADS controller identity and native complete camera scheduling stay separate. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeFistsCameraFov {
    private record Key(int sequence,int work){}
    private record Program(byte[] code,List<NativeSolarNamedGraph.Vec4> constants,
                           List<Integer> boundIndices){}
    private static final Map<Key,Program> PROGRAMS=load();
    private static Map<Key,Program> load(){
        try(var input=NativeFistsCameraFov.class.getResourceAsStream("/data/destiny2mod/native_fists_action_camera_fov.json")){
            if(input==null)throw new IOException("All original Fists FOV programs required");
            var root=JsonParser.parseReader(new java.io.InputStreamReader(input,StandardCharsets.UTF_8)).getAsJsonObject();
            var result=new LinkedHashMap<Key,Program>();
            for(var raw:root.getAsJsonArray("rows")){
                var row=raw.getAsJsonObject();
                var constants=new ArrayList<NativeSolarNamedGraph.Vec4>();
                for(var value:row.getAsJsonArray("constants_bits")){
                    var v=value.getAsJsonArray();
                    constants.add(new NativeSolarNamedGraph.Vec4((int)v.get(0).getAsLong(),
                        (int)v.get(1).getAsLong(),(int)v.get(2).getAsLong(),(int)v.get(3).getAsLong()));
                }
                var bindings=new ArrayList<Integer>();
                for(var index:row.getAsJsonArray("source_binding_indices"))bindings.add(index.getAsInt());
                var key=new Key(Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),row.get("work").getAsInt());
                result.put(key,new Program(HexFormat.of().parseHex(row.get("program").getAsString()),
                constants,bindings));
            }
            return Map.copyOf(result);
        }catch(IOException e){throw new IllegalStateException(e);}
    }
    /** Resource-generation prewarm, no source actor/Work/clock/curve sample. */
    public static int preparePrograms(){return PROGRAMS.size();}
    /** Object9205 input0 is the selected-view clock. Later inputs reference
     * this Work's original bound indices on its actual sequence allocation. */
    static float originalProgram(int sequence,int work,float actualSelectionSeconds,
                                 IntFunction<float[]> actualBoundInputs){
        if(!Float.isFinite(actualSelectionSeconds)||actualSelectionSeconds<0)
            throw new IllegalArgumentException("Actual camera selection elapsed required");
        var p=Objects.requireNonNull(PROGRAMS.get(new Key(sequence,work)),"Foreign source FOV Work");
        var result=NativeSolarGraphExpressions.evaluate(p.code(),p.constants(),index->{
            if(index==0)return new float[]{actualSelectionSeconds,actualSelectionSeconds,
                                          actualSelectionSeconds,actualSelectionSeconds};
            int boundIndex=p.boundIndices().get(index-1);
            return Objects.requireNonNull(Objects.requireNonNull(actualBoundInputs,
                "Actual source FOV sequence bindings required").apply(boundIndex),"Actual source FOV bound input absent");
        });
        // BE4E80: any invalid lane clears the whole original result vector.
        for(float v:result)if(!Float.isFinite(v))return 0f;
        return result[0];
    }
    private static Object world;
    private static NativeFistsActionCamera.FovFrame last;
    private static float lastAds;
    private static double lastIncoming,lastOutput;
    private static float relicHorizontal;
    public static float relicHorizontal(){return relicHorizontal;}
    static void clear(){relicHorizontal=0;world=null;last=null;}
    public static Map<String,Object> snapshot(){
        if(last==null||world!=Minecraft.getInstance().level)return Map.of();
        var actual=last;var player=actual.owner();float ads=lastAds;double incoming=lastIncoming,output=lastOutput;
        var receipt=new LinkedHashMap<String,Object>();
        receipt.put("actual_frame",actual.actualFrame());
        receipt.put("actual_owner",player.getId());
        receipt.put("actual_paid_cast",actual.cast());
        receipt.put("source_sequence",String.format("%08X",actual.sequence()));
        receipt.put("source_work",actual.work());
        receipt.put("actual_selection_seconds",actual.selectedSeconds());
        receipt.put("source_horizontal_degrees",actual.horizontalDegrees());
        receipt.put("source_reference_vertical_degrees",originalVerticalDegrees(actual.horizontalDegrees()));
        receipt.put("actual_MC_ADS_progress",ads);
        receipt.put("actual_MC_incoming_vertical_degrees",incoming);
        receipt.put("actual_MC_output_vertical_degrees",output);
        receipt.put("native_ADS_controller_recovered",false);
        receipt.put("native_absolute_FOV",false);
        receipt.put("MC_lens_adapter",true);
        receipt.put("MC_user_environment_lens_adapter","native90h maps to actual incoming MC lens; tangent ratio, then original float lerp");
        receipt.put("visual_acceptance",false);
        return Map.copyOf(receipt);
    }
    /** Original29A7F0 reference16:9 hFOV->vFOV. MC then applies its real
     * viewport aspect in the normal projection; this does not use a fake
     * render-target width or a second source view sample. */
    public static double originalVerticalDegrees(float horizontalDegrees){
        float radians=horizontalDegrees*Float.intBitsToFloat(0x3C8EFA35);
        return Math.toDegrees(2*Math.atan(Math.tan(radians*.5)/Float.intBitsToFloat(0x3FE38E39)));
    }
    public static double resolveMcLens(double incomingVerticalDegrees,float sourceHorizontalDegrees,float actualMcAdsProgress){
        if(!(sourceHorizontalDegrees>0f))return incomingVerticalDegrees;
        float weight=1f-Math.clamp(actualMcAdsProgress,0f,1f);
        double sourceVertical=originalVerticalDegrees(sourceHorizontalDegrees),referenceVertical=originalVerticalDegrees(90f);
        double target=2*Math.atan(Math.tan(Math.toRadians(incomingVerticalDegrees)*.5)
            *Math.tan(Math.toRadians(sourceVertical)*.5)/Math.tan(Math.toRadians(referenceVertical)*.5));
        float before=(float)Math.toRadians(incomingVerticalDegrees),wanted=(float)target;
        float result=(wanted-before)*weight+before; // Current826740 subtract/multiply/add.
        return Math.toDegrees(result);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void fov(ViewportEvent.ComputeFov event){
        var mc=Minecraft.getInstance();
        var player=mc.player;
        if(player==null||mc.level==null||!event.usedConfiguredFov()
                ||event.getCamera().getEntity()!=player||mc.getCameraEntity()!=player
                ||mc.options.getCameraType()!=CameraType.THIRD_PERSON_BACK)return;
        var actual=NativeFistsActionCamera.cachedFov(player);
        relicHorizontal=actual==null?VoidAspectView.relicHorizontal(player,(float)event.getPartialTick()):0;
        if(relicHorizontal>0){
            event.setFOV(resolveMcLens(event.getFOV(),relicHorizontal,0));
            return;
        }
        if(actual==null){
            float surge=NativeArcGrenadePhases.surgeHorizontal(player);
            if(surge>0){
                event.setFOV(resolveMcLens(event.getFOV(),surge,0));

            }
            return;
        }
        float ads=IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress((float)event.getPartialTick());
        double incoming=event.getFOV(),output=resolveMcLens(incoming,actual.horizontalDegrees(),ads);
        event.setFOV(output);
        world=mc.level;last=actual;lastAds=ads;lastIncoming=incoming;lastOutput=output;
    }
    private NativeFistsCameraFov(){}
}
