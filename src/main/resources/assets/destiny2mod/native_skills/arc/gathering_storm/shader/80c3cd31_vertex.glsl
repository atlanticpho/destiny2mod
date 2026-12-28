#version 430
uniform vec4 C_cb0[123];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40c00000u,0x40400000u,0x40a00000u,0x40800000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xy=nativeValue12.xy;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xwyz;r3.y=nativeValue13.y;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).zzzz)).wxyz;r1.x=nativeValue14.x;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).wwww)).wxyz;r1.yzw=nativeValue15.yzw;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r0).wwww));r2.z=nativeValue16.z;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;o3.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x40e00000u,0x00000000u)));r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat(sourceFtou((r4).xyzx));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r4).xxxx)).xyzw;o4.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=sourceLoad_t2(floatBitsToUint((r4).yyyy)).xyzw;o5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=sourceLoad_t2(floatBitsToUint((r4).zzzz)).xyzw;r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r1).zzzz)*((C_cb1[1]).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb1[0]).xyzx,(r1).yyyy,(r5).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb1[2]).xyzx,(r1).wwww,(r5).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r5).xyzx)+((C_cb1[3]).xyzx);r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[116]).xxxx))*0xffffffffu);r0.w=nativeValue27.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue28.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue30.w;
vec4 nativeValue31=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue31.xyz;
}else{
vec4 nativeValue32=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[116]).xxxx);r0.w=nativeValue32.w;
vec4 nativeValue33=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue34.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue35.x;
vec4 nativeValue36=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue36.x;
vec4 nativeValue37=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue39.x;
vec4 nativeValue40=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r1).yzwy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue41.xyz;
}else{
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue42.x;
vec4 nativeValue43=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue43.x;
vec4 nativeValue44=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.x=nativeValue45.x;
vec4 nativeValue46=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue46.x;
vec4 nativeValue47=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue47.xyz;
}
}
}else{
vec4 nativeValue48=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue48.xyz;
}
vec4 nativeValue49=((r6).yyyy)*((C_cb1[1]).xyxz);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=fma((C_cb1[0]).xyxz,(r6).xxxx,(r0).xyxw);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=fma((C_cb1[2]).xyxz,(r6).zzzz,(r0).xyxw);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r0).xyxw)+((C_cb1[3]).xyxz);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=(-((r5).xyxz))+((r0).xyxw);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.y=nativeValue54.y;
vec4 nativeValue55=sqrt((r1).yyyy);r1.y=nativeValue55.y;
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3727c5acu,0x00000000u,0x00000000u)),(r1).xyxx))*0xffffffffu);r1.xy=nativeValue56.xy;
vec4 nativeValue57=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.xyw=nativeValue57.xyw;
vec4 nativeAngle58=(r2).xxyx;

vec4 nativeValue59=cos(nativeAngle58);r1.yz=nativeValue59.yz;
vec4 nativeValue60=((r1).zzzz)*((r1).yyyy);r6.x=nativeValue60.x;
vec4 nativeAngle61=(r2).xxxx;
vec4 nativeValue61=sin(nativeAngle61);r1.y=nativeValue61.y;

vec4 nativeValue63=((r1).zzzz)*((r1).yyyy);r6.y=nativeValue63.y;
vec4 nativeAngle64=-((r2).yyyy);
vec4 nativeValue64=sin(nativeAngle64);r6.z=nativeValue64.z;

vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.z=nativeValue66.z;
vec4 nativeValue67=fract((C_cb0[119]).xxxx);r1.y=nativeValue67.y;
vec4 nativeValue68=mix((r1).yyyy,(C_cb0[118]).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r1.y=nativeValue68.y;
vec4 nativeValue69=((r1).yyyy)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r1.y=nativeValue69.y;
vec4 nativeAngle70=(r1).yyyy;
vec4 nativeValue70=sin(nativeAngle70);r2.x=nativeValue70.x;
vec4 nativeValue71=cos(nativeAngle70);r7.x=nativeValue71.x;
vec4 nativeValue72=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.y=nativeValue72.y;
vec4 nativeValue73=inversesqrt((r1).yyyy);r1.y=nativeValue73.y;
vec4 nativeValue74=((r0).xyxw)*((r1).yyyy);r0.xyw=nativeValue74.xyw;
vec4 nativeValue75=((r0).xyxw)*((r2).xxxx);r0.xyw=nativeValue75.xyw;
vec4 nativeValue76=(-((r0).yywx))*((r6).zzxy);r1.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r6).yzxy,-((r0).wxyw),-((r1).yzwy));r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((r6).xyzx).xyz,(-((r0).xywx)).xyz));r1.y=nativeValue78.y;
vec4 nativeValue79=-((r1).yyyy);r2.w=nativeValue79.w;
vec4 nativeValue80=((r6).xyzx)*((r7).xxxx);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue81.w;
vec4 nativeValue82=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r0).wwxy)*((r2).yyzx);r1.yzw=nativeValue83.yzw;
vec4 nativeValue84=fma((r0).yywx,(r2).zzxy,-((r1).yyzw));r1.yzw=nativeValue84.yzw;
vec4 nativeValue85=fma((r7).xxxx,(r2).xxyz,(r1).yyzw);r1.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma((r2).wwww,(r0).xyxw,(r1).yzyw);r0.xyw=nativeValue86.xyw;
vec4 nativeValue87=((r4).xxxx)*((r0).xxyw);r1.yzw=nativeValue87.yzw;
vec4 nativeValue88=fma((r0).xyxw,(r4).xxxx,(r5).xyxz);r0.xyw=nativeValue88.xyw;
vec4 nativeValue89=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r2.x=nativeValue89.x;
vec4 nativeValue90=inversesqrt((r2).xxxx);r2.x=nativeValue90.x;
vec4 nativeValue91=((r1).yzwy)*((r2).xxxx);o1.xyz=nativeValue91.xyz;
vec4 nativeValue92=mix((C_cb0[119]).xxxx,(C_cb0[118]).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r3.x=nativeValue92.x;
vec4 nativeValue93=((r3).yxyy)*(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x00000000u,0x00000000u)));o0.xy=nativeValue93.xy;
vec4 nativeValue94=((r0).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((C_cb12[0]).xyzw,(r0).xxxx,(r2).xyzw);r2.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((C_cb12[2]).xyzw,(r0).wwww,(r2).xyzw);r2.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r2).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=(-((r5).xxyz))+((C_cb12[7]).xxyz);r1.yzw=nativeValue98.yzw;
vec4 nativeValue99=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r0.z=nativeValue99.z;
vec4 nativeValue100=sqrt((r0).zzzz);r0.z=nativeValue100.z;
vec4 nativeValue101=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.y=nativeValue101.y;
vec4 nativeValue102=sourceSat(sourceMin((r0).zzzz,(r1).yyyy));r0.z=nativeValue102.z;
vec4 nativeValue103=((r0).zzzz)*((C_cb0[122]).xxxx);r0.z=nativeValue103.z;
vec4 nativeValue104=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o0.z=nativeValue104.z;
vec4 nativeValue105=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue105.xyz;
vec4 nativeValue106=(r2).wwww;o0.w=nativeValue106.w;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.z=nativeValue107.z;
vec4 nativeValue108=(r3).zzyz;o6.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.xyz=nativeValue109.xyz;
vec4 nativeValue110=(r4).xxxx;o7.w=nativeValue110.w;
vec4 nativeValue111=(r2).xyzw;o9.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=(r4).yzyy;o8.xy=nativeValue112.xy;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;v9.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xy=o8.xy;gl_Position=vec4(o9.x,-o9.y,2.0*o9.z-o9.w,o9.w);}
