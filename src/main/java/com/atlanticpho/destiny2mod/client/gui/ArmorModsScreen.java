package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class ArmorModsScreen extends Screen implements GuardianMenuSession.Child {
    private final Screen parent;
    private NativeModSelection binding;
    public static ArmorModsScreen ghost(Screen parent){
        var page=new ArmorModsScreen(parent,false);
        page.binding=new NativeModSelection(null);
        return page;
    }
    protected void bindWeapon(ItemStack gun){binding=new NativeModSelection(gun);}
    public static void ghostState(GhostModState response){
        if(net.minecraft.client.Minecraft.getInstance().screen instanceof ArmorModsScreen page&&page.binding!=null)
            page.binding.ghostState(response);
    }
    private final NativeCharacterScene.Display overview=new NativeCharacterScene.Display();
    private final NativeCharacterScene.ItemPreview focus=new NativeCharacterScene.ItemPreview();
    private final List<ItemStack> slots=new ArrayList<>();
    private final NativeItemTooltip tooltip=new NativeItemTooltip();
    private List<Integer> totals;
    private InspectTheme theme;
    private boolean armor=true;
    private int selected=-1;
    private int socket;
    private final EquipmentModOverview panel=new EquipmentModOverview();
    private ArmorWorkshopState state;
    private boolean pending;
    private ArmorSlot initialSlot;
    public ArmorModsScreen(Screen parent,ArmorSlot part,int index){
        this(parent);initialSlot=part;socket=index;
    }
    private void query(){
        state=null;pending=true;
        NetworkHandler.sendToServer(new ArmorWorkshopRequest(GuardianUi.ORDER[selected].ordinal(),"",0,ArmorGrowth.QUERY,0,0));
    }
    void workshopState(WorkshopStatePacket response){
        if(binding!=null)binding.weaponState(response);else if(!armor)refresh();
    }
    void receive(ArmorWorkshopState response){
        if(!armor||selected<0||response.slot()!=GuardianUi.ORDER[selected].ordinal())return;
        var live=ArmorEquipment.get(minecraft.player,GuardianUi.ORDER[selected]);
        if(!ItemStack.isSameItemSameComponents(response.stack(),live))return;
        pending=false;
        if(!ItemStack.isSameItem(response.stack(),slots.get(selected))||
                response.stack().get(ModDataComponents.ARMOR_DATA.get())==null){
            select(-1);refresh();return;
        }
        state=response;slots.set(selected,response.stack().copy());
        tooltip.hide();totals=ArmorEquipment.stats(minecraft.player);
    }
    private ArmorWorkshopState quotedState;
    private int quotedSocket;
    private long quotedId;
    private boolean allowed;
    // Only a selectable candidate has an Apply action. Keep the result with
    // the same authoritative slot snapshot, never across workshop responses.
    private boolean canApply(long id,int x,int y){
        if(id==0||selected<0||pending||state==null)return false;
        var part=GuardianUi.ORDER[selected];
        if(panel.displayedChoice(selected,socket,x,y,panel.choices(part,socket).size()+1)<=0)return false;
        if(quotedState!=state||quotedSocket!=socket||quotedId!=id){
            quotedState=state;quotedSocket=socket;quotedId=id;
            var data=state.stack().get(ModDataComponents.ARMOR_DATA.get());
            allowed=data!=null&&
                    ArmorGrowth.quote(data,ArmorGrowth.SOCKET,(int)id,socket,part).allowed();
        }
        return allowed;
    }
    private void applySocket(int key){
        if(pending)return;
        if(state==null){query();return;}
        var slot=GuardianUi.ORDER[selected];var stack=state.stack();
        if(!ItemStack.isSameItemSameComponents(stack,ArmorEquipment.get(minecraft.player,slot))){
            refresh();return;
        }
        var quote=ArmorGrowth.quote(stack.get(ModDataComponents.ARMOR_DATA.get()),ArmorGrowth.SOCKET,key,socket,slot);
        if(!quote.allowed())return;
        pending=true;
        NetworkHandler.sendToServer(new ArmorWorkshopRequest(state.slot(),ArmorWorkshop.identity(stack),
                stack.getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0),ArmorGrowth.SOCKET,key,socket));
    }
    private long revision;
    private NativeItemTooltip.Prepared definitions;
    private final EquipmentInspection[] weapons=new EquipmentInspection[3];
    private void bindWeapons(){
        definitions=GuiRenderResources.itemTooltips();
        if(armor){
            java.util.Arrays.fill(weapons,null);
            return;
        }
        boolean zh=minecraft.options.languageCode.startsWith("zh");
        for(int i=0;i<weapons.length;i++){
            var item=slots.get(i);
            weapons[i]=!item.isEmpty()&&com.atlanticpho.destiny2mod.menu.ArmoryService.group(item)>=0
                    ?new EquipmentInspection(item,definitions,zh):null;
        }
    }

    protected ArmorModsScreen(Screen parent,boolean armor){this(parent);this.armor=armor;}
    public ArmorModsScreen(Screen parent){super(Component.literal("模组自定义"));this.parent=parent;}
    @Override public Screen parent(){return parent;}
    @Override protected void init(){
        theme=new InspectTheme(width,height);
        NativeSubclassScene.prepareViewport();
        if(binding!=null){panel.standalone=true;binding.open();return;}
        refresh();
        if(initialSlot!=null){
            for(int i=0;i<slots.size();i++)if(GuardianUi.ORDER[i]==initialSlot&&!slots.get(i).isEmpty()){
                int initial=socket;select(i);socket=initial;break;
            }
            initialSlot=null;
        }
    }
    @Override public void removed(){
        if(binding!=null)binding.close();
        focus.close();overview.close();super.removed();
    }
    private void select(int row){
        if(row==selected)return;
        selected=row;tooltip.hide();socket=0;state=null;
        if(row<0)focus.close();
        else {overview.close();prepareFocus();query();}
    }
    private void prepareFocus(){
        com.atlanticpho.destiny2mod.client.render.armor.ArmorArtAssets.prepareDisplay(
                com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer.art(minecraft.player,slots.get(selected)));
    }
    private void refresh(){
        revision=ArmoryClient.revision();
        // Storage updates need not change any worn slot. Keep the popup's
        // visibility track and existing preview bindings across those updates.
        int count=armor?GuardianUi.ORDER.length:weapons.length;
        boolean changed=slots.size()!=count;
        String previous=armor&&selected>=0&&selected<slots.size()?ArmorWorkshop.identity(slots.get(selected)):"";
        if(changed)slots.clear();
        for(int i=0;i<count;i++){
            var item=armor?ArmorEquipment.get(minecraft.player,GuardianUi.ORDER[i]):minecraft.player.getInventory().getItem(i);
            if(i>=slots.size())slots.add(item.copy());
            else if(!ItemStack.matches(item,slots.get(i))){slots.set(i,item.copy());changed=true;}
        }
        totals=ArmorEquipment.stats(minecraft.player);
        if(changed||definitions!=GuiRenderResources.itemTooltips())bindWeapons();
        if(selected>=0){
            var current=slots.get(selected);
            var profile=EquipmentInspection.profile(current);
            if(profile==null||!profile.modern()||current.get(ModDataComponents.ARMOR_DATA.get())==null)select(-1);
            else{
                prepareFocus();
                if(state!=null&&!ItemStack.isSameItemSameComponents(current,state.stack())
                        ||state==null&&!previous.equals(ArmorWorkshop.identity(current)))query();
            }
        }
    }
    @Override public void tick(){
        if(binding!=null){if(!binding.live())onClose();return;}
        if(revision!=ArmoryClient.revision())refresh();
        else if(definitions!=GuiRenderResources.itemTooltips())bindWeapons();
    }
    private void tab(boolean next){
        if(next==armor)return;
        select(-1);armor=next;refresh();
    }
    @Override public void onClose(){
        if(selected>=0){select(-1);return;}
        minecraft.setScreen(parent);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float d){}
    private int local(double pixel,int origin){return (int)Math.floor((pixel-origin)*3/theme.scale);}
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(binding==null&&mods==0&&(key==65||key==68)){tab(!armor);return true;}
        if(key==263){onClose();return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical){
        if(binding==null&&(!armor||selected<0))return false;
        int count=binding!=null?binding.choiceCount():panel.choices(GuardianUi.ORDER[selected],socket).size()+1;
        int x=local(mx,theme.ox),y=local(my,theme.oy);
        if(x<EquipmentModOverview.GRID||x>=panel.choicesRight()||y<EquipmentModOverview.CHOICES
                ||y>=EquipmentModOverview.CHOICES+GuiRenderResources.inspection().grid().rows()*EquipmentModOverview.PITCH)return false;
        return panel.scroll(count,vertical);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        int x=local(mx,theme.ox),y=local(my,theme.oy);
        if(binding!=null){
            if(button!=0)return false;
            if(EquipmentModOverview.home(x,y)){onClose();return true;}
            return binding.press(panel,x,y);
        }
        int tab=EquipmentModOverview.tab(x,y);
        if(button==0&&tab>=0){tab(tab==0);return true;}
        if(button==0&&EquipmentModOverview.home(x,y)){select(-1);return true;}
        int row=EquipmentModOverview.row(x,y,slots.size(),armor&&selected<0);
        if(!armor&&row<0){
            for(int i=0;i<weapons.length;i++){
                if(weapons[i]!=null&&weapons[i].overviewHit(EquipmentModOverview.GRID,EquipmentModOverview.FIRST+i*EquipmentModOverview.PITCH,x,y)){
                    row=i;break;
                }
            }
        }
        if(row>=0&&!slots.get(row).isEmpty()){
            if(armor){
                var profile=EquipmentInspection.profile(slots.get(row));
                if(profile==null||!profile.modern()){
                    if(button!=1||x>=EquipmentModOverview.GRID)return false;
                }
            }else if(com.atlanticpho.destiny2mod.menu.ArmoryService.group(slots.get(row))<0)return false;
            if(!armor&&button==0&&com.atlanticpho.destiny2mod.workshop.WeaponMods.hasGeneralSlot(slots.get(row))){
                minecraft.setScreen(new WeaponWorkshopScreen(this,slots.get(row)));return true;
            }
            if(button==1||!armor&&button==0){
                String key=armor?"a"+GuardianUi.ORDER[row].ordinal():"i"+row;
                minecraft.setScreen(new ArmorItemInspectScreen(this,slots.get(row),true,key));return true;
            }
            if(button==0&&slots.get(row).get(ModDataComponents.ARMOR_DATA.get())!=null){
                select(row);
                int hit=EquipmentModOverview.overviewCell(x,y,EquipmentModOverview.FIRST+row*EquipmentModOverview.PITCH);
                if(hit>=0)socket=hit;
                return true;
            }
        }
        if(selected>=0){
            var item=slots.get(selected);
            var profile=EquipmentInspection.profile(item);
            var data=item.get(ModDataComponents.ARMOR_DATA.get());
            if(profile==null||!profile.modern()||data==null)return false;
            int col=EquipmentModOverview.cell(x,y,EquipmentModOverview.GRID,EquipmentModOverview.TOP,profile.count(data));
            int hit=profile.index(data,col);
            if(hit>=ArmorMod.COUNT){
                if(button==0)minecraft.setScreen(new ArmorWorkshopScreen(this,GuardianUi.ORDER[selected].ordinal(),
                        hit==ArmorMod.COUNT?ArmorGrowth.UPGRADE:ArmorGrowth.SWAP));
                return true;
            }
            if(hit>=0){
                socket=hit;
                if(button==1)applySocket(0);
                return true;
            }
            var options=panel.choices(GuardianUi.ORDER[selected],socket);
            int choice=panel.displayedChoice(selected,socket,x,y,options.size()+1);
            if(button==0&&choice>=0){
                if(choice==0){applySocket(0);return true;}
                var mod=options.get(choice-1);
                applySocket((int)mod.hash);
                return true;
            }
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        int x=local(mx,theme.ox),y=local(my,theme.oy);
        NativeCharacterOptions.drawBackdrop(g,width,height);
        theme.push(g);
        g.pose().pushPose();
        g.pose().scale(1/3f,1/3f,1);
        EquipmentModOverview.backdrop(g);
        g.pose().popPose();
        g.flush();
        if(binding!=null){
            long hash=binding.render(g,panel,theme,x,y,dt);
            theme.pop(g);
            tooltip.renderPlug(g,theme,width,height,mx,my,hash,binding.canApply(hash),y>=EquipmentModOverview.CHOICES?panel.choicesRight():0);
            return;
        }
        if(selected<0){
            long now=System.nanoTime();
            overview.selectOverview(minecraft.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()),now);
            overview.drawOverview(g,now);
        }else focus.drawOverview(g,slots.get(selected));
        g.pose().scale(1/3f,1/3f,1);
        panel.update(selected,socket,System.nanoTime()*1e-6);
        panel.draw(g,slots,armor,selected,selected>=0?GuardianUi.ORDER[selected].label:armor?"护甲总览":"武器总览",x,y,socket);
        if(!armor)for(int i=0;i<weapons.length;i++){
            if(weapons[i]!=null)weapons[i].overview(g,EquipmentModOverview.GRID,EquipmentModOverview.FIRST+i*EquipmentModOverview.PITCH,x,y);
        }
        EquipmentModOverview.power(g,com.atlanticpho.destiny2mod.client.ClientLightData.currentLight);
        EquipmentModOverview.totals(g,totals,1190,780);
        theme.pop(g);
        int row=EquipmentModOverview.row(x,y,slots.size(),false);
        if(row>=0&&!slots.get(row).isEmpty())tooltip.gear(g,theme,width,height,mx,my,slots.get(row),true);
        else if(armor){
            int target=selected>=0?selected:EquipmentModOverview.row(x,y,slots.size(),true);
            long id=target<0||slots.get(target).isEmpty()?0:panel.hoveredPlug(slots.get(target),x,y,socket,
                    selected<0,EquipmentModOverview.FIRST+target*EquipmentModOverview.PITCH);
            boolean grid=id!=0&&selected>=0&&y>=EquipmentModOverview.CHOICES;
            tooltip.renderPlug(g,theme,width,height,mx,my,id,canApply(id,x,y),grid?panel.choicesRight():0);
        }else tooltip.hide();
        super.render(g,mx,my,dt);
    }
}
