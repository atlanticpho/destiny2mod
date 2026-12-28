package com.atlanticpho.destiny2mod.resource.manager;

import com.google.gson.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Decoder for the native exporters’ pinned skill and weapon JSON.
 * Catalogs contain many copies of the same names, coordinates and material
 * literals. Keep a bounded document-local symbol table. Never share mutable
 * objects or arrays, and preserve the exact decimal text used by the native
 * constant readers. No reference to the input survives the parse.
 */
public final class PinnedJson {
    private final byte[] data;
    private final int[] starts;
    private final JsonPrimitive[] values;
    private int pos;
    private static final JsonPrimitive YES=new JsonPrimitive(true), NO=new JsonPrimitive(false);

    // Bound overlap between independent skill and weapon reload listeners.
    // Only materialization is serialized. No file, hashing, model compilation,
    // driver calls or future waits run under this lock.
    private static final Object CATALOG_PARSE=new Object();
    public static JsonObject catalog(byte[] data){
        synchronized(CATALOG_PARSE){return read(data);}
    }
    public static JsonObject read(byte[] data){
        var reader=new PinnedJson(data);
        if(data.length>=3&&data[0]==(byte)0xef&&data[1]==(byte)0xbb&&data[2]==(byte)0xbf)reader.pos=3;
        var root=reader.value(0).getAsJsonObject();
        if(reader.next()!=-1)throw reader.invalid();
        return root;
    }
    private PinnedJson(byte[] data){
        this.data=data;
        int size=Math.clamp(Integer.highestOneBit(data.length/32),16,8192);
        starts=new int[size];
        values=new JsonPrimitive[size];
    }
    private JsonSyntaxException invalid(){return new JsonSyntaxException("Invalid native JSON at byte "+pos);}
    private int next(){
        while(pos<data.length){
            int c=data[pos]&255;
            if(c!=32&&c!=10&&c!=13&&c!=9)return c;
            pos++;
        }
        return -1;
    }
    private boolean take(int c){
        if(next()!=c)return false;
        pos++;
        return true;
    }
    private JsonElement value(int depth){
        if(depth>256)throw invalid();
        int c=next();
        if(c=='"')return string();
        if(c=='{'){
            pos++;
            var out=new JsonObject();
            if(take('}'))return out;
            do{
                if(next()!='"')throw invalid();
                var key=string().getAsString();
                if(!take(':'))throw invalid();
                out.add(key,value(depth+1));
            }while(take(','));
            if(!take('}'))throw invalid();
            return out;
        }
        if(c=='['){
            pos++;
            if(take(']'))return new JsonArray();
            var out=new JsonArray(4);
            do{out.add(value(depth+1));}while(take(','));
            if(!take(']'))throw invalid();
            return out;
        }
        if(c=='t'){literal("true");return YES;}
        if(c=='f'){literal("false");return NO;}
        if(c=='n'){literal("null");return JsonNull.INSTANCE;}
        int begin=pos;
        if(c=='-')pos++;
        if(pos<data.length&&data[pos]=='0')pos++;else digits();
        if(pos<data.length&&data[pos]=='.'){pos++;digits();}
        if(pos<data.length&&(data[pos]=='e'||data[pos]=='E')){
            pos++;
            if(pos<data.length&&(data[pos]=='+'||data[pos]=='-'))pos++;
            digits();
        }
        return symbol(begin,pos,false);
    }
    private void literal(String text){
        for(int i=0;i<text.length();i++)
            if(pos>=data.length||data[pos++]!=text.charAt(i))throw invalid();
    }
    private void digits(){
        int p=pos;
        while(pos<data.length&&data[pos]>='0'&&data[pos]<='9')pos++;
        if(pos==p)throw invalid();
    }
    private JsonPrimitive string(){
        int begin=++pos;
        boolean escaped=false;
        while(pos<data.length){
            int c=data[pos++]&255;
            if(c=='"'){
                // A literal may contain embedded shader code or escaped UTF-16 units.
                if(escaped)return new JsonPrimitive(unescape(begin,pos-1));
                return symbol(begin,pos-1,true);
            }
            if(c=='\\'){escaped=true;pos++;}
            if(c<32)throw invalid();
        }
        throw invalid();
    }
    // Decode each UTF-8 run once. Reuse the decoded characters within this token
    // rather than opening a full JSON reader for every shader expression.
    private String unescape(int begin,int end){
        String value=new String(data,begin,end-begin,StandardCharsets.UTF_8);
        int first=value.indexOf('\\');
        var out=new StringBuilder(value.length());
        out.append(value,0,first);
        for(int i=first;i<value.length();i++){
            char c=value.charAt(i);
            if(c!='\\'){out.append(c);continue;}
            if(++i>=value.length())throw invalid();
            switch(value.charAt(i)){
                case '"','\\','/' -> out.append(value.charAt(i));
                case 'b' -> out.append('\b');
                case 'f' -> out.append('\f');
                case 'n' -> out.append('\n');
                case 'r' -> out.append('\r');
                case 't' -> out.append('\t');
                case 'u' -> {
                    int code=0;
                    for(int j=0;j<4;j++){
                        if(++i>=value.length())throw invalid();
                        int digit=Character.digit(value.charAt(i),16);
                        if(digit<0)throw invalid();
                        code=(code<<4)|digit;
                    }
                    out.append((char)code);
                }
                default -> throw invalid();
            }
        }
        return out.toString();
    }
    private JsonPrimitive symbol(int start,int end,boolean string){
        int n=end-start;
        int hash=string?1:0;
        for(int i=start;i<end;i++)hash=31*hash+data[i];
        int slot=(hash^(hash>>>16))&(values.length-1);
        JsonPrimitive match=values[slot];
        int prior=starts[slot];
        if(match!=null&&match.isString()==string&&prior+n<=data.length
                &&(prior+n==data.length||isEnd(data[prior+n],string))
                &&Arrays.equals(data,prior,prior+n,data,start,end))return match;
        String text=new String(data,start,n,StandardCharsets.UTF_8);
        var result=string?new JsonPrimitive(text):new JsonPrimitive(new JsonPrimitive(text).getAsNumber());
        starts[slot]=start;
        values[slot]=result;
        return result;
    }
    private static boolean isEnd(byte c,boolean string){
        return string?c=='"':c==','||c==']'||c=='}'||c<=32;
    }
}
