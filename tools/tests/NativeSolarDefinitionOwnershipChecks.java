package com.atlanticpho.destiny2mod.client.render;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Actual resource-generation CPU preparation, with every later resource open
 * rejected. World teardown retains source definitions; reload replaces them.
 * No actor, paid Work, Minecraft instance or GL context is fabricated. */
public final class NativeSolarDefinitionOwnershipChecks {
    private static int checks;
    private static void check(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
    private static final class Provider implements ResourceProvider {
        final Path assets;final Map<ResourceLocation,Integer> reads=new HashMap<>();boolean frozen;ResourceLocation corrupt;
        Provider(Path assets){this.assets=assets;}
        @Override public Optional<Resource> getResource(ResourceLocation id){
            if(frozen)throw new AssertionError("Runtime resource lookup "+id);
            var file=assets.resolve(id.getNamespace()).resolve(id.getPath());if(!Files.isRegularFile(file))return Optional.empty();
            return Optional.of(new Resource(null,()->{
                if(frozen)throw new AssertionError("Runtime resource open "+id);reads.merge(id,1,Integer::sum);
                return id.equals(corrupt)?new java.io.ByteArrayInputStream("{\"schema\":99}".getBytes(java.nio.charset.StandardCharsets.UTF_8)):Files.newInputStream(file);
            }));
        }
    }
    private static Object field(Class<?> type,Object owner,String name)throws Exception{var field=type.getDeclaredField(name);field.setAccessible(true);return field.get(owner);}
    public static void main(String[] args)throws Exception{
        var provider=new Provider(Path.of(args[0]));var assets=NativeSolarSourceAssets.read(provider);
        var first=NativeSolarResourceGeneration.prepareDefinitions(provider,assets);
        var originalGolden=field(NativeHunterGoldenHeldSource.class,null,"states");
        var originalBlade=field(NativeBladeBarrageHeldSource.class,null,"selected");
        var originalActions=field(NativeFistsWholeActionScene.class,null,"installed");
        check(originalGolden==first.goldenHeld().states(),"Generation publishes exact Golden definitions");
        check(((Map<?,?>)originalGolden).size()==11,"Complete Golden own FP phase closure");
        check(originalBlade==first.bladeHeld().selected(),"Generation publishes exact Blade part definitions");
        check(originalActions==first.fistsActions().sources(),"Generation publishes exact Fists action definitions");
        check(NativeFistsBodyMaterialSources.preparationFacts()==first.fistsMaterials().facts(),"Fists material choice preparation shared");
        var heldId=ResourceLocation.parse("destiny2mod:native_skills/hunter/golden_gun/held.json");
        check(provider.reads.getOrDefault(heldId,0)==1,"Golden presentation read once for resource version");
        int sourceReads=provider.reads.values().stream().mapToInt(Integer::intValue).sum();provider.frozen=true;
        NativeHunterGoldenHeldSource.clear();NativeFistsPlayerParentChannels.clear();
        NativeFistsActorTagStorage.clear();NativeFistsEquipmentSuppression.clear();
        check(field(NativeHunterGoldenHeldSource.class,null,"states")==originalGolden,"World clear retains Golden definitions");
        check(field(NativeBladeBarrageHeldSource.class,null,"selected")==originalBlade,"World clear retains Blade definitions");
        check(field(NativeFistsWholeActionScene.class,null,"installed")==originalActions,"World clear retains Fists source graph");
        check(Boolean.TRUE.equals(NativeFistsEquipmentSuppression.passiveSnapshot().get("original_source_installed")),"World clear retains equipment source counters");
        NativeFistsWholeActionScene.install(first.fistsActions());NativeFistsBodyMaterialSources.install(first.fistsMaterials());
        NativeHunterSolarKnifeHeldSource.install(first.knifeHeld());
        for(var definition:first.fistsMaterials().definitions().values()){
            var a=new NativeFistsBodyMaterialStack.Unit(1,definition);var b=new NativeFistsBodyMaterialStack.Unit(2,definition);
            check(field(a.getClass(),a,"definition")==definition.material()&&field(b.getClass(),b,"definition")==definition.material(),"Work instances share compiled material definition");
            check(field(a.getClass(),a,"state")!=field(b.getClass(),b,"state"),"Work instances retain separate runtime state");
        }
        check(provider.reads.values().stream().mapToInt(Integer::intValue).sum()==sourceReads,"No IO for world clear, source rebind or Work construction");
        provider.frozen=false;var nextAssets=NativeSolarSourceAssets.read(provider);
        var next=NativeSolarResourceGeneration.prepareDefinitions(provider,nextAssets);
        check(next.goldenHeld()!=first.goldenHeld()&&next.bladeHeld()!=first.bladeHeld()&&next.fistsActions()!=first.fistsActions(),"Resource reload compiles replacement definitions");
        NativeHunterGoldenHeldSource.retire(first.goldenHeld());NativeBladeBarrageHeldSource.retire(first.bladeHeld());
        NativeFistsWholeActionScene.retire(first.fistsActions());NativeFistsBodyMaterialSources.retire(first.fistsMaterials());
        check(field(NativeHunterGoldenHeldSource.class,null,"states")==next.goldenHeld().states(),"Old resource owner cannot retire replacement Golden");
        check(field(NativeBladeBarrageHeldSource.class,null,"selected")==next.bladeHeld().selected(),"Old resource owner cannot retire replacement Blade");
        check(field(NativeFistsWholeActionScene.class,null,"installed")==next.fistsActions().sources(),"Old resource owner cannot retire replacement Fists");
        provider.corrupt=heldId;boolean rejected=false;
        try{NativeSolarResourceGeneration.prepareDefinitions(provider,nextAssets);}catch(java.io.IOException expected){rejected=expected.getMessage().contains("Golden");}
        check(rejected,"Broken Golden contract rejected during resource preparation");
        check(field(NativeHunterGoldenHeldSource.class,null,"states")==next.goldenHeld().states(),"Failed preparation does not publish partial held state");
        System.out.println("PASS NativeSolarDefinitionOwnershipChecks checks="+checks+" Golden_states="+((Map<?,?>)originalGolden).size()+" Blade_parts="+((Map<?,?>)originalBlade).size()+" Fists_actions="+first.fistsActions().sources().sequences().size()+" Fists_materials="+first.fistsMaterials().definitions().size()+" first_source_reads="+sourceReads+" no_world_or_instance_IO=true");
    }
}
