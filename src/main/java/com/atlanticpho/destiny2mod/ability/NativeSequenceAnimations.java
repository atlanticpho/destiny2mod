package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;

/** Owned source actions. MC cast assignment is separate from native phase evidence. */
public final class NativeSequenceAnimations {
    public record Action(int id,String clip,int duration,boolean upperBodyOnly) {}
    public record Binding(int index,GuardianClass kind,GuardianElement element,String category,long inventoryHash,
                          String title,int action,String sourceKey,boolean primary,String direction) {}
    record SourceKey(long inventory,int key) {}
    record Data(Map<Integer,Action> actions,List<Binding> bindings,Map<SourceKey,Action> bySource,Map<Long,Action> primary,Map<String,Action> directions,TrappersAmbush.Body ambush,StasisActions.Bodies ice) {}
    static Data loadDefinitions(){
        try(var stream=NativeSequenceAnimations.class.getResourceAsStream("/data/destiny2mod/guardian_native_sequence_actions.json")){
            if(stream==null)throw new IllegalStateException("Missing native sequence action contract");
            try(var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                var actionRows=root.getAsJsonArray("actions");
                var actions=HashMap.<Integer,Action>newHashMap(actionRows.size());
                var rows=root.getAsJsonArray("bindings");
                var bindings=new ArrayList<Binding>(rows.size());
                var bySource=HashMap.<SourceKey,Action>newHashMap(rows.size());
                var primary=new HashMap<Long,Action>();
                var directions=new HashMap<String,Action>();
                for(var value:actionRows){
                    var r=value.getAsJsonObject();int id=r.get("action").getAsInt(),duration=r.get("duration_ticks").getAsInt();String clip=r.get("clip").getAsString();
                    actions.put(id,new Action(id,clip,duration,r.get("target_scope").getAsString().equals("upper_body")));
                }
                for(var value:rows){
                    var r=value.getAsJsonObject();int action=r.get("action").getAsInt();
                    var kind=GuardianClass.valueOf(r.get("character_class").getAsString().toUpperCase(Locale.ROOT));
                    var element=GuardianElement.byId(r.get("element").getAsString()).orElseThrow();
                    long hash=r.get("inventory_hash").getAsLong();String category=r.get("category").getAsString();
                    String direction=r.has("MC_direction")?r.get("MC_direction").getAsString():"";
                    var binding=new Binding(bindings.size(),kind,element,category,hash,r.get("title").getAsString(),action,r.get("source_key").getAsString(),r.get("MC_primary").getAsBoolean(),direction);
                    bindings.add(binding);
                    var body=actions.get(action);
                    bySource.put(new SourceKey(hash,Integer.parseUnsignedInt(binding.sourceKey(),16)),body);
                    if(binding.primary())primary.putIfAbsent(hash,body);
                    if(!direction.isEmpty())directions.put(direction,body);
                }
                return new Data(actions,bindings,bySource,primary,directions,
                    TrappersAmbush.bind(bySource),StasisActions.bind(bySource));
            }
        }catch(java.io.IOException e){throw new IllegalStateException("Cannot read native sequence actions",e);}
    }
    public static Action action(int id){return id<77?null:GuardianSkillDefinitions.sequences().actions().get(id);}
    public static boolean nativeAction(int id){return id>=77&&action(id)!=null;}
    public static boolean upperBodyOnly(int id){var a=action(id);return a!=null&&a.upperBodyOnly();}
    public static List<Binding> bindings(GuardianClass kind,GuardianElement element,String category,long hash){
        return GuardianSkillDefinitions.sequences().bindings().stream().filter(b->b.kind()==kind&&b.element()==element&&b.category().equals(category)&&b.inventoryHash()==hash).toList();
    }
    public static List<NativeMeleeAnimations.Entry> entries(GuardianClass kind,GuardianElement element,String category){
        return GuardianSkillDefinitions.sequences().bindings().stream().filter(b->b.primary()&&b.kind()==kind&&b.element()==element&&b.category().equals(category)).map(NativeSequenceAnimations::entry).toList();
    }
    public static NativeMeleeAnimations.Entry entry(Binding b){var a=action(b.action());return new NativeMeleeAnimations.Entry(b.inventoryHash(),b.kind(),b.element(),b.title(),a.clip(),a.id(),a.duration());}
    static Optional<Action> primaryAction(long inventory){
        return Optional.ofNullable(GuardianSkillDefinitions.sequences().primary().get(inventory));
    }
    public static Action arcBarricadeBody(boolean rally){
        return primaryAction(NativeTitanBarricadeSources.of(GuardianElement.ARC,rally).inventoryHash()).orElseThrow();
    }
    public static String primaryClip(long inventory,String fallback){
        return primaryAction(inventory).map(Action::clip).orElse(fallback);
    }
    public static Action sourceAction(long inventory,int key){
        return GuardianSkillDefinitions.sequences().bySource().get(new SourceKey(inventory,key));
    }
    public static boolean directionalAvailable(long inventory){return inventory==489583098L&&!GuardianSkillDefinitions.sequences().directions().isEmpty();}
    public static Action thrusterAction(float facing,float dx,float dz){
        return GuardianSkillDefinitions.sequences().directions().get(ArcMobilityRules.thrustDirection(facing,dx,dz));
    }
    private static boolean same(NativeMeleeAnimations.Entry a,NativeMeleeAnimations.Entry b){
        return a!=null&&b!=null&&a.inventoryHash()==b.inventoryHash()&&a.kind()==b.kind()&&a.element()==b.element()&&a.action()==b.action();
    }
    private static String previewKey(ServerPlayer p){var l=GuardianLoadouts.current(p);return "d2_native_sequence_preview_"+l.guardianClass().name()+"_"+l.element().getSerializedName();}
    public static boolean matches(ServerPlayer p,NativeMeleeAnimations.Entry entry){
        if(!nativeAction(entry.action()))return false;
        int index=p.getPersistentData().contains(previewKey(p))?p.getPersistentData().getInt(previewKey(p)):-1;
        if(index>=0&&index<GuardianSkillDefinitions.sequences().bindings().size()&&same(entry,entry(GuardianSkillDefinitions.sequences().bindings().get(index))))return true;
        return same(entry,NativeSuperAnimations.selected(p))||same(entry,NativeClassAnimations.selected(p));
    }
    /** The client sends a binding index, never a resource name, duration or foreign owner. */
    public static void preview(ServerPlayer p,int index){
        if(index<0||index>=GuardianSkillDefinitions.sequences().bindings().size())return;
        var b=GuardianSkillDefinitions.sequences().bindings().get(index);var l=GuardianLoadouts.current(p);
        if(b.kind()!=l.guardianClass()||b.element()!=l.element()||!p.isAlive()||p.isSpectator()||p.containerMenu!=p.inventoryMenu
            ||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return;
        p.getPersistentData().putInt(previewKey(p),index);NativeMeleeAnimations.requestPreview(p,entry(b));
    }
    private NativeSequenceAnimations(){}
}
