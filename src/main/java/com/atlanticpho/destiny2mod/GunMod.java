package com.atlanticpho.destiny2mod;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 与 TACZ com.tacz.guns.GunMod 一致。
 * 裁剪：@Mod 注册（ModBlocks/ModItems/ModEntities/…）、config 注册、KubeJS 兼容、GunPackLoader 初始化——这些由本 mod 现有主类负责。
 */
public class GunMod {
    public static final String MOD_ID = "tacz";
    public static final Logger LOGGER = LoggerFactory.getLogger("tacz");
    public static final String DEFAULT_GUN_PACK_NAME = "tacz_default_gun";
}
