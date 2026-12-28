package com.atlanticpho.destiny2mod.client.animation.listener;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockAnimatedModel;
import com.atlanticpho.destiny2mod.client.bedrock.ModelRendererWrapper;

/** Compatibility package name; the model listener owns the shared implementation. */
public class ModelTranslateListener extends com.atlanticpho.destiny2mod.client.animation.listener.model.ModelTranslateListener {
    public ModelTranslateListener(BedrockAnimatedModel model, ModelRendererWrapper rendererWrapper, String nodeName) {
        super(model, rendererWrapper, nodeName);
    }
}
