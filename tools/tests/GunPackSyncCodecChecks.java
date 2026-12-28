import com.atlanticpho.destiny2mod.network.message.ServerMessageSyncGunPack;
import com.atlanticpho.destiny2mod.resource.network.DataType;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Exercises the production codec and JSON resources without starting a game or connection. */
public final class GunPackSyncCodecChecks {
    private static final ResourceLocation TEST_ID = ResourceLocation.fromNamespaceAndPath("codec_checks", "document");
    private static final Gson TAG_GSON = new Gson();
    private static final List<SourceDirectory> SOURCE_DIRECTORIES = List.of(
        new SourceDirectory(DataType.GUN_DATA, "data/guns"),
        new SourceDirectory(DataType.ATTACHMENT_DATA, "data/attachments"),
        new SourceDirectory(DataType.BLOCK_DATA, "data/blocks"),
        new SourceDirectory(DataType.AMMO_INDEX, "index/ammo"),
        new SourceDirectory(DataType.GUN_INDEX, "index/guns"),
        new SourceDirectory(DataType.ATTACHMENT_INDEX, "index/attachments"),
        new SourceDirectory(DataType.BLOCK_INDEX, "index/blocks"),
        new SourceDirectory(DataType.ATTACHMENT_TAGS, "tacz_tags/attachments")
    );
    private static int checks;

