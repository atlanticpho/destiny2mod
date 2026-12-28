package com.atlanticpho.destiny2mod.client;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.gui.GuardianSkillScreen.Choice;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class AbilityClient {
    public static final ResourceLocation SWORD_GUARD_ICON=ResourceLocation.parse("destiny2mod:textures/gui/inspect/icons/ability/sword_guard.png");
    public static long effigyGuardHudFrames;
    public static final KeyMapping KEY=new KeyMapping("key.destiny2mod.class_ability",GLFW.GLFW_KEY_V,"key.categories.destiny2mod");
    public static final KeyMapping GRENADE=new KeyMapping("key.destiny2mod.grenade",GLFW.GLFW_KEY_Z,"key.categories.destiny2mod");
    public static final KeyMapping MELEE=new KeyMapping("key.destiny2mod.charged_melee",GLFW.GLFW_KEY_C,"key.categories.destiny2mod");
    private static net.minecraft.client.player.LocalPlayer lanceOwner;
    public static void lance(boolean held){lanceOwner=held?Minecraft.getInstance().player:null;}
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void lanceAttack(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event){
        var mc=Minecraft.getInstance();
        if(lanceOwner==null||mc.player!=lanceOwner||mc.screen!=null||!event.isAttack())return;
        event.setSwingHand(false);event.setCanceled(true);
        NetworkHandler.sendToServer(new AbilityRequestPacket(StasisActions.LANCE_THROW));
    }
    private static VoidChargeState charge=VoidChargeState.IDLE;
    private static ArcAbilityStatePacket arc;
    public static void receive(VoidChargeState packet){charge=packet;}
    public static VoidChargeState voidCharge(){return charge;}
    private static AbilityStatePacket state;
    private static final MeleeInput meleeInput=new MeleeInput();
    public static final KeyMapping FINISHER=new KeyMapping("key.destiny2mod.finisher",GLFW.GLFW_KEY_Y,"key.categories.destiny2mod");
    private static net.minecraft.client.player.LocalPlayer grenadeHolder;
    private static boolean thunderHeld;
    private static net.minecraft.client.player.LocalPlayer strikeHolder;
    public static void receive(ArcAbilityStatePacket packet){arc=packet;}
    public static int grenadeStyle(){return arc==null?0:arc.grenadeType();}
    private static boolean siphonReady(){
        return arc!=null&&arc.charged()&&VoidPassives.siphonEquipped(GuardianSkillClient.elementalLoadout);
    }
    public static boolean arcBusy(){var p=Minecraft.getInstance().player;return (p!=null&&SuperClient.active(p))||(arc!=null&&arc.busy()>0);}
    public static void receive(AbilityStatePacket packet){state=packet;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();boolean arcBranch=GuardianSkillClient.element()==GuardianElement.ARC,snare=snareAvailable(),imported=nativeMeleeAvailable();
        var roaming=mc.player==null?null:NativeRoamingSuperClient.state(mc.player);
        var loadout=GuardianSkillClient.elementalLoadout;
        boolean relic=com.atlanticpho.destiny2mod.client.render.VoidAspectView.ownsEquipment(mc.player);
        boolean holdable=!relic&&(VoidGrenadeCharge.equipped(loadout)||SolarPassives.canConsume(loadout)||StasisActions.canHold(loadout))&&roaming==null;
        if(strikeHolder!=mc.player)strikeHolder=null;
        if(strikeHolder!=null){
            var selected=imported?selectedMelee():null;
            boolean cancel=selected==null||selected.inventoryHash()!=StasisActions.SHIVER
                ||mc.screen!=null||relic||roaming!=null||!strikeHolder.isAlive();
            if(cancel||!MELEE.isDown()){
                NetworkHandler.sendToServer(new AbilityRequestPacket(cancel?StasisActions.STRIKE_CANCEL:StasisActions.STRIKE_RELEASE));
                strikeHolder=null;
            }
        }
        if(lanceOwner!=mc.player)lanceOwner=null;
        if(grenadeHolder!=mc.player)grenadeHolder=null;
        if(grenadeHolder!=null&&(!holdable||mc.screen!=null||!GRENADE.isDown())){
            NetworkHandler.sendToServer(new AbilityRequestPacket(holdable&&mc.screen==null?VoidGrenadeCharge.RELEASE:VoidGrenadeCharge.CANCEL));
            grenadeHolder=null;
        }
        if(relic){
            // The MC sword layout maps light/heavy to attack/use. Block (13)
            // has no attack row on 80C35A30 and cannot spend a melee charge.
            while(KEY.consumeClick()){}while(GRENADE.consumeClick()){}while(FINISHER.consumeClick()){}while(MELEE.consumeClick()){}
            meleeInput.update(false,false,false);
            if(thunderHeld){NetworkHandler.sendToServer(new AbilityRequestPacket(8));thunderHeld=false;}
            return;
        }
        while(FINISHER.consumeClick())if(mc.player!=null&&mc.screen==null&&roaming==null&&(GuardianSkillClient.element()==GuardianElement.VOID||GuardianSkillClient.element()==GuardianElement.ARC))
            NetworkHandler.sendToServer(new AbilityRequestPacket(VoidFinisher.REQUEST));
        if(roaming!=null&&(roaming.consumesWeapons()||roaming.behaviour().equals("song_of_flame"))){
            while(KEY.consumeClick()){} // Class inputs do not accidentally open a second cast.
            while(GRENADE.consumeClick())if(mc.screen==null)NetworkHandler.sendToServer(new AbilityRequestPacket(1));
            boolean click=false;while(MELEE.consumeClick())click=true;
            if(meleeInput.update(MELEE.isDown(),click,mc.screen==null)!=MeleeInput.NONE)NetworkHandler.sendToServer(new AbilityRequestPacket(2));
            return;
        }
        var grenade=selectedGrenade();var grenadeProfile=grenade==null?null:NativeGrenadeGameplay.profile(grenade.inventoryHash());
        boolean grenadePreview=grenade!=null&&grenadeProfile==null&&!grenade.runtimeAvailable();
        boolean grenadeAvailable=arcBranch||grenadeProfile!=null||grenadePreview;
        boolean dodge=mc.player!=null&&mc.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER;
        var selectedClass=selectedClass();boolean nativeClass=selectedClass!=null&&selectedClass.entry()!=null;
        boolean classPreview=!arcBranch&&nativeClass&&NativeClassGameplay.profile(selectedClass.entry().inventoryHash())==null;
        boolean allowed=mc.player!=null&&(arcBranch||snare||dodge||imported||grenadeAvailable||nativeClass)&&!(mc.player.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity)&&mc.screen==null&&state!=null&&state.available();
        boolean meleeAllowed=allowed&&(arcBranch||snare||imported);
        while(KEY.consumeClick())if(allowed&&(arcBranch||dodge||nativeClass)&&(classPreview||state.cooldown()==0)&&!arcBusy()){
            if(!nativeClass&&(state.thruster()||dodge))NetworkHandler.sendToServer(new ThrusterRequestPacket((mc.options.keyUp.isDown()?1:0)-(mc.options.keyDown.isDown()?1:0),(mc.options.keyLeft.isDown()?1:0)-(mc.options.keyRight.isDown()?1:0)));
            else NetworkHandler.sendToServer(new AbilityRequestPacket(0));
        }
        while(GRENADE.consumeClick())if(allowed&&grenadeAvailable&&(grenadePreview||arc!=null&&arc.grenade()==0)&&!arcBusy()&&grenadeHolder==null){
            if(holdable&&GRENADE.isDown()){
                grenadeHolder=mc.player;
                NetworkHandler.sendToServer(new AbilityRequestPacket(VoidGrenadeCharge.START));
            }else NetworkHandler.sendToServer(new AbilityRequestPacket(1));
        }
        boolean clicked=false;while(MELEE.consumeClick())clicked=true;
        if((com.atlanticpho.destiny2mod.client.input.SourceSwordInput.holding()
                ||com.atlanticpho.destiny2mod.client.input.SourceEffigyOrbInput.holding())&&!SuperClient.active(mc.player)) {
            if(thunderHeld){NetworkHandler.sendToServer(new AbilityRequestPacket(8));thunderHeld=false;}
            meleeInput.update(false,false,false);
            // SwordInput polls the held C binding as guard. Never dispatch the
            // class melee ability or a heavy attack from this sword-only branch.
            return;
        }
        if(thunderHeld&&(!MELEE.isDown()||!meleeAllowed)){
            if(mc.player!=null)NetworkHandler.sendToServer(new AbilityRequestPacket(8));thunderHeld=false;
        }
        int gesture=meleeInput.update(MELEE.isDown(),clicked,meleeAllowed);
        if(gesture==MeleeInput.NONE)return;
        // An active super owns C even when the configured ordinary melee is imported.
        if(SuperClient.active(mc.player)){NetworkHandler.sendToServer(new AbilityRequestPacket(2));return;}
        if(imported){
            var selected=selectedMelee();
            if(selected!=null && !arcBusy()){
                boolean ready=arc!=null&&(arc.melee()==0||siphonReady());
                int slot=selected.requestSlot(gesture,ready);
                if(slot==MeleeInput.HOLD&&gesture==MeleeInput.HOLD&&selected.inventoryHash()==StasisActions.SHIVER){
                    NetworkHandler.sendToServer(new AbilityRequestPacket(StasisActions.STRIKE_HOLD));
                    strikeHolder=mc.player;
                }else if(slot!=MeleeInput.NONE)NetworkHandler.sendToServer(new AbilityRequestPacket(slot));
            }
            return;
        }
        if(snare){if(arc!=null&&arc.melee()==0&&!arcBusy())NetworkHandler.sendToServer(new AbilityRequestPacket(2));return;}
        if(arc!=null&&titan()&&arc.meleeType()==1&&gesture==MeleeInput.HOLD&&!arcBusy()&&arc.melee()==0){NetworkHandler.sendToServer(new AbilityRequestPacket(7));thunderHeld=true;}
        else if(!arcBusy()&&(gesture==MeleeInput.TAP||arc!=null&&arc.melee()==0))NetworkHandler.sendToServer(new AbilityRequestPacket(gesture));
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){charge=VoidChargeState.IDLE;grenadeHolder=null;hudSkills=null;state=null;arc=null;thunderHeld=false;meleeInput.update(false,false,false);}
    @SubscribeEvent public static void hud(RenderGuiEvent.Post e){
        if(com.atlanticpho.destiny2mod.client.ghost.GhostOverlay.visible())return;
        var mc=Minecraft.getInstance();if(mc.player==null||mc.player.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity||mc.player.isSpectator()||mc.options.hideGui||mc.screen!=null||state==null||!state.available())return;
        var kind=mc.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get());
        var element=GuardianSkillClient.element();
        var selection=GuardianSkillClient.loadout;
        if(GuardianSkillClient.elementalLoadout==null||selection==null||selection.guardianClass()!=kind.ordinal())return;
        var superChoice=GuardianSkillIcons.selectedChoice(kind,element,0,selection.superType());
        var style=GuardianElementStyle.of(superChoice!=null&&superChoice.hudElement()!=null?superChoice.hudElement():element);
        var graphics=e.getGuiGraphics();
        com.atlanticpho.destiny2mod.client.gui.CombatHudLayout.push(graphics);
        if(hudSkills==null||!hudSkills.matches(kind,element,selection))hudSkills=HudSkills.resolve(kind,element,selection);
        int remaining=SuperClient.remaining(mc.player);
        var roaming=NativeRoamingSuperClient.state(mc.player);
        boolean arcBranch=element==GuardianElement.ARC;
        float energy=SuperClient.charge()/(float)FistsRules.CHARGE;
        if(roaming!=null&&roaming.maximum()>0)energy=roaming.remaining()/(float)roaming.maximum();
        else if(arcBranch&&remaining>0){
            int duration=switch(SuperClient.selection()){case 0->FistsRules.DURATION;case 1->ThundercrashRules.DURATION;default->ArcClassAbilities.DURATION;};
            energy=remaining/(float)duration;
        }
        boolean superReady=hudSkills.superAvailable()&&(remaining>0||roaming!=null||SuperClient.charge()>=FistsRules.CHARGE);
        graphics.fill(24,-6,210,-3,0x88364047);
        if(hudSkills.superAvailable())graphics.fill(24,-6,24+Math.round(186*Math.clamp(energy,0,1)),-3,superReady?0xffffd866:style.color());
        graphics.pose().pushPose();
        graphics.pose().translate(10,9,0);
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(45));
        graphics.fill(-10,-10,10,10,superReady?0xffd5b54f:0xcc384853);
        graphics.renderOutline(-10,-10,20,20,style.color());
        graphics.pose().popPose();
        if(superChoice==null)style.drawIcon(graphics,1,0,18);
        else{
            skillIcon(graphics,superChoice,1,0,18);
            if(superChoice.hudElement()==null)style.drawIcon(graphics,10,-15,10);
        }
        graphics.drawString(mc.font,SuperClient.SUPER.getTranslatedKeyMessage(),7,25,superReady?0xffffdf71:0xffaeb8c2,false);

        int grenadeCooldown=arc==null?0:arc.grenade();
        int meleeCooldown=arc==null?0:arc.melee();
        int grenadeMaximum=hudSkills.grenadeCooldown();
        if(grenadeMaximum==0&&arcBranch&&arc!=null)grenadeMaximum=ArcLoadout.Grenade.of(arc.grenadeType()).cooldown;
        var branchStyle=GuardianElementStyle.of(element);
        slot(graphics,26,0,GuardianSkillIcons.selectedChoice(kind,element,4,selection.grenade()),GRENADE,grenadeCooldown,
                grenadeMaximum,arc!=null&&grenadeMaximum>0&&grenadeCooldown==0,branchStyle.color());
        if(arcBranch&&arc!=null&&arc.grenadeType()==ArcLoadout.Grenade.LIGHTNING.ordinal()
                &&GuardianSkillClient.elementalLoadout.aspects().contains(ArcPassives.TOUCH)){
            graphics.fill(26,21,36,23,grenadeCooldown==0?style.color():0xff665675);
            graphics.fill(38,21,48,23,!charge.spareCharging()&&grenadeCooldown==0?style.color():0xff665675);
        }
        if(VoidGrenadeCharge.equipped(GuardianSkillClient.elementalLoadout)){
            boolean titan=kind==GuardianClass.TITAN;
            if(!titan&&arc!=null){
                graphics.fill(26,21,36,23,grenadeCooldown==0?0xffeadcff:0xff665675);
                graphics.fill(38,21,48,23,!charge.spareCharging()&&grenadeCooldown==0?0xffeadcff:0xff665675);
            }
            int amount=charge.progress();
            if(amount!=0&&(amount<0)==titan){
                int tint=amount==100?0xffffdf71:0xffddbcff;
                skillIcon(graphics,GuardianSkillIcons.aspect(titan?VoidGrenadeCharge.SHIELD:VoidGrenadeCharge.CHAOS),22,-31,17);
                graphics.fill(43,-25,127,-20,0xc81e192f);
                graphics.fill(43,-25,43+Math.round(.84f*Math.abs(amount)),-20,tint);
                graphics.drawString(mc.font,Math.abs(amount)+"%",132,-26,tint,true);
                if(titan||amount==100){
                    var hint=net.minecraft.network.chat.Component.translatable(titan?
                        "message.destiny2mod.void_guard":"message.destiny2mod.void_charged");
                    graphics.pose().pushPose();
                    graphics.pose().translate(164,-30,0);
                    graphics.pose().scale(1.5f,1.5f,1);
                    graphics.fill(-3,-2,mc.font.width(hint)+3,10,0xb31e192f);
                    graphics.drawString(mc.font,hint,0,0,tint,true);
                    graphics.pose().popPose();
                }
            }
        }
        if(element==GuardianElement.VOID&&remaining==0&&!arcBusy()&&mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit
            &&hit.getEntity() instanceof net.minecraft.world.entity.Mob mob&&mob instanceof net.minecraft.world.entity.monster.Enemy
            &&!mc.player.isAlliedTo(mob)&&VoidFinisher.withinThreshold(mob)&&mc.player.getEyePosition().distanceToSqr(hit.getLocation())<=9)
        {
            var hint=net.minecraft.network.chat.Component.literal("[").append(FINISHER.getTranslatedKeyMessage())
                .append("] ").append(net.minecraft.network.chat.Component.translatable("key.destiny2mod.finisher"));
            graphics.pose().pushPose();
            graphics.pose().translate(0,-50,0);graphics.pose().scale(1.5f,1.5f,1);
            graphics.fill(-3,-2,mc.font.width(hint)+3,10,0xb31e192f);
            graphics.drawString(mc.font,hint,0,0,0xffedd8ff,true);
            graphics.pose().popPose();
        }
        var guard=swordGuardIcon(mc.player);
        if(guard!=null)guardSlot(graphics,mc);
        else{
            var melee=arcBranch&&arc!=null?ArcLoadout.Melee.of(arc.meleeType()):null;
            boolean sprintMelee=kind==GuardianClass.TITAN&&melee!=null&&melee!=ArcLoadout.Melee.THUNDERCLAP;
            int maximum=hudSkills.meleeCooldown();
            boolean meleeReady=arc!=null&&maximum>0&&meleeCooldown==0&&(!sprintMelee||arc.charged()||hudSkills.nativeMelee());
            if(siphonReady())slot(graphics,54,0,GuardianSkillIcons.aspect(VoidPassives.SIPHON),MELEE,0,maximum,true,branchStyle.color());
            else slot(graphics,54,0,GuardianSkillIcons.selectedChoice(kind,element,3,selection.melee()),MELEE,meleeCooldown,maximum,meleeReady,branchStyle.color());
            if(sprintMelee&&remaining==0&&arc.busy()==0&&meleeCooldown==0){
                int progress=Math.clamp(arc.sprintTicks(),0,ArcAbilityRules.SPRINT_TICKS);
                graphics.fill(54,21,76,23,0xff25343e);
                graphics.fill(54,21,54+Math.round(22f*progress/ArcAbilityRules.SPRINT_TICKS),23,style.color());
                String key=MELEE.getTranslatedKeyMessage().getString();
                String hint=melee==ArcLoadout.Melee.BALLISTIC?(arc.charged()?"猛击就绪 · 按 "+key:"冲刺后或在空中按 "+key)
                        :progress>=ArcAbilityRules.SPRINT_TICKS?"蓄势就绪 · 按 "+key
                        :progress>0?"奔跑蓄势 "+Math.round(100f*progress/ArcAbilityRules.SPRINT_TICKS)+"%":"持续奔跑 1.5 秒蓄势";
                graphics.drawString(mc.font,hint,0,-19,progress>=ArcAbilityRules.SPRINT_TICKS?style.color():0xffc2cbd4,false);
            }
        }
        boolean dive=TrappersAmbush.equipped(GuardianSkillClient.elementalLoadout)
                &&com.atlanticpho.destiny2mod.armor.GuardianMovementEvents.canAirJump(mc.player);
        slot(graphics,82,0,dive?GuardianSkillIcons.aspect(TrappersAmbush.INVENTORY):GuardianSkillIcons.selectedChoice(kind,element,1,selection.classAbility()),
                dive?NativeIcarusDashClient.KEY:KEY,state.cooldown(),
                hudSkills.classCooldown(),hudSkills.classCooldown()>0&&state.cooldown()==0,branchStyle.color());
        if(arcBranch&&NativeStormsEdgeClient.remaining()>0){
            graphics.drawString(mc.font,"风暴边缘 · 剩余 "+NativeStormsEdgeClient.throwsRemaining()+" 次 · "+((NativeStormsEdgeClient.remaining()+19)/20)+" 秒",
                    0,-32,NativeStormsEdgeClient.ready()?0xffffdf71:0xffc2cbd4,false);
        }
        if(arcBranch&&remaining>0&&roaming==null){
            String hint=switch(SuperClient.selection()){
                case 0->"浩劫之拳  左键肩撞 / 右键跃起砸地";
                case 1->"雷霆冲击  移动视角控制飞行方向";
                case 2->"电弧法杖  左键挥击 / 右键防御 / 双键重击 / 空中左键下劈";
                case 3->"雷霆万钧  按住左键释放电弧";
                default->"";
            };
            if(!hint.isEmpty())graphics.drawString(mc.font,hint,0,-19,0xffffdf71,false);
        }
        com.atlanticpho.destiny2mod.client.gui.CombatHudLayout.pop(graphics);
    }
    public static void icon(net.minecraft.client.gui.GuiGraphics g,String name,int x,int y,int size){
        var sprite=GuardianSkillIcons.sprite(name);
        if(sprite!=null){
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            var background = GuardianSkillIcons.background(name);
            if(background!=null)g.blitSprite(background,x,y,size,size);
            g.blitSprite(sprite,x,y,size,size);
            RenderSystem.disableBlend();
        }
    }
    public static void skillIcon(net.minecraft.client.gui.GuiGraphics graphics,Choice choice,int x,int y,int size){
        if(choice==null)return;
        var sprite=GuardianSkillIcons.sprite(choice.icon());
        if(sprite!=null){
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            var background = GuardianSkillIcons.background(choice.icon());
            if(background!=null)graphics.blitSprite(background,x,y,size,size);
            graphics.blitSprite(sprite,x,y,size,size);
            RenderSystem.disableBlend();
        }
        else drawSkillName(graphics,choice.title(),x,y,size);
        if(choice.hudElement()!=null){
            var style=GuardianElementStyle.of(choice.hudElement());
            int mark=Math.max(6,size/3);
            graphics.fill(x,y,x+mark,y+mark,0xe3202830);
            style.drawIcon(graphics,x,y,mark);
        }
    }
    private static void drawSkillName(net.minecraft.client.gui.GuiGraphics graphics,String name,int x,int y,int size){
        var font=Minecraft.getInstance().font;
        if(name.isEmpty())return;
        int width=font.width(name);
        float scale=Math.min((float)size/width,(float)size/font.lineHeight);
        graphics.pose().pushPose();
        graphics.pose().translate(x+size*.5f,y+size*.5f,0);
        graphics.pose().scale(scale,scale,1);
        graphics.drawString(font,name,-width/2,-font.lineHeight/2,0xffedf2f1,false);
        graphics.pose().popPose();
    }
    private static void guardSlot(net.minecraft.client.gui.GuiGraphics g,Minecraft mc){
        boolean effigy=mc.player.getMainHandItem().getItem() instanceof com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem;

        float fraction=effigy?com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.energyFraction(mc.player.getMainHandItem())
            :com.atlanticpho.destiny2mod.client.input.SourceSwordInput.energyFraction(mc.player,mc.player.getMainHandItem());
        g.fill(53,-1,77,23,fraction>0?0xffa5dceb:0xff87919a);g.fill(54,0,76,22,0xb92d4653);
        icon(g,"sword_guard",55,1,20);
        g.fill(54,0,76,Math.round(22*(1-fraction)),0xbb111923);
        var swordState=com.atlanticpho.destiny2mod.client.input.SourceSwordInput.state(mc.player);
        if(effigy?com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.guardVisual(mc.player)
            :swordState!=null&&swordState.guarding())g.fill(54,21,76,23,0xff8ed9ff);
        g.drawString(mc.font,MELEE.getTranslatedKeyMessage(),61,25,0xffd7edf3,false);
    }
    /** Dedicated sword skill icon; never use a weapon guard perk icon in this slot. */
    public static ResourceLocation swordGuardIcon(net.minecraft.world.entity.LivingEntity player){
        if(player==null||SuperClient.active(player))return null;
        var stack=player.getMainHandItem();
        var profile=com.atlanticpho.destiny2mod.combat.SourceSwordCombat.profile(stack);
        if(!(stack.getItem() instanceof com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem)
            &&(profile==null||profile.guard==null))return null;
        return GuardianSkillIcons.texture("sword_guard");
    }
    private static HudSkills hudSkills;
    private record HudSkills(GuardianClass kind,GuardianElement element,SkillLoadoutPacket selection,
                             boolean superAvailable,int classCooldown,int meleeCooldown,int grenadeCooldown,boolean nativeMelee){
        boolean matches(GuardianClass kind,GuardianElement element,SkillLoadoutPacket selection){
            return this.kind==kind&&this.element==element&&this.selection.equals(selection);
        }
        static HudSkills resolve(GuardianClass kind,GuardianElement element,SkillLoadoutPacket selection){
            if(element.previewOnly())return new HudSkills(kind,element,selection,false,0,0,0,false);
            var superEntry=NativeSuperAnimations.selected(kind,element,selection.superType());
            var classEntry=selected(NativeClassAnimations.options(kind,element),selection.classAbility());
            var meleeEntry=selected(NativeMeleeAnimations.options(kind,element),selection.melee());
            var grenadeEntry=selected(NativeGrenadeAnimations.options(kind,element),selection.grenade());
            var classProfile=classEntry==null||classEntry.entry()==null?null:NativeClassGameplay.profile(classEntry.entry().inventoryHash());
            var meleeProfile=meleeEntry==null?null:NativeMeleeGameplay.profile(meleeEntry.inventoryHash());
            var grenadeProfile=grenadeEntry==null?null:NativeGrenadeGameplay.profile(grenadeEntry.inventoryHash());
            boolean arc=element==GuardianElement.ARC;
            boolean superAvailable=superEntry==null?arc:NativeSuperGameplay.profile(superEntry.inventoryHash())!=null
                    ||NativeRoamingSupers.profile(superEntry.inventoryHash())!=null;
            int classCooldown=classProfile==null?0:classProfile.cooldownTicks();
            if(arc&&classCooldown==0)classCooldown=switch(kind){
                case TITAN->selection.classAbility()==2?ArcMobilityRules.THRUST_COOLDOWN:AbilityRules.COOLDOWN;
                case WARLOCK->900;
                case HUNTER->selection.classAbility()==1?440:360;
            };
            else if(kind==GuardianClass.HUNTER&&(classEntry==null||classEntry.entry()==null))
                classCooldown=selection.classAbility()==1?440:360;
            int meleeCooldown=meleeProfile==null?0:meleeProfile.cooldownTicks();
            if(arc&&meleeCooldown==0)meleeCooldown=ArcAbilityRules.MELEE_COOLDOWN;
            else if(kind==GuardianClass.HUNTER&&element==GuardianElement.VOID&&meleeEntry==null)meleeCooldown=VoidHunterAbilities.COOLDOWN;
            return new HudSkills(kind,element,selection,superAvailable,classCooldown,meleeCooldown,
                    grenadeProfile==null?0:grenadeProfile.cooldownTicks(),meleeProfile!=null);
        }
    }
    private static boolean titan(){return Minecraft.getInstance().player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN;}
    private static boolean snareAvailable(){var p=Minecraft.getInstance().player;return p!=null&&GuardianSkillClient.element()==GuardianElement.VOID&&p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER;}
    private static boolean nativeMeleeAvailable(){var p=Minecraft.getInstance().player;return p!=null&&NativeMeleeAnimations.available(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()),GuardianSkillClient.element());}
    private static <T>T selected(java.util.List<T> options,int choice){return options.isEmpty()?null:options.get(Math.clamp(choice,0,options.size()-1));}
    private static GuardianSkillDefinitions.Entry selectedGrenade(){
        var p=Minecraft.getInstance().player;if(p==null)return null;
        return selected(NativeGrenadeAnimations.options(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()),GuardianSkillClient.element()),GuardianSkillClient.loadout==null?0:GuardianSkillClient.loadout.grenade());
    }
    private static NativeMeleeAnimations.Entry selectedMelee(){
        var p=Minecraft.getInstance().player;if(p==null)return null;
        return selected(NativeMeleeAnimations.options(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()),GuardianSkillClient.element()),GuardianSkillClient.loadout==null?0:GuardianSkillClient.loadout.melee());
    }
    private static NativeClassAnimations.Option selectedClass(){
        var p=Minecraft.getInstance().player;if(p==null)return null;
        return selected(NativeClassAnimations.options(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()),GuardianSkillClient.element()),GuardianSkillClient.loadout==null?0:GuardianSkillClient.loadout.classAbility());
    }

    private static void slot(net.minecraft.client.gui.GuiGraphics g,int x,int y,Choice choice,KeyMapping key,int cooldown,int max,boolean ready,int accent){
        if(choice!=null&&choice.hudElement()!=null)accent=GuardianElementStyle.of(choice.hudElement()).color();
        g.fill(x-1,y-1,x+23,y+23,ready?accent:0xff87919a);
        g.fill(x,y,x+22,y+22,0xee202830);
        g.fill(x,y,x+22,y+22,(ready?0x50000000:0x24000000)|(accent&0xffffff));
        skillIcon(g,choice,x+1,y+1,20);
        if(max>0)g.fill(x,y,x+22,y+Math.round(22*Math.clamp(cooldown/(float)max,0,1)),0xbb111923);
        var font=Minecraft.getInstance().font;
        if(max>0&&cooldown>0){String s=""+((cooldown+19)/20);g.drawString(font,s,x+11-font.width(s)/2,y+7,0xffffffff,false);}
        g.drawString(font,key.getTranslatedKeyMessage(),x+7,y+25,ready?0xffd7edf3:0xffa4afb9,false);
    }
}
