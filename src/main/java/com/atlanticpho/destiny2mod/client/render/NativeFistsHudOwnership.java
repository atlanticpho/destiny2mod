package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.LongSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;

/** Shared original three-slot HUD queue for the owned Fists Work14 instances.
 * Source settings and the nonnull36DE8 program are actual consumers. Null
 * programs preserve the existing equipment program. Unknown property IDs are
 * retained, not interpreted as guessed vanilla visibility controls. */
public final class NativeFistsHudOwnership {
    private static final List<Unit> QUEUE=new ArrayList<>(3);
    private static Object level;
    public record Frame(long serial,long worldFrame,int owner,String ownerUuid,long paidCast,long sequenceAllocation,
                        int sequence,int work,int resource,int program,int originalPrimitives,int drawCalls,
                        float centerX,float centerY,int viewportWidth,int viewportHeight,Map<Integer,Integer> sourceSettings) {}
    private static long serial;private static Frame lastFrame;private static Object frameWorld,framePlayer;
    private static final class Program {
        static final ReticleProgram VALUE=load();
        private static ReticleProgram load(){try(var in=NativeFistsHudOwnership.class.getResourceAsStream("/data/destiny2mod/native_fists_reticle_36DE8.json")){if(in==null)throw new IllegalStateException("Original Fists36DE8 HUD program required");var p=new Gson().fromJson(new java.io.InputStreamReader(in,StandardCharsets.UTF_8),ReticleProgram.class);p.init();return p;}catch(java.io.IOException e){throw new IllegalStateException(e);}}
    }
    /** CPU expressions/geometry belong to definition preparation. The
     * registered shader and tessellator belong to the GPU generation. */
    public static int preparePrograms(){return Program.VALUE.primitives.size();}
    static void bindPrograms(){Objects.requireNonNull(GameRenderer.getPositionColorShader(),"Actual vanilla position-color shader must be registered before HUD GPU binding");com.mojang.blaze3d.vertex.Tesselator.getInstance();}
    private static void sync(){var actual=Minecraft.getInstance().level;if(level!=actual){for(var u:QUEUE)u.reason="actual_HUD_world_changed";QUEUE.clear();level=actual;}QUEUE.removeIf(u->{boolean gone=actual==null||u.owner.level()!=actual||actual.getEntity(u.owner.getId())!=u.owner||u.owner.isRemoved()||!u.owner.isAlive();if(gone)u.reason="actual_HUD_owner_retired";return gone;});}
    /** Prepared settings-only wrapper. No graphics program supersedes the equipment reticle. */
    record Settings(int resource,int priority,Map<Integer,Integer> properties,
                    int program,ReticleProgram preparedProgram){
        static Settings from(JsonObject work,JsonObject settings,int program,ReticleProgram preparedProgram){
            var values=new LinkedHashMap<Integer,Integer>();
            for(var item:settings.getAsJsonArray("properties")){
                var p=item.getAsJsonObject();
                values.put(p.get("id").getAsInt(),p.get("value").getAsInt());
            }
            return new Settings(Integer.parseUnsignedInt(work.get("HUD_resource").getAsString(),16),
                    settings.get("priority").getAsInt(),Map.copyOf(values),program,preparedProgram);
        }
        static Settings prepare(JsonObject input,JsonObject work){
            int resource=Integer.parseUnsignedInt(input.get("resource").getAsString(),16);
            var props=new LinkedHashMap<Integer,Integer>();
            for(var value:input.getAsJsonArray("properties")){
                var pair=value.getAsJsonArray();
                if(props.put(pair.get(0).getAsInt(),pair.get(1).getAsInt())!=null)
                    throw new IllegalArgumentException("Duplicate HUD property");
            }
            if(work.get("kind").getAsInt()!=14||work.get("index").getAsInt()!=input.get("work").getAsInt())
                throw new IllegalArgumentException("Incorrect HUD work");
            return new Settings(resource,input.get("priority").getAsInt(),Map.copyOf(props),-1,null);
        }
    }
    static final class Unit {
        final LivingEntity owner;final long paid,allocation;final int sequence,work,resource,priority,program;final String context;final LongSupplier sourceNow;
        final Map<Integer,Integer> properties;final ReticleProgram preparedProgram;
        private NativeSolarWorkClock.State clock;private boolean started,ended,everQueued;private int refreshes;private long startFrame=-1,endFrame=-1,startTick=-1,endTick=-1;private float elapsed;private String reason="not_started";
        Unit(LivingEntity owner,long paid,int sequence,int work,LongSupplier now,Settings settings){
            this(owner,paid,paid,sequence,work,"MC local ability",now,settings);
        }
        Unit(LivingEntity owner,long paid,long allocation,int sequence,int work,String context,LongSupplier now,Settings settings){
            this.owner=owner;this.paid=paid;this.allocation=allocation;this.sequence=sequence;this.work=work;
            this.context=context;sourceNow=now;
            resource=settings.resource();priority=settings.priority();properties=settings.properties();
            program=settings.program();preparedProgram=settings.preparedProgram();
        }
        Unit(LivingEntity actualOwner,long actualPaid,long actualAllocation,int actualSequence,int actualWork,String actualContext,LongSupplier actualClock){this(actualOwner,actualPaid,actualAllocation,actualSequence,actualWork,actualContext,actualClock,NativeFistsHudEquipmentSources.require(actualSequence,actualWork,14));}
        private Unit(LivingEntity actualOwner,long actualPaid,long actualAllocation,int actualSequence,int actualWork,String actualContext,LongSupplier actualClock,JsonObject declaration){
            this(actualOwner,actualPaid,actualAllocation,actualSequence,actualWork,actualContext,actualClock,declaration,NativeFistsHudEquipmentSources.HUD(Integer.parseUnsignedInt(declaration.get("HUD_resource").getAsString(),16)),Program.VALUE);
        }
        Unit(LivingEntity actualOwner,long actualPaid,long actualAllocation,int actualSequence,int actualWork,String actualContext,LongSupplier actualClock,JsonObject declaration,JsonObject settings,ReticleProgram selectedProgram){owner=Objects.requireNonNull(actualOwner);paid=actualPaid;allocation=actualAllocation;sequence=actualSequence;work=actualWork;context=Objects.requireNonNull(actualContext);sourceNow=Objects.requireNonNull(actualClock);resource=Integer.parseUnsignedInt(declaration.get("HUD_resource").getAsString(),16);var r=Objects.requireNonNull(settings);priority=r.get("priority").getAsInt();program=Integer.parseUnsignedInt(r.get("program").getAsString(),16);var values=new LinkedHashMap<Integer,Integer>();for(var item:r.getAsJsonArray("properties")){var p=item.getAsJsonObject();values.put(p.get("id").getAsInt(),p.get("value").getAsInt());}properties=Map.copyOf(values);preparedProgram=selectedProgram;}
        NativeSolarSequenceOwner.Callbacks callbacks(NativeThermiteSourceTimeline.Work actual,NativeSolarWorkClock.State actualClock){return new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->start(actual,c,t),(i,c)->end("original_Work14_END"),(i,c)->end("original_Work14_STOP"),null,null);}
        void start(NativeThermiteSourceTimeline.Work actual,NativeSolarWorkClock.State actualClock,float actualElapsed){if(started||actual.kind()!=14||actual.index()!=work)throw new IllegalArgumentException("Different original Fists Work14 callback");sync();started=true;clock=Objects.requireNonNull(actualClock);elapsed=actualElapsed;startFrame=GuardianPoseSockets.frame();startTick=sourceNow.getAsLong();if(owner!=Minecraft.getInstance().player){reason="actual_nonlocal_owner_no_local_HUD";return;}if(QUEUE.size()==3){reason="original_HUD_three_slot_pool_full";return;}int at=0;while(at<QUEUE.size()&&QUEUE.get(at).priority<priority)at++;QUEUE.add(at,this);everQueued=true;refreshes++;reason="original_HUD_settings_queued";}
        void end(String actualReason){sync();if(!started||ended)return;ended=true;endFrame=GuardianPoseSockets.frame();endTick=sourceNow.getAsLong();reason=actualReason;if(everQueued&&QUEUE.remove(this))refreshes++;}
        void close(String actualReason){end(actualReason);}
            boolean active(){sync();return QUEUE.contains(this);}
        Map<String,Object> snapshot(){sync();var r=new LinkedHashMap<String,Object>();r.put("owner",owner.getId());r.put("owner_uuid",owner.getUUID().toString());r.put("paid_cast",paid);r.put("actual_sequence_allocation",allocation);r.put("actual_source_context",context);r.put("sequence",String.format("%08X",sequence));r.put("work",work);r.put("source_wrapper",String.format("%08X",resource));r.put("source_priority",priority);r.put("source_program",program==-1?null:String.format("%08X",program));r.put("original_properties",properties);r.put("started",started);r.put("ended",ended);r.put("ever_queued",everQueued);r.put("active",QUEUE.contains(this));r.put("queue_ordinal",QUEUE.indexOf(this));r.put("queue_refreshes",refreshes);r.put("reason",reason);r.put("start_frame",startFrame);r.put("end_frame",endFrame);r.put("start_source_tick",startTick);r.put("end_source_tick",endTick);r.put("callback_already_elapsed_seconds",elapsed);if(clock!=null){r.put("selected_duration_seconds",clock.selectedDuration);r.put("remaining_source_ticks",clock.remainingTicks);}r.put("MC_local_HUD_owner_adapter",true);r.put("native_property_visibility_readers_recovered",false);r.put("program_null_preserves_equipment_program",true);return r;}
    }
    public static Map<Integer,Integer> activeSettings(LocalPlayer actual){sync();if(actual==null||actual!=Minecraft.getInstance().player)return Map.of();var out=new LinkedHashMap<Integer,Integer>();for(var u:QUEUE)if(u.owner==actual)out.putAll(u.properties);return Map.copyOf(out);}
    private static Unit selected(LocalPlayer actual){sync();Unit selected=null;for(var u:QUEUE)if(u.owner==actual&&u.program!=-1)selected=u;return selected;}
    /** Real CROSSHAIR-layer consumption of the selected original nonnull HUD. */
    public static boolean render(GuiGraphics graphics,LocalPlayer actual){var selected=selected(actual);if(selected==null){lastFrame=null;return false;}ReticleBloomInput.clear();/* All eight original expressions are source constants; these finite ABI inputs are not sampled gameplay values. */var draw=SourceHudReticleRenderer.drawWithReceipt(graphics,selected.preparedProgram,0,0);frameWorld=Minecraft.getInstance().level;framePlayer=actual;lastFrame=new Frame(++serial,GuardianPoseSockets.frame(),actual.getId(),actual.getUUID().toString(),selected.paid,selected.allocation,selected.sequence,selected.work,selected.resource,selected.program,draw.originalPrimitives(),draw.drawCalls(),draw.centerX(),draw.centerY(),graphics.guiWidth(),graphics.guiHeight(),activeSettings(actual));return true;}
    /** Read-only actual CROSSHAIR submission; does not render or sample time. */
    public static Frame lastFrame(){var mc=Minecraft.getInstance();return mc.level==frameWorld&&mc.player==framePlayer?lastFrame:null;}
    public static void clear(String reason){for(var u:QUEUE)u.reason=reason;QUEUE.clear();level=null;lastFrame=null;frameWorld=null;framePlayer=null;}
    private NativeFistsHudOwnership(){}
}
