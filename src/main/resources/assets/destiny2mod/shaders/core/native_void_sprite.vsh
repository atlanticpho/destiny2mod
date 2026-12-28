#version 150
// 80C36AF1 and 80C36B05. Source x0 and x1 come from the static vertex buffer.
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec4 EmissionScale;
uniform vec4 Params;
uniform float UnitsPerBlock;
out vec2 uv;
out float visibility;
void main() {
    vec3 center = ModelViewMat[3].xyz;
    float distanceSource = length(center) * UnitsPerBlock;
    float nearFade = clamp(min(10000.0 - distanceSource, 0.5 * distanceSource - 0.5), 0.0, 1.0);
    visibility = mix(1.0, nearFade, Params.z);
    vec3 p = center - center * (0.05 / max(distanceSource, 0.000001));
    p.xy += Position.xy * EmissionScale.w;
    gl_Position = ProjMat * vec4(p, 1.0);
    uv = UV0;
}
