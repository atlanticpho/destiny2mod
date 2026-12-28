// Original common PlayerGear MRT0/MRT2 producer (e.g. latest 80CF5F7B).
// Source gstack.R belongs to the packed o2.y expression. Scene auxiliary glow is separate.
void nativeDyeGbuffer(vec3 rawColor,vec3 rawEmission,float sourceAo,out vec3 color,out float emissionCode){
    float gain=1.0-clamp(max(rawColor.r+rawEmission.r,max(rawColor.g+rawEmission.g,rawColor.b+rawEmission.b))-1.0,0.0,1.0);
    vec3 combined=rawColor*gain+rawEmission;
    color=combined/max(1.0,max(combined.r,max(combined.g,combined.b)));
    float peak=max(0.0,max(rawEmission.r,max(rawEmission.g,rawEmission.b)));
    emissionCode=.5*(clamp(sourceAo,0.0,1.0)+clamp(log2(peak+.0078125)*.0769230798+.538461566,0.0,1.0));
}
