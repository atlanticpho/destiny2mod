#version 430
uniform vec4 C_cb0[139];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue9=((r0).wwww)+(uintBitsToFloat(uvec4(0x40000000u,0x40400000u,0x40a00000u,0x40c00000u)));r1.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue11.x;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r1.y=nativeValue13.y;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;o3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;o5.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r1.yzw=nativeValue16.yzw;
vec4 nativeValue17=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40e00000u,0x00000000u,0x00000000u)));r3.xy=nativeValue17.xy;
vec4 nativeValue18=uintBitsToFloat(sourceFtou((r3).xyxx));r3.xy=nativeValue18.xy;
vec4 nativeValue19=sourceLoad_t2(floatBitsToUint((r3).xxxx)).xyzw;o4.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r3).yyyy)).xyzw;r3.xy=nativeValue20.xy;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue24.y;
vec4 nativeValue25=((r2).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb1[0]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[2]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[114]).xxxx))*0xffffffffu);r0.w=nativeValue29.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffeu,0xfffffffeu,0xfffffffeu,0xfffffffeu)))));r0.w=nativeValue30.w;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r3.z=nativeValue31.z;
if(floatBitsToUint((r3).zzzz).x!=0u){
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))+((C_cb0[37]).xxxx);r3.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(sourceFtou((r3).zzzz));r3.z=nativeValue33.z;
vec4 nativeValue34=sourceLoad_t2(floatBitsToUint((r3).zzzz)).xyzw;r5.xyz=nativeValue34.xyz;
}else{
vec4 nativeValue35=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue35.w;
vec4 nativeValue36=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[114]).xxxx);r3.z=nativeValue36.z;
vec4 nativeValue37=((r0).wwww)+(-((r3).zzzz));r0.w=nativeValue37.w;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.w=nativeValue38.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffdu,0xfffffffdu,0xfffffffdu,0xfffffffdu)))));r0.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).wwww,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue43.w;
vec4 nativeValue44=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue45.xyz;
}else{
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.w=nativeValue46.w;
vec4 nativeValue47=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).wwww,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue50.w;
vec4 nativeValue51=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r5.xyz=nativeValue51.xyz;
}
}
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue52.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue53.w;
vec4 nativeValue54=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue54.w;
vec4 nativeValue55=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue55.xyz;
}else{
vec4 nativeValue56=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[114]).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue58.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue59.x;
vec4 nativeValue60=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue60.x;
vec4 nativeValue61=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.x=nativeValue62.x;
vec4 nativeValue63=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue63.x;
vec4 nativeValue64=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue65.xyz;
}else{
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue66.x;
vec4 nativeValue67=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue67.x;
vec4 nativeValue68=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.x=nativeValue69.x;
vec4 nativeValue70=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue70.x;
vec4 nativeValue71=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue71.xyz;
}
}
}else{
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue73.xyz;
}
vec4 nativeValue74=((r5).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((C_cb1[0]).xyxz,(r5).xxxx,(r0).xyxw);r0.xyw=nativeValue75.xyw;
vec4 nativeValue76=fma((C_cb1[2]).xyxz,(r5).zzzz,(r0).xyxw);r0.xyw=nativeValue76.xyw;
vec4 nativeValue77=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue77.xyw;
vec4 nativeValue78=((r6).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb1[0]).xyzx,(r6).xxxx,(r2).xyzx);r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb1[2]).xyzx,(r6).zzzz,(r2).xyzx);r2.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r2).xyzx)+((C_cb1[3]).xyzx);r2.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r0).xywx)+((r2).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)));r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=(-((r0).xyxw))+((r5).xyxz);r0.xyw=nativeValue85.xyw;
vec4 nativeValue86=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r3.z=nativeValue86.z;
vec4 nativeValue87=sqrt((r3).zzzz);r3.z=nativeValue87.z;
vec4 nativeValue88=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r3).zzzz))*0xffffffffu);r3.z=nativeValue88.z;
vec4 nativeValue89=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r3).zzzz),uvec4(0u)));r0.xyw=nativeValue89.xyw;
vec4 nativeValue90=((r2).xyzx)+(-((r5).xyzx));r2.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r3.z=nativeValue91.z;
vec4 nativeValue92=sqrt((r3).zzzz);r3.z=nativeValue92.z;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r3).zzzz))*0xffffffffu);r3.z=nativeValue93.z;
vec4 nativeValue94=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r2).xyzx,notEqual(floatBitsToUint((r3).zzzz),uvec4(0u)));r2.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r3.z=nativeValue95.z;
vec4 nativeValue96=inversesqrt((r3).zzzz);r3.z=nativeValue96.z;
vec4 nativeValue97=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r3.w=nativeValue97.w;
vec4 nativeValue98=inversesqrt((r3).wwww);r3.w=nativeValue98.w;
vec4 nativeValue99=((r2).xyzx)*((r3).wwww);r2.xyz=nativeValue99.xyz;
vec4 nativeValue100=(-((r4).xyzx))+((C_cb12[7]).xyzx);r4.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r0).xyxw,(r3).zzzz,(r2).xyxz);r0.xyw=nativeValue101.xyw;
vec4 nativeValue102=((r0).xyxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.xyw=nativeValue102.xyw;
vec4 nativeValue103=((r4).yzxy)*((r0).wxyw);r2.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r0).ywxy,(r4).zxyz,-((r2).xyzx));r2.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r3.z=nativeValue105.z;
vec4 nativeValue106=inversesqrt((r3).zzzz);r3.z=nativeValue106.z;
vec4 nativeValue107=((r2).xyzx)*((r3).zzzz);r2.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r0).xywx).xyz,((r4).xyzx).xyz));r3.z=nativeValue108.z;
vec4 nativeValue109=fma(-((r3).zzzz),(r0).xywx,(r4).xyzx);r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.z=nativeValue110.z;
vec4 nativeValue111=inversesqrt((r3).zzzz);r3.z=nativeValue111.z;
vec4 nativeValue112=((r3).zzzz)*((r6).xyzx);o1.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r3.z=nativeValue113.z;
vec4 nativeValue114=uintBitsToFloat(uvec4(lessThan((r3).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r3.z=nativeValue114.z;
vec4 nativeValue115=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),notEqual(floatBitsToUint((r3).zzzz),uvec4(0u)));r3.z=nativeValue115.z;
vec4 nativeValue116=((r2).xyzx)*((r3).zzzz);r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r2).xyzx,(C_cb0[12]).xxxx,(r5).xyzx);r2.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r3.z=nativeValue118.z;
vec4 nativeValue119=inversesqrt((r3).zzzz);r3.w=nativeValue119.w;
vec4 nativeValue120=((r3).wwww)*((r4).xyzx);r4.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((r4).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue121.x;
vec4 nativeValue122=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[107]).xxxx);r0.y=nativeValue122.y;
vec4 nativeValue123=((C_cb0[107]).xxxx)+((C_cb0[108]).xxxx);r0.w=nativeValue123.w;
vec4 nativeValue124=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r0.w=nativeValue124.w;
vec4 nativeAngle125=(r0).yyyw;

