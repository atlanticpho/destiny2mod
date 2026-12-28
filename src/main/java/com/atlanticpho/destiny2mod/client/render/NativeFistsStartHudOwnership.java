package com.atlanticpho.destiny2mod.client.render;
import java.util.Map;
import net.minecraft.client.player.LocalPlayer;
/** D860 API delegate into the single all-Fists three-slot source HUD queue. */
final class NativeFistsStartHudOwnership {
    static final int WORK=2;
    private final NativeFistsHudOwnership.Unit unit;
    NativeFistsStartHudOwnership(NativeFistsStartPresentation.Cast cast){unit=new NativeFistsHudOwnership.Unit(cast.owner,cast.identity().cast(),cast.identity().cast(),0x80C3D860,WORK,"MC actual paid D860 startup allocation:"+cast.owner.getUUID(),cast::sourceNow);}
    void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){unit.start(work,clock,elapsed);}
    void end(String reason){unit.end(reason);}
    boolean active(){return unit.active();}
    static Map<Integer,Integer> activeSettings(LocalPlayer actual){return NativeFistsHudOwnership.activeSettings(actual);}
    Map<String,Object> snapshot(){return unit.snapshot();}
}
