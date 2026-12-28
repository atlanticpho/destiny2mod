#version 150
uniform sampler2D Sampler0,SurfaceMask,SurfaceNormal,DetailColor,DetailNormal,SurfaceDetail;
uniform int Layered;
in vec3 eyePosition,eyeNormal,worldLight;
in vec2 uv;
out vec4 fragColor;
float sat(float x){return clamp(x,0.,1.);}
float peak(vec3 x){return max(x.r,max(x.g,x.b));}
vec3 unit(vec3 v){return v*inversesqrt(max(1.e-14,dot(v,v)));}
// The original entity-colour pass stores sRGB bytes in a linear BC view.
vec3 baseColor(vec2 p){
    vec3 c=texture(Sampler0,p).rgb;
    return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(.04045,c));
}
void main(){
    // MC vertex streams contain skinned normals and UVs, without tangents.
    vec3 n=unit(eyeNormal),v=unit(-eyePosition);
    vec3 x=dFdx(eyePosition),y=dFdy(eyePosition);
    vec2 a=dFdx(uv),b=dFdy(uv);
    float orient=sign(a.x*b.y-b.x*a.y);
    vec3 t=unit((x*b.y-y*a.y)*orient),bt=unit((y*a.x-x*b.x)*orient);
    float distanceToEye=length(eyePosition);
    vec4 mask=texture(SurfaceMask,uv);
    vec3 normalMap=texture(SurfaceNormal,uv).rgb;
    vec2 local=normalMap.xy*1.9921875-1.;
    float smoothness=min(sat(normalMap.z+.4),min(.85,2.*mask.g));
    vec3 albedo=baseColor(uv);
    vec3 emission;
    if(Layered==0){
        float strength=1.5+11.*sat((distanceToEye-6.)/44.);
        emission=vec3(.035601314,.10946171,.3662526)*strength*mask.r;
    }else{
        float facing=dot(v,n);
        float denom=(facing<0.?-1.:1.)*max(.0001,abs(facing));
        vec2 shift=.025*vec2(dot(v,t),dot(v,bt))/denom;
        vec3 under=baseColor(uv-shift);
        vec3 pattern=texture(DetailColor,5.*(uv-shift)).rgb;
        albedo=mix(mix(albedo,under,mask.r),pattern,mask.r);
        float response=sat(1.65*mask.r-.15);
        vec3 glow=mix(vec3(0.,.025667237,.14658621)*response,vec3(.021715287,.034604773,.10819547),
                      response*step(pattern.r,.05));
        emission=glow*(1.8+45.*sat((distanceToEye-2.)/73.));
        vec3 detail=texture(DetailNormal,5.*uv-shift).rgb;
        local+=(detail.xy*1.9921875-1.)*mask.r;
        float detailSmooth=texture(SurfaceDetail,10.*uv).g;
        float smoothMask=mix(mix(detailSmooth,mask.g,mask.a),clamp(3.*mask.g-1.,0.,.85),mask.a);
        smoothness=min(smoothMask,min(sat(normalMap.z+.4),sat(detail.z+.4)));
    }
    vec3 perturbed=unit(t*local.x+bt*local.y+n*sqrt(max(0.,1.-dot(local,local))));
    float weight=1.-sat(peak(albedo+emission)-1.);
    // MC forward lighting. The source deferred light buffers are unavailable.
    float facing=sat(dot(perturbed,v));
    vec3 light=worldLight*worldLight;
    vec3 lit=albedo*weight*light*(.6+.4*facing)+emission;
    lit+=light*mask.b*smoothness*pow(facing,16.);
    fragColor=vec4(pow(max(lit,vec3(0.)),vec3(1./2.2)),1.);
}
