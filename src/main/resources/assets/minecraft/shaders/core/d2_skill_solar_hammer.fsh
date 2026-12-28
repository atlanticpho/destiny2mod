#version 150
uniform sampler2D NativeSolarColor0,NativeSolarWarp1;
// Plain scratch arrays: avoid uploading original-sized uniform banks.
vec4 SourcePsCb0[133];
vec4 SourcePsCb8[8];
vec4 SourcePsCb13[2];
#moj_import <d2_skill_solar_hammer_material.glsl>
in vec4 sourceUvAlphaClip,sourceWarpTransform,sourceColorTransform,sourceV5;
in float sourceOpacity;
out vec4 fragColor;
void main(){
    SourcePsCb0[132]=vec4(1.0,0.0,0.0,0.0); // Pinned original static constant.
    SourcePsCb8[7]=vec4(1.0); // Explicit MC neutral scene color adapter.
    SourcePsCb13[1]=vec4(1.0,0.0,0.0,1.0); // MC scene exposure x/w=1.
    fragColor=d2SolarHammerMaterial(sourceUvAlphaClip,sourceWarpTransform,
        sourceColorTransform.xyz,sourceOpacity,sourceV5.z);
}
