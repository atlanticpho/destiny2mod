#version 430
uniform vec4 C_cb0[151];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12,out vec4 o13){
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
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v14).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v14).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeValue17=((r0).yxyy)*((v6).yxyy);r0.xy=nativeValue17.xy;
vec4 nativeValue18=((v5).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((C_cb1[0]).xyzx,(v5).xxxx,(r1).xyzx);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((C_cb1[2]).xyzx,(v5).zzzz,(r1).xyzx);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=(-((r1).xyzx))+((C_cb12[7]).xyzx);r2.xyz=nativeValue22.xyz;
vec4 nativeValue23=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue23.z;
vec4 nativeValue24=sqrt((r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=((v10).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.w=nativeValue25.w;
vec4 nativeValue26=fract((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=fma(-((r0).wwww),uintBitsToFloat(uvec4(0x3f800011u,0x3f800011u,0x3f800011u,0x3f800011u)),uintBitsToFloat(uvec4(0xbfd55558u,0xbfd55558u,0xbfd55558u,0xbfd55558u)));r1.w=nativeValue27.w;
vec4 nativeValue28=(-((r0).wwww))+((C_cb0[109]).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue29.w;
vec4 nativeValue30=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u)),(r1).wwww);r1.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.z=nativeValue32.z;
vec4 nativeValue33=sourceSat(sourceMin((r0).zzzz,(r1).wwww));r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).wwww)*((r0).zzzz);r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).zzzz)*((C_cb0[1]).yyyy);r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).zzzz)*((C_cb0[150]).xxxx);r0.z=nativeValue36.z;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v5).wwww))*0xffffffffu);r0.w=nativeValue37.w;
vec4 nativeValue38=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.z=nativeValue38.z;
vec4 nativeValue39=(r0).zzzz;o0.z=nativeValue39.z;
vec4 nativeAngle40=(v7).wwww;
vec4 nativeValue40=sin(nativeAngle40);r2.x=nativeValue40.x;
vec4 nativeValue41=cos(nativeAngle40);r3.x=nativeValue41.x;
vec4 nativeValue42=((r0).xyxx)*((r2).xxxx);r2.xy=nativeValue42.xy;
vec4 nativeValue43=fma((r0).yyyy,(r3).xxxx,-((r2).xxxx));r0.y=nativeValue43.y;
vec4 nativeValue44=fma((r0).xxxx,(r3).xxxx,(r2).yyyy);r0.x=nativeValue44.x;
vec4 nativeValue45=((v11).wwww)*((C_cb12[4]).xyzx);r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r2).xyzx,(r0).yyyy,(r1).xyzx);r2.xyz=nativeValue46.xyz;
vec4 nativeValue47=((v11).wwww)*((C_cb12[5]).xyzx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r3).xyxz,(r0).xxxx,(r2).xyxz);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=((r0).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma((C_cb12[0]).xyzw,(r0).xxxx,(r2).xyzw);r2.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((C_cb12[2]).xyzw,(r0).wwww,(r2).xyzw);r2.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r2).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=(r2).wwww;o0.w=nativeValue53.w;
vec4 nativeValue54=(-((r1).xyzx))+((r0).xywx);r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue56.x;
vec4 nativeValue57=inversesqrt((r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=fma((r1).xyxz,(r0).xxxx,-((C_cb12[6]).xyxz));r0.xyw=nativeValue58.xyw;
vec4 nativeValue59=fma((r0).xywx,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x00000000u)),(C_cb12[6]).xyzx);o1.xyz=nativeValue59.xyz;
vec4 nativeValue60=(v12).yyyy;o1.w=nativeValue60.w;
vec4 nativeValue61=(v0).xyzw;o3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=(v1).xyzw;o4.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=(v2).xyzw;o5.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(v3).xyzw;o6.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=(v7).xyzx;o7.xyz=nativeValue65.xyz;
vec4 nativeValue66=(v4).wwww;o7.w=nativeValue66.w;
vec4 nativeValue67=(v8).xyzw;o8.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=(v9).xyzw;o9.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(v10).yzwy;o10.xyz=nativeValue69.xyz;
vec4 nativeValue70=(v11).xxxx;o10.w=nativeValue70.w;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o11.xz=nativeValue71.xz;
vec4 nativeValue72=(v11).yyyz;o11.yw=nativeValue72.yw;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o12.xy=nativeValue73.xy;
vec4 nativeValue74=(v11).wwww;o12.z=nativeValue74.z;
vec4 nativeValue75=(v12).xxxx;o12.w=nativeValue75.w;
vec4 nativeValue76=((v12).xxxx)+((v12).yyyy);r0.x=nativeValue76.x;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan((r0).xxzx,uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xz=nativeValue77.xz;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).zzzz)));r0.x=nativeValue78.x;
vec4 nativeValue79=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o13.xyzw=nativeValue79.xyzw;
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
in vec4 Attribute_TEXCOORD10;
in vec4 Attribute_TEXCOORD11;
in vec4 Attribute_TEXCOORD12;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD13;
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
out vec4 Native_TEXCOORD12;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;vec4 o13;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v10.xyzw=(Attribute_TEXCOORD10).xyzw;v11.xyzw=(Attribute_TEXCOORD11).xyzw;v12.xyzw=(Attribute_TEXCOORD12).xyzw;v14.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12,o13);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD13.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyzw=o10.xyzw;Native_TEXCOORD11.xyzw=o11.xyzw;Native_TEXCOORD12.xyzw=o12.xyzw;gl_Position=vec4(o13.x,-o13.y,2.0*o13.z-o13.w,o13.w);}
