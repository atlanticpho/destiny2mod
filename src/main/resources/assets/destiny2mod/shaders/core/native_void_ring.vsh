#version 150
// 80C37943 camera-facing basis, authored diagonal-axis rotation. The MC
// projectile supplies the parent origin, with no additional emitter roll.
in vec3 Position;
in vec2 UV0;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec4 EmissionScale;
out vec2 uv;
out vec3 surfaceNormal;
out vec3 toEye;
vec3 source(vec3 v) { return vec3(-v.z, v.x, -v.y); }
vec3 orient(vec3 v, mat3 basis) {
    vec3 p = basis * source(v);
    vec3 q = vec3(0.57735026 * sin(3.4551001 * 0.5));
    p += 2.0 * cross(q, cross(q, p) + cos(3.4551001 * 0.5) * p);
    return vec3(p.y, -p.z, -p.x);
}
void main() {
    vec3 front = normalize(source(transpose(mat3(ModelViewMat)) * vec3(0.0, 0.0, 1.0)));
    vec3 right = vec3(-front.y, front.x, 0.0);
    right = dot(right, right) > 0.001 ? normalize(right) : vec3(0.0, 1.0, 0.0);
    mat3 basis = mat3(front, right, cross(front, right));
    vec4 p = ModelViewMat * vec4(orient(Position, basis) * EmissionScale.w, 1.0);
    gl_Position = ProjMat * p;
    uv = UV0;
    surfaceNormal = mat3(ModelViewMat) * orient(Normal, basis);
    toEye = -p.xyz;
}
