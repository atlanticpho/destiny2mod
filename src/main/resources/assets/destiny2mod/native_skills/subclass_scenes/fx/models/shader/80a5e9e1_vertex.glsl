#version 430
uniform vec4 C_cb0[18];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[23];
uniform sampler2D C_t2_s1;
uniform sampler3D C_t3_s1;
uniform usamplerBuffer C_t1_load;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[17]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyz=nativeValue5.xyz;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o4.xyz=nativeValue6.xyz;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.xyz=nativeValue7.xyz;
}else{
vec4 nativeValue8=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);r0.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=fma((r0).zwzz,(C_cb0[0]).xyxx,(C_cb0[0]).zwzz);r1.xy=nativeValue9.xy;
vec4 nativeValue10=textureLod(C_t2_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue10.x;
vec4 nativeValue11=vec4(dot(((C_cb0[1]).xyxx).xy,((r0).zwzz).xy));r1.y=nativeValue11.y;
vec4 nativeValue12=((r1).yyyy)+((C_cb0[1]).zzzz);r2.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot(((C_cb0[2]).xyxx).xy,((r0).zwzz).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=((r1).yyyy)+((C_cb0[2]).zzzz);r2.y=nativeValue14.y;
vec4 nativeValue15=textureLod(C_t2_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue15.y;
vec4 nativeValue16=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=((r1).xxxx)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r1.x=nativeValue17.x;
vec4 nativeValue18=((r0).zwzz)*((C_cb0[4]).xyxx);r2.xy=nativeValue18.xy;
vec4 nativeValue19=((C_cb0[3]).xxxx)*((C_cb0[4]).zzzz);r2.z=nativeValue19.z;
vec4 nativeValue20=((r2).xxyz)+((C_cb0[5]).xxyz);r1.yzw=nativeValue20.yzw;
vec4 nativeValue21=textureLod(C_t3_s1,((r1).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzyw;r1.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r1).yyyy,(C_cb0[6]).xxxx,(C_cb0[6]).yyyy));r1.y=nativeValue22.y;
vec4 nativeValue23=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=fma((r0).wzwz,(C_cb0[7]).yxyx,(C_cb0[7]).wzwz);r2.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma((r2).wzwz,(C_cb0[8]).xyzw,(r2).xyzw);r2.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=fract((r2).xyzw);r2.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r2).xyzw)*((r2).xyzw);r2.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=vec4(dot(((r2).xyzw).xyzw,(uintBitsToFloat(uvec4(0x437b0000u,0x437b0000u,0x437b0000u,0x437b0000u))).xyzw));r1.y=nativeValue28.y;
vec4 nativeValue29=fract((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=fma((C_cb0[9]).yyyy,(r1).yyyy,(C_cb0[9]).xxxx);r1.y=nativeValue30.y;
vec4 nativeValue31=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=fma((C_cb0[10]).yyyy,(r1).xxxx,(C_cb0[10]).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).xxxx)*((C_cb0[11]).xxxx);r1.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue34.xy;
vec4 nativeValue35=fma((C_cb0[13]).xxxx,-((r1).yyzy),(r1).xyzx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r1.w=nativeValue36.w;
vec4 nativeValue37=((v1).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r2.x=nativeValue37.x;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r1).wwww));r1.w=nativeValue38.w;
vec4 nativeValue39=intBitsToFloat(sourceFtoi((r2).xxxx));r2.x=nativeValue39.x;
vec4 nativeValue40=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r1).wwww)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww)))));r2.y=nativeValue40.y;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r2.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r2.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r3.x=nativeValue43.x;
vec4 nativeValue44=mix((v4).xxxx,(r3).xxxx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r3.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r2).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r2.y=nativeValue45.y;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r2).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r2.y=nativeValue46.y;
vec4 nativeValue47=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r3).xxxx),floatBitsToUint((r2).yyyy)));r2.y=nativeValue47.y;
vec4 nativeValue48=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r2).yyyy)).xyzw);r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))));r2.x=nativeValue49.x;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r2).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))&uvec4(31u)));r4.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r4).xxxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r4.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r3).xxxx))|(floatBitsToUint((r4).xxxx)));r3.x=nativeValue52.x;
vec4 nativeValue53=mix((r1).wwww,(r3).xxxx,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r1.w=nativeValue53.w;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r1).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r3.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001eu,0x0000001eu,0x00000000u,0x00000000u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000000u,0x00000000u))),floatBitsToUint((r1).wwww),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u)))));r4.xy=nativeValue55.xy;
if(floatBitsToUint((r2).zzzz).x!=0u){
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r2).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r1.w=nativeValue56.w;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r1.w=nativeValue57.w;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r1).wwww))|(floatBitsToUint((r3).yyyy)));r1.w=nativeValue58.w;
vec4 nativeValue59=vec4(floatBitsToUint((r3).zzwz));r3.yz=nativeValue59.yz;
vec4 nativeValue60=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3b808081u,0x3b808081u,0x00000000u)));r3.yz=nativeValue60.yz;
vec4 nativeValue61=(C_cb1[int(floatBitsToInt(r3).x)+8]).wwww;r5.x=nativeValue61.x;
vec4 nativeValue62=(C_cb1[int(floatBitsToInt(r4).x)+8]).wwww;r5.y=nativeValue62.y;
vec4 nativeValue63=(C_cb1[int(floatBitsToInt(r4).y)+8]).wwww;r5.z=nativeValue63.z;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r1).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r2.z=nativeValue64.z;
vec4 nativeValue65=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x0000001eu,0x0000001eu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000002u))),floatBitsToUint((r1).wwww),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000002u)))));r4.zw=nativeValue65.zw;
vec4 nativeValue66=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r2).z)+8]).wwww);r7.x=nativeValue67.x;
vec4 nativeValue68=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r4).z)+8]).wwww);r7.y=nativeValue68.y;
vec4 nativeValue69=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r4).w)+8]).wwww);r7.z=nativeValue69.z;
vec4 nativeValue70=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r4).z)+8]).xyzx);r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r4).w)+8]).xyzx);r9.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((C_cb1[int(floatBitsToInt(r3).x)+8]).xyzx,(r3).yyyy,(r6).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r5).xyzx,(r3).yyyy,(r7).xyzx);r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb1[int(floatBitsToInt(r4).x)+8]).xyzx,(r3).yyyy,(r8).xyzx);r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb1[int(floatBitsToInt(r4).y)+8]).xyzx,(r3).yyyy,(r9).xyzx);r8.xyz=nativeValue75.xyz;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r2).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.w=nativeValue76.w;
vec4 nativeValue77=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).wwww)).xyzw);r9.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=intBitsToFloat((floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).xxxx))))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r2).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r2.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r2).xyzw))|(floatBitsToUint((r9).xxyy)));r2.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=vec4(floatBitsToUint((r9).zzwz));r3.yz=nativeValue81.yz;
vec4 nativeValue82=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3b808081u,0x3b808081u,0x00000000u)));r3.yz=nativeValue82.yz;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r2).yyyw))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000002u)))&uvec4(31u)));r4.zw=nativeValue83.zw;
vec4 nativeValue84=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001eu,0x0000001eu,0x0000001eu,0x0000001eu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u))),floatBitsToUint((r2).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u)))));r2.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r4).z)+8]).wwww);r9.x=nativeValue85.x;
vec4 nativeValue86=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r2).x)+8]).wwww);r9.y=nativeValue86.y;
vec4 nativeValue87=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r2).y)+8]).wwww);r9.z=nativeValue87.z;
vec4 nativeValue88=fma((r3).yyyy,(C_cb1[int(floatBitsToInt(r4).z)+8]).xyzx,(r6).xyzx);r10.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r5).xyzx)+((r9).xyzx);r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r3).yyyy,(C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx,(r7).xyzx);r11.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r3).yyyy,(C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx,(r8).xyzx);r12.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r4).w)+8]).wwww);r13.x=nativeValue92.x;
vec4 nativeValue93=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r2).z)+8]).wwww);r13.y=nativeValue93.y;
vec4 nativeValue94=((r3).zzzz)*((C_cb1[int(floatBitsToInt(r2).w)+8]).wwww);r13.z=nativeValue94.z;
vec4 nativeValue95=fma((r3).zzzz,(C_cb1[int(floatBitsToInt(r4).w)+8]).xyzx,(r10).xyzx);r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r9).xyzx)+((r13).xyzx);r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r3).zzzz,(C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx,(r11).xyzx);r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r3).zzzz,(C_cb1[int(floatBitsToInt(r2).w)+8]).xyzx,(r12).xyzx);r8.xyz=nativeValue98.xyz;
}
}else{
vec4 nativeValue99=(C_cb1[int(floatBitsToInt(r3).x)+8]).xyzx;r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=(C_cb1[int(floatBitsToInt(r3).x)+8]).wwww;r5.x=nativeValue100.x;
vec4 nativeValue101=(C_cb1[int(floatBitsToInt(r4).x)+8]).wwww;r5.y=nativeValue101.y;
vec4 nativeValue102=(C_cb1[int(floatBitsToInt(r4).y)+8]).wwww;r5.z=nativeValue102.z;
vec4 nativeValue103=(C_cb1[int(floatBitsToInt(r4).x)+8]).xyzx;r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=(C_cb1[int(floatBitsToInt(r4).y)+8]).xyzx;r8.xyz=nativeValue104.xyz;
}
vec4 nativeValue105=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r2.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r1).xyzx)+((r2).xyzx);r1.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r5).xyzx)+((C_cb12[15]).xyzx);r2.xyz=nativeValue107.xyz;
vec4 nativeValue108=(r2).xxxx;r6.w=nativeValue108.w;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue109.w;
vec4 nativeValue110=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r3.x=nativeValue110.x;
vec4 nativeValue111=(r2).yyyy;r7.w=nativeValue111.w;
vec4 nativeValue112=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r3.y=nativeValue112.y;
vec4 nativeValue113=(r2).zzzz;r8.w=nativeValue113.w;
vec4 nativeValue114=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r3.z=nativeValue114.z;
vec4 nativeValue115=((r3).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((C_cb12[0]).xyzw,(r3).xxxx,(r1).xyzw);r1.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((C_cb12[2]).xyzw,(r3).zzzz,(r1).xyzw);r1.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r1).xyzw)+((C_cb12[14]).xyzw);r1.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r2.x=nativeValue119.x;
vec4 nativeValue120=inversesqrt((r2).xxxx);r2.x=nativeValue120.x;
vec4 nativeValue121=((r2).xxxx)*((v1).xyzx);r2.xyz=nativeValue121.xyz;
vec4 nativeValue122=vec4(dot(((r6).xyzx).xyz,((r2).xyzx).xyz));r4.x=nativeValue122.x;
vec4 nativeValue123=vec4(dot(((r7).xyzx).xyz,((r2).xyzx).xyz));r4.y=nativeValue123.y;
vec4 nativeValue124=vec4(dot(((r8).xyzx).xyz,((r2).xyzx).xyz));r4.z=nativeValue124.z;
vec4 nativeValue125=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r2.x=nativeValue125.x;
vec4 nativeValue126=inversesqrt((r2).xxxx);r2.x=nativeValue126.x;
vec4 nativeValue127=((r2).xxxx)*((r4).xyzx);r2.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.w=nativeValue128.w;
vec4 nativeValue129=inversesqrt((r2).wwww);r2.w=nativeValue129.w;
vec4 nativeValue130=((r2).wwww)*((v2).xyzx);r4.xyz=nativeValue130.xyz;
vec4 nativeValue131=vec4(dot(((r6).xyzx).xyz,((r4).xyzx).xyz));r5.x=nativeValue131.x;
vec4 nativeValue132=vec4(dot(((r7).xyzx).xyz,((r4).xyzx).xyz));r5.y=nativeValue132.y;
vec4 nativeValue133=vec4(dot(((r8).xyzx).xyz,((r4).xyzx).xyz));r5.z=nativeValue133.z;
vec4 nativeValue134=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.w=nativeValue134.w;
vec4 nativeValue135=inversesqrt((r2).wwww);r2.w=nativeValue135.w;
vec4 nativeValue136=((r2).wwww)*((r5).xyzz);r4.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r2).zxyz)*((r4).ywxy);r5.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r2).yzxy,(r4).wxyw,-((r5).xyzx));r5.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r5).xyzx)*((v2).wwww);o2.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r3).xyzx)+((C_cb12[7]).xyzx);r3.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r2).xyzx)*((C_cb0[15]).xxxx);r5.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r2).xyzx,(C_cb0[15]).xxxx,(r3).xyzx);o4.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r5).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=fma((C_cb12[0]).xyzw,(r5).xxxx,(r3).xyzw);r3.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=fma((C_cb12[2]).xyzw,(r5).zzzz,(r3).xyzw);r3.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r1).xyzw)+((r3).xyzw);o6.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=(r2).xyzx;o0.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue148.w;
vec4 nativeValue149=(r4).xyzw;o1.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=(r0).xyzw;o3.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=(v0).xyzx;o5.xyz=nativeValue151.xyz;
}
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_NORMAL0;
in vec4 Attribute_TANGENT0;
in vec4 Attribute_TEXCOORD0;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyzw=(Attribute_NORMAL0).xyzw;v2.xyzw=(Attribute_TANGENT0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;Native_TEXCOORD5.xyz=o5.xyz;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
