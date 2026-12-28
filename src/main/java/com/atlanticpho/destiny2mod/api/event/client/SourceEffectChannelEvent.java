package com.atlanticpho.destiny2mod.api.event.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;

/** Client-only source effect input. Gameplay integrations supply replicated state.
 * No listener means disabled; importing a source hash does not invent its perk.
 */
public final class SourceEffectChannelEvent extends Event {
    private final LivingEntity owner;
    private final ResourceLocation gun;
    private final String channel;
    private float value;
    private boolean bound;
    public SourceEffectChannelEvent(LivingEntity owner,ResourceLocation gun,String channel){this.owner=owner;this.gun=gun;this.channel=channel;}
    public LivingEntity getOwner(){return owner;}
    public ResourceLocation getGun(){return gun;}
    public String getChannel(){return channel;}
    public boolean isBound(){return bound;}
    public float getValue(){return value;}
    public void bind(float value){if(!Float.isFinite(value)||value<0||value>1)throw new IllegalArgumentException("Source effect gain must be finite in [0,1]");this.value=value;bound=true;}
}
