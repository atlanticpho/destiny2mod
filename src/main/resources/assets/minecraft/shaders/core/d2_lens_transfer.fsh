#version 150
uniform sampler2D Sampler0;
uniform float TransferMode;
in vec2 texCoord;
out vec4 fragColor;
void main(){
    // Pixel centres are unchanged: neither stage resamples nor blurs the scene.
    vec4 c=texelFetch(Sampler0,ivec2(gl_FragCoord.xy),0);
    if(TransferMode<.5)c.rgb=mix(c.rgb/12.92,pow((c.rgb+.055)/1.055,vec3(2.4)),greaterThan(c.rgb,vec3(.04045)));
    else{c.rgb=max(c.rgb,vec3(0));c.rgb=mix(c.rgb*12.92,1.055*pow(c.rgb,vec3(1.0/2.4))-.055,greaterThan(c.rgb,vec3(.0031308)));}
    fragColor=c;
}
