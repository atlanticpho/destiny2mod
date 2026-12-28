package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Pure ownership/behavior checks: one fixed definition, independent live
 * parameter interpolation, event queues and weighted choices per session. */
public final class NativeAnimationDefinitionChecks {
    private static int checks;
    private static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
    private static void same(float actual,float expected){check(Math.abs(actual-expected)<1e-6f,actual+" != "+expected);}
    private static JsonArray vector(float value){var out=new JsonArray();for(int i=0;i<4;i++)out.add(value);return out;}
    private static JsonObject row(String key,int namespace,String status){
        var out=new JsonObject();out.addProperty("key",key);out.addProperty("namespace",namespace);out.addProperty("status",status);return out;
    }
    private static void property(JsonObject rows,String key,String property){
        var out=row(key,1,"property_input");out.addProperty("property_hash",property);rows.add(key,out);
    }
    private static JsonObject program(){
        var root=new JsonObject();var rows=new JsonObject();root.add("parameters",rows);
        property(rows,"1:P","P");property(rows,"1:RANDOM","0B440DA9");property(rows,"1:AIM","43A361CE");property(rows,"1:FIRING","FB2E53BC");
        var constant=row("1:C",1,"expression");constant.addProperty("expression_status","decoded");
        var literal=new JsonObject();literal.addProperty("op","constant");literal.add("value",vector(2));constant.add("expression",literal);rows.add("1:C",constant);
        var sum=row("1:SUM",1,"expression");sum.addProperty("expression_status","decoded");
        var dependencies=new JsonArray();dependencies.add("1:C");dependencies.add("1:P");sum.add("dependencies",dependencies);
        var expression=new JsonObject();expression.addProperty("op","add");var args=new JsonArray();
        for(String key:List.of("1:C","1:P")){var input=new JsonObject();input.addProperty("op","input");input.addProperty("hash",key);args.add(input);}
        expression.add("args",args);sum.add("expression",expression);rows.add("1:SUM",sum);
        for(int mode:List.of(1,3)){
            String key=mode==1?"1:SMOOTH":"1:INERTIA";property(rows,key,"P");var data=rows.getAsJsonObject(key);
            var interpolation=new JsonObject();interpolation.addProperty("execution_recovered",true);interpolation.addProperty("mode",mode);
            var rate=new JsonArray();rate.add(1);interpolation.add(mode==1?"rates":"accelerations",rate);
            if(mode==3)interpolation.addProperty("reset_opposing_velocity",true);data.add("interpolation",interpolation);
            var fallback=new JsonObject();fallback.addProperty("execution_recovered",true);fallback.addProperty("algorithm","previous_or_default");
            fallback.addProperty("initialization_common_to_vector_fallbacks",true);fallback.add("initial_value_raw",vector(0));fallback.add("value_raw",vector(0));data.add("fallback",fallback);
        }
        var action=row("0:ACTION",0,"action_input");action.addProperty("input_hash","ACTION");rows.add("0:ACTION",action);return root;
    }
    private static JsonObject routes(){
        var root=new JsonObject();var lifecycle=new JsonObject();var trigger=new JsonObject();trigger.addProperty("hip_mode",0);trigger.addProperty("ads_mode",0);lifecycle.add("trigger",trigger);root.add("lifecycle",lifecycle);
        var bindings=new JsonArray();String[][] rows={{"43A361CE","aiming_progress"},{"779901A3","one_minus_aiming_progress"},{"FB2E53BC","source_barrel_firing_lifecycle"},{"0B440DA9","authored_weighted_channel_choice"}};
        for(var row:rows){var binding=new JsonObject();binding.addProperty("property_hash",row[0]);binding.addProperty("mc_adapter",row[1]);bindings.add(binding);}root.add("bindings",bindings);return root;
    }
    private static JsonObject events(){
        var sequence=new JsonObject();sequence.addProperty("channel","0B440DA9");sequence.addProperty("mc_adapter","authored_weighted_channel_choice");
        sequence.addProperty("component","shared_sequence");sequence.addProperty("sha256","a".repeat(64));var choices=new JsonArray();
        for(int i=0;i<2;i++){var choice=new JsonObject();choice.addProperty("value",i==0?2:6);choice.addProperty("weight",i==0?1:3);choices.add(choice);}sequence.add("choices",choices);
        var bindings=new JsonArray();
        for(int i=1;i<=3;i++){var binding=new JsonObject();binding.addProperty("clip","AA00000"+i);binding.addProperty("frame",i==3?5:0);binding.addProperty("normalized_time",i==3?.5f:0);binding.add("sequence",sequence);bindings.add(binding);}
        var out=new JsonObject();out.add("bindings",bindings);return out;
    }
    private static void parameters(){
        var source=program();var rows=source.getAsJsonObject("parameters");
        rows.getAsJsonObject("1:C").add("property_hash",JsonNull.INSTANCE);rows.getAsJsonObject("1:C").add("input_hash",JsonNull.INSTANCE);
        var unresolved=row("1:UNRESOLVED",1,"property_input");unresolved.addProperty("property_hash","unavailable");
        var interpolation=new JsonObject();interpolation.addProperty("execution_recovered",false);unresolved.add("interpolation",interpolation);
        var fallback=new JsonObject();fallback.addProperty("execution_recovered",false);fallback.addProperty("initialization_common_to_vector_fallbacks",true);fallback.add("initial_value_raw",vector(7));fallback.add("algorithm",JsonNull.INSTANCE);unresolved.add("fallback",fallback);rows.add("1:UNRESOLVED",unresolved);
        var definition=NativeAnimationParameters.compileProgram(source);
        var first=definition.newState();var second=new NativeAnimationParameters(definition);
        var actions=Map.of("a",Map.of("ACTION",NativeAnimationParameters.scalar(3)),"b",Map.of("ACTION",NativeAnimationParameters.scalar(7)));
        first.begin(.5f,Map.of("P",NativeAnimationParameters.scalar(1)),Map.of(),actions);
        same(first.read("1:SUM")[0],3);same(first.read("1:SMOOTH")[0],0);same(first.read("1:INERTIA")[0],0);
        same(first.read("1:UNRESOLVED")[0],7);
        same(first.read("0:ACTION","a")[0],3);same(first.read("0:ACTION","b")[0],7);
        second.begin(.5f,Map.of("P",NativeAnimationParameters.scalar(4)),Map.of(),actions);same(second.read("1:SMOOTH")[0],0);same(second.read("1:INERTIA")[0],0);
        first.begin(.5f,Map.of("P",NativeAnimationParameters.scalar(1)),Map.of(),actions);same(first.read("1:SMOOTH")[0],.5f);
        try{first.read("1:UNRESOLVED");throw new AssertionError("unrecovered fallback became executable");}catch(NativeAnimationParameters.UnavailableInput expected){checks++;}
        check(first.read("1:INERTIA")[0]>0&&first.velocity("1:INERTIA",null)[0]>0,"first state has its own interpolation velocity");
        same(second.read("1:SMOOTH")[0],0);same(second.velocity("1:INERTIA",null)[0],0);
        var copy=first.read("1:SUM");copy[0]=999;same(first.read("1:SUM")[0],3);
        same(first.evaluations("1:SUM",null),1);
        source.getAsJsonObject("parameters").getAsJsonObject("1:C").getAsJsonObject("expression").add("value",vector(999));
        source.getAsJsonObject("parameters").getAsJsonObject("1:P").addProperty("property_hash","changed");
        source.getAsJsonObject("parameters").getAsJsonObject("1:SMOOTH").getAsJsonObject("fallback").add("initial_value_raw",vector(999));
        var third=definition.newState();third.begin(.5f,Map.of("P",NativeAnimationParameters.scalar(1)),Map.of(),actions);same(third.read("1:SUM")[0],3);same(third.read("1:SMOOTH")[0],0);
        var legacy=new NativeAnimationParameters(program());legacy.begin(0,Map.of("P",NativeAnimationParameters.scalar(3)),Map.of(),Map.of());same(legacy.read("1:SUM")[0],5);
    }
    private static void weightedChoices(){
        float[] values={2,6},weights={1,3};var definition=new NativeAnimationRandomInput.Choices(values,weights);
        var first=new NativeAnimationRandomInput(definition);var second=new NativeAnimationRandomInput(definition);
        values[0]=99;weights[0]=99;same(first.onEvent(()->0),2);same(second.value(),0);same(second.onEvent(()->.75),6);same(first.value(),2);
        same(new NativeAnimationRandomInput(new float[]{4},new float[]{1}).onEvent(()->.5),4);
    }
    private static NativeAnimationParameters update(NativeAnimationInputSession session,float scope,boolean held){
        return session.update(1/60f,scope,held,false,index->0,10,Map.of("P",NativeAnimationParameters.scalar(1)),Map.of(),Map.of());
    }
    private static void missingRandom(NativeAnimationInputSession session){
        try{session.parameters().read("1:RANDOM");throw new AssertionError("another session/reset retained the random channel");}
        catch(NativeAnimationParameters.UnavailableInput expected){checks++;}
    }
    private static void sessions(){
        var parameters=program();var routes=routes();var report=events();var definition=new NativeAnimationInputSession.Definition(parameters,routes,report);
        var firstCalls=new AtomicInteger();var secondCalls=new AtomicInteger();
        var first=new NativeAnimationInputSession(definition,()->{firstCalls.incrementAndGet();return 0;});
        var second=new NativeAnimationInputSession(definition,()->{secondCalls.incrementAndGet();return .75;});
        first.confirmedShot(List.of("native.aa000001","AA000002"),0,false,index->0,10);update(first,.25f,true);
        same(first.parameters().read("1:RANDOM")[0],2);same(first.parameters().read("1:AIM")[0],.25f);same(first.parameters().read("1:FIRING")[0],1);
        check(firstCalls.get()==1,"two views of one source sequence draw RNG once");
        update(second,.75f,false);missingRandom(second);same(second.parameters().read("1:AIM")[0],.75f);same(second.parameters().read("1:FIRING")[0],0);
        second.confirmedShot("AA000001",0,false,index->0,10);update(second,.75f,true);same(second.parameters().read("1:RANDOM")[0],6);same(first.parameters().read("1:RANDOM")[0],2);
        check(firstCalls.get()==1&&secondCalls.get()==1,"sessions retain independent event/RNG state");
        first.confirmedShot("AA000001",0,false,index->0,10);first.reset();update(first,0,false);missingRandom(first);same(first.parameters().read("1:FIRING")[0],0);
        same(second.parameters().read("1:RANDOM")[0],6);check(firstCalls.get()==1,"reset discarded only its own queued shot without drawing RNG");
        parameters.getAsJsonObject("parameters").entrySet().clear();routes.getAsJsonArray("bindings").remove(0);report.getAsJsonArray("bindings").get(0).getAsJsonObject().getAsJsonObject("sequence").getAsJsonArray("choices").remove(0);
        var third=new NativeAnimationInputSession(definition,()->0);third.confirmedShot("AA000001",0,false,index->0,10);update(third,0,true);same(third.parameters().read("1:RANDOM")[0],2);
        third.reset();update(third,0,false);missingRandom(third);
        var advanced=new NativeAnimationInputSession(definition,()->.75);advanced.actionAdvanced("native.aa000003",0,.6f);update(advanced,0,false);same(advanced.parameters().read("1:RANDOM")[0],6);
        var legacy=new NativeAnimationInputSession(program(),routes(),events(),()->0);legacy.confirmedShot("AA000001",0,false,index->0,10);update(legacy,0,true);same(legacy.parameters().read("1:RANDOM")[0],2);
    }
    public static void main(String[] args){
        parameters();weightedChoices();sessions();System.out.println("PASS NativeAnimationDefinitionChecks checks="+checks);
    }
}
