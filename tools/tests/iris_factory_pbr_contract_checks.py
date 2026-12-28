"""Read actual MC/Iris class files without starting a JVM or transforming mixins."""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import struct
import zipfile
from pathlib import Path


class Reader:
    def __init__(self, data):
        self.data, self.offset = data, 0

    def take(self, size):
        result = self.data[self.offset:self.offset + size]
        if len(result) != size:
            raise ValueError("Truncated class file")
        self.offset += size
        return result

    def number(self, size):
        return int.from_bytes(self.take(size), "big")


class ClassFile:
    def __init__(self, data):
        reader = Reader(data)
        assert reader.take(4) == b"\xca\xfe\xba\xbe"
        reader.take(4)
        self.pool = [None] * reader.number(2)
        index = 1
        while index < len(self.pool):
            tag = reader.number(1)
            if tag == 1:
                value = reader.take(reader.number(2)).decode("utf-8")
            elif tag in (3, 4):
                value = reader.take(4)
            elif tag in (5, 6):
                value = reader.take(8)
            elif tag in (7, 8, 16, 19, 20):
                value = reader.number(2)
            elif tag in (9, 10, 11, 12, 17, 18):
                value = (reader.number(2), reader.number(2))
            elif tag == 15:
                value = (reader.number(1), reader.number(2))
            else:
                raise ValueError(f"Unsupported class pool tag {tag}")
            self.pool[index] = tag, value
            index += 2 if tag in (5, 6) else 1
        reader.take(6)
        reader.take(2 * reader.number(2))
        self.fields = self.members(reader)
        self.methods = self.members(reader)

    def text(self, index):
        tag, value = self.pool[index]
        if tag == 1:
            return value
        if tag in (7, 8, 16):
            return self.text(value)
        if tag in (9, 10, 11):
            return self.text(value[0]) + "." + self.text(value[1])
        if tag == 12:
            return self.text(value[0]) + self.text(value[1])
        raise ValueError(f"Pool entry {index} has no member text")

    def attributes(self, reader):
        return {self.text(reader.number(2)): reader.take(reader.number(4))
                for _ in range(reader.number(2))}

    def members(self, reader):
        result = {}
        for _ in range(reader.number(2)):
            access, name, descriptor = (reader.number(2) for _ in range(3))
            result[self.text(name) + self.text(descriptor)] = access, self.attributes(reader)
        return result

    def code(self, key):
        reader = Reader(self.methods[key][1]["Code"])
        reader.take(4)
        code = reader.take(reader.number(4))
        exceptions = []
        for _ in range(reader.number(2)):
            start, end, handler, caught = (reader.number(2) for _ in range(4))
            exceptions.append(self.text(caught) if caught else None)
        return code, exceptions

    def references(self, key):
        code, _ = self.code(key)
        result, offset = [], 0
        while offset < len(code):
            opcode = code[offset]
            offset += 1
            if opcode in (16, 18, 21, 22, 23, 24, 25, 54, 55, 56, 57, 58, 169, 188):
                size = 1
            elif opcode in (17, 19, 20, 132, *range(153, 169), *range(178, 185), 187, 189, 192, 193, 198, 199):
                size = 2
            elif opcode in (185, 186, 200, 201):
                size = 4
            elif opcode == 197:
                size = 3
            elif opcode == 196:
                size = 5 if code[offset] == 132 else 3
            elif opcode in (170, 171):
                offset = (offset + 3) // 4 * 4
                offset += 4
                if opcode == 170:
                    low, high = struct.unpack_from(">ii", code, offset)
                    offset += 8 + 4 * (high - low + 1)
                else:
                    count = struct.unpack_from(">i", code, offset)[0]
                    offset += 4 + 8 * count
                continue
            else:
                size = 0
            operand = code[offset:offset + size]
            offset += size
            if opcode in (*range(178, 186), 187, 189, 192, 193):
                result.append((opcode, self.text(int.from_bytes(operand[:2], "big"))))
        return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--iris-jar", type=Path, required=True)
    parser.add_argument("--minecraft-jar", type=Path, required=True)
    parser.add_argument("--geckolib-jar", type=Path, required=True)
    parser.add_argument("--project", type=Path, default=Path(__file__).resolve().parents[2])
    args = parser.parse_args()
    checks = []

    def check(value, name):
        if not value:
            raise AssertionError(name)
        checks.append(name)

    descriptor = "load(Lnet/minecraft/client/renderer/texture/SimpleTexture;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/irisshaders/iris/pbr/loader/PBRTextureLoader$PBRTextureConsumer;)V"
    create = "createPBRTexture(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/irisshaders/iris/pbr/texture/PBRType;)Lnet/minecraft/client/renderer/texture/AbstractTexture;"
    image_method = "getTextureImage(Lnet/minecraft/server/packs/resources/ResourceManager;)Lnet/minecraft/client/renderer/texture/SimpleTexture$TextureImage;"
    registration = "register(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/texture/AbstractTexture;)V"
    with zipfile.ZipFile(args.iris_jar) as jar:
        loader = ClassFile(jar.read("net/irisshaders/iris/pbr/loader/SimplePBRLoader.class"))
        check(descriptor in loader.methods, "actual Iris typed overload exists")
        check(loader.methods[descriptor][0] & 0x1040 == 0, "typed overload is not synthetic bridge")
        refs = loader.references(descriptor)
        check(sum(name.endswith("." + create) for _, name in refs) == 2, "actual loader creates two companion channels")
        refs = loader.references(create)
        check((187, "net/minecraft/client/renderer/texture/SimpleTexture") in refs, "actual loader owns new SimpleTexture")
        check((182, "net/minecraft/client/renderer/texture/SimpleTexture.load(Lnet/minecraft/server/packs/resources/ResourceManager;)V") in refs, "actual loader calls original MC upload")
        check(loader.code(create)[1] == ["java/io/IOException"], "actual missing companion IOException boundary unchanged")
        paths = ClassFile(jar.read("net/irisshaders/iris/pbr/texture/PBRType.class"))
        check(paths.methods["appendSuffix(Ljava/lang/String;)Ljava/lang/String;"][0] & 1, "actual Iris suffix API public")
        check("NORMAL Lnet/irisshaders/iris/pbr/texture/PBRType;".replace(" ", "") in paths.fields, "actual NORMAL field")
        check("SPECULAR Lnet/irisshaders/iris/pbr/texture/PBRType;".replace(" ", "") in paths.fields, "actual SPECULAR field")
        pipeline = ClassFile(jar.read("net/irisshaders/iris/pipeline/IrisRenderingPipeline.class"))
        for field in ("shouldBindPBRZ", "isRenderingWorldZ"):
            check(pipeline.fields[field][0] & 7 == 2, "actual private consumer gate field " + field)
        gate_refs = pipeline.references("onSetShaderTexture(I)V")
        check([name for _, name in gate_refs[:2]] == [
            "net/irisshaders/iris/pipeline/IrisRenderingPipeline.shouldBindPBRZ",
            "net/irisshaders/iris/pipeline/IrisRenderingPipeline.isRenderingWorldZ"], "actual consumer reads both gates before holder loading")
        manager = ClassFile(jar.read("net/irisshaders/iris/pipeline/PipelineManager.class"))
        check(manager.methods["getPipelineNullable()Lnet/irisshaders/iris/pipeline/WorldRenderingPipeline;"][0] & 1, "actual pipeline getter public")
        iris = ClassFile(jar.read("net/irisshaders/iris/Iris.class"))
        check(iris.methods["getPipelineManager()Lnet/irisshaders/iris/pipeline/PipelineManager;"][0] & 9 == 9, "actual pipeline manager API public static")
        holders = ClassFile(jar.read("net/irisshaders/iris/pbr/texture/PBRTextureManager.class"))
        check(holders.methods["getOrLoadHolder(I)Lnet/irisshaders/iris/pbr/texture/PBRTextureHolder;"][0] & 1, "actual holder demand API public")
        check(holders.methods["getHolder(I)Lnet/irisshaders/iris/pbr/texture/PBRTextureHolder;"][0] & 1, "actual non-loading holder lookup public")
        tracker = ClassFile(jar.read("net/irisshaders/iris/mixin/texture/MixinAbstractTexture.class"))
        refs = [name for _, name in tracker.references("iris$afterGenerateId(Lcom/llamalad7/mixinextras/injector/wrapoperation/Operation;)I")]
        check(refs.index("net/irisshaders/iris/pbr/TextureTracker.trackTexture(ILnet/minecraft/client/renderer/texture/AbstractTexture;)V") >
              refs.index("com/llamalad7/mixinextras/injector/wrapoperation/Operation.call([Ljava/lang/Object;)Ljava/lang/Object;"), "actual generated ID tracked before wrapper returns")
    with zipfile.ZipFile(args.minecraft_jar) as jar:
        simple = ClassFile(jar.read("net/minecraft/client/renderer/texture/SimpleTexture.class"))
        check(image_method in simple.methods, "actual MC image handoff descriptor exists")
        check(simple.methods[image_method][0] & 4, "actual MC image method protected")
        check("locationLnet/minecraft/resources/ResourceLocation;" in simple.fields, "actual MC location field")
        image = ClassFile(jar.read("net/minecraft/client/renderer/texture/SimpleTexture$TextureImage.class"))
        check(image.methods["load(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/texture/SimpleTexture$TextureImage;"][0] & 9 == 9, "original image codec public static")
        check(image.methods["close()V"][0] & 1, "original image close public")
        manager = ClassFile(jar.read("net/minecraft/client/renderer/texture/TextureManager.class"))
        check(manager.methods[registration][0] & 1, "actual complete register descriptor public")
        check(manager.fields["resourceManagerLnet/minecraft/server/packs/resources/ResourceManager;"][0] & 0x12 == 0x12, "actual TextureManager resource owner private final")
        refs = [name for _, name in manager.references(registration)]
        check(refs[0] == "net/minecraft/client/renderer/texture/TextureManager.loadTexture(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/texture/AbstractTexture;)Lnet/minecraft/client/renderer/texture/AbstractTexture;", "every actual register starts a load even when byPath already has an owner")
        check(refs.index("net/minecraft/client/renderer/texture/TextureManager.loadTexture(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/texture/AbstractTexture;)Lnet/minecraft/client/renderer/texture/AbstractTexture;") <
              refs.index("java/util/Map.put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"), "actual register loads before byPath publication")
        refs = manager.references("getTexture(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/texture/AbstractTexture;)Lnet/minecraft/client/renderer/texture/AbstractTexture;")
        check((185, "java/util/Map.getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;") in refs and not any(op == 187 for op, _ in refs), "actual two-arg lookup observes owner without loading")
        inventory = ClassFile(jar.read("net/minecraft/world/entity/player/Inventory.class"))
        for method in ("setChanged()V", "clearContent()V", "dropAll()V",
                       "setItem(ILnet/minecraft/world/item/ItemStack;)V",
                       "removeItem(Lnet/minecraft/world/item/ItemStack;)V",
                       "removeItem(II)Lnet/minecraft/world/item/ItemStack;",
                       "removeItemNoUpdate(I)Lnet/minecraft/world/item/ItemStack;"):
            check(method in inventory.methods, "actual inventory mutation target " + method)
        check(inventory.fields["playerLnet/minecraft/world/entity/player/Player;"][0] & 0x11 == 0x11,
              "actual inventory player shadow public final")
    with zipfile.ZipFile(args.geckolib_jar) as jar:
        mixin = ClassFile(jar.read("software/bernie/geckolib/mixin/client/TextureManagerMixin.class"))
        replacement = "geckolib$replaceAnimatableTexture(Lnet/minecraft/resources/ResourceLocation;Lcom/llamalad7/mixinextras/injector/wrapoperation/Operation;)Lnet/minecraft/client/renderer/texture/SimpleTexture;"
        refs = [name for _, name in mixin.references(replacement)]
        probe_register = "software/bernie/geckolib/mixin/client/TextureManagerMixin.register(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/texture/AbstractTexture;)V"
        animation_test = "software/bernie/geckolib/cache/texture/AnimatableTexture.isAnimated()Z"
        static_texture = "net/minecraft/client/renderer/texture/SimpleTexture.<init>(Lnet/minecraft/resources/ResourceLocation;)V"
        check(refs.index(probe_register) < refs.index(animation_test) < refs.index(static_texture), "actual Gecko probe registers before returning a new static SimpleTexture")
        condition = "geckolib$skipAnimatableTextureRegistration(Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/texture/AbstractTexture;)Z"
        code, _ = mixin.code(condition)
        check(code[:2] == b"\x2d\xc1" and code[4:] == bytes.fromhex("9a000704a7000403ac"), "installed Gecko permits the following static registration and skips only its animated result")
        animated = ClassFile(jar.read("software/bernie/geckolib/cache/texture/AnimatableTexture.class"))
        code, _ = animated.code("load(Lnet/minecraft/server/packs/resources/ResourceManager;)V")
        check(code[32] == 198 and 32 + int.from_bytes(code[33:35], "big", signed=True) == len(code) - 1 and code[-1] == 177,
              "installed Gecko probe without animation metadata returns before PNG decode")
    base = args.project / "src/main/java/com/atlanticpho/destiny2mod/mixin/client"
    wrap = (base / "IrisFactoryPbrLoaderMixin.java").read_text(encoding="utf-8")
    take = (base / "IrisFactoryTextureImageMixin.java").read_text(encoding="utf-8")
    register = (base / "IrisFactoryTextureRegistrationMixin.java").read_text(encoding="utf-8")
    gate = (base / "IrisFactoryPipelineGateMixin.java").read_text(encoding="utf-8")
    check(re.search(r'@WrapMethod\(method="([^"]+)"', wrap).group(1) == descriptor, "wrapper locks exact actual descriptor")
    check("@Pseudo" in wrap and 'remap=false' in wrap, "Iris target optional and unmapped")
    check("@Coerce Object consumer" in wrap, "optional consumer type coerced")
    check(image_method in take, "MC injection locks actual descriptor")
    check(re.search(r'@WrapMethod\(method="([^"]+)"', register).group(1) == registration, "registration wraps exact actual complete method")
    check("original.call(path,texture);" in register and register.index("original.call(path,texture);") < register.index("prepared.registered("), "holder prepared after original register completes")
    check("@Pseudo" in gate and "remap=false" in gate, "pipeline gate mixin optional and unmapped")
    check("return shouldBindPBR&&isRenderingWorld;" in gate, "pipeline accessor preserves exact AND gate")
    helper = (args.project / "src/main/java/com/atlanticpho/destiny2mod/client/compat/IrisFactoryPbrImages.java").read_text(encoding="utf-8")
    entry = helper.split("public static Scope beginRegistration", 1)[1].split("static Scope forRegistration", 1)[0]
    check(entry.index("MeshShaders.isIrisShaderPackInUse()") < entry.index("IrisAccess.consumesPbr()") < entry.index("IrisPaths.NORMAL"), "existing optional availability then consumer gate precede Iris suffix binding")
    check("texture.getClass()!=SimpleTexture.class" in entry, "only Iris-supported exact factory class prepared")
    check("manager.getTexture(" not in entry, "registration admission does not misclassify a prior probe as loaded factory color")
    check("manager.getTexture(path,null)==input" in helper, "actual registered owner identity required before holder demand")
    check("if(reusesRegistration(resources,base))return null;" in helper, "NS wrapper borrows without closing or resubmitting parent")
    shared = (args.project / "src/main/java/com/atlanticpho/destiny2mod/client/render/PreparedTextureImages.java").read_text(encoding="utf-8")
    opaque = (args.project / "src/main/java/com/atlanticpho/destiny2mod/client/render/SourceOpaquePbrAtlas.java").read_text(encoding="utf-8")
    check("PreparedTextureImages.take(resources,location)" in take, "MC image handoff uses the shared CPU owner")
    check("PreparedTextureImages.prepare(resources,executor,locations)" in helper and "CompletableFuture" not in helper,
          "Iris material wrapper delegates image preparation rather than duplicating it")
    check("TextureImage.load(resources,location)" in shared, "shared CPU owner retains original MC codec and metadata")
    check("if(image!=null)return image.claimed?null:image;" in shared, "nested scopes borrow only nearest unclaimed original image; claimed slot masks ancestors")
    # Check the non-loading lookup and the missing-residency failure in the
    # commit itself. Error message wording is independent of this contract.
    commit = opaque.split("private static Entry create(Preparation prepared)", 1)[1].split("\n    }", 1)[0]
    check(re.search(r"var\s+factory\s*=\s*tm\.getTexture\(identity\.source\(\),\s*null\);\s*"
                    r"if\s*\(factory\s*==\s*null\)\s*throw new IllegalStateException\(", commit)
          and "tm.getTexture(identity.source())" not in commit,
          "Opaque GPU commit consumes root-prepared registered factory C without a lazy decoder")
    configuration = json.loads((args.project / "src/main/resources/destiny2mod.mixins.json").read_text(encoding="utf-8"))
    for name in ("client.IrisFactoryPbrLoaderMixin", "client.IrisFactoryTextureImageMixin", "client.IrisFactoryTextureRegistrationMixin", "client.IrisFactoryPipelineGateMixin"):
        check(configuration["client"].count(name) == 1, "exactly one client registration " + name)
    print(json.dumps({"passed": True, "scope": "actual_class_descriptors_and_loader_contract_only",
        "actual_mixin_transformation": False, "actual_GL_upload": False,
        "iris_sha256": hashlib.sha256(args.iris_jar.read_bytes()).hexdigest(),
        "geckolib_sha256": hashlib.sha256(args.geckolib_jar.read_bytes()).hexdigest(),
        "checks": checks}, indent=2))


if __name__ == "__main__":
    main()
