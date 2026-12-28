#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[189];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).wwww)).xyzw;r5.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r4).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.z=nativeValue15.z;
vec4 nativeValue16=intBitsToFloat(sourceFtoi((r0).zzzz));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat((r5).yyyy);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c00000u,0x00000000u,0xbff88b33u,0x4003f573u)),uintBitsToFloat(uvec4(0xc0400000u,0x00000000u,0x3f800000u,0xbf87eae6u)));r7.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r7).yyxx)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyx));r8.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=fma(-((r7).yxyy),-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).xyzx);r9.xyz=nativeValue20.xyz;
vec4 nativeValue21=-((r8).wwww);r9.w=nativeValue21.w;
vec4 nativeValue22=((r7).xyyx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue23.w;
vec4 nativeValue24=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r8).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r8).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r8).xyzx);r8.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r8).xyzx)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx);r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f03d70au,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue31.xyw;
vec4 nativeValue32=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=fract((r9).xyzx);r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r7).zwzz)*((r9).xyxx);r7.xy=nativeValue36.xy;
vec4 nativeValue37=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue37.xy;
vec4 nativeValue38=((r7).yyyy)+((r7).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue40.w;
vec4 nativeValue41=sourceSat((r6).xxxx);r1.w=nativeValue41.w;
vec4 nativeValue42=fma((r1).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r1.w=nativeValue42.w;
vec4 nativeValue43=((r0).yyyy)+((r2).wwww);r7.w=nativeValue43.w;
vec4 nativeValue44=((r4).yyyy)*((r7).wwww);r9.w=nativeValue44.w;
vec4 nativeValue45=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).zywz);r10.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r10).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).ywzy);r11.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r11).xyzx,-((r10).xyzx));r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).wzyw);r11.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r11).xyzx,(r10).xyzx);r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r10).xyzx);r10.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r10).yyyy)*((C_cb0[26]).zxyz);r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((C_cb0[25]).zxzy,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue53.xyw;
vec4 nativeValue54=fma((C_cb0[27]).zxyz,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r8).yyyy)*((C_cb0[26]).yzxy);r11.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((C_cb0[25]).yzyx,(r8).xxxx,(r11).xyxz);r8.xyw=nativeValue56.xyw;
vec4 nativeValue57=fma((C_cb0[27]).yzxy,(r8).zzzz,(r8).xywx);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r8).xyzx)+((C_cb0[28]).yzxy);r8.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r2).yzxy)+(-((r8).xyzx));r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.y=nativeValue60.y;
vec4 nativeValue61=sqrt((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=fma(-((r0).wwww),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),(r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x428c0000u,0x41a00000u)))*((C_cb0[22]).xxxx);r0.zw=nativeValue63.zw;
vec4 nativeValue64=vec4(dot((-((r8).xyzx)).xyz,(-((r8).xyzx)).xyz));r2.w=nativeValue64.w;
vec4 nativeValue65=inversesqrt((r2).wwww);r2.w=nativeValue65.w;
vec4 nativeValue66=((r2).wwww)*(-((r8).zxyz));r11.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).zzzz)*((r11).xyzx);r11.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue68.z;
vec4 nativeValue69=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue69.y;
vec4 nativeValue70=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue70.y;
vec4 nativeValue71=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue71.y;
vec4 nativeValue72=((r8).xyzx)*((r10).xyzx);r12.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r10).zxyz,(r8).yzxy,-((r12).xyzx));r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.z=nativeValue74.z;
vec4 nativeValue75=inversesqrt((r0).zzzz);r0.z=nativeValue75.z;
vec4 nativeValue76=((r0).zzzz)*((r8).xyzx);r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r0).wwww)*((r8).xyzx);r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r11).xxyz,(r0).yyyy,(r8).xxyz);r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r0).yyzw)+((r1).xxyz);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=sourceSat(((C_cb0[188]).xxxx)+((C_cb0[188]).xxxx));r1.x=nativeValue80.x;
vec4 nativeValue81=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue81.x;
vec4 nativeValue82=((r0).yzwy)*((r1).xxxx);r9.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r9).xyzx,(C_cb0[171]).xxxx,(r2).xyzx);r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=sourceSat(((r1).wwww)*((C_cb0[188]).xxxx));r0.y=nativeValue84.y;
vec4 nativeValue85=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue85.y;
vec4 nativeValue86=((r0).yyyy)*((r3).zzzz);r3.z=nativeValue86.z;
vec4 nativeValue87=((r3).zzzz)*((C_cb0[188]).xxxx);r0.y=nativeValue87.y;
vec4 nativeValue88=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).wwww);r3.w=nativeValue88.w;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue89.x;
uint nativeUavAddress90=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r9).xyzw;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue91.xyzw;
uint nativeUavAddress92=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r7).xyzw;
uint nativeUavAddress93=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r3).xyzw;
uint nativeUavAddress94=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r4).xyzw;
uint nativeUavAddress95=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r5).xyzw;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue96.y;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue97.w;
uint nativeUavAddress98=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
