package com.atlanticpho.destiny2mod.collection;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
public final class CollectionItems {
    public static Map<String,Holder<Item>> register(){
        var items=new LinkedHashMap<String,Holder<Item>>();
        CollectionCatalogue.ENTRIES.forEach((id,entry)->items.put(id,ModRegistry.ITEMS.register(id,()->new CollectionItem(entry))));
        return Collections.unmodifiableMap(items);
    }
    private CollectionItems(){}
}
