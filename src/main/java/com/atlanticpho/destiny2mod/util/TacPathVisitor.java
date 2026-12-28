package com.atlanticpho.destiny2mod.util;

import java.io.File;
import java.nio.file.FileVisitResult;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;

/**
 * 与 TACZ com.tacz.guns.util.TacPathVisitor 一致（1.21.1 适配：ResourceLocation 构造）。
 */
public class TacPathVisitor extends SimpleFileVisitor<Path> {
    private final File root;
    private final String namespace;
    private final String suffix;
    private final BiConsumer<ResourceLocation, Path> consumer;

    public TacPathVisitor(File root, String namespace, String suffix, BiConsumer<ResourceLocation, Path> consumer) {
        this.root = root;
        this.namespace = namespace;
        this.suffix = suffix;
        this.consumer = consumer;
    }

    @Override
    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
        if (file.toFile().getName().endsWith(this.suffix)) {
            String path = PathHandler.getPath(this.root.toPath(), file, this.suffix);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(this.namespace, path);
            this.consumer.accept(id, file);
        }
        return FileVisitResult.CONTINUE;
    }
}
