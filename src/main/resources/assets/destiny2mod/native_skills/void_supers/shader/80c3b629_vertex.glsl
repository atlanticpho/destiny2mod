#version 430
uniform vec4 C_cb0[128];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v7).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v7).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzw))));r0.zw=nativeValue8.zw;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40800000u,0x3f800000u,0x40000000u,0x40400000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).wxyz;r1.x=nativeValue13.x;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).wwww)).xwyz;r1.y=nativeValue15.y;
vec4 nativeValue16=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40a00000u,0x40c00000u)));r1.zw=nativeValue16.zw;
vec4 nativeValue17=uintBitsToFloat(sourceFtou((r1).zzzw));r1.zw=nativeValue17.zw;
vec4 nativeValue18=sourceLoad_t2(floatBitsToUint((r1).zzzz)).yzwx;r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue19.w;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;o3.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r1).wwww)).zwxy;r1.zw=nativeValue21.zw;
vec4 nativeValue22=((r3).yyyy)*((C_cb1[1]).xyzx);r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[0]).xyzx,(r3).xxxx,(r5).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb1[2]).xyzx,(r3).zzzz,(r5).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r5).xyzx)+((C_cb1[3]).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[124]).xxxx))*0xffffffffu);r0.w=nativeValue26.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue27.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue29.w;
vec4 nativeValue30=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue30.xyz;
}else{
vec4 nativeValue31=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[124]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue33.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue34.x;
vec4 nativeValue35=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue38.x;
vec4 nativeValue39=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue40.xyz;
}else{
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue41.x;
vec4 nativeValue42=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue42.x;
vec4 nativeValue43=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue45.x;
vec4 nativeValue46=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue46.xyz;
}
}
}else{
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue47.xyz;
}
vec4 nativeValue48=((r6).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=fma((C_cb1[0]).xyxz,(r6).xxxx,(r0).xyxw);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=fma((C_cb1[2]).xyxz,(r6).zzzz,(r0).xyxw);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=(-((r5).xyxz))+((r0).xyxw);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r3.x=nativeValue53.x;
vec4 nativeValue54=sqrt((r3).xxxx);r3.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r3).xxxx))*0xffffffffu);r3.x=nativeValue55.x;
vec4 nativeValue56=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r0.xyw=nativeValue56.xyw;
vec4 nativeAngle57=(r2).xyxx;

vec4 nativeValue58=cos(nativeAngle57);r3.xy=nativeValue58.xy;
vec4 nativeValue59=((r3).yyyy)*((r3).xxxx);r6.x=nativeValue59.x;
vec4 nativeAngle60=(r2).xxxx;
vec4 nativeValue60=sin(nativeAngle60);r2.x=nativeValue60.x;

vec4 nativeValue62=((r3).yyyy)*((r2).xxxx);r6.y=nativeValue62.y;
vec4 nativeAngle63=-((r2).yyyy);
vec4 nativeValue63=sin(nativeAngle63);r6.z=nativeValue63.z;

vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.z=nativeValue65.z;
vec4 nativeValue66=fract((C_cb0[114]).xxxx);r2.x=nativeValue66.x;
vec4 nativeValue67=mix((r2).xxxx,(C_cb0[113]).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r2.x=nativeValue67.x;
vec4 nativeValue68=((r2).xxxx)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r2.x=nativeValue68.x;
vec4 nativeAngle69=(r2).xxxx;
vec4 nativeValue69=sin(nativeAngle69);r2.x=nativeValue69.x;
vec4 nativeValue70=cos(nativeAngle69);r3.x=nativeValue70.x;
vec4 nativeValue71=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.y=nativeValue71.y;
vec4 nativeValue72=inversesqrt((r2).yyyy);r2.y=nativeValue72.y;
vec4 nativeValue73=((r0).xyxw)*((r2).yyyy);r0.xyw=nativeValue73.xyw;
vec4 nativeValue74=((r0).xyxw)*((r2).xxxx);r0.xyw=nativeValue74.xyw;
vec4 nativeValue75=(-((r0).ywxy))*((r6).zxyz);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r6).yzxy,-((r0).wxyw),-((r7).xyzx));r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r6).xyzx).xyz,(-((r0).xywx)).xyz));r2.x=nativeValue77.x;
vec4 nativeValue78=-((r2).xxxx);r7.w=nativeValue78.w;
vec4 nativeValue79=((r6).xyzx)*((r3).xxxx);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue80.w;
vec4 nativeValue81=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r0).wxyw)*((r6).yzxy);r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r0).ywxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r3).xxxx,(r6).xyzx,(r7).xyzx);r3.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r6).wwww,(r0).xyxw,(r3).xyxz);r0.xyw=nativeValue85.xyw;
vec4 nativeValue86=((r1).zzzz)*((r0).xywx);r3.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r0).xyxw,(r1).zzzz,(r5).xyxz);r0.xyw=nativeValue87.xyw;
vec4 nativeValue88=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r2.x=nativeValue88.x;
vec4 nativeValue89=inversesqrt((r2).xxxx);r2.x=nativeValue89.x;
vec4 nativeValue90=((r2).xxxx)*((r3).xyzx);o1.xyz=nativeValue90.xyz;
vec4 nativeValue91=mix((C_cb0[114]).xxxx,(C_cb0[113]).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));o0.y=nativeValue91.y;
vec4 nativeValue92=((r0).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((C_cb12[0]).xyzw,(r0).xxxx,(r6).xyzw);r6.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma((C_cb12[2]).xyzw,(r0).wwww,(r6).xyzw);r6.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r6).xyzw)+((C_cb12[3]).xyzw);r6.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=(-((r5).xyzx))+((C_cb12[7]).xyzx);r3.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue97.z;
vec4 nativeValue98=sqrt((r0).zzzz);r0.z=nativeValue98.z;
vec4 nativeValue99=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r2.x=nativeValue99.x;
vec4 nativeValue100=fract((r2).xxxx);r2.x=nativeValue100.x;
vec4 nativeValue101=((r2).xxxx)*((C_cb0[101]).xxxx);r2.y=nativeValue101.y;
vec4 nativeValue102=fma(-((r2).yyyy),(C_cb0[111]).xxxx,(C_cb0[111]).yyyy);r2.y=nativeValue102.y;
vec4 nativeValue103=sourceSat(fma((r0).zzzz,(C_cb0[111]).xxxx,(r2).yyyy));r0.z=nativeValue103.z;
vec4 nativeValue104=(-((r2).xxxx))+((C_cb0[107]).xxxx);r2.x=nativeValue104.x;
vec4 nativeValue105=((r2).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue105.x;
vec4 nativeValue106=sourceSat(((r2).xxxx)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r2.x=nativeValue106.x;
vec4 nativeValue107=((r0).zzzz)*((r2).xxxx);r0.z=nativeValue107.z;
vec4 nativeValue108=((r0).zzzz)*((C_cb0[9]).yyyy);r0.z=nativeValue108.z;
vec4 nativeValue109=((r0).zzzz)*((C_cb0[127]).xxxx);r0.z=nativeValue109.z;
vec4 nativeValue110=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r1).yyyy))*0xffffffffu);r1.y=nativeValue110.y;
vec4 nativeValue111=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));o0.z=nativeValue111.z;
vec4 nativeValue112=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue112.xyz;
vec4 nativeValue113=(r3).wwww;o0.x=nativeValue113.x;
vec4 nativeValue114=(r6).wwww;o0.w=nativeValue114.w;
vec4 nativeValue115=(r2).zwzz;o4.xy=nativeValue115.xy;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.zw=nativeValue116.zw;
vec4 nativeValue117=(r1).xxxx;o5.x=nativeValue117.x;
vec4 nativeValue118=(r4).yyzy;o5.yz=nativeValue118.yz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.w=nativeValue119.w;
vec4 nativeValue120=(r6).xyzw;o7.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.x=nativeValue121.x;
vec4 nativeValue122=(r1).zzwz;o6.yz=nativeValue122.yz;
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
