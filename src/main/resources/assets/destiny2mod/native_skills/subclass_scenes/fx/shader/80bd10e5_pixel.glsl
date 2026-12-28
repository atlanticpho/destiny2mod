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
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue1.x;
vec4 nativeValue2=sqrt((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue3.x;
vec4 nativeValue4=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*((C_cb0[118]).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*((C_cb0[119]).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue9.yz;
vec4 nativeValue10=texture(C_t0_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue10.yz;
vec4 nativeValue11=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue11.yz;
vec4 nativeValue12=fma((r0).yyzy,(C_cb0[110]).xxxx,(v0).xxyx);r0.yz=nativeValue12.yz;
vec4 nativeValue13=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue13.yz;
vec4 nativeValue14=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue14.y;
vec4 nativeValue15=sqrt((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue16.y;
vec4 nativeValue17=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue17.y;
vec4 nativeValue18=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue18.z;
vec4 nativeValue19=sqrt((r0).zzzz);r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0xbd5794a7u,0xbd5794a7u,0xbd5794a7u,0xbd5794a7u)),uintBitsToFloat(uvec4(0x3f86bca5u,0x3f86bca5u,0x3f86bca5u,0x3f86bca5u))));r0.z=nativeValue20.z;
vec4 nativeValue21=fma((v0).xyxx,(C_cb0[15]).xyxx,(C_cb0[15]).zwzz);r1.xy=nativeValue21.xy;
vec4 nativeValue22=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue22.xy;
vec4 nativeValue23=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue23.xy;
vec4 nativeValue24=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue24.xy;
vec4 nativeValue25=fma((r2).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x428c0000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.zw=nativeValue25.zw;
vec4 nativeValue26=fma((r1).xyxx,(C_cb0[100]).xxxx,(r1).zwzz);r1.xy=nativeValue26.xy;
vec4 nativeValue27=fma((r1).yyyy,(C_cb0[14]).yyyy,(C_cb0[14]).wwww);r0.w=nativeValue27.w;
vec4 nativeValue28=roundEven((r0).wwww);r1.y=nativeValue28.y;
vec4 nativeValue29=((r0).wwww)+(-((r1).yyyy));r0.w=nativeValue29.w;
vec4 nativeValue30=fma(abs((r0).wwww),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r1.y=nativeValue30.y;
vec4 nativeValue31=((r0).wwww)*((r1).yyyy);r0.w=nativeValue31.w;
vec4 nativeValue32=fma(abs((r0).wwww),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r1.y=nativeValue32.y;
vec4 nativeValue33=((r0).wwww)*((r1).yyyy);r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),(r1).xxxx);r0.w=nativeValue34.w;
vec4 nativeValue35=fma((r0).wwww,(C_cb0[13]).xxxx,(C_cb0[13]).zzzz);r0.w=nativeValue35.w;
vec4 nativeValue36=fract((r0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.w=nativeValue37.w;
vec4 nativeValue38=fma(abs((r0).wwww),uintBitsToFloat(uvec4(0xbfd55558u,0xc1200000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue38.xy;
vec4 nativeValue39=sourceMax((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue39.w;
vec4 nativeValue40=fma((r1).xxxx,(C_cb0[107]).xxxx,(r0).wwww);r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).zzzz)*((r0).wwww);r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue42.y;
vec4 nativeValue43=fma((r0).yyyy,(C_cb0[120]).xxxx,(r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(((r0).xxxx)*((v1).wwww));r0.y=nativeValue44.y;
vec4 nativeValue45=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3de61c78u,0x3de61c78u,0x3de61c78u,0x3de61c78u)),uintBitsToFloat(uvec4(0x3f0a1145u,0x3f0a1145u,0x3f0a1145u,0x3f0a1145u)));r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue47.y;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue48.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue49=(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)))+((C_cb0[97]).xyzx);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue50.xyz;
vec4 nativeValue51=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue55.z;
vec4 nativeValue56=sqrt((r0).zzzz);r0.z=nativeValue56.z;
vec4 nativeValue57=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(fma((r0).zzzz,(C_cb0[125]).xxxx,(C_cb0[125]).yyyy));r0.z=nativeValue58.z;
vec4 nativeValue59=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue59.w;
vec4 nativeValue60=sqrt((r0).wwww);r2.z=nativeValue60.z;
vec4 nativeValue61=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue61.w;
vec4 nativeValue62=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r0).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r1).xyzx)*((r3).wwww);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r3).xyzx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r2).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue69.xy;
vec4 nativeValue70=intBitsToFloat(sourceFtoi((r2).xyxx));r2.xy=nativeValue70.xy;
vec4 nativeValue71=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r3).xyzx)*((C_cb8[5]).xyzx);r3.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r3).wwww,(C_cb8[6]).xyzx,(r3).xyzx);r3.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r3).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue76.zw;
vec4 nativeValue77=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r0.z=nativeValue77.z;
vec4 nativeValue78=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue78.z;
vec4 nativeValue79=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue79.z;
vec4 nativeValue80=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue80.z;
vec4 nativeValue81=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue81.x;
vec4 nativeValue82=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue82.x;
vec4 nativeValue83=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue83.x;
vec4 nativeValue84=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue84.x;
vec4 nativeValue85=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue85.xyz;
vec4 nativeValue86=(r0).xxxx;o0.w=nativeValue86.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
