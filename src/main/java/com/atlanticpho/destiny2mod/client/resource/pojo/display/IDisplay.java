package com.atlanticpho.destiny2mod.client.resource.pojo.display;

import net.minecraft.resources.FileToIdConverter;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.IDisplay 逐字一致。 */
public interface IDisplay {
    FileToIdConverter converter = new FileToIdConverter("textures", ".png");

    void init();
}
