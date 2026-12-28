package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.config.client.RenderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;

/** D2 bottom-left gun/ability strip; every number is read from actual inventory. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class GunHud {
    private static void sourceIcon(GuiGraphics graphics, NativeWeaponHudIcons.Icon icon,
                                   int x, int y, int rowHeight, boolean active) {
        float scale = Math.min(32f/icon.width(), (active ? 19f : 13f)/icon.height());
        graphics.pose().pushPose();
        graphics.pose().translate(x+4+(32-icon.width()*scale)*.5f,
                y+(rowHeight-icon.height()*scale)*.5f, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.blitSprite(icon.sprite(), 0, 0, icon.width(), icon.height());
        graphics.pose().popPose();
    }
    // Atlas identifiers only. Minecraft owns the sprites across resource reloads.
    private static ResourceLocation combat(String name) {
        return ResourceLocation.fromNamespaceAndPath("destiny2mod", "combat/" + name);
    }
    private static final ResourceLocation SUNSHOT_HUD = combat("sunshot_hud");
    private static final ResourceLocation SWEETBUSINESS_HUD = combat("sweetbusiness_hud");
    private static final ResourceLocation AUTO_RIFLE = combat("auto_rifle");
    private static final ResourceLocation PULSE_RIFLE = combat("pulse_rifle");
    private static final ResourceLocation SCOUT_RIFLE = combat("scout_rifle");
    private static final ResourceLocation HAND_CANNON = combat("hand_cannon");
    private static final ResourceLocation SHOTGUN = combat("shotgun");
    private static final ResourceLocation SNIPER_RIFLE = combat("sniper_rifle");
    private static final ResourceLocation FUSION_RIFLE = combat("fusion_rifle");
    private static final ResourceLocation ROCKET_LAUNCHER = combat("rocket_launcher");
    private static final ResourceLocation MACHINE_GUN = combat("machine_gun");
    private static final ResourceLocation SIDEARM = combat("sidearm");
    private static final ResourceLocation BOW = combat("bow");
    private static final ResourceLocation SWORD = combat("sword");
    private static final ResourceLocation SMG = combat("smg");
    private static final ResourceLocation GRENADE_LAUNCHER = combat("grenade_launcher");
    private static final ResourceLocation KINETIC = combat(WeaponElement.KINETIC.id);
    private static final ResourceLocation ARC = combat(WeaponElement.ARC.id);
    private static final ResourceLocation SOLAR = combat(WeaponElement.SOLAR.id);
    private static final ResourceLocation VOID = combat(WeaponElement.VOID.id);
    private static final ResourceLocation STASIS = combat(WeaponElement.STASIS.id);
    private static final ResourceLocation STRAND = combat(WeaponElement.STRAND.id);

    private static ResourceLocation glyph(ItemStack stack, ResourceLocation id, CommonGunIndex index) {
        if (index == null) return null;
        long hash = index.getGunData().getSourceInventoryHash();
        if (hash == 2907129557L) return SUNSHOT_HUD;
        if (hash == 1345867570L) return SWEETBUSINESS_HUD;
        if (id.getPath().equals("sunshot")) return SUNSHOT_HUD;
        if (id.getPath().equals("sweetbusiness")) return SWEETBUSINESS_HUD;
        // Do not silently label a class icon as an exotic-specific asset.
        if (stack.getItem() instanceof GunItem item
                && item.getFixedRarity() == com.atlanticpho.destiny2mod.component.Rarity.EXOTIC) return null;
        return switch (index.getType()) {
            case "auto_rifle" -> AUTO_RIFLE;
            case "pulse_rifle" -> PULSE_RIFLE;
            case "scout_rifle" -> SCOUT_RIFLE;
            case "hand_cannon" -> HAND_CANNON;
            case "shotgun" -> SHOTGUN;
            case "sniper_rifle" -> SNIPER_RIFLE;
            case "fusion_rifle" -> FUSION_RIFLE;
            case "rocket_launcher" -> ROCKET_LAUNCHER;
            case "machine_gun" -> MACHINE_GUN;
            case "sidearm" -> SIDEARM;
            case "bow" -> BOW;
            case "sword" -> SWORD;
            case "smg" -> SMG;
            case "grenade_launcher" -> GRENADE_LAUNCHER;
            default -> null;
        };
    }
    private static ResourceLocation elementIcon(WeaponElement element) {
        return switch (element) {
            case KINETIC -> KINETIC;
            case ARC -> ARC;
            case SOLAR -> SOLAR;
            case VOID -> VOID;
            case STASIS -> STASIS;
            case STRAND -> STRAND;
        };
    }
    @SubscribeEvent public static void draw(RenderGuiEvent.Post e){
        if(com.atlanticpho.destiny2mod.client.ghost.GhostOverlay.visible())return;
        var mc=Minecraft.getInstance();var p=mc.player;
        if(p==null||mc.level==null||mc.screen!=null||p.isSpectator()||mc.options.hideGui||!RenderConfig.GUN_HUD_ENABLE.get())return;
        var held=p.getMainHandItem();if(!(held.getItem() instanceof IGun))return;
        var g=e.getGuiGraphics();
        // Local space: weapon rows sit 108 units right of the shared ability anchor.
        CombatHudLayout.push(g);
        int x=108,y=0;
        row(g,held,x,y,true);
        // At most two extra rows. Only the first can be encountered again.
        ItemStack firstExtra = null;
        int row=1;
        for(int i=0;i<p.getInventory().getContainerSize()&&row<3;i++){
            var s=p.getInventory().getItem(i);if(!(s.getItem() instanceof IGun)||s==held||s==firstExtra)continue;
            firstExtra=s;
            row(g,s,x,y+24+(row-1)*17,false);row++;
        }
        CombatHudLayout.pop(g);
    }
    private static void row(GuiGraphics g,ItemStack stack,int x,int y,boolean active){
        var mc=Minecraft.getInstance();var gun=(IGun)stack.getItem();var id=gun.getGunId(stack);
        var index=CommonAssetsManager.get().getGunIndex(id);
        var data=index==null?null:index.getGunData();
        var type=GunDataAccess.ammoIdToType(data==null?null:data.getAmmoId());
        int tint=switch(type){case PRIMARY->0xffeeeeee;case SPECIAL->0xff82c7a1;case HEAVY->0xffb294de;};
        int height=active?23:16;
        g.fill(x,y,x+101,y+height,active?0x50333d40:0x28333d40);
        g.fill(x,y+height-1,x+101,y+height,active?0xffb6c6cc:0x80878f96);
        g.fill(x+100,y,x+102,y+height,tint);
        var sourceIcon=data==null?null:NativeWeaponHudIcons.get(data.getSourceInventoryHash());
        if(sourceIcon!=null)sourceIcon(g,sourceIcon,x,y,height,active);
        else {
            var glyph=glyph(stack,id,index);
            if(glyph!=null)g.blitSprite(glyph,x+4,y+(active?4:2),32,15);
            else {
                var display=TimelessAPI.getGunDisplay(stack).orElse(null);
                if(display!=null)g.blit(display.getHUDTexture(),x+4,y+2,30,12,0,0,39,13,39,13);
            }
        }
        g.blitSprite(elementIcon(GunDataAccess.element(stack)),x+41,y+3,10,10);
        boolean infinite=AmmoEconomy.infinite(type);
        int available=infinite?0:AmmoEconomy.count(stack);
        String reserve=infinite?"∞":Integer.toString(available);
        var heat=data==null?null:data.getHeatWeapon();
        if(heat!=null){
            HeatWeaponHud.row(g,stack,x,y,active,heat,reserve);return;
        }
        int current=Math.max(0,gun.getCurrentAmmoCount(stack));String count=Integer.toString(current);
        float scale=active?1.5f:.85f;
        g.pose().pushPose();g.pose().translate(x+78,y+(active?4:3),0);g.pose().scale(scale,scale,1);
        g.drawString(mc.font,count,-mc.font.width(count),0,current==0?0xffff8174:0xffedf2f1,false);g.pose().popPose();
        g.pose().pushPose();g.pose().translate(x+84,y+(active?7:4),0);g.pose().scale(.65f,.65f,1);
        g.drawString(mc.font,reserve,0,0,0xffc3cbcf,false);g.pose().popPose();
        if(!active){float fraction=infinite?1:Math.clamp(available/(float)Math.max(1,AmmoEconomy.cap(stack)),0,1);g.fill(x+1,y+height-2,x+1+Math.round(98*fraction),y+height,tint);}
    }
    private GunHud(){}
}
