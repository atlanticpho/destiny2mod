package com.atlanticpho.destiny2mod.perk;

import static com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.HeatWeapons;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.difficulty.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** One shared consumer per source trait, with per-item selection-safe state.
 * Numeric provenance: build/perk-completion-20261008/pending-research.json.
 * A published '?' is not silently upgraded to a decoded original constant.
 * Engine/status producers are supplied by the common combat runtime below. */
public final class SourceExpandedPerks {
    private static final float[] STACK_DAMAGE={0,.067f,.133f,.20f,.266f,.333f};
    private static final float[] HONING_KINETIC={0,.1f,.2f,.3f,.35f,.4f};
    private static final float[] HONING_PLAYER={0,.0125f,.05f,.2f,.3f,.35f};
    private static final float[] HONING_ENEMY={0,.025f,.1f,.2f,.3f,.35f};
    private static final float[] BLAST_DAMAGE={0,123.89f,173.6f,207.57f};
    private SourceExpandedPerks() {}
    // Author-maintained Destiny Data Compendium, Arc/Solar/Void tabs. Receipt
    // and unchanged CSVs: build/perk-completion-20261008/status-source/.
    public static final int JOLT_PVE_TICKS=200,JOLT_PVP_TICKS=100,JOLT_COOLDOWN_TICKS=16;
    public static final float JOLT_PVE_DAMAGE=119,JOLT_PVP_DAMAGE=51,JOLT_PVE_THRESHOLD=115,JOLT_PVP_THRESHOLD=45;
    public static final double JOLT_RADIUS=12;
    // Difficulty-specific PvE decay remains unexposed. The published 2.3-second
    // path is used explicitly as the MC adapter, not claimed universal in D2.
    public static final int SCORCH_IGNITION_STACKS=100,SCORCH_FIRST_TICKS=10,SCORCH_PVE_DECAY_DELAY=46,SCORCH_PVP_DECAY_DELAY=46,IGNITION_REAPPLY_TICKS=32;
    public static final double SCORCH_INTERVAL_SECONDS=.56,SCORCH_SECOND_DELAY_SECONDS=.93;
    public static final float IGNITION_PVE_DAMAGE=676,IGNITION_PVP_DAMAGE=120,CURE_PVE_HP=60,CURE_PVP_HP=30,VOID_OVERSHIELD_HP=45;
    public static final double IGNITION_RADIUS=8;
    public static final int CURE_COOLDOWN_TICKS=20,VOID_OVERSHIELD_TICKS=200,AMPLIFIED_TICKS=300,SPEED_BOOSTER_SPRINT_TICKS=50,SPEED_BOOSTER_LINGER_TICKS=40;
    public static final float VOID_OVERSHIELD_PVE_RESISTANCE=.7f,AMPLIFIED_PVE_RESISTANCE=.15f;
    public static final int BOLT_CHARGE_MAX=10,BOLT_CHARGE_HIT_WINDOW_TICKS=100,BOLT_CHARGE_DISCHARGE_DELAY_TICKS=10;
    public static final float BOLT_PVE_SPLASH_DAMAGE=405,BOLT_PVE_GROUND_DAMAGE=270,BOLT_PVP_SPLASH_DAMAGE=36,BOLT_PVP_GROUND_DAMAGE=30;
    /** The original discharge radius has not been published; a runtime must not
     * silently present an arbitrary MC radius as a recovered original value. */
    public static float scorchPveTick(int stacks,boolean boss){return (2.7f+.175f*Math.max(0,stacks))*(boss?1:1.2f)*(stacks>=60?1.025f:1);}
    public interface Runtime {
        default float shieldFraction(LivingEntity target){return 0;}
        default boolean overshielded(LivingEntity target){return false;}
        default int debuffCount(LivingEntity target){return 0;}
        default boolean voidDebuffed(LivingEntity target){return false;}
        default boolean scorched(LivingEntity target){return false;}
        default boolean amplified(ServerPlayer player){return player.getData(ModAttachmentTypes.AMPLIFIED.get())>0;}
        default boolean speedBooster(ServerPlayer player){return false;}
        default void jolt(ServerPlayer player,ShotContext shot,LivingEntity target){}
        default void scorch(ServerPlayer player,ShotContext shot,LivingEntity target,int stacks){}
        default void overshield(ServerPlayer player,float sourceHp,int ticks){}
        default void regenerate(ServerPlayer player){}
        default void cure(ServerPlayer player,int stacks){}
        default void cure(ServerPlayer healer,ServerPlayer player,int stacks){cure(player,stacks);}
        default void boltCharge(ServerPlayer player,int stacks){}
        default int boltCharges(ServerPlayer player){return 0;}
        default boolean triggerHeld(ServerPlayer player){return false;}
    }
    static volatile Runtime runtime=new Runtime(){};
    public static void installRuntime(Runtime value){runtime=Objects.requireNonNull(value);}
    // The pool owns plug identity. Normal/enhanced share triggers and consumers.
    // Timings, magnitudes and cooldown refunds below are MC tuning, not native constants.
    private record Pair(long base, long enhanced) {
        int rank(ItemStack gun) {
            var data=gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
            if(data==null)return 0;
            // These are trait-column plugs in both catalogs. Read the two
            // selected definitions without allocating a new roll list per query.
            return Math.max(rank(data.selectedTrait1()),rank(data.selectedTrait2()));
        }
        private int rank(net.minecraft.resources.ResourceLocation key){
            if(key==null||!"destiny2mod".equals(key.getNamespace()))return 0;
            var def=WeaponPerkRegistry.getPerk(key.getPath());
            if(def==null||def.inventory_hash()==null)return 0;
            long hash=def.inventory_hash();
            return hash==enhanced?2:hash==base?1:0;
        }
    }
    private static final Pair COLLECTIVE_ACTION=new Pair(3324494224L,2562668800L);
    private static final Pair COLLECTIVE_BOMB=new Pair(4019266109L,2613226185L);
    private static final Pair LOOSE_CHANGE=new Pair(1119449540L,561986700L);
    private static final Pair CLOSING_TIME=new Pair(1194056669L,3955464425L);

    private static final Pair ELEMENTAL_CAPACITOR=new Pair(3511092054L,711234314L);
    private static final Pair KICKSTART=new Pair(1754714824L,834262328L);
    private static final Pair DESTABILIZING=new Pair(2048641572L,1926441324L);

