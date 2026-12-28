package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Observes the normal C press, the committed action and the third-person body. */
public final class ArcNativeThunderclapClientSegment {
    public static final String FEATURE="arc_thunderclap_ABF6_release_actual_skin_early_and_full_charge";
    public static final String CLIP="thunderclap_release";
    public interface Host {void server(Consumer<ServerPlayer> work);void fixture(Consumer<ServerPlayer> ready);LivingEntity target(ServerPlayer owner);boolean capture(String label);}
    private record State(int owner,String uuid,long tick,int action,long identity,long start,int duration,int cooldown,int busy,int melee,int active,float health){}
    private static final class Trial {
        final int index;final List<State> server=new ArrayList<>();final List<Map<String,Object>> packets=new ArrayList<>(),motions=new ArrayList<>(),skin=new ArrayList<>(),models=new ArrayList<>(),inputs=new ArrayList<>();
        GuardianActionPacket charge,release;long releaseInput=-1;int payments,lastCooldown;float initialHealth;boolean picture;
        Trial(int index){this.index=index;}
    }
    private static volatile ArcNativeThunderclapClientSegment current;
    private final Host host;private final ConcurrentLinkedQueue<State> queue=new ConcurrentLinkedQueue<>(),ready=new ConcurrentLinkedQueue<>();
    private final List<Map<String,Object>> results=new ArrayList<>();private final List<String> checks=new ArrayList<>();private final Set<String> keys=new HashSet<>();
    private Trial trial;private State latest;private int phase,age,total,index;private long frame;private boolean awaiting=true,done;private String failure;
    public ArcNativeThunderclapClientSegment(Host host){if(current!=null)throw new IllegalStateException("Thunderclap observer already owns a segment");this.host=host;current=this;trial=new Trial(0);fixture();}
    private State read(ServerPlayer p){var a=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.ARC);var t=host.target(p);return new State(p.getId(),p.getUUID().toString(),p.level().getGameTime(),a==null?0:a.action(),a==null?0:a.instance(),a==null?0:a.start(),a==null?0:a.duration(),p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),ArcLoadout.melee(p).ordinal(),p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),t==null?-1:t.getHealth());}
    private void fixture(){awaiting=true;host.fixture(p->{queue.clear();ready.add(read(p));});}
    private void check(boolean v,String s){if(!v)throw new IllegalStateException(s);checks.add(s);}
    private void input(boolean down){AbilityClient.MELEE.setDown(down);if(down)KeyMapping.click(AbilityClient.MELEE.getKey());trial.inputs.add(Map.of("C_down",down,"client_tick",Minecraft.getInstance().level.getGameTime(),"server_snapshot_tick",latest.tick(),"method",down?"normal KeyMapping.setDown + click":"normal KeyMapping.setDown(false)"));}
    public void tick(){if(done)return;try{age++;total++;if(age>180||total>400)throw new IllegalStateException("Thunderclap timeout trial="+index+" phase="+phase);
        if(awaiting){var s=ready.poll();if(s==null)return;latest=s;awaiting=false;check(s.cooldown()==0&&s.busy()==0&&s.active()==0&&s.health()>0,"fixture is idle with exactly one available melee budget and actual target");trial.initialHealth=s.health();trial.lastCooldown=0;NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,3,1));phase=0;age=0;}
        host.server(p->queue.add(read(p)));for(State s;(s=queue.poll())!=null;){latest=s;trial.server.add(s);if(trial.lastCooldown==0&&s.cooldown()>0)trial.payments++;trial.lastCooldown=s.cooldown();}
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)throw new IllegalStateException("Lost real owner");
        if(phase==0){if(age<8||latest.melee()!=1||GuardianSkillClient.loadout==null||GuardianSkillClient.loadout.melee()!=1)return;input(true);phase=1;age=0;return;}
        if(phase==1){if(trial.charge==null||latest.action()!=14)return;check(latest.cooldown()==0,"charge14 has not spent the melee budget");phase=2;age=0;}
        if(phase==2){if(index==0&&trial.releaseInput<0&&latest.action()==14&&latest.tick()-trial.charge.start()>=12){trial.releaseInput=latest.tick();input(false);}
            if(trial.release==null)return;if(index==1){trial.releaseInput=latest.tick();input(false);}phase=3;age=0;return;}
        if(phase==3){if(latest.busy()>0||age<24||GuardianActionClient.actionKind(mc.player)==14||GuardianActionClient.actionKind(mc.player)==15)return;validate();results.add(trialResult(true));
            if(index++==0){trial=new Trial(1);keys.clear();phase=0;age=0;fixture();return;}done=true;AbilityClient.MELEE.setDown(false);}
    }catch(Throwable e){failure=e.toString();done=true;AbilityClient.MELEE.setDown(false);}}
    private void validate(){var c=trial.charge;var r=trial.release;check(c!=null&&r!=null,"actual received charge14 and release15 packets");
        check(c.entityId()==r.entityId()&&GuardianActionIdentity.cast(c.instance())==GuardianActionIdentity.cast(r.instance()),"14 and15 share the actual owner and paid cast");
        long charged=r.start()-c.start();check(index==0?charged>0&&charged<ArcExpansionRules.THUNDER_CHARGE:charged==ArcExpansionRules.THUNDER_CHARGE,"actual "+(index==0?"early release":"full-charge automatic release")+" server timing");
        check(trial.payments==1&&trial.server.stream().anyMatch(s->s.identity()==r.instance()&&s.cooldown()>0),"exactly one paid server release for this trial");
        check(trial.initialHealth>latest.health(),"actual release damaged the ordinary target");
        var m=trial.motions.stream().filter(x->((Number)x.get("identity")).longValue()==r.instance()).toList();
        check(m.stream().anyMatch(x->CLIP.equals(x.get("clip"))&&"SOURCE_CLOCK".equals(x.get("mode"))&&Boolean.TRUE.equals(x.get("same_catalog_clip"))),"release used the ABF9 source clock");
        var releaseSkin=trial.skin.stream().filter(x->((Number)x.get("identity")).longValue()==r.instance()).toList();
        check(releaseSkin.stream().filter(x->"rightArm".equals(x.get("bone"))).map(x->x.get("time")).distinct().count()>=3,"actual TP release skin advances across source samples");
        check(releaseSkin.stream().anyMatch(x->((Number)x.get("time")).doubleValue()>=20),"actual TP release skin reached the final portion of ABF9");
        check(trial.skin.stream().anyMatch(x->((Number)x.get("action")).intValue()==14)&&changed(releaseSkin,"rightArm","rotation"),"charge and moving release both reached ordinary skin consumer");
        var models=trial.models.stream().filter(x->((Number)x.get("identity")).longValue()==r.instance()).toList();
        check(models.stream().map(x->x.get("frame")).distinct().count()>=3&&changed(models,"rightArm","rightArm"),"final posed TP player model changed across the real release");
        check(trial.picture,"normal TP release photograph requested from actual final model frame");
        check(latest.busy()==0&&GuardianActionClient.actionKind(Minecraft.getInstance().player)!=15,"server busy and client release naturally ended before any next fixture");
    }
    private static boolean changed(List<Map<String,Object>> rows,String bone,String field){float[] first=null;for(var x:rows){if(x.containsKey("bone")&&!bone.equals(x.get("bone")))continue;var v=(float[])x.get(field);if(v==null)continue;if(first==null)first=v;else for(int i=0;i<3;i++)if(Math.abs(first[i]-v[i])>1e-5)return true;}return false;}
    private Map<String,Object> trialResult(boolean passed){var r=new LinkedHashMap<String,Object>();r.put("trial",trial.index==0?"early_C_release":"full_charge_automatic_release");r.put("all_logic_passed",passed);r.put("server",List.copyOf(trial.server));r.put("normal_inputs",List.copyOf(trial.inputs));r.put("actual_client_packets",List.copyOf(trial.packets));r.put("actual_motion_returns",List.copyOf(trial.motions));r.put("actual_GuardianActionComposition_returns",List.copyOf(trial.skin));r.put("actual_final_PlayerModel_parts",List.copyOf(trial.models));r.put("charge_ticks",trial.release==null||trial.charge==null?-1:trial.release.start()-trial.charge.start());r.put("payments",trial.payments);r.put("normal_picture_requested",trial.picture);return r;}
    public boolean done(){return done;}
    public Map<String,Object> receipt(){var r=new LinkedHashMap<String,Object>();r.put("case",FEATURE);r.put("complete",done);r.put("all_logic_passed",done&&failure==null&&results.size()==2);r.put("failure",failure);r.put("trials",List.copyOf(results));if(failure!=null)r.put("failed_trial",trialResult(false));r.put("checks",List.copyOf(checks));r.put("source_phase_binding_verified",done&&failure==null&&results.size()==2);r.put("source_complete_inherited_body",false);r.put("source_metadata_changed",false);r.put("audio_used_as_body_evidence",false);r.put("visual_acceptance",false);return r;}
    public void close(){AbilityClient.MELEE.setDown(false);if(current==this)current=null;}
    public static void packet(GuardianActionPacket p){var s=current;var mc=Minecraft.getInstance();if(s==null||s.done||s.awaiting||mc.player==null||p.entityId()!=mc.player.getId()||(p.action()!=14&&p.action()!=15))return;
        var t=s.trial;t.packets.add(Map.of("owner",p.entityId(),"owner_uuid",mc.player.getUUID().toString(),"action",p.action(),"identity",p.instance(),"start",p.start(),"duration",p.duration(),"published",p.serverPublishedTick(),"frame",s.frame,"observation","receive HEAD; acceptance is separately required by motion and skin"));if(p.action()==14)t.charge=p;else t.release=p;}
    public static void motion(net.minecraft.world.entity.LivingEntity p,GuardianActionClient.MotionFrame f){var s=current;if(s==null||s.done||s.awaiting||f==null||p!=Minecraft.getInstance().player||(f.definition().action()!=14&&f.definition().action()!=15))return;
        long identity=GuardianActionClient.actionInstance(p);String key="motion:"+identity+":"+(int)(f.sample().time()*4);if(!s.keys.add(key))return;
        s.trial.motions.add(Map.of("identity",identity,"action",f.definition().action(),"clip",f.definition().clip(),"mode",f.definition().mode().name(),"time",f.sample().time(),"weight",f.sample().weight(),"same_catalog_clip",f.clip()==GuardianMotionClips.get(f.definition().clip()),"frame",s.frame));}
    public static void skin(AbstractClientPlayer p,GuardianActionDefinitions.Definition d,GuardianMotionClips.Clip clip,String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f value){var s=current;if(s==null||s.done||s.awaiting||p!=Minecraft.getInstance().player||(d.action()!=14&&d.action()!=15)||type!=TransformType.ROTATION||!sample.active()||sample.weight()<=0||!Set.of("rightArm","leftArm","torso","head").contains(bone))return;
        long identity=GuardianActionClient.actionInstance(p);String key="skin:"+identity+":"+bone+":"+(int)(sample.time()*4);if(!s.keys.add(key))return;
        var row=new LinkedHashMap<String,Object>();row.put("owner",p.getId());row.put("owner_uuid",p.getUUID().toString());row.put("identity",identity);row.put("action",d.action());row.put("clip",d.clip());row.put("same_catalog_clip",clip==GuardianMotionClips.get(d.clip()));row.put("bone",bone);row.put("time",sample.time());if(d.action()==15)row.put("source_frame_MC_adapter",sample.time()*1.5f);else row.put("authored_charge_time_ticks",sample.time());row.put("client_world_tick",p.level().getGameTime());var packet=d.action()==15?s.trial.release:s.trial.charge;if(packet!=null){row.put("server_start_tick",packet.start());row.put("packet_duration_ticks",packet.duration());row.put("legacy_world_elapsed_ticks",p.level().getGameTime()+Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)-packet.start());}row.put("weight",sample.weight());row.put("rotation",new float[]{value.getX(),value.getY(),value.getZ()});row.put("frame",s.frame);s.trial.skin.add(row);}
    public static void model(AbstractClientPlayer p,PlayerModel<AbstractClientPlayer> model,float partial){var s=current;if(s==null||s.done||s.awaiting||p!=Minecraft.getInstance().player||GuardianActionClient.actionKind(p)!=15||Minecraft.getInstance().options.getCameraType().isFirstPerson())return;
        long identity=GuardianActionClient.actionInstance(p);String key="model:"+identity+":"+s.frame;if(!s.keys.add(key))return;
        var row=new LinkedHashMap<String,Object>();row.put("owner",p.getId());row.put("owner_uuid",p.getUUID().toString());row.put("identity",identity);row.put("frame",s.frame);row.put("rightArm",new float[]{model.rightArm.xRot,model.rightArm.yRot,model.rightArm.zRot});row.put("leftArm",new float[]{model.leftArm.xRot,model.leftArm.yRot,model.leftArm.zRot});row.put("torso",new float[]{model.body.xRot,model.body.yRot,model.body.zRot});row.put("observation","ArmorPlayerLayer -> NativeSkillMeshRenderer.thirdPerson HEAD, final posed ModelParts; no setupAnim replay");s.trial.models.add(row);
        if(!s.trial.picture&&s.trial.skin.stream().anyMatch(x->((Number)x.get("identity")).longValue()==identity&&((Number)x.get("time")).doubleValue()>4))s.trial.picture=s.host.capture("thunderclap-ABF9-"+(s.index==0?"early-release":"full-charge-release")+"-normal-TP");}
    public static void frameCompleted(){var s=current;if(s!=null)s.frame++;}
}
