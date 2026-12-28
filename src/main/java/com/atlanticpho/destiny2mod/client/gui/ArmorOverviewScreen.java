package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.ArmoryService;
import com.atlanticpho.destiny2mod.menu.GuardianMenuPacket;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class ArmorOverviewScreen extends Screen implements GuardianMenuSession.Owner {
    private final List<List<String>> alternatives=new ArrayList<>(Collections.nCopies(9,List.of()));
    private long inventoryRevision=-1;
    private GuardianClass countedClass;
    private InspectTheme theme;private boolean requested;
    private final NativeCharacterOptions.Card ghostCard=new NativeCharacterOptions.Card();
    private final GuardianMenuSession session=new GuardianMenuSession(this);
    private int expanded=-1,page;private boolean vault;private int vaultKeys;
    private CharacterSubclassSelector selector;
    private final NativeCharacterPages.Display characterPages=new NativeCharacterPages.Display();
    private final NativeCharacterOptions.ModTab modTab=new NativeCharacterOptions.ModTab();
    private final NativeCharacterOptions.ActionBar actions=new NativeCharacterOptions.ActionBar();
    private final NativeCharacterOptions.InformationDisplay information=new NativeCharacterOptions.InformationDisplay();
    private final NativeItemTooltip itemTooltip=NativeItemTooltip.forCharacter();
    private List<Integer> equipmentStats=D2ArmorData.ZERO;
    private NativeCharacterScene.Display characterScene;
    private final NativeCharacterOptions.Card[] cards=new NativeCharacterOptions.Card[9];
    private final NativeCharacterOptions.Grid[] grids=new NativeCharacterOptions.Grid[9];
    private final long opened=System.nanoTime();
    private double optionClock;
    private Runnable afterSceneExit;

    public ArmorOverviewScreen(){super(Component.literal("角色"));for(int i=0;i<cards.length;i++){cards[i]=new NativeCharacterOptions.Card();grids[i]=new NativeCharacterOptions.Grid();}}
    public GuardianMenuSession session(){return session;}
    public static void receive(ArmorStatePacket packet){var mc=Minecraft.getInstance();if(mc.player!=null)mc.player.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),packet.guardianClass());}
    @Override protected void init(){
        vaultKeys=0;
        if(characterScene==null){characterScene=new NativeCharacterScene.Display();characterPages.reopen();}
        characterPages.update(-1,-1,(System.nanoTime()-opened)*1e-6);
        NativeSubclassScene.prepareViewport();
        modTab.bind(symbol(org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT));
        actions.bind(symbol(org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL),
                NativeSkillTooltip.inputGlyph(GuardianMenuKeys.VAULT),NativeSkillTooltip.inputGlyph(minecraft.options.keyInventory),
                NativeSkillTooltip.inputGlyph(GuardianMenuKeys.BACK));
        theme=new InspectTheme(width,height);session.widgets(this,b->addRenderableWidget(b));if(vault)session.refreshVault();else session.refresh();
        if(!requested){
            requested=true;
            NetworkHandler.sendToServer(new ArmorRequestPacket(0));
            GuardianSkillClient.query();
        }
        selector=new CharacterSubclassSelector(theme,b->addRenderableWidget(b),branch->leave(()->minecraft.setScreen(new GuardianSkillScreen(this,branch))));
    }
    @Override public void mouseMoved(double mx,double my){
        selector.update(mx,my);
        super.mouseMoved(mx,my);
    }
    @Override public void tick(){
        long now=System.nanoTime();
        if(afterSceneExit!=null&&characterPages.exitComplete((now-opened)*1e-6)){
            var next=afterSceneExit;afterSceneExit=null;next.run();return;
        }
        session.tick();
        refreshEquipment();
    }
    private void refreshEquipment(){
        if(minecraft.player==null)return;
        var kind=minecraft.player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        long revision=ArmoryClient.revision();
        if(inventoryRevision==revision&&countedClass==kind)return;
        inventoryRevision=revision;
        countedClass=kind;
        equipmentStats=ArmorEquipment.stats(minecraft.player);
        for(int i=0;i<3;i++)alternatives.set(i,ArmoryClient.keys(vault?"v":"r",i));
        var armorChoices=new ArrayList<List<String>>(6);for(int i=0;i<6;i++)armorChoices.add(new ArrayList<>());
        for(String key:ArmoryClient.keys(vault?"v":"i",-1)){
            var stack=ArmoryClient.entry(key).stack();
            for(int i=0;i<6;i++){
                int slot=i==5?5:GuardianUi.ORDER[i].ordinal();
                if(ArmoryService.armorCandidate(minecraft.player,stack,slot)){
                    armorChoices.get(i).add(key);
                    break;
                }
            }
        }
        for(int i=0;i<6;i++)alternatives.set(i+3,List.copyOf(armorChoices.get(i)));
        if(expanded>=0)page=Math.min(page,GuiRenderResources.characterOptions().grid().lastPage(alternatives.get(expanded).size()));
    }
    void leave(Runnable next){
        if(afterSceneExit!=null)return;
        long now=System.nanoTime();afterSceneExit=next;
        characterPages.requestExit((now-opened)*1e-6);
    }
    @Override public void onClose(){leave(()->minecraft.setScreen(null));}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){}
    private static boolean hit(int x,int y,int xx,int yy,int size){return x>=xx&&x<xx+size&&y>=yy&&y<yy+size;}
    private int armorSlot(){return expanded==8?5:GuardianUi.ORDER[expanded-3].ordinal();}
    private static NativeCharacterOptions.EquipmentLayout layout(){return GuiRenderResources.characterOptions().equipment();}
    private static int slotX(int slot){return layout().x(slot);}
    private static int slotY(int slot){return layout().y(slot);}
    private static int cardSize(){return Math.round(layout().card());}
    private boolean equipmentInput(){return !characterPages.appearance()&&afterSceneExit==null;}
    private int visibleArmor(){
        return layout().visibleArmor(!minecraft.player.getItemBySlot(EquipmentSlot.FEET).isEmpty(),
                !alternatives.get(grids.length-1).isEmpty());
    }
    private void advanceEquipment(){
        for(int i=0;i<grids.length;i++)grids[i].update(equipmentInput()&&i==expanded,i<3,slotX(i),slotY(i),339,optionClock);
    }
    private void updateEquipmentPointer(float x,float y){
        advanceEquipment();
        int next=-1;
        int end=3+visibleArmor();
        if(expanded>=end){expanded=-1;page=0;}
        for(int i=0;i<end;i++)if(hit((int)x,(int)y,slotX(i),slotY(i),cardSize())){next=i;break;}
        if(next<0&&expanded>=0&&grids[expanded].retains(x,y,slotX(expanded),slotY(expanded)))next=expanded;
        if(next!=expanded){expanded=next;page=0;advanceEquipment();}
    }
    private ItemStack armor(int i){return i==5?minecraft.player.getItemBySlot(EquipmentSlot.FEET):ArmorEquipment.get(minecraft.player,GuardianUi.ORDER[i]);}
    private void equippedCard(GuiGraphics g,ItemStack stack,int slot,int x,int y,int size,boolean over){
        String key=slot<3?"i"+slot:"a"+(slot==8?5:GuardianUi.ORDER[slot-3].ordinal());
        cards[slot].draw(g,key,stack,x,y,size,over,optionClock,characterPages.opacity(0));
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(minecraft.player==null)return;
        refreshEquipment();
        NativeCharacterOptions.drawCharacterBackdrop(g,width,height);
        theme.push(g);
        // Submit the background while the full-page viewport is active. The
        // inventory entity renderer changes the scissor before its first draw.
        g.flush();
        int x=(int)((mx-theme.ox)/theme.scale),y=(int)((my-theme.oy)/theme.scale);
        var kind=minecraft.player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        long now=System.nanoTime();optionClock=(now-opened)*1e-6;
        characterPages.update(afterSceneExit==null?x:-1,afterSceneExit==null?y:-1,optionClock);
        selector.page(characterPages.opacity(0),equipmentInput(),characterPages.offsetY(0));selector.update(mx,my);
        characterScene.select(kind,now);characterScene.draw(g,theme,mx,my,now,characterPages);
        int equipmentY=Math.round(y-characterPages.offsetY(0));
        if(equipmentInput())updateEquipmentPointer(x,equipmentY);else advanceEquipment();
        if(characterPages.opacity(0)>0){
        characterPages.pushContent(g,0);
        for(int i=0;i<3;i++){
            var stack=minecraft.player.getInventory().getItem(i);
            int xx=slotX(i),yy=slotY(i);
            boolean over=equipmentInput()&&hit(x,equipmentY,xx,yy,cardSize());
            equippedCard(g,stack,i,xx,yy,cardSize(),over);
        }
        for(int i=0,count=visibleArmor();i<count;i++){
            int xx=slotX(i+3),yy=slotY(i+3);
            var stack=armor(i);
            boolean over=equipmentInput()&&hit(x,equipmentY,xx,yy,cardSize());
            equippedCard(g,stack,i+3,xx,yy,cardSize(),over);
        }
        information.draw(g,equipmentStats,session.light(),session.data()!=null,equipmentInput()?x:Float.NEGATIVE_INFINITY,
                equipmentInput()?equipmentY:Float.NEGATIVE_INFINITY,optionClock,characterPages.opacity(0));
        int ghostX=Math.round(layout().ghostX()),ghostY=Math.round(layout().ghostY());
        boolean ghostFocus=equipmentInput()&&hit(x,equipmentY,ghostX,ghostY,cardSize());
        String shell=com.atlanticpho.destiny2mod.collection.CollectionCatalogue.selected(minecraft.player,"ghost");
        var shellEntry=GuiRenderResources.characterSelection().entries().get(shell);
        if(shellEntry!=null)ghostCard.drawSource(g,shellEntry.art(),ghostX,ghostY,cardSize(),ghostFocus,optionClock,characterPages.opacity(0));
        else ghostCard.drawOption(g,"ghost",ghostX,ghostY,cardSize(),ghostFocus,optionClock,characterPages.opacity(0));
        float pointerX=equipmentInput()?x:Float.NEGATIVE_INFINITY,pointerY=equipmentInput()?equipmentY:Float.NEGATIVE_INFINITY;
        for(int i=0;i<grids.length;i++)if(i!=expanded)grids[i].draw(g,alternatives.get(i),0,pointerX,pointerY,optionClock,characterPages.opacity(0));
        if(expanded>=0){
            var grid=grids[expanded];var keys=alternatives.get(expanded);grid.draw(g,keys,page,pointerX,pointerY,optionClock,characterPages.opacity(0));
        }
        modTab.draw(g,equipmentInput()&&modTab.hit(x,equipmentY),optionClock,characterPages.opacity(0));
        g.pose().popPose();
        }
        characterPages.drawAppearance(g,x,y);
        actions.draw(g,characterPages.appearance(),vault,-theme.ox/theme.scale,(width-theme.ox)/theme.scale);
        characterPages.drawControl(g);
        String notice=GuardianSkillClient.notice();
        if(notice.isEmpty())notice=ArmoryClient.notice();
        if(!notice.isEmpty())InspectTheme.text(g,notice,174,329,InspectTheme.MUTED);
        theme.pop(g);session.render(g,width,height);super.render(g,mx,my,dt);
        selector.details(g,mx,my);
        ItemStack hovered=ItemStack.EMPTY;boolean wornSlot=false;
        if(equipmentInput()&&expanded>=0){
            var grid=grids[expanded];int cell=grid.cellAt(x,equipmentY),index=page*grid.capacity()+cell;var keys=alternatives.get(expanded);
            if(cell>=0&&index<keys.size())hovered=ArmoryClient.entry(keys.get(index)).stack();
            else if(hit(x,equipmentY,slotX(expanded),slotY(expanded),cardSize())){
                wornSlot=true;
                hovered=expanded<3?minecraft.player.getInventory().getItem(expanded):armor(expanded-3);
            }
        }
        if(characterPages.tooltip(itemTooltip,g,theme,width,height,mx,my,x,y))return;
        if(equipmentInput()&&hit(x,equipmentY,Math.round(layout().ghostX()),Math.round(layout().ghostY()),cardSize())){
            itemTooltip.option(g,theme,width,height,mx,my,"option/ghost",NativeItemTooltip.Option.EQUIPPED,
                    layout().ghostX(),layout().ghostY()+characterPages.offsetY(0),cardSize(),cardSize());
        }else if(hovered.isEmpty())itemTooltip.hide();
        else if(expanded==grids.length-1){
            // The additional feet slot is owned by Minecraft, including its
            // component tooltips. It is not a sixth Guardian armour definition.
            itemTooltip.hide();
            g.renderTooltip(font,hovered,mx,my);
        }else itemTooltip.gear(g,theme,width,height,mx,my,hovered,wornSlot);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(afterSceneExit!=null)return true;
        if(super.mouseClicked(mx,my,button))return true;
        int x=(int)((mx-theme.ox)/theme.scale),y=(int)((my-theme.oy)/theme.scale);
        if(button==0&&equipmentInput()&&modTab.hit(x,Math.round(y-characterPages.offsetY(0))))return openMods();
        if(button==0&&characterPages.toggleAt(x,y)){selectAppearance(!characterPages.appearance());return true;}
        if(characterPages.appearance()){
            if(button==0){
                String id=characterPages.emblemAt(x,y);
                if(id!=null){
                    NetworkHandler.sendToServer(new GuardianMenuPacket.EquipNamecard(id));
                    return true;
                }
            }
            String category=characterPages.optionAt(x,y);
            if((button==0||button==1)&&(category.equals("sparrows")||category.equals("ship"))){
                leave(()->minecraft.setScreen(new com.atlanticpho.destiny2mod.client.collection.CollectionPreviewScreen(
                        this,category.equals("sparrows")?"sparrow":"ship")));
                return true;
            }
            if((button==0||button==1)&&NativeCharacterPages.Display.collection(category)){
                leave(()->minecraft.setScreen(new CharacterCollectionScreen(this,category)));
                return true;
            }
            return false;
        }
        y=Math.round(y-characterPages.offsetY(0));updateEquipmentPointer(x,y);
        if(expanded>=0){
            var grid=grids[expanded];int cell=grid.cellAt(x,y),index=page*grid.capacity()+cell;var keys=alternatives.get(expanded);
            if(cell>=0&&index<keys.size()){
                String key=keys.get(index);if(button==0)ArmoryClient.action(GuardianMenuKeys.quickMoveDown()?(vault?(expanded>=3?"inventory":"reserve"):"vault"):(expanded>=3?"armor:"+armorSlot():"equip"),key);
                if(button==1){
                    var selected=ArmoryClient.stack(key).copy();boolean refit=expanded<3&&GuardianMenuKeys.quickMoveDown();
                    leave(()->minecraft.setScreen(refit?new GunRefitScreen(selected,this,key):new ArmorItemInspectScreen(this,selected,false,key)));
                }return true;
            }
        }
        for(int i=0,count=visibleArmor();i<count;i++)if(hit(x,y,slotX(i+3),slotY(i+3),cardSize())){
            if(button==0){expanded=i+3;page=0;}
            else if(button==1&&!armor(i).isEmpty()){
                var selected=armor(i).copy();int slot=i;
                boolean upgrade=GuardianMenuKeys.quickMoveDown()&&slot<5&&selected.getItem() instanceof D2ArmorPiece;
                leave(()->minecraft.setScreen(upgrade?
                        new ArmorWorkshopScreen(this,GuardianUi.ORDER[slot].ordinal()):new ArmorItemInspectScreen(this,selected,true,"a"+(slot==5?5:GuardianUi.ORDER[slot].ordinal()))));
            }return true;
        }
        if((button==0||button==1)&&hit(x,y,Math.round(layout().ghostX()),Math.round(layout().ghostY()),cardSize())){
            if(button==1&&!com.atlanticpho.destiny2mod.ghost.GhostMods.sockets(minecraft.player).isEmpty())
                leave(()->minecraft.setScreen(ArmorModsScreen.ghost(this)));
            else leave(()->minecraft.setScreen(new com.atlanticpho.destiny2mod.client.collection.CollectionPreviewScreen(this,"ghost")));
            return true;
        }
        for(int i=0;i<3;i++)if(hit(x,y,slotX(i),slotY(i),cardSize())){
            var stack=minecraft.player.getInventory().getItem(i);
            if(button==1&&ArmoryService.group(stack)>=0){var selected=stack.copy();int slot=i;
                boolean refit=GuardianMenuKeys.quickMoveDown();
                leave(()->minecraft.setScreen(refit?new GunRefitScreen(selected,this,slot):new ArmorItemInspectScreen(this,selected,true,"i"+slot)));}
            else if(button==0&&GuardianMenuKeys.quickMoveDown())ArmoryClient.action("vault","i"+i);
            else if(button==0){expanded=i;page=0;}return true;
        }
        return false;
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        if(afterSceneExit!=null)return true;
        if(characterPages.appearance())return characterPages.scroll((float)((x-theme.ox)/theme.scale),(float)((y-theme.oy)/theme.scale),vertical);
        if(expanded>=0&&vertical!=0){int last=grids[expanded].lastPage(alternatives.get(expanded).size());page=Math.clamp(page+(vertical<0?1:-1),0,last);return true;}
        return super.mouseScrolled(x,y,horizontal,vertical);
    }
    private void selectAppearance(boolean lower){
        expanded=-1;page=0;setFocused(null);
        optionClock=(System.nanoTime()-opened)*1e-6;
        characterPages.select(lower,optionClock);
        selector.page(characterPages.opacity(0),!lower,characterPages.offsetY(0));
        advanceEquipment();
    }
    private boolean openMods(){leave(()->minecraft.setScreen(new ArmorModsScreen(this)));return true;}
    private static net.minecraft.network.chat.Component symbol(int key){
        var input=com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(key);
        return net.minecraft.network.chat.Component.literal(Character.toString(NativeSkillTooltip.inputGlyphCode(input)));
    }
    private static boolean vaultSwitch(int key){
        return key==org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL||key==org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_CONTROL;
    }
    @Override public boolean keyReleased(int key,int scan,int mods){
        if(vaultSwitch(key))vaultKeys&=~(key==org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL?1:2);
        return super.keyReleased(key,scan,mods);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(afterSceneExit!=null)return true;
        if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT&&mods==0&&equipmentInput())return openMods();
        if(!characterPages.appearance()&&GuardianMenuKeys.matches(GuardianMenuKeys.APPEARANCE_DOWN,key,scan)){selectAppearance(true);return true;}
        if(characterPages.appearance()&&(GuardianMenuKeys.matches(GuardianMenuKeys.APPEARANCE_UP,key,scan)||GuardianMenuKeys.matches(GuardianMenuKeys.BACK,key,scan))){selectAppearance(false);return true;}
        if(vaultSwitch(key)&&equipmentInput()){
            int held=vaultKeys;
            vaultKeys|=key==org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL?1:2;
            if(held!=0)return true;
            vault=!vault;page=0;inventoryRevision=-1;if(vault)session.refreshVault();else session.refresh();refreshEquipment();return true;
        }
        return session.key(key,scan,mods)||super.keyPressed(key,scan,mods);
    }
    @Override public void removed(){afterSceneExit=null;if(characterScene!=null)characterScene.close();characterScene=null;super.removed();}
}
