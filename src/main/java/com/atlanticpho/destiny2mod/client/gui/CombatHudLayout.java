package com.atlanticpho.destiny2mod.client.gui;
import net.minecraft.client.gui.GuiGraphics;
/**
 * Shared origin/scale for the bottom-left combat strip.
 *
 * <p>Ability tiles and weapon rows are authored in a fixed local space (origin at the
 * anchor, x growing right, y growing down, same numbers as the previous unscaled
 * layout). {@link #push}/{@link #pop} scale that local space down so the whole strip
 * matches the Destiny 2 HUD footprint instead of filling a third of the screen.
 *
 * <p>The anchor is lifted above the vanilla hotbar: vanilla reserves the bottom ~22px
 * for the centered hotbar, and in narrow windows the hotbar reaches far enough left to
 * cover the weapon rows. Keeping the strip above that band fixes both "too low / cut
 * off" and "covered in a small window".
 */
public final class CombatHudLayout {
    /** Local-space -> GUI-space scale. Destiny 2 keeps the strip near 20% of screen width. */
    public static float SCALE = 0.6f;
    /** Local-space vertical bounds: hint text row .. last reserve-weapon row. */
    public static final int LOCAL_TOP = -19;
    public static final int LOCAL_BOTTOM = 57;
    /** Vanilla hotbar occupies the bottom ~22px; keep a small gap above it. */
    public static final int HOTBAR_CLEARANCE = 26;
    public static int x(GuiGraphics g){return Math.max(6,Math.round(g.guiWidth()*.02f));}
    public static int y(GuiGraphics g){
        int clearance=HOTBAR_CLEARANCE;
        // At large GUI scales the left strip reaches the centered health/armor band.
        // Keep both abilities and weapon rows together, above that band when they overlap.
        if(x(g)+Math.round(210*SCALE)>=g.guiWidth()/2-91){
            var player=net.minecraft.client.Minecraft.getInstance().player;
            float health=player==null?20:Math.max(player.getMaxHealth(),player.getHealth())+player.getAbsorptionAmount();
            int rows=Math.max(1,(int)Math.ceil(health/20));
            clearance=52+Math.max(0,rows-1)*10;
        }
        return Math.max(34,g.guiHeight()-clearance-Math.round(LOCAL_BOTTOM*SCALE));
    }
    public static void push(GuiGraphics g){g.pose().pushPose();g.pose().translate(x(g),y(g),0);g.pose().scale(SCALE,SCALE,1f);}
    public static void pop(GuiGraphics g){g.pose().popPose();}
    private CombatHudLayout(){}
}
