package com.atlanticpho.destiny2mod.client.render;

/** Concrete MC camera policy for sourceD497/D448. These are host presentation
 * settings, not values inferred from mutable native globals or loader zeroes.
 * Authored effect radius/strength, ten/nine taps, source history and LUTs stay
 * in the original shaders and their actual Work records. */
final class NativeSolarMcScreenCameraSettings {
    static NativeSolarMcScreenRenderer.CameraSettings capture(NativeSolarMcFrameBindings.Frame frame) {
        var camera=frame.camera();int shortest=Math.min(camera.width(),camera.height());
        if(shortest<1)throw new IllegalArgumentException("Actual MC viewport required");
        //D497: 40 limits motion/radial UV length;41/44 are center/edge
        //temporal gains;42/43 bound the radial interpolation of those gains;
        //46/47 are its UV center. The shader makes ten samples. The MC
        //policy caps unit-strength travel at ten output pixels (one per tap)
        //and uses a half-frame shutter.7BC040 retains its original dt scaling
        //and positive-radial doubling after this host input is captured.
        float[] motion={10.0f/shortest,0.5f,0.0f,(float)Math.sqrt(2.0),0.5f,0.0f,0.5f,0.5f};
        //D448 uses13.x as the falloff start,13.z to interpolate the ray's
        //viewport-boundary anchor back toward the pixel. MC starts falloff at
        //zero and keeps the full boundary ray (z=0). These zeros enable the
        //source blur; they do not mute its authored strength or step lengths.
        return new NativeSolarMcScreenRenderer.CameraSettings(motion,0.0f,0.0f,0.0f);
    }
    private NativeSolarMcScreenCameraSettings(){}
}
