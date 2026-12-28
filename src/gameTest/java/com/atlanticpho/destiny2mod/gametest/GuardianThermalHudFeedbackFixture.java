package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.GuardianAbilities;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.combat.HeatWeapons;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

/** Test addon only. The existing feedback controller registers and ticks this
 * fixture. Initial equipment is prepared here; real C2S inputs own heat/reload. */
public final class GuardianThermalHudFeedbackFixture {
    public record Spec(String id,long hash,boolean thermal,int ticks){
        public boolean accuracyOnly(){return id.startsWith("hip_accuracy_");}
        public boolean airborneAccuracy(){return id.startsWith("hip_accuracy_air_");}
        public boolean completeThermal(){return id.startsWith("thermal_vikala_complete_");}
        public boolean forcedOverheat(){return id.endsWith("_overheat")&&completeThermal();}
    }
    public static final List<Spec> CASES=List.of(
        new Spec("thermal_zealous_ideal",1863583117L,true,360),
        new Spec("thermal_compact_defender",2819552809L,true,360),
        new Spec("thermal_fast_talker",1419158093L,true,360),
        new Spec("thermal_modified_b7",3146657388L,true,360),
        new Spec("thermal_vikala_smg4",3210792817L,true,360),
        new Spec("recluse_owned_reload_and_hud",3354242550L,false,360),
        new Spec("hip_accuracy_old_sweet_business",1345867570L,false,220),
        new Spec("hip_accuracy_thermal_sidearm",2819552809L,false,220),
        new Spec("hip_accuracy_constant_trace",1363238943L,false,220),
        new Spec("thermal_vikala_complete_manual",3210792817L,true,360),
        // The forced path fires a whole battery before the source vent; its
        // render barrier and cold input window share this bounded case budget.
        new Spec("thermal_vikala_complete_overheat",3210792817L,true,420),
        new Spec("hip_accuracy_air_sweet_business",1345867570L,false,220),
        new Spec("hip_accuracy_air_thermal_sidearm",2819552809L,false,220));
    public record Shot(long tick,String gun){}
    /** Actual GunItem magazine session; generic network reload state stays separate. */
    public record Reload(long until,String weapon,long automaticAt,String automaticWeapon,boolean plan,
        long start,long feed,long ready,long end,boolean fed,int loaded){}
    public record Snapshot(int index,String id,long tick,String item,String instance,int selected,
        int ammo,int magazine,boolean reloading,float heat,int heatMode,int heatPhaseTicks,
        Reload reload,long roamingCast,boolean roamingConsumesWeapons,int superActive,int arcBusy,int abilityCast,
        List<Shot> accepted,Map<String,Integer> rejections,boolean onGround){}
    private static final class Watch {
        final ServerPlayer owner;final int index;final List<Shot> shots=new ArrayList<>();
        final Map<String,Integer> rejections=new LinkedHashMap<>();
        Watch(ServerPlayer p,int i){owner=p;index=i;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static final Set<Object> ARENAS=Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile Snapshot latest;
    public static Snapshot snapshot(){return latest;}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(Commands.literal("d2thermalhudfeedback").requires(s->s.hasPermission(2))
            .then(Commands.literal("prepare").then(Commands.argument("index",IntegerArgumentType.integer(0,CASES.size()-1))
                .executes(c->{prepare(c.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(c,"index"));return 1;})))
            .then(Commands.literal("cleanup").executes(c->{cleanup(c.getSource().getPlayerOrException());return 1;})));
    }
    private static void isolated(ServerPlayer p){
        var root=p.server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        if(p.server.isDedicatedServer()||!root.startsWith(Path.of("E:/destiny2mod-workspace/validation/runs").toAbsolutePath().normalize()))
            throw new IllegalStateException("Thermal/HUD fixture requires the isolated combined-validation world");
    }
    private static ItemStack weapon(long hash){
        var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_"+hash+"_gun")));
        if(!(stack.getItem() instanceof GunItem gun))throw new IllegalStateException("Real thermal/HUD weapon missing: "+hash);
        gun.initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.GUN_RESERVE.get(),9999);return stack;
    }
    private static void prepare(ServerPlayer p,int index){
        isolated(p);if(!p.isAlive()||p.isRemoved())throw new IllegalStateException("Alive fixture player required");
        GuardianAbilities.cancel(p);GunItem.clearReloadSession(p);var level=p.serverLevel();
        if(ARENAS.add(level))for(int x=-8;x<=8;x++)for(int z=-4;z<=72;z++){
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=96;y++)if(!level.isEmptyBlock(new BlockPos(x,y,z)))level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.setMainArm(HumanoidArm.RIGHT);
        p.getAbilities().flying=false;p.onUpdateAbilities();p.setSprinting(false);
        // GuardianAbilities.cancel above owns real skill/camera termination.
        // Do not force SUPER_ACTIVE/ARC_BUSY/ABILITY_CAST clear to pass a gate.
        p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);
        p.getInventory().clearContent();p.getInventory().selected=0;var spec=CASES.get(index);var stack=weapon(spec.hash());
        // Tactical reload starts with one real cartridge. After it fills, the
        // normal shooter must expend the actual magazine before empty reload.
        if(!spec.thermal()&&!spec.accuracyOnly())stack.set(ModDataComponents.GUN_AMMO.get(),1);
        p.getInventory().setItem(0,stack);
        p.getInventory().setItem(1,weapon(1685137410L));p.getInventory().setItem(2,weapon(2907129557L));
        p.teleportTo(level,.5,80,.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);p.inventoryMenu.broadcastChanges();
        var w=new Watch(p,index);WATCHES.put(p.getUUID(),w);latest=sample(w);GuardianAbilities.sync(p);
    }
    /** Called only after the authoritative production shoot method returns. */
    public static void observedShot(LivingEntity actor,ShootResult result){
        if(!(actor instanceof ServerPlayer p))return;var w=WATCHES.get(p.getUUID());if(w==null)return;
        if(result==ShootResult.SUCCESS){
            if(w.shots.size()>=512)throw new IllegalStateException("Bounded thermal shot ledger exhausted");
            if(p.getMainHandItem().getItem() instanceof GunItem gun)
                w.shots.add(new Shot(p.level().getGameTime(),gun.getGunId(p.getMainHandItem()).toString()));
        }else w.rejections.merge(result.name(),1,Integer::sum);
    }
    private static Snapshot sample(Watch w){
        var p=w.owner;var stack=p.getMainHandItem();var gun=stack.getItem() instanceof GunItem g?g:null;
        var state=HeatWeapons.state(stack);boolean reload=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynReloadState().getStateType().isReloading();
        var data=p.getPersistentData();var plan=data.getCompound("d2_magazine_reload");
        var actual=new Reload(p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()),data.getString("d2_reload_weapon"),
            data.getLong("d2_native_auto_reload_at"),data.getString("d2_native_auto_reload_weapon"),plan.contains("start"),
            plan.getLong("start"),plan.getLong("feed"),plan.getLong("ready"),plan.getLong("end"),plan.getBoolean("fed"),plan.getInt("loaded"));
        var roaming=com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.trackingState(p);
        return new Snapshot(w.index,CASES.get(w.index).id(),p.level().getGameTime(),BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
            stack.isEmpty()?"":ShotContext.weaponId(stack),p.getInventory().selected,gun==null?0:gun.getCurrentAmmoCount(stack),
            gun==null?0:GunDataAccess.magazineSize(stack),reload,state.heat(),state.mode(),state.phaseTicks(),actual,
            roaming==null?0:roaming.castIdentity(),com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.consumesWeapons(p),
            p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),
            p.getData(ModAttachmentTypes.ABILITY_CAST.get()),List.copyOf(w.shots),Map.copyOf(w.rejections),p.onGround());
    }
    public static void tick(){for(var w:List.copyOf(WATCHES.values()))if(w.owner.isAlive()&&!w.owner.isRemoved())latest=sample(w);}
    public static void cleanup(ServerPlayer p){isolated(p);GuardianAbilities.cancel(p);WATCHES.remove(p.getUUID());latest=null;}
    private GuardianThermalHudFeedbackFixture(){}
}
