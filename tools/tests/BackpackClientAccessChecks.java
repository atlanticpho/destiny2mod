package com.atlanticpho.destiny2mod.client.gui;

/** JDK-only provider contract checks; no Minecraft/bootstrap or optional-mod emulation. */
public final class BackpackClientAccessChecks {
    public static final class Provider {
        public static final String LABEL="provider";
        public int value;
        public Provider(int value){this.value=value;}
        public int get(){return value;}
        public void set(int next){value=next;}
        public String choice(String text){return "text:"+text;}
        public String choice(int number){return "int:"+number;}
        public String nullable(String text){return text==null?"null":text;}
        public static int array(int head,Object...tail){return head+tail.length;}
        public Child child(){return new Child(value);}
        public void fail(){throw new IllegalArgumentException("actual provider failure");}
    }
    public static final class Child {
        private final int value;
        Child(int value){this.value=value;}
        public int get(){return value;}
    }
    public static final class Unbound {public int get(){return 7;}}
    private static int checks;
    private static void check(boolean result,String message){checks++;if(!result)throw new AssertionError(message);}
    private static void failure(Runnable action,String text){
        try{action.run();throw new AssertionError("Expected failure: "+text);}
        catch(IllegalStateException expected){check(expected.getMessage().contains(text),"Explicit unsupported provider contract");}
    }
    public static void main(String[] args){
        failure(()->BackpackClientAccess.call(new Unbound(),"get"),"Unbound backpack provider API");
        var first=new Provider(3);var second=new Provider(9);final Object[] child={null};
        BackpackClientAccess.prepare(()->{
            BackpackClientAccess.bind(first);
            child[0]=BackpackClientAccess.call(first,"child");
        });
        check(BackpackClientAccess.call(first,"get").equals(3),"Bound receiver");
        check(BackpackClientAccess.call(second,"get").equals(9),"Binding does not capture another owner");
        check(BackpackClientAccess.call(first,"set",5)==null&&first.value==5,"Primitive argument and void result");
        check(BackpackClientAccess.call(first,"choice",7).equals("int:7"),"Primitive overload");
        check(BackpackClientAccess.call(first,"choice","x").equals("text:x"),"Reference overload");
        check(BackpackClientAccess.call(first,"nullable",(Object)null).equals("null"),"Nullable listener-style argument");
        check(BackpackClientAccess.call(Provider.class,"array",4,new Object[]{"a","b"}).equals(6),"Static fixed-arity varargs contract");
        check(BackpackClientAccess.field(first,"value").equals(5),"Instance field");
        check(BackpackClientAccess.field(Provider.class,"LABEL").equals("provider"),"Static field");
        check(((Provider)BackpackClientAccess.construct(Provider.class,11)).value==11,"Prepared constructor");
        check(BackpackClientAccess.call(child[0],"get").equals(3),"Actual returned concrete class bound during preparation");
        for(int n=0;n<1000;n++)check(BackpackClientAccess.call(second,"get").equals(9),"Prepared render reads");
        failure(()->BackpackClientAccess.call(first,"missing"),"Unsupported backpack provider method");
        failure(()->BackpackClientAccess.call(first,"set",(Object)null),"Unsupported backpack provider method");
        try{BackpackClientAccess.call(first,"fail");throw new AssertionError("Provider exception was hidden");}
        catch(IllegalArgumentException expected){check(expected.getMessage().equals("actual provider failure"),"Provider error retained");}
        failure(()->BackpackClientAccess.call(new Unbound(),"get"),"Unbound backpack provider API");
        System.out.println("Backpack client access checks: "+checks+" PASS");
    }
}
