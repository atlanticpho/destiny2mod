package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.render.NativeSuperReticle;
import com.google.gson.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Reads actual HUD-frame receipts. It never selects an inventory, renders a
 * program, advances an action or treats an asset/selection as a GL submission.
 */
public final class NativeSuperReticleObserver {
    public record Frame(long serial,long worldFrame,int entityId,long inventory,String phase,String status,String program,
                        boolean takeover,boolean adsHidden,int originalPrimitives,int drawCalls,float centerX,float centerY,
                        int viewportWidth,int viewportHeight,float guiScale){}
    private static long serial;
    private static Frame latest;
    private static java.lang.ref.WeakReference<net.minecraft.client.player.LocalPlayer> owner;
    public static void publish(net.minecraft.client.gui.GuiGraphics graphics,net.minecraft.client.player.LocalPlayer player,
                               NativeSuperReticle.Selection selected,com.atlanticpho.destiny2mod.client.render.SourceHudReticleRenderer.DrawReceipt receipt,
                               boolean adsHidden){
        var mc=net.minecraft.client.Minecraft.getInstance();
        owner=new java.lang.ref.WeakReference<>(player);
        latest=new Frame(++serial,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame(),player.getId(),selected.inventory(),selected.phase(),selected.status(),
                selected.program()==null?null:selected.program().sourceTag,selected.takeover(),adsHidden,receipt==null?0:receipt.originalPrimitives(),
                receipt==null?0:receipt.drawCalls(),receipt==null?Float.NaN:receipt.centerX(),receipt==null?Float.NaN:receipt.centerY(),
                graphics.guiWidth(),graphics.guiHeight(),(float)mc.getWindow().getGuiScale());
    }
    static Frame lastFrame(){
        var mc=net.minecraft.client.Minecraft.getInstance();
        return mc.player!=null&&owner!=null&&owner.get()==mc.player&&mc.player.level()==mc.level?latest:null;
    }
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private record Expected(long inventory,String phase,String program,int primitives,boolean takeover){}
    private static final class Case {
        final Expected expected;final JsonArray frames=new JsonArray();final List<String> failures=new ArrayList<>();
        long lastSerial=-1;int observed,matching,drawn,adsHidden,nonmatchingStored;boolean finished;
        Case(Expected value){expected=value;}
    }
    private static final Map<String,Case> CASES=new LinkedHashMap<>();
    private static Path output;private static String candidate;

