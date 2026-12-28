package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.NativeSuperCastContext;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram;
import com.google.gson.Gson;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Each super selects its own source HUD by accepted cast or released form.
 * Original unresolved programs never borrow the weapon in the player's hand.
 * The source CUI renderer anchors these programs at the screen centre.
 */
public final class NativeSuperReticle {
    private static final ResourceLocation CATALOG=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/super_reticles/catalog.json");
    private record Entry(String status,ReticleProgram released){}
    public record Selection(long inventory,String phase,String status,ReticleProgram program,boolean takeover){}
    private static final Selection EQUIPPED=new Selection(0,"equipped_weapon","not_super_owned",null,false);
    public static final Definitions DEFINITIONS=new Definitions();
    private static volatile Map<Long,Entry> entries=Map.of();
    private record Row(long inventory_hash,String status,String program) {}
    private record Catalog(Map<String,ReticleProgram> programs,Row[] entries) {}
    public static final class Definitions extends SimplePreparableReloadListener<Map<Long,Entry>> {
        private Definitions(){}
        @Override protected Map<Long,Entry> prepare(ResourceManager resources,ProfilerFiller profiler){return load(resources);}
        @Override protected void apply(Map<Long,Entry> prepared,ResourceManager resources,ProfilerFiller profiler){
            entries=prepared;
        }
    }

    private static Map<Long,Entry> load(ResourceManager resources){
        try(var stream=resources.openAsReader(CATALOG)){
            var catalog=new Gson().fromJson(stream,Catalog.class);
            for(var program:catalog.programs.values())program.init();
            var result=HashMap.<Long,Entry>newHashMap(catalog.entries.length);
            for(var row:catalog.entries){
                result.put(row.inventory_hash,new Entry(row.status,row.program==null?null:catalog.programs.get(row.program)));
            }
            return result;
        }catch(Exception error){throw new IllegalStateException("Cannot load original super reticles",error);}
    }

    /** Pure catalog selection, also used by the bounded source contract check.
     * A field/buff super that leaves weapons available keeps that real weapon's
     * HUD outside its actual cast; a paid startup is not a released held actor.
     */
    public static Selection selection(long inventory,boolean casting,boolean consumesWeapons){
        var entry=entries.get(inventory);
        if(!casting&&!consumesWeapons)
            return new Selection(inventory,"equipped_weapon","not_super_owned",null,false);
        if(entry==null)return new Selection(inventory,casting?"accepted_cast":"released",
            "original_inventory_program_unresolved",null,true);
        if(casting)return new Selection(inventory,"accepted_cast","original_startup_selector_unresolved",null,true);
        return new Selection(inventory,"released",entry.status(),entry.released(),true);
    }

    public static Selection selection(LocalPlayer player){
        var roaming=NativeRoamingSuperClient.state(player);
        if(roaming!=null&&roaming.consumesWeapons())
            return selection(roaming.inventoryHash(),false,true);
        var casting=NativeSuperCastContext.context(player);
        if(casting!=null)return selection(casting.inventoryHash(),true,true);
        return EQUIPPED;
    }

    /** True means this super owns the layer, including an unresolved source.
     * Golden's FP iron sights hide its hip HUD while retaining that ownership.
     * ADS changes visibility, never the original program's primitive geometry.
     */
    public static boolean render(GuiGraphics graphics,LocalPlayer player){
        var selected=selection(player);
        if(!selected.takeover())return false;
        ReticleBloomInput.clear();
        var mc=net.minecraft.client.Minecraft.getInstance();
        boolean adsHidden=com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions.owns(selected.inventory())
            &&mc.options.getCameraType().isFirstPerson()
            &&com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.aiming(player);
        if(selected.program()!=null&&!adsHidden){
            float fov=NativeHudCameraInputs.worldFovRadians();
            // All currently admitted expressions are source constants. FOV is
            // therefore not read; the finite value only satisfies the renderer ABI.
            SourceHudReticleRenderer.draw(graphics,selected.program(),0,Float.isFinite(fov)?fov:1);
        }
        return true;
    }
    private NativeSuperReticle(){}
}
