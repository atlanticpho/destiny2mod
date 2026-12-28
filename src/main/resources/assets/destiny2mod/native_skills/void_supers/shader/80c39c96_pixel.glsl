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
vec4 r0,r1,r2,r3;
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
vec4 nativeValue32=sourceSat(fma((r0).wwww,(v4).yyyy,(v4).xxxx));r1.x=nativeValue32.x;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e99999au,0xbf4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f4ccccdu,0x00000000u)));r1.yz=nativeValue33.yz;
vec4 nativeValue34=((r0).xyzx)*((r1).xxxx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=sourceSat(((r1).xxxx)*((v0).zzzz));r0.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue38.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue39=((r1).yyyy)*((v3).wwww);r1.x=nativeValue39.x;
vec4 nativeValue40=fma((r1).zzzz,(v3).wwww,(v0).wwww);r1.y=nativeValue40.y;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue41.zw;
vec4 nativeValue42=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue42.xy;
vec4 nativeValue43=((r3).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue43.zw;
vec4 nativeValue44=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue44.xy;
vec4 nativeValue45=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r1.z=nativeValue45.z;
vec4 nativeValue46=fma((r1).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.z=nativeValue46.z;
vec4 nativeValue47=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue47.z;
vec4 nativeValue48=(-((r1).yyyy))+((r1).zzzz);r1.y=nativeValue48.y;
vec4 nativeValue49=sourceSat(((r1).yyyy)/((r1).xxxx));r1.x=nativeValue49.x;
vec4 nativeValue50=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue51.x;
vec4 nativeValue52=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue52.y;
vec4 nativeValue53=sqrt((r1).yyyy);r1.y=nativeValue53.y;
vec4 nativeValue54=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue54.y;
vec4 nativeValue55=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue55.y;
vec4 nativeValue56=sqrt((r1).yyyy);r3.z=nativeValue56.z;
vec4 nativeValue57=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue57.y;
vec4 nativeValue58=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue58.z;
vec4 nativeValue59=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue59.z;
vec4 nativeValue60=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue60.y;
vec4 nativeValue61=((r0).wwww)*((r1).yyyy);r0.w=nativeValue61.w;
vec4 nativeValue62=((r1).xxxx)*((r0).wwww);r0.w=nativeValue62.w;
vec4 nativeValue63=(v4).zzzz;r1.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue64.z;
vec4 nativeValue65=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue65.xyz;
vec4 nativeValue66=(C_cb13[1]).wwww;r1.x=nativeValue66.x;
vec4 nativeValue67=(v4).zzzz;r1.z=nativeValue67.z;
vec4 nativeValue68=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r0).xyzx)*((C_cb13[1]).xxwx);r0.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r0).xyxx)*((C_cb8[7]).xyxx);r0.xy=nativeValue70.xy;
vec4 nativeValue71=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue71.z;
vec4 nativeValue72=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue72.z;
vec4 nativeValue73=((r0).xyxx)*(uintBitsToFloat(uvec4(0x3e1d5172u,0x3e179421u,0x00000000u,0x00000000u)));r1.xy=nativeValue73.xy;
vec4 nativeValue74=((r0).wwww)*((r1).xyzx);o0.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue75.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