    private record SourceDirectory(DataType type, String path) {}

    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }

    private static Map<DataType, Map<ResourceLocation, String>> productionCache(Path resources) throws IOException {
        Map<DataType, Map<ResourceLocation, String>> cache = new LinkedHashMap<>();
        for (SourceDirectory source : SOURCE_DIRECTORIES) cache.put(source.type(), new LinkedHashMap<>());
        try (var namespaces = Files.list(resources.resolve("data"))) {
            for (Path namespace : namespaces.filter(Files::isDirectory).sorted().toList()) {
                for (SourceDirectory source : SOURCE_DIRECTORIES) {
                    Path directory = namespace.resolve(source.path());
                    if (!Files.isDirectory(directory)) continue;
                    try (var files = Files.walk(directory)) {
                        for (Path file : files.filter(path -> path.toString().endsWith(".json")).sorted().toList()) {
                            String relative = directory.relativize(file).toString().replace('\\', '/');
                            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                                namespace.getFileName().toString(), relative.substring(0, relative.length() - 5));
                            try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                                var element = JsonParser.parseReader(reader);
                                // Match the resource managers' cached text rather than formatted source JSON.
                                String document = element.toString();
                                if (source.type() == DataType.ATTACHMENT_TAGS) {
                                    List<String> tags = TAG_GSON.fromJson(element, new TypeToken<List<String>>() {}.getType());
                                    document = TAG_GSON.toJson(tags);
                                }
                                cache.get(source.type()).put(id, document);
                            }
                        }
                    }
                }
            }
        }
        return cache;
    }

    private static int roundTrip(Map<DataType, Map<ResourceLocation, String>> cache, String message) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            ServerMessageSyncGunPack.STREAM_CODEC.encode(buffer, new ServerMessageSyncGunPack(cache));
            int payloadBytes = buffer.readableBytes();
            buffer.writeInt(0x1badb002);
            var decoded = ServerMessageSyncGunPack.STREAM_CODEC.decode(buffer);
            check(decoded.getCache().equals(cache), message + ": every type, ID and document is unchanged");
            check(buffer.readInt() == 0x1badb002 && !buffer.isReadable(), message + ": consumes exactly the payload");
            return payloadBytes;
        } finally {
            buffer.release();
        }
    }

    private static Map<DataType, Map<ResourceLocation, String>> singleDocument(String document) {
        return Map.of(DataType.GUN_DATA, Map.of(TEST_ID, document));
    }

    private static void checkWireLayout(Map<DataType, Map<ResourceLocation, String>> cache) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            ServerMessageSyncGunPack.STREAM_CODEC.encode(buffer, new ServerMessageSyncGunPack(cache));
            check(buffer.readVarInt() == cache.size(), "wire starts with the existing group count");
            for (var entry : cache.entrySet()) {
                check(buffer.readVarInt() == entry.getKey().ordinal(), "wire preserves DataType ordinal");
                check(buffer.readVarInt() == entry.getValue().size(), "wire preserves the document count");
                for (var document : entry.getValue().entrySet()) {
                    check(buffer.readResourceLocation().equals(document.getKey()), "wire preserves resource ID");
                    byte[] expected = document.getValue().getBytes(StandardCharsets.UTF_8);
                    check(buffer.readVarInt() == expected.length, "document prefix remains its UTF-8 byte count");
                    byte[] actual = new byte[expected.length];
                    buffer.readBytes(actual);
                    check(Arrays.equals(actual, expected), "wire contains exact UTF-8 JSON without transformation");
                }
            }
            check(!buffer.isReadable(), "wire has no added framing fields");
        } finally {
            buffer.release();
        }
    }

    private static FriendlyByteBuf documentHeader() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        buffer.writeVarInt(1);
        buffer.writeEnum(DataType.GUN_DATA);
        buffer.writeVarInt(1);
        buffer.writeResourceLocation(TEST_ID);
        return buffer;
    }

    private static void rejectedDecode(FriendlyByteBuf buffer, String message) {
        try {
            try {
                ServerMessageSyncGunPack.STREAM_CODEC.decode(buffer);
                throw new AssertionError("Accepted " + message);
            } catch (DecoderException expected) {
                checks++;
            }
        } finally {
            buffer.release();
        }
    }

    public static void main(String[] args) throws IOException {
        Path resources = Path.of(args.length == 0 ? "src/main/resources" : args[0]);
        var production = productionCache(resources);
        int documentCount = 0;
        int oversizedCount = 0;
        int maxChars = 0;
        int maxUtf8Bytes = 0;
        for (var group : production.values()) {
            for (String document : group.values()) {
                documentCount++;
                if (document.length() > FriendlyByteBuf.MAX_STRING_LENGTH) oversizedCount++;
                maxChars = Math.max(maxChars, document.length());
                maxUtf8Bytes = Math.max(maxUtf8Bytes, document.getBytes(StandardCharsets.UTF_8).length);
            }
        }
        check(oversizedCount > 0, "loads real production documents that exceeded the former default string limit");
        int payloadBytes = roundTrip(production, "production cache including every oversized JSON");

        String unicode = "{\"text\":\"\u96f7\u9706\u00e9\ud83d\ude80\",\"escaped\":\"\\\\u754c\"}";
        Map<DataType, Map<ResourceLocation, String>> mixed = new LinkedHashMap<>();
        for (DataType type : DataType.values()) mixed.put(type, Map.of(TEST_ID, "{}"));
        Map<ResourceLocation, String> documents = new LinkedHashMap<>();
        documents.put(TEST_ID, unicode);
        documents.put(ResourceLocation.fromNamespaceAndPath("codec_checks", "empty"), "");
        mixed.put(DataType.GUN_DATA, documents);
        mixed.put(DataType.ATTACHMENT_INDEX, Map.of());
        mixed.put(DataType.BLOCK_DATA, Map.of(TEST_ID, "{}"));
        roundTrip(mixed, "every DataType, Unicode, surrogate pair, escaped text and empty group/document");
        roundTrip(Map.of(), "empty cache");
        checkWireLayout(mixed);

        int limit = ServerMessageSyncGunPack.MAX_DOCUMENT_LENGTH;
        roundTrip(singleDocument("\"" + "x".repeat(limit - 2) + "\""), "ASCII at the character limit");
        String multiByte = "\"" + "\u754c".repeat(limit - 2) + "\"";
        check(multiByte.getBytes(StandardCharsets.UTF_8).length > limit, "multibyte document distinguishes characters from bytes");
        roundTrip(singleDocument(multiByte), "three-byte Unicode at the character limit");

        var encodeOverflow = new FriendlyByteBuf(Unpooled.buffer());
        try {
            try {
                ServerMessageSyncGunPack.STREAM_CODEC.encode(encodeOverflow,
                    new ServerMessageSyncGunPack(singleDocument("x".repeat(limit + 1))));
                throw new AssertionError("Accepted document above the encode character limit");
            } catch (EncoderException expected) {
                checks++;
            }
        } finally {
            encodeOverflow.release();
        }

        // Bypass the encoder to exercise the decoder's own limit rather than a symmetric test writer.
        var decodeOverflow = documentHeader();
        byte[] tooManyCharacters = "x".repeat(limit + 1).getBytes(StandardCharsets.UTF_8);
        decodeOverflow.writeVarInt(tooManyCharacters.length);
        decodeOverflow.writeBytes(tooManyCharacters);
        rejectedDecode(decodeOverflow, "document above the decode character limit");
        var byteOverflow = documentHeader();
        byteOverflow.writeVarInt(3 * limit + 1);
        rejectedDecode(byteOverflow, "document above the UTF-8 byte limit before reading a body");

        System.out.println("PASS GunPackSyncCodecChecks: " + checks + " checks; productionDocuments=" + documentCount
            + ", oversizedDocuments=" + oversizedCount + ", maxChars=" + maxChars + ", maxUtf8Bytes=" + maxUtf8Bytes
            + ", payloadBytes=" + payloadBytes + ", documentCharLimit=" + limit + ", documentByteLimit=" + (3 * limit));
    }
}
