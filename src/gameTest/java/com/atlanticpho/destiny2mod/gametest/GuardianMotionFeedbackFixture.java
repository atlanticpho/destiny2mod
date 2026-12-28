package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

/** Server fixture called by the ONE feedback controller's existing command/tick
 * handlers. No EventBus subscriber, launcher flag, synthetic cast or hit input.
 * Commands equip items/reset an isolated arena; normal C2S inputs own actions. */
public final class GuardianMotionFeedbackFixture {
    public record Spec(String id,String item,String kind,int ticks,boolean offhand,boolean leftHanded,long superHash){}
    public static final List<Spec> CASES=cases();
    private static List<Spec> cases(){
        var rows=new ArrayList<Spec>();
        rows.add(new Spec("old_sunshot_alias","destiny2mod:sunshot_gun","fp_reference",80,false,false,0));
        rows.add(new Spec("old_sunshot","destiny2mod:weapon_2907129557_gun","gun",120,false,false,0));
        for(long hash:new long[]{1863583117L,2819552809L,1419158093L,3146657388L,3210792817L,
            3146657389L,3984776322L,2873508409L,71057630L,4062069077L,954563454L,1685137410L,4284533075L})
            rows.add(new Spec("gun_"+hash,"destiny2mod:weapon_"+hash+"_gun","gun",120,false,false,0));
        for(long hash:new long[]{1270948323L,3049715579L,1085743380L})
            rows.add(new Spec("sword_"+hash,"destiny2mod:weapon_"+hash+"_gun","sword",hash==3049715579L?300:80,false,false,0));
        rows.add(new Spec("mc_empty","minecraft:air","mc",55,false,false,0));
        rows.add(new Spec("hunter_withering_gambler","minecraft:air","hunter_charge",120,false,false,0));
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.TitanSmallAbilityFeedback.cases());
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.TitanBarricadeFeedback.cases());
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.NativeWellAuxiliaryFeedback.cases());
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.TitanHoSFragmentAudioFeedback.cases());
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.TitanMaulMode2Feedback.cases());
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.NativeWarlockSuperClosureFeedback.cases());
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.NativeIcarusDashFeedback.cases());
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback.cases());
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback.cases());
        rows.add(new Spec("mc_stone","minecraft:stone","mc",55,false,false,0));
        rows.add(new Spec("mc_sword","minecraft:iron_sword","mc",55,false,false,0));
        rows.add(new Spec("mc_shield_offhand","minecraft:stick","mc",65,true,false,0));
        rows.add(new Spec("mc_torch_left","minecraft:torch","mc",55,false,true,0));
        for(long hash:new long[]{814876685L,3260753130L,720351794L})
            rows.add(new Spec("bow_"+hash,"destiny2mod:weapon_"+hash+"_gun","bow",160,false,false,0));
        rows.add(new Spec("bow_left_dominant","destiny2mod:weapon_720351794_gun","bow",160,false,true,0));
        for(var item:List.of("minecraft:air","minecraft:stone","destiny2mod:sunshot_gun",
            "destiny2mod:weapon_1270948323_gun","destiny2mod:weapon_814876685_gun"))
            rows.add(new Spec("air_"+rows.size(),item,"air",85,false,false,0));
        for(long hunterHash:new long[]{375052468L,375052469L,375052471L})for(String phase:List.of("ground","air"))
            rows.add(new Spec("hunter_solar_"+hunterHash+"_"+phase,"destiny2mod:sunshot_gun","hunter_solar",hunterHash==375052471L?125:hunterHash==375052469L?250:220,false,false,hunterHash));
        rows.add(new Spec("super_hos","destiny2mod:sunshot_gun","super",360,false,false,2747500761L));
        rows.add(new Spec("titan_maul_source_audio","destiny2mod:sunshot_gun","solar_audio",440,false,false,2747500760L));
        rows.add(new Spec("titan_maul_sustain_natural","destiny2mod:sunshot_gun","solar_audio",440,false,false,2747500760L));
        rows.add(new Spec("golden_camera_first_natural","destiny2mod:sunshot_gun","golden_camera",340,false,false,375052468L));
        rows.add(new Spec("golden_camera_third_natural","destiny2mod:sunshot_gun","golden_camera",340,false,false,375052469L));
        rows.add(new Spec("titan_hos_source_audio","destiny2mod:sunshot_gun","solar_audio",240,false,false,2747500761L));
        rows.add(new Spec("super_maul","destiny2mod:sunshot_gun","super",480,false,false,2747500760L));
        rows.add(new Spec("super_maul_air","destiny2mod:sunshot_gun","super",480,false,false,2747500760L));
        for(long hash:new long[]{2747500761L,2747500760L})for(String phase:List.of("ground","air_natural","air_cancel"))
            rows.add(new Spec("solar_physics_"+(hash==2747500761L?"hos":"maul")+"_"+phase,
                "destiny2mod:sunshot_gun","solar_physics",180,false,false,hash));
        rows.add(new Spec("hos_native_sprint_aim","destiny2mod:sunshot_gun","solar_aim",240,false,false,2747500761L));
        rows.add(new Spec("maul_native_sprint_aim","destiny2mod:sunshot_gun","solar_aim",240,false,false,2747500760L));
        for(long hash:new long[]{2747500761L,2747500760L})rows.add(new Spec(
            "solar_movement_"+(hash==2747500761L?"hos":"maul")+"_lifecycle",
            "destiny2mod:sunshot_gun","solar_movement",720,false,false,hash));
        rows.add(new Spec("maul_streak_source_geometry","destiny2mod:sunshot_gun","maul_geometry",360,false,false,2747500760L));
        rows.add(new Spec("daybreak_ground_parallel_exit_shoot","destiny2mod:sunshot_gun","daybreak_ground",300,false,false,2274196886L));
        rows.add(new Spec("daybreak_air_start_exit_ads","destiny2mod:sunshot_gun","daybreak_air",180,false,false,2274196886L));
        rows.add(new Spec("daybreak_early_cancel_and_weapon_interrupts","destiny2mod:sunshot_gun","daybreak_interrupts",480,false,false,2274196886L));
        rows.add(new Spec("daybreak_natural_expiry_charge","destiny2mod:weapon_814876685_gun","daybreak_expiry",420,false,false,2274196886L));
        rows.add(new Spec("daybreak_hard_lifecycle_clear","destiny2mod:sunshot_gun","daybreak_hard",420,false,false,2274196886L));
        rows.add(new Spec("maul_heavy_materials_exit_only","destiny2mod:sunshot_gun","maul_heavy",200,false,false,2747500760L));
        rows.add(new Spec("warlock_body_song_ground","destiny2mod:sunshot_gun","warlock_body",110,false,false,2274196884L));
        rows.add(new Spec("warlock_body_song_air","destiny2mod:sunshot_gun","warlock_body",120,false,false,2274196884L));
        rows.add(new Spec("warlock_body_nova_vortex","destiny2mod:sunshot_gun","warlock_body",100,false,false,1656118681L));
        rows.add(new Spec("warlock_body_nova_cataclysm","destiny2mod:sunshot_gun","warlock_body",100,false,false,1656118682L));
        rows.add(new Spec("warlock_body_storm_legacy31","destiny2mod:sunshot_gun","warlock_body",100,false,false,1081893460L));
        rows.add(new Spec("warlock_body_warp","destiny2mod:sunshot_gun","warlock_body",120,false,false,1656118680L));
        rows.add(new Spec("warlock_body_phoenix_air_entry","destiny2mod:sunshot_gun","warlock_body",110,false,false,2979486801L));
        rows.add(new Spec("warlock_body_chaos_entry","destiny2mod:sunshot_gun","warlock_body",100,false,false,1081893461L));
        rows.add(new Spec("warlock_body_well_ground_entry","destiny2mod:sunshot_gun","warlock_body",120,false,false,2274196887L));
        rows.add(new Spec("warlock_body_daybreak_ground_entry","destiny2mod:sunshot_gun","warlock_body",120,false,false,2274196886L));
        rows.add(new Spec("warlock_body_daybreak_air_entry","destiny2mod:sunshot_gun","warlock_body",130,false,false,2274196886L));
        rows.add(new Spec("warlock_body_winter_entry","destiny2mod:sunshot_gun","warlock_body",130,false,false,3683904166L));
        rows.add(new Spec("maul_cast119_work4_material_only","destiny2mod:sunshot_gun","maul_cast_material",140,false,false,2747500760L));
        rows.add(new Spec("warlock_av_phoenix_landed_record","destiny2mod:sunshot_gun","warlock_av",120,false,false,2979486801L));
        rows.add(new Spec("warlock_av_well_start_two_records","destiny2mod:sunshot_gun","warlock_av",120,false,false,2274196887L));
        rows.add(new Spec("warlock_av_daybreak_start_record","destiny2mod:sunshot_gun","warlock_av",120,false,false,2274196886L));
        rows.add(new Spec("warlock_av_song_start_record","destiny2mod:sunshot_gun","warlock_av",120,false,false,2274196884L));
        rows.add(new Spec("shoulder_gun","destiny2mod:sunshot_gun","shoulder_camera",120,false,false,0));
        rows.add(new Spec("shoulder_sword","destiny2mod:weapon_1270948323_gun","shoulder_camera",120,false,false,0));
        rows.add(new Spec("shoulder_hos","destiny2mod:sunshot_gun","shoulder_camera",120,false,false,2747500761L));
        rows.add(new Spec("shoulder_maul","destiny2mod:sunshot_gun","shoulder_camera",120,false,false,2747500760L));
        rows.add(new Spec("shoulder_daybreak","destiny2mod:sunshot_gun","shoulder_camera",120,false,false,2274196886L));
        rows.add(new Spec("daybreak_native_motion_layers_and_landing","destiny2mod:sunshot_gun","daybreak_motion",330,false,false,2274196886L));
        for(String mode:List.of("burst","strafe","balanced"))rows.add(new Spec("warlock_"+mode+"_glide",
            "destiny2mod:sunshot_gun","warlock_glide",220,false,false,2274196886L));
        rows.addAll(com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarPersistentFeedback.cases());
        return List.copyOf(rows);
    }

    /** Test-only catalogue metadata; ordinary selected slot0/slot3 own every cast. */
    public record BodyExpected(String element,int choice,int action,int duration,String clip,String mode,
                               int slot,String payment,String handoff,boolean airborne,boolean socket){
        public BodyExpected(String element,int choice,int action,int duration,String clip,String mode){
            this(element,choice,action,duration,clip,mode,3,"SUPER","LEGACY",false,false);
        }
    }
    public static boolean nextBodyCase(Spec s){var e=bodyExpected(s);return e!=null&&!e.handoff().equals("LEGACY");}
    public static BodyExpected bodyExpected(Spec s){
        if(com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarPersistentFeedback.matches(s))
            return com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarPersistentFeedback.bodyExpected(s);
        if(com.atlanticpho.destiny2mod.gametest.feedback.NativeWarlockSuperClosureFeedback.matches(s))
            return new BodyExpected("solar",0,87,32,"native_245048_priority_action_5953385a_a921","SOURCE_ONCE",3,"SUPER","LEGACY",false,false);
        if(com.atlanticpho.destiny2mod.gametest.feedback.NativeWellAuxiliaryFeedback.matches(s))
            return new BodyExpected("solar",1,108,36,"native_245048_priority_action_62684025_aac6","SOURCE_ONCE",3,"SUPER","LEGACY",false,false);
        if(s.kind().equals("warlock_av"))return switch(s.id()){
            case "warlock_av_phoenix_landed_record" -> new BodyExpected("solar",2,96,24,"native_245048_priority_action_5c0abb85_a96e","SOURCE_ONCE",0,"CLASS","LEGACY",true,false);
            case "warlock_av_well_start_two_records" -> new BodyExpected("solar",1,108,36,"native_245048_priority_action_62684025_aac6","SOURCE_ONCE",3,"SUPER","LEGACY",false,false);
            case "warlock_av_daybreak_start_record" -> new BodyExpected("solar",0,87,32,"native_245048_priority_action_5953385a_a921","SOURCE_ONCE",3,"SUPER","LEGACY",false,false);
            case "warlock_av_song_start_record" -> new BodyExpected("solar",2,81,30,"native_245048_priority_action_e22c218e_a740","SOURCE_ONCE",3,"SUPER","LEGACY",false,false);
            default -> throw new IllegalArgumentException("Unknown ordinary Warlock AV case");
        };
        if(!s.kind().equals("warlock_body"))return null;
        var next=switch(s.id()){
            case "warlock_body_phoenix_air_entry" -> new BodyExpected("solar",2,96,24,"native_245048_priority_action_5c0abb85_a96e","SOURCE_ONCE",0,"CLASS","GUN",true,false);
            case "warlock_body_chaos_entry" -> new BodyExpected("arc",1,106,15,"native_245048_priority_action_fc7e9bef_aabc","SOURCE_ONCE",3,"SUPER","ROAMING",false,false);
            case "warlock_body_well_ground_entry" -> new BodyExpected("solar",1,108,36,"native_245048_priority_action_62684025_aac6","SOURCE_ONCE",3,"SUPER","FIELD",false,false);
            case "warlock_body_daybreak_ground_entry" -> new BodyExpected("solar",0,87,32,"native_245048_priority_action_5953385a_a921","SOURCE_ONCE",3,"SUPER","ROAMING",false,true);
            case "warlock_body_daybreak_air_entry" -> new BodyExpected("solar",0,98,32,"native_245048_priority_action_714daf2f_a973","SOURCE_ONCE",3,"SUPER","ROAMING",true,true);
            case "warlock_body_winter_entry" -> new BodyExpected("stasis",0,123,40,"native_245048_priority_action_c6a11d39_ab4c","SOURCE_ONCE",3,"SUPER","ROAMING",false,true);
            default -> null;
        };
        if(next!=null)return next;
        return switch((int)s.superHash()){
            case (int)2274196884L -> new BodyExpected("solar",2,81,30,"native_245048_priority_action_e22c218e_a740","SOURCE_ONCE");
            case (int)1656118681L -> new BodyExpected("void",0,67,26,"native_245048_nova_bomb_shared_ad81","ONCE");
            case (int)1656118682L -> new BodyExpected("void",1,67,26,"native_245048_nova_bomb_shared_ad81","ONCE");
            case (int)1081893460L -> new BodyExpected("arc",0,31,26,"native_245048_priority_action_461930fb_a8c6","SOURCE_ONCE");
            case (int)1656118680L -> new BodyExpected("void",2,100,41,"native_245048_priority_action_8baedce2_a9ae","SOURCE_ONCE");
            default -> throw new IllegalArgumentException("Unknown scoped Warlock body case");
        };
    }
    public record BodyPacket(String channel,int owner,int action,long identity,long start,int duration){}
    public record BodyState(String guardian,String element,int choice,long selectedInventory,int chargeBefore,int chargeNow,
        int superActive,boolean firstAuthorityObservedGrounded,BodyPacket accepted,BodyPacket current,
        String payment,int cooldownBefore,int cooldownNow){}
    private static BodyState bodyState(Watch w){
        var expected=bodyExpected(w.spec);if(expected==null)return null;
        var p=w.owner;var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        var channel=expected.action()==31?GuardianActionAuthority.Channel.CLASS:GuardianActionAuthority.Channel.HUNTER_THROW;
        var a=GuardianActionAuthority.tracking(p,channel);
        var packet=a==null?null:new BodyPacket(channel.name(),a.entityId(),a.action(),a.instance(),a.start(),a.duration());
        int charge=p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),cooldown=p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
        boolean paid=expected.payment().equals("CLASS")?cooldown>w.bodyCooldownBefore:charge<w.bodyChargeBefore;
        if(w.bodyAccepted==null&&packet!=null&&packet.action()==expected.action()&&packet.identity()>0&&paid){
            w.bodyAccepted=packet;w.bodyFirstAuthorityObservedGrounded=p.onGround();
        }
        var selected=expected.slot()==0?NativeClassAnimations.selected(p):NativeSuperAnimations.selected(p);
        int choice=expected.slot()==0?NativeClassAnimations.choice(p):NativeSuperAnimations.choice(p);
        return new BodyState(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).name(),l.element().getSerializedName(),
            choice,selected==null?0:selected.inventoryHash(),w.bodyChargeBefore,charge,
            p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),w.bodyFirstAuthorityObservedGrounded,w.bodyAccepted,packet,
            expected.payment(),w.bodyCooldownBefore,cooldown);
    }
    public record Snapshot(int index,String id,long tick,long prepared,String item,String instance,int selected,int cameraObserver,
        boolean grounded,boolean verticalCollisionBelow,boolean sprinting,double x,double y,double z,double distance,int ammo,
        boolean reloading,long airCast,int airAction,int airJumps,long superHash,long superCast,
        int superCharge,int busy,int target,float initialTargetHealth,float targetHealth,boolean hit,
        String failure,com.atlanticpho.destiny2mod.combat.SourceSwordCombat.ActionState swordAction,
        boolean swordGuarding,long drawCooldownMs,
        double horizontalVelocity,double movementAttributeBase,double movementAttributeValue,
        boolean gunWeightPresent,double gunWeightAmount,String gunWeightOperation,
        boolean gunExtraPresent,double gunExtraAmount,String gunExtraOperation,
        boolean gunAiming,float gunAimingProgress,boolean synchronizedGunAiming,float synchronizedGunAimingProgress,
        boolean replacesHeldGun,boolean gunStopSprint,
        NativeSolarSuperMovement.Status solarPhysics,Vec3 actualVelocity,int actorTick,
        long airStart,int airDuration,long throwCast,int throwAction,long throwStart,int throwDuration,
        NativeRoamingSupers.PlayerMovementStatus playerMovement,int solarSpeedModifiers,int solarJumpModifiers,DaybreakState daybreak,
        NativeRoamingSupers.State actualRoamingState,BodyState body,Map<String,Object> ordinaryGlide,Map<String,Object> bladeRoot){}
    public record DaybreakEvent(String kind,long tick,long parent,long instance,int action,long start,int duration,int remaining,boolean released,int entity){}
    public record DaybreakState(String guardian,String element,String mobility,boolean alive,boolean removed,int entity,String dimension,int preparation,
        long paidStart,long paidUntil,int remaining,long waitingParent,long waitingInitial,long waitingStart,int waitingDuration,
        long stageParent,long stageIdentity,int stageAction,long stageStart,int stageDuration,long fireParent,long fireIdentity,boolean fireReleased,
        boolean ownSpeed,boolean ownJump,List<DaybreakEvent> events,boolean paidValid,long serverStageReads,List<DaybreakServerStage> serverStages){}
    /** Actual server reads are taken on every fixture tick. Only identity/state
     * changes are retained, so a short visual cannot vanish between client polls. */
    public record DaybreakServerStage(long observation,long tick,long previousReadTick,String domain,int entity,long parent,long identity,int action,long start,int duration){}
    private static final class Watch {
        ServerPlayer owner;final int index;final long prepared;final Spec spec;
        BodyPacket bodyAccepted;boolean bodyFirstAuthorityObservedGrounded;final int bodyChargeBefore,bodyCooldownBefore;
        int preparation;final Set<String> witnessed=new HashSet<>();final List<DaybreakEvent> events=new ArrayList<>();
        long stageReads,stageReadTick=Long.MIN_VALUE;String stageReadDomain="";DaybreakServerStage lastStage;
        final List<DaybreakServerStage> stages=new ArrayList<>();
        Vec3 previous;double distance;LivingEntity target;float initialHealth;net.minecraft.world.entity.decoration.ArmorStand cameraObserver;
        Watch(ServerPlayer p,int index){owner=p;this.index=index;spec=CASES.get(index);prepared=p.level().getGameTime();previous=p.position();bodyChargeBefore=p.getData(ModAttachmentTypes.SUPER_CHARGE.get());bodyCooldownBefore=p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static final Set<Object> ARENAS=Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile Snapshot latest;
    public static Snapshot snapshot(){return latest;}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(Commands.literal("d2motionfeedback").requires(s->s.hasPermission(2))
            .then(Commands.literal("prepare").then(Commands.argument("index",IntegerArgumentType.integer(0,CASES.size()-1))
                .executes(c->{prepare(c.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(c,"index"));return 1;})))
            .then(Commands.literal("cleanup").executes(c->{cleanup(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("daybreak_motion_platform").executes(c->{
                var p=c.getSource().getPlayerOrException();isolated(p);var w=WATCHES.get(p.getUUID());
                var active=NativeRoamingSupers.trackingState(p);
                if(w==null||!w.spec.kind().equals("daybreak_motion")&&!com.atlanticpho.destiny2mod.gametest.feedback.NativeWarlockSuperClosureFeedback.matches(w.spec)||w.preparation!=0
                    ||active==null||active.inventoryHash()!=2274196886L)throw new IllegalStateException("Actual paid Daybreak motion fixture required");
                daybreakMotionPlatform(p,true);w.preparation++;
                p.teleportTo(p.serverLevel(),.5,97,.5,0,0);p.setDeltaMovement(Vec3.ZERO);latest=sample(w);return 1;}))
            .then(Commands.literal("warlock_glide_platform").executes(c->{
                var p=c.getSource().getPlayerOrException();isolated(p);var w=WATCHES.get(p.getUUID());
                if(w==null||!w.spec.kind().equals("warlock_glide")||w.preparation!=0
                    ||NativeRoamingSupers.trackingState(p)!=null
                    ||GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.GLIDE)!=null)
                    throw new IllegalStateException("Isolated ordinary Warlock glide fixture required before flight");
                daybreakMotionPlatform(p,true);w.preparation++;
                p.teleportTo(p.serverLevel(),.5,97,-1.5,0,0);p.setDeltaMovement(Vec3.ZERO);latest=sample(w);return 1;}))
            .then(Commands.literal("shoulder_wall").then(Commands.argument("state",StringArgumentType.word()).executes(c->{
                var p=c.getSource().getPlayerOrException();isolated(p);var w=WATCHES.get(p.getUUID());
                if(w==null||!w.spec.id().equals("shoulder_gun"))throw new IllegalStateException("Actual shoulder gun fixture required");
                String state=StringArgumentType.getString(c,"state");
                if(!state.equals("true")&&!state.equals("false"))throw new IllegalArgumentException("Wall state differs");
                shoulderWall(p,state.equals("true"));return 1;})))
            .then(Commands.literal("cancel").executes(c->{var p=c.getSource().getPlayerOrException();isolated(p);
                var w=WATCHES.get(p.getUUID());if(w==null||!(Set.of("solar_physics","solar_aim","solar_movement","maul_heavy","titan_barricade","small_skill_audio","titan_hos_audio").contains(w.spec.kind())||daybreak(w)))throw new IllegalStateException("Actual scoped ability fixture required");
                GuardianAbilities.cancel(p);latest=sample(w);return 1;}))
            .then(Commands.literal("recharge").executes(c->{var p=c.getSource().getPlayerOrException();isolated(p);
                var w=WATCHES.get(p.getUUID());if(w==null||!(Set.of("solar_aim","solar_movement").contains(w.spec.kind())||daybreak(w)||com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarPersistentFeedback.matches(w.spec)))throw new IllegalStateException("Actual Solar lifecycle fixture required");
                if(NativeRoamingSupers.trackingState(p)!=null||p.getData(ModAttachmentTypes.ARC_BUSY.get())!=0)
                    throw new IllegalStateException("Previous real cast must release before charge preparation");
                if(com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarPersistentFeedback.matches(w.spec))w.bodyAccepted=null;
                p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);GuardianAbilities.sync(p);latest=sample(w);return 1;}))
            .then(Commands.literal("daybreak_prepare").then(Commands.argument("mode",StringArgumentType.word()).executes(c->{
                var p=c.getSource().getPlayerOrException();isolated(p);prepareDaybreakGun(p,StringArgumentType.getString(c,"mode"));return 1;})))
            .then(Commands.literal("daybreak_lifecycle").then(Commands.argument("reason",StringArgumentType.word()).executes(c->{
                var p=c.getSource().getPlayerOrException();isolated(p);daybreakLifecycle(p,StringArgumentType.getString(c,"reason"));return 1;}))));
    }
    private static void isolated(ServerPlayer p){
        Path world=p.server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        if(p.server.isDedicatedServer()||!world.startsWith(Path.of("E:/destiny2mod-workspace/validation/runs").toAbsolutePath().normalize()))
            throw new IllegalStateException("Motion feedback fixture requires the isolated validation world");
    }
    private static void cleanEntities(ServerPlayer p){
        var owned=new ArrayList<Entity>();p.serverLevel().getAllEntities().forEach(e->{if(e.getTags().contains("guardian_motion_feedback")||e.getTags().contains("arc_integration_feedback"))owned.add(e);});
        cleanKnownLegacyArcFixture(p,owned);
        owned.forEach(Entity::discard);
    }
    /** One exact legacy fixture UUID from the frozen failed-run evidence.
     * New Arc targets carry their persistent ownership tag instead. */
    private static void cleanKnownLegacyArcFixture(ServerPlayer p,List<Entity> owned){
        String planPath=System.getProperty("destiny2mod.guardianFeedbackPlan","");if(planPath.isBlank())return;
        try{var plan=com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(Path.of(planPath))).getAsJsonObject();
            if(!plan.has("legacy_arc_fixture_cleanup"))return;isolated(p);
            var expected=plan.getAsJsonObject("legacy_arc_fixture_cleanup");
            var entity=p.serverLevel().getEntity(UUID.fromString(expected.get("uuid").getAsString()));if(entity==null)return;
            var position=expected.getAsJsonArray("position");
            if(!(entity instanceof net.minecraft.world.entity.animal.IronGolem golem)||!golem.isNoAi()||!golem.isNoGravity()
                    ||p.serverLevel().dimension()!=net.minecraft.world.level.Level.OVERWORLD
                    ||golem.position().distanceToSqr(new Vec3(position.get(0).getAsDouble(),position.get(1).getAsDouble(),position.get(2).getAsDouble()))>1e-12
                    ||golem.getAttributeValue(Attributes.MAX_HEALTH)!=expected.get("max_health").getAsDouble())
                throw new IllegalStateException("Frozen legacy Arc fixture UUID no longer matches its type, position and source attributes");
            var evidence=new com.google.gson.JsonObject();evidence.add("frozen_expected",expected.deepCopy());
            evidence.addProperty("actual_uuid",golem.getUUID().toString());evidence.addProperty("actual_entity_id",golem.getId());
            evidence.addProperty("actual_health",golem.getHealth());evidence.addProperty("actual_tick",p.level().getGameTime());
            evidence.addProperty("candidate_sha256",System.getProperty("destiny2mod.guardianFeedbackCandidate",""));
            evidence.addProperty("plan_sha256",System.getProperty("destiny2mod.guardianFeedbackPlanSha256",""));
            evidence.addProperty("owned_fixture_discard_only",true);evidence.addProperty("gun_damage_or_input_changed",false);
            var output=Path.of(System.getProperty("destiny2mod.guardianFeedbackOutput"));java.nio.file.Files.createDirectories(output);
            java.nio.file.Files.writeString(output.resolve("legacy-arc-fixture-removal.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(evidence),java.nio.file.StandardOpenOption.CREATE_NEW);
            owned.add(golem);
        }catch(java.io.IOException error){throw new IllegalStateException("Legacy Arc fixture evidence",error);}
    }
    private static void contactWall(ServerPlayer player,int z,int halfWidth,int top,boolean present){
        var state=(present?Blocks.SMOOTH_STONE:Blocks.AIR).defaultBlockState();
        for(int x=-halfWidth;x<=halfWidth;x++)for(int y=80;y<=top;y++)
            player.serverLevel().setBlock(new BlockPos(x,y,z),state,2);
    }
    private static void shoulderWall(ServerPlayer p,boolean present){
        for(int x=-2;x<=2;x++)for(int y=80;y<=84;y++)p.serverLevel().setBlock(new BlockPos(x,y,-1),
            (present?Blocks.SMOOTH_STONE:Blocks.AIR).defaultBlockState(),2);
    }
    private static void daybreakMotionPlatform(ServerPlayer p,boolean present){
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)p.serverLevel().setBlock(new BlockPos(x,96,z),
            (present?Blocks.SMOOTH_STONE:Blocks.AIR).defaultBlockState(),2);
    }
    private static void arena(ServerPlayer p){
        var level=p.serverLevel();if(!ARENAS.add(level))return;
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-8;x<=8;x++)for(int z=-4;z<=64;z++){
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=100;y++)if(!level.isEmptyBlock(new BlockPos(x,y,z)))level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
    }
    public static void prepare(ServerPlayer p,int index){
        isolated(p);if(!p.isAlive()||p.isRemoved())throw new IllegalStateException("Real alive player required");
        var spec=CASES.get(index);GuardianAbilities.cancel(p);cleanEntities(p);arena(p);
        shoulderWall(p,false);
        daybreakMotionPlatform(p,false);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setMainArm(spec.leftHanded()?HumanoidArm.LEFT:HumanoidArm.RIGHT);
        boolean titanBarricade=com.atlanticpho.destiny2mod.gametest.feedback.TitanBarricadeFeedback.matches(spec);
        var body=bodyExpected(spec);var fixtureElement=titanBarricade?com.atlanticpho.destiny2mod.gametest.feedback.TitanBarricadeFeedback.element(spec):com.atlanticpho.destiny2mod.gametest.feedback.TitanSmallAbilityFeedback.matches(spec)?com.atlanticpho.destiny2mod.gametest.feedback.TitanSmallAbilityFeedback.element(spec):body==null?GuardianElement.SOLAR:GuardianElement.byId(body.element()).orElseThrow();
        var profile=spec.superHash()>0?NativeRoamingSupers.profile(spec.superHash()):null;
        var guardian=com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback.matches(spec)?GuardianClass.WARLOCK:com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback.matches(spec)?GuardianClass.WARLOCK:titanBarricade||com.atlanticpho.destiny2mod.gametest.feedback.TitanSmallAbilityFeedback.matches(spec)?GuardianClass.TITAN:body!=null?GuardianClass.WARLOCK:profile==null?GuardianClass.HUNTER:profile.kind();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),guardian);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(guardian,fixtureElement));
        p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.AIR_JUMPS.get(),0);
        p.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),p.level().getGameTime()-20);
        p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);GunItem.clearReloadSession(p);
        var moves=GuardianMobility.options(guardian,fixtureElement);int chosen=-1;
        var desired=spec.kind().equals("solar_movement")?GuardianMobility.Mode.STRAFE_LIFT:
            guardian==GuardianClass.TITAN?GuardianMobility.Mode.CATAPULT_LIFT:
            guardian==GuardianClass.WARLOCK?GuardianMobility.Mode.STRAFE_GLIDE:GuardianMobility.Mode.TRIPLE_JUMP;
        if(spec.kind().equals("warlock_glide"))desired=spec.id().contains("burst")?GuardianMobility.Mode.BURST_GLIDE:
            spec.id().contains("balanced")?GuardianMobility.Mode.BALANCED_GLIDE:GuardianMobility.Mode.STRAFE_GLIDE;
        for(int i=0;i<moves.size();i++)if(moves.get(i).mode()==desired)chosen=i;
        if(chosen<0)throw new IllegalStateException("Requested real mobility unavailable");GuardianMobility.select(p,chosen);
        if(com.atlanticpho.destiny2mod.gametest.feedback.TitanSmallAbilityFeedback.matches(spec))com.atlanticpho.destiny2mod.gametest.feedback.TitanSmallAbilityFeedback.select(p,spec);
        if(titanBarricade)com.atlanticpho.destiny2mod.gametest.feedback.TitanBarricadeFeedback.select(p,spec);
        if(body!=null){
            if(body.slot()==0){
                NativeClassAnimations.select(p,body.choice());var chosenClass=NativeClassAnimations.selected(p);
                if(chosenClass==null||chosenClass.inventoryHash()!=spec.superHash()||chosenClass.action()!=body.action())
                    throw new IllegalStateException("Scoped normal Warlock class selection differs");
            }else{
                NativeSuperAnimations.select(p,body.choice());var chosenSuper=NativeSuperAnimations.selected(p);
                int selectedAction=body.action()==98?87:body.action();
                if(body.action()==31?chosenSuper!=null:chosenSuper==null||chosenSuper.inventoryHash()!=spec.superHash()||chosenSuper.action()!=selectedAction)
                    throw new IllegalStateException("Scoped normal Warlock super selection differs");
            }
        }else if(com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback.matches(spec))com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback.select(p,spec);
        else if(spec.superHash()>0){var supers=NativeSuperAnimations.options(guardian,GuardianElement.SOLAR);int selected=-1;
            for(int i=0;i<supers.size();i++)if(supers.get(i).inventoryHash()==spec.superHash())selected=i;
            if(selected<0)throw new IllegalStateException("Requested real Solar super unavailable");
            NativeSuperAnimations.select(p,selected+NativeSuperAnimations.offset(guardian,GuardianElement.SOLAR));}
        p.getInventory().clearContent();p.getInventory().selected=0;
        var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(spec.item())));
        if(!spec.item().equals("minecraft:air")&&stack.isEmpty())throw new IllegalStateException("Fixture item missing: "+spec.item());
        if(stack.getItem() instanceof GunItem gun){gun.initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
            stack.set(ModDataComponents.GUN_RESERVE.get(),200);if(spec.kind().equals("bow"))stack.set(ModDataComponents.GUN_AMMO.get(),1);}
        p.getInventory().setItem(0,stack);if(spec.offhand())p.getInventory().offhand.set(0,new ItemStack(net.minecraft.world.item.Items.SHIELD));
        if(body!=null||spec.kind().equals("solar_aim")||spec.superHash()==2274196886L)p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,new ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE));
        p.teleportTo(p.serverLevel(),.5,80,.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);p.inventoryMenu.broadcastChanges();
        if(com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback.healing(spec))p.setHealth(Math.max(1,p.getMaxHealth()*.2f));
        var watch=new Watch(p,index);WATCHES.put(p.getUUID(),watch);
        boolean maulTerminal=spec.id().equals("titan_maul_source_audio");
        // The sixth ground-wave child requires 24 source units of travel. Both contact
        // walls belong to projectile fixtures and may still exist in this shared world.
        if(maulTerminal||Boolean.getBoolean("destiny2mod.guardianFeedbackSolarSix")&&spec.kind().equals("daybreak_ground"))
            contactWall(p,24,8,100,!maulTerminal);
        if(spec.kind().equals("solar_audio")||com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback.matches(spec))
            contactWall(p,12,4,88,!maulTerminal);
        if(Set.of("old_sunshot_alias","gun_4284533075","sword_1270948323","bow_814876685","super_hos","super_maul","super_maul_air","solar_persistent_well_deployed_field").contains(spec.id())){
            var observer=EntityType.ARMOR_STAND.create(p.serverLevel());if(observer==null)throw new IllegalStateException("Actual camera observer unavailable");
            var cameraData=new net.minecraft.nbt.CompoundTag();observer.saveWithoutId(cameraData);
            cameraData.putBoolean("Invisible",true);cameraData.putBoolean("Marker",true);cameraData.putBoolean("NoGravity",true);observer.load(cameraData);
            observer.addTag("guardian_motion_feedback");
            float observerYaw=spec.id().equals("super_maul_air")?-55:45;
            observer.moveTo(p.getX(),p.getY()+p.getBbHeight()*.5-observer.getEyeHeight(),p.getZ(),observerYaw,0);observer.yRotO=observerYaw;
            if(spec.id().equals("solar_persistent_well_deployed_field")){
                float pitch=(float)Math.toDegrees(Math.atan2(10,12));
                observer.moveTo(p.getX(),p.getY()+10-observer.getEyeHeight(),p.getZ()-12,0,pitch);observer.yRotO=0;observer.xRotO=pitch;
            }
            if(!p.serverLevel().addFreshEntity(observer))throw new IllegalStateException("Actual camera observer spawn failed");watch.cameraObserver=observer;
        }
        if(spec.kind().equals("bow")||spec.kind().equals("hunter_solar")||spec.id().equals("shoulder_gun")
            ||spec.id().equals("shoulder_hos")||spec.id().equals("shoulder_daybreak")
            ||spec.kind().equals("solar_audio")||com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback.matches(spec)
                &&!com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback.healing(spec)||com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback.matches(spec)
            ||Boolean.getBoolean("destiny2mod.guardianFeedbackSolarSix")&&spec.kind().equals("daybreak_ground")
            ||Boolean.getBoolean("destiny2mod.guardianFeedbackSolarSix")&&spec.superHash()==2274196884L){
            var target=EntityType.HUSK.create(p.serverLevel());if(target==null)throw new IllegalStateException("Real bow target missing");
            target.addTag("guardian_motion_feedback");target.setNoAi(true);target.setPersistenceRequired();
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(2048);target.setHealth(2048);
            double distance=com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback.matches(spec)?8.5:spec.kind().equals("solar_audio")?(spec.superHash()==2747500760L?2.8:8.5)
                :spec.kind().equals("daybreak_ground")?8.5
                :spec.kind().equals("hunter_solar")&&spec.superHash()==375052471L?5.5:12.5;
            target.moveTo(.5,80,distance,180,0);if(!p.serverLevel().addFreshEntity(target))throw new IllegalStateException("Real bow target spawn failed");
            watch.target=target;watch.initialHealth=target.getHealth();
        }
        com.atlanticpho.destiny2mod.gametest.feedback.HunterGamblerChargeFeedback.prepare(p,spec.id());
        GuardianAbilities.sync(p);GuardianMovementEvents.sync(p,"");latest=sample(watch);
    }
    public static void cleanup(ServerPlayer p){
        com.atlanticpho.destiny2mod.gametest.feedback.HunterGamblerChargeFeedback.clear(p);
        isolated(p);GuardianAbilities.cancel(p);cleanEntities(p);var watch=WATCHES.remove(p.getUUID());latest=null;
        shoulderWall(p,false);
        daybreakMotionPlatform(p,false);
        if(watch!=null&&(watch.spec.kind().equals("solar_aim")||daybreak(watch)))p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,ItemStack.EMPTY);
        p.setMainArm(HumanoidArm.RIGHT);p.setDeltaMovement(Vec3.ZERO);p.teleportTo(p.serverLevel(),.5,80,.5,0,0);
    }
    private static boolean daybreak(Watch w){return w!=null&&w.spec.superHash()==2274196886L;}
    private static Object read(Object receiver,String name){
        if(receiver==null)return null;var type=receiver instanceof Class<?> c?c:receiver.getClass();
        try{var f=type.getDeclaredField(name);f.setAccessible(true);return f.get(receiver instanceof Class<?>?null:receiver);}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Actual Daybreak observer field missing: "+type.getName()+"#"+name,error);}
    }
    private static Object owned(Class<?> type,String name,ServerPlayer owner){
        Object rows=read(type,name);if(rows instanceof Map<?,?> map)return map.get(owner);
        if(rows instanceof WeakIdentityMap<?,?> map){@SuppressWarnings("unchecked") var actual=(WeakIdentityMap<ServerPlayer,?>)map;return actual.get(owner);}
        throw new IllegalStateException("Unexpected actual Daybreak owner map");
    }
    private static long actualLong(Object receiver,String name){var value=read(receiver,name);return value instanceof Number number?number.longValue():0;}
    private static void witnessed(Watch w,DaybreakEvent event,String key){if(w.events.size()<128&&w.witnessed.add(key))w.events.add(event);}
    private static DaybreakState daybreakState(Watch w){
        var p=w.owner;long now=p.level().getGameTime();var paid=NativeRoamingSupers.trackingState(p);
        Object cast=owned(NativeRoamingSupers.class,"CASTS",p),waiting=owned(NativeDaybreakEquipmentActions.class,"WAITING",p),stage=owned(NativeDaybreakEquipmentActions.class,"ACTIVE",p);
        Object fire=owned(NativeDaybreakActions.class,"ACTIVE",p);
        var initial=(GuardianActionPacket)read(waiting,"initial");var staged=(GuardianActionPacket)read(stage,"packet");var firing=(GuardianActionPacket)read(fire,"packet");
        var current=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(current!=null&&now>=current.start()&&now<current.start()+current.duration())
            witnessed(w,new DaybreakEvent("actual_authority_packet",now,paid==null?0:paid.castIdentity(),current.instance(),current.action(),current.start(),current.duration(),paid==null?0:paid.remainingTicks(),false,-1),"packet/"+current.instance());
        boolean released=fire!=null&&read(fire,"release")==null;
        if(firing!=null&&released)witnessed(w,new DaybreakEvent("actual_fire_release_transition",now,actualLong(fire,"parent"),firing.instance(),firing.action(),firing.start(),firing.duration(),paid==null?0:paid.remainingTicks(),true,-1),"release/"+firing.instance());
        for(var e:p.serverLevel().getAllEntities())if(e instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity projectile
            &&projectile.inventoryHash()==2274196886L&&projectile.getOwner()==p)
            witnessed(w,new DaybreakEvent("actual_owned_projectile",now,paid==null?0:paid.castIdentity(),firing==null?0:firing.instance(),firing==null?0:firing.action(),projectile.birthGameTime(),0,paid==null?0:paid.remainingTicks(),released,projectile.getId()),"projectile/"+projectile.getId());
        var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);var jump=p.getAttribute(Attributes.JUMP_STRENGTH);var key=ResourceLocation.parse("destiny2mod:daybreak_movement");
        String domain=p.level().dimension().location().toString();long previousRead=w.stageReadTick;
        if(now!=w.stageReadTick||!domain.equals(w.stageReadDomain)){w.stageReads++;w.stageReadTick=now;w.stageReadDomain=domain;}
        var stageRead=new DaybreakServerStage(w.stageReads,now,previousRead,domain,p.getId(),actualLong(stage,"parent"),staged==null?0:staged.instance(),staged==null?0:staged.action(),staged==null?0:staged.start(),staged==null?0:staged.duration());
        if(w.lastStage==null||!w.lastStage.domain().equals(domain)||w.lastStage.entity()!=stageRead.entity()
            ||w.lastStage.identity()!=stageRead.identity()||w.lastStage.action()!=stageRead.action()){
            if(w.stages.size()<64)w.stages.add(stageRead);w.lastStage=stageRead;
        }
        boolean paidValid=paid!=null&&paid.inventoryHash()==2274196886L&&NativeRoamingSupers.replacesHeldGun(p);
        var loadout=GuardianLoadouts.current(p);var moves=GuardianMobility.options(loadout.guardianClass(),loadout.element());
        var movement=moves.isEmpty()?null:moves.get(GuardianMobility.choice(p));
        return new DaybreakState(loadout.guardianClass().name(),loadout.element().name(),movement==null?"absent":movement.mode().name(),p.isAlive(),p.isRemoved(),p.getId(),p.level().dimension().location().toString(),w.preparation,
            actualLong(cast,"start"),actualLong(cast,"until"),paid==null?0:paid.remainingTicks(),actualLong(waiting,"parent"),initial==null?0:initial.instance(),initial==null?0:initial.start(),initial==null?0:initial.duration(),
            actualLong(stage,"parent"),staged==null?0:staged.instance(),staged==null?0:staged.action(),staged==null?0:staged.start(),staged==null?0:staged.duration(),actualLong(fire,"parent"),firing==null?0:firing.instance(),released,
            speed!=null&&speed.getModifier(key)!=null,jump!=null&&jump.getModifier(key)!=null,List.copyOf(w.events),paidValid,w.stageReads,List.copyOf(w.stages));
    }
    private static Watch requireDaybreak(ServerPlayer p){var w=WATCHES.get(p.getUUID());if(!daybreak(w))throw new IllegalStateException("Actual isolated Daybreak case required");return w;}
    /** Preparations precede the next paid cast; no active action, timer or gun queue is rewritten. */
    private static void prepareDaybreakGun(ServerPlayer p,String mode){
        var w=requireDaybreak(p);if(!p.isAlive()||NativeRoamingSupers.trackingState(p)!=null||p.getData(ModAttachmentTypes.ARC_BUSY.get())!=0
            ||com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynReloadState().getStateType().isReloading())
            throw new IllegalStateException("Previous real action/weapon queue must finish before next preparation");
        if(!Set.of("shoot","ads","manual","auto","draw","swap","charge","hard").contains(mode))throw new IllegalArgumentException("Unknown Daybreak gun preparation");
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.WARLOCK,GuardianElement.SOLAR));
        var supers=NativeSuperAnimations.options(GuardianClass.WARLOCK,GuardianElement.SOLAR);
        for(int i=0;i<supers.size();i++)if(supers.get(i).inventoryHash()==2274196886L)NativeSuperAnimations.select(p,i+NativeSuperAnimations.offset(GuardianClass.WARLOCK,GuardianElement.SOLAR));
        var moves=GuardianMobility.options(GuardianClass.WARLOCK,GuardianElement.SOLAR);
        for(int i=0;i<moves.size();i++)if(moves.get(i).mode()==GuardianMobility.Mode.STRAFE_GLIDE)GuardianMobility.select(p,i);
        for(int slot=0;slot<2;slot++){
            String item=mode.equals("charge")?"destiny2mod:weapon_814876685_gun":"destiny2mod:sunshot_gun";
            var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)));
            if(!(stack.getItem() instanceof GunItem gun))throw new IllegalStateException("Actual interruption gun missing");
            gun.initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.GUN_RESERVE.get(),200);
            if(mode.equals("manual"))stack.set(ModDataComponents.GUN_AMMO.get(),1);
            else if(mode.equals("auto"))stack.set(ModDataComponents.GUN_AMMO.get(),0);
            else if(mode.equals("charge"))stack.set(ModDataComponents.GUN_AMMO.get(),1);
            p.getInventory().setItem(slot,stack);
        }
        p.getInventory().selected=0;p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setInvulnerable(true);p.setHealth(p.getMaxHealth());
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,new ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE));
        p.inventoryMenu.broadcastChanges();w.preparation++;GuardianAbilities.sync(p);latest=sample(w);
    }
    private static void daybreakLifecycle(ServerPlayer p,String reason){
        var w=requireDaybreak(p);if(!w.spec.kind().equals("daybreak_hard")
            &&!(reason.equals("loadout")&&com.atlanticpho.destiny2mod.gametest.feedback.NativeWarlockSuperClosureFeedback.lateCarrier(w.spec)))throw new IllegalStateException("Hard lifecycle case only");
        switch(reason){
            case "loadout"->p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.WARLOCK,GuardianElement.ARC));
            case "dimension"->{var other=p.server.getLevel(net.minecraft.world.level.Level.NETHER);if(other==null)throw new IllegalStateException("Actual alternate dimension missing");p.teleportTo(other,.5,120,.5,0,0);}
            case "return"->p.teleportTo(p.server.overworld(),.5,80,.5,0,0);
            case "death"->{p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);}
            default->throw new IllegalArgumentException("Unknown actual hard lifecycle input");
        }
        GuardianAbilities.sync(p);latest=sample(w);
    }
    private static GuardianActionPacket air(ServerPlayer p){
        for(var channel:List.of(GuardianActionAuthority.Channel.LIFT,GuardianActionAuthority.Channel.GLIDE,
            GuardianActionAuthority.Channel.HUNTER_JUMP,GuardianActionAuthority.Channel.AIR_JUMP)){
            var packet=GuardianActionAuthority.tracking(p,channel);long now=p.level().getGameTime();
            if(packet!=null&&now>=packet.start()&&now<packet.start()+packet.duration())return packet;
        }return null;
    }
    private static Snapshot sample(Watch w){
        var p=w.owner;var here=p.position();double step=here.distanceTo(w.previous);if(step<2)w.distance+=step;w.previous=here;
        var stack=p.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
        var jump=air(p);var roaming=NativeRoamingSupers.trackingState(p);
        var cast=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        var operator=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p);var gunData=operator.getDataHolder();
        var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);
        var weight=speed==null?null:speed.getModifier(ResourceLocation.parse("destiny2mod:gun_speed_modifier"));
        var extra=speed==null?null:speed.getModifier(ResourceLocation.parse("destiny2mod:extra_gun_speed_modifier"));
        var jumpStrength=p.getAttribute(Attributes.JUMP_STRENGTH);int solarSpeed=0,solarJump=0;
        for(String id:List.of("destiny2mod:hammer_of_sol_movement","destiny2mod:burning_maul_movement","destiny2mod:daybreak_movement")){
            var key=ResourceLocation.parse(id);if(speed!=null&&speed.getModifier(key)!=null)solarSpeed++;
            if(jumpStrength!=null&&jumpStrength.getModifier(key)!=null)solarJump++;
        }
        float health=w.target==null?0:w.target.getHealth();
        return new Snapshot(w.index,w.spec.id(),p.level().getGameTime(),w.prepared,
            BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),ShotContext.weaponId(stack),p.getInventory().selected,
            w.cameraObserver==null?-1:w.cameraObserver.getId(),p.onGround(),p.verticalCollisionBelow,p.isSprinting(),
            p.getX(),p.getY(),p.getZ(),w.distance,gun==null?0:gun.getCurrentAmmoCount(stack),
            com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynReloadState().getStateType().isReloading(),
            jump==null?0:jump.instance(),jump==null?0:jump.action(),p.getData(ModAttachmentTypes.AIR_JUMPS.get()),
            roaming==null?0:roaming.inventoryHash(),roaming==null?0:roaming.castIdentity(),
            p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),
            w.target==null?-1:w.target.getId(),w.initialHealth,health,w.target!=null&&health<w.initialHealth,null,
            com.atlanticpho.destiny2mod.combat.SourceSwordCombat.actionState(p),
            com.atlanticpho.destiny2mod.combat.SourceSwordCombat.guarding(p),
            operator.getSynDrawCoolDown(),p.getDeltaMovement().horizontalDistance(),speed==null?0:speed.getBaseValue(),speed==null?0:speed.getValue(),
            weight!=null,weight==null?0:weight.amount(),weight==null?"absent":weight.operation().name(),
            extra!=null,extra==null?0:extra.amount(),extra==null?"absent":extra.operation().name(),
            gunData.isAiming,gunData.aimingProgress,operator.getSynIsAiming(),operator.getSynAimingProgress(),
            NativeRoamingSupers.replacesHeldGun(p),!operator.getProcessedSprintStatus(true),
            NativeSolarSuperMovement.status(p),p.getDeltaMovement(),p.tickCount,jump==null?-1:jump.start(),jump==null?0:jump.duration(),
            cast==null?0:cast.instance(),cast==null?0:cast.action(),cast==null?-1:cast.start(),cast==null?0:cast.duration(),
            NativeRoamingSupers.playerMovementStatus(p),solarSpeed,solarJump,daybreak(w)?daybreakState(w):null,roaming,bodyState(w),
            GuardianMobility.flightSnapshot(p),com.atlanticpho.destiny2mod.ability.NativeBladeRootMotionServer.snapshot(p));
    }
    public static void tick(){
        for(var w:List.copyOf(WATCHES.values())){
            com.atlanticpho.destiny2mod.gametest.feedback.HunterGamblerChargeFeedback.serverTick(w.owner);
            com.atlanticpho.destiny2mod.gametest.feedback.TitanSmallAbilityFeedback.serverTick(w.owner,w.spec,w.prepared);
            com.atlanticpho.destiny2mod.gametest.feedback.TitanBarricadeFeedback.serverTick(w.owner,w.spec,w.prepared);
            com.atlanticpho.destiny2mod.gametest.feedback.TitanHoSFragmentAudioFeedback.serverTick(w.owner,w.spec);
            com.atlanticpho.destiny2mod.gametest.feedback.TitanMaulMode2Feedback.serverTick(w.owner,w.spec);
            com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback.serverTick(w.owner,w.spec);
            com.atlanticpho.destiny2mod.gametest.feedback.NativeWarlockSuperClosureFeedback.serverTick(w.owner,w.spec);
            com.atlanticpho.destiny2mod.gametest.feedback.NativeIcarusDashFeedback.serverTick(w.owner,w.spec);
            com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback.serverTick(w.owner,w.spec);
            // Death must be observed before the real respawn entity replaces it.
            if(w.owner.isRemoved()){var replacement=w.owner.server.getPlayerList().getPlayer(w.owner.getUUID());
                if(replacement!=null&&replacement!=w.owner){w.owner=replacement;w.previous=replacement.position();}}
            if(!daybreak(w)&&(!w.owner.isAlive()||w.owner.isRemoved()))continue;
            if(w.cameraObserver!=null&&!w.cameraObserver.isRemoved()&&!w.spec.id().equals("solar_persistent_well_deployed_field"))w.cameraObserver.setPos(w.owner.getX(),
                w.owner.getY()+w.owner.getBbHeight()*.5-w.cameraObserver.getEyeHeight(),w.owner.getZ());
            latest=sample(w);
        }
    }
    private GuardianMotionFeedbackFixture(){}
}
