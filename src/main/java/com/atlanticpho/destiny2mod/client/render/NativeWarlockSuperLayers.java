package com.atlanticpho.destiny2mod.client.render;

/** Exact original colour layers published by stage_solar_warlock_super_layers.
 * The shared scene consumes these in both Iris and ordinary rendering. */
final class NativeWarlockSuperLayers {
    static boolean owns(long inventory,String particle,String program,String material,String phase) {
        if(!"super_start".equals(phase))return false;
        if(inventory==2274196884L)return switch(material) {
            case "80C34728" -> "80C34729".equals(particle)&&"80C34727".equals(program);
            case "80C3472F" -> "80C34732".equals(particle)&&"80C3472C".equals(program);
            default -> false;
        };
        return false;
    }
    private NativeWarlockSuperLayers(){}
}
