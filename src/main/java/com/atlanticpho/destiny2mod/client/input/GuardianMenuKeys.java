package com.atlanticpho.destiny2mod.client.input;

import com.atlanticpho.destiny2mod.client.gui.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/** The same bindings drive both the menu actions and their rendered hints. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class GuardianMenuKeys {
    private static KeyMapping key(String name,int code){return new KeyMapping("key.destiny2mod.menu_"+name,KeyConflictContext.GUI,InputConstants.Type.KEYSYM,code,"key.categories.destiny2mod.menu");}
    public static final KeyMapping COMPARE=key("compare",GLFW.GLFW_KEY_Q);
    public static final KeyMapping PREVIOUS=key("previous",GLFW.GLFW_KEY_A),NEXT=key("next",GLFW.GLFW_KEY_D),BACK=key("back",GLFW.GLFW_KEY_ESCAPE),QUICK_MOVE=key("quick_move",GLFW.GLFW_KEY_LEFT_SHIFT),UP=key("upgrades_up",GLFW.GLFW_KEY_PAGE_UP),DOWN=key("upgrades_down",GLFW.GLFW_KEY_PAGE_DOWN);
    public static final KeyMapping APPEARANCE_DOWN=key("appearance_down",GLFW.GLFW_KEY_S),APPEARANCE_UP=key("appearance_up",GLFW.GLFW_KEY_W);
    public static final KeyMapping VAULT=key("vault",GLFW.GLFW_KEY_W),RETURN_UP=key("return_up",GLFW.GLFW_KEY_W);
    public static java.util.List<KeyMapping> bindings(){return java.util.List.of(COMPARE,PREVIOUS,NEXT,BACK,QUICK_MOVE,UP,DOWN,VAULT,RETURN_UP,APPEARANCE_DOWN,APPEARANCE_UP);}
    public static String label(KeyMapping key){return key.getTranslatedKeyMessage().getString();}
    // Negative values below -100 are private mouse dispatch tokens, never GLFW key codes.
    private static InputConstants.Key input(int key,int scan){return key<=-100?InputConstants.Type.MOUSE.getOrCreate(-100-key):InputConstants.getKey(key,scan);}
    public static boolean matches(KeyMapping binding,int key,int scan){return binding.isActiveAndMatches(input(key,scan));}
    public static boolean closeMatches(KeyMapping binding,int key,int scan){return binding.getKey().equals(input(key,scan))&&binding.getKeyModifier().isActive(null);}
    @net.neoforged.bus.api.SubscribeEvent
    public static void mouse(net.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre event){
        var screen=event.getScreen();if(!isMenu(screen)||typing(screen))return;
        int button=event.getButton();
        boolean action=bindings().stream().anyMatch(b->b!=QUICK_MOVE&&b!=COMPARE&&b.matchesMouse(button))
            ||ArmorInput.KEY.matchesMouse(button)||com.atlanticpho.destiny2mod.client.ghost.GhostClient.INTERACT.matchesMouse(button);
        if(action&&screen.keyPressed(-100-button,0,0))event.setCanceled(true);
    }
    public static boolean isInventory(Screen screen){return screen instanceof GuardianInventoryScreen||screen instanceof GuardianBackpackScreen||screen instanceof GuardianCreativeInventoryScreen;}
    public static boolean isMenu(Screen screen){return isInventory(screen)||screen instanceof ArmorOverviewScreen||screen instanceof GuardianRecordsScreen||screen instanceof ArmoryScreen;}
    public static boolean typing(Screen screen){return screen!=null&&screen.getFocused() instanceof EditBox edit&&edit.isFocused();}
    // MC equipment-data modifier follows the user's inventory binding in menus.
    public static boolean equipmentDataDown(){
        return held(Minecraft.getInstance().options.keyInventory);
    }
    public static boolean compareDown(){return held(COMPARE);}
    private static boolean held(KeyMapping mapping){
        var mc=Minecraft.getInstance();
        if(mapping.isUnbound()||!mapping.getKeyModifier().isActive(null))return false;
        if(mapping.isDown())return true;
        var key=mapping.getKey();
        long window=mc.getWindow().getWindow();
        if(key.getType()==InputConstants.Type.MOUSE)return GLFW.glfwGetMouseButton(window,key.getValue())==GLFW.GLFW_PRESS;
        return key.getType()==InputConstants.Type.KEYSYM&&InputConstants.isKeyDown(window,key.getValue());
    }
    public static boolean quickMoveDown(){
        if(!QUICK_MOVE.getKeyModifier().isActive(null))return false;
        var mc=Minecraft.getInstance();var key=QUICK_MOVE.getKey();long window=mc.getWindow().getWindow();
        if(QUICK_MOVE.isDown())return true;
        if(key.getType()==InputConstants.Type.MOUSE)return GLFW.glfwGetMouseButton(window,key.getValue())==GLFW.GLFW_PRESS;
        if(key.getType()==InputConstants.Type.KEYSYM&&key.getValue()>=0){
            // Preserve the vanilla right-shift alternative while the default binding is in use.
            return InputConstants.isKeyDown(window,key.getValue())||(key.getValue()==GLFW.GLFW_KEY_LEFT_SHIFT&&InputConstants.isKeyDown(window,GLFW.GLFW_KEY_RIGHT_SHIFT));
        }
        return false;
    }
}
