import com.atlanticpho.destiny2mod.ability.WarlockGlideExitRules;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionSequence;
import com.atlanticpho.destiny2mod.client.animation.GuardianGlideOverlayState;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;

/** Actual shipped timing and receiver/overlay lifecycle; does not run a server or render poses. */
public final class WarlockGlideExitChecks {
    private static int checks;
    private static void need(boolean value,String label){if(!value)throw new AssertionError(label);checks++;}
    private static long id(long cast,long publication){return GuardianActionIdentity.of(cast,publication);}
    public static void main(String[] args){
        for(String family:new String[]{"bow","pistol","sidearm","rifle","fusion_rifle","sniper_rifle","rocket_launcher","sword","unarmed","daybreak"}){
            var timing=WarlockGlideExitRules.timing(family);
            need(timing!=null&&Math.abs(timing.sourceTicks()-16.6666667)<.0001&&timing.duration()==17,"16.67 source ticks round up: "+family);
        }
        for(String family:new String[]{"glaive","grenade_launcher","machine_gun","shotgun","smg"}){
            var timing=WarlockGlideExitRules.timing(family);
            need(timing!=null&&Math.abs(timing.sourceTicks()-17.3333333)<.0001&&timing.duration()==18,"17.33 source ticks round up: "+family);
        }
        need(WarlockGlideExitRules.timing("daybreak").source().equals("warlock/daybreak_row_1427"),"Daybreak selects own original exit");
        need(WarlockGlideExitRules.timing("unknown_weapon_family")==null,"no invented exit for absent source context");
        var sequence=new GuardianActionSequence();long glide=id(7,10),exit=id(7,12),cast=id(8,11);
        need(sequence.acceptOwned(38,100,90,100,0,glide),"real original glide accepted");
        need(sequence.acceptOwned(181,110,25,110,38,cast),"independent foreground accepted");
        need(sequence.acceptOwned(39,120,17,120,181,exit),"same glide cast publishes a newer exit while foreground lives");
        need(GuardianActionIdentity.cast(glide)==GuardianActionIdentity.cast(exit)&&GuardianActionIdentity.publication(exit)>GuardianActionIdentity.publication(glide),"exit retains cast and advances publication");
        Object owner=new Object(),world=new Object(),exitMotion=new Object();var overlay=new GuardianGlideOverlayState<Object>();
        need(overlay.cover(owner,world,39,true,120,17,exit,181,cast,exitMotion),"exit covers beneath actual independent full-body skill");
        need(overlay.current(owner,world,120,true)==exitMotion,"actual exit starts without replacing foreground");
        need(!sequence.acceptsOwnedStop(cast,exit),"foreground stop cannot cancel another cast's exit");
        need(overlay.current(owner,world,136,true)==exitMotion,"original finite exit deadline minus one");
        need(overlay.take(owner,world,137,true)==null&&!overlay.present(),"exit deadline cannot restart or extend flight");
        overlay=new GuardianGlideOverlayState<>();need(overlay.cover(owner,world,39,false,120,17,exit,6,cast,exitMotion),"exit supports ordinary independent upper cast");
        overlay.retireStop(exit);need(!overlay.present(),"hard stop retires exact covered exit");
        need(!sequence.acceptsOwnedStop(exit,cast),"covered exit stop preserves actual foreground cast");
        need(!sequence.acceptOwned(38,100,90,121,181,glide),"old glide stage cannot replace newer exit");
        var next=id(9,13);need(sequence.acceptOwned(38,130,90,130,39,next),"new actual glide accepted");
        need(!sequence.acceptsOwnedStop(exit,next),"old exit cleanup cannot stop new glide");
        overlay=new GuardianGlideOverlayState<>();need(overlay.cover(owner,world,39,false,120,17,exit,6,cast,exitMotion),"fresh finite overlay for lifecycle test");
        need(overlay.take(owner,new Object(),125,true)==null&&!overlay.present(),"world change cannot restore exit");
        overlay=new GuardianGlideOverlayState<>();need(overlay.cover(owner,world,39,false,120,17,exit,6,cast,exitMotion),"fresh finite overlay for landing test");
        need(overlay.take(owner,world,125,false)==null&&!overlay.present(),"landing or other ineligible lifecycle cannot retain air exit");
        System.out.println("PASS WarlockGlideExitChecks: "+checks+" actual timing/receiver/overlay assertions; no live server/render claim");
    }
}
