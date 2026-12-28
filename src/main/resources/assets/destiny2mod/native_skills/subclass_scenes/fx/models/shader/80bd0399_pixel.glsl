#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[39];
uniform vec4 C_cb12[8];
uniform sampler2D C_t0_s1;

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
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=vec4(dot(((r0).xyzx).xyz,((v0).xyzx).xyz));r0.x=nativeValue4.x;
vec4 nativeValue5=vec4(dot(((v0).xyzx).xyz,((v0).xyzx).xyz));r0.y=nativeValue5.y;
vec4 nativeValue6=inversesqrt((r0).yyyy);r0.y=nativeValue6.y;
vec4 nativeValue7=((r0).yyyy)*((v0).xxyz);r0.yzw=nativeValue7.yzw;
vec4 nativeValue8=sourceSat((C_cb0[38]).xxxx);r1.x=nativeValue8.x;
vec4 nativeValue9=fma((v3).xxyx,(C_cb0[1]).xxyx,(C_cb0[1]).zzwz);r1.yz=nativeValue9.yz;
vec4 nativeValue10=texture(C_t0_s1,((r1).yzyy).xy).yxzw;r1.y=nativeValue10.y;
vec4 nativeValue11=sourceSat(fma((r1).yyyy,(C_cb0[2]).xxxx,(C_cb0[2]).yyyy));r1.y=nativeValue11.y;
vec4 nativeValue12=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=sourceSat(fma((r0).xxxx,(C_cb0[3]).xxxx,(C_cb0[3]).yyyy));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[5]).xxxx))*0xffffffffu);r1.z=nativeValue14.z;
if(floatBitsToUint((r1).zzzz).x!=0u){
vec4 nativeValue15=dFdxCoarse((v3).xxxy);r1.zw=nativeValue15.zw;
vec4 nativeValue16=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r1.z=nativeValue16.z;
vec4 nativeValue17=dFdyCoarse((v3).xyxx);r2.xy=nativeValue17.xy;
vec4 nativeValue18=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r1.w=nativeValue18.w;
vec4 nativeValue19=sqrt((r1).zzzw);r1.zw=nativeValue19.zw;
vec4 nativeValue20=sourceMax((r1).wwww,(r1).zzzz);r1.z=nativeValue20.z;
vec4 nativeValue21=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue21.z;
vec4 nativeValue22=log2((r1).zzzz);r1.z=nativeValue22.z;
vec4 nativeValue23=floor((r1).zzzz);r1.w=nativeValue23.w;
vec4 nativeValue24=exp2((r1).wwww);r1.w=nativeValue24.w;
vec4 nativeValue25=ceil((r1).zzzz);r2.x=nativeValue25.x;
vec4 nativeValue26=exp2((r2).xxxx);r2.x=nativeValue26.x;
vec4 nativeValue27=((r1).wwww)*((v3).xxyx);r2.yz=nativeValue27.yz;
vec4 nativeValue28=floor((r2).yyzy);r2.yz=nativeValue28.yz;
vec4 nativeValue29=vec4(dot(((r2).yzyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.w=nativeValue29.w;
vec4 nativeAngle30=(r1).wwww;
vec4 nativeValue30=sin(nativeAngle30);r1.w=nativeValue30.w;

vec4 nativeValue32=((r1).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.w=nativeValue32.w;
vec4 nativeValue33=fma((r2).zzzz,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).yyyy);r2.y=nativeValue33.y;
vec4 nativeAngle34=(r2).yyyy;
vec4 nativeValue34=sin(nativeAngle34);r2.y=nativeValue34.y;

vec4 nativeValue36=(abs((r2).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.y=nativeValue36.y;
vec4 nativeValue37=((r1).wwww)*((r2).yyyy);r1.w=nativeValue37.w;
vec4 nativeValue38=((r2).xxxx)*((v3).xyxx);r2.xy=nativeValue38.xy;
vec4 nativeValue39=floor((r2).xyxx);r2.xy=nativeValue39.xy;
vec4 nativeValue40=vec4(dot(((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r2.z=nativeValue40.z;
vec4 nativeAngle41=(r2).zzzz;
vec4 nativeValue41=sin(nativeAngle41);r2.z=nativeValue41.z;

vec4 nativeValue43=((r2).zzzz)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r2.z=nativeValue43.z;
vec4 nativeValue44=fma((r2).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).xxxx);r2.x=nativeValue44.x;
vec4 nativeAngle45=(r2).xxxx;
vec4 nativeValue45=sin(nativeAngle45);r2.x=nativeValue45.x;

vec4 nativeValue47=(abs((r2).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue47.x;
vec4 nativeValue48=((r2).xxxx)*((r2).zzzz);r2.x=nativeValue48.x;
vec4 nativeValue49=fract((r2).xxxx);r2.x=nativeValue49.x;
vec4 nativeValue50=fract((r1).zzzw);r1.zw=nativeValue50.zw;
vec4 nativeValue51=(-((r1).wwww))+((r2).xxxx);r2.x=nativeValue51.x;
vec4 nativeValue52=fma((r1).zzzz,(r2).xxxx,(r1).wwww);r1.w=nativeValue52.w;
vec4 nativeValue53=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue53.x;
vec4 nativeValue54=sourceMin((r1).zzzz,(r2).xxxx);r1.z=nativeValue54.z;
vec4 nativeValue55=((r1).wwww)*((r1).wwww);r2.x=nativeValue55.x;
vec4 nativeValue56=((r1).zzzz)+((r1).zzzz);r2.y=nativeValue56.y;
vec4 nativeValue57=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue57.z;
vec4 nativeValue58=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue58.y;
vec4 nativeValue59=fma(-((r1).zzzz),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r1).wwww);r2.w=nativeValue59.w;
vec4 nativeValue60=((r2).xxxw)/((r2).yyyz);r2.xw=nativeValue60.xw;
vec4 nativeValue61=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue61.x;
vec4 nativeValue62=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue62.x;
vec4 nativeValue63=((r3).xxxx)/((r2).yyyy);r2.y=nativeValue63.y;
vec4 nativeValue64=(-((r2).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue64.y;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan((r1).wwww,(r2).zzzz))*0xffffffffu);r2.z=nativeValue65.z;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan((r1).wwww,(r1).zzzz))*0xffffffffu);r1.z=nativeValue66.z;
vec4 nativeValue67=mix((r2).wwww,(r2).xxxx,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.z=nativeValue67.z;
vec4 nativeValue68=mix((r2).yyyy,(r1).zzzz,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r1.z=nativeValue68.z;
vec4 nativeValue69=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[4]).xxxx))*0xffffffffu);r1.w=nativeValue69.w;
vec4 nativeValue70=((C_cb0[4]).xxxx)+((C_cb0[4]).xxxx);r2.x=nativeValue70.x;
vec4 nativeValue71=fma((r1).zzzz,-((r2).xxxx),(r2).xxxx);r2.x=nativeValue71.x;
vec4 nativeValue72=fma((C_cb0[4]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r2.y=nativeValue72.y;
vec4 nativeValue73=fma((r1).zzzz,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue73.z;
vec4 nativeValue74=mix((r1).zzzz,(r2).xxxx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.z=nativeValue74.z;
}else{
vec4 nativeValue75=(C_cb0[4]).xxxx;r1.z=nativeValue75.z;
}
vec4 nativeValue76=fma((r1).yyyy,(r0).xxxx,-((r1).zzzz));r0.x=nativeValue76.x;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue77.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue78=sourceMax((C_cb0[8]).zzzz,(C_cb0[8]).yyyy);r0.x=nativeValue78.x;
vec4 nativeValue79=sourceMax((r0).xxxx,(C_cb0[8]).xxxx);r0.x=nativeValue79.x;
vec4 nativeValue80=((C_cb0[0]).xxyz)+((C_cb0[8]).xxyz);r1.yzw=nativeValue80.yzw;
vec4 nativeValue81=sourceMax((r1).wwww,(r1).zzzz);r1.z=nativeValue81.z;
vec4 nativeValue82=sourceMax((r1).zzzz,(r1).yyyy);r1.y=nativeValue82.y;
vec4 nativeValue83=sourceSat(((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r1.y=nativeValue83.y;
vec4 nativeValue84=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue84.y;
vec4 nativeValue85=fma((C_cb0[0]).xxyz,(r1).yyyy,(C_cb0[8]).xxyz);r1.yzw=nativeValue85.yzw;
vec4 nativeValue86=sourceMax((r1).wwww,(r1).zzzz);r2.x=nativeValue86.x;
vec4 nativeValue87=sourceMax((r1).yyyy,(r2).xxxx);r2.x=nativeValue87.x;
vec4 nativeValue88=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue88.x;
vec4 nativeValue89=((r1).yzwy)/((r2).xxxx);o0.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r1.x=nativeValue90.x;
vec4 nativeValue91=sourceSat(fma((r0).yzwy,(r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue92.x;
vec4 nativeValue93=log2((r0).xxxx);r0.x=nativeValue93.x;
vec4 nativeValue94=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue94.x;
vec4 nativeValue95=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue95.x;
vec4 nativeValue96=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue96.y;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue97.w;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue98.w;
vec4 nativeValue99=(C_cb0[38]).xxxx;o2.x=nativeValue99.x;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.z=nativeValue100.z;
vec4 nativeValue101=(v0).wwww;o2.w=nativeValue101.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