    // Cache only the active branch on the weapon instance. Unequipping or
    // changing a plug clears the corresponding conditional state.
    private static void capacitor(ServerPlayer p,ItemStack gun,CompoundTag s) {
        int rank=ELEMENTAL_CAPACITOR.rank(gun);
        if(rank==0){s.remove("batch_x_capacitor");s.remove("batch_x_capacitor_rank");return;}
        var branch=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element();
        s.putString("batch_x_capacitor",branch.getSerializedName());
        s.putInt("batch_x_capacitor_rank",rank);
    }
    private static void kickstart(ServerPlayer p,ItemStack gun,CompoundTag s,long now,boolean held,boolean slide) {
        int rank=KICKSTART.rank(gun);
        if(rank==0)return;
        if(!held){
            s.remove("batch_x_run");s.remove("batch_x_kick_until");return;
        }
        if(slide){
            if(s.getInt("batch_x_run")>=30)until(s,"kick",now,rank==2?24:20);
            s.remove("batch_x_run");
        }else if(p.isSprinting())s.putInt("batch_x_run",Math.min(30,s.getInt("batch_x_run")+1));
        else if(now-p.getData(ModAttachmentTypes.SLIDE_STATE.get()).lastSprint>2)s.remove("batch_x_run");
    }
    private static void destabilize(ServerPlayer p,ShotContext shot,LivingEntity dead,long now) {
        var gun=shot.weaponSnapshot();
        int rank=DESTABILIZING.rank(gun);
        if(rank==0)return;
        var point=dead.getBoundingBox().getCenter();
        boolean connected=false;
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,dead.getBoundingBox().inflate(6),
                e->e!=dead&&com.atlanticpho.destiny2mod.ability.MeleeCombat.enemy(p,e))){
            var at=target.getBoundingBox().getCenter();
            if(point.distanceToSqr(at)>36||!com.atlanticpho.destiny2mod.ability.MeleeCombat.visible(p,point,at))continue;
            com.atlanticpho.destiny2mod.combat.SkillElementCombat.volatileMark(p,target,120,
                com.atlanticpho.destiny2mod.armor.ArmorStat.WEAPONS);
            connected=true;
        }
        if(connected)p.getPersistentData().putLong("d2_x_volatile_rounds",now+(rank==2?80:60));
    }
    private static final Pair FINE_TUNING=new Pair(307683764L,1341464476L);
    private static final Pair COOLING=new Pair(3932949589L,2039482529L);
    private static final Pair THERMAL=new Pair(1909124648L,3590359704L);
    private static final Pair TAP=new Pair(1890422124L,1523649716L);
    private static final Pair PRECISION_INSTRUMENT=new Pair(555281244L,332733060L);
    private static final Pair DESPERATE=new Pair(2109543898L,2799030358L);
    private static final Pair WITHERING=new Pair(1464081238L,2813913866L);
    private static int lowHeat(ItemStack gun) {
        int rank=FINE_TUNING.rank(gun);
        return rank>0&&HeatWeapons.isHeat(gun)&&HeatWeapons.state(gun).heat()<.35f?rank:0;
    }
    private static boolean highHeat(ItemStack gun) {
        return THERMAL.rank(gun)>0&&HeatWeapons.isHeat(gun)&&HeatWeapons.state(gun).heat()>=.7f;
    }
    private static void desperate(ItemStack gun,CompoundTag s,long now,boolean ability) {
        int rank=DESPERATE.rank(gun);
        if(rank==0)return;
        int stacks=active(s,"desperate",now)?s.getInt("batch_x_desperate"):0;
        s.putInt("batch_x_desperate",ability?Math.clamp(stacks+1,2,3):Math.max(stacks,1));
        until(s,"desperate",now,rank==2?160:140);
    }
    public static void elementalPickup(ServerPlayer p){elementalPickup(p,WeaponElement.SOLAR);}
    public static void elementalPickup(ServerPlayer p,WeaponElement element){
        com.atlanticpho.destiny2mod.ability.ArmorModEvents.elemental(p,element);
        pickup(p,element);
    }
    // Called only when the super and armor pickup consumers are already full.
    public static boolean canUseOrb(ServerPlayer p){
        for(var gun:AmmoEconomy.carriedWeapons(p)){
            int limit=RollEffects.explosiveLight(gun);
            if(limit>0&&RollEffects.state(gun).getInt("batch_explosive_light")<limit)return true;
            if(COOLING.rank(gun)>0&&HeatWeapons.isHeat(gun)&&HeatWeapons.state(gun).heat()>0)return true;
        }
        return false;
    }
    public static void orbPickup(ServerPlayer p){pickup(p,null);}
    private static void pickup(ServerPlayer p,WeaponElement element) {
        boolean elemental=element!=null;
        boolean cooled=false;
        long now=p.level().getGameTime();
        for(var gun:AmmoEconomy.carriedWeapons(p)){
            int limit=elemental?0:RollEffects.explosiveLight(gun);
            if(limit>0){
                var state=SourcePerkEffects.selected(gun);
                state.putInt("batch_explosive_light",Math.min(limit,state.getInt("batch_explosive_light")+1));
                save(gun,state);cooled=true;
            }
            int rank=COOLING.rank(gun);
            if(rank>0)cooled|=HeatWeapons.coolPickup(gun,rank==2?.3f:.25f);
            if(!elemental||COLLECTIVE_ACTION.rank(gun)==0&&COLLECTIVE_BOMB.rank(gun)==0)continue;
            var s=SourcePerkEffects.selected(gun);
            s.putLong("batch_x_now",now);
            int extension=element==WeaponElement.ARC||element==WeaponElement.STASIS?80:160;
            if(COLLECTIVE_ACTION.rank(gun)>0)extendPickup(s,"collective",now,extension,extension);
            if(COLLECTIVE_BOMB.rank(gun)>0)extendPickup(s,"demolition",now,160,extension);
            save(gun,s);
        }
        if(cooled){p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();}
    }
    private static void extendPickup(CompoundTag s,String key,long now,int first,int extension){
        long left=Math.clamp(s.getLong("batch_x_"+key+"_until")-now,0L,320L);
        until(s,key,now,left==0?first:Math.min(320,(int)left+extension));
    }
    private static double demolitionEnergy(ItemStack gun,int rank){
        return switch(SharedPerkEffects.type(gun)){
            case FUSION_RIFLE -> rank==2?.0127:.0115;
            case ROCKET_LAUNCHER -> rank==2?.1419:.129;
            case SCOUT_RIFLE -> rank==2?.0367:.0334;
            default -> 0;
        };
    }
    public static void elementalDebuff(ServerPlayer p) {
        var gun=p.getMainHandItem();
        int rank=LOOSE_CHANGE.rank(gun);
        if(rank==0)return;
        long now=p.level().getGameTime();
        var s=SourcePerkEffects.selected(gun);
        until(s,"loose",now,rank==2?110:90);
        s.putLong("batch_x_now",now);
        save(gun,s);
    }
    private static double closing(ItemStack gun) {
        int rank=CLOSING_TIME.rank(gun);
        if(rank==0)return 0;
        int capacity=cap(gun),rounds=ammo(gun);
        if(rounds*2>capacity)return 0;
        double fraction=Math.clamp((capacity-2d*rounds)/Math.max(1,capacity-2),0,1);
        return (.5+.5*fraction)*(rank==2?1.1:1);
    }
    private static void save(ItemStack gun,CompoundTag state){gun.set(ModDataComponents.PERK_ACTIVE.get(),state);}
    private static boolean same(ItemStack gun,ShotContext shot){return TraitEffects.sameSelection(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()),shot.weaponSnapshot().get(ModDataComponents.WEAPON_PERK_DATA.get()));}
    private static boolean active(CompoundTag s,String key,long now){return s.getLong("batch_x_"+key+"_until")>now;}
    private static void until(CompoundTag s,String key,long now,int ticks){s.putLong("batch_x_"+key+"_until",now+ticks);}
    private static int ammo(ItemStack gun){return gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);}
    private static int cap(ItemStack gun){return Math.max(1,GunDataAccess.magazineSize(gun));}
    private static boolean secondary(ShotContext shot){var s=RollEffects.state(shot.weaponSnapshot());return s.getBoolean("batch_exotic_secondary")||s.getBoolean("batch_perk_splash");}
    private static int enemies(ServerPlayer p){return Math.min(3,p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(15),e->e!=p&&e.isAlive()&&!p.isAlliedTo(e)&&e.distanceToSqr(p)<=225&&(e instanceof Enemy||e instanceof Player other&&p.canHarmPlayer(other))).size());}
    private static int precisionThreshold(WeaponType type){return switch(type){case BOW,LINEAR_FUSION_RIFLE,SNIPER_RIFLE,SHOTGUN->2;case HAND_CANNON,SCOUT_RIFLE->4;default->6;};}

    // MC balance for the collection batch. The pool supplies identity, trigger and
    // effect channels, not the exact percentages, stack caps or tick durations.
    private static int enlightened(ItemStack gun,CompoundTag s,long now){
        return active(s,"enlightened",now)?s.getInt("batch_x_enlightened")*(has(gun,1771736209L)?12:10):0;
    }
    private static boolean elevated(CompoundTag fired,LivingEntity target){
        return fired.contains("batch_x_high_ground_y")&&fired.getDouble("batch_x_high_ground_y")>=target.getY()+1;
    }
    private static void highGround(CompoundTag s,long now,int add){
        int old=active(s,"high_ground",now)?s.getInt("batch_x_high_ground"):0;
        s.putInt("batch_x_high_ground",Math.min(3,old+add));
        until(s,"high_ground",now,140);
    }
    private static boolean forge(ItemStack gun){return has(gun,2327629476L,2034764268L);}
    private static List<ItemStack> equippedForge(ServerPlayer player){
        var result=new ArrayList<ItemStack>();
        for(var stack:AmmoEconomy.carriedWeapons(player)){
            int slot=player.getInventory().items.indexOf(stack);
            // Storage does not count. Include the offhand and active Curios slots.
            if((slot<0||slot<9)&&forge(stack))result.add(stack);
        }
        return result;
    }
    private static void primeForge(ServerPlayer p,ItemStack gun,CompoundTag current){
        for(var member:equippedForge(p)){
            var state=member==gun?current:SourcePerkEffects.selected(member);
            state.putBoolean("batch_x_forge_pending",true);
            state.putBoolean("batch_x_held",member==p.getMainHandItem());
            if(member!=gun)save(member,state);
        }
    }
    public static int impromptuPercent(ServerPlayer p,AmmoType type){
        if(p.getPersistentData().getLong("d2_x_impromptu_until")<=p.level().getGameTime())return 0;
        return switch(type){case SPECIAL->15;case HEAVY->10;default->0;};
    }
    public static int ammoCredit(ServerPlayer p){
        long now=p.level().getGameTime();
        int extra=0;
        var gun=p.getMainHandItem();
        if(forge(gun)){
            var s=RollEffects.state(gun);
            if(active(s,"forge",now))extra+=s.getInt("batch_x_forge_strength");
        }
        return extra+RollEffects.state(gun).getInt("batch_orbit_active");
    }
    private static void protocol(ItemStack gun,CompoundTag s,long now,int add){
        if(!has(gun,1489048135L,1513240263L))return;
        int old=active(s,"protocol",now)?s.getInt("batch_x_protocol"):0;
        s.putInt("batch_x_protocol",Math.min(3,old+add));
        until(s,"protocol",now,160);
    }
    private static int protocolPoints(ItemStack gun,CompoundTag s,long now){
        return active(s,"protocol",now)?s.getInt("batch_x_protocol")*(has(gun,1513240263L)?12:10):0;
    }
    private static void clearRewind(CompoundTag s){
        s.remove("batch_x_rewind_hits");
        s.putLong("batch_x_rewind_floor",s.getLong("batch_x_shot"));
    }
    private static void rewindHit(ItemStack gun,CompoundTag s,ShotContext shot){
        if(!has(gun,3418782618L,1563455254L,2578928832L))return;
        long id=RollEffects.state(shot.weaponSnapshot()).getLong("batch_x_shot");
        if(id<=s.getLong("batch_x_rewind_floor")||id>s.getLong("batch_x_shot"))return;
        long[] hits=s.getLongArray("batch_x_rewind_hits");
        for(long hit:hits)if(hit==id)return; // pellets, pierce and repeated callbacks
        if(hits.length>=cap(gun))return;
        hits=Arrays.copyOf(hits,hits.length+1);
        hits[hits.length-1]=id;
        s.putLongArray("batch_x_rewind_hits",hits);
        if(ammo(gun)==0&&id==s.getLong("batch_x_shot"))settleRewind(gun,s);
    }
    private static void settleRewind(ItemStack gun,CompoundTag s){
        int count=s.getLongArray("batch_x_rewind_hits").length;
        if(count==0)return;
        int requested=(int)Math.ceil(count*(has(gun,1563455254L)?.7:.6));
        SharedPerkEffects.refill(gun,requested,cap(gun));
        clearRewind(s);
    }
    /** After the volley, before empty reload admission. Counts prior hits on a final miss. */
    public static void emptyMagazine(ItemStack gun){
        if(ammo(gun)!=0||!has(gun,3418782618L,1563455254L,2578928832L))return;
        var s=SourcePerkEffects.selected(gun);
        settleRewind(gun,s);
        save(gun,s);
    }

    private static boolean dragon(ItemStack gun){return has(gun,3978094547L,73373563L);}
    private static void vengeance(ItemStack gun,CompoundTag s,long now){
        int capacity=cap(gun);
        SharedPerkEffects.refill(gun,capacity,capacity);
        until(s,"dragon",now,has(gun,73373563L)?180:140);
    }
    public static void allyLost(ServerPlayer victim){
        long now=victim.level().getGameTime();
        for(var p:victim.serverLevel().players()){
            if(p==victim||!p.isAlive()||p.isSpectator()||!p.isAlliedTo(victim))continue;
            for(var gun:AmmoEconomy.carriedWeapons(p))if(dragon(gun)){
                var s=SourcePerkEffects.selected(gun);
                vengeance(gun,s,now);
                save(gun,s);
            }
        }
    }
    // Selected fusion coils modify both the actual charge deadline and the
    // primary bolt. Constants are MC tuning, not investment units.
    private static int coil(ItemStack gun){
        if(has(gun,1279785143L,689005463L))return -1;
        if(has(gun,1687452232L,2777563320L))return 1;
        // A fixed battery is authoritative only where there is no rollable column.
        var item=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(gun);
        if(item==null)return 0;
        var pool=WeaponPerkRegistry.getPools().get(item.getGunId(gun));
        if(pool==null||!pool.magazines().isEmpty())return 0;
        var fixed=pool.sourceExtraPerks();
        if(fixed.contains("destiny2mod:source_689005463")||fixed.contains("destiny2mod:source_1279785143"))return -1;
        return fixed.contains("destiny2mod:source_1687452232")||fixed.contains("destiny2mod:source_2777563320")?1:0;
    }
    public static int chargeOffsetMillis(ItemStack gun){return 40*coil(gun);}
    public static float batteryDamage(ItemStack gun){
        // Cooling is already applied by the owned curve. Separate +/-2% impact
        // follows the Data Compendium, not a conversion of investment impact.
        if(has(gun,1092016998L,226831738L))return 1.02f;
        if(has(gun,1806718225L,1507295317L))return .98f;
        return 1+.02f*coil(gun);
    }
    // The same 80CF0644 / 4E74BB98 base table is shared by balanced and
    // dynamic frames. Heat frame modifiers are impact-only, once per hit.
    public static float heatImpact(ItemStack gun,LivingEntity target,float explosiveFraction){
        if(explosiveFraction>=1)return 1;
        var data=GunDataAccess.gunData(gun).orElse(null);
        var heat=data==null?null:data.getHeatWeapon();
        if(heat==null)return 1;
        boolean pvp=target instanceof Player;
        float impact=heat.dynamic()?(pvp?1.025f:1.15f):1;
        if(!pvp&&com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.getRank(target)
                !=com.atlanticpho.destiny2mod.difficulty.EnemyRank.MINOR)impact*=1.15f;
        return 1+(impact-1)*(1-Math.max(0,explosiveFraction));
    }
    public static int ammoGeneration(ItemStack gun){
        int intrinsic=has(gun,2817499044L)?10:0;
        if(gun.getItem() instanceof com.atlanticpho.destiny2mod.item.SourceSwordItem)return intrinsic;
        var state=RollEffects.state(gun);
        return intrinsic+Math.clamp((int)com.atlanticpho.destiny2mod.workshop.WeaponMods.investment(gun,"1931675084")
                +state.getInt("mod_1931675084"),0,100);
    }
    public static float chargeScale(ItemStack gun){
        var s=RollEffects.state(gun);
        long now=s.getLong("batch_x_now");
        return WeaponModEffects.charge(gun,s)*RollEffects.charge(s,now)/RollEffects.cooling(gun)*((active(s,"kick",now)?.8f:1f)*(active(s,"dragon",now)?.9f:1f)*(active(s,"success",now)?1-.05f*s.getInt("batch_x_success"):1));
    }
    private static boolean deconstruct(ItemStack gun){return has(gun,3993379141L,1164602481L);}
    private static void sustained(ServerPlayer p,ItemStack gun,CompoundTag s,CompoundTag fired,long now,
                                  net.minecraft.world.entity.Entity target,boolean construct){
        boolean orb=has(gun,243981275L,984655331L),salvage=deconstruct(gun);
        if(!orb&&!salvage)return;
        long id=fired.getLong("batch_x_shot");
        if(id<=s.getLong("batch_x_sustain_last")||id>s.getLong("batch_x_shot"))return;
        s.putLong("batch_x_sustain_last",id);
        int threshold=precisionThreshold(SharedPerkEffects.type(gun));
        if(salvage){
            int progress=active(s,"salvage_hits",now)?s.getInt("batch_x_salvage_hits"):0;
            progress+=1+(construct?1:0)+(GunDataAccess.ammoType(gun)==AmmoType.PRIMARY?1:0);
            if(progress>=threshold*2){
                int capacity=cap(gun);
                SharedPerkEffects.refill(gun,(capacity+9)/10,capacity);
                until(s,"deconstruct",now,has(gun,1164602481L)?120:100);
                progress=0;
            }
            s.putInt("batch_x_salvage_hits",progress);
            until(s,"salvage_hits",now,50);
        }
        if(orb&&!active(s,"orb_lock",now)){
            int n=active(s,"orb_hits",now)?s.getInt("batch_x_orb_hits")+1:1;
            if(n>=threshold*2){
                com.atlanticpho.destiny2mod.armor.OrbEvents.spawn(p,target.position(),false);
                until(s,"orb_lock",now,has(gun,984655331L)?160:200);
                n=0;
            }
            s.putInt("batch_x_orb_hits",n);
            until(s,"orb_hits",now,50);
        }
    }
    public static float constructHit(net.minecraft.world.damagesource.DamageSource source,
                                     net.minecraft.world.entity.Entity target,float damage){
        if(!(source instanceof ShotContext.GunDamageSource hit)||!(source.getEntity() instanceof ServerPlayer p))return damage;
        var shot=hit.shot();
        if(secondary(shot))return damage;
        long now=p.level().getGameTime();
        var fired=RollEffects.state(shot.weaponSnapshot());
        var gun=shot.findWeapon(p);
        if(!gun.isEmpty()&&same(gun,shot)){
            var s=SourcePerkEffects.selected(gun);
            sustained(p,gun,s,fired,now,target,true);
            save(gun,s);
        }
        return active(fired,"deconstruct",now)?damage*1.4f:damage;
    }

    public static void tick(ServerPlayer p,ItemStack gun,CompoundTag s,long now,boolean held) {
        if(dragon(gun)){
            boolean low=p.isAlive()&&p.getHealth()<=p.getMaxHealth()*.3f;
            if(low&&!s.getBoolean("batch_x_critical"))vengeance(gun,s,now);
            s.putBoolean("batch_x_critical",low);
        }
        boolean old=s.getBoolean("batch_x_held");
        if(old!=held||!s.contains("batch_x_held"))s.putBoolean("batch_x_held",held);
        boolean aim=held&&com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynAimingProgress()>.5;
        s.putBoolean("aim",aim);
        boolean amplified=held&&runtime.amplified(p);
        if(amplified&&!s.getBoolean("batch_x_amplified")&&has(gun,654512643L,4065965131L))
            until(s,"shift_ready",now,100);
        if(held&&has(gun,2579169598L,2073244114L)){
            boolean alone=true;
            for(var ally:p.serverLevel().players()){
                if(ally!=p&&ally.isAlive()&&!ally.isSpectator()&&p.distanceToSqr(ally)<=225
                        &&(p.isAlliedTo(ally)||!p.canHarmPlayer(ally)||!p.getServer().isPvpAllowed())){
                    alone=false;break;
                }
            }
            s.putBoolean("batch_x_alone",alone);
        }
        s.putBoolean("batch_x_amplified",amplified);s.putBoolean("batch_x_booster",held&&runtime.speedBooster(p));
        if(!held){
            s.remove("batch_x_lock_until");s.remove("batch_x_tremors_until");s.remove("batch_x_shift_until");
            s.remove("batch_x_shift_ready_until");s.remove("batch_x_success_until");s.remove("batch_x_forge_until");
            s.remove("batch_x_offhand_until");s.remove("batch_x_wind_until");s.remove("batch_x_swash_until");
            s.remove("batch_x_slideways_until");s.remove("batch_x_slideshot_until");s.remove("batch_x_box_until");
            s.remove("batch_x_discord_until");s.remove("batch_x_garde_until");
            s.remove("batch_x_swash_stacks");s.remove("batch_x_osmosis");s.remove("batch_x_osmosis_refilled");
            s.remove("batch_x_ads_since");s.remove("batch_x_box_since");s.remove("batch_x_distraction");s.remove("batch_x_box_shot");s.remove("batch_x_sway");
            if(old&&s.getInt("batch_x_swap")>0)s.putInt("batch_x_swap",s.getInt("batch_x_swap")-1);
        }
        if(held&&!old) {
            activateHarmony(gun,s,now);
            if(s.getBoolean("batch_x_forge_pending")&&forge(gun)){
                int strength=Math.clamp(equippedForge(p).size(),1,3)+(has(gun,2034764268L)?1:0);
                s.remove("batch_x_forge_pending");
                s.putInt("batch_x_forge_strength",strength);
                until(s,"forge",now,60+20*strength);
            }
            var player=p.getPersistentData();String other=player.getString("d2_x_last_kill_weapon");
            if(has(gun,906981559L,3978468247L)&&!other.isEmpty()&&!other.equals(ShotContext.weaponId(gun))&&now-player.getLong("d2_x_last_weapon_kill")<=100)
                until(s,"discord",now,has(gun,906981559L)?160:140);
            if(has(gun,331667533L,3751912585L)&&active(s,"cascade_ready",now)){until(s,"cascade",now,has(gun,331667533L)?55:50);s.remove("batch_x_cascade_ready_until");}
            if(has(gun,2817499044L,3987942396L)&&s.getCompound("batch_x_arsenal_weapons").size()>=2){SharedPerkEffects.refill(gun,cap(gun),cap(gun));s.remove("batch_x_arsenal_weapons");}
            if(has(gun,1685431615L,3406782879L)&&now>=s.getLong("batch_x_garde_next")){int ticks=has(gun,3406782879L)?40:30;until(s,"garde",now,ticks);s.putLong("batch_x_garde_next",now+ticks+40);}
        }
        boolean adsInput=held&&com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynIsAiming();
        RollEffects.tick(p,gun,s,now,held,old,adsInput);
        if(adsInput){if(!s.contains("batch_x_ads_since"))s.putLong("batch_x_ads_since",now);if(!s.contains("batch_x_box_since"))s.putLong("batch_x_box_since",now);}
        else{s.remove("batch_x_ads_since");s.remove("batch_x_box_since");s.remove("batch_x_distraction");s.remove("batch_x_box_until");}
        long ads=adsInput?now-s.getLong("batch_x_ads_since"):0;
        if(adsInput&&has(gun,2866798147L,3974407819L,777589556L)&&ads>=(has(gun,3974407819L)?18:20))s.putBoolean("batch_x_distraction",true);
        if(adsInput&&has(gun,23371658L,2551157718L)&&now-s.getLong("batch_x_box_since")>=(has(gun,23371658L)?28:30))until(s,"box",now,2);
        if(has(gun,3198323828L,3619207468L,3708227201L,781192741L)) {
            int count=held?enemies(p):0;s.putBoolean("batch_x_keep",held&&count==0);
            if(held&&count>=3)until(s,"surrounded",now,30);
        }
        if(has(gun,711628886L,2272927194L)) {
            var data=p.getPersistentData();long last=data.getLong("d2_perk_combat_last");
            boolean combat=data.contains("d2_perk_combat_last")&&now-last<=(has(gun,711628886L)?70:60);
            if(!combat)s.remove("batch_x_float_since");else{
                if(!s.contains("batch_x_float_since"))s.putLong("batch_x_float_since",last);
                if(now-s.getLong("batch_x_float_since")>=120)until(s,"float",now,has(gun,711628886L)?240:200);
            }
        }
        if(has(gun,1511100135L,65604327L)&&runtime.amplified(p)&&now>=s.getLong("batch_x_supercharged_next")) {
            boolean fast=runtime.speedBooster(p);SharedPerkEffects.refill(gun,(int)Math.ceil(cap(gun)*.05),cap(gun)*(fast?2:1));
            s.putLong("batch_x_supercharged_next",now+(fast?5:30));
        }
        if(held&&has(gun,699525795L,3719974635L)) {
            float shield=runtime.shieldFraction(p);boolean on=s.getBoolean("batch_x_eye");
            if(shield<=.4)on=true;if(shield>=.8)on=false;s.putBoolean("batch_x_eye",on);s.putDouble("batch_x_eye_strength",on?Math.clamp(1-shield/.8,0,1):0);
        }
        boolean slide=held&&p.getData(ModAttachmentTypes.SLIDE_STATE.get()).active;
        kickstart(p,gun,s,now,held,slide);
        capacitor(p,gun,s);
        if(slide&&has(gun,2039302152L,2396422520L)&&now>=s.getLong("batch_x_slideways_next")){
            SharedPerkEffects.refill(gun,(int)Math.ceil(cap(gun)*.15),cap(gun));until(s,"slideways",now,60);s.putLong("batch_x_slideways_next",now+10);
        }
        if(slide&&has(gun,191144788L,3161816588L)&&now>=s.getLong("batch_x_slideshot_next")){
            SharedPerkEffects.refill(gun,(int)Math.ceil(cap(gun)*.15),cap(gun));until(s,"slideshot",now,50);s.putLong("batch_x_slideshot_next",now+6);
        }
        if(!held||!runtime.triggerHeld(p)){
            s.putInt("batch_x_sway",0);
            s.remove("batch_x_triggered");
        }
        if(!held)s.remove("batch_x_tap_until");
        if(now>s.getLong("batch_x_fired")){s.remove("batch_x_opening_shot");s.remove("batch_x_slideshot_shot");s.remove("batch_x_valiant_shot");s.remove("batch_x_box_shot");}
        s.putBoolean("batch_x_opening_available",now>=s.getLong("batch_x_opening_next"));
        // Snapshot readers compare absolute deadlines. Publish the clock only when a comparison changes.
        long prior=s.getLong("batch_x_now");
        if(s.contains("batch_firing")||prior>now)s.putLong("batch_x_now",now);
        else for(String key:s.getAllKeys()){
            if(!key.startsWith("batch_r_")&&!(key.startsWith("batch_x_")&&key.endsWith("_until")))continue;
            long deadline=s.getLong(key);
            if(deadline>prior&&deadline<=now){s.putLong("batch_x_now",now);break;}
        }
    }
    /** Runs once per accepted volley, before the immutable shot snapshot. */
    public static void fired(ServerPlayer p,ItemStack gun) {
        var s=SourcePerkEffects.selected(gun);long now=p.level().getGameTime();
        s.putLong("batch_x_now",now);s.putBoolean("aim",com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynAimingProgress()>.5);
        s.putLong("batch_x_shot",s.getLong("batch_x_shot")+1);
        RollEffects.fired(p,gun,s,now);
        int tap=TAP.rank(gun);
        if(tap>0&&!s.getBoolean("batch_x_triggered")){
            s.putBoolean("batch_x_triggered",true);
            until(s,"tap",now,tap==2?15:12);
        }
        if(has(gun,2319119708L,2140591236L))s.putDouble("batch_x_high_ground_y",p.getY());
        s.putBoolean("batch_x_opening_shot",now>=s.getLong("batch_x_opening_next"));s.putBoolean("batch_x_opening_available",false);s.putLong("batch_x_opening_next",now+60);
        s.putBoolean("batch_x_box_shot",s.getBoolean("aim")&&active(s,"box",now));s.remove("batch_x_box_until");
        s.putLong("batch_x_box_since",now);
        if(!s.getBoolean("batch_x_distraction"))s.putLong("batch_x_ads_since",now);
        s.putInt("batch_x_sway",Math.min(10,s.getInt("batch_x_sway")+(has(gun,3060983774L)?2:1)));s.putLong("batch_x_fired",now);
        s.putBoolean("batch_x_slideshot_shot",active(s,"slideshot",now));s.remove("batch_x_slideshot_until");
        if(active(s,"valiant",now)){s.putBoolean("batch_x_valiant_shot",true);s.remove("batch_x_valiant_until");}else s.putBoolean("batch_x_valiant_shot",false);
        save(gun,s);
    }
    public static double stat(ItemStack gun,CompoundTag s,long now,String key) {
        double v=RollEffects.stat(gun,s,now,key);boolean aim=s.getBoolean("aim");
        if(s.contains("batch_x_capacitor")){
            boolean enhanced=s.getInt("batch_x_capacitor_rank")==2;
            v+=switch(s.getString("batch_x_capacitor")){
                case "solar"->key.equals("4188031367")?(enhanced?55:50):0;
                case "arc"->key.equals("943549884")?(enhanced?55:50):0;
                case "void"->key.equals("155624089")?(enhanced?25:20):0;
                case "strand"->key.equals("2714457168")?(enhanced?25:20):0;
                case "stasis"->key.equals("2715839340")?(enhanced?25:20):0;
                default->0;
            };
        }
        if(key.equals("943549884")||key.equals("1240592695")){
            int rank=lowHeat(gun);
            if(rank>0)v+=rank==2?18:15;
        }
        if(key.equals("155624089")&&active(s,"tap",now))v+=TAP.rank(gun)==2?45:40;
        if(key.equals("943549884"))v+=30*closing(gun);
        if(key.equals("1240592695"))v+=10*closing(gun);
        if(active(s,"loose",now)){
            if(key.equals("4188031367"))v+=50;
            if(key.equals("1345609583"))v+=20;
        }
        if(has(gun,1821614984L,1942880504L)){
            if(key.equals("943549884"))v+=35;
            if(key.equals("1345609583"))v-=has(gun,1942880504L)?10:15;
        }
        if((key.equals("1345609583")||key.equals("2715839340"))&&has(gun,2579169598L,2073244114L))
            v+=(has(gun,2073244114L)?7:5)*(s.getBoolean("batch_x_alone")?2:1);
        if(key.equals("943549884")||key.equals("4188031367"))v+=enlightened(gun,s,now);
        if(key.equals("943549884")&&active(s,"harmony",now))v+=15;
        if(key.equals("155624089")||key.equals("4188031367"))v+=protocolPoints(gun,s,now);
        if(active(s,"rounded",now)&&has(gun,744594675L,2139363611L)&&Set.of("1240592695","155624089","943549884").contains(key))v+=s.getInt("batch_x_rounded")*(has(gun,2139363611L)?12:10);
        if(s.getBoolean("batch_x_keep")&&has(gun,3198323828L,3619207468L))v+=key.equals("1240592695")?10:key.equals("4188031367")?(has(gun,3198323828L)?35:30):0;
        if(!aim&&active(s,"offhand",now)&&key.equals("155624089"))v+=30;
        if(active(s,"wind",now))v+=key.equals("943549884")?40:key.equals("1240592695")?20:0;
        if(active(s,"slideways",now)){
            boolean enhanced=has(gun,2396422520L);
            if(key.equals("943549884"))v+=enhanced?33:30;
            if(key.equals("155624089"))v+=enhanced?17:15;
        }
        if((active(s,"slideshot",now)||s.getBoolean("batch_x_slideshot_shot"))&&Set.of("1240592695","155624089").contains(key))v+=has(gun,191144788L)?22:20;
        if(has(gun,47981717L,1370847713L)&&(s.getBoolean("batch_x_opening_shot")||s.getBoolean("batch_x_opening_available"))) {
            int n=key.equals("1345609583")?(has(gun,1370847713L)?25:20):key.equals("1240592695")?(has(gun,1370847713L)?30:25):0;
            v+=GunDataAccess.ammoType(gun)==AmmoType.SPECIAL?Math.ceil(n*.5):n;
        }
        if(has(gun,1359896290L,3060983774L)&&key.equals("155624089"))v+=s.getInt("batch_x_sway");
        if(active(s,"pugilist",now)&&key.equals("943549884"))v+=35;
        if(s.getBoolean("batch_x_amplified")&&key.equals("943549884"))v+=40;
        if(active(s,"adrenaline",now)&&key.equals("943549884"))v+=20;
        if(active(s,"float",now)&&key.equals("2715839340"))v+=30;
        if(active(s,"discord",now)&&key.equals("2714457168"))v+=30;
        if(has(gun,699525795L,3719974635L)&&key.equals("943549884"))v+=(has(gun,3719974635L)?35:30)*s.getDouble("batch_x_eye_strength");
        return v;
    }
    public static float accuracy(ItemStack gun,boolean aim) {
        var s=RollEffects.state(gun);long now=s.getLong("batch_x_now");float scale=1;
        int fine=lowHeat(gun);
        if(fine>0)scale*=fine==2?.88f:.90f;
        if(active(s,"tap",now))scale*=TAP.rank(gun)==2?.7f:.75f;
        scale*=1-.10f*closing(gun);
        if(active(s,"discord",now))scale*=.75f;
        if(has(gun,47981717L,1370847713L)&&(s.getBoolean("batch_x_opening_shot")||s.getBoolean("batch_x_opening_available")))scale*=GunDataAccess.ammoType(gun)==AmmoType.SPECIAL?.975f:.95f;
        if(has(gun,1645158859L,3755250867L)&&ammo(gun)<=cap(gun)*.5){double f=Math.clamp(1-2d*ammo(gun)/cap(gun),0,1);scale*=1-(has(gun,3755250867L)?.15f:.125f)*(1+f);}
        if(has(gun,699525795L,3719974635L))scale*=1-(has(gun,3719974635L)?.45f:.4f)*s.getDouble("batch_x_eye_strength");
        return RollEffects.accuracy(s,now)*(scale);
    }
    public static float coneGrowth(ItemStack gun) {
        var s=RollEffects.state(gun);float scale=1;
        if(has(gun,1359896290L,3060983774L))scale*=1-Math.clamp(s.getInt("batch_x_sway"),0,10)*.1f;
        if(has(gun,47981717L,1370847713L)&&(s.getBoolean("batch_x_opening_shot")||s.getBoolean("batch_x_opening_available")))scale*=GunDataAccess.ammoType(gun)==AmmoType.SPECIAL?.95f:.9f;
        if(has(gun,699525795L,3719974635L))scale*=1-(has(gun,3719974635L)?.2f:.17f)*s.getDouble("batch_x_eye_strength");
        if(has(gun,280464955L,3920370755L)&&s.getBoolean("batch_crouched"))scale*=SharedPerkEffects.type(gun)==WeaponType.FUSION_RIFLE?.915f:.83f;
        return scale;
    }
    public static float flinch(ItemStack gun) {
        var s=RollEffects.state(gun);float scale=1;
        if(has(gun,2866798147L,3974407819L,777589556L)&&s.getBoolean("batch_x_distraction"))scale*=.65f;
        if(RollEffects.active(s,"orbit",s.getLong("batch_x_now")))scale*=.8f;
        if(active(s,"float",s.getLong("batch_x_now")))scale*=.65f;
        if(active(s,"zen",s.getLong("batch_x_now")))scale*=visualShake(gun);
        // These weapons have no authored recoil samples. Stability still acts
        // through the MC hurt-tilt consumer without inventing recoil keyframes.
        scale*=1-.005f*protocolPoints(gun,s,s.getLong("batch_x_now"));
        return (RollEffects.active(s,"construct",s.getLong("batch_x_now"))?.75f:1)*(scale);
    }
    public static float visualShake(ItemStack gun){var s=RollEffects.state(gun);return has(gun,2387244414L,1748774930L)&&active(s,"zen",s.getLong("batch_x_now"))?1-.15f*(float)Math.clamp(s.getDouble("batch_x_zen"),0,5):1;}
    public static float time(ItemStack gun,CompoundTag s,String action,long now){
        float scale=s.getBoolean("batch_x_amplified")&&Set.of("aim","draw","put_away").contains(action)?.95f:1;if(action.equals("aim")&&active(s,"discord",now))scale*=.75f;
        if(action.equals("aim")||action.equals("draw")||action.equals("put_away")){
            if(active(s,"dragon",now))scale*=.85f;
            if(action.equals("aim")&&has(gun,2579169598L,2073244114L))
                scale*=1-(has(gun,2073244114L)?.06f:.05f)*(s.getBoolean("batch_x_alone")?2:1);
            scale*=1-.004f*enlightened(gun,s,now);
        }
        if(action.equals("reload")){
            scale*=1-.005f*enlightened(gun,s,now);
            if(has(gun,2140591236L))scale*=.975f;
            if(active(s,"forge",now))scale*=1-.06f*s.getInt("batch_x_forge_strength");
            scale*=1-.005f*protocolPoints(gun,s,now);
        }
        if((action.equals("draw")||action.equals("put_away"))&&s.getInt("batch_x_swap")>0)scale*=has(gun,2217963031L)?.65f:.7f;
        return RollEffects.time(gun,s,action,now)*(scale);
    }
    public static float fireInterval(ItemStack gun){var s=RollEffects.state(gun);return RollEffects.interval(s,s.getLong("batch_x_now"))*(active(s,"cascade",s.getLong("batch_x_now"))?(SharedPerkEffects.type(gun)==WeaponType.SMG||SharedPerkEffects.type(gun)==WeaponType.MACHINE_GUN?.7f:.6f):1);}
    public static int reloadRounds(ItemStack gun,int original){return original>0&&has(gun,25606670L)?original+1:original;}
    public static float range(ItemStack gun){var s=RollEffects.state(gun);long now=s.getLong("batch_x_now");return (active(s,"dragon",now)?1.1f:1)*(active(s,"wind",now)?1.05f:1)*(!s.getBoolean("aim")&&active(s,"offhand",now)?1.45f:1);}
    public static float aimAssistFalloff(ItemStack gun){var s=RollEffects.state(gun);return s.getBoolean("batch_x_box_shot")||active(s,"box",s.getLong("batch_x_now"))?1.1f:1;}
    public static float aimAssistCone(ItemStack gun){return RollEffects.state(gun).getBoolean("aim")&&has(gun,1365187766L,4200236906L)?has(gun,4200236906L)?.9f:.85f:1;}
    /** Added degrees, not a replacement for the original aim-assist cone. */
    public static float precisionConeBonus(ItemStack gun,boolean aim){var s=RollEffects.state(gun);return !aim&&active(s,"offhand",s.getLong("batch_x_now"))?3:0;}
    public static int mobility(ItemStack gun){var s=RollEffects.state(gun);return (active(s,"wind",s.getLong("batch_x_now"))?50:0)+(s.getBoolean("batch_x_amplified")?50:0);}
    public static boolean maximalMovement(ItemStack gun){var s=RollEffects.state(gun);return active(s,"assassin",s.getLong("batch_x_now"))||s.getBoolean("batch_x_booster");}
    /** Source Character Attributes table: +0.02m/s per Mobility point, sprint
     * is independent; movement caps forward9/strafe6/crouched4. The returned
     * ratio adapts those source deltas to MC's current base attribute. It does
     * not replace MC physics or infer unsourced >100-Mobility table entries. */
    public static double movementScalar(Player p,ItemStack gun){
        int base=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER?100:30;
        double normal=5+.02*base,boosted=5+.02*Math.min(100,base+mobility(gun));
        boolean maximum=maximalMovement(gun)||p.getPersistentData().getLong("d2_x_assassin_until")>p.level().getGameTime();
        double movement=RollEffects.motion(gun,p.level().getGameTime());
        if(p.isSprinting())return maximum?9d/8:Math.min(9d/8,movement);
        boosted*=movement;
        boolean strafe=p.getDeltaMovement().horizontalDistanceSqr()>1e-8&&p.getDeltaMovement().dot(p.getLookAngle())<=0;
        double posture=p.isCrouching()?.55:1;
        if(strafe)posture*=.85;
        if(com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynAimingProgress()>.5){
            var state=RollEffects.state(gun);
            if(active(state,"loose",p.level().getGameTime()))boosted*=1.1;
            double ads=SharedPerkEffects.type(gun)==WeaponType.SIDEARM?.85:.75;
            posture*=ads;
            // Recover a fraction of the ADS penalty, independently of optional gunpack speed offsets.
            double relief=SharedPerkEffects.has(gun,"moving_target",588594999L,2717805783L)?.10:0;
            if("stasis".equals(state.getString("batch_x_capacitor")))relief+=.20;
            boosted*=1+relief*(1-ads)/ads;
        }
        double cap=p.isCrouching()?4:strafe?6:9;
        return Math.min(cap,maximum?cap:boosted*posture)/Math.min(cap,normal*posture);
    }
    public static float lunge(ItemStack gun){var s=RollEffects.state(gun);return (s.contains("batch_eager_lunge")?s.getFloat("batch_eager_lunge"):RollEffects.active(s,"eager",s.getLong("batch_x_now"))?(RollTrait.EAGER.rank(gun)==2?2f:1.8f):1)*(s.getBoolean("batch_x_valiant_shot")||active(s,"valiant",s.getLong("batch_x_now"))?1.8f:1);}
    public static float damage(ShotContext shot,LivingEntity target,boolean precision,long now) {
        var s=RollEffects.state(shot.weaponSnapshot());
        return damage(shot,target,precision,now,secondary(shot)||s.getBoolean("batch_x_explosive_damage")?1:0);
    }
    /** A mixed direct/blast hit remains one accepted damage instance. Only its
     * actual explosive share receives Surrounded's separate explosive bonus. */
    public static float damage(ShotContext shot,LivingEntity target,boolean precision,long now,float explosiveFraction) {
        var gun=shot.weaponSnapshot();var s=RollEffects.state(gun);boolean secondary=secondary(shot);float scale=RollEffects.damage(shot,target,precision,secondary);
        if(!secondary){
            scale*=batteryDamage(gun)*heatImpact(gun,target,explosiveFraction);
            long socket=WeaponModEffects.key(gun);
            if(socket==1285109626L||socket==1285109625L&&s.getBoolean("socket_jump"))scale*=1.2f;
        }
        if(active(s,"collective",s.getLong("batch_x_now"))){
            int rank=COLLECTIVE_ACTION.rank(gun);
            if(rank>0)scale*=target instanceof Player?1.1f:1.3f;
        }
        if(active(s,"kick",s.getLong("batch_x_now")))scale*=1.15f;
        if(highHeat(gun))scale*=1.15f;
        if(!secondary&&s.getInt("batch_hot_shot")>0)scale*=s.getInt("batch_hot_shot")==2?1.125f:1.1f;
        if(active(s,"desperate",now))scale*=1+.1f*s.getInt("batch_x_desperate");
        if(!secondary&&precision&&active(s,"instrument",now))scale*=1+s.getInt("batch_x_instrument")*(PRECISION_INSTRUMENT.rank(gun)==2?.05f:.042f);
        if(active(s,"harmony",now))scale*=1.2f;
        if(active(s,"shift",now))scale*=1+.05f*s.getInt("batch_x_shift");
        if(!secondary&&active(s,"lock",now)&&has(gun,365154968L,2939589096L)&&s.hasUUID("batch_x_target")&&target.getUUID().equals(s.getUUID("batch_x_target"))
                &&s.getLong("batch_x_shot")==s.getLong("batch_x_contact")+1){
            scale*=1+(has(gun,2939589096L)?.45f:.4f)*Math.min(1f,s.getInt("batch_x_contacts")/(float)cap(gun));
        }
        if(active(s,"deconstruct",now)&&(target instanceof net.minecraft.world.entity.animal.AbstractGolem||target.isVehicle()))scale*=1.4f;
        if(has(gun,2319119708L,2140591236L)){
            int stacks=!secondary&&elevated(s,target)?3:active(s,"high_ground",now)?s.getInt("batch_x_high_ground"):0;
            scale*=1+.05f*stacks;
        }
        if(target instanceof Enemy&&active(s,"forge",now))scale*=1+.05f*s.getInt("batch_x_forge_strength");
        if(active(s,"assassin",now))scale*=1.15f;
        if(active(s,"garde",now))scale*=1.3f;
        if(active(s,"swash",now))scale*=1+STACK_DAMAGE[Math.clamp(s.getInt("batch_x_swash_stacks"),0,5)];
        if(active(s,"adrenaline",now))scale*=1+STACK_DAMAGE[Math.clamp(s.getInt("batch_x_adrenaline"),0,5)];
        if(active(s,"tricorn",now))scale*=s.getInt("batch_x_tricorn")==2?1.5f:1.15f;
        if(active(s,"surrounded",now)) {
            float explosive=secondary||s.getBoolean("batch_x_explosive_damage")?1:Float.isFinite(explosiveFraction)?Math.clamp(explosiveFraction,0,1):0;
            if(SharedPerkEffects.type(gun)==WeaponType.SWORD)explosive=1;
            float direct=has(gun,781192741L)?1.47f:1.4f,blast=has(gun,781192741L)?1.4175f:1.35f;
            scale*=direct+(blast-direct)*explosive;
        }
        if(!secondary&&has(gun,2002547233L,2213355989L)) {
            double start=has(gun,2002547233L)?.55:.5,remaining=ammo(gun)/(double)cap(gun);
            if(remaining<=start){double f=Math.clamp(1-remaining/start,0,1);boolean fusion=SharedPerkEffects.type(gun)==WeaponType.FUSION_RIFLE;scale*=1+(target instanceof Player?.03+.03*f:fusion?.103+.126*f:.121+.135*f);}
        }
        if(!secondary&&precision&&s.getBoolean("batch_x_box_shot"))scale*=SharedPerkEffects.type(gun)==WeaponType.SCOUT_RIFLE?1.35f:SharedPerkEffects.type(gun)==WeaponType.SNIPER_RIFLE&&GunDataAccess.ammoType(gun)==AmmoType.HEAVY?1.3f:1.4f;
        if(!secondary&&!precision&&s.getBoolean("aim")&&has(gun,1365187766L,4200236906L))scale*=switch(SharedPerkEffects.type(gun)){case AUTO_RIFLE,SCOUT_RIFLE,SNIPER_RIFLE,BOW,HAND_CANNON->1.2f;case PULSE_RIFLE,TRACE_RIFLE,SIDEARM,SMG,MACHINE_GUN->1.1f;default->1;};
        if(has(gun,1089671869L,496047945L)&&active(s,"honing",now)) {
            int n=Math.clamp(Integer.bitCount(s.getInt("batch_x_honing_elements")),0,5);scale*=1+(GunDataAccess.element(gun)==WeaponElement.KINETIC?HONING_KINETIC:target instanceof Player?HONING_PLAYER:HONING_ENEMY)[n];
        }
        if(has(gun,3192447905L,3764420437L))scale*=1+Math.clamp(runtime.debuffCount(target),0,3)*(has(gun,3192447905L)?.11f:.1f);
        if(has(gun,1011551830L,1517798362L)) {double threshold=has(gun,1011551830L)?.33:.3,health=target.getHealth()/target.getMaxHealth();if(health<threshold)scale*=1+.07+.08*Math.clamp(1-health/threshold,0,1);}
        if(GunDataAccess.element(gun)==WeaponElement.KINETIC){var buffs=target.getPersistentData().getCompound("d2_x_disruption");for(String key:buffs.getAllKeys())if(buffs.getLong(key)>now){scale*=1.5f;break;}}
        return scale;
    }
    public static void hit(ServerPlayer p,ShotContext shot,LivingEntity target,boolean precision) {
        hit(p,shot,target,precision,precision?-2:-1,ShotContext.Impact.DIRECT);
    }
    static void hit(ServerPlayer p,ShotContext shot,LivingEntity target,boolean precision,int part,ShotContext.Impact definition) {
        if(secondary(shot))return;var gun=shot.findWeapon(p);if(gun.isEmpty()||!same(gun,shot))return;
        long now=p.level().getGameTime();var s=SourcePerkEffects.selected(gun);s.putLong("batch_x_now",now);
        rewindHit(gun,s,shot);
        var fired=RollEffects.state(shot.weaponSnapshot());
        boolean shock=false;
        long round=fired.getLong("batch_x_shot");
        if(active(fired,"demolition",fired.getLong("batch_x_now"))&&round>0){
            int rank=COLLECTIVE_BOMB.rank(gun);
            // Delayed bolts share a firing snapshot. Each physical bolt can pay once.
            if(rank>0&&shot.projectile().creditDemolition()){
                reduce(p,"grenade",ModAttachmentTypes.GRENADE_COOLDOWN.get(),
                    com.atlanticpho.destiny2mod.ability.ArcLoadout.grenade(p).cooldown,demolitionEnergy(gun,rank));
            }
        }
        int instrument=PRECISION_INSTRUMENT.rank(gun);
        if(instrument>0&&(instrument==1||precision)&&round>s.getLong("batch_x_instrument_shot")){
            int n=active(s,"instrument",now)&&round==s.getLong("batch_x_instrument_shot")+1?s.getInt("batch_x_instrument"):0;
            s.putInt("batch_x_instrument",Math.min(6,n+1));
            s.putLong("batch_x_instrument_shot",round);
            until(s,"instrument",now,25);
        }
        boolean tremors=has(gun,3891536761L,1549370717L);
        if(round>s.getLong("batch_x_contact")&&round<=s.getLong("batch_x_shot")
                &&(tremors||has(gun,365154968L,2939589096L))){
            boolean continuous=active(s,"lock",now)&&s.hasUUID("batch_x_target")&&target.getUUID().equals(s.getUUID("batch_x_target"))
                &&round==s.getLong("batch_x_contact")+1;
            int count=continuous?s.getInt("batch_x_contacts")+1:1;
            s.putUUID("batch_x_target",target.getUUID());
            s.putLong("batch_x_contact",round);
            until(s,"lock",now,tremors?40:10);
            if(tremors&&GunDataAccess.element(gun)==WeaponElement.KINETIC&&count>=2*precisionThreshold(SharedPerkEffects.type(gun))-(has(gun,1549370717L)?1:0)
                    &&!active(s,"tremors",now)){
                shock=true;count=0;until(s,"tremors",now,40);
            }
            s.putInt("batch_x_contacts",count);
        }
        sustained(p,gun,s,fired,now,target,target instanceof net.minecraft.world.entity.animal.AbstractGolem||target.isVehicle());
        if(has(gun,2319119708L,2140591236L)&&elevated(fired,target))highGround(s,now,3);
        if(has(gun,3828510309L,1771736209L,777589557L)){
            long id=fired.getLong("batch_x_shot");
            if(id>0&&id!=s.getLong("batch_x_enlightened_shot")){
                s.putLong("batch_x_enlightened_shot",id);
                int stacks=active(s,"enlightened",now)?s.getInt("batch_x_enlightened"):0;
                s.putInt("batch_x_enlightened",Math.min(3,stacks+1));
                until(s,"enlightened",now,60);
            }
        }
        if(has(gun,2387244414L,1748774930L)) {double add=switch(SharedPerkEffects.type(gun)){case HAND_CANNON,SCOUT_RIFLE->2;case PULSE_RIFLE,SIDEARM->1.5;default->1;};s.putDouble("batch_x_zen",Math.min(5,(active(s,"zen",now)?s.getDouble("batch_x_zen"):0)+add));until(s,"zen",now,20);}
        if(precision&&has(gun,657025441L,4196156997L)){s.putInt("batch_x_mega",Math.min(3,(active(s,"mega",now)?s.getInt("batch_x_mega"):0)+1));until(s,"mega",now,has(gun,4196156997L)?80:70);}
        if(SharedPerkEffects.type(gun)==WeaponType.SWORD&&RollEffects.state(shot.weaponSnapshot()).getBoolean("batch_x_powered_sword")&&has(gun,1749209109L,4085959009L)) {
            int count=now-s.getLong("batch_x_relentless_last")<=40?s.getInt("batch_x_relentless")+1:1;
            if(count>=3){gun.set(ModDataComponents.GUN_AMMO.get(),Math.min(cap(gun),ammo(gun)+1));count=0;}s.putInt("batch_x_relentless",count);s.putLong("batch_x_relentless_last",now);
        }
        if(active(s,"voltshot",now)&&has(gun,1720528630L,2173046394L)){s.remove("batch_x_voltshot_until");runtime.jolt(p,shot,target);}
        if(has(gun,717070634L,3966416502L)) {
            int hits=now-s.getLong("batch_x_jolting_last")<=60?s.getInt("batch_x_jolting_hits")+1:1;
            boolean enhanced=has(gun,717070634L),amp=runtime.amplified(p);int required=joltingHits(SharedPerkEffects.type(gun),enhanced,amp);
            if(hits>=required){runtime.jolt(p,shot,target);hits=0;}s.putInt("batch_x_jolting_hits",hits);s.putLong("batch_x_jolting_last",now);
        }
        if(has(gun,2890807135L,3581929919L)) {
            int hits=now-s.getLong("batch_x_burning_last")<=60?s.getInt("batch_x_burning_hits")+1:1;
            int required=switch(SharedPerkEffects.type(gun)){case BOW->2;case SWORD->3;default->Math.max(1,(int)Math.ceil(cap(gun)*.55));};if(has(gun,3581929919L))required=Math.max(1,required-1);
            boolean already=runtime.scorched(target);
            if(now>=s.getLong("batch_x_burning_next")&&(already||hits>=required)) {int amount=GunDataAccess.ammoType(gun)==AmmoType.PRIMARY?(target instanceof Player?4:10):20;runtime.scorch(p,shot,target,amount);s.putLong("batch_x_burning_next",now+10);if(!already)hits=0;}
            s.putInt("batch_x_burning_hits",hits);s.putLong("batch_x_burning_last",now);
        }
        // A synchronous weapon status callback may have refreshed this timer inside hit().
        RollEffects.hit(p,gun,s,fired,shot,target,precision,now,part,definition);
        if(LOOSE_CHANGE.rank(gun)>0){
            long until=RollEffects.state(gun).getLong("batch_x_loose_until");
            if(until>now)s.putLong("batch_x_loose_until",until);
        }
        if(runtime.shieldFraction(target)<=0&&has(gun,1048183818L,3431277734L))s.putInt("batch_x_adaptive",0);
        save(gun,s);shot.persistWeapon(p,gun);
        elementalDamage(p,GunDataAccess.element(shot.weaponSnapshot()));
        RollEffects.crossHit(p,shot,now);
        otherWeaponProgress(p,shot,precision,false);
        if(shock)PerkBallistics.splash(p,shot,target.position(),5,PerkBallistics.units(gun,80),PerkBallistics.units(gun,45),target,.5f);
    }
    public static int joltingHits(WeaponType type,boolean enhanced,boolean amp){return switch(type){
        case SMG,TRACE_RIFLE->amp?13:enhanced?17:18;case MACHINE_GUN->amp?11:enhanced?14:16;case AUTO_RIFLE->amp?11:enhanced?14:15;
        case PULSE_RIFLE->amp?9:enhanced?13:14;case SIDEARM->amp?7:enhanced?9:10;case SCOUT_RIFLE,HAND_CANNON->amp?enhanced?3:6:enhanced?5:7;
        case SWORD->amp?enhanced?3:4:enhanced?4:6;case LINEAR_FUSION_RIFLE->amp?3:enhanced?3:4;case SNIPER_RIFLE->amp?2:enhanced?3:4;
        case BOW,GRENADE_LAUNCHER->amp?2:enhanced?2:3;case SHOTGUN->amp?1:enhanced?2:3;case FUSION_RIFLE->amp?1:enhanced?2:3;default->Integer.MAX_VALUE;};}
    // GunDraw and the first held tick can both observe the same switch.
    // Consume the ready window once, at the actual draw, including same-tick shots.
    private static void activateHarmony(ItemStack gun,CompoundTag s,long now){
        if(!s.contains("batch_x_harmony_ready_until"))return;
        if(active(s,"harmony_ready",now)&&has(gun,438098033L,2748801589L))
            until(s,"harmony",now,has(gun,2748801589L)?160:140);
        s.remove("batch_x_harmony_ready_until");
    }
    static void drawn(ServerPlayer p){
        var gun=p.getMainHandItem();
        if(!RollEffects.state(gun).contains("batch_x_harmony_ready_until"))return;
        var state=SourcePerkEffects.selected(gun);
        activateHarmony(gun,state,p.level().getGameTime());
        save(gun,state);
    }
    private static void otherWeaponProgress(ServerPlayer p,ShotContext shot,boolean precision,boolean kill){
        long now=p.level().getGameTime();for(var other:AmmoEconomy.carriedWeapons(p)) {
            if(ShotContext.weaponId(other).equals(shot.weaponId()))continue;var s=SourcePerkEffects.selected(other);
            if(kill&&has(other,438098033L,2748801589L))until(s,"harmony_ready",now,60);
            if(has(other,2817499044L,3987942396L)){var ids=s.getCompound("batch_x_arsenal_weapons");ids.putBoolean(shot.weaponId(),true);s.put("batch_x_arsenal_weapons",ids);}
            if(has(other,331667533L,3751912585L)&&(precision||kill)) {
                // A previous auto-rifle precision hit cannot become a sniper
                // precision hit when the player changes weapons mid-sequence.
                boolean sameSource=shot.weaponId().equals(s.getString("batch_x_cascade_source"));
                int count=sameSource&&now-s.getLong("batch_x_cascade_last")<=100?s.getInt("batch_x_cascade_hits")+1:1;
                if(kill||count>=precisionThreshold(SharedPerkEffects.type(shot.weaponSnapshot()))){
                    until(s,"cascade_ready",now,100);count=0;
                }
                s.putString("batch_x_cascade_source",shot.weaponId());
                s.putInt("batch_x_cascade_hits",count);s.putLong("batch_x_cascade_last",now);
            }
            save(other,s);
        }
    }
    public static void kill(ServerPlayer p,ShotContext shot,LivingEntity dead,boolean precision) {
        long now=p.level().getGameTime();var gun=shot.findWeapon(p);if(gun.isEmpty()||!same(gun,shot))return;
        var s=SourcePerkEffects.selected(gun);s.putLong("batch_x_now",now);boolean held=shot.isHeldBy(p);
        if(!secondary(shot)) {
            desperate(gun,s,now,false);
            WeaponModEffects.kill(p,gun,s,shot,dead,now);
            RollEffects.kill(p,gun,s,shot,dead,precision,now);
            if(forge(gun))primeForge(p,gun,s);
            if(held&&has(gun,2652708987L,617966211L)){
                int stacks=active(s,"success",now)?s.getInt("batch_x_success"):0;
                s.putInt("batch_x_success",Math.min(5,stacks+1));
                until(s,"success",now,has(gun,617966211L)?160:120);
            }
            if(held&&has(gun,654512643L,4065965131L))until(s,"shift_ready",now,100);
            if(has(gun,2319119708L,2140591236L))highGround(s,now,elevated(RollEffects.state(shot.weaponSnapshot()),dead)?3:1);
            if(has(gun,2360347339L,4096144819L)){
                var tag=p.getPersistentData();
                long begin=Math.max(tag.getLong("d2_x_impromptu_until"),now);
                tag.putLong("d2_x_impromptu_until",Math.min(now+140,begin+(has(gun,4096144819L)?110:100)));
            }
            if(has(gun,3108830275L,855168139L)){int progress=now-s.getLong("batch_x_unrelenting_last")<=100?s.getInt("batch_x_unrelenting"):0;progress+=dead instanceof Player?67:EnemyAttachmentTypes.getRank(dead)==EnemyRank.MINOR?34:100;if(progress>=100){p.heal(p.getMaxHealth()*(has(gun,855168139L)?70:65)/200f);runtime.regenerate(p);progress=0;}s.putInt("batch_x_unrelenting",progress);s.putLong("batch_x_unrelenting_last",now);}
            if(has(gun,354401740L,3678483220L)){int ticks=has(gun,3678483220L)?110:100;until(s,"assassin",now,ticks);p.getPersistentData().putLong("d2_x_assassin_until",now+ticks);}
            if(held&&has(gun,2416023159L,3050799639L))until(s,"offhand",now,has(gun,3050799639L)?160:140);
            if(held&&has(gun,2450788523L,4207509907L))s.putLong("batch_x_wind_until",active(s,"wind",now)?Math.min(now+160,s.getLong("batch_x_wind_until")+100):now+(has(gun,4207509907L)?110:100));
            if(held&&has(gun,1161469972L,4082225868L)){s.putInt("batch_x_swash_stacks",Math.min(5,(active(s,"swash",now)?s.getInt("batch_x_swash_stacks"):0)+1));until(s,"swash",now,has(gun,1161469972L)?130:90);}
            if(has(gun,11612903L,2422968039L)){s.putInt("batch_x_adrenaline",Math.min(5,(active(s,"adrenaline",now)?s.getInt("batch_x_adrenaline"):0)+1));until(s,"adrenaline",now,has(gun,2422968039L)?100:90);}
            if(has(gun,2610012052L,4290541820L)&&(!active(s,"tricorn",now)||s.getInt("batch_x_tricorn")!=2)){s.putInt("batch_x_tricorn",1);until(s,"tricorn",now,has(gun,4290541820L)?160:140);}
            if(has(gun,2217963031L,2586829431L))s.putInt("batch_x_swap",Math.min(6,s.getInt("batch_x_swap")+2));
            if(has(gun,2173046394L,1720528630L,3017780555L,4223976499L))s.putLong("batch_x_reload_kill",now);
            if(has(gun,536173722L,691659142L)){boolean twice=Set.of(WeaponType.SNIPER_RIFLE,WeaponType.SHOTGUN,WeaponType.FUSION_RIFLE).contains(SharedPerkEffects.type(gun));meleeEnergy(p,(has(gun,536173722L)?.11:.1)*(twice?2:1));}
            if(has(gun,776531651L,2541826827L)&&runtime.voidDebuffed(dead))runtime.overshield(p,45,has(gun,2541826827L)?200:160);
            if(has(gun,2633604463L,3218042543L)){int amount=runtime.amplified(p)?2:1;if(has(gun,2633604463L)&&runtime.boltCharges(p)==0)amount++;runtime.boltCharge(p,amount);}
            if(active(s,"discord",now)&&has(gun,906981559L,3978468247L)&&shot.projectile().creditDiscord()){
                int amount=GunDataAccess.ammoType(gun)==AmmoType.PRIMARY?cap(gun):1;
                if(ammo(gun)<cap(gun))gun.set(ModDataComponents.GUN_AMMO.get(),Math.min(cap(gun),ammo(gun)+amount));
            }
        }
        save(gun,s);shot.persistWeapon(p,gun);
        if(!secondary(shot)) {
            RollEffects.crossKill(p,shot,now);
            var tag=p.getPersistentData();tag.putString("d2_x_last_kill_weapon",shot.weaponId());tag.putLong("d2_x_last_weapon_kill",now);
            int weaken=WITHERING.rank(gun);
            if(precision&&weaken>0&&!active(s,"withering",now)){
                until(s,"withering",now,weaken==2?60:80);
                save(gun,s);shot.persistWeapon(p,gun);
                var point=dead.getBoundingBox().getCenter();
                for(var target:p.level().getEntitiesOfClass(LivingEntity.class,dead.getBoundingBox().inflate(5),
                        e->e!=dead&&com.atlanticpho.destiny2mod.ability.MeleeCombat.enemy(p,e))){
                    var at=target.getBoundingBox().getCenter();
                    if(point.distanceToSqr(at)<=25&&com.atlanticpho.destiny2mod.ability.MeleeCombat.visible(p,point,at))
                        com.atlanticpho.destiny2mod.combat.SkillElementCombat.weaken(p,target,com.atlanticpho.destiny2mod.armor.ArmorStat.WEAPONS,100);
                }
            }
            if(highHeat(shot.weaponSnapshot()))PerkBallistics.splash(p,shot,dead.getBoundingBox().getCenter(),4,
                PerkBallistics.units(gun,80),PerkBallistics.units(gun,45),null,.5f);
            destabilize(p,shot,dead,now);
            otherWeaponProgress(p,shot,false,true);killBlasts(p,shot,dead,precision,s,now);
        }
    }
    private static void killBlasts(ServerPlayer p,ShotContext shot,LivingEntity dead,boolean precision,CompoundTag s,long now) {
        var gun=shot.weaponSnapshot();var point=dead.getBoundingBox().getCenter();
        if(precision&&has(gun,657025441L,4196156997L)){
            int count=Math.min(3,(active(s,"mega",now)?s.getInt("batch_x_mega"):0)+1);float source=BLAST_DAMAGE[count];
            // Higher-stack PvP figures are not published. Reuse only the known
            // 95.3 base instead of presenting unknown figures as original.
            PerkBallistics.splash(p,shot,point,7.5,PerkBallistics.units(gun,source),PerkBallistics.units(gun,95.3f),null,.5f);
        }else if(precision&&has(gun,169755979L,2848615171L)){
            float extra=has(gun,169755979L)?1.1f:1;PerkBallistics.splash(p,shot,point,4.5,PerkBallistics.units(gun,123.89f*extra),PerkBallistics.units(gun,95.3f*extra),null,0);
        }
        if(has(gun,598607952L,2396489472L)){
            boolean heavy=GunDataAccess.ammoType(gun)==AmmoType.HEAVY;float extra=has(gun,598607952L)?1.1f:1;
            PerkBallistics.splash(p,shot,point,heavy?3:2.4,PerkBallistics.units(gun,(heavy?109.2f:67.2f)*extra),PerkBallistics.units(gun,(heavy?72.8f:44.8f)*extra),null,0);
        }
        if(has(gun,2675184851L,4293542123L)){
            boolean major=dead instanceof Player||EnemyAttachmentTypes.getRank(dead)!=EnemyRank.MINOR;int stacks=30+(major?(has(gun,2675184851L)?15:10):0);double radius=major?8:4;
            PerkBallistics.splash(p,shot,point,radius,PerkBallistics.units(gun,30),PerkBallistics.units(gun,30),null,0);
            for(var target:p.level().getEntitiesOfClass(LivingEntity.class,dead.getBoundingBox().inflate(radius),e->e!=p&&e!=dead&&e.isAlive()&&!p.isAlliedTo(e)&&(!(e instanceof Player other)||p.canHarmPlayer(other))&&e.getBoundingBox().getCenter().distanceTo(point)<=radius))
                if(p.level().clip(new net.minecraft.world.level.ClipContext(point,target.getBoundingBox().getCenter(),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).getType()==net.minecraft.world.phys.HitResult.Type.MISS
                    &&com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(p.level(),point,target.getBoundingBox().getCenter())==null)runtime.scorch(p,shot,target,stacks);
        }
    }
    public static void reloaded(ServerPlayer p,ItemStack gun) {
        var s=SourcePerkEffects.selected(gun);long now=p.level().getGameTime();
        if(has(gun,3418782618L,1563455254L,2578928832L))clearRewind(s);
        RollEffects.reload(p,gun,s,now);
        s.remove("batch_x_lock_until");
        if(active(s,"shift_ready",now)&&has(gun,654512643L,4065965131L)){
            s.remove("batch_x_shift_ready_until");
            int levels=active(s,"shift",now)?s.getInt("batch_x_shift"):0;
            s.putInt("batch_x_shift",Math.min(5,levels+1));
            until(s,"shift",now,has(gun,4065965131L)?180:150);
        }
        if(s.contains("batch_x_reload_kill")&&now-s.getLong("batch_x_reload_kill")<=106){
            if(has(gun,2173046394L,1720528630L))until(s,"voltshot",now,has(gun,1720528630L)?160:140);
            if(has(gun,3017780555L,4223976499L)){runtime.cure(p,2);for(var ally:p.level().getEntitiesOfClass(ServerPlayer.class,p.getBoundingBox().inflate(15),a->a!=p&&a.isAlive()&&a.distanceToSqr(p)<=225&&(p.isAlliedTo(a)||!p.canHarmPlayer(a)||!p.getServer().isPvpAllowed())))runtime.cure(p,ally,1);}
            s.remove("batch_x_reload_kill");
        }
        save(gun,s);
    }
    public static void elementalDamage(ServerPlayer p,WeaponElement element){
        if(element==WeaponElement.KINETIC)return;long now=p.level().getGameTime();for(var gun:AmmoEconomy.carriedWeapons(p))if(has(gun,496047945L,1089671869L)){
            var s=SourcePerkEffects.selected(gun);int elements=active(s,"honing",now)?s.getInt("batch_x_honing_elements"):0;
            int add=1<<element.ordinal();if(Integer.bitCount(elements)<5&&(elements&add)==0){s.putInt("batch_x_honing_elements",elements|add);until(s,"honing",now,has(gun,496047945L)?460:400);save(gun,s);}
        }
    }
    public static void abilityUsed(ServerPlayer p,String kind,WeaponElement element){
        abilityUsed(p,kind,element,false);
    }
    public static void abilityUsed(ServerPlayer p,String kind,WeaponElement element,boolean healing){
        if(kind.equals("grenade")||kind.equals("melee"))
            com.atlanticpho.destiny2mod.ability.ArmorModEvents.abilityPaid(p,kind);
        if("class".equals(kind))p.getPersistentData().putLong("d2_x_vanguard_window",p.level().getGameTime()+400);
        // Each equipped roll owns its window, including when the hands are empty.
        if(kind.equals("class"))for(var carried:AmmoEconomy.carriedWeapons(p)){
            if(!RollTrait.SLICE.on(carried))continue;
            var slice=SourcePerkEffects.selected(carried);
            RollEffects.armSlice(carried,slice,p.level().getGameTime(),5);
            save(carried,slice);
        }
        var gun=p.getMainHandItem();if(!(gun.getItem() instanceof GunItem))return;var s=SourcePerkEffects.selected(gun);long now=p.level().getGameTime();
        if(has(gun,744594675L,2139363611L)){int add=kind.equals("super")?2:kind.equals("grenade")?1:0;if(add>0){s.putInt("batch_x_rounded",Math.min(2,(active(s,"rounded",now)?s.getInt("batch_x_rounded"):0)+add));until(s,"rounded",now,300);}}
        if(kind.equals("grenade"))protocol(gun,s,now,healing?2:1);
        if(kind.equals("grenade")&&has(gun,1774574192L,777774560L)){
            if(!s.getBoolean("batch_x_osmosis_refilled")){SharedPerkEffects.refill(gun,(int)Math.ceil(cap(gun)*.5),cap(gun));s.putBoolean("batch_x_osmosis_refilled",true);}
            s.putString("batch_x_osmosis",element.id);
        }else if(kind.equals("class")&&has(gun,2428997981L,64332393L)){
            // Distinct class-ability family, shares only the element override.
            s.putString("batch_x_osmosis",element.id);
        }
        save(gun,s);
    }
    /** Used by the common element consumer, preserving the original item component. */
    public static WeaponElement element(ItemStack gun,WeaponElement original){var s=RollEffects.state(gun);return has(gun,1774574192L,777774560L,2428997981L,64332393L)&&s.contains("batch_x_osmosis")?WeaponElement.byName(s.getString("batch_x_osmosis")):original;}
    public static void skillHit(ServerPlayer p,WeaponElement element,String kind,boolean kill){
        if(kind.equals("melee"))meleeHit(p,element,kill);else elementalDamage(p,element);
        long now=p.level().getGameTime();for(var gun:AmmoEconomy.carriedWeapons(p)){
            var s=SourcePerkEffects.selected(gun);
            if(kill)RollEffects.opposite(gun,s,element,now);
            if(kill&&kind.equals("grenade")){
                desperate(gun,s,now,true);
                if(gun==p.getMainHandItem())protocol(gun,s,now,1);
            }
            if(kill&&kind.equals("grenade")&&has(gun,11612903L,2422968039L)){s.putInt("batch_x_adrenaline",5);until(s,"adrenaline",now,has(gun,2422968039L)?100:90);}
            if(kill&&(kind.equals("grenade")||kind.equals("melee"))&&element!=WeaponElement.KINETIC&&GunDataAccess.element(gun)==element&&has(gun,2610012052L,4290541820L)&&active(s,"tricorn",now)){s.putInt("batch_x_tricorn",2);until(s,"tricorn",now,has(gun,4290541820L)?220:200);}
            save(gun,s);
        }
    }
    public static void meleeHit(ServerPlayer p,WeaponElement element,boolean kill){
        elementalDamage(p,element);var gun=p.getMainHandItem();if(!(gun.getItem() instanceof GunItem))return;
        var s=SourcePerkEffects.selected(gun);long now=p.level().getGameTime();
        RollEffects.melee(p,gun,s,kill,element!=WeaponElement.KINETIC,now);
        if(has(gun,536173722L,691659142L))until(s,"pugilist",now,60);
        if(kill)desperate(gun,s,now,true);
        if(kill&&has(gun,1161469972L,4082225868L)){s.putInt("batch_x_swash_stacks",5);until(s,"swash",now,has(gun,1161469972L)?130:90);}
        if(element!=WeaponElement.KINETIC&&has(gun,744594675L,2139363611L)){s.putInt("batch_x_rounded",Math.min(2,(active(s,"rounded",now)?s.getInt("batch_x_rounded"):0)+1));until(s,"rounded",now,300);}
        save(gun,s);
    }
    public static void guardDamage(ServerPlayer p,float sourceDamage,boolean blocked,boolean melee){
        var gun=p.getMainHandItem();if(SharedPerkEffects.type(gun)!=WeaponType.SWORD)return;
        var s=SourcePerkEffects.selected(gun);long now=p.level().getGameTime();
        if(blocked&&sourceDamage>0)RollEffects.guard(p,gun,s,now);
        if(blocked&&has(gun,4274613598L,4274614370L))until(s,"valiant",now,has(gun,4274613598L)?30:20);
        if(sourceDamage>0&&(blocked||com.atlanticpho.destiny2mod.combat.SourceSwordCombat.guarding(p))
                &&has(gun,2030760728L,2856365672L)){
            boolean enhanced=has(gun,2856365672L);double perPoint=blocked?(melee?(enhanced?.0156:.015):(enhanced?.015:.01)):(enhanced?.0063:.005);
            classEnergy(p,Math.max(0,sourceDamage)*perPoint);
        }
        save(gun,s);
    }
    /** Existing source durations and lunge scalar are shared with blocked hits.
     * Healing producers retain their own existing radius/LOS rules. */
    public static void healedBy(ServerPlayer player,LivingEntity healer){
        if(healer==null||healer==player||!healer.isAlive()||healer.isRemoved()||healer.level()!=player.level()
            ||!player.isAlive()||!com.atlanticpho.destiny2mod.combat.SourceSwordCombat.guarding(player))return;
        boolean allied=player.isAlliedTo(healer)||healer instanceof ServerPlayer other
            &&(!player.canHarmPlayer(other)||!player.server.isPvpAllowed());
        var gun=player.getMainHandItem();if(!allied||!has(gun,4274613598L,4274614370L))return;
        var state=SourcePerkEffects.selected(gun);long now=player.level().getGameTime();state.putLong("batch_x_now",now);
        until(state,"valiant",now,has(gun,4274613598L)?30:20);save(gun,state);
    }
    public static void boltCharge(ServerPlayer p,boolean discharge){for(var gun:AmmoEconomy.carriedWeapons(p))if(has(gun,511499160L,1115162408L))SharedPerkEffects.refill(gun,(int)Math.ceil(cap(gun)*(discharge?.2:.1)),cap(gun));}
    public static void ammoPickup(ServerPlayer player,AmmoType actual) {
        if(actual==AmmoType.HEAVY) ammoPickup(AmmoEconomy.carriedWeapons(player),actual);
    }
    public static boolean ammoPickup(java.util.List<ItemStack> weapons, AmmoType actual) {
        if(actual!=AmmoType.HEAVY)return false;
        long special=weapons.stream().filter(g->GunDataAccess.ammoType(g)==AmmoType.SPECIAL).count();
        boolean changed=false;
        for(var gun:weapons){
            if(GunDataAccess.ammoType(gun)!=AmmoType.SPECIAL||!has(gun,1556840489L,3442762221L))continue;
            double fraction=has(gun,3442762221L)?.35:.25;
            int grant=(int)Math.ceil(AmmoEconomy.cap(gun)*fraction/(special>=2?2:1));
            changed|=AmmoEconomy.addReserve(gun,grant)>0;
        }
        return changed;
    }
    public static void shieldHit(ServerPlayer p,ShotContext shot,LivingEntity target,boolean matching,boolean broke,boolean barrier){
        var gun=shot.findWeapon(p);if(gun.isEmpty()||!same(gun,shot))return;var s=SourcePerkEffects.selected(gun);
        if(secondary(shot))return;
        RollEffects.shield(p,shot,target,matching,broke);
        if(broke&&has(gun,566815328L,1934285616L))
            SharedPerkEffects.refill(gun,(int)Math.ceil(cap(gun)*(has(gun,1934285616L)?.6:.5)),cap(gun));
        if(has(gun,3096702027L,1658784563L)){
            if(matching&&!(target instanceof Player)&&GunDataAccess.element(gun)!=WeaponElement.KINETIC&&ammo(gun)<cap(gun))
                gun.set(ModDataComponents.GUN_AMMO.get(),ammo(gun)+1);
            if(broke)SharedPerkEffects.refill(gun,cap(gun),cap(gun));
        }
        if(has(gun,1048183818L,3431277734L)){
            boolean nonmatching=!matching&&(barrier||runtime.shieldFraction(target)>0);s.putInt("batch_x_adaptive",nonmatching?s.getInt("batch_x_adaptive")+1:0);
        }
        if(broke&&has(gun,1683379515L,2216471363L)){var tag=target.getPersistentData();var buffs=tag.getCompound("d2_x_disruption");buffs.putLong(shot.weaponId(),p.level().getGameTime()+(target instanceof Player?100:110));tag.put("d2_x_disruption",buffs);}
        save(gun,s);shot.persistWeapon(p,gun);
    }
    /** Pre-absorption shield-only multiplier. Health spill is deliberately not
     * multiplied here again by incoming damage consumers. */
    public static float shieldDamage(ShotContext shot,LivingEntity target,float amount){
        if(secondary(shot))return amount;var gun=shot.weaponSnapshot();float scale=adaptiveShieldDamage(gun);
        if(has(gun,1870851715L,183938251L)){
            boolean enhanced=has(gun,183938251L);
            if(runtime.overshielded(target))scale*=target instanceof Player?(enhanced?1.22f:1.2f):(enhanced?2.4f:2.25f);
            else if(!(target instanceof Player)&&runtime.shieldFraction(target)>0)scale*=enhanced?1.55f:1.5f;
        }
        return amount*scale;
    }
    public static float adaptiveShieldDamage(ItemStack gun){var s=RollEffects.state(gun);boolean enhanced=has(gun,3431277734L);float per=switch(SharedPerkEffects.type(gun)){case AUTO_RIFLE,PULSE_RIFLE,TRACE_RIFLE,MACHINE_GUN->enhanced?.14f:.1f;case LINEAR_FUSION_RIFLE->enhanced?.308f:.22f;case BOW,HAND_CANNON,SCOUT_RIFLE->enhanced?.35f:.25f;default->0;};float max=SharedPerkEffects.type(gun)==WeaponType.LINEAR_FUSION_RIFLE?(enhanced?.616f:.44f):(enhanced?.7f:.5f);return has(gun,1048183818L,3431277734L)?1+Math.min(max,s.getInt("batch_x_adaptive")*per):1;}
    static void branchEnergy(ServerPlayer p,double fraction){
        switch(p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element().getSerializedName()){
            case "solar","arc","void" -> reduce(p,"grenade",ModAttachmentTypes.GRENADE_COOLDOWN.get(),
                    com.atlanticpho.destiny2mod.ability.ArcLoadout.grenade(p).cooldown,fraction);
            case "stasis","strand" -> meleeEnergy(p,fraction);
        }
    }
    static void meleeEnergy(ServerPlayer p,double fraction){reduce(p,"melee",ModAttachmentTypes.MELEE_COOLDOWN.get(),com.atlanticpho.destiny2mod.ability.ArcAbilityRules.MELEE_COOLDOWN,fraction);}
    private static void classEnergy(ServerPlayer p,double fraction){int total=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER?com.atlanticpho.destiny2mod.ability.ArcClassAbilities.choice(p,"class")==0?360:440:p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK?900:p.getData(ModAttachmentTypes.THRUSTER.get())?com.atlanticpho.destiny2mod.ability.ArcMobilityRules.THRUST_COOLDOWN:com.atlanticpho.destiny2mod.ability.AbilityRules.COOLDOWN;reduce(p,"class",ModAttachmentTypes.ABILITY_COOLDOWN.get(),total,fraction);}
    private static void reduce(ServerPlayer p,String slot,net.neoforged.neoforge.attachment.AttachmentType<Integer> key,int total,double fraction){int current=p.getData(key);if(current<=0)return;var tag=p.getPersistentData();String carry="d2_x_energy_fraction_"+slot;double exact=total*fraction*SourceAbilityEnergy.scalar(p,slot)+tag.getDouble(carry);int amount=(int)Math.floor(exact+1e-10),left=Math.max(0,current-amount);p.setData(key,left);tag.putDouble(carry,left==0?0:exact-amount);com.atlanticpho.destiny2mod.ability.GuardianAbilities.sync(p);}
    public static void clear(ServerPlayer p){clear(p,false);}
    static void clear(ServerPlayer p,boolean switching){
        var data=p.getPersistentData();
        for(var keys=data.getAllKeys().iterator();keys.hasNext();){
            String key=keys.next();
            if(!key.startsWith("d2_x_"))continue;
            if(switching&&switch(key){
                case "d2_x_last_kill_weapon","d2_x_last_weapon_kill","d2_x_assassin_until","d2_x_impromptu_until",
                    "d2_x_pack","d2_x_conductor","d2_x_frost","d2_x_frost_until" -> true;
                default -> false;
            })continue;
            keys.remove();
        }
    }
}
