#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
uniform vec4 C_cb13[1];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceSat((r1).wwww);r3.x=nativeValue10.x;
vec4 nativeValue11=fma((r3).xxxx,uintBitsToFloat(uvec4(0x40b1c71bu,0xc0a86bcau,0xc138d589u,0x4064924bu)),uintBitsToFloat(uvec4(0x00000000u,0x40a86bcau,0x3f6c9678u,0xc024924bu)));r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e3851ecu,0x3f4f5c29u,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r5).yyzw)+((r5).xxyz);r3.yzw=nativeValue14.yzw;
vec4 nativeValue15=((r3).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r3.yzw=nativeValue15.yzw;
vec4 nativeValue16=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.yzw=nativeValue16.yzw;
vec4 nativeValue17=fract((r3).yyzw);r3.yzw=nativeValue17.yzw;
vec4 nativeValue18=((r4).xxxy)*((r3).yyyw);r3.yw=nativeValue18.yw;
vec4 nativeValue19=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue19.yz;
vec4 nativeValue20=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue20.y;
vec4 nativeValue21=fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy);r3.y=nativeValue21.y;
vec4 nativeValue22=sourceMin((r3).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue22.y;
vec4 nativeValue23=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3da3d70au,0x3f3851ecu,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r6).xywz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r6).yyzy)+((r6).xxwx);r3.yz=nativeValue26.yz;
vec4 nativeValue27=((r3).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r3.yz=nativeValue27.yz;
vec4 nativeValue28=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r3.yz=nativeValue28.yz;
vec4 nativeValue29=fract((r3).yyzy);r3.yz=nativeValue29.yz;
vec4 nativeValue30=((r4).zzwz)*((r3).yyzy);r3.yz=nativeValue30.yz;
vec4 nativeValue31=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue31.yz;
vec4 nativeValue32=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r3).yyyy));r3.y=nativeValue33.y;
vec4 nativeValue34=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r5.y=nativeValue34.y;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x00000000u,0x3e99999au,0x3e4ccccdu,0x00000000u)))*((C_cb13[0]).yyyy);r3.yz=nativeValue35.yz;
vec4 nativeValue36=fract((r3).yyzy);r3.yz=nativeValue36.yz;
vec4 nativeValue37=sourceSat((r0).wwww);r3.w=nativeValue37.w;
vec4 nativeValue38=((r3).wwww)+(-((r3).yyzy));r4.yz=nativeValue38.yz;
vec4 nativeValue39=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x40286bcau,0x402cf916u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfd0d795u,0xbfd9f22cu,0x00000000u)));r3.yz=nativeValue39.yz;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x3f1eb852u,0x3f800000u,0x3f2147aeu,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r6).xzwy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r6).wwzz)+((r6).xwyz);r7.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r7).xyzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r7.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r7).xyzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r7.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=fract((r7).xzyw);r7.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r3).yzyy)*((r7).xyxx);r7.xy=nativeValue46.xy;
vec4 nativeValue47=((r7).xxzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue47.yz;
vec4 nativeValue48=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue48.y;
vec4 nativeValue49=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r3).yyyy));r3.y=nativeValue49.y;
vec4 nativeValue50=fma((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbe19999au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbdcccccdu,0x00000000u,0x00000000u,0x00000000u)));r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=(r7).yyyw;r7.xw=nativeValue51.xw;
vec4 nativeValue52=((r7).xxwx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue52.yz;
vec4 nativeValue53=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue53.y;
vec4 nativeValue54=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r3).yyyy));r3.y=nativeValue54.y;
vec4 nativeValue55=fma((r3).yyyy,uintBitsToFloat(uvec4(0xbf333333u,0x3f4cccccu,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f99999au,0x00000000u,0x00000000u)));r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc60faea9u,0x3fb851e3u,0x414cc64du)),uintBitsToFloat(uvec4(0x00000000u,0x444f7797u,0xbfbac708u,0xc1e534e6u)));r3.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((r3).xxxx,uintBitsToFloat(uvec4(0xbcac7757u,0x3ed1b0cdu,0x4194b840u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f7af976u,0xc02f3401u,0x00000000u)));r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r3).xxxx)*((r3).xxxx);r7.w=nativeValue58.w;
vec4 nativeValue59=fma((r3).yyzw,(r7).wwww,(r7).xxyz);r3.yzw=nativeValue59.yzw;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3d75c28fu,0x3ef40db2u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fract((r7).xyzx);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r3).yzwy)*((r7).xyzx);r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r3).xyxx)+((r3).xyxx);r3.xy=nativeValue67.xy;
vec4 nativeValue68=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue68.x;
vec4 nativeValue69=sourceSat(fma((r3).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r5.z=nativeValue69.z;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r3.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint((r3).xxxx)));r0.x=nativeValue71.x;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r4.x=nativeValue72.x;
vec4 nativeValue73=(C_cb0[4]).xxxx;r4.w=nativeValue73.w;
uint nativeUavAddress74=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r4).xxyw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r3.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=(C_cb0[4]).yyyy;r4.w=nativeValue76.w;
uint nativeUavAddress77=(floatBitsToUint((r3).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r4).xxzw;
vec4 nativeValue78=(C_cb0[5]).xxxx;r4.w=nativeValue78.w;
uint nativeUavAddress79=(floatBitsToUint((r3).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r4).xxzw;
uint nativeUavAddress80=(floatBitsToUint((r3).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r1).xyzw;
uint nativeUavAddress81=(floatBitsToUint((r3).wwww)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r2).xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000000u)))));r1.xyz=nativeValue82.xyz;
vec4 nativeValue83=(r0).yyyy;r8.w=nativeValue83.w;
uint nativeUavAddress84=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r8).xyzw;
vec4 nativeValue85=(r0).zzzz;r6.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r6).xyzw;
vec4 nativeValue87=(r0).wwww;r5.w=nativeValue87.w;
uint nativeUavAddress88=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
