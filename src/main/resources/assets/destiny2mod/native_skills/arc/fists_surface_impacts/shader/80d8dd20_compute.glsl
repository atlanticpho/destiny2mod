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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13;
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue12.yz;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r7.x=nativeValue14.x;
vec4 nativeValue15=sourceSat((r5).yyyx);r8.zw=nativeValue15.zw;
vec4 nativeValue16=fma((r5).zwzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r9.xy=nativeValue16.xy;
vec4 nativeValue17=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r9.z=nativeValue17.z;
vec4 nativeValue18=sourceSat((r3).wwww);r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4093baaau,0x41c80000u,0x4057af3eu)),uintBitsToFloat(uvec4(0x00000000u,0xc109c1e7u,0x00000000u,0x3f1f8c22u)));r10.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue20.z;
vec4 nativeValue21=fma((r10).xyxx,(r0).zzzz,(r10).zwzz);r10.xy=nativeValue21.xy;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d23d70au,0x3e792c49u,0x3f800000u))))*0xffffffffu);r11.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r11).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r11.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r11).yzwy)+((r11).xyzx);r11.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r11).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r11.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue26.xyz;
vec4 nativeValue27=fract((r11).xyzx);r11.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r10).xxyx)*((r11).xxzx);r11.xz=nativeValue28.xz;
vec4 nativeValue29=((r11).xyxx)+((r11).xyxx);r10.xy=nativeValue29.xy;
vec4 nativeValue30=((r10).yyyy)+((r10).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r11).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=sourceSat((r0).wwww);r10.xyz=nativeValue32.xyz;
vec4 nativeValue33=sourceSat((r2).yzyy);r11.xy=nativeValue33.xy;
vec4 nativeValue34=fma((r11).xxxx,uintBitsToFloat(uvec4(0x3f29aa3fu,0x4205e5e0u,0x00000000u,0x41ee9680u)),uintBitsToFloat(uvec4(0xbe8934f0u,0xc26f5a00u,0x00000000u,0xc01d7382u)));r12.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r11).xxxx)*((r11).xxxx);r0.w=nativeValue35.w;
vec4 nativeValue36=fma((r12).xxxy,(r0).wwww,(r12).zzzw);r11.zw=nativeValue36.zw;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r11).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f5b4e87u,0x3f800000u,0x00000000u))))*0xffffffffu);r12.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r12).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r12.xyw=nativeValue38.xyw;
vec4 nativeValue39=((r12).ywwy)+((r12).xywx);r12.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r12).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r12.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r12.xyz=nativeValue41.xyz;
vec4 nativeValue42=fract((r12).xyzx);r12.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r11).zzwz)*((r12).xxyx);r11.xz=nativeValue43.xz;
vec4 nativeValue44=((r11).xxzx)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x00000000u)));r11.xz=nativeValue44.xz;
vec4 nativeValue45=((r11).zzzz)+((r11).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=fma((r12).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=sourceSat(fma((r12).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ee66666u,0x3ee66666u,0x3ee66666u,0x3ee66666u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r12.x=nativeValue48.x;
vec4 nativeValue49=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4271af60u,0x4271af60u,0x4271af60u,0x4271af60u)),uintBitsToFloat(uvec4(0x42aed15cu,0x42aed15cu,0x42aed15cu,0x42aed15cu)));r0.w=nativeValue49.w;
vec4 nativeValue50=((r0).zzzz)*((r0).wwww);r0.z=nativeValue50.z;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3dd3a040u,0x3f800000u))))*0xffffffffu);r11.xzw=nativeValue51.xzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r11).xzxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r13.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r13).yyww)+((r13).xxyw);r11.xzw=nativeValue53.xzw;
vec4 nativeValue54=((r11).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r11.xzw=nativeValue54.xzw;
vec4 nativeValue55=((r11).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r11.xzw=nativeValue55.xzw;
vec4 nativeValue56=fract((r11).xxzw);r11.xzw=nativeValue56.xzw;
vec4 nativeValue57=((r0).zzzz)*((r11).xxxx);r11.x=nativeValue57.x;
vec4 nativeValue58=((r11).xxzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=fma((r11).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r13).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.y=nativeValue62.y;
vec4 nativeValue63=fma((r11).yyyy,uintBitsToFloat(uvec4(0x3e629d42u,0x3e67995eu,0x3e7588a0u,0x00000000u)),uintBitsToFloat(uvec4(0x3e09ac36u,0x3e09cf14u,0x3e1d0636u,0x00000000u)));r11.xyz=nativeValue63.xyz;
vec4 nativeValue64=sourceSat((r7).xxxx);r12.w=nativeValue64.w;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000cu,0x0000000cu,0x0000000cu,0x0000000cu)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue65.x;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));r8.xy=nativeValue66.xy;
uint nativeUavAddress67=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r8).xyzw;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r13.xyzw=nativeValue68.xyzw;
uint nativeUavAddress69=(floatBitsToUint((r13).xxxx)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r1).xyzw;
uint nativeUavAddress70=(floatBitsToUint((r13).yyyy)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r3).xyzw;
vec4 nativeValue71=(r4).xxxx;r9.w=nativeValue71.w;
uint nativeUavAddress72=(floatBitsToUint((r13).zzzz)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r9).xyzw;
vec4 nativeValue73=(r4).yyyy;r10.w=nativeValue73.w;
uint nativeUavAddress74=(floatBitsToUint((r13).wwww)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r10).xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000008u)))));r1.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=(r4).zzzz;r11.w=nativeValue76.w;
uint nativeUavAddress77=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r11).xyzw;
uint nativeUavAddress78=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r8).zwwz;
vec4 nativeValue79=(r4).wwww;r12.z=nativeValue79.z;
uint nativeUavAddress80=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r12).xyzw;
uint nativeUavAddress81=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r5).xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000009u,0x0000000au,0x0000000bu)))));r0.yzw=nativeValue82.yzw;
uint nativeUavAddress83=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r2).xyzw;
uint nativeUavAddress84=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r6).xyzw;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.yzw=nativeValue85.yzw;
uint nativeUavAddress86=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r7).xyzw;
}
return;
}

void main(){d2SourceCompute();}
