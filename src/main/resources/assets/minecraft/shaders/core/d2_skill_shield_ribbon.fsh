#version 150
#moj_import <d2_skill_shield_ribbon_material.glsl>
uniform sampler2D SceneDepth;
uniform mat4 InverseSceneProjection;
uniform float SourceUnitsPerBlock;
uniform vec2 ScreenSize;
in vec4 sourceV0;
in vec3 sourceColor;
in float sourceFade, sourceOpacity;
out vec4 fragColor;
void main() {
    vec2 uv=gl_FragCoord.xy/ScreenSize;
    float d=texelFetch(SceneDepth,ivec2(gl_FragCoord.xy),0).r;
    vec4 scene=InverseSceneProjection*vec4(uv*2.0-1.0,d*2.0-1.0,1.0);
    float linearDepth=abs(scene.z/scene.w)*SourceUnitsPerBlock;
    fragColor=d2ShieldRibbonMaterial(sourceV0,sourceColor,sourceFade,sourceOpacity,
                                    d2ShieldRibbonSoftDepth(linearDepth,sourceV0.w));
}
