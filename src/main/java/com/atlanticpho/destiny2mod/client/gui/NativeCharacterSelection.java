package com.atlanticpho.destiny2mod.client.gui;

import com.google.gson.JsonParser;
import com.atlanticpho.destiny2mod.menu.GuardianNamecards;
import com.google.gson.JsonArray;
import com.atlanticpho.destiny2mod.config.ClientConfig.EmoteDirection;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.mobility.EmoteService;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.IOException;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Appearance-page inventory buckets from 80A9FE30. These are instances of the
 * same original inventory_bucket as equipment, not an invented child screen.
 * Reload resolves the source cards and text identities; the page supplies its
 * actual MC inventory snapshot. Ownership and action dispatch remain with that
 * host, so merely displaying an entry never equips or performs it. */
final class NativeCharacterSelection {
    record Entry(String key,Long inventoryHash,NativeCharacterOptions.IconCard art,String tooltip,int emoteAction,Long plugCategory) {}
    record Socket(int index,long type,int category,long accepted,Map<GuardianClass,List<Entry>> choices) {}
    record Bucket(String key,Long categoryHash,boolean left,Entry sourceEntry,List<Entry> inventory,boolean replacementGrid) {}
    // Screen coordinates are from the supplied collection footage at 04:11.
    // Socket indices remain distinct from the MC directional key mapping.
    record CollectionLayout(int columns,int rows,float x,float y,float pitch,float card,float centreX,float centreY,
                            float radius,float keyRadius,float titleX,float titleY) {
        private static final EmoteDirection[] DIRECTIONS=EmoteDirection.values();
        int capacity(){return columns*rows;}
        int turn(int first,int count,int step){
            if(count<=capacity())return 0;
            return Math.clamp(first+step*capacity(),0,(count-1)/capacity()*capacity());
        }
        float x(int i){return x+i%columns*pitch;}
        float y(int i){return y+i/columns*pitch;}
        int cell(float mx,float my,int count){
            if(mx<x||my<y)return -1;
            int col=(int)((mx-x)/pitch),row=(int)((my-y)/pitch);
            if(col>=columns||row>=rows)return -1;
            int i=row*columns+col;
            return i<count&&mx<x(i)+card&&my<y(i)+card?i:-1;
        }
        float x(EmoteDirection d,float r){return centreX+switch(d){case RIGHT->r;case LEFT->-r;default->0;};}
        float y(EmoteDirection d,float r){return centreY+switch(d){case DOWN->r;case UP->-r;default->0;};}
        EmoteDirection direction(float mx,float my){
            for(var d:DIRECTIONS){
                if(Math.abs(mx-x(d,radius))<card/2&&Math.abs(my-y(d,radius))<card/2)return d;
                if(Math.abs(mx-x(d,keyRadius))<keyRadius/2&&Math.abs(my-y(d,keyRadius))<keyRadius/2)return d;
            }
            return null;
        }
    }
    record Prepared(Map<String,Entry> entries,Map<String,Bucket> buckets,List<Entry> sparrows,List<Socket> sockets,
                    CollectionLayout layout,Map<GuardianClass,List<Entry>> collection,List<Entry> finishers) {
        // The server owns the equipped ID and unlock order. MC entries have
        // no source inventory hash. Their ID remains the actual packet key.
        Bucket emblems(GuardianNamecards.State state){
            var equipped=entries.get("namecard/"+state.equipped());
            var inventory=new ArrayList<Entry>();
            for(String id:state.unlocked()){
                var entry=entries.get("namecard/"+id);
                if(entry!=null&&entry!=equipped)inventory.add(entry);
            }
            return new Bucket("emblem",null,true,equipped,List.copyOf(inventory),true);
        }
        Entry resolveSlot(GuardianClass kind,EmoteDirection direction,String key){
            Entry entry=entries.get(key);
            return entry!=null&&availableEmoteActions(direction.ordinal(),kind).contains(entry)?entry:null;
        }
        /** Existing MC actions prepared for the emote collection host. These
         * are not replacement Emote Collection items in the appearance bucket. */
        List<Entry> availableEmoteActions(int slot,GuardianClass guardianClass){return sockets.get(slot).choices.get(guardianClass);}
        /** The current MC mobility service owns one fixed vehicle. It does not
         * also appear as an unequipped replacement in its inventory bucket. */
        Entry currentSparrow(){return sparrows.getFirst();}
    }

