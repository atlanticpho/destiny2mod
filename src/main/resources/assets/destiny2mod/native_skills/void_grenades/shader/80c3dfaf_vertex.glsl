#version 430
uniform vec4 C_cb0[134];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[4];
uniform samplerBuffer C_t2_load;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.x>=uint(textureSize(C_t2_load)))return C_t2_outOfBounds;return texelFetch(C_t2_load,int(address.x));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v8).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000003u)))&uvec4(31u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v8).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x40a00000u,0x40c00000u)));r1.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r2.x=nativeValue11.x;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;o3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;o5.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r1.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r0).wwww)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue18.w;
vec4 nativeValue19=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue23.y;
vec4 nativeValue24=((r3).yyyy)*((C_cb1[1]).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb1[0]).xyzx,(r3).xxxx,(r5).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb1[2]).xyzx,(r3).zzzz,(r5).xyzx);r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r5).xyzx)+((C_cb1[3]).xyzx);r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[112]).xxxx))*0xffffffffu);r0.w=nativeValue28.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffeu,0xfffffffeu,0xfffffffeu,0xfffffffeu)))));r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r2.z=nativeValue30.z;
if(floatBitsToUint((r2).zzzz).x!=0u){
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)))+((C_cb0[37]).xxxx);r2.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat(sourceFtou((r2).zzzz));r2.z=nativeValue32.z;
vec4 nativeValue33=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r6.xyz=nativeValue33.xyz;
}else{
vec4 nativeValue34=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue34.w;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[112]).xxxx);r2.z=nativeValue35.z;
vec4 nativeValue36=((r0).wwww)+(-((r2).zzzz));r0.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.w=nativeValue37.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffdu,0xfffffffdu,0xfffffffdu,0xfffffffdu)))));r0.w=nativeValue38.w;
vec4 nativeValue39=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue39.w;
vec4 nativeValue40=fma((r0).wwww,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue42.w;
vec4 nativeValue43=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue44.xyz;
}else{
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.w=nativeValue45.w;
vec4 nativeValue46=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue46.w;
vec4 nativeValue47=fma((r0).wwww,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.w=nativeValue47.w;
vec4 nativeValue48=((r0).wwww)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue49.w;
vec4 nativeValue50=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue50.xyz;
}
}
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue51.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue52=(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue52.w;
vec4 nativeValue53=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue53.w;
vec4 nativeValue54=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r7.xyz=nativeValue54.xyz;
}else{
vec4 nativeValue55=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[112]).xxxx);r0.w=nativeValue55.w;
vec4 nativeValue56=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue57.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue58.x;
vec4 nativeValue59=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue59.x;
vec4 nativeValue60=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue61.x;
vec4 nativeValue62=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue62.x;
vec4 nativeValue63=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue64.xyz;
}else{
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue65.x;
vec4 nativeValue66=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue66.x;
vec4 nativeValue67=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue67.x;
vec4 nativeValue68=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue68.x;
vec4 nativeValue69=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue69.x;
vec4 nativeValue70=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue70.xyz;
}
}
}else{
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyz=nativeValue72.xyz;
}
vec4 nativeValue73=((r6).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue73.xyw;
vec4 nativeValue74=fma((C_cb1[0]).xyxz,(r6).xxxx,(r0).xyxw);r0.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((C_cb1[2]).xyxz,(r6).zzzz,(r0).xyxw);r0.xyw=nativeValue75.xyw;
vec4 nativeValue76=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue76.xyw;
vec4 nativeValue77=((r7).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((C_cb1[0]).xyzx,(r7).xxxx,(r3).xyzx);r3.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb1[2]).xyzx,(r7).zzzz,(r3).xyzx);r3.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r0).xywx)+((r3).xyzx);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)));r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r6).xyzx);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=(-((r0).xyxw))+((r6).xyxz);r0.xyw=nativeValue84.xyw;
vec4 nativeValue85=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.z=nativeValue85.z;
vec4 nativeValue86=sqrt((r2).zzzz);r2.z=nativeValue86.z;
vec4 nativeValue87=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r2).zzzz))*0xffffffffu);r2.z=nativeValue87.z;
vec4 nativeValue88=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r0.xyw=nativeValue88.xyw;
vec4 nativeValue89=((r3).xyzx)+(-((r6).xyzx));r3.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r2.z=nativeValue90.z;
vec4 nativeValue91=sqrt((r2).zzzz);r2.z=nativeValue91.z;
vec4 nativeValue92=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r2).zzzz))*0xffffffffu);r2.z=nativeValue92.z;
vec4 nativeValue93=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyzx,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r3.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.z=nativeValue94.z;
vec4 nativeValue95=inversesqrt((r2).zzzz);r2.z=nativeValue95.z;
vec4 nativeValue96=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r2.w=nativeValue96.w;
vec4 nativeValue97=inversesqrt((r2).wwww);r2.w=nativeValue97.w;
vec4 nativeValue98=((r2).wwww)*((r3).xyzx);r3.xyz=nativeValue98.xyz;
vec4 nativeValue99=(-((r5).xyzx))+((C_cb12[7]).xyzx);r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r0).xyxw,(r2).zzzz,(r3).xyxz);r0.xyw=nativeValue100.xyw;
vec4 nativeValue101=((r0).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.xyw=nativeValue101.xyw;
vec4 nativeValue102=((r5).yzxy)*((r0).wxyw);r3.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r0).ywxy,(r5).zxyz,-((r3).xyzx));r3.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r2.z=nativeValue104.z;
vec4 nativeValue105=inversesqrt((r2).zzzz);r2.z=nativeValue105.z;
vec4 nativeValue106=((r2).zzzz)*((r3).xyzx);r3.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((r0).xywx).xyz,((r5).xyzx).xyz));r2.z=nativeValue107.z;
vec4 nativeValue108=fma(-((r2).zzzz),(r0).xyxw,(r5).xyxz);r0.xyw=nativeValue108.xyw;
vec4 nativeValue109=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.z=nativeValue109.z;
vec4 nativeValue110=inversesqrt((r2).zzzz);r2.z=nativeValue110.z;
vec4 nativeValue111=((r0).xyxw)*((r2).zzzz);r0.xyw=nativeValue111.xyw;
vec4 nativeValue112=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r2.z=nativeValue112.z;
vec4 nativeValue113=uintBitsToFloat(uvec4(lessThan((r2).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.z=nativeValue113.z;
vec4 nativeValue114=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r2.z=nativeValue114.z;
vec4 nativeValue115=((r3).xyzx)*((r2).zzzz);r3.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r1).yyyy)*((r3).xyzx);r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r3).xyzx,(r1).yyyy,(r6).xyzx);r3.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r2.z=nativeValue118.z;
vec4 nativeValue119=inversesqrt((r2).zzzz);r2.z=nativeValue119.z;
vec4 nativeValue120=fma((r7).xyzx,(r2).zzzz,-((r0).xywx));r6.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x00000000u)),(r0).xywx);o1.xyz=nativeValue121.xyz;
vec4 nativeValue122=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r2.y=nativeValue122.y;
vec4 nativeValue123=((r2).xyxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue123.xy;
vec4 nativeValue124=((r3).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=fma((C_cb12[0]).xyzw,(r3).xxxx,(r0).xyzw);r0.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=fma((C_cb12[2]).xyzw,(r3).zzzz,(r0).xyzw);r0.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r0).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.y=nativeValue128.y;
vec4 nativeValue129=sqrt((r2).yyyy);r2.y=nativeValue129.y;
vec4 nativeValue130=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r2.z=nativeValue130.z;
vec4 nativeValue131=(-((r2).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r2.y=nativeValue131.y;
vec4 nativeValue132=sourceSat(sourceMin((r2).yyyy,(r2).zzzz));r2.y=nativeValue132.y;
vec4 nativeValue133=((r2).yyyy)*((C_cb0[133]).xxxx);r2.y=nativeValue133.y;
vec4 nativeValue134=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r2.z=nativeValue134.z;
vec4 nativeValue135=mix((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));o0.z=nativeValue135.z;
vec4 nativeValue136=(-((r3).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue136.xyz;
vec4 nativeValue137=(r0).wwww;o0.w=nativeValue137.w;
vec4 nativeValue138=(r1).wwww;o1.w=nativeValue138.w;
vec4 nativeValue139=(r4).xyzx;o4.xyz=nativeValue139.xyz;
vec4 nativeValue140=(r2).xxxx;o4.w=nativeValue140.w;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.x=nativeValue141.x;
vec4 nativeValue142=(r1).xxyz;o6.yzw=nativeValue142.yzw;
vec4 nativeValue143=(r0).xyzw;o7.xyzw=nativeValue143.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v8.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD7.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
