#version 150
uniform sampler2D Sampler0;
in vec2 uv;
out vec4 fragColor;
void main(){
    vec3 light=texture(Sampler0,uv).rgb;
    float peak=max(light.r,max(light.g,light.b));
    fragColor=vec4(pow(max(light/(1.0+peak),vec3(0)),vec3(1.0/2.2)),0);
}
