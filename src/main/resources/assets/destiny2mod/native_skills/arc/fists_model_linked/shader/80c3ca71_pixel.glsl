#version 430
uniform vec4 C_cb0[26];
uniform vec4 C_cb13[2];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t5_s1;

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
vec4 r0,r1;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[8]).zwzz,-((C_cb0[10]).xyxx));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=fract((r0).zzzz);r0.x=nativeValue13.x;
vec4 nativeValue14=fma((r0).xxxy,(C_cb0[12]).xxxy,(C_cb0[12]).zzzw);r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=sourceSat((r1).xyzx);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=((v0).xyxx)*((C_cb0[8]).zwzz);r0.xy=nativeValue18.xy;
vec4 nativeValue19=fma((r0).xyxx,(C_cb0[13]).xyxx,(C_cb0[13]).zwzz);r0.xy=nativeValue19.xy;
vec4 nativeValue20=texture(C_t5_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue20.xy;
vec4 nativeValue21=fma((r0).xyxx,(C_cb0[14]).xyxx,(r0).zwzz);r0.xy=nativeValue21.xy;
vec4 nativeValue22=((r0).xyxx)+((C_cb0[14]).zwzz);r0.xy=nativeValue22.xy;
vec4 nativeValue23=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r1).xyzx,(r0).xyzx,-((C_cb0[15]).xyzx));r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=sourceSat(fma((r0).xyzx,(C_cb0[16]).xxxx,(C_cb0[15]).xyzx));r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).xyzx)*((C_cb0[9]).xyzx);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).xyzx)*((C_cb0[23]).xxxx);r0.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((v0).xyxx,(C_cb0[8]).zwzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue28.xy;
vec4 nativeValue29=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue29.w;
vec4 nativeValue30=sqrt((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)+(-((C_cb0[17]).xxxx));r0.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(((r0).wwww)*((C_cb0[20]).xxxx));r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).wwww,(C_cb0[21]).xxxx,(C_cb0[18]).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue34.w;
vec4 nativeValue35=log2((r0).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)*((C_cb0[22]).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=exp2((r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*((C_cb0[25]).xxxx);r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)*((C_cb0[24]).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=sourceSat(fma(-((r0).wwww),(C_cb0[24]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));o0.w=nativeValue41.w;
vec4 nativeValue42=((r0).xyzx)*((r1).xxxx);r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue44.xyz;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
