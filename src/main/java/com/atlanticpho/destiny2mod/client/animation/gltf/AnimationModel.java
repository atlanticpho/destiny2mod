package com.atlanticpho.destiny2mod.client.animation.gltf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** 与 TACZ com.tacz.guns.api.client.animation.gltf.AnimationModel 逐字一致。 */
public class AnimationModel {
    public enum Interpolation {
        STEP,
        LINEAR,
        CUBICSPLINE,
        SPLINE
    }

    public record Channel(Sampler sampler, NodeModel nodeModel, String path) {
    }

    public record Sampler(AccessorModel input, Interpolation interpolation, AccessorModel output) {
    }

    private final List<Channel> channels = new ArrayList<>();
    private String name;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addChannel(Channel channel) {
        Objects.requireNonNull(channel, "The channel may not be null");
        this.channels.add(channel);
    }

    public List<Channel> getChannels() {
        return Collections.unmodifiableList(this.channels);
    }
}
