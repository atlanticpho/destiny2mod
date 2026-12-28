#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[19];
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

void d2SourcePixel(vec4 v0,vec4 v1,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=((v0).xyxx)+(-((C_cb0[4]).xyxx));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*((C_cb0[3]).xxxx);r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xyxx,(r0).zzzz,(v0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).xxxy,(C_cb0[5]).xxxy,(C_cb0[5]).zzzw);r0.zw=nativeValue5.zw;
vec4 nativeValue6=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue6.zw;
vec4 nativeValue7=((r0).zzzw)+(-((C_cb0[7]).xxxy));r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma((r0).zwzz,(C_cb0[6]).xxxx,(r0).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).xyxx,(C_cb0[8]).xyxx,(C_cb0[8]).zwzz);r0.xy=nativeValue9.xy;
vec4 nativeValue10=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue10.x;
vec4 nativeValue11=sourceSat(fma((r0).xxxx,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy));r0.x=nativeValue11.x;
vec4 nativeValue12=sourceSat((C_cb0[10]).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((v0).xxxy,(C_cb0[11]).xxxy,(C_cb0[11]).zzzw);r0.zw=nativeValue13.zw;
vec4 nativeValue14=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue14.zw;
vec4 nativeValue15=((r0).zzzw)+(-((C_cb0[13]).xxxy));r0.zw=nativeValue15.zw;
vec4 nativeValue16=fma((r0).zzzw,(C_cb0[12]).xxxx,(v0).xxxy);r0.zw=nativeValue16.zw;
vec4 nativeValue17=fma((r0).zzzw,(C_cb0[14]).xxxy,(C_cb0[14]).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=texture(C_t2_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue18.z;
vec4 nativeValue19=sourceSat(fma((r0).zzzz,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=sourceSat((C_cb0[16]).yyyy);r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).xxxx,(r0).yyyy,(r0).zzzz);r0.x=nativeValue23.x;
vec4 nativeValue24=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[18]).xxxx))*0xffffffffu);r0.y=nativeValue25.y;
if(floatBitsToUint((r0).yyyy).x!=0u){
vec4 nativeValue26=dFdxCoarse((v0).xxyx);r0.yz=nativeValue26.yz;
vec4 nativeValue27=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue27.y;
vec4 nativeValue28=dFdyCoarse((v0).xxxy);r0.zw=nativeValue28.zw;
vec4 nativeValue29=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue29.z;
vec4 nativeValue30=sqrt((r0).yyzy);r0.yz=nativeValue30.yz;
vec4 nativeValue31=sourceMax((r0).zzzz,(r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=log2((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=floor((r0).yyyy);r0.z=nativeValue34.z;
vec4 nativeValue35=exp2((r0).zzzz);r0.z=nativeValue35.z;
vec4 nativeValue36=ceil((r0).yyyy);r0.w=nativeValue36.w;
vec4 nativeValue37=exp2((r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).zzzz)*((v0).xyxx);r1.xy=nativeValue38.xy;
vec4 nativeValue39=floor((r1).xyxx);r1.xy=nativeValue39.xy;
vec4 nativeValue40=vec4(dot(((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r0.z=nativeValue40.z;
vec4 nativeAngle41=(r0).zzzz;
vec4 nativeValue41=sin(nativeAngle41);r0.z=nativeValue41.z;

vec4 nativeValue43=((r0).zzzz)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.z=nativeValue43.z;
vec4 nativeValue44=fma((r1).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r1).xxxx);r1.x=nativeValue44.x;
vec4 nativeAngle45=(r1).xxxx;
vec4 nativeValue45=sin(nativeAngle45);r1.x=nativeValue45.x;

vec4 nativeValue47=(abs((r1).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.x=nativeValue47.x;
vec4 nativeValue48=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).wwww)*((v0).xyxx);r1.xy=nativeValue49.xy;
vec4 nativeValue50=floor((r1).xyxx);r1.xy=nativeValue50.xy;
vec4 nativeValue51=vec4(dot(((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r0.w=nativeValue51.w;
vec4 nativeAngle52=(r0).wwww;
vec4 nativeValue52=sin(nativeAngle52);r0.w=nativeValue52.w;

vec4 nativeValue54=((r0).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.w=nativeValue54.w;
vec4 nativeValue55=fma((r1).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r1).xxxx);r1.x=nativeValue55.x;
vec4 nativeAngle56=(r1).xxxx;
vec4 nativeValue56=sin(nativeAngle56);r1.x=nativeValue56.x;

vec4 nativeValue58=(abs((r1).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.x=nativeValue58.x;
vec4 nativeValue59=((r0).wwww)*((r1).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=fract((r0).yyzw);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=(-((r0).zzzz))+((r0).wwww);r0.w=nativeValue61.w;
vec4 nativeValue62=fma((r0).yyyy,(r0).wwww,(r0).zzzz);r0.z=nativeValue62.z;
vec4 nativeValue63=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue63.w;
vec4 nativeValue64=sourceMin((r0).wwww,(r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue65.w;
vec4 nativeValue66=((r0).yyyy)+((r0).yyyy);r1.x=nativeValue66.x;
vec4 nativeValue67=(-((r0).yyyz))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)));r1.yw=nativeValue67.yw;
vec4 nativeValue68=((r1).yyyw)*((r1).xxxw);r1.xw=nativeValue68.xw;
vec4 nativeValue69=((r0).wwww)/((r1).xxxx);r0.w=nativeValue69.w;
vec4 nativeValue70=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).zzzz);r1.z=nativeValue70.z;
vec4 nativeValue71=((r1).wwzw)/((r1).xxyx);r1.xz=nativeValue71.xz;
vec4 nativeValue72=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue72.x;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan((r0).zzzz,(r1).yyyy))*0xffffffffu);r1.y=nativeValue73.y;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan((r0).zzzz,(r0).yyyy))*0xffffffffu);r0.y=nativeValue74.y;
vec4 nativeValue75=mix((r1).zzzz,(r0).wwww,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.y=nativeValue75.y;
vec4 nativeValue76=mix((r1).xxxx,(r0).yyyy,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.y=nativeValue76.y;
vec4 nativeValue77=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[17]).xxxx))*0xffffffffu);r0.z=nativeValue77.z;
vec4 nativeValue78=((C_cb0[17]).xxxx)+((C_cb0[17]).xxxx);r0.w=nativeValue78.w;
vec4 nativeValue79=fma((r0).yyyy,-((r0).wwww),(r0).wwww);r0.w=nativeValue79.w;
vec4 nativeValue80=fma((C_cb0[17]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r1.x=nativeValue80.x;
vec4 nativeValue81=fma((r0).yyyy,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue81.y;
vec4 nativeValue82=mix((r0).yyyy,(r0).wwww,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.y=nativeValue82.y;
}else{
vec4 nativeValue83=(C_cb0[17]).xxxx;r0.y=nativeValue83.y;
}
vec4 nativeValue84=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue84.x;
vec4 nativeValue85=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue85.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.xyzw=nativeValue86.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xy=(Native_TEXCOORD0).xy;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
