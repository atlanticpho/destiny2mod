#version 150

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec4 vertexColor;
out vec2 texCoord0;
out vec2 texCoord2;
out vec3 normal;
out vec3 viewPos;
out vec3 modelPos;

void main() {
    vec4 viewPosition = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * viewPosition;

    vertexColor = Color;
    texCoord0 = UV0;
    // UV2 是 lightmap 的 0..255 整数坐标，需归一化到 0..1
    texCoord2 = UV2 / 256.0;
    normal = Normal;
    viewPos = viewPosition.xyz;
    modelPos = Position;
}
