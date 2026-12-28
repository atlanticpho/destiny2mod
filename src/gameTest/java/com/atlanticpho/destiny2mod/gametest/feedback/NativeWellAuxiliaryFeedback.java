package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.lang.reflect.Field;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/** One shared-controller case. Reads actual BDCA callbacks, offered groups,
 * successful light/screen renderer returns and their completed world frame.
 * No subscriber, pose query, timeline advance, draw replay or screenshot. */
public final class NativeWellAuxiliaryFeedback {
    private static final String CASE="well_bdca_original_body";
    private static final Set<Integer> WORKS=Set.of(1,7,8,10,11,12);
    private static final Set<Integer> BODY_WORKS=Set.of(0,4);
    private static final Gson JSON=new Gson();
    private record Key(int kind,int handle){}
    private record Join(long parent,int work,int kind,int handle,Object source){}
    private record BodyOffer(long parent,int work,int stage,String material,long frame){}
    private record BodyReturn(long parent,int work,String material,long frame,long receipt,int vertices){}
    private static final class Run {
        final int owner;final Set<String> failures=new LinkedHashSet<>();
        final Set<Integer> starts=new LinkedHashSet<>(),ends=new LinkedHashSet<>(),groups=new LinkedHashSet<>();
        final Set<Integer> bodyStarts=new LinkedHashSet<>(),bodyEnds=new LinkedHashSet<>(),bodyActive=new LinkedHashSet<>();
        final Map<Object,BodyOffer> bodyOffers=new IdentityHashMap<>();final List<BodyReturn> bodyReturns=new ArrayList<>();
        final Set<Long> bodyCompleted=new LinkedHashSet<>();final Set<String> bodyMaterials=new LinkedHashSet<>();
        final JsonArray bodyEvidence=new JsonArray(),bodySources=new JsonArray();long bodyPhoto=-1;boolean bodyPhotoRequested;
        final Map<Key,Join> handles=new HashMap<>();final Map<Object,Set<Integer>> lightFrames=new IdentityHashMap<>(),screenFrames=new IdentityHashMap<>();
        final Map<Long,Long> lightReceipts=new HashMap<>(),screenReceipts=new HashMap<>();
        final Set<Long> lightGL=new LinkedHashSet<>(),screenGL=new LinkedHashSet<>(),completed=new LinkedHashSet<>();
        final JsonArray source=new JsonArray(),render=new JsonArray(),packets=new JsonArray(),inputs=new JsonArray(),authority=new JsonArray(),completedReceipts=new JsonArray();
        long request=-1,cancel=-1,parent,accepted,deploy=-1,field,normalEnd=-1,normalEndPublished=-1,interruptedStop=-1,lastAuthority=-1;boolean paid,groundedField,ready;
        Run(int owner){this.owner=owner;}
    }
    private static Run current;
    public static List<Spec> cases(){return List.of(new Spec(CASE,"destiny2mod:sunshot_gun","well_aux",150,false,false,2274196887L));}
    public static boolean matches(Spec spec){return CASE.equals(spec.id());}
    public static void begin(Spec spec){current=matches(spec)?new Run(Minecraft.getInstance().player.getId()):null;}
    private static final ClassValue<Map<String,Field>> FIELDS=new ClassValue<>(){protected Map<String,Field> computeValue(Class<?> type){var m=new HashMap<String,Field>();for(var f:type.getDeclaredFields()){f.setAccessible(true);m.put(f.getName(),f);}return m;}};
    private static Object field(Object o,String name){try{return Objects.requireNonNull(FIELDS.get(o.getClass()).get(name),"Missing Well observer field "+name).get(o);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
    private static long number(Object o,String name){return ((Number)field(o,name)).longValue();}
    private static Object receipt(String method){try{var call=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt").getDeclaredMethod(method);call.setAccessible(true);return call.invoke(null);}catch(ReflectiveOperationException e){throw new IllegalStateException("Well completed-frame observer ABI",e);}}
    private static long tick(){return Minecraft.getInstance().level.getGameTime();}
    private static void require(Run r,boolean condition,String why){if(!condition)r.failures.add(why);}
    public static void delivered(Object raw){var r=current;if(r==null||!(raw instanceof WellOfRadianceFxPacket p)||p.owner()!=r.owner)return;
        if(r.parent!=0&&r.parent!=p.cast()){r.failures.add("foreign_actual_Well_parent");return;}r.parent=p.cast();
        if(p.phase()==WellOfRadianceFxPacket.DEPLOY){r.deploy=p.publishedTick();r.field=p.fieldEvent();}
        // NativeRoamingSupers.finishNormally -> clear(false) publishes END2.
        // STOP3 belongs to interruption and cannot satisfy normal slot3 exit.
        if(p.phase()==WellOfRadianceFxPacket.END){r.normalEnd=tick();r.normalEndPublished=p.publishedTick();}
        if(p.phase()==WellOfRadianceFxPacket.STOP)r.interruptedStop=tick();
        if(r.packets.size()<16)r.packets.add(JSON.toJsonTree(p));
    }
    /** Actual Phase.start/end/stop RETURN. No method on the phase is invoked. */
    public static void source(Object phase,Object work,Object clock,String event,float elapsed){var r=current;if(r==null)return;
        int index=(int)number(work,"index"),kind=(int)number(work,"kind");boolean body=kind==5&&BODY_WORKS.contains(index);if(!body&&(!WORKS.contains(index)||(kind!=23&&kind!=33)))return;
        Object cast=field(phase,"cast"),id=field(cast,"id");if(number(id,"owner")!=r.owner)return;long parent=number(id,"cast");
        require(r,r.parent==0||r.parent==parent,"BDCA_source_parent_differs");r.parent=parent;
        if(body){
            if(event.equals("start")){r.bodyStarts.add(index);r.bodyActive.add(index);}else if(event.equals("end")){r.bodyEnds.add(index);r.bodyActive.remove(index);}else if(event.equals("stop"))r.bodyActive.remove(index);
            if(r.bodySources.size()<12){var row=new JsonObject();row.addProperty("actual_parent",parent);row.addProperty("work",index);row.addProperty("kind",kind);row.addProperty("event",event);row.addProperty("client_tick",tick());row.addProperty("source_selected_duration",((Number)field(clock,"selectedDuration")).floatValue());if(event.equals("start"))row.addProperty("source_elapsed",elapsed);r.bodySources.add(row);}return;
        }
        if(event.equals("start")){
            r.starts.add(index);Object aux=field(phase,"auxiliary");Object entry=((Map<?,?>)field(aux,kind==33?"lights":"screens")).get(index);
            require(r,entry!=null,"BDCA_original_auxiliary_allocation_missing");if(entry!=null){int handle=(int)number(entry,"handle");Object definition=field(entry,"source");r.handles.put(new Key(kind,handle),new Join(parent,index,kind,handle,definition));}
        }else if(event.equals("end"))r.ends.add(index);
        if(r.source.size()<40){var row=new JsonObject();row.addProperty("actual_parent",parent);row.addProperty("sequence","80C3BDCA");row.addProperty("work",index);row.addProperty("kind",kind);row.addProperty("event",event);row.addProperty("client_tick",tick());row.addProperty("source_selected_duration",((Number)field(clock,"selectedDuration")).floatValue());if(event.equals("start"))row.addProperty("source_elapsed",elapsed);r.source.add(row);}
    }
    private static Set<Integer> offered(Run r,List<?> groups,int kind){var offered=new LinkedHashSet<Integer>();
        for(Object group:groups)for(Object input:(Collection<?>)field(group,"direct")){
            Join join=r.handles.get(new Key(kind,(int)number(input,"handle")));if(join==null)continue;
            if(field(input,"source")!=join.source()){r.failures.add("actual_Well_group_source_identity_differs");continue;}r.groups.add(join.work());offered.add(join.handle());
        }return offered;
    }
    /** prepareGrid RETURN has executed the original grid dispatch/resolve. */
    public static void lightPrepared(List<?> groups,Object returned){var r=current;if(r==null||IrisShadowPass.active()||returned==null)return;
        var offered=offered(r,groups,33);Object frame=field(returned,"lights");var own=new LinkedHashSet<Integer>();
        for(Object light:(Collection<?>)field(frame,"lights"))if(offered.contains((int)number(light,"instance")))own.add((int)number(light,"instance"));
        if(!own.isEmpty())r.lightFrames.put(returned,own);
    }
    public static void lightRaster(Object prepared,Object returned){var r=current;if(r==null||IrisShadowPass.active()||returned==null||!r.lightFrames.containsKey(prepared))return;
        require(r,field(returned,"lights")==field(prepared,"lights"),"Well_light_raster_did_not_consume_prepared_frame");long frame=GuardianPoseSockets.frame();r.lightGL.add(frame);r.lightReceipts.put(frame,((Number)receipt("pendingSerial")).longValue());render(r,"original_light_raster_RETURN",r.lightFrames.get(prepared));
    }
    public static void screenCollected(List<?> views,Object frame){var r=current;if(r==null||IrisShadowPass.active()||frame==null)return;
        var offered=offered(r,views,23);var own=new LinkedHashSet<Integer>();
        for(Object effect:(Collection<?>)field(frame,"effects"))if(offered.contains((int)number(effect,"instance"))&&((Number)field(effect,"weight")).floatValue()>0)own.add((int)number(effect,"instance"));
        if(!own.isEmpty())r.screenFrames.put(frame,own);
    }
    public static void screenRendered(Object frame,Object target){var r=current;if(r==null||IrisShadowPass.active()||target==null||!r.screenFrames.containsKey(frame))return;
        // The real renderer selects colour/radial/custom records. Do not
        // require every offered screen to win its original selection rules.
        boolean selected=false;for(String name:List.of("colour","radial")){Object e=field(frame,name);if(e!=null&&r.screenFrames.get(frame).contains((int)number(e,"instance")))selected=true;}
        for(Object e:(Collection<?>)field(frame,"effects"))if(r.screenFrames.get(frame).contains((int)number(e,"instance"))&&(number(e,"firstMaterial")!=-1||number(e,"secondMaterial")!=-1))selected=true;
        if(selected){long actualFrame=GuardianPoseSockets.frame();r.screenGL.add(actualFrame);r.screenReceipts.put(actualFrame,((Number)receipt("pendingSerial")).longValue());render(r,"original_screen_render_RETURN",r.screenFrames.get(frame));}
    }
    private static void render(Run r,String stage,Set<Integer> handles){if(r.render.size()>=24)return;var row=new JsonObject();row.addProperty("actual_frame",GuardianPoseSockets.frame());row.addProperty("actual_pending_receipt",((Number)receipt("pendingSerial")).longValue());row.addProperty("actual_parent",r.parent);row.addProperty("stage",stage);row.add("actual_handles",JSON.toJsonTree(handles));r.render.add(row);}
    /** Actual bodyOverlays RETURN. Keep the exact original work/input identity
     * offered to the renderer; this does not invoke the source a second time. */
    public static void bodyOffered(Object cast,List<?> overlays){var r=current;if(r==null||overlays==null)return;Object id=field(cast,"id");if(number(id,"owner")!=r.owner||number(id,"cast")!=r.parent)return;long frame=GuardianPoseSockets.frame();
        r.bodyOffers.entrySet().removeIf(e->e.getValue().frame()<frame-2);
        for(Object overlay:overlays){int work=(int)number(overlay,"work");if(!BODY_WORKS.contains(work)||!r.bodyActive.contains(work)||field(overlay,"cast")!=cast)continue;
            r.bodyOffers.put(field(overlay,"inputs"),new BodyOffer(r.parent,work,(int)number(overlay,"sourceStage"),(String)field(overlay,"material"),frame));}
    }
    /** Successful actual LivingEntity posedSurfaceSource RETURN, not its
     * forwarding AbstractClientPlayer overload. */
    public static void bodySurface(net.minecraft.world.entity.LivingEntity owner,String material,Map<String,float[]> inputs,boolean firstPerson,int vertices){var r=current;
        if(r==null||IrisShadowPass.active()||owner.getId()!=r.owner||firstPerson||vertices<=0)return;var offered=r.bodyOffers.get(inputs);long frame=GuardianPoseSockets.frame();
        if(offered==null||offered.parent()!=r.parent||offered.frame()!=frame||offered.stage()!=7||!offered.material().equals(material)||!r.bodyActive.contains(offered.work()))return;
        long serial=((Number)receipt("pendingSerial")).longValue();if(serial>0)r.bodyReturns.add(new BodyReturn(r.parent,offered.work(),material,frame,serial,vertices));
        r.bodyReturns.removeIf(e->e.frame()<frame-2);
    }
    private static void bodyCompleted(Run r,Object actual,long frame,long serial){
        var calls=new LinkedHashSet<String>();for(var returned:r.bodyReturns)if(returned.frame()==frame&&returned.receipt()==serial&&returned.parent()==r.parent)calls.add(returned.material());
        if(!calls.containsAll(Set.of("80A5A89E","80C2F5F1")))return;
        var submitted=new LinkedHashSet<String>();for(Object submission:(List<?>)field(actual,"submissions")){
            String material=(String)field(submission,"material"),domain=(String)field(submission,"domain");
            if(number(submission,"commands")<=0||number(submission,"elements")<=0)continue;
            if(domain.equals("well_bdca_body_colour")&&calls.contains(material)||domain.equals("well_bdca_body_distortion")&&material.equals("80C36A7B")&&r.bodyActive.contains(4))submitted.add(material);
        }
        if(!submitted.containsAll(Set.of("80A5A89E","80C2F5F1","80C36A7B")))return;
        r.bodyMaterials.addAll(submitted);r.bodyPhoto=frame;if(r.bodyCompleted.add(frame)&&r.bodyEvidence.size()<12){var row=new JsonObject();row.addProperty("actual_frame",frame);row.addProperty("completed_receipt_serial",serial);row.addProperty("completed_receipt_game_tick",number(actual,"gameTick"));row.addProperty("actual_parent",r.parent);row.add("actual_own_Work5_colour_input_identities",JSON.toJsonTree(calls));row.add("actual_completed_original_materials",JSON.toJsonTree(submitted));row.addProperty("stage8_actual_TP_signed_distortion",true);row.addProperty("FP_distortion_covered",false);r.bodyEvidence.add(row);}
    }
    /** Actual Session.finishFrame RETURN, after screen render and receipt publication. */
    public static void frameCompleted(){var r=current;if(r==null||IrisShadowPass.active())return;long frame=GuardianPoseSockets.frame();Object actual=receipt("latest");if(actual==null)return;long serial=number(actual,"serial"),gameTick=number(actual,"gameTick");if(serial<=0||gameTick!=tick())return;
        // Work4 ends before the later light work starts: body evidence must not
        // be gated by the separate light/screen intersection.
        bodyCompleted(r,actual,frame,serial);
        if(!r.lightGL.contains(frame)||!r.screenGL.contains(frame)||!Objects.equals(r.lightReceipts.get(frame),serial)||!Objects.equals(r.screenReceipts.get(frame),serial))return;if(r.completed.add(frame)){var row=new JsonObject();row.addProperty("actual_frame",frame);row.addProperty("completed_receipt_serial",serial);row.addProperty("completed_receipt_game_tick",gameTick);row.addProperty("actual_parent",r.parent);r.completedReceipts.add(row);}}
    public static String frameCaptureKey(){var r=current;if(r==null||r.bodyPhotoRequested||IrisShadowPass.active()||r.bodyPhoto!=GuardianPoseSockets.frame())return null;r.bodyPhotoRequested=true;return "warlock-well-own-original-body-colour-and-distortion";}
    public static void tick(Minecraft mc,Spec spec,GuardianMotionFeedbackFixture.Snapshot s,int age,long now){var r=current;if(r==null||!matches(spec)||s==null)return;
        mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyJump.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keySprint.setDown(false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        var body=s.body();if(body==null)return;require(r,body.guardian().equals("WARLOCK")&&body.selectedInventory()==2274196887L,"actual_Well_selection_missing");
        if(r.request<0&&age>=4){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.request=now;input(r,"normal_paid_slot3_request",now);return;}
        if(body.accepted()!=null){r.accepted=body.accepted().identity();r.paid|=body.chargeNow()<body.chargeBefore();require(r,r.parent==0||r.parent==r.accepted,"actual_paid_Well_and_BDCA_parent_differ");}
        if(r.deploy>=0&&s.grounded())r.groundedField=true;
        if(r.lastAuthority!=s.tick()&&r.authority.size()<16){r.lastAuthority=s.tick();r.authority.add(JSON.toJsonTree(body));}
        boolean covered=r.starts.containsAll(WORKS)&&r.ends.containsAll(WORKS)&&r.groups.containsAll(WORKS)&&r.completed.size()>=2&&r.bodyStarts.containsAll(BODY_WORKS)&&r.bodyEnds.containsAll(BODY_WORKS)&&r.bodyCompleted.size()>=2;
        if(r.cancel<0&&r.request>=0&&now-r.request>=90&&r.paid&&r.groundedField&&covered){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancel=now;input(r,"normal_slot3_cancel_after_new_source_coverage",now);}
        r.ready=covered&&r.paid&&r.accepted==r.parent&&r.groundedField&&r.field>0&&r.cancel>=0&&r.normalEnd>=r.cancel&&now-r.normalEnd>=6;
    }
    private static void input(Run r,String name,long tick){var row=new JsonObject();row.addProperty("input",name);row.addProperty("client_tick",tick);r.inputs.add(row);}
    public static boolean ready(){return current!=null&&current.ready;}
    public static JsonObject finish(Spec spec){var r=current;var out=new JsonObject();out.addProperty("handled",r!=null&&matches(spec));if(r==null||!matches(spec))return out;
        require(r,r.request>=0&&r.paid&&r.accepted==r.parent,"normal_actual_paid_Well_parent_missing");require(r,r.groundedField&&r.field>0,"actual_ground_contact_and_Well_field_missing");require(r,r.starts.containsAll(WORKS),"six_original_Well_aux_start_callbacks_missing");require(r,r.ends.containsAll(WORKS),"six_original_Well_aux_end_callbacks_missing");require(r,r.groups.containsAll(WORKS),"six_own_Well_light_screen_inputs_not_in_actual_groups");require(r,r.completed.size()>=2,"two_own_Well_light_screen_completed_GL_frames_missing");require(r,r.cancel>=0&&r.normalEnd>=r.cancel,"normal_same_parent_Well_END2_missing");
        require(r,r.bodyStarts.containsAll(BODY_WORKS)&&r.bodyEnds.containsAll(BODY_WORKS),"two_original_Work5_body_start_and_end_missing");require(r,r.bodyCompleted.size()>=2,"two_own_Work5_actual_posed_body_and_TP_distortion_completed_frames_missing");
        out.add("actual_original_Work5_callbacks",r.bodySources);out.add("actual_original_Work5_body_materials",JSON.toJsonTree(r.bodyMaterials));out.add("actual_original_Work5_completed_frames",JSON.toJsonTree(r.bodyCompleted));out.add("actual_original_Work5_body_returns_and_completed_receipts",r.bodyEvidence);out.addProperty("actual_body_screenshot_requested",r.bodyPhotoRequested);out.addProperty("FP_distortion_covered",false);
        var joins=new JsonArray();for(var j:r.handles.values()){var row=new JsonObject();row.addProperty("actual_parent",j.parent());row.addProperty("work",j.work());row.addProperty("kind",j.kind());row.addProperty("actual_handle",j.handle());row.addProperty("actual_source_definition_object",System.identityHashCode(j.source()));joins.add(row);}
        out.addProperty("actual_parent",r.parent);out.addProperty("actual_field",r.field);out.addProperty("paid",r.paid);out.addProperty("normal_slot3_END2_received_client_tick",r.normalEnd);out.addProperty("normal_slot3_END2_published_server_tick",r.normalEndPublished);out.addProperty("interruption_STOP3_received_client_tick",r.interruptedStop);out.addProperty("normal_exit_requires","same_parent_END2_after_normal_slot3; interruption_STOP3_is_separate");out.add("normal_inputs",r.inputs);out.add("actual_authority",r.authority);out.add("actual_Well_packets",r.packets);out.add("actual_source_callbacks",r.source);out.add("actual_handle_source_joins",joins);out.add("actual_own_groups",JSON.toJsonTree(r.groups));out.add("actual_render_returns",r.render);out.add("actual_light_GL_frames",JSON.toJsonTree(r.lightGL));out.add("actual_screen_GL_frames",JSON.toJsonTree(r.screenGL));out.add("actual_completed_GL_frames",JSON.toJsonTree(r.completed));out.add("actual_completed_receipts",r.completedReceipts);out.addProperty("observer_samples_advances_or_draws",false);out.addProperty("screenshots",0);out.addProperty("visual_acceptance",false);out.addProperty("GPU_pixel_readback",false);out.addProperty("whole_original_Well_complete",false);out.add("failures",JSON.toJsonTree(r.failures));current=null;return out;
    }
    public static void cleanup(){current=null;}
    private NativeWellAuxiliaryFeedback(){}
}
