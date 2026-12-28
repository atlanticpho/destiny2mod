#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec2 texCoord;
out vec3 viewPosition;
void main(){
    viewPosition=(ModelViewMat*vec4(Position,1.0)).xyz;
    texCoord=UV0;
    gl_Position=ProjMat*vec4(viewPosition,1.0);
}
