#version 150
// 80CF7DF5 material. Use MC depth testing and neutral scene exposure.
uniform sampler2D Noise,Palette,Mask,Edge;
uniform vec4 Control0,Control1,Control3,Control4,Control5;
in vec3 cameraDelta,normal;
in vec2 uv;
out vec4 fragColor;

void main(){
    float a=clamp(texture(Mask,uv*Control0.xy+Control0.zw).r*.9+.05,0.,1.)*texture(Edge,uv).r;
    float facing=abs(dot(normalize(normal),normalize(cameraDelta)));
    a*=clamp(length(cameraDelta)*.363636-.090909,0.,1.)*clamp(11.-20.*facing*facing,0.,1.);
    a=pow(max(a,0.),1./2.25);
    float x=clamp(texture(Noise,uv*Control1.xy+Control1.zw).r*.988+.000948,0.,1.);
    float m=max(0.,(clamp(texture(Palette,vec2(x,.9)).r*1.132-.066,0.,1.)-2.51188652e-7)*1.00000024);
    if(a*m<1e-6)discard;
    float rim=pow(1.-min(facing,1.),3.5);
    float fade=clamp((1.-mix(rim,1.-rim,.02))*Control4.x+Control4.y,0.,1.);
    fragColor=vec4(10.*(1.-fade)*Control3.rgb*Control5.y*m*a,0.);
}
