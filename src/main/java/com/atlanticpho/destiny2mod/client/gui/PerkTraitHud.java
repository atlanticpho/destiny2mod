package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.config.client.RenderConfig;
import com.atlanticpho.destiny2mod.perk.PlayerPerkState;
import com.atlanticpho.destiny2mod.perk.WeaponPerk;
import com.atlanticpho.destiny2mod.perk.TraitEffects;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.combat.RenegadesExotics;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * D2 风格武器 Trait 计时器（W4.2 GUI）：
 * 屏幕右侧竖排显示激活中的武器 Trait（狂暴/杀戮弹夹/不法之徒/以一敌百），
 * 每条：名称 + 层数（如有）+ 0:0X 倒计时。数据来自同步的 PlayerPerkState。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class PerkTraitHud {

    private PerkTraitHud() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if(com.atlanticpho.destiny2mod.client.ghost.GhostOverlay.visible())return;
        if (!RenderConfig.PERK_TRAIT_HUD_ENABLE.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        PlayerPerkState state = player.getData(PlayerPerkState.PLAYER_PERK_STATE.get());
        if (state == null) state=PlayerPerkState.EMPTY;
        long now = player.level().getGameTime();

        var gun=player.getMainHandItem();
        if (!state.weaponId().equals(ShotContext.weaponId(gun))) state=PlayerPerkState.EMPTY;
        var active=gun.get(ModDataComponents.PERK_ACTIVE.get());
        var data=GunDataAccess.gunData(gun).orElse(null);
        long hash=data==null?0:data.getSourceInventoryHash();
        boolean praxic=hash==RenegadesExotics.PRAXIC;
        boolean heirloom=hash==RenegadesExotics.HEIRLOOM;
        boolean luzaku=hash==RenegadesExotics.LUZAKU;
        if((active==null||active.isEmpty())&&!praxic&&!heirloom&&!luzaku&&state.rampageUntil()<=now
                &&state.killClipUntil()<=now&&state.outlawUntil()<=now&&state.oneForAllUntil()<=now)return;
        var perks=gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        boolean rampage=TraitEffects.identity(perks,"rampage",3425386926L,288411554L);
        boolean killClip=TraitEffects.identity(perks,"kill_clip",1015611457L,2923251173L);
        GuiGraphics g=event.getGuiGraphics();
        Font font=mc.font;
        int y=(int)(g.guiHeight() * 0.6);
        // Native timers replace matching display names, even when the native timer has expired.
        if (state.rampageStacks()>0)
            y=trait(g,font,y,perks,"DAMAGE",state.rampageStacks(),state.rampageUntil()-now,0xFFFFA000,rampage,killClip);
        y=trait(g,font,y,perks,"DAMAGE_RELOAD",0,state.killClipUntil()-now,0xFFFFD000,rampage,killClip);
        y=trait(g,font,y,perks,"KILL_RELOAD",0,state.outlawUntil()-now,0xFF40C0FF,rampage,killClip);
        y=trait(g,font,y,perks,"DAMAGE_MULTI",0,state.oneForAllUntil()-now,0xFFA050FF,rampage,killClip);
        if(praxic){
            if(active!=null&&active.getBoolean("renegades_praxic_out"))
                y=row(g,font,y,"光刃已投出 · 攻击键召回",0,-1,0xFF80DFFF);
            else {
                var sword=com.atlanticpho.destiny2mod.client.input.SourceSwordInput.state(player);
                if(sword!=null&&sword.guarding())y=row(g,font,y,"格挡反射 · 朝向准星",0,-1,0xFF80DFFF);
            }
        }
        if(heirloom){
            float fraction=RenegadesExotics.aimCharge(gun);
            y=row(g,font,y,"光弹过充 "+RenegadesExotics.heirloomTier(fraction)+" / 3",0,-1,0xFFFFAC55);
        }
        if(luzaku){
            y=row(g,font,y,"疗愈充能 "+(active==null?0:active.getInt("renegades_healing"))+"%",0,-1,0xFF80DF9D);
            if(active!=null)y=timed(g,font,y,"鲁扎库的赐福",0,active.getLong("renegades_luzaku_boost")-now);
        }
        if(active==null)return;
        if(rampage){
            int stacks=active.getInt("rampage");
            long until=active.getLong("rampage_until");
            if(stacks>0&&until<=now){
                int duration=TraitEffects.identity(perks,"",288411554L)?100:90;
                while(stacks>0&&until<=now){stacks--;until+=duration;}
            }
            if(stacks>0)y=timed(g,font,y,"狂暴",stacks,until-now);
        }
        if(killClip)y=timed(g,font,y,"杀戮弹夹",0,active.getLong("kill_until")-now);
        y=timed(g,font,y,"快速命中",active.getInt("rapid"),active.getLong("rapid_until")-now);
        y=timed(g,font,y,"多重杀戮弹夹",active.getInt("multi"),active.getLong("multi_until")-now);
        y=timed(g,font,y,"蜻蜓装填",0,active.getLong("firefly_until")-now);
        int threat=active.getInt("threat"), motion=active.getInt("motion");
        if(threat>0)y=row(g,font,y,"威胁探测",threat,-1,0xFF40C0FF);
        if(motion>0)row(g,font,y,"永动不歇",motion,-1,0xFF40C0FF);
    }

    private static int trait(GuiGraphics g, Font font, int y, WeaponPerkData perks, String type,
                             int stacks, long remaining, int color, boolean rampage, boolean killClip) {
        if (remaining <= 0) return y;
        WeaponPerk perk = TraitEffects.find(perks, type);
        if (perk == null) return y;
        String name = perk.name();
        if ((rampage && name.equals("狂暴")) || (killClip && name.equals("杀戮弹夹"))) return y;
        return row(g, font, y, name, stacks, remaining, color);
    }

    private static int timed(GuiGraphics g, Font font, int y, String name, int stacks, long remaining) {
        return remaining > 0 ? row(g, font, y, name, stacks, remaining, 0xFF40C0FF) : y;
    }

    private static int row(GuiGraphics g, Font font, int y, String name, int stacks, long remaining, int color) {
        String title = stacks > 0 ? name + " ×" + stacks : name;
        g.drawString(font, title, 10, y, color, false);
        if (remaining >= 0)
            g.drawString(font, formatTime(remaining), 20 + font.width(title), y, 0xFFFFFFFF, false);
        return y + 12;
    }

    private static String formatTime(long ticks) {
        long seconds = Math.max(0, (ticks + 19) / 20);
        long mm = seconds / 60;
        long ss = seconds % 60;
        return mm+(ss<10?":0":":")+ss;
    }
}
