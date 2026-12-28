package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Own 639C temporary velocity command, not a persistent super speed/jump buff.
 * CE5130 captures a capped velocity; CE4D80 approaches its signed horizontal
 * and vertical targets. Admission, axes, length and 20-Hz integration are
 * explicitly recorded MC adapters. No native live actor is fabricated. */
public final class NativeSolarSuperMovement {
    public static final long HAMMER_OF_SOL=2747500761L,BURNING_MAUL=2747500760L;
    public static final float HOST_DELTA=1f/20f;
    private static final float SOURCE_RATE=30f;
    public record Parameters(float duration,float initialSpeedCap,float horizontalRate,float horizontalMin,
                             float horizontalMax,float verticalRate,float verticalMin,float verticalMax) {}
    record Profile(long inventoryHash,int action,Parameters airborne,Parameters contact) {}
    public record Capture(Vec3 initialVelocity,Vec3 horizontalDirection,float horizontalTarget,float verticalTarget) {}
    /** A bounded actual-consumer witness; querying it does not run the command. */
    private static final class State {
        final ServerLevel level;final long inventory,identity,visualEnd;final int action;
        final boolean powered;final Command command;int lastTick;
        State(ServerPlayer p,long inventory,GuardianActionPacket action,boolean powered,Command command){
            level=p.serverLevel();this.inventory=inventory;identity=action.instance();this.action=action.action();visualEnd=action.start()+action.duration();
            this.powered=powered;this.command=command;lastTick=p.tickCount;
        }
    }
    private static final Map<ServerPlayer,State> ACTIVE=new WeakHashMap<>();

