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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zwxy;r4.zw=nativeValue11.zw;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc52b77beu,0x402e5697u,0x00000000u,0x3f3ad14au)),uintBitsToFloat(uvec4(0x43b92f67u,0xc08d8093u,0x00000000u,0x3f77d8f1u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r5).xyxx,(r0).zzzz,(r5).zwzz);r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3db851ecu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue18.zw;
vec4 nativeValue19=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue19.zw;
vec4 nativeValue20=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue20.zw;
vec4 nativeValue21=fract((r5).zzzw);r5.zw=nativeValue21.zw;
vec4 nativeValue22=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue22.xy;
vec4 nativeValue23=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue23.xy;
vec4 nativeValue24=sourceSat(((r5).yyyy)+((r5).xxxx));r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r5.y=nativeValue25.y;
vec4 nativeValue26=sourceSat((r3).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe7286b6u,0xc00f286bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fbca1b6u,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue27.xy;
vec4 nativeValue28=((r0).wwww)*((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=sourceSat(fma((r6).xxxx,(r0).wwww,(r6).yyyy));r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0x3c1374bcu,0x3c1374bcu,0x3c1374bcu,0x3c1374bcu)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue30.w;
vec4 nativeValue31=sourceSat(fma((C_cb0[6]).xxxx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r6.x=nativeValue31.x;
vec4 nativeValue32=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.x=nativeValue32.x;
vec4 nativeValue33=((r0).wwww)*((r6).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e2fca00u,0xbfda5a57u,0x41d4b798u,0x3e3b2789u)),uintBitsToFloat(uvec4(0x3f08c22fu,0x3f800000u,0xc15bc4e5u,0x3f01274eu)));r6.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=sourceSat(fma((r6).xxxx,(r0).zzzz,(r6).yyyy));r6.x=nativeValue35.x;
vec4 nativeValue36=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r6.x=nativeValue36.x;
vec4 nativeValue37=((r0).wwww)*((r6).xxxx);r5.z=nativeValue37.z;
vec4 nativeValue38=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbfcc639du,0xbea1d063u,0xc016d118u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f68d60au,0xc02a234fu,0x40e6d8c7u)));r7.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=fma((r6).zwzz,(r0).zzzz,(r7).xyxx);r6.xy=nativeValue39.xy;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e947ae1u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r8).yyyz)+((r8).xxxy);r6.zw=nativeValue42.zw;
vec4 nativeValue43=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue43.zw;
vec4 nativeValue44=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue44.zw;
vec4 nativeValue45=fract((r6).zzzw);r6.zw=nativeValue45.zw;
vec4 nativeValue46=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue46.xy;
vec4 nativeValue47=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue47.xy;
vec4 nativeValue48=sourceSat(((r6).yyyy)+((r6).xxxx));r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).wwww)*(uintBitsToFloat(uvec4(0x42b40000u,0x42b40000u,0x42b40000u,0x42b40000u)));r5.w=nativeValue49.w;
vec4 nativeValue50=sourceSat((uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)))*((C_cb0[4]).xxxx));r0.w=nativeValue50.w;
vec4 nativeValue51=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f83e0f8u,0x3fa24f2bu,0x3f389d8cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbda0ac7eu,0x3e8ec4e7u,0x00000000u)));r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ea8f5c3u,0x3f2740d5u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=fract((r8).xyzx);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r6).xyzx)*((r8).xyzx);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue59.xy;
vec4 nativeValue60=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue60.w;
vec4 nativeValue61=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue61.w;
vec4 nativeValue62=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)+(uintBitsToFloat(uvec4(0x80000000u,0xbeaaaa9fu,0xbf2aaab0u,0x00000000u)));r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=sourceSat(((r6).xyzx)*(uintBitsToFloat(uvec4(0x4040000du,0x403fffe7u,0x4040000cu,0x00000000u))));r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3e2efdcau,0x3f02b442u,0xbf54c4f0u,0x00000000u)));r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3e62923eu,0xbe84b8e1u,0xbe9f3adeu,0x00000000u)));r9.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r6).yzyy)*(uintBitsToFloat(uvec4(0xbf2327aau,0xbc82d7b6u,0x00000000u,0x00000000u)));r6.xy=nativeValue67.xy;
vec4 nativeValue68=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u))).xyz,((r8).xyzx).xyz));r8.x=nativeValue68.x;
vec4 nativeValue69=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u))).xyz,((r9).xyzx).xyz));r8.y=nativeValue69.y;
vec4 nativeValue70=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r6).xyxx).xy));r8.z=nativeValue70.z;
vec4 nativeValue71=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc0eb77e8u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x40200f5au,0x00000000u,0x00000000u)));r6.xy=nativeValue71.xy;
vec4 nativeValue72=fma((r7).zzzw,(r0).zzzz,(r6).xxxy);r0.zw=nativeValue72.zw;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3edc28f6u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue75.xy;
vec4 nativeValue76=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue76.xy;
vec4 nativeValue77=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue77.xy;
vec4 nativeValue78=fract((r6).xyxx);r6.xy=nativeValue78.xy;
vec4 nativeValue79=((r0).zzwz)*((r6).xxyx);r0.yz=nativeValue79.yz;
vec4 nativeValue80=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue80.yz;
vec4 nativeValue81=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue81.y;
vec4 nativeValue82=((r8).xyzx)+(uintBitsToFloat(uvec4(0xbe20917cu,0xbde77148u,0x00000000u,0x00000000u)));r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r0).yyyy,(r6).xyzx,uintBitsToFloat(uvec4(0x3ef36156u,0x3f1f342fu,0x3f800000u,0x00000000u)));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue84.x;
uint nativeUavAddress85=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r1).xyzw;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue86.xyzw;
uint nativeUavAddress87=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r2).xyzw;
vec4 nativeValue88=(r3).xxxx;r6.w=nativeValue88.w;
uint nativeUavAddress89=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r6).xyzw;
vec4 nativeValue90=(r3).yyyy;r5.x=nativeValue90.x;
uint nativeUavAddress91=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r5).xyzw;
vec4 nativeValue92=(r3).zwzz;r4.xy=nativeValue92.xy;
uint nativeUavAddress93=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
