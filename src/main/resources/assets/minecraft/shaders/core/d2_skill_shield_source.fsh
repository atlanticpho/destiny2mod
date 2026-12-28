#version 150
#moj_import <d2_skill_shield_material.glsl>
uniform float SourceOpacity;
in vec2 sourceUV;
out vec4 fragColor;
void main() { fragColor = d2ShieldMaterial(vec3(sourceUV, SourceOpacity)); }
