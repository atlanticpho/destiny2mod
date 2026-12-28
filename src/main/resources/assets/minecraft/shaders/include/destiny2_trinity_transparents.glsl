// 80CFA91E, original t2.z * t26.r forward emission and alpha. Global
// ambient luminance/exposure/screen visibility are explicit unit MC adapters.
vec4 sourceTrinityPulse(float plateMask,float noise){
    float value=noise*Cb10.x+Cb10.y;
    vec3 color=Cb8.rgb*value;
    color=plateMask*color;
    vec3 emission=Cb11.x*color;
    emission=Cb13.x*emission;
    float alpha=Cb13.x*(Cb12.x*plateMask);
    return vec4(emission*alpha,alpha*clamp(Cb14.x,0.0,1.0));
}
