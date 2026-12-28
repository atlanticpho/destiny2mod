package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.input.ArmorInput;
import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.menu.GuardianNamecards;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.GuardianMenuPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.*;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys;

/** One navigation session owns its pages, preserving searches and scroll on return. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class GuardianMenuSession {
    /** NeoForge 21.1 fires Background before ContainerScreen translates into
     * slot space. Keep vanilla progress, recipe book, text and all click paths.
     * Exact screen types avoid touching modded subclasses with their own art. */
    @net.neoforged.bus.api.SubscribeEvent
    public static void slotBackground(ContainerScreenEvent.Render.Background event){
        var screen=event.getContainerScreen();var type=screen.getClass();
        boolean storage=type==ContainerScreen.class||type==ShulkerBoxScreen.class||type==HopperScreen.class
                ||type==DispenserScreen.class||type==FurnaceScreen.class
                ||type==BlastFurnaceScreen.class||type==SmokerScreen.class;
        // Workstations draw recipes, disabled cells, cost, inputs and output ghosts
        // in their background. Only skin actual player-owned inventory cells there.
        if(!storage&&type!=AnvilScreen.class&&type!=SmithingScreen.class&&type!=CraftingScreen.class
                &&type!=MerchantScreen.class&&type!=StonecutterScreen.class&&type!=GrindstoneScreen.class
                &&type!=CartographyTableScreen.class&&type!=LoomScreen.class&&type!=EnchantmentScreen.class
                &&type!=BrewingStandScreen.class&&type!=BeaconScreen.class&&type!=CrafterScreen.class
                &&type!=HorseInventoryScreen.class)return;
        var player=Minecraft.getInstance().player;
        if(player==null)return;
        NativeCharacterOptions.drawSlots(event.getGuiGraphics(),screen.getMenu().slots,
                screen.getGuiLeft(),screen.getGuiTop(),18,null,storage?null:player.getInventory());
    }

    public interface Owner {GuardianMenuSession session();}
    public interface Child extends Owner {Screen parent();default GuardianMenuSession session(){return ownerOf(parent());}}
    public static GuardianMenuSession ownerOf(Screen screen){return screen instanceof Owner owner?owner.session():null;}
    public static boolean showing(){return active!=null&&active.visibleScope>=0&&ownerOf(Minecraft.getInstance().screen)==active;}
    private static final String[] PAGE_LABELS={"character","inventory","triumphs","collections"};
    public static String title(int page){return NativeCharacterOptions.label(PAGE_LABELS[page]);}
    private final Screen[] pages=new Screen[4];
    private int selected,vaultReturn;
    private ArmoryScreen vaultPage;
    private static GuardianMenuSession active;
    // A grant can arrive outside the menu, including at login.
    private static GuardianNamecards.State namecards=GuardianNamecards.EMPTY;
    static GuardianNamecards.State namecards(){return namecards;}
    private CompoundTag data;
    private int visibleScope=-1;
    private final NativeCharacterOptions.Navigation[] navigation={new NativeCharacterOptions.Navigation(),new NativeCharacterOptions.Navigation(),new NativeCharacterOptions.Navigation(),new NativeCharacterOptions.Navigation()};
    private final long navigationStarted=System.nanoTime();
    private Component previousInput,nextInput;
    private float previousInputX;
    private final NativeCharacterOptions.PlayerHeader profile=new NativeCharacterOptions.PlayerHeader();
    @net.neoforged.bus.api.SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){active=null;namecards=GuardianNamecards.EMPTY;GuardianCreativeInventoryScreen.Captions.clearCaptions();ArmoryClient.clear();}
    public GuardianMenuSession(Screen character){pages[0]=character;}
    /** Observe the committed screen, including setScreen(null), after the next screen's init. */
    public static void screenChanged(Screen actual){
        if(active==null||active.visibleScope<0||ownerOf(actual)==active)return;
        active.visibleScope=-1;
        active=null;
        ArmoryClient.closePresentation();
        if(Minecraft.getInstance().getConnection()!=null)NetworkHandler.sendToServer(new GuardianMenuPacket.Query(-1));
    }
    public static void receive(CompoundTag tag){
        if(tag.contains("Namecards"))namecards=GuardianNamecards.State.read(tag.getCompound("Namecards"));
        if(active!=null&&(!tag.contains("Namecards")||tag.size()>1))active.data=GuardianMenuPacket.mergeOverview(active.data,tag);
    }
    public CompoundTag data(){return data;}
    public int light(){return com.atlanticpho.destiny2mod.client.ClientLightData.currentLight;}
    public void refresh(){active=this;visibleScope=0;NetworkHandler.sendToServer(new GuardianMenuPacket.Query(0));}
    public void refreshVault(){active=this;visibleScope=1;NetworkHandler.sendToServer(new GuardianMenuPacket.Query(1));}
    public void tick(){ArmoryClient.prepare();}
    public void open(int page){
        var screen=Minecraft.getInstance().screen;
        if(screen instanceof ArmorOverviewScreen character&&Math.floorMod(page,4)!=0){character.leave(()->openCommitted(page));return;}
        openCommitted(page);
    }
    private void openCommitted(int page){
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        if(mc.screen instanceof GuardianInventoryScreen inventory)inventory.finishInventory();
        if(mc.screen instanceof GuardianBackpackScreen backpack)backpack.finishInventory();
        selected=Math.floorMod(page,4);
        if(selected==1){
            boolean creative=mc.gameMode!=null&&mc.gameMode.hasInfiniteItems();
            if(pages[1]==null||creative!=(pages[1] instanceof GuardianCreativeInventoryScreen))
                pages[1]=creative?new GuardianCreativeInventoryScreen(this):new GuardianInventoryScreen(this);
        }else if(pages[selected]==null)pages[selected]=new GuardianRecordsScreen(this,selected);
        mc.setScreen(pages[selected]);
    }
    public void openVault(){
        if(Minecraft.getInstance().screen instanceof ArmorOverviewScreen character){character.leave(this::openVaultCommitted);return;}
        openVaultCommitted();
    }
    private void openVaultCommitted(){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.screen instanceof ArmoryScreen)return;
        vaultReturn=selected;
        if(mc.screen instanceof GuardianInventoryScreen inventory)inventory.finishInventory();
        if(mc.screen instanceof GuardianBackpackScreen backpack)backpack.finishInventory();
        if(vaultPage==null)vaultPage=new ArmoryScreen(null,this);
        mc.setScreen(vaultPage);
    }
    public void returnFromVault(){open(vaultReturn);}
    private static void updateHeader(NativeCharacterOptions.PlayerHeader profile,net.minecraft.client.player.LocalPlayer player){
        var kind=player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        var loadout=GuardianSkillClient.elementalLoadout;
        var branch=loadout!=null&&loadout.guardianClass()==kind?loadout.element():null;
        profile.update(kind,branch,player.experienceLevel,GuardianNamecards.card(namecards.equipped()));
    }

    // Prime only the text actually shown in the player's creative menu. Glyph
    // pages and their invalidation remain owned by the active vanilla FontSet.
    public static boolean prepareCreativeText(net.minecraft.client.player.LocalPlayer player,int step){
        Component text;
        if(step==0){
            var header=new NativeCharacterOptions.PlayerHeader();
            header.bind(player.getName());
            text=header.name();
        }else if(step==1){
            var header=new NativeCharacterOptions.PlayerHeader();
            updateHeader(header,player);
            text=header.details();
        }else if(step<2+PAGE_LABELS.length){
            text=NativeCharacterOptions.navigationTitle(title(step-2));
        }else{
            text=NativeCharacterOptions.navigationInput(step==2+PAGE_LABELS.length?GuardianMenuKeys.PREVIOUS:GuardianMenuKeys.NEXT);
        }
        prepareGlyphs(text.getVisualOrderText());
        return step==3+PAGE_LABELS.length;
    }
    static void prepareGlyphs(net.minecraft.util.FormattedCharSequence line){
        var fonts=(com.atlanticpho.destiny2mod.mixin.client.CreativeFontAccess)(Object)Minecraft.getInstance().font;
        line.accept((index,style,code)->{
            fonts.destiny2$fontSet(style.getFont()).getGlyph(code);
            return true;
        });
    }

    public void widgets(Screen screen,java.util.function.Consumer<Button> add){
        var t=new InspectTheme(screen.width,screen.height);
        float left=604;float[] positions=new float[4];
        Component[] labels=new Component[4];
        for(int i=3;i>=0;i--){
            labels[i]=navigation[i].title(title(i));left-=navigation[i].width(labels[i]);positions[i]=left;
        }
        previousInput=NativeCharacterOptions.navigationInput(GuardianMenuKeys.PREVIOUS);nextInput=NativeCharacterOptions.navigationInput(GuardianMenuKeys.NEXT);
        previousInputX=left-NativeCharacterOptions.navigationInputWidth();
        var player=Minecraft.getInstance().player;
        if(player!=null)profile.bind(player.getName());
        for(int i=0;i<4;i++){
            int index=i;add.accept(new Tab(t,positions[i],labels[i],navigation[i],i,v->open(index)));
        }
    }
    public void render(GuiGraphics g,int width,int height){
        var mc=Minecraft.getInstance();var t=new InspectTheme(width,height);
        boolean character=mc.screen==pages[0];
        t.push(g);
        var player=mc.player;
        if(player!=null){
            updateHeader(profile,player);
            profile.draw(g,-t.ox/t.scale,(width-t.ox)/t.scale);
        }
        NativeCharacterOptions.drawNavigationInput(g,previousInput,previousInputX,12);NativeCharacterOptions.drawNavigationInput(g,nextInput,604,12);
        // Character wallet owner6570 is initially hidden in80A9FE36. Its actual
        // visibility producer remains unresolved; the old always-on text panel
        // is not a substitute for that source component.
        if(!character){
            String assets="资产同步中…";
            if(data!=null){
                var wallet=new StringBuilder(36).append("微光 ");
                appendAmount(wallet,data.getInt("Glimmer"));
                wallet.append("   光尘 ");
                appendAmount(wallet,data.getInt("Dust"));
                assets=wallet.toString();
            }
            var text=InspectTheme.face(assets,false);g.drawString(mc.font,text,615-mc.font.width(text),45,InspectTheme.WHITE,false);
        }
        g.pose().pushPose();if(mc.screen instanceof GuardianBackpackScreen bag)g.pose().scale(bag.contentWidth()/(float)width,1,1);
        if(!character){
        g.fill(0,339,640,360,0xdd111922);
        String previous=GuardianMenuKeys.label(GuardianMenuKeys.PREVIOUS);
        String next=GuardianMenuKeys.label(GuardianMenuKeys.NEXT);
        hint(g,GuardianMenuKeys.isInventory(mc.screen)
                ?previous+" / "+next+" 翻页   "+GuardianMenuKeys.label(GuardianMenuKeys.QUICK_MOVE)+" 快速移动"
                :previous+" / "+next+" 翻页",12,347,240);
        if(mc.screen instanceof ArmoryScreen)hint(g,GuardianMenuKeys.label(GuardianMenuKeys.RETURN_UP)+" ↑ 返回上页",266,347,178);
        else if(selected<=1){
            String vault=GuardianMenuKeys.label(GuardianMenuKeys.VAULT);
            hint(g,mc.screen instanceof GuardianBackpackScreen
                    ?vault+" ↓ 保险库 · "+GuardianMenuKeys.label(GuardianMenuKeys.UP)+"/"+GuardianMenuKeys.label(GuardianMenuKeys.DOWN)+" 升级"
                    :vault+" ↓ 保险库",266,347,178);
        }
        String close=GuardianMenuKeys.label(ArmorInput.KEY);
        String back=GuardianMenuKeys.label(GuardianMenuKeys.BACK);
        hint(g,selected==1
                ?GuardianMenuKeys.label(com.atlanticpho.destiny2mod.client.ghost.GhostClient.INTERACT)+" / "+close+" 关闭   "+back+" 返回"
                :close+" 关闭   "+back+" 返回",458,347,170);
        }
        g.pose().popPose();
        t.pop(g);
    }

    private static void hint(GuiGraphics g,String text,int x,int y,int width){
        var font=Minecraft.getInstance().font;var component=InspectTheme.face(text,false);float scale=Math.min(1f,width/(float)Math.max(1,font.width(component)));
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);g.drawString(font,component,0,0,InspectTheme.MUTED,false);g.pose().popPose();
    }
    public boolean key(int key,int scan,int mods){
        if(GuardianMenuKeys.closeMatches(ArmorInput.KEY,key,scan)||selected==1&&GuardianMenuKeys.closeMatches(com.atlanticpho.destiny2mod.client.ghost.GhostClient.INTERACT,key,scan)){var mc=Minecraft.getInstance();if(mc.screen instanceof ArmoryScreen)mc.setScreen(null);else if(mc.screen!=null)mc.screen.onClose();return true;}
        if(GuardianMenuKeys.matches(GuardianMenuKeys.VAULT,key,scan)&&selected<=1&&!(Minecraft.getInstance().screen instanceof ArmoryScreen)){openVault();return true;}
        if(GuardianMenuKeys.matches(GuardianMenuKeys.RETURN_UP,key,scan)&&Minecraft.getInstance().screen instanceof ArmoryScreen){returnFromVault();return true;}
        if(GuardianMenuKeys.matches(GuardianMenuKeys.PREVIOUS,key,scan)){open(selected-1);return true;}
        if(GuardianMenuKeys.matches(GuardianMenuKeys.NEXT,key,scan)){open(selected+1);return true;}
        if(GuardianMenuKeys.matches(GuardianMenuKeys.BACK,key,scan)){var mc=Minecraft.getInstance();if(mc.screen instanceof GuardianBackpackScreen)open(1);else if(mc.screen!=null)mc.screen.onClose();return true;}
        return false;
    }
    private static void appendAmount(StringBuilder wallet,int value){
        int start=wallet.length();
        wallet.append(Math.max(0,value));
        for(int i=wallet.length()-3;i>start;i-=3)wallet.insert(i, ',');
    }
    private final class Tab extends Button {
        private final InspectTheme theme;private final float logicalX,logicalWidth;
        private final NativeCharacterOptions.Navigation motion;private final int index;
        Tab(InspectTheme t,float x,Component title,NativeCharacterOptions.Navigation motion,int index,OnPress action){
            super(t.x(Math.round(x)),t.y(12),Math.round(motion.width(title)*t.scale),Math.round(motion.height()*t.scale),title,action,DEFAULT_NARRATION);
            this.theme=t;this.logicalX=x;this.logicalWidth=motion.width(title);this.motion=motion;this.index=index;
        }
        @Override public void onPress(){if(index!=selected)super.onPress();}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
            theme.push(g);
            motion.draw(g,getMessage(),logicalX,12,logicalWidth,isHoveredOrFocused(),index==selected,(System.nanoTime()-navigationStarted)*1e-6);
            theme.pop(g);
        }
    }
}
