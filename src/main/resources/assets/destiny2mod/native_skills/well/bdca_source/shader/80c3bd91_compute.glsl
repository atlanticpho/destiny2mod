#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}
uint sourceFtou(float a){if(isnan(a)||a<=0.0)return 0u;if(a>=4294967296.0)return 0xffffffffu;return uint(a);}
uvec4 sourceFtou(vec4 a){return uvec4(sourceFtou(a.x),sourceFtou(a.y),sourceFtou(a.z),sourceFtou(a.w));}
uint sourceUdiv(uint a,uint b){return b==0u?0xffffffffu:a/b;}
uint sourceUrem(uint a,uint b){return b==0u?0xffffffffu:a%b;}
uvec4 sourceUdiv(uvec4 a,uvec4 b){return uvec4(sourceUdiv(a.x,b.x),sourceUdiv(a.y,b.y),sourceUdiv(a.z,b.z),sourceUdiv(a.w,b.w));}
uvec4 sourceUrem(uvec4 a,uvec4 b){return uvec4(sourceUrem(a.x,b.x),sourceUrem(a.y,b.y),sourceUrem(a.z,b.z),sourceUrem(a.w,b.w));}
uint sourceBfi(uint width,uint offset,uint insertValue,uint original){width&=31u;offset&=31u;uint mask=width==0u?0u:((1u<<width)-1u)<<offset;return (original&~mask)|((insertValue<<offset)&mask);}
uvec4 sourceBfi(uvec4 w,uvec4 o,uvec4 i,uvec4 b){return uvec4(sourceBfi(w.x,o.x,i.x,b.x),sourceBfi(w.y,o.y,i.y,b.y),sourceBfi(w.z,o.z,i.z,b.z),sourceBfi(w.w,o.w,i.w,b.w));}

void d2SourceCompute(){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yxzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f36908au,0xbfac2353u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbebc93eau,0x3f800000u)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(fma((r0).zzzz,(r0).yyyy,(r0).wwww));r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r5.z=nativeValue16.z;
vec4 nativeValue17=sourceSat((r4).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe7286b6u,0xc00f286bu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3fbca1b6u,0x3f800000u)));r0.zw=nativeValue18.zw;
vec4 nativeValue19=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat(fma((r0).zzzz,(r0).yyyy,(r0).wwww));r0.y=nativeValue20.y;
vec4 nativeValue21=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((C_cb0[4]).wwww,uintBitsToFloat(uvec4(0x3e12491bu,0x3e12491bu,0x3e12491bu,0x3e12491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat((r1).wwww);r0.z=nativeValue25.z;
vec4 nativeValue26=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e2fca00u,0xbfda5a57u,0x3e4dc8b8u,0x4126a18fu)),uintBitsToFloat(uvec4(0x3f08c22fu,0x3f800000u,0xbf9df71fu,0xc1bb749cu)));r6.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma((r6).xxxx,(r0).wwww,(r6).yyyy));r6.x=nativeValue28.x;
vec4 nativeValue29=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r6.x=nativeValue29.x;
vec4 nativeValue30=((r0).yyyy)*((r6).xxxx);r5.w=nativeValue30.w;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x41794c19u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0xc02411bau,0x00000000u,0x00000000u)));r6.xy=nativeValue31.xy;
vec4 nativeValue32=fma((r6).zzzw,(r0).wwww,(r6).xxxy);r0.yw=nativeValue32.yw;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f18bf2bu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue35.xy;
vec4 nativeValue36=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue36.xy;
vec4 nativeValue37=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue37.xy;
vec4 nativeValue38=fract((r6).xyxx);r6.xy=nativeValue38.xy;
vec4 nativeValue39=((r0).yywy)*((r6).xxyx);r0.yz=nativeValue39.yz;
vec4 nativeValue40=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue40.yz;
vec4 nativeValue41=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*(uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x43fa0000u)));r6.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue43.x;
uint nativeUavAddress44=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress44<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress44]=(r1).xyzw;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue45.xyzw;
uint nativeUavAddress46=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress46<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress46]=(r2).xyzw;
vec4 nativeValue47=(r3).xyxx;r5.xy=nativeValue47.xy;
uint nativeUavAddress48=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress48<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress48]=(r5).xyzw;
vec4 nativeValue49=(r3).zzwz;r6.yz=nativeValue49.yz;
vec4 nativeValue50=(r4).yyyy;r6.w=nativeValue50.w;
uint nativeUavAddress51=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress51<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress51]=(r6).xyzw;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue52.yzw;
uint nativeUavAddress53=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
