package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.GuardianGlideInputPacket;
import net.minecraft.world.phys.Vec3;

/** Ordinary Warlock glide's MC physics binding. Numeric acceleration, drag,
 * cap, fuel and vertical targets retain the existing MC adapter tuning; their
 * D2 physical source is not recovered. Looking alone is never a force input. */
public final class WarlockGlideRules {
    public enum Style { BURST,STRAFE,BALANCED }
    public static boolean accepts(long instance,long start,int duration,long now,GuardianGlideInputPacket input){
        return instance>0&&input.instance()==instance&&input.start()==start&&now>=start&&now<start+duration
            &&input.forward()>=-1&&input.forward()<=1&&input.left()>=-1&&input.left()<=1;
    }
    public static Vec3 initial(Style style,Vec3 momentum){
        if(style==Style.BURST){
            // Preserve the actual entering momentum's complete direction,
            // including descent. No view-pitch launch or zero-speed fallback.
            return momentum.lengthSqr()==0?momentum:momentum.normalize().scale(Math.clamp(momentum.length()*1.7,.45,1.2));
        }
        if(style==Style.BALANCED){
            var horizontal=momentum.multiply(1,0,1);
            return momentum.add(horizontal.normalize().scale(.18));
        }
        return momentum;
    }
    public static double control(Style style){return style==Style.STRAFE?.027:style==Style.BALANCED?.019:.014;}
    public static double cap(Style style){return style==Style.STRAFE?.38:.32;}
    public static Vec3 direction(float yaw,int forward,int left){
        double angle=Math.toRadians(yaw),sin=Math.sin(angle),cos=Math.cos(angle);
        var value=new Vec3(-sin*forward+cos*left,0,cos*forward+sin*left);
        return value.lengthSqr()>1?value.normalize():value;
    }
    public static Vec3 step(Style style,Vec3 momentum,Vec3 entering,long age,float yaw,int forward,int left,double control,double cap){
        var input=direction(yaw,forward,left);
        double hx=momentum.x*.994+input.x*control,hz=momentum.z*.994+input.z*control;
        // The control cap limits new acceleration. A pre-existing burst,
        // sprint or external impulse is not immediately cut to walking speed.
        double inherited=Math.hypot(momentum.x,momentum.z),limit=Math.max(cap,inherited),speed=Math.hypot(hx,hz);
        if(speed>limit){hx*=limit/speed;hz*=limit/speed;}
        double y=Math.max(-.055,momentum.y*.92);
        if(style==Style.BURST&&age<16&&entering.y>0)y=Math.max(y,entering.y*(1-age/32.0));
        return new Vec3(hx,y,hz);
    }
    private WarlockGlideRules(){}
}
