package com.atlanticpho.destiny2mod.client.gui;
import com.atlanticpho.destiny2mod.menu.CatalogSourcePacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.*;
/** Per-screen reply matching prevents an old item's response replacing a new selection. */
public final class CatalogSources {
    public record Row(String kind,String title,String detail,String reference) {}
    private static int nextSequence;
    private int sequence,page,pages=1,total=-1;
    private String item="";
    private List<Row> rows=List.of();
    public void select(ItemStack stack){String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();if(!id.equals(item)){item=id;request(0);}}
    public void refresh(){if(!item.isEmpty()){sequence=++nextSequence;NetworkHandler.sendToServer(new CatalogSourcePacket.Query(item,page,sequence));}}
    public void turn(int delta){int next=Math.clamp(page+delta,0,pages-1);if(total>=0&&next!=page)request(next);}
    private void request(int value){page=value;sequence=++nextSequence;total=-1;rows=List.of();NetworkHandler.sendToServer(new CatalogSourcePacket.Query(item,page,sequence));}
    public static void receive(CompoundTag data){var mc=Minecraft.getInstance();if(mc.screen instanceof GuardianRecordsScreen screen)screen.sources.accept(data);}
    private void accept(CompoundTag data){
        if(data.getInt("Sequence")!=sequence||!data.getString("Item").equals(item))return;
        page=data.getInt("Page");pages=data.getInt("Pages");total=data.getInt("Total");var result=new ArrayList<Row>();
        for(var value:data.getList("Rows",Tag.TAG_COMPOUND)){
            var row=(CompoundTag)value;Component title=Component.Serializer.fromJson(row.getString("Title"),Minecraft.getInstance().level.registryAccess());
            result.add(new Row(row.getString("Kind"),title==null?"":title.getString(),row.getString("Detail"),row.getString("Reference")));
        }rows=List.copyOf(result);
    }
    public List<Row> rows(){return rows;}public int page(){return page;}public int pages(){return pages;}public int total(){return total;}
    public static List<Component> tooltip(Row row){
        var result=new ArrayList<Component>();result.add(InspectTheme.face(row.title(),false));result.add(InspectTheme.face(row.detail(),false));
        if(row.kind().equals("recipe")){
            var mc=Minecraft.getInstance();var id=ResourceLocation.tryParse(row.reference());
            if(id!=null&&mc.level!=null)mc.level.getRecipeManager().byKey(id).ifPresent(holder->{
                for(var ingredient:holder.value().getIngredients()){
                    if(ingredient.isEmpty())continue;var choices=ingredient.getItems();
                    String names=Arrays.stream(choices).map(s->s.getHoverName().getString()).distinct().limit(4).collect(java.util.stream.Collectors.joining(" / "));
                    result.add(InspectTheme.face(names+(choices.length>4?" …":""),false));
                }
            });
        }
        result.add(InspectTheme.face(row.reference(),false));return result;
    }
}
