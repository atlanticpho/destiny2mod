using Tiger;
using Tiger.Schema;

namespace CurrentSkillSource;

// Exact source declarations from the pinned current compiler, not game runtime types.
[SchemaStruct(TigerStrategy.DESTINY2_LATEST, 0x80803685, 0x40)]
public struct Modifier3685
{
    [SchemaField(0x38)] public ResourcePointer Behavior;
}

[SchemaStruct(TigerStrategy.DESTINY2_LATEST, 0x80803653, 0xB0)]
public struct Behavior3653
{
    [SchemaField(0x30)] public ResourcePointer Field0F078870;
    [SchemaField(0x38)] public ResourcePointer Field3B28DB80;
    [SchemaField(0x48)] public DynamicStruct<Expression9080> Field1AA3E601;
    [SchemaField(0x78)] public DynamicStruct<Expression9080> FieldA6B0D151;
}

[SchemaStruct(TigerStrategy.DESTINY2_LATEST, 0x80809080, 0x30)]
public struct Expression9080
{
    [SchemaField(0)] public DynamicStruct<Expression95CB> Field45DEE76F;
}

[SchemaStruct(TigerStrategy.DESTINY2_LATEST, 0x808095CB, 0x30)]
public struct Expression95CB
{
    // 95CB's base is 6E18; only its two declared base fields are interpreted.
    [SchemaField(0)] public DynamicArray<SUInt8> FieldBA6E80F4;
    [SchemaField(0x10)] public DynamicArray<Vec4> FieldE9DC4A52;
}
