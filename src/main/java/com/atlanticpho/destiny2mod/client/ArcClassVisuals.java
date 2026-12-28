package com.atlanticpho.destiny2mod.client;
import com.atlanticpho.destiny2mod.network.ArcVisualPacket;
import com.atlanticpho.destiny2mod.client.effects.SnowstormEffects;
import com.atlanticpho.destiny2mod.client.render.HealingRiftRenderer;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
import java.util.*;
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class ArcClassVisuals {
 /**
  * duration = 这条特效当前应存活的总 tick 数：首次 = 包自己的 duration；裂痕合并续期后 = age + 新包 duration。
  * expandTicks = 扩张窗口，创建时算好即冻结（合并续期不重算，保证扩张单调、只发生一次）。
  */
 private record Effect(ArcVisualPacket packet,long start,int duration,float expandTicks){}
 private static final List<Effect> EFFECTS=new ArrayList<>();
 private static net.minecraft.client.multiplayer.ClientLevel effectLevel;
 private static void updateLevel(net.minecraft.client.multiplayer.ClientLevel level){if(effectLevel!=level){EFFECTS.clear();effectLevel=level;}}
 /** 需要“合并续期”的特效 kind：治愈裂痕 kind 0（原因见 refreshRift 注释）。 */
 private static final int RIFT_KIND=0;
 /** 合并判定的位置容差（格）：裂痕包的坐标是恒定的 s.rift，给 0.05 格余量容忍重发/浮点。 */
 private static final double MERGE_POS_EPS=0.05;
 // Packet IDs remain stable; retired Staff effects have no registry entries.
 private static final Map<Integer,String> NAMES=Map.ofEntries(Map.entry(0,"healing_rift"),Map.entry(1,"empowering_rift"),Map.entry(2,"combination_impact"),Map.entry(3,"ball_lightning"),Map.entry(4,"arc_detonation"),Map.entry(6,"storm_aura"),Map.entry(7,"glide_wisp"),Map.entry(9,"storm_chain"),Map.entry(10,"chain_flash"),Map.entry(11,"storm_bolt"),Map.entry(12,"storm_impact"));
 private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new ByteBufferBuilder(131072));
 public static void receive(ArcVisualPacket p){if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed()){EFFECTS.clear();return;}if(HunterVisuals.receive(p))return;var level=net.minecraft.client.Minecraft.getInstance().level;updateLevel(level);if(level==null||!NAMES.containsKey(p.kind())||p.duration()<1||p.duration()>60||!Double.isFinite(p.x())||!Double.isFinite(p.y())||!Double.isFinite(p.z()))return;if(refreshRift(p,level.getGameTime()))return;if(EFFECTS.size()>=512)EFFECTS.removeFirst();EFFECTS.add(new Effect(p,level.getGameTime(),p.duration(),HealingRiftRenderer.expandWindowTicks(p.duration())));}
 /**
  * 治愈裂痕（kind 0）的“合并续期”：把“每 10 tick 重发一条 duration=12 的独立特效”变回“一条持续整段的特效”。
  *
  * <p>服务端 {@code ArcClassAbilities.tick()} 里裂痕是<b>每 10 tick 重发一次、每包 duration=12</b>
  * （{@code fx(p, s.riftStyle==0?0:1, s.rift.add(0,.04,0), 12)}），总时长 {@code ArcAbilityRules.RIFT_TICKS=240}。
  * 客户端原来每条包都新增一条特效，于是地面盘的扩张动画每 12 tick 就重新“从小扩到满再淡出”一次（脉冲）。
  *
  * <p>合并键 = <b>kind + seed + 位置（容差 {@link #MERGE_POS_EPS} 格）</b>：
  * kind 表明是哪条技能线（本方法只处理 {@link #RIFT_KIND}）；seed 是施法者 entity id
  * （服务端 {@code fx()} 传的是 {@code p.getId()}，一次裂痕内恒定）；位置是 {@code s.rift}（同样恒定）。
  * 三元组相同 ⇒ 一定是“同一次裂痕的重发包”，可以续期而不是叠一条新的。
  *
  * <p>续期规则：<b>保留第一次的 start</b>（age 继续累计，所以扩张只发生一次、之后稳定在满半径），
  * 坐标/seed 换成最新包的，duration 置为 {@code age + 新包 duration} —— 是“这条包自己的寿命终点”，
  * <b>不是累加</b>，所以不会无限膨胀；一旦服务端停发（技能结束/掉线/死亡取消/切维度），
  * 最后一条包之后 12 tick 自然过期，不会留下残留特效。
  */
 private static boolean refreshRift(ArcVisualPacket p,long now){
  if(p.kind()!=RIFT_KIND)return false;
  for(int i=0;i<EFFECTS.size();i++){
   var e=EFFECTS.get(i);var q=e.packet();
   if(q.kind()!=p.kind()||q.seed()!=p.seed())continue;
   if(Math.abs(q.x()-p.x())>MERGE_POS_EPS||Math.abs(q.y()-p.y())>MERGE_POS_EPS||Math.abs(q.z()-p.z())>MERGE_POS_EPS)continue;
   long age=now-e.start();
   // 已过期（或时钟回退）就不复用，交给下面当新特效处理 —— 否则一次新裂痕会“复活”旧特效而不扩张。
   if(age<0||age>=e.duration())continue;
   // expandTicks 沿用旧值（冻结）：扩张动画只在第一次发生，续期不重算，避免半径回缩帧。
   EFFECTS.set(i,new Effect(p,e.start(),(int)age+Math.max(1,p.duration()),e.expandTicks()));
   return true;
  }
  return false;
 }
 /** 诊断用：当前存活的裂痕特效条数 / 最长 age / 最长 duration，排查“合并后是否残留特效”（{@code /d2rift status} 会带上）。 */
 public static String riftDiagnostics(){
  int count=0,maxAge=-1,maxLife=-1;long now=effectLevel==null?0L:effectLevel.getGameTime();
  for(var e:EFFECTS){if(e.packet().kind()!=RIFT_KIND)continue;count++;maxAge=Math.max(maxAge,(int)(now-e.start()));maxLife=Math.max(maxLife,e.duration());}
  return "裂痕特效="+count+" 条(最长 age="+maxAge+" tick, duration="+maxLife+" tick)";
 }
 /** 回退粒子路径的取样年龄：把累计 age 折回“单条包自己的寿命”区间（{@code age % duration}）。 */
 private static float wrapAge(float age,int duration){
  if(duration<1||!Float.isFinite(age)||age<0f)return age;
  return age%duration;
 }
 @SubscribeEvent public static void draw(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        var mc=net.minecraft.client.Minecraft.getInstance();updateLevel(mc.level);
        if(mc.level==null||!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed()){
            EFFECTS.clear();HealingRiftRenderer.setScreenTarget(0);return;
        }
  long now=mc.level.getGameTime();EFFECTS.removeIf(x->now-x.start>=x.duration()||now<x.start);
  var camera=e.getCamera().getPosition();var pose=e.getPoseStack();float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);
  float riftScreen=0f;
  for(var effect:EFFECTS){
   var p=effect.packet;if(com.atlanticpho.destiny2mod.client.effects.SkillVfxPrototypes.replaces(p.kind(),p.seed()))continue;
   double distanceSqr=camera.distanceToSqr(p.x(),p.y(),p.z());if(distanceSqr>4096)continue;
   float age=now-effect.start+partial;
   pose.pushPose();pose.translate(p.x()-camera.x,p.y()-camera.y,p.z()-camera.z);
   // healing_rift（kind 0）：优先走自绘 core shader；返回 false（开关关闭 / shader 未注册 / Iris）时落到下面的旧粒子路径
   if(p.kind()==0&&HealingRiftRenderer.ENABLED&&HealingRiftRenderer.USE_SHADER){
    // effect.duration() = 合并续期后的整段寿命（决定淡入/淡出与过期时刻）；
    // effect.expandTicks() = 创建时冻结的扩张窗口（治愈裂痕的包是 12 tick → 窗口 6 tick）：
    // 扩张只在最开始的 6 tick 发生一次，之后稳定在满半径，且窗口不随续期变化（无回缩帧）。
    float intensity=HealingRiftRenderer.lifeIntensity(age,effect.duration());
    if(HealingRiftRenderer.drawWorld(pose,BUFFERS,age,effect.expandTicks(),HealingRiftRenderer.RIFT_RADIUS,intensity)){
     riftScreen=Math.max(riftScreen,intensity*HealingRiftRenderer.proximityStrength((float)Math.sqrt(distanceSqr),HealingRiftRenderer.RIFT_RADIUS));
     pose.popPose();continue;
    }
   }
   // 回退粒子路径（光影/Iris 或开关关闭时走这里）：合并续期后 age 会远超单条包的寿命 p.duration()，
   // 而 SnowstormEffects 是按“单条包的寿命”取样的（超过 lifetime 取到端点 = 全透明，等于看不见），
   // 所以按单条包寿命循环取样。未合并的特效恒有 age < duration，取模是无操作、不会改变原行为。
   SnowstormEffects.draw(NAMES.get(p.kind()),wrapAge(age,p.duration()),false,p.seed(),pose,BUFFERS,camera.subtract(p.x(),p.y(),p.z()));
   pose.popPose();
  }
  HealingRiftRenderer.setScreenTarget(riftScreen);
  BUFFERS.endBatch();
 }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){EFFECTS.clear();effectLevel=null;HealingRiftRenderer.setScreenTarget(0);}
}
