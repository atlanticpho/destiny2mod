package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.FistsRules;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Snapshot;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Two bounded cases on the existing controller. The first real paid parent
 * expires naturally; after actual quiet frames, fixture preparation permits a
 * second real payment and ordinary cancellation. Only actual receiver RETURN
 * and Session.finishFrame RETURN supply source evidence. No source method,
 * sampler, collector, clock advancement, render or GPU readback is invoked. */
public final class NativeSolarPersistentFeedback {
    private static final String SONG="solar_persistent_song_paid_owner",WELL="solar_persistent_well_deployed_field";
    private static final long SONG_ITEM=2274196884L,WELL_ITEM=2274196887L;
    private static final Set<String> WELL_LIGHT_MATERIALS=Set.of("80C2F783","80C2F784","80C2F78A","80C2F78D");
    private static final Set<String> WELL_RASTER_LIGHT_MATERIALS=Set.of("80C2F783","80C2F78A");
    private static final Set<String> WELL_CONTINUOUS_MATERIALS=Set.of("80C3BF61","80C3BF6F");
    private static final Set<String> WELL_RESTORED_FIELD_MATERIALS=Set.of("80C3BF76","80C3BF7B","80C3BF84","80C3BF94","80C3BFA5","80C3BFB5","80C3BFCB","80C3BFDB");
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final ClassValue<Map<String,Field>> FIELDS=new ClassValue<>(){
        protected Map<String,Field> computeValue(Class<?> type){var result=new HashMap<String,Field>();for(var f:type.getDeclaredFields()){f.setAccessible(true);result.put(f.getName(),f);}return result;}
    };
    private static Path output;private static String candidate;
    private static Run current;
    private static final class Cycle {
        final JsonArray capturedSurfaces=new JsonArray(),projectionDraws=new JsonArray();
        int actualBaseTPFrames,maximumCapturedTPVertices,actualSongPlacementFrames,wellProjectionFrames,lateWellProjectionFrames;
        int actualCrouchingFrames,actualMovingFrames,wellFlareFrames,lateWellFlareFrames;
        int actualUvTPFrames,actualUvFPFrames,actualWellRasterRow4Frames,lateWellRasterRow4Frames;
        final Set<String> actualChestItems=new LinkedHashSet<>();
        final Set<String> actualWellContinuousMaterials=new LinkedHashSet<>(),lateWellContinuousMaterials=new LinkedHashSet<>();
        final Set<String> actualWellRestoredMaterials=new LinkedHashSet<>(),lateWellRestoredMaterials=new LinkedHashSet<>();
        int actualWellNamedFrames;float actualFieldHealth=Float.NaN,actualFieldMaxHealth=Float.NaN;
        double maximumSongSourceReconstructionError;
        final int ordinal;final JsonArray packets=new JsonArray(),frames=new JsonArray(),authority=new JsonArray();
        final Set<Object> sourceObjects=Collections.newSetFromMap(new IdentityHashMap<>()),persistentObjects=Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Object> projectionObjects=Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Object> flareObjects=Collections.newSetFromMap(new IdentityHashMap<>());
        long lastProjectionEvidenceTick=-1;
        boolean actualProjectionClosed,actualFlareClosed;
        long request=-1,parent,start=-1,deploy=-1,field,deadline=-1,terminal=-1,terminalPublished=-1,cancel=-1,released=-1;
        int startPacketOwner=-1,firstPaidAuthorityRemaining=-1,deadlineAuthorityRemaining=-1;
        long startPacketCast,startPacketSource=-1,startPacketPublished=-1,startPacketDelivered=-1,deployDelivered=-1,terminalSource=-1;
        long firstPaidAuthorityTick=-1,firstPaidClientTick=-1,deadlineAuthorityTick=-1;
        long firstDraw=-1,lastDraw=-1,lastAuthority=-1,lastQuietTick=-1,lastRemaining=Long.MAX_VALUE,lastEvidenceTick=-1;
        int maximumRemaining=-1,drawFrames,tpFrames,fpFrames,quietFrames,quietTicks,primaryPackets,overlapTP,overlapFP,lightFrames,lateLightFrames;
        long primaryTP=-1,primaryFP=-1;boolean paid,shortNaturalEnd,normalEnd,interruptStop,actualLightsClosed,seenPaidState;
        Vec3 anchor,firstPaidPosition;double anchorError,sourceAnchorError,maximumOwnerDistance,maximumPaidTravel;float firstYaw=Float.NaN,yawMin=Float.POSITIVE_INFINITY,yawMax=Float.NEGATIVE_INFINITY;
        Cycle(int ordinal){this.ordinal=ordinal;}
    }
    private static final class Run {
        final Spec spec;final List<Cycle> cycles=new ArrayList<>();final Set<String> failures=new LinkedHashSet<>();
        final JsonArray inputs=new JsonArray(),photos=new JsonArray();
        Cycle cycle;Snapshot server;int phase;long recharge=-1,lastSerial=-1,lastTick=-1,photoFrame=-1;String photoKey;JsonObject photoJoin;
        boolean ready,naturalPhoto,cancelPhoto,crouchPhoto,diamondPhoto,diamondFrontPhoto,goldPhoto,diamondRequested,goldRequested,songReplayRequested,wellReplayRequested;
        double initialX=Double.NaN,initialZ;float baseYaw;
        Run(Spec spec){this.spec=spec;cycle=new Cycle(0);cycles.add(cycle);}
    }
    public static List<Spec> cases(){return List.of(new Spec(SONG,"destiny2mod:sunshot_gun","solar_persistent",700,false,false,SONG_ITEM),new Spec(WELL,"destiny2mod:sunshot_gun","solar_persistent",900,false,false,WELL_ITEM));}
    public static boolean matches(Spec spec){return spec!=null&&(SONG.equals(spec.id())||WELL.equals(spec.id()));}
    public static boolean matches(String id){return SONG.equals(id)||WELL.equals(id);}
    public static GuardianMotionFeedbackFixture.BodyExpected bodyExpected(Spec spec){
        return !matches(spec)?null:spec.superHash()==SONG_ITEM
                ?new GuardianMotionFeedbackFixture.BodyExpected("solar",2,81,30,"native_245048_priority_action_e22c218e_a740","SOURCE_ONCE")
                :new GuardianMotionFeedbackFixture.BodyExpected("solar",1,108,36,"native_245048_priority_action_62684025_aac6","SOURCE_ONCE");
    }
    public static void configure(Path directory,String sha){output=directory.resolve("solar-persistent");candidate=sha;current=null;}
    public static void begin(Spec spec){current=matches(spec)?new Run(spec):null;}
    private static Object field(Object object,String name){
        Class<?> type=object instanceof Class<?> c?c:object.getClass();var f=FIELDS.get(type).get(name);
        if(f==null)throw new IllegalStateException("Persistent actual reader field missing: "+type.getName()+"#"+name);
        try{return f.get(object instanceof Class<?>?null:object);}catch(IllegalAccessException e){throw new IllegalStateException(e);}
    }
    private static long number(Object object,String name){return ((Number)field(object,name)).longValue();}
    private static Object sourceClass(String name){try{return Class.forName("com.atlanticpho.destiny2mod.client.render."+name);}catch(ClassNotFoundException e){throw new IllegalStateException(e);}}
    private static Map<?,?> sourceMap(String type,String name){return (Map<?,?>)field(sourceClass(type),name);}
    private static Object owned(Map<?,?> values,int owner,long identity){for(var entry:values.entrySet())if(number(entry.getKey(),"owner")==owner&&number(entry.getKey(),"cast")==identity)return entry.getValue();return null;}
    private static void require(Run r,boolean pass,String why){if(!pass)r.failures.add(why);}
    private static void input(Run r,String name,long now){var row=new JsonObject();row.addProperty("input",name);row.addProperty("client_tick",now);row.addProperty("cycle",r.cycle.ordinal);r.inputs.add(row);}
    private static float[] ownerRow(Object placement,int name){
        return namedRow((byte[])field(placement,"actualObjectChannels"),name);
    }
    private static float[] namedRow(byte[] actualBytes,int name){
        var raw=java.nio.ByteBuffer.wrap(actualBytes).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        int count=raw.getInt(0),values=(4+count*4+15)&~15;
        for(int i=0;i<count;i++)if(raw.getInt(4+i*4)==name){float[] v=new float[4];for(int k=0;k<4;k++)v[k]=raw.getFloat(values+i*16+k*4);return v;}
        throw new IllegalStateException("Actual uploaded owner row missing: "+Integer.toHexString(name));
    }
    private static void validateOwnerRows(Run r,Object placement){
        Vec3 root=(Vec3)field(placement,"actualRootSource"),velocity=(Vec3)field(placement,"actualLinearVelocitySource");
        var p=ownerRow(placement,0xA7A7FE43);var v=ownerRow(placement,0x6A1BA590);var crouch=ownerRow(placement,0xB2EBA402);
        require(r,p[0]==(float)root.x&&p[1]==(float)root.y&&p[2]==(float)root.z&&p[3]==1,"Song_point_parent_differs_from_same_frame_root_or_W1");
        require(r,v[0]==(float)velocity.x&&v[1]==(float)velocity.y&&v[2]==(float)velocity.z&&v[3]==0,"Song_velocity_parent_differs_from_actual_source_vector_or_W0");
        float state=(boolean)field(placement,"actualCrouching")?1:0;for(float lane:crouch)require(r,lane==state,"Song_crouch_parent_not_actual_float_bool_broadcast");
    }
    private static void keys(Minecraft mc,boolean forward,boolean back){mc.options.keyUp.setDown(forward);mc.options.keyDown.setDown(back);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyJump.setDown(false);mc.options.keyShift.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);}
    private static void actualStart(Run r,Cycle c,int owner,long cast,long source,long published,long delivered){
        if(c.startPacketDelivered>=0){require(r,c.startPacketOwner==owner&&c.startPacketCast==cast&&c.startPacketSource==source&&c.startPacketPublished==published,"actual_START_packet_changed_cycle"+c.ordinal);return;}
        c.startPacketOwner=owner;c.startPacketCast=cast;c.startPacketSource=source;c.startPacketPublished=published;c.startPacketDelivered=delivered;c.start=source;
    }

    /** Called only after the already installed original receiver has returned. */
    public static void delivered(Object actual){var r=current;var mc=Minecraft.getInstance();if(r==null||mc.player==null||mc.level==null)return;var c=r.cycle;
        if(actual instanceof SongOfFlameFxPacket p&&r.spec.superHash()==SONG_ITEM&&p.owner()==mc.player.getId()){
            if(p.phase()==SongOfFlameFxPacket.START){if(c.parent!=0&&c.parent!=p.cast()){r.failures.add("Song_paid_parent_changed_without_new_cycle");return;}c.parent=p.cast();actualStart(r,c,p.owner(),p.cast(),p.sourceTick(),p.publicationTick(),mc.level.getGameTime());}
            if(p.cast()!=c.parent)return;if(p.phase()==SongOfFlameFxPacket.PRIMARY)c.primaryPackets++;
            if(p.phase()==SongOfFlameFxPacket.STOP){c.terminalSource=p.sourceTick();c.terminal=mc.level.getGameTime();c.terminalPublished=p.publicationTick();c.normalEnd=true;}
            if(c.packets.size()<16)c.packets.add(JSON.toJsonTree(p));
        }else if(actual instanceof WellOfRadianceFxPacket p&&r.spec.superHash()==WELL_ITEM&&p.owner()==mc.player.getId()){
            if(p.phase()==WellOfRadianceFxPacket.START){if(c.parent!=0&&c.parent!=p.cast()){r.failures.add("Well_paid_parent_changed_without_new_cycle");return;}c.parent=p.cast();actualStart(r,c,p.owner(),p.cast(),p.acceptedStart(),p.publishedTick(),mc.level.getGameTime());}
            if(p.cast()!=c.parent)return;
            if(p.phase()==WellOfRadianceFxPacket.DEPLOY){
                if(c.deployDelivered>=0&&(c.deploy!=p.publishedTick()||c.field!=p.fieldEvent())){r.failures.add("actual_Well_DEPLOY_packet_changed_cycle"+c.ordinal);return;}
                if(c.deployDelivered<0){c.deploy=p.publishedTick();c.deployDelivered=mc.level.getGameTime();c.field=p.fieldEvent();c.anchor=p.point();c.actualFieldHealth=p.fieldHealth();c.actualFieldMaxHealth=p.fieldMaxHealth();}
                require(r,c.actualFieldMaxHealth>0&&c.actualFieldHealth>=0&&c.actualFieldHealth<=c.actualFieldMaxHealth,"Well_actual_server_field_vitality_missing");}
            if(p.phase()==WellOfRadianceFxPacket.END){c.terminal=mc.level.getGameTime();c.terminalPublished=p.publishedTick();c.normalEnd=true;}
            if(p.phase()==WellOfRadianceFxPacket.STOP){c.terminal=mc.level.getGameTime();c.terminalPublished=p.publishedTick();c.interruptStop=true;}
            if(c.packets.size()<16)c.packets.add(JSON.toJsonTree(p));
        }
    }

    public static void tick(Minecraft mc,Spec spec,Snapshot server,int age,long now){var r=current;if(r==null||!matches(spec)||mc.player==null||server==null||!spec.id().equals(server.id())||now==r.lastTick)return;r.lastTick=now;r.server=server;var c=r.cycle;
        keys(mc,false,false);boolean overview=r.spec.superHash()==WELL_ITEM&&c.ordinal==0&&c.start>=0&&now-c.start>=340&&c.terminal<0;
        if(!overview&&mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        if(Double.isNaN(r.initialX)){r.initialX=server.x();r.initialZ=server.z();r.baseYaw=mc.player.getYRot();}
        if(r.phase==1){
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if(r.recharge<0){mc.player.connection.sendCommand("d2motionfeedback recharge");r.recharge=now;input(r,"existing_fixture_recharge_after_actual_natural_release_and_quiet",now);return;}
            if(now-r.recharge>=3&&server.superCharge()==FistsRules.CHARGE&&server.actualRoamingState()==null&&NativeRoamingSuperClient.state(mc.player)==null){r.cycle=new Cycle(1);r.cycles.add(r.cycle);r.phase=2;c=r.cycle;}else return;
        }
        if(c.request<0){
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            var expected=bodyExpected(spec);var body=server.body();var client=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;
            if(age<6||body==null||client==null||client.superType()!=expected.choice()||body.selectedInventory()!=spec.superHash()||server.superCharge()!=FistsRules.CHARGE||!server.grounded()||!mc.player.onGround())return;
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));c.request=now;input(r,"normal_paid_slot3_request",now);return;
        }
        var state=NativeRoamingSuperClient.state(mc.player);var authoritative=server.actualRoamingState();var accepted=server.body()==null?null:server.body().accepted();
        if(accepted!=null&&accepted.owner()==mc.player.getId()&&accepted.action()==bodyExpected(spec).action()&&server.body().chargeNow()<server.body().chargeBefore()){
            if(c.parent==0)c.parent=accepted.identity();require(r,c.parent==accepted.identity(),"actual_paid_body_parent_differs_from_source_parent_cycle"+c.ordinal);c.paid=true;
        }
        boolean paid=state!=null&&state.castId()==c.parent&&state.inventoryHash()==spec.superHash()&&authoritative!=null&&authoritative.castIdentity()==c.parent&&authoritative.inventoryHash()==spec.superHash();
        if(paid){
            c.seenPaidState=true;
            if(c.firstPaidAuthorityTick<0){c.firstPaidAuthorityTick=server.tick();c.firstPaidClientTick=now;c.firstPaidAuthorityRemaining=authoritative.remainingTicks();}
            var actualPosition=new Vec3(server.x(),server.y(),server.z());if(c.firstPaidPosition==null)c.firstPaidPosition=actualPosition;c.maximumPaidTravel=Math.max(c.maximumPaidTravel,actualPosition.distanceTo(c.firstPaidPosition));
            c.maximumRemaining=Math.max(c.maximumRemaining,authoritative.remainingTicks());
            // Both values come from one actual server snapshot; zero remaining
            // cannot recover an expired Cast.until after its clamp to zero.
            if(c.deadline<0&&authoritative.remainingTicks()>0){c.deadlineAuthorityTick=server.tick();c.deadlineAuthorityRemaining=authoritative.remainingTicks();c.deadline=c.deadlineAuthorityTick+c.deadlineAuthorityRemaining;}
            int elapsed=c.start<0?-1:(int)(server.tick()-c.start);boolean fp=c.ordinal==0?elapsed>=120&&elapsed<170:elapsed>=70&&elapsed<100;
            mc.options.setCameraType(fp?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_BACK);
            if(spec.superHash()==SONG_ITEM&&(c.ordinal==0&&elapsed>=350&&elapsed<375
                    ||c.ordinal==1&&(elapsed>=35&&elapsed<45||elapsed>=60&&elapsed<70)))
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            if(overview&&server.cameraObserver()>=0){
                var observer=mc.level.getEntity(server.cameraObserver());
                if(observer!=null){mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);}
            }
            boolean moving=c.ordinal==0&&(elapsed>=60&&elapsed<90||elapsed>=180&&elapsed<210||elapsed>=260&&elapsed<290);
            keys(mc,moving, c.ordinal==0&&elapsed>=210&&elapsed<240);
            if(spec.superHash()==SONG_ITEM){
                mc.options.keyShift.setDown(c.ordinal==0&&elapsed>=320&&elapsed<340||c.ordinal==1&&elapsed>=61&&elapsed<68);
                if(c.ordinal==1&&!r.diamondRequested&&elapsed>=20){
                    mc.player.connection.sendCommand("item replace entity @s armor.chest with minecraft:diamond_chestplate");
                    r.diamondRequested=true;input(r,"fixture_equipment_swap_diamond_chest",now);
                }
                if(c.ordinal==1&&!r.goldRequested&&elapsed>=60){
                    mc.player.connection.sendCommand("item replace entity @s armor.chest with minecraft:golden_chestplate");
                    r.goldRequested=true;input(r,"fixture_equipment_swap_gold_chest",now);
                }
            }
            float yaw=r.baseYaw+(elapsed>=180&&elapsed<260?35:elapsed>=260&&elapsed<310?-30:0),pitch=fp?12:15;
            if(spec.superHash()==WELL_ITEM&&c.ordinal==0&&c.anchor!=null&&elapsed>=340){
                Vec3 delta=c.anchor.add(0,.1,0).subtract(mc.player.getEyePosition());
                yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
                pitch=(float)-Math.toDegrees(Math.atan2(delta.y,Math.hypot(delta.x,delta.z)));
            }
            mc.player.setYRot(yaw);mc.player.setXRot(pitch);
            if(spec.superHash()==SONG_ITEM&&!r.songReplayRequested&&c.ordinal==0&&c.firstDraw>=0&&now-c.firstDraw>=350){
                com.atlanticpho.destiny2mod.client.render.NativeSolarDrawReplay.request(mc.player.getUUID(),false,"80A5A64E",output.resolve("song-actual-draw"));r.songReplayRequested=true;
            }
            if(spec.superHash()==WELL_ITEM&&!r.wellReplayRequested&&c.ordinal==0&&elapsed>=360){
                com.atlanticpho.destiny2mod.client.render.NativeSolarDrawReplay.request(mc.player.getUUID(),false,"80C2F796",output.resolve("well-actual-draw"));r.wellReplayRequested=true;
            }
            c.yawMin=Math.min(c.yawMin,yaw);c.yawMax=Math.max(c.yawMax,yaw);
            if(c.ordinal==1&&spec.superHash()==SONG_ITEM){
                if(c.primaryTP<0&&elapsed>=45){NetworkHandler.sendToServer(new AbilityRequestPacket(2));c.primaryTP=now;input(r,"normal_Song_primary_slot2_TP",now);}
                if(c.primaryFP<0&&elapsed>=80){NetworkHandler.sendToServer(new AbilityRequestPacket(2));c.primaryFP=now;input(r,"normal_Song_primary_slot2_FP",now);}
            }
            if(c.ordinal==1&&c.cancel<0&&elapsed>=110){NetworkHandler.sendToServer(new AbilityRequestPacket(3));c.cancel=now;input(r,"normal_same_parent_slot3_cancel",now);}
        }
        if(server.tick()!=c.lastAuthority&&(c.authority.size()<4||server.tick()%40==0)&&c.authority.size()<28){c.lastAuthority=server.tick();var row=new JsonObject();row.addProperty("server_tick",server.tick());row.addProperty("paid_parent",c.parent);row.add("actual_roaming",JSON.toJsonTree(authoritative));row.addProperty("client_same_parent",state!=null&&state.castId()==c.parent);row.addProperty("position_x",server.x());row.addProperty("position_y",server.y());row.addProperty("position_z",server.z());row.addProperty("camera",mc.options.getCameraType().name());c.authority.add(row);}
        boolean released=c.parent>0&&(authoritative==null||authoritative.castIdentity()!=c.parent)&&(state==null||state.castId()!=c.parent);
        if(released&&c.seenPaidState&&c.released<0){c.released=now;input(r,"actual_server_client_parent_released",now);}
        if(c.released>=0&&c.terminal>=0&&c.quietFrames>=3&&c.quietTicks>=2&&now-c.released>=12){
            if(c.ordinal==0){require(r,c.cancel<0,"natural_cycle_was_canceled");require(r,c.deadline>=0&&c.terminalPublished==c.deadline,"natural_parent_terminal_publication_differs_from_actual_deadline");r.phase=1;}
            else r.ready=true;
        }
    }

    private static Object latestReceipt(){try{var method=((Class<?>)sourceClass("NativeSolarFrameReceipt")).getDeclaredMethod("latest");method.setAccessible(true);return method.invoke(null);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
    private static boolean actualWellRasterFrameRows(Run r,long frame,long serial,Map<String,Long> commands,JsonArray rows){
        if(commands.isEmpty())return false;
        var samples=sourceMap("NativeSolarMcLightRenderer","actualRasterFrameRows");
        boolean both=commands.keySet().containsAll(WELL_RASTER_LIGHT_MATERIALS);
        for(var entry:commands.entrySet()){
            String material=entry.getKey();Object sample=samples.get(material);
            boolean joined=sample!=null&&number(sample,"actualPoseFrame")==frame
                    &&number(sample,"actualReceiptSerial")==serial&&material.equals(field(sample,"material"));
            require(r,joined,"Well_light_raster_has_no_same_frame_bound_CB13_row4_"+material);
            if(!joined){both=false;continue;}
            float[] row=(float[])field(sample,"actualPixelFrameRow4");int[] bits=row==null?new int[0]:new int[row.length];
            for(int i=0;i<bits.length;i++)bits[i]=Float.floatToRawIntBits(row[i]);
            boolean original=Arrays.equals(bits,new int[]{0x3F800000,0x3F800000,0,0x3F800000});
            boolean same=(boolean)field(sample,"sameFrameRow4"),count=number(sample,"actualDrawCommands")==entry.getValue();
            require(r,original,"Well_actual_bound_CB13_row4_differs_from_source_"+material);
            require(r,same,"Well_light_raster_row4_changed_within_completed_frame_"+material);
            require(r,count,"Well_light_raster_row4_count_differs_from_completed_submissions_"+material);
            long roughPolicy=number(sample,"actualRoughPolicyCommands"),boundRough=number(sample,"actualRoughNormalBoundCommands"),roughTexture=number(sample,"actualMcRoughNormalTexture");
            boolean sameRough=(boolean)field(sample,"sameFrameRoughNormalTexture");
            boolean rough=roughPolicy>0&&roughPolicy<=entry.getValue()&&boundRough==roughPolicy&&roughTexture>0&&sameRough
                    &&field(sample,"actualPixelNormalTextures") instanceof java.util.Set<?> textures&&textures.contains((int)roughTexture);
            require(r,rough,"Well_actual_raster_has_no_bound_existing_MC_rough_surface_"+material);
            both&=original&&same&&count&&rough;
            var actual=JSON.toJsonTree(sample).getAsJsonObject();actual.add("actual_pixel_frame_row4_bits",JSON.toJsonTree(bits));rows.add(actual);
        }
        return both;
    }
    /** Existing Session.finishFrame RETURN only. All methods below inspect
     * returned receipt data or already published runtime fields. */
    public static void frameCompleted(){var r=current;var mc=Minecraft.getInstance();if(r==null||mc.player==null||mc.level==null||IrisShadowPass.active()||r.cycle.parent<=0)return;var c=r.cycle;
        try{
            Object receipt=latestReceipt();if(receipt==null)return;long serial=number(receipt,"serial"),tick=number(receipt,"gameTick"),frame=GuardianPoseSockets.frame();
            if(serial<=r.lastSerial||tick!=mc.level.getGameTime())return;r.lastSerial=serial;
            String sourceMaterial=r.spec.superHash()==SONG_ITEM?"80A5A64E":"80C3BF53";
            long sourceCommands=0,primaryCommands=0,lightCommands=0,wellProjectionCommands=0,wellFlareCommands=0,wellParticleCommands=0;String sourceDomain="";var completed=new JsonArray();var lightMaterials=new LinkedHashSet<String>();var lightRasterCommands=new LinkedHashMap<String,Long>();
            for(Object submission:(List<?>)field(receipt,"submissions")){
                String material=(String)field(submission,"material"),domain=(String)field(submission,"domain");long commands=number(submission,"commands");
                if(commands<=0||number(submission,"elements")<=0)continue;
                if(WELL_CONTINUOUS_MATERIALS.contains(material)||WELL_RESTORED_FIELD_MATERIALS.contains(material))wellParticleCommands+=commands;
                if(material.equals(sourceMaterial)||material.equals("80C301C6")&&domain.startsWith("song_primary_")||WELL_LIGHT_MATERIALS.contains(material)||WELL_CONTINUOUS_MATERIALS.contains(material)||material.equals("80C2F796")||material.equals("80C2F791")){var draw=new JsonObject();draw.addProperty("domain",domain);draw.addProperty("material",material);draw.addProperty("stage",(String)field(submission,"stage"));draw.addProperty("commands",commands);draw.addProperty("elements",number(submission,"elements"));completed.add(draw);}
                if(WELL_CONTINUOUS_MATERIALS.contains(material)&&field(submission,"stage").equals("Raster")){c.actualWellContinuousMaterials.add(material);if(c.deploy>=0&&tick-c.deploy>520)c.lateWellContinuousMaterials.add(material);}
                if(WELL_RESTORED_FIELD_MATERIALS.contains(material)&&field(submission,"stage").equals("Raster")){c.actualWellRestoredMaterials.add(material);if(c.deploy>=0&&tick-c.deploy>520)c.lateWellRestoredMaterials.add(material);var draw=new JsonObject();draw.addProperty("domain",domain);draw.addProperty("material",material);draw.addProperty("stage","Raster");draw.addProperty("commands",commands);draw.addProperty("elements",number(submission,"elements"));completed.add(draw);}
                if(material.equals(sourceMaterial)){sourceCommands+=commands;sourceDomain=domain;}
                if(material.equals("80C301C6")&&domain.startsWith("song_primary_"))primaryCommands+=commands;
                if(WELL_LIGHT_MATERIALS.contains(material)){lightCommands+=commands;lightMaterials.add(material);}
                if(r.spec.superHash()==WELL_ITEM&&WELL_RASTER_LIGHT_MATERIALS.contains(material)&&field(submission,"stage").equals("Raster")){
                    require(r,domain.equals("light_raster"),"Well_light_raster_row4_submission_domain_differs_"+material);
                    if(domain.equals("light_raster"))lightRasterCommands.merge(material,commands,Long::sum);
                }
                if(material.equals("80C2F796")){wellProjectionCommands+=commands;require(r,domain.equals("well_persistent_field_projection"),"Well_actual_field_projection_domain_differs");}
                if(material.equals("80C2F791")){wellFlareCommands+=commands;require(r,domain.equals("well_persistent_field_flare"),"Well_actual_field_flare_domain_differs");}
            }
            var actualLightRasterRows=new JsonArray();
            boolean actualLightRasterRowsClosed=r.spec.superHash()==WELL_ITEM&&actualWellRasterFrameRows(r,frame,serial,lightRasterCommands,actualLightRasterRows);
            Object source=r.spec.superHash()==SONG_ITEM?owned(sourceMap("NativeSongOfFlamePresentation","CASTS"),mc.player.getId(),c.parent):c.field>0?owned(sourceMap("NativeWellOfRadianceParticles","CASTS"),mc.player.getId(),c.field):null;
            boolean sourcePresent=source!=null,fieldPresent=false,twoOwnedLights=false;double sourceSeconds=Double.NaN;var lightObjects=new JsonArray();Object actualProjection=null;
            if(source!=null){
                c.sourceObjects.add(source);require(r,c.sourceObjects.size()==1,"persistent_source_owner_recreated_inside_paid_parent_cycle"+c.ordinal);
                sourceSeconds=((Number)field(source,"simulationTime")).doubleValue();
                if(r.spec.superHash()==SONG_ITEM){Object phase=field(source,"phase");long remaining=number(phase,"remaining");require(r,remaining<=c.lastRemaining,"Song_short30359_clock_restarted");c.lastRemaining=remaining;c.shortNaturalEnd|=(boolean)field(phase,"stopped")&&remaining==0;require(r,field(source,"owner")==mc.player,"Song_surface_owner_differs");}
                else{Object persistent=field(source,"persistent");if(persistent!=null){c.persistentObjects.add(persistent);require(r,c.persistentObjects.size()==1,"Well_persistent_actor_recreated_inside_field");require(r,field(persistent,"cast")==source,"Well_persistent_source_not_owned_by_actual_field");Object auxiliary=field(persistent,"auxiliary");require(r,field(auxiliary,"phase")==persistent,"Well_light_auxiliary_not_owned_by_actual_persistent_source");var lights=(Map<?,?>)field(auxiliary,"lights");twoOwnedLights=true;
                        require(r,((Number)field(persistent,"fieldHealth")).floatValue()==c.actualFieldHealth&&((Number)field(persistent,"fieldMaxHealth")).floatValue()==c.actualFieldMaxHealth,"Well_source_vitality_differs_from_actual_DEPLOY");
                        Object named=field(persistent,"actualNamedSnapshot");
                        if(named!=null&&number(persistent,"actualNamedFrame")==frame&&number(persistent,"actualNamedReceiptSerial")==serial){
                            byte[] raw=(byte[])field(named,"raw");float deficit=(c.actualFieldMaxHealth-c.actualFieldHealth)/c.actualFieldMaxHealth;
                            for(float value:namedRow(raw,0x862F5E31))require(r,value==deficit,"Well_actual_core_vitality_does_not_follow_original_flags3");
                            for(float value:namedRow(raw,0xDC44E70B))require(r,value==0,"Well_actual_field_actor_was_treated_as_local_player");
                            for(int key:new int[]{0xEC8490C7,0x414428AF,0xE729F6E8})namedRow(raw,key);
                            Object graph=field(persistent,"fieldGraph");require(r,number(graph,"actualFieldEvent")==c.field,"Well_retained_graph_is_not_owned_by_this_field");
                            Object currentValue=field(graph,"current");
                            int[] sourceBits={((Number)field(currentValue,"xBits")).intValue(),((Number)field(currentValue,"yBits")).intValue(),((Number)field(currentValue,"zBits")).intValue(),((Number)field(currentValue,"wBits")).intValue()};
                            var retained=namedRow(raw,0x658992DF);for(int k=0;k<4;k++)require(r,Float.floatToRawIntBits(retained[k])==sourceBits[k],"Well_actual_658_query_does_not_match_own_source_graph");
                            Object gateValue=field(graph,"currentGate");
                            int[] gateBits={((Number)field(gateValue,"xBits")).intValue(),((Number)field(gateValue,"yBits")).intValue(),((Number)field(gateValue,"zBits")).intValue(),((Number)field(gateValue,"wBits")).intValue()};
                            var gate=namedRow(raw,0xC7C7DE6D);for(int k=0;k<4;k++)require(r,Float.floatToRawIntBits(gate[k])==gateBits[k],"Well_actual_C7_gate_does_not_match_own_source_graph");
                            c.actualWellNamedFrames++;
                        }
                        for(int work:List.of(6,7)){Object light=lights.get(work);if(light==null){twoOwnedLights=false;continue;}Object definition=field(light,"source");boolean allocated=(boolean)field(light,"allocated"),visible=(boolean)field(light,"visible");twoOwnedLights&=allocated&&visible&&field(light,"state")!=null&&number(definition,"sequence")==0x80C3BFE2&&number(definition,"workIndex")==work;var l=new JsonObject();l.addProperty("source_work",work);l.addProperty("actual_source_light_object",System.identityHashCode(light));l.addProperty("actual_handle",number(light,"handle"));l.addProperty("allocated",allocated);l.addProperty("visible",visible);lightObjects.add(l);}
                        actualProjection=field(persistent,"projectionStamp");
                        Object flare=field(persistent,"fieldFlare");
                        if(flare!=null){c.flareObjects.add(flare);require(r,c.flareObjects.size()==1&&field(flare,"owner")==persistent
                                &&number(flare,"sequence")==0x80C3BFE2&&number(flare,"work")==8&&number(flare,"material")==0x80C2F791,
                                "Well_field_flare_recreated_or_left_original_Work8");}
                        if(actualProjection!=null){c.projectionObjects.add(actualProjection);require(r,c.projectionObjects.size()==1,"Well_projection_actor_recreated_inside_actual_field");
                            require(r,field(actualProjection,"owner")==persistent&&number(actualProjection,"fieldEvent")==c.field
                                    &&number(actualProjection,"sequence")==0x80C3BFE2&&number(actualProjection,"work")==9
                                    &&number(actualProjection,"resource")==0x80C2F797&&number(actualProjection,"material")==0x80C2F796,
                                    "Well_projection_stamp_left_original_Work9_or_actual_field");}
                    }if(c.anchor!=null){Vec3 origin=(Vec3)field(field(source,"space"),"origin");c.sourceAnchorError=Math.max(c.sourceAnchorError,origin.distanceTo(c.anchor));}}
            }
            if(r.spec.superHash()==WELL_ITEM&&c.field>0)for(var event:GuardianElementEffects.nativeEvents())if(event.ownerId()==mc.player.getId()&&event.eventId()==c.field&&event.inventoryHash()==WELL_ITEM&&event.phase().equals("field_start")){
                fieldPresent=true;if(c.anchor!=null){c.anchorError=Math.max(c.anchorError,event.position().distanceTo(c.anchor));c.maximumOwnerDistance=Math.max(c.maximumOwnerDistance,mc.player.position().distanceTo(c.anchor));}
            }
            boolean fp=mc.getCameraEntity()==mc.player&&mc.options.getCameraType().isFirstPerson();
            if(r.spec.superHash()==SONG_ITEM&&sourceCommands>0){
                int capturedVertices=0;boolean actualBase=false;
                for(var entry:sourceMap("NativeSolarMcMeshCapture","surfaces").entrySet()){
                    Object key=entry.getKey(),surface=entry.getValue();
                    if(!mc.player.getUUID().equals(field(key,"actor"))||!field(key,"view").toString().equals(fp?"FIRST_PERSON":"THIRD_PERSON")
                            ||number(surface,"frame")!=frame||field(surface,"level")!=mc.level)continue;
                    capturedVertices=((List<?>)field(surface,"vertices")).size();actualBase=(boolean)field(surface,"actualBase");
                }
                require(r,capturedVertices>0,"Song_completed_surface_has_no_same_frame_actual_capture");
                Object placement=((Object[])field(sourceClass("NativeSongOfFlamePaidBodySurface"),"actualSurfaceDraws"))[fp?1:0];
                boolean samePlacement=placement!=null&&number(placement,"actualPoseFrame")==frame
                        &&number(placement,"actualReceiptSerial")==serial&&mc.player.getUUID().equals(field(placement,"actualOwner"));
                require(r,samePlacement,"Song_completed_surface_has_no_same_draw_root_translation");
                if(samePlacement){
                    double error=((Number)field(placement,"maximumSourceReconstructionError")).doubleValue();
                    require(r,Double.isFinite(error)&&error<=.001,"Song_root_translation_changed_world_geometry");
                    require(r,number(placement,"uploadedVertexCount")==capturedVertices/4*6,"Song_root_translation_upload_differs_from_actual_capture");
                    require(r,number(placement,"actualDrawCommands")==sourceCommands,"Song_actual_bind_draw_commands_do_not_match_completed_submissions");
                    require(r,number(placement,"actualBindVertices")+number(placement,"actualLegacyVertices")==number(placement,"uploadedVertexCount"),"Song_bind_geometry_coverage_is_incomplete");
                    if(!fp)require(r,number(placement,"actualBindVertices")>0,"Song_TP_common_bind_geometry_was_not_captured");
                    long uvVertices=number(placement,"actualUvSurfaceVertices"),uvCommands=number(placement,"actualUvSurfaceCommands");
                    require(r,uvVertices>=0&&uvVertices<=number(placement,"actualBindVertices"),"Song_actual_UV_vertices_exceed_bind_geometry");
                    require(r,uvCommands>=0&&uvCommands<=number(placement,"actualDrawCommands"),"Song_actual_UV_commands_exceed_completed_draws");
                    float actualGate=ownerRow(placement,0xDC44E70B)[0]*((Number)field(placement,"actualViewPerspectiveClass")).floatValue();
                    if(actualGate>=1&&number(placement,"actualBindVertices")>0){
                        require(r,uvVertices>0&&uvCommands>0,"Song_actual_local_g1_bind_draw_has_no_UV_surface");
                        if(uvVertices>0&&uvCommands>0){if(fp)c.actualUvFPFrames++;else c.actualUvTPFrames++;}
                    }
                    c.maximumSongSourceReconstructionError=Math.max(c.maximumSongSourceReconstructionError,error);c.actualSongPlacementFrames++;
                    var found=(Map<?,?>)field(placement,"actualQueryFound");
                    require(r,List.of("6A1BA590","A7A7FE43","B2EBA402","DC44E70B").stream().allMatch(k->Boolean.TRUE.equals(found.get(k))),"Song_actual_owner_parent_rows_not_found");
                    require(r,((Number)field(placement,"actualViewPerspectiveClass")).floatValue()==1f,"Song_actual_perspective_View1_y_missing");
                    Vec3 velocity=(Vec3)field(placement,"actualLinearVelocitySource");
                    require(r,Double.isFinite(velocity.lengthSqr()),"Song_actual_owner_velocity_not_finite");
                    if(velocity.lengthSqr()>1e-6)c.actualMovingFrames++;
                    if((boolean)field(placement,"actualCrouching"))c.actualCrouchingFrames++;
                    validateOwnerRows(r,placement);
                    c.actualChestItems.add(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem()).toString());
                }
                if(!fp){require(r,actualBase,"Song_TP_surface_was_not_actual_base_consumer");if(actualBase)c.actualBaseTPFrames++;c.maximumCapturedTPVertices=Math.max(c.maximumCapturedTPVertices,capturedVertices);}
                if(c.capturedSurfaces.size()<16&&(c.capturedSurfaces.isEmpty()||tick%40==0)){
                    var captured=new JsonObject();captured.addProperty("actual_frame",frame);captured.addProperty("completed_receipt",serial);
                    captured.addProperty("game_tick",tick);captured.addProperty("first_person",fp);captured.addProperty("actual_base_consumer",actualBase);
                    captured.addProperty("captured_vertices",capturedVertices);c.capturedSurfaces.add(captured);
                    if(samePlacement){captured.add("actual_completed_surface_placement",JSON.toJsonTree(placement));captured.addProperty("actual_uv_surface_vertices",number(placement,"actualUvSurfaceVertices"));captured.addProperty("actual_uv_surface_commands",number(placement,"actualUvSurfaceCommands"));captured.addProperty("actual_bind_model_position_vertices",number(placement,"actualBindVertices")-number(placement,"actualUvSurfaceVertices"));}
                }
            }
            if(sourceCommands>0){
                require(r,sourcePresent,"completed_persistent_material_has_no_actual_owner");if(c.firstDraw<0)c.firstDraw=tick;c.lastDraw=tick;c.drawFrames++;if(fp)c.fpFrames++;else c.tpFrames++;
                if(r.spec.superHash()==SONG_ITEM){require(r,sourceDomain.equals(fp?"song_paid_owner_first_person_colour_mc_adapter":"song_paid_owner_body_colour_mc_adapter"),"Song_actual_surface_domain_differs");if(primaryCommands>0){if(fp)c.overlapFP++;else c.overlapTP++;}}
                else require(r,fieldPresent&&c.persistentObjects.size()==1,"Well_completed_persistent_material_not_joined_to_actual_field");
            }
            if(r.spec.superHash()==WELL_ITEM&&twoOwnedLights&&fieldPresent&&lightMaterials.containsAll(WELL_LIGHT_MATERIALS)){
                c.lightFrames++;if(c.deploy>=0&&tick-c.deploy>520)c.lateLightFrames++;
                if(actualLightRasterRowsClosed){c.actualWellRasterRow4Frames++;if(c.deploy>=0&&tick-c.deploy>520)c.lateWellRasterRow4Frames++;}
            }
            if(r.spec.superHash()==WELL_ITEM&&wellProjectionCommands>0){
                require(r,fieldPresent&&sourcePresent&&c.persistentObjects.size()==1,"Well_projection_draw_not_owned_by_actual_deployed_field");
                require(r,wellProjectionCommands==1,"Well_same_field_projection_drawn_more_than_once");
                boolean sameDraw=actualProjection!=null&&number(actualProjection,"actualDrawFrame")==frame
                        &&number(actualProjection,"actualDrawReceiptSerial")==serial&&number(actualProjection,"actualUploadedVertices")==36;
                require(r,sameDraw,"Well_completed_projection_has_no_same_draw_stamp");
                if(sameDraw){
                    double remaining=((Number)field(actualProjection,"actualRemainingSeconds")).doubleValue();
                    require(r,Double.isFinite(remaining)&&remaining>=0&&remaining<=30.1,"Well_actual_remaining_time_input_invalid");
                    if(c.projectionDraws.size()<24&&tick!=c.lastProjectionEvidenceTick&&(c.projectionDraws.size()<2||tick%40==0||remaining<.11)){
                        var draw=new JsonObject();draw.addProperty("actual_pose_frame",frame);draw.addProperty("completed_receipt_serial",serial);draw.addProperty("game_tick",tick);
                        draw.addProperty("actual_stamp_object",System.identityHashCode(actualProjection));draw.addProperty("actual_field",c.field);
                        draw.addProperty("actual_remaining_seconds_47_1",remaining);draw.addProperty("actual_uploaded_vertices",36);
                        draw.addProperty("actual_camera_inside",(boolean)field(actualProjection,"actualCameraInside"));draw.addProperty("actual_pass_override",number(actualProjection,"actualPassOverride"));
                        for(String name:List.of("actualEc84","actualFactionRelationship","actualOpacity","actualFrameExposure","actualEmissiveScale","actualNear","actualFar"))draw.addProperty(name,((Number)field(actualProjection,name)).doubleValue());
                        draw.add("source_position",JSON.toJsonTree(field(actualProjection,"position")));draw.add("source_quaternion",JSON.toJsonTree(field(actualProjection,"quaternion")));
                        c.projectionDraws.add(draw);c.lastProjectionEvidenceTick=tick;
                    }
                }
                c.wellProjectionFrames++;if(c.deploy>=0&&tick-c.deploy>520)c.lateWellProjectionFrames++;
            }
            if(r.spec.superHash()==WELL_ITEM&&wellFlareCommands>0){
                require(r,fieldPresent&&sourcePresent&&c.flareObjects.size()==1,"Well_completed_flare_has_no_actual_field_Work8");
                c.wellFlareFrames++;if(c.deploy>=0&&tick-c.deploy>520)c.lateWellFlareFrames++;
            }
            boolean quiet=c.terminal>=0&&c.released>=0&&!sourcePresent&&!fieldPresent&&sourceCommands==0&&primaryCommands==0&&lightCommands==0&&wellProjectionCommands==0&&wellFlareCommands==0&&wellParticleCommands==0;
            if(quiet&&r.spec.superHash()==WELL_ITEM&&!c.persistentObjects.isEmpty()){boolean closed=true;for(Object old:c.persistentObjects){closed&=(boolean)field(old,"destroyed");for(Object light:((Map<?,?>)field(field(old,"auxiliary"),"lights")).values())closed&=!(boolean)field(light,"allocated");}c.actualLightsClosed=closed;quiet&=closed;}
            if(quiet&&r.spec.superHash()==WELL_ITEM){boolean closed=!c.projectionObjects.isEmpty();for(Object old:c.projectionObjects)closed&=(boolean)field(old,"destroyed");c.actualProjectionClosed=closed;quiet&=closed;}
            if(quiet&&r.spec.superHash()==WELL_ITEM){boolean closed=!c.flareObjects.isEmpty();for(Object old:c.flareObjects)closed&=(boolean)field(old,"destroyed")&&!(boolean)field(old,"allocated");c.actualFlareClosed=closed;quiet&=closed;}
            if(quiet){c.quietFrames++;if(tick!=c.lastQuietTick){c.quietTicks++;c.lastQuietTick=tick;}}else{c.quietFrames=c.quietTicks=0;c.lastQuietTick=-1;}
            boolean firstOverlap=primaryCommands>0&&(fp?c.overlapFP<=2:c.overlapTP<=2);
            if(c.frames.size()<36&&(c.frames.size()<4||tick%40==0&&tick!=c.lastEvidenceTick||firstOverlap||quiet&&c.quietTicks<=2&&tick!=c.lastEvidenceTick)){
                var row=new JsonObject();row.addProperty("actual_pose_frame",frame);row.addProperty("completed_receipt_serial",serial);row.addProperty("completed_game_tick",tick);row.addProperty("actual_field_age_ticks",c.deploy<0?-1:tick-c.deploy);row.addProperty("actual_paid_parent",c.parent);row.addProperty("actual_field",c.field);row.addProperty("source_owner_object",source==null?0:System.identityHashCode(source));row.addProperty("actual_source_seconds",Double.isFinite(sourceSeconds)?sourceSeconds:-1);row.addProperty("actual_source_owner_present",sourcePresent);row.addProperty("actual_field_present",fieldPresent);row.addProperty("first_person",fp);row.addProperty("actual_source_commands",sourceCommands);row.addProperty("actual_primary_commands",primaryCommands);row.addProperty("quiet_frames",c.quietFrames);row.addProperty("quiet_game_ticks",c.quietTicks);row.addProperty("two_actual_owned_BFE2_lights",twoOwnedLights);row.add("actual_Well_light_objects",lightObjects);row.add("completed_submissions",completed);if(r.spec.superHash()==WELL_ITEM)row.add("actual_Well_raster_bound_frame_rows",actualLightRasterRows.deepCopy());c.frames.add(row);c.lastEvidenceTick=tick;
            }
            if(!r.naturalPhoto&&c.ordinal==0&&c.lastDraw-c.firstDraw>=(r.spec.superHash()==SONG_ITEM?350:520)&&sourceCommands>0&&!fp){r.naturalPhoto=true;r.photoFrame=frame;r.photoKey=r.spec.id()+"-late-natural-TP";}
            if(r.spec.superHash()==SONG_ITEM&&sourceCommands>0&&!fp){
                var chest=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem()).toString();
                if(c.ordinal==0&&!r.crouchPhoto&&tick-c.start>=325&&mc.player.isCrouching()){r.crouchPhoto=true;r.photoFrame=frame;r.photoKey=r.spec.id()+"-actual-crouch-iron-TP";}
                if(c.ordinal==1&&!r.diamondPhoto&&primaryCommands==0&&tick-c.start>=28&&chest.equals("minecraft:diamond_chestplate")&&mc.options.getCameraType()==CameraType.THIRD_PERSON_BACK){r.diamondPhoto=true;r.photoFrame=frame;r.photoKey=r.spec.id()+"-actual-diamond-chest-TP";}
                if(c.ordinal==1&&!r.diamondFrontPhoto&&primaryCommands==0&&tick-c.start>=35&&chest.equals("minecraft:diamond_chestplate")&&mc.options.getCameraType()==CameraType.THIRD_PERSON_FRONT){r.diamondFrontPhoto=true;r.photoFrame=frame;r.photoKey=r.spec.id()+"-actual-diamond-chest-front-TP";}
                if(c.ordinal==1&&!r.goldPhoto&&primaryCommands==0&&chest.equals("minecraft:golden_chestplate")){r.goldPhoto=true;r.photoFrame=frame;r.photoKey=r.spec.id()+"-actual-gold-chest-TP";}
            }
            if(!r.cancelPhoto&&c.ordinal==1&&sourceCommands>0&&(r.spec.superHash()!=SONG_ITEM||primaryCommands>0&&fp)){r.cancelPhoto=true;r.photoFrame=frame;r.photoKey=r.spec.id()+(r.spec.superHash()==SONG_ITEM?"-actual-primary-FP":"-new-paid-field-before-cancel");}
            if(r.photoFrame==frame&&r.photoKey!=null){var row=new JsonObject();row.addProperty("actual_pose_frame",frame);row.addProperty("completed_receipt_serial",serial);row.addProperty("completed_game_tick",tick);row.addProperty("actual_field_age_ticks",c.deploy<0?-1:tick-c.deploy);row.addProperty("actual_paid_parent",c.parent);row.addProperty("actual_field",c.field);row.addProperty("cycle",c.ordinal);row.addProperty("first_person",fp);row.add("actual_Well_light_objects",lightObjects.deepCopy());row.add("completed_submissions",completed.deepCopy());if(r.spec.superHash()==WELL_ITEM)row.add("actual_Well_raster_bound_frame_rows",actualLightRasterRows.deepCopy());r.photoJoin=row;}
            if(r.photoFrame==frame&&r.photoJoin!=null){
                r.photoJoin.addProperty("actual_camera_entity",mc.getCameraEntity()==null?-1:mc.getCameraEntity().getId());
                r.photoJoin.addProperty("actual_camera_type",mc.options.getCameraType().name());
                if(r.spec.superHash()==WELL_ITEM)require(r,actualLightRasterRowsClosed,"Well_photograph_has_no_two_same_frame_bound_Frame_row4_receipts");
                if(r.spec.superHash()==SONG_ITEM){
                    r.photoJoin.addProperty("actual_chest_item",net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem()).toString());
                    Object placement=((Object[])field(sourceClass("NativeSongOfFlamePaidBodySurface"),"actualSurfaceDraws"))[fp?1:0];r.photoJoin.add("actual_owner_sample",JSON.toJsonTree(placement));
                    if(placement!=null&&number(placement,"actualPoseFrame")==frame&&number(placement,"actualReceiptSerial")==serial){r.photoJoin.addProperty("actual_uv_surface_vertices",number(placement,"actualUvSurfaceVertices"));r.photoJoin.addProperty("actual_uv_surface_commands",number(placement,"actualUvSurfaceCommands"));r.photoJoin.addProperty("actual_bind_model_position_vertices",number(placement,"actualBindVertices")-number(placement,"actualUvSurfaceVertices"));}
                }
            }
        }catch(RuntimeException e){r.failures.add("actual_persistent_frame_read_failed: "+e);}
    }
    public static String frameCaptureKey(){var r=current;if(r==null||r.photoKey==null||r.photoFrame!=GuardianPoseSockets.frame()||r.photoJoin==null)return null;String key=r.photoKey;r.photoKey=null;var row=r.photoJoin.deepCopy();row.addProperty("key",key);r.photos.add(row);return key;}
    public static boolean ready(){return current!=null&&current.ready;}
    public static JsonObject finish(Spec spec){var r=current;var out=new JsonObject();out.addProperty("handled",r!=null&&matches(spec));if(r==null||!matches(spec))return out;
        require(r,r.cycles.size()==2&&r.ready,"two_real_paid_natural_and_cancel_cycles_not_completed");
        for(var c:r.cycles){
            require(r,c.paid&&c.parent>0&&c.normalEnd&&!c.interruptStop,"actual_paid_normal_terminal_missing_cycle"+c.ordinal);
            require(r,c.startPacketDelivered>=0&&c.startPacketOwner>=0&&c.startPacketCast==c.parent&&c.startPacketSource==c.start&&c.startPacketPublished>=c.startPacketSource,"actual_matching_START_packet_missing_cycle"+c.ordinal);
            if(spec.superHash()==WELL_ITEM)require(r,c.deployDelivered>=0&&c.deploy>=c.startPacketPublished,"actual_matching_Well_DEPLOY_packet_missing_cycle"+c.ordinal);
            require(r,c.drawFrames>=3&&c.tpFrames>=2,"persistent_completed_TP_source_frames_missing_cycle"+c.ordinal);
            require(r,c.quietFrames>=3&&c.quietTicks>=2,"actual_terminal_quiet_frames_missing_cycle"+c.ordinal);
            if(c.ordinal==0){
                // Song starts its paid Cast in START; Well creates the deployed
                // Cast in DEPLOY, after the separately witnessed accepted START.
                long lifetimeStart=spec.superHash()==SONG_ITEM?c.startPacketSource:c.deploy;
                require(r,c.deadlineAuthorityTick>=0&&c.deadlineAuthorityRemaining>0&&lifetimeStart>=0&&c.deadline-lifetimeStart==(spec.superHash()==SONG_ITEM?400:600),"full_real_profile_lifetime_not_observed");
                require(r,c.deadline>=0&&c.terminalPublished==c.deadline,"natural_parent_terminal_publication_differs_from_actual_deadline");
                require(r,c.lastDraw-c.firstDraw>=(spec.superHash()==SONG_ITEM?360:560),"persistent_original_material_not_observed_through_late_natural_lifetime");require(r,c.fpFrames>=2&&c.yawMax-c.yawMin>=30,"actual_FP_TP_turning_missing");require(r,c.maximumPaidTravel>=1,"actual_paid_owner_movement_not_observed");}
            else require(r,c.cancel>=0&&c.terminal>=c.cancel,"normal_slot3_cancel_terminal_missing");
            if(spec.superHash()==SONG_ITEM){require(r,c.shortNaturalEnd,"original_short30359_did_not_end_independently");require(r,c.actualUvTPFrames>0&&c.actualUvFPFrames>0,"Song_actual_UV_surface_TP_FP_usage_missing_cycle"+c.ordinal);if(c.ordinal==1)require(r,c.primaryPackets>=2&&c.overlapTP>=1&&c.overlapFP>=1,"real_slot2_primary_and_paid_body_overlap_TP_FP_missing");}
            else require(r,c.field>0&&c.persistentObjects.size()==1&&c.anchorError<1e-6&&c.sourceAnchorError<1e-6&&c.actualLightsClosed,"actual_Well_world_anchor_one_source_or_closed_lights_missing");
            if(spec.superHash()==WELL_ITEM){require(r,c.lightFrames>=2,"actual_same_field_two_Well_raster_and_compute_materials_missing");require(r,c.actualWellRasterRow4Frames>=2,"Well_two_actual_raster_bound_Frame_row4_receipts_missing");require(r,c.wellProjectionFrames>=2,"actual_same_field_Well_box_projection_missing");if(c.ordinal==0){require(r,c.maximumOwnerDistance>=1,"actual_owner_did_not_move_away_from_anchored_Well");require(r,c.lateLightFrames>=2,"actual_two_Well_lights_completed_materials_after_field_age520_missing");require(r,c.lateWellRasterRow4Frames>=2,"Well_actual_raster_Frame_row4_after_field_age520_missing");require(r,c.lateWellProjectionFrames>=2,"actual_Well_box_projection_after_field_age520_missing");}}
        }
        if(r.cycles.size()==2)require(r,r.cycles.get(0).parent!=r.cycles.get(1).parent,"second_payment_reused_first_parent_identity");
        if(spec.superHash()==SONG_ITEM){var requested=new HashSet<String>();for(var photo:r.photos)requested.add(photo.getAsJsonObject().get("key").getAsString());
            for(String suffix:List.of("-late-natural-TP","-actual-crouch-iron-TP","-actual-diamond-chest-TP","-actual-diamond-chest-front-TP","-actual-gold-chest-TP","-actual-primary-FP"))
                require(r,requested.contains(spec.id()+suffix),"Song_actual_photograph_request_missing"+suffix);
        }
        var replayPath=output.resolve(spec.superHash()==SONG_ITEM?"song-actual-draw":"well-actual-draw");
        require(r,Files.isRegularFile(replayPath.resolve("draw.json")),"actual_successful_draw_payload_missing");
        var captureEvidence=new JsonArray();for(var c:r.cycles){
            var row=new JsonObject();row.addProperty("cycle",c.ordinal);row.addProperty("actual_base_TP_frames",c.actualBaseTPFrames);
            row.addProperty("maximum_actual_TP_captured_vertices",c.maximumCapturedTPVertices);row.add("actual_captures",c.capturedSurfaces);captureEvidence.add(row);
            row.addProperty("actual_completed_Song_placement_frames",c.actualSongPlacementFrames);
            row.addProperty("actual_Song_UV_surface_TP_frames",c.actualUvTPFrames);row.addProperty("actual_Song_UV_surface_FP_frames",c.actualUvFPFrames);
            row.addProperty("actual_Well_raster_bound_Frame_row4_frames",c.actualWellRasterRow4Frames);row.addProperty("actual_Well_raster_bound_Frame_row4_frames_after_age520",c.lateWellRasterRow4Frames);
            row.addProperty("maximum_actual_source_reconstruction_error",c.maximumSongSourceReconstructionError);
            row.addProperty("actual_Well_box_projection_frames",c.wellProjectionFrames);row.addProperty("actual_Well_box_projection_frames_after_age520",c.lateWellProjectionFrames);
            row.addProperty("distinct_actual_Well_projection_stamps",c.projectionObjects.size());row.addProperty("actual_Well_projection_closed",c.actualProjectionClosed);row.add("actual_Well_projection_draws",c.projectionDraws);
            row.addProperty("actual_crouching_source_frames",c.actualCrouchingFrames);row.addProperty("actual_moving_source_frames",c.actualMovingFrames);row.add("actual_chest_items",JSON.toJsonTree(c.actualChestItems));
            row.addProperty("actual_Well_flare_frames",c.wellFlareFrames);row.addProperty("actual_Well_flare_frames_after_age520",c.lateWellFlareFrames);row.addProperty("actual_Well_flare_closed",c.actualFlareClosed);row.addProperty("distinct_actual_Well_flares",c.flareObjects.size());
            if(spec.superHash()==WELL_ITEM){row.addProperty("actual_Well_named_frames",c.actualWellNamedFrames);row.add("actual_field_health",Float.isFinite(c.actualFieldHealth)?new JsonPrimitive(c.actualFieldHealth):JsonNull.INSTANCE);row.add("actual_field_max_health",Float.isFinite(c.actualFieldMaxHealth)?new JsonPrimitive(c.actualFieldMaxHealth):JsonNull.INSTANCE);row.add("actual_Well_continuous_raster_materials",JSON.toJsonTree(c.actualWellContinuousMaterials));row.add("actual_Well_continuous_raster_materials_after_age520",JSON.toJsonTree(c.lateWellContinuousMaterials));row.add("actual_Well_restored_field_materials",JSON.toJsonTree(c.actualWellRestoredMaterials));row.add("actual_Well_restored_field_materials_after_age520",JSON.toJsonTree(c.lateWellRestoredMaterials));}
            if(spec.superHash()==SONG_ITEM)require(r,c.actualBaseTPFrames>=2,"Song_actual_TP_base_capture_not_observed_cycle"+c.ordinal);
            if(spec.superHash()==SONG_ITEM&&c.ordinal==0)require(r,c.actualCrouchingFrames>=2&&c.actualMovingFrames>=2,"Song_real_crouch_and_motion_parent_changes_missing");
            if(spec.superHash()==SONG_ITEM&&c.ordinal==1)require(r,c.actualChestItems.containsAll(Set.of("minecraft:diamond_chestplate","minecraft:golden_chestplate")),"Song_different_actual_armor_materials_not_observed");
            if(spec.superHash()==WELL_ITEM)require(r,c.wellFlareFrames>=2&&c.actualFlareClosed,"Well_original_Work8_completed_or_closed_missing");
            if(spec.superHash()==WELL_ITEM&&c.ordinal==0)require(r,c.lateWellFlareFrames>=2,"Well_original_Work8_late_source_material_missing");
            if(spec.superHash()==WELL_ITEM)require(r,c.actualWellNamedFrames>=2&&c.actualWellContinuousMaterials.containsAll(WELL_CONTINUOUS_MATERIALS),"Well_actual_named_inputs_or_original_Work11_12_raster_missing");
            if(spec.superHash()==WELL_ITEM&&c.ordinal==0)require(r,c.lateWellContinuousMaterials.containsAll(WELL_CONTINUOUS_MATERIALS),"Well_original_Work11_12_late_raster_missing");
            if(spec.superHash()==WELL_ITEM)require(r,c.actualWellRestoredMaterials.contains("80C3BF76"),"Well_original_ground_arc_material_never_submitted");
            if(spec.superHash()==WELL_ITEM&&c.ordinal==0)require(r,c.lateWellRestoredMaterials.contains("80C3BF76"),"Well_original_ground_arc_material_missing_late");
        }out.add("actual_surface_capture",captureEvidence);
        out.addProperty("candidate_sha256",candidate);out.addProperty("case",spec.id());out.addProperty("profile_ticks",spec.superHash()==SONG_ITEM?400:600);out.addProperty("first_cycle_attacks_reduce_deadline",false);out.addProperty("second_cycle_normal_slot2_primary",spec.superHash()==SONG_ITEM);out.addProperty("fixture_recharge_only_after_actual_first_parent_quiet",r.recharge>=0);out.add("normal_inputs",r.inputs);out.add("actual_photograph_requests",r.photos);
        var cycles=new JsonArray();for(var c:r.cycles){var row=new JsonObject();row.addProperty("ordinal",c.ordinal);
            row.addProperty("actual_START_packet_owner",c.startPacketOwner);row.addProperty("actual_START_packet_cast",c.startPacketCast);
            row.addProperty("actual_START_packet_source_tick",c.startPacketSource);row.addProperty("actual_START_packet_publication_tick",c.startPacketPublished);row.addProperty("actual_START_packet_delivery_client_tick",c.startPacketDelivered);
            row.addProperty("actual_DEPLOY_packet_publication_tick",c.deploy);row.addProperty("actual_DEPLOY_packet_delivery_client_tick",c.deployDelivered);
            row.add("actual_START_to_DEPLOY_server_ticks",c.startPacketSource>=0&&c.deployDelivered>=0?new JsonPrimitive(c.deploy-c.startPacketSource):JsonNull.INSTANCE);
            row.addProperty("maximum_observed_remaining_ticks",c.maximumRemaining);row.addProperty("first_paid_authority_tick",c.firstPaidAuthorityTick);row.addProperty("first_paid_authority_remaining_ticks",c.firstPaidAuthorityRemaining);row.addProperty("first_paid_client_tick",c.firstPaidClientTick);
            row.add("first_paid_authority_tick_minus_START_source",c.firstPaidAuthorityTick>=0&&c.startPacketSource>=0?new JsonPrimitive(c.firstPaidAuthorityTick-c.startPacketSource):JsonNull.INSTANCE);
            row.addProperty("deadline_authority_tick",c.deadlineAuthorityTick);row.addProperty("deadline_authority_remaining_ticks",c.deadlineAuthorityRemaining);row.addProperty("actual_first_observed_server_deadline",c.deadline);
            long lifetimeStart=spec.superHash()==SONG_ITEM?c.startPacketSource:c.deploy;
            row.addProperty("actual_lifetime_origin_server_tick",lifetimeStart);row.add("observed_server_profile_duration_ticks",lifetimeStart>=0&&c.deadline>=0?new JsonPrimitive(c.deadline-lifetimeStart):JsonNull.INSTANCE);
            row.addProperty("actual_terminal_source_tick",c.terminalSource);row.addProperty("actual_terminal_delivery_client_tick",c.terminal);row.addProperty("actual_server_client_release_client_tick",c.released);
            row.addProperty("actual_paid_parent",c.parent);row.addProperty("actual_field",c.field);row.addProperty("actual_start_tick",c.start);row.addProperty("actual_initial_deadline",c.deadline);row.addProperty("actual_terminal_published_tick",c.terminalPublished);row.addProperty("normal_cancel_request_tick",c.cancel);row.addProperty("actual_first_draw_tick",c.firstDraw);row.addProperty("actual_last_draw_tick",c.lastDraw);row.addProperty("completed_TP_frames",c.tpFrames);row.addProperty("completed_FP_frames",c.fpFrames);row.addProperty("primary_overlap_TP_frames",c.overlapTP);row.addProperty("primary_overlap_FP_frames",c.overlapFP);row.addProperty("completed_two_Well_light_frames",c.lightFrames);row.addProperty("completed_two_Well_light_frames_after_age520",c.lateLightFrames);row.addProperty("actual_Well_lights_closed",c.actualLightsClosed);row.addProperty("quiet_frames",c.quietFrames);row.addProperty("quiet_game_ticks",c.quietTicks);row.addProperty("anchor_maximum_error",c.anchorError);row.addProperty("actual_source_space_anchor_maximum_error",c.sourceAnchorError);row.addProperty("maximum_owner_distance_from_field",c.maximumOwnerDistance);row.addProperty("maximum_actual_paid_owner_travel",c.maximumPaidTravel);row.addProperty("distinct_actual_source_owners",c.sourceObjects.size());row.addProperty("distinct_actual_persistent_helpers",c.persistentObjects.size());row.add("actual_delivered_packets",c.packets);row.add("actual_authority",c.authority);row.add("completed_source_frames",c.frames);cycles.add(row);}out.add("cycles",cycles);
        out.addProperty("observer_samples_advances_replays_or_draws",false);out.addProperty("GPU_pixel_readback",false);out.addProperty("native_Song_sustained_creator_recovered",false);out.addProperty("visual_acceptance",false);out.add("failures",JSON.toJsonTree(r.failures));out.addProperty("passed",r.failures.isEmpty());
        out.addProperty("GPU_pixel_readback",true);out.addProperty("actual_draw_payload",replayPath.toString());
        try{if(output!=null){Files.createDirectories(output);Files.writeString(output.resolve(spec.id()+".json"),JSON.toJson(out)+"\n");}}catch(java.io.IOException e){out.addProperty("artifact_error",e.toString());out.addProperty("passed",false);}
        current=null;return out;
    }
    private NativeSolarPersistentFeedback(){}
}
