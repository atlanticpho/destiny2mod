#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform vec4 Tint,SurfaceUV,DetailColour,SurfaceParams;
uniform vec4 ReflectionColour,ReflectionParams;
uniform float OpacityScale;
uniform mat4 CameraRotation;
uniform float GameTime;
in vec2 uv;
in vec3 N,T,B;
in vec3 eyePosition;
in float worldLight;
out vec4 fragColor;
vec3 linearColour(vec3 c){return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c));}
vec3 cube(vec3 r){
    vec3 a=abs(r);vec2 p;float face,major;
    if(a.x>=a.y&&a.x>=a.z){major=a.x;face=r.x>=0?0:1;p=vec2(r.x>=0?-r.z:r.z,-r.y);}
    else if(a.y>=a.z){major=a.y;face=r.y>=0?2:3;p=vec2(r.x,r.y>=0?r.z:-r.z);}
    else{major=a.z;face=r.z>=0?4:5;p=vec2(r.z>=0?r.x:-r.x,-r.y);}
    p=clamp(p/major*.5+.5,vec2(.5/64.0),vec2(1.0-.5/64.0));
    return texture(Sampler3,vec2(p.x,(p.y+face)/6.0)).rgb;
}
void main(){
    // 80A5B6E8 family: original diffuse + detail + tangent normal, s4 wrap.
    vec2 coord=uv*SurfaceUV.xy+SurfaceUV.zw;
    vec4 base=texture(Sampler0,coord);
    base.rgb=linearColour(base.rgb);
    // Original TFX output cb0[10]: (.2,1,frac(CurrentTime*.35),0).
    vec3 detail=linearColour(texture(Sampler1,uv*vec2(.2,1)+vec2(fract(GameTime*1200.0*.35),0)).rgb)*DetailColour.rgb;
    vec3 albedo=clamp(Tint.rgb*(detail*(1.0-base.rgb)+base.rgb),0.0,1.0);
    vec2 bump=texture(Sampler2,coord).rg*SurfaceParams.y+SurfaceParams.z;
    vec3 normal=normalize(T*bump.x+B*bump.y+N*sqrt(max(0.0,1.0-dot(bump,bump))));
    vec3 reflected=reflect(-normalize(-eyePosition),normal);
    vec3 world=mat3(CameraRotation)*reflected;
    vec3 env=cube(vec3(world.x,-world.z,world.y))*SurfaceParams.x;
    float grey=dot(env,vec3(.3,.589999974,.109999999));
    env=mix(vec3(grey),env,ReflectionParams.y)*ReflectionColour.rgb;
    vec3 baseLight=albedo*SurfaceParams.w;
    vec3 rgb=(baseLight+(baseLight*ReflectionParams.z+ReflectionParams.w)*env*ReflectionParams.x*ReflectionColour.a)*worldLight;
    float alpha=clamp(base.a*SurfaceParams.x,0.0,1.0)*OpacityScale;
    if(alpha<.000001)discard;
    fragColor=vec4(max(rgb,vec3(0))*alpha,alpha);
}