    /** Shared arithmetic for the authoritative server and local prediction. */
    public static final class Command {
        private final Parameters parameters;private final Capture capture;
        private float remaining;private int ticks;
        public Command(long inventory,boolean powered,Capture capture){
            this(parameters(inventory,powered),capture);
        }
        private Command(Parameters parameters,Capture capture){
            this.parameters=parameters;this.capture=capture;remaining=parameters.duration();
        }
        public boolean active(){return remaining>0;}
        public float remaining(){return remaining;}
        public int appliedTicks(){return ticks;}
        public Capture capture(){return capture;}
        public void skipElapsedSteps(int elapsed){
            while(ticks<elapsed&&active()){ticks++;remaining-=HOST_DELTA;}
        }
        public Vec3 step(Vec3 actualVelocity){
            if(!active())return actualVelocity;
            // Source Z-up is MC Y-up; magnitudes use the common source-length
            // bridge. Values here are source velocity per host second.
            float horizontal=(float)NativeSkillMetric.sourceUnits(actualVelocity.horizontalDistance()*20);
            if(actualVelocity.x*capture.horizontalDirection().x+actualVelocity.z*capture.horizontalDirection().z<0)horizontal=-horizontal;
            float vertical=(float)NativeSkillMetric.sourceUnits(actualVelocity.y*20);
            float scale=SOURCE_RATE*HOST_DELTA;
            horizontal=approach(horizontal,capture.horizontalTarget(),parameters.horizontalRate()*scale);
            vertical=approach(vertical,capture.verticalTarget(),parameters.verticalRate()*scale);
            double h=NativeSkillMetric.blocks(horizontal)/20.0,y=NativeSkillMetric.blocks(vertical)/20.0;
            ticks++;remaining-=HOST_DELTA;
            return new Vec3(capture.horizontalDirection().x*h,y,capture.horizontalDirection().z*h);
        }
    }
    private static float approach(float value,float target,float step){
        return value>target?Math.max(target,value-step):value<target?Math.min(target,value+step):value;
    }
    public static int action(long inventory){var p=GuardianSkillDefinitions.solarMovement(inventory);return p==null?0:p.action();}
    public static Parameters parameters(long inventory,boolean powered){
        var p=GuardianSkillDefinitions.solarMovement(inventory);if(p==null)throw new IllegalArgumentException("No own Solar 639C command");
        return powered?p.airborne():p.contact();
    }
    public static Capture capture(long inventory,boolean powered,Vec3 actualVelocity){
        return capture(parameters(inventory,powered),actualVelocity);
    }
    private static Capture capture(Parameters p,Vec3 actualVelocity){
        Vec3 capped=actualVelocity;
        double speed=NativeSkillMetric.sourceUnits(actualVelocity.length()*20);
        if(p.initialSpeedCap()>0&&speed>p.initialSpeedCap())capped=actualVelocity.scale(p.initialSpeedCap()/speed);
        // CE53C4..CE53CE stores the capped vector back at rsp+20 before
        // CE53DF/CE5442 read it for targets. Do not use the pre-cap velocity.
        double horizontal=capped.horizontalDistance();
        Vec3 direction=horizontal>0?new Vec3(capped.x/horizontal,0,capped.z/horizontal):Vec3.ZERO;
        float horizontalTarget=clamp((float)NativeSkillMetric.sourceUnits(horizontal*20),p.horizontalMin(),p.horizontalMax());
        float verticalTarget=clamp((float)NativeSkillMetric.sourceUnits(capped.y*20),p.verticalMin(),p.verticalMax());
        return new Capture(capped,direction,horizontalTarget,verticalTarget);
    }
    private static float clamp(float value,float min,float max){return Math.min(max,Math.max(min,value));}
    /** Called only after the normal kernel has actually paid for action86/119. */
    static void accepted(ServerPlayer owner,long inventory,GuardianActionPacket packet){
        var profile=GuardianSkillDefinitions.solarMovement(inventory);
        if(packet==null||profile==null||packet.action()!=profile.action()||!GuardianActionIdentity.valid(packet.instance()))return;
        clear(owner,"superseded");
        // Native D4 also reads actor+1E9 and CDF010's predicted collision. This
        // host admission uses actual MC contact, and is not named native D4.
        boolean powered=!(owner.onGround()&&owner.verticalCollisionBelow);
        var parameters=powered?profile.airborne():profile.contact();
        var capture=capture(parameters,owner.getDeltaMovement());
        var command=new Command(parameters,capture);
        if(command.active()){
            ACTIVE.put(owner,new State(owner,inventory,packet,powered,command));write(owner,capture.initialVelocity());
        }
        NetworkHandler.sendToClientPlayer(new GuardianSolarSuperMotionPacket(owner.getId(),owner.getUUID(),owner.level().dimension().location().toString(),inventory,
            packet.instance(),true,powered,packet.duration(),packet.start(),owner.level().getGameTime(),capture.initialVelocity(),
            capture.horizontalDirection(),capture.horizontalTarget(),capture.verticalTarget()),owner);
    }
    /** Runs after the separately accepted Flight; its fuel clock is never paused. */
    static void tick(ServerPlayer owner){
        var s=ACTIVE.get(owner);if(s==null)return;
        if(owner.onGround()&&owner.verticalCollisionBelow){clear(owner,"host_ground_contact");return;}
        var action=GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(owner.serverLevel()!=s.level||!owner.isAlive()||owner.isRemoved()||owner.hasDisconnected()
            ||owner.isSpectator()||owner.isPassenger()||owner.getAbilities().flying||owner.isFallFlying()
            ||owner.isInWaterOrBubble()||owner.isInLava()||owner.onClimbable()||owner.isSleeping()
            ||owner.containerMenu!=owner.inventoryMenu||SourcePerkBridge.suppressed(owner)
            ||!NativeRoamingSupers.ownsMovementPhase(owner,s.inventory,s.identity)){
            clear(owner,"owner_or_action_ended");return;
        }
        if(action!=null&&(action.instance()!=s.identity||action.action()!=s.action)){clear(owner,"initial_action_replaced");return;}
        // The 26-tick visible cast and 1.26-source-clock command can finish in
        // either PlayerTick listener order. Only a naturally elapsed visual
        // deadline AND the same still-paid released super admit the tail step.
        // Missing/interrupted windups and cancelled supers never gain this tail.
        if(action==null&&(owner.level().getGameTime()<s.visualEnd
            ||!NativeRoamingSupers.ownsReleasedMovementPhase(owner,s.inventory,s.identity))){
            clear(owner,"initial_action_ended_before_natural_deadline");return;
        }
        // Count actual player ticks rather than a mutable /time world value.
        // Repeated event delivery cannot apply an additional physical step.
        if(owner.tickCount==s.lastTick)return;
        if(owner.tickCount<s.lastTick){clear(owner,"player_clock_replaced");return;}
        s.lastTick=owner.tickCount;
        write(owner,s.command.step(owner.getDeltaMovement()));
        if(!s.command.active())clear(owner,"source_duration_complete");
    }
    private static void write(ServerPlayer owner,Vec3 velocity){
        owner.setDeltaMovement(velocity);owner.hurtMarked=true;
        owner.connection.send(new ClientboundSetEntityMotionPacket(owner));
    }
    static void clear(ServerPlayer owner,String reason){
        var s=ACTIVE.remove(owner);if(s==null)return;
        if(!owner.hasDisconnected())NetworkHandler.sendToClientPlayer(GuardianSolarSuperMotionPacket.stop(owner.getId(),owner.getUUID(),
            s.level.dimension().location().toString(),s.inventory,s.identity,s.level.getGameTime()),owner);
    }
    static void stopped(){ACTIVE.clear();}

    static void loadDefinitions(it.unimi.dsi.fastutil.longs.Long2ObjectMap<GuardianSkillDefinitions.Components> components){
        try(var stream=NativeSolarSuperMovement.class.getResourceAsStream("/data/destiny2mod/native_solar_super_movement.json")){
            if(stream==null)throw new IllegalStateException("Missing own Solar physical command");
            var root=JsonParser.parseReader(new java.io.InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            for(var element:root.getAsJsonArray("profiles")){
                var row=element.getAsJsonObject();long inventory=row.get("inventory_hash").getAsLong();
                String raw=row.get("raw_hex").getAsString();
                var profile=new Profile(inventory,row.get("action").getAsInt(),parameters(raw,8),parameters(raw,40));
                components.put(inventory,new GuardianSkillDefinitions.Components(null,profile,null,null));
            }
        }catch(java.io.IOException|RuntimeException e){throw new IllegalStateException("Cannot load own Solar physical command",e);}
    }
    private static float scalar(String raw,int offset){
        return Float.intBitsToFloat(Integer.reverseBytes(HexFormat.fromHexDigits(raw,offset*2,offset*2+8)));
    }
    private static Parameters parameters(String raw,int offset){
        return new Parameters(scalar(raw,offset),scalar(raw,offset+4),scalar(raw,offset+8),scalar(raw,offset+12),
                scalar(raw,offset+16),scalar(raw,offset+20),scalar(raw,offset+24),scalar(raw,offset+28));
    }
    private NativeSolarSuperMovement(){}
}
