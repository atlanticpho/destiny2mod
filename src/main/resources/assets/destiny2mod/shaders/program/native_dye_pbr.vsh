#version 330 core
out vec2 atlasUv;
void main(){
    vec2 p=vec2(float((gl_VertexID<<1)&2),float(gl_VertexID&2));
    atlasUv=p;gl_Position=vec4(p*2.0-1.0,0,1);
}
