#version 430
uniform vec4 C_cb0[24];
uniform vec4 C_cb12[14];
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue0=((v5).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xxxy,(C_cb0[12]).xxxy,(C_cb0[12]).zzzw);r0.zw=nativeValue1.zw;
vec4 nativeValue2=fma((r0).zzzw,(C_cb0[13]).xxxy,(C_cb0[13]).zzzw);r0.zw=nativeValue2.zw;
vec4 nativeValue3=((r0).zzzw)+(-((C_cb0[14]).xxxy));r0.zw=nativeValue3.zw;
vec4 nativeValue4=(-(abs((r0).wwww)))+(abs((r0).zzzz));r1.x=nativeValue4.x;
vec4 nativeValue5=(abs((r0).wwww))+(abs((r0).zzzz));r1.y=nativeValue5.y;
vec4 nativeValue6=((r1).xxxx)/((r1).yyyy);r1.x=nativeValue6.x;
vec4 nativeValue7=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue7.x;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).zzwz))*0xffffffffu);r1.yz=nativeValue8.yz;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((r0).zwzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue9.xy;
vec4 nativeValue10=vec4(dot((abs((r0).zwzz)).xy,(abs((r0).zwzz)).xy));r3.y=nativeValue10.y;
vec4 nativeValue11=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).yyyz)))+(floatBitsToUint((r2).xxxy)));r0.zw=nativeValue11.zw;
vec4 nativeValue12=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzw))));r0.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r1).xxxx,(r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).zzzz);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=fract((r0).zzzz);r3.x=nativeValue16.x;
vec4 nativeValue17=fma((r3).xxxy,(C_cb0[15]).xxxy,(C_cb0[15]).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=texture(C_t2_s2,((r0).zwzz).xy).zwxy;r0.zw=nativeValue18.zw;
vec4 nativeValue19=((r0).zzzw)+(-((C_cb0[17]).xxxy));r0.zw=nativeValue19.zw;
vec4 nativeValue20=(-((v4).xyzx))+((C_cb12[7]).xyzx);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue21.w;
vec4 nativeValue22=inversesqrt((r1).wwww);r1.w=nativeValue22.w;
vec4 nativeValue23=((r1).wwww)*((r1).xyzx);r2.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((r1).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r1.x=nativeValue24.x;
vec4 nativeValue25=vec4(dot(((r2).xyzx).xyz,((v0).xyzx).xyz));r1.y=nativeValue25.y;
vec4 nativeValue26=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(fma((r1).yyyy,(C_cb0[8]).xxxx,(C_cb0[8]).yyyy));r1.z=nativeValue27.z;
vec4 nativeValue28=sourceSat(fma((r1).yyyy,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r1.y=nativeValue28.y;
vec4 nativeValue29=log2((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=((r1).yyyy)*((C_cb0[20]).xxxx);r1.y=nativeValue30.y;
vec4 nativeValue31=exp2((r1).yyyy);r1.y=nativeValue31.y;
vec4 nativeValue32=log2((r1).zzzz);r1.w=nativeValue32.w;
vec4 nativeValue33=((r1).zzzz)+((C_cb0[7]).xxxx);r2.x=nativeValue33.x;
vec4 nativeValue34=((r1).wwww)*((C_cb0[10]).xxxx);r1.z=nativeValue34.z;
vec4 nativeValue35=exp2((r1).zzzz);r1.z=nativeValue35.z;
vec4 nativeValue36=fma((r1).zzzz,(C_cb0[11]).xxxy,(C_cb0[11]).zzzw);r1.zw=nativeValue36.zw;
vec4 nativeValue37=fma((r0).zzzw,(C_cb0[16]).xxxx,(r1).zzzw);r0.zw=nativeValue37.zw;
vec4 nativeValue38=texture(C_t3_s2,((r0).zwzz).xy).yzxw;r0.z=nativeValue38.z;
vec4 nativeValue39=fma((C_cb0[18]).yyyy,(r0).zzzz,(C_cb0[18]).xxxx);r0.z=nativeValue39.z;
vec4 nativeValue40=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue40.yzw;
vec4 nativeValue41=texture(C_t1_s1,((r2).xyxx).xy).yzwx;r0.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).wwww,(C_cb0[9]).xxxx,(r0).zzzz);r0.z=nativeValue42.z;
vec4 nativeValue43=((r1).yyyy)*((r0).zzzz);r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).zzzz)*((C_cb0[21]).xxxx);r0.z=nativeValue44.z;
vec4 nativeValue45=((C_cb0[5]).xxxx)*((C_cb12[13]).yyyy);r0.w=nativeValue45.w;
vec4 nativeValue46=fma((C_cb0[6]).yyyy,(r0).wwww,(C_cb0[6]).xxxx);r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).zzzz)*((r0).wwww);r0.z=nativeValue47.z;
vec4 nativeValue48=vec4(vec2(textureSize(C_t0_load,0)),0.0,0.0).zxyw;r1.yz=nativeValue48.yz;
vec4 nativeValue49=((r0).xyxx)*((r1).yzyy);r0.xy=nativeValue49.xy;
vec4 nativeValue50=intBitsToFloat(sourceFtoi((r0).xyxx));r2.xy=nativeValue50.xy;
vec4 nativeValue51=sourceLoad_t0(floatBitsToUint((r2).xyzw)).xyzw;r0.x=nativeValue51.x;
vec4 nativeValue52=(-(abs((r1).xxxx)))+((r0).xxxx);r0.x=nativeValue52.x;
vec4 nativeValue53=sourceSat(fma((r0).xxxx,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue54.x;
vec4 nativeValue55=vec4(dot(((v0).xyzx).xyz,((C_cb12[4]).xyzx).xyz));r1.x=nativeValue55.x;
vec4 nativeValue56=vec4(dot(((v0).xyzx).xyz,(-((C_cb12[5]).xyzx)).xyz));r1.y=nativeValue56.y;
vec4 nativeValue57=((r0).xxxx)*(-((r1).xyxy));r0.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r0).xyzw)*((C_cb0[23]).xxxx);r0.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue59.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
