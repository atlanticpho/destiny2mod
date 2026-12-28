#version 430
uniform vec4 C_cb0[125];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4;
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
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v6).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v6).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeValue17=((r0).yxyy)+(uintBitsToFloat(uvec4(0x00000000u,0x3f4ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue17.xy;
vec4 nativeValue18=((r0).xyxx)*((C_cb0[11]).yxyy);r0.xy=nativeValue18.xy;
vec4 nativeAngle19=(v3).wwww;
vec4 nativeValue19=sin(nativeAngle19);r1.x=nativeValue19.x;
vec4 nativeValue20=cos(nativeAngle19);r2.x=nativeValue20.x;
vec4 nativeValue21=((r0).xxxy)*((r1).xxxx);r0.zw=nativeValue21.zw;
vec4 nativeValue22=fma((r0).xxxx,(r2).xxxx,(r0).wwww);r0.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).yyyy,(r2).xxxx,-((r0).zzzz));r0.y=nativeValue23.y;
vec4 nativeValue24=((v1).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb1[0]).xyzx,(v1).xxxx,(r1).xyzx);r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb1[2]).xyzx,(v1).zzzz,(r1).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue27.z;
vec4 nativeValue28=inversesqrt((r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).zzzz)*((r1).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=((v2).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((C_cb1[0]).xyzx,(v2).xxxx,(r2).xyzx);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((C_cb1[2]).xyzx,(v2).zzzz,(r2).xyzx);r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r2).xyzx)+((C_cb1[3]).xyzx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=(-((r2).xyzx))+((C_cb12[7]).xyzx);r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue35.z;
vec4 nativeValue36=inversesqrt((r0).zzzz);r0.w=nativeValue36.w;
vec4 nativeValue37=sqrt((r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).wwww)*((r3).xyzx);r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r1).yzxy)*((r3).zxyz);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r3).yzxy,(r1).zxyz,-((r4).xyzx));r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue41.w;
vec4 nativeValue42=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r1.x=nativeValue42.x;
vec4 nativeValue43=inversesqrt((r1).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=((r1).xxxx)*((r4).xyzx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r3).yzxy)*((r1).zxyz);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r1).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r1).xyzx)*((v4).zzzz);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=(r3).xyzx;o1.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r4).xyzx)*((v4).zzzz);r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r3).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r1).xyzx,(r0).xxxx,(r2).xyzx);r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r1).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((C_cb12[0]).xyzw,(r1).xxxx,(r2).xyzw);r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((C_cb12[2]).xyzw,(r1).zzzz,(r2).xyzw);r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=(r1).wwww;o0.w=nativeValue57.w;
vec4 nativeValue58=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue58.x;
vec4 nativeValue59=((v4).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.y=nativeValue59.y;
vec4 nativeValue60=fract((r0).yyyy);r0.y=nativeValue60.y;
vec4 nativeValue61=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r2.x=nativeValue61.x;
vec4 nativeValue62=(-((r0).yyyy))+((C_cb0[106]).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.y=nativeValue64.y;
vec4 nativeValue65=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r2).xxxx);r0.z=nativeValue65.z;
vec4 nativeValue66=sourceSat(sourceMin((r0).xxxx,(r0).zzzz));r0.x=nativeValue66.x;
vec4 nativeValue67=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue67.x;
vec4 nativeValue68=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[115]).xxxx);r0.y=nativeValue68.y;
vec4 nativeAngle69=(r0).yyyy;

vec4 nativeValue70=cos(nativeAngle69);r0.y=nativeValue70.y;
vec4 nativeValue71=(-((r0).yyyy))+(abs((r0).wwww));r0.z=nativeValue71.z;
vec4 nativeValue72=(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)))+((C_cb0[115]).xxxx);r0.w=nativeValue72.w;
vec4 nativeValue73=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r0.w=nativeValue73.w;
vec4 nativeAngle74=(r0).wwww;

vec4 nativeValue75=cos(nativeAngle74);r0.w=nativeValue75.w;
vec4 nativeValue76=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue76.y;
vec4 nativeValue77=sourceSat(((r0).zzzz)/((r0).yyyy));r0.y=nativeValue77.y;
vec4 nativeValue78=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((C_cb0[12]).yyyy);r0.x=nativeValue79.x;
vec4 nativeValue80=((r0).xxxx)*((C_cb0[124]).xxxx);r0.x=nativeValue80.x;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r0.y=nativeValue81.y;
vec4 nativeValue82=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue82.x;
vec4 nativeValue83=(r0).xxxx;o0.z=nativeValue83.z;
vec4 nativeValue84=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue84.x;
vec4 nativeValue85=(v0).xyzw;o3.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=(v3).xyzx;o4.xyz=nativeValue86.xyz;
vec4 nativeValue87=(v1).wwww;o4.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.xyz=nativeValue88.xyz;
vec4 nativeValue89=(v4).yyyy;o5.w=nativeValue89.w;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xy=nativeValue90.xy;
vec4 nativeValue91=(v4).zzzw;o6.zw=nativeValue91.zw;
vec4 nativeValue92=uintBitsToFloat(uvec4(lessThan((v4).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue92.y;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue93.x;
vec4 nativeValue94=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o7.xyzw=nativeValue94.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v6.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
