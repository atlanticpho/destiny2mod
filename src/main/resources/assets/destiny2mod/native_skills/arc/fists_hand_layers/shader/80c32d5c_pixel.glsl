#version 430
uniform vec4 C_cb0[115];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=texture(C_t2_s2,((v0).xyxx).xy).xyzw;r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).yyyx)+((v3).yyyz);r0.zw=nativeValue3.zw;
vec4 nativeValue4=roundEven((r0).zwzz);r1.xy=nativeValue4.xy;
vec4 nativeValue5=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue5.zw;
vec4 nativeValue6=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue6.xy;
vec4 nativeValue7=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue9.zw;
vec4 nativeValue10=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue10.xy;
vec4 nativeValue11=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceMax((v4).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue12.w;
vec4 nativeValue13=log2((r0).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue14.w;
vec4 nativeValue15=exp2((r0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue17.w;
vec4 nativeValue18=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=(v4).xxxx;r1.y=nativeValue21.y;
vec4 nativeValue22=(v3).wwww;r1.x=nativeValue22.x;
vec4 nativeValue23=((r1).xyxx)+((v0).yxyy);r1.xy=nativeValue23.xy;
vec4 nativeValue24=roundEven((r1).xxxy);r1.zw=nativeValue24.zw;
vec4 nativeValue25=(-((r1).zwzz))+((r1).xyxx);r1.xy=nativeValue25.xy;
vec4 nativeValue26=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r1.zw=nativeValue26.zw;
vec4 nativeValue27=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue27.xy;
vec4 nativeValue28=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r1.zw=nativeValue28.zw;
vec4 nativeValue29=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue29.xy;
vec4 nativeValue30=fma((r1).xyxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r1.xy=nativeValue30.xy;
vec4 nativeValue31=((v4).zzzz)*((C_cb0[114]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=floor((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((C_cb0[111]).xxxy);r1.zw=nativeValue33.zw;
vec4 nativeValue34=fma((r1).xyxx,(C_cb0[110]).xyxx,(r1).zwzz);r1.xy=nativeValue34.xy;
vec4 nativeValue35=texture(C_t1_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue35.w;
vec4 nativeValue36=log2((r0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue37.w;
vec4 nativeValue38=exp2((r0).wwww);r0.w=nativeValue38.w;
vec4 nativeValue39=sourceSat(((r0).wwww)*((v5).yyyy));r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=sourceSat(((r0).wwww)*((v0).zzzz));r0.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue44.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue45=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue45.x;
vec4 nativeValue46=sqrt((r1).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue47.x;
vec4 nativeValue48=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=sqrt((r1).xxxx);r1.z=nativeValue49.z;
vec4 nativeValue50=((v6).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue50.xy;
vec4 nativeValue51=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue51.z;
vec4 nativeValue52=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue52.w;
vec4 nativeValue53=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue53.xy;
vec4 nativeValue54=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue54.xy;
vec4 nativeValue55=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue55.x;
vec4 nativeValue56=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=((r0).wwww)*((r1).xxxx);r0.w=nativeValue57.w;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue58.zw;
vec4 nativeValue59=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue59.x;
vec4 nativeValue60=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue60.x;
vec4 nativeValue61=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue62.x;
vec4 nativeValue63=((v5).xxxx)+((v5).xxxx);r1.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(((r1).xxxx)/((r1).yyyy));r1.x=nativeValue64.x;
vec4 nativeValue65=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue65.x;
vec4 nativeValue66=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue66.x;
vec4 nativeValue67=((r0).wwww)*((r1).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=(v5).zzzz;r1.x=nativeValue68.x;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue69.z;
vec4 nativeValue70=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue70.xyz;
vec4 nativeValue71=(C_cb13[1]).wwww;r1.x=nativeValue71.x;
vec4 nativeValue72=(v5).zzzz;r1.z=nativeValue72.z;
vec4 nativeValue73=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r0).xyzx)*((C_cb13[1]).xxwx);r0.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r0).xyxx)*((C_cb8[7]).xyxx);r0.xy=nativeValue75.xy;
vec4 nativeValue76=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue76.z;
vec4 nativeValue77=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue77.z;
vec4 nativeValue78=((r0).xyxx)*(uintBitsToFloat(uvec4(0x3dbbcba3u,0x3e9cde1au,0x00000000u,0x00000000u)));r1.xy=nativeValue78.xy;
vec4 nativeValue79=((r0).wwww)*((r1).xyzx);o0.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue80.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
