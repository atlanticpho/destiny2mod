package com.atlanticpho.destiny2mod.compat.playeranimator.animation;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.util.TacPathVisitor;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import net.minecraft.resources.ResourceLocation;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * 与 TACZ com.tacz.guns.compat.playeranimator.animation.PlayerAnimatorLoader 一致（1.21.1 适配）。
 */
public class PlayerAnimatorLoader {
    private static final Pattern ANIMATOR_PATTERN = Pattern.compile("^([a-z0-9_.-]+)/player_animator/([a-z0-9_./-]+)\\.json$");

    public static boolean load(ZipFile zipFile, String entryName) {
        Matcher matcher = ANIMATOR_PATTERN.matcher(entryName);
        if (matcher.matches()) {
            String namespace = matcher.group(1);
            String path = matcher.group(2);
            ZipEntry entry = zipFile.getEntry(entryName);
            if (entry == null) {
                Destiny2Mod.LOGGER.warn("{} file don't exist", entryName);
                return false;
            }
            try (InputStream stream = zipFile.getInputStream(entry)) {
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, path);
                PlayerAnimatorAssetManager.get().putAnimation(id, stream);
                return true;
            } catch (IOException | JsonSyntaxException | JsonIOException e) {
                Destiny2Mod.LOGGER.warn("Failed to read player animator file: {}, entry: {}", entryName, entryName);
                e.printStackTrace();
            }
        }
        return false;
    }

    public static void load(File file) {
        Path root = file.toPath().resolve("player_animator");
        if (!Files.isDirectory(root)) {
            return;
        }
        try {
            TacPathVisitor visitor = new TacPathVisitor(root.toFile(), file.getName(), ".json", PlayerAnimatorLoader::readPlayerAnimator);
            Files.walkFileTree(root, visitor);
        } catch (IOException e) {
            Destiny2Mod.LOGGER.warn("Failed to walk file tree: {}", root);
            e.printStackTrace();
        }
    }

    private static void readPlayerAnimator(ResourceLocation id, Path path) {
        try (InputStream input = Files.newInputStream(path)) {
            PlayerAnimatorAssetManager.get().putAnimation(id, input);
        } catch (IOException | JsonSyntaxException | JsonIOException e) {
            Destiny2Mod.LOGGER.warn("Failed to read player animator file: {}", path);
            e.printStackTrace();
        }
    }
}
