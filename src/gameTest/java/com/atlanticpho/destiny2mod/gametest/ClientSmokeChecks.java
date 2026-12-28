package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Opt-in visual smoke run in a disposable copied GameTest world; excluded from release JAR. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class ClientSmokeChecks {
    private static int inspectGuiScale=-1;
    private static int ticks;
    private static boolean prepared;
    private static String lastScreen = "";
    private static volatile int verifiedGuns;
    private static volatile int verifiedRefits;
    private static volatile int verifiedWorkshops;

    // Inject synthetic keys after all consumers so they are handled together on the next tick.
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("destiny2mod.clientSmoke")) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) {
            if (mc.screen != null && !lastScreen.equals(mc.screen.getClass().getName())) {
                lastScreen = mc.screen.getClass().getName();
                Destiny2Mod.LOGGER.info("[ClientSmoke] waiting screen {}", lastScreen);
                capture(mc, "startup-" + mc.screen.getClass().getSimpleName() + ".png");
            }
            return;
        }
        if (!prepared) {
            verifyAnimationAmplitude();
            prepared = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(4);
            mc.options.framerateLimit().set(60);
            mc.options.hideGui = false;
            mc.setScreen(null);
            mc.getSingleplayerServer().execute(() -> {
                var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                if (player == null) throw new IllegalStateException("smoke player missing");
                var level = player.serverLevel();
                level.setDayTime(6000);
                level.setWeatherParameters(6000, 0, false, false);
                for (int x = -9; x <= 9; x++) for (int z = -14; z <= 8; z++) {
                    level.setBlockAndUpdate(new BlockPos(x, 63, z), Blocks.SMOOTH_STONE.defaultBlockState());
                }
                for (int x = -4; x <= 4; x++) for (int y = 64; y <= 69; y++) {
                    level.setBlockAndUpdate(new BlockPos(x, y, -12),
                        (x == 0 ? Blocks.RED_CONCRETE : Blocks.WHITE_CONCRETE).defaultBlockState());
                }
                player.setGameMode(GameType.CREATIVE);
                player.teleportTo(0.5, 64, 0.5);
                player.setYRot(180);
                player.setXRot(0);
            });
            return;
        }
        ticks++;
        if(ticks>720){armorStep(mc,ticks-720);return;}
        int step = (ticks - 1) % 360;
        boolean shotgun = ticks > 360;
        String name = shotgun ? "mindbender" : "sweetbusiness";
        var operator = IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if (step == 0) {
            operator.aim(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.player.setYRot(180);
            mc.player.setXRot(0);
            mc.getSingleplayerServer().execute(() -> {
                var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                player.getInventory().clearContent();
                player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GLIMMER.get(),20000);
                player.serverLevel().setBlockAndUpdate(new BlockPos(2,64,0),Blocks.SMITHING_TABLE.defaultBlockState());
                ItemStack gun = new ItemStack(shotgun ? ModRegistry.MINDBENDERS_GUN.get() : ModRegistry.SWEET_BUSINESS_GUN.get());
                gun.set(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_PERK_DATA.get(),
                    com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.firstSlots(IGun.getIGunOrNull(gun).getGunId(gun),
                        shotgun ? com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY : com.atlanticpho.destiny2mod.component.Rarity.EXOTIC));
                gun.set(com.atlanticpho.destiny2mod.component.ModDataComponents.TIER.get(), 5);
                player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                com.atlanticpho.destiny2mod.armor.GuardianMovementEvents.sync(player,"");
                com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(gun);
                com.atlanticpho.destiny2mod.perk.MasterworkTracker.addProgress(gun, com.atlanticpho.destiny2mod.perk.MasterworkConfig.killsPerTier() + 7);
                player.getInventory().setItem(player.getInventory().selected, gun);
                gun.set(com.atlanticpho.destiny2mod.component.ModDataComponents.ADEPT.get(),shotgun);
                for(var item:ModRegistry.WORKSHOP_ITEMS.values()) com.atlanticpho.destiny2mod.workshop.Workshop.give(player,new ItemStack(item.get(),4));
                player.inventoryMenu.broadcastChanges();
            });
        }
        if (step == 10) net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(org.lwjgl.glfw.GLFW.GLFW_KEY_G));
        if (step == 15 && shotgun && mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.GunRefitScreen screen) {
            screen.children().stream().filter(c -> c instanceof net.minecraft.client.gui.components.Button b && b.active && !b.getMessage().getString().contains("确认") && !b.getMessage().getString().equals("完成") && !b.getMessage().getString().equals("候选池"))
                .map(c -> (net.minecraft.client.gui.components.Button)c).findFirst().orElseThrow().onPress();
        }
        if (step == 20 && mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.GunRefitScreen screen) {
            screen.children().stream().filter(c -> c instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().contains("确认"))
                .map(c -> (net.minecraft.client.gui.components.Button)c).findFirst().orElseThrow().onPress();
        }
        if (step == 26) capture(mc, name + "-refit.png");
        if(step==27 && mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.GunRefitScreen screen) {
            if(!screen.mouseDragged(screen.width*0.72,screen.height*0.40,0,24,0)
                || !screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_R,0,0)) throw new AssertionError("Inspection camera input failed");
            screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().startsWith("●"))
                .findFirst().ifPresent(screen::setFocused);
        }
        if(step==28 && mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.GunRefitScreen) {
            capture(mc,name+"-inspect-tooltip.png");
            inspectGuiScale=mc.options.guiScale().get();mc.options.guiScale().set(inspectGuiScale==4?2:4);mc.resizeDisplay();
        }
        if(step==29 && mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.GunRefitScreen screen) {
            for(var child:screen.children())if(child instanceof net.minecraft.client.gui.components.Button b)
                if(b.getX()<0 || b.getY()<0 || b.getX()+b.getWidth()>screen.width || b.getY()+b.getHeight()>screen.height)
                    throw new AssertionError("Inspection widget outside resized viewport");
            capture(mc,name+"-inspect-scaled.png");
            Destiny2Mod.LOGGER.info("[ClientSmoke] VERIFIED inspection rotation/reset and resized widget bounds: {}",name);
        }
        if (step == 30) {
            if(inspectGuiScale>=0){mc.options.guiScale().set(inspectGuiScale);mc.resizeDisplay();inspectGuiScale=-1;}
            mc.setScreen(null);
            mc.getSingleplayerServer().execute(() -> {
                var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                var data = player.getMainHandItem().get(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_PERK_DATA.get());
                if (data.masterworkTier() == 1 && data.masterworkProgress() == 7 && (!shotgun || data.trait1Selected() == 1)) {
                    verifiedRefits++;
                    Destiny2Mod.LOGGER.info("[ClientSmoke] VERIFIED refit: {} candidate={} tier={} overflow={}", name, data.trait1Selected(), data.masterworkTier(), data.masterworkProgress());
                } else Destiny2Mod.LOGGER.error("[ClientSmoke] FAILED refit {}", name);
            });
        }
        if (step == 35) capture(mc, name + "-first-person.png");
        if (step == 45) operator.aim(true);
        if (step == 65) capture(mc, name + "-aim.png");
        if (step >= 75 && step <= 105) {
            var result = operator.shoot();
            if (result == com.atlanticpho.destiny2mod.api.entity.ShootResult.SUCCESS) {
                Destiny2Mod.LOGGER.info("[ClientSmoke] {} shoot accepted", name);
            }
        }
        if (step == 108) {
            operator.aim(false);
            capture(mc, name + "-after-shoot.png");
        }
        if (step == 115) operator.reload();
        if (step == 135) capture(mc, name + "-reload.png");
        if (step == 185) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        if (step == 205) capture(mc, name + "-third-person.png");
        if (step == 215) mc.getSingleplayerServer().execute(() -> {
            var player = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
            var stack = player.getMainHandItem();
            var gun = IGun.getIGunOrNull(stack);
            if (gun == null || gun.getCurrentAmmoCount(stack) != com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack)) {
                Destiny2Mod.LOGGER.error("[ClientSmoke] FAILED: {} reload did not finish", name);
            } else {
                verifiedGuns++;
                Destiny2Mod.LOGGER.info("[ClientSmoke] VERIFIED: {} reloaded to full magazine", name);
            }
        });
        if(step==225){
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(org.lwjgl.glfw.GLFW.GLFW_KEY_G));
        }
        if(step==230) click(mc,"模组 / 催化剂");
        if(step==238) click(mc,"安装 备用弹匣");
        if(step==248 && shotgun) click(mc,"安装 Adept 射程");
        if(step==258) capture(mc,name+"-mods.png");
        if(step==265) click(mc,shotgun?"锻造台重塑":"催化剂");
        if(step==275) click(mc,shotgun?"重塑 枪管":"安装 Sweet Business 催化剂");
        if(step==285 && !shotgun) mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
            p.getMainHandItem().set(com.atlanticpho.destiny2mod.component.ModDataComponents.CATALYST_KILLS.get(),com.atlanticpho.destiny2mod.workshop.Catalyst.goal(p.getMainHandItem()));
            p.inventoryMenu.broadcastChanges();
        });
        if(step==295 && !shotgun) click(mc,"激活催化剂");
        if(step==305) capture(mc,name+(shotgun?"-reshape.png":"-catalyst.png"));
        if(step==315){
            mc.setScreen(null);
            if(!shotgun) verifyCatalystCamera(mc);
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());var stack=p.getMainHandItem();
                var rules=com.atlanticpho.destiny2mod.workshop.WorkshopRules.server;
                int expected=20000-rules.installCost()*(shotgun?2:1)-(shotgun?rules.partCost():0);
                boolean ok=com.atlanticpho.destiny2mod.workshop.Workshop.balance(p)==expected
                    && stack.get(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_PERK_DATA.get()).mods().size()==(shotgun?2:1)
                    && (shotgun || com.atlanticpho.destiny2mod.workshop.Catalyst.active(stack));
                if(ok){verifiedWorkshops++;Destiny2Mod.LOGGER.info("[ClientSmoke] VERIFIED workshop {} wallet={}",name,expected);}
                else Destiny2Mod.LOGGER.error("[ClientSmoke] FAILED workshop {}",name);
            });
        }

    }

    private static volatile boolean verifiedArmor;
    private static void armorStep(Minecraft mc,int step) {
        if(step==1) {
            mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                p.getInventory().clearContent();p.setGameMode(GameType.SURVIVAL);
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get(),com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN);
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values()) {
                    var stack=com.atlanticpho.destiny2mod.armor.ArmorItems.create(slot,5,com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,
                        com.atlanticpho.destiny2mod.armor.ArmorArchetype.GUNNER,100,new java.util.Random(slot.ordinal()));
                    if(slot.vanilla!=null)com.atlanticpho.destiny2mod.armor.ArmorEquipment.set(p,slot,stack);
                    else {
                        com.atlanticpho.destiny2mod.armor.ArmorEquipment.set(p,slot,ItemStack.EMPTY);
                        p.getInventory().setItem(slot==com.atlanticpho.destiny2mod.armor.ArmorSlot.GAUNTLET?9:10,stack);
                    }
                }
                p.getInventory().selected=0;p.inventoryMenu.broadcastFullState();com.atlanticpho.destiny2mod.armor.ArmorEvents.sync(p);
            });
        }
        if(step==20 || step==145)net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(org.lwjgl.glfw.GLFW.GLFW_KEY_G));
        if(step==30)quickMoveArmor(mc,com.atlanticpho.destiny2mod.armor.ArmorSlot.GAUNTLET);
        if(step==40)quickMoveArmor(mc,com.atlanticpho.destiny2mod.armor.ArmorSlot.CLASS_ITEM);
        if(step==52) {
            if(com.atlanticpho.destiny2mod.armor.ArmorEquipment.validEquipment(mc.player).size()!=5)throw new AssertionError("Client Curios equip sync");
            capture(mc,"armor-curios-five-slots.png");
        }
        if(step==55 || step==170)mc.player.closeContainer();
        if(step==65)net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(org.lwjgl.glfw.GLFW.GLFW_KEY_H));
        if(step==73)capture(mc,"armor-titan-overview.png");
        if(step==77)click(mc,"护手");
        if(step==84)capture(mc,"armor-titan-gauntlet-detail.png");
        if(step==88)mc.getSingleplayerServer().execute(()->{
            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
            var notice=com.atlanticpho.destiny2mod.network.ArmorRequestPacket.selectClass(p,2,true);
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.ArmorStatePacket(
                p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()),notice),p);
        });
        if(step==98) {
            if(mc.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN)
                throw new AssertionError("Equipped class switch escaped server guard");
            capture(mc,"armor-class-guard.png");click(mc,"完成");
        }
        if(step==105)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        if(step==125)capture(mc,"armor-titan-third-person.png");
        if(step==140)mc.options.setCameraType(CameraType.FIRST_PERSON);
        if(step==155)quickMoveArmor(mc,com.atlanticpho.destiny2mod.armor.ArmorSlot.GAUNTLET);
        if(step==165) {
            if(com.atlanticpho.destiny2mod.armor.ArmorEquipment.validEquipment(mc.player).size()!=4)throw new AssertionError("Client Curios removal sync");
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                verifiedArmor=com.atlanticpho.destiny2mod.armor.ArmorEquipment.stats(p).get(0)==120
                    && com.atlanticpho.destiny2mod.armor.ArmorEquipment.sets(p).getOrDefault("techsec",0)==4;
                Destiny2Mod.LOGGER.info("[ClientSmoke] VERIFIED armor native equip/remove and stats={}",verifiedArmor);
            });
        }
        if(step==190) {
            if(verifiedGuns==2 && verifiedRefits==2 && verifiedWorkshops==2 && verifiedArmor)
                Destiny2Mod.LOGGER.info("[ClientSmoke] COMPLETE: guns, workshop, Curios equip/remove, armor overview and class guard");
            else Destiny2Mod.LOGGER.error("[ClientSmoke] FAILED final verification");
            mc.stop();
        }
    }
    private static void quickMoveArmor(Minecraft mc,com.atlanticpho.destiny2mod.armor.ArmorSlot slot) {
        if(mc.screen==null || !mc.screen.getClass().getName().contains("Curios"))throw new AssertionError("G did not open native Curios");
        var item=ModRegistry.TECHSEC_ARMOR.get(slot).get();var menu=mc.player.containerMenu;
        for(int index=0;index<menu.slots.size();index++)if(menu.getSlot(index).getItem().is(item)) {
            mc.gameMode.handleInventoryMouseClick(menu.containerId,index,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,mc.player);return;
        }
        throw new AssertionError("Missing armor quick move candidate");
    }

    private static void click(Minecraft mc,String label){
        if(mc.screen==null)throw new AssertionError("Missing screen for "+label);
        mc.screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b && b.active && b.getMessage().getString().startsWith(label))
            .map(c->(net.minecraft.client.gui.components.Button)c).findFirst().orElseThrow(()->new AssertionError("Missing active button: "+label)).onPress();
    }
    private static void verifyCatalystCamera(Minecraft mc){
        var p=mc.player;var spin=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get();var last=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPIN_LAST_MS.get();
        long oldSpin=p.getData(spin),oldLast=p.getData(last);int oldHurt=p.hurtTime,oldDuration=p.hurtDuration;
        try{
            long full=(long)(com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(p.getMainHandItem()).orElseThrow().getSpinUp().getTime()*1000);
            p.setData(spin,full);p.setData(last,System.currentTimeMillis());p.hurtDuration=10;p.hurtTime=6;
            var pose=new com.mojang.blaze3d.vertex.PoseStack();
            if(!com.atlanticpho.destiny2mod.client.renderer.other.GunHurtBobTweak.onHurtBobTweak(p,pose,0))throw new AssertionError("Catalyst camera hook did not activate");
            float expected=Math.abs(net.minecraft.util.Mth.sin(.6f*.6f*.6f*.6f*(float)Math.PI)*14f
                *p.getMainHandItem().get(com.atlanticpho.destiny2mod.component.ModDataComponents.CATALYST_FLINCH.get())
                *mc.options.damageTiltStrength().get().floatValue()*(float)Math.PI/180);
            float angle=pose.last().pose().getNormalizedRotation(new org.joml.Quaternionf()).angle();
            if(Math.abs(expected-angle)>.001f)throw new AssertionError("Camera tilt does not match catalyst multiplier");
            Destiny2Mod.LOGGER.info("[ClientSmoke] VERIFIED catalyst camera tilt multiplier");
        }finally{p.setData(spin,oldSpin);p.setData(last,oldLast);p.hurtTime=oldHurt;p.hurtDuration=oldDuration;}
    }

    private static void verifyAnimationAmplitude() {
        var channel = new com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel(
            com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel.ChannelType.TRANSLATION);
        float[] shared = {2f, 4f, 6f};
        channel.content.keyframeTimeS = new float[]{0};
        channel.interpolator = new com.atlanticpho.destiny2mod.client.animation.interpolator.Interpolator() {
            public void compile(com.atlanticpho.destiny2mod.client.animation.AnimationChannelContent content) {}
            public float[] interpolate(int from, int to, float alpha) { return shared; }
            public com.atlanticpho.destiny2mod.client.animation.interpolator.Interpolator clone() { return this; }
        };
        channel.addListener(new com.atlanticpho.destiny2mod.client.animation.AnimationListener() {
            public void update(float[] value, boolean blend) {
                if (Math.abs(value[0] - 1.7f) > .001f || shared[0] != 2f) throw new AssertionError("recoil amplitude must not mutate shared interpolation data");
            }
            public float[] initialValue() { return new float[]{0,0,0}; }
            public com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel.ChannelType getType() { return channel.type; }
        });
        channel.amplitude = .85f;
        channel.update(0, true);
        Destiny2Mod.LOGGER.info("[ClientSmoke] VERIFIED animation amplitude without shared-data mutation");
    }

    private static void capture(Minecraft mc, String filename) {
        Screenshot.grab(mc.gameDirectory, filename, mc.getMainRenderTarget(),
            text -> Destiny2Mod.LOGGER.info("[ClientSmoke] screenshot {}", filename));
    }
}
