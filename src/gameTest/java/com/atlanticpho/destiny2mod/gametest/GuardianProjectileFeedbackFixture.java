package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.GuardianAbilities;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

/** Test addon only. Registered/ticked by the one existing feedback controller.
 * Supply real weapons and reserve once; never manufacture tracer packets,
 * cadence, accepted shots, heat, or a renderer cleanup result. */
public final class GuardianProjectileFeedbackFixture {
    public enum Schedule { CONTROL, STEADY, SWITCH, EARLY_STOP, SHORT_STEADY }
    public record Spec(String id,long primary,long secondary,int ticks,Schedule schedule,Set<Integer> modes){
        public int fireStart(){return schedule==Schedule.EARLY_STOP?0:40;}
        public int firstFireEnd(){return switch(schedule){case CONTROL->280;case STEADY->200;case SWITCH->140;case EARLY_STOP->70;case SHORT_STEADY->140;};}
        public int fireEnd(){return schedule==Schedule.SWITCH?280:firstFireEnd()+visualFireTicks();}
        /** Mode13 captures only after the unchanged steady timing window.
         * Fire is continuous across this boundary; no synthetic extra shot. */
        public int visualFireTicks(){return modes.contains(13)?20:0;}
        public int secondFireStart(){return schedule==Schedule.SWITCH?160:-1;}
        public int steadyStart(){return schedule==Schedule.EARLY_STOP?30:fireStart()+40;}
        public boolean switches(){return schedule==Schedule.SWITCH;}
        public boolean emptiesOnStop(){return schedule==Schedule.EARLY_STOP;}
        /** Extra coverage is not the first-person steady performance workload. */
        public int sideTicks(){return modes.contains(14)?100:!modes.contains(12)?0:sideFireTicks()+(primary==1685137410L?90:40);}
        // Preserve the accepted firing workload. The old20tick tail ended
        // before the measured source expiry (~1.18s after release), so it
        // could not establish ten naturally empty draw frames.
        public int sideFireTicks(){return modes.contains(14)?40:!modes.contains(12)?0:primary==1685137410L?10:primary==2819552809L?40:20;}
        public int totalTicks(){return ticks+sideTicks();}
    }
    public static final List<Spec> CASES=List.of(
        new Spec("projectile_old_control",1345867570L,0,360,Schedule.CONTROL,Set.of(6,4)),
        new Spec("projectile_mode6_11",3984776322L,0,280,Schedule.STEADY,Set.of(6,11)),
        new Spec("projectile_mode10_11",4284533075L,0,300,Schedule.STEADY,Set.of(13,10,11)),
        new Spec("projectile_switch_tail",3984776322L,4284533075L,360,Schedule.SWITCH,Set.of(6,10,11)),
        new Spec("projectile_stop_cleanup",4284533075L,0,240,Schedule.EARLY_STOP,Set.of(10,11)),
        // This real projectile entity may live80ticks, unlike the three
        // preferred-entity tracer guns. Leave100ticks after the final input.
        new Spec("projectile_mode12_heirloom",1685137410L,0,240,Schedule.SHORT_STEADY,Set.of(12,6)),
        new Spec("projectile_mode12_compact_defender",2819552809L,0,200,Schedule.SHORT_STEADY,Set.of(12,6)),
        new Spec("projectile_mode12_modified_b7",3146657388L,0,200,Schedule.SHORT_STEADY,Set.of(12,6)),
        new Spec("projectile_mode12_uncivil_discourse",3146657389L,0,200,Schedule.SHORT_STEADY,Set.of(12,6)),
        new Spec("projectile_colour_head_luzaku",4284533075L,0,300,Schedule.STEADY,Set.of(14,13,10,11)));
    public record Shot(long tick,String gun,int slot){}
    public record Snapshot(int index,String id,long tick,long prepared,String item,String instance,
                           int selected,int cameraObserver,int ammo,int reserve,float heat,int heatMode,
                           List<Shot> accepted,List<String> rejections){}
    private static final class Watch {
        final ServerPlayer player;final int index;final long prepared;
        final ArrayList<Shot> accepted=new ArrayList<>();
        final LinkedHashMap<String,Integer> rejections=new LinkedHashMap<>();
        ArmorStand observer;
        Watch(ServerPlayer p,int i){player=p;index=i;prepared=p.level().getGameTime();}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static final Set<Object> ARENAS=Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile Snapshot latest;
    public static Snapshot snapshot(){return latest;}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(Commands.literal("d2projectilefeedback").requires(s->s.hasPermission(2))
            .then(Commands.literal("prepare").then(Commands.argument("index",IntegerArgumentType.integer(0,CASES.size()-1))
                .executes(c->{prepare(c.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(c,"index"));return 1;})))
            .then(Commands.literal("cleanup").executes(c->{cleanup(c.getSource().getPlayerOrException());return 1;})));
    }
    private static void isolated(ServerPlayer p){
        Path world=p.server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        if(p.server.isDedicatedServer()||!world.startsWith(Path.of("E:/destiny2mod-workspace/validation/runs").toAbsolutePath().normalize()))
            throw new IllegalStateException("Projectile fixture requires the isolated validation world");
    }
    private static ItemStack weapon(long hash){
        var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_"+hash+"_gun")));
        if(!(stack.getItem() instanceof GunItem gun))throw new IllegalStateException("Real performance weapon absent: "+hash);
        gun.initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.GUN_RESERVE.get(),9999);return stack;
    }
    private static void prepare(ServerPlayer p,int index){
        isolated(p);if(!p.isAlive()||p.isRemoved())throw new IllegalStateException("Real alive perf player required");
        removeObserver(WATCHES.remove(p.getUUID()));removeOwnedObservers(p);
        GuardianAbilities.cancel(p);GunItem.clearReloadSession(p);var level=p.serverLevel();
        // One fixed clear corridor, initialized once for the combined cases. No
        // moving target, duplicate actor, world reload, or shader reconfigure.
        if(ARENAS.add(level))for(int x=-8;x<=8;x++)for(int z=-4;z<=72;z++){
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<=96;y++)if(!level.isEmptyBlock(new BlockPos(x,y,z)))level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);
        p.getInventory().clearContent();p.getInventory().selected=0;
        var spec=CASES.get(index);p.getInventory().setItem(0,weapon(spec.primary()));
        if(spec.secondary()>0)p.getInventory().setItem(1,weapon(spec.secondary()));
        p.teleportTo(level,.5,80,.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);p.inventoryMenu.broadcastChanges();
        var watch=new Watch(p,index);
        if(spec.sideTicks()>0){
            var observer=EntityType.ARMOR_STAND.create(level);
            if(observer==null)throw new IllegalStateException("Real projectile camera observer unavailable");
            var data=new net.minecraft.nbt.CompoundTag();observer.saveWithoutId(data);
            data.putBoolean("Invisible",true);data.putBoolean("Marker",true);data.putBoolean("NoGravity",true);observer.load(data);
            observer.setInvulnerable(true);observer.setSilent(true);observer.addTag("guardian_projectile_feedback");
            // This is a real server-tracked camera, beside the firing corridor.
            // The actual firing player and its direction remain untouched.
            observer.moveTo(5.5,p.getEyeY(),12.5,90,0);observer.yRotO=90;
            if(!level.addFreshEntity(observer))throw new IllegalStateException("Real projectile camera observer spawn failed");
            watch.observer=observer;
        }
        WATCHES.put(p.getUUID(),watch);latest=sample(watch);GuardianAbilities.sync(p);
    }
    /** Called only by the test mixin after the real authoritative shoot return.
     * SUCCESS is after source weapon shooting; canceled/admission failures are
     * retained separately and cannot count as an actual shot. */
    public static void observedShot(LivingEntity shooter,ShootResult result){
        if(!(shooter instanceof ServerPlayer player))return;
        var w=WATCHES.get(player.getUUID());if(w==null)return;
        if(result==ShootResult.SUCCESS){
            var stack=player.getMainHandItem();if(!(stack.getItem() instanceof GunItem gun))return;
            if(w.accepted.size()>=2048)throw new IllegalStateException("Bounded perf shot ledger exhausted");
            w.accepted.add(new Shot(player.level().getGameTime(),gun.getGunId(stack).toString(),player.getInventory().selected));
        }else w.rejections.merge(result.name(),1,Integer::sum);
    }
    private static Snapshot sample(Watch w){
        var p=w.player;var stack=p.getMainHandItem();var gun=stack.getItem() instanceof GunItem g?g:null;
        var heat=com.atlanticpho.destiny2mod.combat.HeatWeapons.state(stack);
        var rejected=w.rejections.entrySet().stream().map(e->e.getKey()+":"+e.getValue()).toList();
        return new Snapshot(w.index,CASES.get(w.index).id(),p.level().getGameTime(),w.prepared,
            BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),stack.isEmpty()?"":ShotContext.weaponId(stack),
            p.getInventory().selected,w.observer==null?-1:w.observer.getId(),gun==null?0:gun.getCurrentAmmoCount(stack),stack.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0),
            heat.heat(),heat.mode(),List.copyOf(w.accepted),rejected);
    }
    public static void tick(){for(var w:List.copyOf(WATCHES.values()))if(w.player.isAlive()&&!w.player.isRemoved())latest=sample(w);else{removeObserver(w);WATCHES.remove(w.player.getUUID());latest=null;}}
    private static void removeObserver(Watch w){if(w!=null&&w.observer!=null&&!w.observer.isRemoved())w.observer.discard();}
    private static void removeOwnedObservers(ServerPlayer p){
        var owned=new ArrayList<ArmorStand>();p.serverLevel().getAllEntities().forEach(e->{if(e instanceof ArmorStand stand&&e.getTags().contains("guardian_projectile_feedback"))owned.add(stand);});
        owned.forEach(ArmorStand::discard);
    }
    public static void cleanup(ServerPlayer p){isolated(p);GuardianAbilities.cancel(p);removeObserver(WATCHES.remove(p.getUUID()));removeOwnedObservers(p);latest=null;}
    private GuardianProjectileFeedbackFixture(){}
}
