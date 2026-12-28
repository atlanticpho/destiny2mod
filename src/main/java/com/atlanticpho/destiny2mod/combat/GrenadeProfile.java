package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Explicit Minecraft policies. Source frame IDs select an adapter, not extracted physics constants. */
public final class GrenadeProfile {
    public String mode = "impact";
    public double gravity = .04, drag = .99, restitution = .65;
    @SerializedName("remote_release") public boolean remoteRelease;
    @SerializedName("arming_ticks") public int armingTicks = 10;
    @SerializedName("self_damage_scale") public float selfDamageScale = 1;
    @SerializedName("self_knockback") public float selfKnockback = .35f;
    @SerializedName("player_direct_scale") public float playerDirectScale = 1;
    public int projectiles = 1;
    @SerializedName("collision_radius") public float collisionRadius=GrenadeCollision.DEFAULT_RADIUS;
    @SerializedName("spread_degrees") public double spreadDegrees;
    @SerializedName("muzzle_hip") public double[] muzzleHip = {.25,-.2,-1};
    @SerializedName("muzzle_ads") public double[] muzzleAds = {0,-.2,-1};
    @SerializedName("flight_sound") public String flightSound = "";
    @SerializedName("projectile_texture") public String projectileTexture = "";
    @SerializedName("projectile_texture_frames") public String[] projectileTextureFrames = {};
    @SerializedName("impact_sounds") public String[] impactSounds = {};
    public static GrenadeProfile of(ItemStack stack) {
        return GunDataAccess.gunData(stack).map(d->d.getGrenadeProfile()).orElse(null);
    }
    private boolean texturesValid(){
        var single=projectileTexture.isEmpty()?null:net.minecraft.resources.ResourceLocation.tryParse(projectileTexture);
        if(single==null&&!projectileTexture.isEmpty())return false;
        if(single==null){frames=null;return true;}
        if(projectileTextureFrames.length==0){
            frames=new net.minecraft.resources.ResourceLocation[]{single};
            return true;
        }
        var sequence=new net.minecraft.resources.ResourceLocation[projectileTextureFrames.length];
        for(int i=0;i<sequence.length;i++){
            String frame=projectileTextureFrames[i];
            if(frame==null||(sequence[i]=net.minecraft.resources.ResourceLocation.tryParse(frame))==null)return false;
        }
        frames=sequence;
        return true;
    }
    public boolean valid() {
        hip=vector(muzzleHip);ads=vector(muzzleAds);
        return (mode.equals("impact") || mode.equals("bounce")) && Double.isFinite(gravity) && gravity>=0 && gravity<=.2
            && Double.isFinite(drag) && drag>0 && drag<=1 && Double.isFinite(restitution) && restitution>=0 && restitution<=1
            && projectiles>=1 && projectiles<=4 && Double.isFinite(spreadDegrees) && spreadDegrees>=0 && spreadDegrees<=20
            && Float.isFinite(collisionRadius) && collisionRadius>=.05f && collisionRadius<=.75f
            && armingTicks>=0 && armingTicks<=200 && Float.isFinite(selfDamageScale) && selfDamageScale>=0 && selfDamageScale<=1
            && Float.isFinite(selfKnockback) && selfKnockback>=0 && selfKnockback<=2
            && Float.isFinite(playerDirectScale) && playerDirectScale>=0 && playerDirectScale<=1
            && projectileTexture!=null && projectileTextureFrames!=null && projectileTextureFrames.length<=120
            && ProjectileMuzzle.valid(hip) && ProjectileMuzzle.valid(ads) && texturesValid();
    }
    private transient Vec3 hip=new Vec3(.25,-.2,-1),ads=new Vec3(0,-.2,-1);
    private transient net.minecraft.resources.ResourceLocation[] frames;
    public net.minecraft.resources.ResourceLocation texture(long tick){
        return frames==null||frames.length==0?null:frames[Math.floorMod(tick,frames.length)];
    }
    public Vec3 fallback(boolean aim){return aim?ads:hip;}
    private static Vec3 vector(double[] a){return a!=null && a.length==3?new Vec3(a[0],a[1],a[2]):null;}
    public static Vec3 bounce(Vec3 velocity, Vec3 normal, double restitution) {
        return velocity.subtract(normal.scale(2*velocity.dot(normal))).scale(restitution);
    }
}
