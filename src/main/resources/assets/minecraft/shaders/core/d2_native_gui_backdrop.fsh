#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec2 SourceSize;
uniform vec2 TextureSize;
uniform vec2 SecondSize;
uniform vec2 SecondTextureSize;
uniform vec2 Direction;
uniform vec4 Weight0;
uniform vec4 Weight1;
uniform vec4 Offset0;
uniform vec4 Offset1;
uniform int TapCount;
uniform int Mode;
uniform float MixWeight;
in vec2 uv;
out vec4 fragColor;
vec4 source(vec2 pixel){return texture(Sampler0,clamp(pixel,vec2(0.5),SourceSize-0.5)/TextureSize);}
void main(){
    if(Mode==2){
        vec4 original=texture(Sampler1,clamp(uv*SecondSize,vec2(0.5),SecondSize-0.5)/SecondTextureSize);
        fragColor=mix(original,source(uv*SourceSize),MixWeight);
    }else if(Mode==1){
        vec4 second=texture(Sampler1,clamp(uv*SecondSize,vec2(0.5),SecondSize-0.5)/SecondTextureSize);
        fragColor=source(uv*SourceSize)*MixWeight+second*(1.0-MixWeight);
    }else{
        vec4 sum=vec4(0.0);
        for(int i=0;i<TapCount;i++){
            float weight=i<4?Weight0[i]:Weight1[i-4];
            float offset=i<4?Offset0[i]:Offset1[i-4];
            sum+=source(uv*SourceSize+Direction*offset)*weight;
        }
        fragColor=sum;
    }
}
