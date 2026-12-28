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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).zwxy;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).zwxy;r6.zw=nativeValue13.zw;
vec4 nativeValue14=sourceSat((r3).wwww);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x3faa2574u)));r7.yw=nativeValue15.yw;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbee262ccu,0x3ec03409u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3de733ecu,0xbfbe45ddu)));r0.zw=nativeValue16.zw;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r8.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(fma((r0).zzzz,(r8).xxxx,(r7).wwww));r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3dccccceu,0x3dccccceu,0x3dccccceu,0x3dccccceu)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r9.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r5).zzxy);r8.yzw=nativeValue20.yzw;
vec4 nativeValue21=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40071c71u,0x40071c71u,0x40071c71u,0x40071c71u)));r0.z=nativeValue21.z;
vec4 nativeValue22=sourceSat(fma((r0).wwww,(r8).xxxx,(r0).zzzz));r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r8).zzwz,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0xbe800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3fc00000u,0x00000000u)));r10.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).zzzz)*((r10).zzzz);r11.x=nativeValue25.x;
vec4 nativeValue26=sourceSat((r2).xxxx);r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe199998u,0xbe199998u,0xbe199998u,0xbe199998u)),uintBitsToFloat(uvec4(0xbe99999au,0xbe99999au,0xbe99999au,0xbe99999au)));r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4008c076u,0x3dc93b7eu,0x3feb042eu,0x00000000u)),uintBitsToFloat(uvec4(0x3f7ea359u,0xbd874320u,0xc02b0432u,0x00000000u)));r12.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f9573b0u,0xbe27de94u,0xbea66666u)),uintBitsToFloat(uvec4(0x00000000u,0xbe4c99f2u,0x3f800000u,0xbeb33333u)));r13.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=fma((r12).xyzx,(r8).xxxx,(r13).xyzx);r12.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e97e4bdu,0x3f800000u,0x00000000u))))*0xffffffffu);r13.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r13).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r14.xyw=nativeValue32.xyw;
vec4 nativeValue33=((r14).ywwy)+((r14).xywx);r13.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r13).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r13.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r13.xyz=nativeValue35.xyz;
vec4 nativeValue36=fract((r13).xyzx);r13.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r12).xxxy)*((r13).xxxy);r8.zw=nativeValue37.zw;
vec4 nativeValue38=((r8).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r8.zw=nativeValue38.zw;
vec4 nativeValue39=((r8).wwww)+((r8).zzzz);r0.w=nativeValue39.w;
vec4 nativeValue40=fma((r13).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue40.w;
vec4 nativeValue41=sourceSat(fma((r14).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*((r0).zzzz);r11.y=nativeValue42.y;
vec4 nativeValue43=sourceMax((r12).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r11.z=nativeValue43.z;
vec4 nativeValue44=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3fd66666u,0x3fd66666u,0x3fd66666u,0x3fd66666u)));r0.y=nativeValue44.y;
vec4 nativeValue45=sourceSat(fma((r13).wwww,(r8).xxxx,(r0).yyyy));r0.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x41980000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r11.w=nativeValue46.w;
vec4 nativeValue47=sourceSat((r6).wwww);r12.y=nativeValue47.y;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue48.x;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x00000000u));r7.xz=nativeValue49.xz;
uint nativeUavAddress50=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress50<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress50]=(r7).zzxy;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r13.xyzw=nativeValue51.xyzw;
uint nativeUavAddress52=(floatBitsToUint((r13).xxxx)).x;
if(nativeUavAddress52<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress52]=(r1).xyzw;
uint nativeUavAddress53=(floatBitsToUint((r13).yyyy)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r3).xyzw;
vec4 nativeValue54=(r4).xxxx;r10.w=nativeValue54.w;
uint nativeUavAddress55=(floatBitsToUint((r13).zzzz)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r10).xyyw;
vec4 nativeValue56=(r4).yyyz;r7.zw=nativeValue56.zw;
uint nativeUavAddress57=(floatBitsToUint((r13).wwww)).x;
if(nativeUavAddress57<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress57]=(r7).xyzw;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=(r8).yyyy;r9.x=nativeValue59.x;
vec4 nativeValue60=(r7).yyyy;r9.y=nativeValue60.y;
vec4 nativeValue61=(r5).wwww;r9.w=nativeValue61.w;
uint nativeUavAddress62=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r9).xyzw;
uint nativeUavAddress63=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r11).xyzw;
vec4 nativeValue64=(r4).wwww;r12.x=nativeValue64.x;
vec4 nativeValue65=(r5).zzzw;r12.zw=nativeValue65.zw;
uint nativeUavAddress66=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r12).xyzw;
vec4 nativeValue67=(r2).xxxy;r5.zw=nativeValue67.zw;
uint nativeUavAddress68=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r5).xyzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))));r0.y=nativeValue69.y;
vec4 nativeValue70=(r2).zwzz;r6.xy=nativeValue70.xy;
uint nativeUavAddress71=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
