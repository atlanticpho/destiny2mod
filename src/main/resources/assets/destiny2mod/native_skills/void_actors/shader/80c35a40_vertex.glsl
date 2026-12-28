#version 430
uniform vec4 C_cb0[140];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v7).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v7).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40800000u,0x3f800000u,0x40a00000u,0x40c00000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r3.x=nativeValue14.x;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r4.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r5.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r1.x=nativeValue17.x;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue19.w;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r0).wwww)).wxyz;r1.yzw=nativeValue20.yzw;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue24.y;
vec4 nativeValue25=((r4).yyyy)*((C_cb1[1]).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb1[0]).xyzx,(r4).xxxx,(r6).xyzx);r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[2]).xyzx,(r4).zzzz,(r6).xyzx);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r6).xyzx)+((C_cb1[3]).xyzx);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[115]).xxxx))*0xffffffffu);r0.w=nativeValue29.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffeu,0xfffffffeu,0xfffffffeu,0xfffffffeu)))));r0.w=nativeValue30.w;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r3.z=nativeValue31.z;
if(floatBitsToUint((r3).zzzz).x!=0u){
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r3.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(sourceFtou((r3).zzzz));r3.z=nativeValue33.z;
vec4 nativeValue34=sourceLoad_t2(floatBitsToUint((r3).zzzz)).xyzw;r7.xyz=nativeValue34.xyz;
}else{
vec4 nativeValue35=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue35.w;
vec4 nativeValue36=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[115]).xxxx);r3.z=nativeValue36.z;
vec4 nativeValue37=((r0).wwww)+(-((r3).zzzz));r0.w=nativeValue37.w;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.w=nativeValue38.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffdu,0xfffffffdu,0xfffffffdu,0xfffffffdu)))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).wwww,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue43.w;
vec4 nativeValue44=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue45.xyz;
}else{
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.w=nativeValue46.w;
vec4 nativeValue47=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).wwww,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue50.w;
vec4 nativeValue51=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r7.xyz=nativeValue51.xyz;
}
}
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue52.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue53.w;
vec4 nativeValue54=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue54.w;
vec4 nativeValue55=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r8.xyz=nativeValue55.xyz;
}else{
vec4 nativeValue56=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[115]).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue58.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue59.x;
vec4 nativeValue60=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue60.x;
vec4 nativeValue61=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue62.x;
vec4 nativeValue63=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue63.x;
vec4 nativeValue64=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r9.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r9).xyzx));r8.xyz=nativeValue65.xyz;
}else{
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue66.x;
vec4 nativeValue67=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue67.x;
vec4 nativeValue68=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue69.x;
vec4 nativeValue70=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue70.x;
vec4 nativeValue71=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue71.xyz;
}
}
}else{
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xyz=nativeValue73.xyz;
}
vec4 nativeValue74=((r7).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((C_cb1[0]).xyxz,(r7).xxxx,(r0).xyxw);r0.xyw=nativeValue75.xyw;
vec4 nativeValue76=fma((C_cb1[2]).xyxz,(r7).zzzz,(r0).xyxw);r0.xyw=nativeValue76.xyw;
vec4 nativeValue77=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue77.xyw;
vec4 nativeValue78=((r8).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb1[0]).xyzx,(r8).xxxx,(r4).xyzx);r4.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb1[2]).xyzx,(r8).zzzz,(r4).xyzx);r4.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r0).xywx)+((r4).xyzx);r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)));r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r7).xyzx);r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=(-((r0).xyxw))+((r7).xyxz);r0.xyw=nativeValue85.xyw;
vec4 nativeValue86=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r3.z=nativeValue86.z;
vec4 nativeValue87=sqrt((r3).zzzz);r3.z=nativeValue87.z;
vec4 nativeValue88=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r3).zzzz))*0xffffffffu);r3.z=nativeValue88.z;
vec4 nativeValue89=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r3).zzzz),uvec4(0u)));r0.xyw=nativeValue89.xyw;
vec4 nativeValue90=((r4).xyzx)+(-((r7).xyzx));r4.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r3.z=nativeValue91.z;
vec4 nativeValue92=sqrt((r3).zzzz);r3.z=nativeValue92.z;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r3).zzzz))*0xffffffffu);r3.z=nativeValue93.z;
vec4 nativeValue94=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r4).xyzx,notEqual(floatBitsToUint((r3).zzzz),uvec4(0u)));r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r3.z=nativeValue95.z;
vec4 nativeValue96=inversesqrt((r3).zzzz);r3.z=nativeValue96.z;
vec4 nativeValue97=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r3.w=nativeValue97.w;
vec4 nativeValue98=inversesqrt((r3).wwww);r3.w=nativeValue98.w;
vec4 nativeValue99=((r3).wwww)*((r4).xyzx);r4.xyz=nativeValue99.xyz;
vec4 nativeValue100=(-((r6).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r0).xyxw,(r3).zzzz,(r4).xyxz);r0.xyw=nativeValue101.xyw;
vec4 nativeValue102=((r0).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.xyw=nativeValue102.xyw;
vec4 nativeAngle103=(r2).xxxy;

vec4 nativeValue104=cos(nativeAngle103);r3.zw=nativeValue104.zw;
vec4 nativeValue105=((r3).wwww)*((r3).zzzz);r4.x=nativeValue105.x;
vec4 nativeAngle106=(r2).xxxx;
vec4 nativeValue106=sin(nativeAngle106);r2.x=nativeValue106.x;

vec4 nativeValue108=((r3).wwww)*((r2).xxxx);r4.y=nativeValue108.y;
vec4 nativeAngle109=-((r2).yyyy);
vec4 nativeValue109=sin(nativeAngle109);r4.z=nativeValue109.z;

vec4 nativeValue111=vec4(dot(((r0).xywx).xyz,((r6).xyzx).xyz));r2.x=nativeValue111.x;
vec4 nativeValue112=fma(-((r2).xxxx),(r0).xywx,(r6).xyzx);r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r2.x=nativeValue113.x;
vec4 nativeValue114=inversesqrt((r2).xxxx);r2.x=nativeValue114.x;
vec4 nativeValue115=((r2).xxxx)*((r8).xyzx);o1.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r2.x=nativeValue116.x;
vec4 nativeValue117=uintBitsToFloat(uvec4(lessThan((r2).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.x=nativeValue117.x;
vec4 nativeValue118=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r2.x=nativeValue118.x;
vec4 nativeValue119=((r4).xyzx)*((r2).xxxx);r4.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r4).xyzx,(r5).yyyy,(r7).xyzx);r4.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r2.x=nativeValue121.x;
vec4 nativeValue122=inversesqrt((r2).xxxx);r2.y=nativeValue122.y;
vec4 nativeValue123=((r2).yyyy)*((r6).xyzx);r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r6).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue124.x;
vec4 nativeValue125=(abs((r0).xxxx))+(uintBitsToFloat(uvec4(0xbf7746eau,0xbf7746eau,0xbf7746eau,0xbf7746eau)));r0.x=nativeValue125.x;
vec4 nativeValue126=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0xc1863002u,0xc1863002u,0xc1863002u,0xc1863002u))));r0.x=nativeValue126.x;
vec4 nativeValue127=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r3.y=nativeValue127.y;
vec4 nativeValue128=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue128.xy;
vec4 nativeValue129=((r4).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma((C_cb12[0]).xyzw,(r4).xxxx,(r6).xyzw);r6.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((C_cb12[2]).xyzw,(r4).zzzz,(r6).xyzw);r6.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r6).xyzw)+((C_cb12[3]).xyzw);r6.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=sqrt((r2).xxxx);r0.y=nativeValue133.y;
vec4 nativeValue134=((r0).yyyy)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.z=nativeValue134.z;
vec4 nativeValue135=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue135.y;
vec4 nativeValue136=sourceSat(sourceMin((r0).yyyy,(r0).zzzz));r0.y=nativeValue136.y;
vec4 nativeValue137=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue137.x;
vec4 nativeValue138=((r0).xxxx)*((C_cb0[15]).wwww);r0.x=nativeValue138.x;
vec4 nativeValue139=((r0).xxxx)*((C_cb0[139]).xxxx);r0.x=nativeValue139.x;
vec4 nativeValue140=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r4).wwww))*0xffffffffu);r0.y=nativeValue140.y;
vec4 nativeValue141=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue141.z;
vec4 nativeValue142=(-((r4).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue142.xyz;
vec4 nativeValue143=(r6).wwww;o0.w=nativeValue143.w;
vec4 nativeValue144=(r1).yzwy;o3.xyz=nativeValue144.xyz;
vec4 nativeValue145=(r3).xxxx;o3.w=nativeValue145.w;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.xy=nativeValue146.xy;
vec4 nativeValue147=(r2).zzzw;o4.zw=nativeValue147.zw;
vec4 nativeValue148=(r5).xxyz;o5.xzw=nativeValue148.xzw;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.y=nativeValue149.y;
vec4 nativeValue150=(r6).xyzw;o7.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=(r5).wwww;o6.x=nativeValue151.x;
vec4 nativeValue152=(r1).xxxx;o6.y=nativeValue152.y;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v7.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xy=o6.xy;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