    static Prepared prepare(ResourceManager manager,NativeCharacterOptions.Prepared options,
                            NativeItemTooltip.Prepared tooltips,Map<String,ResourceLocation> sprites)throws IOException {
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/selection_entries.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            var entries=new HashMap<String,Entry>();
            for(var field:root.getAsJsonObject("entries").entrySet()){
                var row=field.getValue().getAsJsonObject();
                var art=options.optionCards().get(row.get("card").getAsString());
                String tooltip=row.get("tooltip").getAsString();
                int action=row.has("mc_emote_action")?row.get("mc_emote_action").getAsInt():-1;
                if(action!=-1&&!com.atlanticpho.destiny2mod.mobility.EmoteDefinitions.requestable(action))
                    throw new IOException("Unsupported MC emote action for "+field.getKey());
                Long category=row.has("plug_category")?Long.parseUnsignedLong(row.get("plug_category").getAsString(),16):null;
                entries.put(field.getKey(),new Entry(field.getKey(),row.get("inventory_hash").getAsLong(),art,tooltip,action,category));
            }
            for(var card:GuardianNamecards.CARDS){
                String key="namecard/"+card.id();
                var art=new NativeCharacterOptions.IconCard(sprites.get("namecards/"+card.id()+"/icon"),null);
                entries.put(key,new Entry(card.id(),null,art,key,-1,null));
            }
            for(var item:com.atlanticpho.destiny2mod.collection.CollectionCatalogue.ENTRIES.values()){
                if(item.kind().equals("emote"))continue;
                var art=new NativeCharacterOptions.IconCard(ResourceLocation.fromNamespaceAndPath("destiny2mod","collection/"+item.id()),null);
                entries.put(item.id(),new Entry(item.id(),item.inventoryHash(),art,null,-1,null));
            }
            var vehicles=resolve(root.getAsJsonObject("mc_choices").getAsJsonArray("sparrows"),entries);
            var buckets=new HashMap<String,Bucket>();
            for(var field:root.getAsJsonObject("buckets").entrySet()){
                var row=field.getValue().getAsJsonObject();var entry=entries.get(row.get("item_entry").getAsString());
                // The collection itself is equipped. Its plugs belong only to its socket editor.
                boolean vehicle=field.getKey().equals("sparrows");
                if(vehicle&&(vehicles.isEmpty()||vehicles.getFirst()!=entry))throw new IOException("Missing equipped vehicle");
                var inventory=vehicle?vehicles.subList(1,vehicles.size()):List.<Entry>of();
                buckets.put(field.getKey(),new Bucket(field.getKey(),Long.parseUnsignedLong(row.get("category_hash").getAsString(),16),row.get("left").getAsBoolean(),entry,inventory,vehicle));
            }
            var choices=root.getAsJsonObject("mc_choices");var emotes=new EnumMap<GuardianClass,List<Entry>>(GuardianClass.class);
            for(var guardianClass:GuardianClass.values())
                emotes.put(guardianClass,resolve(choices.getAsJsonObject("emotes").getAsJsonArray(guardianClass.getSerializedName()),entries));
            var collection=root.getAsJsonObject("collection");
            // Preserve class-specific plugs (including their original tooltips). The
            // additional MC actions use the same directional sockets as this collection.
            var originals=new java.util.HashSet<Long>();
            emotes.values().forEach(list->list.forEach(e->originals.add(e.inventoryHash)));
            var additional=new ArrayList<Entry>();
            long category=Long.parseUnsignedLong(collection.getAsJsonArray("sockets").get(0)
                    .getAsJsonObject().get("accepted_plug_category").getAsString(),16);
            for(var item:com.atlanticpho.destiny2mod.collection.CollectionCatalogue.ENTRIES.values()){
                if(!item.kind().equals("emote")||originals.contains(item.inventoryHash()))continue;
                String key="collection/"+item.id();
                var art=new NativeCharacterOptions.IconCard(ResourceLocation.fromNamespaceAndPath("destiny2mod",key),null);
                var entry=new Entry(key,item.inventoryHash(),art,null,item.action(),category);
                entries.put(key,entry);
                additional.add(entry);
            }
            emotes.replaceAll((kind,list)->{
                var expanded=new ArrayList<>(list);
                for(var entry:additional)
                    if(com.atlanticpho.destiny2mod.mobility.EmoteDefinitions.variant(entry.emoteAction,kind.getSerializedName())!=null)
                        expanded.add(entry);
                return expanded;
            });
            var sockets=new ArrayList<Socket>();
            for(var value:collection.getAsJsonArray("sockets")){
                var row=value.getAsJsonObject();
                int slot=row.get("slot").getAsInt();
                long type=Long.parseUnsignedLong(row.get("socket_type_hash").getAsString(),16);
                long accepted=Long.parseUnsignedLong(row.get("accepted_plug_category").getAsString(),16);
                var eligible=new EnumMap<GuardianClass,List<Entry>>(GuardianClass.class);
                emotes.forEach((kind,available)->eligible.put(kind,available.stream()
                        .filter(plug->plug.plugCategory!=null&&plug.plugCategory==accepted).toList()));
                sockets.add(new Socket(slot,type,row.get("category").getAsInt(),accepted,Map.copyOf(eligible)));
            }
            var layout=collection.getAsJsonObject("reference_layout");
            float scale=360/NativeSubclassScene.positive(layout.get("height"));
            var geometry=new CollectionLayout(layout.get("columns").getAsInt(),layout.get("rows").getAsInt(),
                    layout.get("x").getAsFloat()*scale,layout.get("y").getAsFloat()*scale,options.grid().cell(),options.grid().card(),
                    layout.get("centre_x").getAsFloat()*scale,layout.get("centre_y").getAsFloat()*scale,
                    layout.get("radius").getAsFloat()*scale,layout.get("key_radius").getAsFloat()*scale,
                    layout.get("title_x").getAsFloat()*scale,layout.get("title_y").getAsFloat()*scale);
            if(geometry.columns<1||geometry.rows<1||geometry.radius<=geometry.keyRadius||geometry.keyRadius<=0)throw new IOException("Invalid collection geometry");
            var catalogue=new EnumMap<GuardianClass,List<Entry>>(GuardianClass.class);
            for(var kind:GuardianClass.values()){
                var displayed=emotes.get(kind).stream().filter(e->sockets.stream().anyMatch(slot->slot.choices.get(kind).contains(e))).distinct().toList();
                catalogue.put(kind,displayed);
            }
            var finishers=resolve(root.getAsJsonArray("finisher_catalogue"),entries);
            return new Prepared(Map.copyOf(entries),Map.copyOf(buckets),vehicles,List.copyOf(sockets),geometry,Map.copyOf(catalogue),finishers);
        }
    }
    private static List<Entry> resolve(JsonArray names,Map<String,Entry> entries)throws IOException {
        var result=new ArrayList<Entry>(names.size());
        for(var name:names)result.add(entries.get(name.getAsString()));
        return List.copyOf(result);
    }

    /** One visible bucket retains its native expansion. The supplied list is an
     * immutable inventory snapshot owned by the page, not a list manufactured
     * from all source assets or padded to fill the original nine cells. */
    static final class Instance {
        private final NativeCharacterOptions.Grid grid=new NativeCharacterOptions.Grid();
        private List<Entry> entries=List.of();
        private int page;
        void update(Bucket bucket,boolean expanded,float anchorX,float anchorY,
                    float viewportBottom,double clock){
            entries=bucket.inventory();
            grid.update(expanded,bucket.left(),anchorX,anchorY,viewportBottom,clock);
            page=Math.min(page,grid.lastPage(entries.size()));
        }
        void draw(GuiGraphics graphics,float mouseX,float mouseY,double clock,float opacity){
            grid.drawImages(graphics,entries,page,mouseX,mouseY,clock,opacity);
        }
        NativeCharacterOptions.Grid grid(){return grid;}
        Entry entryAt(float mouseX,float mouseY){
            int cell=grid.cellAt(mouseX,mouseY),index=page*grid.capacity()+cell;
            return cell>=0&&index<entries.size()?entries.get(index):null;
        }
        boolean retains(float mouseX,float mouseY,float anchorX,float anchorY){return grid.retains(mouseX,mouseY,anchorX,anchorY);}
        boolean scroll(float mouseX,float mouseY,double delta){
            if(grid.capacity()==0||!grid.contains(mouseX,mouseY)||entries.size()<=grid.capacity()||delta==0)return false;
            page=Math.clamp(page+(delta<0?1:-1),0,grid.lastPage(entries.size()));return true;
        }
    }
    private NativeCharacterSelection(){}
}
