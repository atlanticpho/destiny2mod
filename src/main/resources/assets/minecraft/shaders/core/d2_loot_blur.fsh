#version 150
uniform sampler2D Sampler0;
uniform vec2 Direction;
uniform float Extract;
in vec2 uv;
out vec4 fragColor;
vec3 readLight(vec2 p){
    vec3 c=texture(Sampler0,p).rgb;
    float peak=max(c.r,max(c.g,c.b));
    return Extract>.5?c*max(0.0,peak-1.0)/max(peak,.00001):c;
}
void main(){
    vec3 c=readLight(uv)*.227027;
    c+=(readLight(uv+Direction*1.384615)+readLight(uv-Direction*1.384615))*.316216;
    c+=(readLight(uv+Direction*3.230769)+readLight(uv-Direction*3.230769))*.070270;
    fragColor=vec4(c,0);
}
