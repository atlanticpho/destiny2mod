#version 430
uniform vec4 C_cb0[37];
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
vec4 nativeValue14=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue15.xy;
vec4 nativeValue16=((r0).xyxx)+(-((C_cb0[13]).xyxx));r0.xy=nativeValue16.xy;
vec4 nativeValue17=((v0).xxxy)*((C_cb0[8]).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=fma((r0).xyxx,(C_cb0[12]).xxxx,(r0).zwzz);r0.xy=nativeValue18.xy;
vec4 nativeValue19=fma((r0).xyxx,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r0.xy=nativeValue19.xy;
vec4 nativeValue20=((r0).xyxx)+(-((C_cb0[15]).xyxx));r0.xy=nativeValue20.xy;
vec4 nativeValue21=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue21.z;
vec4 nativeValue22=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).zzzz)/((r0).wwww);r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue25.xy;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue26.zw;
vec4 nativeValue27=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue28.xy;
vec4 nativeValue29=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue29.xy;
vec4 nativeValue30=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue31.z;
vec4 nativeValue32=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue32.z;
vec4 nativeValue33=fract((r0).zzzz);r0.x=nativeValue33.x;
vec4 nativeValue34=fma((r0).xxxy,(C_cb0[16]).xxxy,(C_cb0[16]).zzzw);r0.zw=nativeValue34.zw;
vec4 nativeValue35=fma((r0).xyxx,(C_cb0[19]).xyxx,(C_cb0[19]).zwzz);r0.xy=nativeValue35.xy;
vec4 nativeValue36=texture(C_t5_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)+(-((C_cb0[20]).xxxx));r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r0).xxxx,(C_cb0[21]).xxxx,(C_cb0[20]).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=texture(C_t5_s1,((r0).zwzz).xy).yxzw;r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)+(-((C_cb0[17]).xxxx));r0.y=nativeValue40.y;
vec4 nativeValue41=fma((r0).yyyy,(C_cb0[18]).xxxx,(C_cb0[17]).xxxx);r0.y=nativeValue41.y;
vec4 nativeValue42=(-((r0).xxxx))+((r0).yyyy);r0.x=nativeValue42.x;
vec4 nativeValue43=fma((C_cb0[22]).yyyy,abs((r0).xxxx),(C_cb0[22]).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxxx)+((C_cb0[23]).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=fma((v0).xxyx,(C_cb0[8]).zzwz,-((C_cb0[30]).xxyx));r0.yz=nativeValue45.yz;
vec4 nativeValue46=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue46.y;
vec4 nativeValue47=sqrt((r0).yyyy);r0.y=nativeValue47.y;
vec4 nativeValue48=sourceSat(fma((r0).yyyy,(C_cb0[32]).xxxx,(C_cb0[32]).yyyy));r0.y=nativeValue48.y;
vec4 nativeValue49=(-((C_cb0[24]).wwww))+((C_cb0[25]).wwww);r0.z=nativeValue49.z;
vec4 nativeValue50=fma((r0).yyyy,(r0).zzzz,(C_cb0[24]).wwww);r0.y=nativeValue50.y;
vec4 nativeValue51=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue51.y;
vec4 nativeValue52=log2((r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=((r0).yyyy)*((C_cb0[33]).xxxx);r0.y=nativeValue53.y;
vec4 nativeValue54=exp2((r0).yyyy);r0.y=nativeValue54.y;
vec4 nativeValue55=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue55.x;
vec4 nativeValue56=((r0).xxxx)*((C_cb0[36]).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((C_cb0[35]).xxxx);r0.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(fma(-((r0).xxxx),(C_cb0[35]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));o0.w=nativeValue58.w;
vec4 nativeValue59=((C_cb0[9]).xxyz)*((C_cb0[34]).xxxx);r0.xzw=nativeValue59.xzw;
vec4 nativeValue60=((r0).yyyy)*((r0).xzwx);r0.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue62.xyz;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
