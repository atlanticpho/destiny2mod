package com.atlanticpho.destiny2mod.client.render;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;

/** Runs production idle entries without constructing Minecraft, resources or GL.
 * Also checks that retained cast tails and pending receipts still demand work.
 * This is dispatch/lifetime evidence, not client or performance acceptance. */
public final class NativeSkillIdleDispatchChecks {
    private static int checks;
    private static final String PREFIX="com.atlanticpho.destiny2mod.client.render.";
    private static void check(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
    private static Object call(Class<?> type,String method,Class<?>[] types,Object... args)throws Exception{
        var entry=type.getDeclaredMethod(method,types);entry.setAccessible(true);
        try{return entry.invoke(null,args);}
        catch(InvocationTargetException e){throw new AssertionError(type.getSimpleName()+"."+method+" entered an idle runtime",e.getCause());}
    }
    @SuppressWarnings("unchecked")
    private static Map<Object,Object> map(Class<?> type,String name)throws Exception{
        var field=type.getDeclaredField(name);field.setAccessible(true);
        return (Map<Object,Object>)field.get(null);
    }
    public static void main(String[] args)throws Exception{
        var sources=List.of(
            "NativeThermiteGrenadePresentation","NativeFusionGrenadePresentation",
            "NativeIncendiaryGrenadePresentation","NativeFireboltGrenadePresentation",
            "NativeHealingGrenadePresentation","NativeSwarmGrenadePresentation",
            "NativeTripmineGrenadePresentation","NativeThrowingHammerPresentation",
            "NativeProximityKnifePresentation","NativeHunterSolarKnifePresentation",
            "NativeSolarWarlockMeleePresentation","NativeDaybreakFxPresentation",
            "NativeBladeBarrageFxPresentation","NativeHammerOfSolPresentation",
            "NativeBarricadePresentation","NativeBurningMaulPresentation",
            "NativeSolarRiftPresentation","NativeGoldenProjectilePresentation",
            "NativeSongOfFlamePresentation","NativeHammerStrikePresentation",
            "NativeStormsEdgeParticlePresentation","NativeArcFlashbangPresentation",
            "NativeArcLightningPresentation","NativeArcPulsePresentation",
            "NativeThundercrashStartPresentation","NativeArcboltPresentation",
            "NativeFistsStartPresentation");
        for(var source:sources){
            var type=Class.forName(PREFIX+source);
            for(int frame=0;frame<3;frame++){
                var result=(List<?>)call(type,"liveCasts",new Class<?>[]{float.class},frame*.25f);
                check(result.isEmpty(),source+" created an unrelated cast");
            }
        }
        for(var source:List.of("NativeSongOfFlamePresentation","NativeGoldenProjectilePresentation")){
            var type=Class.forName(PREFIX+source);
            check(((List<?>)call(type,"firstPersonCasts",new Class<?>[]{float.class},.5f)).isEmpty(),source+" entered empty hand pass");
        }
        check(NativeSongOfFlamePresentation.worldAuxiliaryCasts(.5f).isEmpty(),"Empty Song auxiliary pass");
        check(NativeSkillHeldSourceCapture.current(NativeSkillMeshAssets.View.FP).isEmpty(),"Empty held capture");
        // A retained cast must keep its frame even when its initial receipt has
        // retired. The payload is deliberately opaque: admission must not sample it.
        for(var source:List.of("NativeStormsEdgeParticlePresentation","NativeArcFlashbangPresentation",
                "NativeArcLightningPresentation","NativeArcPulsePresentation","NativeThundercrashStartPresentation",
                "NativeArcboltPresentation","NativeFistsStartPresentation")){
            var type=Class.forName(PREFIX+source);var casts=map(type,"CASTS");
            check(casts.isEmpty(),"Test requires an isolated process");
            var identity=new Object();casts.put(identity,new Object());
            try{check((boolean)call(type,"hasPendingOrLive",new Class<?>[0]),source+" dropped a retained tail");}
            finally{casts.remove(identity);}
            check(!(boolean)call(type,"hasPendingOrLive",new Class<?>[0]),source+" stayed active after its last owner");
        }
        System.out.println("PASS NativeSkillIdleDispatchChecks: "+checks+" checks; 27 empty world sources, empty hand/capture paths, retained-tail admission; client=false GL=false");
    }
}
