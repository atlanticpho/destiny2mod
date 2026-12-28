package com.atlanticpho.destiny2mod.sanctuary.quest;

import java.util.*;
import net.minecraft.nbt.*;

/** Immutable, validated resource-version definition, copied into accepted task ownership. */
public record QuestDefinition(String id, String vendor, String kind, String title, String description,
        String icon, String unavailableReason, String completionActivity, List<Objective> objectives, Reward reward) {
    public QuestDefinition {
        objectives=List.copyOf(objectives);
        if(id.isBlank()||vendor.isBlank()||title.isBlank()||!Set.of("daily","weekly","activity").contains(kind)
                ||objectives.isEmpty()||objectives.size()>12) throw new IllegalArgumentException("Invalid quest "+id);
    }
    public boolean available(){return unavailableReason.isBlank();}
    public record Objective(String event,String text,int target,Set<String> anyOf,Set<String> allOf,
            boolean distinct,int distinctMinimum,double minDistance,int maxY) {
        public Objective {
            anyOf=Set.copyOf(anyOf);allOf=Set.copyOf(allOf);
            if(!Double.isFinite(minDistance)||event.isBlank()||text.isBlank()||target<1||target>100000||distinctMinimum<1||distinctMinimum>100000)throw new IllegalArgumentException("Invalid objective "+text);
        }
        public boolean matches(String event,Set<String> tags,double distance,int y){
            if(!this.event.equals(event)||!(distance>=minDistance)||y>maxY)return false;
            return (anyOf.isEmpty()||!Collections.disjoint(anyOf,tags))&&tags.containsAll(allOf);
        }
    }
    // A saved ID may outlive its registration. Keep its identity distinct from explicit air.
    public record ItemReward(String item,int count,net.minecraft.world.item.Item resolved) {
        public ItemReward(String item,int count){this(item,count,net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.ResourceLocation.parse(item)).orElse(null));}
        public ItemReward {if(item.isBlank()||count<1||count>4096)throw new IllegalArgumentException("Invalid reward item");}
    }
    public record Reward(int reputation,int glimmer,int dust,List<ItemReward> items,boolean armor) {
        public Reward {
            items=List.copyOf(items);
            if(reputation<0||glimmer<0||dust<0)throw new IllegalArgumentException("Negative reward");
        }
    }
    public CompoundTag save(){
        var n=new CompoundTag();n.putString("Id",id);n.putString("Vendor",vendor);n.putString("Kind",kind);
        n.putString("Title",title);n.putString("Description",description);n.putString("Icon",icon);
        n.putString("UnavailableReason",unavailableReason);n.putString("CompletionActivity",completionActivity);
        var os=new ListTag();for(var o:objectives){var t=new CompoundTag();t.putString("Event",o.event);t.putString("Text",o.text);
            t.putInt("Target",o.target);t.put("AnyOf",sortedStrings(o.anyOf));t.put("AllOf",sortedStrings(o.allOf));t.putBoolean("Distinct",o.distinct);
            t.putInt("DistinctMinimum",o.distinctMinimum);
            t.putDouble("MinDistance",o.minDistance);t.putInt("MaxY",o.maxY);os.add(t);}n.put("Objectives",os);
        var r=new CompoundTag();r.putInt("Reputation",reward.reputation);r.putInt("Glimmer",reward.glimmer);
        r.putInt("Dust",reward.dust);r.putBoolean("Armor",reward.armor);var items=new ListTag();
        for(var item:reward.items){var t=new CompoundTag();t.putString("Item",item.item);t.putInt("Count",item.count);items.add(t);}
        r.put("Items",items);n.put("Reward",r);return n;
    }
    public static QuestDefinition load(CompoundTag n){
        var os=new ArrayList<Objective>();for(var raw:n.getList("Objectives",Tag.TAG_COMPOUND)){var t=(CompoundTag)raw;
            os.add(new Objective(t.getString("Event"),t.getString("Text"),t.getInt("Target"),readStrings(t,"AnyOf"),
                readStrings(t,"AllOf"),t.getBoolean("Distinct"),t.contains("DistinctMinimum")?t.getInt("DistinctMinimum"):1,t.getDouble("MinDistance"),t.getInt("MaxY")));}
        var r=n.getCompound("Reward");var items=new ArrayList<ItemReward>();
        for(var raw:r.getList("Items",Tag.TAG_COMPOUND)){var t=(CompoundTag)raw;items.add(new ItemReward(t.getString("Item"),t.getInt("Count")));}
        return new QuestDefinition(n.getString("Id"),n.getString("Vendor"),n.getString("Kind"),n.getString("Title"),
            n.getString("Description"),n.getString("Icon"),n.getString("UnavailableReason"),n.getString("CompletionActivity"),
            os,new Reward(r.getInt("Reputation"),r.getInt("Glimmer"),r.getInt("Dust"),items,r.getBoolean("Armor")));
    }
    private static ListTag sortedStrings(Set<String> values){
        var result=new ListTag();
        var sorted=values.toArray(String[]::new);
        Arrays.sort(sorted);
        for(var value:sorted)result.add(StringTag.valueOf(value));
        return result;
    }
    static ListTag strings(Collection<String> values){var n=new ListTag();for(var s:values)n.add(StringTag.valueOf(s));return n;}
    static Set<String> readStrings(CompoundTag n,String key){var out=new LinkedHashSet<String>();for(var t:n.getList(key,Tag.TAG_STRING))out.add(t.getAsString());return out;}
}

