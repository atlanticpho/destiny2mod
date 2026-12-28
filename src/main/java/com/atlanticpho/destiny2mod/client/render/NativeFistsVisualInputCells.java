package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import static com.atlanticpho.destiny2mod.client.render.NativeFistsVisualChannels.key;
import java.util.LinkedHashMap;
import java.util.Map;

/** Real vector/scalar getters start from their serialized definition+40 value.
 * A source Work/property callback may later write the same allocation's cell.
 * An absent getter is never replaced by one of these authored initial values. */
final class NativeFistsVisualInputCells {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    private record Address(String component,long runtimeRow){}
    private static final class Cell {
        final Address address;final long definitionRow;final float[] initial;
        float[] value;long frame=Long.MIN_VALUE;String writer;
        Cell(Address address,long definitionRow,float[] value,String schema){this.address=address;this.definitionRow=definitionRow;this.initial=value;this.value=value;writer="original_"+schema+"_initializer_source_definition_plus_40";}
    }
    private final String actualAllocation,wrapper;
    private final Map<Address,Cell> cells=new LinkedHashMap<>();
    private final Map<Integer,Map<String,Address>> getterPorts;
    private final Map<String,Address> originalNames;
    private record Initial(long definitionRow,float[] value,String schema) {}
    static final class Layout {
        private final Map<Address,Initial> initial=new LinkedHashMap<>();
        private final Map<Integer,Map<String,Address>> getterPorts=new LinkedHashMap<>();
        private final Map<String,Address> originalNames=new LinkedHashMap<>();
        private void add(JsonObject port){
            String schema=port.get("source_runtime_schema").getAsString();
            boolean scalar=schema.equals("80808768");
            if(!scalar&&!schema.equals("8080875C"))return;
            if(!port.get("accessor").getAsString().equals(scalar?"80C3A659":"80C3A6A3")||!port.get("authored_initial_value_is_not_an_absent_provider_fallback").getAsBoolean())throw new IllegalArgumentException("Unadmitted source getter");
            var bits=port.getAsJsonArray("original_parameter_default_bits");if(bits.size()!=(scalar?1:4))throw new IllegalArgumentException("Source scalar/vector default width differs");
            float[] value=new float[4];for(int i=0;i<4;i++)value[i]=Float.intBitsToFloat((int)Long.parseUnsignedLong(bits.get(scalar?0:i).getAsString(),16));
            Address address=new Address(key(port.get("component").getAsString()),port.get("runtime_row").getAsLong());
            var cell=initial.computeIfAbsent(address,a->new Initial(port.get("definition_row").getAsLong(),value,schema));
            for(int i=0;i<4;i++)if(Float.floatToRawIntBits(cell.value()[i])!=Float.floatToRawIntBits(value[i]))throw new IllegalArgumentException("Different source initial values on one actual cell");
            int graph=Integer.parseUnsignedInt(port.get("graph").getAsString(),16);
            String getter=key(port.get("key").getAsString());
            Address previous=getterPorts.computeIfAbsent(graph,g->new LinkedHashMap<>()).putIfAbsent(getter,address);if(previous!=null&&!previous.equals(address))throw new IllegalArgumentException("Ambiguous original getter port");
            Address named=originalNames.putIfAbsent(key(port.get("key").getAsString()),address);
            if(named!=null&&!named.equals(address))throw new IllegalArgumentException("Ambiguous original named setter cell");
        }
    }
    private static final Layout EMPTY=new Layout();
    static Map<String,Layout> prepare(JsonObject catalog){
        var layouts=new LinkedHashMap<String,Layout>();
        for(var raw:catalog.getAsJsonArray("ports")){
            var port=raw.getAsJsonObject();String wrapper=key(port.get("wrapper").getAsString());
            layouts.computeIfAbsent(wrapper,unused->new Layout()).add(port);
        }
        return Map.copyOf(layouts);
    }
    NativeFistsVisualInputCells(String allocation,String wrapper,JsonObject catalog){
        this(allocation,wrapper,prepare(catalog));
    }
    NativeFistsVisualInputCells(String allocation,String originalWrapper,Map<String,Layout> layouts){
        if(allocation==null||allocation.isBlank())throw new IllegalArgumentException("Actual allocation required");
        actualAllocation=allocation;wrapper=key(originalWrapper);
        var layout=layouts.getOrDefault(wrapper,EMPTY);
        getterPorts=layout.getterPorts;originalNames=layout.originalNames;
        layout.initial.forEach((address,initial)->cells.put(address,new Cell(address,initial.definitionRow(),initial.value(),initial.schema())));
    }
    String actualAllocationContext(){return actualAllocation;}
    boolean hasOriginalName(String originalKey){return originalNames.containsKey(key(originalKey));}
    void writeOriginalName(String originalKey,float[] actualValue,String actualWriter,long actualFrame){
        var address=originalNames.get(key(originalKey));
        if(address==null)throw new IllegalArgumentException("No matching named source cell on this actual allocation");
        writeOriginal(address.component(),address.runtimeRow(),actualValue,actualWriter,actualFrame);
    }
    /** Exact original component/runtime-row address, not a global channel map. */
    void writeOriginal(String originalComponent,long originalRuntimeRow,float[] actualOriginalValue,
                       String exactOriginalWriter,long actualFrame){
        if(actualOriginalValue==null||actualOriginalValue.length!=4||exactOriginalWriter==null||exactOriginalWriter.isBlank())throw new IllegalArgumentException("Actual original float4 writer required");
        var cell=cells.get(new Address(key(originalComponent),originalRuntimeRow));
        if(cell==null)throw new IllegalArgumentException("No authored source cell in this allocation");
        cell.value=actualOriginalValue.clone();cell.writer=exactOriginalWriter;cell.frame=actualFrame;
    }
    /** Returns null only when this graph has no such serialized getter. */
    float[] read(int actualGraphResource,String originalKey){
        var ports=getterPorts.get(actualGraphResource);
        Address address=ports==null?null:ports.get(originalKey);
        return address==null?null:cells.get(address).value.clone();
    }
    Map<String,Object> snapshot(){
        var rows=new java.util.ArrayList<Map<String,Object>>();
        for(var c:cells.values())rows.add(Map.of("component",c.address.component(),"runtime_row",c.address.runtimeRow(),"definition_row",c.definitionRow,"initial_raw_bits",bits(c.initial),"actual_raw_bits",bits(c.value),"last_writer",c.writer,"last_write_frame",c.frame));
        return Map.of("actual_allocation_context",actualAllocation,"wrapper",wrapper,"cells",rows,"missing_input_default",false);
    }
    private static String[] bits(float[] value){var out=new String[4];for(int i=0;i<4;i++)out[i]=HEX.toHexDigits(Float.floatToRawIntBits(value[i]));return out;}

}
