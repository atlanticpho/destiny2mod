#version 430
uniform vec4 C_cb0[152];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v12).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v12).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x0000000cu,0x0000000cu,0x0000000cu,0x0000000cu))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40e00000u,0x40400000u,0x40800000u,0x41100000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).wxyz;r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(sourceFtou((r0).wwww));r1.y=nativeValue15.y;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;o3.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;o9.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x41000000u,0x40000000u,0x41200000u)));r4.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r4).xyzw));r4.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r4).xxxx)).xyzw;o4.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r4).yyyy)).xyzw;r5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=sourceLoad_t2(floatBitsToUint((r4).zzzz)).xyzw;o5.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=sourceLoad_t2(floatBitsToUint((r4).wwww)).xyzw;r4.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x41300000u,0x40c00000u,0x00000000u)));r1.yz=nativeValue24.yz;
vec4 nativeValue25=uintBitsToFloat(sourceFtou((r1).yyzy));r1.yz=nativeValue25.yz;
vec4 nativeValue26=sourceLoad_t2(floatBitsToUint((r1).yyyy)).yzwx;r0.w=nativeValue26.w;
vec4 nativeValue27=sourceLoad_t2(floatBitsToUint((r1).zzzz)).wxyz;r1.yzw=nativeValue27.yzw;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue31.y;
vec4 nativeValue32=((r3).yyyy)*((C_cb1[1]).xyzx);r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb1[0]).xyzx,(r3).xxxx,(r6).xyzx);r6.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((C_cb1[2]).xyzx,(r3).zzzz,(r6).xyzx);r6.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r6).xyzx)+((C_cb1[3]).xyzx);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[117]).xxxx))*0xffffffffu);r6.w=nativeValue36.w;
if(floatBitsToUint((r6).wwww).x!=0u){
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r6.w=nativeValue37.w;
if(floatBitsToUint((r6).wwww).x!=0u){
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))+((C_cb0[37]).xxxx);r6.w=nativeValue38.w;
vec4 nativeValue39=uintBitsToFloat(sourceFtou((r6).wwww));r6.w=nativeValue39.w;
vec4 nativeValue40=sourceLoad_t2(floatBitsToUint((r6).wwww)).xyzw;r7.xyz=nativeValue40.xyz;
}else{
vec4 nativeValue41=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[117]).xxxx);r6.w=nativeValue41.w;
vec4 nativeValue42=((r0).xxxx)+(-((r6).wwww));r0.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue43.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue44.x;
vec4 nativeValue45=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue45.x;
vec4 nativeValue46=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue48.x;
vec4 nativeValue49=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue50.xyz;
}else{
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue51.x;
vec4 nativeValue52=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue52.x;
vec4 nativeValue53=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue55.x;
vec4 nativeValue56=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue56.xyz;
}
}
}else{
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyz=nativeValue57.xyz;
}
vec4 nativeValue58=((r7).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((C_cb1[0]).xyzx,(r7).xxxx,(r3).xyzx);r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((C_cb1[2]).xyzx,(r7).zzzz,(r3).xyzx);r3.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue61.xyz;
vec4 nativeValue62=(-((r6).xyzx))+((r3).xyzx);r3.xyz=nativeValue62.xyz;
vec4 nativeValue63=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue63.x;
vec4 nativeValue64=sqrt((r0).xxxx);r0.x=nativeValue64.x;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue65.x;
vec4 nativeValue66=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue67.x;
vec4 nativeValue68=inversesqrt((r0).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)*((r3).xyzx);r3.xyz=nativeValue69.xyz;
vec4 nativeValue70=(-((r6).xyzx))+((C_cb12[7]).xyzx);r7.xyz=nativeValue70.xyz;
vec4 nativeAngle71=(r2).xyxx;

vec4 nativeValue72=cos(nativeAngle71);r0.xy=nativeValue72.xy;
vec4 nativeValue73=((r0).yyyy)*((r0).xxxx);r8.x=nativeValue73.x;
vec4 nativeAngle74=(r2).xxxx;
vec4 nativeValue74=sin(nativeAngle74);r0.x=nativeValue74.x;

vec4 nativeValue76=((r0).yyyy)*((r0).xxxx);r8.y=nativeValue76.y;
vec4 nativeAngle77=-((r2).yyyy);
vec4 nativeValue77=sin(nativeAngle77);r8.z=nativeValue77.z;

vec4 nativeValue79=((r4).yyyy)*((r8).xyzx);r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue80.x;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue81.x;
vec4 nativeValue82=mix((r8).xyzx,-((r8).xyzx),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r8.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r6).xyzx)+((r8).xyzx);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r3).xyzx).xyz,((r7).xyzx).xyz));r0.x=nativeValue84.x;
vec4 nativeValue85=fma(-((r0).xxxx),(r3).xyzx,(r7).xyzx);r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.x=nativeValue86.x;
vec4 nativeValue87=inversesqrt((r0).xxxx);r0.x=nativeValue87.x;
vec4 nativeValue88=((r0).xxxx)*((r8).xyzx);o1.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.x=nativeValue89.x;
vec4 nativeValue90=inversesqrt((r0).xxxx);r0.y=nativeValue90.y;
vec4 nativeValue91=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r7).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue92.y;
vec4 nativeValue93=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[110]).xxxx);r2.x=nativeValue93.x;
vec4 nativeValue94=((C_cb0[110]).xxxx)+((C_cb0[111]).xxxx);r2.y=nativeValue94.y;
vec4 nativeValue95=((r2).yyyy)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r2.y=nativeValue95.y;
vec4 nativeAngle96=(r2).xyxx;

