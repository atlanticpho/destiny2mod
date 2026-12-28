#version 330 core
layout(triangles) in;
layout(triangle_strip,max_vertices=3) out;
in vec2 producerTexCoord[];
in vec3 producerViewPosition[],producerViewNormal[];
in vec4 producerVertexTangent[];
uniform mat4 OriginalProjection;
uniform float OriginalCcw;
out vec2 texCoord;
out vec3 viewPosition,viewNormal;
out vec4 vertexTangent;
flat out float sourceOriginalFacing;
void main(){
    vec4 a=OriginalProjection*vec4(producerViewPosition[0],1);
    vec4 b=OriginalProjection*vec4(producerViewPosition[1],1);
    vec4 c=OriginalProjection*vec4(producerViewPosition[2],1);
    // UV winding can be mirrored. The source normal flip belongs to the
    // original posed triangle, never to this private atlas rasterization.
    float area=determinant(mat3(a.xyw,b.xyw,c.xyw))*sign(a.w*b.w*c.w);
    sourceOriginalFacing=(area>=0.0)==(OriginalCcw>.5)?1.0:0.0;
    for(int i=0;i<3;i++){
        texCoord=producerTexCoord[i];viewPosition=producerViewPosition[i];
        viewNormal=producerViewNormal[i];vertexTangent=producerVertexTangent[i];
        gl_Position=gl_in[i].gl_Position;EmitVertex();
    }
    EndPrimitive();
}
