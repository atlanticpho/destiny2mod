package com.atlanticpho.destiny2mod.combat;

/** Golden ADS framing for the larger MC head. This is a reversible MC adapter,
 * not the original camera creator. The authored CEBA7F track, view quaternion,
 * FOV, gun, hands and body pose remain unchanged. Client and server consume
 * this same stateless profile before their existing camera collision probes. */
public final class NativeHunterGoldenCameraProfile {
    public static final String SELECTION="MC_adapter_Golden_ADS_wide_shoulder_muzzle_clearance";
    // Bounded R54 actual-pose/77degree projection study: preserve the authored
    // back distance and expose the original E042 muzzle/front barrel, allowing
    // the stock and hands their normal body occlusion. Neutral head/upper body
    // fit in the view and leave the central aiming region clear.
    public static final double MC_PIXEL_BLOCKS=.9375/16;
    public static final double FORWARD_BLOCKS=0;
    public static final double RIGHT_BLOCKS=17*MC_PIXEL_BLOCKS;
    public static final double UP_BLOCKS=-8*MC_PIXEL_BLOCKS;
    public static final double MIN_CAMERA_HEIGHT_BLOCKS=.25;

    public static boolean active(long inventory,boolean aiming){
        return aiming&&(inventory==375052468L||inventory==375052469L);
    }
    public static NativeThirdPersonCameraProfile.Sample adapt(NativeThirdPersonCameraProfile.Sample source,
                                                               long inventory,boolean aiming){
        return adapt(source,inventory,aiming,1.62);
    }
    public static NativeThirdPersonCameraProfile.Sample adapt(NativeThirdPersonCameraProfile.Sample source,
                                                               long inventory,boolean aiming,double eyeHeight){
        if(!active(inventory,aiming))return source;
        // Extreme raised/crouching orbit can otherwise put the desired point
        // below the actor's floor. Both sides use the real MC eye height;
        // original world collision still belongs to the same eight probes.
        double up=Math.max(source.up()+UP_BLOCKS,MIN_CAMERA_HEIGHT_BLOCKS-eyeHeight);
        return new NativeThirdPersonCameraProfile.Sample(
            source.forward(),
            source.left()-RIGHT_BLOCKS,
            up,
            source.orientationW(),source.orientationX(),source.orientationY(),source.orientationZ());
    }
    private NativeHunterGoldenCameraProfile(){}
}
