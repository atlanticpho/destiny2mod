#version 150
uniform sampler2D Sampler0;
uniform sampler2D SceneDepth;
uniform mat4 InverseSceneProjection;
uniform vec2 ScreenSize;
in vec2 texCoord;
in vec3 viewPosition;
out vec4 fragColor;
void main(){
    vec2 uv=gl_FragCoord.xy/ScreenSize;
    float depth=texelFetch(SceneDepth,ivec2(gl_FragCoord.xy),0).r;
    vec4 scene=InverseSceneProjection*vec4(uv*2.0-1.0,depth*2.0-1.0,1.0);
    if(depth<0.999999 && abs(scene.z/scene.w)<abs(viewPosition.z))discard;
    vec4 colour=texture(Sampler0,texCoord);
    if(colour.a<=0.001)discard;
    fragColor=colour;
}
