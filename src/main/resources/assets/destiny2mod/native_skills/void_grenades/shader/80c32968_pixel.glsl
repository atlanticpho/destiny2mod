#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s3;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t4_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s4;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v10).yyyy,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(-((v10).yyyy));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=((v10).wwww)*((C_cb0[118]).xxxx);r0.z=nativeValue5.z;
vec4 nativeValue6=floor((r0).zzzz);r0.z=nativeValue6.z;
vec4 nativeValue7=((r0).zzzz)*((C_cb0[115]).xxxy);r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma((r0).xyxx,(C_cb0[114]).xyxx,(r0).zwzz);r0.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue9.x;
vec4 nativeValue10=log2((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue11.x;
vec4 nativeValue12=exp2((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=texture(C_t4_s3,((v0).xyxx).xy).yxzw;r0.y=nativeValue13.y;
vec4 nativeValue14=log2((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue15.y;
vec4 nativeValue16=exp2((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(fma((r0).xxxx,(v11).wwww,(v11).zzzz));r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf400000u,0x00000000u,0xbe19999au,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3e19999au,0x00000000u)));r0.xz=nativeValue19.xz;
vec4 nativeValue20=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue20.w;
vec4 nativeValue21=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue22.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue23=((r0).xxxx)*((v11).yyyy);r0.x=nativeValue23.x;
vec4 nativeValue24=fma((r0).zzzz,(v11).yyyy,(v0).wwww);r0.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue25.zw;
vec4 nativeValue26=((v12).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue26.xy;
vec4 nativeValue27=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue27.xy;
vec4 nativeValue28=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue28.xy;
vec4 nativeValue29=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue32.z;
vec4 nativeValue33=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue33.x;
vec4 nativeValue34=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue34.y;
vec4 nativeValue35=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.xz=nativeValue35.xz;
vec4 nativeValue36=texture(C_t0_s3,((r0).xzxx).xy).xyzw;r1.x=nativeValue36.x;
vec4 nativeValue37=texture(C_t1_s4,((r1).xyxx).xy).xwyz;r0.xzw=nativeValue37.xzw;
vec4 nativeValue38=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue38.x;
vec4 nativeValue39=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue39.y;
vec4 nativeValue40=sourceMax((v11).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue40.x;
vec4 nativeValue41=log2((r1).xxxx);r1.x=nativeValue41.x;
vec4 nativeValue42=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue42.x;
vec4 nativeValue43=exp2((r1).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxzw)+(-((r1).xxxx));r0.xzw=nativeValue44.xzw;
vec4 nativeValue45=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue45.x;
vec4 nativeValue46=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxzw)/((r1).xxxx);r0.xzw=nativeValue47.xzw;
vec4 nativeValue48=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue48.xzw;
vec4 nativeValue49=((r0).xxzw)*((v1).wwww);r0.xzw=nativeValue49.xzw;
vec4 nativeValue50=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue50.xzw;
vec4 nativeValue51=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue51.xzw;
vec4 nativeValue52=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue52.xzw;
vec4 nativeValue53=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue53.x;
vec4 nativeValue54=sqrt((r1).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue55.y;
vec4 nativeValue56=sourceSat(fma((r1).xxxx,(C_cb0[112]).xxxx,(C_cb0[112]).yyyy));r1.x=nativeValue56.x;
vec4 nativeValue57=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=sqrt((r1).yyyy);r2.z=nativeValue58.z;
vec4 nativeValue59=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue59.y;
vec4 nativeValue60=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r0).xxzw)*((r3).wwww);r0.xzw=nativeValue63.xzw;
vec4 nativeValue64=fma((r0).xxzw,uintBitsToFloat(uvec4(0x3d876af9u,0x00000000u,0x3d827a63u,0x3edc5c79u)),(r3).xxyz);r0.xzw=nativeValue64.xzw;
vec4 nativeValue65=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue71.xzw;
vec4 nativeValue72=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue72.xyz;
vec4 nativeValue73=(r0).yyyy;o0.w=nativeValue73.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD12;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD11;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD12).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v12.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0);
// MC daylight output for the overlapping Phantom Surge smoke passes.
// State 8 composites premultiplied RGB. Compress highlights per unit
// of coverage without changing the opacity, hue or low-energy strands.
float peak=max(o0.r,max(o0.g,o0.b));
float opacity=clamp(o0.a,0.0,1.0);
float knee=0.42*opacity;
if(peak>knee){
    float room=0.36*opacity;
    float excess=peak-knee;
    o0.rgb*=(knee+room*(excess/(room+excess)))/peak;
}
Native_SV_TARGET0.xyzw=o0.xyzw;}
