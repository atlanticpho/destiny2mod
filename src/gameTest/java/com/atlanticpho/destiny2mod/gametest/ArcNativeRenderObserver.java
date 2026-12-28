package com.atlanticpho.destiny2mod.gametest;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.lang.reflect.Method;
import java.util.*;

/** Reads completed production draw receipts. No scene, transform or GL call is injected. */
public final class ArcNativeRenderObserver {
    private static final Gson JSON=new Gson();
    private static final Map<String,Method> METHODS=new HashMap<>();
    private static Object call(Object value,String name)throws ReflectiveOperationException {
        Class<?> type=value instanceof Class<?> c?c:value.getClass();String key=type.getName()+"#"+name;
        Method method=METHODS.get(key);if(method==null){method=type.getDeclaredMethod(name);method.setAccessible(true);METHODS.put(key,method);}
        return method.invoke(value instanceof Class<?>?null:value);
    }
    public static void actualMinorDraw(Object draw){
        if(!ArcMinorPhotonBatch.observing())return;
        try{
            var geom=call(draw,"geometry");if((int)call(geom,"count")<=0||(int)call(geom,"instances")<=0)return;
            var inputs=call(draw,"vertex");var resources=(Map<?,?>)call(inputs,"resources");
            var identity=resources.get("mc:particle_cast");
            if(identity instanceof com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeOwner.Identity cast)
                ArcMinorPhotonBatch.drawn(cast.owner(),cast.cast(),String.valueOf(call(draw,"material")),geom);
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Arc draw witness",ex);}
    }
    private static Object field(Object receiver,String name)throws ReflectiveOperationException {
        var f=receiver.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(receiver);
    }
    private record CombinationWork(int owner,long cast,int handle){
        void sample(String stage,Map<String,?> values){ArcMinorPhotonBatch.combinationAuxiliary(owner,cast,stage,values);}
    }
    private static CombinationWork combinationWork(int handle,boolean light)throws ReflectiveOperationException{
        var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases");
        var contacts=type.getDeclaredField("contacts");contacts.setAccessible(true);
        for(Object contact:(List<?>)contacts.get(null)){
            Object particles=field(contact,"particles");
            if(particles==null||(int)field(particles,"sequence")!=0x80C355F0)continue;
            Object auxiliary=field(particles,"auxiliary");
            var work=((Map<?,?>)field(auxiliary,light?"lights":"screens")).get(light?12:14);
            if(work==null||!(boolean)field(work,"allocated")||(int)field(work,"handle")!=handle)continue;
            int source=(int)call(field(work,"source"),light?"lightTag":"sourceScreen");
            if(source!=(light?0x80C3015A:0x80C37AA5))continue;
            var owner=(net.minecraft.world.entity.Entity)field(contact,"owner");
            return new CombinationWork(owner.getId(),(long)field(contact,"paid"),handle);
        }
        return null;
    }
    public static void completedCombinationLights(Object grid){
        if(!ArcMinorPhotonBatch.observingCombination())return;
        try{
            for(Object light:(List<?>)call(call(grid,"lights"),"lights")){
                if((int)call(light,"sourceTag")!=0x80C3015A)continue;
                var work=combinationWork((int)call(light,"instance"),true);if(work==null)continue;
                Object sourceView=call(light,"sourceView");
                work.sample("W12_raster",Map.of("handle",work.handle(),"raster",call(light,"rasterMaterial"),
                        "compute",call(light,"computeMaterial"),"intensity",call(sourceView,"intensity"),"age",call(sourceView,"age")));
                ArcMinorPhotonBatch.exactDraw(work.cast(),work.owner(),"light/80C355F0/12/80C3015A/"+call(light,"rasterMaterial"));
            }
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Combination Blow light submission",ex);}
    }
    private static CombinationWork collectingScreen;
    private static boolean awaitingScreenDistance;
    public static void collectingCombinationScreen(Object input){
        collectingScreen=null;
        if(!ArcMinorPhotonBatch.observingCombination())return;
        try{
            Object source=call(input,"source");
            if((int)call(source,"sourceScreen")!=0x80C37AA5)return;
            collectingScreen=combinationWork((int)call(input,"handle"),false);awaitingScreenDistance=true;
            if(collectingScreen!=null)collectingScreen.sample("W14_input",Map.of("handle",collectingScreen.handle(),
                    "route",call(source,"originalRoute"),"selected_actor",call(input,"selectedActor")));
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Combination Blow screen input",ex);}
    }
    public static void combinationScreenDistance(float value){
        if(collectingScreen!=null&&awaitingScreenDistance){
            collectingScreen.sample("W14_distance",Map.of("source_units",value));awaitingScreenDistance=false;
        }
    }
    public static void combinationScreenWeight(float[] row,float cylinder,float weight){
        if(collectingScreen!=null)collectingScreen.sample(weight>0.0001f?"W14_weight_admitted":"W14_weight_rejected",
                Map.of("distance_factor",row[0],"facing_factor",row[1],"age_factor",row[2],"cylinder",cylinder,"weight",weight));
    }
    public static void completedCombinationRadial(Object frame){
        if(!ArcMinorPhotonBatch.observingCombination())return;
        try{
            Object effect=call(frame,"radial");if(effect==null||(int)call(effect,"sourceTag")!=0x80C37AA5)return;
            var work=combinationWork((int)call(effect,"instance"),false);if(work==null)return;
            work.sample("W14_radial_composite",Map.of("handle",work.handle(),"weight",call(effect,"weight"),
                    "age",call(effect,"age"),"radial_strength",call(effect,"radialStrength"),"colour_strength",call(effect,"colourStrength"),
                    "material","80C0D497"));
            ArcMinorPhotonBatch.exactDraw(work.cast(),work.owner(),"radial/80C355F0/14/80C37AA5/80C0D497");
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Combination Blow radial composition",ex);}
    }
    public static void returnedScreen(Object effect,String material){
        if(!ArcMinorPhotonBatch.requiresDrawKind("screen"))return;
        try{
            var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases");
            var contacts=type.getDeclaredField("contacts");contacts.setAccessible(true);
            int handle=(int)call(effect,"instance"),tag=(int)call(effect,"sourceTag");
            for(Object contact:(List<?>)contacts.get(null)){
                Object particles=field(contact,"particles");
                if(particles==null)continue;
                Object aux=field(particles,"auxiliary");if(aux==null)continue;
                int seq=(int)field(particles,"sequence");
                for(var entry:((Map<?,?>)field(aux,"screens")).entrySet()){
                    var screen=entry.getValue();if(!(boolean)field(screen,"allocated")||(int)field(screen,"handle")!=handle)continue;
                    if((int)call(field(screen,"source"),"sourceScreen")!=tag)continue;
                    var owner=(net.minecraft.world.entity.Entity)field(contact,"owner");
                    long cast=(long)field(contact,"paid");
                    var channels=call(effect,"channels");var query=channels.getClass().getDeclaredMethod("originalOp92",int.class);
                    query.setAccessible(true);var original=query.invoke(channels,0x5C6FEDF6);
                    ArcMinorPhotonBatch.observedSlamScreen(owner.getId(),cast,(float)call(effect,"weight"),Float.intBitsToFloat((int)call(original,"xBits")));
                    ArcMinorPhotonBatch.exactDraw(cast,owner.getId(),
                            String.format(Locale.ROOT,"screen/%08X/%d/%08X/%s",seq,entry.getKey(),tag,material));
                }
            }
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Returned Arc screen draw",ex);}
    }
    private static net.minecraft.world.phys.Vec3 endpoint(Object space,List<?> rows)throws ReflectiveOperationException {
        float[] p=(float[])call(rows.getFirst(),"positionScale");
        var toWorld=space.getClass().getDeclaredMethod("positionToMc",net.minecraft.world.phys.Vec3.class);toWorld.setAccessible(true);
        return (net.minecraft.world.phys.Vec3)toWorld.invoke(space,new net.minecraft.world.phys.Vec3(p[0],p[1],p[2]));
    }
    public static void drawnMinorSurface(net.minecraft.world.entity.LivingEntity target,String material,int vertices){
        if(vertices<=0||!(ArcMinorPhotonBatch.observingChain()||ArcMinorPhotonBatch.requiresDrawKind("body")))return;
        try{
            var stack=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeFistsBodyMaterialStack");
            for(var body:(List<?>)call(stack,"actualTargets")){
                if(call(body,"actualTarget")!=target)continue;
                var layers=stack.getDeclaredMethod("overlaysForActualTarget",body.getClass());layers.setAccessible(true);
                for(var overlay:(List<?>)layers.invoke(null,body)){
                    if((int)call(overlay,"sourceStage")!=7||!material.equals(call(overlay,"material")))continue;
                    int sequence=(int)call(overlay,"sequence"),work=(int)call(overlay,"work");
                    ArcMinorPhotonBatch.exactDraw((long)call(overlay,"paidCast"),target.getId(),
                            String.format(Locale.ROOT,"body/%08X/%d/%08X",sequence,work,(int)call(overlay,"sourceResource")));
                    if(sequence==0x80C311F6&&work==15)
                        ArcMinorPhotonBatch.primarySurface((long)call(overlay,"paidCast"),target.getUUID(),material,vertices);
                }
            }
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Chain first recipient surface witness",e);}
    }
    public static void preparedMinorGeometry(Object work,List<?> rasters){
        if(!ArcMinorPhotonBatch.observing()||rasters.isEmpty())return;
        try{
            Object cast=call(call(work,"view"),"cast");
            if(!cast.getClass().getSimpleName().equals("NativeArcGrenadeParticles"))return;
            var f=cast.getClass().getDeclaredField("sequence");f.setAccessible(true);
            int seq=f.getInt(cast);var source=call(call(call(work,"frame"),"collected"),"source");
            String particle=String.valueOf(call(source,"tag"));
            ArcMinorPhotonBatch.BeamPositions beam=null;
            if(seq==0x80C33B62&&ArcMinorPhotonBatch.observingChain()){
                Object live=field(cast,"chainBeam"),space=field(cast,"space");
                var locations=call(call(call(work,"frame"),"collected"),"locations");
                List<?> inputs=(List<?>)call(locations,"inputLocations");
                // All three original Works select slots 0/1/2 = projectile/marker/actor.
                if(inputs.size()>=2&&inputs.get(0) instanceof List<?> projectile&&!projectile.isEmpty()
                        &&inputs.get(1) instanceof List<?> marker&&!marker.isEmpty())
                    beam=new ArcMinorPhotonBatch.BeamPositions((int)field(live,"branch"),endpoint(space,projectile),endpoint(space,marker));
            }
            int workIndex=-1;
            if(ArcMinorPhotonBatch.requiresDrawKind("particle")){
                var effect=call(call(call(work,"frame"),"collected"),"effect");
                for(Object entry:((Map<?,?>)field(field(cast,"batch"),"entries")).values())if(field(entry,"effect")==effect){
                    workIndex=(int)call(field(entry,"request"),"workIndex");break;
                }
            }
            for(Object row:rasters)ArcMinorPhotonBatch.geometry(call(row,"geometry"),seq,workIndex,particle,beam);
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Arc draw source",ex);}
    }
    public static List<JsonObject> capture()throws ReflectiveOperationException {
        var rows=new ArrayList<JsonObject>();
        for(var draw:(List<?>)call(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSkillHeldSourceCapture"),"diagnosticDraws")){
            var held=call(draw,"held");if(((Number)call(held,"inventoryHash")).longValue()!=3769507635L)continue;
            var row=new JsonObject();row.addProperty("kind","held");
            for(String key:List.of("ownerId","inventoryHash","cast","actionKind","sourceTime","bodyClip","frame","view"))row.add(key,JSON.toJsonTree(call(held,key)));
            for(String key:List.of("model","submittedPasses","transparent"))row.add(key,JSON.toJsonTree(call(draw,key)));
            rows.add(row);
        }
        for(var receipt:(List<?>)call(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer"),"particleReceipts")){
            var row=JSON.toJsonTree(receipt).getAsJsonObject();row.addProperty("kind","particle");rows.add(row);
        }
        var frame=call(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt"),"latest");
        if(frame!=null){var row=JSON.toJsonTree(frame).getAsJsonObject();row.addProperty("kind","frame");rows.add(row);}
        return rows;
    }
    public static boolean arrivalRenderRetired(Set<Long> casts)throws ReflectiveOperationException {
        if(!((List<?>)call(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeHeldSource"),"current")).isEmpty())return false;
        for(var receipt:(List<?>)call(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer"),"particleReceipts")){
            var id=call(receipt,"cast");if(casts.contains(((Number)call(id,"cast")).longValue()))return false;
        }
        return true;
    }
    private ArcNativeRenderObserver(){}
}
