package com.atlanticpho.destiny2mod.menu;

import com.google.gson.Gson;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Common catalogue. IDs, not positions or translated names, survive catalogue changes. */
public final class GuardianNamecards {
    public record Card(String id,String group,String title,String english,String description,String detail,
                       String event,String key,int colour,String item) {}
    public static final List<Card> CARDS;
    private static final Map<String,Card> BY_ID;
    private static final Map<String,Card> CLASSES,WEEKLIES;
    static final Map<ResourceLocation,Card> ADVANCEMENTS,ITEMS;
    static {
        try(var stream=GuardianNamecards.class.getResourceAsStream("/data/destiny2mod/namecards.json");
            var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
            CARDS=List.of(new Gson().fromJson(reader,Card[].class));
        }catch(IOException ex){throw new UncheckedIOException(ex);}
        BY_ID=HashMap.newHashMap(CARDS.size());
        CLASSES=new HashMap<>();
        WEEKLIES=new HashMap<>();
        ADVANCEMENTS=new HashMap<>();
        ITEMS=new HashMap<>();
        for(Card card:CARDS){
            BY_ID.put(card.id,card);
            if(!card.item.isBlank())ITEMS.put(ResourceLocation.parse(card.item),card);
            switch(card.event){
                case "class" -> CLASSES.put(card.key,card);
                case "weekly" -> WEEKLIES.put(card.key,card);
                case "advancement" -> ADVANCEMENTS.put(ResourceLocation.parse(card.key),card);
                default -> throw new IllegalArgumentException("Unknown namecard event "+card.event);
            }
        }
    }
    private GuardianNamecards(){}
    public static Card card(String id){return BY_ID.get(id);}
    public static Card initial(String kind){return CLASSES.get(kind);}
    public static Card weekly(String task){return WEEKLIES.get(task);}
    public static final State EMPTY=new State(List.of(),"");
    public static final Codec<State> CODEC=RecordCodecBuilder.create(instance->instance.group(
            Codec.STRING.listOf().fieldOf("unlocked").forGetter(State::unlocked),
            Codec.STRING.fieldOf("equipped").forGetter(State::equipped)).apply(instance,State::new));

    public record State(List<String> unlocked,String equipped) {
        public State {
            unlocked=List.copyOf(new LinkedHashSet<>(unlocked));
            if(!BY_ID.containsKey(equipped)||!unlocked.contains(equipped))equipped="";
        }
        public State grant(Card card){
            if(card==null)return this;
            boolean setDefault=card.event.equals("class")&&equipped.isEmpty();
            if(unlocked.contains(card.id))return setDefault?equip(card.id):this;
            var next=new ArrayList<>(unlocked);next.add(card.id);
            return new State(next,setDefault?card.id:equipped);
        }
        State restore(Card initial,java.util.function.Predicate<ResourceLocation> done,Iterable<ResourceLocation> held){
            State result=grant(initial);
            for(var entry:ADVANCEMENTS.entrySet()){
                if(!result.unlocked.contains(entry.getValue().id)&&done.test(entry.getKey()))
                    result=result.grant(entry.getValue());
            }
            for(var id:held)result=result.grant(ITEMS.get(id));
            return result;
        }
        public State equip(String id){
            if(id.equals(equipped)||!BY_ID.containsKey(id)||!unlocked.contains(id))return this;
            return new State(unlocked,id);
        }
        public CompoundTag snapshot(){
            var tag=new CompoundTag();var items=new ListTag();
            for(String id:unlocked)items.add(StringTag.valueOf(id));
            tag.put("Unlocked",items);tag.putString("Equipped",equipped);
            return tag;
        }
        public static State read(CompoundTag tag){
            var ids=new ArrayList<String>();
            for(var item:tag.getList("Unlocked",Tag.TAG_STRING))ids.add(item.getAsString());
            return new State(ids,tag.getString("Equipped"));
        }
    }
}
