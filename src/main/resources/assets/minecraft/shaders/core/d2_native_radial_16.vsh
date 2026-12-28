#version 150
// Host full-screen geometry adapter; native PS has no interpolants.
in vec3 Position;
void main() { gl_Position = vec4(Position, 1.0); }
