package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

/** Resource-owned surface declarations; drawing only selects prepared frames. */
public final class GunSurfaceProfiles extends SimplePreparableReloadListener<Map<ResourceLocation,GunSurfaceProfiles.Profile>> {
    public record Surface(ResourceLocation color,ResourceLocation emission,boolean translucent) {}
    public record Frames(List<ResourceLocation> textures,int ticks,boolean loop,boolean sequence) {
        public Frames {textures=List.copyOf(textures);}
        ResourceLocation at(long time){
            if(textures.isEmpty())return null;
            long frame=Math.max(0,time)/ticks;
            return textures.get((int)(loop?frame%textures.size():Math.min(frame,textures.size()-1)));
        }
        Frames replace(ResourceLocation original,ResourceLocation replacement){
            if(sequence||textures.size()!=1||!textures.getFirst().equals(original))return this;
            return replacement==null?null:new Frames(List.of(replacement),ticks,loop,false);
        }
    }
    public record State(Frames color,Frames emission) {
        Surface at(ResourceLocation base,long time,boolean translucent){
            var selected=color==null?null:color.at(time);
            return new Surface(selected==null?base:selected,emission==null?null:emission.at(time),translucent);
        }
    }
    public record Profile(boolean present,boolean disabled,boolean translucent,State root,
                          Map<String,State> states,Set<String> aimOnlyBones,Set<String> translucentBones) {
        public Profile {states=Map.copyOf(states);aimOnlyBones=Set.copyOf(aimOnlyBones);translucentBones=Set.copyOf(translucentBones);}
        State state(String name){return states.getOrDefault(name,states.getOrDefault("idle",root));}
    }
    public record Dependencies(Set<ResourceLocation> colors,Set<ResourceLocation> emissions) {}
    private record Derived(ClientSkinManager.MaterialSet material,Profile profile) {}
    private record Ammo(int count,long firedAt,long fireUntil) {}
    public static final GunSurfaceProfiles INSTANCE=new GunSurfaceProfiles();
    private static final State EMPTY_STATE=new State(null,null);
    private static final Profile EMPTY=new Profile(false,false,false,EMPTY_STATE,Map.of(),Set.of(),Set.of());
    private static volatile Map<ResourceLocation,Profile> definitions=Map.of();
    private static final Map<ResourceLocation,Derived> derived=new HashMap<>();
    private static final Map<String,Ammo> AMMO=new HashMap<>();
    private static Object world;
    private static Profile activeProfile=EMPTY;
    public static Surface current;
    /** Captured local aiming progress; material bone queries consume this value. */
    public static float aiming;
    /** Aim-only cards belong to first person, never a GUI or third-person mesh. */
    public static boolean firstPerson;
    private GunSurfaceProfiles() {}

