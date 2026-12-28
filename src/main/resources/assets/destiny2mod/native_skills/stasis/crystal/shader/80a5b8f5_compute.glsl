#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[155];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).wxyz;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.xy=nativeValue13.xy;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue16.z;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue17.yz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue18.y;
vec4 nativeValue19=((C_cb0[22]).xxxx)/((r5).xxxx);r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r2).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f235665u,0x40260dd8u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfcc1bb0u,0x00000000u,0x00000000u)));r7.xy=nativeValue21.xy;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f50a3d7u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue23.xyw;
vec4 nativeValue24=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=fract((r8).xyzx);r8.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue28.xy;
vec4 nativeValue29=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue29.xy;
vec4 nativeValue30=((r7).yyyy)+((r7).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat((r1).xxxx);r1.x=nativeValue34.x;
vec4 nativeValue35=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue35.x;
vec4 nativeValue36=fma((r1).xxxx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r1.x=nativeValue36.x;
vec4 nativeValue37=sourceSat((r6).yyyy);r4.w=nativeValue37.w;
vec4 nativeValue38=fma((r4).wwww,uintBitsToFloat(uvec4(0x3fcf52ebu,0x3f28aea7u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eaea2b1u,0x00000000u,0x00000000u)));r7.xy=nativeValue38.xy;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual((r4).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3eb5c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue40.xyw;
vec4 nativeValue41=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=fract((r8).xyzx);r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue45.xy;
vec4 nativeValue46=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue46.xy;
vec4 nativeValue47=((r7).yyyy)+((r7).xxxx);r4.w=nativeValue47.w;
vec4 nativeValue48=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r4).wwww);r4.w=nativeValue48.w;
vec4 nativeValue49=fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r4).wwww);r4.w=nativeValue49.w;
vec4 nativeValue50=sourceMin((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue50.w;
vec4 nativeValue51=fma((r4).wwww,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue51.w;
vec4 nativeValue52=((r0).zzzz)+((r3).xxxx);r3.x=nativeValue52.x;
vec4 nativeValue53=((r5).xxxx)*((r3).xxxx);r7.w=nativeValue53.w;
vec4 nativeValue54=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r1).xxxx)*((r8).xyzx);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r8).xyzx,(C_cb0[22]).xxxx,(r1).yzwy);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r4).yxyy))+((C_cb0[143]).yxyy);r8.xy=nativeValue59.xy;
vec4 nativeValue60=((r8).xyxx)*((C_cb0[143]).wzww);r8.xy=nativeValue60.xy;
vec4 nativeValue61=textureLod(C_t2_s2,((r8).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=textureLod(C_t3_s2,((r8).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=sourceMax((r8).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.z=nativeValue63.z;
vec4 nativeValue64=((r9).xyzw)/((r0).zzzz);r9.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r8).yyyy)/((r0).zzzz);r0.z=nativeValue65.z;
vec4 nativeValue66=(-((r4).xxyz))+((r9).xxyz);r8.yzw=nativeValue66.yzw;
vec4 nativeValue67=vec4(dot(((r8).yzwy).xyz,((r8).yzwy).xyz));r1.w=nativeValue67.w;
vec4 nativeValue68=sqrt((r1).wwww);r1.w=nativeValue68.w;
vec4 nativeValue69=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue69.w;
vec4 nativeValue70=sourceMax((r9).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r9.x=nativeValue70.x;
vec4 nativeValue71=((r1).wwww)/((r9).xxxx);r9.x=nativeValue71.x;
vec4 nativeValue72=sourceMin((r9).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue72.x;
vec4 nativeValue73=(-((r9).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue73.x;
vec4 nativeValue74=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.z=nativeValue74.z;
vec4 nativeValue75=log2((r9).xxxx);r9.x=nativeValue75.x;
vec4 nativeValue76=((r0).zzzz)*((r9).xxxx);r0.z=nativeValue76.z;
vec4 nativeValue77=exp2((r0).zzzz);r0.z=nativeValue77.z;
vec4 nativeValue78=((r0).zzzz)*((r8).xxxx);r0.z=nativeValue78.z;
vec4 nativeValue79=((r8).yzwy)/((r1).wwww);r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r0).zzzz)*((r8).xyzx);r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r8).xyzx)*((C_cb0[22]).xxxx);r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r0).wwww)*((C_cb0[153]).xyzx);r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r8).xyzx,(C_cb0[152]).xxxx,(r1).xyzx);r1.xyz=nativeValue84.xyz;
vec4 nativeValue85=sourceSat(((r4).wwww)*((C_cb0[154]).xxxx));r0.z=nativeValue85.z;
vec4 nativeValue86=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue86.z;
vec4 nativeValue87=((r0).zzzz)*((r1).xyzx);r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r7).xyzx,(C_cb0[141]).xxxx,(r4).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=sourceSat((uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb0[154]).xxxx));r0.z=nativeValue89.z;
vec4 nativeValue90=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue90.z;
vec4 nativeValue91=((r0).zzzz)*((r3).yyyy);r3.y=nativeValue91.y;
vec4 nativeValue92=((r3).yyyy)*((C_cb0[154]).xxxx);r0.z=nativeValue92.z;
vec4 nativeValue93=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue93.z;
vec4 nativeValue94=((r1).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r1).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r4).xyzx));r4.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((r1).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue96.z;
vec4 nativeValue97=-((r0).zzzz);r4.w=nativeValue97.w;
vec4 nativeValue98=((r1).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue99.w;
vec4 nativeValue100=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r4).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue107.y;
vec4 nativeValue108=sqrt((r0).yyyy);r1.w=nativeValue108.w;
vec4 nativeValue109=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue109.x;
uint nativeUavAddress110=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r7).xyzw;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue111.xyzw;
uint nativeUavAddress112=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r1).xyzw;
uint nativeUavAddress113=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=(r3).xyzw;
uint nativeUavAddress114=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress114<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress114]=(r5).xyzw;
uint nativeUavAddress115=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r2).xyzw;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue116.y;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.zw=nativeValue117.zw;
uint nativeUavAddress118=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
