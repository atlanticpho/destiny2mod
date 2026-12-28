#version 430
uniform float McSquallLayer;
uniform vec4 C_cb0[128];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s2;
uniform sampler2D C_t2_s2;
uniform samplerCube C_t0_s1;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue0.zw;
vec4 nativeValue1=((v10).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue1.xy;
vec4 nativeValue2=((r1).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue2.xy;
vec4 nativeValue3=intBitsToFloat(sourceFtoi((r2).xyxx));r0.xy=nativeValue3.xy;
vec4 nativeValue4=sourceLoad_t10(floatBitsToUint((r0).xyzw)).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)+(-((v0).wwww));r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.x=nativeValue8.x;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue9.y;
vec4 nativeValue10=inversesqrt((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((v2).xxyz);r0.yzw=nativeValue11.yzw;
vec4 nativeValue12=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.w=nativeValue12.w;
vec4 nativeValue13=inversesqrt((r1).wwww);r1.w=nativeValue13.w;
vec4 nativeValue14=((r1).wwww)*((v1).xyzx);r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=vec4(dot(((r0).yzwy).xyz,((r2).xyzx).xyz));r1.w=nativeValue15.w;
vec4 nativeValue16=((r1).wwww)*((r1).wwww);r2.w=nativeValue16.w;
vec4 nativeValue17=((r1).wwww)+((r1).wwww);r1.w=nativeValue17.w;
vec4 nativeValue18=fma((r2).xyzx,(r1).wwww,-((r0).yzwy));r3.xyz=nativeValue18.xyz;
vec4 nativeValue19=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x3f2aaab0u,0xc0000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe2aaac1u,0x3fcccccdu,0x00000000u,0x00000000u))));r4.xy=nativeValue19.xy;
vec4 nativeValue20=sourceSat(((r4).xxxx)+((v7).zzzz));r1.w=nativeValue20.w;
vec4 nativeValue21=((r4).yyyy)*((r4).yyyy);r2.w=nativeValue21.w;
vec4 nativeValue22=fma((r2).wwww,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0xc101999au,0xc101999au,0xc101999au,0xc101999au))));r1.w=nativeValue23.w;
vec4 nativeValue24=((r0).xxxx)*((r1).wwww);r0.x=nativeValue24.x;
vec4 nativeValue25=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue25.x;
vec4 nativeValue26=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue28.w;
if(floatBitsToUint((r1).wwww).x!=0u)discard;
vec4 nativeValue29=vec4(dot(((v9).xyzx).xyz,((v9).xyzx).xyz));r1.w=nativeValue29.w;
vec4 nativeValue30=inversesqrt((r1).wwww);r1.w=nativeValue30.w;
vec4 nativeValue31=((r1).wwww)*((v9).xyzx);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r2).zxyz)*((r4).yzxy);r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r2).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r6.xy=nativeValue34.xy;
vec4 nativeValue35=texture(C_t1_s2,((r6).xyxx).xy).xyzw;r6.xy=nativeValue35.xy;
vec4 nativeValue36=fma((r6).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3fbf4003u,0x3fbf4003u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf400000u,0xbf400000u)));r6.zw=nativeValue36.zw;
vec4 nativeValue37=((r6).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue37.xy;
vec4 nativeValue38=fma((r6).xyxx,(C_cb0[107]).xxxx,(v0).xyxx);r6.xy=nativeValue38.xy;
vec4 nativeValue39=fma((r6).xyxx,(v4).xyxx,(v4).zwzz);r6.xy=nativeValue39.xy;
vec4 nativeValue40=texture(C_t2_s2,((r6).xyxx).xy).yzwx;r1.w=nativeValue40.w;
vec4 nativeValue41=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue41.w;
vec4 nativeValue42=(-((r5).xyzx))*((r6).wwww);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r4).xyzx,(r6).zzzz,(r5).xyzx);r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((r6).zwzz).xy,((r6).zwzz).xy));r3.w=nativeValue44.w;
vec4 nativeValue45=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue45.w;
vec4 nativeValue46=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.w=nativeValue46.w;
vec4 nativeValue47=sqrt((r3).wwww);r3.w=nativeValue47.w;
vec4 nativeValue48=fma((r2).xyzx,(r3).wwww,(r4).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r3.w=nativeValue49.w;
vec4 nativeValue50=inversesqrt((r3).wwww);r3.w=nativeValue50.w;
vec4 nativeValue51=((r2).xyzx)*((r3).wwww);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r0).yzwy).xyz,((r2).xyzx).xyz));r0.y=nativeValue52.y;
vec4 nativeValue53=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue53.y;
vec4 nativeValue54=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue54.y;
vec4 nativeValue55=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf400000u,0xbf400000u,0xbf400000u,0xbf400000u)));r0.z=nativeValue55.z;
vec4 nativeValue56=(-(abs((r0).zzzz)))+(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r0.z=nativeValue56.z;
vec4 nativeValue57=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((C_cb0[112]).xxxx);r0.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(((r0).yyyy)*((r1).wwww));r0.y=nativeValue61.y;
vec4 nativeValue62=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dee0547u,0x3e5bddbau,0x3f6165f5u)),(C_cb0[113]).xxyz);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((r2).wwww,-((r0).yyzw),(r0).yyzw);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=vec4(textureQueryLod(C_t0_s1,((r3).xyzx).xyz).x);r1.w=nativeValue64.w;
vec4 nativeValue65=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue65.w;
vec4 nativeValue66=textureLod(C_t0_s1,((r3).xyzx).xyz,((r1).wwww).x).xywz;r1.w=nativeValue66.w;
vec4 nativeValue67=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbca3d70au,0xbca3d70au,0xbca3d70au,0xbca3d70au))));r1.w=nativeValue67.w;
vec4 nativeValue68=((r1).wwww)+((r1).wwww);r1.w=nativeValue68.w;
vec4 nativeValue69=fma((r1).wwww,(C_cb0[105]).xxyz,(r0).yyzw);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((r0).yyzw,(v6).xxyz,uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue76.w;
vec4 nativeValue77=sqrt((r1).wwww);r1.w=nativeValue77.w;
vec4 nativeValue78=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue78.x;
vec4 nativeValue79=sourceSat(fma((r1).wwww,(C_cb0[127]).xxxx,(C_cb0[127]).yyyy));r1.w=nativeValue79.w;
vec4 nativeValue80=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue80.x;
vec4 nativeValue81=sqrt((r2).xxxx);r1.z=nativeValue81.z;
vec4 nativeValue82=textureLod(C_t21_s4,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue82.z;
vec4 nativeValue83=textureLod(C_t20_s4,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((r1).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue86.yzw;
vec4 nativeValue87=texture(C_t11_s3,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=texture(C_t13_s3,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((r1).wwww,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue93.yzw;
vec4 nativeValue94=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue94.xyz;
vec4 nativeValue95=(r0).xxxx;o0.w=nativeValue95.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD30;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD9).w;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v9.xyz=(Native_TEXCOORD30).xyz;v10.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0);// MC daylight adapter for 31FBB. Keep the original premultiplied
// colour and alpha coupled as projected coverage falls at distance.
float farWeight=max(McSquallLayer,0.0)*smoothstep(3.0,10.0,1.0/max(gl_FragCoord.w,0.00001));
float density=clamp(o0.w,0.0,1.0);
float extra=9.0*farWeight;
// A second shoulder affects only the low-density outer strands lost against daylight.
extra*=1.0+1.5*(1.0-smoothstep(0.0,0.055,density));
float coverage=(1.0+extra)/(1.0+extra*density);
// Match the MC daylight backdrop. Modulate only the premultiplied
// scattered light, never the contact layers, the near field or the source hue.
o0.rgb*=1.0-0.42*farWeight;
Native_SV_TARGET0=o0*coverage;}
