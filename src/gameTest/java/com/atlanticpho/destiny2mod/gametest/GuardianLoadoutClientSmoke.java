package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.ArmorEquipment;
import com.atlanticpho.destiny2mod.armor.ArmorItems;
import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.armor.GuardianMovementEvents;
import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.client.gui.GuardianSkillCatalogScreen;
import com.atlanticpho.destiny2mod.client.gui.GuardianSkillScreen;
import com.atlanticpho.destiny2mod.client.gui.ArmorOverviewScreen;
import com.atlanticpho.destiny2mod.client.gui.InspectTheme;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.light.LightLevelCalculator;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Real integrated-server C2S/S2C GUI transactions and same-save rejoin, only in an isolated copy. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianLoadoutClientSmoke {
    private record Snapshot(GuardianLoadout loadout,int classCooldown,int grenadeCooldown,int meleeCooldown,int superCharge,long serverTime,int movementChoice){}
    private record CaptureRequest(String label,int phase,Screen screen,long frame){}
    private record CaptureEvidence(String file,String label,int phase,String screen,String category,String previewElement,GuardianLoadout configuration,List<String> visibleOptions){}
    private static final ArrayList<String> checks=new ArrayList<>(),actions=new ArrayList<>(),captures=new ArrayList<>();
    private static final ArrayList<Snapshot> snapshots=new ArrayList<>();
    private static final ArrayList<CaptureEvidence> captureMetadata=new ArrayList<>();
    private static final boolean visualOnly=Boolean.parseBoolean(System.getenv("DESTINY2MOD_GUARDIAN_VISUAL"));
    private static final String runId=(visualOnly?"character-visual-":"loadout-")+System.currentTimeMillis();
    private record VisualGear(List<String> weapons,List<String> armor,int light){}
    private static volatile VisualGear equippedGear;
    private static volatile VisualGear emptyGear;
    private static final LinkedHashMap<String,VisualGear> capturedGear=new LinkedHashMap<>();
    private static volatile Snapshot serverState;
    private static volatile boolean ready;
    private static volatile String serverFailure;
    private static boolean prepared,finished,submitted,rejoined;
    private static int phase,age,startup,fragmentTarget;
    private static long firstAspect,secondAspect;
    private static long previousNotice;
    private static List<Long> fragmentHashes;
    private static GuardianLoadout persisted;
    private static Snapshot beforeSwitch;
    private static Object firstServer,firstLevel;
    private static String worldId,capturedKey;
    private static CaptureRequest captureRequest;
    private static long renderFrames;
    private static int previousJump,chosenJump;
    private static java.util.Map<String,Object> movementResult;
    private static Screen pointerScreen;
    private static double pointerX,pointerY;
    private static java.lang.reflect.Method mouseMove;
    private static Path output;
    private static boolean active(){return Boolean.getBoolean("destiny2mod.guardianLoadoutClientSmoke");}
    private static void check(boolean value,String why){if(!value)throw new IllegalStateException(why);checks.add(why);}
    private static void next(int value){phase=value;age=0;submitted=false;}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> action){
        var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
        server.execute(()->{try{action.accept(java.util.Objects.requireNonNull(server.getPlayerList().getPlayer(uuid)));}
            catch(Throwable error){serverFailure=error.toString();Destiny2Mod.LOGGER.error("[GuardianLoadoutClientSmoke] SERVER_FAIL",error);}});
    }
    private static Snapshot snapshot(ServerPlayer p){return new Snapshot(GuardianLoadouts.current(p),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),
        p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),p.level().getGameTime(),GuardianMobility.choice(p));}
    private static String itemId(ItemStack stack){return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();}
    private static VisualGear visualGear(Player player){
        var weapons=new ArrayList<String>();var armor=new ArrayList<String>();
        for(int slot=0;slot<3;slot++)weapons.add(itemId(player.getInventory().getItem(slot)));
        for(var slot:ArmorSlot.values())armor.add(itemId(ArmorEquipment.get(player,slot)));
        return new VisualGear(List.copyOf(weapons),List.copyOf(armor),LightLevelCalculator.computeLightLevel(player));
    }
    private static void equipVisualInventory(ServerPlayer p){
        var random=new java.util.Random(231);
        for(var slot:ArmorSlot.values()){
            var item=ArmorItems.create("brave_titan",slot,1,10,random);
            ArmorEquipment.set(p,slot,item);
        }
        p.getInventory().setItem(0,new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get()));
        p.getInventory().setItem(1,new ItemStack(ModRegistry.MINDBENDERS_GUN.get()));
        p.getInventory().setItem(2,new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_2399110176").value()));
        p.getInventory().selected=0;p.inventoryMenu.broadcastChanges();
        equippedGear=visualGear(p);
        if(equippedGear.armor().contains("minecraft:air")||equippedGear.light()<=0)throw new IllegalStateException("Visual loadout did not equip: "+equippedGear);
    }
    private static void visualTick(Minecraft mc){
        switch(phase){
            case 0->{if(!ready||age<25||!agrees(v->v.element()==GuardianElement.ARC)||!emptyGear.equals(visualGear(mc.player)))return;
                mc.setScreen(null);KeyMapping.click(GuardianSkillClient.KEY.getKey());actions.add("production_K_binding_empty");next(6);}
            case 6->{if(!(mc.screen instanceof ArmorOverviewScreen)||age<5)return;movePointer(mc,15,310);next(7);}
            case 7->{if(age<5||!capture("k-arc-empty"))return;mc.screen.onClose();server(mc,GuardianLoadoutClientSmoke::equipVisualInventory);next(8);}
            case 8->{if(equippedGear==null||!equippedGear.equals(visualGear(mc.player)))return;
                KeyMapping.click(GuardianSkillClient.KEY.getKey());actions.add("production_K_binding_equipped");next(1);}
            case 1->{if(!(mc.screen instanceof ArmorOverviewScreen)||age<5)return;movePointer(mc,15,310);next(2);}
            case 2->{if(age<5||!capture("k-arc"))return;hoverTraditionalSelector(mc);next(3);}
            case 3->{if(age<5||!capture("k-element-options"))return;movePointer(mc,15,310);next(4);}
            case 4->{if(age<5)return;prismatic(mc,0);next(5);}
            case 5->{if(age<10||!agrees(v->v.element()==GuardianElement.PRISMATIC)||!capture("prismatic-equipped"))return;finish(mc,null);}
            default->throw new IllegalStateException("Visual phase "+phase);
        }
    }
    private static GuardianLoadout client(){return GuardianSkillClient.elementalLoadout;}
    private static long noticeTime()throws Exception{var field=GuardianSkillClient.class.getDeclaredField("noticeAt");field.setAccessible(true);return field.getLong(null);}
    private static boolean agrees(java.util.function.Predicate<GuardianLoadout> condition){
        var state=serverState;return state!=null&&client()!=null&&state.loadout().equals(client())&&condition.test(client());
    }
    private static void record(String why){check(serverState.loadout().equals(client()),why+" client/server agree");snapshots.add(serverState);Destiny2Mod.LOGGER.info("[GuardianLoadoutClientSmoke] {} {}",why,client());}
    private static void button(Minecraft mc,String label){
        var screen=java.util.Objects.requireNonNull(mc.screen);
        var button=screen.children().stream().filter(child->child instanceof Button b&&b.getMessage().getString().equals(label)).map(child->(Button)child).findFirst().orElseThrow(()->new IllegalStateException("Button missing: "+label));
        if(!button.active||!button.visible)throw new IllegalStateException("Button inactive: "+label);
        check(screen.mouseClicked(button.getX()+button.getWidth()/2.0,button.getY()+button.getHeight()/2.0,0),"production screen click "+label);
        actions.add("button:"+label);
    }
    private static void characterBranch(Minecraft mc,GuardianElement branch,int mouseButton){
        check(mc.screen instanceof ArmorOverviewScreen,"branch interaction stays on character");
        var control=traditionalSelector(mc);
        double x=control.getX()+control.getWidth()/2d,y=control.getY()+control.getHeight()/2d;
        mc.screen.mouseMoved(x,y);
        if(client().element()==branch){
            check(mc.screen.mouseClicked(x,y,mouseButton),"equipped branch control "+mouseButton);
        }else{
            var mark=mc.screen.children().stream().filter(child->child instanceof Button b&&b.visible&&b.getMessage().getString().equals(branch.label()))
                    .map(child->(Button)child).findFirst().orElseThrow();
            check(mc.screen.mouseClicked(mark.getX()+mark.getWidth()/2d,mark.getY()+mark.getHeight()/2d,mouseButton),"branch hover and select "+branch+"/"+mouseButton);
        }
    }
    private static Button traditionalSelector(Minecraft mc){
        var label=Component.translatable("gui.destiny2mod.configure_abilities");
        return mc.screen.children().stream().filter(child->child instanceof Button b&&b.visible&&b.getMessage().equals(label))
                .map(child->(Button)child).findFirst().orElseThrow(()->new IllegalStateException("Traditional subclass selector missing"));
    }
    private static void hoverTraditionalSelector(Minecraft mc){
        var button=traditionalSelector(mc);
        moveGuiPointer(mc,button.getX()+button.getWidth()/2d,button.getY()+button.getHeight()/2d);
    }
    private static void openCatalogue(Minecraft mc){
        characterBranch(mc,client().element(),1);
        check(mc.screen instanceof GuardianSkillScreen,"right mouse opens details");
        button(mc,"技能目录");
    }
    private static void movePointer(Minecraft mc,int x,int y){
        var screen=java.util.Objects.requireNonNull(mc.screen);
        var theme=new InspectTheme(screen.width,screen.height);
        double gx=theme.ox+x*theme.scale,gy=theme.oy+y*theme.scale;
        moveGuiPointer(mc,gx,gy);
    }
    private static void moveGuiPointer(Minecraft mc,double gx,double gy){
        var screen=java.util.Objects.requireNonNull(mc.screen);
        var window=mc.getWindow();
        pointerScreen=screen;pointerX=gx*window.getScreenWidth()/screen.width;pointerY=gy*window.getScreenHeight()/screen.height;
        applyPointer(mc);
        screen.mouseMoved(gx,gy);
    }
    private static void applyPointer(Minecraft mc){
        try{
            if(mouseMove==null){mouseMove=net.minecraft.client.MouseHandler.class.getDeclaredMethod("onMove",long.class,double.class,double.class);mouseMove.setAccessible(true);}
            mouseMove.invoke(mc.mouseHandler,mc.getWindow().getWindow(),pointerX,pointerY);
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Delivering test window cursor callback",error);}
    }
    @SubscribeEvent public static void beforeFrame(RenderFrameEvent.Pre event){
        if(!active()||finished||pointerScreen==null)return;
        var mc=Minecraft.getInstance();
        if(mc.screen==pointerScreen)applyPointer(mc);else pointerScreen=null;
    }
    private static Object tileField(Object tile,String name)throws Exception{
        var member=tile.getClass().getDeclaredMethod(name);member.setAccessible(true);return member.invoke(tile);
    }
    private static List<?> movementTiles(Screen screen)throws Exception{
        var field=GuardianSkillScreen.class.getDeclaredField("tiles");field.setAccessible(true);
        var result=new ArrayList<Object>();
        for(Object tile:(List<?>)field.get(screen))if((int)tileField(tile,"slot")==2&&(int)tileField(tile,"choice")>=0)result.add(tile);
        return result;
    }
    private static List<String> visibleOptions(Screen screen)throws Exception{
        var labels=new ArrayList<String>();
        if(screen instanceof ArmorOverviewScreen)for(var child:screen.children()){
            if(child instanceof Button mark&&mark.visible)labels.add(mark.getMessage().getString());
        }
        if(screen instanceof GuardianSkillScreen)for(var tile:movementTiles(screen))
            labels.add(((GuardianSkillScreen.Choice)tileField(tile,"data")).title());
        return labels;
    }
    private static void prismatic(Minecraft mc,int mouseButton){
        check(mc.screen instanceof ArmorOverviewScreen,"separate Prismatic control belongs to character screen");
        var button=mc.screen.children().stream().filter(child->child instanceof Button b&&b.visible&&b.getMessage().getString().equals(GuardianElement.PRISMATIC.label()))
                .map(child->(Button)child).findFirst().orElseThrow(()->new IllegalStateException("Separate Prismatic control missing"));
        check(mc.screen.mouseClicked(button.getX()+button.getWidth()/2d,button.getY()+button.getHeight()/2d,mouseButton),"independent Prismatic control mouse "+mouseButton);
    }
    private static void backToCharacter(Minecraft mc){
        mc.screen.onClose();mc.screen.onClose();
        check(mc.screen instanceof ArmorOverviewScreen,"return from detail keeps the character session");
    }
    private static void category(Minecraft mc,String label){button(mc,label);}
    private static void row(Minecraft mc,long hash)throws Exception{
        var screen=(GuardianSkillCatalogScreen)mc.screen;
        var visible=GuardianSkillCatalogScreen.class.getDeclaredField("entries");visible.setAccessible(true);
        var rows=(List<?>)visible.get(screen);int index=-1;
        for(int i=0;i<rows.size();i++){var field=rows.get(i).getClass().getDeclaredField("hash");field.setAccessible(true);if(field.getLong(rows.get(i))==hash){index=i;break;}}
        if(index<0)throw new IllegalStateException("Catalogue row missing "+hash);
        screen.mouseScrolled(25,140,0,1000);if(index>0)screen.mouseScrolled(25,140,0,-index);
        var scroll=GuardianSkillCatalogScreen.class.getDeclaredField("scroll");scroll.setAccessible(true);int first=scroll.getInt(screen);
        check(screen.mouseClicked(25,126+(index-first)*22+10,0),"production catalogue row click "+hash);actions.add("row:"+hash);
    }
    private static boolean capture(String label){
        var key=phase+":"+label;if(key.equals(capturedKey))return true;
        if(captureRequest==null)captureRequest=new CaptureRequest(label,phase,Minecraft.getInstance().screen,renderFrames);
        return false;
    }
    private static String screenField(Screen screen,String name)throws Exception{
        if(screen instanceof GuardianSkillScreen&&name.equals("element")){
            var field=GuardianSkillScreen.class.getDeclaredField("inspected");field.setAccessible(true);return String.valueOf(field.get(screen));
        }
        if(!(screen instanceof GuardianSkillCatalogScreen))return "";
        var field=GuardianSkillCatalogScreen.class.getDeclaredField(name);field.setAccessible(true);return String.valueOf(field.get(screen));
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!active()||finished)return;renderFrames++;
        var request=captureRequest;if(request==null||renderFrames<request.frame()+2)return;
        var mc=Minecraft.getInstance();
        try{
            if(mc.screen!=request.screen()||phase!=request.phase())throw new IllegalStateException("Capture screen or phase changed before render completed");
            var path=output.resolve(runId+"-"+request.label()+".png");try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(path);}
            var visible=visibleOptions(mc.screen);
            if(visualOnly){
                var shown=visualGear(mc.player);
                check(shown.equals(request.label().equals("k-arc-empty")?emptyGear:equippedGear),"synced production equipment for "+request.label());capturedGear.put(request.label(),shown);
                check(serverState.loadout().equals(client()),"server and character agree for "+request.label());
                if(!request.label().equals("k-element-options"))for(var element:GuardianElement.values()){
                    if(element!=GuardianElement.PRISMATIC&&visible.contains(element.label()))throw new IllegalStateException("Unrequested open subclass palette: "+visible);
                }
            }
            if(request.label().equals("k-element-options"))for(var element:GuardianElement.values())
                if(element!=GuardianElement.ARC&&!visible.contains(element.label()))throw new IllegalStateException("Element palette was not rendered: "+visible);
            if(request.label().equals("arc-movement-options")&&visible.size()!=GuardianMobility.options(GuardianClass.TITAN,GuardianElement.ARC).size())
                throw new IllegalStateException("Expanded mobility tiles were not rendered: "+visible+" pointer "+mc.mouseHandler.xpos()+","+mc.mouseHandler.ypos());
            captures.add(path.toString());captureMetadata.add(new CaptureEvidence(path.toString(),request.label(),phase,mc.screen.getClass().getSimpleName(),screenField(mc.screen,"category"),screenField(mc.screen,"element"),client(),visible));
            capturedKey=phase+":"+request.label();captureRequest=null;
        }
        catch(Throwable error){finish(mc,error);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!active()||finished)return;
        var mc=Minecraft.getInstance();mc.options.pauseOnLostFocus=false;mc.noRender=false;
        try{
            if(serverFailure!=null)throw new IllegalStateException(serverFailure);
            if(++startup>5400)throw new IllegalStateException("Smoke total timeout phase="+phase);
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(!prepared){
                if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;
                prepared=true;output=mc.gameDirectory.toPath().resolve("loadout-evidence");Files.createDirectories(output);
                var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();
                check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-loadout-client-smoke").toAbsolutePath().normalize()),"only isolated test game directory is used");
                var save=mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
                check(save.startsWith(game.resolve("saves")),"test world is inside isolated game directory");worldId=save.getFileName().toString();
                firstServer=mc.getSingleplayerServer();firstLevel=mc.level;mc.setScreen(null);
                mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.guiScale().set(2);mc.resizeDisplay();
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                server(mc,p->{
                    p.setGameMode(GameType.CREATIVE);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();p.getInventory().clearContent();
                    p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);GuardianAbilities.cancel(p);
                    p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.ARC));
                    if(visualOnly){
                        for(var slot:ArmorSlot.values())ArmorEquipment.set(p,slot,ItemStack.EMPTY);
                        p.inventoryMenu.broadcastChanges();emptyGear=visualGear(p);
                        if(emptyGear.light()!=0||emptyGear.armor().stream().anyMatch(item->!item.equals("minecraft:air"))
                               ||emptyGear.weapons().stream().anyMatch(item->!item.equals("minecraft:air")))throw new IllegalStateException("Empty comparison retains equipment: "+emptyGear);
                    }
                    p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),60000);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),60000);
                    p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),60000);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),1250);
                    var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
                    for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                    p.teleportTo(level,.5,80,3.5,180,0);GuardianMovementEvents.sync(p,"");GuardianAbilities.sync(p);serverState=snapshot(p);ready=true;
                });next(0);return;
            }
            age++;if(age>600)throw new IllegalStateException("Phase timeout "+phase+" client="+client()+" server="+serverState);
            if(phase!=17&&phase!=18&&(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null))return;
            if(mc.player!=null&&mc.getSingleplayerServer()!=null&&age%5==0)server(mc,p->serverState=snapshot(p));
            if(captureRequest!=null)return; // A test action cannot advance the UI before its requested frame is captured.
            if(visualOnly){visualTick(mc);return;}
            switch(phase){
                case 0->{if(!ready||age<25||!agrees(v->v.element()==GuardianElement.ARC))return;mc.setScreen(null);KeyMapping.click(GuardianSkillClient.KEY.getKey());actions.add("production_K_binding");next(1);}
                case 1->{if(!(mc.screen instanceof ArmorOverviewScreen)||age<5||!capture("k-arc"))return;
                    hoverTraditionalSelector(mc);next(28);}
                case 28->{if(age<6||!capture("k-element-options"))return;
                    characterBranch(mc,GuardianElement.ARC,1);next(29);}
                case 29->{if(!(mc.screen instanceof GuardianSkillScreen)||age<6||GuardianSkillClient.loadout==null)return;
                    previousJump=GuardianSkillClient.loadout.jump();
                    check(serverState.movementChoice()==previousJump,"equipped mobility agrees before selecting");
                    int count=GuardianMobility.options(GuardianClass.TITAN,GuardianElement.ARC).size();
                    check(count>=2,"Arc Titan mobility offers multiple choices");
                    chosenJump=(previousJump+1)%count;movePointer(mc,241,127);next(30);}
                case 30->{if(age<6||!capture("arc-movement-options"))return;
                    var tile=movementTiles(mc.screen).get(chosenJump);
                    check((int)tileField(tile,"choice")==chosenJump,"selected choice is present in rendered mobility tray");
                    int x=(int)tileField(tile,"x")+(int)tileField(tile,"size")/2,y=(int)tileField(tile,"y")+(int)tileField(tile,"size")/2;
                    movePointer(mc,x,y);
                    var theme=new InspectTheme(mc.screen.width,mc.screen.height);
                    check(mc.screen.mouseClicked(theme.ox+x*theme.scale,theme.oy+y*theme.scale,0),"left-click expanded mobility option");
                    next(31);}
                case 31->{if(age<8||serverState.movementChoice()!=chosenJump||GuardianSkillClient.loadout.jump()!=chosenJump
                            ||!capture("arc-movement-selected"))return;
                    var option=GuardianMobility.options(GuardianClass.TITAN,GuardianElement.ARC).get(chosenJump);
                    movementResult=java.util.Map.of("previous",previousJump,"chosen",chosenJump,"server",serverState.movementChoice(),
                            "client",GuardianSkillClient.loadout.jump(),"inventory_hash",option.inventoryHash(),"name",option.title());
                    actions.add("mobility_option_accepted_by_server_and_echoed");mc.screen.onClose();
                    movePointer(mc,25,310);next(32);}
                case 32->{if(age<6)return;prismatic(mc,1);next(33);}
                case 33->{if(!(mc.screen instanceof GuardianSkillScreen)||age<6||!capture("prismatic-inspection"))return;
                    check(agrees(v->v.element()==GuardianElement.ARC),"right-click Prismatic inspects and preserves Arc");
                    mc.screen.onClose();movePointer(mc,25,310);next(34);}
                case 34->{if(age<6)return;prismatic(mc,0);next(35);}
                case 35->{if(age<8||!agrees(v->v.element()==GuardianElement.PRISMATIC)||!capture("prismatic-equipped"))return;
                    hoverTraditionalSelector(mc);next(36);}
                case 36->{if(age<6)return;
                    for(var element:GuardianElement.values())if(element!=GuardianElement.PRISMATIC)
                        check(mc.screen.children().stream().anyMatch(child->child instanceof Button b&&b.visible&&b.getMessage().getString().equals(element.label())),"single-element choice while Prismatic is equipped: "+element);
                    characterBranch(mc,GuardianElement.ARC,0);next(37);}
                case 37->{if(age<8||!agrees(v->v.element()==GuardianElement.ARC))return;
                    characterBranch(mc,GuardianElement.STASIS,1);next(2);}
                case 2->{if(!(mc.screen instanceof GuardianSkillScreen)||age<5)return;
                    check(agrees(v->v.element()==GuardianElement.ARC),"inspecting an unequipped subclass preserves equipped Arc");
                    mc.screen.onClose();characterBranch(mc,GuardianElement.STASIS,0);next(3);}
                case 3->{if(age<5||!agrees(v->v.element()==GuardianElement.STASIS))return;openCatalogue(mc);next(4);}
                case 4->{if(age<8||!agrees(v->v.element()==GuardianElement.STASIS)||!capture("stasis-selected"))return;record("real C2S/S2C Stasis selection");
                    var aspects=GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==GuardianClass.TITAN&&e.element()==GuardianElement.STASIS&&e.category().equals("aspect")).sorted(java.util.Comparator.comparingLong(GuardianSkillDefinitions.Entry::inventoryHash)).toList();
                    firstAspect=aspects.get(0).inventoryHash();secondAspect=aspects.get(1).inventoryHash();
                    fragmentHashes=GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==GuardianClass.TITAN&&e.element()==GuardianElement.STASIS&&e.category().equals("fragment")).map(GuardianSkillDefinitions.Entry::inventoryHash).sorted().toList();
                    category(mc,"星相");row(mc,firstAspect);next(5);}
                case 5->{if(age<5)return;button(mc,"配置至星相1");next(6);}
                case 6->{if(age<8||!agrees(v->v.aspects().get(0)==firstAspect))return;record("first aspect transaction");row(mc,secondAspect);next(7);}
                case 7->{if(age<5)return;button(mc,"配置至星相2");next(8);}
                case 8->{if(age<8||!agrees(v->v.aspects().equals(List.of(firstAspect,secondAspect)))||!capture("stasis-two-aspects"))return;record("second distinct aspect transaction");category(mc,"碎片");fragmentTarget=1;row(mc,fragmentHashes.get(0));next(9);}
                case 9->{if(age<5)return;button(mc,"配置碎片");next(10);}
                case 10->{if(age<8||!agrees(v->v.fragments().size()==fragmentTarget))return;record("fragment transaction "+fragmentTarget);
                    if(fragmentTarget<GuardianSkillDefinitions.capacity(client())){row(mc,fragmentHashes.get(fragmentTarget));fragmentTarget++;next(9);}
                    else{if(!capture("stasis-fragments-full"))return;row(mc,fragmentHashes.get(fragmentTarget));next(11);}}
                case 11->{if(age<5)return;previousNotice=noticeTime();button(mc,"配置碎片");next(12);}
                case 12->{if(age<10||noticeTime()<=previousNotice||!GuardianSkillClient.notice().contains("容量不足")||!agrees(v->v.fragments().size()==fragmentTarget)||!capture("fragment-capacity-rejected"))return;record("over-capacity fragment rejected through real request");category(mc,"星相");row(mc,firstAspect);next(13);}
                case 13->{if(age<5)return;previousNotice=noticeTime();button(mc,"卸下星相1");next(14);}
                case 14->{if(age<10||noticeTime()<=previousNotice||!GuardianSkillClient.notice().contains("容量不足")||!agrees(v->v.aspects().equals(List.of(firstAspect,secondAspect))&&v.fragments().size()==fragmentTarget)||!capture("aspect-capacity-rejected"))return;record("aspect capacity shrink rejected through real request");beforeSwitch=serverState;backToCharacter(mc);next(15);}
                case 15->{if(age<5)return;characterBranch(mc,GuardianElement.SOLAR,0);next(16);}
                case 16->{if(age<10||!agrees(v->v.element()==GuardianElement.SOLAR&&v.aspects().equals(List.of(0L,0L))&&v.fragments().isEmpty())||!capture("solar-unloaded"))return;record("branch switch unloads both aspect slots and fragments");
                    long elapsed=serverState.serverTime()-beforeSwitch.serverTime();
                    check(elapsed>0&&serverState.classCooldown()==Math.max(0,beforeSwitch.classCooldown()-elapsed)
                        &&serverState.grenadeCooldown()==Math.max(0,beforeSwitch.grenadeCooldown()-elapsed)
                        &&serverState.meleeCooldown()==Math.max(0,beforeSwitch.meleeCooldown()-elapsed)
                        &&serverState.superCharge()==Math.min(FistsRules.CHARGE,beforeSwitch.superCharge()+elapsed),"actual switch preserves cooldown and charge accounting across elapsed server ticks");
                    characterBranch(mc,GuardianElement.STASIS,0);next(20);}
                case 20->{if(age<5||!agrees(v->v.element()==GuardianElement.STASIS))return;openCatalogue(mc);next(21);}
                case 21->{if(age<10||!agrees(v->v.element()==GuardianElement.STASIS))return;category(mc,"星相");row(mc,firstAspect);next(22);}
                case 22->{if(age<5)return;button(mc,"配置至星相1");next(23);}
                case 23->{if(age<10||!agrees(v->v.aspects().get(0)==firstAspect))return;category(mc,"碎片");row(mc,fragmentHashes.get(0));next(24);}
                case 24->{if(age<5)return;button(mc,"配置碎片");next(25);}
                case 25->{if(age<10||!agrees(v->v.fragments().equals(List.of(fragmentHashes.get(0))))||!capture("before-real-save-rejoin"))return;record("persisted configuration accepted by real server");persisted=serverState.loadout();next(26);}
                case 26->{if(age<10)return;
                    mc.level.disconnect();mc.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));mc.setScreen(new TitleScreen());
                    check(mc.player==null&&mc.level==null&&mc.getSingleplayerServer()==null,"actual disconnect fully stops the integrated server");
                    check(GuardianSkillClient.elementalLoadout==null&&GuardianSkillClient.loadout==null,"actual logout clears old client configuration");serverState=null;next(17);}
                case 17->{if(age<25)return;mc.createWorldOpenFlows().openWorld(worldId,()->serverFailure="same-save openWorld failed");next(18);}
                case 18->{if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null||age<40||!agrees(v->v.equals(persisted)))return;
                    check(mc.getSingleplayerServer()!=firstServer&&mc.level!=firstLevel,"rejoin created a new real server and client level");
                    check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals(worldId),"the same saved world was reopened");
                    record("real reloaded player save retains element/aspect/fragment");rejoined=true;mc.setScreen(null);KeyMapping.click(GuardianSkillClient.KEY.getKey());actions.add("production_K_binding_after_rejoin");next(19);}
                case 19->{if(!(mc.screen instanceof ArmorOverviewScreen)||age<10||!capture("k-after-real-rejoin"))return;check(client().equals(persisted),"reopened K page uses the server-restored configuration");next(27);}
                case 27->{if(age>10)finish(mc,null);}
                default->throw new IllegalStateException("Unexpected smoke phase "+phase);
            }
        }catch(Throwable error){finish(mc,error);}
    }
    private static void finish(Minecraft mc,Throwable error){
        if(finished)return;finished=true;
        try{
            if(output==null){output=mc.gameDirectory.toPath().resolve("loadout-evidence");Files.createDirectories(output);}
            var receipt=new LinkedHashMap<String,Object>();receipt.put("run_id",runId);receipt.put("time_utc",Instant.now().toString());receipt.put("passed",error==null);
            receipt.put("phase",phase);receipt.put("error",error==null?null:error.toString());receipt.put("checks",checks);receipt.put("actions",actions);receipt.put("server_snapshots",snapshots);receipt.put("captures",captures);
            receipt.put("capture_metadata",captureMetadata);receipt.put("capture_requires_two_completed_frames",true);receipt.put("skill_slot_transaction",movementResult);
            if(visualOnly){receipt.put("mode","character_visual");receipt.put("server_equipment",equippedGear);receipt.put("server_empty_equipment",emptyGear);receipt.put("captured_equipment",capturedGear);}
            receipt.put("actual_c2s_s2c_gui_transactions",error==null);receipt.put("actual_same_save_rejoin",rejoined);receipt.put("native_skill_animation_verified",false);receipt.put("multiplayer_verified",false);receipt.put("passive_effects_implemented",false);
            Files.writeString(output.resolve(runId+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt));
        }catch(Exception write){Destiny2Mod.LOGGER.error("[GuardianLoadoutClientSmoke] receipt write failed",write);}
        if(error==null&&visualOnly)Destiny2Mod.LOGGER.info("[GuardianLoadoutClientSmoke] PASS equipped character visuals captures={}",captures.size());
        else if(error==null)Destiny2Mod.LOGGER.info("[GuardianLoadoutClientSmoke] PASS real GUI/C2S/S2C/capacity/branch cleanup/save rejoin checks={} captures={}",checks.size(),captures.size());
        else Destiny2Mod.LOGGER.error("[GuardianLoadoutClientSmoke] FAIL phase="+phase,error);
        mc.stop();
    }
    private GuardianLoadoutClientSmoke(){}
}
