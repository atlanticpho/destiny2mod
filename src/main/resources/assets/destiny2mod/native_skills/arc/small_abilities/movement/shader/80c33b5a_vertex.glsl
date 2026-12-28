#version 430
uniform vec4 C_cb0[149];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v11).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v11).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40c00000u,0x40400000u,0x40a00000u,0x41000000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).wxyz;r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xwyz;r1.y=nativeValue14.y;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).wwww)).yzxw;r1.zw=nativeValue15.zw;
vec4 nativeValue16=((r0).wwww)+(uintBitsToFloat(uvec4(0x40800000u,0x3f800000u,0x40e00000u,0x41100000u)));r3.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=uintBitsToFloat(sourceFtou((r3).xyzw));r3.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=sourceLoad_t2(floatBitsToUint((r3).xxxx)).xyzw;r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r0).wwww));r3.x=nativeValue19.x;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r3).xxxx)).xyzw;o3.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r3).yyyy)).xyzw;o4.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=sourceLoad_t2(floatBitsToUint((r3).zzzz)).xyzw;r5.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=sourceLoad_t2(floatBitsToUint((r3).wwww)).xyzw;r3.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r0).wwww)+(uintBitsToFloat(uvec4(0x40000000u,0x41200000u,0x00000000u,0x00000000u)));r6.xy=nativeValue24.xy;
vec4 nativeValue25=uintBitsToFloat(sourceFtou((r6).xyxx));r6.xy=nativeValue25.xy;
vec4 nativeValue26=sourceLoad_t2(floatBitsToUint((r6).xxxx)).xyzw;o5.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=sourceLoad_t2(floatBitsToUint((r6).yyyy)).xyzw;r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue31.y;
vec4 nativeValue32=((r4).yyyy)*((C_cb1[1]).xyzx);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb1[0]).xyzx,(r4).xxxx,(r7).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((C_cb1[2]).xyzx,(r4).zzzz,(r7).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xyzx)+((C_cb1[3]).xyzx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[115]).xxxx))*0xffffffffu);r0.w=nativeValue36.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue37.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue39.w;
vec4 nativeValue40=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r8.xyz=nativeValue40.xyz;
}else{
vec4 nativeValue41=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[115]).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue43.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue44.x;
vec4 nativeValue45=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue45.x;
vec4 nativeValue46=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue48.x;
vec4 nativeValue49=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r9.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r9).xyzx));r8.xyz=nativeValue50.xyz;
}else{
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue51.x;
vec4 nativeValue52=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue52.x;
vec4 nativeValue53=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue55.x;
vec4 nativeValue56=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue56.xyz;
}
}
}else{
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xyz=nativeValue57.xyz;
}
vec4 nativeValue58=((r8).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue58.xyw;
vec4 nativeValue59=fma((C_cb1[0]).xyxz,(r8).xxxx,(r0).xyxw);r0.xyw=nativeValue59.xyw;
vec4 nativeValue60=fma((C_cb1[2]).xyxz,(r8).zzzz,(r0).xyxw);r0.xyw=nativeValue60.xyw;
vec4 nativeValue61=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue61.xyw;
vec4 nativeValue62=(-((r7).xyxz))+((r0).xyxw);r0.xyw=nativeValue62.xyw;
vec4 nativeValue63=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r4.x=nativeValue63.x;
vec4 nativeValue64=sqrt((r4).xxxx);r4.x=nativeValue64.x;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r4).xxxx))*0xffffffffu);r4.x=nativeValue65.x;
vec4 nativeValue66=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r4).xxxx),uvec4(0u)));r0.xyw=nativeValue66.xyw;
vec4 nativeValue67=(-((r7).xyzx))+((C_cb12[7]).xyzx);r4.xyz=nativeValue67.xyz;
vec4 nativeAngle68=(r2).xyxx;

vec4 nativeValue69=cos(nativeAngle68);r8.xy=nativeValue69.xy;
vec4 nativeValue70=((r8).yyyy)*((r8).xxxx);r9.x=nativeValue70.x;
vec4 nativeAngle71=(r2).xxxx;
vec4 nativeValue71=sin(nativeAngle71);r2.x=nativeValue71.x;

vec4 nativeValue73=((r8).yyyy)*((r2).xxxx);r9.y=nativeValue73.y;
vec4 nativeAngle74=-((r2).yyyy);
vec4 nativeValue74=sin(nativeAngle74);r9.z=nativeValue74.z;

