#version 430
uniform vec4 C_cb0[121];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5;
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
vec4 nativeValue17=((r0).yxyy)+(uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue17.xy;
vec4 nativeValue18=(v2).zzzz;r1.x=nativeValue18.x;
vec4 nativeValue19=((v2).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue19.z;
vec4 nativeValue20=((v0).yyyy)*((C_cb1[1]).yzxy);r2.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((C_cb1[0]).yzxy,(v0).xxxx,(r2).xyzx);r2.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb1[2]).yzxy,(v0).zzzz,(r2).xyzx);r2.xyz=nativeValue22.xyz;
vec4 nativeValue23=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.w=nativeValue23.w;
vec4 nativeValue24=inversesqrt((r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue25.xyz;
vec4 nativeValue26=((v1).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[0]).xyzx,(v1).xxxx,(r3).xyzx);r3.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[2]).xyzx,(v1).zzzz,(r3).xyzx);r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=(-((r3).xyzx))+((C_cb12[7]).xyzx);r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.w=nativeValue31.w;
vec4 nativeValue32=inversesqrt((r0).wwww);r1.z=nativeValue32.z;
vec4 nativeValue33=sqrt((r0).wwww);r0.w=nativeValue33.w;
vec4 nativeValue34=((r1).zzzz)*((r4).xyzx);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((r2).zxyz).xyz,((r4).xyzx).xyz));r1.z=nativeValue35.z;
vec4 nativeValue36=log2(abs((r1).zzzz));r1.w=nativeValue36.w;
vec4 nativeValue37=(abs((r1).zzzz))+(uintBitsToFloat(uvec4(0xbf7746eau,0xbf7746eau,0xbf7746eau,0xbf7746eau)));r1.z=nativeValue37.z;
vec4 nativeValue38=sourceSat(((r1).zzzz)*(uintBitsToFloat(uvec4(0xc1863002u,0xc1863002u,0xc1863002u,0xc1863002u))));r1.z=nativeValue38.z;
vec4 nativeValue39=((r1).wwww)*(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)));r1.w=nativeValue39.w;
vec4 nativeValue40=exp2((r1).wwww);r1.w=nativeValue40.w;
vec4 nativeValue41=fma((r1).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue41.y;
vec4 nativeValue42=((r1).xyxx)*((C_cb0[12]).yxyy);r1.xy=nativeValue42.xy;
vec4 nativeValue43=((r0).xyxx)*((r1).xyxx);r0.xy=nativeValue43.xy;
vec4 nativeAngle44=(v2).xxxx;
vec4 nativeValue44=sin(nativeAngle44);r1.x=nativeValue44.x;
vec4 nativeValue45=cos(nativeAngle44);r5.x=nativeValue45.x;
vec4 nativeValue46=((r0).xyxx)*((r1).xxxx);r1.xy=nativeValue46.xy;
vec4 nativeValue47=fma((r0).yyyy,(r5).xxxx,-((r1).xxxx));r0.y=nativeValue47.y;
vec4 nativeValue48=fma((r0).xxxx,(r5).xxxx,(r1).yyyy);r0.x=nativeValue48.x;
vec4 nativeValue49=((r2).xyxz)*((r4).zxzy);r1.xyw=nativeValue49.xyw;
vec4 nativeValue50=fma((r4).yzyx,(r2).yzyx,-((r1).xyxw));r1.xyw=nativeValue50.xyw;
vec4 nativeValue51=vec4(dot(((r1).xywx).xyz,((r1).xywx).xyz));r0.z=nativeValue51.z;
vec4 nativeValue52=inversesqrt((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)*((r1).xyxw);r1.xyw=nativeValue53.xyw;
vec4 nativeValue54=((r4).yzxy)*((r1).wxyw);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r1).ywxy,(r4).zxyz,-((r2).xyzx));r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r0).xxxx)*((r1).xyxw);r1.xyw=nativeValue56.xyw;
vec4 nativeValue57=(r4).xyzx;o1.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r0).yyyy)*((r2).xyzx);r0.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r0).xyzx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x00000000u)),(r3).xyzx);r0.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r1).xywx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x00000000u)),(r0).xyzx);r0.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r0).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((C_cb12[0]).xyzw,(r0).xxxx,(r2).xyzw);r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((C_cb12[2]).xyzw,(r0).zzzz,(r2).xyzw);r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r2).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(r2).wwww;o0.w=nativeValue66.w;
vec4 nativeValue67=((v2).yyyy)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.x=nativeValue67.x;
vec4 nativeValue68=fract((r0).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)*((C_cb0[99]).xxxx);r0.y=nativeValue69.y;
vec4 nativeValue70=(-((r0).xxxx))+((C_cb0[105]).xxxx);r0.x=nativeValue70.x;
vec4 nativeValue71=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue71.x;
vec4 nativeValue72=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.x=nativeValue72.x;
vec4 nativeValue73=fma(-((r0).yyyy),(C_cb0[109]).xxxx,(C_cb0[109]).yyyy);r0.y=nativeValue73.y;
vec4 nativeValue74=sourceSat(fma((r0).wwww,(C_cb0[109]).xxxx,(r0).yyyy));r0.y=nativeValue74.y;
vec4 nativeValue75=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue75.x;
vec4 nativeValue76=((r1).zzzz)*((r0).xxxx);r0.x=nativeValue76.x;
vec4 nativeValue77=((r0).xxxx)*((C_cb0[13]).xxxx);r0.x=nativeValue77.x;
vec4 nativeValue78=((r0).xxxx)*((C_cb0[120]).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v1).wwww))*0xffffffffu);r0.y=nativeValue79.y;
vec4 nativeValue80=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue80.x;
vec4 nativeValue81=(r0).xxxx;o0.z=nativeValue81.z;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue82.x;
vec4 nativeValue83=(v2).wwww;o1.w=nativeValue83.w;
vec4 nativeValue84=uintBitsToFloat(uvec4(lessThan((v2).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue84.y;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue85.x;
vec4 nativeValue86=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o3.xyzw=nativeValue86.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD3.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;gl_Position=vec4(o3.x,-o3.y,2.0*o3.z-o3.w,o3.w);}
