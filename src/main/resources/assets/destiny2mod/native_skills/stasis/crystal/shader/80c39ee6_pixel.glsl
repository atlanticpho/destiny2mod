#version 430
uniform vec4 C_cb0[24];
uniform vec4 C_cb12[6];
uniform sampler2D C_t0_s1;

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
vec4 nativeValue0=((v0).xyxx)*((C_cb0[14]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xxxy,(C_cb0[1]).xxxy,(C_cb0[1]).zzzw);r0.zw=nativeValue1.zw;
vec4 nativeValue2=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue2.zw;
vec4 nativeValue3=((r0).zzzw)+(-((C_cb0[3]).xxxy));r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).zwzz,(C_cb0[2]).xxxx,(r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).xyxx,(C_cb0[4]).xyxx,(C_cb0[4]).zwzz);r0.xy=nativeValue5.xy;
vec4 nativeValue6=((r0).xxxy)+(-((C_cb0[6]).xxxy));r0.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r1.x=nativeValue7.x;
vec4 nativeValue8=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue8.x;
vec4 nativeValue9=((r1).xxxx)*((C_cb0[5]).xxxx);r1.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).zwzz,(r1).xxxx,(r0).xyxx);r0.xy=nativeValue10.xy;
vec4 nativeValue11=fma((r0).xxxy,(C_cb0[15]).xxxy,(C_cb0[15]).zzzw);r0.zw=nativeValue11.zw;
vec4 nativeValue12=fma((r0).xyxx,(C_cb0[21]).xyxx,(C_cb0[21]).zwzz);r0.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r0).xyxx,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy);r0.xy=nativeValue14.xy;
vec4 nativeValue15=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue15.zw;
vec4 nativeValue16=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue16.z;
vec4 nativeValue17=sqrt((r0).zzzz);r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)+(-((C_cb0[16]).xxxx));r0.z=nativeValue18.z;
vec4 nativeValue19=sourceSat(((r0).zzzz)*((C_cb0[19]).xxxx));r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).zzzz,(C_cb0[20]).xxxx,(C_cb0[17]).xxxx);r0.z=nativeValue20.z;
vec4 nativeValue21=((r0).yyyy)*((C_cb0[13]).xyzx);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb0[12]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue23.x;
vec4 nativeValue24=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue24.x;
vec4 nativeValue25=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue25.x;
vec4 nativeValue26=sqrt((r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=fma((C_cb0[11]).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue27.xyw;
vec4 nativeValue28=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.x=nativeValue28.x;
vec4 nativeValue29=inversesqrt((r1).xxxx);r1.x=nativeValue29.x;
vec4 nativeValue30=((r0).xyxw)*((r1).xxxx);r0.xyw=nativeValue30.xyw;
vec4 nativeValue31=vec4(dot(((r0).xywx).xyz,((C_cb12[4]).xyzx).xyz));r1.x=nativeValue31.x;
vec4 nativeValue32=vec4(dot(((r0).xywx).xyz,(-((C_cb12[5]).xyzx)).xyz));r1.y=nativeValue32.y;
vec4 nativeValue33=((r0).zzzz)*(-((r1).xyxy));r0.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r0).xyzw)*((C_cb0[23]).xxxx);r0.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue35.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
