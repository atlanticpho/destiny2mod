package com.atlanticpho.destiny2mod.client.effects;

import java.util.*;

/** Arithmetic Molang subset used by the editable Snowstorm emitters (angles in degrees). */
public final class ParticleExpression {
    @FunctionalInterface public interface Expr { double eval(double[] variables); }
    public static Expr compile(String source) {
        if(source.length()>2048)throw new IllegalArgumentException("Particle expression too long");
        var p=new Parser(source);Expr result=p.sum();p.space();
        if(p.at!=source.length())throw p.error();return result;
    }
    private static final class Parser {
        final String s;int at,depth;
        Parser(String s){this.s=s.toLowerCase(Locale.ROOT);}
        IllegalArgumentException error(){return new IllegalArgumentException("Unsupported particle expression at "+at+": "+s);}
        void space(){while(at<s.length()&&Character.isWhitespace(s.charAt(at)))at++;}
        boolean eat(char c){space();if(at<s.length()&&s.charAt(at)==c){at++;return true;}return false;}
        Expr sum(){Expr a=product();while(true){if(eat('+')){Expr l=a,r=product();a=v->l.eval(v)+r.eval(v);}else if(eat('-')){Expr l=a,r=product();a=v->l.eval(v)-r.eval(v);}else return a;}}
        Expr product(){Expr a=atom();while(true){if(eat('*')){Expr l=a,r=atom();a=v->l.eval(v)*r.eval(v);}else if(eat('/')){Expr l=a,r=atom();a=v->l.eval(v)/r.eval(v);}else return a;}}
        Expr atom(){
            if(++depth>64)throw error();try{return value();}finally{depth--;}
        }
        Expr value(){
            if(eat('-')){Expr a=atom();return v->-a.eval(v);}if(eat('+'))return atom();
            if(eat('(')){Expr a=sum();if(!eat(')'))throw error();return a;}
            space();int start=at;
            if(at<s.length()&&(Character.isDigit(s.charAt(at))||s.charAt(at)=='.')){
                while(at<s.length()&&(Character.isDigit(s.charAt(at))||s.charAt(at)=='.'))at++;
                if(at<s.length()&&s.charAt(at)=='e'){at++;if(at<s.length()&&(s.charAt(at)=='+'||s.charAt(at)=='-'))at++;while(at<s.length()&&Character.isDigit(s.charAt(at)))at++;}
                double n=Double.parseDouble(s.substring(start,at));return v->n;
            }
            while(at<s.length()&&(Character.isLetterOrDigit(s.charAt(at))||s.charAt(at)=='.'||s.charAt(at)=='_'))at++;
            String name=s.substring(start,at).replace("variable.","v.");
            int index=switch(name){case "v.particle_age"->0;case "v.particle_lifetime"->1;case "v.particle_random_1"->2;case "v.particle_random_2"->3;case "v.particle_random_3"->4;case "v.particle_random_4"->5;case "v.emitter_age"->6;default->-1;};
            if(index>=0)return v->v[index];
            if(!eat('('))throw error();List<Expr> args=new ArrayList<>();args.add(sum());while(eat(','))args.add(sum());if(!eat(')'))throw error();
            Expr a=args.getFirst();
            if(args.size()==1)return switch(name){case "math.sin"->v->Math.sin(Math.toRadians(a.eval(v)));case "math.cos"->v->Math.cos(Math.toRadians(a.eval(v)));case "math.sqrt"->v->Math.sqrt(Math.max(0,a.eval(v)));case "math.abs"->v->Math.abs(a.eval(v));case "math.floor"->v->Math.floor(a.eval(v));default->throw error();};
            if(args.size()!=2)throw error();Expr b=args.get(1);
            return switch(name){case "math.min"->v->Math.min(a.eval(v),b.eval(v));case "math.max"->v->Math.max(a.eval(v),b.eval(v));case "math.pow"->v->Math.pow(a.eval(v),b.eval(v));default->throw error();};
        }
    }
    private ParticleExpression(){}
}
