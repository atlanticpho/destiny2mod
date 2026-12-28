package com.atlanticpho.destiny2mod.client.animation;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Actual view input across EmoteFacing's temporary render-only zero.
 * This does not change player angles, original controls, or their clocks. */
public final class NativeGuardianViewInput {
    private record Input(Player owner,float pitch0,float pitch1,float yaw0,float yaw1,float body0,float body1,float facing,Input previous) {}
    private static final ThreadLocal<Input> SCOPED=new ThreadLocal<>();
    public static final class Scope implements AutoCloseable {
        private final Input previous;private boolean captured;
        private Scope(Input previous,boolean captured){this.previous=previous;this.captured=captured;}
        @Override public void close(){if(!captured)return;captured=false;if(previous==null)SCOPED.remove();else SCOPED.set(previous);}
    }
    /** Called before the actual EmoteFacing writer changes any view field. */
    public static Scope begin(Player player,float facingYaw){
        var previous=SCOPED.get();var existing=find(player);
        var input=existing==null?new Input(player,player.getViewXRot(0),player.getViewXRot(1),
            player.getViewYRot(0),player.getViewYRot(1),player.yBodyRotO,player.yBodyRot,facingYaw,previous)
            :new Input(player,existing.pitch0(),existing.pitch1(),existing.yaw0(),existing.yaw1(),existing.body0(),existing.body1(),facingYaw,previous);
        SCOPED.set(input);return new Scope(previous,true);
    }
    private static Input find(Player player){for(var input=SCOPED.get();input!=null;input=input.previous())if(input.owner()==player)return input;return null;}
    /** NaN means the current render partial, not a synthetic tick-zero sample. */
    public static float partial(float requested){
        return SourceSwordPoseCache.partial(Float.isFinite(requested)?requested:
            Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
    }
    public static float pitch(Player player,float requested){
        float partial=partial(requested);var input=find(player);
        return input==null?player.getViewXRot(partial):partial==1?input.pitch1():Mth.lerp(partial,input.pitch0(),input.pitch1());
    }
    public static float yaw(Player player,float requested){
        float partial=partial(requested);var input=find(player);
        return input==null?player.getViewYRot(partial):partial==1?input.yaw1():Mth.lerp(partial,input.yaw0(),input.yaw1());
    }
    public static Vec3 view(Player player,float partial){return player.calculateViewVector(pitch(player,partial),yaw(player,partial));}
    /** Outside the scoped render writer, read the actual player directly. */
    public static Vec3 scopedViewOrActual(Player player,float partial){
        return find(player)==null?player.getViewVector(partial):view(player,partial);
    }
    public static float facingYaw(Player player,float requested){
        var input=find(player);return input==null?Mth.rotLerp(partial(requested),player.yRotO,player.getYRot()):input.facing();
    }
    public static float originalBodyYaw(Player player,float requested){
        var input=find(player);float t=partial(requested);
        return input==null?Mth.rotLerp(t,player.yBodyRotO,player.yBodyRot):Mth.rotLerp(t,input.body0(),input.body1());
    }
    public static float bodyYaw(Player player,float requested){
        var input=find(player);return input==null?Mth.rotLerp(partial(requested),player.yBodyRotO,player.yBodyRot):input.facing();
    }
    private NativeGuardianViewInput(){}
}
