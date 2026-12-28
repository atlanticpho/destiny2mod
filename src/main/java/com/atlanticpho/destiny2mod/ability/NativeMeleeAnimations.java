package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.armor.GuardianSlideEvents;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Source body playback and one server-owned MC gameplay release gate.
 * Original event semantics remain separate from explicit MC release profiles. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeMeleeAnimations {
    public record Entry(long inventoryHash,GuardianClass kind,GuardianElement element,
                        String title,String clip,int action,int duration) {
        private boolean arcHunter(){return kind==GuardianClass.HUNTER && element==GuardianElement.ARC;}
        public int requestSlot(int gesture,boolean chargeReady){
            if(gesture==MeleeInput.TAP && arcHunter())return MeleeInput.TAP;
            if(gesture==MeleeInput.NONE)return MeleeInput.NONE;
            if(chargeReady)return MeleeInput.HOLD;
            return !arcHunter() && NativeMeleeGameplay.profile(inventoryHash)==null ? MeleeInput.HOLD : MeleeInput.NONE;
        }
    }
    // 80C30F9F +12352 -> 38D8 +13696 -> row 13952. The zero-support
    // candidate is examined first and equal priority cannot replace it.
    // This variant is not a second selectable melee in the loadout.
    private static final Entry PHANTOM_AIR=new Entry(1139822080L,GuardianClass.HUNTER,GuardianElement.VOID,
            "鬼灵激涌","native_245048_phantom_surge_b55a",NATIVE_PHANTOM_SURGE_AIR,18);
    public static final String ARC_HUNTER_CLIP="native_245048_snare_a80a";
    private static final List<Entry> ENTRIES=List.of(
        new Entry(2543177538L,GuardianClass.WARLOCK,GuardianElement.STASIS,"半影冲击","native_245048_penumbral_blast_ab56",NATIVE_PENUMBRAL_BLAST,23),
        new Entry(4220332374L,GuardianClass.TITAN,GuardianElement.VOID,"圣盾投掷","native_245048_shield_throw_abca",NATIVE_SHIELD_THROW,17),
        new Entry(2299867342L,GuardianClass.WARLOCK,GuardianElement.VOID,"口袋奇点","native_245048_pocket_singularity_abcb",NATIVE_POCKET_SINGULARITY,20),
        new Entry(4016776975L,GuardianClass.HUNTER,GuardianElement.SOLAR,"权衡飞刀","native_245048_weighted_knife_ab51",NATIVE_WEIGHTED_KNIFE,28),
        new Entry(4016776972L,GuardianClass.HUNTER,GuardianElement.SOLAR,"飞刀戏法","native_245048_knife_trick_ab11",NATIVE_KNIFE_TRICK,18),
        new Entry(852252789L,GuardianClass.TITAN,GuardianElement.SOLAR,"投掷飞锤","native_245048_throwing_hammer_ab1d",NATIVE_THROWING_HAMMER,18),
        new Entry(1470370539L,GuardianClass.WARLOCK,GuardianElement.SOLAR,"星界之火","native_245048_celestial_fire_ab4d",NATIVE_CELESTIAL_FIRE,18),
        new Entry(1470370538L,GuardianClass.WARLOCK,GuardianElement.SOLAR,"焚烧响指","native_245048_incinerator_snap_abef",NATIVE_INCINERATOR_SNAP,18),
        new Entry(2028772231L,GuardianClass.TITAN,GuardianElement.STASIS,"战栗打击","native_245048_shiver_strike_ab67",NATIVE_SHIVER_STRIKE,40),
        // Empty clips below retain the existing MC punch. Source-bound rows
        // use independently selected identities even when an original clip is shared.
        new Entry(2716335211L,GuardianClass.HUNTER,GuardianElement.ARC,"组合打击",ARC_HUNTER_CLIP,25,14),
        new Entry(2716335210L,GuardianClass.HUNTER,GuardianElement.ARC,"迷失一击",ARC_HUNTER_CLIP,25,16),
        new Entry(4016776973L,GuardianClass.HUNTER,GuardianElement.SOLAR,"感应爆炸飞刀","native_245048_snare_a80a",NATIVE_PROXIMITY_KNIFE,18),
        new Entry(4016776974L,GuardianClass.HUNTER,GuardianElement.SOLAR,"轻质飞刀","native_245048_snare_a80a",NATIVE_LIGHTWEIGHT_KNIFE,18),
        new Entry(1341767667L,GuardianClass.HUNTER,GuardianElement.STASIS,"枯萎之刃","native_245048_withering_blade_ab7c",NATIVE_WITHERING_BLADE,20),
        new Entry(852252788L,GuardianClass.TITAN,GuardianElement.SOLAR,"战锤打击","native_245048_hammer_strike_a8f0",NATIVE_HAMMER_STRIKE,26),
        NativeTitanDashAnimations.action(NATIVE_SHIELD_BASH),
        new Entry(1139822081L,GuardianClass.HUNTER,GuardianElement.VOID,"陷阱炸弹","native_245048_snare_a8d8",NATIVE_SNARE_BOMB,20),
        new Entry(1139822080L,GuardianClass.HUNTER,GuardianElement.VOID,"鬼灵激涌","native_245048_phantom_surge_b4f5",NATIVE_PHANTOM_SURGE,20)
    );
    private record Branch(GuardianClass kind,GuardianElement element){}
    private static final Map<Branch,List<Entry>> OPTIONS=indexOptions();
    private static Map<Branch,List<Entry>> indexOptions(){
        var groups=new HashMap<Branch,List<Entry>>();
        for(var entry:ENTRIES)groups.computeIfAbsent(new Branch(entry.kind(),entry.element()),ignored->new ArrayList<>()).add(entry);
        groups.replaceAll((branch,entries)->List.copyOf(entries));
        return Map.copyOf(groups);
    }
    public static List<Entry> options(GuardianClass kind,GuardianElement element){return OPTIONS.getOrDefault(new Branch(kind,element),List.of());}
    public static Entry action(int action){if(action==25)return null;if(action==NATIVE_PHANTOM_SURGE_AIR)return PHANTOM_AIR;for(var e:ENTRIES)if(e.action()==action&&!e.clip().isBlank())return e;return NativeTitanDashAnimations.action(action);}
    public static boolean nativeAction(int action){return action>=NATIVE_PENUMBRAL_BLAST&&action<=NATIVE_INCINERATOR_SNAP||action==NATIVE_PHANTOM_SURGE||action==NATIVE_PHANTOM_SURGE_AIR||action==NATIVE_WITHERING_BLADE||action==NATIVE_SHIVER_STRIKE||action==NATIVE_HAMMER_STRIKE||action==NATIVE_PROXIMITY_KNIFE||action==NATIVE_LIGHTWEIGHT_KNIFE||NativeTitanDashAnimations.nativeAction(action);}
    public static boolean upperBodyOnly(int action){return nativeAction(action)&&action!=NATIVE_PHANTOM_SURGE&&action!=NATIVE_PHANTOM_SURGE_AIR&&action!=NATIVE_SHIVER_STRIKE&&action!=NATIVE_HAMMER_STRIKE&&!NativeTitanDashAnimations.nativeAction(action);}
    public static boolean available(GuardianClass kind,GuardianElement element){return !options(kind,element).isEmpty();}
    public static boolean available(ServerPlayer p){return available(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element());}
    private static String key(GuardianLoadout l){return "d2_native_melee_"+l.guardianClass().name()+"_"+l.element().getSerializedName();}
    private static String key(ServerPlayer p){return key(p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()));}
    static void copySelection(net.minecraft.nbt.CompoundTag from,net.minecraft.nbt.CompoundTag to,GuardianLoadout l){String key=key(l);if(from.contains(key,net.minecraft.nbt.Tag.TAG_INT))to.putInt(key,from.getInt(key));}
    public static int choice(ServerPlayer p){return choice(p,p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()));}
    static int choice(ServerPlayer p,GuardianLoadout l){return Math.clamp(p.getPersistentData().getInt(key(l)),0,Math.max(0,options(l.guardianClass(),l.element()).size()-1));}
    public static void select(ServerPlayer p,int choice){var entries=options(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element());if(choice>=0&&choice<entries.size())p.getPersistentData().putInt(key(p),choice);}
    public static Entry selected(ServerPlayer p){var entries=options(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element());return entries.isEmpty()?null:entries.get(choice(p));}
    private static final GuardianActionAuthority.Channel CHANNEL=GuardianActionAuthority.Channel.HUNTER_THROW;
    enum Gameplay { NONE, MELEE, GRENADE, CLASS, SUPER, ROAMING }
    record Release(Gameplay kind,int tick) {}
    private static final class Cast {
        private final ServerPlayer owner;private final ServerLevel level;private final Entry entry;
        private final GuardianActionPacket packet;private final Release release;
        private boolean released,waitingForStrikeRelease;
        private long releasedAt;
        private NativeCastTranslations.Track forward,left;
        private net.minecraft.world.phys.Vec3 axis;
        private double travelled,strafe;
        private VoidGrenadeCharge.Mode charge;
        Cast(ServerPlayer owner,ServerLevel level,Entry entry,GuardianActionPacket packet,Release release){
            this.owner=owner;this.level=level;this.entry=entry;this.packet=packet;this.release=release;
        }
        ServerPlayer owner(){return owner;}ServerLevel level(){return level;}
        Entry entry(){return entry;}GuardianActionPacket packet(){return packet;}
    }
    private static final Map<UUID,Cast> CASTS=new HashMap<>();
    static boolean eligible(ServerPlayer p){
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&l.guardianClass()==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())
            &&p.isAlive()&&!p.isRemoved()&&!p.isSpectator()&&!p.isPassenger()&&!p.isSleeping()&&!p.isFallFlying()
            &&!p.getAbilities().flying&&!p.isInLava()&&!SourcePerkBridge.suppressed(p)&&p.containerMenu==p.inventoryMenu;
    }
    static boolean submittable(net.minecraft.world.phys.Vec3 move){return move.lengthSqr()>1.0e-7;}
    static void finishStrike(ServerPlayer p,boolean cancel){
        var cast=CASTS.get(p.getUUID());
        if(cast==null||cast.owner()!=p||!cast.waitingForStrikeRelease||cast.released)return;
        if(cancel){cancel(p);return;}
        cast.waitingForStrikeRelease=false;
    }
    public static void request(ServerPlayer p,int slot){request(p,slot,false);}
    static void request(ServerPlayer p,int slot,boolean holdStrike){
        if(slot!=2&&slot!=4)return;var entry=selected(p);if(entry==null)return;
        if(entry.inventoryHash()==2716335211L||entry.arcHunter()&&slot==MeleeInput.TAP&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0){
            ArcClassAbilities.request(p,slot);return;
        }
        if(entry.inventoryHash()==1139822081L){VoidHunterAbilities.request(p,slot);return;}
        var before=CASTS.get(p.getUUID());
        requestAction(p,entry);
        var accepted=CASTS.get(p.getUUID());
        if(holdStrike&&entry.inventoryHash()==StasisActions.SHIVER&&accepted!=null&&accepted!=before
                &&accepted.owner()==p&&accepted.entry()==entry&&accepted.release.kind()==Gameplay.MELEE)
            accepted.waitingForStrikeRelease=true;
    }
    /** Shared server-owned playback for imported melee and super actions. */
    public static void requestAction(ServerPlayer p,Entry entry){
        requestAction(p,entry,false);
    }
    /** Catalogue previews never spend energy or emit a gameplay event. */
    public static void requestPreview(ServerPlayer p,Entry entry){requestAction(p,entry,true);}
    private static Release release(Entry entry,boolean preview){
        if(preview)return new Release(Gameplay.NONE,-1);
        return GuardianSkillDefinitions.release(entry);
    }
    private static boolean ready(ServerPlayer p,Entry entry,Release release){return switch(release.kind()){
        case NONE->true;
        case MELEE->NativeMeleeGameplay.ready(p,NativeMeleeGameplay.profile(entry.inventoryHash()));
        case GRENADE->NativeGrenadeGameplay.ready(p,NativeGrenadeGameplay.profile(entry.inventoryHash()));
        case CLASS->NativeClassGameplay.ready(p,NativeClassGameplay.profile(entry.inventoryHash()));
        case SUPER->NativeSuperGameplay.ready(p,NativeSuperGameplay.profile(entry.inventoryHash()));
        case ROAMING->NativeRoamingSupers.ready(p,NativeRoamingSupers.profile(entry.inventoryHash()));
    };}
    private static void spend(ServerPlayer p,Entry entry,Release release,VoidGrenadeCharge.Mode charge){switch(release.kind()){
        case MELEE->NativeMeleeGameplay.spend(p,NativeMeleeGameplay.profile(entry.inventoryHash()));
        case GRENADE->NativeGrenadeGameplay.spend(p,NativeGrenadeGameplay.profile(entry.inventoryHash()),charge);
        case CLASS->NativeClassGameplay.spend(p,NativeClassGameplay.profile(entry.inventoryHash()));
        case SUPER->NativeSuperGameplay.spend(p,NativeSuperGameplay.profile(entry.inventoryHash()));
        case ROAMING->NativeRoamingSupers.spend(p,NativeRoamingSupers.profile(entry.inventoryHash()));
        default->{}
    }}
    private static void requestAction(ServerPlayer p,Entry entry,boolean preview){
        requestAction(p,entry,preview,null);
    }
    static void requestAction(ServerPlayer p,Entry entry,boolean preview,VoidGrenadeCharge.Mode charge){
        if(entry==null||!GuardianPlayerInstances.claim(p)||!eligible(p)||!configured(p,entry))return;
        if(GuardianSlideEvents.isSliding(p)||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return;
        long now=p.level().getGameTime();
        for(var channel:GuardianActionAuthority.Channel.values()){
            // Air movement owns velocity/its own lifetime, not the cast channel.
            // A live jump/lift/glide must not reject an otherwise ready grenade,
            // melee or super. Hunter Blink also keeps its independent lifetime;
            // movement attacks remain exclusive.
            if(channel==GuardianActionAuthority.Channel.LIFT||channel==GuardianActionAuthority.Channel.GLIDE
                ||channel==GuardianActionAuthority.Channel.HUNTER_JUMP||channel==GuardianActionAuthority.Channel.AIR_JUMP
                ||channel==GuardianActionAuthority.Channel.HUNTER_BLINK&&GuardianLoadouts.current(p).guardianClass()==GuardianClass.HUNTER)continue;
            var packet=GuardianActionAuthority.tracking(p,channel);
            if(packet!=null&&now>=packet.start()&&(double)now-packet.start()<packet.duration())return;
        }
        // Current 96E827 tests the physics receiver and 96E883 checks
        // support == 0. MC supplies its own support at acceptance. Landing
        // during the windup cannot change the packet, path or hit branch.
        if(!preview&&entry.action()==NATIVE_PHANTOM_SURGE&&!p.onGround())entry=PHANTOM_AIR;
        var release=release(entry,preview);
        if(!preview){
            String learningCategory=switch(release.kind()){case MELEE->"melee";case GRENADE->"grenade";case CLASS->"class";case SUPER,ROAMING->"super";case NONE->null;};
            if(learningCategory!=null&&!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.learned(p,entry.kind(),entry.element(),learningCategory,entry.inventoryHash()))return;
        }
        if(!preview&&release.kind()==Gameplay.MELEE&&VoidPassives.siphon(p,entry))return;
        if(release.tick()>=entry.duration()||!ready(p,entry,release))return;
        var classProfile=release.kind()==Gameplay.CLASS?NativeClassGameplay.profile(entry.inventoryHash()):null;
        var meleeProfile=release.kind()==Gameplay.MELEE?NativeMeleeGameplay.profile(entry.inventoryHash()):null;
        // These attacks explicitly own a dive/dash, rather than merely the
        // upper-body cast. Do not let concurrent lift overwrite their motion.
        if(!preview&&(meleeProfile!=null&&meleeProfile.guardianClass()==GuardianClass.TITAN&&meleeProfile.dashTicks()>0
            ||classProfile!=null&&classProfile.mode()==NativeClassGameplay.Mode.PHOENIX))GuardianMobility.cancel(p);
        cancel(p);
        var packet=GuardianActionAuthority.begin(p,CHANNEL,entry.action(),now,entry.duration(),0,0);
        if(packet==null)return;
        var accepted=new Cast(p,p.serverLevel(),entry,packet,release);
        accepted.charge=charge;
        CASTS.put(p.getUUID(),accepted);
        boolean voidSuper=!preview&&entry.element()==GuardianElement.VOID
                &&(release.kind()==Gameplay.SUPER||release.kind()==Gameplay.ROAMING);
        int before=voidSuper?p.getData(ModAttachmentTypes.SUPER_CHARGE.get()):0;
        spend(p,entry,release,charge);
        if(!preview){
            accepted.forward=NativeCastTranslations.forward(packet.action());
            accepted.left=NativeCastTranslations.left(packet.action());
            if(accepted.forward!=null)accepted.axis=net.minecraft.world.phys.Vec3.directionFromRotation(0,p.getYRot());
        }
        if(!preview&&NativeCastTranslations.vertical(packet.action()))
            NativeBladeRootMotionServer.startLift(p,packet);
        if(voidSuper&&p.getData(ModAttachmentTypes.SUPER_CHARGE.get())<before)
            NativeArcAbilityEvents.start(p,packet.instance(),entry.inventoryHash());
        if(release.kind()==Gameplay.GRENADE&&entry.element()==GuardianElement.ARC)
            NativeArcAbilityEvents.oneShot(p,packet.instance(),entry.inventoryHash());
        if(release.kind()==Gameplay.SUPER && entry.inventoryHash()==NativeHunterSuperAuthority.GATHERING_STORM)
            NativeArcAbilityEvents.start(p,packet.instance(),entry.inventoryHash());
        if(!preview&&entry.inventoryHash()==852252789L)
            NativeThrowingHammerEvents.accepted(p,packet.instance(),packet.start(),entry.duration());
        if(!preview&&entry.inventoryHash()==4016776973L)
            NativeProximityKnifeEvents.accepted(p,packet.instance(),packet.start(),entry.duration());
        if(!preview&&(entry.inventoryHash()==4016776974L||entry.inventoryHash()==4016776975L||entry.inventoryHash()==4016776972L))
            NativeHunterSolarKnifeEvents.accepted(p,entry.inventoryHash(),packet.instance(),packet.start(),entry.duration());
        if(!preview&&entry.inventoryHash()==852252788L)
            NativeHammerStrikeEvents.accepted(p,packet.instance(),packet.start(),entry.duration());
        if(!preview&&(entry.inventoryHash()==1470370539L||entry.inventoryHash()==1470370538L))
            NativeSolarWarlockMeleeEvents.accepted(p,entry.inventoryHash(),packet.instance(),packet.start(),entry.duration());
        if(release.kind()==Gameplay.GRENADE)NativeSolarGrenadeEvents.accepted(p,entry.inventoryHash(),packet.instance(),packet.start(),entry.duration());
        p.setData(ModAttachmentTypes.ARC_BUSY.get(),entry.duration());
        GuardianActionAuthority.send(p,packet);
        // Keep the blade emitter on paid casts, independent of preview playback.
        if(!preview&&entry.inventoryHash()==1341767667L)
            GuardianElementFx.send(p,entry.inventoryHash(),GuardianElement.STASIS,"field_actor",p.position(),p.getLookAngle(),0,entry.duration(),GuardianElementFx.nextId());
        if(!preview&&charge!=null&&release.kind()==Gameplay.GRENADE){
            var pose=new com.atlanticpho.destiny2mod.network.VoidGrenadeHand(p.getId(),p.getUUID(),packet.instance(),
                entry.inventoryHash(),com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.CHARGED_THROW);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,pose);
        }
        if(!preview&&(release.kind()==Gameplay.SUPER||release.kind()==Gameplay.ROAMING))
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntityAndSelf(new com.atlanticpho.destiny2mod.network.GuardianSuperCastPacket(
                p.getId(),entry.inventoryHash(),packet.action(),packet.instance(),packet.start(),packet.duration()),p);
        GuardianAbilities.sync(p);
    }
    private static boolean configured(ServerPlayer p,Entry entry){
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        var selected=selected(p);
        return l.guardianClass()==entry.kind()&&l.element()==entry.element()
            &&(selected==entry||entry==PHANTOM_AIR&&selected!=null&&selected.action()==NATIVE_PHANTOM_SURGE
                ||NativeSequenceAnimations.nativeAction(entry.action())&&NativeSequenceAnimations.matches(p,entry)
                ||NativeGrenadeAnimations.nativeAction(entry.action())&&NativeGrenadeAnimations.matches(p,entry)||NativeSuperAnimations.selected(p)==entry
                ||NativeSuperAnimations.matchesAirCast(p,entry));
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!GuardianPlayerInstances.claim(p))return;
        var cast=CASTS.get(p.getUUID());if(cast==null)return;
        if(cast.owner()!=p){cancel(cast.owner());return;}
        if(cast.level()!=p.serverLevel()||!eligible(p)||!configured(p,cast.entry())||!GuardianPlayerInstances.canPublish(p)
            ||GuardianActionAuthority.tracking(p,CHANNEL)!=cast.packet()){cancel(p);return;}
        long elapsed=p.level().getGameTime()-cast.packet().start();
        if(elapsed<0||elapsed>=cast.entry().duration()){cancel(p);return;}
        if(cast.forward!=null){
            double distance=cast.forward.blocks(elapsed+1);
            double side=cast.left==null?0:cast.left.blocks(elapsed+1);
            // Local +Y is anatomical left. Resolve both axes with a single collision sweep.
            var move=cast.axis.scale(distance-cast.travelled).add(
                cast.axis.z*(side-cast.strafe),0,-cast.axis.x*(side-cast.strafe));
            // Entity.move discards displacements with length squared <= 1e-7.
            // Accumulate both components against the last submitted sample. A small
            // step on the approach to an extremum must not cancel the rest of a cast.
            if(submittable(move)){
                if(!NativeRoamingSupers.moveRoot(p,move))cast.forward=null;
                cast.travelled=distance;cast.strafe=side;
            }
        }
        // The finite MC cast reserves the dash at the end of AB67. A tap uses the
        // existing earliest release. A hold still advances the actual lift and pose.
        if(cast.waitingForStrikeRelease&&!cast.released){
            int latest=cast.entry().duration()-NativeMeleeGameplay.profile(StasisActions.SHIVER).dashTicks()-1;
            if(elapsed>=latest)cast.waitingForStrikeRelease=false;
        }
        if(!cast.released&&!cast.waitingForStrikeRelease&&cast.release.kind()!=Gameplay.NONE&&elapsed>=cast.release.tick()){
            // Mark first: even a re-entrant callback cannot release this cast twice.
            cast.released=true;
            cast.releasedAt=p.level().getGameTime();
            switch(cast.release.kind()){
                case MELEE->NativeMeleeGameplay.release(p,cast.entry().inventoryHash(),cast.packet().instance(),
                        cast.packet().action()==NATIVE_PHANTOM_SURGE_AIR);
                case GRENADE->NativeGrenadeGameplay.release(p,cast.entry().inventoryHash(),cast.packet().instance(),cast.charge);
                case CLASS->NativeClassGameplay.release(p,cast.entry().inventoryHash(),cast.packet().instance());
                case SUPER->NativeSuperGameplay.release(p,cast.entry().inventoryHash(),cast.packet().instance());
                case ROAMING->NativeRoamingSupers.release(p,cast.entry().inventoryHash(),cast.packet().instance());
                default->{}
            }
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntityAndSelf(
                new com.atlanticpho.destiny2mod.network.GuardianSkillReleasePacket(p.getId(),cast.packet().instance(),cast.entry().inventoryHash(),p.level().getGameTime()),p);
        }
        p.setData(ModAttachmentTypes.ARC_BUSY.get(),cast.entry().duration()-(int)elapsed);
    }
    public static void cancel(ServerPlayer p){
        var cast=CASTS.get(p.getUUID());if(cast==null||cast.owner()!=p||!CASTS.remove(p.getUUID(),cast))return;
        if(cast.entry().element()==GuardianElement.VOID
                &&(cast.release.kind()==Gameplay.SUPER||cast.release.kind()==Gameplay.ROAMING
                &&!NativeRoamingSupers.ownsReleasedMovementPhase(p,cast.entry().inventoryHash(),cast.packet().instance())))
            NativeArcAbilityEvents.stop(p,cast.packet().instance());
        if(cast.release.kind()==Gameplay.SUPER&&cast.entry().inventoryHash()==NativeHunterSuperAuthority.GATHERING_STORM)
            NativeArcAbilityEvents.stop(p,cast.packet().instance());
        if(cast.release.kind()==Gameplay.GRENADE)NativeSolarGrenadeEvents.castEnded(p,cast.entry().inventoryHash(),cast.packet().instance(),cast.released);
        if(cast.entry().inventoryHash()==852252789L)
            NativeThrowingHammerEvents.castEnded(p,cast.packet().instance(),cast.released);
        if(cast.entry().inventoryHash()==4016776973L)
            NativeProximityKnifeEvents.castEnded(p,cast.packet().instance(),cast.released);
        if(cast.entry().inventoryHash()==4016776974L||cast.entry().inventoryHash()==4016776975L||cast.entry().inventoryHash()==4016776972L)
            NativeHunterSolarKnifeEvents.castEnded(p,cast.packet().instance(),cast.released);
        if(cast.entry().inventoryHash()==852252788L)
            NativeHammerStrikeEvents.castEnded(p,cast.packet().instance(),cast.released);
        if(cast.entry().inventoryHash()==1470370539L||cast.entry().inventoryHash()==1470370538L)
            NativeSolarWarlockMeleeEvents.castEnded(p,cast.packet().instance(),cast.released);
        if(cast.entry().inventoryHash()==2747500761L)NativeHammerOfSolEvents.castEnded(p,cast.packet().instance(),cast.released);
        if(cast.entry().inventoryHash()==2747500760L)NativeBurningMaulEvents.castEnded(p,cast.packet().instance(),cast.released);
        if(!cast.released&&cast.release.kind()==Gameplay.ROAMING)NativeRoamingSupers.cancelPending(p);
        if(!cast.released&&cast.release.kind()==Gameplay.SUPER&&NativeHunterSuperAuthority.owns(cast.entry().inventoryHash()))NativeHunterSuperAuthority.cancel(p);
        if(!cast.released&&cast.release.kind()==Gameplay.SUPER&&cast.entry().inventoryHash()==NativeStormsEdge.INVENTORY)
            NativeStormsEdge.cancelPending(p,cast.packet().instance());
        if(GuardianActionAuthority.tracking(p,CHANNEL)==cast.packet()
            ||cast.released&&NativeHunterGoldenActions.owns(cast.entry().inventoryHash())&&NativeHunterGoldenActions.shotEnd(p,cast.packet().instance())>0)
            p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
        GuardianActionAuthority.stop(p,CHANNEL,cast.packet());GuardianAbilities.sync(p);
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer viewer&&event.getTarget() instanceof ServerPlayer p){
            var cast=CASTS.get(p.getUUID());
            if(cast!=null&&cast.owner()==p&&(cast.release.kind()==Gameplay.SUPER||cast.release.kind()==Gameplay.ROAMING)
                &&GuardianPlayerInstances.canPublish(p)&&GuardianActionAuthority.tracking(p,CHANNEL)==cast.packet()
                &&p.level().getGameTime()>=cast.packet().start()&&p.level().getGameTime()-cast.packet().start()<cast.packet().duration())
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.GuardianSuperCastPacket(
                    p.getId(),cast.entry().inventoryHash(),cast.packet().action(),cast.packet().instance(),cast.packet().start(),cast.packet().duration()),viewer);
            if(cast!=null&&cast.owner()==p&&cast.released&&GuardianPlayerInstances.canPublish(p)
                &&GuardianActionAuthority.tracking(p,CHANNEL)==cast.packet())
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.GuardianSkillReleasePacket(
                    p.getId(),cast.packet().instance(),cast.entry().inventoryHash(),cast.releasedAt),viewer);
        }
    }
    static void stopped(){for(var cast:List.copyOf(CASTS.values()))cancel(cast.owner());CASTS.clear();}
    private NativeMeleeAnimations(){}
}