vec4 nativeValue126=cos(nativeAngle125);r0.yw=nativeValue126.yw;
vec4 nativeValue127=(-((r0).yyyy))+(abs((r0).xxxx));r0.x=nativeValue127.x;
vec4 nativeValue128=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue128.y;
vec4 nativeValue129=sourceSat(((r0).xxxx)/((r0).yyyy));r0.x=nativeValue129.x;
vec4 nativeValue130=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue130.y;
vec4 nativeValue131=((r2).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=fma((C_cb12[0]).xyzw,(r2).xxxx,(r4).xyzw);r4.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=fma((C_cb12[2]).xyzw,(r2).zzzz,(r4).xyzw);r4.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=sqrt((r3).zzzz);r0.y=nativeValue135.y;
vec4 nativeValue136=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)));r0.z=nativeValue136.z;
vec4 nativeValue137=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue137.y;
vec4 nativeValue138=sourceSat(sourceMin((r0).yyyy,(r0).zzzz));r0.y=nativeValue138.y;
vec4 nativeValue139=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue139.x;
vec4 nativeValue140=((r0).xxxx)*((C_cb0[10]).wwww);r0.x=nativeValue140.x;
vec4 nativeValue141=((r0).xxxx)*((C_cb0[138]).xxxx);r0.x=nativeValue141.x;
vec4 nativeValue142=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r2).wwww))*0xffffffffu);r0.y=nativeValue142.y;
vec4 nativeValue143=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue143.z;
vec4 nativeValue144=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue144.xyz;
vec4 nativeValue145=(r4).wwww;o0.w=nativeValue145.w;
vec4 nativeValue146=(r1).xxxx;o0.x=nativeValue146.x;
vec4 nativeValue147=(r1).xyzw;o6.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=(r4).xyzw;o8.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.x=nativeValue149.x;
vec4 nativeValue150=(r3).xxyx;o7.yz=nativeValue150.yz;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;v8.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0,o1,o2,o3,o4,o5,o6,o7,o8);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyz=o7.xyz;gl_Position=vec4(o8.x,-o8.y,2.0*o8.z-o8.w,o8.w);}
