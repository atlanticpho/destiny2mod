package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import java.util.ArrayList;
import net.minecraft.client.gui.components.Button;

public class CharacterSubclassLayoutChecks {
    private static int rectangles;

    private static void check(Button button, InspectTheme theme, int cx, int cy, int edge) {
        float unit = theme.scale / 3f;
        int left = theme.ox + Math.round((cx - edge / 2) * unit);
        int top = theme.oy + Math.round((cy - edge / 2) * unit);
        int right = theme.ox + Math.round((cx + edge / 2) * unit);
        int bottom = theme.oy + Math.round((cy + edge / 2) * unit);
        if (button.getX() != left || button.getY() != top
                || button.getRight() != right || button.getBottom() != bottom)
            throw new AssertionError("Incorrect widget bounds for " + button.getMessage());
        rectangles++;
    }

    public static void main(String[] args) {
        int[][] screens = {{1920,1080}, {960,540}, {853,480}, {1024,768}};
        int[][] flyout = {{347,234}, {295,182}, {295,286}, {243,234}, {191,288}};
        var displayOrder=java.util.List.of(GuardianElement.ARC,GuardianElement.SOLAR,GuardianElement.VOID,GuardianElement.STRAND,GuardianElement.STASIS);
        for (var screen : screens) {
            var theme = new InspectTheme(screen[0], screen[1]);
            var buttons = new ArrayList<Button>();
            var inspected = new ArrayList<GuardianElement>();
            var page = new CharacterSubclassSelector(theme, buttons::add, inspected::add);
            if (buttons.size() != 7) throw new AssertionError("Unexpected controls");
            for (var kind : GuardianClass.values()) {
                for (var element : GuardianElement.values()) {
                    page.layout(kind, element);
                    boolean mixed = element == GuardianElement.PRISMATIC;
                    var main = buttons.get(mixed ? 1 : 0);
                    var alternate = buttons.get(mixed ? 0 : 1);
                    if (!main.visible || !alternate.visible) throw new AssertionError("Missing family control");
                    check(main, theme, 519, 234, 160);
                    check(alternate, theme, 653, 234, 68);
                    inspected.clear();
                    if (alternate.mouseClicked(alternate.getX()+alternate.getWidth()/2.0,
                            alternate.getY()+alternate.getHeight()/2.0,1) || !inspected.isEmpty())
                        throw new AssertionError("Family switch exposed an inspect action");
                    if (!main.mouseClicked(main.getX()+main.getWidth()/2.0,main.getY()+main.getHeight()/2.0,1)
                            || !inspected.equals(java.util.List.of(element)))
                        throw new AssertionError("Equipped card did not inspect its current branch");
                    main.visible=false;
                    if(main.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER,0,0))
                        throw new AssertionError("Hidden main card accepted a key");
                    main.visible=true;
                    int option=2, slot=0;
                    for (var target : GuardianElement.values()) {
                        if (target == GuardianElement.PRISMATIC) continue;
                        var button=buttons.get(option++);
                        if (button.visible) throw new AssertionError("Flyout left open after switching");
                        if (button.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER,0,0))
                            throw new AssertionError("Hidden candidate accepted a key");
                        if (element == target) continue;
                        int display=displayOrder.indexOf(target);
                        if (displayOrder.contains(element) && displayOrder.indexOf(element)<display) display--;
                        check(button, theme, flyout[display][0], flyout[display][1], 96);
                    }
                }
            }
        }
        System.out.println("PASS " + rectangles + " production widget rectangles across 4 screen sizes and 18 class/branch states; "
                + "family/main-card inspect actions and hidden keyboard inputs");
    }
}