vec4 nativeValue97=cos(nativeAngle96);r2.xy=nativeValue97.xy;
vec4 nativeValue98=(abs((r0).yyyy))+(-((r2).xxxx));r0.y=nativeValue98.y;
vec4 nativeValue99=(-((r2).xxxx))+((r2).yyyy);r2.x=nativeValue99.x;
vec4 nativeValue100=sourceSat(((r0).yyyy)/((r2).xxxx));r0.y=nativeValue100.y;
vec4 nativeValue101=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue101.y;
vec4 nativeValue102=((r6).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=fma((C_cb12[0]).xyzw,(r6).xxxx,(r7).xyzw);r7.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=fma((C_cb12[2]).xyzw,(r6).zzzz,(r7).xyzw);r7.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r7).xyzw)+((C_cb12[3]).xyzw);r7.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=sqrt((r0).xxxx);r0.x=nativeValue106.x;
vec4 nativeValue107=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)));r0.z=nativeValue107.z;
vec4 nativeValue108=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue108.x;
vec4 nativeValue109=sourceSat(sourceMin((r0).xxxx,(r0).zzzz));r0.x=nativeValue109.x;
vec4 nativeValue110=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue110.x;
vec4 nativeValue111=((r0).xxxx)*((C_cb0[151]).xxxx);r0.x=nativeValue111.x;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r0.y=nativeValue112.y;
vec4 nativeValue113=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue113.z;
vec4 nativeValue114=(-((r6).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue114.xyz;
vec4 nativeValue115=(r7).wwww;o0.w=nativeValue115.w;
vec4 nativeValue116=(r1).xxxx;o0.x=nativeValue116.x;
vec4 nativeValue117=(r1).yzwx;o6.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=(r2).zwzz;o7.xy=nativeValue118.xy;
vec4 nativeValue119=(r5).xxxy;o7.zw=nativeValue119.zw;
vec4 nativeValue120=(r5).zwzz;o8.xy=nativeValue120.xy;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.zw=nativeValue121.zw;
vec4 nativeValue122=(r4).xxyz;o10.xzw=nativeValue122.xzw;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o10.y=nativeValue123.y;
vec4 nativeValue124=(r7).xyzw;o12.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=(r4).wwww;o11.x=nativeValue125.x;
vec4 nativeValue126=(r0).wwww;o11.y=nativeValue126.y;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;v12.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyzw=o10.xyzw;Native_TEXCOORD11.xy=o11.xy;gl_Position=vec4(o12.x,-o12.y,2.0*o12.z-o12.w,o12.w);}
