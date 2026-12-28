#version 150
in vec3 Position;
in vec2 UV0;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec4 EmissionScale;
out vec2 uv;
out vec3 surfaceNormal;
out vec3 toEye;
void main() {
    // The MC carrier supplies the frame instead of the native transform stack.
    vec4 p = ModelViewMat * vec4(Position * EmissionScale.w, 1.0);
    gl_Position = ProjMat * p;
    uv = UV0;
    surfaceNormal = mat3(ModelViewMat) * Normal;
    toEye = -p.xyz;
}
