#version 150
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
uniform mat4 ModelViewMat,ProjMat;
uniform sampler2D SourceParameters;
out vec2 texCoord;
out float visibility;
out vec3 sourceViewVector;
flat out vec3 Tint;
flat out vec4 Control,UVTransform,MaskTransform,NoiseTransform,ExtraMasks;
void main(){
    gl_Position=ProjMat*ModelViewMat*vec4(Position,1);
    sourceViewVector=(ModelViewMat*vec4(Position,1)).xyz;
    texCoord=UV0;visibility=Color.a;
    Tint=texelFetch(SourceParameters,ivec2(0,UV1.x),0).rgb;
    Control=texelFetch(SourceParameters,ivec2(1,UV1.x),0);
    UVTransform=texelFetch(SourceParameters,ivec2(2,UV1.x),0);
    MaskTransform=texelFetch(SourceParameters,ivec2(3,UV1.x),0);
    NoiseTransform=texelFetch(SourceParameters,ivec2(4,UV1.x),0);
    ExtraMasks=texelFetch(SourceParameters,ivec2(5,UV1.x),0);
}
