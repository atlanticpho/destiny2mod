package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.*;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.*;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Hunter/Warlock actions own their timers; shared grenade and armor cooldowns remain centralized. */
@EventBusSubscriber(modid="destiny2mod")
public final class ArcClassAbilities {
    // 3656 body actions 69C00EB6 and AD77F8BC, 14 and 10 intervals at 30 fps.
    private static final int STORM_DISCHARGE_ENTRY_TICKS=10, STORM_DISCHARGE_EXIT_TICKS=7;
    public static final int DURATION=360;
    public static final int GLIDE_TICKS=90;
    public static final int STORM_BLINK=14;
    // MC timing and distance adapter. No original animation or audio selector implied.
    private static final int BLINK_COST=14, BLINK_INTERVAL=10, DISCHARGE_COST=5;
    private static final double LANDFALL_RADIUS=5;
    private static final class State {
        final ServerPlayer owner;
        final net.minecraft.server.level.ServerLevel level;
        final GuardianClass guardianClass;
        final GuardianElement element;
        State(ServerPlayer p){owner=p;level=p.serverLevel();guardianClass=kind(p);element=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element();}
        boolean belongsTo(ServerPlayer p){return owner==p&&level==p.serverLevel()&&guardianClass==kind(p)&&element==p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element();}
        int action,elapsed,duration,glide,combo,comboTicks,attackLock,riftTicks,nativeMotionTick;
        long actionStart,riftUntil,riftNextPulse,superCastIdentity;
        GuardianActionPacket actionPacket,glidePacket;
        boolean glideInSuper;
        GuardianMobility.Flight glideMotion;
        long blinkReady;
        /** 术士超能攻击：attackKind=按住的攻击键(5/6)，attackPhase=1 攻击/2 hold/3 收招，jumpAnim/landAnim=超能跳跃动画剩余 tick。 */
        int attackKind,attackTicks,attackPhase,jumpAnim,landAnim;
        /** 按住心跳最后到达的 tick（仅诊断用）。 */
        long holdTick,attackPress;
        Vec3 direction=Vec3.ZERO,rift,nativePosition;
        LivingEntity stormTarget;
        int stormHits;
        int riftStyle,castRiftStyle;
        boolean staffComboHeavy;
        boolean staffImpact;
        NativeArcStaffAttackSource.Route staffSource;
        NativeCastTranslations.AttackMotion staffMotion;
        NativeArcStaffAttackSource.Followup staffPending;
        boolean powered;
    }
    private static final Map<UUID,State> STATES=new HashMap<>();
    public static GuardianClass kind(ServerPlayer p){return p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());}
    private static boolean actorEligible(ServerPlayer p){return !com.atlanticpho.destiny2mod.combat.SourcePerkBridge.suppressed(p)&&kind(p)!=GuardianClass.TITAN&&p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&p.isAlive()&&!p.isSpectator()&&!p.isPassenger()&&!p.isFallFlying()&&!p.isSleeping()&&!p.getAbilities().flying&&!p.isInLava()&&p.containerMenu==p.inventoryMenu;}
    public static boolean eligible(ServerPlayer p){return GuardianLoadouts.isArc(p)&&actorEligible(p);}
    /** Shared dodge programs. Branch passives run only on accepted casts. */
    public static boolean dodgeEligible(ServerPlayer p){return kind(p)==GuardianClass.HUNTER
        &&p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).guardianClass()==GuardianClass.HUNTER
        &&!p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element().previewOnly()&&actorEligible(p);}
    private static int selectionSlot(String slot){return switch(slot){case "class"->1;case "jump"->2;case "melee"->3;default->-1;};}
    private static String choiceKey(GuardianLoadout l,String slot){return "d2_"+l.guardianClass().name()+"_"
        +(l.element()!=GuardianElement.ARC&&l.guardianClass()==GuardianClass.HUNTER&&slot.equals("class")?l.element().getSerializedName()+"_":"")+slot;}
    private static String choiceKey(ServerPlayer p,String slot){return choiceKey(p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()),slot);}
    public static int choice(ServerPlayer p,String slot){return choice(p,slot,p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()));}
    static int choice(ServerPlayer p,String slot,GuardianLoadout l){return Math.clamp(p.getPersistentData().getInt(choiceKey(l,slot)),0,Math.max(0,GuardianSkillOptions.maxChoice(l.guardianClass(),selectionSlot(slot))));}
    static void copySelections(net.minecraft.nbt.CompoundTag from,net.minecraft.nbt.CompoundTag to,GuardianLoadout l){
        for(String slot:java.util.List.of("class","jump","melee")){String key=choiceKey(l,slot);if(from.contains(key,net.minecraft.nbt.Tag.TAG_INT))to.putInt(key,from.getInt(key));}
    }
    public static void choose(ServerPlayer p,String slot,int value){if((GuardianLoadouts.isArc(p)||kind(p)==GuardianClass.HUNTER&&slot.equals("class"))&&GuardianSkillOptions.valid(kind(p),selectionSlot(slot),value))p.getPersistentData().putInt(choiceKey(p,slot),value);}
    private static State state(ServerPlayer p){var s=STATES.get(p.getUUID());if(s!=null&&!s.belongsTo(p)){cancel(s.owner);s=null;}if(s==null){s=new State(p);STATES.put(p.getUUID(),s);}return s;}
    private static void motion(ServerPlayer p,Vec3 v){p.setDeltaMovement(v);p.hurtMarked=true;p.connection.send(new ClientboundSetEntityMotionPacket(p));p.fallDistance=0;}
    private static void classVisual(ServerPlayer p,State s,int action,long start,int duration,float dx,float dz,boolean phase){
        classVisual(p,s,action,start,duration,dx,dz,phase,action);
    }
    private static void classVisual(ServerPlayer p,State s,int action,long start,int duration,float dx,float dz,boolean phase,int body){
        s.actionPacket=phase?GuardianActionAuthority.phase(p,GuardianActionAuthority.Channel.CLASS,s.actionPacket,action,start,duration,dx,dz)
            :GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.CLASS,action,start,duration,dx,dz,HunterActionRules.nativeDodge(action)?p.getYRot():Float.NaN,body);
        GuardianActionAuthority.send(p,s.actionPacket);
    }
    private static void start(ServerPlayer p,State s,int action,int duration){start(p,s,action,duration,action);}
    private static void start(ServerPlayer p,State s,int action,int duration,int body){
        begin(p,s,action,duration,body);GuardianAbilities.sync(p);
    }
    private static void begin(ServerPlayer p,State s,int action,int duration,int body){
        s.staffMotion=null;
        if(!NativeArcStaffAttackSource.action(action)){s.staffSource=null;s.staffPending=null;}
        s.action=action;s.elapsed=0;s.nativeMotionTick=0;s.nativePosition=HunterActionRules.nativeDodge(action)?p.position():null;s.actionStart=p.level().getGameTime();s.duration=duration;s.glide=0;s.glideMotion=null;p.setData(ModAttachmentTypes.ARC_BUSY.get(),duration);
        classVisual(p,s,action,s.actionStart,duration,(float)s.direction.x,(float)s.direction.z,p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0&&action!=27&&action!=31,body);}
    public static void request(ServerPlayer p,int slot){
        if(!GuardianPlayerInstances.claim(p))return;
        if(!eligible(p))return;var s=state(p);int active=p.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
        if(slot==3){
            if(active!=0||p.getData(ModAttachmentTypes.SUPER_CHARGE.get())<FistsRules.CHARGE||p.getData(ModAttachmentTypes.ARC_BUSY.get())!=0)return;
            boolean hunter=kind(p)==GuardianClass.HUNTER;
            int entryDuration=hunter?HunterActionRules.STAFF_CAST:ArcSuperSelection.stormtranceEntry().duration();
            s.attackPress=0;s.attackLock=0;s.attackKind=0;s.attackPhase=0;s.attackTicks=0;s.stormTarget=null;s.stormHits=0;
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),DURATION);

            GuardianMobility.cancel(p);
            s.blinkReady=0;
            start(p,s,hunter?27:31,entryDuration);
            s.superCastIdentity=s.actionPacket.instance();
            NativeArcAbilityEvents.start(p,s.superCastIdentity,ArcSuperSelection.inventory(kind(p),0));
            if(!hunter)landfall(p);
            return;
        }
        if(active>0){
            if(kind(p)==GuardianClass.HUNTER){staffRequest(p,s,slot,active);return;}
            if(slot==STORM_BLINK){stormBlink(p,s,active);return;}
            if(s.action!=31&&(slot==2||slot==4||slot==5||slot==6)){
                int hold=slot==6?6:5,cost=DISCHARGE_COST;
                if(s.attackKind==hold){s.holdTick=p.level().getGameTime();return;}
                if(s.attackKind!=0||active<cost+4)return;
                s.direction=p.getLookAngle();s.attackKind=hold;s.holdTick=p.level().getGameTime();
                s.attackPhase=1;s.attackTicks=4;
                p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),active-cost);
                superStart(p,s,33,STORM_DISCHARGE_ENTRY_TICKS);
            }return;
        }
        if(p.getData(ModAttachmentTypes.ARC_BUSY.get())>0)return;
        // 裂痕及闪身均允许空中释放；闪身复用原版方向片段。
        if(slot==0){if(kind(p)==GuardianClass.HUNTER){dodge(p,0,0);return;}if(p.isInWaterOrBubble()||p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0)return;s.castRiftStyle=choice(p,"class");start(p,s,24,24);}
        else if(slot==2||slot==4){
            boolean hunter=kind(p)==GuardianClass.HUNTER;
            var profile=hunter?null:NativeMeleeGameplay.profile(choice(p,"melee")==1?1232050831L:1232050830L);
            s.powered=hunter?p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0:NativeMeleeGameplay.ready(p,profile);
            if(slot==2&&!s.powered)return;
            int action=!s.powered?9:hunter?25:profile.mode()==NativeMeleeGameplay.Mode.CHAIN_LIGHTNING?40:26;
            begin(p,s,action,action==40?ArcAbilityRules.CHAIN_CAST_TICKS:14,action);
            if(s.powered){
                if(profile!=null){
                    NativeMeleeGameplay.spend(p,profile);
                    NativeArcAbilityEvents.oneShot(p,s.actionPacket.instance(),profile.inventoryHash());
                }
                else{
                    p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),ArcAbilityRules.MELEE_COOLDOWN);
                    NativeArcAbilityEvents.start(p,s.actionPacket.instance(),2716335211L);
                    com.atlanticpho.destiny2mod.combat.SourcePerkBridge.abilityUsed(p,"melee");
                }
            }
            GuardianAbilities.sync(p);
        }
    }
    /** 超能动作发包（log + 状态 + 不重置滑翔/推进计时，避免长时间 hold 打断滑翔）。 */
    private static void superStart(ServerPlayer p,State s,int action,int duration){
        s.action=action;s.elapsed=0;s.actionStart=p.level().getGameTime();s.duration=duration;p.setData(ModAttachmentTypes.ARC_BUSY.get(),duration);
        classVisual(p,s,action,s.actionStart,duration,(float)s.direction.x,(float)s.direction.z,true);
        if(action==32||action==33||action==36)NativeArcAbilityEvents.stormSustain(p,s.superCastIdentity);
        GuardianAbilities.sync(p);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[Super] action {} start duration={} tick={}",action,duration,p.level().getGameTime());
    }
    /** 松开超能攻击键：**立刻**结束"按住"，阶段机随即打断 hold 并播 storm_attack_end。 */
    public static void bindPress(ServerPlayer p,int slot,long press){
        var s=STATES.get(p.getUUID());
        if(s!=null&&s.belongsTo(p)&&s.superCastIdentity!=0&&s.attackKind==slot)s.attackPress=press;
    }
    public static boolean acceptsPress(ServerPlayer p,int slot,long press,boolean release){
        var s=STATES.get(p.getUUID());
        if(s==null||!s.belongsTo(p)||s.superCastIdentity==0||s.attackKind!=slot||s.attackPress!=press)return false;
        if(release)s.attackPress=0;
        return true;
    }
    public static void release(ServerPlayer p,int slot){
        if(!GuardianPlayerInstances.claim(p))return;
        if(!eligible(p))return;var s=state(p);
        if(kind(p)==GuardianClass.HUNTER){if(slot==6&&s.action==ARC_STAFF_GUARD){s.attackKind=0;start(p,s,28,HunterActionRules.STAFF_IDLE);}return;}
        if(s.attackKind==(slot==6?6:5)){
            s.attackKind=0;
            if(s.attackPhase==1||s.attackPhase==2)finishStormChannel(p,s);
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[Super] release slot={} tick={}",slot,p.level().getGameTime());
        }
    }
    /**
     * 按住心跳（客户端每 5 tick 一次）：**只续期，永远不会开一次新攻击**。
     * 心跳单独用一个包类型，就是为了让"按键抖动/丢包"不可能被误判成"新按下"。
     */
    public static void refreshHold(ServerPlayer p,int slot){
        if(!GuardianPlayerInstances.claim(p))return;
        if(!eligible(p))return;var s=state(p);
        if(s.attackKind!=0&&s.attackKind==(kind(p)==GuardianClass.HUNTER?slot:slot==6?6:5))
            s.holdTick=p.level().getGameTime();
    }
    public static void dodge(ServerPlayer p,int forward,int strafe){
        if(!GuardianPlayerInstances.claim(p))return;
        if(ArcPassives.ascend(p))return;
        if(!dodgeEligible(p)||p.isInWaterOrBubble()||p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return;
        if(!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.canUseSelected(p,1))return;
        // Air casts reuse the same source direction clips. Diagonal input keeps both
        // displacement components; actor facing is a separate server-confirmed field.
        forward=Integer.signum(forward);strafe=Integer.signum(strafe);if(forward==0&&strafe==0)forward=-1;
        double yaw=Math.toRadians(p.getYRot());var s=state(p);s.direction=new Vec3(-Math.sin(yaw)*forward+Math.cos(yaw)*strafe,0,Math.cos(yaw)*forward+Math.sin(yaw)*strafe).normalize();
        GuardianSlideEvents.cancelForAbility(p);boolean gambler=choice(p,"class")==1;
        // classCast consumes the marks. Retain this body's identity in the original action packet.
        // 245298 8080340E method 3: missing support provider or mode 1
        // selects mask 1. MC supplies ordinary support from the accepted actor.
        int markedBody=!SolarPassives.markedDodge(p)?0:p.onGround()
            ?GuardianActionPacket.CRACKSHOT_SUPPORTED:GuardianActionPacket.CRACKSHOT_AIR;
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),gambler?440:360);ArmorEffects.classCast(p);
        // Official 9.1.5 activation event, independent of the original clip's empty event list.
        if(!gambler)MarksmanDodgeSample.activate(p);
        int action=gambler?GamblerDodgeMotion.action(forward,strafe):MarksmanDodgeSample.action(forward,strafe);
        start(p,s,action,gambler?HunterActionRules.GAMBLER_TICKS:MarksmanDodgeSample.DURATION,
            markedBody==0?action:markedBody);
        if(s.actionPacket!=null){VoidPassives.dodge(p);ArcPassives.dodged(p);}
        if(s.actionPacket!=null){
            switch(GuardianLoadouts.current(p).element()){
                case ARC -> NativeArcAbilityEvents.oneShot(p,s.actionPacket.instance(),gambler?426473317L:426473316L);
                case VOID -> NativeArcAbilityEvents.oneShot(p,s.actionPacket.instance(),gambler?2816982785L:2816982784L);
                default -> {}
            }
        }
    }
    private static void landfall(ServerPlayer p){
        Vec3 center=p.position().add(0,.15,0);
        for(var target:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(LANDFALL_RADIUS),t->MeleeCombat.enemy(p,t))){
            if(target.getBoundingBox().distanceToSqr(center)>LANDFALL_RADIUS*LANDFALL_RADIUS
                    ||!MeleeCombat.visible(p,center,target.getBoundingBox().getCenter()))continue;
            if(SkillElementCombat.hurt(p,target,ArmorStat.SUPER,GuardianElement.ARC,12,null))
                com.atlanticpho.destiny2mod.combat.SourcePerkBridge.abilityJolt(p,target);
        }
    }
    private static void stormBlink(ServerPlayer p,State s,int active){
        long now=p.level().getGameTime();
        if(s.action==31||s.superCastIdentity==0||now<s.blinkReady||active<=BLINK_COST||p.isInWaterOrBubble())return;
        var forward=Vec3.directionFromRotation(0,p.getYRot());
        var to=GuardianMobility.blinkDestination(p,forward);
        if(to.distanceToSqr(p.position())<.25)return;
        s.blinkReady=now+BLINK_INTERVAL;
        p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),active-BLINK_COST);
        p.connection.teleport(to.x,to.y,to.z,p.getYRot(),p.getXRot());
        p.fallDistance=0;
        FistsAbilities.sync(p);
    }
    static boolean stormGlideInput(ServerPlayer p,GuardianGlideInputPacket input){
        var s=STATES.get(p.getUUID());
        if(s==null||!s.belongsTo(p)||s.glideMotion==null||s.glide<=0)return false;
        var f=s.glideMotion;
        if(!WarlockGlideRules.accepts(f.packet.instance(),f.started,f.packet.duration(),p.level().getGameTime(),input))return false;
        f.glideForward=input.forward();f.glideLeft=input.left();f.inputSequence++;return true;
    }
    public static boolean jump(ServerPlayer p){
        if(!GuardianPlayerInstances.claim(p))return false;
        if(kind(p)==GuardianClass.TITAN)return false;
        if(!eligible(p))return true;
        // 超能中取消全部空中跳限制：不查 ARC_BUSY、不查 4 tick 去抖、不查空中跳次数，
        // 滑翔中再按也是重新起跳（而不是只取消滑翔）。
        boolean inSuper=p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0&&kind(p)==GuardianClass.WARLOCK;
        var existing=STATES.get(p.getUUID());
        if(inSuper&&(existing==null||existing.superCastIdentity==0||existing.action==31||existing.attackPhase!=0))return true;
        boolean hunterIdleSuper=kind(p)==GuardianClass.HUNTER&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0
            &&existing!=null&&(existing.action==0||existing.action==28||existing.action==ARC_STAFF_GUARD);
        if(!inSuper&&(!GuardianMovementEvents.canAirJump(p)||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0&&!hunterIdleSuper))return true;
        var s=state(p);long now=p.level().getGameTime();
        if(!inSuper&&now-p.getData(ModAttachmentTypes.LAST_AIR_JUMP.get())<4)return true;
        p.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),now);
        if(!inSuper&&kind(p)==GuardianClass.WARLOCK&&s.glide>0){s.glide=0;s.glideMotion=null;GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.GLIDE);return true;}
        var equipped=GuardianMobility.selected(p);
        if(equipped==null||!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.canUseSelected(p,2))return true;
        int style=switch(equipped.mode()){case STRAFE_JUMP->1;case TRIPLE_JUMP->2;case BLINK->3;default->0;};
        if(kind(p)==GuardianClass.HUNTER&&style==3){
            if(HunterSkills.blink(p,hunterIdleSuper?s.actionPacket:null)&&hunterIdleSuper){s.actionPacket=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.CLASS);s.action=0;s.attackKind=0;s.jumpAnim=HunterActionRules.BLINK_TICKS;p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);}
            return true;
        }
        if(!inSuper){int used=p.getData(ModAttachmentTypes.AIR_JUMPS.get()),max=kind(p)==GuardianClass.HUNTER?HunterActionRules.maxAirJumps(style):1;if(used>=max)return true;
            p.setData(ModAttachmentTypes.AIR_JUMPS.get(),used+1);}
        var v=p.getDeltaMovement();
        if(kind(p)==GuardianClass.HUNTER){
            if(hunterIdleSuper){s.action=0;s.attackKind=0;s.jumpAnim=HunterActionRules.JUMP_TICKS;p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);}
            double y=style==0?.72:.52;var dir=p.getLookAngle().multiply(1,0,1).normalize();motion(p,new Vec3(v.x,y,v.z).add(style==1?dir.scale(.18):Vec3.ZERO));
            GuardianActionPacket jump;
            if(hunterIdleSuper){
                classVisual(p,s,HUNTER_JUMP,now,HunterActionRules.JUMP_TICKS,0,0,true);
                jump=s.actionPacket;
            }else{
                jump=GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.HUNTER_JUMP,HUNTER_JUMP,now,HunterActionRules.JUMP_TICKS,0,0);
                GuardianActionAuthority.send(p,jump);
            }
            long inventory=equipped.inventoryHash();
            NativeArcAbilityEvents.oneShot(p,jump.instance(),inventory);
        }
        else {
            s.glide=GLIDE_TICKS;
            s.glideInSuper=inSuper;
            if(inSuper){
                s.actionPacket=GuardianActionAuthority.phase(p,GuardianActionAuthority.Channel.CLASS,s.actionPacket,38,now,GLIDE_TICKS,0,0,GuardianActionPacket.STORM_GLIDE_ENTER_BODY);
                s.glidePacket=s.actionPacket;
                GuardianActionAuthority.send(p,s.glidePacket);
            }
            else {s.glidePacket=GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.GLIDE,38,now,GLIDE_TICKS,0,0);GuardianActionAuthority.send(p,s.glidePacket);}
            s.glideMotion=GuardianMobility.stormGlide(p,equipped,s.glidePacket);
            GuardianMobility.advanceGlide(p,s.glideMotion,0,false);
        }
        GuardianMovementEvents.sync(p,"");return true;
    }
    private static void finishStormChannel(ServerPlayer p,State s){
        NativeArcAbilityEvents.stormDischarge(p,s.superCastIdentity,false,null,java.util.List.of());
        s.attackKind=0;s.attackTicks=0;s.stormTarget=null;s.stormHits=0;
        superStart(p,s,37,STORM_DISCHARGE_EXIT_TICKS);s.attackPhase=3;
    }
    private static void stormStrike(ServerPlayer p,State s){
        var from=p.getEyePosition();LivingEntity best=null;double distance=10;
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(10),x->MeleeCombat.enemy(p,x))){var d=target.getEyePosition().subtract(from);if(d.length()<distance&&d.normalize().dot(p.getLookAngle())>.75&&MeleeCombat.visible(p,from,target.getEyePosition())){best=target;distance=d.length();}}
        if(s.stormTarget!=best){s.stormTarget=best;s.stormHits=0;}
        if(best==null){
            NativeArcAbilityEvents.stormDischarge(p,s.superCastIdentity,true,null,java.util.List.of());
            return;
        }
        var branches=new java.util.ArrayList<Integer>();
        // MC damage ramp, scoped to consecutive ticks on the same primary.
        float damage=12+2*Math.min(s.stormHits,3);
        var center=best.getBoundingBox().getCenter();
        if(SkillElementCombat.hurt(p,best,ArmorStat.SUPER,GuardianElement.ARC,damage,null))s.stormHits++;
        for(var other:p.level().getEntitiesOfClass(LivingEntity.class,best.getBoundingBox().inflate(3),x->MeleeCombat.enemy(p,x)))
            if(other!=best&&other.getBoundingBox().distanceToSqr(center)<=9&&MeleeCombat.visible(p,best.getEyePosition(),other.getEyePosition())){
                SkillElementCombat.hurt(p,other,ArmorStat.SUPER,GuardianElement.ARC,damage*.5f,null);
                branches.add(other.getId());
            }
        NativeArcAbilityEvents.stormDischarge(p,s.superCastIdentity,true,best,branches);
    }
    /** 术士充能近战·连锁闪电：先击中准星前方更远处的目标（震颤），再从它身上向附近目标连锁。 */
    static void chainLightning(ServerPlayer p,long castIdentity){
        var from=p.getEyePosition();double reach=ArcAbilityRules.CHAIN_RANGE;var to=from.add(p.getLookAngle().scale(reach));
        Vec3 stop=p.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();
        var barricade=BarricadeEntity.trace(p.level(),from,stop);
        if(barricade!=null)stop=barricade.getLocation();
        LivingEntity primary=null;Vec3 primaryImpact=null;double closest=from.distanceToSqr(stop);
        for(var e:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(from,stop).inflate(.4),x->MeleeCombat.enemy(p,x))){
            var box=e.getBoundingBox().inflate(.25);var hit=box.contains(from)?Optional.of(from):box.clip(from,stop);
            if(hit.isEmpty())continue;
            double d=from.distanceToSqr(hit.get());if(d<closest){closest=d;primary=e;primaryImpact=hit.get();}
        }
        if(primary==null){
            ChainLightningHitPacket.flightOnly(p,castIdentity,from,stop);
            return;
        }
        Vec3 center=primary.getBoundingBox().getCenter();
        int branches=ArcAbilityRules.chainBranches(p.getData(ModAttachmentTypes.AMPLIFIED.get())>0);
        if(!ArmorEffects.hurt(p,primary,ArmorStat.MELEE,ArcAbilityRules.CHAIN_DAMAGE,p.damageSources().playerAttack(p))){
            ChainLightningHitPacket.flightOnly(p,castIdentity,from,primaryImpact);
            return;
        }
        ChainLightningHitPacket.publish(p,castIdentity,primary,from,primaryImpact,true);
        com.atlanticpho.destiny2mod.combat.SourcePerkBridge.meleeJolt(p,primary);
        primary.knockback(.3,-p.getLookAngle().x,-p.getLookAngle().z);
        // 击杀即进入**增幅**（本模组的 Amplified 近似）：下一次连锁闪电多放一串。
        if(!primary.isAlive())p.setData(ModAttachmentTypes.AMPLIFIED.get(),ArcAbilityRules.CHAIN_AMP_TICKS);
        Set<LivingEntity> struck=new HashSet<>();
        struck.add(primary);
        var tips=new Vec3[branches];
        Arrays.fill(tips,center);
        for(int jump=0;jump<ArcAbilityRules.CHAIN_COUNT;jump++){
            for(int branch=0;branch<branches;branch++){
                if(tips[branch]==null)continue;
                Vec3 previous=tips[branch];
                var next=nextChainTarget(p,previous,struck);
                tips[branch]=null;
                if(next==null)continue;
                struck.add(next);
                if(ArmorEffects.hurt(p,next,ArmorStat.MELEE,ArcAbilityRules.CHAIN_JUMP_DAMAGE,p.damageSources().indirectMagic(p,p))){
                    tips[branch]=next.getBoundingBox().getCenter();
                    ChainLightningHitPacket.publish(p,castIdentity,next,previous,tips[branch],false);
                }
            }
        }
    }
    private static LivingEntity nextChainTarget(ServerPlayer owner,Vec3 source,Set<LivingEntity> struck){
        double nearest=ArcAbilityRules.CHAIN_JUMP_RADIUS*ArcAbilityRules.CHAIN_JUMP_RADIUS;
        var bounds=AABB.ofSize(source,2d*ArcAbilityRules.CHAIN_JUMP_RADIUS,2d*ArcAbilityRules.CHAIN_JUMP_RADIUS,2d*ArcAbilityRules.CHAIN_JUMP_RADIUS);
        LivingEntity result=null;
        for(var enemy:owner.level().getEntitiesOfClass(LivingEntity.class,bounds,e->!struck.contains(e)&&MeleeCombat.enemy(owner,e))){
            var target=enemy.getBoundingBox().getCenter();
            double distance=source.distanceToSqr(target);
            if(distance<nearest&&MeleeCombat.visible(owner,source,target)){
                result=enemy;
                nearest=distance;
            }
        }
        return result;
    }
    private static void tickNativeDodge(ServerPlayer p,State s){
        int action=s.action;
        s.elapsed=(int)Math.clamp(p.level().getGameTime()-s.actionStart,0,s.duration);
        double delta=HunterActionRules.nativeGambler(action)?GamblerDodgeMotion.distance(action,s.elapsed)-GamblerDodgeMotion.distance(action,s.nativeMotionTick)
            :MarksmanDodgeSample.distance(action,s.elapsed)-MarksmanDodgeSample.distance(action,s.nativeMotionTick);
        int reward=HunterActionRules.dodgeRewardTick(true);
        boolean crossedReward=s.nativeMotionTick<reward&&s.elapsed>=reward;
        s.nativeMotionTick=s.elapsed;
        // Use the last collision-resolved server position. Ordinary movement packets
        // must not advance the clip a second time.
        MarksmanDodgeSample.move(p,s.nativePosition.add(s.direction.scale(delta)));
        s.nativePosition=p.position();
        // Retained MC reward tick/radius, not an attributed original marker.
        if(HunterActionRules.nativeGambler(action)&&crossedReward){
            boolean near=!p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(8),
                x->MeleeCombat.enemy(p,x)&&MeleeCombat.visible(p,p.getEyePosition(),x.getEyePosition())).isEmpty();
            if(GuardianLoadouts.isArc(p)||SolarPassives.solar(p)||StasisPassives.active(p))NativeHunterDodgeRewards.arcRefund(p,near);
            else if(near)NativeHunterDodgeRewards.grant(p);
        }
    }
    private static boolean insideRift(State s,LivingEntity target){
        return s.rift!=null&&target.level()==s.level
            &&target.position().distanceToSqr(s.rift)<ArcAbilityRules.RIFT_RADIUS*ArcAbilityRules.RIFT_RADIUS
            &&MeleeCombat.visible(s.owner,s.rift.add(0,.2,0),target.getBoundingBox().getCenter());
    }
    /** Select one actual friendly field. The victim, not the final blow's
     * location or the killer's position, determines the ammo credit. */
    private static State empoweringField(ServerPlayer beneficiary,LivingEntity occupant){
        State best=null;
        long now=beneficiary.level().getGameTime();
        for(State field:STATES.values()){
            if(field.level!=beneficiary.level()||field.rift==null||field.riftStyle!=1
                ||now>=field.riftUntil||now<field.riftUntil-ArcAbilityRules.RIFT_TICKS
                ||best!=null&&best.owner.getId()<field.owner.getId())continue;
            var caster=field.owner;
            if((caster==beneficiary||caster.isAlliedTo(beneficiary))&&field.belongsTo(caster)
                &&eligible(caster)&&GuardianPlayerInstances.canPublish(caster)&&insideRift(field,occupant))best=field;
        }
        return best;
    }
    public static boolean grantsAmmoCredit(ServerPlayer killer,LivingEntity victim){
        return empoweringField(killer,victim)!=null||NativeClassGameplay.empoweringCredit(killer,victim);
    }
    /** Fixed MC field deadline shared with the actual original-field publisher.
     * Runs before a roaming super can return from this class's body update. */
    private static void tickRift(ServerPlayer p,State s){
        if(s.riftTicks<=0||s.rift==null)return;
        long now=p.level().getGameTime();
        s.riftTicks=(int)Math.clamp(s.riftUntil-now,0,ArcAbilityRules.RIFT_TICKS);
        if(now<s.riftUntil-ArcAbilityRules.RIFT_TICKS||s.riftTicks==0){s.riftTicks=0;s.rift=null;return;}
        if(now<s.riftNextPulse)return;
        // Preserve the release-relative 10-tick cadence without catching up old healing bursts.
        s.riftNextPulse+=((now-s.riftNextPulse)/10+1)*10;
        for(var ally:p.serverLevel().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(s.rift,2d*ArcAbilityRules.RIFT_RADIUS,2d*ArcAbilityRules.RIFT_RADIUS,2d*ArcAbilityRules.RIFT_RADIUS),
                a->a.isAlive()&&!a.isSpectator()&&(a==p||p.isAlliedTo(a)))){
            if(ally instanceof ServerPlayer visitor&&ArcPassives.has(p,ArcPassives.SOUL)&&insideRift(s,ally))ArcPassives.soul(p,visitor);
            if(s.riftStyle==0){
                if(insideRift(s,ally))com.atlanticpho.destiny2mod.combat.SourceHealing.heal(p,ally,1.5f);
                continue;
            }
            if(ally instanceof ServerPlayer guardian){
                if(empoweringField(guardian,guardian)!=s)continue;
                // MC tuning: ten extra recovery ticks per accepted ten-tick pulse.
                // Use each ability's charge owner, including a partially filled reserve.
                VoidPassives.grenadeEnergy(guardian,10);
                NativeMeleeGameplay.refundTicks(guardian,10);
                VoidPassives.classEnergy(guardian,10);
            }else if(!insideRift(s,ally))continue;
            var data=ally.getPersistentData();
            data.putLong("d2_empowered_until",Math.max(data.getLong("d2_empowered_until"),now+15));
        }
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        if(!GuardianPlayerInstances.claim(p))return;
        var prior=STATES.get(p.getUUID());if(prior!=null&&!prior.belongsTo(p)){cancel(prior.owner);return;}
        if(prior!=null&&GuardianLoadouts.isArc(p)&&kind(p)==GuardianClass.WARLOCK){
            if(eligible(p))tickRift(p,prior);
            else if(prior.riftTicks>0){prior.riftTicks=0;prior.rift=null;NativeArcRiftLifecycle.clear(p);}
        }
        if(NativeRoamingSupers.owns(p))return;
        // Shared imported dodge only: other Arc skills do not run in a different element.
        if(!GuardianLoadouts.isArc(p)){
            if(prior==null)return;
            if(!dodgeEligible(p)||!HunterActionRules.nativeDodge(prior.action)){cancel(p);return;}
            tickNativeDodge(p,prior);
            p.setData(ModAttachmentTypes.ARC_BUSY.get(),Math.max(0,prior.duration-prior.elapsed));
            if(prior.elapsed>=prior.duration){prior.action=0;GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.CLASS,prior.actionPacket);STATES.remove(p.getUUID(),prior);GuardianAbilities.sync(p);}
            else if(p.tickCount%5==0)GuardianAbilities.sync(p);
            return;
        }
        if(!eligible(p)){if(STATES.containsKey(p.getUUID()))cancel(p);return;}
        var s=state(p);if(s.attackLock>0)s.attackLock--;if(s.comboTicks>0&&--s.comboTicks==0)s.combo=0;
        // Shared SourcePerkBridge owns the timer for every class, including Titan.
        int active=p.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
        boolean staffEnds=false;
        boolean stormEnds=false;
        if(active>0){
            boolean staffGuard=kind(p)==GuardianClass.HUNTER&&s.action==ARC_STAFF_GUARD;
            boolean heldGuard=staffGuard&&s.attackKind==6&&HunterActionRules.freshHold(p.level().getGameTime(),s.holdTick);
            // Settle the complete tick cost once. End events and the published
            // budget must describe the same state, including the last guard tick.
            int remaining=Math.max(0,active-(heldGuard?2:1));
            p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),remaining);p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,6,1,false,false));p.addEffect(new MobEffectInstance(MobEffects.JUMP,6,1,false,false));
            if(s.jumpAnim>0)s.jumpAnim--;if(s.landAnim>0)s.landAnim--;
            if(kind(p)==GuardianClass.WARLOCK&&(s.attackPhase==1||s.attackPhase==2)){
                if(s.attackKind==0||!HunterActionRules.freshHold(p.level().getGameTime(),s.holdTick)){
                    finishStormChannel(p,s);
                }else{
                    if(--s.attackTicks<=0){s.attackTicks=10;stormStrike(p,s);}
                }
            }
            if(kind(p)==GuardianClass.WARLOCK&&s.action==0){
                if(s.attackPhase==1&&remaining>0){
                    superStart(p,s,36,remaining);
                    s.attackPhase=2;
                }
                else if(s.attackPhase==3)s.attackPhase=0;
            }
            if(remaining>0&&staffGuard&&!heldGuard){s.attackKind=0;start(p,s,28,HunterActionRules.STAFF_IDLE);}
            if(remaining==0&&kind(p)==GuardianClass.HUNTER&&s.superCastIdentity!=0)staffEnds=true;
    else if(remaining==0&&kind(p)==GuardianClass.WARLOCK)stormEnds=true;
            else if(remaining==0){s.action=0;s.attackPhase=0;s.attackKind=0;p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.CLASS);FistsAbilities.sync(p);}
            else if(s.action==0&&s.attackPhase==0&&s.jumpAnim==0&&s.landAnim==0&&s.glide==0){
                if(kind(p)==GuardianClass.WARLOCK)superStart(p,s,32,remaining);
                else start(p,s,28,40);
            }}
        else p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),Math.min(FistsRules.CHARGE,p.getData(ModAttachmentTypes.SUPER_CHARGE.get())+1));
        if(s.glide>0){if(p.onGround()||p.isInWaterOrBubble()||(s.action!=0&&s.action!=32&&s.action!=28)){if(p.onGround()&&kind(p)==GuardianClass.WARLOCK){s.landAnim=3;
            if(s.glideInSuper&&s.glidePacket!=null&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0){
                s.landAnim=GuardianActionPacket.STORM_GLIDE_EXIT_TICKS;
                if(s.action==32){s.action=0;p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);}
                s.actionPacket=GuardianActionAuthority.phase(p,GuardianActionAuthority.Channel.CLASS,s.actionPacket,39,p.level().getGameTime(),
                        s.landAnim,0,0,GuardianActionPacket.STORM_GLIDE_EXIT_BODY,s.glidePacket.start());
                GuardianActionAuthority.send(p,s.actionPacket);
            }
            else if(!s.glideInSuper){s.glidePacket=GuardianActionAuthority.phase(p,GuardianActionAuthority.Channel.GLIDE,s.glidePacket,39,p.level().getGameTime(),3,0,0);GuardianActionAuthority.send(p,s.glidePacket);}}
            s.glide=0;s.glideMotion=null;}else{
                GuardianMobility.advanceGlide(p,s.glideMotion,p.level().getGameTime()-s.glidePacket.start(),false);
                if(--s.glide==0)s.glideMotion=null;
            }
        }

        if(s.action!=0){int a=s.action;
            if(HunterActionRules.nativeDodge(a))tickNativeDodge(p,s);
            else s.elapsed++;
            // 裂痕（24）：**空中也照常释放**（原来一旦离地且 t<16 就整段取消，正是"空中放第三人称动作释放失败"）。
            if(a==24)p.setSprinting(false);
            if(a==24&&s.elapsed==16){s.rift=p.position();s.riftTicks=ArcAbilityRules.RIFT_TICKS;s.riftUntil=p.level().getGameTime()+ArcAbilityRules.RIFT_TICKS;s.riftNextPulse=p.level().getGameTime()+10;s.riftStyle=s.castRiftStyle;p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),900);ArmorEffects.classCast(p);ArcPassives.soul(p,p);NativeArcRiftLifecycle.deployed(p,s.actionPacket,s.riftStyle,s.rift);}
            if(a==9&&s.elapsed==6)MeleeCombat.strike(p,3,6,false);
            if(a==25&&s.elapsed==6){
                MeleeCombat.strike(p,3,10+4*s.combo,true,(victim,contact,applied)->{
                    if(!applied)return;
                    if(!victim.isAlive()){
                        s.combo=Math.min(3,s.combo+1);
                        s.comboTicks=400;
                        p.heal(6);
                        int period=choice(p,"class")==1?440:360;
                        int refund=NativeHunterDodgeRewards.arcTicks(p,ArmorStat.CLASS,period,true);
                        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),
                            Math.max(0,p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())-refund));
                        GuardianAbilities.sync(p);
                    }
                });
            }
            // Ball Lightning crosses its source projectile request time. Chain Lightning uses its MC release tick.
            if(a==26||a==40){
                long inventory=a==26?1232050830L:1232050831L;
                if(s.elapsed==NativeMeleeGameplay.profile(inventory).releaseTick())
                    NativeMeleeGameplay.release(p,inventory,s.actionPacket.instance());
            }
            if(kind(p)==GuardianClass.HUNTER){
                if(s.staffMotion!=null&&(!NativeArcStaffAttackSource.action(a)||!s.staffMotion.advance(p)))s.staffMotion=null;
                if(a==ARC_STAFF_AIR_SLAM&&s.elapsed>=5&&!s.staffImpact){
                    motion(p,new Vec3(p.getDeltaMovement().x*.85,-1.25,p.getDeltaMovement().z*.85));
                }
                if(s.elapsed==HunterActionRules.strikeTick(a)&&a!=ARC_STAFF_AIR_SLAM){staffStrike(p,s.direction,s.staffSource!=null?s.staffSource.heavy():a==30,s.staffComboHeavy);s.staffImpact=true;}
                if(a==ARC_STAFF_AIR_SLAM&&!s.staffImpact&&s.elapsed>=HunterActionRules.STAFF_AIR_HIT&&p.onGround()){
                    staffStrike(p,s.direction,true,true);s.staffImpact=true;
                }
            }
            if(NativeArcStaffAttackSource.action(a)&&s.staffPending!=null&&s.elapsed>=s.staffPending.transitionTick()){
                var next=s.staffPending;s.staffPending=null;
                boolean support=staffSupported(p);
                if(next.source().contact(support)&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0){
                    if(startStaffSource(p,s,next.next(),p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())))a=s.action;
                }
            }
            // storm_attack 的连锁伤害已移到超能分支的 attackPhase 计时器，见 stormStrike。
            p.setData(ModAttachmentTypes.ARC_BUSY.get(),Math.max(0,s.duration-s.elapsed));if(s.elapsed>=s.duration){if(a==25)NativeArcAbilityEvents.end(p,s.actionPacket.instance());s.action=0;p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);}
        }
        if(staffEnds||stormEnds){
            NativeArcAbilityEvents.end(p,s.superCastIdentity);
            s.superCastIdentity=0;
        }
        if(staffEnds) {
            s.action=0;s.attackKind=0;s.attackPhase=0;s.staffSource=null;s.staffPending=null;s.staffMotion=null;
            p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
            GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.CLASS);
            FistsAbilities.sync(p);
        } else if(stormEnds){
            // The hold clip can reach its published deadline in the action tick above.
            // The channel still owes its release until an actual release or expiry settles it.
            s.glide=0;s.glideMotion=null;
            boolean channelWasOpen=s.attackPhase==1||s.attackPhase==2;
            s.attackKind=0;s.attackPhase=0;s.attackTicks=0;s.attackLock=0;s.stormTarget=null;s.stormHits=0;
            if(channelWasOpen)superStart(p,s,37,STORM_DISCHARGE_EXIT_TICKS);
            else if(s.action!=37){
                GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.CLASS,s.actionPacket);
                s.action=0;
                p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
            }
            FistsAbilities.sync(p);
        } else if(p.tickCount%5==0)FistsAbilities.sync(p);
    }
    /** MC contact bridge: a zero-displacement movement packet can clear the last
     * vertical-collision flag while the player remains supported by the floor. */
    private static boolean staffSupported(ServerPlayer p){
        var box=p.getBoundingBox();
        return p.onGround()&&p.level().getBlockCollisions(p,new AABB(box.minX,box.minY-1.0E-6,box.minZ,box.maxX,box.minY,box.maxZ)).iterator().hasNext();
    }
    private static void staffRequest(ServerPlayer p,State s,int slot,int active){
        if(slot!=2&&slot!=4&&slot!=5&&slot!=6||s.action==27)return;
        boolean heavy=slot==2||slot==4,support=staffSupported(p);
        if(NativeArcStaffAttackSource.action(s.action)){
            if(slot==6||s.staffPending!=null)return;
            var follow=NativeArcStaffAttackSource.followup(s.staffSource,heavy,support,s.elapsed);
            if(follow==null)return;
            if(s.elapsed>=follow.transitionTick())startStaffSource(p,s,follow.next(),active);
            else s.staffPending=follow;
            return;
        }
        if(s.attackLock>0||s.action!=0&&s.action!=28&&s.action!=ARC_STAFF_GUARD)return;
        if(slot==6){
            // Held input owns guard. Only actual incoming projectile contacts grant charge.
            s.attackKind=6;s.holdTick=p.level().getGameTime();
            if(s.action!=ARC_STAFF_GUARD)start(p,s,ARC_STAFF_GUARD,240);
            return;
        }
        startStaffSource(p,s,NativeArcStaffAttackSource.start(support,heavy),active);
    }
    private static boolean startStaffSource(ServerPlayer p,State s,NativeArcStaffAttackSource.Route source,int active){
        int cost=source.heavy()?14:5;
        if(s.superCastIdentity==0||active<cost+source.hostLifetime())return false;
        s.attackKind=0;s.attackPhase=0;s.jumpAnim=0;s.staffImpact=false;
        s.staffComboHeavy=source.heavy()&&s.staffSource!=null&&NativeArcStaffAttackSource.action(s.action);
        s.direction=p.getLookAngle();s.staffSource=source;s.staffPending=null;
        // Packet lifetime follows the original body; independent MC damage/landing and accepted-input tail remain server-side.
        p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),active-cost);
        start(p,s,source.action(),source.duration());s.duration=source.hostLifetime();s.attackLock=s.duration;
        s.staffMotion=NativeCastTranslations.attack(s.actionPacket,p.getYRot(),GuardianActionAuthority.Channel.CLASS);
        return true;
    }
    private static void staffStrike(ServerPlayer p,Vec3 direction,boolean heavy,boolean blind){
        Vec3 center=heavy?p.position().add(0,.15,0):p.getEyePosition();
        Vec3 flat=direction.multiply(1,0,1).normalize();double reach=heavy?4:3.8;
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(reach),x->MeleeCombat.enemy(p,x))){
            Vec3 delta=target.getBoundingBox().getCenter().subtract(center);
            if(delta.length()>reach||!heavy&&delta.multiply(1,0,1).normalize().dot(flat)<.05||!MeleeCombat.visible(p,center,target.getBoundingBox().getCenter()))continue;
            boolean applied=ArmorEffects.hurt(p,target,ArmorStat.SUPER,heavy?36:24,p.damageSources().playerAttack(p));
            if(blind&&applied)MeleeCombat.blind(target,ArcAbilityRules.BLIND_TICKS);
            target.knockback(heavy?.65:.35,-flat.x,-flat.z);
        }
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGH)
    public static void staffGuard(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event){
        if(!(event.getRayTraceResult() instanceof EntityHitResult hit)||!(hit.getEntity() instanceof ServerPlayer p))return;
        var s=STATES.get(p.getUUID());
        if(s==null||s.action!=ARC_STAFF_GUARD||s.attackKind!=6||s.superCastIdentity==0||!s.belongsTo(p)
            ||!GuardianPlayerInstances.canPublish(p)||!eligible(p)||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())<=0
            ||!HunterActionRules.freshHold(p.level().getGameTime(),s.holdTick))return;
        var shot=event.getProjectile();
        if(shot.isRemoved()||shot.level()!=p.level()||shot.getOwner()==p)return;
        var incoming=shot.getDeltaMovement();
        if(incoming.normalize().dot(p.getLookAngle())>-.15)return;
        if(!shot.deflect(net.minecraft.world.entity.projectile.ProjectileDeflection.AIM_DEFLECT,p,p,true))return;
        event.setCanceled(true);
        shot.setDeltaMovement(p.getLookAngle().scale(incoming.length()));
        shot.hurtMarked=true;
        com.atlanticpho.destiny2mod.combat.SourcePerkBridge.addBoltCharge(p,1);
    }
    static boolean ownsSuper(ServerPlayer p){
        var state=STATES.get(p.getUUID());
        return state!=null&&state.belongsTo(p)&&state.superCastIdentity!=0;
    }
    public static GuardianActionPacket trackingAction(ServerPlayer p){
        var s=STATES.get(p.getUUID());
        var packet=GuardianPlayerInstances.canPublish(p)&&s!=null&&s.belongsTo(p)&&s.action!=0?s.actionPacket:null;
        if(packet!=null&&NativeArcStaffAttackSource.action(packet.action())){
            long now=p.level().getGameTime();if(now-packet.start()>=packet.duration())return null;
            return packet.publishedAt(now);
        }
        return packet;
    }
    @SubscribeEvent public static void hunterDimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){
        if(event.getEntity() instanceof ServerPlayer p&&kind(p)==GuardianClass.HUNTER){cancel(p);HunterSkills.cancel(p);}
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void nativeDodgeTeleport(net.neoforged.neoforge.event.entity.EntityTeleportEvent.TeleportCommand event){
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer p))return;
        var s=STATES.get(p.getUUID());
        // A command teleport replaces this sample's trajectory. Our ordinary
        // connection.teleport corrections do not publish TeleportCommand events.
        if(s!=null&&s.belongsTo(p)&&HunterActionRules.nativeDodge(s.action))cancel(p);
    }
    @SubscribeEvent public static void hunterLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer p&&kind(p)==GuardianClass.HUNTER)cancel(p);
    }
    private static void continueTick(ServerPlayer p){GuardianAbilities.sync(p);}
    public static void cancel(ServerPlayer p){NativeArcRiftLifecycle.clear(p);var s=STATES.get(p.getUUID());if(s==null||s.owner!=p||!STATES.remove(p.getUUID(),s))return;if(s.action==25&&s.actionPacket!=null)NativeArcAbilityEvents.stop(p,s.actionPacket.instance());if(s.superCastIdentity!=0){NativeArcAbilityEvents.stop(p,s.superCastIdentity);s.superCastIdentity=0;}s.attackKind=0;s.attackPhase=0;s.attackTicks=0;s.jumpAnim=0;s.landAnim=0;p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.CLASS);GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.GLIDE);GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.HUNTER_JUMP);FistsAbilities.sync(p);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){STATES.clear();}
    @SubscribeEvent public static void kill(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){if(e.getSource().getEntity() instanceof ServerPlayer p&&eligible(p)&&e.getEntity()!=p&&!p.isAlliedTo(e.getEntity())&&(!(e.getEntity() instanceof net.minecraft.world.entity.player.Player other)||p.canHarmPlayer(other))){p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),Math.min(FistsRules.CHARGE,p.getData(ModAttachmentTypes.SUPER_CHARGE.get())+ArmorEffects.superGain(p,120)));FistsAbilities.sync(p);}}
    private ArcClassAbilities(){}
}
