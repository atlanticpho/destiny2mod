#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[5];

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
vec4 nativeValue0=dFdxCoarse((v3).xyxx);r0.xy=nativeValue0.xy;
vec4 nativeValue1=dFdyCoarse((v3).xxxy);r0.zw=nativeValue1.zw;
vec4 nativeValue2=vec4(dot(((r0).xzxx).xy,((r0).xzxx).xy));r1.x=nativeValue2.x;
vec4 nativeValue3=vec4(dot(((r0).ywyy).xy,((r0).ywyy).xy));r1.z=nativeValue3.z;
vec4 nativeValue4=sqrt((r1).xzxx);r1.xy=nativeValue4.xy;
vec4 nativeValue5=((v3).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41200000u,0x41200000u)));r1.zw=nativeValue5.zw;
vec4 nativeValue6=fract((r1).zzzw);r1.zw=nativeValue6.zw;
vec4 nativeValue7=((r1).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r1.zw=nativeValue7.zw;
vec4 nativeValue8=fma(abs((r1).zzzw),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r1.zw=nativeValue8.zw;
vec4 nativeValue9=((r1).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41200000u,0x41200000u)));r1.zw=nativeValue9.zw;
vec4 nativeValue10=(uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x00000000u,0x00000000u)))/((r1).xyxx);r1.xy=nativeValue10.xy;
vec4 nativeValue11=sourceSat(fma((r1).zwzz,(r1).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u))));r1.xy=nativeValue11.xy;
vec4 nativeValue12=(-((r1).yyyy))+((r1).xxxx);r1.x=nativeValue12.x;
vec4 nativeValue13=(-((C_cb0[0]).xxyz))+((C_cb0[1]).xxyz);r1.yzw=nativeValue13.yzw;
vec4 nativeValue14=fma(abs((r1).xxxx),(r1).yzwy,(C_cb0[0]).xyzx);o0.xyz=nativeValue14.xyz;
vec4 nativeValue15=vec4(dot(((v0).xyzx).xyz,((v0).xyzx).xyz));r1.x=nativeValue15.x;
vec4 nativeValue16=inversesqrt((r1).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=((r1).xxxx)*((v0).xyzx);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[4]).xxxx))*0xffffffffu);r1.w=nativeValue18.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue19=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue19.x;
vec4 nativeValue20=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.y=nativeValue20.y;
vec4 nativeValue21=sqrt((r0).xyxx);r0.xy=nativeValue21.xy;
vec4 nativeValue22=sourceMax((r0).yyyy,(r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=log2((r0).xxxx);r0.x=nativeValue24.x;
vec4 nativeValue25=floor((r0).xxxx);r0.y=nativeValue25.y;
vec4 nativeValue26=exp2((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=ceil((r0).xxxx);r0.z=nativeValue27.z;
vec4 nativeValue28=exp2((r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).yyyy)*((v3).xxxy);r0.yw=nativeValue29.yw;
vec4 nativeValue30=floor((r0).yyyw);r0.yw=nativeValue30.yw;
vec4 nativeValue31=vec4(dot(((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.w=nativeValue31.w;
vec4 nativeAngle32=(r1).wwww;
vec4 nativeValue32=sin(nativeAngle32);r1.w=nativeValue32.w;

vec4 nativeValue34=((r1).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.w=nativeValue34.w;
vec4 nativeValue35=fma((r0).wwww,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r0).yyyy);r0.y=nativeValue35.y;
vec4 nativeAngle36=(r0).yyyy;
vec4 nativeValue36=sin(nativeAngle36);r0.y=nativeValue36.y;

vec4 nativeValue38=(abs((r0).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.y=nativeValue38.y;
vec4 nativeValue39=((r0).yyyy)*((r1).wwww);r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).zzzz)*((v3).xxxy);r0.zw=nativeValue40.zw;
vec4 nativeValue41=floor((r0).zzzw);r0.zw=nativeValue41.zw;
vec4 nativeValue42=vec4(dot(((r0).zwzz).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.w=nativeValue42.w;
vec4 nativeAngle43=(r1).wwww;
vec4 nativeValue43=sin(nativeAngle43);r1.w=nativeValue43.w;

vec4 nativeValue45=((r1).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.w=nativeValue45.w;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r0).zzzz);r0.z=nativeValue46.z;
vec4 nativeAngle47=(r0).zzzz;
vec4 nativeValue47=sin(nativeAngle47);r0.z=nativeValue47.z;

vec4 nativeValue49=(abs((r0).zzzz))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)*((r1).wwww);r0.z=nativeValue50.z;
vec4 nativeValue51=fract((r0).xyzx);r0.xyz=nativeValue51.xyz;
vec4 nativeValue52=(-((r0).yyyy))+((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=fma((r0).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue53.y;
vec4 nativeValue54=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue54.z;
vec4 nativeValue55=sourceMin((r0).zzzz,(r0).xxxx);r0.x=nativeValue55.x;
vec4 nativeValue56=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue56.z;
vec4 nativeValue57=((r0).xxxx)+((r0).xxxx);r0.w=nativeValue57.w;
vec4 nativeValue58=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)*((r1).wwww);r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).zzzz)/((r0).wwww);r0.z=nativeValue60.z;
vec4 nativeValue61=fma(-((r0).xxxx),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).yyyy);r2.x=nativeValue61.x;
vec4 nativeValue62=((r2).xxxx)/((r1).wwww);r2.x=nativeValue62.x;
vec4 nativeValue63=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue63.y;
vec4 nativeValue64=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue64.y;
vec4 nativeValue65=((r2).yyyy)/((r0).wwww);r0.w=nativeValue65.w;
vec4 nativeValue66=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r0).yyyy,(r1).wwww))*0xffffffffu);r1.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan((r0).yyyy,(r0).xxxx))*0xffffffffu);r0.x=nativeValue68.x;
vec4 nativeValue69=mix((r2).xxxx,(r0).zzzz,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.x=nativeValue69.x;
vec4 nativeValue70=mix((r0).wwww,(r0).xxxx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[3]).xxxx))*0xffffffffu);r0.y=nativeValue71.y;
vec4 nativeValue72=((C_cb0[3]).xxxx)+((C_cb0[3]).xxxx);r0.z=nativeValue72.z;
vec4 nativeValue73=fma((r0).xxxx,-((r0).zzzz),(r0).zzzz);r0.z=nativeValue73.z;
vec4 nativeValue74=fma((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r0.w=nativeValue74.w;
vec4 nativeValue75=fma((r0).xxxx,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue75.x;
vec4 nativeValue76=mix((r0).xxxx,(r0).zzzz,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue76.x;
}else{
vec4 nativeValue77=(C_cb0[3]).xxxx;r0.x=nativeValue77.x;
}
vec4 nativeValue78=(-((r0).xxxx))+((C_cb0[2]).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue79.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue80=sourceSat(fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u));o2.xyz=nativeValue83.xyz;
vec4 nativeValue84=(v0).wwww;o2.w=nativeValue84.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
