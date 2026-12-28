package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Four-element movement choices. Source-bound glides use their recovered update kernel;
 * world/units/fuel, other movement choices and Blink collision are MC bindings. */
@EventBusSubscriber(modid="destiny2mod")
public final class GuardianMobility {
    public enum Mode { HIGH_JUMP,STRAFE_JUMP,TRIPLE_JUMP,CATAPULT_LIFT,HIGH_LIFT,STRAFE_LIFT,BURST_GLIDE,STRAFE_GLIDE,BALANCED_GLIDE,BLINK }
    public record Option(long inventoryHash,String title,Mode mode) {}
    private static final Map<String,Mode> MODES=Map.of("High Jump",Mode.HIGH_JUMP,"Strafe Jump",Mode.STRAFE_JUMP,"Triple Jump",Mode.TRIPLE_JUMP,
        "Catapult Lift",Mode.CATAPULT_LIFT,"High Lift",Mode.HIGH_LIFT,"Strafe Lift",Mode.STRAFE_LIFT,"Burst Glide",Mode.BURST_GLIDE,
        "Strafe Glide",Mode.STRAFE_GLIDE,"Balanced Glide",Mode.BALANCED_GLIDE,"Blink",Mode.BLINK);
    public static List<Option> options(GuardianClass kind,GuardianElement element){
        return GuardianSkillDefinitions.movementOptions(kind,element);
    }
    static Option bind(GuardianSkillDefinitions.Entry entry){var mode=MODES.get(entry.name());return mode==null?null:new Option(entry.inventoryHash(),entry.nameZh(),mode);}
    private static String key(GuardianLoadout l){return "d2_element_mobility_"+l.guardianClass().name()+"_"+l.element().getSerializedName();}

