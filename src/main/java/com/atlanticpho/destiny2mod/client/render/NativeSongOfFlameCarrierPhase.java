package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Actual accepted MC secondary selects source2DB1's301B9 actor. This is an
 * explicit MC scene/pose adapter, not recovery of the native phase selector.
 * Original BDE Work clocks, CPU/Compute, routes, local curve and light remain
 * unchanged. The source's target-loss timer is not the100s Work duration. */
final class NativeSongOfFlameCarrierPhase implements NativeThermiteSourceTimeline.Host,
        NativeSolarWarlockMeleeParticleScene.Host,NativeSolarWarlockMeleeAuxiliary.Host {
    private static final int SEQUENCE=0x80C34BDE;
    private static NativeSolarWork2.Definition preparedWork;
    private static float[] channelInitial;
    private static int channelReferences;
    private static JsonObject sequence,work2,channel;
    private static NativeThermiteSourceTimeline.Plan timelinePlan;
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        for(var v:assets.parameter("song_actor_timeline").getAsJsonArray("sequences")){
            var row=v.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C34BDE"))sequence=row;
        }
        assets.installEmitters("song_actor_emitters");
        var data=assets.parameter("song_actor_work2");
        for(var v:data.getAsJsonArray("works")){var row=v.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C34BDE")&&row.get("work").getAsInt()==2)work2=row;}
        for(var v:data.getAsJsonArray("channels")){var row=v.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C34BDE")&&row.get("index").getAsInt()==0)channel=row;}
        channelInitial=new float[4];
        for(int i=0;i<4;i++)channelInitial[i]=Float.intBitsToFloat(channel.getAsJsonArray("initial_value_bits").get(i).getAsInt());
        channelReferences=channel.get("initial_active_references").getAsInt();
        preparedWork=NativeSolarWork2.Definition.read(HexFormat.of().parseHex(work2.get("raw112").getAsString()));
        timelinePlan=new NativeThermiteSourceTimeline.Plan(sequence);
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"song_actor_auxiliary");
    }
    static void retireSources(){
        sequence=work2=channel=null;timelinePlan=null;channelInitial=null;preparedWork=null;
        
    }
    final NativeSongOfFlamePresentation.Cast cast;
    final int projectile;
    final NativeThermiteSourceTimeline timeline;
    final NativeSolarWarlockMeleeParticleScene scene;
    final NativeSolarWarlockMeleeAuxiliary auxiliary;
    final NativeSolarWork2.Channel local;
    final NativeWarlockSuperAudio audio;
    final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    final Map<Integer,NativeSolarWork4> particleWorks=new LinkedHashMap<>();
    final Map<Integer,List<NativeSolarWork33.Pose>> terminalPoses=new HashMap<>();
    Vec3 point,direction;int target;
    long remaining=NativeSolarGrenadePhaseClock.toSourceTicks(.25f);
    boolean stopped,terminalEvent,destroyed;
    NativeSongOfFlameCarrierPhase(NativeSongOfFlamePresentation.Cast cast,SongOfFlameFxPacket accepted){
        this.cast=cast;projectile=accepted.projectile();target=accepted.target();point=accepted.point();direction=accepted.direction();
        audio=NativeWarlockSuperAudio.carrier(cast,projectile,this::soundPosition);
        local=new NativeSolarWork2.Channel(channelInitial,channelReferences);
        cast.registry.publish(projectile,2L+Integer.toUnsignedLong(projectile),0,0,0x80C301B9,null);
        scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);auxiliary=new NativeSolarWarlockMeleeAuxiliary(this);
        timeline=new NativeThermiteSourceTimeline(timelinePlan,0,this);
    }
    void start(){timeline.start(0);}
    private GuardianSkillProjectileEntity carrier(){
        var level=Minecraft.getInstance().level;if(level==null)return null;
        return level.getEntity(projectile) instanceof GuardianSkillProjectileEntity p&&p.inventoryHash()==2274196884L&&p.castIdentity()==cast.id.cast()&&p.getOwner()==cast.owner&&!p.isRemoved()?p:null;
    }
    private boolean targetPresent(){var level=Minecraft.getInstance().level;var actual=level==null||target<0?null:level.getEntity(target);return actual!=null&&actual.isAlive()&&!actual.isRemoved();}
    private Vec3 soundPosition(){
        var actual=stopped||terminalEvent?null:carrier();
        return actual==null?point:actual.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
    }
    void advance(){
        audio.frame(1f/60);
        if(stopped)return;var actual=carrier();
        if(actual!=null){point=actual.position();direction=actual.getDeltaMovement();target=actual.songTargetId();}
        long dt=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        //D8612B..D86164 enables the actual nested2EA3 when its target weak
        //does not resolve. MC supplies only the server-selected entity ID.
        if(!targetPresent())remaining-=Math.min(remaining,dt);
        timeline.advance(dt);if(remaining==0)stop();
    }
    void terminal(SongOfFlameFxPacket event){
        if(stopped)return;point=event.point();direction=event.direction();target=event.target();terminalEvent=true;
        //Record the authoritative final transform before Work4 writes tails.
        stop();
    }
    void stop(){if(stopped)return;for(int selector=0;selector<3;selector++)particlePoses(selector,"");stopped=true;timeline.stopAll();remaining=0;}
    /** Parent owner teardown is distinct from a carrier's ordinary terminal
     * event: registry28 releases only source-selected attached definitions. */
    void destroy(){if(destroyed)return;for(var work:particleWorks.values())work.stopOriginalSlot28();stop();destroyed=true;}
    List<NativeSolarMcLightFrame.Input> lights(){return auxiliary.lights();}
    @Override public Object identity(){return this;}
    @Override public int scope(){return projectile;}
    @Override public int sequence(){return SEQUENCE;}
    @Override public int actorId(){return projectile;}
    @Override public int sourceWrapper(){return 0x80C301B9;}
    @Override public NativeSolarGrenadeFactory.Resources resource(){return cast.resource();}
    @Override public NativeSolarMcSpace space(){return cast.space;}
    @Override public int ownerViewClass(){return cast.inputs.ownerViewClass();}
    @Override public int ownerViewMask(){return cast.inputs.ownerViewMask();}
    @Override public long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)cast.carrierTime);}
    @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
    @Override public List<NativeSolarWork33.Pose> poses(int selector){return particlePoses(selector,"");}
    @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
        if(stopped)return terminalPoses.getOrDefault(selector,List.of());
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        var actual=terminalEvent?null:carrier();Vec3 start=actual==null?point:actual.getPosition(partial),end=start;
        var level=Minecraft.getInstance().level;var actualTarget=level==null||target<0?null:level.getEntity(target);
        if(!terminalEvent&&actualTarget!=null&&actualTarget.isAlive())end=actualTarget.getPosition(partial);
        Vec3 toward=end.subtract(start);
        Vec3 moving=toward.lengthSqr()>0?toward:direction.lengthSqr()>0?direction:cast.owner.getViewVector(partial);
        var f=cast.space.directionFromMc(moving).normalize();
        float yaw=(actual==null?cast.owner.getViewYRot(partial):actual.getViewYRot(partial))*Mth.DEG_TO_RAD;
        var side=cast.space.directionFromMc(new Vec3(Mth.cos(yaw),0,Mth.sin(yaw))).normalize();
        var math=resource().math();float[] forward={(float)f.x,(float)f.y,(float)f.z,0};
        var rootQ=NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(forward,new float[]{(float)side.x,(float)side.y,(float)side.z,0},math);
        var up=NativeSolarSpawnTransform.axes(rootQ).perpendicular();
        //Actual source D860B8/D860F3 publishes opposite endpoint frames;
        //E268B1 makes routes15/14 external2/1. MC endpoint positions use only
        //the accepted carrier and real server target, without a fake offset.
        float[] q;Vec3 p;
        if(selector==0){q=NativeSolarSpawnTransform.fromOriginalForwardUp(new float[]{-forward[0],-forward[1],-forward[2],0},up,math);p=end;}
        else if(selector==1){q=NativeSolarSpawnTransform.fromOriginalForwardUp(forward,up,math);p=start;}
        else if(selector==2){q=rootQ;p=start;}
        else throw new IllegalArgumentException("Unowned Song carrier route");
        var source=cast.space.positionFromMc(p);var poses=List.of(new NativeSolarWork33.Pose(q,new float[]{(float)source.x,(float)source.y,(float)source.z,1}));terminalPoses.put(selector,poses);return poses;
    }
    @Override public float[] motion(){var v=cast.space.vectorFromMc(direction.scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
    @Override public NativeSolarObjectChannels.Snapshot channels(){
        var viewer=Minecraft.getInstance().player;float relation=viewer==null?2:viewer==cast.owner||viewer.isAlliedTo(cast.owner)?1:0;
        return NativeSolarObjectChannels.writeOriginal(List.of(row(0x4B3B3F34,local.value),row(0x414428AF,splat(NativeSolarWorkClock.ticksToSeconds(remaining))),row(0xE729F6E8,splat(relation))));
    }
    @Override public float scalar(int key){
            return switch(key){
                case 0x4B3B3F34 -> local.value[0];
                case 0x414428AF -> NativeSolarWorkClock.ticksToSeconds(remaining);
                case 0xE729F6E8 -> {
                    var viewer=Minecraft.getInstance().player;
                    yield viewer==null?2:viewer==cast.owner||viewer.isAlliedTo(cast.owner)?1:0;
                }
                default -> throw new IllegalArgumentException("Unbound scalar "+key);
            };
        }
    @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
    @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        NativeSolarSequenceOwner.Callbacks cb;
        if(work.kind()==2){
            if(work.index()!=2)throw new IllegalArgumentException("Unowned Song carrier Work2");
            cb=NativeSolarWork2.callbacks(preparedWork,new NativeSolarWork2.Inputs(){
                @Override public void activateOriginalSourceChannel(int index,boolean enabled){}
                @Override public NativeSolarWork2.Channel originalOwnerChannel(int index){if(index!=0)throw new IllegalArgumentException("Unowned Song carrier channel");return local;}
                @Override public float[] evaluateOriginal9205(float[] progress){return NativeSolarObjectExpressions.evaluate(work2.getAsJsonObject("expression"),Map.of("original_progress_input0",progress));}
            });
        }else if(work.kind()==4){
            var actual=particleWorks.get(work.index());
            if(actual==null){
                actual=cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,work.index()),clock,scene);particleWorks.put(work.index(),actual);}
            cb=actual.callbacks();
        }else if(work.kind()==7)cb=audio.create(work.index());
        else if(work.kind()==33)cb=auxiliary.create(work,clock);
        else throw new IllegalArgumentException("Unselected Song carrier Work");
        callbacks.put(work.index(),cb);if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);
    }
    @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
    @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
    @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
    @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
    @Override public void completed(){}
    private static float[] splat(float f){return new float[]{f,f,f,f};}
    private static NativeSolarObjectChannels.Row row(int name,float[] value){return new NativeSolarObjectChannels.Row(name,new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(value[0]),Float.floatToRawIntBits(value[1]),Float.floatToRawIntBits(value[2]),Float.floatToRawIntBits(value[3])));}
}
