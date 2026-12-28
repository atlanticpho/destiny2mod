package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.workshop.WeaponMods;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Source identities and conditions; coefficients without source curves are MC conversions. */
public final class WeaponModEffects {
    private WeaponModEffects(){}
    private static final net.minecraft.resources.ResourceLocation AIR=net.minecraft.resources.ResourceLocation.parse("destiny2mod:jumpshot");
    static long key(ItemStack gun){var m=WeaponMods.current(gun);return m==null?0:m.hash();}
    // MC-only projection for definitions without a curve for this output. Never stack
    // this coefficient over a selected source curve (including a fixed source input).
    private static float uncurved(ItemStack gun,String stat,String output){
        double value=WeaponMods.investment(gun,stat);
        if(value==0)return 0;
        var data=GunDataAccess.gunData(gun).orElse(null);
        if(data==null)return 0;
        var source=data.getNativePerkStats();
        return source!=null&&source.curves!=null&&source.curves.containsKey(output)?0:(float)value;
    }
    static float assist(ItemStack gun){return 1+.005f*uncurved(gun,"1345609583","aim_assist");}
    static float horizontal(ItemStack gun){return 1-.005f*uncurved(gun,"2715839340","recoil_yaw_max");}
    static float projected(ItemStack gun,String parameter){
        return switch(parameter){
            case "magazine" -> 1+.01f*uncurved(gun,"3871231066","magazine");
            case "range" -> 1+.005f*uncurved(gun,"1240592695","range");
            case "recoil" -> 1-.005f*uncurved(gun,"155624089","recoil");
            default -> 1;
        };
    }
    public static float capacity(ItemStack gun){
        double points=SharedPerkEffects.stat(gun,"925767036");
        return 1+(float)Math.clamp(points,0,100)*.005f;
    }
    static float charge(ItemStack gun,CompoundTag s){
        long id=key(gun);
        if(id==1285109626L)return 1.2f;
        if(id==1285109625L&&s.getBoolean("socket_jump"))return .75f;
        if(id==3779301690L)return .95f;
        String stat=SharedPerkEffects.type(gun)==WeaponType.BOW?"447667954":"2961396640";
        return 1-Math.clamp((float)WeaponMods.investment(gun,stat),0,100)*.005f;
    }
    static float accuracy(ItemStack gun,boolean aim,boolean airborne){
        long id=key(gun);
        float scale=!aim&&id==2268413950L?.6f:!aim&&id==736000386L?.7f:1f;
        scale*=1-(float)WeaponMods.investment(gun,"1591432999")*.005f;
        var stats=GunDataAccess.gunData(gun).map(d->d.getNativePerkStats()).orElse(null);
        if(airborne&&(stats==null||stats.curves==null||!stats.curves.containsKey("airborne")))
            scale*=1-Math.clamp((float)SharedPerkEffects.stat(gun,"2714457168"),0,100)*.005f;
        return scale;
    }
    static float timing(ItemStack gun,CompoundTag data,String action){
        long id=key(gun);
        boolean ready=action.equals("draw"),ads=action.equals("aim");
        float v=1;
        if(ready||ads||action.equals("put_away"))v*=1-.005f*uncurved(gun,"943549884",action);
        if(action.equals("reload")&&GunDataAccess.gunData(gun).map(d->d.getSourceReloadTiming()==null).orElse(false))
            v*=1-.005f*uncurved(gun,"4188031367","reload");
        if(ready||action.equals("put_away")){
            if(id==139132552L)v=.8f;
            if(ready&&id==2268413950L)v=.90f;
        }
        if(ready||ads){
            if((id==890612500L||id==518387148L)&&data.getBoolean("socket_sprint"))v*=id==890612500L?.75f:.825f;
            if(id==1285109625L&&data.getBoolean("socket_jump"))v*=.8f;
        }
        if(id==1285109626L&&(ready||ads||action.equals("put_away")))v*=1.15f;
        return v;
    }
    public static void movement(ServerPlayer p){
        var stat=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if(stat==null)return;
        var gun=p.getMainHandItem();
        boolean on=!p.onGround()&&p.isAlive()&&WeaponMods.active(gun,1285109625L)&&SharedPerkEffects.state(gun).getBoolean("socket_jump");
        if(on&&stat.getModifier(AIR)==null)stat.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(AIR,.35,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else if(!on&&stat.getModifier(AIR)!=null)stat.removeModifier(AIR);
    }
    static void tick(ServerPlayer p,ItemStack gun,CompoundTag s,long t,boolean held){
        long id=key(gun);
        if(id==2483028033L&&!held){
            long last=s.getLong("socket_stowed_tick");
            if(!s.hasUUID("socket_owner")||!p.getUUID().equals(s.getUUID("socket_owner"))
                    ||t<last||t-last>1||!s.contains("socket_holster")){
                s.putUUID("socket_owner",p.getUUID());
                s.putLong("socket_holster",t);s.remove("socket_holster_loaded");
            }
            s.putLong("socket_stowed_tick",t);
            if(!s.getBoolean("socket_holster_loaded")&&t-s.getLong("socket_holster")>=75){
                // The supported launchers fire single rounds. No pending burst remainder.
                int capacity=GunDataAccess.magazineSize(gun);
                if(capacity>0&&!AmmoEconomy.infinite(GunDataAccess.ammoType(gun))
                    &&SharedPerkEffects.refill(gun,capacity,Integer.MAX_VALUE)>0)
                    s.putBoolean("socket_holster_loaded",true);
            }
        }else{
            s.remove("socket_holster_loaded");s.remove("socket_holster");s.remove("socket_stowed_tick");s.remove("socket_owner");
        }
        if(held&&(id==890612500L||id==518387148L)){
            if(p.isSprinting()){
                if(!s.contains("socket_run"))s.putLong("socket_run",t);
                if(t-s.getLong("socket_run")>=30)s.putLong("socket_until",t+30);
            }else s.remove("socket_run");
            s.putBoolean("socket_sprint",t<s.getLong("socket_until"));
        }else {s.remove("socket_sprint");s.remove("socket_run");s.remove("socket_until");}
        if(id==1285109625L){
            if(p.onGround()){
                if(!s.contains("socket_land"))s.putLong("socket_land",t);
                if(t-s.getLong("socket_land")>=5)s.remove("socket_used");
                s.remove("socket_air_until");
            }else{
                s.remove("socket_land");
                if(held&&!s.getBoolean("socket_held")&&!s.getBoolean("socket_used")){
                    s.putLong("socket_air_until",t+60);s.putBoolean("socket_used",true);
                }
            }
            s.putBoolean("socket_held",held);
            s.putBoolean("socket_jump",held&&!p.onGround()&&s.getLong("socket_air_until")>t);
        }else {s.remove("socket_held");s.remove("socket_jump");s.remove("socket_air_until");s.remove("socket_land");s.remove("socket_used");}
    }
    /** Applied once on the server transition into a Champion stun.
     * The heat and enhanced fractions are unverified MC conversions. */
    public static boolean applyStunloader(ItemStack gun){
        long id=key(gun);
        if(id==3550545621L||id==2554933025L)return HeatWeapons.isHeat(gun)&&HeatWeapons.coolPickup(gun,id==2554933025L?.75f:.5f);
        if((id!=1893041875L&&id!=3024601835L)||HeatWeapons.isHeat(gun))return false;
        int cap=GunDataAccess.magazineSize(gun);
        return SharedPerkEffects.refill(gun,(int)Math.ceil(cap*(id==1893041875L?.75:.5)),cap)>0;
    }
    static void kill(ServerPlayer p,ItemStack gun,CompoundTag s,ShotContext shot,LivingEntity victim,long now){
        long id=key(shot.weaponSnapshot());
        if(id==0||id!=key(gun))return;
        if(id==2483028032L){
            if(s.contains("socket_chain")&&now-s.getLong("socket_chain")<=60){
                s.remove("socket_chain");
                com.atlanticpho.destiny2mod.entity.AmmoPickupEntity.personal(p,victim.position(),AmmoType.HEAVY,1.5f);
            }else s.putLong("socket_chain",now);
        }
        if(id!=3820243349L&&id!=3634656993L)return;
        if(now<s.getLong("socket_synergy_until"))return;
        int kills=s.getInt("socket_synergy")+(victim instanceof net.minecraft.world.entity.player.Player?2:1);
        if(kills<(id==3634656993L?10:12)){s.putInt("socket_synergy",kills);return;}
        s.remove("socket_synergy");
        var element=GunDataAccess.element(shot.weaponSnapshot());
        var point=victim.position();
        if(element==WeaponElement.KINETIC)com.atlanticpho.destiny2mod.armor.OrbEvents.spawn(p,point,false);
        else com.atlanticpho.destiny2mod.ability.ArmorModEvents.pickupAt(p,element,point);
        s.putLong("socket_synergy_until",now+switch(element){case ARC->0;case STRAND->240;default->100;});
    }
}
