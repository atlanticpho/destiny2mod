#version 150
in vec3 Position;
in vec2 UV0;
in ivec2 UV1;
uniform mat4 ModelViewMat,ProjMat;
uniform float SourceScale;
uniform sampler2D SourceParameters;
out vec2 sourceUV;
out vec3 viewDelta;
flat out vec3 Tint;
flat out vec4 Control,UVTransform,MaskTransform;
flat out float PalettePhase;
void main(){
    vec4 p=ModelViewMat*vec4(Position,1);
    gl_Position=ProjMat*p;sourceUV=UV0;viewDelta=p.xyz/SourceScale;
    Tint=texelFetch(SourceParameters,ivec2(0,UV1.x),0).rgb;
    Control=texelFetch(SourceParameters,ivec2(1,UV1.x),0);
    UVTransform=texelFetch(SourceParameters,ivec2(2,UV1.x),0);
    MaskTransform=texelFetch(SourceParameters,ivec2(3,UV1.x),0);
    PalettePhase=texelFetch(SourceParameters,ivec2(4,UV1.x),0).x;
}
