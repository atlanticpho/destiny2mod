// Full original PS80CFA916 / 80CFA91B. Raw source mask/normal/stack,
// factory detail normals and original cube mips; scene externs explicitly unit.
uniform samplerCube TrinityEnvironment;
uniform vec4 Gear1,Gear2,Gear11,Gear15,Gear17;
// Keep the original anisotropic footprint and sampler bias. On AMD GL the
// implicit fractional mip blend is coarser than the original D3D sampler.
// Bias-only integer-level samples keep the original derivatives/tap locations;
// scaling derivatives or textureLod would change that anisotropic footprint.
// Query .y is the original unclamped lambda, including the bound sampler bias.
vec4 trinityPlateSample(sampler2D plate,vec2 uv){
    float lambda=textureQueryLOD(plate,uv).y;
    vec4 lo=texture(plate,uv,floor(lambda)-lambda);
    vec4 hi=texture(plate,uv,ceil(lambda)-lambda);
    return mix(lo,hi,fract(lambda));
}
vec3 trinityNormal(vec4 stack,vec4 decode){
    vec2 q=texCoord*Gear1.xy+Gear1.zw;
    vec2 detail=texture(Sampler9,q).xy*Gear2.x+Gear2.y;
    float wear=clamp((stack.a-.188235298)*1.231884,0.0,1.0);
    wear=clamp(Gear15.y*wear+Gear15.x,0.0,1.0);
    wear=clamp(Gear15.w*wear+Gear15.z,0.0,1.0);
    float weight=mix(clamp(Gear17.y,0.0,1.0),clamp(Gear11.y,0.0,1.0),wear);
    vec2 xy=trinityPlateSample(Sampler7,texCoord).xy*decode.x+decode.y;
    xy+=detail*weight*(stack.a>=.156862751?1.0:0.0);
    vec3 tn=normalize(vec3(xy,sqrt(max(0.0,1.0-dot(xy,xy)))));
    vec3 n=normalize(viewNormal),t=normalize(vertexTangent.xyz);
    return normalize(n*tn.z+t*tn.x+cross(n,t)*vertexTangent.w*tn.y);
}
vec3 trinityCube(vec3 direction,float minimum){
    float lambda=textureQueryLOD(TrinityEnvironment,direction).y+CubeLod.x;
    float level=clamp(max(minimum,lambda)+CubeLod.x,CubeLod.y,CubeLod.z);
    return mix(textureLod(TrinityEnvironment,direction,floor(level)).rgb,
               textureLod(TrinityEnvironment,direction,ceil(level)).rgb,fract(level));
}
vec3 trinityRadial(vec2 uv,vec3 a,vec3 b,vec2 center,vec2 remap){
    return mix(a,b,clamp(length(uv-center)*remap.x+remap.y,0.0,1.0));
}
vec4 sourceTrinityGear(bool gridProgram,vec4 c[50]){
    vec3 mask=trinityPlateSample(Sampler0,texCoord).rgb;
    vec4 stack=trinityPlateSample(Sampler8,texCoord);
    vec3 normal=trinityNormal(stack,gridProgram?c[12]:c[6]);
    vec3 view=normalize(-viewPosition);
    vec3 reflected=(CameraToWorld*vec4(normal*(2.0*dot(view,normal))-view,0.0)).xyz;
    reflected=vec3(-reflected.z,reflected.x,reflected.y);
    vec3 color;float opacity,coverage,gain;
    if(!gridProgram){
        vec3 palette=trinityRadial(texCoord,c[9].rgb,c[10].rgb,c[15].xy,c[17].xy);
        vec3 env=trinityCube(reflected,c[22].x);
        env*=trinityRadial(texCoord,c[23].rgb,c[24].rgb,c[29].xy,c[31].xy);
        color=env*mask.b+palette*mask.g+mask.r*c[8].rgb+stack.b*c[32].rgb;
        color*=c[33].x;
        opacity=clamp(c[34].x+stack.g,0.0,1.0);gain=c[35].x;coverage=clamp(c[36].x,0.0,1.0);
    }else{
        vec2 q=texCoord*c[15].xy+c[15].zw;
        vec2 dx=dFdxCoarse(q),dy=dFdyCoarse(q);
        vec2 footprint=sqrt(dx*dx+dy*dy);
        vec2 band=clamp((abs(fract(q)-.5)-c[17].x)*c[16].x/max(vec2(.0001),footprint)+.5,0.0,1.0);
        float grid=1.0-min(band.x,band.y);
        float weight=clamp(c[18].y*abs(clamp(texCoord.x,0.0,1.0)+c[18].z)+c[18].x,0.0,1.0)*(1.0-stack.g);
        vec3 glow=c[14].rgb*(weight*grid);
        vec3 palette=trinityRadial(texCoord,c[20].rgb,c[21].rgb,c[26].xy,c[28].xy)*mask.g;
        vec3 env=trinityCube(reflected,c[34].x)*c[35].rgb;
        env*=trinityRadial(texCoord,c[36].rgb,c[37].rgb,c[42].xy,c[44].xy)*mask.b;
        color=env+palette*c[29].rgb+glow*c[19].rgb+stack.b*c[45].rgb;
        color*=c[46].x;
        opacity=clamp(c[47].x+stack.g,0.0,1.0);gain=c[48].x;coverage=clamp(c[49].x,0.0,1.0);
    }
    color*=gain;opacity*=gain;
    return vec4(color*opacity,opacity*coverage);
}
