package com.atlanticpho.destiny2mod.client.gui;

import com.google.gson.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.menu.ArmoryService;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FormattedCharSequence;
import java.io.IOException;
import java.util.*;

/** Character-host item popup (80A9F799 -> 80A9F72A). Static item identities,
 * source strings, font styles and palette indirection belong to reload. A
 * displayed popup owns only wrapped text and the native placement history.
 * Live stat/socket/comparison rows are not replaced with authored prose. */
final class NativeItemTooltip {
    record Words(String english,String chinese) {
        String text(boolean chineseLocale){return chineseLocale?chinese:english;}
    }
    record Item(Words name,Words type,Words description,Words flavor,Palette palette,boolean showDescription,boolean showFlavor,Text flavorStyle,Layout layout) {}
    record Palette(int header,int body,int title,int rarity,Words label) {}
    record Text(float x,float y,float width,float baseline,Style style,float alpha,
                float bottom,float minimum,float lineAdvance,float backgroundAlpha) {
        int extraHeight(int lines){return Math.round(Math.max(0,lines-1)*lineAdvance);}
    }
    record Layout(float width,float headerHeight,float headerFillHeight,float headerAlpha,
                  float stripY,float stripHeight,float stripAlpha,Text title,Text subtitle,Text description) {}
    // Resolved CUI parent-relative lengths, in 1080 high canvas units.
    record EquipmentRows(int power_height,int power_x,int power_y,int power_size,int power_width,int power_gap,float power_alpha,
                         int row,int label_x,int label_width,int label_y,float label_alpha,int bar_x,int bar_y,int bar_w,int bar_h,
                         float track_alpha,float value_alpha,int number_x,int number_y,int total_y,float total_alpha,int total_x,
                         int armor_range,int weapon_range) {}
    record Prepared(Layout layout,Layout socketLayout,Palette neutralSocket,Map<String,Item> items,EquipmentRows equipment,
                    Map<String,NativeSubclassTransitions.Layout> motions) {}
    private record Block(Text definition,List<FormattedCharSequence> lines,int height) {}

