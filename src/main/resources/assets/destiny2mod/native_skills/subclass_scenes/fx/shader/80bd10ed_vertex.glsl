#version 430
uniform vec4 C_cb0[107];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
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
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v7).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v7).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeValue17=((r0).yxyy)*(uintBitsToFloat(uvec4(0x40800000u,0x3d4ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue17.xy;
vec4 nativeAngle18=(v4).xxxx;
vec4 nativeValue18=sin(nativeAngle18);r1.x=nativeValue18.x;
vec4 nativeValue19=cos(nativeAngle18);r2.x=nativeValue19.x;
vec4 nativeValue20=((r0).xxxy)*((r1).xxxx);r0.zw=nativeValue20.zw;
vec4 nativeValue21=fma((r0).xxxx,(r2).xxxx,(r0).wwww);r1.x=nativeValue21.x;
vec4 nativeValue22=fma((r0).yyyy,(r2).xxxx,-((r0).zzzz));r0.x=nativeValue22.x;
vec4 nativeValue23=((v3).yyyy)*((C_cb1[1]).xxyz);r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=fma((C_cb1[0]).xxyz,(v3).xxxx,(r0).yyzw);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=fma((C_cb1[2]).xxyz,(v3).zzzz,(r0).yyzw);r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r0).yzwy)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue27.xyz;
vec4 nativeValue28=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((r2).xyzx).xyz));r1.w=nativeValue28.w;
vec4 nativeValue29=((v5).xxxx)*(uintBitsToFloat(uvec4(0x44c60000u,0x44c60000u,0x44c60000u,0x44c60000u)));r2.x=nativeValue29.x;
vec4 nativeValue30=((r1).wwww)/((r2).xxxx);r1.w=nativeValue30.w;
vec4 nativeValue31=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue31.w;
vec4 nativeValue32=((r1).wwww)*((v5).xxxx);r2.x=nativeValue32.x;
vec4 nativeValue33=((r1).wwww)*((r1).wwww);r1.w=nativeValue33.w;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).wwww);r1.w=nativeValue34.w;
vec4 nativeValue35=((r1).wwww)*((C_cb0[1]).yyyy);r1.w=nativeValue35.w;
vec4 nativeValue36=((r1).wwww)*((C_cb0[106]).xxxx);r1.w=nativeValue36.w;
vec4 nativeValue37=(-((r0).zzwy))+((C_cb12[7]).yyzx);r2.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r2).yzwy)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r2).zwyz,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),-((r3).xyzx));r3.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((r3).xyxx).xy,((r3).xyxx).xy));r3.w=nativeValue40.w;
vec4 nativeValue41=inversesqrt((r3).wwww);r3.w=nativeValue41.w;
vec4 nativeValue42=((r3).wwww)*((r3).xyzx);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r2).xxxx)*((r3).xyzx);r3.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r3).xyzx,(r0).xxxx,(r0).yzwy);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u));r1.yz=nativeValue45.yz;
vec4 nativeValue46=((r1).xxyx)*((r2).xxxx);r3.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r3).xyzx,(r1).zzxz,(r0).xyzx);r0.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r0).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((C_cb12[0]).xyzw,(r0).xxxx,(r3).xyzw);r3.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma((C_cb12[2]).xyzw,(r0).zzzz,(r3).xyzw);r3.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r3).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=(r0).wwww;o0.w=nativeValue53.w;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r1.x=nativeValue54.x;
vec4 nativeValue55=mix((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r1.x=nativeValue55.x;
vec4 nativeValue56=(r1).xxxx;o0.z=nativeValue56.z;
vec4 nativeValue57=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue57.x;
vec4 nativeValue58=vec4(dot(((r2).yzwy).xyz,((r2).yzwy).xyz));r1.y=nativeValue58.y;
vec4 nativeValue59=inversesqrt((r1).yyyy);r1.y=nativeValue59.y;
vec4 nativeValue60=((r1).yyyy)*((r2).wwyz);r1.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma(-((r1).wwww),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)),(r1).yyzw);r1.yzw=nativeValue61.yzw;
vec4 nativeValue62=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r2.x=nativeValue62.x;
vec4 nativeValue63=inversesqrt((r2).xxxx);r2.x=nativeValue63.x;
vec4 nativeValue64=((r1).yzwy)*((r2).xxxx);o1.xyz=nativeValue64.xyz;
vec4 nativeValue65=(v0).xyzw;o3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(v1).xyzw;o4.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(v4).zzzw;o5.xw=nativeValue67.xw;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.yz=nativeValue68.yz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xy=nativeValue69.xy;
vec4 nativeValue70=(v5).xxxy;o6.zw=nativeValue70.zw;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((v5).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue71.y;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r1.x=nativeValue72.x;
vec4 nativeValue73=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o7.xyzw=nativeValue73.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v7.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
