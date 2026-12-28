#version 430
uniform vec4 C_cb0[116];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v8).xyxx,(v8).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(v14).yyyy,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue4.xy;
vec4 nativeValue5=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue7.x;
vec4 nativeValue8=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+((v10).zzzz);r0.y=nativeValue9.y;
vec4 nativeValue10=sourceSat(fma((v10).yyyy,abs((r0).yyyy),(v10).xxxx));r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=fma((v0).xxyx,(v6).xxyx,(v6).zzwz);r0.yz=nativeValue12.yz;
vec4 nativeValue13=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue15.zw;
vec4 nativeValue16=((v15).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue16.xy;
vec4 nativeValue17=((r2).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue17.yz;
vec4 nativeValue18=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue18.xy;
vec4 nativeValue19=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue19.y;
vec4 nativeValue20=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue20.y;
vec4 nativeValue21=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=fma(-((r0).xxxx),(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue27.x;
vec4 nativeValue28=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue28.x;
vec4 nativeValue29=log2((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=((r0).xxxx)*((C_cb0[106]).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=exp2((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue32.x;
vec4 nativeValue33=fma((r0).xxxx,uintBitsToFloat(uvec4(0x404e37e3u,0x3fffbe77u,0x40d9999au,0x00000000u)),(C_cb0[107]).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=log2((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)*((C_cb0[109]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=exp2((r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=(-((r0).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue44.xy;
vec4 nativeValue45=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue47.x;
vec4 nativeValue48=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue48.x;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue49.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue50=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue52.z;
vec4 nativeValue53=sourceSat(fma((r0).yyyy,(C_cb0[115]).xxxx,(C_cb0[115]).yyyy));r0.y=nativeValue53.y;
vec4 nativeValue54=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue54.z;
vec4 nativeValue55=sqrt((r0).zzzz);r2.z=nativeValue55.z;
vec4 nativeValue56=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue56.z;
vec4 nativeValue57=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r0).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r1).xyzx)*((r3).wwww);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r1).xyzx,uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x00000000u)),(r3).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r0).yyyy,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r2).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=fma((r2).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=(r0).xxxx;o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD15;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD14;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD15).w;v2.xyz=(Native_TEXCOORD2).xyz;v6.xyzw=(Native_TEXCOORD6).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v14.xyzw=(Native_TEXCOORD14).xyzw;v15.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
