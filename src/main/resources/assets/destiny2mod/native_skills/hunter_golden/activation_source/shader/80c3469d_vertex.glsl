#version 430
uniform vec4 C_cb0[131];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40800000u,0x3f800000u,0x40000000u,0x40a00000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).wxyz;r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r4.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r0).wwww));r1.y=nativeValue16.y;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;o3.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue19.w;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r0).wwww)).zxyw;r1.yz=nativeValue20.yz;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue24.y;
vec4 nativeValue25=((r3).yyyy)*((C_cb1[1]).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb1[0]).xyzx,(r3).xxxx,(r5).xyzx);r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[2]).xyzx,(r3).zzzz,(r5).xyzx);r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r5).xyzx)+((C_cb1[3]).xyzx);r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[116]).xxxx))*0xffffffffu);r0.w=nativeValue29.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue30.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue32.w;
vec4 nativeValue33=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue33.xyz;
}else{
vec4 nativeValue34=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[116]).xxxx);r0.w=nativeValue34.w;
vec4 nativeValue35=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue36.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue37.x;
vec4 nativeValue38=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue41.x;
vec4 nativeValue42=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue43.xyz;
}else{
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue44.x;
vec4 nativeValue45=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue45.x;
vec4 nativeValue46=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue48.x;
vec4 nativeValue49=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue49.xyz;
}
}
}else{
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue50.xyz;
}
vec4 nativeValue51=((r6).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=fma((C_cb1[0]).xyxz,(r6).xxxx,(r0).xyxw);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=fma((C_cb1[2]).xyxz,(r6).zzzz,(r0).xyxw);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue54.xyw;
vec4 nativeValue55=(-((r5).xyxz))+((r0).xyxw);r0.xyw=nativeValue55.xyw;
vec4 nativeValue56=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue56.w;
vec4 nativeValue57=sqrt((r1).wwww);r1.w=nativeValue57.w;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue58.w;
vec4 nativeValue59=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.xyw=nativeValue59.xyw;
vec4 nativeValue60=(-((r5).xyzx))+((C_cb12[7]).xyzx);r3.xyz=nativeValue60.xyz;
vec4 nativeAngle61=(r2).xyxx;

vec4 nativeValue62=cos(nativeAngle61);r6.xy=nativeValue62.xy;
vec4 nativeValue63=((r6).yyyy)*((r6).xxxx);r7.x=nativeValue63.x;
vec4 nativeAngle64=(r2).xxxx;
vec4 nativeValue64=sin(nativeAngle64);r1.w=nativeValue64.w;

vec4 nativeValue66=((r6).yyyy)*((r1).wwww);r7.y=nativeValue66.y;
vec4 nativeAngle67=-((r2).yyyy);
vec4 nativeValue67=sin(nativeAngle67);r7.z=nativeValue67.z;

vec4 nativeValue69=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[118]).xxxx);r1.w=nativeValue69.w;
vec4 nativeAngle70=(r1).wwww;
vec4 nativeValue70=sin(nativeAngle70);r2.x=nativeValue70.x;
vec4 nativeValue71=cos(nativeAngle70);r6.x=nativeValue71.x;
vec4 nativeValue72=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue72.w;
vec4 nativeValue73=inversesqrt((r1).wwww);r1.w=nativeValue73.w;
vec4 nativeValue74=((r0).xyxw)*((r1).wwww);r0.xyw=nativeValue74.xyw;
vec4 nativeValue75=((r0).xxyw)*((r2).xxxx);r6.yzw=nativeValue75.yzw;
vec4 nativeValue76=(-((r6).zwyz))*((r7).zxyz);r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r7).yzxy,-((r6).wyzw),-((r8).xyzx));r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((r7).xyzx).xyz,(-((r6).yzwy)).xyz));r1.w=nativeValue78.w;
vec4 nativeValue79=-((r1).wwww);r8.w=nativeValue79.w;
vec4 nativeValue80=((r7).xyzx)*((r6).xxxx);r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue81.w;
vec4 nativeValue82=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r6).wyzw)*((r7).yzxy);r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r6).zwyz,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r6).xxxx,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r7).wwww,(r6).yzwy,(r7).xyzx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r4).wwww)*((r6).xyzx);r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r1.w=nativeValue88.w;
vec4 nativeValue89=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.w=nativeValue89.w;
vec4 nativeValue90=mix((r6).xyzx,-((r6).xyzx),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r5).xyzx)+((r6).xyzx);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r1.w=nativeValue92.w;
vec4 nativeValue93=inversesqrt((r1).wwww);r2.x=nativeValue93.x;
vec4 nativeValue94=((r2).xxxx)*((r3).xyzx);r3.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r3).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue95.x;
vec4 nativeValue96=(abs((r0).xxxx))+(uintBitsToFloat(uvec4(0xbf7746eau,0xbf7746eau,0xbf7746eau,0xbf7746eau)));r0.x=nativeValue96.x;
vec4 nativeValue97=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue97.y;
vec4 nativeValue98=((r5).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=fma((C_cb12[0]).xyzw,(r5).xxxx,(r6).xyzw);r6.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((C_cb12[2]).xyzw,(r5).zzzz,(r6).xyzw);r6.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r6).xyzw)+((C_cb12[3]).xyzw);r6.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=sqrt((r1).wwww);r0.y=nativeValue102.y;
vec4 nativeValue103=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue103.z;
vec4 nativeValue104=fract((r0).zzzz);r0.z=nativeValue104.z;
vec4 nativeValue105=((r0).zzzz)*((C_cb0[98]).xxxx);r0.w=nativeValue105.w;
vec4 nativeValue106=fma(-((r0).wwww),(C_cb0[108]).xxxx,(C_cb0[108]).yyyy);r0.w=nativeValue106.w;
vec4 nativeValue107=sourceSat(fma((r0).yyyy,(C_cb0[108]).xxxx,(r0).wwww));r0.y=nativeValue107.y;
vec4 nativeValue108=(-((r0).zzzz))+((C_cb0[104]).xxxx);r0.z=nativeValue108.z;
vec4 nativeValue109=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue109.z;
vec4 nativeValue110=sourceSat(((r0).xxzx)*(uintBitsToFloat(uvec4(0xc1863002u,0x00000000u,0x40555554u,0x00000000u))));r0.xz=nativeValue110.xz;
vec4 nativeValue111=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue111.y;
vec4 nativeValue112=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue112.x;
vec4 nativeValue113=((r0).xxxx)*((C_cb0[11]).wwww);r0.x=nativeValue113.x;
vec4 nativeValue114=((r0).xxxx)*((C_cb0[130]).xxxx);r0.x=nativeValue114.x;
vec4 nativeValue115=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r0.y=nativeValue115.y;
vec4 nativeValue116=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue116.z;
vec4 nativeValue117=(-((r5).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue117.xyz;
vec4 nativeValue118=(r6).wwww;o0.w=nativeValue118.w;
vec4 nativeValue119=(r1).xxxx;o0.x=nativeValue119.x;
vec4 nativeValue120=(r2).zwzz;o4.xy=nativeValue120.xy;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.zw=nativeValue121.zw;
vec4 nativeValue122=(r1).xxxx;o5.x=nativeValue122.x;
vec4 nativeValue123=(r4).yyzy;o5.yz=nativeValue123.yz;
vec4 nativeValue124=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.w=nativeValue124.w;
vec4 nativeValue125=(r6).xyzw;o7.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyz=nativeValue126.xyz;
vec4 nativeValue127=(r4).wwww;o6.x=nativeValue127.x;
vec4 nativeValue128=(r1).yyzy;o6.yz=nativeValue128.yz;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v7.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyz=o6.xyz;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
