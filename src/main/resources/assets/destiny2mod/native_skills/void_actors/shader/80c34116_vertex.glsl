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
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40c00000u,0x40400000u,0x40800000u,0x40a00000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).wxyz;r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).wwww)).xwyz;r1.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r0).wwww));r1.z=nativeValue16.z;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;o3.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x41000000u,0x3f800000u,0x40e00000u,0x40000000u)));r4.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r4).xyzw));r4.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r4).xxxx)).xyzw;r1.zw=nativeValue20.zw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r4).yyyy)).xyzw;o4.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=sourceLoad_t2(floatBitsToUint((r4).zzzz)).xyzw;r5.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=sourceLoad_t2(floatBitsToUint((r4).wwww)).xyzw;o5.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r0).wwww)+(uintBitsToFloat(uvec4(0x41100000u,0x41200000u,0x00000000u,0x00000000u)));r4.xy=nativeValue24.xy;
vec4 nativeValue25=uintBitsToFloat(sourceFtou((r4).xyxx));r4.xy=nativeValue25.xy;
vec4 nativeValue26=sourceLoad_t2(floatBitsToUint((r4).xxxx)).xyzw;r6.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=sourceLoad_t2(floatBitsToUint((r4).yyyy)).yzwx;r0.w=nativeValue27.w;
vec4 nativeValue28=((r3).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb1[0]).xyzx,(r3).xxxx,(r4).xyzx);r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb1[2]).xyzx,(r3).zzzz,(r4).xyzx);r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[115]).xxxx))*0xffffffffu);r4.w=nativeValue32.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r4.w=nativeValue33.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))+((C_cb0[37]).xxxx);r4.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(sourceFtou((r4).wwww));r4.w=nativeValue35.w;
vec4 nativeValue36=sourceLoad_t2(floatBitsToUint((r4).wwww)).xyzw;r7.xyz=nativeValue36.xyz;
}else{
vec4 nativeValue37=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[115]).xxxx);r4.w=nativeValue37.w;
vec4 nativeValue38=((r0).xxxx)+(-((r4).wwww));r0.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue39.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue40.x;
vec4 nativeValue41=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue44.x;
vec4 nativeValue45=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue46.xyz;
}else{
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue47.x;
vec4 nativeValue48=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue48.x;
vec4 nativeValue49=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue51.x;
vec4 nativeValue52=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue52.xyz;
}
}
}else{
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyz=nativeValue53.xyz;
}
vec4 nativeValue54=((r7).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb1[0]).xyzx,(r7).xxxx,(r3).xyzx);r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((C_cb1[2]).xyzx,(r7).zzzz,(r3).xyzx);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue57.xyz;
vec4 nativeValue58=(-((r4).xyzx))+((r3).xyzx);r3.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue59.x;
vec4 nativeValue60=sqrt((r0).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue61.x;
vec4 nativeValue62=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r3.xyz=nativeValue62.xyz;
vec4 nativeValue63=(-((r4).xyzx))+((C_cb12[7]).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeAngle64=(r2).xyxx;

vec4 nativeValue65=cos(nativeAngle64);r0.xy=nativeValue65.xy;
vec4 nativeValue66=((r0).yyyy)*((r0).xxxx);r8.x=nativeValue66.x;
vec4 nativeAngle67=(r2).xxxx;
vec4 nativeValue67=sin(nativeAngle67);r0.x=nativeValue67.x;

vec4 nativeValue69=((r0).yyyy)*((r0).xxxx);r8.y=nativeValue69.y;
vec4 nativeAngle70=-((r2).yyyy);
vec4 nativeValue70=sin(nativeAngle70);r8.z=nativeValue70.z;

vec4 nativeValue72=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue72.x;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue73.x;
vec4 nativeValue74=fract((C_cb0[103]).xxxx);r0.y=nativeValue74.y;
vec4 nativeValue75=mix((r0).yyyy,(C_cb0[102]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.y=nativeValue75.y;
vec4 nativeValue76=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r0.y=nativeValue76.y;
vec4 nativeAngle77=(r0).yyyy;
vec4 nativeValue77=sin(nativeAngle77);r2.x=nativeValue77.x;
vec4 nativeValue78=cos(nativeAngle77);r9.x=nativeValue78.x;
vec4 nativeValue79=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue79.y;
vec4 nativeValue80=inversesqrt((r0).yyyy);r0.y=nativeValue80.y;
vec4 nativeValue81=((r0).yyyy)*((r3).xyzx);r3.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r2).xxxx)*((r3).xxyz);r9.yzw=nativeValue82.yzw;
vec4 nativeValue83=((r8).zxyz)*(-((r9).zwyz));r10.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r8).yzxy,-((r9).wyzw),-((r10).xyzx));r10.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r8).xyzx).xyz,(-((r9).yzwy)).xyz));r0.y=nativeValue85.y;
vec4 nativeValue86=-((r0).yyyy);r10.w=nativeValue86.w;
vec4 nativeValue87=((r8).xyzx)*((r9).xxxx);r8.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue88.w;
vec4 nativeValue89=((r8).xyzw)+((r10).xyzw);r8.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r8).yzxy)*((r9).wyzw);r10.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r9).zwyz,(r8).zxyz,-((r10).xyzx));r10.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r9).xxxx,(r8).xyzx,(r10).xyzx);r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r8).wwww,(r9).yzwy,(r8).xyzx);r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r6).zzzz)*((r8).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r8).xyzx,(r6).zzzz,(r4).xyzx);r4.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue96.y;
vec4 nativeValue97=inversesqrt((r0).yyyy);r0.y=nativeValue97.y;
vec4 nativeValue98=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.y=nativeValue99.y;
vec4 nativeValue100=inversesqrt((r0).yyyy);r0.y=nativeValue100.y;
vec4 nativeValue101=((r0).yyyy)*((r9).xyzx);o1.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((r7).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue102.y;
vec4 nativeValue103=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[108]).xxxx);r0.z=nativeValue103.z;
vec4 nativeAngle104=(r0).zzzz;