vec4 nativeValue76=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[102]).xxxx);r2.x=nativeValue76.x;
vec4 nativeAngle77=(r2).xxxx;
vec4 nativeValue77=sin(nativeAngle77);r2.x=nativeValue77.x;
vec4 nativeValue78=cos(nativeAngle77);r8.x=nativeValue78.x;
vec4 nativeValue79=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.y=nativeValue79.y;
vec4 nativeValue80=inversesqrt((r2).yyyy);r2.y=nativeValue80.y;
vec4 nativeValue81=((r0).xyxw)*((r2).yyyy);r0.xyw=nativeValue81.xyw;
vec4 nativeValue82=((r0).xxyw)*((r2).xxxx);r8.yzw=nativeValue82.yzw;
vec4 nativeValue83=(-((r8).zwyz))*((r9).zxyz);r10.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r9).yzxy,-((r8).wyzw),-((r10).xyzx));r10.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r9).xyzx).xyz,(-((r8).yzwy)).xyz));r2.x=nativeValue85.x;
vec4 nativeValue86=-((r2).xxxx);r10.w=nativeValue86.w;
vec4 nativeValue87=((r9).xyzx)*((r8).xxxx);r9.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue88.w;
vec4 nativeValue89=((r9).xyzw)+((r10).xyzw);r9.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r8).wyzw)*((r9).yzxy);r10.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r8).zwyz,(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r8).xxxx,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r9).wwww,(r8).yzwy,(r9).xyzx);r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r6).xxxx)*((r8).xyzx);r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r2.x=nativeValue95.x;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan((r2).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.x=nativeValue96.x;
vec4 nativeValue97=mix((r8).xyzx,-((r8).xyzx),notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r7).xyzx)+((r8).xyzx);r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r2.x=nativeValue99.x;
vec4 nativeValue100=inversesqrt((r2).xxxx);r2.x=nativeValue100.x;
vec4 nativeValue101=((r2).xxxx)*((r4).xyzx);r4.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((r4).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue102.x;
vec4 nativeValue103=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[108]).xxxx);r0.y=nativeValue103.y;
vec4 nativeValue104=((C_cb0[108]).xxxx)+((C_cb0[109]).xxxx);r0.w=nativeValue104.w;
vec4 nativeValue105=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r0.w=nativeValue105.w;
vec4 nativeAngle106=(r0).yyyw;

vec4 nativeValue107=cos(nativeAngle106);r0.yw=nativeValue107.yw;
vec4 nativeValue108=(-((r0).yyyy))+(abs((r0).xxxx));r0.x=nativeValue108.x;
vec4 nativeValue109=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue109.y;
vec4 nativeValue110=sourceSat(((r0).xxxx)/((r0).yyyy));r0.x=nativeValue110.x;
vec4 nativeValue111=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue111.y;
vec4 nativeValue112=((r7).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=fma((C_cb12[0]).xyzw,(r7).xxxx,(r4).xyzw);r4.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=fma((C_cb12[2]).xyzw,(r7).zzzz,(r4).xyzw);r4.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r0).xxxx)*((C_cb0[10]).wwww);r0.x=nativeValue116.x;
vec4 nativeValue117=((r0).xxxx)*((C_cb0[148]).xxxx);r0.x=nativeValue117.x;
vec4 nativeValue118=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r1).zzzz))*0xffffffffu);r0.y=nativeValue118.y;
vec4 nativeValue119=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue119.z;
vec4 nativeValue120=(-((r7).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue120.xyz;
vec4 nativeValue121=(r1).yyyy;o0.x=nativeValue121.x;
vec4 nativeValue122=(r4).wwww;o0.w=nativeValue122.w;
vec4 nativeValue123=(r2).zwzz;o6.xy=nativeValue123.xy;
vec4 nativeValue124=(r5).xxxy;o6.zw=nativeValue124.zw;
vec4 nativeValue125=(r5).zwzz;o7.xy=nativeValue125.xy;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.zw=nativeValue126.zw;
vec4 nativeValue127=(r1).xwxx;o8.xy=nativeValue127.xy;
vec4 nativeValue128=(r3).xxxy;o8.zw=nativeValue128.zw;
vec4 nativeValue129=(r3).zwzz;o9.xy=nativeValue129.xy;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.zw=nativeValue130.zw;
vec4 nativeValue131=(r4).xyzw;o11.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyz=nativeValue132.xyz;
vec4 nativeValue133=(r6).xyzx;o10.xyz=nativeValue133.xyz;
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
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD9;
out vec4 Native_TEXCOORD10;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;v11.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyz=o10.xyz;gl_Position=vec4(o11.x,-o11.y,2.0*o11.z-o11.w,o11.w);}
