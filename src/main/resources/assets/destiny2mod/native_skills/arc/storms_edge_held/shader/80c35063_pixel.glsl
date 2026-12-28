#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[14];
uniform vec4 C_cb12[8];
uniform sampler2D C_t3_s3;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform samplerCube C_t2_s2;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=texture(C_t3_s3,((v3).xyxx).xy).xyzw;r1.xyz=nativeValue4.xyz;
vec4 nativeValue5=fma((r1).xyxx,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy);r1.xy=nativeValue5.xy;
vec4 nativeValue6=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue6.w;
vec4 nativeValue7=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue7.w;
vec4 nativeValue8=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue8.w;
vec4 nativeValue9=sqrt((r0).wwww);r0.w=nativeValue9.w;
vec4 nativeValue10=sourceSat(((r1).zzzz)+((C_cb0[13]).zzzz));r1.z=nativeValue10.z;
vec4 nativeValue11=vec4(dot(((r0).xyzx).xyz,((v0).xyzx).xyz));r1.w=nativeValue11.w;
vec4 nativeValue12=((r1).wwww)+((r1).wwww);r1.w=nativeValue12.w;
vec4 nativeValue13=fma((v0).xyzx,(r1).wwww,-((r0).xyzx));r0.xyz=nativeValue13.xyz;
vec4 nativeValue14=texture(C_t0_s1,((v3).xyxx).xy).xyzw;r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r1).yyyy)*((v2).xyzx);r3.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((v1).xyxz,(r1).xxxx,(r3).xyxz);r1.xyw=nativeValue16.xyw;
vec4 nativeValue17=fma((v0).xyxz,(r0).wwww,(r1).xyxw);r1.xyw=nativeValue17.xyw;
vec4 nativeValue18=vec4(dot(((r1).xywx).xyz,((r1).xywx).xyz));r0.w=nativeValue18.w;
vec4 nativeValue19=inversesqrt((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*((r1).xyxw);r1.xyw=nativeValue20.xyw;
vec4 nativeValue21=texture(C_t1_s1,((v3).xyxx).xy).xyzw;r3.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceSat((r3).yyyz);r3.zw=nativeValue22.zw;
vec4 nativeValue23=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[2]).xxxx))*0xffffffffu);r0.w=nativeValue23.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue24=dFdxCoarse((v3).xyxx);r4.xy=nativeValue24.xy;
vec4 nativeValue25=vec4(dot(((r4).xyxx).xy,((r4).xyxx).xy));r0.w=nativeValue25.w;
vec4 nativeValue26=sqrt((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=dFdyCoarse((v3).xyxx);r4.xy=nativeValue27.xy;
vec4 nativeValue28=vec4(dot(((r4).xyxx).xy,((r4).xyxx).xy));r2.w=nativeValue28.w;
vec4 nativeValue29=sqrt((r2).wwww);r2.w=nativeValue29.w;
vec4 nativeValue30=sourceMax((r0).wwww,(r2).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=log2((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=floor((r0).wwww);r2.w=nativeValue33.w;
vec4 nativeValue34=exp2((r2).wwww);r2.w=nativeValue34.w;
vec4 nativeValue35=ceil((r0).wwww);r4.x=nativeValue35.x;
vec4 nativeValue36=exp2((r4).xxxx);r4.x=nativeValue36.x;
vec4 nativeValue37=((r2).wwww)*((v3).xxyx);r4.yz=nativeValue37.yz;
vec4 nativeValue38=floor((r4).yyzy);r4.yz=nativeValue38.yz;
vec4 nativeValue39=vec4(dot(((r4).yzyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r2.w=nativeValue39.w;
vec4 nativeAngle40=(r2).wwww;
vec4 nativeValue40=sin(nativeAngle40);r2.w=nativeValue40.w;

vec4 nativeValue42=((r2).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r2.w=nativeValue42.w;
vec4 nativeValue43=fma((r4).zzzz,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r4).yyyy);r4.y=nativeValue43.y;
vec4 nativeAngle44=(r4).yyyy;
vec4 nativeValue44=sin(nativeAngle44);r4.y=nativeValue44.y;

vec4 nativeValue46=(abs((r4).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r4.y=nativeValue46.y;
vec4 nativeValue47=((r2).wwww)*((r4).yyyy);r2.w=nativeValue47.w;
vec4 nativeValue48=fract((r2).wwww);r2.w=nativeValue48.w;
vec4 nativeValue49=((r4).xxxx)*((v3).xyxx);r4.xy=nativeValue49.xy;
vec4 nativeValue50=floor((r4).xyxx);r4.xy=nativeValue50.xy;
vec4 nativeValue51=vec4(dot(((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r4.z=nativeValue51.z;
vec4 nativeAngle52=(r4).zzzz;
vec4 nativeValue52=sin(nativeAngle52);r4.z=nativeValue52.z;

vec4 nativeValue54=((r4).zzzz)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r4.z=nativeValue54.z;
vec4 nativeValue55=fma((r4).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r4).xxxx);r4.x=nativeValue55.x;
vec4 nativeAngle56=(r4).xxxx;
vec4 nativeValue56=sin(nativeAngle56);r4.x=nativeValue56.x;

vec4 nativeValue58=(abs((r4).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r4.x=nativeValue58.x;
vec4 nativeValue59=((r4).xxxx)*((r4).zzzz);r4.x=nativeValue59.x;
vec4 nativeValue60=fract((r4).xxxx);r4.x=nativeValue60.x;
vec4 nativeValue61=fract((r0).wwww);r0.w=nativeValue61.w;
vec4 nativeValue62=(-((r2).wwww))+((r4).xxxx);r4.x=nativeValue62.x;
vec4 nativeValue63=fma((r0).wwww,(r4).xxxx,(r2).wwww);r2.w=nativeValue63.w;
vec4 nativeValue64=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue64.x;
vec4 nativeValue65=sourceMin((r0).wwww,(r4).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=((r2).wwww)*((r2).wwww);r4.x=nativeValue66.x;
vec4 nativeValue67=((r0).wwww)+((r0).wwww);r4.y=nativeValue67.y;
vec4 nativeValue68=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue68.z;
vec4 nativeValue69=((r4).zzzz)*((r4).yyyy);r4.y=nativeValue69.y;
vec4 nativeValue70=fma(-((r0).wwww),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r2).wwww);r4.w=nativeValue70.w;
vec4 nativeValue71=((r4).xxxw)/((r4).yyyz);r4.xw=nativeValue71.xw;
vec4 nativeValue72=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue72.x;
vec4 nativeValue73=((r5).xxxx)*((r5).xxxx);r5.x=nativeValue73.x;
vec4 nativeValue74=((r5).xxxx)/((r4).yyyy);r4.y=nativeValue74.y;
vec4 nativeValue75=(-((r4).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.y=nativeValue75.y;
vec4 nativeValue76=uintBitsToFloat(uvec4(lessThan((r2).wwww,(r4).zzzz))*0xffffffffu);r4.z=nativeValue76.z;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan((r2).wwww,(r0).wwww))*0xffffffffu);r0.w=nativeValue77.w;
vec4 nativeValue78=mix((r4).wwww,(r4).xxxx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.w=nativeValue78.w;
vec4 nativeValue79=mix((r4).yyyy,(r0).wwww,notEqual(floatBitsToUint((r4).zzzz),uvec4(0u)));r0.w=nativeValue79.w;
vec4 nativeValue80=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[1]).xxxx))*0xffffffffu);r2.w=nativeValue80.w;
vec4 nativeValue81=((C_cb0[1]).xxxx)+((C_cb0[1]).xxxx);r4.x=nativeValue81.x;
vec4 nativeValue82=fma((r0).wwww,-((r4).xxxx),(r4).xxxx);r4.x=nativeValue82.x;
vec4 nativeValue83=fma((C_cb0[1]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r4.y=nativeValue83.y;
vec4 nativeValue84=fma((r0).wwww,(r4).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue84.w;
vec4 nativeValue85=mix((r0).wwww,(r4).xxxx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.w=nativeValue85.w;
}else{
vec4 nativeValue86=(C_cb0[1]).xxxx;r0.w=nativeValue86.w;
}
vec4 nativeValue87=(-((r0).wwww))+((C_cb0[0]).xxxx);r0.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue88.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue89=vec4(textureQueryLod(C_t2_s2,((r0).xyzx).xyz).x);r0.w=nativeValue89.w;
vec4 nativeValue90=sourceMax((r0).wwww,(C_cb0[9]).xxxx);r0.w=nativeValue90.w;
vec4 nativeValue91=textureLod(C_t2_s2,((r0).xyzx).xyz,((r0).wwww).x).xyzw;r0.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r0).xyzx)*((r3).yyyy);r0.xyz=nativeValue92.xyz;
vec4 nativeValue93=((v3).xxxx)+((C_cb0[10]).zzzz);r0.w=nativeValue93.w;
vec4 nativeValue94=sourceSat(fma((C_cb0[10]).yyyy,abs((r0).wwww),(C_cb0[10]).xxxx));r0.w=nativeValue94.w;
vec4 nativeValue95=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r0).xyzx)*((C_cb0[11]).xxxx);r0.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r0).xyzx)*((C_cb0[12]).xyzx);r4.xyz=nativeValue97.xyz;
vec4 nativeValue98=sourceMax((r4).zzzz,(r4).yyyy);r0.w=nativeValue98.w;
vec4 nativeValue99=sourceMax((r0).wwww,(r4).xxxx);r0.w=nativeValue99.w;
vec4 nativeValue100=fma((r0).xyzx,(C_cb0[12]).xyzx,(r2).xyzx);r0.xyz=nativeValue100.xyz;
vec4 nativeValue101=sourceMax((r0).zzzz,(r0).yyyy);r0.y=nativeValue101.y;
vec4 nativeValue102=sourceMax((r0).yyyy,(r0).xxxx);r0.x=nativeValue102.x;
vec4 nativeValue103=sourceSat(((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.x=nativeValue103.x;
vec4 nativeValue104=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue104.x;
vec4 nativeValue105=fma((r2).xyzx,(r0).xxxx,(r4).xyzx);r0.xyz=nativeValue105.xyz;
vec4 nativeValue106=sourceMax((r0).zzzz,(r0).yyyy);r2.x=nativeValue106.x;
vec4 nativeValue107=sourceMax((r0).xxxx,(r2).xxxx);r2.x=nativeValue107.x;
vec4 nativeValue108=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue108.x;
vec4 nativeValue109=((r0).xyzx)/((r2).xxxx);o0.xyz=nativeValue109.xyz;
vec4 nativeValue110=sourceMin((r1).zzzz,(r3).zzzz);r0.x=nativeValue110.x;
vec4 nativeValue111=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.x=nativeValue111.x;
vec4 nativeValue112=sourceSat(fma((r1).xywx,(r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r0).wwww)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue113.x;
vec4 nativeValue114=log2((r0).xxxx);r0.x=nativeValue114.x;
vec4 nativeValue115=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue115.x;
vec4 nativeValue116=((r3).wwww)+((r0).xxxx);r0.x=nativeValue116.x;
vec4 nativeValue117=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue117.y;
vec4 nativeValue118=uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u));o0.w=nativeValue118.w;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue119.w;
vec4 nativeValue120=(r3).xxxx;o2.x=nativeValue120.x;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.z=nativeValue121.z;
vec4 nativeValue122=(v0).wwww;o2.w=nativeValue122.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
