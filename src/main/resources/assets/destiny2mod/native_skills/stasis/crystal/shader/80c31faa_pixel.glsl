#version 430
uniform float McSquallLayer;
uniform vec4 C_cb0[137];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[108]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t3_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue6.y;
vec4 nativeValue7=inversesqrt((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue9.x;
vec4 nativeValue10=inversesqrt((r1).xxxx);r1.y=nativeValue10.y;
vec4 nativeValue11=sqrt((r1).xxxx);r1.x=nativeValue11.x;
vec4 nativeValue12=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r1.x=nativeValue12.x;
vec4 nativeValue13=((r1).yyyy)*((v2).xxyz);r1.yzw=nativeValue13.yzw;
vec4 nativeValue14=vec4(dot(((r1).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x401f3437u,0x401f3437u,0x401f3437u,0x401f3437u)),uintBitsToFloat(uvec4(0xbf05183bu,0xbf05183bu,0xbf05183bu,0xbf05183bu))));r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue17.x;
vec4 nativeValue18=fma((r0).xxxx,(v5).xxxx,(v5).yyyy);r0.x=nativeValue18.x;
vec4 nativeValue19=((r1).xxxx)*((r0).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue20.zw;
vec4 nativeValue21=((v7).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue21.xy;
vec4 nativeValue22=((r2).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue22.yz;
vec4 nativeValue23=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue23.xy;
vec4 nativeValue24=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue25.y;
vec4 nativeValue26=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f237953u,0x3f237953u,0x3f237953u,0x3f237953u)),uintBitsToFloat(uvec4(0xbe92ccb4u,0xbe92ccb4u,0xbe92ccb4u,0xbe92ccb4u))));r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue30.y;
vec4 nativeValue31=fma(abs((r0).yyyy),uintBitsToFloat(uvec4(0xc022d990u,0xc022d990u,0xc022d990u,0xc022d990u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue31.y;
vec4 nativeValue32=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(((r0).xxxx)*((r0).yyyy));r0.x=nativeValue33.x;
vec4 nativeValue34=sourceSat(((r0).xxxx)*((v6).yyyy));r0.x=nativeValue34.x;
vec4 nativeValue35=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue35.y;
vec4 nativeValue36=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue37.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue38=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue38.yz;
vec4 nativeValue39=texture(C_t1_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue39.yz;
vec4 nativeValue40=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue40.yz;
vec4 nativeValue41=fma((r0).yyzy,(C_cb0[136]).xxxx,(v0).xxyx);r0.yz=nativeValue41.yz;
vec4 nativeValue42=texture(C_t1_s1,((r0).yzyy).xy).zxyw;r0.y=nativeValue42.y;
vec4 nativeValue43=(C_cb0[101]).xxxx;r0.z=nativeValue43.z;
vec4 nativeValue44=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue44.y;
vec4 nativeValue45=sourceSat((r0).yyyy);r0.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e96a52fu,0x3f140581u,0x3f7a9ef5u)),(C_cb0[102]).xxyz);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)*((C_cb0[104]).xxxx);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((C_cb0[12]).xyzx)*((C_cb0[98]).xyzx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma(-((C_cb0[12]).xyzx),(C_cb0[98]).xyzx,(C_cb0[99]).xyzx);r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb0[14]).wwww,(r3).xyzx,(r1).xyzx);r1.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r1).xxyz,(r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).yyzw)*((v6).zzzz);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue58.x;
vec4 nativeValue59=sqrt((r1).xxxx);r1.x=nativeValue59.x;
vec4 nativeValue60=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(fma((r1).xxxx,(C_cb0[132]).xxxx,(C_cb0[132]).yyyy));r1.x=nativeValue61.x;
vec4 nativeValue62=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue62.y;
vec4 nativeValue63=sqrt((r1).yyyy);r2.z=nativeValue63.z;
vec4 nativeValue64=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue64.y;
vec4 nativeValue65=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue76.xyz;
vec4 nativeValue77=(r0).xxxx;o0.w=nativeValue77.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyz=(Native_TEXCOORD6).xyz;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);// MC daylight adapter. 31FBB W5 is the continuous 31FB1 layer.
// Boost the odds of projected coverage, without a minimum opacity or extra draws.
// a' = gain*a / (1 + (gain-1)*a); scale the premultiplied RGB identically.
float farWeight=max(McSquallLayer,0.0)*smoothstep(3.0,10.0,1.0/max(gl_FragCoord.w,0.00001));
float density=clamp(o0.w,0.0,1.0);
float extra=30.0*farWeight;
// A second shoulder affects only the low-density outer strands lost against daylight.
extra*=1.0+1.5*(1.0-smoothstep(0.0,0.055,density));
float coverage=(1.0+extra)/(1.0+extra*density);
// Match the MC daylight backdrop. Modulate only the premultiplied
// scattered light, never the contact layers, the near field or the source hue.
o0.rgb*=1.0-0.42*farWeight;
Native_SV_TARGET0=o0*coverage;}
