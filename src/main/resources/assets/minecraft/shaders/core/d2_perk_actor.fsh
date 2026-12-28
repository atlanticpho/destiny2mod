#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform vec4 Motion;
uniform vec3 Tint;
uniform vec3 Tint2;
uniform vec3 State;
in vec2 uv;
out vec4 fragColor;

// MC forward transfer. State = material path, elapsed ticks, phase opacity.
void main() {
    int mode = int(State.x);
    float t = State.y * .05;
    float alpha = State.z;
    vec3 rgb = Tint;
    if (mode == 0) {
        float mask = texture(Sampler0, uv).r;
        vec3 flow = texture(Sampler1, fract(uv + vec2(t, -t) * .15)).rgb;
        rgb = .5 * Tint * mask + Tint2 * flow;
    } else if (mode == 1) {
        float n = texture(Sampler0, fract(uv - vec2(t, 0.0))).r;
        alpha *= .42 * smoothstep(.25, .86, n);
        rgb = mix(Tint, Tint2, n);
    } else if (mode == 3) {
        rgb = mix(Tint, Tint2, uv.y);
    } else if (mode == 4) {
        float a = texture(Sampler0, fract(uv - vec2(t, 0))).r;
        float b = texture(Sampler1, fract(uv + vec2(0, t))).r;
        alpha *= smoothstep(.1, .75, a * b);
        rgb = mix(Tint2, Tint, a);
    } else if (mode == 5) {
        alpha *= texture(Sampler0, uv).r;
        rgb *= min(10.0, 1.0 / max(.001, Tint.r));
    } else if (mode == 6) {
        // Native MRT base colour is modulated by the particle weight.
        alpha *= .65;
    } else if (mode == 10 || mode == 11) {
        // 80C3F620 and 80C352B3 output paired positive/negative displacement.
        // MC resolves the signed vector against the pre-effect scene colour.
        vec2 delta;
        if (mode == 10) {
            float mask = .5 * texture(Sampler1,uv).r;
            vec3 emission = Tint * Motion.x;
            float luma = dot(emission,vec3(.30,.59,.11));
            delta = (mix(vec2(luma),emission.xy,.55)*2.-1.)*.01*mask;
        } else {
            float mask = pow(texture(Sampler1,uv).r,2.2);
            delta = (texture(Sampler0,fract(uv+Motion.zw)).rg*2.-1.)*Motion.x*mask;
        }
        vec2 screen = gl_FragCoord.xy / vec2(textureSize(Sampler3,0));
        vec2 shift = clamp(delta*alpha,vec2(-1.),vec2(1.));
        if (dot(shift,shift)<1.e-10) discard;
        fragColor=vec4(texture(Sampler3,clamp(screen+shift,vec2(0.),vec2(1.))).rgb,1.);
        return;
    } else if (mode == 7 || mode == 12) {
        // 80C34FE9. Forward adapter omits scene-depth and deferred lighting.
        vec2 warp = texture(Sampler2, fract(uv + Motion.zw)).rg - .5;
        float mask = texture(Sampler3, fract(uv + warp * .2)).r;
        float contour = mode == 7 ? max(0.,1.-abs(uv.y-.416)*2.59740305)
                                  : max(0.,1.-abs(uv.y-.5)*2.);
        alpha *= clamp((mask * Motion.x + Motion.y) * contour, 0., 1.);
        vec2 offset = texture(Sampler1, uv).rg - .5;
        float coord = texture(Sampler1, fract(uv + offset)).r;
        float ice = texture(Sampler0, vec2(coord, 0.)).r;
        rgb = (ice * Tint + Tint2) * 100.;
        if (mode == 12) rgb *= vec3(.379447013,.459421009,1.);
    } else if (mode == 8) {
        float x = max(0., 1. - length(uv - .5) * 4.238091) - Motion.y;
        float band = clamp(min(1. + x * 2.857143, 1. - x * 10.), 0., 1.);
        alpha *= .5 * texture(Sampler0, uv).r;
        vec3 emission = Tint * band * Motion.x;
        rgb = mix(vec3(dot(emission, vec3(.3, .59, .11))), emission, .55);
    } else if (mode == 9) {
        alpha *= texture(Sampler0, uv).r;
        rgb *= Motion.x;
    }
    // Forward LDR output cannot store source HDR peaks. Preserve channel ratios.
    if (mode >= 7) rgb /= max(1., max(rgb.r, max(rgb.g, rgb.b)));
    if (alpha <= .001) discard;
    fragColor = vec4(pow(max(rgb, vec3(0)), vec3(1.0/2.2)), alpha);
}
