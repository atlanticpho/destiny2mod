#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t10_load;uniform int C_t10_mipCount;uniform vec4 C_t10_outOfBounds;
vec4 sourceLoad_t10(uvec4 address){if(address.w>=uint(C_t10_mipCount))return C_t10_outOfBounds;ivec2 extent=textureSize(C_t10_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t10_outOfBounds;return texelFetch(C_t10_load,ivec2(address.xy),int(address.w));}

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
vec4 r0,r1,r2;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*(uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)));r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xyxx,(r0).zzzz,(v0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=((r0).xxxy)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r1.x=nativeValue6.x;
vec4 nativeValue7=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue7.x;
vec4 nativeValue8=((r1).xxxx)*(uintBitsToFloat(uvec4(0xc2c80000u,0xc2c80000u,0xc2c80000u,0xc2c80000u)));r1.x=nativeValue8.x;
vec4 nativeValue9=fma((r0).zwzz,(r1).xxxx,(r0).xyxx);r0.xy=nativeValue9.xy;
vec4 nativeValue10=((r0).yyyx)+((v3).xxxy);r0.zw=nativeValue10.zw;
vec4 nativeValue11=roundEven((r0).zwzz);r1.xy=nativeValue11.xy;
vec4 nativeValue12=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue12.zw;
vec4 nativeValue13=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue13.xy;
vec4 nativeValue14=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue15.xy;
vec4 nativeValue16=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue16.zw;
vec4 nativeValue17=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue17.xy;
vec4 nativeValue18=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue18.xyz;
vec4 nativeValue19=sourceMax((v3).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue19.w;
vec4 nativeValue20=log2((r0).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue21.w;
vec4 nativeValue22=exp2((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue24.w;
vec4 nativeValue25=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue27.xyz;
vec4 nativeValue28=texture(C_t1_s2,((v0).xyxx).xy).yzwx;r0.w=nativeValue28.w;
vec4 nativeValue29=log2((r0).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue30.w;
vec4 nativeValue31=exp2((r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(fma((r0).wwww,(v4).yyyy,(v4).xxxx));r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=sourceSat(((r0).wwww)*((v0).zzzz));r0.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue37.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue38=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue38.x;
vec4 nativeValue39=sqrt((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue41.x;
vec4 nativeValue42=sqrt((r1).xxxx);r1.z=nativeValue42.z;
vec4 nativeValue43=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue43.xy;
vec4 nativeValue44=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue44.z;
vec4 nativeValue45=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue45.w;
vec4 nativeValue46=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue46.xy;
vec4 nativeValue47=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue47.xy;
vec4 nativeValue48=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=((r0).wwww)*((r1).xxxx);r0.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue51.zw;
vec4 nativeValue52=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue52.x;
vec4 nativeValue53=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue55.x;
vec4 nativeValue56=((v3).wwww)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.y=nativeValue56.y;
vec4 nativeValue57=sourceSat(((r1).xxxx)/((r1).yyyy));r1.x=nativeValue57.x;
vec4 nativeValue58=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue58.x;
vec4 nativeValue59=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue59.x;
vec4 nativeValue60=((r0).wwww)*((r1).xxxx);r0.w=nativeValue60.w;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue61.x;
vec4 nativeValue62=(v4).zzzz;r1.yz=nativeValue62.yz;
vec4 nativeValue63=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=(v4).zzzz;r1.x=nativeValue64.x;
vec4 nativeValue65=(C_cb13[1]).wwww;r1.yz=nativeValue65.yz;
vec4 nativeValue66=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).xyzx)*((C_cb13[1]).wxxw);r0.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r0).xxxx)*((C_cb13[1]).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).yyzy)*((C_cb8[7]).yyzy);r0.yz=nativeValue69.yz;
vec4 nativeValue70=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r1.yz=nativeValue70.yz;
vec4 nativeValue71=((r0).xxxx)*((C_cb8[7]).xxxx);r1.x=nativeValue71.x;
vec4 nativeValue72=((r0).wwww)*((r1).xyzx);o0.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue73.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
