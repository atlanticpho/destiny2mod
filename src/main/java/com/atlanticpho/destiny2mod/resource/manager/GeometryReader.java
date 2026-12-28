package com.atlanticpho.destiny2mod.resource.manager;

import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.Reader;
import java.util.Arrays;
import static com.google.gson.stream.JsonToken.*;

/**
 * Streaming token source for shipped geometry, pose banks and animation tracks. Gson still binds the
 * same POJOs and adapters. Decimal vectors and triangle indices can consume
 * slices of the input instead of allocating a String per component. Never used
 * for arbitrary map keys, third party packs or general Gson deserialization.
 */
public final class GeometryReader extends JsonReader implements CharSequence {
    private final Reader source;
    private char[] buffer=new char[16384];
    private int position,limit,start;
    private boolean eof;
    private JsonToken token;
    private String text;
    private String expectedName;
    private static final byte ROOT=0, DONE=1, OBJECT=2, MEMBER=3, VALUE=4, ARRAY=5, ELEMENT=6;
    private byte[] state=new byte[32];
    private int depth;

    public GeometryReader(Reader source) {
        super(source);
        this.source=source;
    }
    private JsonSyntaxException invalid(){return new JsonSyntaxException("Invalid geometry JSON at nesting level "+depth);}
    private int current() throws IOException {
        if(position<limit)return buffer[position];
        if(eof)return -1;
        if(start>0){
            System.arraycopy(buffer,start,buffer,0,limit-start);
            position-=start;
            limit-=start;
            start=0;
        }
        if(limit==buffer.length)buffer=Arrays.copyOf(buffer,limit*2);
        int n=source.read(buffer,limit,buffer.length-limit);
        if(n<0){eof=true;return -1;}
        limit+=n;
        return buffer[position];
    }
    private int space() throws IOException {
        for(;;){
            start=position;
            int ch=current();
            if(ch!=' '&&ch!='\r'&&ch!='\n'&&ch!='\t')return ch;
            position++;
        }
    }
    private void push(byte type){
        if(++depth>=state.length)state=Arrays.copyOf(state,state.length*2);
        state[depth]=type;
    }
    private void string()throws IOException {
        position++;
        start=position;
        boolean escaped=false;
        java.util.List<String> pieces=null;
        for(;;){
            // Packed control channels can contain multi-MiB ASCII strings. Keep
            // the tokenizer window bounded instead of doubling a UTF-16 array.
            if(position==limit&&position-start>=8192){
                if(pieces==null)pieces=new java.util.ArrayList<>();
                pieces.add(new String(buffer,start,position-start));
                start=position;
            }
            int c=current();
            if(c<32)throw invalid();
            if(c=='"')break;
            if(c=='\\'){
                escaped=true;
                position++;
                if(current()<0)throw invalid();
            }
            position++;
        }
        // Adjacent animation tracks usually use the same timestamp keys.
        if(pieces!=null){
            pieces.add(new String(buffer,start,position-start));
            text=String.join("",pieces);
        }else if(!escaped && expectedName!=null && expectedName.length()==position-start
                && equalsSlice(expectedName))text=expectedName;
        else text=new String(buffer,start,position-start);
        if(escaped)text=JsonParser.parseString("\""+text+"\"").getAsString();
        position++;
    }
    private boolean equalsSlice(String name){
        for(int i=0;i<name.length();i++)if(buffer[start+i]!=name.charAt(i))return false;
        return true;
    }
    public boolean hasNextName(String previous)throws IOException {
        expectedName=previous;
        try{return hasNext();}finally{expectedName=null;}
    }
    private void literal(String word)throws IOException {
        for(int i=0;i<word.length();i++){
            if(current()!=word.charAt(i))throw invalid();
            position++;
        }
        text=word;
    }
    private void digits()throws IOException {
        int c=current();
        if(c<'0'||c>'9')throw invalid();
        do{position++;c=current();}while(c>='0'&&c<='9');
    }
    private void number()throws IOException {
        if(current()=='-')position++;
        if(current()=='0')position++;
        else digits();
        if(current()=='.'){position++;digits();}
        if(current()=='e'||current()=='E'){
            position++;
            if(current()=='+'||current()=='-')position++;
            digits();
        }
    }
    @Override public JsonToken peek()throws IOException{
        if(token!=null)return token;
        int ch=space();
        switch(state[depth]){
            case ROOT -> {
                if(ch==0xfeff){position++;ch=space();}
                state[depth]=DONE;
            }
            case DONE -> {
                if(ch!=-1)throw invalid();
                return token=END_DOCUMENT;
            }
            case OBJECT,MEMBER -> {
                if(ch=='}'){position++;return token=END_OBJECT;}
                if(state[depth]==MEMBER){
                    if(ch!=',')throw invalid();
                    position++;
                    ch=space();
                }
                if(ch!='"')throw invalid();
                string();
                state[depth]=VALUE;
                return token=NAME;
            }
            case VALUE -> {
                if(ch!=':')throw invalid();
                position++;
                ch=space();
                state[depth]=MEMBER;
            }
            case ARRAY,ELEMENT -> {
                if(ch==']'){position++;return token=END_ARRAY;}
                if(state[depth]==ELEMENT){
                    if(ch!=',')throw invalid();
                    position++;
                    ch=space();
                }
                state[depth]=ELEMENT;
            }
        }
        return token=switch(ch){
            case '[' -> {position++;yield BEGIN_ARRAY;}
            case '{' -> {position++;yield BEGIN_OBJECT;}
            case '"' -> {string();yield STRING;}
            case 't' -> {literal("true");yield BOOLEAN;}
            case 'f' -> {literal("false");yield BOOLEAN;}
            case 'n' -> {literal("null");yield NULL;}
            default -> {number();yield NUMBER;}
        };
    }
    private void take(JsonToken kind)throws IOException {
        if(peek()!=kind)throw invalid();
        token=null;
    }
    @Override public void beginObject()throws IOException{take(BEGIN_OBJECT);push(OBJECT);}
    @Override public void endObject()throws IOException{take(END_OBJECT);depth--;}
    @Override public void beginArray()throws IOException{take(BEGIN_ARRAY);push(ARRAY);}
    @Override public void endArray()throws IOException{take(END_ARRAY);depth--;}
    @Override public boolean hasNext()throws IOException{
        JsonToken t=peek();
        return t!=END_OBJECT&&t!=END_ARRAY&&t!=END_DOCUMENT;
    }
    @Override public void nextNull()throws IOException{take(NULL);}
    private String consumeText(){String value=text;text=null;return value;}
    @Override public boolean nextBoolean()throws IOException{take(BOOLEAN);return "true".equals(consumeText());}
    @Override public String nextName()throws IOException{take(NAME);return consumeText();}
    @Override public String nextString()throws IOException{
        if(peek()==NUMBER){token=null;return toString();}
        take(STRING);return consumeText();
    }
    @Override public double nextDouble()throws IOException{return Double.parseDouble(nextString());}
    @Override public long nextLong()throws IOException{return Long.parseLong(nextString());}
    @Override public int nextInt()throws IOException{
        if(peek()==NUMBER && length()<=9 && buffer[start]!='-'){
            int value=0;
            for(int i=start;i<position;i++){
                int digit=buffer[i]-'0';
                if(digit<0||digit>9)return integral();
                value=value*10+digit;
            }
            token=null;
            return value;
        }
        return integral();
    }
    private int integral()throws IOException{
        double v=nextDouble();
        if((int)v!=v)throw invalid();
        return (int)v;
    }
    public float nextFloat(boolean viaDouble)throws IOException{
        if(peek()!=NUMBER)return ResourceNumbers.decimal(nextString(),viaDouble);
        token=null;
        return ResourceNumbers.decimalSlice(this,viaDouble);
    }
    @Override public void skipValue()throws IOException{
        switch(peek()){
            case BEGIN_ARRAY -> {beginArray();while(hasNext())skipValue();endArray();}
            case BEGIN_OBJECT -> {beginObject();while(hasNext()){nextName();skipValue();}endObject();}
            case END_DOCUMENT,END_ARRAY,END_OBJECT -> throw invalid();
            default -> {token=null;text=null;}
        }
    }
    @Override public int length(){return position-start;}
    @Override public char charAt(int i){return buffer[start+i];}
    @Override public CharSequence subSequence(int a,int b){return new String(buffer,start+a,b-a);}
    @Override public String toString(){return new String(buffer,start,length());}
}
