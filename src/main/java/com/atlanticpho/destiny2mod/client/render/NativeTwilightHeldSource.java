package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSuperGameplay;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import java.io.IOException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

/** The axe hand prop and the airborne entity share the same source model.
 * The MC salvo clock belongs to one paid action. */
final class NativeTwilightHeldSource {
    static final long INVENTORY=4260353955L;
    record Surface(String material,float strength) {}
    static final class Layer {
        final Surface source;
        final NativeSolarWorkClock.State clock;
        boolean hidden;
        Layer(Surface source,NativeSolarWorkClock.State clock){this.source=source;this.clock=clock;}
        void sample(Map<String,float[]> values){
            float age=1-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)/clock.selectedDuration;
            NativeSolarMcFrameBindings.scalar(values,"44:0:float",Math.clamp(age,0,1));
            NativeSolarMcFrameBindings.scalar(values,"44:1:float",source.strength());
        }
    }
    record Model(String tag,Map<String,float[]> inputs,int interval,int count,Relic relic) {}
    record Relic(String tag,java.util.Set<String> materials,Map<String,float[]> inputs,
                 org.joml.Matrix4fc planted) {}

    static Model prepare(NativeArcGrenadePhases.Definition source,com.google.gson.JsonObject pickup) throws IOException {
        var profile=NativeSuperGameplay.profile(INVENTORY);
        if(profile==null||profile.salvoDelayTicks()<=0||profile.salvos()<1||source.rigidModel()==null)
            throw new IOException("Incomplete Twilight Arsenal model or salvo clock");
        Map<String,float[]> inputs=new HashMap<>();
        var hex=HexFormat.of().withUpperCase();
        for(var row:source.channels().rows()){
            var v=row.value();
            inputs.put(hex.toHexDigits(row.name()),new float[]{
                    Float.intBitsToFloat(v.xBits()),Float.intBitsToFloat(v.yBits()),
                    Float.intBitsToFloat(v.zBits()),Float.intBitsToFloat(v.wBits())});
        }
        if(pickup==null)throw new IOException("Missing Twilight pickup definition");
        Map<String,float[]> ports=new HashMap<>();
        var gson=new com.google.gson.Gson();
        for(var entry:pickup.getAsJsonObject("inputs").entrySet()){
            float[] v=gson.fromJson(entry.getValue(),float[].class);
            if(v.length!=4)throw new IOException("Invalid pickup input "+entry.getKey());
            ports.put(entry.getKey(),v);
        }
        for(var entry:pickup.getAsJsonObject("expressions").entrySet()){
            var program=entry.getValue().getAsJsonObject();
            var constants=new java.util.ArrayList<NativeSolarNamedGraph.Vec4>();
            for(var vector:program.getAsJsonArray("constants"))
                constants.add(NativeSolarGraphExpressions.raw(gson.fromJson(vector,float[].class)));
            var args=program.getAsJsonArray("inputs");
            var code=java.util.HexFormat.of().parseHex(program.get("bytecode").getAsString());
            ports.put(entry.getKey(),NativeSolarGraphExpressions.evaluate(code,constants,
                    i->ports.get(args.get(i).getAsString())));
        }
        var materials=new java.util.HashSet<String>();
        for(var item:pickup.getAsJsonArray("materials"))materials.add(item.getAsString());
        // MC ground pose. Tilt the head toward the luminous cutting edge.
        // 80C35A08 part 12 has its lowest rim at source (X=.16041,Z=1.21072)
        // at this pitch. The held bridge maps (x,y,z) to (y,-z,-x).
        var planted=new org.joml.Matrix4f().translation(0,-.105f,0)
                .rotateX((float)Math.toRadians(-18))
                .translate(0,NativeSkillMetric.blocks(1.2107179f),NativeSkillMetric.blocks(.16040768f));
        var relic=new Relic(pickup.get("model").getAsString(),java.util.Set.copyOf(materials),Map.copyOf(ports),planted);
        return new Model(source.rigidModel(),Map.copyOf(inputs),profile.salvoDelayTicks(),profile.salvos(),relic);
    }

    static boolean held(AbstractClientPlayer owner,long inventory){
        if(inventory!=INVENTORY)return !NativeSkillReleaseClient.released(owner,inventory);
        long release=NativeSkillReleaseClient.releaseServerTick(owner,inventory);
        if(release<0)return true;
        var model=NativeArcGrenadePhases.twilightModel();
        long elapsed=owner.level().getGameTime()-release;
        // The release packet starts the salvo. On a launch tick the flying
        // entity owns the axe. Re-equip for each remaining throw only.
        return elapsed<0||elapsed<(long)(model.count()-1)*model.interval()&&elapsed%model.interval()!=0;
    }

    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,
                       NativeSolarMcMeshRenderer meshes,NativeSolarMcSharedBindings.Frame shared,
                       NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
                       boolean transparent)throws IOException {
        var model=NativeArcGrenadePhases.twilightModel();
        var owner=Minecraft.getInstance().level.getEntity(held.ownerId());
        boolean grounded="twilight_pickup".equals(held.bodyClip());
        if(!grounded&&!(owner instanceof AbstractClientPlayer))return;
        // 80C35A06 clips the pickup body during equip. The hand instead
        // needs the intact axe with its 80C35987 base and 80C35080 pass.
        String tag=grounded?model.relic().tag():model.tag();
        var inputs=new HashMap<>(grounded?model.relic().inputs():model.inputs());
        if(grounded)NativeSolarMcFrameBindings.scalar(inputs,"6A1C27EE",0);
        else NativeSolarMcFrameBindings.scalar(inputs,"E729F6E8",NativeFistsFactionRelationship.sample(owner,Minecraft.getInstance().player).value());
        var pose=NativeSolarWork33.Pose.IDENTITY;
        var transform=NativeThrowingHammerHeldSource.sourceModelToSourceWorld(held,space);
        int submitted=meshes.heldSource(tag,pose,inputs,Map.of(),shared,targets,scene,transparent,transform,held.view()==NativeSkillMeshAssets.View.FP);
        if(transparent&&(grounded||"twilight_relic".equals(held.bodyClip()))){
            for(var layer:VoidAspectView.relicLayers(held.cast())){
                if(layer.hidden)continue;
                layer.sample(inputs);
                submitted+=meshes.heldSurface(tag,pose,inputs,layer.source.material(),shared,targets,scene,transform);
            }
        }

    }

    static NativeSolarMcFrameTargets.Target distortion(NativeSolarMcSpace space,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target accumulated)throws IOException {
        if(!VoidAspectView.relicFrame())return accumulated;
        var instances=new java.util.ArrayList<NativeSkillHeldSourceCapture.Held>();
        VoidAspectView.appendRelics(instances);
        var model=NativeArcGrenadePhases.twilightModel();
        var pose=NativeSolarWork33.Pose.IDENTITY;
        for(var held:instances){
            boolean ground="twilight_pickup".equals(held.bodyClip());
            accumulated=meshes.rigidSourceDistortion(ground?model.relic().tag():model.tag(),pose,
                    ground?model.relic().inputs():model.inputs(),shared,targets,accumulated,
                    NativeThrowingHammerHeldSource.sourceModelToSourceWorld(held,space));
        }
        return accumulated;
    }
    private NativeTwilightHeldSource(){}
}
