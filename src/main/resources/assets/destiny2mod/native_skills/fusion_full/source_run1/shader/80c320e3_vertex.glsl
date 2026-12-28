#version 430
uniform vec4 C_cb0[137];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12){
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue17=((r0).yxyy)+((v4).yxyy);r0.xy=nativeValue17.xy;
vec4 nativeValue18=((r0).xyxx)*((v5).yxyy);r0.xy=nativeValue18.xy;
vec4 nativeValue19=((v5).wwww)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue19.z;
vec4 nativeValue20=fract((r0).zzzz);r0.z=nativeValue20.z;
vec4 nativeValue21=(-((r0).zzzz))+((C_cb0[104]).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).zzzz)*((C_cb0[98]).xxxx);r0.z=nativeValue22.z;
vec4 nativeValue23=fma(-((r0).zzzz),uintBitsToFloat(uvec4(0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u)),uintBitsToFloat(uvec4(0xbfaaaaa8u,0xbfaaaaa8u,0xbfaaaaa8u,0xbfaaaaa8u)));r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.w=nativeValue25.w;
vec4 nativeValue26=((v3).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[0]).xyzx,(v3).xxxx,(r1).xyzx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[2]).xyzx,(v3).zzzz,(r1).xyzx);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=(-((r1).xyzx))+((C_cb12[7]).xyzx);r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r1.w=nativeValue31.w;
vec4 nativeValue32=sqrt((r1).wwww);r2.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r1).wwww);r1.w=nativeValue33.w;
vec4 nativeValue34=((r1).wwww)*((r2).xyzx);r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r2).wwww,uintBitsToFloat(uvec4(0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u,0x3e2aaac1u)),(r0).zzzz);r0.z=nativeValue35.z;
vec4 nativeValue36=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.w=nativeValue36.w;
vec4 nativeValue37=sourceSat(sourceMin((r0).zzzz,(r1).wwww));r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).wwww)*((r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=((C_cb0[113]).xxxx)+((C_cb0[114]).xxxx);r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r0.w=nativeValue40.w;
vec4 nativeAngle41=(r0).wwww;

vec4 nativeValue42=cos(nativeAngle41);r0.w=nativeValue42.w;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[113]).xxxx);r1.w=nativeValue43.w;
vec4 nativeAngle44=(r1).wwww;

