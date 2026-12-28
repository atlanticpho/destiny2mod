package com.atlanticpho.destiny2mod.client.input;

import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/**
 * 与 TACZ com.tacz.guns.client.input.RefitKey 一致。
 */
public class RefitKey {
    public static final String REFIT_KEY_DESCRIPTION = "key.destiny2mod.refit";
    public static final String REFIT_KEY_CATEGORY = "key.categories.destiny2mod";
    public static final KeyMapping REFIT_KEY = new KeyMapping(REFIT_KEY_DESCRIPTION, GLFW.GLFW_KEY_G, REFIT_KEY_CATEGORY);
}
