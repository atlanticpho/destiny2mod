package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.client.skin.GunSkins;
import com.atlanticpho.destiny2mod.client.gui.ArmoryClient;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.GuardianMenuPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.systems.TimerQuery;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

/** Opt-in first-use observation, independent of the source-weapon case switch.
 * Required: weaponFirstUse=true, weaponFirstUse.world=<existing save directory>,
 * weaponFirstUse.weapons=<registered item IDs>, weaponFirstUse.output=<directory>.
 * The launcher opens that existing world. This fixture never opens/reloads one.
 */
@EventBusSubscriber(modid="feedback_validation",value=Dist.CLIENT)
public final class WeaponFirstUseClientSmoke {
    private static final String PROPERTY="destiny2mod.weaponFirstUse";
    private static final int FRAMES=120,STAGE_TICKS=400,MATERIAL_FRAMES=1200,DRAIN_FRAMES=300;
    private static final int INVENTORY_DELAY_FRAMES=Integer.getInteger(PROPERTY+".inventoryDelayFrames",0);
    private static final int FIRST_INVENTORY_TICKS=Integer.getInteger(PROPERTY+".firstInventoryTicks",0);
    private static int firstInventoryTicks;
    private static final List<Map<String,Object>> FIRST_OWNERSHIP=new ArrayList<>();
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private enum Phase { WAIT_WORLD,WAIT_EXISTING,PREPARING,COLD,WAIT_WARM,WARM,DRAIN,NEXT,OUT_WAIT,RESTORING,DONE }
    private static Phase phase=Phase.WAIT_WORLD;
    private static final List<Window> WINDOWS=new ArrayList<>();
    private static final List<Map<String,Object>> ACTIONS=new ArrayList<>();
    private static final LinkedHashMap<String,Object> ENVIRONMENT=new LinkedHashMap<>();
    private static final CounterReader COUNTERS=new CounterReader();
    private static final GpuClock GPU=new GpuClock();
    private static final NativeDebugGpu NATIVE_GPU=new NativeDebugGpu();
    private static volatile MinecraftServer server;
    private static UUID playerId;
    private static Path output,world;
    private static List<ResourceLocation> weapons;
    private static CameraType cameraBefore;
    private static boolean pauseBefore,settingsSaved;
    private static volatile boolean finished;
    private static int weaponIndex,cycle,stageTicks,waitFrames,drainFrames;
    private static long globalFrame,lastPost,outAtFrame;
    private static Window window;
    private static Frame openFrame;
    private static long handDrawsBefore,handUploadsBefore,handRestBefore,handStart;
    private static int screenshots;
    private static volatile String weaponId="",failure;
    private static volatile Backup backup;
    private static volatile ServerView serverView;
    private static volatile Drop drop;
    private static volatile Pickup pickup;
    private static volatile boolean restoreRequested,serverRestored,pickupMove;
    private static boolean clientRestored,pickupQuerySent,pickupRetrieveSent,queryOpened;
    private static String queryTokenBefore="";

    private WeaponFirstUseClientSmoke(){}
    private static final boolean SWITCHES=Boolean.getBoolean(PROPERTY+".switches");
    private static final boolean EXIT_FIRST=Boolean.getBoolean(PROPERTY+".exitFirst");
    private static volatile List<String> switchIds=List.of();
    private static final List<Frame> switchFrames=new ArrayList<>();
    private static int switchStep=-1, switchTicks;
    private static boolean tracing, drainSwitch;

    private static void stageSwitches(Minecraft mc){
        require(weapons.size()>=2&&weapons.size()<=8,"need two to eight distinct hotbar weapons");
        require(weapons.stream().distinct().count()==weapons.size(),"switch weapons must be distinct");
        phase=Phase.PREPARING;
        server.execute(()->{
            try{
                var p=server.getPlayerList().getPlayer(playerId);
                backup=new Backup(p);
                p.getInventory().clearContent();
                p.getInventory().selected=0;
                var ids=new ArrayList<String>();
                for(var item:weapons){
                    var stack=new ItemStack(BuiltInRegistries.ITEM.get(item));
                    ((GunItem)stack.getItem()).initializeStoredComponents(stack);
                    ShotContext.ensureWeaponId(stack);
                    ids.add(id(stack));
                    p.getInventory().setItem(ids.size(),stack);
                }
                p.inventoryMenu.broadcastFullState();
                switchIds=List.copyOf(ids);
            }catch(Throwable error){failure=error.toString();}
        });
        mc.player.getInventory().selected=0;
        mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
        tracing=true;
    }
    private static final boolean EXIT_TO_EMPTY=Boolean.getBoolean(PROPERTY+".exitToEmpty");
    private static int lapSteps(){return EXIT_TO_EMPTY?2*weapons.size():weapons.size()+1;}
    private static int slotFor(int step){
        if(EXIT_TO_EMPTY)return step%2==0?(step/2)%weapons.size()+1:0;
        int index=step%(weapons.size()+1);
        return index==weapons.size()?0:index+1;
    }
    /** Read back only after the last measured frame and all timestamp queries have drained. */
    private static void verifyFullBodyTextures(Minecraft mc) throws Exception {
        if(!Boolean.getBoolean(PROPERTY+".verifyFullBody"))return;
        var results=new ArrayList<Map<String,Object>>();
        ENVIRONMENT.put("full_body_texels",results);
        for(int slot=1;slot<=switchIds.size();slot++){
            var stack=mc.player.getInventory().getItem(slot);
            var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
            if(Boolean.getBoolean(PROPERTY+".verifyHudAtlas"))verifyHudSprites(mc,stack);
            var id=com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback.identity(stack,display.getBaseModelTexture(),
                display.getGeoLocation(),net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,false).source();
            var texture=mc.getTextureManager().getTexture(id,null);
            require(texture!=null,"body texture missing after warm lap: "+id);
            int handle=texture.getId();
            int level=org.lwjgl.opengl.GL45.glGetTextureParameteri(handle,org.lwjgl.opengl.GL12.GL_TEXTURE_BASE_LEVEL);
            int width=org.lwjgl.opengl.GL45.glGetTextureLevelParameteri(handle,0,GL11.GL_TEXTURE_WIDTH);
            int height=org.lwjgl.opengl.GL45.glGetTextureLevelParameteri(handle,0,GL11.GL_TEXTURE_HEIGHT);
            try(var input=mc.getResourceManager().open(id);var pixels=com.mojang.blaze3d.platform.NativeImage.read(input)){
                require(level==0&&width==pixels.getWidth()&&height==pixels.getHeight(),"full-resolution body not published: "+id);
                var sample=org.lwjgl.BufferUtils.createByteBuffer(4);
                for(int i=1;i<=7;i++){
                    int x=width*i/8,y=height*((i*3)%8)/8;
                    org.lwjgl.opengl.GL45.glGetTextureSubImage(handle,0,x,y,0,1,1,1,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,sample);
                    require(sample.getInt(0)==pixels.getPixelRGBA(x,y),"body texel differs from source: "+id+" at "+x+","+y);
                }
            }
            results.add(Map.of("source",id.toString(),"texture",handle,"base_level",level,"width",width,"height",height,"checked_texels",7));
        }
    }
    private static void verifyHudSprites(Minecraft mc,ItemStack stack) throws Exception {
        var element=com.atlanticpho.destiny2mod.item.GunDataAccess.element(stack);
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","combat/"+element.id);
        require(mc.getGuiSprites().getSprite(id).contents().name().equals(id),"element sprite missing: "+id);
        var owner=Class.forName("com.atlanticpho.destiny2mod.client.gui.GunHud");
        var select=owner.getDeclaredMethod("sourceIcon",ItemStack.class,com.atlanticpho.destiny2mod.api.item.IGun.class);
        select.setAccessible(true);
        var icon=select.invoke(null,stack,stack.getItem());
        if(icon!=null){
            var sprite=icon.getClass().getDeclaredMethod("sprite");sprite.setAccessible(true);
            var glyph=(ResourceLocation)sprite.invoke(icon);
            require(mc.getGuiSprites().getSprite(glyph).contents().name().equals(glyph),"weapon sprite missing: "+glyph);
        }
    }
    private static void switchTick(Minecraft mc) throws Exception {
        if(drainSwitch){if(GPU.pending()==0){verifyFullBodyTextures(mc);requestFinish(mc,null);}return;}
        if(switchIds.isEmpty())return;
        for(int i=0;i<switchIds.size();i++){
            if(!switchIds.get(i).equals(id(mc.player.getInventory().getItem(i+1))))return;
        }
        int slot=switchStep<0?0:slotFor(switchStep);
        if(mc.player.getInventory().selected!=slot)return;
        if(++switchTicks<(slot==0?4:Integer.getInteger(PROPERTY+".holdTicks",4)))return;
        var residency=com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation.snapshotForTest();
        if(switchStep>=0&&slot==0&&!Boolean.getBoolean(PROPERTY+".immediateReturn")){
            if(switchTicks<24)return;
            if(switchStep==lapSteps()-1){
                var instances=(List<?>)residency.get("instances");
                if(!switchIds.stream().allMatch(uuid->instances.stream().map(o->(Map<?,?>)o).anyMatch(row->uuid.equals(row.get("weapon_uuid"))&&Boolean.TRUE.equals(row.get("ready")))))return;
            }
        }
        if(switchStep<0&&Boolean.getBoolean(PROPERTY+".preownedSwitch")){
            for(var row:(List<?>)residency.get("instances"))if(!Boolean.TRUE.equals(((Map<?,?>)row).get("ready")))return;
        }
        if(EXIT_FIRST&&switchStep>=0&&slot!=0&&switchFrames.stream().noneMatch(f->f.switchStep==switchStep&&f.actualWeaponDraws>0&&switchIds.get(slot-1).equals(f.drawnHand)))return;
        if(++switchStep==2*lapSteps()){tracing=false;drainSwitch=true;return;}
        int next=slotFor(switchStep);
        var row=new LinkedHashMap<String,Object>();
        row.put("step",switchStep);row.put("from",slot);row.put("to",next);row.put("last_post",globalFrame);
        row.put("target_uuid",next==0?"":switchIds.get(next-1));row.put("resources",residency);
        row.put("time_ns",System.nanoTime());ACTIONS.add(row);
        net.minecraft.client.KeyMapping.click(mc.options.keyHotbarSlots[next].getKey());
        switchTicks=0;stageTicks=0;
    }

