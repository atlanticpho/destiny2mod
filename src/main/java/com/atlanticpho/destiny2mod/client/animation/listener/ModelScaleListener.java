package com.atlanticpho.destiny2mod.client.animation.listener;

import com.atlanticpho.destiny2mod.client.bedrock.ModelRendererWrapper;

/** Compatibility package name; the model listener owns the shared implementation. */
public class ModelScaleListener extends com.atlanticpho.destiny2mod.client.animation.listener.model.ModelScaleListener {
    public ModelScaleListener(ModelRendererWrapper rendererWrapper) {
        super(rendererWrapper);
    }
}
