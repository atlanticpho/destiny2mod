#version 150

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec2 uv;
out vec3 eyePosition;
out vec3 eyeNormal;
out vec3 eyeTangent;
out vec3 eyeBitangent;
out float eyeClosure;

void main() {
    vec4 position = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * position;
    eyePosition = position.xyz;
    eyeNormal = normalize(mat3(ModelViewMat) * Normal);
    // This unlit pass uses NEW_ENTITY's two signed-short UV pairs for the
    // source tangent and handedness. It does not bind overlay or lightmap.
    eyeTangent = normalize(mat3(ModelViewMat) * (vec3(UV1, UV2.x) / 32767.0));
    eyeBitangent = cross(eyeNormal, eyeTangent) * sign(float(UV2.y));
    uv = UV0;
    eyeClosure = (Color.r * 65280.0 + Color.g * 255.0) / 65535.0;
}
