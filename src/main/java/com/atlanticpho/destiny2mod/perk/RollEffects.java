package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.difficulty.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import static com.atlanticpho.destiny2mod.perk.RollTrait.*;

/** Server-owned conditional roll state. Source descriptions determine triggers.
 * Ticks, damage ratios, distances and amounts are MC tuning. All batch_* data
 * belongs to the selected physical roll, including its per-discharge snapshot. */
public final class RollEffects {
    private static final String[] RESET_FIELDS={
        "batch_r_quick","batch_r_eager","batch_r_backup","batch_r_whirl","batch_r_barrel","batch_r_tempo",
        "batch_r_air_assault","batch_r_luck","batch_r_onslaught","batch_r_rage","batch_r_desperado","batch_r_adagio",
        "batch_r_guard","batch_r_counter","batch_r_orbs","batch_focus","batch_barrel","batch_howl","batch_light",
        "batch_guard","batch_plan_shot","batch_ready_weaken","batch_plan_ready","batch_air","batch_field",
        "batch_allies","batch_danger","batch_firing"
    };
    private static void consumeShot(CompoundTag s,String key,String shot){
        int n=s.getInt(key);
        s.putBoolean(shot,n>0);
        if(n>0)s.putInt(key,n-1);
    }
    private RollEffects(){}
    static long now(ItemStack gun){return state(gun).getLong("batch_x_now");}
    static CompoundTag state(ItemStack gun){
        var data=gun.get(ModDataComponents.PERK_ACTIVE.get());
        return data==null?EMPTY:data;
    }
    private static final CompoundTag EMPTY=new CompoundTag();
    static void save(ItemStack gun,CompoundTag s){gun.set(ModDataComponents.PERK_ACTIVE.get(),s);}
    private static int cap(ItemStack g){return Math.max(1,GunDataAccess.magazineSize(g));}
    private static int ammo(ItemStack g){return g.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);}
    static boolean active(CompoundTag s,String key,long t){return s.getLong("batch_r_"+key)>t;}
    static void arm(CompoundTag s,String key,long t,int life){s.putLong("batch_r_"+key,t+life);}
    static int stacks(CompoundTag s,String key,long t){return active(s,key,t)?s.getInt("batch_n_"+key):0;}
    private static int add(CompoundTag s,String key,long t,int amount,int limit,int life){
        int count=Math.min(limit,stacks(s,key,t)+amount);
        s.putInt("batch_n_"+key,count);arm(s,key,t,life);return count;
    }
    private static boolean light(WeaponElement e){return e==WeaponElement.ARC||e==WeaponElement.VOID||e==WeaponElement.SOLAR;}
    private static boolean near(ServerPlayer p,int distance){
        return !p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(distance),
            e->MeleeCombat.enemy(p,e)&&p.distanceToSqr(e)<=distance*distance).isEmpty();
    }
    // Only the selected origin participates. The two ranks share one event
    // path. Duration, thresholds and magnitudes below are MC balance values.
    private enum Origin {
        FEATHER, LOYALTY, OMOLON, AIR_COOL, ORBIT, INDOMITABLE, SOLVER, DETERMINATION;
        static int level(ItemStack g,Origin wanted){
            var data=g.get(ModDataComponents.WEAPON_PERK_DATA.get());
            var key=data==null?null:data.selectedOrigin();
            if(key==null||!"destiny2mod".equals(key.getNamespace()))return 0;
            return switch(key.getPath()){
                case "source_3454102905" -> wanted==SOLVER?1:0;
                case "source_2223800157" -> wanted==SOLVER?2:0;
                case "source_3846229553" -> wanted==DETERMINATION?1:0;
                case "source_1621842933" -> wanted==DETERMINATION?2:0;
                case "source_3129239575" -> wanted==FEATHER?1:0;
                case "source_1023334711" -> wanted==FEATHER?2:0;
                case "source_1164078247" -> wanted==LOYALTY?1:0;
                case "source_2957461671" -> wanted==LOYALTY?2:0;
                case "source_2839173408" -> wanted==OMOLON?1:0;
                case "source_1186131696" -> wanted==OMOLON?2:0;
                case "source_1309453587" -> wanted==AIR_COOL?1:0;
                case "source_4280607931" -> wanted==AIR_COOL?2:0;
                case "source_642688932" -> wanted==ORBIT?1:0;
                case "source_2407733996" -> wanted==ORBIT?2:0;
                case "source_2489430594" -> wanted==INDOMITABLE?1:0;
                case "source_2544048574" -> wanted==INDOMITABLE?2:0;
                default -> 0;
            };
        }
    }
    private static boolean whiteNail(ItemStack gun){
        return SharedPerkEffects.has(gun,"",281315705L,4285971291L,4285971292L,4285971293L);
    }
    private static boolean cranial(ItemStack gun){
        return SharedPerkEffects.has(gun,"",1319823571L,1064669306L,1064669307L,1064669309L);
    }
    static int explosiveLight(ItemStack gun){
        return SharedPerkEffects.has(gun,"",2275087323L)?7:SharedPerkEffects.has(gun,"",3194351027L)?6:0;
    }
    private static void originTick(ServerPlayer p,ItemStack g,CompoundTag s,long t,boolean held,boolean ads){
        var data=g.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if(data==null||data.selectedOrigin()==null)return;
        int orbit=Origin.level(g,Origin.ORBIT);
        if(orbit>0){
            if(!held){s.remove("batch_orbit_run");s.remove("batch_orbit_active");s.remove("batch_r_orbit");}
            else if(p.isSprinting()){
                if(!s.contains("batch_orbit_run"))s.putLong("batch_orbit_run",t);
                if(t-s.getLong("batch_orbit_run")>=20)s.putInt("batch_orbit_active",orbit);
                s.remove("batch_r_orbit");
            }else{
                s.remove("batch_orbit_run");
                if(s.getInt("batch_orbit_active")>0){arm(s,"orbit",t,60);s.remove("batch_orbit_active");}
            }
        }
        int loyalty=Origin.level(g,Origin.LOYALTY);
        if(loyalty>0)s.putInt("batch_loyal",held&&allyNear(p)?loyalty:0);
        int air=Origin.level(g,Origin.AIR_COOL),fluid=Origin.level(g,Origin.OMOLON);
        if(air+fluid==0)return;
        boolean thermal=HeatWeapons.isHeat(g);
        float used=thermal?HeatWeapons.state(g).heat():1-ammo(g)/(float)cap(g);
        if(fluid>0)s.putInt("batch_fluid",held&&used<.5f?fluid:0);
        if(air>0){
            if(held&&p.isSprinting())arm(s,"vent",t,50);
            s.putInt("batch_cold_ads",held&&ads&&(thermal?used<.35f:used<=0)?air:0);
        }
    }
    public static float cooling(ItemStack g){
        var s=g.get(ModDataComponents.PERK_ACTIVE.get());
        if(s==null)return 1;
        int ally=s.getInt("batch_loyal");
        return ally==0?1:ally==2?1.2f:1.15f;
    }
    public static float vent(ItemStack g){
        var s=g.get(ModDataComponents.PERK_ACTIVE.get());
        return s!=null&&active(s,"vent",s.getLong("batch_x_now"))?Origin.level(g,Origin.AIR_COOL)==2?1.25f:1.2f:1;
    }
    static float motion(ItemStack gun,long t){
        var s=state(gun);float speed=1;
        if(active(s,"feather",t))speed*=Origin.level(gun,Origin.FEATHER)==2?1.1f:1.075f;
        int ads=s.getInt("batch_cold_ads");if(ads>0)speed*=ads==2?1.12f:1.1f;
        return speed;
    }
    public static void swordEnergy(ItemStack gun,CompoundTag s,double fraction){
        int rank=Origin.level(gun,Origin.LOYALTY);
        if(rank>0)s.putInt("batch_hot_shot",fraction<=.3?rank:0);
    }
    private static boolean allyNear(ServerPlayer p){
        for(var ally:p.serverLevel().players())if(ally!=p&&ally.isAlive()&&!ally.isSpectator()&&p.distanceToSqr(ally)<225
                &&(p.isAlliedTo(ally)||!p.canHarmPlayer(ally)||!p.getServer().isPvpAllowed()))return true;
        return false;
    }
    static void tick(ServerPlayer p,ItemStack g,CompoundTag s,long t,boolean held,boolean prior,boolean ads) {
        originTick(p,g,s,t,held,ads);
        if(held&&!prior){
            if(QUICKDRAW.on(g))arm(s,"quick",t,QUICKDRAW.value(g,20,24));
            if(EAGER.on(g)&&!active(s,"eager_cd",t))arm(s,"eager",t,60);
            if(BACKUP.on(g)&&(!s.contains("batch_backup_stow")||t-s.getLong("batch_backup_stow")>=60))
                arm(s,"backup",t,BACKUP.value(g,40,50));
            if(ENVY.on(g)&&s.contains("batch_envy_units")){
                // Units are tenths of a percent. Round once on ready, not once per kill.
                int cap=cap(g);
                SharedPerkEffects.refill(g,(cap*s.getInt("batch_envy_units")+999)/1000,cap*3);
                s.remove("batch_envy_units");
            }
        }
        if(DEVOURER.on(g)&&s.contains("batch_remnants")){
            var drops=s.getList("batch_remnants",net.minecraft.nbt.Tag.TAG_COMPOUND);
            for(int i=drops.size()-1;i>=0;i--){
                var drop=drops.getCompound(i);
                if(t>=drop.getLong("end")||!p.level().dimension().location().toString().equals(drop.getString("world"))){
                    drops.remove(i);continue;
                }
                var point=new Vec3(drop.getDouble("x"),drop.getDouble("y"),drop.getDouble("z"));
                if(!held||p.distanceToSqr(point)>16||!MeleeCombat.visible(p,p.getEyePosition(),point))continue;
                drops.remove(i);
                arm(s,"devourer",t,140);
                SharedPerkEffects.refill(g,Math.max(1,cap(g)/3),cap(g));
            }
            if(drops.isEmpty()){s.remove("batch_remnants");s.remove("batch_r_remnant");}
        }
        if(CHAOS.on(g))chaos(p,g,s,t,held);
        if(EAGER.on(g)){
            s.remove("batch_eager_lunge");
            if(s.contains("batch_r_eager")&&(!held||!active(s,"eager",t))){
                s.putLong("batch_r_eager_cd",Math.min(t,s.getLong("batch_r_eager"))+60);
                s.remove("batch_r_eager");
            }
        }
        if(!held){
            s.remove("batch_r_punch");
            if(prior){
                if(BACKUP.on(g))s.putLong("batch_backup_stow",t);
                s.remove("batch_sprint_start");
                s.remove("batch_ace_rounds");s.remove("batch_ace_shot");s.remove("batch_r_ace_ready");
                s.remove("batch_lucky_ready");
                for(var key:RESET_FIELDS)s.remove(key);
            }
            return;
        }
        if(FIELD.on(g))s.putBoolean("batch_field",p.isCrouching());
        if(AIR_TRIGGER.on(g)){s.putBoolean("batch_air",!p.onGround());s.putBoolean("batch_more_air",AIR_TRIGGER.rank(g)==2);}
        if(PACK.on(g))s.putBoolean("batch_allies",allyNear(p));
        if(DANGER.on(g)){
            if(p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(15),
                e->MeleeCombat.enemy(p,e)&&p.distanceToSqr(e)<=225).size()>=3)arm(s,"danger",t,70);
            s.putBoolean("batch_danger",active(s,"danger",t));
        }
        if(FRAGILE.on(g)){
            float f=SourceExpandedPerks.runtime.shieldFraction(p);
            if(f<=0){s.putBoolean("batch_broken",true);s.remove("batch_full");}
            if(f<.999)s.remove("batch_full");
            else if(s.getBoolean("batch_broken")){
                if(!s.contains("batch_full"))s.putLong("batch_full",t);
                if(t-s.getLong("batch_full")>=FRAGILE.value(g,20,10))s.remove("batch_broken");
            }
        }
        if(CONSTRUCT.on(g)&&(StasisPassives.armor(p)>0||SourceExpandedPerks.runtime.overshielded(p)))arm(s,"construct",t,CONSTRUCT.value(g,60,80));
        if(LIGHT_TOUCH.on(g))s.putBoolean("batch_light",s.getBoolean("batch_x_amplified")||VoidPassives.devouring(p)||SolarPassives.radiantMultiplier(p)>1);
        if(EDDY.on(g)){
            if(p.isSprinting()){
                if(!s.contains("batch_sprint_start"))s.putLong("batch_sprint_start",t);
                if(t-s.getLong("batch_sprint_start")>=30||active(s,"eddy",t))arm(s,"eddy",t,EDDY.value(g,60,80));
            }else s.remove("batch_sprint_start");
            if(s.getBoolean("batch_x_amplified")&&!active(s,"eddy",t))arm(s,"eddy",t,1);
        }
        if(WITHERING.on(g)){
            if(!ads){s.remove("batch_focus");s.remove("batch_ready_weaken");}
            else if(!s.contains("batch_focus"))s.putLong("batch_focus",t);
            else if(t-s.getLong("batch_focus")>=WITHERING.value(g,30,25))s.putBoolean("batch_ready_weaken",true);
        }
        if(WHIRLWIND.on(g)||COUNTER.on(g)||FLASH.on(g)){
            boolean guarding=SourceSwordCombat.guarding(p);
            if(guarding&&!s.getBoolean("batch_guard"))arm(s,"guard",t,10);
            s.putBoolean("batch_guard",guarding);
            if(guarding)s.remove("batch_r_whirl");
        }
        if(LIGHTNING.on(g)){
            boolean firing=SourceExpandedPerks.runtime.triggerHeld(p);
            if(!firing)s.remove("batch_firing");else if(!s.contains("batch_firing"))s.putLong("batch_firing",t);
        }
        if(SUPERCONDUCTOR.on(g)&&p.getPersistentData().getLong("d2_x_conductor")>t)arm(s,"arc",t,2);

    }
    private static void chaos(ServerPlayer p,ItemStack g,CompoundTag s,long t,boolean held){
        var tag=p.getPersistentData();
        long last=tag.getLong("d2_perk_combat_last");
        if(tag.contains("d2_perk_combat_last")&&last<=t&&t-last<=100){
            if(!s.contains("batch_combat")||last-s.getLong("batch_chaos_last")>100)s.putLong("batch_combat",last);
            s.putLong("batch_chaos_last",last);
            int tier=(int)Math.min(2,(t-s.getLong("batch_combat"))/CHAOS.value(g,240,230));
            if(tier>0){
                if(tier>s.getInt("batch_chaos"))arm(s,"chaos",t,140);
                s.putInt("batch_chaos",Math.max(tier,s.getInt("batch_chaos")));
                s.putLong("batch_r_chaos",Math.max(s.getLong("batch_r_chaos"),last+140));
            }
        }else s.remove("batch_combat");
        if(!active(s,"chaos",t))s.remove("batch_chaos");
        // 200 source HP = the MC guardian's full life. Bank one tick per held
        // tick and pay out at 5 HP/s, including a partially banked stow.
        int bank=s.getInt("batch_chaos_bank"),pay=s.getInt("batch_chaos_pay");
        if(s.getInt("batch_chaos")==2&&held)bank++;
        if(bank>=140||!held){pay+=bank;bank=0;}
        if(s.getInt("batch_chaos")<2)bank=0;
        if(pay>0){p.heal(p.getMaxHealth()/800f);pay--;}
        if(bank>0)s.putInt("batch_chaos_bank",bank);else s.remove("batch_chaos_bank");
        if(pay>0)s.putInt("batch_chaos_pay",pay);else s.remove("batch_chaos_pay");
    }
    static double stat(ItemStack g,CompoundTag s,long t,String key){
        boolean handle="943549884".equals(key),reload="4188031367".equals(key),stab="155624089".equals(key),
            range="1240592695".equals(key),aim="1345609583".equals(key);
        double v=0;
        if("2714457168".equals(key))return stacks(s,"air_assault",t)*AIR_ASSAULT.value(g,30,32);
        if((handle||reload)&&active(s,"problem_solver",t)&&Origin.level(g,Origin.SOLVER)>0)v+=50;
        if(handle&&highExplosive(g))v-=5;
        if(aim||range)v+=4*stacks(s,"cranial",t);
        if(stab||reload){
            int fluid=s.getInt("batch_fluid");
            if(fluid>0)v+=fluid==2?25:20;
            if(active(s,"orbit",t))v+=Origin.level(g,Origin.ORBIT)==2?30:20;
        }
        if(reload&&active(s,"vent",t))v+=Origin.level(g,Origin.AIR_COOL)==2?35:30;
        if(handle&&s.getInt("batch_cold_ads")>0)v+=s.getInt("batch_cold_ads")==2?30:25;
        if(handle||reload||stab||range){
            if(active(s,"stats",t))v+=range?10:stab?10:30;
        }
        if(handle||reload){
            if(active(s,"barrel",t)&&s.getInt("batch_barrel")>0)v+=BARREL.value(g,35,40);
            if(active(s,"eddy",t))v+=reload?(s.getBoolean("batch_x_amplified")?60:20):35;
            if(s.getBoolean("batch_light"))v+=LIGHT_TOUCH.value(g,30,40);
            if(s.getBoolean("batch_allies"))v+=35;
        }
        if(handle){
            if(active(s,"steady",t))v+=s.getInt("batch_steady");
            if(active(s,"backup",t))v+=100;
            if(QUICKDRAW.on(g)&&active(s,"quick",t))v+=100;
        }
        if(reload){
            if(active(s,"star",t))v+=40;
            if(s.getBoolean("batch_air"))v+=AIR_TRIGGER.value(g,30,35);
            v+=HOWL.value(g,0,5);
            if(s.getBoolean("batch_field"))v+=50;
            if(active(s,"gambit",t))v+=100;
            if(COMPULSIVE.on(g)&&ammo(g)*2>cap(g))v+=50;
            v+=IMPULSE.value(g,30,35);
        }
        if(range){
            if(FRAGILE.on(g)&&!s.getBoolean("batch_broken"))v+=20;
            if(active(s,"adagio",t))v+=10;
            v+=5*stacks(s,"recursion",t);
            if(s.getInt("batch_howl")>0||s.getBoolean("batch_howl_shot"))v+=20;
        }
        if(stab||aim){
            if(active(s,"construct",t))v+=15;
            if(stab)v+=8*stacks(s,"recursion",t);
            if(aim){if(active(s,"heart",t))v+=10;if(s.getBoolean("batch_air"))v-=20;}
        }
        return v;
    }
    static float accuracy(CompoundTag s,long t){
        return (s.getBoolean("batch_air")?(s.getBoolean("batch_more_air")?.8f:.85f):1)*(1-.0125f*stacks(s,"recursion",t))*(1-.06f*lightning(s,t));
    }
    private static int lightning(CompoundTag s,long t){return s.contains("batch_firing")?(int)Math.clamp((t-s.getLong("batch_firing"))/12,0,3):0;}
    static float interval(CompoundTag s,long t){
        // MC interval multiplier. The source only specifies increased RPM after a final blow.
        return (active(s,"aggressive_frame",t)?.8f:1)*(active(s,"adagio",t)?1.2f:1)*(active(s,"desperado",t)?.70f:1)
            /(1+.12f*stacks(s,"onslaught",t)+.1f*lightning(s,t));
    }
    static float charge(CompoundTag s,long t){
        return (active(s,"adagio",t)?1.2f:1)*(active(s,"control",t)?.9f:1)
            *(active(s,"backup",t)?.7f:1)*(active(s,"tempo",t)?.75f:1)*(active(s,"gambit",t)?.4f:1);
    }
    static float time(ItemStack gun,CompoundTag s,String action,long t){
        boolean swap=action.equals("draw")||action.equals("put_away"),reload=action.equals("reload");
        float scale=1;
        // Legacy guns without native stat curves need a timing response, not a second curve bonus.
        if((reload||swap||action.equals("aim"))&&active(s,"problem_solver",t)
                &&Origin.level(gun,Origin.SOLVER)>0&&GunDataAccess.gunData(gun).map(d->d.getNativePerkStats()==null).orElse(false))
            scale*=reload?.75f:.80f;
        if(reload&&COMPULSIVE.on(gun)&&ammo(gun)*2>cap(gun))scale*=.95f;
        if(reload&&s.getBoolean("batch_air"))scale*=.8f;
        if((reload||swap)&&s.getBoolean("batch_field"))scale*=.8f;
        if((reload||swap||action.equals("aim"))&&active(s,"eddy",t))scale*=.95f;
        if(action.equals("aim")&&s.getBoolean("batch_light"))scale*=.8f;
        if(action.equals("draw")&&active(s,"quick",t))scale*=.6f;
        return scale;
    }
    // The compressed round belongs to the loaded magazine, not a transient
    // player buff. Switching weapons must neither delete nor copy the charge.
    private static final String HONED="d2_honed_rounds";
    public static boolean honedLoaded(ItemStack g){
        return g.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).contains(HONED);
    }
    public static boolean honeRequested(LivingEntity owner,ItemStack gun,int rounds){
        return rounds>1&&owner.isShiftKeyDown()&&!honedLoaded(gun)
                &&SharedPerkEffects.has(gun,"",1070100196L)&&GunDataAccess.hasNativeMagazineCompletion(gun);
    }
    public static boolean honeFeed(ItemStack gun,int ammo){
        if(ammo<2||honedLoaded(gun)||!SharedPerkEffects.has(gun,"",1070100196L))return false;
        int consumed=Math.min(4,ammo);
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                gun,tag->tag.putInt(HONED,consumed));
        gun.set(ModDataComponents.GUN_AMMO.get(),ammo-consumed+1);
        return true;
    }
    static void fired(ServerPlayer p,ItemStack g,CompoundTag s,long t){
        if(EAGER.on(g)){
            s.remove("batch_eager_lunge");
            if(active(s,"eager",t)){
                s.putFloat("batch_eager_lunge",(EAGER.rank(g)==2?2f:1.8f)*(p.onGround()?1:.8f));
                s.remove("batch_r_eager");
                arm(s,"eager_cd",t,60);
            }
        }
        if(active(s,"backup",t)&&SharedPerkEffects.type(g)==WeaponType.LINEAR_FUSION_RIFLE)
            arm(s,"backup",t,BACKUP.value(g,40,50));
        s.remove("batch_honed_shot");
        if(honedLoaded(g)){
            int count=g.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag().getInt(HONED);
            if(count>=2&&count<=4&&SharedPerkEffects.has(g,"",1070100196L))s.putInt("batch_honed_shot",count);
            net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    g,tag->tag.remove(HONED));
        }
        int ace=s.getInt("batch_ace_rounds");
        if(ace>0){s.putInt("batch_ace_rounds",ace-1);s.putBoolean("batch_ace_shot",true);}
        else s.remove("batch_ace_shot");
        int stacks=s.getInt("batch_explosive_light");
        if(stacks>0){
            s.putInt("batch_explosive_light",stacks-1);s.putBoolean("batch_light_shot",true);
        }else s.remove("batch_light_shot");
        int loyal=Origin.level(g,Origin.LOYALTY);
        if(loyal>0)s.putInt("batch_hot_shot",HeatWeapons.isHeat(g)&&HeatWeapons.state(g).heat()>=.7f?loyal:0);
        boolean aim=s.getBoolean("aim");
        if(SharedPerkEffects.type(g)==WeaponType.ROCKET_LAUNCHER){
            boolean pack=PACK.on(g);
            if(pack)for(var ally:p.serverLevel().players()){
                if(ally==p||!ally.isAlive()||ally.isSpectator()||p.distanceToSqr(ally)>225)continue;
                if(p.isAlliedTo(ally)||!p.canHarmPlayer(ally)||!p.getServer().isPvpAllowed())
                    ally.getPersistentData().putLong("d2_x_pack",t+200);
            }
            s.putBoolean("batch_pack_shot",pack||p.getPersistentData().getLong("d2_x_pack")>t
                    &&RarityDamageConversion.rarity(g)!=Rarity.EXOTIC);
        }
        if(WITHERING.on(g)){
            s.putBoolean("batch_wilt",aim&&s.getBoolean("batch_ready_weaken"));
            s.remove("batch_ready_weaken");s.putLong("batch_focus",t);
        }
        if(BARREL.on(g)||HOWL.on(g)||STICKY.on(g)){
            consumeShot(s,"batch_barrel","batch_barrel_shot");
            consumeShot(s,"batch_howl","batch_howl_shot");
            consumeShot(s,"batch_sticky","batch_sticky_shot");
        }
        if(TRIBUTE.on(g)&&s.getInt("batch_bank")>0){
            s.putInt("batch_tribute",s.getInt("batch_bank"));s.remove("batch_bank");
            arm(s,"tribute",t,TRIBUTE.value(g,100,130));
        }
    }
    static float damage(ShotContext shot,LivingEntity enemy,boolean crit,boolean secondary){
        var g=shot.weaponSnapshot();var s=state(g);long t=s.getLong("batch_x_now");
        float mult=1;
        if(!secondary){
            int honed=s.getInt("batch_honed_shot");
            if(honed>=2)mult*=1+(honed-1)*(crit?1f:.7f);
            if(crit&&whiteNail(g))mult*=1.25f;
            if(!(enemy instanceof Player))mult*=1+.04f*stacks(s,"cranial",t);
            if(s.getBoolean("batch_ace_shot"))mult*=enemy instanceof Player?1.15f:1.3f;
        }
        if(active(s,"bait",t))mult*=1.3f;
        if(active(s,"blade",t)&&BLADE_LOGIC.on(g)&&s.hasUUID("batch_blade_owner")&&shot.shooterId().equals(s.getUUID("batch_blade_owner"))){
            float bonus=switch(s.getInt("batch_tier")){case 1->.15f;case 2->.25f;case 3->.35f;case 4->.50f;default->0;};
            mult*=1+(enemy instanceof Player?Math.min(.15f,bonus):bonus);
        }
        if(active(s,"adagio",t))mult*=SharedPerkEffects.type(g)==WeaponType.HAND_CANNON?1.27f:1.3f;
        if(active(s,"backup",t))mult*=.8f;
        if(active(s,"star",t))mult*=1.15f;
        if(active(s,"counter",t))mult*=1.5f;
        if(active(s,"control",t))mult*=1.2f;
        if(active(s,"opposite",t))mult*=1.2f;
        if(active(s,"tribute",t))mult*=1+.08f*s.getInt("batch_tribute");
        if(active(s,"multi",t))mult*=1.40f;
        if(active(s,"chaos",t))mult*=s.getInt("batch_chaos")==2?1.35f:1.2f;
        mult*=1+.03f*stacks(s,"whirl",t);
        if(!secondary){
            if(crit&&active(s,"heart",t))mult*=1.1f;
            if(s.getBoolean("batch_howl_shot"))mult*=1.5f;
            if(s.getBoolean("batch_barrel_shot")&&active(s,"barrel",t))mult*=1.5f;
            if(active(s,"arc",t))mult*=1.1f;
            if(PARASITISM.on(g))mult*=1+.06f*RollWorld.nanites(enemy);
        }
        return mult;
    }
    static void armSlice(ItemStack gun,CompoundTag s,long t,int remaining){
        arm(s,"slice",t,SLICE.value(gun,160,180));
        s.putInt("batch_slice_count",remaining);
    }
    private static boolean solverTarget(LivingEntity target){
        if(target instanceof Player||target.isSpectator())return false;
        var rank=EnemyAttachmentTypes.getRank(target);
        if(rank==EnemyRank.ULTRA||rank==EnemyRank.BOSS)return true;
        if(target instanceof com.atlanticpho.destiny2mod.enemy.fallen.FallenUnitEntity fallen)
            return switch(fallen.kind){
                case BARRIER_SERVITOR,OVERLOAD_CAPTAIN,OVERLOAD_CAPTAIN_ELITE,OVERLOAD_CAPTAIN_MINIBOSS,OVERLOAD_CAPTAIN_BOSS->true;
                default->false;
            };
        return target instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity cabal&&switch(cabal.profile.kind()){
            case BARRIER_COLOSSUS,UNSTOPPABLE_INCENDIOR->true;
            default->false;
        };
    }
    // Three independently expiring targets per physical roll. A successful
    // state transition rebuilds the entire table (80C30600 / 80C30B9F).
    private static void solverHit(ServerPlayer p,ItemStack g,CompoundTag s,LivingEntity target,long t,int rank){
        WeaponType type=SharedPerkEffects.type(g);
        int required=switch(type){
            case AUTO_RIFLE->12;
            case PULSE_RIFLE->11;
            case SMG->14;
            case SCOUT_RIFLE,HAND_CANNON->6;
            case SIDEARM->8; // MC single-shot row
            default->3;
        };
        int window=required>3||type==WeaponType.SHOTGUN?60:100;
        if(!s.hasUUID("batch_solver_owner")||!p.getUUID().equals(s.getUUID("batch_solver_owner"))){
            s.remove("batch_solver_records");s.putUUID("batch_solver_owner",p.getUUID());
        }
        var rows=s.getList("batch_solver_records",net.minecraft.nbt.Tag.TAG_COMPOUND);
        CompoundTag row=null;
        int oldest=0;
        for(int i=rows.size()-1;i>=0;--i){
            var candidate=rows.getCompound(i);
            long last=candidate.getLong("last");
            if(last>t||t-last>window)rows.remove(i);
            else if(target.getUUID().equals(candidate.getUUID("id")))row=candidate;
        }
        if(row==null){
            if(rows.size()>=3){
                for(int i=1;i<rows.size();i++)if(rows.getCompound(i).getLong("last")<rows.getCompound(oldest).getLong("last"))oldest=i;
                rows.remove(oldest);
            }
            row=new CompoundTag();row.putUUID("id",target.getUUID());rows.add(row);
        }
        int hits=row.getInt("hits")+1;
        if(hits>=required){
            RollWorld.exhaust(target,t);
            arm(s,"problem_solver",t,rank==2?250:200);
            s.remove("batch_solver_records");
        }else{
            row.putLong("last",t);row.putInt("hits",hits);s.put("batch_solver_records",rows);
        }
    }
    static void hit(ServerPlayer p,ItemStack g,CompoundTag s,CompoundTag f,ShotContext shot,LivingEntity target,
                    boolean precision,long t,int part,ShotContext.Impact definition){
        int solver=Origin.level(g,Origin.SOLVER);
        if(solver>0&&Origin.level(shot.weaponSnapshot(),Origin.SOLVER)==solver&&solverTarget(target)
                &&target.level()==p.level()&&!p.isAlliedTo(target)&&!target.isAlliedTo(p)
                &&shot.projectile().creditSolverGroup(t,new ShotContext.Contact(target.getUUID(),part,definition)))
            solverHit(p,g,s,target,t,solver);
        long round=f.getLong("batch_x_shot");
        if(SPECIAL_EDGE.on(g)&&f.getBoolean("batch_x_light_sword")&&shot.projectile().creditHarvest())
            harvest(p,g,s,t);
        if(HEADSEEKER.on(g)&&!precision)arm(s,"heart",t,12);
        // A piercing shot only advances the precision streak once.
        if((cranial(g)||whiteNail(g))&&(!s.contains("batch_precision_round")||s.getLong("batch_precision_round")!=round)){
            s.putLong("batch_precision_round",round);
            if(!precision){s.remove("batch_r_cranial");s.remove("batch_r_white_nail");}
            else if(whiteNail(g)){
                if(add(s,"white_nail",t,1,3,50)==3){
                    s.remove("batch_r_white_nail");
                    SharedPerkEffects.refill(g,cap(g),cap(g));
                }
            }else{
                int count=add(s,"cranial",t,1,5,80);
                if(count>=2&&ammo(g)<cap(g))SharedPerkEffects.refill(g,1,cap(g));
            }
        }
        if(precision){
            if(TEMPO.on(g))arm(s,"tempo",t,TEMPO.value(g,60,80));
            if((s.getBoolean("batch_lucky_ready")||active(s,"luck",t))
                    &&(!s.contains("batch_last_lucky")||s.getLong("batch_last_lucky")!=round)){
                if(s.getBoolean("batch_lucky_ready")){
                    s.remove("batch_lucky_ready");
                    arm(s,"luck",t,140);
                }
                SharedPerkEffects.refill(g,1,cap(g));s.putLong("batch_last_lucky",round);
            }
            if(!f.getBoolean("aim")&&GAMBIT.on(g)&&(!s.contains("batch_gambit_shot")||s.getLong("batch_gambit_shot")!=round)){
                s.putLong("batch_gambit_shot",round);
                int duration=active(s,"gambit",t)?(int)Math.min(160,s.getLong("batch_r_gambit")-t+80):GAMBIT.value(g,80,100);
                arm(s,"gambit",t,duration);
            }
        }
        if(STATS_FOR_ALL.on(g)&&!active(s,"stats",t)){
            if(!active(s,"three",t)){s.remove("batch_a");s.remove("batch_b");arm(s,"three",t,60);}
            var id=target.getUUID();
            if(!s.hasUUID("batch_a"))s.putUUID("batch_a",id);
            else if(!id.equals(s.getUUID("batch_a"))){
                if(!s.hasUUID("batch_b"))s.putUUID("batch_b",id);
                else if(!id.equals(s.getUUID("batch_b")))arm(s,"stats",t,STATS_FOR_ALL.value(g,200,220));
            }
        }
        if(target.isAlive()&&active(s,"slice",t)&&s.getInt("batch_slice_count")>0
                &&!RollWorld.severed(target)){
            RollWorld.sever(target,t);
            int left=s.getInt("batch_slice_count")-1;
            if(left==0){
                s.remove("batch_slice_count");
                s.remove("batch_r_slice");
            }else armSlice(g,s,t,left);
        }
        if(f.getBoolean("batch_wilt")&&s.getLong("batch_wilt_used")!=round){
            s.putLong("batch_wilt_used",round);SkillElementCombat.weaken(p,target,ArmorStat.WEAPONS,100);
        }
        if(active(s,"blind",t)){
            s.remove("batch_r_blind");
            RollWorld.blast(p,shot,target,DISORIENT.rank(g)==2);
        }
        if(ONE_TWO.on(g)||CONTROLLED.on(g)){
            var data=GunDataAccess.gunData(g).orElseThrow();
            int expected=data.getTimedVolley()!=null?data.getTimedVolley().projectileCount:Math.max(1,data.getBulletData().getBulletAmount());
            // A piercing projectile can hurt multiple entities but contributes at most once.
            int n=shot.projectile().registerHit(target.getUUID(),ONE_TWO.on(g));
            if(CONTROLLED.on(g)&&expected>1&&n==expected)arm(s,"control",t,CONTROLLED.value(g,40,50));
            // Only the pellets on this target count. A stray pellet may land first.
            int required=ONE_TWO.rank(g)==2?(expected*10+11)/12:expected;
            if(ONE_TWO.on(g)&&shot.isHeldBy(p)&&expected>1&&n==required)
                arm(s,"punch",t,60);
        }
        if(WHIRLWIND.on(g)&&!SourceSwordCombat.guarding(p))add(s,"whirl",t,1,10,WHIRLWIND.value(g,60,80));
        if(LIGHTNING.on(g)&&!active(s,"strike",t)&&add(s,"continuous",t,1,6,30)>=6){
            s.remove("batch_r_continuous");arm(s,"strike",t,12);RollWorld.strike(p,shot,target);
        }
        if(SUPERCONDUCTOR.on(g)&&active(f,"arc",t)&&p.getRandom().nextFloat()<.3f){
            RollWorld.chain(p,shot,target);int rounds=ammo(g);if(rounds<cap(g))g.set(ModDataComponents.GUN_AMMO.get(),rounds+1);
        }
        if(PARASITISM.on(g)&&target.isAlive()&&shot.projectile().creditRapidHit()){
            int n=add(s,"rapid_nanites",t,1,12,20);
            if(n==12){
                s.remove("batch_n_rapid_nanites");
                RollWorld.attach(p,shot,target,2+p.getRandom().nextInt(2),t);
            }
        }
        RollWorld.contact(p,shot,target,precision,t);
    }
    private static void harvest(ServerPlayer p,ItemStack g,CompoundTag s,long now){
        if(add(s,"edge",now,1,3,SPECIAL_EDGE.value(g,30,40))<3)return;
        s.remove("batch_r_edge");
        var weapons=AmmoEconomy.carriedWeapons(p);
        long special=weapons.stream().filter(item->GunDataAccess.ammoType(item)==AmmoType.SPECIAL).count();
        for(var item:weapons)if(GunDataAccess.ammoType(item)==AmmoType.SPECIAL)
            AmmoEconomy.addReserve(item,(int)Math.ceil(AmmoEconomy.cap(item)*(special>=2?.025:.05)));
    }
    static void crossHit(ServerPlayer p,ShotContext shot,long t){
        // Each copy owns its own progress. Expiration is measured from the last
        // damage instance, not the first hit by each slot. Never bank while active.
        String id=shot.weaponId();if(id.isEmpty())return;
        var inv=p.getInventory();
        if(!BAIT.on(inv.getItem(0))&&!BAIT.on(inv.getItem(1))&&!BAIT.on(inv.getItem(2)))return;
        String first=inv.getItem(0).getItem() instanceof GunItem?ShotContext.weaponId(inv.getItem(0)):"";
        String second=inv.getItem(1).getItem() instanceof GunItem?ShotContext.weaponId(inv.getItem(1)):"";
        String third=inv.getItem(2).getItem() instanceof GunItem?ShotContext.weaponId(inv.getItem(2)):"";
        if(!first.equals(id)&&!second.equals(id)&&!third.equals(id))return;
        for(int i=0;i<3;i++){
            var gun=inv.getItem(i);
            if(!BAIT.on(gun))continue;
            var s=SourcePerkEffects.selected(gun);
            if(active(s,"bait",t))continue;
            var seen=active(s,"bait_window",t)?s.getCompound("batch_bait_hits"):new CompoundTag();
            for(var keys=seen.getAllKeys().iterator();keys.hasNext();){
                var key=keys.next();
                if(!key.equals(first)&&!key.equals(second)&&!key.equals(third))keys.remove();
            }
            seen.putBoolean(id,true);
            if(seen.size()==3){
                arm(s,"bait",t,BAIT.value(gun,200,220));
                s.remove("batch_bait_hits");s.remove("batch_r_bait_window");
            }else{
                s.put("batch_bait_hits",seen);arm(s,"bait_window",t,140);
            }
            save(gun,s);
        }
    }
    static void kill(ServerPlayer p,ItemStack g,CompoundTag s,ShotContext shot,LivingEntity dead,boolean crit,long t){
        if(SharedPerkEffects.has(g,"",647617635L))arm(s,"ace_ready",t,100);
        if(SharedPerkEffects.has(g,"",4148158229L)&&!active(s,"strike",t)){
            arm(s,"strike",t,12);RollWorld.strike(p,shot,dead);
        }
        if(AIR_ASSAULT.on(g))add(s,"air_assault",t,p.onGround()?1:2,2,100);
        int feather=Origin.level(g,Origin.FEATHER);
        if(feather>0)arm(s,"feather",t,100);
        int rank=Origin.level(g,Origin.INDOMITABLE);
        if(rank>0)SourceExpandedPerks.branchEnergy(p,rank==2?.03:.025);
        var data=g.get(ModDataComponents.WEAPON_PERK_DATA.get());
        boolean aggressive=data!=null&&TraitEffects.sourceSlot(data.archetype(),3983457027L);
        int determination=Origin.level(g,Origin.DETERMINATION);
        if((aggressive||determination>0||BLADE_LOGIC.on(g))&&dead!=p&&!p.isAlliedTo(dead)
                &&!dead.getPersistentData().getBoolean("D2RangeTarget")&&!dead.getTags().contains("D2RangeTarget")
                &&(!(dead instanceof Player other)||p.canHarmPlayer(other))
                &&shot.projectile().creditRollFinalBlow(dead.getUUID())){
            if(aggressive)arm(s,"aggressive_frame",t,100);
            if(determination>0&&Origin.level(shot.weaponSnapshot(),Origin.DETERMINATION)==determination){
                var tag=p.getPersistentData();
                if(tag.getLong("d2_x_vanguard_window")>t){
                    int stacks=tag.getLong("d2_x_vanguard_until")>t?tag.getInt("d2_x_vanguard_stacks"):0;
                    tag.putInt("d2_x_vanguard_stacks",Math.min(3,stacks+1));
                    tag.putLong("d2_x_vanguard_until",t+(determination==2?240:200));
                }
            }
            if(BLADE_LOGIC.on(g)){
                int tier=dead instanceof Player other?(other.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0?3:2)
                    :switch(EnemyAttachmentTypes.getRank(dead)){case MINOR->1;case MAJOR->2;case ULTRA->3;case BOSS->4;};
                if(active(s,"blade",t)&&s.hasUUID("batch_blade_owner")&&p.getUUID().equals(s.getUUID("batch_blade_owner")))
                    tier=Math.max(tier,Math.clamp(s.getInt("batch_tier"),1,4));
                int duration=switch(tier){case 2->150;case 3->210;case 4->310;default->110;};
                s.putUUID("batch_blade_owner",p.getUUID());s.putInt("batch_tier",tier);
                arm(s,"blade",t,duration+BLADE_LOGIC.value(g,0,20));
            }
        }
        if(ADAGIO.on(g))arm(s,"adagio",t,ADAGIO.value(g,140,160));
        if(ONSLAUGHT.on(g))add(s,"onslaught",t,1,3,ONSLAUGHT.value(g,90,110));
        if(CLOSE_MELEE.on(g)&&near(p,10))SourceExpandedPerks.meleeEnergy(p,CLOSE_MELEE.rank(g)==2?.15:.1);
        if(RECURSION.on(g))add(s,"recursion",t,crit?2:1,4,RECURSION.value(g,140,150));
        if(CONTROLLED.on(g))arm(s,"control",t,CONTROLLED.value(g,40,50));
        if(active(s,"breach",t))SourceExpandedPerks.runtime.overshield(p,BREACH.value(g,20,25),140);
        if(RIMESTEALER.on(g)&&StasisCrystalCombat.frozen(dead))StasisPassives.grantFromWeapon(p,RIMESTEALER.value(g,1,2));
        if(crit&&HEADSTONE.on(g))RollWorld.crystal(p,dead,HEADSTONE.rank(g)==2||
                com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.getRank(dead)!=com.atlanticpho.destiny2mod.difficulty.EnemyRank.MINOR);
        if(crit&&SEVER.on(g)&&!active(s,"rip",t)){
            RollWorld.each(p,dead,5,x->RollWorld.sever(x,t));arm(s,"rip",t,SEVER.value(g,60,40));
        }
        if(TRIBUTE.on(g)){
            if(active(s,"simultaneous",t))s.putInt("batch_bank",Math.min(5,s.getInt("batch_bank")+1));
            arm(s,"simultaneous",t,7);
            if(active(s,"tribute",t))arm(s,"tribute",t,TRIBUTE.value(g,100,130));
        }
        // Kill procs own their windows. Reloading must not consume these chains.
        if(HATCHLING.on(g)){
            int chain=add(s,"hatch_chain",t,1,3,60);
            if(crit||chain>=3){
                s.remove("batch_r_hatch_chain");
                // 80C388D3 group 2 chooses work 2 (0.85) or group 3 (0.15).
                // Group 3 owns both spawns. Draw once per proc, never per child.
                int births=HATCHLING.rank(g)==2&&p.getRandom().nextFloat()>=.85f?2:1;
                for(int i=0;i<births;i++)RenegadesExotics.hatch(p,shot,dead.position());
            }
        }
        if(BLOOM.on(g)){
            if(active(s,"corpsebloom",t))RollWorld.corpsebloom(p,dead,BLOOM.rank(g)==2);
            arm(s,"corpsebloom",t,80);
        }
        if(AMBITIOUS.on(g)){
            // Unspent kills persist on stow. Fifteen special/heavy kills fill
            // the 150% overflow allowance. Do not add the enhanced reload stat twice.
            s.putInt("batch_ambitious",Math.min(15,1+s.getInt("batch_ambitious")));
        }
        if(DESPERADO.on(g)){
            // The interval between kills is distinct from the reload deadline.
            int chain=add(s,"desperado_chain",t,1,3,60);
            if(crit||chain==3)arm(s,"desperado_ready",t,104);
        }
        if(DISORIENT.on(g)||MULTIKILL.on(g)||LUCKY.on(g)||HOWL.on(g)||MICRO_MISSILE.on(g)){
            int kills=add(s,"rapid",t,1,10,80);
            if(crit){
                add(s,"precise",t,1,20,100);
            }
            if(crit&&HOWL.on(g)){
                if(state(shot.weaponSnapshot()).getBoolean("batch_howl_shot"))s.putInt("batch_howl",s.getInt("batch_howl")+1);
                else s.putInt("batch_bank_howl",Math.min(cap(g),s.getInt("batch_bank_howl")+1));
            }
            if(MICRO_MISSILE.on(g)){
                int count=s.getInt("batch_missiles");
                if(count>0){RollWorld.missile(p,shot,dead);count--;}
                if(!active(s,"prime",t)&&(SourceExpandedPerks.runtime.debuffCount(dead)>0||
                        kills>=2&&GunDataAccess.element(g)!=WeaponElement.KINETIC)){
                    count=Math.min(MICRO_MISSILE.value(g,2,3),count+1);arm(s,"prime",t,20);
                }
                s.putInt("batch_missiles",count);
            }
        }
        if(SUPERCONDUCTOR.on(g)&&active(s,"arc",t))p.getPersistentData().putLong("d2_x_conductor",t+100);
        boolean swarm=crit&&PARASITISM.on(g), remnant=DEVOURER.on(g);
        boolean credited=(swarm||remnant)&&shot.projectile().creditPerkKill(dead.getUUID());
        if(credited&&swarm)RollWorld.swarm(p,shot,dead.getBoundingBox().getCenter());
        if(credited&&remnant){
            var drops=s.getList("batch_remnants",net.minecraft.nbt.Tag.TAG_COMPOUND);
            var drop=new CompoundTag();
            drop.putLong("birth",t);drop.putDouble("x",dead.getX());drop.putDouble("y",dead.getY()+.45);drop.putDouble("z",dead.getZ());
            drop.putString("world",dead.level().dimension().location().toString());drop.putLong("end",t+160);
            drops.add(drop);s.put("batch_remnants",drops);arm(s,"remnant",t,160);
        }
    }
    static void crossKill(ServerPlayer p,ShotContext shot,long t){
        ItemStack source=shot.weaponSnapshot();
        for(var g:AmmoEconomy.carriedWeapons(p)){
            int steady=STEADY.rank(source);
            boolean other=!shot.weaponId().equals(ShotContext.weaponId(g));
            if(!other&&steady==0||steady==0&&!ENVY.on(g)&&!PARACAUSAL.on(g))continue;
            var s=SourcePerkEffects.selected(g);
            if(steady>0){arm(s,"steady",t,steady==2?200:160);s.putInt("batch_steady",steady==2?100:80);}
            if(other&&ENVY.on(g)&&p.getMainHandItem()!=g){
                int units=GunDataAccess.ammoType(source)==AmmoType.PRIMARY?100:200;
                if(ENVY.rank(g)==2)units+=25;
                s.putInt("batch_envy_units",Math.min(1000,s.getInt("batch_envy_units")+units));
            }
            if(PARACAUSAL.on(g))opposite(g,s,GunDataAccess.element(source),t);
            save(g,s);
        }
    }
    static void opposite(ItemStack g,CompoundTag s,WeaponElement e,long t){
        if(e!=WeaponElement.KINETIC&&PARACAUSAL.on(g)&&light(e)!=light(GunDataAccess.element(g)))
            arm(s,"opposite",t,PARACAUSAL.value(g,120,140));
    }
    static void reload(ServerPlayer p,ItemStack g,CompoundTag s,long t){
        if(active(s,"ace_ready",t)){
            s.putInt("batch_ace_rounds",Math.min(6,ammo(g)));
            s.remove("batch_r_ace_ready");
        }
        int kills=stacks(s,"rapid",t),precision=stacks(s,"precise",t);
        if(kills>0){
            if(DISORIENT.on(g))arm(s,"blind",t,DISORIENT.value(g,120,140));
            if(MULTIKILL.on(g)){
                // 2305480722/2260261934 are Mega Kill Clip. Kills extend
                // the remaining duration, never the damage multiplier.
                long remaining=Math.max(0,s.getLong("batch_r_multi")-t);
                int duration=MULTIKILL.value(g,60,80)+40*kills;
                arm(s,"multi",t,(int)Math.min(400L,remaining+duration));
                s.remove("batch_multi");
            }
        }
        if(AMBITIOUS.on(g)&&s.contains("batch_ambitious")){
            int perKill=GunDataAccess.ammoType(g)==AmmoType.PRIMARY?20:10;
            int percent=Math.min(150,perKill*s.getInt("batch_ambitious"));
            int bonus=(cap(g)*percent+99)/100;
            SharedPerkEffects.refill(g,bonus,cap(g)+bonus);
            s.remove("batch_ambitious");
        }
        if(CLOWN.on(g)){
            double min=CLOWN.rank(g)==2?.13:.10;
            int bonus=(int)Math.ceil(cap(g)*(min+p.getRandom().nextDouble()*(.5-min)));
            SharedPerkEffects.refill(g,bonus,cap(g)+bonus);
        }
        if(DESPERADO.on(g)&&active(s,"desperado_ready",t)){
            arm(s,"desperado",t,DESPERADO.value(g,120,140));
            s.remove("batch_r_desperado_ready");
            s.remove("batch_r_desperado_chain");
        }
        if(precision>0&&LUCKY.on(g))s.putBoolean("batch_lucky_ready",true);
        if(HOWL.on(g)){s.putInt("batch_howl",s.getInt("batch_bank_howl"));s.remove("batch_bank_howl");}
        s.remove("batch_r_rapid");s.remove("batch_r_precise");
    }
    static void melee(ServerPlayer p,ItemStack g,CompoundTag s,boolean kill,boolean powered,long t){
        if(BARREL.on(g)){arm(s,"barrel",t,BARREL.value(g,100,120));s.putInt("batch_barrel",3);}
        if(GRAVE.on(g)&&(kill||powered))SharedPerkEffects.refill(g,cap(g),cap(g));
    }
    static void guard(ServerPlayer p,ItemStack g,CompoundTag s,long t){
        s.remove("batch_r_whirl");
        if(active(s,"guard",t)&&COUNTER.on(g))arm(s,"counter",t,COUNTER.value(g,40,60));
        if(FLASH.on(g)&&!active(s,"flash",t)){
            arm(s,"flash",t,50);
            RollWorld.flashCounter(p,g,FLASH.value(g,100,120));
        }
    }
    public static void breach(ServerPlayer p){
        for(var g:AmmoEconomy.carriedWeapons(p))if(BREACH.on(g)){
            var s=SourcePerkEffects.selected(g);arm(s,"breach",p.level().getGameTime(),200);save(g,s);
        }
    }
    public static void collected(ServerPlayer p,AmmoType type){
        for(var g:AmmoEconomy.carriedWeapons(p))if(ALL_STAR.on(g)||STICKY.on(g)){
            var s=SourcePerkEffects.selected(g);
            if(ALL_STAR.on(g)){
                SharedPerkEffects.refill(g,cap(g),cap(g));
                arm(s,"star",p.level().getGameTime(),(type==AmmoType.HEAVY?200:120)+ALL_STAR.value(g,0,20));
            }
            if(STICKY.on(g))s.putInt("batch_sticky",1);
            save(g,s);
        }
    }
    static boolean highExplosive(ItemStack gun){return SharedPerkEffects.has(gun,"",332773068L,1478423395L,373417387L);}
    public static float projectileSpeed(ItemStack gun){return (1+.005f*(float)com.atlanticpho.destiny2mod.workshop.WeaponMods.investment(gun,"2523465841"))*(1+IMPULSE.value(gun,30,35)*.01f)*(highExplosive(gun)?.95f:1);}
    public static float reserveScale(ItemStack gun){return (FIELD.on(gun)?1.25f:1)*(BIPOD.on(gun)?1.5f:1);}
    public static void shield(ServerPlayer p,ShotContext shot,LivingEntity victim,boolean matched,boolean broke){
        if(!broke)return;
        var g=shot.weaponSnapshot();
        if(TURNABOUT.on(g)&&(!(victim instanceof Player)||victim.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0))
            SourceExpandedPerks.runtime.overshield(p,30,TURNABOUT.value(g,200,228));
        if(matched&&DISORIENT_SHIELD.on(g))RollWorld.each(p,victim,7,e->MeleeCombat.blind(e,100));
    }
}