vec4 nativeValue45=cos(nativeAngle44);r1.w=nativeValue45.w;
vec4 nativeValue46=((r0).wwww)+(-((r1).wwww));r0.w=nativeValue46.w;
vec4 nativeValue47=((v2).yyyy)*((C_cb1[1]).zxyz);r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb1[0]).zxyz,(v2).xxxx,(r4).xyzx);r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((C_cb1[2]).zxyz,(v2).zzzz,(r4).xyzx);r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r2.w=nativeValue50.w;
vec4 nativeValue51=inversesqrt((r2).wwww);r2.w=nativeValue51.w;
vec4 nativeValue52=((r2).wwww)*((r4).xyzx);r4.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((r3).zxyz).xyz,((r4).xyzx).xyz));r2.w=nativeValue53.w;
vec4 nativeValue54=(-((r1).wwww))+(abs((r2).wwww));r1.w=nativeValue54.w;
vec4 nativeValue55=sourceSat(((r1).wwww)/((r0).wwww));r0.w=nativeValue55.w;
vec4 nativeValue56=((r0).wwww)*((r0).zzzz);r0.z=nativeValue56.z;
vec4 nativeValue57=((r0).zzzz)*((C_cb0[9]).yyyy);r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).zzzz)*((C_cb0[136]).xxxx);r0.z=nativeValue58.z;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v3).wwww))*0xffffffffu);r0.w=nativeValue59.w;
vec4 nativeValue60=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.z=nativeValue60.z;
vec4 nativeValue61=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));o0.z=nativeValue61.z;
vec4 nativeAngle62=(v4).wwww;
vec4 nativeValue62=sin(nativeAngle62);r3.x=nativeValue62.x;
vec4 nativeValue63=cos(nativeAngle62);r5.x=nativeValue63.x;
vec4 nativeValue64=((r0).xyxx)*((r3).xxxx);r3.xy=nativeValue64.xy;
vec4 nativeValue65=fma((r0).xxxx,(r5).xxxx,(r3).yyyy);r0.x=nativeValue65.x;
vec4 nativeValue66=fma((r0).yyyy,(r5).xxxx,-((r3).xxxx));r0.y=nativeValue66.y;
vec4 nativeValue67=((r4).yzxy)*((v11).yyyy);r3.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r3).xyzx,(r0).yyyy,(r1).xyzx);r3.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r2).xyzx)*((r4).xyzx);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r2).zxyz,(r4).yzxy,-((r5).xyzx));r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue71.y;
vec4 nativeValue72=inversesqrt((r0).yyyy);r0.y=nativeValue72.y;
vec4 nativeValue73=((r0).yyyy)*((r2).xyzx);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r2).zxyz)*((v11).yyyy);r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r5).xyxz,(r0).xxxx,(r3).xyxz);r0.xyw=nativeValue75.xyw;
vec4 nativeValue76=((r0).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((C_cb12[0]).xyzw,(r0).xxxx,(r3).xyzw);r3.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((C_cb12[2]).xyzw,(r0).wwww,(r3).xyzw);r3.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r3).xyzw)+((C_cb12[3]).xyzw);r3.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=(r3).wwww;o0.w=nativeValue80.w;
vec4 nativeValue81=((r2).xyzx)*((r4).xyzx);r5.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r4).zxyz,(r2).yzxy,-((r5).xyzx));r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=((v5).xyxx)*((v11).yyyy);r6.xy=nativeValue83.xy;
vec4 nativeValue84=((r6).xyxx)*((v4).xyxx);r6.xy=nativeValue84.xy;
vec4 nativeValue85=fma(-((r4).yzxy),(r6).xxxx,(r0).xywx);r4.xyz=nativeValue85.xyz;
vec4 nativeValue86=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma(-((r2).zxzy),(r6).yyyy,(r4).xyxz);r0.xyw=nativeValue87.xyw;
vec4 nativeValue88=(-((r1).xyxz))+((r0).xyxw);r0.xyw=nativeValue88.xyw;
vec4 nativeValue89=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.x=nativeValue89.x;
vec4 nativeValue90=inversesqrt((r1).xxxx);r1.x=nativeValue90.x;
vec4 nativeValue91=fma((r0).xyxw,(r1).xxxx,-((r5).xyxz));r0.xyw=nativeValue91.xyw;
vec4 nativeValue92=fma((r0).xywx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);o1.xyz=nativeValue92.xyz;
vec4 nativeValue93=(v0).xyzw;o3.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=(v1).xyzw;o4.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=(v6).xyzx;o5.xyz=nativeValue95.xyz;
vec4 nativeValue96=(v2).wwww;o5.w=nativeValue96.w;
vec4 nativeValue97=(v7).xyzw;o6.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=(v8).xyzw;o7.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=(v6).wwww;o8.x=nativeValue99.x;
vec4 nativeValue100=(v9).xxyz;o8.yzw=nativeValue100.yzw;
vec4 nativeValue101=(v9).wwww;o9.x=nativeValue101.x;
vec4 nativeValue102=(v10).xxyz;o9.yzw=nativeValue102.yzw;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o10.x=nativeValue103.x;
vec4 nativeValue104=(v10).wwww;o10.y=nativeValue104.y;
vec4 nativeValue105=(v11).xxxy;o10.zw=nativeValue105.zw;
vec4 nativeValue106=(v11).zwzz;o11.xy=nativeValue106.xy;
vec4 nativeValue107=(v12).xxxx;o11.z=nativeValue107.z;
vec4 nativeValue108=((v11).zzzz)+((v11).wwww);r0.x=nativeValue108.x;
vec4 nativeValue109=uintBitsToFloat(uvec4(lessThan((r0).xxzx,uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xz=nativeValue109.xz;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).zzzz)));r0.x=nativeValue110.x;
vec4 nativeValue111=mix((r3).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o12.xyzw=nativeValue111.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v10.xyzw=(Attribute_TEXCOORD10).xyzw;v11.xyzw=(Attribute_TEXCOORD11).xyzw;v12.xyzw=(Attribute_TEXCOORD12).xyzw;v14.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyzw=o10.xyzw;Native_TEXCOORD11.xyz=o11.xyz;gl_Position=vec4(o12.x,-o12.y,2.0*o12.z-o12.w,o12.w);}
