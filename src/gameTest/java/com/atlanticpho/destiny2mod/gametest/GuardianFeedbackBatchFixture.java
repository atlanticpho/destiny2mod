package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.entity.AmmoPickupEntity;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** One integrated-client batch. Commands prepare a bounded test scene only;
 * normal C2S requests, the normal cast kernel and real collisions own gameplay.
 * No existing full-flow controller is enabled alongside this fixture. */
@EventBusSubscriber(modid="destiny2mod")
public final class GuardianFeedbackBatchFixture {
    public record Case(String id,GuardianClass guardianClass,long hash,boolean airborne,boolean mobility,int slot){}
    public static final List<Case> CASES=List.of(
        new Case("knife_light_ground",GuardianClass.HUNTER,4016776974L,false,false,2),
        new Case("knife_light_air",GuardianClass.HUNTER,4016776974L,true,false,2),
        new Case("knife_weighted_ground",GuardianClass.HUNTER,4016776975L,false,false,2),
        new Case("knife_weighted_air",GuardianClass.HUNTER,4016776975L,true,false,2),
        new Case("knife_trick_ground",GuardianClass.HUNTER,4016776972L,false,false,2),
        new Case("knife_trick_air",GuardianClass.HUNTER,4016776972L,true,false,2),
        new Case("titan_lift_cast",GuardianClass.TITAN,852252789L,true,true,2),
        new Case("hunter_jump_cast",GuardianClass.HUNTER,4016776974L,true,true,2),
        new Case("warlock_glide_cast",GuardianClass.WARLOCK,1470370539L,true,true,2),
        new Case("hos_lift_attack",GuardianClass.TITAN,2747500761L,true,true,3),
        new Case("hammer_wall",GuardianClass.TITAN,852252789L,false,false,2),
        new Case("hammer_floor",GuardianClass.TITAN,852252789L,false,false,2),
        new Case("hammer_pickup",GuardianClass.TITAN,852252789L,false,false,2),
        new Case("hammer_support",GuardianClass.TITAN,852252789L,false,false,2),
        new Case("airborne_barricade_negative",GuardianClass.TITAN,0,true,true,0),
        new Case("ammo_world",GuardianClass.HUNTER,4016776974L,false,false,2),
        new Case("paid_tripmine",GuardianClass.TITAN,2946990961L,false,false,1),
        new Case("paid_tripmine_pvp",GuardianClass.TITAN,2946990961L,false,false,1),
        new Case("hunter_jump_during_cast",GuardianClass.HUNTER,4016776975L,true,false,2),
        new Case("hunter_blink_repeated_input",GuardianClass.HUNTER,95544329L,true,false,-1),
        new Case("hunter_blink_original_body_air",GuardianClass.HUNTER,95544329L,true,false,-1),
        new Case("hunter_blink_original_body_early_land",GuardianClass.HUNTER,95544329L,true,false,-1),
        new Case("warlock_blink_original_body",GuardianClass.WARLOCK,1237488984L,true,false,-1),
        new Case("well_high_air_landing",GuardianClass.WARLOCK,NativeWellOfRadianceLanding.WELL,true,false,3),
        new Case("well_high_air_cancel",GuardianClass.WARLOCK,NativeWellOfRadianceLanding.WELL,true,false,3),
        new Case("well_high_air_loadout_change",GuardianClass.WARLOCK,NativeWellOfRadianceLanding.WELL,true,false,3)
    );
    private static boolean warlockBlink(String id){return id.equals("warlock_blink_original_body");}
    private static boolean hunterBlinkBody(String id){return id.equals("hunter_blink_original_body_air")||id.equals("hunter_blink_original_body_early_land");}
    private static boolean blinkCase(String id){return id.equals("hunter_blink_repeated_input")||hunterBlinkBody(id)||warlockBlink(id);}
    private static boolean hunterCase(String id){return id.equals("hunter_jump_during_cast")||blinkCase(id);}
    private static boolean wellCase(String id){return id.startsWith("well_high_air_");}
    public record WellReservation(long inventoryHash,long castIdentity,long expires){}
    public record WellField(long inventoryHash,long castIdentity,long start,long until,long eventId,Vec3 origin,long nextPulse,int objectIdentity){}
    public record WellHeal(long tick,float before,float amount,Long fieldCast,Long fieldStart,boolean feetContact,
                           WellField actualField,Vec3 actualPosition,boolean cancelled,boolean livePaidField,String failure){}
    public record WellState(String guardianClass,String element,Long selectedHash,boolean alive,boolean invulnerable,
                            Double feetGap,boolean feetContact,WellReservation paidReservation,boolean landingPending,
                            long paidTick,Double paidFeetGap,Vec3 paidPosition,int chargeBefore,Integer chargeAfter,
                            long pendingFirstTick,Double pendingFirstFeetGap,long contactTick,long interruptedTick,String interruption,
                            WellField actualField,WellField firstField,long fieldBirthObservedTick,boolean fieldBirthContact,List<GuardianElementEffectPacket> fieldStarts,
                            float initialHealth,float health,List<WellHeal> sourceHeals,int fallingPositionSamples,int liveGroundedTicks,
                            NativeRoamingSupers.State tracking){}
    public record HunterAction(long instance,long start,int duration,int action){}
    public record HunterDisplacement(long instance,long tick,int age,double distance,Vec3 from,Vec3 to){}
    public record HunterEnd(long instance,long tick,int age){}
    public record HunterStop(long instance,long start,int duration,long observedTick,int observedAge){}
    public record HunterTeleport(long instance,long tick,int age,int baselineRequestId,int requestId,
                                 int requestListenerTick,int listenerTick,Vec3 requestedPosition,
                                 Vec3 firstGoodPosition,Vec3 sampledPosition){}
    public record HunterImpulse(long instance,long tick,Vec3 actualVelocity,Vec3 actualPosition,int actualAirJumps){}
    public record HunterBlinkContact(long instance,long tick,int age,boolean grounded,boolean collisionAbove,
                                     boolean collisionBelow,Vec3 position,Vec3 velocity){}
    public record HunterWitness(String element,String selectedMode,long movementHash,int airJumps,int maximumAirJumps,
                                long lastAirJump,List<Long> actualInputTicks,HunterAction foreground,HunterAction currentAir,
                                List<HunterAction> acceptedAir,List<Long> acceptedThrows,List<HunterEnd> endedAir,
                                List<HunterDisplacement> blinkDisplacements,List<HunterTeleport> blinkTeleportRequests,
                                List<HunterStop> actualStops,List<HunterImpulse> acceptedAirImpulses,int meleeSpendEvents,
                                long projectileReleaseTick,int projectileReleases,int windupOverlapSamples,
                                boolean earlyAirReplacement,boolean throwChangedDuringWindup,boolean verticalCollisionBelow,
                                List<HunterBlinkContact> blinkContacts,boolean lowCeiling){}
    public record Carrier(int entity,long hash,long cast,long born,double x,double y,double z,
                          double vx,double vy,double vz,boolean resting){}
    public record TripmineRoute(AABB queryBounds,AABB damageBounds,Vec3 tangent,Vec3 startCentre,Vec3 endCentre,
                                double queryProjectionRadius,double actorProjectionRadius,
                                double separatingGap,int collisionPreflightSamples,
                                boolean startStrictlyOutside,boolean endPointInsideConvex,boolean endPointInsideDamageConvex,
                                boolean supportingSurfaceAlongRoute){}
    public record TripmineDamage(long tick,String stage,String type,String message,float amount,float health,
                                 int directEntity,int causingEntity,Vec3 sourcePosition,Vec3 targetPosition,
                                 AABB targetBox,boolean collisionFree,boolean nativeTripmine,long nativeCast,boolean skillScorch){}
    public record TripmineState(long releaseTick,long fieldTick,long armedTick,long triggerTick,long detonationTick,long naturalStopTick,
                                int projectile,int target,float targetHealth,boolean deployed,boolean startOutside,
                                boolean crossing,boolean crossedVolume,int damageEvents,long damageTick,float damage,
                                Vec3 fieldPosition,Vec3 fieldNormal,TripmineRoute route,int movementSteps,
                                Vec3 targetPosition,AABB targetBox,List<TripmineDamage> allDamageSources,PvpRecipient pvp){}
    public record PvpRecipient(int ownerId,int targetId,UUID targetUuid,boolean realRemoteConnection,boolean guardian,
                               float healthBefore,float health,float maximumHealth,float shieldBefore,float shield,
                               int actualMovementSamples,Vec3 destination){}
    public record PvpLobby(int port,UUID owner,UUID peer,int peerEntity,boolean realRemoteConnection,String failure){}
    private static volatile PvpLobby pvpLobby;
    private static ServerPlayer pvpHost;
    public static PvpLobby pvpLobby(){return pvpLobby;}
    private static boolean tripmine(String id){return id.equals("paid_tripmine")||id.equals("paid_tripmine_pvp");}
    private static boolean pvp(String id){return id.equals("paid_tripmine_pvp");}
    private static String peerName(){return System.getProperty("destiny2mod.guardianFeedbackPeerName","D2TripRecipient");}
    public record Snapshot(String scenario,long tick,long cast,long castStart,int castDuration,int castAction,
                           long airCast,long airStart,int airDuration,int airAction,int meleeCooldown,int classCooldown,
                           int superCharge,int superActive,int busy,boolean grounded,boolean roaming,
                           double x,double y,double z,double vy,List<Carrier> carriers,int uniqueCarriers,
                           boolean paid,boolean airAtCast,boolean airPreserved,boolean bounced,boolean settled,
                           boolean recovered,boolean supportRemoved,boolean fellAfterSupport,int attacks,
                           String failure,boolean checked,List<Integer> ammoIds,TripmineState tripmine,
                           int selected,String item,String weaponInstance,HunterWitness hunter,WellState well){}
    private static final class Watch {
        final ServerPlayer owner;final Case spec;final long prepared;
        final Set<Integer> seen=new HashSet<>();final Map<Integer,Carrier> previous=new HashMap<>();
        final Set<Long> attacks=new HashSet<>();final List<Integer> ammo=new ArrayList<>();
        long cast=-1,start=-1,airCast=-1,airStart=-1;int duration,castAction,airDuration,airAction;
        int previousMeleeCooldown=-1;
        boolean paid,airAtCast,airPreserved,bounced,settled,recovered,supportRemoved,fellAfterSupport,checked,sawDescent;
        double settledY;int settledEntity=-1;String failure;
        LivingEntity tripmineTarget;boolean tripmineDeployed,tripmineStartOutside,tripmineCrossing,tripmineCrossed;
        float peerHealthBefore,peerShieldBefore;boolean peerPositivePoolLoss;Vec3 peerPrevious;double peerMaximumBefore;
        Vec3 tripmineDestination,tripmineTangent;int tripmineDamageEvents;long tripmineDamageTick=-1;float tripmineDamage;
        TripmineRoute tripmineRoute;int tripmineMovementSteps;
        final List<TripmineDamage> tripmineAllDamage=new ArrayList<>();
        long hunterSampleTick=-1,hunterLastInput=-1,hunterPositionTick=-1,hunterReleaseTick=-1;
        Vec3 hunterPosition;GuardianActionPacket hunterPreviousAir;
        final List<Long> hunterInputs=new ArrayList<>();final Set<Long> hunterThrows=new LinkedHashSet<>();
        final Map<Long,HunterAction> hunterAir=new LinkedHashMap<>();final Map<Long,HunterEnd> hunterEnds=new LinkedHashMap<>();
        final List<HunterDisplacement> hunterDisplacements=new ArrayList<>();
        final Map<Integer,HunterTeleport> hunterTeleports=new LinkedHashMap<>();
        final Map<Long,Integer> hunterTeleportBaseline=new LinkedHashMap<>();
        final Map<Long,HunterStop> hunterStops=new LinkedHashMap<>();
        final List<HunterImpulse> hunterImpulses=new ArrayList<>();
        final List<HunterBlinkContact> hunterBlinkContacts=new ArrayList<>();
        int hunterMaximumJumps,hunterSpends,hunterWindupOverlap;boolean hunterEarlyReplacement,hunterThrowChanged;
        long wellPaidTick=-1,wellPendingFirst=-1,wellContact=-1,wellInterrupted=-1,wellSampleTick=-1;
        double wellPaidGap=Double.NaN,wellPendingGap=Double.NaN;Vec3 wellPaidPosition,wellPreviousPosition;
        int wellChargeBefore,wellChargeAfter,wellFallingSamples,wellGroundedTicks;float wellInitialHealth;
        boolean wellPreviousPending,wellFieldBirthContact;long wellFieldBirthObservedTick=-1;String wellInterruption;WellField wellFirstField;
        final Set<GuardianElementEffectPacket> wellPacketObjects=Collections.newSetFromMap(new IdentityHashMap<>());
        final List<GuardianElementEffectPacket> wellStarts=new ArrayList<>();final List<WellHeal> wellHeals=new ArrayList<>();
        Watch(ServerPlayer owner,Case spec){this.owner=owner;this.spec=spec;prepared=owner.level().getGameTime();}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static final Set<Object> ARENAS=Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile Snapshot latest;
    public static Snapshot snapshot(){return latest;}
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.guardianFeedbackBatch");}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){if(!enabled())return;
        GuardianMotionFeedbackFixture.register(event.getDispatcher());
        GuardianProjectileFeedbackFixture.register(event.getDispatcher());
        GuardianThermalHudFeedbackFixture.register(event.getDispatcher());
        event.getDispatcher().register(Commands.literal("d2feedback").requires(s->s.hasPermission(2))
            .then(Commands.literal("pvp_open").executes(c->{openPvp(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("prepare").then(Commands.argument("case",StringArgumentType.word()).executes(c->{
                prepare(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"case"));return 1;})))
            .then(Commands.literal("check").executes(c->{check(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("remove_support").executes(c->{removeSupport(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("tripmine_cross").executes(c->{crossTripmine(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("tripmine_view").executes(c->{viewTripmine(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("cleanup").executes(c->{cleanup(c.getSource().getPlayerOrException());return 1;})));
    }
    private static void requireIsolated(ServerPlayer p){
        Path world=p.server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        Path validation=Path.of("E:/destiny2mod-workspace/validation/runs").toAbsolutePath().normalize();
        if(p.server.isDedicatedServer()||!world.startsWith(validation))throw new IllegalStateException("Feedback batch requires the isolated validation world");
    }
    private static Watch required(ServerPlayer p){return Objects.requireNonNull(WATCHES.get(p.getUUID()),"No prepared batch case");}
    private static void openPvp(ServerPlayer p){
        requireIsolated(p);int port=Integer.getInteger("destiny2mod.guardianFeedbackPvpPort",0);
        if(port<1024||port>65535||!peerName().matches("[A-Za-z0-9_]{1,16}")||peerName().equalsIgnoreCase(p.getGameProfile().getName()))
            throw new IllegalStateException("Explicit loopback port and distinct recipient username required");
        if(pvpLobby!=null){if(pvpHost!=p||pvpLobby.port()!=port)throw new IllegalStateException("Different PVP listener already owns this batch");return;}
        try{
            // publishServer binds all addresses and starts a LAN multicast pinger.
            // Use the ordinary listener directly, confined to this validation server.
            p.server.setUsesAuthentication(false);p.server.setPvpAllowed(true);
            p.server.getConnection().startTcpServerListener(java.net.InetAddress.getByName("127.0.0.1"),port);
            pvpHost=p;pvpLobby=new PvpLobby(port,p.getUUID(),null,-1,false,null);
        }catch(java.io.IOException error){pvpLobby=new PvpLobby(port,p.getUUID(),null,-1,false,error.toString());throw new IllegalStateException("Loopback PVP listener could not bind",error);}
    }
    private static ServerPlayer requiredPeer(ServerPlayer owner){
        var peer=owner.server.getPlayerList().getPlayerByName(peerName());
        if(pvpHost!=owner||peer==null||peer==owner||peer instanceof net.neoforged.neoforge.common.util.FakePlayer
            ||peer.level()!=owner.level()||peer.connection.getConnection().isMemoryConnection()
            ||!peer.getUUID().equals(net.minecraft.core.UUIDUtil.createOfflineProfile(peerName()).getId())
            ||!peer.connection.hasChannel(com.atlanticpho.destiny2mod.network.TripmineRecipientPacket.TYPE))
            throw new IllegalStateException("Actual separately connected loopback Guardian recipient required");
        return peer;
    }
    private static void tell(ServerPlayer p,String text){p.sendSystemMessage(Component.literal("[GuardianFeedbackBatch] "+text));}
    private static void cleanEntities(ServerPlayer p){
        // A prior real carrier may have left the small arena. Only this exact
        // player's carriers and this fixture's own tagged objects are retired.
        var entities=new ArrayList<Entity>();p.serverLevel().getAllEntities().forEach(entities::add);
        for(var entity:entities)if(entity.getTags().contains("guardian_feedback_batch")
            ||entity instanceof GuardianSkillProjectileEntity g&&g.getOwner()==p)entity.discard();
    }
    private static void cleanup(ServerPlayer p){
        var previous=WATCHES.get(p.getUUID());
        if(previous!=null&&pvp(previous.spec.id())&&previous.tripmineTarget instanceof ServerPlayer peer&&!peer.isRemoved()){
            peer.getAttribute(Attributes.MAX_HEALTH).setBaseValue(previous.peerMaximumBefore);peer.setHealth(peer.getMaxHealth());
            peer.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),previous.peerShieldBefore);GuardianMovementEvents.sync(peer,"");
        }
        GuardianAbilities.cancel(p);cleanEntities(p);WATCHES.remove(p.getUUID());
        if(previous!=null&&hunterBlinkBody(previous.spec.id()))blinkCeiling(p,false);
        if(previous!=null&&wellCase(previous.spec.id()))
            for(int x=-2;x<=2;x++)for(int z=-4;z<=-1;z++)p.serverLevel().setBlock(new BlockPos(x,111,z),Blocks.AIR.defaultBlockState(),2);
        p.setDeltaMovement(Vec3.ZERO);p.teleportTo(p.serverLevel(),.5,80,.5,0,0);tell(p,"CLEANUP");
    }
    private static void arena(ServerPlayer p){
        var level=p.serverLevel();if(!ARENAS.add(level))return;
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        // Shared once, never repeated for each cast. All changes are confined
        // to the dedicated fixture's floor and small clear volume.
        for(int x=-10;x<=10;x++)for(int z=-8;z<=24;z++){
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=98;y++)if(!level.isEmptyBlock(new BlockPos(x,y,z)))level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
    }
    private static void prepare(ServerPlayer p,String id){
        requireIsolated(p);if(!p.isAlive()||p.isRemoved())throw new IllegalStateException("Real respawn required before feedback preparation");
        var spec=CASES.stream().filter(c->c.id().equals(id)).findFirst().orElseThrow();
        GuardianAbilities.cancel(p);cleanEntities(p);arena(p);var level=p.serverLevel();
        blinkCeiling(p,false);
        // Reset the bounded wall/platform changes from the preceding case.
        for(int x=-3;x<=6;x++)for(int y=80;y<=86;y++)for(int z=2;z<=9;z++)
            if(!level.isEmptyBlock(new BlockPos(x,y,z)))level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),spec.guardianClass());p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        GuardianElement element=GuardianElement.SOLAR;
        if(blinkCase(id))element=Arrays.stream(GuardianElement.values())
            .filter(e->GuardianMobility.options(spec.guardianClass(),e).stream().anyMatch(o->o.mode()==GuardianMobility.Mode.BLINK&&o.inventoryHash()==spec.hash()))
            .findFirst().orElseThrow(()->new IllegalStateException("No current branch actually offers the requested Blink"));
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(spec.guardianClass(),element));
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);p.setData(ModAttachmentTypes.AIR_JUMPS.get(),0);
        p.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),level.getGameTime()-10);
        if(tripmine(id)){var all=NativeGrenadeAnimations.options(spec.guardianClass(),GuardianElement.SOLAR);int selected=-1;
            for(int i=0;i<all.size();i++)if(all.get(i).inventoryHash()==spec.hash())selected=i;
            if(selected<0)throw new IllegalStateException("Requested source Tripmine is absent");NativeGrenadeAnimations.select(p,selected);
        }else if(spec.hash()>0&&spec.hash()!=2747500761L&&!wellCase(id)&&!blinkCase(id)){var all=NativeMeleeAnimations.options(spec.guardianClass(),element);int selected=-1;
            for(int i=0;i<all.size();i++)if(all.get(i).inventoryHash()==spec.hash())selected=i;
            if(selected<0)throw new IllegalStateException("Requested source melee is absent: "+spec.hash());NativeMeleeAnimations.select(p,selected);
        }else if(spec.hash()==2747500761L||wellCase(id)){var all=NativeSuperAnimations.options(spec.guardianClass(),GuardianElement.SOLAR);int selected=-1;
            for(int i=0;i<all.size();i++)if(all.get(i).inventoryHash()==spec.hash())selected=i;
            if(selected<0)throw new IllegalStateException("Source Hammer of Sol is absent");NativeSuperAnimations.select(p,selected+NativeSuperAnimations.offset(spec.guardianClass(),GuardianElement.SOLAR));
        }else if(!blinkCase(id)){
            var all=NativeClassAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);int selected=-1;
            for(int i=0;i<all.size();i++){var entry=all.get(i).entry();var profile=entry==null?null:NativeClassGameplay.profile(entry.inventoryHash());if(profile!=null&&profile.mode()==NativeClassGameplay.Mode.TOWERING)selected=i;}
            if(selected<0)throw new IllegalStateException("Native grounded barricade negative control absent");NativeClassAnimations.select(p,selected);
        }
        var moves=GuardianMobility.options(spec.guardianClass(),element);int movement=-1;
        var wanted=blinkCase(id)?GuardianMobility.Mode.BLINK:id.equals("hunter_jump_during_cast")?GuardianMobility.Mode.HIGH_JUMP:
            switch(spec.guardianClass()){case TITAN->GuardianMobility.Mode.CATAPULT_LIFT;case HUNTER->GuardianMobility.Mode.TRIPLE_JUMP;case WARLOCK->GuardianMobility.Mode.BALANCED_GLIDE;};
        for(int i=0;i<moves.size();i++)if(moves.get(i).mode()==wanted)movement=i;
        if(movement<0)throw new IllegalStateException("Requested movement absent: "+wanted);GuardianMobility.select(p,movement);
        p.getInventory().clearContent();var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_1946491241_gun")));
        if(!(stack.getItem() instanceof GunItem gun))throw new IllegalStateException("Baseline gun absent");gun.initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),3);stack.set(ModDataComponents.GUN_RESERVE.get(),15);p.getInventory().selected=0;p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();
        double y=80;float yaw=0,pitch=12;
        if(hunterBlinkBody(id)){pitch=0;if(id.equals("hunter_blink_original_body_early_land"))blinkCeiling(p,true);}
        if(id.equals("hammer_wall")){for(int x=-3;x<=6;x++)for(int h=80;h<=85;h++)level.setBlock(new BlockPos(x,h,7),Blocks.STONE.defaultBlockState(),2);yaw=-20;pitch=0;}
        // The native launch is fast. At40 degrees the first floor reflection
        // travels beyond z24 before its second contact, so it cannot settle on
        // this bounded arena (and cannot remain on the smaller raised shelf).
        // A real near-vertical throw keeps the complete ballistic/bounce path
        // over its actual support; no teleport, velocity or RESTING is injected.
        if(id.startsWith("hammer_")&&!id.equals("hammer_wall"))pitch=88;
        if(id.equals("hammer_support")){y=83;for(int x=-2;x<=2;x++)for(int z=-1;z<=7;z++)level.setBlock(new BlockPos(x,82,z),Blocks.STONE.defaultBlockState(),2);}
        if(tripmine(id)){pitch=0;for(int x=-2;x<=2;x++)for(int h=80;h<=84;h++)level.setBlock(new BlockPos(x,h,5),Blocks.STONE.defaultBlockState(),2);}
        // One initial physical scene placement only. The client subsequently
        // walks off this platform; normal player motion owns the entire fall.
        // Clear it for every case so later Blink/motion cases cannot hit it.
        for(int x=-2;x<=2;x++)for(int z=-4;z<=8;z++)for(int h=99;h<=113;h++)
            if(!level.isEmptyBlock(new BlockPos(x,h,z)))level.setBlock(new BlockPos(x,h,z),Blocks.AIR.defaultBlockState(),2);
        if(wellCase(id)){
            y=112;pitch=0;
            for(int x=-2;x<=2;x++)for(int z=-4;z<=-1;z++)level.setBlock(new BlockPos(x,111,z),Blocks.STONE.defaultBlockState(),2);
        }
        p.teleportTo(level,.5,y,wellCase(id)?-1.5:.5,yaw,pitch);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        if(wellCase(id)){
            // Invulnerability is the existing fixture policy, set before any
            // paid input. It keeps cancel/loadout falls alive without writing
            // health, position or grounded state after the cast.
            p.setHealth(Math.max(1,p.getMaxHealth()-8));p.getFoodData().setFoodLevel(0);
        }
        var w=new Watch(p,spec);WATCHES.put(p.getUUID(),w);
        if(wellCase(id)){w.wellInitialHealth=p.getHealth();w.wellChargeBefore=p.getData(ModAttachmentTypes.SUPER_CHARGE.get());}
        if(pvp(id)){
            var target=requiredPeer(p);GuardianAbilities.cancel(target);target.setGameMode(GameType.SURVIVAL);target.setInvulnerable(false);
            target.getAbilities().flying=false;target.onUpdateAbilities();target.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);
            target.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);target.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.SOLAR));
            w.peerMaximumBefore=target.getAttribute(Attributes.MAX_HEALTH).getBaseValue();target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
            target.setHealth(target.getMaxHealth());target.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),GuardianMovementEvents.MAX_SHIELD);
            target.setData(ModAttachmentTypes.SHIELD_RECHARGE_DELAY.get(),400);target.getFoodData().setFoodLevel(20);
            target.teleportTo(level,7,80,5,180,0);target.setDeltaMovement(Vec3.ZERO);target.fallDistance=0;
            w.tripmineTarget=target;w.peerHealthBefore=target.getHealth();w.peerShieldBefore=target.getData(ModAttachmentTypes.PLAYER_SHIELD.get());
            GuardianAbilities.sync(target);GuardianMovementEvents.sync(target,"");
        }else if(tripmine(id)){
            var target=EntityType.HUSK.create(level);if(target==null)throw new IllegalStateException("Real Tripmine target absent");
            target.addTag("guardian_feedback_batch");target.setNoAi(true);target.setNoGravity(true);target.setPersistenceRequired();
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);target.setHealth(100);target.moveTo(7,80,5,180,0);
            if(!level.noCollision(target,target.getBoundingBox()))throw new IllegalStateException("Tripmine fixture parking target intersects world collision before spawn");
            if(!level.addFreshEntity(target))throw new IllegalStateException("Real Tripmine target could not spawn");w.tripmineTarget=target;
        }
        if(id.equals("ammo_world")){AmmoPickupEntity.spawn(level,new Vec3(-.9,80,4.5),AmmoType.SPECIAL,1);AmmoPickupEntity.spawn(level,new Vec3(1.6,80,5.5),AmmoType.HEAVY,1);
            for(var entity:level.getEntities((Entity)null,new AABB(-3,79,3,4,83,8),e->e instanceof AmmoPickupEntity)){entity.addTag("guardian_feedback_batch");w.ammo.add(entity.getId());}
            if(w.ammo.size()!=2)throw new IllegalStateException("Exactly two real world ammo bricks required");
        }
        GuardianAbilities.sync(p);GuardianMovementEvents.sync(p,"");latest=sample(w);tell(p,"READY "+id);
    }
    /** Fixed pre-input geometry only. A normal jump has .7 blocks of headroom;
     * real collision and gravity must produce the early landing. */
    private static void blinkCeiling(ServerPlayer p,boolean present){
        var level=p.serverLevel();
        var ceiling=Blocks.SMOOTH_STONE_SLAB.defaultBlockState()
            .setValue(net.minecraft.world.level.block.SlabBlock.TYPE,net.minecraft.world.level.block.state.properties.SlabType.TOP);
        for(int x=-2;x<=2;x++)for(int z=-2;z<=9;z++){
            var pos=new BlockPos(x,82,z);
            if(present)level.setBlock(pos,ceiling,2);
            else if(level.getBlockState(pos).equals(ceiling))level.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
        }
    }
    private static GuardianActionPacket air(ServerPlayer p){
        for(var channel:List.of(GuardianActionAuthority.Channel.LIFT,GuardianActionAuthority.Channel.GLIDE,GuardianActionAuthority.Channel.HUNTER_JUMP,GuardianActionAuthority.Channel.AIR_JUMP)){
            var packet=GuardianActionAuthority.tracking(p,channel);long now=p.level().getGameTime();
            if(packet!=null&&now>=packet.start()&&now<packet.start()+packet.duration())return packet;
        }return null;
    }
    private static Snapshot sample(Watch w){
        var p=w.owner;var movement=air(p);var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(movement!=null&&w.airCast<0){w.airCast=movement.instance();w.airStart=movement.start();w.airDuration=movement.duration();w.airAction=movement.action();}
        if(action!=null&&action.start()>=w.prepared&&w.cast<0){w.cast=action.instance();w.start=action.start();w.duration=action.duration();w.castAction=action.action();
            w.paid=w.spec.hash()==2747500761L||wellCase(w.spec.id())?p.getData(ModAttachmentTypes.SUPER_CHARGE.get())<FistsRules.CHARGE:
                tripmine(w.spec.id())?p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0:p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0;
            w.airAtCast=!p.onGround();
        }
        if(action!=null&&action.action()==181&&action.start()>=w.prepared&&!p.onGround()
            &&movement!=null&&movement.instance()==w.airCast)w.attacks.add(action.instance());
        if(w.cast>0&&movement!=null&&movement.instance()==w.airCast)w.airPreserved=true;
        if(hunterCase(w.spec.id()))observeHunter(w,action);
        if(wellCase(w.spec.id()))observeWell(w);
        var carriers=new ArrayList<Carrier>();
        for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity g&&g.getOwner()==p&&g.inventoryHash()==w.spec.hash()
            &&g.birthGameTime()>=w.prepared&&w.cast>0&&g.castIdentity()==w.cast){
            var v=g.getDeltaMovement();var now=new Carrier(g.getId(),g.inventoryHash(),g.castIdentity(),g.birthGameTime(),g.getX(),g.getY(),g.getZ(),v.x,v.y,v.z,g.isResting());carriers.add(now);w.seen.add(g.getId());
            var before=w.previous.put(g.getId(),now);if(before!=null&&before.vz()>0&&now.vz()<0)w.bounced=true;
            if(before!=null&&now.y()<before.y()-.001&&(before.vy()<0||now.vy()<0))w.sawDescent=true;
            if(w.spec.id().startsWith("hammer_")&&!w.spec.id().equals("hammer_wall")&&!w.settled
                &&(now.x()<-2||now.x()>3||now.z()<-1||now.z()>7.8))
                w.failure="Physical hammer left the bounded floor/support fixture before settling";
            var below=BlockPos.containing(g.position().add(0,-.1,0));
            boolean supported=!p.serverLevel().getBlockState(below).getCollisionShape(p.serverLevel(),below).isEmpty();
            double intendedFloor=w.spec.id().equals("hammer_support")?83:80;
            if(now.resting()&&supported&&w.sawDescent&&Math.abs(now.y()-intendedFloor)<.1){w.settled=true;if(w.settledEntity<0){w.settledEntity=now.entity();w.settledY=now.y();}}
            if(w.supportRemoved&&now.entity()==w.settledEntity&&now.y()<w.settledY-.15&&!now.resting())w.fellAfterSupport=true;
        }
        int cooldown=p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
        if(w.spec.id().equals("hammer_pickup")&&!w.seen.isEmpty()&&carriers.isEmpty()&&w.cast>0){
            var profile=NativeMeleeGameplay.profile(852252789L);
            double fraction=Math.min(1,profile.pickupEnergyFraction()+.2*ArmorStatRules.high(ArmorEffects.value(p,ArmorStat.MELEE)));
            int refund=(int)Math.round(profile.cooldownTicks()*fraction);
            // Pickup returns the configured fraction, not necessarily a full
            // charge. Distinguish that real jump from natural tick recharge.
            if(w.previousMeleeCooldown>=0&&w.previousMeleeCooldown-cooldown>=Math.min(w.previousMeleeCooldown,refund)-2)w.recovered=true;
        }
        w.previousMeleeCooldown=cooldown;
        return new Snapshot(w.spec.id(),p.level().getGameTime(),w.cast,w.start,w.duration,w.castAction,w.airCast,w.airStart,w.airDuration,w.airAction,
            p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),p.onGround(),NativeRoamingSupers.owns(p),
            p.getX(),p.getY(),p.getZ(),p.getDeltaMovement().y,List.copyOf(carriers),w.seen.size(),w.paid,w.airAtCast,w.airPreserved,w.bounced,w.settled,w.recovered,w.supportRemoved,w.fellAfterSupport,w.attacks.size(),w.failure,w.checked,List.copyOf(w.ammo),tripmineState(w),
             p.getInventory().selected,BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).toString(),ShotContext.weaponId(p.getMainHandItem()),hunterWitness(w),wellState(w));
    }
    private static HunterAction hunterAction(GuardianActionPacket p){return p==null?null:new HunterAction(p.instance(),p.start(),p.duration(),p.action());}
    private static final Map<Class<?>,Map<String,java.lang.reflect.Field>> WELL_FIELDS=new HashMap<>();
    /** Actual production objects only; metadata is cached and never mutated. */
    private static Object wellRead(Object receiver,String name){
        Class<?> type=receiver instanceof Class<?> c?c:receiver.getClass();
        try{
            var fields=WELL_FIELDS.computeIfAbsent(type,k->new HashMap<>());var field=fields.get(name);
            if(field==null){field=type.getDeclaredField(name);field.setAccessible(true);fields.put(name,field);}
            return field.get(receiver instanceof Class<?>?null:receiver);
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Read-only Well source field missing: "+type.getName()+"."+name,error);}
    }
    private static Object wellMap(Class<?> type,String name,ServerPlayer p){return ((Map<?,?>)wellRead(type,name)).get(p);}
    private static WellReservation wellReservation(ServerPlayer p){
        var value=wellMap(NativeRoamingSupers.class,"PENDING",p);if(value==null)return null;
        var profile=(NativeRoamingSupers.Profile)wellRead(value,"profile");
        return new WellReservation(profile.inventoryHash(),((Number)wellRead(value,"castIdentity")).longValue(),((Number)wellRead(value,"expires")).longValue());
    }
    private static WellField wellField(ServerPlayer p){
        var value=wellMap(NativeRoamingSupers.class,"CASTS",p);if(value==null)return null;
        var profile=(NativeRoamingSupers.Profile)wellRead(value,"p");if(profile.inventoryHash()!=NativeWellOfRadianceLanding.WELL)return null;
        return new WellField(profile.inventoryHash(),((Number)wellRead(value,"identity")).longValue(),((Number)wellRead(value,"start")).longValue(),
            ((Number)wellRead(value,"until")).longValue(),((Number)wellRead(value,"eventId")).longValue(),(Vec3)wellRead(value,"origin"),
            ((Number)wellRead(value,"nextPulse")).longValue(),System.identityHashCode(value));
    }
    private static Double wellFeetGap(ServerPlayer p){
        var feet=p.position();var hit=p.level().clip(new net.minecraft.world.level.ClipContext(feet.add(0,.01,0),feet.add(0,-64,0),
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK?Math.max(0,feet.y-hit.getLocation().y):null;
    }
    private static boolean wellFeetContact(ServerPlayer p){
        var feet=p.position();var hit=p.level().clip(new net.minecraft.world.level.ClipContext(feet.add(0,.01,0),feet.add(0,-.03,0),
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK&&hit.getDirection()==net.minecraft.core.Direction.UP;
    }
    /** Admit the actual first field at its source creation clock. Subsequent
     * heal callbacks may occur after vanilla restores the network position;
     * that cannot revoke already witnessed physical landing admission. */
    private static void observeWellFieldBirth(Watch w,WellField field,long now,boolean contact){
        if(w.wellFirstField!=null)return;
        w.wellFirstField=field;w.wellFieldBirthObservedTick=now;w.wellFieldBirthContact=contact;
        if(!w.paid||w.wellPaidTick<0||field.castIdentity()!=w.cast||field.start()!=now||!contact)
            w.failure="Well actual field birth lacked same-clock physical contact and the paid cast identity";
        if(contact&&w.wellContact<0)w.wellContact=now;
    }
    private static void observeWell(Watch w){
        var p=w.owner;long now=p.level().getGameTime();if(w.wellSampleTick==now)return;w.wellSampleTick=now;
        var reserved=wellReservation(p);boolean pending=NativeWellOfRadianceLanding.pending(p);var field=wellField(p);Double gap=wellFeetGap(p);
        if(reserved!=null&&reserved.inventoryHash()==w.spec.hash()&&reserved.castIdentity()==w.cast&&w.paid&&w.wellPaidTick<0){
            w.wellPaidTick=now;w.wellPaidGap=gap==null?Double.NaN:gap;w.wellPaidPosition=p.position();w.wellChargeAfter=p.getData(ModAttachmentTypes.SUPER_CHARGE.get());
            if(p.onGround()||gap==null||gap<=6)w.failure="Well paid reservation was not accepted above six blocks of actual floor clearance";
        }
        if(pending&&w.wellPendingFirst<0){w.wellPendingFirst=now;w.wellPendingGap=gap==null?Double.NaN:gap;}
        if(w.wellPaidTick>=0&&wellFeetContact(p)&&w.wellContact<0)w.wellContact=now;
        if(w.wellPaidTick>=0)w.wellGroundedTicks=p.isAlive()&&wellFeetContact(p)?w.wellGroundedTicks+1:0;
        if(w.wellPaidTick>=0&&w.wellPreviousPosition!=null&&p.getY()<w.wellPreviousPosition.y-.001)w.wellFallingSamples++;
        if(w.wellPreviousPending&&!pending&&field==null&&w.wellInterrupted<0){
            w.wellInterrupted=now;w.wellInterruption=GuardianLoadouts.current(p).element()!=GuardianElement.SOLAR?"actual_loadout_change":"actual_pending_cancel";
        }
        w.wellPreviousPending=pending;w.wellPreviousPosition=p.position();
        if(field!=null){
            observeWellFieldBirth(w,field,now,wellFeetContact(p));
            if(field.castIdentity()!=w.cast||field.objectIdentity()!=w.wellFirstField.objectIdentity())w.failure="Well released a different or repeated actual field object";
        }
        for(var active:((Map<?,?>)wellRead(GuardianElementFx.class,"ACTIVE")).values()){
            var packet=(GuardianElementEffectPacket)wellRead(active,"packet");
            if(packet.ownerId()==p.getId()&&packet.inventoryHash()==w.spec.hash()&&packet.serverTick()>=w.prepared&&packet.phase().equals("field_start")
                &&w.wellPacketObjects.add(packet))w.wellStarts.add(packet);
        }
        if((pending||reserved!=null)&&field!=null)w.failure="Well field consumed lifetime while its paid landing reservation was still pending";
        if(w.wellInterrupted>=0&&(field!=null||!w.wellStarts.isEmpty()||!w.wellHeals.isEmpty()))w.failure="Cancelled/reconfigured airborne Well produced a delayed field or source heal";
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST,receiveCanceled=true)
    public static void wellHeal(net.neoforged.neoforge.event.entity.living.LivingHealEvent event){
        if(!enabled()||!(event.getEntity() instanceof ServerPlayer p))return;
        var w=WATCHES.get(p.getUUID());if(w==null||!wellCase(w.spec.id()))return;
        var context=((ThreadLocal<?>)wellRead(com.atlanticpho.destiny2mod.combat.SourceHealing.class,"CURRENT")).get();
        if(context==null||wellRead(context,"healer")!=p||wellRead(context,"target")!=p)return;
        var field=wellField(p);long now=p.level().getGameTime();boolean contact=wellFeetContact(p);
        if(field!=null)observeWellFieldBirth(w,field,now,contact);
        boolean live=field!=null&&w.paid&&w.wellPaidTick>=0&&field.inventoryHash()==w.spec.hash()&&field.castIdentity()==w.cast
            &&now>=field.start()&&now<field.until()&&w.wellFirstField!=null&&w.wellFieldBirthContact
            &&w.wellFieldBirthObservedTick==field.start()&&field.objectIdentity()==w.wellFirstField.objectIdentity()
            &&field.eventId()==w.wellFirstField.eventId()&&field.start()==w.wellFirstField.start();
        String failure=null;
        if(!live)failure="Source Well healing occurred outside this actually landed paid live field";
        else if(event.isCanceled()||event.getAmount()<=0)failure="Actual Well source heal was cancelled or nonpositive";
        else{
            long expected=w.wellHeals.isEmpty()?field.start():w.wellHeals.getLast().tick()+10;
            if(now!=expected)failure="Actual Well heal cadence was not one immediate pulse followed by ten-tick pulses";
        }
        // Every actual own SourceHealing event is retained before failure is
        // published, including same-tick duplicates and missing-field events.
        // Null source fields mean no field was present, never invented zeroes.
        w.wellHeals.add(new WellHeal(now,p.getHealth(),event.getAmount(),field==null?null:field.castIdentity(),field==null?null:field.start(),contact,
            field,p.position(),event.isCanceled(),live,failure));
        if(failure!=null)w.failure=failure;
    }
    private static WellState wellState(Watch w){
        if(!wellCase(w.spec.id()))return null;var p=w.owner;var selected=NativeSuperAnimations.selected(p);
        return new WellState(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).name(),GuardianLoadouts.current(p).element().name(),selected==null?null:selected.inventoryHash(),
            p.isAlive(),p.isInvulnerable(),wellFeetGap(p),wellFeetContact(p),wellReservation(p),NativeWellOfRadianceLanding.pending(p),
            w.wellPaidTick,Double.isFinite(w.wellPaidGap)?w.wellPaidGap:null,w.wellPaidPosition,w.wellChargeBefore,w.wellPaidTick<0?null:w.wellChargeAfter,
            w.wellPendingFirst,Double.isFinite(w.wellPendingGap)?w.wellPendingGap:null,w.wellContact,w.wellInterrupted,w.wellInterruption,
            wellField(p),w.wellFirstField,w.wellFieldBirthObservedTick,w.wellFieldBirthContact,List.copyOf(w.wellStarts),w.wellInitialHealth,p.getHealth(),List.copyOf(w.wellHeals),w.wellFallingSamples,w.wellGroundedTicks,NativeRoamingSupers.trackingState(p));
    }
    private static void checkWell(Watch w){
        var p=w.owner;var state=wellState(w);long now=p.level().getGameTime();
        if(w.cast<=0||!w.paid||state.paidTick()<0||state.paidFeetGap()==null||state.paidFeetGap()<=6||state.pendingFirstTick()<0
            ||state.pendingFirstFeetGap()==null||state.pendingFirstFeetGap()<=6||state.fallingPositionSamples()<2)
            throw new IllegalStateException("Well actual paid high-air reservation, release wait or physical descent was not executed");
        if(!state.alive()||!state.feetContact()||state.contactTick()<0||state.paidReservation()!=null||state.landingPending())
            throw new IllegalStateException("Well did not survive to actual floor contact with its reservation retired");
        // FistsAbilities' real non-Arc PlayerTick adds one charge per tick even
        // during the paid reservation. Observe that recharge, never force zero.
        if(state.chargeBefore()!=FistsRules.CHARGE||state.chargeAfter()<0||state.chargeAfter()>state.paidTick()-w.start+1
            ||p.getData(ModAttachmentTypes.SUPER_CHARGE.get())>=state.chargeBefore())
            throw new IllegalStateException("Well was not paid once through the actual super budget");
        if(w.spec.id().equals("well_high_air_landing")){
            var field=state.actualField();var profile=NativeRoamingSupers.profile(w.spec.hash());var tracking=state.tracking();
            if(state.interruptedTick()>=0||field==null||state.fieldStarts().size()!=1||tracking==null||field.castIdentity()!=w.cast
                ||tracking.castIdentity()!=w.cast||field.start()!=state.contactTick()||field.until()-field.start()!=profile.durationTicks()
                ||tracking.remainingTicks()!=field.until()-now||field.start()<=w.start+profile.releaseTick()
                ||!state.fieldBirthContact()||state.fieldBirthObservedTick()!=field.start())
                throw new IllegalStateException("Well field was not created once at real landing with a new complete field lifetime");
            var packet=state.fieldStarts().getFirst();
            if(packet.eventId()!=field.eventId()||packet.serverTick()!=field.start()||packet.durationTicks()!=profile.durationTicks()
                ||packet.position().distanceToSqr(field.origin())>1e-8)
                throw new IllegalStateException("Actual Well field_start does not describe the same field clock and origin");
            int expectedPulses=1+(int)((now-field.start())/10);
            if(now-field.start()<25||state.sourceHeals().size()!=expectedPulses||state.sourceHeals().size()<3
                ||state.health()<=state.initialHealth()||state.initialHealth()>=p.getMaxHealth())
                throw new IllegalStateException("Actual landed Well source healing and applied health increase are missing");
            for(int i=0;i<state.sourceHeals().size();i++){
                var heal=state.sourceHeals().get(i);
                if(!heal.livePaidField()||heal.actualField()==null||heal.failure()!=null||heal.cancelled()
                    ||heal.fieldCast()==null||heal.fieldStart()==null||heal.fieldCast()!=w.cast||heal.fieldStart()!=field.start()
                    ||heal.tick()!=field.start()+10L*i||i==0&&!heal.feetContact()
                    ||heal.actualField().objectIdentity()!=field.objectIdentity()||heal.actualField().eventId()!=field.eventId()
                    ||heal.actualField().nextPulse()!=heal.tick()+10||Math.abs(heal.amount()-profile.healPerPulse())>1e-4)
                    throw new IllegalStateException("Well source heal lost its actual live field, initial contact, configured amount or ten-tick cadence");
            }
        }else{
            String expected=w.spec.id().equals("well_high_air_loadout_change")?"actual_loadout_change":"actual_pending_cancel";
            if(state.interruptedTick()<state.pendingFirstTick()||!expected.equals(state.interruption())||state.interruptedTick()>=state.contactTick()
                ||state.liveGroundedTicks()<40||state.actualField()!=null||state.firstField()!=null||!state.fieldStarts().isEmpty()
                ||!state.sourceHeals().isEmpty()||state.health()!=state.initialHealth()||state.tracking()!=null)
                throw new IllegalStateException("Well cancel/loadout branch did not execute in air and remain clean for forty live grounded ticks");
            if(w.spec.id().equals("well_high_air_loadout_change")&&!state.element().equals(GuardianElement.ARC.name()))
                throw new IllegalStateException("Actual requested Warlock loadout transaction was not accepted");
        }
    }
    private static GuardianActionPacket hunterAir(ServerPlayer p){
        long now=p.level().getGameTime();
        for(var channel:List.of(GuardianActionAuthority.Channel.HUNTER_BLINK,GuardianActionAuthority.Channel.HUNTER_JUMP)){
            var packet=GuardianActionAuthority.tracking(p,channel);
            // Blink owns a Flight and must actually remove its authority channel.
            // Do not hide a leaked expired Flight behind a test-side age filter.
            // Discrete jump packets have no persistent Flight; their source duration
            // gates the channel's read-only tracking replay normally.
            if(packet!=null&&now>=packet.start()&&(channel==GuardianActionAuthority.Channel.HUNTER_BLINK||now<packet.start()+packet.duration()))return packet;
        }return null;
    }
    /** Observe real authority channels and consecutive server positions; never run a movement step. */
    private static void observeHunter(Watch w,GuardianActionPacket foreground){
        var p=w.owner;long now=p.level().getGameTime();if(w.hunterSampleTick==now)return;w.hunterSampleTick=now;
        var current=hunterAir(p);long input=p.getData(ModAttachmentTypes.LAST_AIR_JUMP.get());
        if(input>=w.prepared&&input!=w.hunterLastInput){w.hunterInputs.add(input);w.hunterLastInput=input;}
        w.hunterMaximumJumps=Math.max(w.hunterMaximumJumps,p.getData(ModAttachmentTypes.AIR_JUMPS.get()));
        if(hunterBlinkBody(w.spec.id()))w.hunterBlinkContacts.add(new HunterBlinkContact(current==null?0:current.instance(),now,
            current==null?-1:(int)(now-current.start()),p.onGround(),p.verticalCollision&&!p.verticalCollisionBelow,
            p.verticalCollisionBelow,p.position(),p.getDeltaMovement()));
        if(p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>Math.max(0,w.previousMeleeCooldown)+1)w.hunterSpends++;
        if(foreground!=null&&foreground.start()>=w.prepared)w.hunterThrows.add(foreground.instance());
        if(current!=null){
            if(!w.hunterAir.containsKey(current.instance()))w.hunterImpulses.add(new HunterImpulse(current.instance(),now,p.getDeltaMovement(),p.position(),p.getData(ModAttachmentTypes.AIR_JUMPS.get())));
            if(current.action()==GuardianActionPacket.HUNTER_BLINK)
                w.hunterTeleportBaseline.putIfAbsent(current.instance(),((Number)hunterConnectionField(p,"awaitingTeleport")).intValue());
            w.hunterAir.putIfAbsent(current.instance(),hunterAction(current));
            if(w.hunterPreviousAir!=null&&current.instance()!=w.hunterPreviousAir.instance()
                &&now<w.hunterPreviousAir.start()+w.hunterPreviousAir.duration())w.hunterEarlyReplacement=true;
            if(w.spec.id().equals("hunter_jump_during_cast")&&w.cast>0&&now<w.start+NativeMeleeGameplay.profile(w.spec.hash()).releaseTick()){
                if(foreground!=null&&foreground.instance()==w.cast)w.hunterWindupOverlap++;
                else w.hunterThrowChanged=true;
            }
        }
        if(w.hunterPreviousAir!=null&&(current==null||current.instance()!=w.hunterPreviousAir.instance())){
            var previous=w.hunterPreviousAir;w.hunterEnds.putIfAbsent(previous.instance(),new HunterEnd(previous.instance(),now,(int)(now-previous.start())));
        }
        var blink=current!=null?current:w.hunterPreviousAir;
        if(blink!=null&&blink.action()==GuardianActionPacket.HUNTER_BLINK){
            // In MC 1.21.1 connection.tick restores firstGood after player.doTick.
            // A teleport issued inside PlayerTick.Post can therefore be visible
            // in the consecutive server positions only after the real client ACK.
            // Observe the pending vanilla request; never move/ACK the player here.
            var target=(Vec3)hunterConnectionField(p,"awaitingPositionFromClient");
            int request=((Number)hunterConnectionField(p,"awaitingTeleport")).intValue();
            int baseline=w.hunterTeleportBaseline.get(blink.instance());
            if(request!=baseline&&target!=null&&(hunterBlinkBody(w.spec.id())||target.distanceToSqr(p.position())>4)){
                var firstGood=new Vec3(((Number)hunterConnectionField(p,"firstGoodX")).doubleValue(),
                    ((Number)hunterConnectionField(p,"firstGoodY")).doubleValue(),((Number)hunterConnectionField(p,"firstGoodZ")).doubleValue());
                w.hunterTeleports.putIfAbsent(request,new HunterTeleport(blink.instance(),now,(int)(now-blink.start()),baseline,request,
                    ((Number)hunterConnectionField(p,"awaitingTeleportTime")).intValue(),((Number)hunterConnectionField(p,"tickCount")).intValue(),target,firstGood,p.position()));
            }
        }
        for(var stop:GuardianActionAuthority.trackingPackets(p)){
            if(stop.action()==GuardianActionPacket.STOP&&w.hunterAir.containsKey(stop.instance()))
                w.hunterStops.putIfAbsent(stop.instance(),new HunterStop(stop.instance(),stop.start(),stop.duration(),now,(int)(now-stop.start())));
        }
        if(blink!=null&&blink.action()==GuardianActionPacket.HUNTER_BLINK&&w.hunterPosition!=null&&w.hunterPositionTick==now-1){
            double distance=p.position().distanceTo(w.hunterPosition);
            if(distance>2)w.hunterDisplacements.add(new HunterDisplacement(blink.instance(),now,(int)(now-blink.start()),distance,w.hunterPosition,p.position()));
        }
        w.hunterPreviousAir=current;w.hunterPosition=p.position();w.hunterPositionTick=now;
    }
    private static Object hunterConnectionField(ServerPlayer p,String name){
        try{
            var field=net.minecraft.server.network.ServerGamePacketListenerImpl.class.getDeclaredField(name);
            field.setAccessible(true);return field.get(p.connection);
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Actual vanilla Blink teleport request field missing: "+name,error);}
    }
    private static HunterWitness hunterWitness(Watch w){
        if(!hunterCase(w.spec.id()))return null;var p=w.owner;var l=GuardianLoadouts.current(p);var options=GuardianMobility.options(l.guardianClass(),l.element());
        var selected=options.get(GuardianMobility.choice(p));long release=w.hunterReleaseTick;
        for(var before:w.previous.values())if(release<0||before.born()<release)release=before.born();w.hunterReleaseTick=release;
        return new HunterWitness(l.element().getSerializedName(),selected.mode().name(),selected.inventoryHash(),p.getData(ModAttachmentTypes.AIR_JUMPS.get()),w.hunterMaximumJumps,
            p.getData(ModAttachmentTypes.LAST_AIR_JUMP.get()),List.copyOf(w.hunterInputs),hunterAction(GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW)),hunterAction(hunterAir(p)),
            List.copyOf(w.hunterAir.values()),List.copyOf(w.hunterThrows),List.copyOf(w.hunterEnds.values()),List.copyOf(w.hunterDisplacements),
            List.copyOf(w.hunterTeleports.values()),List.copyOf(w.hunterStops.values()),List.copyOf(w.hunterImpulses),w.hunterSpends,
            release,w.seen.size(),w.hunterWindupOverlap,w.hunterEarlyReplacement,w.hunterThrowChanged,p.verticalCollisionBelow,
            List.copyOf(w.hunterBlinkContacts),w.spec.id().equals("hunter_blink_original_body_early_land"));
    }
    private static TripmineGrenadeLifecyclePacket tripminePacket(Watch w,int phase){return w.cast>0?NativeTripmineGrenadeEvents.diagnosticPacket(w.cast,phase):null;}
    private static long tripmineTick(Watch w,int phase){var packet=tripminePacket(w,phase);return packet==null?-1:packet.serverTick();}
    private static TripmineState tripmineState(Watch w){
        if(!tripmine(w.spec.id()))return null;
        var field=tripminePacket(w,TripmineGrenadeLifecyclePacket.FIELD);var target=w.tripmineTarget;
        if(field!=null&&(Math.abs(field.normal().y)>.01||field.normal().z>-.99))w.failure="Tripmine contacted a surface other than the prepared wall face";
        if(field!=null&&!w.tripmineDeployed){var entity=w.owner.serverLevel().getEntity(field.projectileId());
            w.tripmineDeployed=entity instanceof GuardianSkillProjectileEntity g&&g.isResting()&&g.castIdentity()==w.cast&&g.position().distanceToSqr(field.position())<.001;}
        return new TripmineState(tripmineTick(w,1),tripmineTick(w,2),tripmineTick(w,7),tripmineTick(w,6),tripmineTick(w,8),tripmineTick(w,5),
            field==null?-1:field.projectileId(),target==null?-1:target.getId(),target==null?0:target.getHealth(),w.tripmineDeployed,w.tripmineStartOutside,
            w.tripmineCrossing,w.tripmineCrossed,w.tripmineDamageEvents,w.tripmineDamageTick,w.tripmineDamage,field==null?null:field.position(),field==null?null:field.normal(),
            w.tripmineRoute,w.tripmineMovementSteps,target==null?null:target.position(),target==null?null:target.getBoundingBox(),List.copyOf(w.tripmineAllDamage),pvp(w.spec.id())&&target instanceof ServerPlayer peer?new PvpRecipient(w.owner.getId(),peer.getId(),peer.getUUID(),!peer.connection.getConnection().isMemoryConnection(),peer.getData(ModAttachmentTypes.CLASS_CHOSEN.get()),w.peerHealthBefore,peer.getHealth(),peer.getMaxHealth(),w.peerShieldBefore,peer.getData(ModAttachmentTypes.PLAYER_SHIELD.get()),w.tripmineMovementSteps,w.tripmineDestination):null);
    }
    private static double projectionRadius(AABB box,Vec3 direction){return Math.abs(direction.x)*box.getXsize()/2+Math.abs(direction.y)*box.getYsize()/2+Math.abs(direction.z)*box.getZsize()/2;}
    private static AABB targetBoxAtCentre(Watch w,Vec3 centre){var current=w.tripmineTarget.getBoundingBox();return current.move(centre.subtract(current.getCenter()));}
    private static boolean targetCollisionFree(Watch w,AABB box){return w.owner.serverLevel().getWorldBorder().isWithinBounds(box)&&w.owner.serverLevel().noCollision(w.tripmineTarget,box);}
    private static boolean targetRouteSafe(Watch w,AABB box){return targetCollisionFree(w,box)&&w.owner.serverLevel().getBlockCollisions(w.tripmineTarget,box.move(0,-.05,0)).iterator().hasNext();}
    private static AABB pointBox(Vec3 point){return new AABB(point.x-1e-4,point.y-1e-4,point.z-1e-4,point.x+1e-4,point.y+1e-4,point.z+1e-4);}
    /** Read-only construction of the actual separate C38F73/C3C42C geometry.
     * This never calls the trigger, scheduler or gameplay damage consumer. */
    private static NativeTripmineMcTrigger actualDamageQuery(Vec3 origin,Vec3 normal){
        try{var constructor=NativeTripmineMcTrigger.class.getDeclaredMethod("damage",Vec3.class,Vec3.class);constructor.setAccessible(true);return (NativeTripmineMcTrigger)constructor.invoke(null,origin,normal);}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Actual native Tripmine damage convex unavailable to read-only fixture",error);}
    }
    private static void crossTripmine(ServerPlayer p){
        var w=required(p);if(!tripmine(w.spec.id())||w.tripmineCrossing||w.tripmineTarget==null)throw new IllegalStateException("Exact paid Tripmine target required");
        var field=tripminePacket(w,2);if(field==null||tripminePacket(w,7)==null||tripminePacket(w,6)!=null||!w.tripmineDeployed)throw new IllegalStateException("Actual armed untriggered wall mine must precede crossing");
        Vec3 normal=field.normal().normalize(),baseTangent=new Vec3(0,1,0).cross(normal).normalize();
        var query=new NativeTripmineMcTrigger(field.position(),normal);var bounds=query.bounds();var centre=bounds.getCenter();
        var damageQuery=actualDamageQuery(field.position(),normal);
        double normalRadius=projectionRadius(bounds,normal),gap=.25;
        // Validate candidate boxes BEFORE relocating the target. The start
        // separates its whole AABB from the source bounds along the tangent;
        // the end point must pass the real convex SAT, not a guessed cone.
        for(double fraction:new double[]{.5,.35,.65,.2,.8,.1,.9,.05})for(int sign:new int[]{1,-1}){
            Vec3 projected=centre.add(normal.scale((fraction-.5)*2*normalRadius));
            // Keep the actual target's already valid standing height rather
            // than lifting its feet to the mine's authored beam centre.
            Vec3 end=new Vec3(projected.x,w.tripmineTarget.getBoundingBox().getCenter().y,projected.z);
            if(!query.intersects(pointBox(end))||!damageQuery.intersects(pointBox(end))||!targetRouteSafe(w,targetBoxAtCentre(w,end)))continue;
            Vec3 tangent=baseTangent.scale(sign);double queryRadius=projectionRadius(bounds,tangent),actorRadius=projectionRadius(w.tripmineTarget.getBoundingBox(),tangent);
            double offset=centre.subtract(end).dot(tangent)+queryRadius+actorRadius+gap;Vec3 start=end.add(tangent.scale(offset));
            var startBox=targetBoxAtCentre(w,start);if(query.intersects(startBox))continue;
            int steps=(int)Math.ceil(start.distanceTo(end)/.08);if(steps<1||steps>512)continue;
            boolean free=true;for(int i=0;i<=steps;i++)if(!targetRouteSafe(w,targetBoxAtCentre(w,start.lerp(end,(double)i/steps)))){free=false;break;}
            if(!free)continue;
            w.tripmineRoute=new TripmineRoute(bounds,damageQuery.bounds(),tangent,start,end,queryRadius,actorRadius,gap,steps+1,true,true,true,true);
            var destinationBox=targetBoxAtCentre(w,end);
            if(w.tripmineTarget instanceof ServerPlayer peer){
                Vec3 direction=end.subtract(start);float yaw=(float)Math.toDegrees(Math.atan2(-direction.x,direction.z));
                // Only fixture prepositioning. Crossing itself is the peer LocalPlayer's real W input.
                peer.teleportTo(peer.serverLevel(),start.x,start.y-startBox.getYsize()/2,start.z,yaw,0);
            }else w.tripmineTarget.moveTo(start.x,start.y-startBox.getYsize()/2,start.z,180,0);
            w.tripmineTarget.setDeltaMovement(Vec3.ZERO);w.peerPrevious=w.tripmineTarget.position();
            w.tripmineStartOutside=!query.intersects(w.tripmineTarget.getBoundingBox());
            if(!w.tripmineStartOutside||!targetCollisionFree(w,w.tripmineTarget.getBoundingBox())){
                w.failure="Tripmine fixture target placement failed actual outside/collision postcondition";throw new IllegalStateException(w.failure);}
            w.tripmineDestination=new Vec3(end.x,destinationBox.minY,end.z);w.tripmineTangent=tangent;w.tripmineCrossing=true;tell(p,"TRIPMINE_CROSSING");return;
        }
        w.failure="Tripmine fixture cannot find a collision-free strict-outside to actual-convex crossing route";throw new IllegalStateException(w.failure);
    }
    private static void viewTripmine(ServerPlayer p){
        var w=required(p);var field=tripminePacket(w,2);if(!tripmine(w.spec.id())||field==null||tripminePacket(w,6)!=null)throw new IllegalStateException("Untriggered wall mine required for inspection view");
        Vec3 camera=new Vec3(-3.5,80,1.5),d=field.position().subtract(camera.add(0,p.getEyeHeight(),0));
        p.teleportTo(p.serverLevel(),camera.x,camera.y,camera.z,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),(float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));p.setDeltaMovement(Vec3.ZERO);
        tell(p,"TRIPMINE_VIEW_READY");
    }
    private static void advanceTripmine(Watch w){
        if(!tripmine(w.spec.id())||w.tripmineTarget==null)return;
        if(!w.tripmineCrossing&&tripminePacket(w,6)!=null)w.failure="Tripmine triggered before the fixture target began its real crossing";
        if(pvp(w.spec.id())&&w.tripmineTarget instanceof ServerPlayer peer){
            if(peer.isRemoved()||!peer.isAlive()){w.failure="Actual PVP recipient left or died before source response cleanup";return;}
            if(w.tripmineCrossing){
                Vec3 now=peer.position();if(w.peerPrevious!=null&&now.distanceToSqr(w.peerPrevious)>1e-6)w.tripmineMovementSteps++;
                w.peerPrevious=now;var field=tripminePacket(w,2);
                if(field!=null&&new NativeTripmineMcTrigger(field.position(),field.normal()).intersects(peer.getBoundingBox()))w.tripmineCrossed=true;
            }
        }else if(w.tripmineCrossing&&w.tripmineDestination!=null&&w.tripmineTarget.isAlive()){
            Vec3 delta=w.tripmineDestination.subtract(w.tripmineTarget.position());
            if(delta.lengthSqr()>.0001){
                Vec3 step=delta.scale(Math.min(1,.16/delta.length()));var before=w.tripmineTarget.position();
                if(!targetCollisionFree(w,w.tripmineTarget.getBoundingBox().expandTowards(step))){w.failure="Tripmine fixture crossing encountered world collision before Entity.move";return;}
                w.tripmineTarget.move(MoverType.SELF,step);w.tripmineMovementSteps++;
                if(w.tripmineTarget.position().distanceToSqr(before.add(step))>1e-6){w.failure="Tripmine fixture real Entity.move was blocked before beam crossing";return;}
            }
            w.tripmineTarget.setDeltaMovement(Vec3.ZERO);var field=tripminePacket(w,2);
            if(field!=null&&new NativeTripmineMcTrigger(field.position(),field.normal()).intersects(w.tripmineTarget.getBoundingBox()))w.tripmineCrossed=true;
        }
        if(w.tripmineTarget.getHealth()<100&&tripminePacket(w,8)==null
            &&!(w.tripmineDamageEvents>0&&w.tripmineDamageTick==w.owner.level().getGameTime())){
            String cause=w.tripmineAllDamage.stream().filter(d->d.stage().equals("APPLIED")).findFirst().map(TripmineDamage::type).orElse("unobserved");
            w.failure="Real target lost health before independent Tripmine damage tick; actual_MC_source="+cause;
        }
    }
    private static void observeDamage(Watch w,String stage,DamageSource source,float amount){
        boolean nativeTripmine=source instanceof ArmorEffects.AbilityDamageSource a&&a.grenadeEvent!=null&&a.grenadeEvent.kind()==NativeSolarGrenadeDamage.Kind.TRIPMINE;
        long nativeCast=nativeTripmine?((ArmorEffects.AbilityDamageSource)source).grenadeEvent.cast():-1;
        String type=source.typeHolder().unwrapKey().map(k->k.location().toString()).orElse(source.getMsgId());
        if(w.tripmineAllDamage.size()>=128){w.failure="Bounded fixture damage-source ledger exhausted";return;}
        w.tripmineAllDamage.add(new TripmineDamage(w.owner.level().getGameTime(),stage,type,source.getMsgId(),amount,w.tripmineTarget.getHealth(),
            source.getDirectEntity()==null?-1:source.getDirectEntity().getId(),source.getEntity()==null?-1:source.getEntity().getId(),source.getSourcePosition(),
            w.tripmineTarget.position(),w.tripmineTarget.getBoundingBox(),targetCollisionFree(w,w.tripmineTarget.getBoundingBox()),nativeTripmine,nativeCast,
            source instanceof SkillElementCombat.SkillScorchDamageSource));
    }
    @SubscribeEvent public static void tripmineIncomingDamage(LivingIncomingDamageEvent event){if(!enabled())return;
        for(var w:WATCHES.values())if(tripmine(w.spec.id())&&event.getEntity()==w.tripmineTarget)observeDamage(w,"INCOMING",event.getSource(),event.getAmount());
    }
    @SubscribeEvent public static void tripmineDamage(LivingDamageEvent.Post event){if(!enabled())return;
        for(var w:WATCHES.values())if(tripmine(w.spec.id())&&event.getEntity()==w.tripmineTarget)observeDamage(w,"APPLIED",event.getSource(),event.getNewDamage());
        if(!(event.getSource() instanceof ArmorEffects.AbilityDamageSource source)||source.grenadeEvent==null||source.grenadeEvent.kind()!=NativeSolarGrenadeDamage.Kind.TRIPMINE)return;
        for(var w:WATCHES.values())if(tripmine(w.spec.id())&&w.cast==source.grenadeEvent.cast()&&event.getEntity()==w.tripmineTarget){
            w.tripmineDamageEvents++;w.tripmineDamageTick=source.grenadeEvent.tick();w.tripmineDamage+=event.getNewDamage();
            if(pvp(w.spec.id())&&w.tripmineTarget instanceof ServerPlayer peer)
                w.peerPositivePoolLoss|=w.peerHealthBefore>peer.getHealth()||w.peerShieldBefore>peer.getData(ModAttachmentTypes.PLAYER_SHIELD.get());
        }
    }
    private static void checkTripmine(Watch w){
        var state=tripmineState(w);if(state.releaseTick()<0||state.fieldTick()<0||state.armedTick()!=state.fieldTick()||!state.deployed())throw new IllegalStateException("Paid Tripmine release/wall attachment/arming evidence absent");
        if(w.tripmineRoute==null||!w.tripmineRoute.startStrictlyOutside()||!w.tripmineRoute.endPointInsideConvex()
            ||!w.tripmineRoute.endPointInsideDamageConvex()||!w.tripmineRoute.supportingSurfaceAlongRoute()||w.tripmineMovementSteps<1)
            throw new IllegalStateException("Real source-volume route, collision/support preflight or actual movement evidence absent");
        if(!state.startOutside()||!state.crossedVolume()||state.triggerTick()<state.armedTick()+12)throw new IllegalStateException("Target did not cross actual source volume after observed armed idle");
        if(state.detonationTick()-state.triggerTick()!=14||state.naturalStopTick()!=state.detonationTick())throw new IllegalStateException("Tripmine independent damage/naturalstop timing differs");
        if(state.damageEvents()!=1||state.damageTick()!=state.detonationTick()||(!pvp(w.spec.id())&&(state.damage()<=0||state.targetHealth()>=100))||pvp(w.spec.id())&&!w.peerPositivePoolLoss)throw new IllegalStateException("Actual once-only Tripmine damage event is absent or mistimed");
        if(!pvp(w.spec.id())){
            var explosions=w.tripmineAllDamage.stream().filter(d->d.stage().equals("APPLIED")&&d.nativeTripmine()).toList();
            var burns=w.tripmineAllDamage.stream().filter(d->d.stage().equals("APPLIED")&&d.skillScorch()).toList();
            if(explosions.size()!=1||explosions.getFirst().nativeCast()!=w.cast||explosions.getFirst().tick()!=state.detonationTick()
                ||explosions.getFirst().amount()<=0||explosions.getFirst().skillScorch())
                throw new IllegalStateException("Tripmine explosion is not one positive independent applied hit at detonation");
            if(burns.size()<2)throw new IllegalStateException("Tripmine follow-up independent scorch damage evidence absent");
            long previous=state.detonationTick();
            for(var burn:burns){
                if(burn.nativeTripmine()||burn.amount()<=0||burn.tick()-previous!=10)
                    throw new IllegalStateException("Tripmine follow-up burn reused explosion damage or lost its independent cadence");
                previous=burn.tick();
            }
        }
        if(w.owner.serverLevel().getEntity(state.projectile())!=null)throw new IllegalStateException("Tripmine deployed carrier survived natural completion");
    }
    private static void removeSupport(ServerPlayer p){
        var w=required(p);if(!w.spec.id().equals("hammer_support")||!w.settled||w.supportRemoved)throw new IllegalStateException("A real settled hammer must precede support removal");
        var entity=p.serverLevel().getEntity(w.settledEntity);if(!(entity instanceof GuardianSkillProjectileEntity g)||!g.isResting())throw new IllegalStateException("Settled carrier is no longer present");
        var below=BlockPos.containing(g.position().add(0,-.1,0));
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)p.serverLevel().setBlock(below.offset(x,0,z),Blocks.AIR.defaultBlockState(),2);
        w.supportRemoved=true;tell(p,"SUPPORT_REMOVED "+w.spec.id());
    }
    private static void checkHunterBlinkBody(Watch w,Snapshot state){
        var h=state.hunter();
        if(!h.element().equals("arc")||!h.selectedMode().equals("BLINK")||h.movementHash()!=95544329L
            ||h.acceptedAir().size()!=1||h.actualInputTicks().size()!=1)
            throw new IllegalStateException("One normal Hunter Arc Blink request and its actual option were not observed");
        var action=h.acceptedAir().getFirst();
        if(action.action()!=GuardianActionPacket.HUNTER_BLINK||action.duration()!=HunterActionRules.BLINK_TICKS||h.earlyAirReplacement())
            throw new IllegalStateException("Hunter Blink body case replaced its accepted instance or changed its 14tick lifetime");
        if(h.blinkContacts().stream().noneMatch(c->c.instance()==action.instance()&&!c.grounded()&&c.age()>=0&&c.age()<action.duration()))
            throw new IllegalStateException("Actual accepted Hunter Blink did not have an airborne sample");
        if(h.lowCeiling()&&(h.blinkContacts().stream().filter(c->c.instance()==action.instance()&&c.grounded()&&c.collisionBelow()
                &&c.age()>0&&c.age()<action.duration()).count()<2))
            throw new IllegalStateException("Fixed low ceiling did not produce a real early landing during the accepted Blink lifetime");
        var requests=h.blinkTeleportRequests().stream().filter(t->t.instance()==action.instance()).toList();
        if(requests.size()!=1||requests.getFirst().age()!=HunterActionRules.BLINK_RELEASE)
            throw new IllegalStateException("Actual Hunter Blink did not issue its one vanilla release request at 6tick");
        if(h.endedAir().stream().noneMatch(e->e.instance()==action.instance()&&e.age()==HunterActionRules.BLINK_TICKS)
            ||h.actualStops().stream().noneMatch(stop->stop.instance()==action.instance()&&stop.start()==action.start()
                &&stop.duration()==action.duration()&&stop.observedAge()==HunterActionRules.BLINK_TICKS)||h.currentAir()!=null)
            throw new IllegalStateException("Hunter Blink did not naturally retire with its original same-instance 14tick marker");
        if(h.meleeSpendEvents()!=0||!h.acceptedThrows().isEmpty())
            throw new IllegalStateException("Hunter Blink body case spent an unrelated skill");
    }
    private static void check(ServerPlayer p){
        var w=required(p);var state=sample(w);
        try{
            if(wellCase(w.spec.id())){
                checkWell(w);
            }else if(hunterBlinkBody(w.spec.id())){
                checkHunterBlinkBody(w,state);
            }else if(blinkCase(w.spec.id())){
                var h=state.hunter();
                boolean warlock=warlockBlink(w.spec.id());int expected=warlock?1:2;
                if(!h.selectedMode().equals("BLINK")||h.movementHash()!=w.spec.hash()||h.acceptedAir().size()!=expected)
                    throw new IllegalStateException("Requested real current-option Blink instances were not accepted");
                var first=h.acceptedAir().getFirst();var second=h.acceptedAir().getLast();
                if(first.action()!=GuardianActionPacket.HUNTER_BLINK||second.action()!=GuardianActionPacket.HUNTER_BLINK
                    ||first.duration()!=HunterActionRules.BLINK_TICKS||second.duration()!=HunterActionRules.BLINK_TICKS
                    ||!warlock&&second.start()-first.start()<HunterActionRules.BLINK_COOLDOWN||h.earlyAirReplacement())
                    throw new IllegalStateException("Blink was replaced/restarted or ignored its actual cooldown");
                if(h.actualInputTicks().stream().noneMatch(t->t-first.start()>=4&&t-first.start()<=5)
                    ||!warlock&&h.actualInputTicks().stream().noneMatch(t->t-first.start()>HunterActionRules.BLINK_TICKS&&t-first.start()<HunterActionRules.BLINK_COOLDOWN))
                    throw new IllegalStateException("Required repeated input and cooldown rejection were not actually processed by the server");
                for(var action:h.acceptedAir()){
                    var teleports=h.blinkTeleportRequests().stream().filter(t->t.instance()==action.instance()).toList();
                    if(teleports.size()!=1||teleports.getFirst().age()!=HunterActionRules.BLINK_RELEASE)
                        throw new IllegalStateException("Blink did not issue exactly one real vanilla teleport request at the original release tick");
                    var displacement=h.blinkDisplacements().stream().filter(d->d.instance()==action.instance()).toList();
                    if(displacement.size()!=1||displacement.getFirst().tick()<teleports.getFirst().tick()
                        ||displacement.getFirst().to().distanceToSqr(teleports.getFirst().requestedPosition())>1)
                        throw new IllegalStateException("Blink real server displacement did not match its original issued teleport target");
                    if(h.endedAir().stream().noneMatch(e->e.instance()==action.instance()&&e.age()==HunterActionRules.BLINK_TICKS))
                        throw new IllegalStateException("Blink did not naturally end on the original authority deadline");
                    if(h.actualStops().stream().noneMatch(stop->stop.instance()==action.instance()&&stop.start()==action.start()
                        &&stop.duration()==(warlock?0:action.duration())&&stop.observedAge()==HunterActionRules.BLINK_TICKS))
                        throw new IllegalStateException("Blink natural body completion did not publish the same-instance original-duration marker");
                }
                if(h.currentAir()!=null||h.meleeSpendEvents()!=0||!h.acceptedThrows().isEmpty())throw new IllegalStateException("Blink left an owner or spent an unrelated skill");
            }else if(w.spec.id().equals("airborne_barricade_negative")){
                if(w.cast>0||p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())!=0)throw new IllegalStateException("Ground-only barricade was accepted/spent while airborne");
            }else{
                if(w.cast<=0||!w.paid)throw new IllegalStateException("No actual paid cast");
                if(w.spec.airborne()&&!w.airAtCast&&w.spec.hash()!=2747500761L)throw new IllegalStateException("Cast was not accepted in real air");
                if(w.spec.mobility()&&(w.airCast<=0||!w.airPreserved))throw new IllegalStateException("Original air movement did not survive the cast");
                var profile=NativeMeleeGameplay.profile(w.spec.hash());int expected=profile==null?1:profile.projectiles();
                if(w.spec.hash()!=2747500761L&&w.seen.size()!=expected)throw new IllegalStateException("Actual finite projectile count differs: "+w.seen.size()+" expected="+expected);
                if(w.spec.id().equals("hos_lift_attack")&&(w.attacks.size()<2||w.seen.size()<2))throw new IllegalStateException("Two real airborne super attacks are required");
                if(w.spec.id().equals("hammer_wall")&&!w.bounced)throw new IllegalStateException("No real forward-to-backward wall reflection");
                if(w.spec.id().equals("hammer_floor")&&!w.settled)throw new IllegalStateException("Hammer never reached a stable real ground rest");
                if(w.spec.id().equals("hammer_pickup")&&!w.recovered)throw new IllegalStateException("Physical owner pickup did not return melee charge");
                if(w.spec.id().equals("hammer_support")&&(!w.supportRemoved||!w.fellAfterSupport))throw new IllegalStateException("Hammer did not resume gravity after real support removal");
                if(tripmine(w.spec.id()))checkTripmine(w);
                if(w.spec.id().equals("hunter_jump_during_cast")){
                    var h=state.hunter();int release=NativeMeleeGameplay.profile(w.spec.hash()).releaseTick();
                    if(!h.selectedMode().equals("HIGH_JUMP")||h.acceptedAir().size()!=1||h.maximumAirJumps()!=1||h.meleeSpendEvents()!=1
                        ||h.acceptedThrows().size()!=1||h.acceptedThrows().getFirst()!=w.cast||h.throwChangedDuringWindup()||h.windupOverlapSamples()<1)
                        throw new IllegalStateException("Air jump replaced the paid throw or consumed more than one configured charge");
                    var jump=h.acceptedAir().getFirst();
                    if(jump.action()!=GuardianActionPacket.HUNTER_JUMP||jump.instance()==w.cast||jump.start()<=w.start||jump.start()>=w.start+release
                        ||jump.duration()!=HunterActionRules.JUMP_TICKS||h.projectileReleaseTick()!=w.start+release||h.projectileReleases()!=1)
                        throw new IllegalStateException("No independent original-clock jump during weighted windup, or the original single knife release changed");
                    if(h.actualInputTicks().stream().noneMatch(t->t-jump.start()>=4&&t-jump.start()<=8))
                        throw new IllegalStateException("Single-charge rejection input was not actually processed during the accepted jump");
                }
            }
            w.checked=true;latest=sample(w);tell(p,"CHECK "+w.spec.id()+" PASS");
        }catch(RuntimeException error){w.failure=error.getMessage();latest=sample(w);tell(p,"CHECK "+w.spec.id()+" FAIL "+w.failure);}
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){if(!enabled())return;
        if(pvpHost!=null&&!pvpHost.isRemoved()){
            var peer=pvpHost.server.getPlayerList().getPlayerByName(peerName());
            boolean remote=peer!=null&&peer!=pvpHost&&!(peer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&!peer.connection.getConnection().isMemoryConnection();
            pvpLobby=new PvpLobby(pvpLobby.port(),pvpHost.getUUID(),peer==null?null:peer.getUUID(),peer==null?-1:peer.getId(),remote,pvpLobby.failure());
        }
        for(var w:List.copyOf(WATCHES.values()))if(w.owner.isAlive()&&!w.owner.isRemoved()){advanceTripmine(w);latest=sample(w);}
        GuardianMotionFeedbackFixture.tick();
        GuardianProjectileFeedbackFixture.tick();
        GuardianThermalHudFeedbackFixture.tick();
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){WATCHES.clear();ARENAS.clear();latest=null;pvpHost=null;pvpLobby=null;}
    private GuardianFeedbackBatchFixture(){}
}
