package com.atlanticpho.destiny2mod.client.bedrock;

import com.atlanticpho.destiny2mod.client.animation.AnimationListener;
import com.atlanticpho.destiny2mod.client.animation.AnimationListenerSupplier;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.client.animation.listener.model.ModelRotateListener;
import com.atlanticpho.destiny2mod.client.animation.listener.model.ModelScaleListener;
import com.atlanticpho.destiny2mod.client.animation.listener.model.ModelTranslateListener;
import com.atlanticpho.destiny2mod.client.animation.listener.camera.CameraAnimationObject;
import com.atlanticpho.destiny2mod.client.animation.listener.constraint.ConstraintObject;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BonesItem;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.joml.Quaternionf;

/** Bedrock animation bindings. Listener instances belong to the active model. */
public class BedrockAnimatedModel extends BedrockModel implements AnimationListenerSupplier {
    public static final String CAMERA_NODE_NAME = "camera";
    public static final String CONSTRAINT_NODE = "constraint";
    // Resolve constructors with the animated model, before the first draw
    // binds a clip. Never retain a model or share mutable listener state here.
    private interface TranslationFactory {
        AnimationListener bind(BedrockAnimatedModel owner, ModelRendererWrapper node, String name);
    }
    private static final TranslationFactory TRANSLATE = ModelTranslateListener::new;
    private static final Function<ModelRendererWrapper,AnimationListener> ROTATE = ModelRotateListener::new;
    private static final Function<ModelRendererWrapper,AnimationListener> SCALE = ModelScaleListener::new;
    private final CameraAnimationObject cameraAnimationObject = new CameraAnimationObject();
    @Nullable
    protected List<BedrockPart> constraintPath;
    @Nullable
    private ConstraintObject constraintObject;

    public BedrockAnimatedModel(BedrockModelPOJO pojo, BedrockVersion version) {
        super(pojo, version);
        ModelRendererWrapper cameraRendererWrapper = this.modelMap.get(CAMERA_NODE_NAME);
        if (cameraRendererWrapper != null) {
            this.cameraAnimationObject.cameraRenderer = cameraRendererWrapper;
        }
        this.constraintPath = this.getPath(this.modelMap.get(CONSTRAINT_NODE));
        if (this.constraintPath != null) {
            this.constraintObject = new ConstraintObject();
            BedrockPart constraintNode = this.constraintPath.get(this.constraintPath.size() - 1);
            if (this.shouldRender.contains(constraintNode)) {
                this.constraintObject.bonesItem = this.indexBones.get(CONSTRAINT_NODE);
            } else {
                this.constraintObject.node = constraintNode;
            }
        }
    }

    @Nullable
    public List<BedrockPart> getConstraintPath() {
        return this.constraintPath;
    }

    public void cleanAnimationTransform() {
        for (ModelRendererWrapper rendererWrapper : this.modelMap.values()) {
            rendererWrapper.setOffsetX(0.0f);
            rendererWrapper.setOffsetY(0.0f);
            rendererWrapper.setOffsetZ(0.0f);
            rendererWrapper.getAdditionalQuaternion().set(0.0f, 0.0f, 0.0f, 1.0f);
            rendererWrapper.setScaleX(1.0f);
            rendererWrapper.setScaleY(1.0f);
            rendererWrapper.setScaleZ(1.0f);
        }
        if (this.constraintObject != null) {
            this.constraintObject.rotationConstraint.set(0.0f, 0.0f, 0.0f);
            this.constraintObject.translationConstraint.set(0.0f, 0.0f, 0.0f);
        }
    }

    public void cleanCameraAnimationTransform() {
        this.cameraAnimationObject.rotationQuaternion.identity();
    }

    public void setFunctionalRenderer(String node, Function<BedrockPart, IFunctionalRenderer> function) {
        ModelRendererWrapper wrapper = this.modelMap.get(node);
        // Functional nodes attach only to authored sockets. Missing bones have no transform.
        if (wrapper != null) {
            BedrockPart bedrockPart = wrapper.getModelRenderer();
            if (bedrockPart instanceof FunctionalBedrockPart) {
                FunctionalBedrockPart functionalPart = (FunctionalBedrockPart) bedrockPart;
                functionalPart.functionalRenderer = function;
            }
        }
    }

    @Nonnull
    public CameraAnimationObject getCameraAnimationObject() {
        return this.cameraAnimationObject;
    }

    @Nullable
    public ConstraintObject getConstraintObject() {
        return this.constraintObject;
    }

    @Override
    protected void loadNewModel(BedrockModelPOJO pojo) {
        assert pojo.getGeometryModelNew() != null;
        pojo.getGeometryModelNew().deco();
        if (pojo.getGeometryModelNew().getBones() == null) {
            return;
        }
        for (BonesItem bones : pojo.getGeometryModelNew().getBones()) {
            FunctionalBedrockPart bedrockPart = new FunctionalBedrockPart(null, bones.getName());
            this.modelMap.putIfAbsent(bones.getName(), new ModelRendererWrapper(bedrockPart));
        }
        super.loadNewModel(pojo);
    }

    @Override
    protected void loadLegacyModel(BedrockModelPOJO pojo) {
        assert pojo.getGeometryModelLegacy() != null;
        pojo.getGeometryModelLegacy().deco();
        if (pojo.getGeometryModelLegacy().getBones() == null) {
            return;
        }
        for (BonesItem bones : pojo.getGeometryModelLegacy().getBones()) {
            FunctionalBedrockPart bedrockPart = new FunctionalBedrockPart(null, bones.getName());
            this.modelMap.putIfAbsent(bones.getName(), new ModelRendererWrapper(bedrockPart));
        }
        super.loadLegacyModel(pojo);
    }

    @Override
    public AnimationListener supplyListeners(String nodeName, ObjectAnimationChannel.ChannelType type) {
        AnimationListener constraintListener;
        ModelRendererWrapper model = this.modelMap.get(nodeName);
        if (model == null) {
            return null;
        }
        AnimationListener cameraListener = this.cameraAnimationObject.supplyListeners(nodeName, type);
        if (cameraListener != null) {
            return cameraListener;
        }
        if (this.constraintObject != null && (constraintListener = this.constraintObject.supplyListeners(nodeName, type)) != null) {
            return constraintListener;
        }
        if (type.equals(ObjectAnimationChannel.ChannelType.TRANSLATION)) {
            return TRANSLATE.bind(this, model, nodeName);
        }
        if (type.equals(ObjectAnimationChannel.ChannelType.ROTATION)) {
            return ROTATE.apply(model);
        }
        if (type.equals(ObjectAnimationChannel.ChannelType.SCALE)) {
            return SCALE.apply(model);
        }
        return null;
    }
}