    static void copySelection(net.minecraft.nbt.CompoundTag from,net.minecraft.nbt.CompoundTag to,GuardianLoadout l){String key=key(l);if(from.contains(key,net.minecraft.nbt.Tag.TAG_INT))to.putInt(key,from.getInt(key));}
    public static int choice(ServerPlayer p){return choice(p,GuardianLoadouts.current(p));}
    static int choice(ServerPlayer p,GuardianLoadout l){return Math.clamp(p.getPersistentData().getInt(key(l)),0,Math.max(0,options(l.guardianClass(),l.element()).size()-1));}
    public static boolean valid(GuardianClass kind,GuardianElement element,int choice){return choice>=0&&choice<options(kind,element).size();}
    public static void select(ServerPlayer p,int choice){var l=GuardianLoadouts.current(p);if(valid(l.guardianClass(),l.element(),choice))p.getPersistentData().putInt(key(l),choice);}
    static Option selected(ServerPlayer p){return selected(p,GuardianLoadouts.current(p));}
    private static Option selected(ServerPlayer p,GuardianLoadout l){
        var all=options(l.guardianClass(),l.element());
        return all.isEmpty()?null:all.get(Math.clamp(p.getPersistentData().getInt(key(l)),0,all.size()-1));
    }
    static final class Flight {
        final ServerPlayer owner;final ServerLevel level;final GuardianClass kind;final GuardianElement element;final Option option;
        final long started;final GuardianActionPacket packet;final Vec3 initial;int age,glideForward,glideLeft;
        final Vec3 enteredMovement;
        Vec3 knownMovement,glideVelocity,commandMomentum;
        long inputSequence,inputTick=Long.MIN_VALUE,commandTick=Long.MIN_VALUE,commandInputSequence;
        int commandForward,commandLeft;float commandYaw,commandPitch;
        final NativeWarlockGlidePhysics.Parameters nativeParameters;final double enteredY;
        float liftAppliedZ,liftInputZ;
        boolean sampleLift(double before,double after){
            double scale=20.0*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
            float applied=(float)((after-before)*scale),input=(float)(before*scale);
            if(applied==liftAppliedZ&&input==liftInputZ)return false;
            liftAppliedZ=applied;liftInputZ=input;return true;
        }
        float gravityScale;boolean catchFirstStep,catchApplied;
        Flight(ServerPlayer p,Option option,long started,GuardianActionPacket packet,Vec3 initial){owner=p;level=p.serverLevel();var l=GuardianLoadouts.current(p);kind=l.guardianClass();element=l.element();this.option=option;this.started=started;this.packet=packet;this.initial=initial;knownMovement=p.getKnownMovement();enteredMovement=knownMovement;glideVelocity=initial;nativeParameters=NativeWarlockGlidePhysics.parameters(option.inventoryHash());enteredY=p.getY();catchFirstStep=nativeParameters!=null&&NativeWarlockGlidePhysics.catchesFastFall(nativeParameters,initial.y*20);}
    }
    private static final Map<ServerPlayer,Flight> FLIGHTS=new WeakHashMap<>();
    static NativeArcAbilityAudioPacket motionSample(ServerPlayer owner,NativeArcAbilityAudioPacket event){
        var flight=FLIGHTS.get(owner);
        if(flight==null||flight.packet.instance()!=event.castId()||flight.option.inventoryHash()!=event.inventoryHash())return event;
        return new NativeArcAbilityAudioPacket(event.ownerId(),event.castId(),event.inventoryHash(),event.phase(),
                event.serverTick(),event.publishedTick(),flight.liftAppliedZ,flight.liftInputZ);
    }
    private record GlideExit(ServerLevel level,GuardianElement element,long mobilityInventory,GuardianActionPacket packet) {}
    private static final Map<ServerPlayer,GlideExit> GLIDE_EXITS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Long> BLINK_READY=new WeakHashMap<>();
    private static boolean glide(Mode mode){return mode==Mode.BURST_GLIDE||mode==Mode.STRAFE_GLIDE||mode==Mode.BALANCED_GLIDE;}
    private static WarlockGlideRules.Style glideStyle(Mode mode){return mode==Mode.BURST_GLIDE?WarlockGlideRules.Style.BURST:mode==Mode.STRAFE_GLIDE?WarlockGlideRules.Style.STRAFE:WarlockGlideRules.Style.BALANCED;}
    /** An input transition cannot start, extend or retarget a different flight. */
    public static void glideInput(ServerPlayer p,GuardianGlideInputPacket input){
        if(ArcClassAbilities.stormGlideInput(p,input))return;
        var flight=FLIGHTS.get(p);long now=p.level().getGameTime();
        if(flight==null||flight.kind!=GuardianClass.WARLOCK||!glide(flight.option.mode())||flight.level!=p.serverLevel()
            ||!eligible(p)||!WarlockGlideRules.accepts(flight.packet.instance(),flight.started,flight.packet.duration(),now,input)
            ||GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.GLIDE)!=flight.packet
            )return;
        flight.glideForward=input.forward();flight.glideLeft=input.left();flight.inputSequence++;flight.inputTick=now;
    }
    private static boolean eligible(ServerPlayer p){return eligible(p,false,GuardianLoadouts.current(p));}
    private static boolean eligible(ServerPlayer p,boolean acceptedHunterBlink,GuardianLoadout loadout){return (acceptedHunterBlink?GuardianMovementEvents.canMaintainAirAction(p):GuardianMovementEvents.canAirJump(p))&&GuardianPlayerInstances.canPublish(p)&&!SourcePerkBridge.suppressed(p)&&!p.isSleeping()
        &&p.containerMenu==p.inventoryMenu&&loadout.guardianClass()==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());}
    private static void velocity(ServerPlayer p,Vec3 v){p.setDeltaMovement(v);p.hurtMarked=true;p.fallDistance=0;p.connection.send(new ClientboundSetEntityMotionPacket(p));}
    public static double liftVelocity(int elapsed,double current,int style){
        if(style==Mode.HIGH_LIFT.ordinal())return elapsed<22?.32:Math.max(-.08,.24-.018*(elapsed-22));
        if(style==Mode.STRAFE_LIFT.ordinal())return elapsed<14?.25:Math.max(-.10,.20-.018*(elapsed-14));
        return RocketLiftRules.velocity(elapsed,current);
    }
    /** Shared MC Solar lift grant; source/ordinary Flight clocks and negative
     * coasting targets remain unchanged. The grant is a synced paid attribute. */
    public static double liftVelocity(net.minecraft.world.entity.LivingEntity owner,int elapsed,double current,int style){
        double ordinary=liftVelocity(elapsed,current,style);
        return ordinary>0?ordinary*NativeRoamingSupers.positiveLiftVelocityScale(owner):ordinary;
    }
    public static void request(ServerPlayer p){
        if(!GuardianPlayerInstances.claim(p)||TrappersAmbush.active(p)||!eligible(p))return;
        if(!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.canUseSelected(p,2))return;
        var option=selected(p);if(option==null)return;
        long now=p.level().getGameTime();if(now-p.getData(ModAttachmentTypes.LAST_AIR_JUMP.get())<4)return;
        p.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),now);
        if(FLIGHTS.containsKey(p)){
            // A second Hunter Blink press cannot cancel or restart the accepted teleport.
            var flight=FLIGHTS.get(p);
            if(flight.kind==GuardianClass.WARLOCK&&glide(flight.option.mode()))finishGlide(p,flight);
            else if(flight.option.mode()!=Mode.BLINK)cancel(p);
            return;
        }
        boolean hunterAir=GuardianLoadouts.current(p).guardianClass()==GuardianClass.HUNTER
            &&(option.mode()==Mode.HIGH_JUMP||option.mode()==Mode.STRAFE_JUMP||option.mode()==Mode.TRIPLE_JUMP||option.mode()==Mode.BLINK);
        if(!hunterAir&&(p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0))return;
        if(option.mode()==Mode.BLINK){blink(p,option,now);return;}
        int limit=option.mode()==Mode.TRIPLE_JUMP?2:1;
        if(p.getData(ModAttachmentTypes.AIR_JUMPS.get())>=limit)return;
        p.setData(ModAttachmentTypes.AIR_JUMPS.get(),p.getData(ModAttachmentTypes.AIR_JUMPS.get())+1);
        var v=p.getDeltaMovement();
        if(option.mode()==Mode.HIGH_JUMP||option.mode()==Mode.STRAFE_JUMP||option.mode()==Mode.TRIPLE_JUMP){
            var flat=p.getLookAngle().multiply(1,0,1).normalize();
            velocity(p,new Vec3(v.x,NativeHunterSuperMovement.airJumpVelocity(p,option.mode()==Mode.HIGH_JUMP?.72:.52),v.z).add(option.mode()==Mode.STRAFE_JUMP?flat.scale(.18):Vec3.ZERO));
            boolean arc=GuardianLoadouts.isArc(p);
            var packet=GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.HUNTER_JUMP,
                GuardianActionPacket.HUNTER_JUMP,now,HunterActionRules.JUMP_TICKS,0,0);
            GuardianActionAuthority.send(p,packet);
            if(arc)NativeArcAbilityEvents.oneShot(p,packet.instance(),option.inventoryHash());
        }else{
            boolean lift=option.mode().name().endsWith("LIFT");int duration=lift?RocketLiftRules.ANIMATION_TICKS:90;
            var packet=GuardianActionAuthority.begin(p,lift?GuardianActionAuthority.Channel.LIFT:GuardianActionAuthority.Channel.GLIDE,
                lift?5:38,now,duration,option.mode().ordinal(),0);
            // On-foot ServerPlayer delta is not the client's integrated motion.
            // 1.21.1's accepted MovePlayer handler publishes actual displacement
            // into getKnownMovement(); never manufacture momentum from look.
            Vec3 initial=lift?new Vec3(v.x,liftVelocity(p,0,v.y,option.mode().ordinal()),v.z)
                :NativeWarlockGlidePhysics.parameters(option.inventoryHash())!=null?p.getKnownMovement():WarlockGlideRules.initial(glideStyle(option.mode()),p.getKnownMovement());
            if(!lift)initial=NativeWarlockSuperMovement.glideInitial(p,initial);
            var flight=new Flight(p,option,now,packet,initial);FLIGHTS.put(p,flight);GuardianActionAuthority.send(p,packet);
            if(flight.nativeParameters!=null)nativeGlideStep(p,flight,initial,true);else velocity(p,initial);
            if(GuardianLoadouts.isArc(p)){
                if(lift)flight.sampleLift(v.y,initial.y);
                NativeArcAbilityEvents.start(p,packet.instance(),option.inventoryHash());
            }
        }
        GuardianMovementEvents.sync(p,"");
    }
    private static void blink(ServerPlayer p,Option option,long now){
        if(now<BLINK_READY.getOrDefault(p,0L))return;
        BLINK_READY.put(p,now+HunterActionRules.BLINK_COOLDOWN);
        Vec3 v=p.getDeltaMovement(),direction=v.lengthSqr()>.025?v.normalize():p.getLookAngle().normalize();
        // Host protocol hint for remote observers; action42 does not consume dx
        // as an animation input. Warlock Blink keeps its existing zero hint.
        float hunterHost=GuardianLoadouts.current(p).guardianClass()==GuardianClass.HUNTER?1:0;
        var packet=GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.HUNTER_BLINK,GuardianActionPacket.HUNTER_BLINK,now,HunterActionRules.BLINK_TICKS,hunterHost,0);
        FLIGHTS.put(p,new Flight(p,option,now,packet,direction));GuardianActionAuthority.send(p,packet);
        if(option.inventoryHash()==95544329L)NativeArcAbilityEvents.oneShot(p,packet.instance(),option.inventoryHash());
    }
    private static void teleport(Flight f){
        teleportBlink(f.owner,f.initial,f.option.inventoryHash(),f.packet.instance(),f.element);
    }
    static Vec3 blinkDestination(ServerPlayer p,Vec3 direction){
        var level=p.serverLevel();
        Vec3 from=p.position(),to=from;
        for(int i=1;i<=30;i++){
            var candidate=from.add(direction.scale(i*.2));var box=p.getBoundingBox().move(candidate.subtract(from));
            if(!level.hasChunkAt(BlockPos.containing(candidate))||!level.getWorldBorder().isWithinBounds(box)||!level.noCollision(p,box)
                ||BarricadeEntity.trace(level,to.add(0,.9,0),candidate.add(0,.9,0))!=null)break;
            to=candidate;
        }
        return to;
    }
    static void teleportBlink(ServerPlayer p,Vec3 direction,long inventory,long cast,GuardianElement element){
        Vec3 from=p.position(),to=blinkDestination(p,direction);
        boolean hunterArc=inventory==95544329L;
        if(element==GuardianElement.VOID&&inventory==1237488984L){
            VoidAspectRuntime.flash(p,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.BLINK,9,from,direction,-1,0);
            VoidAspectRuntime.flash(p,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.BLINK,9,to,direction,-1,1);
        }
        if(!hunterArc)GuardianElementFx.send(p,inventory,element,"impact",from,Vec3.ZERO,.6f,10,GuardianElementFx.nextId());
        p.connection.teleport(to.x,to.y,to.z,p.getYRot(),p.getXRot());p.fallDistance=0;
        if(hunterArc)com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.send(p,inventory,cast,to,direction);
        else GuardianElementFx.send(p,inventory,element,"impact",to,Vec3.ZERO,.6f,10,GuardianElementFx.nextId());
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        tickGlideExit(p);
        tickFlight(p);
        NativeSolarSuperMovement.tick(p);
    }
    private static void tickFlight(ServerPlayer p){
        var f=FLIGHTS.get(p);if(f==null)return;
        var loadout=GuardianLoadouts.current(p);var option=selected(p,loadout);long age=p.level().getGameTime()-f.started;
        // Landing changes the base pose, not this accepted Hunter Blink's
        // fixed body clock. Starting a new jump still requires airborne input.
        boolean acceptedHunterBlink=f.kind==GuardianClass.HUNTER&&f.option.mode()==Mode.BLINK;
        if(!eligible(p,acceptedHunterBlink,loadout)||f.level!=p.serverLevel()||loadout.element()!=f.element||loadout.guardianClass()!=f.kind||option==null||option.inventoryHash()!=f.option.inventoryHash()){cancel(p);return;}
        if(f.option.mode()==Mode.BLINK){
            if(f.age<HunterActionRules.BLINK_RELEASE&&age>=HunterActionRules.BLINK_RELEASE)teleport(f);
            f.age=(int)age;
            if(age>=HunterActionRules.BLINK_TICKS){
                // Only natural Hunter body completion keeps its separately authored
                // FP recovery. Warlock expiry and every early cancellation remain STOP0.
                if(f.kind==GuardianClass.HUNTER){
                    FLIGHTS.remove(p);GuardianActionAuthority.completeHunterBlink(p,f.packet);
                }else cancel(p);
            }
            return;
        }
        // ARC_BUSY serializes casts. It is not a cancellation of the separately
        // accepted air movement: throwing a hammer/knife or grenade must not
        // consume remaining lift/glide fuel. Its original clock still expires.
        if(age>=90){if(f.kind==GuardianClass.WARLOCK&&glide(f.option.mode()))finishGlide(p,f);else cancel(p);return;}
        var v=p.getDeltaMovement();boolean lift=f.option.mode().name().endsWith("LIFT");
        if(lift){
            int max=f.option.mode()==Mode.HIGH_LIFT?40:RocketLiftRules.POWERED_TICKS;if(age>=max){cancel(p);return;}
            // Local accepted lift mirrors vertical speed. Only the high-control variant
            // adds a server-confirmed horizontal correction, bounded below sprint speed.
            double after=liftVelocity(p,(int)age,v.y,f.option.mode().ordinal());
            if(f.option.mode()==Mode.STRAFE_LIFT){var flat=p.getLookAngle().multiply(1,0,1).normalize();double control=.014*NativeRoamingSupers.liftHorizontalControlScale(p);velocity(p,new Vec3(v.x*.96+flat.x*control,after,v.z*.96+flat.z*control));}
            else p.setDeltaMovement(v.x,after,v.z);
            if(f.element==GuardianElement.ARC&&f.sampleLift(v.y,after)){
                var input=new NativeArcAbilityAudioPacket(p.getId(),f.packet.instance(),f.option.inventoryHash(),
                        NativeArcAbilityAudioPacket.LIFT_INPUT,f.started,p.level().getGameTime(),f.liftAppliedZ,f.liftInputZ);
                NetworkHandler.sendToTrackingEntityAndSelf(input,p);
            }
        }else{
            advanceGlide(p,f,age,true);
        }
        f.age=(int)age;
    }
    // Stormtrance owns a CLASS phase, so no second GLIDE action or audio owner.
    static Flight stormGlide(ServerPlayer p,Option option,GuardianActionPacket phase){
        var entry=p.getKnownMovement();
        if(NativeWarlockGlidePhysics.parameters(option.inventoryHash())==null)
            entry=WarlockGlideRules.initial(glideStyle(option.mode()),entry);
        return new Flight(p,option,phase.start(),phase,entry);
    }
    static void advanceGlide(ServerPlayer p,Flight f,long age,boolean predicted){
        if(f.nativeParameters!=null){
            if(f.commandTick!=p.level().getGameTime()){
                var known=p.getKnownMovement();var momentum=known!=f.knownMovement?known:f.glideVelocity;
                f.knownMovement=known;nativeGlideStep(p,f,momentum,predicted);
            }
            f.age=(int)age;return;
        }
        var style=glideStyle(f.option.mode());
        double control=NativeWarlockSuperMovement.glideControl(p,WarlockGlideRules.control(style));
        double cap=NativeWarlockSuperMovement.glideCap(p,WarlockGlideRules.cap(style));
        // The accepted MovePlayer path publishes a new immutable Vec3 on
        // every accepted move. Before a newer publication arrives, advance
        // our own last command rather than reusing stale pre-glide motion
        // (which would erase the starting burst on the very next tick).
        var known=p.getKnownMovement();var momentum=known!=f.knownMovement?known:f.glideVelocity;
        f.knownMovement=known;
        f.commandMomentum=momentum;f.commandTick=p.level().getGameTime();f.commandInputSequence=f.inputSequence;
        f.commandForward=f.glideForward;f.commandLeft=f.glideLeft;f.commandYaw=p.getYRot();f.commandPitch=p.getXRot();
        f.glideVelocity=WarlockGlideRules.step(style,momentum,f.initial,age,p.getYRot(),f.glideForward,f.glideLeft,control,cap);
        velocity(p,f.glideVelocity);
    }
    private static void nativeGlideStep(ServerPlayer p,Flight flight,Vec3 momentum,boolean predicted){
        flight.commandMomentum=momentum;flight.commandTick=p.level().getGameTime();flight.commandInputSequence=flight.inputSequence;
        flight.commandForward=flight.glideForward;flight.commandLeft=flight.glideLeft;flight.commandYaw=p.getYRot();flight.commandPitch=p.getXRot();
        flight.catchApplied=flight.catchFirstStep;
        var step=WarlockGlideBinding.step(flight.nativeParameters,NativeWarlockSuperMovement.glideTuning(p),momentum,flight.glideForward,flight.glideLeft,p.getYRot(),
            p.getY()-flight.enteredY,flight.gravityScale,p.getGravity(),flight.catchFirstStep);
        flight.catchFirstStep=false;flight.gravityScale=step.gravityScale();flight.glideVelocity=step.velocity();
        // Repeated super glides share one cast. The ordinary prediction client
        // retires by cast, so CLASS movement stays authoritative on the server.
        if(!predicted){velocity(p,flight.glideVelocity);return;}
        // The owner consumes the committed command below. Marking hurt here
        // would additionally enqueue vanilla self velocity and apply it twice.
        p.setDeltaMovement(flight.glideVelocity);p.fallDistance=0;
        NetworkHandler.sendToClientPlayer(new GuardianGlidePhysicsPacket(flight.packet.instance(),flight.started,
            flight.option.inventoryHash(),flight.enteredY,flight.glideVelocity,flight.gravityScale,flight.catchApplied,flight.commandTick),p);
    }
    private static void finishGlide(ServerPlayer p,Flight flight){
        if(FLIGHTS.get(p)!=flight)return;
        var loadout=GuardianLoadouts.current(p);var option=selected(p,loadout);
        if(flight.level!=p.serverLevel()||!eligible(p,false,loadout)||loadout.guardianClass()!=flight.kind
                ||loadout.element()!=flight.element||option==null||option.inventoryHash()!=flight.option.inventoryHash()){
            cancel(p);return;
        }
        // Physics stops now. This same cast's authored visual exit has its own
        // finite server stage; it cannot add fuel or keep a Flight alive.
        FLIGHTS.remove(p);
        NativeArcAbilityEvents.end(p,flight.packet.instance());
        var timing=WarlockGlideExitRules.timing(p);
        // An unsupported weapon context has no admitted source exit to play.
        if(timing==null){GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.GLIDE,flight.packet);return;}
        var packet=GuardianActionAuthority.phase(p,GuardianActionAuthority.Channel.GLIDE,flight.packet,39,
            p.level().getGameTime(),timing.duration(),0,0);
        if(packet!=null){GLIDE_EXITS.put(p,new GlideExit(p.serverLevel(),flight.element,flight.option.inventoryHash(),packet));GuardianActionAuthority.send(p,packet);}
    }
    private static void tickGlideExit(ServerPlayer p){
        var exit=GLIDE_EXITS.get(p);if(exit==null)return;
        if(GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.GLIDE)!=exit.packet()){
            GLIDE_EXITS.remove(p);return;
        }
        var loadout=GuardianLoadouts.current(p);var option=selected(p,loadout);
        if(exit.level()!=p.serverLevel()||!eligible(p,false,loadout)||loadout.guardianClass()!=GuardianClass.WARLOCK
                ||loadout.element()!=exit.element()||option==null||option.inventoryHash()!=exit.mobilityInventory()
                ||p.level().getGameTime()-exit.packet().start()>=exit.packet().duration())retireGlideExit(p);
    }
    private static void retireGlideExit(ServerPlayer p){
        var exit=GLIDE_EXITS.remove(p);if(exit!=null)GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.GLIDE,exit.packet());
    }
    public static void cancel(ServerPlayer p){retireGlideExit(p);var f=FLIGHTS.remove(p);if(f==null)return;var c=f.option.mode()==Mode.BLINK?GuardianActionAuthority.Channel.HUNTER_BLINK:f.option.mode().name().endsWith("LIFT")?GuardianActionAuthority.Channel.LIFT:GuardianActionAuthority.Channel.GLIDE;
        NativeArcAbilityEvents.stop(p,f.packet.instance());
        GuardianActionAuthority.stop(p,c,f.packet);}
    public static void clear(ServerPlayer p){cancel(p);NativeSolarSuperMovement.clear(p,"movement_lifecycle_clear");/* Keep earned Blink cooldown through branch switching. */}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){FLIGHTS.clear();GLIDE_EXITS.clear();BLINK_READY.clear();NativeSolarSuperMovement.stopped();}
    private GuardianMobility(){}
}
