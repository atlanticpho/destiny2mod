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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v9).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v9).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[28]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40a00000u,0x3f800000u,0x40000000u,0x40c00000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).wxyz;r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(sourceFtou((r0).wwww));r1.z=nativeValue15.z;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;o3.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).yzwx;r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40e00000u,0x40800000u)));r1.zw=nativeValue18.zw;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r1).zzzw));r1.zw=nativeValue19.zw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue25.y;
vec4 nativeValue26=((r3).yyyy)*((C_cb1[1]).xyzx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[0]).xyzx,(r3).xxxx,(r7).xyzx);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[2]).xyzx,(r3).zzzz,(r7).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r7).xyzx)+((C_cb1[3]).xyzx);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[112]).xxxx))*0xffffffffu);r0.w=nativeValue30.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffeu,0xfffffffeu,0xfffffffeu,0xfffffffeu)))));r0.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r1.z=nativeValue32.z;
if(floatBitsToUint((r1).zzzz).x!=0u){
vec4 nativeValue33=(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)))+((C_cb0[28]).xxxx);r1.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat(sourceFtou((r1).zzzz));r1.z=nativeValue34.z;
vec4 nativeValue35=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r8.xyz=nativeValue35.xyz;
}else{
vec4 nativeValue36=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue36.w;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[112]).xxxx);r1.z=nativeValue37.z;
vec4 nativeValue38=((r0).wwww)+(-((r1).zzzz));r0.w=nativeValue38.w;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.w=nativeValue39.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffdu,0xfffffffdu,0xfffffffdu,0xfffffffdu)))));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).wwww,(C_cb0[29]).xxxx,(C_cb0[28]).xxxx);r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue44.w;
vec4 nativeValue45=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r9).xyzx));r8.xyz=nativeValue46.xyz;
}else{
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.w=nativeValue47.w;
vec4 nativeValue48=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue48.w;
vec4 nativeValue49=fma((r0).wwww,(C_cb0[29]).xxxx,(C_cb0[28]).xxxx);r0.w=nativeValue49.w;
vec4 nativeValue50=((r0).wwww)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue51.w;
vec4 nativeValue52=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r8.xyz=nativeValue52.xyz;
}
}
vec4 nativeValue53=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue53.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue54=(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)))+((C_cb0[28]).xxxx);r0.w=nativeValue54.w;
vec4 nativeValue55=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue55.w;
vec4 nativeValue56=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r9.xyz=nativeValue56.xyz;
}else{
vec4 nativeValue57=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[112]).xxxx);r0.w=nativeValue57.w;
vec4 nativeValue58=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue59.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue60.x;
vec4 nativeValue61=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue61.x;
vec4 nativeValue62=fma((r0).xxxx,(C_cb0[29]).xxxx,(C_cb0[28]).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue64.x;
vec4 nativeValue65=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r10.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r10).xyzx));r9.xyz=nativeValue66.xyz;
}else{
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue67.x;
vec4 nativeValue68=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue68.x;
vec4 nativeValue69=fma((r0).xxxx,(C_cb0[29]).xxxx,(C_cb0[28]).xxxx);r0.x=nativeValue69.x;
vec4 nativeValue70=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue71.x;
vec4 nativeValue72=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r9.xyz=nativeValue72.xyz;
}
}
}else{
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.xyz=nativeValue74.xyz;
}
vec4 nativeValue75=((r8).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue75.xyw;
vec4 nativeValue76=fma((C_cb1[0]).xyxz,(r8).xxxx,(r0).xyxw);r0.xyw=nativeValue76.xyw;
vec4 nativeValue77=fma((C_cb1[2]).xyxz,(r8).zzzz,(r0).xyxw);r0.xyw=nativeValue77.xyw;
vec4 nativeValue78=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue78.xyw;
vec4 nativeValue79=((r9).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb1[0]).xyzx,(r9).xxxx,(r3).xyzx);r3.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb1[2]).xyzx,(r9).zzzz,(r3).xyzx);r3.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r0).xywx)+((r3).xyzx);r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)));r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=(-((r0).xyxw))+((r8).xyxz);r0.xyw=nativeValue86.xyw;
vec4 nativeValue87=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue87.z;
vec4 nativeValue88=sqrt((r1).zzzz);r1.z=nativeValue88.z;
vec4 nativeValue89=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).zzzz))*0xffffffffu);r1.z=nativeValue89.z;
vec4 nativeValue90=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.xyw=nativeValue90.xyw;
vec4 nativeValue91=((r3).xyzx)+(-((r8).xyzx));r3.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r1.z=nativeValue92.z;
vec4 nativeValue93=sqrt((r1).zzzz);r1.z=nativeValue93.z;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).zzzz))*0xffffffffu);r1.z=nativeValue94.z;
vec4 nativeValue95=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyzx,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r3.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue96.z;
vec4 nativeValue97=inversesqrt((r1).zzzz);r1.z=nativeValue97.z;
vec4 nativeValue98=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r1.w=nativeValue98.w;
vec4 nativeValue99=inversesqrt((r1).wwww);r1.w=nativeValue99.w;
vec4 nativeValue100=((r1).wwww)*((r3).xyzx);r3.xyz=nativeValue100.xyz;
vec4 nativeValue101=(-((r7).xyzx))+((C_cb12[7]).xyzx);r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r0).xyxw,(r1).zzzz,(r3).xyxz);r0.xyw=nativeValue102.xyw;
vec4 nativeValue103=((r0).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.xyw=nativeValue103.xyw;
vec4 nativeAngle104=(r2).xxxy;

vec4 nativeValue105=cos(nativeAngle104);r1.zw=nativeValue105.zw;
vec4 nativeValue106=((r1).wwww)*((r1).zzzz);r3.x=nativeValue106.x;
vec4 nativeAngle107=(r2).xxxx;
vec4 nativeValue107=sin(nativeAngle107);r1.z=nativeValue107.z;

vec4 nativeValue109=((r1).wwww)*((r1).zzzz);r3.y=nativeValue109.y;
vec4 nativeAngle110=-((r2).yyyy);
vec4 nativeValue110=sin(nativeAngle110);r3.z=nativeValue110.z;

vec4 nativeValue112=vec4(dot(((r0).xywx).xyz,((r7).xyzx).xyz));r1.z=nativeValue112.z;
vec4 nativeValue113=fma(-((r1).zzzz),(r0).xyxw,(r7).xyxz);r0.xyw=nativeValue113.xyw;
vec4 nativeValue114=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue114.z;
vec4 nativeValue115=inversesqrt((r1).zzzz);r1.z=nativeValue115.z;
vec4 nativeValue116=((r0).xyxw)*((r1).zzzz);r0.xyw=nativeValue116.xyw;
vec4 nativeValue117=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r1.z=nativeValue117.z;
vec4 nativeValue118=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.z=nativeValue118.z;
vec4 nativeValue119=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.z=nativeValue119.z;
vec4 nativeValue120=((r3).xyzx)*((r1).zzzz);r3.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r5).xxxx)*((r3).xyzx);r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r3).xyzx,(r5).xxxx,(r8).xyzx);r3.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r1.z=nativeValue123.z;
vec4 nativeValue124=inversesqrt((r1).zzzz);r1.z=nativeValue124.z;
vec4 nativeValue125=fma((r9).xyzx,(r1).zzzz,-((r0).xywx));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r0).xywx);o1.xyz=nativeValue126.xyz;
vec4 nativeValue127=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r1.y=nativeValue127.y;
vec4 nativeValue128=((r1).xyxx)*(uintBitsToFloat(uvec4(0x3cf5c28fu,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue128.xy;
vec4 nativeValue129=((r3).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma((C_cb12[0]).xyzw,(r3).xxxx,(r0).xyzw);r0.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((C_cb12[2]).xyzw,(r3).zzzz,(r0).xyzw);r0.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r0).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.y=nativeValue133.y;
vec4 nativeValue134=sqrt((r1).yyyy);r1.y=nativeValue134.y;
vec4 nativeValue135=fma((r1).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r1.z=nativeValue135.z;
vec4 nativeValue136=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.y=nativeValue136.y;
vec4 nativeValue137=sourceSat(sourceMin((r1).yyyy,(r1).zzzz));r1.y=nativeValue137.y;
vec4 nativeValue138=((r1).yyyy)*((C_cb0[133]).xxxx);r1.y=nativeValue138.y;
vec4 nativeValue139=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r1.z=nativeValue139.z;
vec4 nativeValue140=mix((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));o0.z=nativeValue140.z;
vec4 nativeValue141=(-((r3).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue141.xyz;
vec4 nativeValue142=(r0).wwww;o0.w=nativeValue142.w;
vec4 nativeValue143=(r6).xyzx;o4.xyz=nativeValue143.xyz;
vec4 nativeValue144=(r1).xxxx;o4.w=nativeValue144.w;
vec4 nativeValue145=(r2).zwzz;o5.xy=nativeValue145.xy;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.zw=nativeValue146.zw;
vec4 nativeValue147=(r4).xyxz;o6.xyw=nativeValue147.xyw;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.z=nativeValue148.z;
vec4 nativeValue149=(r0).xyzw;o8.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=(r5).xyzx;o7.xyz=nativeValue150.xyz;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;v9.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0,o1,o2,o3,o4,o5,o6,o7,o8);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyz=o7.xyz;gl_Position=vec4(o8.x,-o8.y,2.0*o8.z-o8.w,o8.w);}
