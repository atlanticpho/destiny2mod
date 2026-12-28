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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).wxyz;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).wxyz;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue12.yz;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zxyw;r7.yz=nativeValue14.yz;
vec4 nativeValue15=fma((r5).zwxz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue15.xyz;
vec4 nativeValue16=sourceSat((r4).xxxx);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4357f59fu,0x41c80000u,0x43ffe976u)),uintBitsToFloat(uvec4(0x00000000u,0xc410f67au,0x00000000u,0xc313eea7u)));r9.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r9).xyxx,(r0).zzzz,(r9).zwzz);r9.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d23d70au,0x3f4a3d71u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r10).yzwy)+((r10).xyzx);r10.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r10).xyzx);r10.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r9).xxyx)*((r10).xxzx);r10.xz=nativeValue26.xz;
vec4 nativeValue27=((r10).xyxx)+((r10).xyxx);r9.xy=nativeValue27.xy;
vec4 nativeValue28=((r9).yyyy)+((r9).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=sourceSat((r0).wwww);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceSat((r2).yyyy);r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f29aa3fu,0x4205e5e0u,0x00000000u,0x41ee9680u)),uintBitsToFloat(uvec4(0xbe8934f0u,0xc26f5a00u,0x00000000u,0xc01d7382u)));r10.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r0).wwww)*((r0).wwww);r11.x=nativeValue33.x;
vec4 nativeValue34=fma((r10).xyxx,(r11).xxxx,(r10).zwzz);r10.xy=nativeValue34.xy;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f5b4e87u,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r11).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue36.xyw;
vec4 nativeValue37=((r11).ywwy)+((r11).xywx);r11.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue39.xyz;
vec4 nativeValue40=fract((r11).xyzx);r11.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r10).xyxx)*((r11).xyxx);r10.xy=nativeValue41.xy;
vec4 nativeValue42=((r10).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue42.xy;
vec4 nativeValue43=((r10).yyyy)+((r10).xxxx);r0.w=nativeValue43.w;
vec4 nativeValue44=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue44.w;
vec4 nativeValue45=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue45.w;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x40100000u,0x40100000u,0x40100000u,0x40100000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r0.w=nativeValue46.w;
vec4 nativeValue47=sourceSat(((r3).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r10.x=nativeValue47.x;
vec4 nativeValue48=fma((r10).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r10.x=nativeValue48.x;
vec4 nativeValue49=((r0).wwww)*((r10).xxxx);r10.z=nativeValue49.z;
vec4 nativeValue50=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x424a54fau,0x49742400u,0x42beaee0u)),uintBitsToFloat(uvec4(0x00000000u,0xc2f6172bu,0x00000000u,0xc1b708c6u)));r11.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((r11).xxxy,(r0).zzzz,(r11).zzzw);r0.zw=nativeValue51.zw;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x3f23d70au,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue56.xyz;
vec4 nativeValue57=fract((r11).xyzx);r11.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r0).zzwz)*((r11).xxzx);r11.xz=nativeValue58.xz;
vec4 nativeValue59=((r11).xxyx)+((r11).xxyx);r0.yz=nativeValue59.yz;
vec4 nativeValue60=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r10.w=nativeValue62.w;
vec4 nativeValue63=sourceSat((r7).zzzz);r11.y=nativeValue63.y;
vec4 nativeValue64=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue64.x;
uint nativeUavAddress65=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r1).xyzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue66.xyzw;
uint nativeUavAddress67=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r3).xyzw;
vec4 nativeValue68=(r4).xxxx;r8.w=nativeValue68.w;
uint nativeUavAddress69=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r8).xyzw;
vec4 nativeValue70=(r4).yyyy;r9.w=nativeValue70.w;
uint nativeUavAddress71=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r9).xyzw;
vec4 nativeValue72=(r4).zwzz;r10.xy=nativeValue72.xy;
uint nativeUavAddress73=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r10).xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=(r5).yyzw;r11.xzw=nativeValue75.xzw;
uint nativeUavAddress76=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r11).xyzw;
vec4 nativeValue77=(r2).yyzw;r5.yzw=nativeValue77.yzw;
uint nativeUavAddress78=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r5).xyzw;
vec4 nativeValue79=(r6).xxyz;r2.yzw=nativeValue79.yzw;
uint nativeUavAddress80=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r2).xyzw;
vec4 nativeValue81=(r6).wwww;r7.x=nativeValue81.x;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue82.w;
uint nativeUavAddress83=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r7).xyzw;
}
return;
}

void main(){d2SourceCompute();}
