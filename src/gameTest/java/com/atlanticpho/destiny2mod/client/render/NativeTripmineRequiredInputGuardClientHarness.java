package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.network.TripmineRecipientPacket;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Independent real-paid missing-input diagnostic. The existing full mandatory
 * A5/Work5 gate remains unchanged and is expected to fail in this revision. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeTripmineRequiredInputGuardClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.tripmineRequiredInputGuardProbe")
        &&Boolean.getBoolean("destiny2mod.tripmineGrenadeFullHarness")
        &&!System.getProperty("destiny2mod.solarGrenadeFullRole","caster").equals("observer");
    private static final Gson GSON=new Gson();
    private static NativeSolarGrenadeOwner.Identity id;
    private static Path output;
    private static long accepted=-1,detonated=-1,quiet=-1,lastTick=-1,lastReceipt=-1;
    private static int checkedPhases,headFrames;
    private static boolean released,contact,triggered,damage,checkSent,checkAck,done;
    private static boolean requiredW3,requiredW4;
    private static final Map<String,String> REFUSALS=new LinkedHashMap<>();
    private static final Map<Integer,TripmineRecipientPacket> RECIPIENTS=new LinkedHashMap<>();
    private static final Set<String> HEAD_RASTERS=new LinkedHashSet<>();
    private static final List<String> PNGS=new ArrayList<>();
    private static final Set<Integer> PNG_BINS=new HashSet<>();
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void chat(ClientChatReceivedEvent.System event){
        if(!ENABLED||done||id==null)return;
        if(event.getMessage().getString().equals("[TripmineFixture] CHECK "+id.cast()+" PASS")){
            checkAck=true;journal("actual_server_own_damage_cover_boundary_cleanup_checked",null);
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void tick(ClientTickEvent.Post event){
        if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        if(!System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","").equals("guardian"))throw new IllegalStateException("Required-input probe supports the real two-client Guardian case only");
        long now=mc.level.getGameTime();if(now==lastTick)return;lastTick=now;
        if(output==null)output=mc.gameDirectory.toPath().resolve("tripmine-required-input-guard").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve("guardian");
        var cast=NativeTripmineGrenadePresentation.diagnosticCasts().stream().filter(c->c.id.owner()==mc.player.getId()).findFirst().orElse(null);
        if(cast!=null){
            if(id==null){id=cast.id;accepted=cast.accepted.serverTick();journal("actual_same_paid_cast_received",null);}
            if(!id.equals(cast.id))fail("unexpected second cast");inspect(cast);
        }else if(id!=null){
            if(quiet<0){quiet=now;String reason=NativeTripmineGrenadePresentation.diagnosticRetirement(id);
                if(!"source_tail_retired".equals(reason))fail("not independent natural source tail: "+reason);
                journal("actual_source_tail_retired",null);
                // Request the unchanged fixture's actual damage/LOS/boundary check
                // before its full visual gate. This never fabricates a phase.
                checkSent=true;mc.player.connection.sendCommand("d2tripminefull check "+id.cast());
            }
            if(now-quiet>=20){
                if(!released||!contact||!triggered||!damage||checkedPhases==0||RECIPIENTS.isEmpty())fail("real paid stage/affected Guardian evidence missing");
                if(!requiredW3||!requiredW4)fail("both actual selected consumers were not explicitly refused");
                if(!checkSent||!checkAck)fail("unchanged server damage/LOS/boundary check missing");
                if(headFrames==0||NativeTripmineFullClientHarness.selectedRasterMaterials().size()!=3||!HEAD_RASTERS.containsAll(NativeTripmineFullClientHarness.selectedRasterMaterials())||PNGS.isEmpty())fail("independent actual HEAD pose/raster/PNG missing");
                for(String name:PNGS)if(!Files.isRegularFile(output.resolve(name)))fail("actual same-frame HEAD PNG absent");
                done=true;journal("DEVELOPMENT_REQUIRED_INPUT_GUARD_PASS_FULL_SKILL_REQUIRED_LAYER_FAIL",null);
            }
        }
    }
    private static void inspect(NativeTripmineGrenadePresentation.Cast cast){
        var mc=Minecraft.getInstance();released|=cast.release!=null;contact|=cast.field!=null;triggered|=cast.trigger!=null;
        if(cast.detonation!=null){damage=true;detonated=cast.detonation.serverTick();}
        for(var phase:cast.phases){
            checkedPhases++;
            if(phase.channels().query(NativeTripmineRequiredInputs.UNAVAILABLE_KEY).isPresent())fail("a real phase still publishes guessed9EA");
            for(var row:phase.requiredInputUnavailable.entrySet()){
                if(!row.getValue().equals("REQUIRED_INPUT_UNAVAILABLE:9EAFCBCF:ORIGINAL_PROVIDER_UNRECOVERED_NO_GUESSED_VALUE"))fail("unreviewed missing-input refusal");
                REFUSALS.put(row.getKey(),row.getValue());
                requiredW3|=row.getKey().equals("80C3106B/W3/80C3A6F1/9EAFCBCF");
                requiredW4|=row.getKey().equals("80C3106B/W4/80A5B774/9EAFCBCF");
            }
            if(phase.recipient!=null){var p=phase.recipient.packet();
                var delivered=NativeTripmineGrenadePresentation.diagnosticRecipient(id,p.targetId());
                if(delivered==null||delivered.ownerId()!=id.owner()||delivered.castIdentity()!=id.cast()||!delivered.damage().equals(p)){
                    fail("recipient is not this paid cast");continue;
                }
                var target=mc.level.getEntity(p.targetId());
                if(!(target instanceof AbstractClientPlayer)||!target.getUUID().equals(p.targetUuid())||!target.getName().getString().equals("SolarObserver"))fail("recipient is not the actual second Guardian player");
                if(!(p.shieldBefore()>=49.999f&&p.shieldAfter()<p.shieldBefore()))fail("the real Guardian shield was cleared or did not absorb own damage");
                if(phase.channels().query(0xD3583E54).orElseThrow().xBits()!=Float.floatToRawIntBits(NativeTripmineRecipientInputs.originalActorRandom(p.targetId())))fail("retained original D358 initializer changed");
                RECIPIENTS.putIfAbsent(p.targetId(),delivered);
            }
        }
        for(var item:cast.batch.collect(0))if(item.source().tag().equals("80A5B774"))fail("required-unavailable particle allocated");
        for(var draw:NativeTripmineRecipientSurface.diagnosticDraws(id.cast()))if(draw.material().equals("80C3A6F1")&&draw.submittedPasses()>0)fail("required-unavailable Work5 was submitted");
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void frame(RenderFrameEvent.Post event){
        if(!ENABLED||done||id==null||output==null)return;var mc=Minecraft.getInstance();if(mc.level==null)return;
        long frame=GuardianPoseSockets.frame();var actualRasters=new LinkedHashSet<String>();long serial=-1;
        for(var receipt:NativeSolarMcRenderer.particleReceipts())if(receipt.cast().equals(id)){
            if(receipt.cpuTags().contains("80A5B774")||receipt.rasterTags().contains("80A5B773"))fail("refused A5 particle reached actual CPU/raster");
            if(quiet>=0&&receipt.rasterDraws()>0)fail("same cast drew after natural retirement");
            if(receipt.frameSerial()!=lastReceipt){lastReceipt=receipt.frameSerial();HEAD_RASTERS.addAll(receipt.rasterTags());}
            actualRasters.addAll(receipt.rasterTags());serial=receipt.frameSerial();
        }
        for(var sample:NativeTripmineHeadBinding.diagnosticSamples(id.cast()))if(sample.frame()==frame){
            var selected=new HashSet<>(NativeTripmineFullClientHarness.selectedRasterMaterials());selected.retainAll(actualRasters);if(selected.isEmpty())continue;
            headFrames++;int bin=(int)(sample.sourceAgeSeconds()*4);
            if(sample.sourceAgeSeconds()>=0&&sample.sourceAgeSeconds()<1&&PNG_BINS.add(bin)){
                String name="actual_HEAD_age_bin_"+bin+"_pose_"+frame+"_receipt_"+serial+".png";
                try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name));}}catch(Exception ex){throw new IllegalStateException(ex);}
                PNGS.add(name);var extra=new JsonObject();extra.addProperty("actual_frame_png",name);extra.addProperty("actual_receipt_serial",serial);extra.add("actual_same_frame_HEAD",GSON.toJsonTree(sample));extra.add("actual_same_frame_HEAD_raster_materials",GSON.toJsonTree(selected));journal("actual_HEAD_same_frame_pose_raster_png",extra);
            }break;
        }
    }
    private static void journal(String event,JsonObject extra){
        if(output==null)return;var mc=Minecraft.getInstance();var row=extra==null?new JsonObject():extra;
        row.addProperty("event",event);row.addProperty("cast",id==null?0:id.cast());row.addProperty("owner",id==null?-1:id.owner());row.addProperty("game_tick",mc.level.getGameTime());row.addProperty("actual_pose_frame",GuardianPoseSockets.frame());
        row.addProperty("actual_action_age_ticks",accepted<0?-1:mc.level.getGameTime()-accepted);row.addProperty("actual_detonation_age_ticks",detonated<0?-1:mc.level.getGameTime()-detonated);row.addProperty("actual_quiet_ticks",quiet<0?-1:mc.level.getGameTime()-quiet);
        row.addProperty("all_checked_phase_snapshots_absent9EA",true);row.addProperty("checked_phase_snapshots",checkedPhases);row.add("actual_required_input_refusals",GSON.toJsonTree(REFUSALS));row.add("actual_affected_Guardian_packets",GSON.toJsonTree(RECIPIENTS.values()));
        row.addProperty("required_W3_unavailable",requiredW3);row.addProperty("required_W4_unavailable",requiredW4);row.addProperty("actual_HEAD_same_frame_raster_frames",headFrames);row.add("actual_HEAD_raster_materials",GSON.toJsonTree(HEAD_RASTERS));row.add("actual_HEAD_PNGs",GSON.toJsonTree(PNGS));
        row.addProperty("actual_server_check_ack",checkAck);row.addProperty("actual_retirement_reason",id==null?null:NativeTripmineGrenadePresentation.diagnosticRetirement(id));
        row.addProperty("expected_full_required_layer_failure",true);row.addProperty("whole_skill_complete",false);row.addProperty("visual_acceptance_passed",false);
        try{Files.createDirectories(output);Files.writeString(output.resolve("journal.jsonl"),GSON.toJson(row)+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception ex){throw new IllegalStateException(ex);}
        Destiny2Mod.LOGGER.info("[TripmineRequiredInputGuard] {} cast={} requiredW3={} requiredW4={} HEAD={} wholeSkillComplete=false",event,id,requiredW3,requiredW4,headFrames);
    }
    private static void fail(String reason){journal("DEVELOPMENT_REQUIRED_INPUT_GUARD_FAIL:"+reason,null);throw new IllegalStateException("Tripmine required-input guard: "+reason);}
    private NativeTripmineRequiredInputGuardClientHarness(){}
}
