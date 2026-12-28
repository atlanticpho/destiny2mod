#version 430
uniform vec4 C_cb0[143];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[4];
uniform sampler3D C_t3_s1;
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11){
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
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue11.x;
vec4 nativeValue12=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x40a00000u,0x40c00000u)));r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r2).xyzw));r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x40e00000u,0x40800000u,0x00000000u)));r1.yz=nativeValue18.yz;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r1).yyzy));r1.yz=nativeValue19.yz;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r1).zzzz)).wxyz;r1.yzw=nativeValue21.yzw;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue25.y;
vec4 nativeValue26=((r3).yyyy)*((C_cb1[1]).xyzx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[0]).xyzx,(r3).xxxx,(r7).xyzx);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[2]).xyzx,(r3).zzzz,(r7).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r7).xyzx)+((C_cb1[3]).xyzx);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[135]).xxxx))*0xffffffffu);r0.w=nativeValue30.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue31.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue33.w;
vec4 nativeValue34=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r8.xyz=nativeValue34.xyz;
}else{
vec4 nativeValue35=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[135]).xxxx);r0.w=nativeValue35.w;
vec4 nativeValue36=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue37.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue38.x;
vec4 nativeValue39=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue39.x;
vec4 nativeValue40=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue42.x;
vec4 nativeValue43=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r9).xyzx));r8.xyz=nativeValue44.xyz;
}else{
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue45.x;
vec4 nativeValue46=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue46.x;
vec4 nativeValue47=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue48.x;
vec4 nativeValue49=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue49.x;
vec4 nativeValue50=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue50.xyz;
}
}
}else{
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xyz=nativeValue51.xyz;
}
vec4 nativeValue52=((r8).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=fma((C_cb1[0]).xyxz,(r8).xxxx,(r0).xyxw);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=fma((C_cb1[2]).xyxz,(r8).zzzz,(r0).xyxw);r0.xyw=nativeValue54.xyw;
vec4 nativeValue55=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue55.xyw;
vec4 nativeValue56=(-((r7).xyxz))+((r0).xyxw);r0.xyw=nativeValue56.xyw;
vec4 nativeValue57=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r3.x=nativeValue57.x;
vec4 nativeValue58=sqrt((r3).xxxx);r3.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r3).xxxx))*0xffffffffu);r3.x=nativeValue59.x;
vec4 nativeValue60=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r0.xyw=nativeValue60.xyw;
vec4 nativeValue61=(-((r7).yzxy))+((C_cb12[7]).yzxy);r3.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r0).wxyw)*((r3).xyzx);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r0).ywxy,(r3).yzxy,-((r8).xyzx));r3.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r6.w=nativeValue64.w;
vec4 nativeValue65=inversesqrt((r6).wwww);r6.w=nativeValue65.w;
vec4 nativeValue66=((r3).xyzx)*((r6).wwww);r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[122]).xxxx);r6.w=nativeValue67.w;
vec4 nativeAngle68=(r6).wwww;
vec4 nativeValue68=sin(nativeAngle68);r8.x=nativeValue68.x;
vec4 nativeValue69=cos(nativeAngle68);r9.x=nativeValue69.x;
vec4 nativeValue70=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r6.w=nativeValue70.w;
vec4 nativeValue71=inversesqrt((r6).wwww);r6.w=nativeValue71.w;
vec4 nativeValue72=((r0).xyxw)*((r6).wwww);r0.xyw=nativeValue72.xyw;
vec4 nativeValue73=((r0).xyxw)*((r8).xxxx);r0.xyw=nativeValue73.xyw;
vec4 nativeValue74=(-((r0).ywxy))*((r3).zxyz);r8.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r3).yzxy,-((r0).wxyw),-((r8).xyzx));r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r3).xyzx).xyz,(-((r0).xywx)).xyz));r6.w=nativeValue76.w;
vec4 nativeValue77=-((r6).wwww);r8.w=nativeValue77.w;
vec4 nativeValue78=((r3).xyzx)*((r9).xxxx);r10.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue79.w;
vec4 nativeValue80=((r8).xyzw)+((r10).xyzw);r8.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r0).wxyw)*((r8).yzxy);r3.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r0).ywxy,(r8).zxyz,-((r3).xyzx));r3.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r9).xxxx,(r8).xyzx,(r3).xyzx);r3.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r8).wwww,(r0).xyxw,(r3).xyxz);r0.xyw=nativeValue84.xyw;
vec4 nativeValue85=((r0).xyxw)*((C_cb0[22]).wwww);r0.xyw=nativeValue85.xyw;
vec4 nativeValue86=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r3.x=nativeValue86.x;
vec4 nativeValue87=uintBitsToFloat(uvec4(lessThan((r3).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r3.x=nativeValue87.x;
vec4 nativeValue88=mix((r0).xyxw,-((r0).xyxw),notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r0.xyw=nativeValue88.xyw;
vec4 nativeValue89=((r0).xyxw)+((r7).xyxz);r0.xyw=nativeValue89.xyw;
vec4 nativeValue90=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue90.y;
vec4 nativeValue91=fma((C_cb0[113]).xxxx,(C_cb0[17]).xyzx,(C_cb0[18]).xyzx);r3.xyz=nativeValue91.xyz;
vec4 nativeValue92=(-((r0).xywx))+((r3).xyzx);r3.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r0).xywx,uintBitsToFloat(uvec4(0x3c75c28fu,0x3c75c28fu,0x3cf5c28fu,0x00000000u)),(r4).xyzx);r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r7).xyzx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0x00000000u)));r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r5).wwww)*((r7).xyzx);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r3).xyzx,(r2).wwww,(r7).xyzx);r3.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r0).xywx)+((r3).xyzx);r0.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r0).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((C_cb12[0]).xyzw,(r0).xxxx,(r7).xyzw);r7.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=fma((C_cb12[2]).xyzw,(r0).zzzz,(r7).xyzw);r7.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r7).xyzw)+((C_cb12[3]).xyzw);r7.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((C_cb0[17]).wwww)*((C_cb0[142]).xxxx);r0.w=nativeValue103.w;
vec4 nativeValue104=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r4).wwww))*0xffffffffu);r3.x=nativeValue104.x;
vec4 nativeValue105=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));o0.z=nativeValue105.z;
vec4 nativeValue106=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue106.xyz;
vec4 nativeValue107=(r3).wwww;o0.x=nativeValue107.x;
vec4 nativeValue108=(r7).wwww;o0.w=nativeValue108.w;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyz=nativeValue109.xyz;
vec4 nativeValue110=(r6).zzzz;o1.w=nativeValue110.w;
vec4 nativeValue111=(r4).xyzx;o3.xyz=nativeValue111.xyz;
vec4 nativeValue112=(r1).xxxx;o3.w=nativeValue112.w;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=(r1).yzwy;o5.xyz=nativeValue114.xyz;
vec4 nativeValue115=(r5).wwww;o5.w=nativeValue115.w;
vec4 nativeValue116=(r5).xyzx;o6.xyz=nativeValue116.xyz;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.w=nativeValue117.w;
vec4 nativeValue118=(r2).xyzx;o7.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.w=nativeValue119.w;
vec4 nativeValue120=(r2).wwww;o8.x=nativeValue120.x;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.yw=nativeValue121.yw;
vec4 nativeValue122=(r6).xxxx;o8.z=nativeValue122.z;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.xyz=nativeValue123.xyz;
vec4 nativeValue124=(r6).yyyy;o9.w=nativeValue124.w;
vec4 nativeValue125=(r7).xyzw;o11.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o10.xyz=nativeValue126.xyz;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD10;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD9;
out vec4 Native_TEXCOORD30;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;v9.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD10.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD30.xyz=o10.xyz;gl_Position=vec4(o11.x,-o11.y,2.0*o11.z-o11.w,o11.w);}
