#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb12[13];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=(v4).xxxx;r0.y=nativeValue0.y;
vec4 nativeValue1=(v3).wwww;r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xyxx)+((v0).yxyy);r0.xy=nativeValue2.xy;
vec4 nativeValue3=roundEven((r0).xxxy);r0.zw=nativeValue3.zw;
vec4 nativeValue4=(-((r0).zwzz))+((r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r0.zw=nativeValue7.zw;
vec4 nativeValue8=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue9.xy;
vec4 nativeValue10=texture(C_t1_s1,((r0).xyxx).xy).zwxy;r0.zw=nativeValue10.zw;
vec4 nativeValue11=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue11.xy;
vec4 nativeValue12=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue12.xy;
vec4 nativeValue13=((C_cb0[11]).wwww)*((C_cb0[118]).xxxx);r0.z=nativeValue13.z;
vec4 nativeValue14=floor((r0).zzzz);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*((C_cb0[115]).xxxy);r0.zw=nativeValue15.zw;
vec4 nativeValue16=fma((r0).xyxx,(C_cb0[114]).xyxx,(r0).zwzz);r0.xy=nativeValue16.xy;
vec4 nativeValue17=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue17.x;
vec4 nativeValue18=log2((r0).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue19.x;
vec4 nativeValue20=exp2((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(((r0).xxxx)*((v4).wwww));r0.y=nativeValue21.y;
vec4 nativeValue22=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e99999au,0x00000000u,0xbf4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f4ccccdu,0x00000000u)));r0.xz=nativeValue22.xz;
vec4 nativeValue23=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue23.w;
vec4 nativeValue24=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue25.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue26=fma((r0).zzzz,(v4).zzzz,(v0).wwww);r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).xxxx)*((v4).zzzz);r0.x=nativeValue27.x;
vec4 nativeValue28=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue28.xy;
vec4 nativeValue29=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue29.xy;
vec4 nativeValue30=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue31.zw;
vec4 nativeValue32=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xzwy;r0.w=nativeValue32.w;
vec4 nativeValue33=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue33.z;
vec4 nativeValue34=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue34.x;
vec4 nativeValue35=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue37.x;
vec4 nativeValue38=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue38.yz;
vec4 nativeValue39=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)*((r0).wwww);r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)*(uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r0.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).yyzy,(r0).wwww,(v0).xxyx);r0.yz=nativeValue42.yz;
vec4 nativeValue43=((r0).zyzz)+((v3).yzyy);r1.xy=nativeValue43.xy;
vec4 nativeValue44=roundEven((r1).xxxy);r1.zw=nativeValue44.zw;
vec4 nativeValue45=(-((r1).zwzz))+((r1).xyxx);r1.xy=nativeValue45.xy;
vec4 nativeValue46=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r1.zw=nativeValue46.zw;
vec4 nativeValue47=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue47.xy;
vec4 nativeValue48=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r1.zw=nativeValue48.zw;
vec4 nativeValue49=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue49.xy;
vec4 nativeValue50=fma((r1).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r0).yyzy);r0.yz=nativeValue50.yz;
vec4 nativeValue51=texture(C_t1_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue51.yz;
vec4 nativeValue52=((r0).yzyz)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r1.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r1).xyzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r1.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=sourceMax((r1).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r1).xyzw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r1).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r1.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r0).xxxx)*((r1).xyzw);r0.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue58.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