    /** Clear mutable selection/skin state without invalidating pack declarations. */
    public static void clear(){
        derived.clear();AMMO.clear();world=null;current=null;activeProfile=EMPTY;aiming=0f;firstPerson=false;
    }
    /** The material owner retires only this color's generated surface view. */
    public static void discard(ResourceLocation color){derived.remove(color);}
    @Override protected Map<ResourceLocation,Profile> prepare(ResourceManager resources,ProfilerFiller profiler){
        var prepared=new LinkedHashMap<ResourceLocation,Profile>();
        ClientSkinManager.materialResources(resources,ClientSkinManager.MaterialFiles.SURFACE).forEach((id,resource)->{
            String path=id.getPath();var base=id.withPath(path.substring(0,path.length()-".surface.json".length())+".png");
            try(var reader=resource.openAsReader()){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                var states=new LinkedHashMap<String,State>();
                for(var entry:root.entrySet())if(entry.getValue().isJsonObject())states.put(entry.getKey(),state(entry.getValue().getAsJsonObject(),resources));
                prepared.put(base,new Profile(!root.isEmpty(),flag(root,"disabled",false),flag(root,"translucent",false),
                    state(root,resources),states,bones(root,"aim_only_bones"),bones(root,"translucent_bones")));
            }catch(IOException|RuntimeException error){throw new IllegalStateException("Unable to load surface declaration "+id,error);}
        });
        return prepared;
    }
    @Override protected void apply(Map<ResourceLocation,Profile> prepared,ResourceManager resources,ProfilerFiller profiler){
        definitions=prepared;clear();
    }
    private static boolean flag(JsonObject object,String key,boolean fallback){return object.has(key)?object.get(key).getAsBoolean():fallback;}
    private static Set<String> bones(JsonObject root,String key){
        if(!root.has(key))return Set.of();var values=new HashSet<String>();
        for(var value:root.getAsJsonArray(key))values.add(value.getAsString().toLowerCase(Locale.ROOT));
        return values;
    }
    private static State state(JsonObject object,ResourceManager resources){
        int ticks=object.has("frame_ticks")?Math.clamp(object.get("frame_ticks").getAsInt(),1,200):1;
        boolean loop=flag(object,"loop",true);
        return new State(frames(object.get("color"),ticks,loop,resources),frames(object.get("emission"),ticks,loop,resources));
    }
    private static Frames frames(JsonElement value,int ticks,boolean loop,ResourceManager resources){
        if(value==null)return null;var textures=new ArrayList<ResourceLocation>();
        if(value.isJsonArray())for(var frame:value.getAsJsonArray())textures.add(ResourceLocation.parse(frame.getAsString()));
        else textures.add(ResourceLocation.parse(value.getAsString()));
        for(var texture:textures)if(DyeBlockPixels.resource(resources,texture).isEmpty())throw new IllegalArgumentException("Missing surface texture "+texture);
        return new Frames(textures,ticks,loop,value.isJsonArray());
    }
    public static boolean aiming(){return aiming>=.5f;}
    public static boolean isAimOnlyBone(String bone){return firstPerson&&bone!=null&&current!=null&&activeProfile.aimOnlyBones().contains(bone.toLowerCase(Locale.ROOT));}
    public static boolean isTranslucentBone(String bone){return bone!=null&&current!=null&&activeProfile.translucentBones().contains(bone.toLowerCase(Locale.ROOT));}
    public static boolean hasTranslucentBones(){return current!=null&&!activeProfile.translucentBones().isEmpty();}
    public static Dependencies dependencies(ResourceLocation base){
        var colors=new LinkedHashSet<ResourceLocation>();var emissions=new LinkedHashSet<ResourceLocation>();colors.add(base);
        var profile=profile(base);
        if(!profile.disabled()){
            dependencies(profile.root(),colors,emissions);
            for(var state:profile.states().values())dependencies(state,colors,emissions);
        }
        return new Dependencies(Set.copyOf(colors),Set.copyOf(emissions));
    }
    private static void dependencies(State state,Set<ResourceLocation> colors,Set<ResourceLocation> emissions){
        if(state.color()!=null)colors.addAll(state.color().textures());
        if(state.emission()!=null)emissions.addAll(state.emission().textures());
    }
    /** Factory files and generated skin textures use their respective channel identities. */
    public static ResourceLocation siblingTexture(ResourceLocation texture,String suffix){
        if(texture==null)return null;var skin=ClientSkinManager.forColor(texture);if(skin!=null)return skin.channel(suffix);
        String path=texture.getPath();return texture.withPath(path.endsWith(".png")?path.substring(0,path.length()-4)+suffix+".png":path+suffix);
    }
    public static ResourceLocation sightEmission(){
        var sight=activeProfile.states().get("sight");if(sight==null||sight.emission()==null)return null;
        var level=Minecraft.getInstance().level;return sight.emission().at(level==null?0:level.getGameTime());
    }
    private static void refreshAimState(){
        var player=Minecraft.getInstance().player;
        try{aiming=player==null?0f:IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(1f);}catch(RuntimeException error){aiming=0f;}
    }
    public static Surface select(ItemStack stack,ResourceLocation base){
        var mc=Minecraft.getInstance();if(world!=mc.level){world=mc.level;AMMO.clear();}
        var profile=profile(base);activeProfile=profile;refreshAimState();if(!profile.present()||profile.disabled())return null;
        long tick=mc.level==null?0:mc.level.getGameTime();boolean firing=false;long elapsed=0;
        String id=stack.getOrDefault(ModDataComponents.WEAPON_INSTANCE_ID.get(),"");
        if(!id.isEmpty()){
            int ammo=stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);var previous=AMMO.get(id);
            long at=previous==null?-1000:previous.firedAt();long until=previous==null?0:previous.fireUntil();
            // Remote/legacy fallback; confirmed local fire also covers infinite ammo.
            if(previous!=null&&ammo<previous.count()){at=tick;until=tick+12;}
            firing=tick<until;elapsed=Math.max(0,tick-at);if(previous==null||ammo!=previous.count()){if(AMMO.size()>256)AMMO.clear();AMMO.put(id,new Ammo(ammo,at,until));}
        }
        boolean powered=stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).getUnsafe().getBoolean("d2_surface_powered");
        boolean cooling=!firing&&profile.states().containsKey("cooling")&&elapsed>=12&&elapsed<60;
        String state=powered?"powered":firing?"firing":cooling?"cooling":"idle";
        long time=powered?tick:firing?elapsed:cooling?elapsed-12:tick;
        return profile.state(state).at(base,time,profile.translucent());
    }
    public static void fired(ItemStack stack){
        var mc=Minecraft.getInstance();if(world!=mc.level){world=mc.level;AMMO.clear();}
        String id=stack.getOrDefault(ModDataComponents.WEAPON_INSTANCE_ID.get(),"");if(id.isEmpty()||mc.level==null)return;
        long tick=mc.level.getGameTime();if(AMMO.size()>256)AMMO.clear();AMMO.put(id,new Ammo(stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0),tick,tick+12));
    }
    public static Surface preview(ResourceLocation base,long elapsed,boolean powered){
        var profile=profile(base);activeProfile=profile;refreshAimState();if(!profile.present()||profile.disabled())return null;
        boolean cooling=profile.states().containsKey("cooling")&&elapsed>=12&&elapsed<60;
        String state=powered?"powered":elapsed>=0&&elapsed<12?"firing":cooling?"cooling":"idle";
        long time=powered?System.nanoTime()/50_000_000L:Math.max(0,cooling?elapsed-12:elapsed);
        return profile.state(state).at(base,time,profile.translucent());
    }
    private static Profile profile(ResourceLocation base){
        var skin=ClientSkinManager.forColor(base);if(skin==null)return definitions.getOrDefault(base,EMPTY);
        var cached=derived.get(base);if(cached!=null&&cached.material()==skin)return cached.profile();
        var source=skin.key().request().base();var original=profile(source);var states=new LinkedHashMap<String,State>();
        original.states().forEach((name,state)->states.put(name,remap(state,source,skin)));
        var root=remap(original.root(),source,skin);
        if(skin.emission()!=null){
            var idle=states.getOrDefault("idle",EMPTY_STATE);
            if(idle.emission()==null)states.put("idle",new State(idle.color(),new Frames(List.of(skin.emission()),1,true,false)));
        }
        boolean enabled=skin.dynamicEmission()!=null||skin.emission()!=null;
        var result=new Profile(original.present()||enabled,original.disabled()&&!enabled,original.translucent(),root,states,original.aimOnlyBones(),original.translucentBones());
        derived.put(base,new Derived(skin,result));return result;
    }
    private static State remap(State state,ResourceLocation source,ClientSkinManager.MaterialSet skin){
        var color=state.color()==null?null:state.color().replace(source,skin.color());
        var emission=state.emission()==null?null:state.emission().replace(siblingTexture(source,"_emission"),skin.emission());
        return new State(color,emission);
    }
}