    private static final Words EMPTY_WORDS=new Words("","");
    private static final Words EMBLEM_WORDS=new Words("Emblem","徽记");
    private static Words field(JsonObject row,String name,Map<String,Words> table) throws IOException {
        var ref=row.get(name);
        if(ref==null)return EMPTY_WORDS;
        if(ref.isJsonObject())return words(row,name);
        var value=table.get(ref.getAsString());
        return value;
    }
    // Resolve bundled bank + hash once per resource reload.
    private static void loadWords(ResourceManager manager,JsonObject config,Map<String,Words> table)throws IOException{
        var folder=config.get("folder").getAsString();
        if(!folder.matches("[a-zA-Z0-9_-]+"))throw new IOException("Invalid itemstrings directory");
        if(!config.get("file").getAsString().matches("[a-zA-Z0-9_-]+[.]json"))throw new IOException("Invalid itemstrings file");
        var path=ResourceLocation.fromNamespaceAndPath("destiny2mod",
                "native_skills/character_scene/texts/"+folder+"/"+config.get("file").getAsString());
            com.google.gson.JsonArray entries;
            try(var reader=manager.openAsReader(path)){entries=JsonParser.parseReader(reader).getAsJsonArray();}
            for(var entry:entries){
            var row=entry.getAsJsonObject();String en=null,zh=null;
            for(var value:row.getAsJsonArray("locales")){
                var lang=value.getAsJsonObject();
                switch(lang.get("language").getAsString()){
                    case "en"->en=lang.get("text").getAsString();
                    case "zh-chs"->zh=lang.get("text").getAsString();
                }
            }
            var key=row.get("bank_index").getAsString()+"/"+row.get("string_hash").getAsString();
                table.put(key,new Words(en,zh));
        }
    }
    private static Layout socketLayout(JsonObject config,Layout layout){
        // F534/15 has its own header, independent of the F4FE rarity strip.
        var socket=config.getAsJsonObject("socketHeader");
        var title=layout.title;
        var type=layout.subtitle;
        return new Layout(number(socket,"width"),number(socket,"height"),number(socket,"fill"),number(socket,"alpha"),
                0,0,0,new Text(number(socket,"x"),number(socket,"nameY"),number(socket,"nameWidth"),
                title.baseline,title.style,title.alpha,0,0,title.lineAdvance,0),
                new Text(number(socket,"x"),number(socket,"typeY"),number(socket,"typeWidth"),
                type.baseline,type.style,number(socket,"typeAlpha"),0,0,type.lineAdvance,0),layout.description);
    }
    private static void bindPlugs(ResourceManager manager,JsonObject config,List<Palette> palettes,Text flavor,Layout layout,Layout socketLayout,int neutralHeader,Map<String,Item> items)throws IOException{
        var table=new HashMap<String,Words>();
        for(var source:config.getAsJsonArray("sources")){
            loadWords(manager,source.getAsJsonObject(),table);
        }
        var categories=new java.util.HashSet<Integer>();
        for(var category:config.getAsJsonObject("socketHeader").getAsJsonArray("categories"))categories.add(category.getAsInt());
        for(var entry:config.getAsJsonObject("items").entrySet()){
            var row=entry.getValue().getAsJsonObject();
            if(!table.containsKey(row.get("name").getAsString()))continue;
            var palette=palettes.get(row.get("rarity").getAsInt());
            boolean compact=row.has("category")&&categories.contains(row.get("category").getAsInt());
            var header=compact?new Palette(neutralHeader,palette.body,0xffffffff,0xffffffff,EMPTY_WORDS)
                    :new Palette(palette.header,palette.body,palette.title,palette.rarity,EMPTY_WORDS);
            items.put("plug/"+entry.getKey(),new Item(field(row,"name",table),field(row,"type",table),
                    row.has("perk")&&!table.containsKey(row.get("description").getAsString())?EMPTY_WORDS:field(row,"description",table),
                    field(row,"flavor",table),header,true,true,flavor,compact?socketLayout:layout));
        }
    }
    static Prepared prepare(ResourceManager manager,JsonObject plugs,JsonObject transitions)throws IOException {
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/item_tooltips.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            var row=root.getAsJsonObject("layout");var palettes=new ArrayList<Palette>();
            for(var value:row.getAsJsonArray("palettes")){
                var palette=value.getAsJsonObject();
                // 80A9F4A1 ordinal 15 -> 2429 -> 2427 -> 2334. The
                // five table rows follow the MC equipment rarity enum.
                var rank=Rarity.values()[palettes.size()];
                String key=rank.getSerializedName();
                var label=new Words(Character.toUpperCase(key.charAt(0))+key.substring(1),
                        com.atlanticpho.destiny2mod.item.DestinyEquipmentItem.rarityCN(rank));
                palettes.add(new Palette(colour(palette,"header"),colour(palette,"body"),colour(palette,"title"),colour(palette,"rarity"),label));
            }
            var flavorStyles=Map.of("flavor",text(row,"flavor",true),"flavor_special",text(row,"flavor_special",true));
            var items=new HashMap<String,Item>();
            var layout=new Layout(number(row,"width"),number(row,"header_height"),number(row,"header_fill_height"),number(row,"header_alpha"),
                    number(row,"strip_y"),number(row,"strip_height"),number(row,"strip_alpha"),text(row,"title",false),text(row,"subtitle",false),text(row,"description",true));
            for(var entry:root.getAsJsonObject("items").entrySet()){
                var item=entry.getValue().getAsJsonObject();int rarity=item.get("rarity_row").getAsInt();
                if(rarity<0||rarity>=palettes.size())throw new IOException("Unknown original rarity row for "+entry.getKey());
                items.put(entry.getKey(),new Item(words(item,"name"),words(item,"type"),words(item,"description"),words(item,"flavor"),palettes.get(rarity),
                        item.get("show_description").getAsBoolean(),item.get("show_flavor").getAsBoolean(),flavorStyles.get(item.get("flavor_style").getAsString()),layout));
            }
            var equipment=new Gson().fromJson(row.get("equipment_rows"),EquipmentRows.class);
            if(equipment==null||equipment.row<=0||equipment.bar_w<=0||equipment.armor_range<=0||equipment.weapon_range<=0)
                throw new IOException("Missing 80A9F6BE/80A9F70D inventory rows");
            var socket=socketLayout(plugs,layout);
            int neutral=colour(plugs.getAsJsonObject("socketHeader"),"header");
            bindPlugs(manager,plugs,palettes,flavorStyles.get("flavor"),layout,socket,neutral,items);
            var socketPalette=new Palette(neutral,palettes.getFirst().body,0xffffffff,0xffffffff,EMPTY_WORDS);
            // Reuse the inspected source's compact socket layout. Binding a description does
            // not admit a choice to the grid. That requires an actual sprite from this reload.
            for(var mod:ArmorMod.values())putSocket(items,socket,socketPalette,flavorStyles.get("flavor"),
                    mod.hash,mod.title(),mod.info());
            for(var mod:com.atlanticpho.destiny2mod.workshop.WeaponMods.ALL)putSocket(items,socket,socketPalette,
                    flavorStyles.get("flavor"),mod.hash(),mod.label(),mod.description());
            for(int slot=1;slot<=3;slot++)for(var mod:com.atlanticpho.destiny2mod.ghost.GhostMods.options(slot))
                putSocket(items,socket,socketPalette,flavorStyles.get("flavor"),Integer.toUnsignedLong(mod.key()),mod.name(),mod.info());
            // MC namecards supply their own names, unlock text and header colour.
            // They have no weapon power, item rarity or equipment comparison.
            for(var card:com.atlanticpho.destiny2mod.menu.GuardianNamecards.CARDS){
                var palette=new Palette(0xff000000|card.colour(),socketPalette.body,socketPalette.title,socketPalette.rarity,EMPTY_WORDS);
                items.put("namecard/"+card.id(),new Item(new Words(card.english(),card.title()),
                        EMBLEM_WORDS,new Words("",card.description()),EMPTY_WORDS,
                        palette,true,false,flavorStyles.get("flavor"),layout));
            }
            return new Prepared(layout,socket,socketPalette,Map.copyOf(items),equipment,NativeSubclassTransitions.prepare(transitions));
        }
    }
    private static Words words(JsonObject row,String key){var text=row.getAsJsonObject(key);return new Words(text.get("en").getAsString(),text.get("zh").getAsString());}
    private static float number(JsonObject row,String key){return row.get(key).getAsFloat();}
    private static int colour(JsonObject row,String key){
        var values=row.getAsJsonArray(key);int rgba=0;
        for(int i=0;i<4;i++)rgba|=Math.round(values.get(i).getAsFloat()*255)<<(i==3?24:16-i*8);
        return rgba;
    }
    private static Text text(JsonObject parent,String key,boolean block){
        var row=parent.getAsJsonObject(key);
        return new Text(number(row,"x"),number(row,"y"),number(row,"width"),number(row,"baseline"),
                Style.EMPTY.withFont(ResourceLocation.parse(row.get("font").getAsString())),row.has("alpha")?number(row,"alpha"):1,
                block?number(row,"bottom"):0,block?number(row,"minimum"):0,number(row,"line_advance"),block?number(row,"background_alpha"):0);
    }
    // 80A9F799 mounts two 80A9F72A cards. They share placement only.
    private final NativeTooltipPlacement placement=new NativeTooltipPlacement();
    private enum Host { OVERVIEW, CHARACTER, DETAIL }
    private final Host host;
    NativeItemTooltip(){this(Host.OVERVIEW);}
    private NativeItemTooltip(Host host){this.host=host;}
    static NativeItemTooltip forInspection(){return new NativeItemTooltip(Host.DETAIL);}
    static NativeItemTooltip forCharacter(){return new NativeItemTooltip(Host.CHARACTER);}
    private NativeItemTooltip wornCard;
    private NativeSubclassTransitions.Instance popup;
    private int alphaSlot;
    private float opacity=1;

    private void advancePopup(double time){
        if(popup==null){
            var layout=prepared.motions.get("popup");
            alphaSlot=layout.index(1,NativeSubclassTransitions.ALPHA);
            popup=layout.instance();
        }
        popup.update(true,time);
        opacity=popup.value(alphaSlot);
    }
    private int faded(int color){
        return Math.max(4,Math.round((color>>>24)*opacity))<<24|color&0xffffff;
    }
    private void panel(GuiGraphics g,int x,int y,int width,int height,int color,float alpha){
        NativeSkillTooltip.pageImage(g,"tooltip_solid",x,y,width,height,color,alpha*opacity);
    }
    // 80A9F72A/3749-3751: only the comparison reference owns this strip.
    private static final int EQUIPPED_HEIGHT=36;
    // 80C0E4B1 character item popup 3752 → 3753/3754.
    private static final int ACTION_HEIGHT=33;
    private boolean wornSlot;
    private Component actions,detailsAction,detailName,applyAction,holdAction,previewAction;
    private float holdProgress;
    private NativeVendorWidgets.ActionProgress actionTrack;
    // native_symbols_pc: the shell omits the pressed button. Its separate
    // zero-advance glyph must be drawn first at the same origin.
    private static Component mouse(Style font,boolean right,int buttonColor){
        return Component.empty().append(Component.literal(right?"":"").withStyle(font.withColor(buttonColor&0xffffff)))
                .append(Component.literal(right?"":"").withStyle(font));
    }
    private boolean shaderChoice, ornamentChoice;
    enum Option {
        DISPLAY(null,null), EQUIPPED(null,null), EQUIP("装备","Equip"),
        COLLECTION(null,null), SELECT("选择","Select"), DESELECT("取消选择","Deselect"),
        PERFORM("播放","Play"), ASSIGN("装备","Equip"), UNASSIGN(null,null);
        final String zh,en;
        Option(String zh,String en){this.zh=zh;this.en=en;}
    }
    private Option option;
    private Component optionAction,currentLabel;
    private float iconLeft,iconTop,iconRight,iconBottom;
    private final EnumMap<Option,Component> hints=new EnumMap<>(Option.class);
    private NativeCharacterOptions.NavigationDefinition hintVersion;
    private boolean hintChinese;
    private int hintHeader;
    private Layout hintLayout;

    private Component hint(Option type){
        var nav=GuiRenderResources.characterOptions().navigation();
        if(hintVersion!=nav||hintChinese!=chinese||hintHeader!=item.palette.header||hintLayout!=item.layout){
            hintHeader=item.palette.header;hintLayout=item.layout;
            hintVersion=nav;hintChinese=chinese;hints.clear();
            currentLabel=text(GuiRenderResources.characterOptions().information().statText().style(),
                    chinese?"当前装备":"Currently Equipped");
        }
        if(type==Option.DISPLAY||type==Option.EQUIPPED)return null;
        if(type==Option.COLLECTION)return detailsAction;
        var cached=hints.get(type);
        if(cached!=null)return cached;
        String right=switch(type){
            case SELECT,DESELECT -> chinese?"预览":"Preview";
            case PERFORM,ASSIGN,UNASSIGN -> chinese?"移除":"Remove";
            default -> null;
        };
        var label=Component.empty();
        if(type.zh!=null)label.append(mouse(nav.inputFont(),false,item.palette.header))
                .append(text(item.layout.description.style,chinese?type.zh:type.en));
        if(right!=null){
            if(type.zh!=null)label.append("    ");
            label.append(mouse(nav.inputFont(),true,item.palette.header))
                    .append(text(item.layout.description.style,right));
        }
        hints.put(type,label);
        return label;
    }
    private Component footer(){
        if(option!=null)return optionAction;
        if(shaderChoice&&actionable)return holdAction;
        if(ornamentChoice)return previewAction;
        if(actionable)return applyAction;
        return inspection==null?null:wornSlot?detailsAction:actions;
    }
    private boolean actionable;
    private int choiceRight;
    private List<FormattedCharSequence> detailFlavor=List.of();
    private Component referenceLabel;
    private EquipmentInspection inspection;
    private Prepared prepared;
    private Item item;
    private boolean chinese;
    private List<FormattedCharSequence> title,subtitle;
    private int titleExtra,headerExtra;
    private List<Block> blocks=List.of();
    private int blocksHeight;
    private record Comparison(Component label,int value,Component number,int difference,Component delta,boolean bar) {}
    private Component levelArrow;
    private int levelChange,displayTier;
    private Component power,archetype,total,totalLabel,set,rarityLabel;
    private int totalDifference;
    private List<FormattedCharSequence> flavor=List.of();
    private List<Comparison> comparison=List.of();
    private ItemStack candidate=ItemStack.EMPTY,equipped=ItemStack.EMPTY;
    private boolean comparisonChinese;
    private Prepared comparisonSource;
    void hide(){
        placement.hide();clearComparison();popup=null;opacity=1;
        if(wornCard!=null)wornCard.clearComparison();
    }
    private void clearComparison(){
        option=null;optionAction=null;
        activeSocket=null;holdProgress=0;actionTrack=null;shaderChoice=ornamentChoice=false;plugKey=0;plugCost=plugLabel=null;actionable=false;choiceRight=0;
        costGlyph=perkGlyph=null;perkLines=List.of();perkHeight=0;
        referenceLabel=null;inspection=null;comparison=List.of();candidate=equipped=ItemStack.EMPTY;comparisonSource=null;
        levelArrow=power=archetype=total=totalLabel=set=null;totalDifference=levelChange=0;flavor=List.of();
    }
    /** MC adaptation of the character popup. Compare snapshots, never registry
     * defaults or the player's currently held item in an unrelated slot. */
    private boolean appearance,canApplyShader;
    private String appliedShader;
    void shaderSelection(String id,boolean enabled){
        appliedShader=id;canApplyShader=enabled;
    }
    EquipmentInspection panel(){return inspection;}
    void appearance(boolean value){appearance=value;}
    void inspect(GuiGraphics g,InspectTheme theme,ItemStack stack,boolean worn,int x,int y){
        gear(g,theme,0,0,x,y,stack,true,worn);
    }
    long armorPlug(int x,int y){return inspection==null?0:inspection.armorPlug(x,y);}
    int armorSocket(int x,int y){return inspection==null?-1:inspection.armorSocket(x,y);}
    private List<Integer> guardianStats=List.of();
    void guardianStats(List<Integer> values){guardianStats=List.copyOf(values);}
    boolean choose(int x,int y,String key){return inspection!=null&&inspection.choose(x,y,key);}
    void gear(GuiGraphics g,InspectTheme theme,int width,int height,int mx,int my,ItemStack stack){
        gear(g,theme,width,height,mx,my,stack,false);
    }
    void gear(GuiGraphics g,InspectTheme theme,int width,int height,int mx,int my,ItemStack stack,boolean worn){
        gear(g,theme,width,height,mx,my,stack,false,worn);
    }
    private void gear(GuiGraphics g,InspectTheme theme,int width,int height,int mx,int my,ItemStack stack,boolean inspect,boolean wornSlot){
        String key=InspectTheme.gearKey(stack);
        var data=GuiRenderResources.itemTooltips();
        var selected=data.items.get(key);
        var mc=Minecraft.getInstance();
        if(selected==null||mc.player==null){hide();return;}
        var current=ItemStack.EMPTY;
        boolean compare=!wornSlot&&com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.compareDown();
        if(compare&&stack.getItem() instanceof D2ArmorPiece piece){
            var worn=ArmorEquipment.get(mc.player,piece.armorSlot());
            if(worn.getItem() instanceof D2ArmorPiece other&&other.armorSlot()==piece.armorSlot())current=worn;
        }else if(compare){
            int slot=ArmoryService.group(stack);
            if(slot>=0){
                var worn=mc.player.getInventory().getItem(slot);
                if(!worn.isEmpty()&&ArmoryService.group(worn)==slot)current=worn;
            }
        }
        boolean zh=mc.options.languageCode.startsWith("zh");
        Item other=current.isEmpty()||current==stack?null:data.items.get(InspectTheme.gearKey(current));
        NativeItemTooltip peer=null;
        if(other!=null&&!inspect){
            if(wornCard==null)wornCard=new NativeItemTooltip();
            peer=wornCard;
            peer.bind(data,other,zh,current,null);
            if(peer.referenceLabel==null)
                peer.referenceLabel=text(GuiRenderResources.characterOptions().information().statText().style(),
                        zh?"当前装备":"Currently Equipped"); // AB8D4107
        }else if(wornCard!=null)wornCard.clearComparison();
        this.wornSlot=wornSlot;
        bind(data,selected,zh,stack,peer);
        if(inspect)inspection.pointer(mx,my,System.nanoTime()*1e-6);
        render(g,theme,width,height,mx,my,inspect,peer);
    }
    private void bind(Prepared data,Item selected,boolean zh,ItemStack stack,NativeItemTooltip reference){
        // The displayed reference owns the snapshot. Its rows and the deltas
        // must describe the same slot revision, including during a slot sync.
        var current=reference==null?ItemStack.EMPTY:reference.candidate;
        if(comparisonSource==data&&item==selected&&comparisonChinese==zh&&ItemStack.isSameItemSameComponents(candidate,stack)
                &&equipped==current)return;
        clearComparison();comparisonSource=data;comparisonChinese=zh;
        candidate=stack.copy();equipped=current;
        var piece=candidate.get(ModDataComponents.ARMOR_DATA.get());
        select(data,selected,zh,piece==null||piece.exotic()?0:piece.tier());
        inspection=new EquipmentInspection(candidate,data,zh);
        bindRows(candidate,equipped,selected,zh,reference==null?null:reference.inspection);
    }
    private static Component text(Style style,String value){return Component.literal(value).withStyle(style);}
    private static void row(List<Comparison> out,Style font,String label,Integer value,Integer base,boolean armor,boolean bar){
        if(value==null)return;
        int difference=base==null?0:value-base;
        var delta=difference==0?null:text(font,(difference>0?"▲":"▼")+(armor?Math.abs(difference):value));
        var number=difference==0?text(font,(armor&&base==null&&value>=0?"+":"")+value):null;
        out.add(new Comparison(text(font,label),value,number,difference,delta,bar));
    }
    private void bindRows(ItemStack stack,ItemStack current,Item source,boolean zh,EquipmentInspection reference){
        var info=GuiRenderResources.characterOptions().information();
        var font=info.statText().style();
        var body=comparisonSource.layout.description.style;
        var out=new ArrayList<Comparison>();
        int level=com.atlanticpho.destiny2mod.light.LightLevelCalculator.getStackLight(stack);
        power=info.powerText().text(Integer.toString(level));
        if(!current.isEmpty()){
            levelChange=Integer.compare(level,com.atlanticpho.destiny2mod.light.LightLevelCalculator.getStackLight(current));
            if(levelChange!=0)levelArrow=text(font,levelChange>0?"▲":"▼");
        }
        String flavorText=source.flavor.text(zh);
        if(!flavorText.isEmpty())flavor=lines(source.flavorStyle,flavorText);
        var armor=stack.get(ModDataComponents.ARMOR_DATA.get());
        if(armor!=null){
            var base=current.get(ModDataComponents.ARMOR_DATA.get());
            var values=armor.effectiveStats();
            var old=base==null||base.guardianClass()!=armor.guardianClass()?null:base.effectiveStats();
            int sum=0;
            for(var stat:ArmorStat.DISPLAY_ORDER){
                int i=stat.ordinal();sum+=values.get(i);if(old!=null)totalDifference+=values.get(i)-old.get(i);
                row(out,font,zh?stat.label():stat.name(),values.get(i),old==null?null:old.get(i),true,true);
            }
            totalLabel=text(body,zh?"总计":"Total");total=text(font,old==null?Integer.toString(sum):totalDifference==0?"0":(totalDifference>0?"▲":"▼")+Math.abs(totalDifference));
            archetype=text(body,inspection.archetypeName());
            if(!armor.exotic()&&!armor.setId().isBlank())set=text(body,zh?ArmorCatalog.label(armor.setId()):armor.setId());
        }else if(ArmoryService.group(stack)>=0){
            for(var entry:inspection.stats()){
                var stat=entry.stat();
                if(!stat.popup())continue;
                row(out,font,entry.label().getString(),entry.value(),reference==null?null:reference.statValue(stat),false,stat.bar());
            }
        }
        comparison=out;
    }
    private void select(Prepared next,Item selected,boolean chineseLocale){
        select(next,selected,chineseLocale,0);
    }
    private int tierInset(){return displayTier<2?0:GuiRenderResources.inspection().tierStyle().inset();}
    private void select(Prepared next,Item selected,boolean chineseLocale,int tier){
        if(prepared==next&&item==selected&&chinese==chineseLocale&&displayTier==tier)return;
        displayTier=tier;
        // DC9830/DC64E0: another row in the same visible popup rebinds
        // content without restarting its opacity track or cursor history.
        if(prepared!=next){popup=null;opacity=1;placement.hide();}
        prepared=next;item=selected;chinese=chineseLocale;
        var layout=item.layout;
        title=lines(layout.title,item.name.text(chinese));
        detailName=text(layout.title.style,item.name.text(chinese));
        detailFlavor=NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,
                text(item.flavorStyle.style,item.flavor.text(chinese)),GuiRenderResources.inspection().left());
        var style=layout.description.style;
        var input=GuiRenderResources.characterOptions().navigation().inputFont();
        var left=mouse(input,false,item.palette.header);
        var right=mouse(input,true,item.palette.header);
        applyAction=left.copy().append(text(style,chinese?"应用":"Apply"));
        previewAction=right.copy().append(text(style,chinese?"预览":"Preview"));
        holdAction=applyAction.copy().append("    ").append(previewAction);
        detailsAction=right.copy().append(text(style,chinese?"详细信息":"Details"));
        actions=left.copy().append(text(style,chinese?"装备    ":"Equip    ")).append(detailsAction);
        rarityLabel=text(layout.subtitle.style,item.palette.label.text(chinese));
        int space=layout!=next.layout?Math.round(layout.subtitle.width):Math.round(layout.width-layout.subtitle.x*3)-tierInset()-Minecraft.getInstance().font.width(rarityLabel);
        subtitle=NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,text(layout.subtitle.style,item.type.text(chinese)),space);
        // 80A9F4FE: the subtitle follows the title in the vertical stack.
        // Preserve its signed insets and the fill-to-body gap at every height.
        titleExtra=layout.title.extraHeight(title.size());
        headerExtra=titleExtra+layout.subtitle.extraHeight(subtitle.size());
        var built=new ArrayList<Block>();blocksHeight=0;
        if(item.showDescription)add(built,layout.description,item.description.text(chinese));
        // The MC shell slot has no gear-stat provider. Use the shell's own
        // flavour text here only, leaving the source category flags intact.
        if(item.showFlavor||item==next.items.get("option/ghost"))
            add(built,item.flavorStyle,item.flavor.text(chinese));
        blocks=built;
    }
    private static List<FormattedCharSequence> lines(Text definition,String value){
        var text=Component.literal(value).withStyle(definition.style);
        return NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,text,Math.round(definition.width));
    }
    private static int blockHeight(Text definition,int lines){
        return Math.round(Math.max(definition.minimum,definition.y+lines*definition.lineAdvance+definition.bottom));
    }
    private void add(List<Block> output,Text definition,String value){
        if(value.isEmpty())return;
        var lines=lines(definition,value);
        int extent=blockHeight(definition,lines.size());
        output.add(new Block(definition,lines,extent));blocksHeight+=extent;
    }
    void option(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,int mx,int my,
                String key,Option type,float x,float y,float width,float height){
        var data=GuiRenderResources.itemTooltips();var selected=data.items.get(key);
        if(selected==null){hide();return;}
        clearComparison();
        if(wornCard!=null)wornCard.clearComparison();
        select(data,selected,Minecraft.getInstance().options.languageCode.startsWith("zh"));
        option=type;optionAction=hint(type);
        if(type==Option.EQUIPPED)referenceLabel=currentLabel;
        iconLeft=3*(theme.ox/theme.scale+x);iconTop=3*(theme.oy/theme.scale+y);
        iconRight=iconLeft+3*width;iconBottom=iconTop+3*height;
        render(g,theme,viewportWidth,viewportHeight,mx,my,false,null);
    }
    private EquipmentInspection.Socket activeSocket;
    // F68E.537 -> F72C/1861 -> F72A. MC perk data has already been
    // localized and wrapped by the inspected weapon snapshot. Its name and
    // description are instance state. No missing type is synthesized.
    void renderWeaponSocket(GuiGraphics g,InspectTheme theme,int width,int height,int x,int y,NativeItemTooltip detail,float progress){
        var panel=detail.inspection;
        var socket=panel==null?null:panel.hoveredSocket();
        if(socket==null||socket.name()==null){hide();return;}
        var data=detail.prepared;
        if(activeSocket!=socket||prepared!=data||chinese!=detail.chinese){
            clearComparison();
            String name=socket.name().getString();
            var selected=new Item(new Words(name,name),socket.type()==null?EMPTY_WORDS:socket.type(),EMPTY_WORDS,EMPTY_WORDS,
                    data.neutralSocket,false,false,data.layout.description,data.socketLayout);
            select(data,selected,detail.chinese);
            activeSocket=socket;
            if(!socket.description().isEmpty()){
                var style=data.layout.description;
                int extent=blockHeight(style,socket.description().size());
                blocks=List.of(new Block(style,socket.description(),extent));
                blocksHeight+=extent;
            }
        }
        actionable=panel.hasAlternative();
        shaderChoice=panel.hoveredDye();
        ornamentChoice=panel.hoveredOrnament();
        holdProgress=shaderChoice&&actionable?Math.clamp(progress,0f,1f):0;
        if(holdProgress<=0)actionTrack=null;
        else if(actionTrack==null||!actionTrack.current())actionTrack=NativeVendorWidgets.ActionProgress.itemAction();
        render(g,theme,width,height,x,y,false,null,panel.frameMillis());
    }
    private long plugKey;
    private Component plugCost,plugLabel;
    private ResourceLocation costGlyph,perkGlyph;
    private List<FormattedCharSequence> perkLines=List.of();
    private int perkHeight;
    private static final Style COST_NUMBER=Style.EMPTY.withFont(ResourceLocation.parse("destiny2mod:native_vendor_e9f7f169_24"));
    private static final Style COST_LABEL=Style.EMPTY.withFont(ResourceLocation.parse("destiny2mod:native_vendor_6dfe676d_22"));
    private static void putSocket(Map<String,Item> items,Layout layout,Palette palette,Text style,
                                  long hash,String name,String info){
        items.putIfAbsent("plug/"+hash,new Item(new Words(name,name),EMPTY_WORDS,new Words(info,info),
                EMPTY_WORDS,palette,true,false,style,layout));
    }
    private boolean bindPlug(long id){
        var data=GuiRenderResources.itemTooltips();
        boolean zh=Minecraft.getInstance().options.languageCode.startsWith("zh");
        if(id==0){hide();return false;}
        if(plugKey==id&&prepared==data&&chinese==zh)return true;
        var selected=data.items.get("plug/"+id);
        if(selected==null){hide();return false;}
        clearComparison();
        select(data,selected,zh);
        plugKey=id;
        var mod=ArmorMod.byKey((int)id);
        var ghost=com.atlanticpho.destiny2mod.ghost.GhostMods.get((int)id);
        if(mod!=null||ghost!=null){
            var cost=GuiRenderResources.inspection().plugCost();
            if(cost.sprite()!=null)costGlyph=GuiRenderResources.gearSprite(cost.sprite());
            plugCost=text(COST_NUMBER,Integer.toString(mod!=null?mod.cost:ghost.cost()));
            plugLabel=text(COST_LABEL,zh?cost.zh():cost.en());
            var tag=GuiRenderResources.inspection().compactIcons().get(Long.toString(id));
            if(tag!=null&&selected.showDescription&&!selected.description.text(zh).isEmpty()){
                perkGlyph=GuiRenderResources.gearSprite(tag);
                var style=prepared.layout.description;
                perkLines=NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,
                        text(style.style,selected.description.text(zh)),cost.textWidth());
                perkHeight=cost.rowHeight()+style.extraHeight(perkLines.size());
            }
        }
        return true;
    }
    void renderPlug(GuiGraphics g,InspectTheme theme,int width,int height,int x,int y,long id){
        renderPlug(g,theme,width,height,x,y,id,false);
    }
    void renderPlug(GuiGraphics g,InspectTheme theme,int width,int height,int x,int y,long id,boolean canApply){
        renderPlug(g,theme,width,height,x,y,id,canApply,0);
    }
    void renderPlug(GuiGraphics g,InspectTheme theme,int width,int height,int x,int y,long id,boolean canApply,int right){
        if(!bindPlug(id))return;
        choiceRight=right;
        actionable=canApply;
        render(g,theme,width,height,x,y,false,null);
    }
    private int plugHeight(){
        if(plugCost==null)return 0;
        return GuiRenderResources.inspection().plugCost().height();
    }
    private boolean hasPower(){return power!=null||archetype!=null;}
    private int statHeight(){
        var r=prepared.equipment;
        return comparison.isEmpty()?0:(comparison.size()+(total!=null?1:0))*r.row+2*r.label_x;
    }
    private int flavorHeight(){
        return flavor.isEmpty()||item.showFlavor?0:Math.round(item.flavorStyle.lineAdvance*flavor.size()+item.flavorStyle.bottom);
    }
    private int socketInset(){return inspection==null||inspection.summaryHeight()==0?0:prepared.equipment.label_x;}
    private int socketHeight(){return inspection==null?0:inspection.summaryHeight()+socketInset();}
    private int extraHeight(){
        return plugHeight()+(hasPower()?prepared.equipment.power_height:0)+(inspection==null?0:inspection.trackerHeight())+statHeight()+socketHeight()
                +(set==null?0:Math.round(prepared.layout.description.minimum))+flavorHeight();
    }
    // A hidden header strip has no layout height in a character-slot popup.
    // Measurement, draw and footer must use the same start of content.
    private int bodyStart(int extra){
        var layout=item.layout;
        return Math.round(option!=null||extra>0?layout.headerFillHeight:layout.headerHeight)+headerExtra;
    }
    // Use the distance between header fill and content as padding inside the
    // first panel. Keep its original baseline without exposing the scene.
    private int firstBlockInset(){
        return option==null||blocks.isEmpty()?0:Math.round(item.layout.headerHeight-item.layout.headerFillHeight);
    }
    private int popupHeight(){
        int extra=extraHeight();
        int body=bodyStart(extra)+extra+blocksHeight+firstBlockInset();
        if(perkHeight!=0)for(var block:blocks)if(block.definition==prepared.layout.description)body+=perkHeight-block.height;
        return body+(referenceLabel!=null?EQUIPPED_HEIGHT:footer()!=null?ACTION_HEIGHT:0);
    }
    private void render(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,int mx,int my,boolean inspect,NativeItemTooltip peer){
        render(g,theme,viewportWidth,viewportHeight,mx,my,inspect,peer,System.nanoTime()*1e-6);
    }
    private void render(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,int mx,int my,boolean inspect,NativeItemTooltip peer,double now){
        var options=GuiRenderResources.characterOptions();
        theme.push(g);
        if(inspect){
            opacity=1;renderDetail(g,options,prepared,hasPower());
            theme.pop(g);
            return;
        }
        int width=Math.round(item.layout.width);
        advancePopup(now);
        if(opacity<=0){theme.pop(g);return;}
        if(peer!=null)peer.opacity=opacity;
        int groupWidth=peer==null?width:2*width;
        int groupHeight=peer==null?popupHeight():Math.max(popupHeight(),peer.popupHeight());
        if(actionTrack!=null)groupHeight+=(int)Math.ceil(actionTrack.height()*width/com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets.widgets().actionStyle().width());
        var owner=GuiRenderResources.inspection();
        var rules=host==Host.DETAIL?owner.detailPopup():host==Host.CHARACTER?owner.characterPopup():owner.overviewPopup();
        NativeSkillTooltip.begin(g,theme,viewportWidth,viewportHeight,mx,my,groupWidth,groupHeight,placement,rules);
        float origin=theme.ox*3/theme.scale;
        boolean leftColumn=mx<viewportWidth/2f;
        if(option!=null){
            int x=placement.besideIcon(iconLeft,iconTop,iconRight,iconBottom,groupWidth,groupHeight);
            g.pose().translate(x-placement.x(),0,0);
        }else if(choiceRight>0){
            float edge=origin+choiceRight;
            int right=placement.besideColumn(edge,groupWidth,true);
            if(right>=edge)g.pose().translate(right-placement.x(),placement.belowIfFits(groupHeight)-placement.y(),0);
        }else if(host==Host.DETAIL){
            // A native safe-area clamp can put a left-opening panel back
            // over a socket near the MC viewport edge. Keep the pointer clear.
            float cursor=mx*3/theme.scale;
            if(placement.x()<=cursor&&cursor<placement.x()+groupWidth)
                g.pose().translate(placement.besideColumn(cursor,groupWidth,leftColumn)-placement.x(),0,0);
        }else if(!candidate.isEmpty()&&host==Host.CHARACTER){
            // The backpack grid sits outside its equipped column. Protect
            // the hovered grid, not both columns and the entire space between.
            var equipment=options.equipment();
            float occupied=wornSlot?equipment.card():0;
            float edge=origin+3*(leftColumn?equipment.weaponX()+occupied:
                    equipment.armorX()+equipment.card()-occupied);
            g.pose().translate(placement.besideColumn(edge,groupWidth,leftColumn)-placement.x(),0,0);
        }
        // Keep the inspected card beside its own grid on either side.
        if(peer==null)drawPopup(g,options,width);
        else{
            boolean candidateFirst=leftColumn;
            (candidateFirst?this:peer).drawPopup(g,options,width);
            g.pose().translate(width,0,0);
            (candidateFirst?peer:this).drawPopup(g,options,width);
        }
        g.pose().popPose();theme.pop(g);
    }
    // F534 118 -> 82 and 132 -> 133. The tier is an instance property.
    // A rarity alone does not imply a tier. Exotics suppress both layers.
    private void tierHeader(GuiGraphics g,int width,int height){
        if(displayTier<2)return;
        var style=GuiRenderResources.inspection().tierStyle();
        if(displayTier>=4){
            var field=GuiRenderResources.gearSprite(displayTier==5?style.five():style.four());
            EquipmentModOverview.sprite(g,field,0,0,width,height,1,1,1,opacity);
        }
        var icon=GuiRenderResources.gearSprite(displayTier>3?style.highPip():style.pip());
        float[] tint=displayTier==5?style.gold():displayTier==4?style.legend():style.normal();
        int x=width-style.right()-style.size();
        for(int i=0;i<displayTier;i++)
            EquipmentModOverview.sprite(g,icon,x,style.top()+i*style.step(),style.size(),style.size(),
                    tint[0],tint[1],tint[2],tint[3]*opacity);
    }
    private void drawPopup(GuiGraphics g,NativeCharacterOptions.Prepared options,int width){
        var layout=item.layout;var palette=item.palette;
        var r=prepared.equipment;var body=layout.description;
        int statHeight=statHeight(),extra=extraHeight(),flavorHeight=flavorHeight();
        panel(g,0,0,width,Math.round(layout.headerFillHeight)+headerExtra,palette.header,layout.headerAlpha);
        tierHeader(g,width,Math.round(layout.headerFillHeight)+headerExtra);
        // Source node164 admits the lower strip only when context[2061]:7
        // is true and node168 is hidden. Its host input is not integrated.
        draw(g,title,layout.title,palette.title,0);
        draw(g,subtitle,layout.subtitle,palette.title,titleExtra);
        // 80A9F4FE/14: right aligned in the same 474-unit row as the type.
        var font=Minecraft.getInstance().font;
        g.drawString(font,rarityLabel,width-Math.round(layout.subtitle.x)-tierInset()-font.width(rarityLabel),
                titleExtra+Math.round(layout.subtitle.y+layout.subtitle.baseline-7),faded(tint(GuiRenderResources.inspection().plugCost().rankAlpha())&0xff000000|palette.rarity&0xffffff),false);
        int y=bodyStart(extra);
        if(extra>0){
            // F536 owns its own fill. Never layer a second black panel
            // over F6BE's power/energy area to darken the flavour text.
            if(extra>flavorHeight)panel(g,0,y,width,extra-flavorHeight,palette.body,r.power_alpha);
            if(plugCost!=null){
                var cost=GuiRenderResources.inspection().plugCost();
                if(costGlyph!=null)EquipmentModOverview.image(g,costGlyph,r.power_x,
                        y+(cost.height()-cost.iconSize())/2,cost.iconSize(),opacity);
                // F6BE 35 uses the 36-unit cut of the same E9F7F169 face.
                g.pose().pushPose();
                g.pose().translate(r.power_x+cost.amountX(),y+cost.amountY(),0);
                g.pose().scale(36f/24,36f/24,1);
                g.drawString(font,plugCost,0,24-7,faded(0xffffffff),false);
                g.pose().popPose();
                g.drawString(font,plugLabel,r.power_x+cost.amountX()+Math.round(font.width(plugCost)*36f/24)+cost.labelGap(),y+cost.amountY()+22-7,faded(tint(cost.alpha())),false);
                y+=cost.height();
            }
            if(hasPower()){drawPower(g,r,options.information(),y);y+=r.power_height;}
            if(inspection!=null&&inspection.trackerHeight()>0){
                inspection.tracker(g,r.power_x,y,width,opacity);y+=inspection.trackerHeight();
            }
            if(statHeight>0){
                panel(g,0,y,width,2,0xffffff,.28f);
                drawStats(g,r,y+r.label_x);y+=statHeight;
            }
            if(socketHeight()>0){
                inspection.summary(g,r.power_x,y,opacity);
                y+=socketHeight();
            }
            if(set!=null){
                g.drawString(Minecraft.getInstance().font,set,r.power_x,y+Math.round(body.baseline),faded(0xffffffff),false);
                y+=Math.round(body.minimum);
            }
            if(flavorHeight>0){
                panel(g,0,y,width,2,0xffffff,.28f);
                panel(g,0,y+2,width,flavorHeight-2,palette.body,item.flavorStyle.backgroundAlpha);
                // The negative local offset belongs inside the flavor text box.
                // Anchor its first line below the preceding divider.
                draw(g,flavor,item.flavorStyle,0xffffffff,y+2-Math.round(item.flavorStyle.y));y+=flavorHeight;
            }
        }
        int inset=firstBlockInset();
        for(var block:blocks){
            var style=block.definition;
            if(perkHeight!=0&&style==layout.description){
                var row=GuiRenderResources.inspection().plugCost();
                panel(g,0,y,width,perkHeight,palette.body,row.rowAlpha());
                EquipmentModOverview.image(g,perkGlyph,row.perkX(),y+row.perkY(),row.perkSize(),opacity);
                int lineY=y+row.textY()+Math.round(style.baseline-7);
                for(var line:perkLines){
                    g.drawString(font,line,row.textX(),lineY,faded(row.textColor()),false);
                    lineY+=Math.round(style.lineAdvance);
                }
                y+=perkHeight;
                continue;
            }
            panel(g,0,y,width,block.height+inset,palette.body,style.backgroundAlpha);
            draw(g,block.lines,style,0xffffffff,y+inset);
            y+=block.height+inset;
            inset=0;
        }
        if(referenceLabel!=null){
            panel(g,0,y,width,EQUIPPED_HEIGHT,0xffffff,1);
            int baseline=Math.round(options.information().statText().size()-7);
            g.drawString(font,referenceLabel,width-18-font.width(referenceLabel),y+6+baseline,faded(0xb3000000),false);
        }else{
            var action=footer();
            if(action==null)return;
            panel(g,0,y,width,ACTION_HEIGHT,palette.body,GuiRenderResources.inspection().plugCost().actionAlpha());
            if(actionTrack!=null)actionTrack.drawHeld(g,0,y+ACTION_HEIGHT,width,holdProgress);
            g.drawString(font,action,width-18-font.width(action),y+Math.round(body.baseline-7),faded(0xffffffff),false);
        }
    }
    private static int tint(float opacity){return Math.round(opacity*255)<<24|0xffffff;}
    private void drawPower(GuiGraphics g,EquipmentRows r,NativeCharacterOptions.InformationDefinition info,int y){
        var font=Minecraft.getInstance().font;
        int left=r.power_x+r.power_gap;
        int baseline=y+(r.power_height-r.row)/2+Math.round(prepared.layout.description.baseline-7);
        if(power!=null){
            float scale=r.power_size/info.powerText().size();
            int x=r.power_x;
            int symbol=GuiRenderResources.inspection().labelIcon();
            if(inspection.energyIcon(g,x,y+(r.power_height-symbol)/2,symbol,opacity))x+=symbol;
            g.pose().pushPose();g.pose().translate(x,y-r.power_y,0);g.pose().scale(scale,scale,1);
            g.drawString(font,power,0,Math.round(info.powerText().size()-7),faded(inspection.powerColor()),false);
            g.pose().popPose();
            x+=Math.round(font.width(power)*scale);
            if(levelArrow!=null){
                g.drawString(font,levelArrow,x,baseline,faded(deltaColor(levelChange)),false);
                x+=font.width(levelArrow);
            }
            left=Math.max(left,x+r.power_x);
        }
        var category=archetype!=null?archetype:inspection.ammo();
        if(category!=null){
            panel(g,left,y+8,2,r.power_height-16,0xffffff,.32f);
            int glyph=archetype==null?inspection.ammoGlyph(g,left+r.power_x,y,r.power_height,opacity)
                    :inspection.archetypeGlyph(g,left+r.power_x,y,r.power_height,opacity);
            g.drawString(font,category,left+r.power_x+glyph,baseline,faded(0xffffffff),false);
        }
    }
    private static int deltaColor(int delta){
        return delta==0?0xffffffff:delta>0?0xff87c58d:0xffc56c6c;
    }
    private void drawStats(GuiGraphics g,EquipmentRows r,int y){
        var font=Minecraft.getInstance().font;
        // Match informationText: control Y is the line box top, MC draws
        // TrueType glyphs about its own 7-unit origin.
        int baseline=Math.round(GuiRenderResources.characterOptions().information().statText().size()-7);
        for(var row:comparison){
            int labelX=r.label_x+r.label_width-font.width(row.label);
            g.drawString(font,row.label,labelX,y+r.label_y+baseline,faded(tint(r.label_alpha)),false);
            int colour=deltaColor(row.difference);
            if(row.bar){
                panel(g,r.bar_x,y+r.bar_y,r.bar_w,r.bar_h,0xffffff,r.track_alpha);
                int max=total==null?r.weapon_range:r.armor_range;
                int value=Math.round(r.bar_w*Math.clamp(row.value/(float)max,0,1));
                int base=Math.round(r.bar_w*Math.clamp((row.value-row.difference)/(float)max,0,1));
                int common=Math.min(value,base);
                if(common>0)panel(g,r.bar_x,y+r.bar_y,common,r.bar_h,0xffffff,r.value_alpha);
                if(value!=base)panel(g,r.bar_x+common,y+r.bar_y,Math.abs(value-base),r.bar_h,colour,r.value_alpha);
            }
            var number=row.delta==null?row.number:row.delta;
            if(number!=null)g.drawString(font,number,row.bar?r.number_x:r.bar_x,y+r.number_y+baseline,faded(colour),false);
            y+=r.row;
        }
        if(total!=null){
            g.drawString(font,totalLabel,r.label_x+r.label_width-font.width(totalLabel),y+r.total_y+Math.round(prepared.layout.description.baseline-7),faded(tint(r.total_alpha)),false);
            g.drawString(font,total,r.total_x,y+r.total_y+baseline,faded(deltaColor(totalDifference)),false);
        }
    }
    /** Independent details_screen, content-local controls from 80C0E4B1. */
    private void renderDetail(GuiGraphics g,NativeCharacterOptions.Prepared options,Prepared data,boolean hasPower){
        var d=GuiRenderResources.inspection();
        var layout=data.layout;var r=data.equipment;
        var font=Minecraft.getInstance().font;
        g.pose().pushPose();g.pose().scale(1/3f,1/3f,1);
        g.pose().translate(d.content()[0],d.content()[1],0);
        var icon=InspectTheme.gearIcon(candidate);
        if(icon!=null)g.blitSprite(icon,0,0,d.icon(),d.icon());
        g.pose().pushPose();g.pose().translate(d.title()[0],d.title()[1],0);
        float scale=Math.min(d.title()[3]/layout.title.lineAdvance,d.title()[2]/(float)Math.max(1,font.width(detailName)));
        g.pose().scale(scale,scale,1);
        g.drawString(font,detailName,0,Math.round(layout.title.baseline-7),0xffffffff,false);
        g.pose().popPose();
        int subY=d.subtitle()[1]+Math.round(layout.subtitle.baseline-7);
        for(var line:subtitle){g.drawString(font,line,d.subtitle()[0],subY,tint(layout.subtitle.alpha),false);subY+=Math.round(layout.subtitle.lineAdvance);}
        int belowTitle=Math.max(d.header(),subY);
        if(!flavor.isEmpty()){
            g.pose().pushPose();g.pose().translate(-layout.description.x,belowTitle,0);
            draw(g,detailFlavor,item.flavorStyle,0xffffffff,0);g.pose().popPose();
            belowTitle+=Math.max(d.flavor()-d.row(),Math.round(detailFlavor.size()*item.flavorStyle.lineAdvance+item.flavorStyle.bottom));
        }
        if(total==null){
            inspection.appearance(appearance,appliedShader,canApplyShader);
            if(appearance&&inspection.hasAppearance()){
                inspection.drawAppearance(g,belowTitle);
                g.pose().popPose();
                return;
            }
            inspection.navigation(g);
        }
        inspection.backdrop(g,total!=null);
        if(total!=null){
            if(!guardianStats.isEmpty())EquipmentModOverview.totals(g,guardianStats,d.stats()[0],d.stats()[1]+4*d.row());
            inspection.armor(g,belowTitle);
        }else inspection.weapon(g,r,belowTitle);
        if(hasPower&&power!=null){
            inspection.power(g,total!=null);
            var pt=options.information().powerText();
            float powerScale=(d.powerHeight()-d.row())/pt.size();
            g.pose().pushPose();
            g.pose().translate(d.stats()[0]+d.power()/2-d.row()+d.powerHeight(),d.stats()[1]+d.row()*(total!=null?5:1),0);
            g.pose().scale(powerScale,powerScale,1);
            g.drawString(font,power,0,Math.round(pt.size()-7),inspection.powerColor(),false);
            g.pose().popPose();
        }

        g.pose().popPose();
    }
    private void draw(GuiGraphics g,List<FormattedCharSequence> lines,Text style,int colour,int offset){
        var font=Minecraft.getInstance().font;
        int tint=Math.round(style.alpha*(colour>>>24))<<24|colour&0xffffff;
        float y=offset+style.y+style.baseline-7;
        for(var line:lines){
            g.drawString(font,line,Math.round(style.x),Math.round(y),faded(tint),false);
            y+=style.lineAdvance;
        }
    }
}
