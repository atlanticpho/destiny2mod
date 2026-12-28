#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[18];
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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=vec4(dot(((v0).xyzx).xyz,((v0).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=sourceSat((C_cb0[2]).xxxx);r0.w=nativeValue3.w;
vec4 nativeValue4=fma((v3).xyxx,(C_cb0[1]).xyxx,(C_cb0[1]).zwzz);r1.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue5.xy;
vec4 nativeValue6=((r1).yxyy)+(-((C_cb0[3]).yxyy));r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=fma((r1).xyzx,(C_cb0[2]).xxxx,(v3).yxyy);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=((r1).xxxx)+((C_cb0[4]).zzzz);r1.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(fma((C_cb0[4]).yyyy,abs((r1).xxxx),(C_cb0[4]).xxxx));r1.x=nativeValue9.x;
vec4 nativeValue10=fma((r1).yyzy,(C_cb0[5]).xxyx,(C_cb0[5]).zzwz);r1.yz=nativeValue10.yz;
vec4 nativeValue11=texture(C_t1_s1,((r1).yzyy).xy).yxzw;r1.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(fma((r1).yyyy,(C_cb0[6]).xxxx,(C_cb0[6]).yyyy));r1.y=nativeValue12.y;
vec4 nativeValue13=fma((v3).xxxy,(C_cb0[7]).xxxy,(C_cb0[7]).zzzw);r1.zw=nativeValue13.zw;
vec4 nativeValue14=texture(C_t0_s1,((r1).zwzz).xy).zwxy;r1.zw=nativeValue14.zw;
vec4 nativeValue15=((r1).zzzw)+(-((C_cb0[9]).xxxy));r1.zw=nativeValue15.zw;
vec4 nativeValue16=fma((r1).zzzw,(C_cb0[8]).xxxx,(v3).xxxy);r1.zw=nativeValue16.zw;
vec4 nativeValue17=fma((r1).zzzw,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r1.zw=nativeValue17.zw;
vec4 nativeValue18=texture(C_t2_s1,((r1).zwzz).xy).yzxw;r1.z=nativeValue18.z;
vec4 nativeValue19=sourceSat(fma((r1).zzzz,(C_cb0[11]).xxxx,(C_cb0[11]).yyyy));r1.z=nativeValue19.z;
vec4 nativeValue20=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[13]).xxxx))*0xffffffffu);r1.z=nativeValue21.z;
if(floatBitsToUint((r1).zzzz).x!=0u){
vec4 nativeValue22=dFdxCoarse((v3).xxxy);r1.zw=nativeValue22.zw;
vec4 nativeValue23=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r1.z=nativeValue23.z;
vec4 nativeValue24=dFdyCoarse((v3).xyxx);r2.xy=nativeValue24.xy;
vec4 nativeValue25=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r1.w=nativeValue25.w;
vec4 nativeValue26=sqrt((r1).zzzw);r1.zw=nativeValue26.zw;
vec4 nativeValue27=sourceMax((r1).wwww,(r1).zzzz);r1.z=nativeValue27.z;
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue28.z;
vec4 nativeValue29=log2((r1).zzzz);r1.z=nativeValue29.z;
vec4 nativeValue30=floor((r1).zzzz);r1.w=nativeValue30.w;
vec4 nativeValue31=exp2((r1).wwww);r1.w=nativeValue31.w;
vec4 nativeValue32=ceil((r1).zzzz);r2.x=nativeValue32.x;
vec4 nativeValue33=exp2((r2).xxxx);r2.x=nativeValue33.x;
vec4 nativeValue34=((r1).wwww)*((v3).xxyx);r2.yz=nativeValue34.yz;
vec4 nativeValue35=floor((r2).yyzy);r2.yz=nativeValue35.yz;
vec4 nativeValue36=vec4(dot(((r2).yzyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.w=nativeValue36.w;
vec4 nativeAngle37=(r1).wwww;
vec4 nativeValue37=sin(nativeAngle37);r1.w=nativeValue37.w;

vec4 nativeValue39=((r1).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.w=nativeValue39.w;
vec4 nativeValue40=fma((r2).zzzz,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).yyyy);r2.y=nativeValue40.y;
vec4 nativeAngle41=(r2).yyyy;
vec4 nativeValue41=sin(nativeAngle41);r2.y=nativeValue41.y;

vec4 nativeValue43=(abs((r2).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.y=nativeValue43.y;
vec4 nativeValue44=((r1).wwww)*((r2).yyyy);r1.w=nativeValue44.w;
vec4 nativeValue45=((r2).xxxx)*((v3).xyxx);r2.xy=nativeValue45.xy;
vec4 nativeValue46=floor((r2).xyxx);r2.xy=nativeValue46.xy;
vec4 nativeValue47=vec4(dot(((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r2.z=nativeValue47.z;
vec4 nativeAngle48=(r2).zzzz;
vec4 nativeValue48=sin(nativeAngle48);r2.z=nativeValue48.z;

vec4 nativeValue50=((r2).zzzz)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r2.z=nativeValue50.z;
vec4 nativeValue51=fma((r2).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).xxxx);r2.x=nativeValue51.x;
vec4 nativeAngle52=(r2).xxxx;
vec4 nativeValue52=sin(nativeAngle52);r2.x=nativeValue52.x;

vec4 nativeValue54=(abs((r2).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue54.x;
vec4 nativeValue55=((r2).xxxx)*((r2).zzzz);r2.x=nativeValue55.x;
vec4 nativeValue56=fract((r2).xxxx);r2.x=nativeValue56.x;
vec4 nativeValue57=fract((r1).zzzw);r1.zw=nativeValue57.zw;
vec4 nativeValue58=(-((r1).wwww))+((r2).xxxx);r2.x=nativeValue58.x;
vec4 nativeValue59=fma((r1).zzzz,(r2).xxxx,(r1).wwww);r1.w=nativeValue59.w;
vec4 nativeValue60=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue60.x;
vec4 nativeValue61=sourceMin((r1).zzzz,(r2).xxxx);r1.z=nativeValue61.z;
vec4 nativeValue62=((r1).wwww)*((r1).wwww);r2.x=nativeValue62.x;
vec4 nativeValue63=((r1).zzzz)+((r1).zzzz);r2.y=nativeValue63.y;
vec4 nativeValue64=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue64.z;
vec4 nativeValue65=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue65.y;
vec4 nativeValue66=fma(-((r1).zzzz),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r1).wwww);r2.w=nativeValue66.w;
vec4 nativeValue67=((r2).xxxw)/((r2).yyyz);r2.xw=nativeValue67.xw;
vec4 nativeValue68=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue68.x;
vec4 nativeValue69=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue69.x;
vec4 nativeValue70=((r3).xxxx)/((r2).yyyy);r2.y=nativeValue70.y;
vec4 nativeValue71=(-((r2).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue71.y;
vec4 nativeValue72=uintBitsToFloat(uvec4(lessThan((r1).wwww,(r2).zzzz))*0xffffffffu);r2.z=nativeValue72.z;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan((r1).wwww,(r1).zzzz))*0xffffffffu);r1.z=nativeValue73.z;
vec4 nativeValue74=mix((r2).wwww,(r2).xxxx,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.z=nativeValue74.z;
vec4 nativeValue75=mix((r2).yyyy,(r1).zzzz,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r1.z=nativeValue75.z;
vec4 nativeValue76=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[12]).xxxx))*0xffffffffu);r1.w=nativeValue76.w;
vec4 nativeValue77=((C_cb0[12]).xxxx)+((C_cb0[12]).xxxx);r2.x=nativeValue77.x;
vec4 nativeValue78=fma((r1).zzzz,-((r2).xxxx),(r2).xxxx);r2.x=nativeValue78.x;
vec4 nativeValue79=fma((C_cb0[12]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r2.y=nativeValue79.y;
vec4 nativeValue80=fma((r1).zzzz,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue80.z;
vec4 nativeValue81=mix((r1).zzzz,(r2).xxxx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.z=nativeValue81.z;
}else{
vec4 nativeValue82=(C_cb0[12]).xxxx;r1.z=nativeValue82.z;
}
vec4 nativeValue83=fma((r1).xxxx,(r1).yyyy,-((r1).zzzz));r1.x=nativeValue83.x;
vec4 nativeValue84=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue84.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue85=((C_cb0[16]).xxxx)*((C_cb0[17]).xyzx);r1.xyz=nativeValue85.xyz;
vec4 nativeValue86=sourceMax((r1).zzzz,(r1).yyyy);r1.w=nativeValue86.w;
vec4 nativeValue87=sourceMax((r1).wwww,(r1).xxxx);r1.w=nativeValue87.w;
vec4 nativeValue88=fma((C_cb0[16]).xxxx,(C_cb0[17]).xyzx,(C_cb0[0]).xyzx);r2.xyz=nativeValue88.xyz;
vec4 nativeValue89=sourceMax((r2).zzzz,(r2).yyyy);r2.y=nativeValue89.y;
vec4 nativeValue90=sourceMax((r2).yyyy,(r2).xxxx);r2.x=nativeValue90.x;
vec4 nativeValue91=sourceSat(((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r2.x=nativeValue91.x;
vec4 nativeValue92=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue92.x;
vec4 nativeValue93=fma((C_cb0[0]).xyzx,(r2).xxxx,(r1).xyzx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=sourceMax((r1).zzzz,(r1).yyyy);r2.x=nativeValue94.x;
vec4 nativeValue95=sourceMax((r1).xxxx,(r2).xxxx);r2.x=nativeValue95.x;
vec4 nativeValue96=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue96.x;
vec4 nativeValue97=((r1).xyzx)/((r2).xxxx);o0.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.w=nativeValue98.w;
vec4 nativeValue99=sourceSat(fma((r0).xyzx,(r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r1).wwww)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue100.x;
vec4 nativeValue101=log2((r0).xxxx);r0.x=nativeValue101.x;
vec4 nativeValue102=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue102.x;
vec4 nativeValue103=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue103.x;
vec4 nativeValue104=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue104.y;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue105.w;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue106.w;
vec4 nativeValue107=(C_cb0[2]).xxxx;o2.x=nativeValue107.x;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.z=nativeValue108.z;
vec4 nativeValue109=(v0).wwww;o2.w=nativeValue109.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
