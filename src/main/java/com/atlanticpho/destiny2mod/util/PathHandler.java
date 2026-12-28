package com.atlanticpho.destiny2mod.util;

import java.nio.file.Path;

/**
 * 与 TACZ com.tacz.guns.util.PathHandler 一致。
 */
public final class PathHandler {
    public static String getPath(Path root, Path file, String suffix) {
        String path = root.relativize(file).toString();
        String pathWithoutSuffix = path.substring(0, path.length() - suffix.length());
        return pathWithoutSuffix.replace('\\', '/');
    }
}
