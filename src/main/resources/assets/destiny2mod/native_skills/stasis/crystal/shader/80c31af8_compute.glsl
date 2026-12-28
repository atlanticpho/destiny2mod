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
vec4 nativeValue17=sourceSat((r5).zzzz);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=sourceSat((C_cb0[2]).zzzz);r0.w=nativeValue19.w;
vec4 nativeValue20=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf81a249u,0xc033332fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40340453u,0x3f800000u,0x00000000u,0x00000000u)));r8.xy=nativeValue20.xy;
vec4 nativeValue21=((r0).wwww)*((r0).wwww);r0.w=nativeValue21.w;
vec4 nativeValue22=sourceSat(fma((r8).xxxx,(r0).wwww,(r8).yyyy));r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)*((r7).xyzx);r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).zzxx)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyx));r8.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma(-((r7).zxzz),-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).xyzx);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=-((r8).wwww);r9.w=nativeValue26.w;
vec4 nativeValue27=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue28.w;
vec4 nativeValue29=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r7).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=sourceSat((r6).xxxx);r0.w=nativeValue35.w;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).yyyy)+((r2).wwww);r8.w=nativeValue37.w;
vec4 nativeValue38=((r4).yyyy)*((r8).wwww);r9.w=nativeValue38.w;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).zywz);r10.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r10).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r10.xyz=nativeValue40.xyz;
vec4 nativeValue41=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).ywzy);r11.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r11).xyzx,-((r10).xyzx));r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).wzyw);r11.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r11).xyzx,(r10).xyzx);r10.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r10).xyzx);r10.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r10).yyyy)*((C_cb0[26]).zxyz);r11.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((C_cb0[25]).zxzy,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue47.xyw;
vec4 nativeValue48=fma((C_cb0[27]).zxyz,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r7).yyyy)*((C_cb0[26]).yzxy);r11.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb0[25]).yzyx,(r7).xxxx,(r11).xyxz);r7.xyw=nativeValue50.xyw;
vec4 nativeValue51=fma((C_cb0[27]).yzxy,(r7).zzzz,(r7).xywx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r7).xyzx)+((C_cb0[28]).yzxy);r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).yzxy)+(-((r7).xyzx));r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue54.y;
vec4 nativeValue55=sqrt((r0).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=((r0).yyyy)+(-((C_cb0[3]).wwww));r0.y=nativeValue56.y;
vec4 nativeValue57=(uintBitsToFloat(uvec4(0x41f00000u,0x41a00000u,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r11.xy=nativeValue57.xy;
vec4 nativeValue58=vec4(dot((-((r7).xyzx)).xyz,(-((r7).xyzx)).xyz));r0.z=nativeValue58.z;
vec4 nativeValue59=inversesqrt((r0).zzzz);r0.z=nativeValue59.z;
vec4 nativeValue60=((r0).zzzz)*(-((r7).zxyz));r12.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r11).xxxx)*((r12).xxyz);r11.xzw=nativeValue61.xzw;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue62.z;
vec4 nativeValue63=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue63.y;
vec4 nativeValue64=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue64.y;
vec4 nativeValue65=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue65.y;
vec4 nativeValue66=((r7).xyzx)*((r10).xyzx);r12.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r10).zxyz,(r7).yzxy,-((r12).xyzx));r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.z=nativeValue68.z;
vec4 nativeValue69=inversesqrt((r0).zzzz);r0.z=nativeValue69.z;
vec4 nativeValue70=((r0).zzzz)*((r7).xyzx);r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r11).yyyy)*((r7).xyzx);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r11).xzwx,(r0).yyyy,(r7).xyzx);r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r1).xyzx)+((r7).xyzx);r1.xyz=nativeValue73.xyz;
vec4 nativeValue74=sourceSat(((C_cb0[188]).xxxx)+((C_cb0[188]).xxxx));r0.y=nativeValue74.y;
vec4 nativeValue75=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue75.y;
vec4 nativeValue76=((r0).yyyy)*((r1).xyzx);r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r9).xyzx,(C_cb0[171]).xxxx,(r2).xyzx);r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=sourceSat(((r0).wwww)*((C_cb0[188]).xxxx));r0.y=nativeValue78.y;
vec4 nativeValue79=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue79.y;
vec4 nativeValue80=((r0).yyyy)*((r3).zzzz);r3.z=nativeValue80.z;
vec4 nativeValue81=((r3).zzzz)*((C_cb0[188]).xxxx);r0.y=nativeValue81.y;
vec4 nativeValue82=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).wwww);r3.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue83.x;
uint nativeUavAddress84=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r9).xyzw;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue85.xyzw;
uint nativeUavAddress86=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r8).xyzw;
uint nativeUavAddress87=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r3).xyzw;
uint nativeUavAddress88=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r4).xyzw;
uint nativeUavAddress89=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r5).xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue90.y;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue91.w;
uint nativeUavAddress92=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
