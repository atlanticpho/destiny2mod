#version 430
uniform vec4 C_cb0[144];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[4];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12){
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
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v12).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v12).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeValue17=((v7).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue17.z;
vec4 nativeValue18=fract((r0).zzzz);r0.z=nativeValue18.z;
vec4 nativeValue19=vec4(dot(((r0).zzzz).xy,((C_cb0[104]).xxxx).xy));r0.w=nativeValue19.w;
vec4 nativeValue20=(-((r0).zzzz))+((C_cb0[110]).xxxx);r0.z=nativeValue20.z;
vec4 nativeValue21=((r0).yxzy)+(uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3f800000u,0x00000000u)));r0.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.z=nativeValue22.z;
vec4 nativeValue23=(-((r0).wwww))+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue23.w;
vec4 nativeValue24=((v4).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb1[0]).xyzx,(v4).xxxx,(r1).xyzx);r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb1[2]).xyzx,(v4).zzzz,(r1).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=(-((r1).xyzx))+((C_cb12[7]).xyzx);r2.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r1.w=nativeValue29.w;
vec4 nativeValue30=sqrt((r1).wwww);r1.w=nativeValue30.w;
vec4 nativeValue31=fma((r1).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.w=nativeValue32.w;
vec4 nativeValue33=sourceSat(sourceMin((r0).wwww,(r1).wwww));r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).zzzz)*((r0).wwww);r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).zzzz)*((C_cb0[9]).yyyy);r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).zzzz)*((C_cb0[143]).xxxx);r0.z=nativeValue36.z;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v4).wwww))*0xffffffffu);r0.w=nativeValue37.w;
vec4 nativeValue38=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.z=nativeValue38.z;
vec4 nativeValue39=(r0).zzzz;o0.z=nativeValue39.z;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue40.z;
vec4 nativeValue41=fma((v9).yyyy,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v5).wwww);r0.w=nativeValue41.w;
vec4 nativeAngle42=(r0).wwww;
vec4 nativeValue42=sin(nativeAngle42);r2.x=nativeValue42.x;
vec4 nativeValue43=cos(nativeAngle42);r3.x=nativeValue43.x;
vec4 nativeValue44=((r0).xyxx)*((r2).xxxx);r2.xy=nativeValue44.xy;
vec4 nativeValue45=fma((r0).yyyy,(r3).xxxx,-((r2).xxxx));r0.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).xxxx,(r3).xxxx,(r2).yyyy);r0.x=nativeValue46.x;
vec4 nativeValue47=((v8).zzzz)*((C_cb12[4]).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r2).xyzx,(r0).yyyy,(r1).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((v8).zzzz)*((C_cb12[5]).xyzx);r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r3).xyxz,(r0).xxxx,(r2).xyxz);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r0).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((C_cb12[0]).xyzw,(r0).xxxx,(r2).xyzw);r2.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((C_cb12[2]).xyzw,(r0).wwww,(r2).xyzw);r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r2).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=(r2).wwww;o0.w=nativeValue55.w;
vec4 nativeValue56=((v8).zzzz)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.w=nativeValue56.w;
vec4 nativeValue57=fma(-((C_cb12[4]).xyzx),(r1).wwww,(r0).xywx);r3.xyz=nativeValue57.xyz;
vec4 nativeValue58=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r1).xyxz))+((r3).xyxz);r0.xyw=nativeValue59.xyw;
vec4 nativeValue60=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.x=nativeValue60.x;
vec4 nativeValue61=inversesqrt((r1).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=fma((r0).xyxw,(r1).xxxx,-((C_cb12[6]).xyxz));r0.xyw=nativeValue62.xyw;
vec4 nativeValue63=fma((r0).xywx,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x00000000u)),(C_cb12[6]).xyzx);o1.xyz=nativeValue63.xyz;
vec4 nativeValue64=(v0).xyzw;o3.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=(v1).xyzw;o4.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(v2).xyzw;o5.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(v5).xyzx;o6.xyz=nativeValue67.xyz;
vec4 nativeValue68=(v3).wwww;o6.w=nativeValue68.w;
vec4 nativeValue69=(v6).xyzw;o7.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=(v7).yzwy;o8.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.w=nativeValue71.w;
vec4 nativeValue72=(v8).xxxy;o9.xw=nativeValue72.xw;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.yz=nativeValue73.yz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o10.xyz=nativeValue74.xyz;
vec4 nativeValue75=(v8).zzzz;o10.w=nativeValue75.w;
vec4 nativeValue76=(v8).wwww;o11.x=nativeValue76.x;
vec4 nativeValue77=(v9).xxxx;o11.y=nativeValue77.y;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan((v8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue78.x;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).zzzz)));r0.x=nativeValue79.x;
vec4 nativeValue80=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o12.xyzw=nativeValue80.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
in vec4 Attribute_TEXCOORD7;
in vec4 Attribute_TEXCOORD8;
in vec4 Attribute_TEXCOORD9;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD9;
out vec4 Native_TEXCOORD10;
out vec4 Native_TEXCOORD11;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v12.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyzw=o10.xyzw;Native_TEXCOORD11.xy=o11.xy;gl_Position=vec4(o12.x,-o12.y,2.0*o12.z-o12.w,o12.w);}
