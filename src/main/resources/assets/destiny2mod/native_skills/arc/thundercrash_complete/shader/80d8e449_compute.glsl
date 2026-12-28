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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0762763u,0x45c474c5u,0xbe128a61u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0xc41d7fa0u,0x3ea7c632u,0x00000000u)));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3e851eb8u,0x00000000u,0x3d8888b5u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r7).xxxx),uvec4(0u)));r0.z=nativeValue15.z;
vec4 nativeValue16=sourceSat(vec4(dot(((r0).zzzz).xy,((r6).xxxx).xy)));r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40333333u,0x40333333u,0x40333333u,0x40333333u)),uintBitsToFloat(uvec4(0x3f99999au,0x3f99999au,0x3f99999au,0x3f99999au)));r8.z=nativeValue17.z;
vec4 nativeValue18=sourceSat((r1).wwww);r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40892492u,0x40892492u,0x40892492u,0x40892492u)));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e6eeed9u,0x3f800000u,0x3d5a73b4u))))*0xffffffffu);r9.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r10).ywwy)+((r10).xywx);r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r9).xyzx);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).wwww)*((r9).xxxx);r9.x=nativeValue26.x;
vec4 nativeValue27=((r9).xxxy)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r6.xw=nativeValue27.xw;
vec4 nativeValue28=((r6).wwww)+((r6).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r0).wwww,uintBitsToFloat(uvec4(0x3eb33333u,0x3e7fffffu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3e4ccccdu,0x3f800000u,0x00000000u)));r10.xyz=nativeValue32.xyz;
vec4 nativeValue33=sourceSat((r5).zzzz);r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0x3cf5c290u,0x3cf5c290u,0x3cf5c290u,0x3cf5c290u)),uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r0.w=nativeValue34.w;
vec4 nativeValue35=sourceSat(fma((C_cb0[1]).yyyy,uintBitsToFloat(uvec4(0x3e92491bu,0x3e92491bu,0x3e92491bu,0x3e92491bu)),uintBitsToFloat(uvec4(0xbedb6da8u,0xbedb6da8u,0xbedb6da8u,0xbedb6da8u))));r6.x=nativeValue35.x;
vec4 nativeValue36=fma((r6).xxxx,uintBitsToFloat(uvec4(0x4013cf3eu,0x3f496d2bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e5a4b55u,0x00000000u,0x00000000u)));r9.xy=nativeValue36.xy;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e0f5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r11).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue38.xyw;
vec4 nativeValue39=((r11).ywwy)+((r11).xywx);r11.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue41.xyz;
vec4 nativeValue42=fract((r11).xyzx);r11.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r9).xxxy)*((r11).xxxy);r6.xw=nativeValue43.xw;
vec4 nativeValue44=((r6).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r6.xw=nativeValue44.xw;
vec4 nativeValue45=((r6).wwww)+((r6).xxxx);r6.x=nativeValue45.x;
vec4 nativeValue46=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue46.x;
vec4 nativeValue47=fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx);r6.x=nativeValue47.x;
vec4 nativeValue48=sourceMin((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue48.x;
vec4 nativeValue49=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r6.x=nativeValue49.x;
vec4 nativeValue50=((r0).wwww)*((r6).xxxx);r8.w=nativeValue50.w;
vec4 nativeValue51=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbd272eaeu,0x00000000u,0x00000000u,0xbe856495u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3d9b8e4cu)));r6.xw=nativeValue51.xw;
vec4 nativeValue52=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=fma((r6).yyyz,(r0).yyyy,(r6).xxxw);r0.yw=nativeValue53.yw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r7).yzwy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue55.xy;
vec4 nativeValue56=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue56.xy;
vec4 nativeValue57=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue57.xy;
vec4 nativeValue58=fract((r6).xyxx);r6.xy=nativeValue58.xy;
vec4 nativeValue59=((r0).yyyw)*((r6).xxxy);r0.yw=nativeValue59.yw;
vec4 nativeValue60=((r0).yyyw)+((r0).yyyw);r0.yw=nativeValue60.yw;
vec4 nativeValue61=sourceSat(((r0).wwww)+((r0).yyyy));r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*(uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x42480000u)));r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc1960000u,0xc1960000u,0xc1960000u,0xc1960000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue63.z;
vec4 nativeValue64=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r9).wwww),uvec4(0u)));r0.w=nativeValue64.w;
vec4 nativeValue65=sourceSat(vec4(dot(((r0).wwww).xy,((r0).zzzz).xy)));r0.z=nativeValue65.z;
vec4 nativeValue66=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue66.z;
vec4 nativeValue67=((r0).zzzz)*((r0).yyyy);r6.x=nativeValue67.x;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue68.x;
uint nativeUavAddress69=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r1).xyzw;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue70.xyzw;
uint nativeUavAddress71=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r3).xyzw;
vec4 nativeValue72=(r4).xxxx;r10.w=nativeValue72.w;
uint nativeUavAddress73=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r10).xyzw;
vec4 nativeValue74=(r4).yzyy;r8.xy=nativeValue74.xy;
uint nativeUavAddress75=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r8).xyzw;
vec4 nativeValue76=(r4).wwww;r6.y=nativeValue76.y;
vec4 nativeValue77=(r5).zzzw;r6.zw=nativeValue77.zw;
uint nativeUavAddress78=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r6).xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue79.yz;
vec4 nativeValue80=(r2).zzzw;r5.zw=nativeValue80.zw;
uint nativeUavAddress81=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r5).xyzw;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue82.zw;
uint nativeUavAddress83=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
