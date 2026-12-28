#version 430
uniform vec4 C_cb0[136];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v5).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v5).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue11.x;
vec4 nativeValue12=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40400000u,0x40800000u,0x00000000u)));r2.xyz=nativeValue12.xyz;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r2).xyzx));r2.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;o3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r2).zzzz)).yzwx;r2.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue20.y;
vec4 nativeValue21=((r3).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb1[0]).xyzx,(r3).xxxx,(r4).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[2]).xyzx,(r3).zzzz,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[124]).xxxx))*0xffffffffu);r0.w=nativeValue25.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffeu,0xfffffffeu,0xfffffffeu,0xfffffffeu)))));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r1.z=nativeValue27.z;
if(floatBitsToUint((r1).zzzz).x!=0u){
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r1.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(sourceFtou((r1).zzzz));r1.z=nativeValue29.z;
vec4 nativeValue30=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r5.xyz=nativeValue30.xyz;
}else{
vec4 nativeValue31=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue31.w;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[124]).xxxx);r1.z=nativeValue32.z;
vec4 nativeValue33=((r0).wwww)+(-((r1).zzzz));r0.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.w=nativeValue34.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffdu,0xfffffffdu,0xfffffffdu,0xfffffffdu)))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue36.w;
vec4 nativeValue37=fma((r0).wwww,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue38.w;
vec4 nativeValue39=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue39.w;
vec4 nativeValue40=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue41.xyz;
}else{
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue43.w;
vec4 nativeValue44=fma((r0).wwww,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue45.w;
vec4 nativeValue46=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue46.w;
vec4 nativeValue47=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r5.xyz=nativeValue47.xyz;
}
}
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue48.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue49=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue50.w;
vec4 nativeValue51=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue51.xyz;
}else{
vec4 nativeValue52=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[124]).xxxx);r0.w=nativeValue52.w;
vec4 nativeValue53=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue54.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue55.x;
vec4 nativeValue56=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue56.x;
vec4 nativeValue57=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue59.x;
vec4 nativeValue60=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue61.xyz;
}else{
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue62.x;
vec4 nativeValue63=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue63.x;
vec4 nativeValue64=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue64.x;
vec4 nativeValue65=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue65.x;
vec4 nativeValue66=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue66.x;
vec4 nativeValue67=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue67.xyz;
}
}
}else{
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue69.xyz;
}
vec4 nativeValue70=((r5).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue70.xyw;
vec4 nativeValue71=fma((C_cb1[0]).xyxz,(r5).xxxx,(r0).xyxw);r0.xyw=nativeValue71.xyw;
vec4 nativeValue72=fma((C_cb1[2]).xyxz,(r5).zzzz,(r0).xyxw);r0.xyw=nativeValue72.xyw;
vec4 nativeValue73=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue73.xyw;
vec4 nativeValue74=((r6).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb1[0]).xyzx,(r6).xxxx,(r3).xyzx);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb1[2]).xyzx,(r6).zzzz,(r3).xyzx);r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r0).xywx)+((r3).xyzx);r5.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)));r5.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=(-((r0).xyxw))+((r5).xyxz);r0.xyw=nativeValue81.xyw;
vec4 nativeValue82=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue82.z;
vec4 nativeValue83=sqrt((r1).zzzz);r1.z=nativeValue83.z;
vec4 nativeValue84=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).zzzz))*0xffffffffu);r1.z=nativeValue84.z;
vec4 nativeValue85=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.xyw=nativeValue85.xyw;
vec4 nativeValue86=((r3).xyzx)+(-((r5).xyzx));r3.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r1.z=nativeValue87.z;
vec4 nativeValue88=sqrt((r1).zzzz);r1.z=nativeValue88.z;
vec4 nativeValue89=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).zzzz))*0xffffffffu);r1.z=nativeValue89.z;
vec4 nativeValue90=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyzx,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r3.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue91.z;
vec4 nativeValue92=inversesqrt((r1).zzzz);r1.z=nativeValue92.z;
vec4 nativeValue93=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r1.w=nativeValue93.w;
vec4 nativeValue94=inversesqrt((r1).wwww);r1.w=nativeValue94.w;
vec4 nativeValue95=((r1).wwww)*((r3).xyzx);r3.xyz=nativeValue95.xyz;
vec4 nativeValue96=(-((r4).xyzx))+((C_cb12[7]).xyzx);r4.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r0).xyxw,(r1).zzzz,(r3).xyxz);r0.xyw=nativeValue97.xyw;
vec4 nativeValue98=((r0).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.xyw=nativeValue98.xyw;
vec4 nativeValue99=((r4).yzxy)*((r0).wxyw);r3.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r0).ywxy,(r4).zxyz,-((r3).xyzx));r3.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r1.z=nativeValue101.z;
vec4 nativeValue102=inversesqrt((r1).zzzz);r1.z=nativeValue102.z;
vec4 nativeValue103=((r1).zzzz)*((r3).xyzx);r3.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r0).xywx).xyz,((r4).xyzx).xyz));r1.z=nativeValue104.z;
vec4 nativeValue105=fma(-((r1).zzzz),(r0).xywx,(r4).xyzx);r6.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r1.z=nativeValue106.z;
vec4 nativeValue107=inversesqrt((r1).zzzz);r1.z=nativeValue107.z;
vec4 nativeValue108=((r1).zzzz)*((r6).xyzx);r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r1.z=nativeValue109.z;
vec4 nativeValue110=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.z=nativeValue110.z;
vec4 nativeValue111=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.z=nativeValue111.z;
vec4 nativeValue112=((r3).xyzx)*((r1).zzzz);r3.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r2).xxxx)*((r3).xyzx);r7.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r3).xyzx,(r2).xxxx,(r5).xyzx);r3.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r1.z=nativeValue115.z;
vec4 nativeValue116=inversesqrt((r1).zzzz);r1.w=nativeValue116.w;
vec4 nativeValue117=((r1).wwww)*((r4).xyzx);r4.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.w=nativeValue118.w;
vec4 nativeValue119=inversesqrt((r1).wwww);r1.w=nativeValue119.w;
vec4 nativeValue120=fma((r7).xyzx,(r1).wwww,-((r6).xyzx));r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x00000000u)),(r6).xyzx);o1.xyz=nativeValue121.xyz;
vec4 nativeValue122=vec4(dot(((r4).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue122.x;
vec4 nativeValue123=(abs((r0).xxxx))+(uintBitsToFloat(uvec4(0xbf7746eau,0xbf7746eau,0xbf7746eau,0xbf7746eau)));r0.x=nativeValue123.x;
vec4 nativeValue124=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0xc1863002u,0xc1863002u,0xc1863002u,0xc1863002u))));r0.x=nativeValue124.x;
vec4 nativeValue125=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r1.y=nativeValue125.y;
vec4 nativeValue126=((r1).xyxx)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue126.xy;
vec4 nativeValue127=((r3).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=fma((C_cb12[0]).xyzw,(r3).xxxx,(r4).xyzw);r4.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=fma((C_cb12[2]).xyzw,(r3).zzzz,(r4).xyzw);r4.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=sqrt((r1).zzzz);r0.y=nativeValue131.y;
vec4 nativeValue132=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)));r0.z=nativeValue132.z;
vec4 nativeValue133=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue133.y;
vec4 nativeValue134=sourceSat(sourceMin((r0).yyyy,(r0).zzzz));r0.y=nativeValue134.y;
vec4 nativeValue135=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue135.x;
vec4 nativeValue136=((r0).xxxx)*((C_cb0[14]).yyyy);r0.x=nativeValue136.x;
vec4 nativeValue137=((r0).xxxx)*((C_cb0[135]).xxxx);r0.x=nativeValue137.x;
vec4 nativeValue138=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r0.y=nativeValue138.y;
vec4 nativeValue139=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue139.z;
vec4 nativeValue140=(-((r3).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue140.xyz;
vec4 nativeValue141=(r4).wwww;o0.w=nativeValue141.w;
vec4 nativeValue142=(r1).xxxx;o4.x=nativeValue142.x;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.yzw=nativeValue143.yzw;
vec4 nativeValue144=(r4).xyzw;o6.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=(r2).xyzx;o5.xyz=nativeValue145.xyz;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v5.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyz=o5.xyz;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
