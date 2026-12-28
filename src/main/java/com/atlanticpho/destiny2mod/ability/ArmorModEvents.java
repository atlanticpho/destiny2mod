package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import static com.atlanticpho.destiny2mod.armor.ArmorMod.*;
import static com.atlanticpho.destiny2mod.armor.ArmorModRules.*;

/** MC event bindings. Damage, final blows, paid casts and accepted pickups
 * have separate owners. A projectile launch alone never earns a refund. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class ArmorModEvents {
    private ArmorModEvents(){}
    private static final com.atlanticpho.destiny2mod.combat.SourcePerkBridge BRIDGE=new com.atlanticpho.destiny2mod.combat.SourcePerkBridge();
    private static final net.minecraft.resources.ResourceLocation ATHLETICS=net.minecraft.resources.ResourceLocation.parse("destiny2mod:enhanced_athletics");
    private static void athletics(ServerPlayer p){
        int n=p.isAlive()?count(p,ENHANCED_ATHLETICS):0;
        double value=rank(n,11,18,21)/100d;
        for(var id:java.util.List.of(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED,net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH)){
            var stat=p.getAttribute(id);
            if(stat==null)continue;
            var old=stat.getModifier(ATHLETICS);
            if(old!=null&&old.amount()==value)continue;
            if(old!=null)stat.removeModifier(ATHLETICS);
            if(value>0)stat.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(ATHLETICS,value,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }
    public static int finder(ServerPlayer p,boolean heavy){
        return rank(count(p,heavy?HEAVY_AMMO_FINDER:SPECIAL_AMMO_FINDER),33,66,100);
    }
    public static int scout(ServerPlayer p,boolean heavy){return count(p,heavy?HEAVY_AMMO_SCOUT:SPECIAL_AMMO_SCOUT);}
    public static boolean ally(ServerPlayer p,ServerPlayer other){
        return p!=other&&other.isAlive()&&!other.isSpectator()&&(p.getTeam()==null||p.isAlliedTo(other));
    }
    public static double throwing(ServerPlayer p){return count(p,FASTBALL)>0?1.25:1;}
    public static boolean finisherEquipped(ServerPlayer p){
        var part=worn(p,ArmorSlot.CLASS_ITEM);
        if(part!=null)for(int key:part.partMods()){
            var mod=ArmorMod.byKey(key);
            if(mod!=null&&(mod.family.equals("FINISHER")||mod==PROXIMITY_WARD||mod==EMPOWERED_FINISH))return true;
        }
        return false;
    }
    private static void charge(ServerPlayer p,int amount){
        boolean timed=drains(p);
        if(!timed&&!stores(p))return;
        var tag=p.getPersistentData();
        tag.putInt(STACKS,Math.min(3+count(p,CHARGED_UP),charges(p)+amount));
        if(timed)tag.putLong(DECAY,p.level().getGameTime()+decay(p));else tag.remove(DECAY);
    }
    private static void share(ServerPlayer p,boolean cast){
        if(count(p,cast?RADIANT_LIGHT:POWERFUL_FRIENDS)==0)return;
        for(var other:p.serverLevel().getEntitiesOfClass(ServerPlayer.class,p.getBoundingBox().inflate(15))){
            if(!ally(p,other)||p.distanceToSqr(other)>225||charges(other)==0)continue;
            boolean different=cast&&p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element()!=other.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element();
            charge(other,different?2:1);
        }
    }
    public static void shieldBroken(ServerPlayer p){
        if(count(p,SHIELD_BREAK_CHARGE)>0)charge(p,1+(count(p,STACKS_ON_STACKS)>0?1:0));
    }
    public static void pickupAt(ServerPlayer p,com.atlanticpho.destiny2mod.component.WeaponElement element,net.minecraft.world.phys.Vec3 pos){
        OrbEvents.elemental(p,pos,element);
    }
    public static void collectElement(ServerPlayer p,com.atlanticpho.destiny2mod.component.WeaponElement element){
        switch(element){
            case SOLAR->VoidPassives.grenadeEnergy(p,100);
            case ARC->{VoidPassives.grenadeEnergy(p,100);NativeMeleeGameplay.refundTicks(p,100);VoidPassives.classEnergy(p,100);}
            case STASIS->NativeMeleeGameplay.refundTicks(p,65);
            case VOID->{if(VoidPassives.collectBreach(p,VoidPassives.starvation(p)))return;VoidPassives.classEnergy(p,100);}
            case STRAND->NativeMeleeGameplay.refundTicks(p,100);
            default->{return;}
        }
        com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalPickup(p,element);
    }
    public static void elemental(ServerPlayer p,com.atlanticpho.destiny2mod.component.WeaponElement element){
        int n=count(p,ELEMENTAL_CHARGE);
        if(n==0||element==null||element==com.atlanticpho.destiny2mod.component.WeaponElement.KINETIC)return;
        int step=switch(element){case ARC->rank(n,34,50,50);case STASIS->rank(n,25,34,50);default->rank(n,50,50,100);};
        var data=p.getPersistentData();
        int progress=data.getInt("d2_elemental_charge")+step;
        if(progress>=100)charge(p,1+(count(p,STACKS_ON_STACKS)>0?1:0));
        data.putInt("d2_elemental_charge",progress>=100?0:progress);
    }
    public static void emergency(ServerPlayer p){
        if(count(p,EMERGENCY_REINFORCEMENT)==0)return;
        int n=charges(p);if(n<3)return;
        var tag=p.getPersistentData();tag.remove(STACKS);tag.remove(DECAY);
        tag.putLong("d2_emergency_until",p.level().getGameTime()+60L*(n-1));
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void mitigate(LivingDamageEvent.Pre event){
        if(!(event.getEntity() instanceof ServerPlayer p)||event.getNewDamage()<=0
                ||event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        float scale=p.getPersistentData().getLong("d2_emergency_until")>p.level().getGameTime()?.90f:1f;
        var src=event.getSource();
        if(!(src.getEntity() instanceof Player)){
            String element=src instanceof com.atlanticpho.destiny2mod.combat.ShotContext.GunDamageSource g?g.element().id:
                    src.is(DamageTypeTags.IS_FIRE)?"solar":src.is(DamageTypeTags.IS_FREEZING)?"stasis":
                    src.is(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT)?"arc":src.typeHolder().unwrapKey()
                    .map(k->k.location().getPath()).orElse("");
            int rank=aligned(p,worn(p,ArmorSlot.CHEST),"RESISTANCE",element);
            scale*=1-rank(rank,15,25,30)*.01f;
        }
        if(scale!=1)event.setNewDamage(event.getNewDamage()*scale);
    }
    public static void beginFinisher(ServerPlayer p){
        if(count(p,PROXIMITY_WARD)>0)BRIDGE.overshield(p,100,10);
    }
    private static void restoreLowest(ServerPlayer p,int restore){
        double g=(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())+(double)VoidGrenadeCharge.reserveTicks(p))/Math.max(1,grenadeBase(p));
        double m=NativeMeleeGameplay.rechargeTicks(p)/(double)Math.max(1,meleeBase(p));
        double c=p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())/(double)Math.max(1,classBase(p));
        if(g>=m&&g>=c)grant(p,restore,0,0);else if(m>=c)grant(p,0,restore,0);else grant(p,0,0,restore);
    }
    private static void finish(ServerPlayer p,LivingEntity victim){
        var belt=worn(p,ArmorSlot.CLASS_ITEM);if(belt==null)return;
        int n=charges(p);
        if(n==0&&copies(belt,EMPOWERED_FINISH)>0){charge(p,1);return;}
        for(int key:belt.partMods()){
            var mod=ArmorMod.byKey(key);if(mod==null||!mod.family.equals("FINISHER"))continue;
            int cost=switch(mod){case HEALTHY_FINISHER,SNAPLOAD_FINISHER->1;case RESTORATIVE_FINISHER->2;default->3;};
            if(n<cost)return;
            int energy=Math.min(10000,7000+(n-3)*1000);
            switch(mod){
                case HEALTHY_FINISHER->p.heal(p.getMaxHealth()*.35f);
                case SNAPLOAD_FINISHER->{
                    for(var gun:com.atlanticpho.destiny2mod.item.AmmoEconomy.carriedWeapons(p)){
                        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gun))continue;
                        int size=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun);
                        com.atlanticpho.destiny2mod.perk.SharedPerkEffects.refill(gun,size,size);
                    }
                }
                case RESTORATIVE_FINISHER->restoreLowest(p,5000);
                case BENEVOLENT_FINISHER->OrbEvents.spawn(p,victim.position(),true);
                case SPECIAL_FINISHER->{
                    for(var other:p.serverLevel().players())if(other==p||ally(p,other))
                        com.atlanticpho.destiny2mod.entity.AmmoPickupEntity.personal(other,victim.position(),com.atlanticpho.destiny2mod.component.AmmoType.SPECIAL,1);
                }
                case BULWARK_FINISHER->{BRIDGE.overshield(p,45,200+(n-3)*60);cost=n;}
                case UTILITY_FINISHER->{grant(p,0,0,energy);cost=n;}
                case EXPLOSIVE_FINISHER->{grant(p,energy,0,0);cost=n;}
                case ONE_TWO_FINISHER->{grant(p,0,energy,0);cost=n;}
                default->{return;}
            }
            var tag=p.getPersistentData();tag.putInt(STACKS,n-cost);if(n==cost)tag.remove(DECAY);return;
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void confirmed(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||e.getEntity()==p||p.isAlliedTo(e.getEntity()))return;
        if(VoidFinisher.isStrike(e.getSource()))finish(p,e.getEntity());
        if(e.getSource() instanceof ArmorEffects.AbilityDamageSource a&&a.stat==ArmorStat.SUPER&&count(p,POWER_PRESERVATION)>0)
            OrbEvents.spawn(p,e.getEntity().position(),true);
    }

    private static final String CLASS_BASE="destiny2mod:class_base_ticks";
    private static final String HEALTH_END="destiny2mod:recuperation_until";
    private static final String HEALTH_POINTS="destiny2mod:recuperation_health";
    private static D2ArmorData worn(ServerPlayer p,ArmorSlot part){
        var stack=ArmorEquipment.get(p,part);
        var data=stack.get(ModDataComponents.ARMOR_DATA.get());
        // Structural checks belong to component decoding and the equip transaction.
        if(data==null||data.partMods().equals(ArmorMod.EMPTY)||!data.hasPartSockets()
                ||data.guardianClass()!=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())
                ||!(stack.getItem() instanceof D2ArmorPiece piece)||piece.armorSlot()!=part)return null;
        return data;
    }
    private static final String STACKS="d2_mod_charges",DECAY="d2_mod_decay",REAP="d2_mod_reap";
    private static final ArmorMod[] FONTS={WEAPONS_FONT,HEALTH_FONT,CLASS_FONT,GRENADE_FONT,SUPER_FONT,MELEE_FONT};
    private static int count(ServerPlayer p,ArmorMod mod){return copies(worn(p,mod.part),mod);}
    private static int rank(int n,int a,int b,int c){return n==0?0:n==1?a:n==2?b:c;}
    private static int aligned(ServerPlayer p,D2ArmorData part,String family,String element){
        if(part==null)return 0;
        int n=0;
        for(int key:part.partMods()){
            var mod=ArmorMod.byKey(key);
            if(mod!=null&&mod.family.equals(family)&&(mod.element.equals(element)||
                    !mod.secondElement.isEmpty()&&mod.secondElement.equals(element)||
                    mod.element.equals("harmonic")&&p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element().getSerializedName().equals(element)))n++;
        }
        return n;
    }
    // A yellow consumer can hold charge without the timer of a blue mod.
    private static boolean stores(ServerPlayer p){
        return finisherEquipped(p)||count(p,EMERGENCY_REINFORCEMENT)>0||count(p,GRENADE_KICKSTART)>0||count(p,MELEE_KICKSTART)>0||count(p,UTILITY_KICKSTART)>0;
    }
    private static boolean drains(ServerPlayer p){
        for(var slot:PARTS){
            var data=worn(p,slot);if(data==null)continue;
            for(int key:data.partMods()){
                var mod=ArmorMod.byKey(key);
                if(mod!=null&&(mod.family.equals("WEAPON_SURGE")||mod.family.endsWith("_FONT")))return true;
            }
        }
        return false;
    }
    private static final ArmorSlot[] PARTS=ArmorSlot.values();
    private static int decay(ServerPlayer p){return switch(count(p,TIME_DILATION)){case 1->300;case 2->360;case 3->400;default->200;};}
    public static int charges(ServerPlayer p){
        var data=p.getPersistentData();int n=data.getInt(STACKS);
        if(n<=0)return 0;
        long now=p.level().getGameTime(),due=data.getLong(DECAY);
        if(due==0)return n;
        if(due<=now){
            int interval=decay(p);
            long expired=1+(now-due)/interval;
            n=(int)Math.max(0,n-expired);
            if(n==0){data.remove(STACKS);data.remove(DECAY);return 0;}
            data.putInt(STACKS,n);data.putLong(DECAY,due+expired*interval);
        }
        return n;
    }
    public static void maintain(ServerPlayer p){
        athletics(p);
        var tag=p.getPersistentData();
        boolean active=p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0;
        if(active&&!tag.getBoolean("d2_mod_cast")){tag.putBoolean("d2_mod_cast",true);share(p,true);}
        if(!active)tag.remove("d2_mod_cast");
        if(!p.isAlive()){tag.remove("d2_elemental_charge");tag.remove("d2_emergency_until");}
        int n=charges(p);if(n==0)return;
        var data=p.getPersistentData();
        boolean decayActive=drains(p);
        if(!p.isAlive()||!decayActive&&!stores(p)){data.remove(STACKS);data.remove(DECAY);return;}
        if(!decayActive)data.remove(DECAY);
        else if(!data.contains(DECAY))data.putLong(DECAY,p.level().getGameTime()+decay(p));
        int cap=3+count(p,CHARGED_UP);
        if(n>cap)data.putInt(STACKS,cap);
    }
    private static int chargedFont(ServerPlayer p,int index,int value){
        int n=count(p,FONTS[index]);
        return n>0?Math.min(200,value+rank(n,20,40,50)):value;
    }
    public static int font(ServerPlayer p,int index,int value){
        return charges(p)==0?value:chargedFont(p,index,value);
    }
    public static void fonts(ServerPlayer p,java.util.List<Integer> totals,int from,int to){
        if(charges(p)==0)return;
        for(int i=from;i<to;i++)totals.set(i,chargedFont(p,i,totals.get(i)));
    }
    /** Per PvE brick, after ammo type filtering. Matching and harmonic copies share one bonus. */
    public static int scavenger(ServerPlayer p, D2ArmorData legs, net.minecraft.world.item.ItemStack weapon, int capacity) {
        if (legs == null || capacity <= 0 || capacity == Integer.MAX_VALUE) return 0;
        String element = com.atlanticpho.destiny2mod.item.GunDataAccess.element(weapon).id;
        if (aligned(p, legs, "SCAVENGER", element) == 0) return 0;
        return switch (com.atlanticpho.destiny2mod.perk.SharedPerkEffects.type(weapon)) {
            case MACHINE_GUN -> 7;
            case TRACE_RIFLE -> (int) Math.ceil(capacity / 10.0);
            default -> 1;
        };
    }
    public static float surge(ServerPlayer p,String element,boolean pvp){
        if(charges(p)==0)return 1;
        int n=aligned(p,legs(p),"WEAPON_SURGE",element);
        return 1+(pvp?rank(n,30,45,55):rank(n,100,170,220))*.001f;
    }
    private static void set(net.minecraft.nbt.CompoundTag s,String key,int n){
        if(n==0)s.remove(key);else s.putInt(key,n);
    }
    public record Loadout(D2ArmorData head,D2ArmorData arms,D2ArmorData chest,D2ArmorData legs){}
    public static Loadout loadout(ServerPlayer p){
        return new Loadout(worn(p,ArmorSlot.HEAD),worn(p,ArmorSlot.GAUNTLET),worn(p,ArmorSlot.CHEST),legs(p));
    }
    public static void weapon(ServerPlayer p,Loadout kit,net.minecraft.world.item.ItemStack gun,net.minecraft.nbt.CompoundTag s,boolean held,long now){
        String e=com.atlanticpho.destiny2mod.item.GunDataAccess.element(gun).id;
        int target=aligned(p,kit.head,"TARGETING",e),loader=aligned(p,kit.arms,"LOADER",e);
        int dex=aligned(p,kit.arms,"DEXTERITY",e),unflinching=aligned(p,kit.chest,"UNFLINCHING",e);
        set(s,"mod_2714457168",rank(copies(kit.head,IN_FLIGHT_COMPENSATOR),15,25,30));
        set(s,"mod_3022301683",rank(copies(kit.chest,LUCENT_BLADES),30,50,60));
        int generation=aligned(p,kit.chest,"AMMO_GENERATION",e);
        if(!held||loader==0)s.remove("mod_ready_since");
        else if(!s.contains("mod_ready_since"))s.putLong("mod_ready_since",now);
        boolean ready=held&&loader>0&&now-s.getLong("mod_ready_since")>=10;
        set(s,"mod_aim",rank(target,85,75,70));set(s,"mod_draw",rank(dex,80,75,70));
        set(s,"mod_reload",ready?85:0);set(s,"mod_cone",rank(target,90,85,80));
        set(s,"mod_flinch",rank(unflinching,75,70,65));
        set(s,"mod_1345609583",rank(target,5,8,10));set(s,"mod_4188031367",ready?rank(loader,10,15,18):0);
        boolean sword=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.type(gun)==com.atlanticpho.destiny2mod.component.WeaponType.SWORD;
        set(s,"mod_1931675084",sword?0:rank(generation,20,40,50));set(s,"mod_925767036",sword?rank(generation,20,30,35):0);
        int holster=held?0:aligned(p,kit.legs,"HOLSTER",e);
        if(holster==0){s.remove("mod_stowed_since");return;}
        if(!s.contains("mod_stowed_since"))s.putLong("mod_stowed_since",now);
        if(now-s.getLong("mod_stowed_since")<(holster==1?50:40))return;
        s.putLong("mod_stowed_since",now);
        int cap=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun);
        if(cap>1&&!sword&&!com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gun))
            com.atlanticpho.destiny2mod.perk.SharedPerkEffects.refill(gun,(cap*(holster==3?15:10)+99)/100,cap);
    }
    private static int orbEnergy(ServerPlayer p,ArmorMod mod,long now){
        int n=count(p,mod);var s=p.getPersistentData();
        if(n==0||s.getLong(mod.cooldownKey)>now)return 0;
        s.putLong(mod.cooldownKey,now+rank(n,200,100,20));
        return ticks(FistsRules.CHARGE,rank(n,80,110,125));
    }
    public static int orbOnKill(ServerPlayer p,net.minecraft.world.damagesource.DamageSource src){
        long now=p.level().getGameTime();var tag=p.getPersistentData();
        if(src instanceof ArmorEffects.AbilityDamageSource a){
            if(a.stat==ArmorStat.GRENADE)return orbEnergy(p,FIREPOWER,now);
            if(a.stat==ArmorStat.MELEE&&a.powered)return orbEnergy(p,HEAVY_HANDED,now);
        }
        if(!(src instanceof com.atlanticpho.destiny2mod.combat.ShotContext.GunDamageSource g))return 0;
        int energy=0;
        if(tag.contains(REAP)){
            if(tag.getLong(REAP)>now)energy=orbEnergy(p,REAPER,now);
            tag.remove(REAP);
        }
        String element=g.element().id;
        int n=aligned(p,worn(p,ArmorSlot.HEAD),"SIPHON",element);
        String key="d2_siphon_"+element;
        if(n==0){tag.remove(key);return energy;}
        if(tag.contains(key)&&OrbRules.multikill(now,tag.getLong(key))){
            tag.remove(key);
            return Math.max(energy,ticks(FistsRules.CHARGE,rank(n,250,325,440)));
        }
        tag.putLong(key,now);return energy;
    }
    private static void grantSuper(ServerPlayer p,int points){
        if(points<=0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return;
        int old=p.getData(ModAttachmentTypes.SUPER_CHARGE.get());
        if(old>=FistsRules.CHARGE)return;
        int gain=ArmorEffects.superGain(p,ticks(FistsRules.CHARGE,points));
        p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),Math.min(FistsRules.CHARGE,old+gain));
        FistsAbilities.sync(p);
    }
    private static int meleeBase(ServerPlayer p){
        var selected=NativeMeleeAnimations.selected(p);
        var profile=selected==null?null:NativeMeleeGameplay.profile(selected.inventoryHash());
        return profile==null?ArcAbilityRules.MELEE_COOLDOWN:profile.cooldownTicks();
    }
    private static int grenadeBase(ServerPlayer p){
        var selected=NativeGrenadeAnimations.selected(p);
        var profile=selected==null?null:NativeGrenadeGameplay.profile(selected.inventoryHash());
        return profile==null?ArcLoadout.grenade(p).cooldown:profile.cooldownTicks();
    }
    private static int classBase(ServerPlayer p){
        int base=p.getPersistentData().getInt(CLASS_BASE);
        if(base>0)return base;
        var selected=NativeClassAnimations.selected(p);
        var profile=selected==null?null:NativeClassGameplay.profile(selected.inventoryHash());
        return profile==null?AbilityRules.COOLDOWN:profile.cooldownTicks();
    }
    // All three paths retain the host's multi-charge and replication owners.
    private static void grant(ServerPlayer p,int grenade,int melee,int ability){
        if(grenade>0)VoidPassives.grenadeEnergy(p,ticks(grenadeBase(p),grenade));
        if(melee>0)NativeMeleeGameplay.refundTicks(p,ticks(meleeBase(p),melee));
        if(ability>0)VoidPassives.classEnergy(p,ticks(classBase(p),ability));
    }
    private static int proc(ServerPlayer p,D2ArmorData data,ArmorMod mod,boolean pvp){
        int n=copies(data,mod);
        if(n==0)return 0;
        var tag=p.getPersistentData();long now=p.level().getGameTime();
        String key=mod.cooldownKey;
        if(tag.getLong(key)>now)return 0;
        tag.putLong(key,now+LOCK_TICKS);
        return energy(mod,n,pvp);
    }
    @SubscribeEvent public static void dealt(LivingDamageEvent.Post event){
        if(event.getNewDamage()<=0||!(event.getSource() instanceof ArmorEffects.AbilityDamageSource source)
                ||!(source.getEntity() instanceof ServerPlayer p)||event.getEntity()==p||p.isAlliedTo(event.getEntity()))return;
        boolean grenade=source.stat==ArmorStat.GRENADE;
        if(!grenade&&!(source.stat==ArmorStat.MELEE&&source.powered))return;
        var hands=worn(p,ArmorSlot.GAUNTLET);
        if(hands==null)return;
        boolean pvp=event.getEntity() instanceof Player;
        if(grenade)grant(p,0,proc(p,hands,MOMENTUM_TRANSFER,pvp),proc(p,hands,BOLSTERING_DETONATION,pvp));
        else grant(p,proc(p,hands,IMPACT_INDUCTION,pvp),0,proc(p,hands,FOCUSING_STRIKE,pvp));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void killed(LivingDeathEvent event){
        if(event.isCanceled()||!(event.getSource() instanceof ArmorEffects.AbilityDamageSource source)
                ||!(source.getEntity() instanceof ServerPlayer p))return;
        var victim=event.getEntity();
        if(victim==p||p.isAlliedTo(victim))return;
        ArmorMod mod=source.stat==ArmorStat.GRENADE?ASHES_TO_ASSETS:
                source.stat==ArmorStat.MELEE&&source.powered?HANDS_ON:null;
        if(mod==null)return;
        int n=copies(worn(p,ArmorSlot.HEAD),mod);
        if(n==0)return;
        int tier=switch(EnemyAttachmentTypes.getRank(victim)){
            case MINOR->1;case MAJOR->2;case ULTRA->3;case BOSS->4;
        };
        grantSuper(p,killEnergy(n,tier,victim instanceof Player));
    }
    @SubscribeEvent public static void incomingDamage(LivingIncomingDamageEvent event){
        var src=event.getSource();
        if(src instanceof com.atlanticpho.destiny2mod.combat.ShotContext.GunDamageSource gun&&src.getEntity() instanceof ServerPlayer owner&&owner!=event.getEntity()){
            float factor=surge(owner,gun.element().id,event.getEntity() instanceof Player);
            if(factor!=1)event.setAmount(event.getAmount()*factor);
        }
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        if(!(src.getEntity() instanceof LivingEntity attacker)||attacker instanceof Player||p.isAlliedTo(attacker))return;
        var chest=worn(p,ArmorSlot.CHEST);
        if(chest==null)return;
        // MC explosions are explicitly splash tagged. Never infer splash from projectile type.
        double retained=incoming(chest,p.distanceToSqr(attacker),src.is(DamageTypeTags.IS_EXPLOSION));
        if(retained!=1)event.setAmount((float)(event.getAmount()*retained));
    }
    // PvE host. Every equipped copy and consumed stack contributes one rank.
    private static final int[] KICKSTART_BP={1620,2170,2840,3440,3840,4130,4340,4500};
    public static void abilityPaid(ServerPlayer p,String kind){
        var mod=switch(kind){case "grenade"->GRENADE_KICKSTART;case "melee"->MELEE_KICKSTART;
            case "class"->UTILITY_KICKSTART;default->null;};
        if(mod==null)return;
        int n=charges(p);if(n<=0)return;
        int copies=count(p,mod);if(copies==0)return;
        int cost=switch(kind){
            case "grenade"->p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get());
            case "melee"->p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
            default->p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());};
        if(cost<=0)return; // no payment, or another charge is still ready
        int bp=KICKSTART_BP[Math.min(n+copies-2,KICKSTART_BP.length-1)];
        var tag=p.getPersistentData();tag.remove(STACKS);tag.remove(DECAY);
        grant(p,mod==GRENADE_KICKSTART?bp:0,mod==MELEE_KICKSTART?bp:0,mod==UTILITY_KICKSTART?bp:0);
    }
    public static void classUsed(ServerPlayer p){
        int cost=p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
        if(cost<=0)return;
        p.getPersistentData().putInt(CLASS_BASE,cost);
        abilityPaid(p,"class");
        var belt=worn(p,ArmorSlot.CLASS_ITEM);
        if(copies(belt,REAPER)>0)p.getPersistentData().putLong(REAP,p.level().getGameTime()+200);
        int attraction=copies(belt,POWERFUL_ATTRACTION);
        if(attraction>0){
            double r=attraction==1?12.5:18.5;
            for(var orb:p.level().getEntitiesOfClass(OrbOfPower.class,p.getBoundingBox().inflate(r),
                    o->!o.breach()&&p.distanceToSqr(o)<=r*r))orb.tryShotPickup(p);
        }
        int dynamo=copies(worn(p,ArmorSlot.HEAD),DYNAMO),dist=copies(belt,DISTRIBUTION);
        if(dynamo==0&&belt==null)return;
        boolean near=false,pvp=false;
        if(dynamo+dist>0||copies(belt,OUTREACH)+copies(belt,BOMBER)>0){
            for(var e:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(15),
                    e->(e instanceof Enemy||e instanceof Player&&p.server.isPvpAllowed())
                        &&p.distanceToSqr(e)<=225&&MeleeCombat.enemy(p,e))){
                near=true;
                if(!(e instanceof Player)){pvp=false;break;}
                pvp=true;
            }
        }
        var kind=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        int shared=near?energy(DISTRIBUTION,dist,pvp)*classFactor(kind)/10:0;
        grant(p,shared+energy(BOMBER,copies(belt,BOMBER),pvp),
                shared+energy(OUTREACH,copies(belt,OUTREACH),pvp),shared);
        if(near)grantSuper(p,superOnCast(dynamo,dist,kind,pvp));
    }
    public static int bonusHealth(ServerPlayer p){
        var tag=p.getPersistentData();
        return tag.getLong(HEALTH_END)>p.level().getGameTime()?tag.getInt(HEALTH_POINTS):0;
    }
    public static D2ArmorData legs(ServerPlayer p){return worn(p,ArmorSlot.LEGS);}
    public static boolean canBenefit(ServerPlayer p,D2ArmorData legs){
        if(copies(legs,BETTER_ALREADY)>0&&(p.getHealth()<p.getMaxHealth()||p.getData(ModAttachmentTypes.PLAYER_SHIELD.get())<50))return true;
        if(drains(p)||stores(p)&&charges(p)<3+count(p,CHARGED_UP))return true;
        if(copies(legs,ORBS_OF_RESTORATION)>0&&(NativeMeleeGameplay.rechargeTicks(p)>0||
                p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0||VoidGrenadeCharge.spareCharging(p)||
                p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0))return true;
        if(legs==null)return false;
        int rec=copies(legs,RECUPERATION);
        if(rec>0&&(p.getHealth()<p.getMaxHealth()||rec>1))return true;
        int all=copies(legs,ABSOLUTION);
        if(all+copies(legs,INSULATION)>0&&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0)return true;
        if(all+copies(legs,INNERVATION)>0&&(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0||VoidGrenadeCharge.spareCharging(p)))return true;
        if(all+copies(legs,INVIGORATION)==0)return false;
        return NativeMeleeGameplay.rechargeTicks(p)>0;
    }
    public static void orbCollected(ServerPlayer p,D2ArmorData legs){
        charge(p,1+(copies(legs,STACKS_ON_STACKS)>0?1:0));
        share(p,false);
        if(copies(legs,BETTER_ALREADY)>0)BRIDGE.regenerate(p);
        int restore=rank(copies(legs,ORBS_OF_RESTORATION),1000,1300,1500);
        if(restore>0)restoreLowest(p,restore);
        if(legs==null)return;
        int rec=copies(legs,RECUPERATION);
        if(rec>0){
            // Same MC health units as OrbOfPower's 70 native points -> 10 HP.
            p.heal(restore(rec)/7f);
            if(rec>1){
                p.getPersistentData().putLong(HEALTH_END,p.level().getGameTime()+120);
                p.getPersistentData().putInt(HEALTH_POINTS,healthBuff(rec));
            }
        }
        int all=energy(ABSOLUTION,copies(legs,ABSOLUTION),false);
        grant(p,all+energy(INNERVATION,copies(legs,INNERVATION),false),
                all+energy(INVIGORATION,copies(legs,INVIGORATION),false),
                all+energy(INSULATION,copies(legs,INSULATION),false));
    }
}
