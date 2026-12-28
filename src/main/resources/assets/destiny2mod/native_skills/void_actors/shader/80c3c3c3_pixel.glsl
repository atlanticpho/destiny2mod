#version 430
uniform vec4 C_cb0[113];
uniform vec4 C_cb12[13];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=fract((r0).zzzz);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue14.x;
vec4 nativeValue15=sqrt((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue16.x;
vec4 nativeValue17=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue17.x;
vec4 nativeValue18=fma((r1).xxyx,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r0.yz=nativeValue18.yz;
vec4 nativeValue19=texture(C_t2_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue19.yz;
vec4 nativeValue20=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue20.yz;
vec4 nativeValue21=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).xxxx)+(-((C_cb0[102]).xxxx));r0.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fa00000u,0xc0a00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue23.xy;
vec4 nativeValue24=sourceSat(sourceMin((r1).yyyy,(r1).xxxx));r0.x=nativeValue24.x;
vec4 nativeValue25=((r0).wwww)*((r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).yyzy,(r0).wwww,(v0).xxyx);r0.yz=nativeValue27.yz;
vec4 nativeValue28=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue28.yz;
vec4 nativeValue29=(-(abs((r0).zzzz)))+(abs((r0).yyyy));r0.w=nativeValue29.w;
vec4 nativeValue30=(abs((r0).zzzz))+(abs((r0).yyyy));r1.x=nativeValue30.x;
vec4 nativeValue31=((r0).wwww)/((r1).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yzyy))*0xffffffffu);r1.xy=nativeValue33.xy;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r0).yyyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue34.zw;
vec4 nativeValue35=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue35.xy;
vec4 nativeValue36=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue36.xy;
vec4 nativeValue37=fma((r0).wwww,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)*((r1).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue39.w;
vec4 nativeValue40=fract((r0).wwww);r1.x=nativeValue40.x;
vec4 nativeValue41=vec4(dot((abs((r0).yzyy)).xy,(abs((r0).yzyy)).xy));r1.y=nativeValue41.y;
vec4 nativeValue42=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue42.y;
vec4 nativeValue43=sqrt((r0).yyyy);r0.y=nativeValue43.y;
vec4 nativeValue44=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue44.y;
vec4 nativeValue45=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)+(-((C_cb0[102]).xxxx));r0.y=nativeValue46.y;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3fa00000u,0xc0a00000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue47.yz;
vec4 nativeValue48=sourceSat(sourceMin((r0).zzzz,(r0).yyyy));r0.y=nativeValue48.y;
vec4 nativeValue49=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.y=nativeValue49.y;
vec4 nativeValue50=fma((r1).xxxy,(v4).xxxy,(v4).zzzw);r0.zw=nativeValue50.zw;
vec4 nativeValue51=texture(C_t3_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue51.z;
vec4 nativeValue52=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue53.z;
vec4 nativeValue54=log2((r0).zzzz);r0.z=nativeValue54.z;
vec4 nativeValue55=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=exp2((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=((v7).xxyx)*((C_cb12[12]).zzwz);r0.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).yyzy)*((C_cb12[12]).xxyx);r0.yz=nativeValue59.yz;
vec4 nativeValue60=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue60.xy;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue61.zw;
vec4 nativeValue62=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r0.y=nativeValue62.y;
vec4 nativeValue63=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.y=nativeValue64.y;
vec4 nativeValue65=fma(-((r0).xxxx),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue65.x;
vec4 nativeValue66=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue66.x;
vec4 nativeValue67=log2((r0).xxxx);r0.x=nativeValue67.x;
vec4 nativeValue68=((r0).xxxx)*((C_cb0[112]).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=exp2((r0).xxxx);r0.x=nativeValue69.x;
vec4 nativeValue70=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue70.x;
vec4 nativeValue71=sourceSat(((r0).xxxx)*((v6).yyyy));r0.x=nativeValue71.x;
vec4 nativeValue72=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue72.y;
vec4 nativeValue73=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue73.x;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue74.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue75=texture(C_t1_s1,((v0).xyxx).xy).zxyw;r0.yz=nativeValue75.yz;
vec4 nativeValue76=((r0).yzyz)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r1.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r1).xyzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r1.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=sourceMax((r1).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((r1).xyzw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r0).xxxx)*((r1).xyzw);r0.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue81.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xy=(Native_TEXCOORD6).xy;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
