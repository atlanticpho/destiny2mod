#version 430
uniform vec4 C_cb0[14];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[24];
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}
uniform usamplerBuffer C_t1_load;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}
uniform sampler2D C_t2_load;uniform int C_t2_mipCount;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.w>=uint(C_t2_mipCount))return C_t2_outOfBounds;ivec2 extent=textureSize(C_t2_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t2_outOfBounds;return texelFetch(C_t2_load,ivec2(address.xy),int(address.w));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14;
vec4 nativeValue0=uintBitsToFloat(min(floatBitsToUint((v4).xxxx),floatBitsToUint((C_cb1[4]).wwww)));r0.x=nativeValue0.x;
vec4 nativeValue1=sourceLoad_t0(floatBitsToUint((r0).xxxx)).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=fma((r0).yyyy,(C_cb0[10]).xxxx,(C_cb0[9]).xxxx);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r0.z=nativeValue4.z;
vec4 nativeAngle5=(r0).zzzz;
vec4 nativeValue5=sin(nativeAngle5);r2.x=nativeValue5.x;
vec4 nativeValue6=cos(nativeAngle5);r3.x=nativeValue6.x;
vec4 nativeValue7=vec4(dot(((C_cb0[8]).xyzx).xyz,((C_cb0[8]).xyzx).xyz));r0.z=nativeValue7.z;
vec4 nativeValue8=inversesqrt((r0).zzzz);r0.z=nativeValue8.z;
vec4 nativeValue9=((r0).zzzz)*((C_cb0[8]).xxyz);r2.yzw=nativeValue9.yzw;
vec4 nativeValue10=((r2).yzwy)*((r2).xxxx);r2.xyz=nativeValue10.xyz;
vec4 nativeValue11=((r1).zzxy)*(-((r2).yyzx));r3.yzw=nativeValue11.yzw;
vec4 nativeValue12=fma((r1).yzxy,-((r2).zxyz),-((r3).yzwy));r4.xyz=nativeValue12.xyz;
vec4 nativeValue13=vec4(dot(((r1).xyzx).xyz,(-((r2).xyzx)).xyz));r0.z=nativeValue13.z;
vec4 nativeValue14=-((r0).zzzz);r4.w=nativeValue14.w;
vec4 nativeValue15=((r1).xyzx)*((r3).xxxx);r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue16.w;
vec4 nativeValue17=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r2).zzxy)*((r4).yyzx);r3.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((r2).yyzx,(r4).zzxy,-((r3).yyzw));r3.yzw=nativeValue19.yzw;
vec4 nativeValue20=fma((r3).xxxx,(r4).xxyz,(r3).yyzw);r3.yzw=nativeValue20.yzw;
vec4 nativeValue21=fma((r4).wwww,(r2).xxyz,(r3).yyzw);r3.yzw=nativeValue21.yzw;
vec4 nativeValue22=(-((r2).yzxy))*((v1).zxyz);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((v1).yzxy,-((r2).zxyz),-((r4).xyzx));r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((v1).xyzx).xyz,(-((r2).xyzx)).xyz));r0.z=nativeValue24.z;
vec4 nativeValue25=-((r0).zzzz);r4.w=nativeValue25.w;
vec4 nativeValue26=(v1).xyzx;r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue27.w;
vec4 nativeValue28=fma((r3).xxxx,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r2).zxyz)*((r4).yzxy);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r2).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r3).xxxx,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r4).wwww,(r2).xyzx,(r4).xyzx);r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r2).xyzx)+(-((v1).xyzx));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=(-((r1).xyzx))+((r3).yzwy);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r0).yyyy,(C_cb0[13]).xxxx,(C_cb0[12]).xxxx);r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r0.z=nativeValue36.z;
vec4 nativeAngle37=(r0).zzzz;
vec4 nativeValue37=sin(nativeAngle37);r3.x=nativeValue37.x;
vec4 nativeValue38=cos(nativeAngle37);r6.x=nativeValue38.x;
vec4 nativeValue39=vec4(dot(((C_cb0[11]).xyzx).xyz,((C_cb0[11]).xyzx).xyz));r0.z=nativeValue39.z;
vec4 nativeValue40=inversesqrt((r0).zzzz);r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).zzzz)*((C_cb0[11]).xxyz);r6.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r3).xxxx)*((r6).yyzw);r6.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r3).wyzw)*(-((r6).zwyz));r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r3).zwyz,-((r6).wyzw),-((r7).xyzx));r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r3).yzwy).xyz,(-((r6).yzwy)).xyz));r0.z=nativeValue45.z;
vec4 nativeValue46=-((r0).zzzz);r7.w=nativeValue46.w;
vec4 nativeValue47=((r3).yzwy)*((r6).xxxx);r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue48.w;
vec4 nativeValue49=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r6).wyzw)*((r7).yzxy);r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r6).zwyz,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r6).xxxx,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r7).wwww,(r6).yzwy,(r7).xyzx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r2).zxyz)*(-((r6).zwyz));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r2).yzxy,-((r6).wyzw),-((r8).xyzx));r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((r2).xyzx).xyz,(-((r6).yzwy)).xyz));r0.z=nativeValue56.z;
vec4 nativeValue57=-((r0).zzzz);r8.w=nativeValue57.w;
vec4 nativeValue58=((r2).xyzx)*((r6).xxxx);r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue59.w;
vec4 nativeValue60=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r6).wyzw)*((r8).yzxy);r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r6).zwyz,(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r6).xxxx,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r8).wwww,(r6).yzwy,(r8).xyzx);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=(-((r2).xyzx))+((r6).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=(-((r3).yzwy))+((r7).xyzx);r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r2).xyzx)+((r4).xyzx);r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r3).xyzx)+((r5).xyzx);r3.xyz=nativeValue68.xyz;
vec4 nativeValue69=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r0.z=nativeValue69.z;
vec4 nativeValue70=intBitsToFloat(sourceFtoi((r0).zzzz));r0.z=nativeValue70.z;
vec4 nativeValue71=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r0).zzzz)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz)))));r0.w=nativeValue71.w;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r1.w=nativeValue72.w;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r2.w=nativeValue73.w;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r3.w=nativeValue74.w;
vec4 nativeValue75=mix((v4).xxxx,(r3).wwww,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r3.w=nativeValue75.w;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r0).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.w=nativeValue76.w;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r0.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r3).wwww),floatBitsToUint((r0).wwww)));r0.w=nativeValue78.w;
vec4 nativeValue79=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).wwww)).xyzw);r4.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=mix((r0).zzzz,(r4).xxxx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.z=nativeValue80.z;
vec4 nativeValue81=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r3.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r0).zzzz)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r5.xy=nativeValue82.xy;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue83=vec4(floatBitsToUint((r4).zzwz));r4.xz=nativeValue83.xz;
vec4 nativeValue84=((r4).xxzx)*(uintBitsToFloat(uvec4(0x3b808081u,0x00000000u,0x3b808081u,0x00000000u)));r4.xz=nativeValue84.xz;
vec4 nativeValue85=(C_cb1[int(floatBitsToInt(r3).w)+8]).wwww;r6.x=nativeValue85.x;
vec4 nativeValue86=(C_cb1[int(floatBitsToInt(r5).x)+8]).wwww;r6.y=nativeValue86.y;
vec4 nativeValue87=(C_cb1[int(floatBitsToInt(r5).y)+8]).wwww;r6.z=nativeValue87.z;
vec4 nativeValue88=uintBitsToFloat(floatBitsToUint((r4).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r0.z=nativeValue88.z;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000003u,0x00000000u,0x00000003u)))*floatBitsToUint((r4).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000000u,0x00000002u))));r4.yw=nativeValue89.yw;
vec4 nativeValue90=((r4).zzzz)*((C_cb1[int(floatBitsToInt(r0).z)+8]).xyzx);r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r4).zzzz)*((C_cb1[int(floatBitsToInt(r0).z)+8]).wwww);r8.x=nativeValue91.x;
vec4 nativeValue92=((r4).zzzz)*((C_cb1[int(floatBitsToInt(r4).y)+8]).wwww);r8.y=nativeValue92.y;
vec4 nativeValue93=((r4).zzzz)*((C_cb1[int(floatBitsToInt(r4).w)+8]).wwww);r8.z=nativeValue93.z;
vec4 nativeValue94=((r4).zzzz)*((C_cb1[int(floatBitsToInt(r4).y)+8]).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r4).zzzz)*((C_cb1[int(floatBitsToInt(r4).w)+8]).xxyz);r4.yzw=nativeValue95.yzw;
vec4 nativeValue96=fma((C_cb1[int(floatBitsToInt(r3).w)+8]).xyzx,(r4).xxxx,(r7).xyzx);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r6).xyzx,(r4).xxxx,(r8).xyzx);r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb1[int(floatBitsToInt(r5).x)+8]).xyzx,(r4).xxxx,(r9).xyzx);r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((C_cb1[int(floatBitsToInt(r5).y)+8]).xyzx,(r4).xxxx,(r4).yzwy);r4.xyz=nativeValue99.xyz;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.z=nativeValue100.z;
vec4 nativeValue101=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).zzzz)).xyzw);r9.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=vec4(floatBitsToUint((r9).zzzw));r0.zw=nativeValue102.zw;
vec4 nativeValue103=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3b808081u,0x3b808081u)));r0.zw=nativeValue103.zw;
vec4 nativeValue104=uintBitsToFloat(floatBitsToUint((r9).xxxy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000003u,0x00000003u))));r5.zw=nativeValue104.zw;
vec4 nativeValue105=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r9).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r9.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r5).z)+8]).wwww);r10.x=nativeValue106.x;
vec4 nativeValue107=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r9).x)+8]).wwww);r10.y=nativeValue107.y;
vec4 nativeValue108=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r9).y)+8]).wwww);r10.z=nativeValue108.z;
vec4 nativeValue109=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r5).z)+8]).xyzx,(r7).xyzx);r11.xyz=nativeValue109.xyz;
vec4 nativeValue110=((r6).xyzx)+((r10).xyzx);r10.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r9).x)+8]).xyzx,(r8).xyzx);r12.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r9).y)+8]).xyzx,(r4).xyzx);r13.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r0).wwww)*((C_cb1[int(floatBitsToInt(r5).w)+8]).wwww);r14.x=nativeValue113.x;
vec4 nativeValue114=((r0).wwww)*((C_cb1[int(floatBitsToInt(r9).z)+8]).wwww);r14.y=nativeValue114.y;
vec4 nativeValue115=((r0).wwww)*((C_cb1[int(floatBitsToInt(r9).w)+8]).wwww);r14.z=nativeValue115.z;
vec4 nativeValue116=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r5).w)+8]).xyzx,(r11).xyzx);r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r10).xyzx)+((r14).xyzx);r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r9).z)+8]).xyzx,(r12).xyzx);r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r9).w)+8]).xyzx,(r13).xyzx);r4.xyz=nativeValue119.xyz;
}
}else{
vec4 nativeValue120=(C_cb1[int(floatBitsToInt(r3).w)+8]).xyzx;r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=(C_cb1[int(floatBitsToInt(r3).w)+8]).wwww;r6.x=nativeValue121.x;
vec4 nativeValue122=(C_cb1[int(floatBitsToInt(r5).x)+8]).wwww;r6.y=nativeValue122.y;
vec4 nativeValue123=(C_cb1[int(floatBitsToInt(r5).y)+8]).wwww;r6.z=nativeValue123.z;
vec4 nativeValue124=(C_cb1[int(floatBitsToInt(r5).x)+8]).xyzx;r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=(C_cb1[int(floatBitsToInt(r5).y)+8]).xyzx;r4.xyz=nativeValue125.xyz;
}
vec4 nativeValue126=((r1).xyzx)+((r3).xyzx);r1.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r6).xyzx)+((C_cb12[15]).xyzx);r3.xyz=nativeValue127.xyz;
vec4 nativeValue128=(r3).xxxx;r7.w=nativeValue128.w;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue129.w;
vec4 nativeValue130=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue130.x;
vec4 nativeValue131=(r3).yyyy;r8.w=nativeValue131.w;
vec4 nativeValue132=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue132.y;
vec4 nativeValue133=(r3).zzzz;r4.w=nativeValue133.w;
vec4 nativeValue134=vec4(dot(((r4).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue134.z;
vec4 nativeValue135=((r5).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=fma((C_cb12[0]).xyzw,(r5).xxxx,(r1).xyzw);r1.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=fma((C_cb12[2]).xyzw,(r5).zzzz,(r1).xyzw);r1.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r1).xyzw)+((C_cb12[14]).xyzw);r1.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=((r2).xyzx)+((v1).xyzx);r2.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue140.z;
vec4 nativeValue141=inversesqrt((r0).zzzz);r0.z=nativeValue141.z;
vec4 nativeValue142=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r7).xyzx).xyz,((r2).xyzx).xyz));r3.x=nativeValue143.x;
vec4 nativeValue144=vec4(dot(((r8).xyzx).xyz,((r2).xyzx).xyz));r3.y=nativeValue144.y;
vec4 nativeValue145=vec4(dot(((r4).xyzx).xyz,((r2).xyzx).xyz));r3.z=nativeValue145.z;
vec4 nativeValue146=fma((v3).xxxy,(C_cb1[6]).xxxy,(C_cb1[6]).zzzw);r0.zw=nativeValue146.zw;
vec4 nativeValue147=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).wwww);r2.x=nativeValue147.x;
vec4 nativeValue148=fract((r2).xxxx);r2.x=nativeValue148.x;
vec4 nativeValue149=((r2).xxxx)+((C_cb0[1]).zzzz);r2.x=nativeValue149.x;
vec4 nativeValue150=sourceSat(fma((C_cb0[1]).yyyy,abs((r2).xxxx),(C_cb0[1]).xxxx));r2.x=nativeValue150.x;
vec4 nativeValue151=fma((r2).xxxx,(r0).xxxx,(C_cb0[2]).xxxx);r0.x=nativeValue151.x;
vec4 nativeValue152=((r0).xxxx)*((C_cb0[3]).xxxx);r0.x=nativeValue152.x;
vec4 nativeValue153=fma((r0).wwww,(C_cb0[4]).yyyy,(C_cb0[4]).wwww);r2.x=nativeValue153.x;
vec4 nativeValue154=fract((r2).xxxx);r2.x=nativeValue154.x;
vec4 nativeValue155=((r2).xxxx)+((C_cb0[5]).zzzz);r2.x=nativeValue155.x;
vec4 nativeValue156=sourceSat(fma((C_cb0[5]).yyyy,abs((r2).xxxx),(C_cb0[5]).xxxx));r2.x=nativeValue156.x;
vec4 nativeValue157=fma((r2).xxxx,(r0).yyyy,(C_cb0[6]).xxxx);r0.y=nativeValue157.y;
vec4 nativeValue158=((r0).yyyy)*((C_cb0[7]).xxxx);r0.y=nativeValue158.y;
vec4 nativeValue159=((r3).xyzx)*((r0).yyyy);r2.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r0).xxxx,(r3).xyzx,(r2).xyzx);r2.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r2).xyzx)+((r5).xyzx);r3.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r3).xyzx)+((C_cb12[7]).xyzx);o1.xyz=nativeValue162.xyz;
vec4 nativeValue163=((r2).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=fma((C_cb12[0]).xyzw,(r2).xxxx,(r3).xyzw);r3.xyzw=nativeValue164.xyzw;
vec4 nativeValue165=fma((C_cb12[2]).xyzw,(r2).zzzz,(r3).xyzw);r2.xyzw=nativeValue165.xyzw;
vec4 nativeValue166=((r1).xyzw)+((r2).xyzw);r1.xyzw=nativeValue166.xyzw;
vec4 nativeValue167=sourceLoad_t2(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))).xyzw;r2.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=((r1).xyxx)/((r1).wwww);r0.xy=nativeValue168.xy;
vec4 nativeValue169=fma((r2).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),(r2).zwzz);r1.xy=nativeValue169.xy;
vec4 nativeValue170=fma((r0).xxxx,(r2).zzzz,(r1).xxxx);r0.x=nativeValue170.x;
vec4 nativeValue171=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue171.x;
vec4 nativeValue172=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue172.x;
vec4 nativeValue173=fma((r0).yyyy,(r2).wwww,-((r0).xxxx));r2.y=nativeValue173.y;
vec4 nativeValue174=((r1).wwww)*((r2).xyxx);o2.xy=nativeValue174.xy;
vec4 nativeValue175=(r1).zzzw;o2.zw=nativeValue175.zw;
vec4 nativeValue176=(r0).zwzz;o0.xy=nativeValue176.xy;
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_NORMAL0;
in vec4 Attribute_TEXCOORD0;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyzw=(Attribute_NORMAL0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2);Native_TEXCOORD0.xy=o0.xy;Native_TEXCOORD1.xyz=o1.xyz;gl_Position=vec4(o2.x,-o2.y,2.0*o2.z-o2.w,o2.w);}
