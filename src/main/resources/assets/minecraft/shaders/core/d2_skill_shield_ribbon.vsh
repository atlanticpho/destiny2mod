#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat, ProjMat;
uniform vec3 SourceColorA, SourceColorB;
uniform vec2 SourceAlphaAB, SourceColorFadeAB, SourceLengthAB, SourceVsAlphaAB;
uniform float SourceUnitsPerBlock;
out vec4 sourceV0;
out vec3 sourceColor;
out float sourceFade, sourceOpacity;
void main() {
    gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);
    float t=UV0.y;
    sourceV0=vec4(mix(SourceLengthAB.x,SourceLengthAB.y,t),UV0.x,
                  mix(SourceVsAlphaAB.x,SourceVsAlphaAB.y,t),gl_Position.w*SourceUnitsPerBlock);
    sourceColor=mix(SourceColorA,SourceColorB,t);
    sourceFade=mix(SourceColorFadeAB.x,SourceColorFadeAB.y,t);
    sourceOpacity=mix(SourceAlphaAB.x,SourceAlphaAB.y,t);
}
