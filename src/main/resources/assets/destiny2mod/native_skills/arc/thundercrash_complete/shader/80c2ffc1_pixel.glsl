#version 430
uniform vec4 C_cb0[31];
uniform vec4 C_cb13[2];
uniform sampler2D C_t5_s1;
uniform sampler2D C_t4_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=((v0).xyxx)*((C_cb0[8]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((C_cb0[9]).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)+((C_cb0[9]).zzzz);r1.x=nativeValue2.x;
vec4 nativeValue3=vec4(dot(((C_cb0[10]).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[20]).xyxx,(C_cb0[20]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue5.xy;
vec4 nativeValue6=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue6.x;
vec4 nativeValue7=sqrt((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)+(-((C_cb0[21]).xxxx));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(((r0).xxxx)*((C_cb0[24]).xxxx));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,(C_cb0[25]).xxxx,(C_cb0[22]).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=log2((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=((r0).xxxx)*((C_cb0[26]).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=exp2((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(((r0).xxxx)*((C_cb0[27]).xxxx));r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((C_cb0[30]).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).zzzz)+((C_cb0[10]).zzzz);r1.y=nativeValue18.y;
vec4 nativeValue19=fma((r1).xxyx,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r0.yz=nativeValue19.yz;
vec4 nativeValue20=((r0).yzyy)+(-((C_cb0[13]).xyxx));r1.xy=nativeValue20.xy;
vec4 nativeValue21=fma((r0).yyzy,(C_cb0[16]).xxyx,(C_cb0[16]).zzwz);r0.yz=nativeValue21.yz;
vec4 nativeValue22=texture(C_t5_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue22.yz;
vec4 nativeValue23=(-(abs((r1).yyyy)))+(abs((r1).xxxx));r0.w=nativeValue23.w;
vec4 nativeValue24=(abs((r1).yyyy))+(abs((r1).xxxx));r1.z=nativeValue24.z;
vec4 nativeValue25=((r0).wwww)/((r1).zzzz);r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xxxy))*0xffffffffu);r1.zw=nativeValue27.zw;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan((r1).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue28.xy;
vec4 nativeValue29=vec4(dot((abs((r1).xyxx)).xy,(abs((r1).xyxx)).xy));r1.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).zzzw)))+(floatBitsToUint((r2).xxxy)));r1.zw=nativeValue30.zw;
vec4 nativeValue31=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).zzzw))));r1.zw=nativeValue31.zw;
vec4 nativeValue32=fma((r0).wwww,(r1).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((r1).zzzz);r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue34.w;
vec4 nativeValue35=fract((r0).wwww);r1.x=nativeValue35.x;
vec4 nativeValue36=fma((r1).xxxy,(C_cb0[15]).xxxy,(C_cb0[15]).zzzw);r1.zw=nativeValue36.zw;
vec4 nativeValue37=fma((r1).xyxx,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r1.xy=nativeValue37.xy;
vec4 nativeValue38=texture(C_t4_s1,((r1).xyxx).xy).xyzw;r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=sourceSat((r2).xyzx);r2.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r0).yyzy,(C_cb0[17]).xxyx,(r1).zzwz);r0.yz=nativeValue40.yz;
vec4 nativeValue41=((r0).yyzy)+((C_cb0[17]).zzwz);r0.yz=nativeValue41.yz;
vec4 nativeValue42=texture(C_t4_s1,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r2).xxyz,(r0).yyzw,-((C_cb0[18]).xxyz));r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=sourceSat(fma((r0).yyzw,(C_cb0[19]).xxxx,(C_cb0[18]).xxyz));r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=sourceSat(((r0).yyzw)*((C_cb0[12]).xxyz));r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).yyzw)*((C_cb0[28]).xxxx);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).xxxx)*((C_cb0[29]).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(fma(-((r0).xxxx),(C_cb0[29]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));o0.w=nativeValue48.w;
vec4 nativeValue49=((r0).yzwy)*((r1).xxxx);r0.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue51.xyz;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
