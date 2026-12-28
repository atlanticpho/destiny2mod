#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec2 Canvas;
out vec2 uv;
void main() {
    gl_Position = Canvas.x != 0.0 ? vec4(Position,1.0) : ProjMat * ModelViewMat * vec4(Position,1.0);
    uv = UV0;
}
