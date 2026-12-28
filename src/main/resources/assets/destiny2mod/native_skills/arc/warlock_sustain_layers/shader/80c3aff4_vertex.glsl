#version 430
uniform vec4 C_cb0[129];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v9).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v9).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzw))));r0.zw=nativeValue8.zw;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40a00000u,0x40000000u,0x40800000u,0x40c00000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).wxyz;r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xwyz;r1.y=nativeValue14.y;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).wwww)).xywz;r3.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x40e00000u,0x3f800000u,0x41000000u)));r4.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=uintBitsToFloat(sourceFtou((r4).xyzw));r4.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=sourceLoad_t2(floatBitsToUint((r4).xxxx)).xyzw;r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue19.w;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;o3.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r4).yyyy)).xyzw;r6.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=sourceLoad_t2(floatBitsToUint((r4).zzzz)).xyzw;o4.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=sourceLoad_t2(floatBitsToUint((r4).wwww)).xyzw;r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r5).yyyy)*((C_cb1[1]).xyzx);r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb1[0]).xyzx,(r5).xxxx,(r7).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb1[2]).xyzx,(r5).zzzz,(r7).xyzx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r7).xyzx)+((C_cb1[3]).xyzx);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[126]).xxxx))*0xffffffffu);r0.w=nativeValue28.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue29.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue31.w;
vec4 nativeValue32=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r8.xyz=nativeValue32.xyz;
}else{
vec4 nativeValue33=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[126]).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue35.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue36.x;
vec4 nativeValue37=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue40.x;
vec4 nativeValue41=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r9.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r9).xyzx));r8.xyz=nativeValue42.xyz;
}else{
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue43.x;
vec4 nativeValue44=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue44.x;
vec4 nativeValue45=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue47.x;
vec4 nativeValue48=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue48.xyz;
}
}
}else{
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xyz=nativeValue49.xyz;
}
vec4 nativeValue50=((r8).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=fma((C_cb1[0]).xyxz,(r8).xxxx,(r0).xyxw);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=fma((C_cb1[2]).xyxz,(r8).zzzz,(r0).xyxw);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=(-((r7).xyxz))+((r0).xyxw);r0.xyw=nativeValue54.xyw;
vec4 nativeValue55=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue55.z;
vec4 nativeValue56=sqrt((r1).zzzz);r1.z=nativeValue56.z;
vec4 nativeValue57=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x3f7fbe77u,0x3727c5acu,0x00000000u)),(r1).yyzy))*0xffffffffu);r1.yz=nativeValue57.yz;
vec4 nativeValue58=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.xyw=nativeValue58.xyw;
vec4 nativeAngle59=(r2).xxxy;

vec4 nativeValue60=cos(nativeAngle59);r1.zw=nativeValue60.zw;
vec4 nativeValue61=((r1).wwww)*((r1).zzzz);r5.x=nativeValue61.x;
vec4 nativeAngle62=(r2).xxxx;
vec4 nativeValue62=sin(nativeAngle62);r1.z=nativeValue62.z;

vec4 nativeValue64=((r1).wwww)*((r1).zzzz);r5.y=nativeValue64.y;
vec4 nativeAngle65=-((r2).yyyy);
vec4 nativeValue65=sin(nativeAngle65);r5.z=nativeValue65.z;

vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.z=nativeValue67.z;
vec4 nativeValue68=fract((C_cb0[116]).xxxx);r1.z=nativeValue68.z;
vec4 nativeValue69=mix((r1).zzzz,(C_cb0[115]).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r1.z=nativeValue69.z;
vec4 nativeValue70=((r1).zzzz)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r1.z=nativeValue70.z;
vec4 nativeAngle71=(r1).zzzz;
vec4 nativeValue71=sin(nativeAngle71);r2.x=nativeValue71.x;
vec4 nativeValue72=cos(nativeAngle71);r8.x=nativeValue72.x;
vec4 nativeValue73=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue73.z;
vec4 nativeValue74=inversesqrt((r1).zzzz);r1.z=nativeValue74.z;
vec4 nativeValue75=((r0).xyxw)*((r1).zzzz);r0.xyw=nativeValue75.xyw;
vec4 nativeValue76=((r0).xyxw)*((r2).xxxx);r0.xyw=nativeValue76.xyw;
vec4 nativeValue77=(-((r0).yywx))*((r5).zzxy);r8.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r5).yzxy,-((r0).wxyw),-((r8).yzwy));r9.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r5).xyzx).xyz,(-((r0).xywx)).xyz));r1.z=nativeValue79.z;
vec4 nativeValue80=-((r1).zzzz);r9.w=nativeValue80.w;
vec4 nativeValue81=((r5).xyzx)*((r8).xxxx);r5.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue82.w;
vec4 nativeValue83=((r5).xyzw)+((r9).xyzw);r5.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r0).wwxy)*((r5).yyzx);r8.yzw=nativeValue84.yzw;
vec4 nativeValue85=fma((r0).yywx,(r5).zzxy,-((r8).yyzw));r8.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma((r8).xxxx,(r5).xyzx,(r8).yzwy);r5.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r5).wwww,(r0).xyxw,(r5).xyxz);r0.xyw=nativeValue87.xyw;
vec4 nativeValue88=((r4).yyyy)*((r0).xywx);r5.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r0).xyxw,(r4).yyyy,(r7).xyxz);r0.xyw=nativeValue89.xyw;
vec4 nativeValue90=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r1.z=nativeValue90.z;
vec4 nativeValue91=inversesqrt((r1).zzzz);r1.z=nativeValue91.z;
vec4 nativeValue92=((r1).zzzz)*((r5).xyzx);o1.xyz=nativeValue92.xyz;
vec4 nativeValue93=mix((C_cb0[116]).xxxx,(C_cb0[115]).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));o0.y=nativeValue93.y;
vec4 nativeValue94=((r0).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((C_cb12[0]).xyzw,(r0).xxxx,(r5).xyzw);r5.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((C_cb12[2]).xyzw,(r0).wwww,(r5).xyzw);r5.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=(-((r7).xyzx))+((C_cb12[7]).xyzx);r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.z=nativeValue99.z;
vec4 nativeValue100=sqrt((r0).zzzz);r0.z=nativeValue100.z;
vec4 nativeValue101=((r3).zzzz)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r1.z=nativeValue101.z;
vec4 nativeValue102=fract((r1).zzzz);r1.z=nativeValue102.z;
vec4 nativeValue103=fma(-((r1).zzzz),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.w=nativeValue103.w;
vec4 nativeValue104=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r1).wwww);r1.w=nativeValue104.w;
vec4 nativeValue105=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.z=nativeValue105.z;
vec4 nativeValue106=(-((r1).zzzz))+((C_cb0[105]).xxxx);r1.z=nativeValue106.z;
vec4 nativeValue107=((r1).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue107.z;
vec4 nativeValue108=sourceSat(((r1).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r1.z=nativeValue108.z;
vec4 nativeValue109=sourceSat(sourceMin((r0).zzzz,(r1).wwww));r0.z=nativeValue109.z;
vec4 nativeValue110=((r1).zzzz)*((r0).zzzz);r0.z=nativeValue110.z;
vec4 nativeValue111=((r0).zzzz)*((C_cb0[14]).yyyy);r0.z=nativeValue111.z;
vec4 nativeValue112=((r0).zzzz)*((C_cb0[128]).xxxx);r0.z=nativeValue112.z;
vec4 nativeValue113=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));o0.z=nativeValue113.z;
vec4 nativeValue114=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue114.xyz;
vec4 nativeValue115=(r5).wwww;o0.w=nativeValue115.w;
vec4 nativeValue116=(r1).xxxx;o0.x=nativeValue116.x;
vec4 nativeValue117=(r2).zwzz;o5.xy=nativeValue117.xy;
vec4 nativeValue118=(r3).xxxy;o5.zw=nativeValue118.zw;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xy=nativeValue119.xy;
vec4 nativeValue120=(r1).xxxx;o6.z=nativeValue120.z;
vec4 nativeValue121=(r6).xxxx;o6.w=nativeValue121.w;
vec4 nativeValue122=(r6).yzwy;o7.xyz=nativeValue122.xyz;
vec4 nativeValue123=(r4).xxxx;o7.w=nativeValue123.w;
vec4 nativeValue124=(r5).xyzw;o9.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.x=nativeValue125.x;
vec4 nativeValue126=(r4).yyzy;o8.yz=nativeValue126.yz;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;v9.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyz=o8.xyz;gl_Position=vec4(o9.x,-o9.y,2.0*o9.z-o9.w,o9.w);}
