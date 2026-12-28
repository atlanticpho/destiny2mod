package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.manager.CommonDataManager;
import com.atlanticpho.destiny2mod.resource.network.CommonNetworkCache;
import com.atlanticpho.destiny2mod.resource.network.DataType;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.gson.InstanceCreator;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/** Real resource decode/publication boundaries and changing parameter ranges. */
public final class GunDataValidationChecks {
    private static int checks;
    private static HeatWeaponProfile actualHeat;
    private static SegmentedReload actualReload;
    private static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
    private static void rejected(Runnable action,String why){
        try{action.run();throw new AssertionError("Accepted "+why);}catch(IllegalArgumentException|JsonParseException expected){checks++;}
    }
    private static int actualResources(Path root)throws Exception {
        int passed=0;var identities=new LinkedHashSet<String>();var failures=new ArrayList<String>();
        try(var files=Files.walk(root)){
            for(var file:files.filter(Files::isRegularFile).filter(p->p.toString().endsWith(".json")
                &&p.getParent().getFileName().toString().equals("guns")
                &&p.getParent().getParent().getFileName().toString().equals("data")).sorted().toList()){
                var relative=root.relativize(file);String first=relative.getName(0).toString();
                int namespace=first.equals("assets")||first.equals("data")?1:0;
                String id=relative.getName(namespace)+":"+file.getFileName().toString().replaceFirst("\\.json$","");
                try {
                    var data=CommonAssetsManager.GSON.fromJson(JsonParser.parseString(Files.readString(file)),GunData.class);
                    check(data!=null,"Non-null actual gun "+id);
                    if(actualHeat==null&&data.getHeatWeapon()!=null)actualHeat=data.getHeatWeapon();
                    if(actualReload==null&&data.getSegmentedReload()!=null&&data.getSegmentedReload().schema==2)actualReload=data.getSegmentedReload();
                    identities.add(id);passed++;
                }catch(RuntimeException error){failures.add(id+" file="+file+" error="+error);}
            }
        }
        System.out.println("ACTUAL_GUN_DATA passed="+passed+" unique_ids="+identities.size()+" failed="+failures.size());
        failures.forEach(System.out::println);
        check(passed>0&&failures.isEmpty(),"Every current gun resource must pass its real decoder; failures="+failures);
        return passed;
    }
    private static void changingParameters(){
        check(actualHeat!=null&&actualReload!=null,"Actual heat and independent reload profiles were exercised");
        float before=actualHeat.heatPerShot;var resolved=actualHeat.withSourceRatesAndVent(.2,.4,2);
        check(resolved!=actualHeat&&actualHeat.heatPerShot==before,"Dynamic heat outputs cannot mutate shared gun data");
        check(resolved.heatPerShot==.2f&&resolved.passivePerTick==.02f&&resolved.ventPerTick==.025f,"Source heat/cooling/vent formulas retain their original units");
        check(resolved.ventEnterTicks==actualHeat.ventEnterTicks&&resolved.ventExitTicks==actualHeat.ventExitTicks
            &&resolved.perfectVentThreshold==actualHeat.perfectVentThreshold,"Source parameter resolution preserves gameplay timing");
        rejected(()->actualHeat.withSourceRates(Double.NaN,.4),"nonfinite live heat");
        rejected(()->actualHeat.withSourceRates(.000001,.4),"live heat below float contract");
        rejected(()->actualHeat.withSourceRates(.2,.000001),"live cooling below float contract");
        rejected(()->actualHeat.withSourceRatesAndVent(.2,.4,.049),"live vent duration outside range");
        var loop=actualReload.withLoopSeconds(.75);
        check(loop!=actualReload&&loop.loopSeconds==.75&&loop.feedSeconds==.75*actualReload.feedFraction,"Only live loop/feed clocks change");
        check(loop.introSeconds==actualReload.introSeconds&&loop.endSeconds==actualReload.endSeconds,"Independent source intro/end timing remains fixed");
        rejected(()->actualReload.withLoopSeconds(Double.NaN),"nonfinite live loop");
        rejected(()->actualReload.withLoopSeconds(.04),"live loop below range");
        rejected(()->actualReload.loops(0),"dynamic reload capacity zero");
        rejected(()->actualReload.loops(1025),"dynamic reload capacity outside range");
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=1)throw new IllegalArgumentException("resources_directory");
        int actual=actualResources(Path.of(args[0]));changingParameters();
        System.out.println("PASS GunDataValidationChecks checks="+checks+" actual_resources="+actual+" client_started=false");
    }
}