    private static boolean enabled(){return Boolean.getBoolean(PROPERTY);}
    private static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    private static String id(ItemStack stack){return stack.isEmpty()?"":ShotContext.weaponId(stack);}
    private static boolean held(Minecraft mc){return mc.player!=null&&!weaponId.isEmpty()&&weaponId.equals(id(mc.player.getMainHandItem()));}
    private static String identity(Object value){return value==null?"null":value.getClass().getName()+"@"+Integer.toHexString(System.identityHashCode(value));}
    private static Map<String,Object> unavailable(String reason){return Map.of("status","unavailable","reason",reason);}
    private static Map<String,Object> clockAnchor(){
        long before=System.nanoTime();var utc=java.time.Instant.now();long after=System.nanoTime();
        return Map.of("before_ns",before,"after_ns",after,"utc_epoch_ns",utc.getEpochSecond()*1_000_000_000L+utc.getNano());
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!enabled()||finished)return;
        var mc=Minecraft.getInstance();
        try {
            if(phase==Phase.WAIT_WORLD){
                if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;
                initialize(mc);return;
            }
            if(failure!=null&&phase!=Phase.RESTORING){requestFinish(mc,failure);return;}
            if(phase==Phase.RESTORING){
                if(serverRestored&&mc.player!=null&&backup!=null){
                    if(mc.player.getInventory().selected!=backup.selected){
                        mc.player.getInventory().selected=backup.selected;
                        mc.getConnection().send(new ServerboundSetCarriedItemPacket(backup.selected));
                    }
                    clientRestored=backup.matches(mc.player.getInventory());
                    if(clientRestored){finish(mc);return;}
                }
                if(++stageTicks>STAGE_TICKS){failure=append(failure,"inventory restoration acknowledgement timed out");finish(mc);}
                return;
            }
            require(mc.player!=null&&mc.level!=null&&mc.getSingleplayerServer()==server,"test player/world disconnected");
            require(mc.player.getUUID().equals(playerId),"test player changed");
            require(mc.screen==null&&mc.player.containerMenu==mc.player.inventoryMenu,"fixture needs the normal player inventory, with no screen open");
            int stageLimit=STAGE_TICKS+(phase==Phase.OUT_WAIT?INVENTORY_DELAY_FRAMES:0);
            if(++stageTicks>stageLimit&&phase!=Phase.WAIT_WARM&&phase!=Phase.DRAIN)
                throw new IllegalStateException("stage timeout: "+phase+" cycle="+cycle+" server="+serverView
                    +" clientHeld="+id(mc.player.getMainHandItem())+" drop="+drop+" pickup="+pickup);
            if(phase==Phase.WAIT_EXISTING){
                if(stageTicks<100)return;
                var state=com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation.snapshotForTest();
                if(!state.get("submitted_materials").equals(state.get("completed_materials")))return;
                for(var name:List.of("instances","effects"))
                    for(var row:(List<?>)state.get(name))if(!Boolean.TRUE.equals(((Map<?,?>)row).get("ready")))return;
                ENVIRONMENT.put("original_inventory_settled",state);
                stageTicks=0;stageSwitches(mc);return;
            }
            if(SWITCHES){switchTick(mc);return;}
            switch(phase){
                case PREPARING -> {
                    if(weaponId.isEmpty()||serverView==null)return;
                    if(weaponId.equals(id(mc.player.getInventory().getItem(1)))&&weaponId.equals(serverView.staged)){
                        if(firstInventoryTicks++<FIRST_INVENTORY_TICKS)break;
                        FIRST_OWNERSHIP.add(Map.of("weapon",weapons.get(weaponIndex).toString(),"inventory_ticks_before_first_hold",firstInventoryTicks-1,
                            "resources_before_first_hold",com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation.snapshotForTest()));
                        arm("first",false);
                        action("first_hotbar_key_press",mc);
                        net.minecraft.client.KeyMapping.click(mc.options.keyHotbarSlots[1].getKey());
                        phase=Phase.COLD;stageTicks=0;
                    }
                }
                case OUT_WAIT -> {
                    if(globalFrame-outAtFrame<INVENTORY_DELAY_FRAMES)break;
                    if(mc.player.getMainHandItem().isEmpty()&&weaponId.equals(id(mc.player.getInventory().getItem(9)))
                        &&serverView!=null&&serverView.main.isEmpty()&&weaponId.equals(serverView.stored)){
                        cycle=1;arm("inventory_return",false);swap(mc,9);action("inventory_return_swap",mc);phase=Phase.COLD;stageTicks=0;
                    }
                }
                case COLD -> {if(cycle==2&&pickup!=null&&!acknowledged())retrievePickup(mc);}
                case NEXT -> next(mc);
                default -> { }
            }
        }catch(Throwable error){requestFinish(mc,error.toString());}
    }

    private static void initialize(Minecraft mc)throws Exception{
        String configuredWorld=System.getProperty(PROPERTY+".world","");
        String configuredWeapons=System.getProperty(PROPERTY+".weapons","");
        String configuredOutput=System.getProperty(PROPERTY+".output","");
        require(!configuredWorld.isBlank()&&!configuredWeapons.isBlank()&&!configuredOutput.isBlank(),"world, weapons and output properties are required");
        output=Path.of(configuredOutput).toAbsolutePath().normalize();Files.createDirectories(output);
        var requested=Path.of(configuredWorld);
        if(!requested.isAbsolute())requested=mc.gameDirectory.toPath().resolve("saves").resolve(requested);
        world=requested.toRealPath();server=mc.getSingleplayerServer();
        require(server.getWorldPath(LevelResource.ROOT).toRealPath().equals(world),"loaded save directory differs from requested world: "+world);
        require(mc.player.inventoryMenu.getCarried().isEmpty(),"original carried cursor stack must be empty");
        var ids=new ArrayList<ResourceLocation>();
        for(String text:configuredWeapons.split(",")){
            var key=ResourceLocation.parse(text.trim());
            require(BuiltInRegistries.ITEM.containsKey(key)&&BuiltInRegistries.ITEM.get(key) instanceof GunItem,"not a registered GunItem: "+key);
            ids.add(key);
        }
        require(!ids.isEmpty(),"empty weapon list");weapons=List.copyOf(ids);playerId=mc.player.getUUID();
        boolean iris=(boolean)Class.forName("net.irisshaders.iris.Iris").getMethod("isPackInUseQuick").invoke(null);
        require(iris,"this comparison fixture requires the already active Iris pack");
        ENVIRONMENT.put("world_directory",world.toString());ENVIRONMENT.put("player_uuid",playerId.toString());
        ENVIRONMENT.put("weapons",weapons.stream().map(Object::toString).toList());
        ENVIRONMENT.put("candidate",System.getProperty(PROPERTY+".candidate",System.getProperty("destiny2mod.guardianFeedbackCandidate","unbound")));
        ENVIRONMENT.put("label",System.getProperty(PROPERTY+".label","unlabelled"));
        ENVIRONMENT.put("iris_pack_active",iris);ENVIRONMENT.put("iris_pack_name",optionalStatic("net.irisshaders.iris.Iris","getCurrentPackName"));
        ENVIRONMENT.put("gpu",Map.of("vendor",String.valueOf(GL11.glGetString(GL11.GL_VENDOR)),"renderer",String.valueOf(GL11.glGetString(GL11.GL_RENDERER)),"version",String.valueOf(GL11.glGetString(GL11.GL_VERSION))));
        ENVIRONMENT.put("frames_per_window",FRAMES);ENVIRONMENT.put("inventory_delay_frames",INVENTORY_DELAY_FRAMES);ENVIRONMENT.put("gpu_scope","whole RenderFrame, not exclusive weapon GPU time");
        ENVIRONMENT.put("first_inventory_ticks",FIRST_INVENTORY_TICKS);ENVIRONMENT.put("actual_first_ownership",FIRST_OWNERSHIP);
        ENVIRONMENT.put("clock_anchor",clockAnchor());
        ENVIRONMENT.put("vsync",mc.options.enableVsync().get());ENVIRONMENT.put("framerate_limit",mc.options.framerateLimit().get());
        ENVIRONMENT.put("cold_definition","first actual fixture hold after each transition; no resource reload/cache reset and no claim that the weapon was never rendered before fixture startup");
        ENVIRONMENT.put("original_main_item",BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString());
        ENVIRONMENT.put("timestamps_nonblocking",true);ENVIRONMENT.put("resource_reload_performed",false);ENVIRONMENT.put("screenshots_created",0);
        cameraBefore=mc.options.getCameraType();pauseBefore=mc.options.pauseOnLostFocus;settingsSaved=true;
        mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.pauseOnLostFocus=false;
        COUNTERS.prepare();GPU.initialize();NATIVE_GPU.prepare(mc);if(SWITCHES&&Boolean.getBoolean(PROPERTY+".settledWorld"))phase=Phase.WAIT_EXISTING;
        else if(SWITCHES)stageSwitches(mc);
        else prepareWeapon(mc);
    }

    private static void prepareWeapon(Minecraft mc){
        phase=Phase.PREPARING;stageTicks=0;cycle=0;firstInventoryTicks=0;weaponId="";drop=null;pickup=null;pickupMove=false;serverView=null;pickupQuerySent=pickupRetrieveSent=false;
        var item=weapons.get(weaponIndex);
        server.execute(()->{
            try {
                var p=server.getPlayerList().getPlayer(playerId);require(p!=null,"server test player missing");
                if(backup==null)backup=new Backup(p);
                p.getInventory().clearContent();p.getInventory().selected=0;
                var stack=new ItemStack(BuiltInRegistries.ITEM.get(item));((GunItem)stack.getItem()).initializeStoredComponents(stack);
                ShotContext.ensureWeaponId(stack);
                String shader=System.getProperty(PROPERTY+".shader","");if(!shader.isBlank())stack.set(ModDataComponents.GUN_SKIN.get(),shader);
                weaponId=ShotContext.weaponId(stack);require(!weaponId.isEmpty(),"new test weapon has no persistent UUID");
                p.getInventory().setItem(1,stack);p.inventoryMenu.broadcastFullState();observe(p);
            }catch(Throwable error){failure=error.toString();}
        });
        mc.player.getInventory().selected=0;mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
    }

    /** Resolve the actual inventory slot rather than assuming a menu slot number. */
    private static void swap(Minecraft mc,int inventorySlot){
        var menu=mc.player.inventoryMenu;
        var target=menu.slots.stream().filter(s->s.container==mc.player.getInventory()&&s.getContainerSlot()==inventorySlot).findFirst().orElseThrow();
        mc.gameMode.handleInventoryMouseClick(menu.containerId,target.index,mc.player.getInventory().selected,ClickType.SWAP,mc.player);
    }
    private static void retrievePickup(Minecraft mc)throws ReflectiveOperationException{
        for(int i=0;i<36;i++)if(weaponId.equals(id(mc.player.getInventory().getItem(i)))){
            var observed=serverView;
            // A client inventory update can still contain the pre-drop copy.
            // Only use a slot the server actually owns after collision pickup.
            if(observed==null||observed.tick<pickup.tick||observed.weaponSlot!=i)continue;
            closeQuery(mc);
            if(i!=mc.player.getInventory().selected){swap(mc,i);action("picked_up_inventory_to_held_swap",mc);}return;
        }
        // Real GunItem pickup is owned by ArmoryService: it stores the item in
        // reserve/vault before emitting Pickup.Post. Use its delivered capability
        // and actual action packet, rather than bypassing that gameplay recipient.
        if(!pickupQuerySent){
            queryTokenBefore=armoryToken();pickupQuerySent=queryOpened=true;
            NetworkHandler.sendToServer(new GuardianMenuPacket.Query(1));action("pickup_armory_query",mc);return;
        }
        if(pickupRetrieveSent||!ArmoryClient.ready()||armoryToken().equals(queryTokenBefore))return;
        String found=null;
        for(String source:List.of("r","v"))for(String key:ArmoryClient.keys(source,-1))
            if(weaponId.equals(id(ArmoryClient.stack(key)))){require(found==null,"pickup weapon appears in multiple actual storage slots");found=key;}
        require(found!=null,"fresh actual Armory snapshot has no captured pickup weapon UUID");
        ArmoryClient.action("inventory",found);pickupRetrieveSent=true;action("pickup_armory_inventory_action:"+found,mc);
    }
    private static String armoryToken()throws ReflectiveOperationException{
        var field=ArmoryClient.class.getDeclaredField("data");field.setAccessible(true);return ((CompoundTag)field.get(null)).getString("Token");
    }
    private static void closeQuery(Minecraft mc){
        if(queryOpened&&mc.getConnection()!=null){NetworkHandler.sendToServer(new GuardianMenuPacket.Query(-1));queryOpened=false;}
    }
    private static void action(String name,Minecraft mc){
        var row=new LinkedHashMap<String,Object>();row.put("action",name);row.put("weapon_instance",weaponId);row.put("weapon",weapons.get(weaponIndex).toString());
        row.put("frame",globalFrame);row.put("time_ns",System.nanoTime());row.put("client_main_uuid",id(mc.player.getMainHandItem()));row.put("client_stored_uuid",id(mc.player.getInventory().getItem(9)));ACTIONS.add(row);
    }
    private static void arm(String kind,boolean warm){window=new Window(weapons.get(weaponIndex).toString(),weaponId,kind,warm);WINDOWS.add(window);}
    private static void next(Minecraft mc){
        stageTicks=0;
        if(cycle==0){swap(mc,9);action("held_to_inventory_swap",mc);outAtFrame=globalFrame;phase=Phase.OUT_WAIT;}
        else if(cycle==1){
            cycle=2;drop=null;pickup=null;pickupMove=false;pickupQuerySent=pickupRetrieveSent=false;
            require(mc.player.drop(false),"real DROP_ITEM input removed no item");action("real_Q_drop_item",mc);
            arm("drop_pickup",false);phase=Phase.COLD;
        }else if(++weaponIndex<weapons.size())prepareWeapon(mc);
        else requestFinish(mc,null);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(RenderFrameEvent.Pre event){
        if(!enabled()||finished)return;
        try {
            GPU.poll();
            var mc=Minecraft.getInstance();
            NATIVE_GPU.capture(mc,globalFrame+1);
            if(SWITCHES){
                if(tracing){
                    openFrame=new Frame(switchFrames.size(),globalFrame+1,Map.of(),Map.of());
                    openFrame.selectedSlot=mc.player.getInventory().selected;
                    openFrame.main=id(mc.player.getMainHandItem());openFrame.switchStep=switchStep;
                    GPU.begin(openFrame);
                }
                return;
            }
            if((phase!=Phase.COLD&&phase!=Phase.WARM)||window==null||!held(mc))return;
            // A delayed inventory update can briefly show the old held UUID
            // after DROP. The pickup window starts at the actual returned item.
            if(cycle==2&&!acknowledged())return;
            require(mc.options.getCameraType().isFirstPerson(),"camera changed during measured frame");
            // This is after actual inventory prediction/sync, before gameRenderer.render.
            // Do not move this baseline to a later ClientTick/Post or warm-up phase.
            if(!window.started){window.start(mc);stageTicks=0;}
            openFrame=window.beginFrame(mc,globalFrame+1);
        }catch(Throwable error){requestFinish(Minecraft.getInstance(),error.toString());}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(RenderFrameEvent.Post event){
        if(!enabled()||finished)return;
        long now=System.nanoTime();globalFrame++;
        if(NATIVE_GPU.prepared&&!NATIVE_GPU.restored&&lastPost!=0)NATIVE_GPU.frameIntervals.put(globalFrame,now-lastPost);
        try {
            if(SWITCHES){
                if(openFrame!=null){
                    var frame=openFrame;openFrame=null;
                    frame.lensDraws=com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.renderedMeshes-frame.lensBefore;
                    frame.rowBytes=com.atlanticpho.destiny2mod.client.render.PreparedTextureUploads.submittedBytes()-frame.rowBytesAtPre;
                    frame.cpuNs=now-frame.began;frame.intervalNs=lastPost==0?0:now-lastPost;
                    GPU.end(null,frame);switchFrames.add(frame);
                }
                return;
            }
            if(openFrame!=null){
                var frame=openFrame;openFrame=null;window.endFrame(frame,now,lastPost);GPU.end(window,frame);GPU.poll();
                if(window.frames.size()==FRAMES){
                    window.end();
                    if(phase==Phase.COLD){phase=Phase.WAIT_WARM;waitFrames=0;write(false);}
                    else {phase=Phase.DRAIN;drainFrames=0;}
                    stageTicks=0;
                }
            }
            GPU.poll();
            var mc=Minecraft.getInstance();
            if(phase==Phase.WAIT_WARM){
                require(held(mc),"weapon left hand while waiting for material publication");
                var material=material(mc.player.getMainHandItem());window.publication.add(material);
                if(++waitFrames>MATERIAL_FRAMES)throw new IllegalStateException("window readiness timed out: material="+material+" server="+serverView+" drop="+drop+" pickup="+pickup);
                if(waitFrames>2&&Boolean.TRUE.equals(material.get("ready"))&&acknowledged()){
                    String kind=window.kind;arm(kind,true);window.warmAdmission=material;phase=Phase.WARM;stageTicks=0;
                }
            }else if(phase==Phase.DRAIN){
                if(Boolean.getBoolean(PROPERTY+".screenshots")&&cycle==0&&window.warm&&window.screenshot==null){
                    if(window.frames.getLast().sequence!=globalFrame){
                        var path=output.resolve("first-warm-"+weaponIndex+".png");
                        NATIVE_GPU.diagnosticFrames.add(globalFrame);
                        try(var pixels=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(path);}
                        window.screenshot=path.toString();ENVIRONMENT.put("screenshots_created",++screenshots);
                    }
                    return;
                }
                if(GPU.pending()==0){phase=Phase.NEXT;stageTicks=0;write(false);}
                else if(++drainFrames>DRAIN_FRAMES)throw new IllegalStateException("GPU timestamps remain pending after bounded drain");
            }
        }catch(Throwable error){requestFinish(Minecraft.getInstance(),error.toString());}
        finally{lastPost=now;}
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST,receiveCanceled=true) public static void handBefore(RenderHandEvent event)throws IllegalAccessException{
        if(!enabled()||finished||openFrame==null||event.getHand()!=InteractionHand.MAIN_HAND||(!SWITCHES&&!weaponId.equals(id(event.getItemStack()))))return;
        handStart=System.nanoTime();
        handRestBefore=com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.restBytes;
        handDrawsBefore=COUNTERS.fields.get("drawnMeshes").getLong(null);
        handUploadsBefore=COUNTERS.fields.get("uploadedMeshes").getLong(null);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true) public static void handAfter(RenderHandEvent event)throws IllegalAccessException{
        if(!enabled()||finished||openFrame==null||event.getHand()!=InteractionHand.MAIN_HAND||(!SWITCHES&&!weaponId.equals(id(event.getItemStack()))))return;
        openFrame.handNs+=System.nanoTime()-handStart;
        openFrame.restDuringHand+=com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.restBytes-handRestBefore;
        long actual=COUNTERS.fields.get("drawnMeshes").getLong(null)-handDrawsBefore;
        openFrame.actualWeaponUploads+=COUNTERS.fields.get("uploadedMeshes").getLong(null)-handUploadsBefore;
        if(actual>0){openFrame.drawnHand=id(event.getItemStack());openFrame.actualWeaponDraws+=actual;if(openFrame.firstWeaponDrawNs==0)openFrame.firstWeaponDrawNs=System.nanoTime();}
    }

    private static boolean acknowledged(){
        var s=serverView;
        return s!=null&&weaponId.equals(s.main)&&s.stored.isEmpty()
            &&(cycle!=2||drop!=null&&pickup!=null&&drop.entity.equals(pickup.entity)&&weaponId.equals(pickup.weapon)&&s.tick>=pickup.tick);
    }
    private static Map<String,Object> source(ItemStack stack){
        var row=new LinkedHashMap<String,Object>();row.put("item",BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());row.put("weapon_uuid",id(stack));row.put("stack_identity",identity(stack));
        var gun=IGun.getIGunOrNull(stack);row.put("gun_id",gun==null?"none":gun.getGunId(stack).toString());
        var display=TimelessAPI.getGunDisplay(stack).orElse(null);row.put("display_identity",identity(display));
        if(display!=null){
            row.put("geometry",String.valueOf(display.getGeoLocation()));row.put("base_texture",String.valueOf(display.getBaseModelTexture()));row.put("model_identity",identity(display.getGunModel()));
            var machine=display.getAnimationStateMachine();row.put("state_machine_identity",identity(machine));row.put("context_identity",identity(machine.getContext()));
        }
        row.put("skin_generation",ClientSkinManager.generation());row.put("client_index_generation",optionalFieldIdentity("com.atlanticpho.destiny2mod.client.resource.ClientIndexManager","current"));
        return row;
    }
    /** Existing published material/pending request state only; never requests a bake. */
    private static Map<String,Object> material(ItemStack stack){
        var row=new LinkedHashMap<String,Object>();row.put("generation",ClientSkinManager.generation());
        String shader=stack.get(ModDataComponents.GUN_SKIN.get());row.put("shader",shader==null?"factory":shader);
        var display=TimelessAPI.getGunDisplay(stack).orElse(null);
        if(display==null){row.put("ready",false);row.put("status","display_not_published");return row;}
        if(shader==null||shader.isBlank()||shader.equals("factory")){row.put("ready",true);row.put("status","no_async_skin_request");return row;}
        var request=new ClientSkinManager.Request(display.getBaseModelTexture(),display.getGeoLocation(),shader);
        var published=ClientSkinManager.get(request);boolean failed=GunSkins.failed(stack,display.getBaseModelTexture(),display.getGeoLocation());
        row.put("ready",published!=null);row.put("status",failed?"failed":published!=null?"published":"pending_or_not_yet_requested");
        if(published!=null){row.put("color",published.color().toString());row.put("source_hash",published.key().sourceHash());}
        row.put("request_pending",pendingRequest(request));
        require(!failed,"actual material request failed: "+request);return row;
    }
    private static Object pendingRequest(ClientSkinManager.Request request){
        try {
            var f=GunSkins.class.getDeclaredField("REQUESTS");f.setAccessible(true);var owner=f.get(null);
            var p=owner.getClass().getDeclaredField("pending");p.setAccessible(true);
            synchronized(owner){return ((Map<?,?>)p.get(owner)).containsKey(request);}
        }catch(ReflectiveOperationException error){return unavailable(error.getClass().getSimpleName());}
    }
    private static Object optionalStatic(String owner,String name){
        try {Object result=Class.forName(owner).getMethod(name).invoke(null);return result instanceof java.util.Optional<?> o?o.map(Object::toString).orElse("none"):result;}
        catch(ClassNotFoundException|NoSuchMethodException absent){return unavailable(absent.getClass().getSimpleName());}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Diagnostic method failed: "+owner+"."+name,error);}
    }
    private static Object optionalFieldIdentity(String owner,String name){
        try{var f=Class.forName(owner).getDeclaredField(name);f.setAccessible(true);return identity(f.get(null));}
        catch(ReflectiveOperationException error){return unavailable(error.getClass().getSimpleName());}
    }

    private record ServerView(String main,String stored,String staged,int selected,long tick,int weaponSlot){}
    private record Drop(UUID entity,String weapon,ResourceKey<Level> level,long tick){}
    private record Pickup(UUID entity,String weapon,long tick){}
    @SubscribeEvent public static void serverTick(PlayerTickEvent.Post event){
        if(!enabled()||finished||!(event.getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(playerId)||p.getServer()!=server)return;
        try {
            observe(p);var d=drop;
            if(d!=null&&pickup==null&&!restoreRequested&&d.weapon.equals(weaponId)){
                var level=server.getLevel(d.level);var entity=level==null?null:level.getEntity(d.entity);
                if(entity instanceof ItemEntity item&&id(item.getItem()).equals(d.weapon)&&!item.hasPickUpDelay()&&!pickupMove){
                    // Preserve the real delay and collision pickup. Move only the test
                    // player to the already captured item; never move/force-add items.
                    pickupMove=true;p.teleportTo(level,item.getX(),item.getY(),item.getZ(),p.getYRot(),p.getXRot());
                }
            }
        }catch(Throwable error){failure=error.toString();}
    }
    private static void observe(ServerPlayer p){
        int slot=-1;
        if(!weaponId.isEmpty())for(int i=0;i<36;i++)if(weaponId.equals(id(p.getInventory().getItem(i)))){slot=i;break;}
        serverView=new ServerView(id(p.getMainHandItem()),id(p.getInventory().getItem(9)),id(p.getInventory().getItem(1)),p.getInventory().selected,p.serverLevel().getGameTime(),slot);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void toss(ItemTossEvent event){
        if(!enabled()||finished||!(event.getPlayer() instanceof ServerPlayer p)||!p.getUUID().equals(playerId)||p.getServer()!=server)return;
        var item=event.getEntity();String actual=id(item.getItem());
        if(!actual.isEmpty()&&actual.equals(weaponId))drop=new Drop(item.getUUID(),actual,p.level().dimension(),p.serverLevel().getGameTime());
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void pickup(ItemEntityPickupEvent.Post event){
        if(!enabled()||finished||!(event.getPlayer() instanceof ServerPlayer p)||!p.getUUID().equals(playerId)||p.getServer()!=server)return;
        var d=drop;
        if(d!=null&&event.getItemEntity().getUUID().equals(d.entity)&&d.weapon.equals(id(event.getOriginalStack())))
            pickup=new Pickup(d.entity,d.weapon,p.serverLevel().getGameTime());
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(enabled()&&event.getEntity() instanceof ServerPlayer p&&p.getUUID().equals(playerId)&&p.getServer()==server){restore(p);if(!finished)failure=append(failure,"test player logged out");}
    }
    @SubscribeEvent public static void stopping(ServerStoppingEvent event){
        if(!enabled()||event.getServer()!=server||backup==null)return;
        var p=server.getPlayerList().getPlayer(playerId);if(p!=null)restore(p);
        if(!finished)try{Files.writeString(output.resolve("weapon-first-use-server-stop.json"),JSON.toJson(Map.of("server_inventory_restored",serverRestored,"player_uuid",playerId.toString(),"incomplete_client_fixture",true)));}
        catch(Exception error){Destiny2Mod.LOGGER.error("[WeaponFirstUse] cannot write server-stop restoration receipt",error);}
    }

    private static final class Backup {
        final List<ItemStack> inventory;
        final int selected;
        final ResourceKey<Level> dimension;
        final Vec3 position;
        final float yaw,pitch;
        final CompoundTag armory,armoryView;
        final List<String> discovered;
        final Map<ResourceLocation,Integer> pickupStats=new LinkedHashMap<>();
        Backup(ServerPlayer p){
            var items=new ArrayList<ItemStack>();for(int i=0;i<p.getInventory().getContainerSize();i++)items.add(p.getInventory().getItem(i).copy());
            inventory=List.copyOf(items);selected=p.getInventory().selected;dimension=p.level().dimension();position=p.position();yaw=p.getYRot();pitch=p.getXRot();
            armory=p.getData(ModAttachmentTypes.ARMORY.get()).copy();armoryView=p.getData(ModAttachmentTypes.ARMORY_VIEW.get()).copy();discovered=List.copyOf(p.getData(ModAttachmentTypes.DISCOVERED_ITEMS.get()));
            for(var item:weapons)pickupStats.put(item,p.getStats().getValue(Stats.ITEM_PICKED_UP.get(BuiltInRegistries.ITEM.get(item))));
        }
        boolean matches(net.minecraft.world.entity.player.Inventory actual){
            if(actual.getContainerSize()!=inventory.size()||actual.selected!=selected)return false;
            for(int i=0;i<inventory.size();i++)if(!ItemStack.matches(actual.getItem(i),inventory.get(i)))return false;return true;
        }
    }
    private static synchronized void restore(ServerPlayer p){
        var saved=backup;if(saved==null||serverRestored)return;restoreRequested=true;
        var d=drop;
        if(d!=null){
            var level=server.getLevel(d.level);var e=level==null?null:level.getEntity(d.entity);
            if(e instanceof ItemEntity item&&d.weapon.equals(id(item.getItem())))item.discard();
        }
        p.getInventory().clearContent();for(int i=0;i<saved.inventory.size();i++)p.getInventory().setItem(i,saved.inventory.get(i).copy());
        p.setData(ModAttachmentTypes.ARMORY.get(),saved.armory.copy());p.setData(ModAttachmentTypes.ARMORY_VIEW.get(),saved.armoryView.copy());p.setData(ModAttachmentTypes.DISCOVERED_ITEMS.get(),saved.discovered);
        saved.pickupStats.forEach((item,value)->p.getStats().setValue(p,Stats.ITEM_PICKED_UP.get(BuiltInRegistries.ITEM.get(item)),value));
        p.getInventory().selected=saved.selected;var original=server.getLevel(saved.dimension);
        if(original!=null)p.teleportTo(original,saved.position.x,saved.position.y,saved.position.z,saved.yaw,saved.pitch);
        p.inventoryMenu.broadcastFullState();serverRestored=saved.matches(p.getInventory())
            &&saved.armory.equals(p.getData(ModAttachmentTypes.ARMORY.get()))
            &&saved.discovered.equals(p.getData(ModAttachmentTypes.DISCOVERED_ITEMS.get()));
    }
    private static void requestFinish(Minecraft mc,String problem){
        if(finished)return;
        if(problem!=null)failure=append(failure,problem);
        if(phase==Phase.RESTORING)return;
        if(openFrame!=null){GPU.end(window,openFrame);openFrame=null;}
        phase=Phase.RESTORING;stageTicks=0;restoreRequested=true;
        closeQuery(mc);
        if(server==null||backup==null){finish(mc);return;}
        server.execute(()->{try{var p=server.getPlayerList().getPlayer(playerId);require(p!=null,"cannot restore missing server player");restore(p);}catch(Throwable error){failure=append(failure,error.toString());}});
    }
    private static String append(String original,String next){return original==null?next:original.contains(next)?original:original+"; "+next;}
    private static Object dropResult(Drop value){return value==null?null:Map.of("entity_uuid",value.entity.toString(),"weapon_uuid",value.weapon,"dimension",value.level.location().toString(),"server_tick",value.tick);}
    private static Object pickupResult(Pickup value){return value==null?null:Map.of("entity_uuid",value.entity.toString(),"weapon_uuid",value.weapon,"server_tick",value.tick);}
    private static void finish(Minecraft mc){
        if(finished)return;
        if(settingsSaved){mc.options.setCameraType(cameraBefore);mc.options.pauseOnLostFocus=pauseBefore;}
        try {
            GPU.poll();
            NATIVE_GPU.restore(Minecraft.getInstance());
            if(SWITCHES&&(switchFrames.isEmpty()||ACTIONS.size()!=2*lapSteps()
                ||switchFrames.stream().anyMatch(f->f.gpuNs==null)))failure=append(failure,"incomplete continuous hotbar trace");
            if(!SWITCHES&&weapons!=null&&WINDOWS.size()!=weapons.size()*6)failure=append(failure,"not all three cold/warm transitions completed for every requested weapon");
            for(var w:WINDOWS)if(w.frames.size()!=FRAMES||w.validGpu()!=FRAMES||w.pendingGpu()!=0)failure=append(failure,"incomplete frames/GPU samples: "+w.kind+" "+(w.warm?"warm":"cold"));
            for(var w:WINDOWS)if(w.frames.stream().noneMatch(frame->frame.actualWeaponDraws>0))failure=append(failure,"no actual target weapon mesh draw: "+w.weapon+" "+w.kind+" "+(w.warm?"warm":"cold"));
            if(backup!=null&&(!serverRestored||!clientRestored))failure=append(failure,"original inventory not verified on both server and client");
            write(true);
        }catch(Throwable error){failure=append(failure,"final receipt failed: "+error);Destiny2Mod.LOGGER.error("[WeaponFirstUse] final receipt failed",error);}
        finally{GPU.close();finished=true;phase=Phase.DONE;backup=null;server=null;}
        Destiny2Mod.LOGGER.info("[WeaponFirstUse] complete passed={} windows={} error={}",failure==null,WINDOWS.size(),failure);
        if(Boolean.getBoolean(PROPERTY+".exit"))mc.stop();
    }
    private static void write(boolean complete)throws Exception{
        if(output==null)return;
        if(!complete){
            // A growing multi-megabyte JSON receipt is not ordinary game work.
            // Save only progress here; keep measured frames in memory until end.
            Files.writeString(output.resolve("weapon-first-use-progress.json"),JSON.toJson(Map.of("complete",false,
                "phase",phase.toString(),"windows_observed",WINDOWS.size(),"time_utc",Instant.now().toString(),
                "last_weapon",weaponId,"failed",failure!=null)));
            return;
        }
        var result=new LinkedHashMap<String,Object>();result.put("schema",1);result.put("time_utc",Instant.now().toString());result.put("complete",complete);result.put("passed",complete&&failure==null);
        result.put("failure",failure);result.put("phase",phase.toString());result.put("environment",ENVIRONMENT);result.put("actions",ACTIONS);result.put("clock_anchor_end",clockAnchor());
        result.put("server_view",serverView);result.put("actual_item_toss",dropResult(drop));result.put("actual_collision_pickup",pickupResult(pickup));result.put("test_player_moved_to_captured_item_after_pickup_delay",pickupMove);
        result.put("server_inventory_restored",serverRestored);result.put("client_inventory_restored",clientRestored);result.put("settings_restored",complete&&settingsSaved);
        if(SWITCHES){result.put("switch_ids",switchIds);result.put("switch_frames",switchFrames.stream().map(Frame::result).toList());}
        else result.put("expected_window_count",weapons==null?null:weapons.size()*6);
        result.put("gpu_timestamp_supported",GPU.supported);result.put("gpu_timestamp_counter_bits",GPU.bits);result.put("pending_gpu_queries",GPU.pending());
        result.put("minecraft_debug_gpu",NATIVE_GPU.result());
        result.put("windows",WINDOWS.stream().map(Window::result).toList());
        if(SWITCHES){
            var missed=new ArrayList<Integer>();
            for(int step=0;step<ACTIONS.size();step++){
                int slot=slotFor(step);if(slot==0)continue;
                int recordedStep=step;
                if(switchFrames.stream().noneMatch(f->f.switchStep==recordedStep&&f.selectedSlot==slot&&f.actualWeaponDraws>0&&switchIds.get(slot-1).equals(f.drawnHand)))missed.add(step);
            }
            result.put("trace_complete",complete&&failure==null);result.put("steps_without_target_draw",missed);
            result.put("passed",complete&&failure==null&&missed.isEmpty());
            result.put("boundary","Continuous hotbar trace. A target must draw while selected. Frame timings are reported separately.");
        }else result.put("boundary","First actual held UUID frame through bounded cold/warm whole frames; genuine menu/player packets and collision events. Draw/GL/counter evidence is not visual acceptance or exclusive weapon GPU attribution.");
        Files.writeString(output.resolve("weapon-first-use.json"),JSON.toJson(result));
    }

    private static final class CounterReader {
        private final Map<String,Field> fields=new LinkedHashMap<>();
        private final Map<String,Object> missing=new LinkedHashMap<>();
        void prepare(){
            for(String name:List.of("uploadedMeshes","uploadedVertices","cacheHits","drawnMeshes","attributeDraws")){
                try{fields.put(name,Class.forName("com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender").getField(name));}
                catch(ReflectiveOperationException error){missing.put(name,unavailable(error.getClass().getSimpleName()));}
            }
        }
        Map<String,Object> read(){
            var result=new LinkedHashMap<String,Object>(missing);
            fields.forEach((name,field)->{try{result.put(name,field.getLong(null));}catch(IllegalAccessException error){result.put(name,unavailable(error.toString()));}});return result;
        }
    }
    /** Read the existing MC timer without polling or consuming its GL query. */
    private static final class NativeDebugGpu {
        final boolean enabled=Boolean.getBoolean(PROPERTY+".nativeDebugGpu");
        final Map<Field,Boolean> savedDebugFlags=new LinkedHashMap<>();
        final List<Map<String,Object>> samples=new ArrayList<>();
        final Map<Long,String> phases=new LinkedHashMap<>();
        final Map<Long,Long> frameIntervals=new LinkedHashMap<>();
        final java.util.Set<Long> diagnosticFrames=new java.util.HashSet<>();
        Field savedCpu,currentProfile,profileResult,profileQuery,activeQuery;
        TimerQuery timer;
        Object previousProfile;
        long generation,profileFrame;
        boolean prepared,restored;
        Map<String,Object> latest;
        Field field(Class<?> owner,String name)throws ReflectiveOperationException{
            var value=owner.getDeclaredField(name);value.setAccessible(true);return value;
        }
        void prepare(Minecraft mc)throws ReflectiveOperationException{
            if(!enabled)return;
            savedCpu=field(Minecraft.class,"savedCpuDuration");currentProfile=field(Minecraft.class,"currentFrameProfile");
            profileResult=field(TimerQuery.FrameProfile.class,"result");profileQuery=field(TimerQuery.FrameProfile.class,"queryName");
            activeQuery=field(TimerQuery.class,"nextQueryName");timer=TimerQuery.getInstance().orElseThrow();
            var overlay=mc.getDebugOverlay();
            for(String name:List.of("renderDebug","renderFpsCharts","renderNetworkCharts","renderProfilerChart")){
                var flag=field(overlay.getClass(),name);savedDebugFlags.put(flag,flag.getBoolean(overlay));
            }
            prepared=true;
            require(!mc.options.hideGui,"native F3+2 capture requires the normal visible GUI");
            if(!overlay.showFpsCharts())overlay.toggleFpsCharts();
            require(overlay.showDebugScreen()&&overlay.showFpsCharts(),"native F3+2 overlay did not activate");
        }
        void capture(Minecraft mc,long renderSequence)throws ReflectiveOperationException{
            if(!prepared||restored)return;
            var profile=currentProfile.get(mc);
            phases.put(renderSequence,phase.toString());
            if(profile!=previousProfile){previousProfile=profile;generation++;profileFrame=renderSequence-1;}
            var row=new LinkedHashMap<String,Object>();
            row.put("render_sequence_at_pre",renderSequence);row.put("time_ns",System.nanoTime());
            row.put("raw_gpu_percent",mc.getGpuUtilization());row.put("fps_display_text",mc.fpsString);
            row.put("saved_cpu_duration_ns",savedCpu.getLong(mc));row.put("previous_frame_time_ns",mc.getFrameTimeNs());
            row.put("previous_profile_generation",generation);row.put("previous_profile_render_sequence",profileFrame);
            row.put("phase_at_pre",phase.toString());row.put("previous_profile_phase",phases.get(profileFrame));row.put("previous_profile_has_diagnostic_work",diagnosticFrames.contains(profileFrame));
            row.put("previous_profile_query",profile==null?null:profileQuery.getInt(profile));
            row.put("previous_profile_result_ns",profile==null?null:profileResult.getLong(profile));
            row.put("active_query_at_pre",activeQuery.getInt(timer));
            row.put("debug_screen_visible",mc.getDebugOverlay().showDebugScreen());row.put("fps_charts_visible",mc.getDebugOverlay().showFpsCharts());
            latest=row;samples.add(row);
        }
        void restore(Minecraft mc)throws ReflectiveOperationException{
            if(!prepared||restored)return;
            for(var entry:savedDebugFlags.entrySet())entry.getKey().setBoolean(mc.getDebugOverlay(),entry.getValue());
            for(var entry:savedDebugFlags.entrySet())require(entry.getKey().getBoolean(mc.getDebugOverlay())==entry.getValue(),"debug flag restoration failed");
            restored=true;
        }
        Map<String,Object> result(){
            return Map.of("requested",enabled,"prepared",prepared,"flags_restored",restored,"samples",samples,
                "frame_intervals_ns",frameIntervals,"frame_phases",phases,"diagnostic_frame_sequences",diagnosticFrames,
                "boundary","Native fields sampled at next RenderFrame.Pre after vanilla asynchronous updates. Result can become available in beginProfile admission before raw percent updates. No isDone/get/query result polling; native formula and display are unchanged.");
        }
    }
    private static final class Frame {
        final int index;
        final long sequence,began;
        final Map<String,Object> counters,source,nativeGpu;
        final long rowBytesAtPre=com.atlanticpho.destiny2mod.client.render.PreparedTextureUploads.submittedBytes();
        final long lensBefore=com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.renderedMeshes;
        final boolean using=Minecraft.getInstance().player.isUsingItem();
        long handNs,restDuringHand,lensDraws,rowBytes,cpuNs,intervalNs;
        String main="",drawnHand="";int switchStep,selectedSlot;
        final String rendererWeapon=id(com.atlanticpho.destiny2mod.api.client.other.KeepingItemRenderer.getRenderer().getCurrentItem());
        long actualWeaponDraws,firstWeaponDrawNs,actualWeaponUploads;
        Long gpuNs;
        String gpuStatus="not_issued";
        int query=-1;
        Frame(int index,long sequence,Map<String,Object> counters,Map<String,Object> source){this.index=index;this.sequence=sequence;this.counters=counters;this.source=source;nativeGpu=NATIVE_GPU.latest;began=System.nanoTime();}
        Map<String,Object> result(){
            var row=new LinkedHashMap<String,Object>();row.put("index",index);row.put("render_sequence",sequence);row.put("began_ns",began);row.put("cpu_render_ns",cpuNs);row.put("post_to_post_interval_ns",intervalNs);
            row.put("gpu_ns",gpuNs);row.put("gpu_status",gpuStatus);row.put("minecraft_debug_gpu_at_pre",nativeGpu);row.put("source",source);row.put("resident_counters_before_draw",counters);
            if(SWITCHES){row.put("hand_ns",handNs);row.put("rest_bytes_in_hand",restDuringHand);row.put("using_item",using);row.put("lens_draws",lensDraws);row.put("row_upload_bytes",rowBytes);row.put("step",switchStep);row.put("slot",selectedSlot);row.put("main",main);row.put("drawn_hand",drawnHand);}
            row.put("hand_renderer_weapon_uuid_at_pre",rendererWeapon);
            row.put("actual_target_weapon_mesh_draws",actualWeaponDraws);row.put("first_target_weapon_draw_ns",firstWeaponDrawNs);
            row.put("actual_target_weapon_mesh_uploads_during_hand",actualWeaponUploads);return row;
        }
    }
    private static final class Window {
        final String weapon,instance,kind;
        final boolean warm;
        final List<Frame> frames=new ArrayList<>();
        final List<Map<String,Object>> publication=new ArrayList<>();
        boolean started,ended;
        Map<String,Object> before,after,sourceBefore,sourceAfter;
        Object opaqueBefore,opaqueAfter;
        Object preparationBefore,preparationAfter;
        Map<String,Object> warmAdmission;
        String screenshot;
        Drop actualDrop;
        Pickup actualPickup;
        ServerView serverBefore,serverAfter;
        boolean acknowledgedAfter,movedForPickup;
        Window(String weapon,String instance,String kind,boolean warm){this.weapon=weapon;this.instance=instance;this.kind=kind;this.warm=warm;}
        void start(Minecraft mc){
            require(instance.equals(id(mc.player.getMainHandItem())),"first-frame actual held UUID differs");
            before=COUNTERS.read();sourceBefore=source(mc.player.getMainHandItem());opaqueBefore=optionalStatic("com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas","snapshotForTest");started=true;
            serverBefore=serverView;actualDrop=drop;actualPickup=pickup;movedForPickup=pickupMove;
            preparationBefore=optionalStatic("com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation","snapshotForTest");
        }
        Frame beginFrame(Minecraft mc,long sequence){
            var f=new Frame(frames.size(),sequence,COUNTERS.read(),source(mc.player.getMainHandItem()));GPU.begin(f);return f;
        }
        void endFrame(Frame f,long now,long previousPost){f.cpuNs=now-f.began;f.intervalNs=previousPost==0?0:now-previousPost;frames.add(f);}
        void end(){
            after=COUNTERS.read();sourceAfter=source(Minecraft.getInstance().player.getMainHandItem());opaqueAfter=optionalStatic("com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas","snapshotForTest");ended=true;
            serverAfter=serverView;acknowledgedAfter=acknowledged();
            preparationAfter=optionalStatic("com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation","snapshotForTest");
        }
        long validGpu(){return frames.stream().filter(f->f.gpuNs!=null&&f.gpuNs>0).count();}
        long pendingGpu(){return frames.stream().filter(f->f.gpuStatus.equals("pending")).count();}
        Map<String,Object> result(){
            var row=new LinkedHashMap<String,Object>();row.put("weapon",weapon);row.put("weapon_uuid",instance);row.put("case",kind);row.put("temperature",warm?"warm":"cold");
            row.put("started_on_actual_held_pre",started);row.put("complete",ended&&frames.size()==FRAMES);row.put("displayed_frames",frames.size());row.put("valid_gpu_samples",validGpu());row.put("pending_gpu_samples",pendingGpu());
            row.put("gpu_complete",validGpu()==FRAMES&&pendingGpu()==0);
            var firstDraw=frames.stream().filter(frame->frame.actualWeaponDraws>0).findFirst();
            row.put("actual_weapon_drawn_frames",frames.stream().filter(frame->frame.actualWeaponDraws>0).count());
            row.put("first_actual_weapon_draw_index",firstDraw.map(frame->frame.index).orElse(-1));
            row.put("first_actual_weapon_draw_delay_ms",firstDraw.isPresent()?(firstDraw.get().firstWeaponDrawNs-frames.getFirst().began)/1e6:null);
            row.put("resource_preparation_before",preparationBefore);row.put("resource_preparation_after",preparationAfter);
            row.put("screenshot",screenshot);
            row.put("resident_before",before);row.put("resident_after",after);row.put("source_before",sourceBefore);row.put("source_after",sourceAfter);row.put("source_opaque_before",opaqueBefore);row.put("source_opaque_after",opaqueAfter);
            row.put("server_before",serverBefore);row.put("server_after",serverAfter);row.put("server_acknowledged_after",acknowledgedAfter);
            row.put("actual_item_toss",dropResult(actualDrop));row.put("actual_collision_pickup",pickupResult(actualPickup));row.put("test_player_moved_to_captured_item_after_pickup_delay",movedForPickup);
            row.put("material_publication_observations",publication);row.put("warm_material_admission",warmAdmission);row.put("frames",frames.stream().map(Frame::result).toList());return row;
        }
    }
    private static final class GpuClock {
        private static final int SLOTS=FRAMES*2;
        final int[] starts=new int[SLOTS],ends=new int[SLOTS];
        final ArrayDeque<Integer> free=new ArrayDeque<>();
        final ArrayDeque<Pending> pending=new ArrayDeque<>();
        boolean initialized,supported;
        int bits;
        private record Pending(int slot,Frame frame){}
        void initialize(){
            initialized=true;var caps=GL.getCapabilities();supported=caps.OpenGL33||caps.GL_ARB_timer_query;
            if(supported){bits=GL15.glGetQueryi(GL33.GL_TIMESTAMP,GL15.GL_QUERY_COUNTER_BITS);supported=bits>0;}
            if(supported)for(int i=0;i<SLOTS;i++){starts[i]=GL15.glGenQueries();ends[i]=GL15.glGenQueries();free.add(i);}
        }
        void begin(Frame frame){
            if(!supported){frame.gpuStatus="unavailable";return;}
            if(free.isEmpty()){frame.gpuStatus="query_slots_exhausted";return;}
            frame.query=free.removeFirst();GL33.glQueryCounter(starts[frame.query],GL33.GL_TIMESTAMP);frame.gpuStatus="open";
        }
        void end(Window owner,Frame frame){
            if(frame.query<0)return;
            GL33.glQueryCounter(ends[frame.query],GL33.GL_TIMESTAMP);frame.gpuStatus="pending";pending.addLast(new Pending(frame.query,frame));
        }
        void poll(){
            while(!pending.isEmpty()){
                var next=pending.getFirst();
                if(GL15.glGetQueryObjecti(ends[next.slot],GL15.GL_QUERY_RESULT_AVAILABLE)==0||GL15.glGetQueryObjecti(starts[next.slot],GL15.GL_QUERY_RESULT_AVAILABLE)==0)return;
                long end=GL33.glGetQueryObjectui64(ends[next.slot],GL15.GL_QUERY_RESULT),start=GL33.glGetQueryObjectui64(starts[next.slot],GL15.GL_QUERY_RESULT);
                if(end>start){next.frame.gpuNs=end-start;next.frame.gpuStatus="available";}else next.frame.gpuStatus="invalid_nonpositive_duration";
                pending.removeFirst();free.addLast(next.slot);
            }
        }
        int pending(){return pending.size();}
        void close(){if(initialized&&supported)for(int i=0;i<SLOTS;i++){GL15.glDeleteQueries(starts[i]);GL15.glDeleteQueries(ends[i]);}free.clear();pending.clear();initialized=false;}
    }
}
