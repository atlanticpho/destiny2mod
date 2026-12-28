// Bow forward PS core. Texture arguments are original SRV-linear samples.
// Native scene fog / visibility and exposure are explicit MC adapters of one.
vec4 sourceBowArrow(vec2 uv,vec3 N,vec3 V,vec4 c[19]){
    float a=clamp(c[8].y*abs(uv.x+c[8].z)+c[8].x,0.0,1.0);
    a=min(1.0,exp2(log2(a)*c[9].x));
    float b=clamp(c[13].y*abs(uv.x+c[13].z)+c[13].x,0.0,1.0);
    b=min(1.0,exp2(log2(b)*c[14].x));
    float cosine=dot(V,N);cosine*=cosine;
    vec3 rgb=((c[10].rgb+c[11].rgb*a)*clamp(cosine*c[12].x+c[12].y,0.0,1.0)
             +(c[15].rgb+c[16].rgb*b)*clamp(cosine*c[17].x+c[17].y,0.0,1.0))*c[18].x;
    if(all(lessThan(rgb,vec3(9.99999997e-7))))discard;
    return vec4(rgb,0.0);
}
vec4 sourceBowBody(vec2 uv,vec4 texel,vec4 color,vec4 c[16]){
    vec4 value=(texel*c[12]*color.x+(uv.x<=c[10].x?c[8]:c[9])*color.y+c[13]*color.z)*c[14];
    value.rgb*=c[15].x;
    vec3 rgb=value.rgb*value.a;
    if(all(lessThan(rgb,vec3(9.99999997e-7))))discard;
    return vec4(rgb,0.0);
}
vec4 sourceBowTripleFlow(vec2 uv,vec4 color,float mask5,float mask6,vec4 c[21]){
    float strength=clamp((c[12].x*clamp(mask5,0.0,1.0)+c[11].x)*mask6*c[14].x+c[14].y,0.0,1.0);
    vec4 tint=color*c[17].x+c[17].y;
    vec4 value=(uv.x>0.0?c[16]*strength+c[15]:c[19]*strength+c[18])*tint;
    if(uv.y>1.0)value=vec4(0.0);
    value.rgb*=c[20].x;vec3 rgb=value.rgb*value.a;
    if(all(lessThan(rgb,vec3(9.99999997e-7))))discard;
    return vec4(rgb,0.0);
}
