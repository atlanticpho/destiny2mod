#version 430
uniform vec4 C_cb0[114];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).yxyy,(v5).yxyy,(v5).wzww);r0.xy=nativeValue0.xy;
vec4 nativeValue1=roundEven((r0).xxxy);r0.zw=nativeValue1.zw;
vec4 nativeValue2=(-((r0).zwzz))+((r0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r0.zw=nativeValue3.zw;
vec4 nativeValue4=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=fma((r0).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r0).yyyx,(v4).yyyx,(v4).wwwz);r0.zw=nativeValue8.zw;
vec4 nativeValue9=roundEven((r0).zwzz);r1.xy=nativeValue9.xy;
vec4 nativeValue10=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue10.zw;
vec4 nativeValue11=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue11.xy;
vec4 nativeValue12=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue12.zw;
vec4 nativeValue13=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue13.xy;
vec4 nativeValue14=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma((r0).zwzz,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue15.xy;
vec4 nativeValue16=fma((r0).xxyx,(v3).xxyx,(v3).zzwz);r0.xz=nativeValue16.xz;
vec4 nativeValue17=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue17.y;
vec4 nativeValue18=fma(abs((r0).yyyy),uintBitsToFloat(uvec4(0xc2055556u,0xc2055556u,0xc2055556u,0xc2055556u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue18.y;
vec4 nativeValue19=texture(C_t0_s1,((r0).xzxx).xy).xyzw;r0.x=nativeValue19.x;
vec4 nativeValue20=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue20.x;
vec4 nativeValue21=log2((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)*((C_cb0[108]).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=exp2((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue24.x;
vec4 nativeValue25=fma((r0).xxxx,(C_cb0[109]).xxxx,(C_cb0[110]).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=((r0).xxxx)*((v7).zzzz);r0.x=nativeValue26.x;
vec4 nativeValue27=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue27.x;
vec4 nativeValue28=((v0).xxxx)+((v6).zzzz);r0.y=nativeValue28.y;
vec4 nativeValue29=sourceSat(fma((v6).yyyy,abs((r0).yyyy),(v6).xxxx));r0.y=nativeValue29.y;
vec4 nativeValue30=log2((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((C_cb0[113]).xxxx);r0.y=nativeValue31.y;
vec4 nativeValue32=exp2((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=((v0).yyyx)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue33.zw;
vec4 nativeValue34=fma(abs((r0).zzzw),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc02aaaacu,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3fa66666u,0x3f800000u)));r0.zw=nativeValue34.zw;
vec4 nativeValue35=sourceSat((r0).zzzz);r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue36.y;
vec4 nativeValue37=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue37.z;
vec4 nativeValue38=sqrt((r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f8e38e3u,0x3f8e38e3u,0x3f8e38e3u,0x3f8e38e3u)),uintBitsToFloat(uvec4(0xbde38e2au,0xbde38e2au,0xbde38e2au,0xbde38e2au))));r0.z=nativeValue39.z;
vec4 nativeValue40=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=((v9).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue42.xy;
vec4 nativeValue43=fma((r1).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x3fa66666u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf266666u,0xbe800000u,0x00000000u)));r0.yz=nativeValue43.yz;
vec4 nativeValue44=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue44.y;
vec4 nativeValue45=sqrt((r0).yyyy);r0.y=nativeValue45.y;
vec4 nativeValue46=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue46.y;
vec4 nativeValue47=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yw=nativeValue47.yw;
vec4 nativeValue48=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).wwww)*((r0).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=sourceSat(((r0).xxxx)*((v8).yyyy));r0.x=nativeValue51.x;
vec4 nativeValue52=(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)))+((C_cb0[97]).xxyz);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).xxxx)*((r0).yzwy);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).yyzw)*((v8).zzzz);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.w=nativeValue62.w;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue63.w;
if(floatBitsToUint((r1).wwww).x!=0u)discard;
vec4 nativeValue64=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue64.w;
vec4 nativeValue65=sqrt((r1).wwww);r1.w=nativeValue65.w;
vec4 nativeValue66=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue66.w;
vec4 nativeValue67=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue67.w;
vec4 nativeValue68=sqrt((r1).wwww);r1.z=nativeValue68.z;
vec4 nativeValue69=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue69.z;
vec4 nativeValue70=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue70.w;
vec4 nativeValue71=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue71.xy;
vec4 nativeValue72=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue72.xy;
vec4 nativeValue73=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue73.x;
vec4 nativeValue74=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue74.x;
vec4 nativeValue75=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue75.x;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue76.zw;
vec4 nativeValue77=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue77.x;
vec4 nativeValue78=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue78.x;
vec4 nativeValue79=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue79.x;
vec4 nativeValue80=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue80.x;
vec4 nativeValue81=sourceSat(((r1).xxxx)+((r1).xxxx));r1.x=nativeValue81.x;
vec4 nativeValue82=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue82.x;
vec4 nativeValue83=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue83.x;
vec4 nativeValue84=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue84.x;
vec4 nativeValue85=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue86.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyz=(Native_TEXCOORD8).xyz;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
