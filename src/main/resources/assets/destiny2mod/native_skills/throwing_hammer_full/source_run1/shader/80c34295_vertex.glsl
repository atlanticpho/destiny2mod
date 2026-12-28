#version 430
uniform vec4 C_cb0[109];
uniform vec4 C_cb12[9];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3;
vec4 x0[4];
vec4 x1[4];
vec4 nativeValue0=uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x00000000u,0x00000000u));x0[0].xy=nativeValue0.xy;
vec4 nativeValue1=uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u));x0[1].xy=nativeValue1.xy;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));x0[2].xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x00000000u,0x00000000u));x0[3].xy=nativeValue3.xy;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x1[0].xy=nativeValue4.xy;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u));x1[1].xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u));x1[2].xy=nativeValue6.xy;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));x1[3].xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v3).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v3).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.z=nativeValue18.z;
vec4 nativeValue19=mix((C_cb0[108]).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.z=nativeValue19.z;
vec4 nativeValue20=(r0).zzzz;o0.z=nativeValue20.z;
vec4 nativeValue21=(C_cb12[6]).xyzx;o1.xyz=nativeValue21.xyz;
vec4 nativeAngle22=(v1).wwww;
vec4 nativeValue22=sin(nativeAngle22);r1.x=nativeValue22.x;
vec4 nativeValue23=cos(nativeAngle22);r2.x=nativeValue23.x;
vec4 nativeValue24=((r0).yxyy)*((r1).xxxx);r1.xy=nativeValue24.xy;
vec4 nativeValue25=fma((r0).yyyy,(r2).xxxx,(r1).yyyy);r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).xxxx,(r2).xxxx,-((r1).xxxx));r0.x=nativeValue26.x;
vec4 nativeValue27=((C_cb12[8]).xxxx)/((C_cb12[8]).yyyy);r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).xxxx)/((r0).wwww);r0.x=nativeValue28.x;
vec4 nativeValue29=((v1).yyyy)*((C_cb12[5]).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb12[4]).xyzx,(v1).xxxx,(r1).xyzx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((C_cb12[6]).xyzx,(v1).zzzz,(r1).xyzx);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r1).xyzx)+((C_cb12[7]).xyzx);r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=((v2).zzzz)*((C_cb12[4]).xyzx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r2).xyzx,(r0).xxxx,(r1).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=(-((r1).xyzx))+((C_cb12[7]).xyzx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=((v2).zzzz)*((C_cb12[5]).xyzx);r3.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r3).xyxz,(r0).yyyy,(r2).xyxz);r0.xyw=nativeValue37.xyw;
vec4 nativeValue38=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue38.w;
vec4 nativeValue39=inversesqrt((r1).wwww);r1.w=nativeValue39.w;
vec4 nativeValue40=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=((v2).zzzz)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r1.w=nativeValue41.w;
vec4 nativeValue42=fma((r1).xyxz,(r1).wwww,(r0).xyxw);r0.xyw=nativeValue42.xyw;
vec4 nativeValue43=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).xyxw)+(-((C_cb12[7]).xyxz));r0.xyw=nativeValue44.xyw;
vec4 nativeValue45=(v2).yzwy;o3.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot(((r0).xywx).xyz,((C_cb12[4]).xyzx).xyz));r1.x=nativeValue46.x;
vec4 nativeValue47=vec4(dot(((r0).xywx).xyz,((C_cb12[5]).xyzx).xyz));r1.y=nativeValue47.y;
vec4 nativeValue48=vec4(dot(((r0).xywx).xyz,((C_cb12[6]).xyzx).xyz));r0.x=nativeValue48.x;
vec4 nativeValue49=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x4136e17fu,0x4136e17fu,0x4136e17fu,0x4136e17fu)));r0.x=nativeValue49.x;
vec4 nativeValue50=(uintBitsToFloat(uvec4(0x4136e17fu,0x4136e17fu,0x4136e17fu,0x4136e17fu)))/((r0).xxxx);r0.y=nativeValue50.y;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((r0).xxzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xz=nativeValue51.xz;
vec4 nativeValue52=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.z=nativeValue52.z;
vec4 nativeValue53=((r0).yyyy)*((r1).xyxx);r2.xy=nativeValue53.xy;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.w=nativeValue54.w;
vec4 nativeValue55=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));o4.xyzw=nativeValue55.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyz=o3.xyz;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
