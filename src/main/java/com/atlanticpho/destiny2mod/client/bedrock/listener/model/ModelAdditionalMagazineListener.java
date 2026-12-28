package com.atlanticpho.destiny2mod.client.bedrock.listener.model;

import com.atlanticpho.destiny2mod.client.animation.AnimationListener;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;

/** 与 TACZ com.tacz.guns.client.model.listener.model.ModelAdditionalMagazineListener 逐字一致。 */
public class ModelAdditionalMagazineListener implements AnimationListener {
    private final AnimationListener listener;
    private final BedrockGunModel model;

    public ModelAdditionalMagazineListener(AnimationListener listener, BedrockGunModel model) {
        this.listener = listener;
        this.model = model;
    }

    @Override
    public void update(float[] values, boolean blend) {
        this.listener.update(values, blend);
        if (this.model.getAdditionalMagazineNode() != null) {
            this.model.getAdditionalMagazineNode().visible = true;
        }
    }

    @Override
    public float[] initialValue() {
        return this.listener.initialValue();
    }

    @Override
    public ObjectAnimationChannel.ChannelType getType() {
        return this.listener.getType();
    }
}
