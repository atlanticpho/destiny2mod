package com.atlanticpho.destiny2mod.enemy.fallen;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Mob;

/** Persistent appearance goes to late trackers. Impulses are transient and rate limited. */
public final class FallenWard {
    public static final byte ARC=1, VOID=2, SOLAR=3, BARRIER=4, STUN=5, ETHER=6;
    private final Mob owner;
    private final EntityDataAccessor<Byte> state;
    private int lastHit=-20;
    public int flash=-100,burst=-100,opened=-100,recharging=-100;
    public boolean matched;
    public byte broken;

    public FallenWard(Mob owner,EntityDataAccessor<Byte> state){this.owner=owner;this.state=state;}
    public byte active(){return (byte)(owner.getEntityData().get(state)&7);}
    // Keep the late-tracker byte. Five spare bits hold the normalized pool.
    public float vitality(){return ((owner.getEntityData().get(state)&255)>>>3)/31f;}
    public void show(byte type){show(type,0);}
    public void show(byte type,float fraction){
        // Reserve the endpoints for an actually empty or fully charged pool.
        int quantized=fraction<=0?0:fraction>=1?31:Math.clamp(Math.round(fraction*31),1,30);
        byte value=(byte)(type|(quantized<<3));
        if(owner.getEntityData().get(state)!=value)owner.getEntityData().set(state,value);
    }
    // 80E13594 -> 80E1E015 channels 5 and 6. Both read index 3 (shield_vitality).
    // Advance the source mode-2 ramps in simulation time, even outside the frustum.
    private float oldRespawn,respawn,oldSurface,surface;
    public void advance(float fraction){
        oldRespawn=respawn;
        oldSurface=surface;
        if(fraction<=0){
            respawn=surface=0;
            return;
        }
        float live=Math.clamp(fraction*1000000f-1000,0,1);
        float damaged=Math.clamp((1-fraction)*100,0,1);
        respawn=Math.min(live,respawn+.05f);
        surface=Math.clamp(damaged,surface-.15f,surface+.15f);
    }
    public float respawn(float dt){return oldRespawn+(respawn-oldRespawn)*dt;}
    public float surface(float dt){return oldSurface+(surface-oldSurface)*dt;}
    public boolean showing(){return oldSurface>0||surface>0;}
    void open(){owner.level().broadcastEntityEvent(owner,(byte)105);}
    void recharge(){owner.level().broadcastEntityEvent(owner,(byte)106);}
    public float contactYaw;
    void hit(byte type,boolean depleted,boolean match,net.minecraft.world.damagesource.DamageSource source){
        if(depleted||owner.tickCount-lastHit>=4){
            int event=depleted?(match?110:100)+type:100;
            if(!depleted&&type!=BARRIER){
                // Transmit azimuth in the hit event itself. No tracked data or extra packet.
                var from=source.getSourcePosition();
                if(from!=null){
                    double dx=from.x-owner.getX(),dz=from.z-owner.getZ();
                    if(dx*dx+dz*dz>.0001)event=114+Math.floorMod((int)Math.round(Math.atan2(dz,dx)*6/Math.PI),12);
                }
            }
            owner.level().broadcastEntityEvent(owner,(byte)event);
            lastHit=owner.tickCount;
        }
    }
    public boolean event(byte id){
        if(id==100||id>=114&&id<=125){
            flash=owner.tickCount;
            contactYaw=id==100?(owner.getYRot()+90)/360f:(id-114)/12f;
            contactYaw-=(float)Math.floor(contactYaw);
        }
        else if(id==105){opened=owner.tickCount;flash=recharging=-100;}
        else if(id==106)recharging=owner.tickCount;
        else if(id>=101&&id<=104||id>=111&&id<=113){
            oldRespawn=respawn=0;
            burst=owner.tickCount;
            matched=id>=111;
            broken=(byte)(id-(matched?110:100));
            flash=opened=recharging=-100;
        }
        else return false;
        return true;
    }
}