    public static void configure(Path directory,String sha){
        CASES.clear();candidate=sha;output=directory.resolve("super-reticles/receipt.json");
    }
    public static void expect(String caseName,long inventory,String phase,String program,int minimumOriginalPrimitives,boolean takeover){
        if(CASES.putIfAbsent(caseName,new Case(new Expected(inventory,phase,program,minimumOriginalPrimitives,takeover)))!=null)
            throw new IllegalArgumentException("Duplicate actual super reticle case");
    }
    public static void frame(String caseName){
        var run=CASES.get(caseName);if(run==null||run.finished)return;
        var actual=NativeSuperReticleObserver.lastFrame();
        if(actual==null||actual.serial()==run.lastSerial)return;
        run.lastSerial=actual.serial();run.observed++;
        var expected=run.expected;
        boolean identity=actual.inventory()==expected.inventory()&&actual.phase().equals(expected.phase());
        if(identity){
            run.matching++;
            fail(run,actual.takeover()==expected.takeover(),"actual layer takeover differs");
            fail(run,Objects.equals(actual.program(),expected.program()),"actual original program differs");
            var mc=net.minecraft.client.Minecraft.getInstance();
            boolean goldenAds=com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions.owns(actual.inventory())
                &&mc.player!=null&&mc.options.getCameraType().isFirstPerson()
                &&com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.aiming(mc.player);
            fail(run,actual.adsHidden()==goldenAds,"actual FP Golden ADS visibility differs");
            if(actual.adsHidden())run.adsHidden++;
            if(expected.program()==null||goldenAds){
                fail(run,actual.originalPrimitives()==0&&actual.drawCalls()==0,"unresolved/exit unexpectedly submitted super geometry");
            }else{
                fail(run,actual.originalPrimitives()>=expected.primitives()&&actual.drawCalls()>0,"source selected without actual CUI submissions");
                if(actual.drawCalls()>0){
                    run.drawn++;
                    float expectedX=actual.viewportWidth()/2f+.5f/actual.guiScale();
                    float expectedY=actual.viewportHeight()/2f+.5f/actual.guiScale();
                    fail(run,Float.isFinite(actual.centerX())&&Float.isFinite(actual.centerY())
                        &&Math.abs(actual.centerX()-expectedX)<.0001f&&Math.abs(actual.centerY()-expectedY)<.0001f,
                        "actual source anchor moved from source-aligned screen centre");
                }
            }
        }
        if(run.frames.size()<32&&(identity||run.nonmatchingStored<4)){
            if(!identity)run.nonmatchingStored++;
            var row=new JsonObject();row.addProperty("serial",actual.serial());row.addProperty("world_frame",actual.worldFrame());
            row.addProperty("entity",actual.entityId());row.addProperty("inventory",actual.inventory());row.addProperty("phase",actual.phase());
            row.addProperty("source_status",actual.status());row.addProperty("program",actual.program());row.addProperty("takeover",actual.takeover());
            row.addProperty("actual_FP_ADS_hip_hidden",actual.adsHidden());
            row.addProperty("actual_original_primitives",actual.originalPrimitives());row.addProperty("actual_gl_submissions",actual.drawCalls());
            row.addProperty("viewport_width",actual.viewportWidth());row.addProperty("viewport_height",actual.viewportHeight());row.addProperty("gui_scale",actual.guiScale());
            if(actual.drawCalls()>0){row.addProperty("actual_center_x",actual.centerX());row.addProperty("actual_center_y",actual.centerY());}
            else{row.add("actual_center_x",JsonNull.INSTANCE);row.add("actual_center_y",JsonNull.INSTANCE);}
            row.addProperty("expected_identity_matched",identity);run.frames.add(row);
        }
    }
    public static List<String> finish(String caseName){
        var run=CASES.get(caseName);if(run==null)return List.of("super reticle observation case was not registered: "+caseName);
        if(!run.finished){
            fail(run,run.observed>0,"no actual CROSSHAIR frame observed");
            fail(run,run.matching>0,"expected actual inventory/phase not observed");
            if(run.expected.program()!=null)fail(run,run.drawn>0,"no matching actual original CUI draw observed");
            run.finished=true;
        }
        return List.copyOf(run.failures);
    }
    public static void persist()throws IOException {
        if(output==null)return;
        var root=new JsonObject();root.addProperty("candidate_sha256",candidate);root.addProperty("source","actual CROSSHAIR render + completed original CUI GL submissions");
        root.addProperty("query_counted_as_draw",false);root.addProperty("selection_counted_as_draw",false);root.addProperty("visual_acceptance",false);
        var cases=new JsonObject();
        for(var item:CASES.entrySet()){
            var run=item.getValue();var row=new JsonObject();row.add("expected",JSON.toJsonTree(run.expected));
            row.addProperty("actual_distinct_frames",run.observed);row.addProperty("matching_frames",run.matching);row.addProperty("matching_draw_frames",run.drawn);
            row.addProperty("matching_FP_ADS_hidden_frames",run.adsHidden);
            row.addProperty("finished",run.finished);row.add("failures",JSON.toJsonTree(run.failures));row.add("frames",run.frames);cases.add(item.getKey(),row);
        }
        root.add("cases",cases);Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(root)+"\n");
    }
    private static void fail(Case run,boolean passed,String message){if(!passed&&!run.failures.contains(message))run.failures.add(message);}
    private NativeSuperReticleObserver(){}
}
