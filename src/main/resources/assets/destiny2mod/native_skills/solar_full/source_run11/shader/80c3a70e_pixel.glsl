#version 430
uniform vec4 C_cb0[15];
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
vec4 nativeValue0=fma((v0).yyyy,(C_cb0[8]).wwww,(C_cb0[11]).zzzz);r0.x=nativeValue0.x;
vec4 nativeValue1=sourceSat(fma((C_cb0[11]).yyyy,abs((r0).xxxx),(C_cb0[11]).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=log2((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*((C_cb0[12]).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=exp2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)*((C_cb0[13]).xyxx);r0.xy=nativeValue5.xy;
vec4 nativeValue6=((v0).xxxy)*((C_cb0[8]).zzzw);r0.zw=nativeValue6.zw;
vec4 nativeValue7=fma((r0).zzzw,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue7.zw;
vec4 nativeValue8=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue8.zw;
vec4 nativeValue9=fma((r0).zwzz,(r0).xxxx,(r0).yyyy);r0.xy=nativeValue9.xy;
vec4 nativeValue10=((r0).yyyy)*((C_cb0[7]).xyzx);r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=fma((C_cb0[6]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue12.x;
vec4 nativeValue13=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue13.x;
vec4 nativeValue14=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue14.x;
vec4 nativeValue15=sqrt((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=fma((C_cb0[5]).xyzx,(r0).xxxx,(r1).xyzx);r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue17.w;
vec4 nativeValue18=inversesqrt((r0).wwww);r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=vec4(dot(((r0).xyzx).xyz,((C_cb12[4]).xyzx).xyz));r1.x=nativeValue20.x;
vec4 nativeValue21=vec4(dot(((r0).xyzx).xyz,(-((C_cb12[5]).xyzx)).xyz));r1.y=nativeValue21.y;
vec4 nativeValue22=(-((r1).xyxy))*((C_cb0[9]).xxxx);r0.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=((r0).xyzw)*((C_cb0[14]).xxxx);r0.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue24.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
