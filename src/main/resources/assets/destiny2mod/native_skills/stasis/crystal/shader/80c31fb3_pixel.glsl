#version 430
uniform vec4 C_cb0[126];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r1.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r0.w=nativeValue6.w;
vec4 nativeValue7=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40808399u,0x40808399u,0x40808399u,0x40808399u)));r0.x=nativeValue10.x;
vec4 nativeValue11=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=fma((v0).yyyy,(C_cb0[13]).xxxx,(v0).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)+((C_cb0[13]).yyyy);r1.x=nativeValue15.x;
vec4 nativeValue16=(v0).yyyy;r1.y=nativeValue16.y;
vec4 nativeValue17=fma((r1).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue17.yz;
vec4 nativeValue18=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f8f5c29u,0x3f8f5c29u,0x3f8f5c29u,0x3f8f5c29u)),uintBitsToFloat(uvec4(0xbdf5c28fu,0xbdf5c28fu,0xbdf5c28fu,0xbdf5c28fu)));r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).wwww)*((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue21.x;
vec4 nativeValue22=(-((C_cb0[105]).xxxx))+((C_cb0[106]).xxxx);r0.y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue23.zw;
vec4 nativeValue24=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue24.xy;
vec4 nativeValue25=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue25.zw;
vec4 nativeValue26=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue26.xy;
vec4 nativeValue27=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue28.z;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue30.z;
vec4 nativeValue31=sourceSat((-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r0.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u))));r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).wwww)+((r0).wwww);r1.x=nativeValue33.x;
vec4 nativeValue34=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue34.x;
vec4 nativeValue35=fma((r1).xxxx,(r0).yyyy,(C_cb0[105]).xxxx);r0.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((r0).wwww,(C_cb0[108]).xxxx))*0xffffffffu);r1.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).xxxx)));r0.y=nativeValue37.y;
vec4 nativeValue38=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.x=nativeValue38.x;
vec4 nativeValue39=((r1).xxxx)+((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=((C_cb0[105]).xxxx)+(-((C_cb0[106]).xxxx));r1.y=nativeValue41.y;
vec4 nativeValue42=fma((r1).xxxx,(r1).yyyy,(C_cb0[106]).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,(C_cb0[108]).xxxx))*0xffffffffu);r1.y=nativeValue43.y;
vec4 nativeValue44=((r0).wwww)*((C_cb0[112]).xxxx);r0.w=nativeValue44.w;
vec4 nativeValue45=mix((r0).yyyy,(r1).xxxx,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue47.y;
vec4 nativeValue48=fma((r0).yyyy,(C_cb0[113]).xxxx,(r0).wwww);r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue49.y;
vec4 nativeValue50=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue50.x;
vec4 nativeValue51=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue51.x;
vec4 nativeValue52=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue52.y;
vec4 nativeValue53=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue54.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue55=(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)))+((C_cb0[12]).xxyz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue61.x;
vec4 nativeValue62=sqrt((r1).xxxx);r1.x=nativeValue62.x;
vec4 nativeValue63=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(fma((r1).xxxx,(C_cb0[125]).xxxx,(C_cb0[125]).yyyy));r1.x=nativeValue64.x;
vec4 nativeValue65=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue65.y;
vec4 nativeValue66=sqrt((r1).yyyy);r2.z=nativeValue66.z;
vec4 nativeValue67=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue67.y;
vec4 nativeValue68=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r0).yyzw)*((r3).wwww);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x41a00000u,0x41a00000u,0x41a00000u)),(r3).xxyz);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue80.xyz;
vec4 nativeValue81=(r0).xxxx;o0.w=nativeValue81.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
