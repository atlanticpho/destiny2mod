package com.atlanticpho.destiny2mod.api.client.event;

import com.atlanticpho.destiny2mod.api.event.common.KubeJSGunEventPoster;
import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.bus.api.Event;

/** 与 TACZ com.tacz.guns.api.client.event.BeforeRenderHandEvent 一致。 */
public class BeforeRenderHandEvent extends Event implements KubeJSGunEventPoster<BeforeRenderHandEvent> {
    private final PoseStack poseStack;

    public BeforeRenderHandEvent(PoseStack poseStack) {
        this.poseStack = poseStack;
    }

    public PoseStack getPoseStack() {
        return this.poseStack;
    }
}
