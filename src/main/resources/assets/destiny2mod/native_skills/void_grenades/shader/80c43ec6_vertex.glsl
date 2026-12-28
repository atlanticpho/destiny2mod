#version 430
uniform vec4 C_cb0[126];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v11).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v11).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x0000000bu,0x0000000bu,0x0000000bu,0x0000000bu))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzw))));r0.zw=nativeValue8.zw;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x41000000u,0x40800000u,0x40a00000u,0x41100000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).wxyz;r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(sourceFtou((r0).wwww));r1.y=nativeValue15.y;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;o3.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r4.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x40400000u,0x41200000u)));r5.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r5).xyzw));r5.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r5).xxxx)).xyzw;o4.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r5).yyyy)).xyzw;o5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=sourceLoad_t2(floatBitsToUint((r5).zzzz)).xyzw;o6.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=sourceLoad_t2(floatBitsToUint((r5).wwww)).wxyz;r1.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).wwww)+(uintBitsToFloat(uvec4(0x40e00000u,0x40e00000u,0x40e00000u,0x40e00000u)));r0.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue25.w;
vec4 nativeValue26=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r3).yyyy)*((C_cb1[1]).xyzx);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[0]).xyzx,(r3).xxxx,(r6).xyzx);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb1[2]).xyzx,(r3).zzzz,(r6).xyzx);r6.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r6).xyzx)+((C_cb1[3]).xyzx);r6.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[118]).xxxx))*0xffffffffu);r0.w=nativeValue31.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue32.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue33=(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue34.w;
vec4 nativeValue35=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r7.xyz=nativeValue35.xyz;
}else{
vec4 nativeValue36=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[118]).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue38.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue39.x;
vec4 nativeValue40=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue40.x;
vec4 nativeValue41=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue43.x;
vec4 nativeValue44=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue45.xyz;
}else{
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue46.x;
vec4 nativeValue47=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue47.x;
vec4 nativeValue48=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue48.x;
vec4 nativeValue49=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.x=nativeValue49.x;
vec4 nativeValue50=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue50.x;
vec4 nativeValue51=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue51.xyz;
}
}
}else{
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyz=nativeValue52.xyz;
}
vec4 nativeValue53=((r7).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=fma((C_cb1[0]).xyxz,(r7).xxxx,(r0).xyxw);r0.xyw=nativeValue54.xyw;
vec4 nativeValue55=fma((C_cb1[2]).xyxz,(r7).zzzz,(r0).xyxw);r0.xyw=nativeValue55.xyw;
vec4 nativeValue56=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue56.xyw;
vec4 nativeValue57=(-((r6).xyxz))+((r0).xyxw);r0.xyw=nativeValue57.xyw;
vec4 nativeValue58=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r3.x=nativeValue58.x;
vec4 nativeValue59=sqrt((r3).xxxx);r3.x=nativeValue59.x;
vec4 nativeValue60=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r3).xxxx))*0xffffffffu);r3.x=nativeValue60.x;
vec4 nativeValue61=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r0.xyw=nativeValue61.xyw;
vec4 nativeValue62=(-((r6).xyzx))+((C_cb12[7]).xyzx);r3.xyz=nativeValue62.xyz;
vec4 nativeAngle63=(r2).xyxx;

vec4 nativeValue64=cos(nativeAngle63);r7.xy=nativeValue64.xy;
vec4 nativeValue65=((r7).yyyy)*((r7).xxxx);r8.x=nativeValue65.x;
vec4 nativeAngle66=(r2).xxxx;
vec4 nativeValue66=sin(nativeAngle66);r2.x=nativeValue66.x;

vec4 nativeValue68=((r7).yyyy)*((r2).xxxx);r8.y=nativeValue68.y;
vec4 nativeAngle69=-((r2).yyyy);
vec4 nativeValue69=sin(nativeAngle69);r8.z=nativeValue69.z;

vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.z=nativeValue71.z;
vec4 nativeValue72=fract((C_cb0[121]).xxxx);r2.x=nativeValue72.x;
vec4 nativeValue73=mix((r2).xxxx,(C_cb0[120]).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r2.x=nativeValue73.x;
vec4 nativeValue74=((r2).xxxx)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r2.x=nativeValue74.x;
vec4 nativeAngle75=(r2).xxxx;
vec4 nativeValue75=sin(nativeAngle75);r2.x=nativeValue75.x;
vec4 nativeValue76=cos(nativeAngle75);r7.x=nativeValue76.x;
vec4 nativeValue77=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.y=nativeValue77.y;
vec4 nativeValue78=inversesqrt((r2).yyyy);r2.y=nativeValue78.y;
vec4 nativeValue79=((r0).xyxw)*((r2).yyyy);r0.xyw=nativeValue79.xyw;
vec4 nativeValue80=((r0).xxyw)*((r2).xxxx);r7.yzw=nativeValue80.yzw;
vec4 nativeValue81=(-((r7).zwyz))*((r8).zxyz);r9.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r8).yzxy,-((r7).wyzw),-((r9).xyzx));r9.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r8).xyzx).xyz,(-((r7).yzwy)).xyz));r2.x=nativeValue83.x;
vec4 nativeValue84=-((r2).xxxx);r9.w=nativeValue84.w;
vec4 nativeValue85=((r8).xyzx)*((r7).xxxx);r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue86.w;
vec4 nativeValue87=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r7).wyzw)*((r8).yzxy);r9.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r7).zwyz,(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r7).xxxx,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r8).wwww,(r7).yzwy,(r8).xyzx);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r4).wwww)*((r7).xyzx);r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r7).xyzx,(r4).wwww,(r6).xyzx);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r2.x=nativeValue94.x;
vec4 nativeValue95=inversesqrt((r2).xxxx);r2.y=nativeValue95.y;
vec4 nativeValue96=((r2).yyyy)*((r3).xyzx);r3.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r2.y=nativeValue97.y;
vec4 nativeValue98=inversesqrt((r2).yyyy);r2.y=nativeValue98.y;
vec4 nativeValue99=((r2).yyyy)*((r8).xyzx);o1.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot(((r3).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue100.x;
vec4 nativeValue101=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[111]).xxxx);r0.y=nativeValue101.y;
vec4 nativeValue102=((C_cb0[111]).xxxx)+((C_cb0[112]).xxxx);r0.w=nativeValue102.w;
vec4 nativeValue103=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r0.w=nativeValue103.w;
vec4 nativeAngle104=(r0).yyyw;

vec4 nativeValue105=cos(nativeAngle104);r0.yw=nativeValue105.yw;
vec4 nativeValue106=(-((r0).yyyy))+(abs((r0).xxxx));r0.x=nativeValue106.x;
vec4 nativeValue107=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue107.y;
vec4 nativeValue108=sourceSat(((r0).xxxx)/((r0).yyyy));r0.x=nativeValue108.x;
vec4 nativeValue109=mix((C_cb0[121]).xxxx,(C_cb0[120]).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));o0.y=nativeValue109.y;
vec4 nativeValue110=((r6).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=fma((C_cb12[0]).xyzw,(r6).xxxx,(r7).xyzw);r7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((C_cb12[2]).xyzw,(r6).zzzz,(r7).xyzw);r7.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r7).xyzw)+((C_cb12[3]).xyzw);r7.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=sqrt((r2).xxxx);r0.y=nativeValue114.y;
vec4 nativeValue115=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)));r0.z=nativeValue115.z;
vec4 nativeValue116=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue116.y;
vec4 nativeValue117=sourceSat(sourceMin((r0).yyyy,(r0).zzzz));r0.y=nativeValue117.y;
vec4 nativeValue118=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue118.x;
vec4 nativeValue119=((r0).xxxx)*((C_cb0[125]).xxxx);r0.x=nativeValue119.x;
vec4 nativeValue120=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r0.y=nativeValue120.y;
vec4 nativeValue121=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue121.z;
vec4 nativeValue122=(-((r6).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue122.xyz;
vec4 nativeValue123=(r7).wwww;o0.w=nativeValue123.w;
vec4 nativeValue124=(r1).xxxx;o0.x=nativeValue124.x;
vec4 nativeValue125=(r5).xyzx;o7.xyz=nativeValue125.xyz;
vec4 nativeValue126=(r1).xxxx;o7.w=nativeValue126.w;
vec4 nativeValue127=(r2).zwzz;o8.xy=nativeValue127.xy;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.zw=nativeValue128.zw;
vec4 nativeValue129=(r4).xyxx;o9.xy=nativeValue129.xy;
vec4 nativeValue130=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.zw=nativeValue130.zw;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o10.xz=nativeValue131.xz;
vec4 nativeValue132=(r4).zzzw;o10.yw=nativeValue132.yw;
vec4 nativeValue133=(r7).xyzw;o12.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=(r1).yzwy;o11.xyz=nativeValue134.xyz;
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
out vec4 Native_TEXCOORD11;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;v11.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyzw=o10.xyzw;Native_TEXCOORD11.xyz=o11.xyz;gl_Position=vec4(o12.x,-o12.y,2.0*o12.z-o12.w,o12.w);}
