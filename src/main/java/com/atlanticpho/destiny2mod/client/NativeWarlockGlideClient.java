package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.GuardianLoadout;
import com.atlanticpho.destiny2mod.ability.GuardianMobility;
import com.atlanticpho.destiny2mod.ability.NativeWarlockGlidePhysics;
import com.atlanticpho.destiny2mod.ability.NativeWarlockSuperMovement;
import com.atlanticpho.destiny2mod.ability.WarlockGlideBinding;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.armor.GuardianMovementEvents;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.atlanticpho.destiny2mod.network.GuardianGlidePhysicsPacket;
import com.atlanticpho.destiny2mod.network.SkillLoadoutPacket;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Local host for the server-accepted source-bound glide. Neither the physics
 * packet nor a key starts a flight: the current action38 must match exactly.
 * Vanilla travel resumes without restoring synthetic gravity flags or velocity. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeWarlockGlideClient {
    private static LocalPlayer owner;
    private static ClientLevel level;
    private static Object connection;
    private static long acceptedInstance,acceptedStart,retiredCast;
    private static GuardianGlidePhysicsPacket pending;
    private static CommandState active,lastCommand;
    private static String lastEnd="none";
    private static SkillLoadoutPacket checkedSkills;
    private static GuardianLoadout checkedLoadout;
    private static long selectedInventory;

    /** Only called after the action receiver has admitted a real server action.
     * Track glide retirement even when its final physics command has not arrived. */
    public static void acceptedAction(GuardianActionPacket packet){
        if(!synchronizeOwner()||packet.entityId()!=owner.getId()||!GuardianActionIdentity.valid(packet.instance()))return;
        long cast=GuardianActionIdentity.cast(packet.instance());
        if(packet.action()==38){
            if(cast<=retiredCast||cast<GuardianActionIdentity.cast(acceptedInstance))return;
            if(acceptedInstance!=0&&GuardianActionIdentity.cast(acceptedInstance)!=cast)
                retire(GuardianActionIdentity.cast(acceptedInstance),"new_accepted_glide");
            acceptedInstance=packet.instance();acceptedStart=packet.start();
        }else if(packet.action()==39){
            retire(cast,"accepted_exit39");
        }else if(packet.action()==GuardianActionPacket.CLEAR_ALL){
            retire(cast,"accepted_clear");
        }else if(packet.action()==GuardianActionPacket.STOP||packet.action()==GuardianActionPacket.STOP_LIFT){
            // An independent, newer throw can end while the older glide survives.
            if(cast==GuardianActionIdentity.cast(acceptedInstance)||active!=null&&cast==active.cast()
                ||pending!=null&&cast==GuardianActionIdentity.cast(pending.instance()))retire(cast,"accepted_stop");
        }
    }

    /** This payload is only registered S2C and sent on the actor's own connection. */
    public static void receive(GuardianGlidePhysicsPacket packet){
        if(!synchronizeOwner()||!valid(packet)||GuardianActionIdentity.cast(packet.instance())<=retiredCast)return;
        if(active!=null&&active.matches(packet.instance(),packet.start())){
            if(active.inventoryHash!=packet.inventoryHash()||Double.doubleToLongBits(active.entryY)!=Double.doubleToLongBits(packet.entryY())){
                retire(active.cast(),"changed_flight_binding");return;
            }
            active.offer(packet);return;
        }
        if(active!=null&&GuardianActionIdentity.cast(packet.instance())<active.cast())return;
        if(pending!=null){
            long previous=GuardianActionIdentity.cast(pending.instance()),next=GuardianActionIdentity.cast(packet.instance());
            if(next<previous||next==previous&&(packet.instance()!=pending.instance()||packet.start()!=pending.start()
                ||packet.serverTick()<=pending.serverTick()))return;
        }
        pending=packet;
    }

    /** Called from LivingEntity.travel HEAD. True means exactly this accepted
     * local flight owns the step and vanilla travel must not run afterward. */
    public static boolean travel(LocalPlayer player){
        if(!synchronizeOwner()||player!=owner||Minecraft.getInstance().isPaused())return false;
        var motion=GuardianActionClient.airMovementMotion(player);
        long instance=GuardianActionClient.airMovementInstance(player);
        long now=level.getGameTime();
        if(!eligible(player)||motion==null||motion.definition().action()!=38||instance<=0
            ||now<motion.start()||now-motion.start()>=motion.duration()){
            if(active!=null)retire(active.cast(),"flight_no_longer_eligible");
            return false;
        }
        if(GuardianActionIdentity.cast(instance)<=retiredCast)return false;
        if(active!=null&&!active.matches(instance,motion.start()))retire(active.cast(),"different_accepted_flight");
        if(active==null){
            if(pending==null||pending.instance()!=instance||pending.start()!=motion.start())return false;
            if(selectedInventory()!=pending.inventoryHash()){
                retire(GuardianActionIdentity.cast(instance),"changed_movement_loadout");return false;
            }
            active=new CommandState(pending);pending=null;
            acceptedInstance=instance;acceptedStart=motion.start();lastEnd="none";
        }
        if(selectedInventory()!=active.inventoryHash){retire(active.cast(),"changed_movement_loadout");return false;}
        var mc=Minecraft.getInstance();
        int forward=mc.screen==null?(mc.options.keyUp.isDown()?1:0)-(mc.options.keyDown.isDown()?1:0):0;
        int left=mc.screen==null?(mc.options.keyLeft.isDown()?1:0)-(mc.options.keyRight.isDown()?1:0):0;
        // Use actual current momentum, including collision clipping and separately
        // accepted super impulses. Cached last-command velocity must not erase it.
        var command=active.advance(player.tickCount,player.getDeltaMovement(),forward,left,player.getYRot(),
            player.getY()-active.entryY,player.getGravity(),NativeWarlockSuperMovement.glideTuning(player));
        if(command==null)return true; // A repeated travel call cannot move twice.
        var consumed=active;
        player.setDeltaMovement(command.velocity());
        player.move(MoverType.SELF,command.velocity());
        player.fallDistance=0;
        player.calculateEntityAnimation(false);
        consumed.afterCollision=player.getDeltaMovement();consumed.movedAt=level.getGameTime();
        lastCommand=consumed;
        if(player.onGround())retire(consumed.cast(),"landed");
        return true;
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void tick(ClientTickEvent.Pre event){
        if(!synchronizeOwner()||active==null)return;
        var motion=GuardianActionClient.airMovementMotion(owner);
        long instance=GuardianActionClient.airMovementInstance(owner),now=level.getGameTime();
        if(!eligible(owner)||motion==null||motion.definition().action()!=38||!active.matches(instance,motion.start())
            ||now<motion.start()||now-motion.start()>=motion.duration()||selectedInventory()!=active.inventoryHash)
            retire(active.cast(),"flight_ended_before_travel");
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){
        owner=null;level=null;connection=null;acceptedInstance=0;acceptedStart=0;retiredCast=0;
        pending=null;active=null;lastCommand=null;checkedSkills=null;checkedLoadout=null;selectedInventory=0;lastEnd="logout";
    }

    /** Read-only facts from the actual last travel call; this never moves or steps. */
    public static Map<String,Object> snapshot(LocalPlayer player){
        if(player==null||player!=owner||player.level()!=level||lastCommand==null||lastCommand.movement==null)return Map.of();
        var source=lastCommand;var command=source.movement;var out=new LinkedHashMap<String,Object>();
        out.put("actual_instance",source.instance);out.put("actual_start",source.start);out.put("inventory_hash",source.inventoryHash);
        out.put("level_identity",System.identityHashCode(level));out.put("entity",player.getId());
        out.put("actual_local_tick",command.localTick());out.put("moved_at",source.movedAt);out.put("command_server_tick",command.serverTick());
        out.put("command_source",command.committed()?"committed_server_command":"native_prediction_from_actual_momentum");
        out.put("first_catch_already_in_committed_command",command.firstCatch());out.put("client_reapplied_first_catch",false);
        out.put("input_momentum",command.input());out.put("commanded_velocity",command.velocity());out.put("after_collision_velocity",source.afterCollision);
        out.put("gravity_scale",command.gravityScale());out.put("forward",command.forward());out.put("left",command.left());
        out.put("prediction_uses_daybreak_MC_glide_parameters",source.usedDaybreak);
        out.put("pitch_used_for_movement",false);out.put("move_calls",source.moveCalls);out.put("active",active==source);out.put("end_reason",lastEnd);
        out.put("accepted_instance",acceptedInstance);out.put("accepted_start",acceptedStart);out.put("retired_cast",retiredCast);
        out.put("vanilla_travel_cancelled",true);out.put("host_world_gravity_and_units_are_MC_adapter",true);
        return Map.copyOf(out);
    }

    private static boolean eligible(LocalPlayer player){
        return player.level()==level&&!player.isRemoved()&&GuardianMovementEvents.canAirJump(player)&&!player.isSleeping()
            &&player.containerMenu==player.inventoryMenu&&player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.WARLOCK
            &&GuardianSkillClient.elementalLoadout!=null&&GuardianSkillClient.elementalLoadout.guardianClass()==GuardianClass.WARLOCK
            &&selectedInventory()!=0;
    }

    private static long selectedInventory(){
        var skills=GuardianSkillClient.loadout;var loadout=GuardianSkillClient.elementalLoadout;
        if(skills!=checkedSkills||loadout!=checkedLoadout){
            checkedSkills=skills;checkedLoadout=loadout;selectedInventory=0;
            if(skills!=null&&loadout!=null&&skills.guardianClass()==GuardianClass.WARLOCK.ordinal()
                &&loadout.guardianClass()==GuardianClass.WARLOCK){
                var choices=GuardianMobility.options(loadout.guardianClass(),loadout.element());
                if(skills.jump()>=0&&skills.jump()<choices.size()){
                    long inventory=choices.get(skills.jump()).inventoryHash();
                    if(NativeWarlockGlidePhysics.parameters(inventory)!=null)selectedInventory=inventory;
                }
            }
        }
        return selectedInventory;
    }

    private static boolean synchronizeOwner(){
        var mc=Minecraft.getInstance();var nextConnection=mc.getConnection();
        if(connection!=nextConnection){
            retireCurrent("connection_changed");retiredCast=0;lastCommand=null;connection=nextConnection;
        }
        if(owner!=mc.player||level!=mc.level){
            retireCurrent("owner_or_level_changed");lastCommand=null;owner=mc.player;level=mc.level;
        }
        return owner!=null&&level!=null&&connection!=null&&owner.level()==level;
    }

    private static void retireCurrent(String reason){
        long cast=Math.max(GuardianActionIdentity.cast(acceptedInstance),active==null?0:active.cast());
        if(pending!=null)cast=Math.max(cast,GuardianActionIdentity.cast(pending.instance()));
        retire(cast,reason);
    }

    private static void retire(long cast,String reason){
        retiredCast=Math.max(retiredCast,cast);
        if(active!=null&&active.cast()<=retiredCast){active=null;lastEnd=reason;}
        if(pending!=null&&GuardianActionIdentity.cast(pending.instance())<=retiredCast)pending=null;
        if(acceptedInstance!=0&&GuardianActionIdentity.cast(acceptedInstance)<=retiredCast){acceptedInstance=0;acceptedStart=0;}
    }

    static boolean valid(GuardianGlidePhysicsPacket packet){
        return packet!=null&&GuardianActionIdentity.valid(packet.instance())&&packet.start()>=0&&packet.serverTick()>=packet.start()
            &&NativeWarlockGlidePhysics.parameters(packet.inventoryHash())!=null&&Double.isFinite(packet.entryY())
            &&packet.velocity()!=null&&Double.isFinite(packet.velocity().x)&&Double.isFinite(packet.velocity().y)&&Double.isFinite(packet.velocity().z)
            &&Float.isFinite(packet.gravityScale())&&packet.gravityScale()>=0;
    }

    /** The real per-flight command consumer, kept independent of Minecraft for
     * finite checks of committed-command, prediction and duplicate-step order. */
    static final class CommandState {
        final long instance,start,inventoryHash;
        final double entryY;
        final NativeWarlockGlidePhysics.Parameters parameters;
        private GuardianGlidePhysicsPacket latest;
        private long consumedServerTick=Long.MIN_VALUE;
        private int lastLocalTick=Integer.MIN_VALUE;
        private float gravityScale;
        private boolean usedDaybreak;
        private Movement movement;
        private Vec3 afterCollision=Vec3.ZERO;
        private long movedAt=Long.MIN_VALUE;
        private int moveCalls;
        CommandState(GuardianGlidePhysicsPacket packet){
            instance=packet.instance();start=packet.start();inventoryHash=packet.inventoryHash();entryY=packet.entryY();
            parameters=NativeWarlockGlidePhysics.parameters(inventoryHash);offer(packet);
        }
        long cast(){return GuardianActionIdentity.cast(instance);}
        boolean matches(long actualInstance,long actualStart){return instance==actualInstance&&start==actualStart;}
        boolean offer(GuardianGlidePhysicsPacket packet){
            if(!matches(packet.instance(),packet.start())||packet.inventoryHash()!=inventoryHash
                ||Double.doubleToLongBits(packet.entryY())!=Double.doubleToLongBits(entryY)
                ||latest!=null&&packet.serverTick()<=latest.serverTick())return false;
            latest=packet;return true;
        }
        Movement advance(int localTick,Vec3 actualMomentum,int forward,int left,float yaw,double heightGain,double gravity,
                         NativeWarlockSuperMovement.Tuning tuning){
            if(lastLocalTick==localTick)return null;
            boolean committed=latest.serverTick()>consumedServerTick;
            Vec3 velocity;
            if(committed){
                velocity=latest.velocity();gravityScale=latest.gravityScale();consumedServerTick=latest.serverTick();
            }else{
                var step=WarlockGlideBinding.step(parameters,tuning,actualMomentum,forward,left,yaw,heightGain,gravityScale,gravity,false);
                velocity=step.velocity();gravityScale=step.gravityScale();
            }
            usedDaybreak=!committed&&tuning!=null;lastLocalTick=localTick;moveCalls++;
            movement=new Movement(velocity,gravityScale,committed,committed&&latest.firstCatch(),latest.serverTick(),localTick,actualMomentum,forward,left);
            return movement;
        }
    }
    record Movement(Vec3 velocity,float gravityScale,boolean committed,boolean firstCatch,long serverTick,int localTick,Vec3 input,int forward,int left){}
    private NativeWarlockGlideClient(){}
}