vec4 nativeValue105=cos(nativeAngle104);r0.z=nativeValue105.z;
vec4 nativeValue106=((C_cb0[108]).xxxx)+((C_cb0[109]).xxxx);r2.x=nativeValue106.x;
vec4 nativeValue107=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r2.x=nativeValue107.x;
vec4 nativeAngle108=(r2).xxxx;

vec4 nativeValue109=cos(nativeAngle108);r2.x=nativeValue109.x;
vec4 nativeValue110=(-((r0).zzzz))+(abs((r0).yyyy));r0.y=nativeValue110.y;
vec4 nativeValue111=(-((r0).zzzz))+((r2).xxxx);r0.z=nativeValue111.z;
vec4 nativeValue112=sourceSat(((r0).yyyy)/((r0).zzzz));r0.y=nativeValue112.y;
vec4 nativeValue113=mix((C_cb0[103]).xxxx,(C_cb0[102]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o0.y=nativeValue113.y;
vec4 nativeValue114=((r4).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=fma((C_cb12[0]).xyzw,(r4).xxxx,(r7).xyzw);r7.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((C_cb12[2]).xyzw,(r4).zzzz,(r7).xyzw);r7.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r7).xyzw)+((C_cb12[3]).xyzw);r7.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r0).yyyy)*((C_cb0[9]).yyyy);r0.x=nativeValue118.x;
vec4 nativeValue119=((r0).xxxx)*((C_cb0[148]).xxxx);r0.x=nativeValue119.x;
vec4 nativeValue120=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r1).yyyy))*0xffffffffu);r0.y=nativeValue120.y;
vec4 nativeValue121=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue121.z;
vec4 nativeValue122=(-((r4).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue122.xyz;
vec4 nativeValue123=(r3).wwww;o0.x=nativeValue123.x;
vec4 nativeValue124=(r7).wwww;o0.w=nativeValue124.w;
vec4 nativeValue125=(r2).zwzz;o6.xy=nativeValue125.xy;
vec4 nativeValue126=(r5).xxxy;o6.zw=nativeValue126.zw;
vec4 nativeValue127=(r5).zwzz;o7.xy=nativeValue127.xy;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.zw=nativeValue128.zw;
vec4 nativeValue129=(r1).xzwx;o8.xyz=nativeValue129.xyz;
vec4 nativeValue130=(r6).xxxx;o8.w=nativeValue130.w;
vec4 nativeValue131=(r6).yyyz;o9.xw=nativeValue131.xw;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.yz=nativeValue132.yz;
vec4 nativeValue133=(r7).xyzw;o11.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=(r6).wwww;o10.x=nativeValue134.x;
vec4 nativeValue135=(r0).wwww;o10.y=nativeValue135.y;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;v11.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xy=o10.xy;gl_Position=vec4(o11.x,-o11.y,2.0*o11.z-o11.w,o11.w);}
