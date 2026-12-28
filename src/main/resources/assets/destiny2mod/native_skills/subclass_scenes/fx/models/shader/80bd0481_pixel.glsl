#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[44];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;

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
vec4 nativeValue3=sourceSat((C_cb0[43]).xxxx);r0.w=nativeValue3.w;
vec4 nativeValue4=fma((v3).xyxx,(C_cb0[1]).xyxx,(C_cb0[1]).zwzz);r1.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue5.xy;
vec4 nativeValue6=((r1).xyxx)+(-((C_cb0[3]).xyxx));r1.xy=nativeValue6.xy;
vec4 nativeValue7=fma((r1).xyxx,(C_cb0[2]).xxxx,(v3).xyxx);r1.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r1).xyxx,(C_cb0[4]).xyxx,(C_cb0[4]).zwzz);r1.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t1_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue9.x;
vec4 nativeValue10=sourceSat(fma((r1).xxxx,(C_cb0[5]).xxxx,(C_cb0[5]).yyyy));r1.x=nativeValue10.x;
vec4 nativeValue11=((v3).xxyx)+(-((C_cb0[6]).xxyx));r1.yz=nativeValue11.yz;
vec4 nativeValue12=vec4(dot(((r1).yzyy).xy,((r1).yzyy).xy));r1.y=nativeValue12.y;
vec4 nativeValue13=sqrt((r1).yyyy);r1.y=nativeValue13.y;
vec4 nativeValue14=sourceSat(fma((r1).yyyy,(C_cb0[8]).xxxx,(C_cb0[8]).yyyy));r1.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[10]).xxxx))*0xffffffffu);r1.z=nativeValue15.z;
if(floatBitsToUint((r1).zzzz).x!=0u){
vec4 nativeValue16=dFdxCoarse((v3).xxxy);r1.zw=nativeValue16.zw;
vec4 nativeValue17=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r1.z=nativeValue17.z;
vec4 nativeValue18=dFdyCoarse((v3).xyxx);r2.xy=nativeValue18.xy;
vec4 nativeValue19=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r1.w=nativeValue19.w;
vec4 nativeValue20=sqrt((r1).zzzw);r1.zw=nativeValue20.zw;
vec4 nativeValue21=sourceMax((r1).wwww,(r1).zzzz);r1.z=nativeValue21.z;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue22.z;
vec4 nativeValue23=log2((r1).zzzz);r1.z=nativeValue23.z;
vec4 nativeValue24=floor((r1).zzzz);r1.w=nativeValue24.w;
vec4 nativeValue25=exp2((r1).wwww);r1.w=nativeValue25.w;
vec4 nativeValue26=ceil((r1).zzzz);r2.x=nativeValue26.x;
vec4 nativeValue27=exp2((r2).xxxx);r2.x=nativeValue27.x;
vec4 nativeValue28=((r1).wwww)*((v3).xxyx);r2.yz=nativeValue28.yz;
vec4 nativeValue29=floor((r2).yyzy);r2.yz=nativeValue29.yz;
vec4 nativeValue30=vec4(dot(((r2).yzyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.w=nativeValue30.w;
vec4 nativeAngle31=(r1).wwww;
vec4 nativeValue31=sin(nativeAngle31);r1.w=nativeValue31.w;

vec4 nativeValue33=((r1).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.w=nativeValue33.w;
vec4 nativeValue34=fma((r2).zzzz,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).yyyy);r2.y=nativeValue34.y;
vec4 nativeAngle35=(r2).yyyy;
vec4 nativeValue35=sin(nativeAngle35);r2.y=nativeValue35.y;

vec4 nativeValue37=(abs((r2).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.y=nativeValue37.y;
vec4 nativeValue38=((r1).wwww)*((r2).yyyy);r1.w=nativeValue38.w;
vec4 nativeValue39=((r2).xxxx)*((v3).xyxx);r2.xy=nativeValue39.xy;
vec4 nativeValue40=floor((r2).xyxx);r2.xy=nativeValue40.xy;
vec4 nativeValue41=vec4(dot(((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r2.z=nativeValue41.z;
vec4 nativeAngle42=(r2).zzzz;
vec4 nativeValue42=sin(nativeAngle42);r2.z=nativeValue42.z;

vec4 nativeValue44=((r2).zzzz)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r2.z=nativeValue44.z;
vec4 nativeValue45=fma((r2).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).xxxx);r2.x=nativeValue45.x;
vec4 nativeAngle46=(r2).xxxx;
vec4 nativeValue46=sin(nativeAngle46);r2.x=nativeValue46.x;

vec4 nativeValue48=(abs((r2).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue48.x;
vec4 nativeValue49=((r2).xxxx)*((r2).zzzz);r2.x=nativeValue49.x;
vec4 nativeValue50=fract((r2).xxxx);r2.x=nativeValue50.x;
vec4 nativeValue51=fract((r1).zzzw);r1.zw=nativeValue51.zw;
vec4 nativeValue52=(-((r1).wwww))+((r2).xxxx);r2.x=nativeValue52.x;
vec4 nativeValue53=fma((r1).zzzz,(r2).xxxx,(r1).wwww);r1.w=nativeValue53.w;
vec4 nativeValue54=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue54.x;
vec4 nativeValue55=sourceMin((r1).zzzz,(r2).xxxx);r1.z=nativeValue55.z;
vec4 nativeValue56=((r1).wwww)*((r1).wwww);r2.x=nativeValue56.x;
vec4 nativeValue57=((r1).zzzz)+((r1).zzzz);r2.y=nativeValue57.y;
vec4 nativeValue58=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue58.z;
vec4 nativeValue59=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue59.y;
vec4 nativeValue60=fma(-((r1).zzzz),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r1).wwww);r2.w=nativeValue60.w;
vec4 nativeValue61=((r2).xxxw)/((r2).yyyz);r2.xw=nativeValue61.xw;
vec4 nativeValue62=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue62.x;
vec4 nativeValue63=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue63.x;
vec4 nativeValue64=((r3).xxxx)/((r2).yyyy);r2.y=nativeValue64.y;
vec4 nativeValue65=(-((r2).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue65.y;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan((r1).wwww,(r2).zzzz))*0xffffffffu);r2.z=nativeValue66.z;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r1).wwww,(r1).zzzz))*0xffffffffu);r1.z=nativeValue67.z;
vec4 nativeValue68=mix((r2).wwww,(r2).xxxx,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.z=nativeValue68.z;
vec4 nativeValue69=mix((r2).yyyy,(r1).zzzz,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r1.z=nativeValue69.z;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[9]).xxxx))*0xffffffffu);r1.w=nativeValue70.w;
vec4 nativeValue71=((C_cb0[9]).xxxx)+((C_cb0[9]).xxxx);r2.x=nativeValue71.x;
vec4 nativeValue72=fma((r1).zzzz,-((r2).xxxx),(r2).xxxx);r2.x=nativeValue72.x;
vec4 nativeValue73=fma((C_cb0[9]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r2.y=nativeValue73.y;
vec4 nativeValue74=fma((r1).zzzz,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue74.z;
vec4 nativeValue75=mix((r1).zzzz,(r2).xxxx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.z=nativeValue75.z;
}else{
vec4 nativeValue76=(C_cb0[9]).xxxx;r1.z=nativeValue76.z;
}
vec4 nativeValue77=fma((r1).xxxx,(r1).yyyy,-((r1).zzzz));r1.x=nativeValue77.x;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue78.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue79=sourceMax((C_cb0[13]).zzzz,(C_cb0[13]).yyyy);r1.x=nativeValue79.x;
vec4 nativeValue80=sourceMax((r1).xxxx,(C_cb0[13]).xxxx);r1.x=nativeValue80.x;
vec4 nativeValue81=((C_cb0[0]).xxyz)+((C_cb0[13]).xxyz);r1.yzw=nativeValue81.yzw;
vec4 nativeValue82=sourceMax((r1).wwww,(r1).zzzz);r1.z=nativeValue82.z;
vec4 nativeValue83=sourceMax((r1).zzzz,(r1).yyyy);r1.y=nativeValue83.y;
vec4 nativeValue84=sourceSat(((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r1.y=nativeValue84.y;
vec4 nativeValue85=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue85.y;
vec4 nativeValue86=fma((C_cb0[0]).xxyz,(r1).yyyy,(C_cb0[13]).xxyz);r1.yzw=nativeValue86.yzw;
vec4 nativeValue87=sourceMax((r1).wwww,(r1).zzzz);r2.x=nativeValue87.x;
vec4 nativeValue88=sourceMax((r1).yyyy,(r2).xxxx);r2.x=nativeValue88.x;
vec4 nativeValue89=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue89.x;
vec4 nativeValue90=((r1).yzwy)/((r2).xxxx);o0.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.w=nativeValue91.w;
vec4 nativeValue92=sourceSat(fma((r0).xyzx,(r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r1).xxxx)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue93.x;
vec4 nativeValue94=log2((r0).xxxx);r0.x=nativeValue94.x;
vec4 nativeValue95=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue95.x;
vec4 nativeValue96=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue96.x;
vec4 nativeValue97=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue97.y;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue98.w;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue99.w;
vec4 nativeValue100=(C_cb0[43]).xxxx;o2.x=nativeValue100.x;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.z=nativeValue101.z;
vec4 nativeValue102=(v0).wwww;o2.w=nativeValue102.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
