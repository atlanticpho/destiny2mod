#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[53];
uniform vec4 C_cb12[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;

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
vec4 r0,r1,r2;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=vec4(dot(((r0).xyzx).xyz,((v0).xyzx).xyz));r0.x=nativeValue4.x;
vec4 nativeValue5=vec4(dot(((v0).xyzx).xyz,((v0).xyzx).xyz));r0.y=nativeValue5.y;
vec4 nativeValue6=inversesqrt((r0).yyyy);r0.y=nativeValue6.y;
vec4 nativeValue7=((r0).yyyy)*((v0).xxyz);r0.yzw=nativeValue7.yzw;
vec4 nativeValue8=sourceSat((C_cb0[52]).xxxx);r1.x=nativeValue8.x;
vec4 nativeValue9=((v3).xxyx)+(-((C_cb0[4]).xxyx));r1.yz=nativeValue9.yz;
vec4 nativeValue10=vec4(dot(((r1).yzyy).xy,((r1).yzyy).xy));r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)*((r1).wwww);r1.w=nativeValue11.w;
vec4 nativeValue12=((r1).wwww)*((C_cb0[3]).xxxx);r1.w=nativeValue12.w;
vec4 nativeValue13=fma((r1).yyzy,(r1).wwww,(v3).xxyx);r1.yz=nativeValue13.yz;
vec4 nativeValue14=fma((r1).yzyy,(C_cb0[5]).xyxx,(C_cb0[5]).zwzz);r2.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t0_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue15.xy;
vec4 nativeValue16=((r2).xyxx)+(-((C_cb0[7]).xyxx));r2.xy=nativeValue16.xy;
vec4 nativeValue17=fma((r2).xxyx,(C_cb0[6]).xxxx,(r1).yyzy);r1.yz=nativeValue17.yz;
vec4 nativeValue18=fma((r1).yyzy,(C_cb0[8]).xxyx,(C_cb0[8]).zzwz);r1.yz=nativeValue18.yz;
vec4 nativeValue19=texture(C_t1_s1,((r1).yzyy).xy).yxzw;r1.y=nativeValue19.y;
vec4 nativeValue20=sourceSat(fma((r1).yyyy,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy));r1.y=nativeValue20.y;
vec4 nativeValue21=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(fma((r0).xxxx,(C_cb0[10]).xxxx,(C_cb0[10]).yyyy));r1.z=nativeValue22.z;
vec4 nativeValue23=fma((v3).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r2.xy=nativeValue23.xy;
vec4 nativeValue24=texture(C_t0_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue24.xy;
vec4 nativeValue25=((r2).xyxx)+(-((C_cb0[13]).xyxx));r2.xy=nativeValue25.xy;
vec4 nativeValue26=fma((r2).xyxx,(C_cb0[12]).xxxx,(v3).xyxx);r2.xy=nativeValue26.xy;
vec4 nativeValue27=fma((r2).xyxx,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r2.xy=nativeValue27.xy;
vec4 nativeValue28=texture(C_t2_s1,((r2).xyxx).xy).yzwx;r1.w=nativeValue28.w;
vec4 nativeValue29=sourceSat(fma((r1).wwww,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r1.w=nativeValue29.w;
vec4 nativeValue30=((r1).wwww)*((r1).zzzz);r1.z=nativeValue30.z;
vec4 nativeValue31=sourceSat(fma((r0).xxxx,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.x=nativeValue31.x;
vec4 nativeValue32=((r0).xxxx)*((r1).wwww);r0.x=nativeValue32.x;
vec4 nativeValue33=fma((r1).yyyy,(r1).zzzz,(r0).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[18]).xxxx))*0xffffffffu);r1.y=nativeValue35.y;
if(floatBitsToUint((r1).yyyy).x!=0u){
vec4 nativeValue36=dFdxCoarse((v3).xxyx);r1.yz=nativeValue36.yz;
vec4 nativeValue37=vec4(dot(((r1).yzyy).xy,((r1).yzyy).xy));r1.y=nativeValue37.y;
vec4 nativeValue38=dFdyCoarse((v3).xxxy);r1.zw=nativeValue38.zw;
vec4 nativeValue39=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r1.z=nativeValue39.z;
vec4 nativeValue40=sqrt((r1).yyzy);r1.yz=nativeValue40.yz;
vec4 nativeValue41=sourceMax((r1).zzzz,(r1).yyyy);r1.y=nativeValue41.y;
vec4 nativeValue42=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue42.y;
vec4 nativeValue43=log2((r1).yyyy);r1.y=nativeValue43.y;
vec4 nativeValue44=floor((r1).yyyy);r1.z=nativeValue44.z;
vec4 nativeValue45=exp2((r1).zzzz);r1.z=nativeValue45.z;
vec4 nativeValue46=ceil((r1).yyyy);r1.w=nativeValue46.w;
vec4 nativeValue47=exp2((r1).wwww);r1.w=nativeValue47.w;
vec4 nativeValue48=((r1).zzzz)*((v3).xyxx);r2.xy=nativeValue48.xy;
vec4 nativeValue49=floor((r2).xyxx);r2.xy=nativeValue49.xy;
vec4 nativeValue50=vec4(dot(((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.z=nativeValue50.z;
vec4 nativeAngle51=(r1).zzzz;
vec4 nativeValue51=sin(nativeAngle51);r1.z=nativeValue51.z;

vec4 nativeValue53=((r1).zzzz)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.z=nativeValue53.z;
vec4 nativeValue54=fma((r2).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).xxxx);r2.x=nativeValue54.x;
vec4 nativeAngle55=(r2).xxxx;
vec4 nativeValue55=sin(nativeAngle55);r2.x=nativeValue55.x;

vec4 nativeValue57=(abs((r2).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue57.x;
vec4 nativeValue58=((r1).zzzz)*((r2).xxxx);r1.z=nativeValue58.z;
vec4 nativeValue59=((r1).wwww)*((v3).xyxx);r2.xy=nativeValue59.xy;
vec4 nativeValue60=floor((r2).xyxx);r2.xy=nativeValue60.xy;
vec4 nativeValue61=vec4(dot(((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.w=nativeValue61.w;
vec4 nativeAngle62=(r1).wwww;
vec4 nativeValue62=sin(nativeAngle62);r1.w=nativeValue62.w;

vec4 nativeValue64=((r1).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.w=nativeValue64.w;
vec4 nativeValue65=fma((r2).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).xxxx);r2.x=nativeValue65.x;
vec4 nativeAngle66=(r2).xxxx;
vec4 nativeValue66=sin(nativeAngle66);r2.x=nativeValue66.x;

vec4 nativeValue68=(abs((r2).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue68.x;
vec4 nativeValue69=((r1).wwww)*((r2).xxxx);r1.w=nativeValue69.w;
vec4 nativeValue70=fract((r1).yyzw);r1.yzw=nativeValue70.yzw;
vec4 nativeValue71=(-((r1).zzzz))+((r1).wwww);r1.w=nativeValue71.w;
vec4 nativeValue72=fma((r1).yyyy,(r1).wwww,(r1).zzzz);r1.z=nativeValue72.z;
vec4 nativeValue73=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue73.w;
vec4 nativeValue74=sourceMin((r1).wwww,(r1).yyyy);r1.y=nativeValue74.y;
vec4 nativeValue75=((r1).zzzz)*((r1).zzzz);r1.w=nativeValue75.w;
vec4 nativeValue76=((r1).yyyy)+((r1).yyyy);r2.x=nativeValue76.x;
vec4 nativeValue77=(-((r1).yyyz))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)));r2.yw=nativeValue77.yw;
vec4 nativeValue78=((r2).yyyw)*((r2).xxxw);r2.xw=nativeValue78.xw;
vec4 nativeValue79=((r1).wwww)/((r2).xxxx);r1.w=nativeValue79.w;
vec4 nativeValue80=fma(-((r1).yyyy),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r1).zzzz);r2.z=nativeValue80.z;
vec4 nativeValue81=((r2).wwzw)/((r2).xxyx);r2.xz=nativeValue81.xz;
vec4 nativeValue82=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue82.x;
vec4 nativeValue83=uintBitsToFloat(uvec4(lessThan((r1).zzzz,(r2).yyyy))*0xffffffffu);r2.y=nativeValue83.y;
vec4 nativeValue84=uintBitsToFloat(uvec4(lessThan((r1).zzzz,(r1).yyyy))*0xffffffffu);r1.y=nativeValue84.y;
vec4 nativeValue85=mix((r2).zzzz,(r1).wwww,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r1.y=nativeValue85.y;
vec4 nativeValue86=mix((r2).xxxx,(r1).yyyy,notEqual(floatBitsToUint((r2).yyyy),uvec4(0u)));r1.y=nativeValue86.y;
vec4 nativeValue87=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[17]).xxxx))*0xffffffffu);r1.z=nativeValue87.z;
vec4 nativeValue88=((C_cb0[17]).xxxx)+((C_cb0[17]).xxxx);r1.w=nativeValue88.w;
vec4 nativeValue89=fma((r1).yyyy,-((r1).wwww),(r1).wwww);r1.w=nativeValue89.w;
vec4 nativeValue90=fma((C_cb0[17]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r2.x=nativeValue90.x;
vec4 nativeValue91=fma((r1).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue91.y;
vec4 nativeValue92=mix((r1).yyyy,(r1).wwww,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.y=nativeValue92.y;
}else{
vec4 nativeValue93=(C_cb0[17]).xxxx;r1.y=nativeValue93.y;
}
vec4 nativeValue94=((r0).xxxx)+(-((r1).yyyy));r0.x=nativeValue94.x;
vec4 nativeValue95=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue95.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue96=((C_cb0[21]).xxyz)*((C_cb0[22]).xxxx);r1.yzw=nativeValue96.yzw;
vec4 nativeValue97=sourceMax((r1).wwww,(r1).zzzz);r0.x=nativeValue97.x;
vec4 nativeValue98=sourceMax((r0).xxxx,(r1).yyyy);r0.x=nativeValue98.x;
vec4 nativeValue99=fma((C_cb0[21]).xyzx,(C_cb0[22]).xxxx,(C_cb0[2]).xyzx);r2.xyz=nativeValue99.xyz;
vec4 nativeValue100=sourceMax((r2).zzzz,(r2).yyyy);r2.y=nativeValue100.y;
vec4 nativeValue101=sourceMax((r2).yyyy,(r2).xxxx);r2.x=nativeValue101.x;
vec4 nativeValue102=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r2.x=nativeValue102.x;
vec4 nativeValue103=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue103.x;
vec4 nativeValue104=fma((C_cb0[2]).xxyz,(r2).xxxx,(r1).yyzw);r1.yzw=nativeValue104.yzw;
vec4 nativeValue105=sourceMax((r1).wwww,(r1).zzzz);r2.x=nativeValue105.x;
vec4 nativeValue106=sourceMax((r1).yyyy,(r2).xxxx);r2.x=nativeValue106.x;
vec4 nativeValue107=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue107.x;
vec4 nativeValue108=((r1).yzwy)/((r2).xxxx);o0.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r1.x=nativeValue109.x;
vec4 nativeValue110=sourceSat(fma((r0).yzwy,(r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue111.x;
vec4 nativeValue112=log2((r0).xxxx);r0.x=nativeValue112.x;
vec4 nativeValue113=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue113.x;
vec4 nativeValue114=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue114.x;
vec4 nativeValue115=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue115.y;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue116.w;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue117.w;
vec4 nativeValue118=(C_cb0[52]).xxxx;o2.x=nativeValue118.x;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.z=nativeValue119.z;
vec4 nativeValue120=(v0).wwww;o2.w=nativeValue120.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
