package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.*;

/** Six cases driven by the shared motion controller, with no subscriber.
 * A normal class request creates the entity. A normal C2S attack hurts that
 * actual nearby entity; the existing scoped cancel command removes it.
 * Reflection only reads completed source submissions and actual scene state.
 * It never calls liveCasts, sample, render, a factory, or a source publisher. */
public final class TitanBarricadeFeedback {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final long[] ITEMS={489583096L,489583097L,2722641740L,2722641741L,3260056808L,3260056809L};
    private static final String PRESENTATION="com.atlanticpho.destiny2mod.client.render.NativeBarricadePresentation";
    private static Path output;private static String candidate,previousDiagnostic;private static Run current;
    private static volatile Facts latest;private static ServerWatch serverWatch;
    private static final Map<String,JsonObject> results=new LinkedHashMap<>();
    public static List<Spec> cases(){var rows=new ArrayList<Spec>();for(long hash:ITEMS)
        rows.add(new Spec("titan_barricade_"+hash,"minecraft:air","titan_barricade",140,false,false,0));return List.copyOf(rows);}
    public static boolean matches(Spec spec){return spec.kind().equals("titan_barricade");}
    public static NativeTitanBarricadeSources.Source source(Spec spec){return NativeTitanBarricadeSources.require(Long.parseLong(spec.id().substring("titan_barricade_".length())));}
    public static GuardianElement element(Spec spec){return source(spec).element();}
    /** Called only during ordinary isolated fixture loadout preparation. */
    public static void select(ServerPlayer player,Spec spec){
        var source=source(spec);var options=NativeClassAnimations.options(GuardianClass.TITAN,source.element());
        for(int i=0;i<options.size();i++){var entry=options.get(i).entry();if(entry!=null&&entry.inventoryHash()==source.inventoryHash()){
            NativeClassAnimations.select(player,i);return;}}
        throw new IllegalStateException("Own non-Solar barricade selection missing");
    }
    private record Facts(String id,long prepared,long tick,int owner,String dimension,String guardian,String element,long selected,
        boolean grounded,int cooldown,long authority,int entity,long cast,long sourceHash,boolean stableGeometry,boolean boundsMatch,
        float health,List<BarricadeLifecyclePacket> events,boolean removed,String error){}
    private static final class ServerWatch {
        final ServerPlayer player;final Object level;final String id;final long prepared;long cast;int entity=-1;
        ServerWatch(ServerPlayer player,Spec spec,long prepared){this.player=player;level=player.level();id=spec.id();this.prepared=prepared;}
    }
    private static final class Run {
        final Spec spec;final NativeTitanBarricadeSources.Source source;final Set<String> failures=new LinkedHashSet<>();
        final JsonArray inputs=new JsonArray(),servers=new JsonArray(),frames=new JsonArray();
        final Set<Integer> serverKinds=new TreeSet<>(),clientKinds=new TreeSet<>();
        long requested=-1,cast,accepted=-1,lastServer=-1,lastFrame=-1,attacked=-1,cancel=-1;int entity=-1,attacks,sourceFrames,particleFrames,distortionFrames,quietFrames;
        boolean paid,geometry,serverRemoved,originalRetired;String retireReason="";
        Run(Spec spec){this.spec=spec;source=source(spec);}
    }
    public static void configure(Path directory,String sha){
        output=directory.resolve("titan-barricade/receipt.json");candidate=sha;current=null;latest=null;results.clear();
        previousDiagnostic=System.getProperty("destiny2mod.barricadeFullHarness");System.setProperty("destiny2mod.barricadeFullHarness","true");
    }
    public static void begin(Spec spec){current=matches(spec)?new Run(spec):null;latest=null;}
    /** Server thread only: inspect the real world and actual emitted events. */
    public static void serverTick(ServerPlayer player,Spec spec,long prepared){
        if(!matches(spec))return;
        try{
            var expected=source(spec);var watch=serverWatch;
            if(watch==null||watch.player!=player||watch.level!=player.level()||!watch.id.equals(spec.id())||watch.prepared!=prepared)serverWatch=watch=new ServerWatch(player,spec,prepared);
            var owned=new ArrayList<BarricadeEntity>();
            for(var entity:player.serverLevel().getAllEntities())if(entity instanceof BarricadeEntity b&&player.getUUID().equals(b.owner)&&b.sourceHash()==expected.inventoryHash()&&b.sourceBirth()>=prepared&&!b.isRemoved())owned.add(b);
            if(owned.size()>1)throw new IllegalStateException("More than one actual own barricade");
            var barrier=owned.isEmpty()?null:owned.getFirst();
            var packet=GuardianActionAuthority.tracking(player,expected.element()==GuardianElement.ARC?GuardianActionAuthority.Channel.BARRICADE:GuardianActionAuthority.Channel.HUNTER_THROW);
            long authority=packet==null?0:packet.instance();boolean bounds=false;
            if(barrier!=null){
                if(watch.cast==0){watch.cast=barrier.sourceCast();watch.entity=barrier.getId();if(authority!=watch.cast)throw new IllegalStateException("Placed entity differs from actual accepted class authority");}
                if(watch.cast!=barrier.sourceCast()||watch.entity!=barrier.getId())throw new IllegalStateException("Actual barricade identity changed");
                bounds=barrier.getBoundingBox().equals(NativeBarricadeGeometry.bounds(expected.inventoryHash(),barrier.position(),barrier.getYRot()));
            }
            var selected=NativeClassAnimations.selected(player);var loadout=GuardianLoadouts.current(player);
            latest=new Facts(spec.id(),prepared,player.level().getGameTime(),player.getId(),player.level().dimension().location().toString(),loadout.guardianClass().name(),loadout.element().getSerializedName(),selected==null?0:selected.inventoryHash(),
                player.onGround(),player.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),authority,watch.entity,watch.cast,barrier==null?0:barrier.sourceHash(),barrier!=null&&barrier.nativeStableGeometryEnabled(),bounds,barrier==null?0:barrier.health(),
                watch.cast<=0?List.of():NativeBarricadeEvents.diagnosticEvents(watch.cast),watch.cast>0&&barrier==null,"");
        }catch(Exception error){latest=new Facts(spec.id(),prepared,player.level().getGameTime(),player.getId(),player.level().dimension().location().toString(),"","",0,player.onGround(),0,0,-1,0,0,false,false,0,List.of(),false,error.toString());}
    }
    private static void stopKeys(Minecraft mc){mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyJump.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);}
    private static void input(Run run,String event,long tick){var row=new JsonObject();row.addProperty("input",event);row.addProperty("client_tick",tick);run.inputs.add(row);}
    public static void tick(Minecraft mc,Spec spec,int age,long now){
        var r=current;if(r==null||!r.spec.id().equals(spec.id())||mc.player==null)return;stopKeys(mc);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        var s=latest;if(s==null||!s.id().equals(spec.id())||s.owner()!=mc.player.getId()||!s.dimension().equals(mc.level.dimension().location().toString()))return;
        if(!s.error().isEmpty()){r.failures.add("server_observer_failed: "+s.error());return;}
        if(!s.guardian().equals("TITAN")||!s.element().equals(r.source.element().getSerializedName())||s.selected()!=r.source.inventoryHash())r.failures.add("fixture_selected_foreign_class_item");
        if(r.requested<0&&age>=4&&s.grounded()&&mc.player.onGround()){
            mc.player.setYRot(0);mc.player.setXRot(0);NetworkHandler.sendToServer(new AbilityRequestPacket(0));r.requested=now;input(r,"normal_C2S_class_request",now);
        }
        if(s.tick()!=r.lastServer){
            r.lastServer=s.tick();if(s.cast()>0){
                if(r.cast==0){r.cast=s.cast();r.entity=s.entity();r.accepted=now;input(r,"actual_paid_class_entity_observed",now);}
                if(r.cast!=s.cast()||r.entity!=s.entity())r.failures.add("server_own_entity_identity_changed");
                r.paid|=s.cooldown()>0;r.serverRemoved|=s.removed();
                if(!s.removed()){if(s.sourceHash()!=r.source.inventoryHash())r.failures.add("server_sourceHash_was_aliased");r.geometry|=s.stableGeometry()&&s.boundsMatch();}
                for(var event:s.events()){
                    if(event.inventoryHash()!=r.source.inventoryHash()||event.ownerId()!=s.owner()||event.barrierId()!=r.entity||event.castIdentity()!=r.cast)r.failures.add("actual_server_lifecycle_identity_differs");
                    else r.serverKinds.add(event.kind());
                }
            }
            if(r.servers.size()<32&&(s.cast()>0||age%10==0))r.servers.add(JSON.toJsonTree(s));
        }
        if(r.cast>0&&r.cancel<0){
            if(r.sourceFrames>=2&&r.attacks<2&&(r.attacked<0||now-r.attacked>=6)&&!r.serverKinds.contains(BarricadeLifecyclePacket.HURT)){
                var target=mc.level.getEntity(r.entity);
                if(target instanceof BarricadeEntity barrier&&barrier.isAlive()&&mc.player.distanceToSqr(target)<=9&&mc.gameMode!=null){
                    // The vanilla client method sends its ordinary entity
                    // interaction packet. The observer never calls hurt().
                    mc.gameMode.attack(mc.player,target);mc.player.swing(InteractionHand.MAIN_HAND);r.attacked=now;r.attacks++;input(r,"normal_C2S_attack_of_actual_nearby_barrier",now);
                }
            }
            if(r.serverKinds.contains(BarricadeLifecyclePacket.HURT)&&r.clientKinds.contains(BarricadeLifecyclePacket.HURT)||age>=60){
                mc.player.connection.sendCommand("d2motionfeedback cancel");r.cancel=now;input(r,"scoped_normal_production_cancel",now);
            }
        }
    }
    private static Object field(Object object,String name)throws ReflectiveOperationException{
        if(object==null)return null;Class<?> type=object instanceof Class<?> c?c:object.getClass();var f=type.getDeclaredField(name);f.setAccessible(true);return f.get(object instanceof Class<?>?null:object);
    }
    private static Object read(Object object,String name)throws ReflectiveOperationException{
        if(object==null)return null;Class<?> type=object instanceof Class<?> c?c:object.getClass();var method=type.getDeclaredMethod(name);method.setAccessible(true);return method.invoke(object instanceof Class<?>?null:object);
    }
    private static Class<?> type(String shortName)throws ClassNotFoundException{return Class.forName("com.atlanticpho.destiny2mod.client.render."+shortName,false,TitanBarricadeFeedback.class.getClassLoader());}
    private static long number(Object value){return ((Number)value).longValue();}
    private static boolean owns(Object id,Run run,int owner)throws ReflectiveOperationException{return number(read(id,"owner"))==owner&&number(read(id,"cast"))==run.cast;}
    /** Called from the existing RenderFrameEvent.Post controller, after the
     * source frame finalized. Counts only actual completed GL submissions. */
    public static void frame(Minecraft mc){
        var r=current;if(r==null||r.cast<=0||mc.player==null||mc.level==null)return;
        try{
            Class<?> presentation=Class.forName(PRESENTATION,false,TitanBarricadeFeedback.class.getClassLoader());int owner=mc.player.getId();
            var events=(Map<?,?>)field(presentation,"EVENTS");
            for(var entry:events.entrySet())if(owns(entry.getKey(),r,owner))for(Object event:((Map<?,?>)entry.getValue()).values()){
                if(number(read(event,"inventoryHash"))!=r.source.inventoryHash()||number(read(event,"barrierId"))!=r.entity)r.failures.add("client_received_foreign_lifecycle_item");
                else r.clientKinds.add((int)number(read(event,"kind")));
            }
            var casts=(Map<?,?>)field(presentation,"CASTS");Object actual=null;
            for(var entry:casts.entrySet())if(owns(entry.getKey(),r,owner))actual=entry.getValue();
            var retired=(Map<?,?>)field(presentation,"RETIRED");
            for(var entry:retired.entrySet())if(owns(entry.getKey(),r,owner)){r.retireReason=String.valueOf(entry.getValue());r.originalRetired=r.retireReason.equals("source_tail_retired");}
            Object completed=read(type("NativeSolarFrameReceipt"),"latest");if(completed==null)return;
            long serial=number(read(completed,"serial")),tick=number(read(completed,"gameTick"));
            if(serial==r.lastFrame||tick<r.accepted||tick<mc.level.getGameTime()-1)return;r.lastFrame=serial;
            var submitted=new LinkedHashSet<String>();
            for(Object row:(Collection<?>)read(completed,"submissions"))if("Raster".equals(read(row,"stage"))&&number(read(row,"commands"))>0&&number(read(row,"elements"))>0)submitted.add(String.valueOf(read(row,"material")));
            boolean source=false,particles=false,distortion=false;int live=casts.size();
            if(actual!=null){
                Object placed=field(actual,"placed"),phase=field(actual,"phase");
                if(number(read(placed,"inventoryHash"))!=r.source.inventoryHash()||number(field(phase,"sequence"))!=r.source.sequence())r.failures.add("actual_scene_selected_foreign_source");
                String model=String.valueOf(read(actual,"modelTag"));
                var expected=r.source.rally()?Set.of("80C32F08","80C32F0E"):Set.of("80C330F0","80C330FC");
                source=field(actual,"terminal")==null&&model.equals(r.source.model())&&submitted.containsAll(expected)&&live==1;
                if(source)r.sourceFrames++;
                distortion=source&&submitted.contains("80C32F0C");if(distortion)r.distortionFrames++;
            }
            for(Object receipt:(Collection<?>)read(type("NativeSolarMcRenderer"),"particleReceipts"))if(number(read(receipt,"frameSerial"))==serial&&owns(read(receipt,"cast"),r,owner)&&number(read(receipt,"rasterDraws"))>0){particles=true;r.particleFrames++;}
            if(r.originalRetired&&actual==null&&r.serverRemoved&&!particles)r.quietFrames++;else r.quietFrames=0;
            if(r.frames.size()<32&&(source||particles||r.quietFrames>0)){
                var row=new JsonObject();row.addProperty("completed_frame_serial",serial);row.addProperty("actual_game_tick",tick);row.addProperty("own_cast",r.cast);row.addProperty("own_inventory_hash",r.source.inventoryHash());
                row.addProperty("single_actual_barrier_scene",live==1);row.addProperty("own_model_stage7_submitted",source);row.addProperty("own_stage8_submitted",distortion);row.addProperty("own_particle_raster_submitted",particles);row.addProperty("source_tail_retired",r.originalRetired);row.addProperty("quiet_frames",r.quietFrames);row.add("actual_raster_materials",JSON.toJsonTree(submitted));r.frames.add(row);
            }
        }catch(Exception error){r.failures.add("actual_frame_observer_failed: "+error);}
    }
    public static JsonObject finish(Spec spec){
        var r=current;var row=new JsonObject();if(r==null||!r.spec.id().equals(spec.id())){row.addProperty("handled",false);return row;}
        if(r.requested<0||r.cast<=0||!r.paid)r.failures.add("not_covered_real_C2S_paid_class_and_entity");
        if(!r.geometry)r.failures.add("not_covered_actual_own_entity_indexed_geometry");
        if(!r.serverKinds.containsAll(Set.of(0,1,2)))r.failures.add("not_covered_actual_server_PLACED_HURT_TERMINAL");
        if(!r.clientKinds.containsAll(Set.of(0,1,2)))r.failures.add("not_covered_actual_received_PLACED_HURT_TERMINAL");
        if(r.sourceFrames<2||r.distortionFrames<1||r.particleFrames<1)r.failures.add("not_covered_actual_own_model_distortion_and_particle_GL_submissions");
        if(r.attacks<1||r.cancel<0||!r.serverRemoved||!r.originalRetired||r.quietFrames<3)r.failures.add("not_covered_normal_hurt_cancel_source_tail_and_quiet_exit");
        row.addProperty("handled",true);row.addProperty("case",spec.id());row.addProperty("candidate_sha256",candidate);row.addProperty("actual_inventory_hash",r.source.inventoryHash());row.addProperty("actual_cast",r.cast);row.addProperty("actual_barrier",r.entity);
        row.addProperty("actual_paid",r.paid);row.addProperty("actual_indexed_geometry_matches",r.geometry);row.addProperty("own_model_source_frames",r.sourceFrames);row.addProperty("own_distortion_frames",r.distortionFrames);row.addProperty("own_particle_raster_frames",r.particleFrames);row.addProperty("quiet_frames",r.quietFrames);row.addProperty("actual_source_retirement",r.retireReason);
        row.add("actual_server_event_kinds",JSON.toJsonTree(r.serverKinds));row.add("actual_client_event_kinds",JSON.toJsonTree(r.clientKinds));row.add("real_inputs",r.inputs);row.add("actual_server_facts",r.servers);row.add("actual_completed_source_frames",r.frames);row.add("failures",JSON.toJsonTree(r.failures));
        row.addProperty("observer_created_entity_cast_or_draw",false);row.addProperty("pixel_or_visual_acceptance",false);results.put(spec.id(),row);
        var document=new JsonObject();document.addProperty("candidate_sha256",candidate);document.add("cases",JSON.toJsonTree(results.values()));
        try{if(output!=null){Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(document)+"\n");}}catch(Exception error){r.failures.add("receipt_write_failed: "+error);row.add("failures",JSON.toJsonTree(r.failures));}
        if(results.size()==ITEMS.length){if(previousDiagnostic==null)System.clearProperty("destiny2mod.barricadeFullHarness");else System.setProperty("destiny2mod.barricadeFullHarness",previousDiagnostic);}
        return row;
    }
    private TitanBarricadeFeedback(){}
}
