#version 430
uniform vec4 C_cb0[115];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2;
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
vec4 nativeValue16=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u))));r0.x=nativeValue16.x;
vec4 nativeValue17=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.x=nativeValue17.x;
vec4 nativeValue18=fma((r1).xxyx,(C_cb0[10]).xxyx,(C_cb0[10]).zzwz);r0.yz=nativeValue18.yz;
vec4 nativeValue19=texture(C_t0_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue19.yz;
vec4 nativeValue20=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue20.yz;
vec4 nativeValue21=fma((r0).yzyy,(r0).xxxx,(v0).xyxx);r0.xy=nativeValue21.xy;
vec4 nativeValue22=vec4(dot((uintBitsToFloat(uvec4(0x3f35332bu,0x3f35332bu,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.z=nativeValue22.z;
vec4 nativeValue23=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf35332bu,0xbf35332bu,0xbf35332bu,0xbf35332bu)));r0.z=nativeValue23.z;
vec4 nativeValue24=fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0xc1a00000u,0xc1a00000u,0xc1a00000u,0xc1a00000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(dot((uintBitsToFloat(uvec4(0xbf35332bu,0x3f35332bu,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue26.xy;
vec4 nativeValue27=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue27.x;
vec4 nativeValue28=sqrt((r0).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0a00000u,0x41200000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40000000u,0xbf800000u,0x00000000u,0x00000000u))));r0.xy=nativeValue29.xy;
vec4 nativeValue30=fma(abs((r0).wwww),uintBitsToFloat(uvec4(0xc1a00000u,0xc1a00000u,0xc1a00000u,0xc1a00000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue30.w;
vec4 nativeValue31=sourceMax((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.zw=nativeValue31.zw;
vec4 nativeValue32=sourceMax((r0).wwww,(r0).zzzz);r0.z=nativeValue32.z;
vec4 nativeValue33=log2((r0).zzzz);r0.z=nativeValue33.z;
vec4 nativeValue34=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xzxx)*((r0).xwxx);r0.xy=nativeValue36.xy;
vec4 nativeValue37=exp2((r0).yyyy);r0.y=nativeValue37.y;
vec4 nativeValue38=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue38.x;
vec4 nativeValue39=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue39.y;
vec4 nativeValue40=inversesqrt((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue42.x;
vec4 nativeValue43=inversesqrt((r1).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.y=nativeValue47.y;
vec4 nativeValue48=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=log2((r0).xxxx);r0.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue51.x;
vec4 nativeValue52=((r0).yyyy)*((C_cb0[113]).xxxx);r0.y=nativeValue52.y;
vec4 nativeValue53=exp2((r0).yyyy);r0.y=nativeValue53.y;
vec4 nativeValue54=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3dafe47au,0x3d137e2cu)),(C_cb0[114]).xxyz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r0).xxxx)*((r0).yzwy);r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r0).yyzw)*((C_cb0[15]).wwww);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue64.x;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue66.x;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue67.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue68=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue68.x;
vec4 nativeValue69=sqrt((r1).xxxx);r1.x=nativeValue69.x;
vec4 nativeValue70=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue70.x;
vec4 nativeValue71=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue71.x;
vec4 nativeValue72=sqrt((r1).xxxx);r1.z=nativeValue72.z;
vec4 nativeValue73=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue73.xy;
vec4 nativeValue74=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue74.z;
vec4 nativeValue75=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue75.w;
vec4 nativeValue76=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue76.xy;
vec4 nativeValue77=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue77.xy;
vec4 nativeValue78=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue78.x;
vec4 nativeValue79=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue79.x;
vec4 nativeValue80=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue80.x;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue81.zw;
vec4 nativeValue82=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue82.x;
vec4 nativeValue83=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue83.x;
vec4 nativeValue84=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue84.x;
vec4 nativeValue85=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue85.x;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))*((C_cb0[15]).zzzz);r1.y=nativeValue86.y;
vec4 nativeValue87=sourceSat(((r1).xxxx)/((r1).yyyy));r1.x=nativeValue87.x;
vec4 nativeValue88=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue88.x;
vec4 nativeValue89=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue89.x;
vec4 nativeValue90=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue90.x;
vec4 nativeValue91=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue91.xyz;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue92.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
