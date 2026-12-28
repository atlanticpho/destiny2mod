package com.atlanticpho.destiny2mod.client.render;


/** Owned 80808769 initial values; live setter semantics remain separate. */
public final class NativeScalarMaterialInputs {
    private NativeScalarMaterialInputs() {}
    public static final class Property {
        public String hash,component,runtime_schema,definition_schema,initial_bits;
        public int runtime_offset,definition_offset,authored_default_offset,runtime_value_offset;
        public float initial_value;
        public boolean original_initialization_recovered,dynamic_writer_recovered;
    }
    public static final class Profile {
        public int schema;
        public String initialization_rva,getter_rva,setter_rva;
        public float minimum,maximum;
        public Property[] properties;
        public boolean dynamic_writer_recovered;
        public boolean contains(String key) {
            for(var p:properties)if(p.hash.equals(key))return true;
            return false;
        }
        /** Current source setter clamps; initialization copies authored bits. */
        public float writeValue(float value) {
            if(!Float.isFinite(value))throw new IllegalArgumentException("Scalar published value");
            return Math.clamp(value,minimum,maximum);
        }
    }
}
