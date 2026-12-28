#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec4 ColorModulator;
uniform vec4 Focus;
uniform vec2 Clip;
uniform vec4 Weight;
uniform vec3 Offset;
uniform vec2 Canvas;
in vec2 uv;
out vec4 fragColor;

// MC compositor. The original four distances describe actor-space depth.
// Blur the premultiplied silhouette in two axes, keeping the original depth
// for both passes. Cleared samples can contain an additive hand effect.
float defocus(float depth) {
    if (depth >= 1.0) return 1.0;
    float z = Clip.x * Clip.y / mix(Clip.y,Clip.x,depth);
    float front = Focus.x < Focus.y ? 1.0-smoothstep(Focus.x,Focus.y,z) : 0.0;
    return max(front,smoothstep(Focus.z,Focus.w,z));
}
void main() {
    float depth=texture(Sampler1,uv).r;
    float blur=defocus(depth);
    vec4 center=texture(Sampler0,uv);
    if (blur<=0.0 || (depth>=1.0 && any(greaterThan(center.rgb,vec3(center.a))))) {
        fragColor=center*ColorModulator;
        return;
    }
    vec4 color=center*Weight.w;
    float total=Weight.w;
    for(int i=0;i<3;i++) {
        for(int direction=-1;direction<=1;direction+=2) {
            vec2 at=uv+Canvas*(Offset[i]*blur*float(direction));
            float z=texture(Sampler1,at).r;
            float weight=Weight[i]*defocus(z);
            vec4 sampleColor=texture(Sampler0,at);
            if(z>=1.0 && sampleColor.a==0.0)sampleColor=vec4(0);
            color+=weight*sampleColor;
            total+=weight;
        }
    }
    fragColor=ColorModulator*(color/total);
}
