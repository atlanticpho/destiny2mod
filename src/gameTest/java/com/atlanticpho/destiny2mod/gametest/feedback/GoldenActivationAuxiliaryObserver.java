package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Test-only reader of actual auxiliary inputs and the commands submitted
 * inside their real renderer calls. Never samples routes or advances sources. */
public final class GoldenActivationAuxiliaryObserver {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final String RENDER="com.atlanticpho.destiny2mod.client.render.";
    private static final Map<Long,String> CASES=Map.of(375052468L,"hunter_solar_375052468_ground",375052469L,"hunter_solar_375052469_ground");
    private static final Set<String> SCREEN_COLOUR=Set.of("80C0D44B","80C0D448","80C0D3F5");
    private static final Set<String> FLARE_COLOUR=Set.of("80A5A90E","80A5A90F");
    private record Origin(Object cast,int owner,long paid,int work,int handle,String category){}
    private record Call(long frame,long receipt,Map<String,Long> commands,List<Origin> origins,Object payload){}
    private static final class Run {
        final long inventory;final JsonArray rows=new JsonArray(),cleanup=new JsonArray(),lightViews=new JsonArray();
        final Set<String> lightViewKeys=new HashSet<>();boolean lightRequired;
        final Set<Long> accepted=new HashSet<>();final Set<Object> casts=Collections.newSetFromMap(new IdentityHashMap<>());
        final Map<Integer,Integer> samples=new HashMap<>();final Set<String> consumed=new HashSet<>(),drawn=new HashSet<>();final List<String> errors=new ArrayList<>();
        int quiet;boolean finished;
        Run(long value){inventory=value;}
    }
    private static final Map<Long,Run> RUNS=new LinkedHashMap<>();
    private static final Map<Object,Call> LIGHT_CALLS=new IdentityHashMap<>(),SCREEN_CALLS=new IdentityHashMap<>(),FLARE_CALLS=new IdentityHashMap<>();
    private static final List<JsonObject> PENDING=new ArrayList<>();
    private static Path output;private static String candidate;private static boolean enabled;private static long lastFrame=-1;
    public static void configure(JsonObject plan,Path directory,String sha){
        RUNS.clear();LIGHT_CALLS.clear();SCREEN_CALLS.clear();FLARE_CALLS.clear();PENDING.clear();lastFrame=-1;candidate=sha;output=directory.resolve("solar-six-fx/golden-startup-auxiliary.json");
        enabled=plan.has("solar_six_vfx")&&plan.get("solar_six_vfx").getAsBoolean();if(!enabled)return;
        var names=new HashSet<String>();for(var row:plan.getAsJsonObject("selected").entrySet())for(var value:row.getValue().getAsJsonArray())names.add(value.getAsString());
        for(var entry:CASES.entrySet())if(names.contains(entry.getValue()))RUNS.put(entry.getKey(),new Run(entry.getKey()));
    }
    public static void lightBegin(Object renderer,Object prepared){observe(()->{
        var origins=new ArrayList<Origin>();var actual=items(read(read(prepared,"lights"),"lights"));
        for(Object light:actual)for(Origin origin:origins("lights","light"))if(origin.handle()==number(light,"instance").intValue())origins.add(origin);
        LIGHT_CALLS.put(renderer,start(origins,actual));
    });}
    public static void lightEnd(Object renderer){observe(()->{
        var call=LIGHT_CALLS.remove(renderer);if(call==null)return;var delta=delta(call);var counts=new HashMap<String,Long>();
        for(Object light:items(call.payload()))counts.merge(String.valueOf(read(light,"rasterMaterial")),1L,Long::sum);
        for(Origin origin:call.origins()){
            Object light=items(call.payload()).stream().filter(p->number(p,"instance").intValue()==origin.handle()).findFirst().orElseThrow();
            String material=String.valueOf(read(light,"rasterMaterial"));long submitted=delta.getOrDefault("Raster/"+material,0L);
            // The real raster method unconditionally draws each prepared
            // light once. Require the complete call's exact material count.
            var row=base(origin,call);row.addProperty("material",material);row.addProperty("actual_prepared_handle",number(light,"instance").intValue());
            row.addProperty("same_material_prepared_instances",counts.getOrDefault(material,0L));row.addProperty("actual_call_raster_commands",submitted);
            row.addProperty("submitted",submitted==counts.getOrDefault(material,0L)&&submitted>0);stage(origin,row);
        }
    });}
    public static void screenBegin(Object renderer,Object effects){observe(()->{
        var origins=new ArrayList<Origin>();for(Object effect:items(read(effects,"effects")))for(Origin origin:origins("screens","screen"))if(origin.handle()==number(effect,"instance").intValue())origins.add(origin);
        SCREEN_CALLS.put(renderer,start(origins,effects));
    });}
    public static void screenEnd(Object renderer){observe(()->{
        var call=SCREEN_CALLS.remove(renderer);if(call==null)return;var delta=delta(call);Object colour=read(call.payload(),"colour"),radial=read(call.payload(),"radial");
        long colours=SCREEN_COLOUR.stream().mapToLong(m->delta.getOrDefault("Raster/"+m,0L)).sum();
        long radials=delta.getOrDefault("Raster/80C0D497",0L);
        for(Origin origin:call.origins()){
            Object effect=items(read(call.payload(),"effects")).stream().filter(p->number(p,"instance").intValue()==origin.handle()).findFirst().orElseThrow();
            boolean selectedColour=colour!=null&&number(colour,"instance").intValue()==origin.handle(),selectedRadial=radial!=null&&number(radial,"instance").intValue()==origin.handle();
            var row=base(origin,call);row.addProperty("source_screen",String.format("%08X",number(effect,"sourceTag").intValue()));row.addProperty("actual_weight",number(effect,"weight").floatValue());
            row.addProperty("selected_colour",selectedColour);row.addProperty("selected_radial",selectedRadial);row.addProperty("first_LUT",String.format("%08X",number(effect,"firstLut").intValue()));row.addProperty("second_LUT",String.format("%08X",number(effect,"secondLut").intValue()));
            row.addProperty("actual_call_colour_commands",colours);row.addProperty("actual_call_radial_commands",radials);row.addProperty("submitted",selectedColour&&colours>0||selectedRadial&&radials>0);stage(origin,row);
        }
    });}
    public static void flareBegin(Object renderer,List<?> records){observe(()->{
        var origins=new ArrayList<Origin>();Object session=staticField("NativeSolarMcRenderer","session");
        for(var entry:map(field(session,"goldenActivationFlares")).entrySet())if(entry.getValue()==renderer){
            Object owned=map(field(field(field(entry.getKey(),"phase"),"auxiliary"),"flares")).get(20),request=field(owned,"request");
            if(!Boolean.TRUE.equals(field(owned,"allocated"))||number(request,"workIndex").intValue()!=20||number(request,"sourceResource").intValue()!=0x80A5BF78||records.size()!=1||number(records.getFirst(),"originalType24PoolIndex").intValue()!=0)continue;
            Origin origin=origin(entry.getKey(),20,number(owned,"handle").intValue(),"flare");
            // One own startup Work39/resource is submitted by this exact
            // cast-local renderer. Pool indices belong to its record batch.
            if(origin!=null)origins.add(origin);
        }
        FLARE_CALLS.put(renderer,start(origins,records));
    });}
    public static void flareEnd(Object renderer){observe(()->{
        var call=FLARE_CALLS.remove(renderer);if(call==null)return;var delta=delta(call);long submitted=FLARE_COLOUR.stream().mapToLong(m->delta.getOrDefault("Raster/"+m,0L)).sum();
        for(Origin origin:call.origins()){Object record=items(call.payload()).getFirst(),sourceFrame=read(record,"frame");var row=base(origin,call);
            row.addProperty("original_pool_index",number(record,"originalType24PoolIndex").intValue());row.addProperty("source_resource","80A5BF78");row.addProperty("actual_original_visibility54",number(sourceFrame,"visibility54").intValue());row.addProperty("actual_opacity",number(sourceFrame,"opacity4C").floatValue());row.addProperty("actual_progress",number(sourceFrame,"progress48").floatValue());
            row.addProperty("actual_normal_element_raster_commands",submitted);row.addProperty("actual_query_raster_commands",delta.getOrDefault("Raster/80C0D541",0L));row.addProperty("query_counted_as_colour",false);row.addProperty("submitted",submitted>0);stage(origin,row);}
    });}
    private static Call start(List<Origin> origins,Object payload){return new Call(GuardianPoseSockets.frame(),pendingSerial(),commands(),List.copyOf(origins),payload);}
    private static List<Origin> origins(String field,String category){var result=new ArrayList<Origin>();for(Object cast:map(staticField("NativeHunterGoldenActivationPresentation","CASTS")).values()){
        Object auxiliary=field(field(cast,"phase"),"auxiliary");for(var entry:map(field(auxiliary,field)).entrySet()){
            if(!Boolean.TRUE.equals(field(entry.getValue(),"allocated")))continue;
            Origin origin=origin(cast,((Number)entry.getKey()).intValue(),number(entry.getValue(),"handle").intValue(),category);if(origin!=null)result.add(origin);
        }
    }return result;}
    private static Origin origin(Object cast,int work,int handle,String category){
        Object id=read(cast,"identity");int owner=number(id,"owner").intValue();long paid=number(id,"cast").longValue();var mc=Minecraft.getInstance();if(mc.player==null||owner!=mc.player.getId())return null;
        var roaming=NativeRoamingSuperClient.state(mc.player);Run run=roaming==null?null:RUNS.get(roaming.inventoryHash());
        if(run==null||run.finished||roaming.castId()!=paid)return null;run.casts.add(cast);
        if(GuardianActionClient.actionKind(mc.player)==144&&GuardianActionClient.actionInstance(mc.player)==paid)run.accepted.add(paid);
        return new Origin(cast,owner,paid,work,handle,category);
    }
    private static void lightView(Object cast,Origin id){
        Object phase=field(cast,"phase"),entry=map(field(field(phase,"auxiliary"),"lights")).get(8);if(entry==null)return;
        Object source=field(entry,"source");byte[] bytes=(byte[])read(source,"originalWork");int flags=Byte.toUnsignedInt(bytes[0x50]);
        int selected=number(phase,"actorId").intValue(),viewer=number(cast,"viewerActor").intValue();
        var actors=map(field(field(cast,"registry"),"actors"));boolean ownerView=false;
        for(int actor=selected,limit=actors.size()+1;actor!=-1&&limit-->0;){if(actor==viewer){ownerView=true;break;}Object state=actors.get(actor);if(state==null)throw new IllegalStateException("Actual light actor ancestry missing");actor=number(state,"parent3C").intValue();}
        var mc=Minecraft.getInstance();boolean cameraFirstPerson=mc.options.getCameraType().isFirstPerson();int effectiveFlags=cameraFirstPerson?0:1;
        boolean sourceFirstPerson=ownerView&&(effectiveFlags&0xFFFFFFFD)==0;int allowed=sourceFirstPerson?1:2;boolean permitted=(flags&allowed)!=0;
        boolean allocated=Boolean.TRUE.equals(field(entry,"allocated")),visible=Boolean.TRUE.equals(field(entry,"visible"));
        Object routes=field(phase,"routes");int[] cached=(int[])field(routes,"flags");int selector=java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN).getInt(0x28);
        boolean routeValid=cached!=null&&selector<cached.length&&(cached[selector]&1)!=0;
        for(Run run:RUNS.values())if(run.casts.contains(cast)&&!run.finished){
            run.lightRequired|=allocated&&visible&&permitted&&routeValid;
            String key=id.paid()+"/"+allocated+"/"+visible+"/"+sourceFirstPerson+"/"+permitted+"/"+routeValid;
            if(run.lightViews.size()>=32||!run.lightViewKeys.add(key))return;
            var row=new JsonObject();row.addProperty("frame",GuardianPoseSockets.frame());row.addProperty("paid_parent",id.paid());row.addProperty("source_sequence","80C38C62");row.addProperty("source_work",8);row.addProperty("source_flags50",flags);row.addProperty("actual_handle",number(entry,"handle").intValue());row.addProperty("actual_allocated",allocated);row.addProperty("actual_visible_allocation",visible);row.addProperty("actual_selected_actor",selected);row.addProperty("actual_viewer_actor",viewer);row.addProperty("actual_effective_view_flags120",effectiveFlags);row.addProperty("original_first_person_category",sourceFirstPerson);row.addProperty("original_required_mask",allowed);row.addProperty("original_view_permitted",permitted);row.addProperty("actual_route_cache_bit0",routeValid);row.addProperty("prepared_or_drawn_claimed",false);run.lightViews.add(row);return;
        }
    }
    private static JsonObject base(Origin origin,Call call){var row=new JsonObject();row.addProperty("owner",origin.owner());row.addProperty("paid_parent",origin.paid());row.addProperty("source_sequence","80C38C62");row.addProperty("source_work",origin.work());row.addProperty("handle",origin.handle());row.addProperty("category",origin.category());row.addProperty("frame",call.frame());row.addProperty("receipt_serial",call.receipt());row.addProperty("actual_renderer_returned",true);row.addProperty("same_pending_receipt",call.receipt()>0&&pendingSerial()==call.receipt()&&GuardianPoseSockets.frame()==call.frame());return row;}
    private static void stage(Origin origin,JsonObject row){
        for(Run run:RUNS.values())if(run.casts.contains(origin.cast())&&!run.finished){row.addProperty("inventory",run.inventory);row.addProperty("accepted144_joined",run.accepted.contains(origin.paid()));row.addProperty("completed_receipt_joined",false);
            if(run.samples.getOrDefault(origin.work(),0)>=32)return;run.samples.merge(origin.work(),1,Integer::sum);run.rows.add(row);PENDING.add(row);return;}
    }
    /** Call after the normal completed frame, alongside the existing observer. */
    public static void frame(){observe(()->{
        long actualFrame=GuardianPoseSockets.frame();if(lastFrame==actualFrame)return;lastFrame=actualFrame;
        Object completed=staticRead("NativeSolarFrameReceipt","latest");long serial=completed==null?-1:number(completed,"serial").longValue();
        for(var row:List.copyOf(PENDING))if(row.get("receipt_serial").getAsLong()<=serial){
            boolean joined=row.get("receipt_serial").getAsLong()==serial&&row.get("same_pending_receipt").getAsBoolean();row.addProperty("completed_receipt_joined",joined);
            Run run=RUNS.get(row.get("inventory").getAsLong());if(joined&&row.get("accepted144_joined").getAsBoolean()){run.consumed.add(row.get("category").getAsString());if(row.get("submitted").getAsBoolean())run.drawn.add(row.get("category").getAsString());}PENDING.remove(row);
        }
        var sources=map(staticField("NativeHunterGoldenActivationPresentation","CASTS")).values();
        for(Object cast:sources){Origin id=origin(cast,0,-1,"lifecycle");if(id!=null)lightView(cast,id);}
        Object session=staticField("NativeSolarMcRenderer","session");var flareCasts=map(field(session,"goldenActivationFlares")).keySet();
        for(Run run:RUNS.values())if(!run.finished&&!run.casts.isEmpty()){
            boolean gone=run.casts.stream().noneMatch(c->sources.stream().anyMatch(s->s==c)||flareCasts.stream().anyMatch(s->s==c));
            run.quiet=gone?run.quiet+1:0;if(gone&&run.quiet==3){var row=new JsonObject();row.addProperty("frame",GuardianPoseSockets.frame());row.addProperty("startup_casts_absent",true);row.addProperty("cast_flare_renderers_absent",true);row.addProperty("quiet_frames",run.quiet);run.cleanup.add(row);}
        }
    });}
    public static List<String> finish(String name){if(!enabled)return List.of();for(Run run:RUNS.values())if(CASES.get(run.inventory).equals(name)){
        frame();if(!run.consumed.containsAll(Set.of("screen","flare"))||run.lightRequired&&!run.consumed.contains("light"))run.errors.add("golden_startup_auxiliary_actual_consumption_missing:"+run.consumed);
        if(run.lightRequired&&!run.drawn.contains("light"))run.errors.add("golden_startup_prepared_light_raster_not_submitted");
        if(run.quiet<3)run.errors.add("golden_startup_auxiliary_exit_cleanup_not_observed");run.finished=true;persist();return List.copyOf(run.errors);
    }return List.of();}
    public static void persist(){if(!enabled||output==null)return;var doc=new JsonObject();doc.addProperty("candidate_sha256",candidate);doc.addProperty("visual_acceptance",false);doc.addProperty("screen_policy","Original aggregation may select one colour/radial source; unselected Work23 is not required to draw.");doc.addProperty("flare_policy","Actual frameRecords consumption and normal colour commands are distinct; occlusion/query commands never establish colour drawing.");var runs=new JsonArray();for(Run run:RUNS.values()){var row=new JsonObject();row.addProperty("inventory",run.inventory);row.addProperty("case",CASES.get(run.inventory));row.add("samples",run.rows);row.add("actual_consumed_categories",JSON.toJsonTree(run.consumed));row.add("actual_colour_drawn_categories",JSON.toJsonTree(run.drawn));row.add("actual_original_light_view_gates",run.lightViews);row.addProperty("light_raster_required_by_observed_original_view",run.lightRequired);row.add("exit_cleanup",run.cleanup);row.add("failures",JSON.toJsonTree(run.errors));runs.add(row);}doc.add("runs",runs);try{Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(doc));}catch(Exception error){throw new IllegalStateException("Unable to persist startup auxiliary observation",error);}}
    static Map<String,Long> commands(){var result=new HashMap<String,Long>();for(var entry:map(staticField("NativeSolarFrameReceipt","pending")).entrySet()){Object key=entry.getKey();long[] counts=(long[])entry.getValue();result.merge(read(key,"stage")+"/"+read(key,"material"),counts[0],Long::sum);}return result;}
    private static Map<String,Long> delta(Call call){var result=commands();result.replaceAll((key,value)->value-call.commands().getOrDefault(key,0L));return result;}
    private static long pendingSerial(){Object value=staticRead("NativeSolarFrameReceipt","pendingSerial");return value instanceof Number number?number.longValue():0;}
    private static void observe(Runnable task){if(!enabled||RUNS.isEmpty())return;try{task.run();}catch(RuntimeException error){for(Run run:RUNS.values())if(!run.finished&&run.errors.size()<8)run.errors.add("golden_startup_auxiliary_observer:"+error);}}
    private static Number number(Object owner,String name){Object value=read(owner,name);return value instanceof Number number?number:0;}
    private static List<?> items(Object value){return value instanceof Collection<?> rows?new ArrayList<>(rows):List.of();}
    private static Map<?,?> map(Object value){return value instanceof Map<?,?> rows?rows:Map.of();}
    private static Object read(Object owner,String name){if(owner==null)return null;try{Method method=owner.getClass().getDeclaredMethod(name);method.setAccessible(true);return method.invoke(owner);}catch(NoSuchMethodException error){return field(owner,name);}catch(ReflectiveOperationException error){throw new IllegalStateException(name,error);}}
    private static Object field(Object owner,String name){if(owner==null)return null;for(Class<?> type=owner.getClass();type!=null;type=type.getSuperclass())try{Field f=type.getDeclaredField(name);f.setAccessible(true);return f.get(owner);}catch(NoSuchFieldException ignored){}catch(IllegalAccessException error){throw new IllegalStateException(name,error);}return null;}
    private static Object staticField(String type,String name){try{Field f=Class.forName(RENDER+type).getDeclaredField(name);f.setAccessible(true);return f.get(null);}catch(ReflectiveOperationException error){throw new IllegalStateException(type+"."+name,error);}}
    private static Object staticRead(String type,String name){try{Method m=Class.forName(RENDER+type).getDeclaredMethod(name);m.setAccessible(true);return m.invoke(null);}catch(ReflectiveOperationException error){throw new IllegalStateException(type+"."+name,error);}}
    private GoldenActivationAuxiliaryObserver(){}
}
