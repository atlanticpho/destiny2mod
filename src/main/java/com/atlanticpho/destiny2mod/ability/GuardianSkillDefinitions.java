package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.google.gson.stream.JsonReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/** Bundled common catalogue. Client labels and requests are never the validation authority. */
public final class GuardianSkillDefinitions {
    public record Entry(GuardianClass guardianClass,GuardianElement element,String category,long inventoryHash,
        String name,String nameZh,String descriptionZh,int aspectCapacity,int fragmentCost,boolean runtimeAvailable){}
    private static final int ELEMENT_COUNT=GuardianElement.values().length;
    private static final int BRANCH_COUNT=GuardianClass.values().length*ELEMENT_COUNT;
    private static int branch(GuardianClass kind,GuardianElement element){return kind.ordinal()*ELEMENT_COUNT+element.ordinal();}
    // Profile parsers read the ordered entries before implementation binding.
    // Both tables use the same row number. No temporary lookup key or second index.
    private static final class Metadata {
        static final Long2IntOpenHashMap[] SLOTS=new Long2IntOpenHashMap[BRANCH_COUNT];
        static final List<Entry> VALUES=loadMetadata();
        static int row(GuardianClass kind,GuardianElement element,long hash){
            if(kind==null||element==null)return -1;
            return SLOTS[branch(kind,element)].get(hash);
        }
    }
    private record Binding(String category,boolean available,NativeMeleeAnimations.Release release){}
    record Components(NativeHunterSuperMovement.Profile hunterMovement,NativeSolarSuperMovement.Profile solarMovement,
                      NativeWarlockSuperMovement.Tuning warlockMovement,NativeArcStaffAttackSource.Definition staffAttacks){}
    private record Catalogue(Binding[] bindings,int gameplayCount,
                             List<GuardianMobility.Option>[] movement,List<Entry>[] grenades,
                             Long2ObjectMap<Components> components,
                             NativeSequenceAnimations.Data sequences,WarlockGlideExitRules.Sources glideExits,
                             GuardianAdditionalComponents.Data additionalComponents){}
    private static final class Compiled {static final Catalogue VALUE=compile(Metadata.VALUES);}
    private static final NativeMeleeAnimations.Release NO_RELEASE=new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.NONE,-1);

    public static void register(IEventBus bus){
        // Common setup publishes real implementation bindings before player/UI input.
        bus.addListener((FMLCommonSetupEvent event)->event.enqueueWork(()->{catalogue();GuardianBranchPreview.prepare();}));
    }
    private static Catalogue catalogue(){return Compiled.VALUE;}
    private static List<Entry> loadMetadata(){
        for(int i=0;i<BRANCH_COUNT;i++){
            var slots=new Long2IntOpenHashMap();
            slots.defaultReturnValue(-1);
            Metadata.SLOTS[i]=slots;
        }
        var definitions=new ArrayList<Entry>();
        try(var stream=GuardianSkillDefinitions.class.getResourceAsStream("/data/destiny2mod/guardian_skill_definitions.json");
            var reader=new JsonReader(new InputStreamReader(stream,StandardCharsets.UTF_8))){
            reader.beginObject();
            while(reader.hasNext()){
                if(!reader.nextName().equals("entries")){reader.skipValue();continue;}
                reader.beginArray();
                while(reader.hasNext()){
                    GuardianClass kind=null;
                    GuardianElement element=null;
                    String category=null,name=null,nameZh=null,description=null;
                    long hash=0;
                    int capacity=0,cost=0;
                    boolean available=false;
                    reader.beginObject();
                    while(reader.hasNext())switch(reader.nextName()){
                        case "character_class" -> kind=GuardianClass.valueOf(reader.nextString().toUpperCase(java.util.Locale.ROOT));
                        case "element" -> element=GuardianElement.byId(reader.nextString()).orElseThrow();
                        case "category" -> category=reader.nextString();
                        case "inventory_hash" -> hash=reader.nextLong();
                        case "name" -> name=reader.nextString();
                        case "name_zh" -> nameZh=reader.nextString();
                        case "description_zh" -> description=reader.nextString();
                        case "aspect_capacity" -> capacity=reader.nextInt();
                        case "fragment_cost" -> cost=reader.nextInt();
                        case "runtime_available" -> available=reader.nextBoolean();
                        default -> reader.skipValue();
                    }
                    reader.endObject();
                    available=available||element==GuardianElement.STASIS&&StasisPassives.implemented(category,hash)
                            ||element==GuardianElement.SOLAR&&SolarPassives.implemented(category,hash)
                            ||element==GuardianElement.ARC&&ArcPassives.implemented(category,hash);
                    Metadata.SLOTS[branch(kind,element)].put(hash,definitions.size());
                    definitions.add(new Entry(kind,element,category,hash,name,nameZh,description,
                            category.equals("aspect")?capacity:0,category.equals("fragment")?cost:0,available));
                }
                reader.endArray();
            }
            reader.endObject();
        }catch(java.io.IOException e){throw new IllegalStateException("Cannot read common Guardian definitions",e);}
        return java.util.Collections.unmodifiableList(definitions);
    }
    public static java.util.Collection<Entry> entries(){return Metadata.VALUES;}
    public static Optional<Entry> entry(GuardianClass kind,GuardianElement element,long hash){
        int row=Metadata.row(kind,element,hash);
        return row<0?Optional.empty():Optional.of(Metadata.VALUES.get(row));
    }
    public static Optional<Entry> find(GuardianClass kind,GuardianElement element,String category,long hash){
        int row=Metadata.row(kind,element,hash);
        if(row<0)return Optional.empty();
        var entry=Metadata.VALUES.get(row);
        return entry.category().equals(category)?Optional.of(entry):Optional.empty();
    }
    public static int capacity(GuardianLoadout loadout){
        int capacity=0;for(long hash:loadout.aspects())if(hash!=0){
            var definition=find(loadout.guardianClass(),loadout.element(),"aspect",hash);if(definition.isEmpty())return -1;
            capacity+=definition.get().aspectCapacity();
        }return capacity;
    }
    public static int cost(GuardianLoadout loadout){
        int cost=0;for(long hash:loadout.fragments()){
            var definition=find(loadout.guardianClass(),loadout.element(),"fragment",hash);if(definition.isEmpty())return -1;
            cost+=definition.get().fragmentCost();
        }return cost;
    }
    public static boolean valid(GuardianLoadout loadout){int capacity=capacity(loadout),cost=cost(loadout);return capacity>=0&&cost>=0&&cost<=capacity;}
    public static boolean runtimeAvailable(GuardianLoadout loadout,String category,long hash){
        int row=Metadata.row(loadout.guardianClass(),loadout.element(),hash);
        if(row<0)return false;
        var binding=catalogue().bindings()[row];
        return binding.available()&&binding.category().equals(category);
    }
    static NativeMeleeAnimations.Release release(NativeMeleeAnimations.Entry entry){
        int row=Metadata.row(entry.kind(),entry.element(),entry.inventoryHash());
        return row<0?NO_RELEASE:catalogue().bindings()[row].release();
    }
    static List<GuardianMobility.Option> movementOptions(GuardianClass kind,GuardianElement element){
        return catalogue().movement()[branch(kind,element)];
    }
    static List<Entry> grenadeOptions(GuardianClass kind,GuardianElement element){
        return catalogue().grenades()[branch(kind,element)];
    }
    static Components components(long inventoryHash){return catalogue().components().get(inventoryHash);}
    static NativeHunterSuperMovement.Profile hunterMovement(long inventoryHash){
        var components=components(inventoryHash);return components==null?null:components.hunterMovement();
    }
    static NativeSolarSuperMovement.Profile solarMovement(long inventoryHash){
        var components=components(inventoryHash);return components==null?null:components.solarMovement();
    }
    static NativeWarlockSuperMovement.Tuning warlockMovement(long inventoryHash){
        var components=components(inventoryHash);return components==null?null:components.warlockMovement();
    }
    static NativeArcStaffAttackSource.Definition staffAttacks(long inventoryHash){
        var components=components(inventoryHash);return components==null?null:components.staffAttacks();
    }
    static NativeSequenceAnimations.Data sequences(){return catalogue().sequences();}
    static WarlockGlideExitRules.Sources glideExits(){return catalogue().glideExits();}
    static GuardianAdditionalComponents.Data additionalComponents(){return catalogue().additionalComponents();}
    @SuppressWarnings("unchecked")
    private static Catalogue compile(List<Entry> metadata){
        var bindings=new Binding[metadata.size()];
        int gameplayCount=0;
        var movement=(List<GuardianMobility.Option>[])new List<?>[BRANCH_COUNT];
        var grenades=(List<Entry>[])new List<?>[BRANCH_COUNT];
        for(int row=0;row<metadata.size();row++){
            var definition=metadata.get(row);long hash=definition.inventoryHash();
            var release=NO_RELEASE;boolean implementation=false;
            switch(definition.category()){
                case "melee"->{
                    var profile=NativeMeleeGameplay.profile(hash);
                    if(profile!=null)release=new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.MELEE,profile.releaseTick());
                    implementation=profile!=null||hash==1139822081L||hash==2716335211L;
                }
                case "grenade"->{
                    var profile=NativeGrenadeGameplay.profile(hash);
                    implementation=NativeGrenadeAnimations.existingGameplay(definition)
                        ||profile!=null&&profile.element()==definition.element();
                    if(implementation){
                        int slot=branch(definition.guardianClass(),definition.element());
                        if(grenades[slot]==null)grenades[slot]=new ArrayList<>();
                        grenades[slot].add(definition);
                    }
                    if(profile!=null)release=new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.GRENADE,profile.releaseTick());
                }
                case "class"->{
                    var profile=NativeClassGameplay.profile(hash);implementation=profile!=null;
                    if(profile!=null)release=new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.CLASS,profile.releaseTick());
                }
                case "super"->{
                    var direct=NativeSuperGameplay.profile(hash);
                    if(direct!=null)release=new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.SUPER,direct.releaseTick());
                    else{
                        var roaming=NativeRoamingSupers.profile(hash);
                        if(roaming!=null)release=new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.ROAMING,roaming.releaseTick());
                    }
                    implementation=release.kind()!=NativeMeleeAnimations.Gameplay.NONE;
                }
                case "movement"->{
                    var option=GuardianMobility.bind(definition);implementation=option!=null;
                    if(option!=null){
                        int slot=branch(definition.guardianClass(),definition.element());
                        if(movement[slot]==null)movement[slot]=new ArrayList<>();
                        movement[slot].add(option);
                    }
                }
            }
            bindings[row]=new Binding(definition.category(),definition.runtimeAvailable()||implementation,release);
            if(release.kind()!=NativeMeleeAnimations.Gameplay.NONE)gameplayCount++;
        }
        var byMode=Comparator.comparingInt((GuardianMobility.Option option)->option.mode().ordinal());
        for(int slot=0;slot<BRANCH_COUNT;slot++){
            if(movement[slot]==null)movement[slot]=List.of();
            else{
                movement[slot].sort(byMode);
                movement[slot]=List.copyOf(movement[slot]);
            }
            grenades[slot]=grenades[slot]==null?List.of():NativeGrenadeAnimations.ordered(grenades[slot]);
        }
        var components=compileComponents();var sequences=NativeSequenceAnimations.loadDefinitions();
        var glideExits=WarlockGlideExitRules.loadDefinitions();
        var additional=GuardianAdditionalComponents.loadDefinitions(sequences);
        return new Catalogue(bindings,gameplayCount,movement,grenades,components,sequences,glideExits,additional);
    }
    private static Long2ObjectMap<Components> compileComponents(){
        var components=new Long2ObjectOpenHashMap<Components>();
        NativeHunterSuperMovement.loadDefinitions(components);
        NativeSolarSuperMovement.loadDefinitions(components);
        NativeWarlockSuperMovement.loadDefinitions(components);
        NativeArcStaffAttackSource.loadDefinitions(components);
        return components;
    }
    public static Map<String,Integer> resourceSnapshot(){
        var catalogue=catalogue();
        int movementGroups=0;
        for(var options:catalogue.movement())if(!options.isEmpty())movementGroups++;
        return Map.of("metadata_entries",Metadata.VALUES.size(),"compiled_entries",catalogue.bindings().length,
            "gameplay_bindings",catalogue.gameplayCount(),"movement_groups",movementGroups,
            "component_owners",catalogue.components().size(),"sequence_bindings",catalogue.sequences().bindings().size(),
            "glide_exit_contexts",catalogue.glideExits().timings().size()+(catalogue.glideExits().daybreak()==null?0:1));
    }
    private GuardianSkillDefinitions(){}
}
