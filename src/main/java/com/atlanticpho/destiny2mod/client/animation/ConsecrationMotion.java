package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample;
import com.atlanticpho.destiny2mod.network.ConsecrationAction;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import static com.atlanticpho.destiny2mod.network.ConsecrationAction.Stage.*;

public final class ConsecrationMotion {
    // The keys are world-specific entities. Values never retain a player, world or clip version.
    private static final Map<Player,ConsecrationAction> live=new WeakHashMap<>();
    public static void receive(ConsecrationAction m){
        var level=Minecraft.getInstance().level;
        if(level==null||!(level.getEntity(m.owner()) instanceof Player p)||!p.getUUID().equals(m.player()))return;
        var old=live.get(p);
        if(old!=null&&old.cast()!=m.cast()&&m.start()<old.start())return;
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.solarMotion(p,m.cast(),m.start(),
                m.stage()==RISE?Long.MAX_VALUE:0,true);
        if(m.stage()==STOP){
            if(old!=null&&old.cast()==m.cast())live.remove(p);
        }else if(old==null||m.start()>=old.start())live.put(p,m);
    }
    public static Sample sample(Player p,float partial){
        var m=live.get(p);
        if(m==null)return null;
        if(!p.isAlive()||p.isSpectator()||p.isRemoved()){live.remove(p);return null;}
        var clip=GuardianMotionClips.get(switch(m.stage()){
            case RISE -> "solar_aspects/80a8abe6";
            case DESCENT -> "solar_aspects/80a8abe4";
            case CONTACT -> "solar_aspects/80a8abea";
            case STOP -> throw new IllegalStateException();
        });
        if(clip==null)return null;
        float age=Math.max(0,p.level().getGameTime()-m.start()+partial);
        if(m.stage()==DESCENT)age=Math.min(age,clip.length());
        else if(age>=clip.length())return null;
        return new Sample(clip,age,1);
    }
    private ConsecrationMotion(){}
}
