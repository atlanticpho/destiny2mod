#version 150
// Shared corner, camera and depth math in 80C37935 and 80C3793D.
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec4 EmissionScale;
uniform float UnitsPerBlock;
out vec2 uv;
void main() {
    vec3 center = ModelViewMat[3].xyz;
    vec3 p = center + normalize(center) * (0.073100001 / UnitsPerBlock);
    float c = cos(0.93601805);
    float s = sin(0.93601805);
    p.xy += mat2(c,s,-s,c) * Position.xy * EmissionScale.w + vec2(-0.0178,0.028200001) / UnitsPerBlock;
    gl_Position = ProjMat * vec4(p, 1.0);
    uv = UV0;
}
