package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.menu.ArmoryService;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.client.skin.GunSkins;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.item.WeaponShaderService;
import org.lwjgl.glfw.GLFW;
import com.atlanticpho.destiny2mod.armor.ArmorWorkshop;
import com.atlanticpho.destiny2mod.armor.ArmorMod;
import com.atlanticpho.destiny2mod.armor.ArmorGrowth;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Inspection of an unequipped item never redirects operations to the currently worn piece. */
final class ArmorItemInspectScreen extends Screen implements GuardianMenuSession.Child {
    private final NativeItemTooltip details=new NativeItemTooltip();
    private final NativeItemTooltip plug=NativeItemTooltip.forInspection();
    private final boolean armor,equipped;
    @Override public Screen parent(){return parent;}
    private final Screen parent;
    private ItemStack stack;
    private final String source;
    private long revision;
    private int local(double value,int origin){return (int)Math.floor((value-origin)*3/theme.scale);}
    private final InspectionOrnament ornament=new InspectionOrnament();
    private boolean appearance,holding;
    private String previewId;
    private ItemStack colored;
    private long pressedAt;
    private String applied(){return stack.getOrDefault(ModDataComponents.GUN_SKIN.get(),"factory");}
    private void clearDye(){if(colored!=null)ornament.shader(applied());holding=false;previewId=null;colored=null;}
    private void setAppearance(boolean value){
        clearDye();ornament.close();dragging=false;plug.hide();
        appearance=value;
        details.appearance(value);
    }
    private boolean available(){
        return !armor&&details.panel()!=null&&details.panel().hasAppearance();
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(appearance&&(key==GLFW.GLFW_KEY_W||key==GLFW.GLFW_KEY_ESCAPE)){
            setAppearance(false);return true;
        }
        if(!appearance&&key==GLFW.GLFW_KEY_S&&available()){
            setAppearance(true);return true;
        }
        return super.keyPressed(key,scan,mods);
    }
    private void selectDye(String id,boolean apply){
        clearDye();
        if(id.equals(applied()))return;
        ornament.shader(id);
        previewId=id;colored=stack.copy();
        if(id.equals("factory"))colored.remove(ModDataComponents.GUN_SKIN.get());
        else colored.set(ModDataComponents.GUN_SKIN.get(),id);
        holding=apply;
        pressedAt=System.nanoTime();
    }
    private void tickDye(){
        if(colored==null||!holding)return;
        if(!minecraft.isWindowActive()){clearDye();return;}
        if(!previewId.equals("factory")){
            var display=TimelessAPI.getGunDisplay(colored).orElse(null);
            if(display==null||GunSkins.failed(colored,display.getBaseModelTexture(),display.getGeoLocation())){
                clearDye();return;
            }
            if(GunSkins.materialFor(colored,display.getBaseModelTexture(),display.getGeoLocation())==null)return;
        }
        // Same MC hold contract as the refit screen. Preview never mutates
        // the actual stack. Only the selected inventory source may commit.
        if(System.nanoTime()-pressedAt<GunShaderScreen.APPLY_HOLD_MILLIS*1_000_000L)return;
        var live=ArmoryClient.entry(source);
        if(live==null||!ArmoryService.matchesPerkSnapshot(live.stack(),stack)
                ||!applied().equals(live.stack().getOrDefault(ModDataComponents.GUN_SKIN.get(),"factory"))){
            clearDye();return;
        }
        holding=false;
        if(!ArmoryClient.shader(ShotContext.weaponId(stack),previewId,source))clearDye();
    }
    @Override public void tick(){
        ornament.tick();
        if(revision==ArmoryClient.revision()){tickDye();return;}
        revision=ArmoryClient.revision();
        if(armor)details.guardianStats(com.atlanticpho.destiny2mod.armor.ArmorEquipment.stats(minecraft.player));
        var row=ArmoryClient.entry(source);
        if(row==null||!ItemStack.isSameItem(stack,row.stack())||
                !(armor?ArmorWorkshop.identity(stack).equals(ArmorWorkshop.identity(row.stack())):
                com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack).equals(
                 com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(row.stack())))){
            onClose();return;
        }
        // Live perk telemetry is unrelated to the displayed selections.
        // Bind the card to the same permanent snapshot the server checks.
        if(!ArmoryService.matchesPerkSnapshot(row.stack(),stack)||
                !armor&&!applied().equals(row.stack().getOrDefault(ModDataComponents.GUN_SKIN.get(),"factory"))){
            clearDye();
            details.hide();
            ornament.close();
            stack=row.stack().copy();
        }else tickDye();
    }
    private InspectTheme theme;
    private float azimuth,elevation;
    private boolean dragging;
    @Override public boolean mouseClicked(double x,double y,int button){
        var live=ArmoryClient.entry(source);
        if(available()){
            int px=local(x,theme.ox),py=local(y,theme.oy);
            if(!appearance&&button==0&&details.panel().appearanceTab(px,py)){
                setAppearance(true);return true;
            }
            if(appearance){
                String skin=details.panel().ornamentAt(px,py);
                if(skin!=null&&button==1){
                    clearDye();
                    ornament.select(skin,GuiRenderResources.inspection());
                    ornament.shader(applied());
                    return true;
                }
                String id=details.panel().shaderAt(px,py);
                if(id!=null&&(button==0||button==1)){
                    if(live!=null&&WeaponShaderService.supports(stack)&&ArmoryClient.ready()){
                        if(button==1&&id.equals(previewId))clearDye();
                        else selectDye(id,button==0);
                    }
                    return true;
                }
            }
        }
        if(button==0&&!armor&&!appearance&&live!=null&&ArmoryService.matchesPerkSnapshot(live.stack(),stack)
                &&!ShotContext.weaponId(stack).isEmpty()&&ShotContext.weaponId(stack).equals(ShotContext.weaponId(live.stack()))
                &&com.atlanticpho.destiny2mod.workshop.WeaponMods.hasGeneralSlot(live.stack())
                &&details.panel()!=null&&details.panel().weaponModAt(local(x,theme.ox),local(y,theme.oy))){
            minecraft.setScreen(new WeaponWorkshopScreen(this,live.stack()));return true;
        }
        if(button==0&&armor&&equipped&&stack.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece piece){
            int socket=details.armorSocket(local(x,theme.ox),local(y,theme.oy));
            if(socket>=0&&ItemStack.isSameItemSameComponents(stack,com.atlanticpho.destiny2mod.armor.ArmorEquipment.get(minecraft.player,piece.armorSlot()))){
                if(socket<ArmorMod.COUNT)minecraft.setScreen(new ArmorModsScreen(this,piece.armorSlot(),socket));
                else minecraft.setScreen(new ArmorWorkshopScreen(this,piece.armorSlot().ordinal(),
                        socket==ArmorMod.COUNT?ArmorGrowth.UPGRADE:ArmorGrowth.SWAP));
                return true;
            }
        }
        if(!appearance&&button==0&&live!=null&&ArmoryService.matchesPerkSnapshot(live.stack(),stack)&&details.choose(local(x,theme.ox),local(y,theme.oy),source))return true;
        var region=GuiRenderResources.inspection();
        if(button==0&&x>=theme.x(region.orbitLeft())&&x<theme.x(region.x1())&&y>=theme.y(region.y0())&&y<theme.y(region.y1())){
            dragging=true;
            return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        if(button==0&&holding){clearDye();return true;}
        if(button==0&&dragging){dragging=false;return true;}
        return super.mouseReleased(x,y,button);
    }
    private void checkHeldCell(double x,double y){
        if(holding&&(details.panel()==null||!previewId.equals(details.panel().shaderAt(local(x,theme.ox),local(y,theme.oy)))))clearDye();
    }
    @Override public void mouseMoved(double x,double y){
        checkHeldCell(x,y);
        super.mouseMoved(x,y);
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        checkHeldCell(x,y);
        if(!dragging||button!=0)return super.mouseDragged(x,y,button,dx,dy);
        azimuth=(float)Math.IEEEremainder(azimuth+dx*Math.PI/(320*theme.scale),Math.TAU);
        elevation=Math.clamp((float)(elevation+dy*Math.PI/(360*theme.scale)),-(float)Math.PI/2,(float)Math.PI/2);
        return true;
    }
    private final NativeCharacterScene.ItemPreview preview=new NativeCharacterScene.ItemPreview();
    ArmorItemInspectScreen(Screen parent,ItemStack stack,boolean equipped,String source){
        super(stack.getHoverName());
        this.source=source;revision=ArmoryClient.revision();
        this.equipped=equipped;this.parent=parent;this.stack=stack.copy();
        armor=stack.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece;}
    @Override protected void init(){
        NativeSubclassScene.prepareViewport();
        if(armor)details.guardianStats(com.atlanticpho.destiny2mod.armor.ArmorEquipment.stats(minecraft.player));
        if(armor)com.atlanticpho.destiny2mod.client.render.armor.ArmorArtAssets.prepareDisplay(
                com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer.art(minecraft.player,stack));
        if(!armor)ornament.prepareChoices(InspectTheme.gearKey(stack),GuiRenderResources.inspection());
        theme=new InspectTheme(width,height);}
    @Override public void removed(){ornament.releaseChoices();ornament.close();clearDye();dragging=false;preview.close();super.removed();}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){}
    @Override public void render(GuiGraphics g,int x,int y,float dt){
        NativeCharacterOptions.drawBackdrop(g,width,height);
        if(armor){
            var layout=GuiRenderResources.inspection();
            theme.push(g);
            preview.draw(g,stack,layout,azimuth,elevation);
            theme.pop(g);
        }else if(com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack)!=null){
            checkHeldCell(x,y);
            theme.previewDetail(g,colored==null?stack:colored,azimuth,elevation,ornament);
        }
        if(appearance)details.shaderSelection(applied(),ArmoryClient.ready()&&WeaponShaderService.supports(stack)
                &&ArmoryClient.entry(source)!=null);
        details.inspect(g,theme,stack,equipped,local(x,theme.ox),local(y,theme.oy));
        if(armor)plug.renderPlug(g,theme,width,height,x,y,details.armorPlug(local(x,theme.ox),local(y,theme.oy)));
        else plug.renderWeaponSocket(g,theme,width,height,x,y,details,
                holding?(System.nanoTime()-pressedAt)/(GunShaderScreen.APPLY_HOLD_MILLIS*1_000_000f):0f);
        super.render(g,x,y,dt);
    }
}
